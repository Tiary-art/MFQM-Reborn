"""Index private evidence. Public indexes contain locators; original text stays in local SQLite."""

import argparse
import csv
import gzip
from hashlib import sha256
from html.parser import HTMLParser
import io
import json
from pathlib import Path
import re
import sqlite3
import tempfile
import xml.etree.ElementTree as ET
from zipfile import ZipFile

import mwparserfromhell

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT.parent / "ora-001"


def digest(data):
    return sha256(data).hexdigest()


def write(name, header, rows):
    with (ROOT / "ledger" / name).open("w", newline="", encoding="utf-8") as out:
        writer = csv.writer(out, lineterminator="\n")
        writer.writerow(header)
        writer.writerows(rows)


class Directory(HTMLParser):
    def __init__(self):
        super().__init__()
        self.active = False
        self.redirect = False
        self.titles = set()

    def handle_starttag(self, tag, attrs):
        a = dict(attrs)
        if tag == "ul" and "mw-allpages-chunk" in a.get("class", "").split():
            self.active = True
        if self.active and tag == "li":
            self.redirect = "allpagesredirect" in a.get("class", "").split()
        if self.active and tag == "a" and not self.redirect:
            self.titles.add(a["title"])

    def handle_endtag(self, tag):
        if tag == "ul":
            self.active = False


