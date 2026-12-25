"""Join a fresh read-only JVM inventory to R0 identities. Raw code and assets stay local."""
import argparse
import base64
import csv
import gzip
import hashlib
import io
import json
import re
import sqlite3
import struct
import sys
import zipfile
from collections import Counter,defaultdict
from pathlib import Path
from jawa.cf import ClassFile
from jawa.util.descriptor import method_descriptor
from source_checks import declarations,type_key,risk_vector,constant_match
from classify import SYSTEMS,PATTERNS,dependency,access
from disassemble import ROOT,DIGEST
REPO=ROOT.parents[1]
sys.path.insert(0,str(REPO/"reconstruction/tooling"))
from common import ident,read,write,sha
HARD={"generateAOADimGardencia","generateWLD","generateABC2","generateNether","generateSurface"}
WORLDGEN="MoreFunQuicksandMod/main/CustomWorldGen"
CONVERSIONS=set("i2l i2f i2d i2b i2c i2s l2i l2f l2d f2i f2l f2d d2i d2l d2f".split())
def attributes(c,table):
    return [c.constants.get(a[0]).value if isinstance(a,tuple) else a.name.value for a in table._table]

def annotations(c,table):
    # Decode the declaration annotations including SideOnly enum values and event priority.
    attr=table.find_one(name="RuntimeVisibleAnnotations")
    if attr is None:return {}
    stream=io.BytesIO(attr.info)
    def u2():return int.from_bytes(stream.read(2),"big")
    def cp():return c.constants.get(u2()).value
    def value():
        tag=stream.read(1)
        if tag==b'e':return [cp(),cp()]
        if tag==b'@':return one()
        if tag==b'[':return [value() for _ in range(u2())]
        return cp()
    def one():
        name=cp()
        return name,{cp():value() for _ in range(u2())}
    return dict(one() for _ in range(u2()))

def javap_methods(text,owner):
    result={};head="";row=None;switches={};handlers={};current=None;switch_pc=None
    for line_no,line in enumerate(text.splitlines(),1):
        if line.startswith("  ") and not line.startswith("   "):
            head=line.strip();row=None;current=None;switch_pc=None
        if line.strip().startswith("descriptor: ("):
            desc=line.split("descriptor: ")[1]
            name=head.partition("(")[0].split()[-1]
            name="<clinit>" if head=="static {};" else "<init>" if name==owner.replace("/",".") else name
            current=(name,desc);row=[];result[current]=(line_no,row,head);handlers[current]=[]
        m=re.match(r"^\s*(\d+):\s+([a-z][a-z_0-9]+)(?:\s+(.*))?$",line)
        if row is not None and m:
            row.append((int(m[1]),m[2],(m[3] or "").strip()))
            switch_pc=int(m[1]) if m[2].endswith("switch") else None
        case=re.match(r"^\s*(default|-?\d+):\s*(-?\d+)\s*$",line)
        if case and switch_pc is not None:switches[current,switch_pc,case[1]]=int(case[2])
        h=re.match(r"^\s+(\d+)\s+(\d+)\s+(\d+)\s+(?:Class (\S+)|(any))\s*$",line)
        if h and current:handlers[current].append((int(h[1]),int(h[2]),int(h[3]),h[4] or "ANY"))
    return result,switches,handlers

def outcomes(ins,next_pc):
    op=ins.mnemonic;p=ins.pos;o=ins.operands
    if op=="tableswitch":
        return [("default",p+o[0].value)]+[(str(o[1].value+i),p+a.value) for i,a in enumerate(o[3:])]
    if op=="lookupswitch":return [("default",p+o[1].value)]+[(str(k),p+v) for k,v in sorted(o[0].items())]
    if op.startswith("if"):return [("taken",p+o[0].value),("fallthrough",next_pc)]
    if op in ("goto","goto_w","jsr","jsr_w"):return [("jump",p+o[0].value)]
    if op=="ret":raise ValueError("ret needs subroutine resolution")
    return []

