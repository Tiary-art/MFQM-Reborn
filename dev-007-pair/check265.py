"""Read-only preflight for a Windows Forge 1.20.1 mods folder. No JAR execution."""
import hashlib
from pathlib import Path
import re
import sys
from zipfile import BadZipFile, ZipFile

KNOWN = {
    'yes_steve_model': '25b5e902b96f4c298690208f8b433cbc31737c23f87590354dbd86f00207bc8f',
    'touhou_little_maid': '8c341567e57aa3c006f9fa85c7a5e3bc36a53b1cca4e3538c3db705eeeea1bbc',
}
PAIR = {'pair/Pair.class', 'pair/Atlas.class', 'dev007/MaidCoat.class', 'pose7.js'}
JVM = ('-Ddev004.coat=true -Ddev007.ysm=true -Ddev007.maid=true '
       '-Ddev007.skins=true -Ddev007.ysmTrace=true -Ddev007.trace=false')


def check(folder):
    counts = dict.fromkeys([*KNOWN, 'mfqm'], 0)
    if not folder.is_dir():
        print('FAIL: 请指定实例的 mods 文件夹')
        return False
    ok = True
    for path in folder.iterdir():
        if path.suffix.lower() != '.jar' or not path.is_file():
            continue
        try:
            with ZipFile(path) as z:
                if 'META-INF/mods.toml' not in z.namelist():
                    continue
                toml = z.read('META-INF/mods.toml').decode('utf-8-sig')
                # Only the mod declarations, never [[dependencies.*]].
                for section in re.split(r'(?m)^\s*\[\[mods\]\]', toml)[1:]:
                    header = re.split(r'(?m)^\s*\[', section, 1)[0]
                    match = re.search(r'''(?m)^\s*modId\s*=\s*["']([^"']+)["']''', header)
                    if not match or match[1] not in counts:
                        continue
                    key = match[1]
                    counts[key] += 1
                    if key == 'mfqm':
                        valid = PAIR.issubset(z.namelist())
                    else:
                        valid = hashlib.sha256(path.read_bytes()).hexdigest() == KNOWN[key]
                    print(key, '匹配' if valid else '与目标包不符', path.name)
                    ok &= valid
        except (BadZipFile, UnicodeError, OSError, RuntimeError):
            print('无法检查', path.name)
            ok = False
    for key, count in counts.items():
        if count != 1:
            print(key, '需要 1 份，发现', count)
            ok = False
    if ok:
        print('三包静态检查通过，游戏内联动仍需实测。替换原污渍与 dev007 参数后重启')
        print(JVM)
    return ok


if __name__ == '__main__':
    if len(sys.argv) != 2:
        sys.exit('python check265.py "D:\\Minecraft\\mods"')
    sys.exit(0 if check(Path(sys.argv[1])) else 1)
