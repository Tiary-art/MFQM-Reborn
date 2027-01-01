"""Reuse ORA-D client fixture, replacing only pool layout and controls."""

from pathlib import Path
import tempfile

repo = Path(__file__).resolve().parents[1]
runner = repo / "research/ora-master-001-b/lab/run.py"
with tempfile.TemporaryDirectory() as w:
    root = Path(w)
    (root / "lab").mkdir()
    s = (
        (repo / "research/ora-master-001-d/client/lab/RegistryProbe.java")
        .read_text()
        .replace("450", "2160")
        .replace("ora-d", "r5-test")
    )
    source = (
        s[: s.index("    if (++n")]
        + """
    int u=n++%180, index=(n-1)/180%6;
    if(n==1){
      x=(int)Math.floor((Double)get(p,"field_70165_t"));
      z=(int)Math.floor((Double)get(p,"field_70161_v"));
      System.out.println("R5 origin "+x+" "+z);
    }
    if(u==0){
      Object q=Class.forName("MoreFunQuicksandMod.main.MFQM").getField(new String[]{"QuicksandBlock","BogBlock","SandBlock"}[index/2]).get(null);
      Object obs=mc("init.Blocks").getField("field_150343_Z").get(null);
      Object air=mc("init.Blocks").getField("field_150350_a").get(null);
      for(int i=-2;i<=2;i++)for(int j=-2;j<=6;j++)for(int h=-1;h<=3;h++)
        call(w,"func_147465_d",sig(int.class,int.class,int.class,mc("block.Block"),int.class,int.class),
          x+i,y+h,z+j,h<0||Math.abs(i)==2||j==-2||j==6?obs:h<=index%2?q:air,0,2);
    }
    if(u==10)call(p,"func_70634_a",sig(double.class,double.class,double.class),x+.5,150.01,z+.5);
    p.getClass().getField("field_70177_z").setFloat(p,0);
"""
        + s[s.index('    sample("server"') :]
    )
    source = (
        source[: source.index("    input =")]
        + """
    p.getClass().getField("field_70177_z").setFloat(p,0);
    input=(mark-1)%180>=30 && (Double)get(p,"field_70161_v")<z+1.5?"forward":"stop";
"""
        + source[source.index("    for (String key") :]
    )
    import os

    if os.getenv("R5_RESET") == "1":
        source = source.replace("150.01", "150.0").replace(
            "    if(u==0){",
            """    if(u==0)for(int i=-1;i<=1;i++)for(int j=-1;j<=5;j++)for(int h=0;h<=2;h++)
        call(w,"func_147468_f",sig(int.class,int.class,int.class),x+i,y+h,z+j);
    if(u==3){""",
        )
    if os.getenv("R5_SHORT") == "1":
        assert os.getenv("R5_RESET") == "1"
        source = (
            source.replace("2160", "1200")
            .replace("%180", "%300")
            .replace("/180%6", "/300%2")
            .replace(">=30", ">=60")
            .replace("z+1.5", "z+.75")
        )
    (root / "lab/RegistryProbe.java").write_text(source)
    code = runner.read_text().replace(
        'BASE = ROOT.parent / "ora-001"',
        'BASE = ROOT.parent / "ora-001"\nROOT=Path(' + repr(str(root)) + ")",
    )
    code = code.replace("timeout=180", "timeout=390")
    exec(
        compile(code, str(runner), "exec"),
        dict(__file__=str(runner), __name__="__main__"),
    )