def constant_semantics(ins):
    if len(ins)==1 and ins[0].mnemonic=="return":return "立即返回，无方法体副作用。"
    if len(ins)!=2 or not ins[1].mnemonic.endswith("return"):return None
    op=ins[0].mnemonic
    if op=="aconst_null":return "直接返回 null。"
    if op.startswith(("iconst_","dconst_","lconst_","fconst_")):return "直接返回常量 "+op.split("_")[1].replace("m1","-1")+"。"
    if op in ("bipush","sipush"):return f"直接返回整数常量 {ins[0].operands[0].value}。"
    return None

def load_mappings(path):
    if sha(path.read_bytes())!="83d303a80071582cd07d41b35aa77c178d609a27c69c8472b794636eb50905b0":raise ValueError("MCP mapping differs")
    result={}
    with zipfile.ZipFile(path) as z:
        for name in ("methods.csv","fields.csv"):
            for r in csv.DictReader(io.StringIO(z.read(name).decode("utf-8-sig"))):result[r["searge"]]=r["name"]
    return result

def trace_proof(owner,m,ins):
    if not (owner.endswith("/BlockMorass") and m.name.value=="func_149668_a"):return {}
    f=ROOT/"logs/server-jdi/branch.trace"
    if not f.exists():return {}
    s=f.read_text()
    if "TRACE_COMPLETE" not in s:return {}
    runtime=base64.b64decode(re.search(r"^RUNTIME_BYTES (.+)$",s,re.M)[1])
    raw=m.code._code
    # FML may renumber constant pool indices. Match every other byte, including branch displacements.
    a,b=bytearray(raw),bytearray(runtime)
    if len(a)!=len(b):return {}
    for i in ins:
        if any(getattr(getattr(o,"op_type",None),"name","")=="CONSTANT_INDEX" for o in i.operands):
            n=1 if i.mnemonic=="ldc" else 2
            a[i.pos+1:i.pos+1+n]=b'\0'*n;b[i.pos+1:i.pos+1+n]=b'\0'*n
    if a!=b:return {}
    pcs=list(map(int,re.findall(r"^PC (\d+)$",s,re.M)))
    return set(zip(pcs,pcs[1:]))

