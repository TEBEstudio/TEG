"""OSV query of resolved Maven runtime dependency coordinates; no app or user data."""
import json,re,urllib.request,pathlib
p=pathlib.Path("android-dependencies.txt")
coords=set()
for line in p.read_text().splitlines():
    m=re.search(r"(?:\+---|\\---)\s+([^:\s]+):([^:\s]+):([^\s]+)(?:\s+->\s+([^\s]+))?",line)
    if m and " FAILED" not in line and " (c)" not in line:
        g,a,v,selected=m.groups()
        v=selected or v
        if ":" in v or v.startswith("{"): continue
        coords.add((g+":"+a,v))
assert coords, "No resolved coordinates found"
items=sorted(coords)
queries=[{"package":{"ecosystem":"Maven","name":name},"version":version} for name,version in items]
result={"scope":"resolved debugRuntimeClasspath Maven coordinates only; not build tools or native code","packages":len(items),"findings":[]}
try:
    req=urllib.request.Request("https://api.osv.dev/v1/querybatch",data=json.dumps({"queries":queries}).encode(),headers={"Content-Type":"application/json"})
    with urllib.request.urlopen(req,timeout=60) as response:
        rows=json.load(response)["results"]
    assert len(rows)==len(items)
    for (name,version),row in zip(items,rows):
        if row.get("vulns"): result["findings"].append({"name":name,"version":version,"ids":[v["id"] for v in row["vulns"]]})
    result["status"]="FINDINGS" if result["findings"] else "NO_MATCHES"
except Exception as e:
    result["status"]="BLOCKED"
    result["error"]=type(e).__name__
pathlib.Path("android-osv.json").write_text(json.dumps(result,indent=2)+"\n")
print(json.dumps(result))
if result["status"]=="BLOCKED": raise SystemExit(1)
