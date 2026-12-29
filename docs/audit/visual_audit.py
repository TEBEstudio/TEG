"""Documentation-only audit. No application, credentials, or network calls."""
import collections
import hashlib
import json
import pathlib
import subprocess
import xml.etree.ElementTree as ET
from PIL import Image, ImageOps

ROOT = pathlib.Path("docs/mockups/hifi")
OUT = pathlib.Path("visual-audit-output")
OUT.mkdir(exist_ok=True)
SVG = "http://www.w3.org/2000/svg"
NS = {"s": SVG}
EXPECTED = {"com": 16, "c": 25, "p": 27, "x": 42, "com-14-parent": 1}
results = []
errors = []
warnings = []
def lum(color):
    rgb = [int(color[i:i+2],16)/255 for i in (1,3,5)]
    return sum(k*(v/12.92 if v<=.04045 else ((v+.055)/1.055)**2.4) for k,v in zip((.2126,.7152,.0722),rgb))
def ratio(a,b):
    x,y=sorted((lum(a),lum(b)))
    return (y+.05)/(x+.05)
for theme in ("light","dark"):
    for family, expected in EXPECTED.items():
        path=ROOT/f"{family}-{theme}.svg"
        root=ET.parse(path).getroot()
        groups=[g for g in root.iter(f"{{{SVG}}}g") if g.get("id","").startswith(("COM-","C-","P-","X-"))]
        if len(groups)!=expected or len({g.get("id") for g in groups})!=expected:
            errors.append(f"{path}: unexpected screen count or duplicate IDs")
        folder=OUT/theme/family
        folder.mkdir(parents=True,exist_ok=True)
        for group in groups:
            ident=group.get("id")
            group.set("transform","translate(0 0)")
            screen=ET.Element(f"{{{SVG}}}svg",{"width":"360","height":"952","viewBox":"0 0 360 952"})
            for defs in root.findall("s:defs",NS):
                screen.append(defs)
            wrapper=ET.SubElement(screen,f"{{{SVG}}}g",{"font-family":"Roboto, Arial, sans-serif"})
            wrapper.append(group)
            temp=folder/f"{ident}.svg"
            ET.ElementTree(screen).write(temp,encoding="utf-8",xml_declaration=True)
            png=temp.with_suffix(".png")
            subprocess.run(["rsvg-convert","-o",str(png),str(temp)],check=True)
            temp.unlink()
            with Image.open(png) as im:
                if im.size!=(360,952) or im.getbbox() is None: errors.append(f"{png}: bad dimensions or empty")
            results.append({"screen":ident,"theme":theme,"family":family,"png":str(png)})
        # Contact sheets retain full 360x952 per screen; max four screens per row.
        paths=sorted(folder.glob("*.png"))
        for i in range(0,len(paths),4):
            chunk=paths[i:i+4]
            sheet=Image.new("RGB",(len(chunk)*380,952),"#d9d9d9")
            for j,p in enumerate(chunk):
                with Image.open(p) as im:
                    rgba=im.convert("RGBA")
                    sheet.paste(rgba,(j*380,0),rgba)
            sheet.save(OUT/f"{family}-{theme}-{i//4+1:02d}.png")
for family in EXPECTED:
    a={r["screen"] for r in results if r["family"]==family and r["theme"]=="light"}
    b={r["screen"] for r in results if r["family"]==family and r["theme"]=="dark"}
    if a!=b: errors.append(f"{family}: theme ID mismatch")
if len(results)!=222: errors.append(f"Expected 222 variants, got {len(results)}")
manifest=pathlib.Path("docs/brand/SHA256SUMS.txt")
for line in manifest.read_text().splitlines():
    digest,name=line.split(maxsplit=1)
    actual=hashlib.sha256((manifest.parent/"assets"/name).read_bytes()).hexdigest()
    if digest!=actual: errors.append(f"Brand checksum mismatch: {name}")
pairs={"light":[("#146B50","#FFFFFF"),("#12392D","#D1F3E4"),("#172822","#F3F6F4"),("#46574E","#F3F6F4")],"dark":[("#78D9B3","#103B2C"),("#D1F3E4","#20523F"),("#E8F0EC","#111B20"),("#B9C9C0","#111B20")]}
contrasts=[{"theme":theme,"foreground":a,"background":b,"ratio":round(ratio(a,b),2)} for theme,ps in pairs.items() for a,b in ps]
for p in contrasts:
    if p["ratio"]<4.5: errors.append(f"Token contrast below 4.5: {p}")
report={"rendered":len(results),"expected":222,"token_contrast":contrasts,"errors":errors,"warnings":warnings,"screens":results,"limitations":"Token samples only; no full text/background inference, human visual acceptance, Android accessibility or app tests."}
(OUT/"report.json").write_text(json.dumps(report,indent=2),encoding="utf-8")
print(json.dumps({k:v for k,v in report.items() if k!="screens"},indent=2))
if errors: raise SystemExit(1)
