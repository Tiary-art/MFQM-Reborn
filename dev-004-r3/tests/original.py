"""Patch only ORA-F fixture in a temporary directory. Never edits game classes."""

from pathlib import Path
import sys, tempfile, runpy

repo = Path(__file__).resolve().parents[2]
old = repo / "research/ora-master-001-f"
runner = repo / "research/ora-master-001-b/lab/run.py"
with tempfile.TemporaryDirectory() as w:
    root = Path(w)
    (root / "lab").mkdir()
    source = (old / "bubble/lab/RegistryProbe.java").read_text()
    source = source.replace("int end = 448;", "int end = 1440;").replace(
        "n<315 &&", "false &&"
    )
    source = (
        source[: source.index("    if(n>=45")]
        + """
    if(n>=60 && n<1020 && (n-60)%80==0){
      stage(w,p,new String[]{"QuicksandBlock","BogBlock","MudBlock"}[((n-60)/80)%3],155.0);
      if(n==60 || n==300){
        Object pig=mc("entity.passive.EntityPig").getConstructor(mc("world.World")).newInstance(w);
        call(pig,"func_70107_b",sig(double.class,double.class,double.class),x+1.3,154.,z+.5);
        call(w,"func_72838_d",sig(mc("entity.Entity")),pig);
      }
    }
    if(n==1020)stage(w,p,"QuicksandBlock",148.1);
    """
        + source[source.index('sample("server"') :]
    )
    source = (
        source[: source.index("    if(n>=180")]
        + """
    count(w);
    Object settings=get(c,"field_71474_y");
    for(String f:new String[]{"field_74351_w","field_74314_A","field_74311_E"}){
       int code=(Integer)call(get(settings,f),"func_151463_i",sig());
       int phase=(n-60)%80;
       boolean active=n<1020 && (f.endsWith("w")?phase>=23&&phase<36:f.endsWith("A")?phase>=37&&phase<50:phase>=51&&phase<56);
       mc("client.settings.KeyBinding").getMethod("func_74510_a",int.class,boolean.class).invoke(null,code,active);
    }
    """
        + source[source.index("    Object opt=get(c,") :]
    )
    source = source.replace("view=(n/15)%3;", "view=0;").replace(
        'rows.add(Arrays.asList("bubble",n,frame,',
        'rows.add(Arrays.asList("bubble",n,frame,System.identityHashCode(e),',
    )
    source = (
        source[:-2]
        + """
    @SubscribeEvent public void join(net.minecraftforge.event.entity.EntityJoinWorldEvent evt)throws Exception{
      Object b=get(evt,"entity");
      if(!b.getClass().getName().endsWith(".EntityBubble"))return;
      StringBuilder path=new StringBuilder();
      for(StackTraceElement el:Thread.currentThread().getStackTrace())if(el.getClassName().startsWith("MoreFun"))path.append(el.getMethodName()).append("/").append(el.getLineNumber()).append(" ");
      rows.add(Arrays.asList("join",n,frame,System.identityHashCode(b),path.toString()));
    }
    }
    """
    )
    if "--stick" in sys.argv:
        sys.argv.remove("--stick")
        source = source.replace("int end = 1440;", "int end = 495;")
        source = (
            source[: source.index("    if(n>=60")]
            + """
    if(n>=60 && n<460){
       int i=(n-60)/80;
       String mat=new String[]{"QuicksandBlock","BogBlock","MudBlock","SoftQuicksandBlock","MorassBlock"}[i];
       if((n-60)%80==0)stage(w,p,mat,151.);
       if((n-60)%20==10){
        Object tool=mod().getField("LongStickItem").get(null);
        Object stack=mc("item.ItemStack").getConstructor(mc("item.Item")).newInstance(tool);
        call(p,"func_71034_by",sig());
        Object used=call(tool,"func_77648_a",sig(mc("item.ItemStack"),mc("entity.player.EntityPlayer"),mc("world.World"),int.class,int.class,int.class,int.class,float.class,float.class,float.class),stack,p,w,x+1,y,z,1,.5f,1f,.5f);
        rows.add(Arrays.asList("use",n,frame,mat,used,call(w,"func_72805_g",sig(int.class,int.class,int.class),x+1,y,z)));
       }
    }
    """
            + source[source.index('sample("server"') :]
        )
        source = source.replace("boolean active=n<1020", "boolean active=false")
        if "--mud3" in sys.argv:
            sys.argv.remove("--mud3")
            source = (
                source.replace("int end = 495;", "int end = 192;")
                .replace("n<460", "n<140")
                .replace("int i=(n-60)/80;", "int i=2;")
                .replace(
                    "if((n-60)%20==10){",
                    """
       if((n-60)%20==6){
         call(w,"func_72921_c",sig(int.class,int.class,int.class,int.class,int.class),x+1,y,z,3,2);
       }
       if((n-60)%20==10){""",
                )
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
