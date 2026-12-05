"""Check an unmodified PixelFilm export against a vanilla 1.20.1 client JAR.

Usage: python verify_scene.py PATH_TO_SCENE VANILLA_CLIENT_JAR
Requires Pillow. Reads local data only; writes the JSON result to stdout.
"""
import argparse
import csv
import hashlib
import io
import json
from pathlib import Path
import zipfile

from PIL import Image

STAGES = ("clean", "right", "lift", "ankle", "knee", "waist", "wash", "out", "reload")


def load(root, stage):
    with (root / (stage + ".csv")).open() as source:
        return {(int(row["u"]), int(row["v"])): int(row["sample"]) for row in csv.DictReader(source)}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("scene", type=Path)
    parser.add_argument("vanilla", type=Path)
    parser.add_argument("--slim", action="store_true", help="use the vanilla three-pixel arm UV net")
    args = parser.parse_args()
    data = {s: load(args.scene, s) for s in STAGES}
    clean = Image.open(args.scene / "clean-derived.png").convert("RGBA")
    with zipfile.ZipFile(args.vanilla) as archive:
        sprite = Image.open(io.BytesIO(archive.read("assets/minecraft/textures/block/mud.png"))).convert("RGBA")
    checks = {}
    details = {}
    for stage in STAGES:
        samples = data[stage]
        skin = Image.open(args.scene / (stage + "-derived.png")).convert("RGBA")
        mask = Image.open(args.scene / (stage + "-mask.png")).convert("RGBA")
        dirty = set(samples)
        pixels = [(u, v) for u in range(64) for v in range(64)]
        wrong_mask = sum((mask.getpixel(uv)[3] != 0) != (uv in dirty) for uv in pixels)
        wrong_clean = sum(skin.getpixel(uv) != clean.getpixel(uv) for uv in pixels if uv not in dirty)
        wrong_alpha = sum(skin.getpixel(uv)[3] != 255 for uv in dirty)
        wrong_material = 0
        for uv, sample in samples.items():
            texel = sample - 1
            expected = sprite.getpixel((texel % 16, (texel // 16) % 16))
            wrong_material += skin.getpixel(uv)[:3] != expected[:3]
        checks[stage + "_pixels"] = not any((wrong_mask, wrong_clean, wrong_alpha, wrong_material))
        details[stage] = dict(dirty=len(dirty), wrong_mask=wrong_mask, wrong_clean=wrong_clean,
                              wrong_alpha=wrong_alpha, wrong_material=wrong_material,
                              rgba_sha256=hashlib.sha256(skin.tobytes()).hexdigest())
    width = 3 if args.slim else 4
    arm_net = {(u, v + offset) for offset in (0, 16) for u in range(40, 40 + 2 * (4 + width))
               for v in range(16, 32) if v >= 20 or 44 <= u < 44 + 2 * width}
    lower_arm = {(u, v + offset) for offset in (0, 16) for u in range(40, 40 + 2 * (4 + width))
                 for v in range(16, 32) if v >= 26 or (v < 20 and 44 + width <= u < 44 + 2 * width)}
    arm = set(data["right"])
    checks.update(clean=not data["clean"], right_arm_only=bool(arm) and arm <= arm_net,
                  right_lower_arm_only=bool(arm) and arm <= lower_arm,
                  lift_keeps_samples=data["right"] == data["lift"],
                  ankle_to_knee_to_waist=all(data[a].items() < data[b].items()
                                             for a, b in (("lift", "ankle"), ("ankle", "knee"), ("knee", "waist"))),
                  partial_wash=bool(data["wash"]) and data["wash"].items() < data["waist"].items(),
                  only_right_arm_washed=(data["waist"].keys() - data["wash"].keys()) <= arm_net,
                  out_reload=data["wash"] == data["out"] == data["reload"])
    print(json.dumps(dict(checks=checks, stages=details,
                          right_outside_arm=len(arm - arm_net), right_outside_forearm=len(arm - lower_arm)),
                     indent=2))
    raise SystemExit(0 if all(checks.values()) else 1)


if __name__ == "__main__":
    main()
