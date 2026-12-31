"""Private visible models. Sprite names and inventory dispatch come from the 1.7.10 runtime export."""
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
SIDES = ("down", "up", "north", "south", "west", "east")
VANILLA = {"waterlily": "lily_pad", "tallgrass": "grass", "sandstone_normal": "sandstone",
           "sandstone_bottom": "sandstone_bottom", "sandstone_top": "sandstone_top"}
# R1 did not restore these default-state faces. State-specific models of other blocks are retained.
CUBES = {"wax", "wet_peat", "mire", "hardened_clay", "sinking_clay", "gas", "lure_block", "sandstone_trap"}

def overlay(archive, output):
    def bind(name):
        if not name.startswith("morefunquicksandmod:"):
            return "minecraft:block/" + VANILLA[name]
        leaf = name.split(":", 1)[1]
        source = "assets/morefunquicksandmod/textures/blocks/" + leaf + ".png"
        sprite = "block/original/" + leaf.lower()
        path = "assets/mfqm/textures/" + sprite + ".png"
        output[path] = archive.read(source)
        # The existing R1 importer adapts the mucus flowing sidecar to 19 original strips.
        if source + ".mcmeta" in archive.NameToInfo and path + ".mcmeta" not in output:
            output[path + ".mcmeta"] = archive.read(source + ".mcmeta")
        return "mfqm:" + sprite

    def put(path, doc):
        output["assets/mfqm/models/" + path + ".json"] = (json.dumps(doc, indent=2) + "\n").encode()

    def faces(row, bounds=None):
        textures = {key: bind(sprite) for key, sprite in zip(SIDES, row["faces"])}
        textures["particle"] = textures["north"]
        if bounds is None:
            return {"parent": "minecraft:block/cube", "textures": textures}
        return {"parent": "minecraft:block/block", "textures": textures, "elements": [
            {"from": [0, bounds[0], 0], "to": [16, bounds[1], 16],
             "faces": {key: {"texture": "#" + key} for key in SIDES}}]}

    oracle = json.loads((ROOT / "deliverables/r1_1/logs/legacy-candidates.json").read_text(encoding="utf-8"))
    catalog = json.loads((ROOT / "forge-1.20.1/src/main/resources/data/mfqm/legacy_block_catalog.json").read_text(encoding="utf-8"))
    for spec in catalog:
        ident = spec["id"]
        row = oracle["MFQM:" + spec["legacy_id"] + "#0"]
        if ident == "moor_grass":
            # Keep the shipped 11-row vanilla grass UVs for both item and world.
            for kind in ("block", "item"):
                path = f"assets/mfqm/models/{kind}/moor_grass.json"
                output[path] = (ROOT / "forge-1.20.1/src/main/resources" / path).read_bytes()
            continue
        if ident in CUBES:
            model = faces(row)
            if ident == "gas":
                model["render_type"] = "minecraft:translucent"
            put("block/" + ident, model)
            put("item/" + ident, {"parent": "mfqm:block/" + ident})
        if not row["inventory_3d"]:
            tex = bind(row["icon"])
            put("item/" + ident, {"parent": "minecraft:item/generated", "textures": {"layer0": tex}})
            if ident == "tendrils":
                parent = "cross"
                put("block/" + ident, {"parent": "minecraft:block/" + parent, "textures": {"cross": tex}, "render_type": "minecraft:cutout"})
            if ident in {"leaves_pile"}:
                put("block/" + ident, {"parent": "minecraft:block/lily_pad", "textures": {"texture": tex, "particle": tex}, "render_type": "minecraft:cutout"})
        if ident in {"tangle_root_moss", "larvae"}:
            # BlockMoss:102-146 and BlockLarvae:96-108 define separate world/inventory bounds.
            item_bounds = (0, 12.8) if ident == "tangle_root_moss" else (0, 12)
            world_bounds = (-12.8, 0) if ident == "tangle_root_moss" else (0, 12)
            for root,bounds in [("item", item_bounds), ("block", world_bounds)]:
                put(root + "/" + ident, dict(faces(row, bounds), render_type="minecraft:cutout"))
        if ident == "blossom_slab":
            # BlockBlossomSlab:129-144 maps metadata 0 to the upper half in the world.
            put("block/blossom_slab_top", faces(row, (8, 16)))
            put("block/blossom_slab", faces(oracle["MFQM:BlossomBlockSlab#1"], (0, 8)))
            put("block/blossom_slab_double", faces(row))
