"""Independently compare a P1Film export to the original skin and the actual atlas sprite PNGs.

Usage: python verify_pixels.py SCENE_DIR CLIENT_LOG VANILLA_CLIENT_JAR [PRIVATE_MOD_JAR]
Requires Pillow. Resource-pack tests here reference only vanilla sprites. Private input stays local.
"""
import argparse
import csv
import io
import json
import re
import sys
import zipfile
from functools import lru_cache
from pathlib import Path
from PIL import Image

parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument('scene', type=Path)
parser.add_argument('log', type=Path)
parser.add_argument('archives', type=Path, nargs='+')
parser.add_argument('--clean-skin', type=Path, help='Previously exported clean skin of the same player/model')
args = parser.parse_args()
scene, log, archives = args.scene, args.log, args.archives
sources = [zipfile.ZipFile(p) for p in reversed(archives)]
faces = ('down', 'up', 'north', 'south', 'west', 'east')
bindings = {}
for stage, key, face, sprite, tint in re.findall(
        r'P1_SPRITE stage=(\w+) key=(\d+) face=(\w+) sprite=(\S+) tint=(\w+)', log.read_text()):
    bindings[stage, int(key), faces.index(face)] = sprite, int(tint, 16)

@lru_cache(maxsize=None)
def frame(sprite):
    namespace, name = sprite.split(':')
    path = f'assets/{namespace}/textures/{name}.png'
    for archive in sources:
        if path in archive.namelist():
            pic = Image.open(io.BytesIO(archive.read(path))).convert('RGBA')
            meta = path + '.mcmeta'
            anim = json.loads(archive.read(meta)).get('animation', {}) if meta in archive.namelist() else {}
            width = anim.get('width', min(pic.size) if anim or meta in archive.namelist() else pic.width)
            height = anim.get('height', width if anim or meta in archive.namelist() else pic.height)
            return pic, width, height
    raise FileNotFoundError(path)

base = Image.open(args.clean_skin or scene/'initial-derived.png').convert('RGBA')
results = {}
for table in sorted(scene.glob('*.csv')):
    name = table.stem
    if name == 'initial' and not args.clean_skin and table.stat().st_size > 25:
        raise ValueError('Verification requires a clean starting skin')
    sample = {(int(r['u']), int(r['v'])): int(r['sample']) for r in csv.DictReader(table.open())}
    painted = Image.open(scene/(name+'-derived.png')).convert('RGBA')
    mask = Image.open(scene/(name+'-mask.png')).convert('RGBA')
    counts = dict(clean_rgba=0, dirty_rgb=0, dirty_alpha=0, mask=0)
    stage = 'reloaded' if name=='reloaded' and any(k[0]=='reloaded' for k in bindings) else 'initial'
    for y in range(64):
        for x in range(64):
            uv = x, y
            actual = painted.getpixel(uv)
            counts['mask'] += (mask.getpixel(uv)[3] != 0) != (uv in sample)
            if uv not in sample:
                counts['clean_rgba'] += actual != base.getpixel(uv)
                continue
            value = sample[uv]
            texel = (value & 2047)-1
            sprite, tint = bindings[stage, value>>11, texel>>8]
            pic, w, h = frame(sprite)
            rgb = pic.getpixel(((texel&15)*w//16, ((texel>>4)&15)*h//16))
            expected = tuple(rgb[i]*((tint >> (16-i*8)) & 255)//255 for i in range(3))
            counts['dirty_rgb'] += actual[:3] != expected
            counts['dirty_alpha'] += actual[3] != 255
    results[name] = dict(dirty=len(sample), **counts)
print(json.dumps(results, indent=2))
sys.exit(any(any(n for key,n in row.items() if key!='dirty') for row in results.values()))
