"""Summarize direct field reads separately from candidate functional impacts."""

import re
from collections import defaultdict
from common import *


def build():
    options = rows(OUT / "config-options.csv")
    sites = rows(OUT / "registry-sites.csv")
    links = defaultdict(list)
    for r in rows(OUT / "config-to-method.csv"):
        if r["access"] == "getstatic":
            links[r["key_id"]].append(r)
    results = []
    for opt in options:
        key = opt["key_id"]
        readers = links[key]
        fields = opt["fields"].split(",")
        gates = [
            r
            for r in sites
            if any(
                re.search(r"\b" + f + r"\b", r["enclosing_condition"]) for f in fields
            )
        ]
        methods = {r["method"] for r in readers}
        scopes = set()
        for r in readers:
            if "#preInit(" in r["method"]:
                continue
            scopes.update(r["inherited_systems"].split(","))
        tags = set()
        if opt["category"] == "Terrain Generator" or "16" in scopes:
            tags.add("生成")
        if opt["category"] == "Mobs spawn" or "14" in scopes:
            tags.add("实体")
        if opt["category"] == "Items receipts":
            tags.add("配方")
        if scopes & {"04", "05", "06", "07"}:
            tags.add("运动/受困/伤害候选")
        if scopes & {"09", "10", "11"}:
            tags.add("渲染/效果候选")
        if opt["category"] == "Mods":
            tags.add("联动/世界选择")
        if set(fields) & {"HookAsRider", "QSHandRescue"}:
            tags.add("实体交互")
        for r in gates:
            op = r["target"].split("#")[1].split("(")[0]
            tags.add(op)
        results.append(
            (
                key,
                opt["read_guard"],
                len(methods),
                sum("/client/" in m for m in methods),
                ",".join(sorted(scopes)),
                ",".join(sorted(tags)) or "UNKNOWN",
                "|".join(r["method"] + "@" + r["pc"] for r in gates),
                "EXTERNAL_NOT_LOADED" if opt["file"] != "MFQM.cfg" else "BOTH_READ",
                (
                    "ARRAY_SCOPE"
                    if any(r["precision"] == "ARRAY_FIELD_SHARED" for r in readers)
                    else "FIELD_SCOPE"
                ),
            )
        )
    table(
        "config-impact",
        "key_id read_guard reader_count client_package_readers reader_systems_excluding_preinit impact_candidates guarded_sites side_evidence granularity",
        results,
    )


if __name__ == "__main__":
    build()
