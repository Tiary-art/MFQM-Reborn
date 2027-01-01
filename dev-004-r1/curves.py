"""Self-contained HTML comparison. Render each run on its own elapsed tick axis."""

from pathlib import Path
import csv, json

D = Path(__file__).resolve().parent
series = {}
with (D / "trajectory.csv").open() as f:
    for r in csv.DictReader(f):
        key = " ".join(r[k] for k in ("material", "layers", "side"))
        series.setdefault(key, {}).setdefault(r["run"], []).append(
            [
                int(r["elapsed"]),
                round(float(r["signedTopDepth"]), 6),
                round(-float(r["dy"]), 6) if r["dy"] else None,
            ]
        )
assert len(series) == 30
html = """<!doctype html><html lang="zh-CN"><meta charset=utf-8><title>MFQM · R1 逐刻对照</title>
<style>body{font:16px system-ui;color:#132942;background:#f5f7fb;margin:4vw auto;max-width:950px}select{font:inherit;padding:8px}svg{background:white;width:100%;margin-top:12px}text{font:14px system-ui;fill:#485972}p{line-height:1.6}b{margin-right:22px}</style>
<h1>陷入深度与逐刻位移</h1>
<p>按材料、层数、采样端切换。起点为实际脚底 Y=154 的首帧。深度取 151−脚底 Y，代表相对方块顶面的几何量。负值在顶面上方。各端以自身采样刻对齐，输入、实际液面和网络延迟仍可能不同。</p>
<select id="choice"></select><p id="legend"></p><div id="plots"></div>
<p>上图包含入场，下图仅显示几何深度非负的点。下沉为正，上升为负。点可悬停查看数据。服务端 Y 的跳变不能直接当作客户端画面抖动。用户的 B 版本未知，未画替代线。详见 errors.csv 和 early.csv。</p>
<script>
const series=DATA,colors={A:'#205b98',A2:'#43a1bb',C:'#b95b27',R:'#10764b'};
const menu=document.querySelector('select');
for(let k of Object.keys(series))menu.add(new Option(k,k));
document.querySelector('#legend').innerHTML=Object.entries({A:'原版 1',A2:'原版 2',C:'DEV-004',R:'R1 入射参考'}).map(([k,v])=>'<b style="color:'+colors[k]+'">'+v+'</b>').join('');
function graph(lower){
const group=series[menu.value], all=Object.values(group).flat().filter(([t,d,v])=>!lower||d>=0&&v!==null);
if(!all.length)return '<p>无有效接触样本</p>';
let x=([t,d])=>lower?d:t,y=([t,d,v])=>lower?v:d;
let xmax=Math.max(.01,...all.map(x)),ymin=Math.min(0,...all.map(y)),ymax=Math.max(.001,...all.map(y));
const X=a=>75+a/xmax*810,Y=a=>240-(a-ymin)/(ymax-ymin)*185;
let out='<svg viewBox="0 0 940 290"><text x="24" y="26">'+(lower?'下沉位移（格 / tick）与深度（格）':'相对顶面深度（格）与时间（tick）')+'</text>';
for(let i=0;i<=5;i++){
let a=xmax*i/5,b=ymin+(ymax-ymin)*i/5;
out+='<path stroke="#dee6f1" d="M75 '+Y(b)+'h810 M'+X(a)+' 55v185"/><text x="8" y="'+(Y(b)+4)+'">'+b.toFixed(3)+'</text><text x="'+(X(a)-10)+'" y="265">'+a.toFixed(2)+'</text>';
}
for(let [k,list] of Object.entries(group)){
let prev=null;
for(let p of list){
if(lower&&(p[1]<0||p[2]===null)){prev=null;continue}
const a=X(x(p)),b=Y(y(p));
if(prev&&prev[0]+1===p[0])out+='<path fill="none" stroke="'+colors[k]+'" opacity=".65" d="M'+X(x(prev))+' '+Y(y(prev))+'L'+a+' '+b+'"/>';
out+='<circle r="2.1" cx="'+a+'" cy="'+b+'" fill="'+colors[k]+'"><title>'+k+' tick '+p[0]+' depth '+p[1]+' dyDown '+p[2]+'</title></circle>';prev=p;
}}
return out+'</svg>';
}
menu.onchange=()=>document.querySelector('#plots').innerHTML=graph(false)+graph(true);
menu.onchange();
</script></html>"""
(D / "curves.html").write_text(
    html.replace("DATA", json.dumps(series, separators=(",", ":"))), encoding="utf8"
)
