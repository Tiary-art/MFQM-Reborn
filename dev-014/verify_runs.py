"""Read only dedicated test logs. Spawn-area generation is included in eligible counts."""
import csv,gzip,re
from pathlib import Path
from collections import Counter
root=Path(__file__).parent
def read(name):
    with gzip.open(root/'logs'/(name+'.log.gz'),'rt') as f:return f.read()
def placed(text):return sorted(re.findall(r'PIT14 placed (.*)',text))
def section(text):return re.findall('SCAN14 section (.*)',text)
def report():
    with open(root/'runs.csv','w',encoding='utf-8-sig',newline='') as f:
        w=csv.writer(f,lineterminator='\n')
        w.writerow('批次 种子 预筛坐标数 定向请求数 锚点合格区块 抽中区块 成功组数 子坑数 安全跳过及原因 探索毫秒 启动秒'.split())
        for name in ['a','b','c','d','repeat','reload','off']:
            s=read(name)
            seed,n,m,h,t=re.search(r'SCAN14 done seed=(-?\d+) candidates=(\d+) requested=(\d+) found=(\d+) ms=(\d+)',s).groups()
            gate=re.findall(r'PIT14 eligible .* gate=(true|false)',s)
            skips=Counter(re.findall(r'PIT14 skip .* (\w+)',s))
            owners={r.split('owner=')[1] for r in placed(s)}
            assert 'All dimensions are saved' in s
            w.writerow([name,seed,n,m,len(gate),gate.count('true'),len(owners),len(placed(s)),dict(skips),t,re.search(r'Done \(([.0-9]+)s',s)[1]])
    base,repeat,reload,off=map(read,['c','repeat','reload','off'])
    assert placed(base)==placed(repeat) and len(placed(base))==4
    assert 'PIT14' not in off and not placed(reload)
    assert 'marker=Block{minecraft:gold_block}' in reload
    expected=section(repeat)
    assert len(expected)==47 and expected[1]=="5 |"+" "*49+"|"
    expected[1]="5 |"+" "*24+"."+" "*24+"|"
    assert expected==section(reload), "unexpected change beyond saved marker"
    assert section(repeat)!=section(off)
    assert section(repeat)[13].split("|")[1][24]=="1" and section(off)[13].split("|")[1][24]=="#"
    assert not any(set(row.split("|")[1]) & set("01") for row in section(off))
    for key,log in [('on',repeat),('off',off)]:
        (root/(key+'.txt')).write_text('\n'.join(section(log))+'\n')
    print('rebuild, save/reload, off control passed')
if __name__=='__main__':report()