def main(starter, jar):
    pin = json.loads((BASE / "ledger/provenance.json").read_text())["input"]["sha256"]
    assert digest(jar.read_bytes()) == pin
    sources = []
    pages = []
    fields = []
    blocks = []
    with ZipFile(starter) as outer, ZipFile(jar) as archive, ZipFile(
        BASE / "ledger/source-and-disassembly.zip"
    ) as base:
        sources.append(
            (
                "PKG",
                "PRIVATE_STARTER",
                starter.name,
                digest(starter.read_bytes()),
                "LOCAL_ONLY",
            )
        )
        for line in outer.read("SHA256SUMS").decode().splitlines():
            expected, name = line.split(None, 1)
            data = outer.read(name)
            assert digest(data) == expected
        for i, name in enumerate(sorted(outer.namelist()), 1):
            data = outer.read(name)
            status = "HASHED"
            if "evidence/bytecode/" in name:
                owner = "MoreFunQuicksandMod/main/" + Path(name).stem.replace(".", "/")
                assert (
                    data.decode().splitlines()
                    == base.read("private/javap/" + owner + ".txt")
                    .decode()
                    .splitlines()
                )
                status = "ALL_LINES_MATCH_ORA001;class_sha256=" + digest(
                    archive.read(owner + ".class")
                )
            sources.append((f"S{i:02}", "STARTER_ENTRY", name, digest(data), status))
        with ZipFile(io.BytesIO(outer.read("WIKI_REFERENCE.zip"))) as wiki:
            members = {Path(n).name: wiki.read(n) for n in wiki.namelist()}
            for i, (n, data) in enumerate(sorted(members.items()), 1):
                sources.append(
                    (f"WREF{i:02}", "WIKI_PACKAGE", n, digest(data), "LOCAL_ONLY")
                )
            prior = {
                r["revision_id"]: r for r in json.loads(members["WIKI_INDEX.json"])
            }
            directory = Directory()
            directory.feed(
                next(b for n, b in members.items() if n.endswith(".html")).decode()
            )
            typed_fields = []
            for name in ("MATERIAL_PROPERTIES.csv", "BLOCK_PROPERTIES.csv"):
                for r in csv.DictReader(io.StringIO(members[name].decode("utf-8-sig"))):
                    assert prior[r["revision_id"]]["title"] == r["title"]
                    typed_fields.extend(
                        (r["revision_id"], name, k, v)
                        for k, v in r.items()
                        if k not in ("title", "revision_id")
                    )
            private = ROOT / "private"
            private.mkdir(exist_ok=True)
            with tempfile.TemporaryDirectory(dir=private) as tmp:
                out = Path(tmp) / "wiki.sqlite"
                db = sqlite3.connect(out)
                db.executescript(
                    """CREATE TABLE page(key PRIMARY KEY,title,raw,source);
                  CREATE TABLE field(key PRIMARY KEY,page,template,field,value);
                  CREATE TABLE passage(key PRIMARY KEY,page,start,end,raw);
                  CREATE TABLE imported_property(revision,source,field,value);"""
                )
                db.executemany(
                    "INSERT INTO imported_property VALUES(?,?,?,?)", typed_fields
                )
                for name, raw in sorted(members.items()):
                    if not name.endswith(".xml"):
                        continue
                    assert raw == outer.read("evidence/" + name)
                    for p in ET.fromstring(raw).findall("{*}page"):
                        pid = p.findtext("{*}id")
                        title = p.findtext("{*}title")
                        ns = int(p.findtext("{*}ns"))
                        for rev in p.findall("{*}revision"):
                            rid = rev.findtext("{*}id")
                            text = rev.findtext("{*}text", "")
                            key = f"W-{pid}-{rid}"
                            assert (
                                prior[rid]["wikitext"] == text
                                and prior[rid]["page_id"] == pid
                            )
                            db.execute(
                                "INSERT INTO page VALUES(?,?,?,?)",
                                (key, title, text, name),
                            )
                            state = (
                                "EMPTY"
                                if not text.strip()
                                else (
                                    "WIP_MARKER"
                                    if re.search(
                                        r"work in progress|\bWIP\b|under construction",
                                        text,
                                        re.I,
                                    )
                                    else "TEXT"
                                )
                            )
                            pages.append(
                                (
                                    key,
                                    ns,
                                    title,
                                    pid,
                                    rid,
                                    rev.findtext("{*}timestamp"),
                                    name,
                                    state,
                                    digest(text.encode()),
                                    f"https://more-fun-quicksand-mod.fandom.com/wiki/Special:PermanentLink/{rid}",
                                )
                            )
                            for j, t in enumerate(
                                mwparserfromhell.parse(text).filter_templates(
                                    recursive=True
                                ),
                                1,
                            ):
                                for k, v in enumerate(t.params, 1):
                                    fid = f"{key}-T{j}F{k}"
                                    template = str(t.name).strip()
                                    field = str(v.name).strip()
                                    value = str(v.value)
                                    db.execute(
                                        "INSERT INTO field VALUES(?,?,?,?,?)",
                                        (fid, key, template, field, value),
                                    )
                                    fields.append(
                                        (
                                            fid,
                                            key,
                                            template,
                                            field,
                                            len(value),
                                            digest(value.encode()),
                                        )
                                    )
                            # Retain section labels and exact source spans. A blank line or heading ends a passage.
                            start = 0
                            section = ""
                            acc = []

                            def flush():
                                if acc:
                                    body = "\n".join(acc)
                                    end = start + len(acc) - 1
                                    ref = f"{key}-L{start}-{end}"
                                    db.execute(
                                        "INSERT INTO passage VALUES(?,?,?,?,?)",
                                        (ref, key, start, end, body),
                                    )
                                    blocks.append(
                                        (
                                            ref,
                                            key,
                                            section,
                                            start,
                                            end,
                                            digest(body.encode()),
                                        )
                                    )
                                    acc.clear()

                            for line_no, line in enumerate(text.splitlines(), 1):
                                head = re.fullmatch(
                                    r"\s*(={2,6})\s*(.*?)\s*\1\s*", line
                                )
                                if not line.strip() or head:
                                    flush()
                                if head:
                                    section = head[2]
                                if line.strip():
                                    if not acc:
                                        start = line_no
                                    acc.append(line)
                                if head:
                                    flush()
                            flush()
                db.commit()
                db.close()
                out.replace(private / "wiki.sqlite")
            assert len(pages) == len(prior) == 40
            assert directory.titles == {r[2] for r in pages if r[1] == 0}
            prop_rows = [
                (r, n, k, v)
                for r, n, k, v in typed_fields
                if k
                in (
                    "danger_level",
                    "thickness",
                    "viscosity",
                    "suction_power",
                    "solidity",
                    "floating",
                    "dirty",
                    "bubbling",
                )
            ]
            write(
                "wiki-material-fields.csv",
                ["revision", "source_csv", "wiki_field", "original_value"],
                prop_rows,
            )
    write(
        "sources.csv",
        ["evidence_id", "kind", "locator", "sha256", "verification"],
        sources,
    )
    write(
        "wiki-pages.csv",
        [
            "page_key",
            "namespace",
            "title",
            "page_id",
            "revision",
            "timestamp",
            "xml",
            "state",
            "text_sha256",
            "public_permalink",
        ],
        pages,
    )
    write(
        "wiki-fields.csv",
        ["field_key", "page", "template", "field", "raw_chars", "raw_value_sha256"],
        fields,
    )
    write(
        "wiki-passages.csv",
        ["passage_key", "page", "section", "start_line", "end_line", "passage_sha256"],
        blocks,
    )
    print(
        f"Matched all starter checksums, all 13 private disassemblies, both XML copies and all non-redirect directory titles. Pages {len(pages)}, fields {len(fields)}, passages {len(blocks)}."
    )


if __name__ == "__main__":
    p = argparse.ArgumentParser()
    p.add_argument("--starter", required=True, type=Path)
    p.add_argument("--jar", required=True, type=Path)
    a = p.parse_args()
    main(a.starter, a.jar)
