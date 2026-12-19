"""Locate independent source outputs using declaration types, never just an overloaded name."""
import re
from collections import defaultdict

def type_key(value):
    return value.replace("...","[]").replace("$",".").rsplit(".",1)[-1]

def declarations(text, simple):
    found=defaultdict(list)
    lines=text.splitlines()
    # All three printers indent member declarations by 3 or 4 spaces.
    for i,s in enumerate(lines):
        m=re.match(r"^ {3,4}(?! )([^=;{}]*?)([\w$]+)\(([^()]*)\)(?:\s+throws[^{};]+)?\s*([;{])\s*$",s)
        if not m:continue
        args=re.sub(r"<[^<>]*>","",m[3]).strip()
        fields=[]
        for arg in args.split(",") if args else []:
            bits=arg.strip().split()
            if len(bits)<2:break
            fields.append(type_key(bits[-2]))
        else:
            end=i+1
            if m[4]=="{":
                while end<len(lines) and not re.fullmatch(r" {3,4}\}\s*",lines[end]):end+=1
            name="<init>" if m[2]==simple else m[2]
            found[name,tuple(fields)].append((i+1,"\n".join(lines[i:min(end+1,len(lines))]),"\n".join(lines[max(0,i-5):i])))
    return found

def risk_vector(body):
    return {key:len(re.findall(pattern,body)) for key,pattern in [
        ("if",r"\bif\s*\("),("switch",r"\bswitch\s*\("),("loop",r"\b(?:for|while|do)\b"),
        ("catch",r"\bcatch\s*\("),("return",r"\breturn\b"),("division",r" / "),
        ("rng",r"\.next(?:Int|Double|Float|Boolean|Long|Gaussian)\s*\("),
        ("numeric_cast",r"\((?:int|long|byte|short|float|double|char)\)")]}
def constant_match(body,ins):
    if not body:return False
    code=re.sub(r"/\*.*?\*/|//[^\n]*","",body,flags=re.S).partition("{")[2].rpartition("}")[0].strip()
    if len(ins)==1:return code in ("","return;")
    if len(ins)!=2:return False
    op=ins[0].mnemonic
    if op=="aconst_null":return code=="return null;"
    if op.startswith(("iconst_","fconst_","dconst_","lconst_")):value=op.split("_")[1].replace("m1","-1")
    elif op in ("bipush","sipush"):value=str(ins[0].operands[0].value)
    else:return False
    token=re.fullmatch(r"return\s+(?:\((?:byte|short|int|long|float|double)\))?\s*(-?[0-9]+(?:\.0+)?[fFdDlL]?|true|false);",code)
    return bool(token and float({"true":"1","false":"0"}.get(token[1],token[1]).rstrip("fFdDlL"))==float(value))
