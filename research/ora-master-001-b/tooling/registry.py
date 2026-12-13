"""Cross-index lifecycle registration operands, actual registry keys, and client stacks."""

from collections import Counter, defaultdict
import bisect
import re
from common import *

MODES = (
    "client-default",
    "server-default",
    "client-off",
    "server-off",
    "server-spawn-off",
    "server-detail-default",
    "server-detail-spawn-off",
    "server-conflict",
    "server-air-off",
)


def generate(c):
    obs = {k: load(B / "logs" / k / "observation.json") for k in MODES}
    default = obs["client-default"]
    selectors = {
        "registerModEntity",
        "registerGlobalEntityID",
        "registerEntityEgg",
        "registerTileEntity",
        "registerWorldGenerator",
        "registerBlock",
        "registerItem",
        "registerFluid",
        "registerMessage",
        "registerEntityRenderingHandler",
        "bindTileEntitySpecialRenderer",
        "addRecipe",
        "addShapelessRecipe",
        "addSpawn",
        "registerFuelHandler",
        "addSmelting",
    }
    locations = defaultdict(list)
    sitelist = []
    owners = {
        r[0]
        for r in c.execute(
            "select distinct m.owner from method m join calls r on r.caller=m.id where r.target_name in (%s)"
            % (",".join("?" for _ in selectors)),
            tuple(selectors),
        )
    }
    for owner in sorted(owners):
        info = c.execute(
            "select path_cfr from class where owner=?", (owner,)
        ).fetchone()
        src = evidence(info[0])
        methods = list(
            c.execute(
                "select id,cfr_line from method where owner=? and cfr_line>0 order by cfr_line",
                (owner,),
            )
        )
        starts = [r[1] for r in methods]
        srcgroups = defaultdict(list)
        gates = {}
        for n, line in enumerate(src, 1):
            indent = len(line) - len(line.lstrip())
            if not line.strip():
                continue
            previous = gates.get(indent)
            gates = {i: g for i, g in gates.items() if i < indent}
            if mat := re.search(r"\b(if|else if) \((.*)\) \{", line):
                gates[indent] = mat[2]
            elif line.lstrip().startswith("} else {"):
                gates[indent] = "!(" + previous + ")" if previous else "ELSE_BRANCH"
            for mat in re.finditer(r"\.(\w+)\(", line):
                call = mat[1]
                if call not in selectors or not starts or n < starts[0]:
                    continue
                mid = methods[bisect.bisect_right(starts, n) - 1][0]
                target = line[mat.end() :]
                names = (
                    re.findall(r'"([^"]+)"', target)[:1]
                    if call
                    in (
                        "registerModEntity",
                        "registerGlobalEntityID",
                        "registerBlock",
                        "registerItem",
                        "registerTileEntity",
                    )
                    else []
                )
                types = re.findall(r"(\w+)\.class", target)
                alloc = re.findall(r"new (\w+)\(", target)
                fields = re.findall(r"\b(\w+(?:Item|Block|FluidS?|Biomes))\b", target)
                srcgroups[mid, call].append(
                    (
                        n,
                        " && ".join(gates.values()) or "no enclosing if in source",
                        names,
                        types,
                        fields,
                        alloc,
                    )
                )
        bytegroups = defaultdict(list)
        for r in c.execute(
            "select caller,pc,target_name,symbol from calls join method on method.id=calls.caller where method.owner=? order by pc",
            (owner,),
        ):
            if r["target_name"] in selectors:
                bytegroups[r["caller"], r["target_name"]].append(r)
        for (mid, call), group in bytegroups.items():
            srcrows = srcgroups[mid, call]
            for i, r in enumerate(group):
                n, guard, names, types, fields, alloc = (
                    srcrows[i]
                    if len(srcrows) == len(group)
                    else ("", "UNKNOWN", [], [], [], [])
                )
                site = f"{mid}@{r['pc']}"
                sitelist.append(
                    (
                        mid,
                        r["pc"],
                        r["symbol"],
                        info[0],
                        n,
                        guard,
                        "|".join(names),
                        "|".join(types),
                        "|".join(fields),
                        "|".join(alloc),
                    )
                )
                for key in set(names + types + fields):
                    locations[call, key].append((site, guard))
    table(
        "registry-sites",
        "method pc target cfr_member cfr_line enclosing_condition first_literal class_operands selected_fields allocated_types",
        sorted(sitelist),
    )
    inventory = []
    legacy = manifest("ORIGINAL_REGISTRY_OBJECTS")
    kinds = {
        "BLOCK": ("blocks", "registerBlock"),
        "ITEM": ("items", "registerItem"),
        "ENTITY": ("entities", "registerModEntity"),
        "TILEENTITY": ("tiles", "registerTileEntity"),
        "FLUID": ("fluids", "registerFluid"),
    }
    visible = default["creative"]
    for obj in legacy:
        kind = obj["kind"]
        name = obj["legacy_registry_name"]
        field = obj["field"]
        cls = obj["owner"]
        key = name
        actual = []
        found = []
        guard = obj["condition"]
        site = ""
        if kind in kinds:
            group, call = kinds[kind]
            key = {"ITEM": "MFQM:" + name, "BLOCK": "MFQM:" + name, "FLUID": field}.get(
                kind, name
            )
            actual = [r for r in default[group] if r[0] == key]
            found = [s for s in MODES if any(r[0] == key for r in obs[s][group])]
            matches = (
                locations[call, field] or locations[call, name] or locations[call, cls]
            )
            site = "|".join(x[0] for x in matches)
            if matches:
                guard = "|".join(sorted({x[1] for x in matches}))
            if actual and kind == "FLUID":
                key = actual[0][1]
        count = (
            sum(1 for r in visible if r[2] == key) if kind in ("ITEM", "BLOCK") else ""
        )
        role = (
            "HELPER_CALL_NOT_OBJECT"
            if cls == "UNKNOWN" and field in ("block", "item")
            else ("OBSERVED" if actual else "STATIC")
        )
        inventory.append(
            (
                obj["original_object_id"],
                kind,
                key,
                field,
                cls,
                json.dumps(actual, ensure_ascii=False),
                ",".join(found),
                role,
                guard,
                site,
                count,
                obj["evidence_ref"],
                obj["line"],
            )
        )
    table(
        "registry-objects",
        "object_id kind key_or_name field static_owner default_observation seen_in role enclosing_guard method_pc default_tab_rows historical_source line",
        inventory,
    )
    candidates = load(REPO / "deliverables/r1_1/logs/legacy-candidates.json")
    by_stack = {(r[2], r[3]): r for r in visible}
    stacks = []
    for r in manifest("ORIGINAL_ITEMSTACK_VARIANTS"):
        key = "MFQM:" + r["legacy_registry_name"]
        dmg = int(r["old_damage"])
        now = by_stack.get((key, dmg))
        resource = candidates.get(f"{key}#{dmg}", {})
        stacks.append(
            (
                r["original_stack_id"],
                r["original_object_id"],
                key,
                dmg,
                now[0] if now else "",
                now[1] if now else "",
                resource.get("key", ""),
                resource.get("name", ""),
                resource.get("icon", ""),
                json.dumps(resource.get("faces", [])),
                resource.get("render_type", ""),
                r["creative_visibility"],
                r["evidence_ref"],
            )
        )
    table(
        "metadata-stacks",
        "stack_id object_id registry damage observed_tab position candidate_loc_key candidate_name item_icon face_icons render_type historical_visibility source",
        stacks,
    )
    table(
        "creative-order",
        "run tab position registry damage loc_key display count nbt",
        [(m, *r) for m in MODES for r in obs[m].get("creative", [])],
    )
    table(
        "spawn-eggs",
        "run global_id entity primary_rgb secondary_rgb",
        [(m, *r) for m in MODES for r in obs[m]["eggs"]],
    )
    # Preserve object class hierarchy, including classes with no instance observed in our captures.
    classes = {
        r["owner"]: r["super"] for r in c.execute("select owner,super from class")
    }
    candidates = []
    for owner in sorted(classes):
        path = [owner]
        while path[-1] in classes:
            path.append(classes[path[-1]])
        keys = [
            r[0]
            for k in ("blocks", "items", "entities", "tiles")
            for r in default[k]
            if r[1] == owner.replace("/", ".")
        ]
        if not keys and not any(
            p.startswith(
                (
                    "net/minecraft/block/",
                    "net/minecraft/item/",
                    "net/minecraft/entity/",
                    "net/minecraft/tileentity/",
                    "net/minecraftforge/fluids/",
                )
            )
            for p in path
        ):
            continue
        candidates.append(
            (
                owner,
                ">".join(path[1:]),
                "|".join(map(str, keys)),
                "OBSERVED_INSTANCE" if keys else "NO_INSTANCE_IN_SCANNED_REGISTRIES",
            )
        )
    table(
        "object-classes",
        "owner super_chain default_block_item_entity_tile_keys observation",
        candidates,
    )
    table(
        "object-fields",
        "field type default_value",
        obs["server-detail-default"]["objectFields"],
    )
    table(
        "spawn-pools",
        "biome_id type entity weight min max",
        obs["server-detail-default"]["spawnPools"],
    )
    summary = {m: {k: len(v) for k, v in d.items()} for m, d in obs.items()}
    (OUT / "run-counts.json").write_text(json.dumps(summary, indent=2) + "\n")


if __name__ == "__main__":
    generate(database())
