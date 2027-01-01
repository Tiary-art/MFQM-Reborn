import csv, json, zipfile, struct, sys, collections

z = zipfile.ZipFile(sys.argv[1])
rows = []
for f in sorted(z.namelist()):
    if not f.endswith("/maid_model.json"):
        continue
    for entry in json.loads(z.read(f))["model_list"]:
        id = entry["model_id"]
        ns, path = id.split(":")
        png = f.rsplit("/", 2)[0] + f"/{ns}/textures/entity/{path}.png"
        size = (
            struct.unpack(">II", z.read(png)[16:24]) if png in z.namelist() else (0, 0)
        )
        status = (
            "GECKO_SKIP"
            if entry.get("is_gecko")
            else "CANDIDATE" if min(size) > 0 else "NO_MATCH"
        )
        rows.append([id, *size, status])
print(collections.Counter(tuple(r[1:]) for r in rows))
assert len(rows) == 234
with open("skins.csv", "w") as f:
    w = csv.writer(f, lineterminator="\n")
    w.writerow(["model", "width", "height", "static"])
    w.writerows(rows)
