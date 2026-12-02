"""Build R2-A evidence tables from the final Forge run, preserving unknown and untested rows."""
import csv
import re
from pathlib import Path
from variant_resources import ROOT, CAT, families, read, put

DOC = ROOT/"docs/reconstruction/r2a"
LOG = ROOT/"deliverables/r2a/logs"
ORIG = ROOT/"research/task-001/evidence"
MAPPING = ROOT/"reconstruction/mapping"
def table(path, fields, rows):
    with path.open("w",newline="",encoding="utf8") as f:
        w=csv.writer(f,lineterminator="\n")
        w.writerow(fields.split("|"))
        w.writerows(rows)

def dictionaries(path):
    with path.open(encoding="utf8",newline="") as f:return list(csv.DictReader(f))

def sync(path,rows):
    with path.open("w",newline="",encoding="utf8") as f:
        w=csv.DictWriter(f,fieldnames=rows[0],lineterminator="\n")
        w.writeheader()
        w.writerows(rows)

def generate():
    samples=[r for r in read(CAT/"r1_content.json") if r["mode"]=="sample"]
    blocks=read(CAT/"legacy_block_catalog.json")
    bylegacy={b["legacy_id"]:b for b in blocks}
    visible={(r["registry"],r["damage"]):r for r in read(ROOT/"deliverables/r1_1/logs/legacy-visible.json")}
    log=(LOG/"final-gametests.log").read_text()
    assert "All 47 required tests passed" in log
    placed=dict(re.findall(r"R2A_PLACE (\w+) state=(.*?) normal=",log))
    normal=dict(re.findall(r"R2A_PLACE (\w+) state=.*? normal=(.*?) silk=",log))
    silk=dict(re.findall(r"R2A_PLACE (\w+) state=.*? silk=([^\n]+)",log))
    solid=set(re.findall(r"R2A_SOLID_BUCKET (\w+)",log))
    fluids=set(re.findall(r"R2A_FLUID (\w+)",log))
    assert len(samples)==80 and len(placed)==55 and len(solid)==3 and len(fluids)==13
    audit=[];maps=[];lookup={}
    ingredients={"bucket_of_chocolate_powder":"1214–1216","wax_piece":"1278","cable":"1263–1267","grappling_hook_broken":"1267"}
    for r in samples:
        i,old,damage,owner=r["id"],r["legacy"],r["damage"],r["owner"]
        vis=visible.get(("MFQM:"+old,damage))
        evidence="research/task-001/evidence/"+r["ref"]
        if (ORIG/(owner+".analysis.txt")).is_file(): evidence+="; research/task-001/evidence/"+owner+".analysis.txt"
        v="mfqm:"+i
        if i in placed:
            fam=bylegacy[old]["id"]
            klass,kind,status="LegacyVariants.Sample","PLACEABLE_BLOCK_VARIANT","PASS useOn / NBT codec / silk loot"
            evidence+="; "+bylegacy[old]["evidence"]
            world=placed[i]
            maps.append([v,old,damage,"mfqm:"+fam,world,"0 unless saved property; existing item ID and custom NBT retained",normal[i],silk[i],"four yaw values" if fam=="wax_wood" else "one placement", "logs/final-gametests.log R2A_PLACE "+i])
            lookup[v]=(world,fam,owner)
        elif i in solid:
            kind,klass,status="PLACEABLE_SPECIAL_ITEM","SolidMaterialBucket","PASS survival placement / empty return"
            world="minecraft:sand" if i=="bucket_of_sand" else "mfqm:brown_clay[variant="+str(int(i=="mineral_clay_bucket"))+"]"
        else:
            kind="USEABLE_NON_BLOCK_ITEM"
            klass,status,world="RestoredItems.DisplaySample","NOT_IMPLEMENTED","no ItemBlock"
            if i in ingredients:
                kind="USEABLE_NON_BLOCK_ITEM"; world="crafting or furnace ingredient; no world block"
                evidence+="; MFQM.analysis.txt:"+ingredients[i]
        audit.append([v,kind,owner,old,damage,str(vis["tab"])+"/"+str(vis["position"]) if vis else "not seen in default configuration",evidence,world,klass,status,"ID retained; special behavior partial","logs/final-gametests.log" if i in placed or i in solid else "MEC-08"])
    table(DOC/"R2A_PLACEABILITY_AUDIT.csv","item|category|original_owner|original_registry|damage|original_visible_tab_position|evidence|world_state|modern_class|result|compatibility|test",audit)
    table(DOC/"R2A_VARIANT_MAPPING.csv","item|old_registry|damage|world_block|observed_state|migration|normal_observed_single_roll|silk_observed|placement_context|test",maps)
    steps=set(re.findall(r"R2A_STEP (\w+) cycles=100",(LOG/"extended-gametests.log").read_text()))
    reloads=set(re.findall(r"R2A_STORED action=refill item=(\w+)",(LOG/"disk-read.log").read_text()))
    chains=[];matrix=[]
    spread_log = "deliverables/r2a/logs/water-spread/build-gametests.log"
    current = (ROOT/spread_log).read_text()
    assert "All 49 required tests passed" in current
    fluids = set(re.findall(r"R2A_FLUID (\w+)", current))
    observed = re.findall(r"SPREAD_COMPARE fluid=(\S+) direction=(\S+) rule=(\S+) before=(\S+) "
                          r"after=(\S+) drops=(\d+) machine_marker_preserved=(\S+)", current)
    cases = {(rule, before) for _, _, rule, before, *_ in observed}
    expected = {(family, direction, rule, before) for family in {"minecraft:water", *("mfqm:"+i for i in fluids)}
                for direction in ("east", "down") for rule, before in cases}
    assert len(fluids) == 13 and len(cases) == 26 and len(observed) == len(expected)
    assert {row[:4] for row in observed} == expected
    safety = [[*row, "PASS", spread_log] for row in observed]
    for b in blocks:
        if not b["fluid"]:continue
        i=b["id"];assert i in fluids
        prefix="mfqm:"+i
        ev=spread_log+" R2A_FLUID "+i
        orig="research/task-001/evidence/"+b["evidence_file"]
        for entry,policy in [
            ("scheduled fluid tick / getNewLiquid","only current registered liquid block; own-state change or decay requires unmodified event result"),
            ("natural spread / canSpreadTo / spreadTo","Forge FlowingFluid face + replacement + container rules; protect persistent data, sinking structures, tagged structures and occupied liquids; event recheck; vanilla drops and updates"),
            ("MaterialBucket.use / emptyContents","Fluid.ANY; player permissions on click and destination; server recheck"),
            ("MaterialFluidItem.placeBlock","creative block form routes to the same write policy"),
            ("LiquidBlock.pickupBlock","vanilla bucket pickup of own source; empty bucket hook / Forge player use"),
            ("MaterialLiquid.entityInside / FluidType","contact damage / transport parameters; neither writes target blocks")]:
            chains.append([prefix,orig,"mfqm:flowing_"+i,prefix+"_bucket","20 ticks / slope 2 / loss 2, modern",entry,policy,"server authoritative; defer edge 80 ticks","MODERN_SAFETY_DEVIATION",ev])
        for name,expected,test in [
            ("air / survival upgrade of spread flow","real spread, right click own flow -> source and empty bucket","PASS"),
            ("same source / survival","refuse; held full bucket retained","PASS"),
            ("pickup and refill / creative","empty bucket collects source; creative retains filled bucket","PASS"),
            ("foreign liquid, water, lava, waterlogged, fixture machine","occupied destination denied through emptyContents","PASS"),
            ("Forge veto and subsequent allowed spread","target stays air when cancelled, fills after veto lifted","PASS"),
            ("out-of-height / unloaded target","deny without loading absent far chunk","PASS"),
            ("double source / step","two initial sources; falling flow; bounded short-range queue","PASS" if i in steps else "NOT_RUN"),
            ("long duration heap profile","bounded memory under sustained load","NOT_RUN"),
            ("post-reload bucket upgrade","restored neighbor upgraded to own source with survival bucket","PASS" if i in reloads else "NOT_RUN"),
            ("post-reload repeat all bucket clicks","same behavior across save restart for each family","NOT_RUN")]:
            matrix.append([prefix,name,expected,test,"old per-family cross-fluid gameplay UNKNOWN","MODERN_INTENTIONAL_FIX",("deliverables/r2a/logs/extended-gametests.log" if name.startswith("double source") else "deliverables/r2a/logs/disk-read.log" if name=="post-reload bucket upgrade" else ev) if test=="PASS" else ""])
    table(DOC/"R2A_FLUID_WRITE_AUDIT.csv","source|legacy_class_evidence|flowing|bucket|transport|entry|target_policy|authority_boundary|classification|evidence",chains)
    table(DOC/"R2A_FLUID_REPLACE_MATRIX.csv","family|scenario|expected|result|ORIGINAL_BEHAVIOR|modern_policy|evidence",matrix)
    table(DOC/"R2A_WORLD_SAFETY_RESULTS.csv","family|direction|rule|before|after|item_drop_count|block_entity_nbt_preserved|result|evidence",safety)
    rows=dictionaries(MAPPING/"CONTENT_PARITY_MATRIX.csv")
    for row in rows:
        if row["modern_registry_id"] in lookup:
            row.update(behavior_parity="PARTIAL: placed/codec/silk verified R2-A",modern_variant_encoding=lookup[row["modern_registry_id"]][0],
                       next_action="MEC-03/07/10; docs/reconstruction/r2a/R2A_VARIANT_MAPPING.csv",last_verified="RECON-R2A")
    sync(MAPPING/"CONTENT_PARITY_MATRIX.csv",rows)
    rows=dictionaries(MAPPING/"RESTORATION_MATRIX.csv")
    owners={o for _,_,o in lookup.values()}
    for row in rows:
        if row["original_kind"]=="CLASS" and Path(row["original_path"]).stem in owners:
            row.update(behavior_status="PARTIAL: R2-A variant placement and loot",next_action="MEC-03/07/10; docs/reconstruction/r2a/R2A_VARIANT_MAPPING.csv",last_verified="RECON-R2A")
    sync(MAPPING/"RESTORATION_MATRIX.csv",rows)
    put(ROOT/"reconstruction/checks/R2A_COVERAGE.json",dict(sample_denominator=80,placeable_variants=55,original_world_families=10,
        observed_variant_useOn=len(placed),solid_bucket_tests=len(solid),remaining_nonblock_samples=22,
        fluid_denominator=13,cross_mod_fixture_families=len(fluids),cases_per_direction=len(cases),directions=2,water_control_observations=len(cases)*2,observed_spread_cases=len(observed),
        long_run_memory="NOT_RUN",windows="NOT_RUN",complete_original_mechanism_count="UNKNOWN"))
if __name__=="__main__":generate()