def main(jar,mapping):
    assert sha(jar.read_bytes())==DIGEST
    aliases=load_mappings(mapping)
    # Share R0 primary identities and modern links; validate all file/method hashes anew.
    baseline=REPO/"reconstruction"
    old_files={r["path"]:r for r in read(baseline/"manifest/ORIGINAL_JAR_FILES.csv")}
    old_methods={r["member_id"]:r for r in read(baseline/"manifest/ORIGINAL_METHODS.csv")}
    modern={r["original_id"]:r for r in read(baseline/"mapping/RESTORATION_MATRIX.csv")}
    objects=defaultdict(list)
    for r in read(baseline/"manifest/ORIGINAL_REGISTRY_OBJECTS.csv"):
        objects[r["owner"]].append(r["original_object_id"])
    live=defaultdict(list)
    for path in sorted((ROOT/"logs").glob("*/shapes.csv")):
        # Only completed games with all assertions passed count as dynamic evidence.
        driver=path.parent.with_suffix(".driver")
        if not driver.exists() or "PASS " not in driver.read_text():continue
        for v in read(path):
            k=v["declaring_class"].replace(".","/")+"#"+v["method"]+"(Lnet/minecraft/world/World;III)Lnet/minecraft/util/AxisAlignedBB;"
            live[k].append((path.relative_to(ROOT).as_posix(),v["aabb"]))
    cache=ROOT/"private"; out=ROOT/"ledger"; dbfile=cache/"audit.sqlite"
    dbfile.unlink(missing_ok=True);db=sqlite3.connect(dbfile)
    db.executescript((ROOT/"tooling/schema.sql").read_text())
    def add(table,*values):db.execute("INSERT INTO "+table+" VALUES("+",".join("?" for _ in values)+")",values)
    for key,name,_ in SYSTEMS:add("system",key,name)
    seen=set();hard_parts=[];methods_csv=[];classes_csv=[];conflicts=[]
    with zipfile.ZipFile(jar) as z:
        files=[f for f in z.infolist() if not f.is_dir()]
        assert len(files)==len(old_files) and set(old_files)=={f.filename for f in files}
        for f in sorted(files,key=lambda v:v.filename):
            n=f.filename;b=z.read(f);prev=old_files[n];assert sha(b)==prev["sha256"]
            add("file",n,prev["original_file_id"],prev["kind"],len(b),sha(b))
            if not n.endswith(".class"):continue
            c=ClassFile(io.BytesIO(b));owner=c.this.name.value;simple=owner.rsplit("/",1)[-1]
            jp=cache/"javap"/(owner+".txt");src=cache/"cfr"/(owner+".java");srcmap=src.with_suffix(".map")
            jtext=jp.read_text(encoding="utf-8");jt,jswitch,jhandlers=javap_methods(jtext,owner)
            source=src.read_text(encoding="utf-8") if src.exists() else ""
            outputs={"CFR":src,"Procyon":cache/"procyon"/(owner+".java")}
            if owner==WORLDGEN:outputs["Vineflower"]=cache/"vine/CustomWorldGen.java"
            parsed_sources={tool:declarations(path.read_text(encoding="utf-8"),simple) for tool,path in outputs.items() if path.exists()}
            lines=source.splitlines();maps={}
            if srcmap.exists():
                for ln in srcmap.read_text(encoding="utf-8").splitlines():
                    o,nm,d,mapspec=ln.split("\t");assert o==owner
                    maps[nm,d]=[int(v) for v in re.findall(r"\d+=(\d+)",mapspec)]
            add("class",owner,ident("class",owner),n,jp.relative_to(ROOT).as_posix(),src.relative_to(ROOT).as_posix(),c.version.major,c.version.minor,c.super_.name.value,json.dumps([k.name.value for k in c.interfaces]),c.access_flags.value,json.dumps(annotations(c,c.attributes)))
            for cp in c.constants:
                if cp.__class__.__name__=="ConstantClass":
                    t=cp.name.value;add("type_use",owner,None,None,t,dependency(t),"CONSTANT_POOL")
            assert len(jt)==len(c.methods),owner
            quality_counts=Counter()
            for m in c.methods:
                name=m.name.value;desc=m.descriptor.value;symbol=owner+"#"+name+desc
                rid=ident("method",symbol);seen.add(rid);hist=old_methods[rid];old=modern[rid]
                code=m.code;ins=list(code.disassemble()) if code else []
                assert (sha(code._code) if code else "")==hist["code_sha256"]
                jline,jins,decl=jt[name,desc]
                assert [(i.pos,i.mnemonic) for i in ins]==[(pc,op) for pc,op,_ in jins],symbol
                src_lines=maps.get((name,desc),[]);line=min(src_lines) if src_lines else None
                quality="READABLE" if line else "PARTIAL" if source else "FAILED"
                diff="CFR mapped by owner/name/descriptor; no secondary high-level equivalence proof" if line else "No per-method CFR source offset; possible implicit or folded declaration"
                known=owner==WORLDGEN and name in HARD
                if known:
                    quality="PARTIAL";diff="CFR unstructured. Compare Vineflower output and complete javap; control equivalence OPEN"
                    jtlines=jtext.splitlines();end=next((k for k in range(jline,len(jtlines)) if re.match(r"^  \S",jtlines[k])),len(jtlines))
                    hard_parts.append(symbol+"\n"+"\n".join(jtlines[jline-2:end])+"\n")
                # Locate method-local failures, excluding a class-wide missing-library header.
                excerpt="\n".join(lines[max(0,line-2):max(src_lines) if src_lines else 0]) if line else ""
                if 'throw new IllegalStateException("Decompilation failed' in excerpt:quality="FAILED";diff="CFR failed method stub"
                parsed=method_descriptor(desc)
                typed=tuple(type_key(t.name.replace("/",".")+"[]"*t.dimensions) for t in parsed.args)
                observations=[];source_body=""
                for tool,decls in parsed_sources.items():
                    candidates=decls.get((name,typed),[])
                    loc,body,warn=candidates[0] if len(candidates)==1 else (None,"","")
                    warning="; ".join(x.strip(" */") for x in warn.splitlines() if "WARNING" in x or "Unable to fully" in x)
                    stub=bool(re.search(r'Decompilation failed|could not be decompiled|Could not be decompiled|This method could not be decompiled',body,re.I))
                    observations.append((symbol,tool,outputs[tool].relative_to(ROOT).as_posix(),loc,"STUB" if stub else "DECLARATION" if loc else "NO_UNIQUE_DECLARATION",json.dumps(risk_vector(body)) if body else None,warning))
                    if tool=="CFR":
                        if loc:
                            line=line or loc
                            quality="FAILED" if stub else "PARTIAL" if warning or known else "READABLE"
                        if warning:diff=warning+"; semantic equivalence open"
                        source_body=body
                if len(observations)>1:
                    signatures={o[5] for o in observations if o[5]}
                    diff+="; "+("different source structure counts" if len(signatures)>1 else "no measured count difference or no comparable body")+"; see source_check"
                simple_fact=constant_semantics(ins)
                if simple_fact and constant_match(source_body,ins) and quality=="READABLE":quality="BYTECODE_CROSSCHECKED"
                sem="STATIC_UNDERSTOOD" if simple_fact else "PARTIAL" if known else "UNKNOWN"
                dynamic="NOT_RUN";why="No directly attributed original runtime result for this descriptor."
                if symbol in live:
                    dynamic="PARTIAL";why=json.dumps(live[symbol],ensure_ascii=False)
                    if simple_fact=="直接返回 null。" and all(v=="EMPTY" for _,v in live[symbol]):
                        sem="VERIFIED";dynamic="PASS"
                if not code:dynamic="NOT_APPLICABLE";why="No Code attribute; dispatch target must be studied separately."
                port="NOT_STARTED";basis="No method-level port acceptance recorded in ORA-001; implementation existence unassessed."
                if old["modern_paths"] and "UNKNOWN"!=old["modern_paths"]:
                    port="PARTIAL";basis="R0 historical mapping only; semantic and differential parity open."
                if (owner.endswith("/BlockBog") and name=="func_149737_a") or (owner.endswith("/BlockMorass") and name in ("Breaking","func_149668_a")):
                    port="USER_DESIGN";basis="P6 documented DESIGN_OVERRIDE"
                flags=annotations(c,m.attributes)
                sig=m.attributes.find_one(name="Signature")
                signature=sig.signature.value if sig else ""
                parsed=method_descriptor(desc)
                typ=lambda t:t.name+"[]"*t.dimensions
                marks=[symbol,str(flags),aliases.get(name,"")];refs=[];links=[];op_counts=Counter()
                desc_types=re.findall(r"L([^;]+);",desc)
                for t in sorted(set(desc_types)):add("type_use",owner,symbol,None,t,dependency(t),"DESCRIPTOR")
                pcs={i.pos for i in ins}; proof=trace_proof(owner,m,ins)
                for j,i in enumerate(ins):
                    op=i.mnemonic;pc=i.pos
                    nxt=ins[j+1].pos if j+1<len(ins) else None
                    for label,dest in outcomes(i,nxt):
                        assert dest in pcs,(symbol,pc,dest)
                        if label in ("taken","jump"):assert int(jins[j][2].split()[0])==dest
                        if op.endswith("switch"):assert jswitch[(name,desc),pc,label]==dest
                        # Shared switch destinations do not identify which selector label ran.
                        hit=(pc,dest) in proof and sum(t==dest for _,t in outcomes(i,nxt))==1
                        links.append((symbol,pc,op,label,dest,int(hit),"logs/server-jdi/branch.trace" if hit else None))
                    kind="CONVERSION" if op in CONVERSIONS else "DIVISION" if op in ("idiv","ldiv","fdiv","ddiv") else "RETURN" if op.endswith("return") else "THROW" if op=="athrow" else ""
                    if kind:op_counts[kind]+=1
                    if kind: refs.append(("feature",(symbol,pc,op,kind)))
                    for operand in i.operands:
                        if getattr(getattr(operand,"op_type",None),"name",None)!="CONSTANT_INDEX":continue
                        k=c.constants.get(operand.value)
                        if hasattr(k,"string"):
                            literal=k.string.value
                            marks.append(literal)
                            for look in ins[j+1:j+4]:
                                if look.mnemonic.startswith("invoke"):
                                    con=c.constants.get(look.operands[0].value)
                                    nn=con.name_and_type.name.value
                                    if nn in ("isModLoaded","forName","getBlockFromName","findBlock","findItem","getModContainer","getBoolean","get") or literal.endswith(".cfg"):
                                        refs.append(("dependency_condition",(owner,symbol,pc,literal,con.class_.name.value+"#"+nn,"Adjacent literal; verify operand flow")))
                                    break
                        if hasattr(k,"name_and_type") and hasattr(k,"class_"):
                            assert re.match(r"#"+str(operand.value)+r"(?:\D|$)",jins[j][2]),(symbol,pc)
                            to=k.class_.name.value;nm=k.name_and_type.name.value;ds=k.name_and_type.descriptor.value
                            alias=aliases.get(nm,nm);target=to+"#"+nm+("" if ds.startswith("(") else ":")+ds
                            rand=int(to in ("java/util/Random","java/security/SecureRandom") or (to=="java/lang/Math" and nm=="random"))
                            side="CLIENT" if "/client/" in to or to.startswith("org/lwjgl/") else "SERVER_API" if "/server/" in to else "NETWORK" if "/network/" in to or to.startswith("io/netty/") else "SIDE_FLAG" if nm=="field_72995_K" else ""
                            refs.append(("reference",(symbol,pc,op,to,nm,ds,target,dependency(to),alias,access(to,nm,alias,op,"world"),access(to,nm,alias,op,"entity"),rand,side)))
                            marks.extend([target,alias]);op_counts["call" if op.startswith("invoke") else "field"]+=1
                        elif k.__class__.__name__=="ConstantClass":
                            t=k.name.value;refs.append(("type_use",(owner,symbol,pc,t,dependency(t),op)));marks.append(t)
                exp=simple_fact or f"{simple}.{aliases.get(name,name)} 的指令包含 {op_counts['call']} 处直接调用、{len(set(l[1] for l in links))} 处跳转及 {op_counts['RETURN']} 处返回；具体条件及副作用待核。"
                if simple=="BlockBog" and name=="func_149737_a":
                    assert len(ins)==2 and jins[0][2].endswith("float -1.0f") and ins[1].mnemonic=="freturn"
                    exp="偏移 0 载入 -1.0f，偏移 2 原值返回。此旧版挖掘进度与 P6 用户设计分别记录。"
                    sem="STATIC_UNDERSTOOD"
                if simple=="BlockMud" and name=="func_149668_a":
                    sem="PARTIAL";exp="读取 metadata；根据 getMudDepth、getMudSafe 和上方方块调整碰撞顶面。已观察到输入 meta=2 时也可得到约 0.70 格的支撑。"
                if simple=="BlockMorass" and name=="func_149668_a":
                    sem="PARTIAL";exp="metadata 小于 9 时检查相邻材料；实测一个开放边缘返回约 0.51 格碰撞盒。JDI 命中的路径见 branch 表。"
                if simple=="BlockMorass" and name=="Breaking":
                    sem="STATIC_UNDERSTOOD";exp="若该格仍为自身，meta<9 时写 9 并返回 1，否则写 Mire:10 并返回 2；该格不是自身时返回 0。本方法未调用 Random。"
                add("method",symbol,rid,owner,name,desc,signature,json.dumps([typ(t) for t in parsed.args]),typ(parsed.returns),hist["code_sha256"],len(code._code) if code else 0,len(ins),m.access_flags.value,json.dumps(flags),jline,line,quality,diff,"JAWA_JAVAP_ALL_OPCODE_OFFSETS",aliases.get(name,""),exp,sem,dynamic,why,port,old["modern_paths"],basis,"World-state, random sequence and callback ordering require scoped review." if not simple_fact else "Caller and override reachability open.")
                for obs in observations:add("source_check",*obs)
                for table,values in refs:add(table,*values)
                db.executemany("INSERT INTO branch VALUES(?,?,?,?,?,?,?)",links)
                if code:
                    actual_handlers=[(h.start_pc,h.end_pc,h.handler_pc,c.constants.get(h.catch_type).name.value if h.catch_type else "ANY") for h in code.exception_table]
                    assert actual_handlers==jhandlers[name,desc],symbol
                    for h in code.exception_table:
                        add("handler",symbol,h.start_pc,h.end_pc,h.handler_pc,c.constants.get(h.catch_type).name.value if h.catch_type else "ANY")
                tags=[]
                joined="\n".join(marks)
                for tag,pattern in PATTERNS:
                    hit=pattern.search(joined)
                    if hit:tags.append(tag);add("membership",symbol,tag,hit.group())
                if not tags:tags=["21"];add("membership",symbol,"21","No classification evidence")
                for tag in tags:
                    add("article_link",symbol,"ORA-"+tag,None,"Proposed subject index","PROPOSED")
                for obj in objects[simple]:add("article_link",symbol,None,obj,"R0 registry owner basename candidate","IDENTITY_LINK_ONLY")
                if quality in ("FAILED","PARTIAL"):
                    add("issue",symbol,quality,diff,src.relative_to(ROOT).as_posix())
                    conflicts.append(dict(method=symbol,quality=quality,reason=diff,javap=jp.relative_to(ROOT).as_posix(),line=jline))
                methods_csv.append(dict(method=symbol,r0_id=rid,systems=",".join(tags),decompilation=quality,static_semantics=sem,dynamic=dynamic,port=port,bytecode_line=jline,cfr_line=line,branch_sites=len(set(l[1] for l in links)),verified_edges=sum(l[5] for l in links),explanation_zh=exp))
                quality_counts[quality]+=1
            classes_csv.append(dict(owner=owner,superclass=c.super_.name.value,method_count=len(c.methods),sha256=sha(b),major=c.version.major,quality_counts=json.dumps(quality_counts,sort_keys=True),bytecode=jp.relative_to(ROOT).as_posix(),source=src.relative_to(ROOT).as_posix()))
    assert seen==set(old_methods)
    assert len(hard_parts)==5
    write(out/"methods.csv",methods_csv);write(out/"classes.csv",classes_csv);write(out/"decompilation-issues.csv",conflicts)
    with (out/"worldgen-five.javap.txt.gz").open("wb") as f:
        f.write(gzip.compress("\n".join(hard_parts).encode(),mtime=0))
    db.commit();assert db.execute("pragma integrity_check").fetchone()==("ok",);assert not db.execute("pragma foreign_key_check").fetchall()
    db.close()
    (out/"audit.sqlite.gz").write_bytes(gzip.compress(dbfile.read_bytes(),compresslevel=6,mtime=0))
    assert sha(jar.read_bytes())==DIGEST
    print(f"PASS {len(files)} original entries, {len(classes_csv)} classes and {len(methods_csv)} methods. "
          f"All instruction offsets/opcodes matched javap; {len(hard_parts)} complete worldgen excerpts; original SHA-256 {DIGEST}.")
if __name__=="__main__":
    p=argparse.ArgumentParser();p.add_argument("--jar",type=Path,required=True);p.add_argument("--mapping",type=Path,required=True)
    a=p.parse_args();main(a.jar,a.mapping)
