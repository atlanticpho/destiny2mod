"""Check source preservation, runtime cube/UV parity and animation provenance."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,hashlib,math
from PIL import Image
REPO=_project_path(Path(__file__)).resolve().parents[2];STAGE=_project_path(REPO/'art/npcs/tower_runtime_20261018')
ASSETS=_project_path(REPO/'src/main/resources/assets/destiny2mod')
def read(p):return json.loads(p.read_text(encoding='utf8'))
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
rows=read(STAGE/'inputs.json');exports={x['id']:x for x in read(STAGE/'model_exports.json')};idles={x['id']:x for x in read(STAGE/'idle_exports.json')};report=[]
for row in rows:
    ch=row['id'];source=read(_project_path(Path(row['snapshot'])))
    assert sha(_project_path(Path(row['path'])))==row['sha256']==sha(_project_path(Path(row['snapshot'])))
    geo=read(ASSETS/'geo/npc'/f'{ch}.geo.json')['minecraft:geometry'][0]
    cubes=[c for b in geo['bones'] for c in b.get('cubes',[])]
    assert len(cubes)==row['cubes']
    assert sha(ASSETS/'textures/entity/npc'/f'{ch}.png')==exports[ch]['texture_sha256']
    with Image.open(ASSETS/'textures/entity/npc'/f'{ch}.png') as im:
        assert im.size==(geo['description']['texture_width'],geo['description']['texture_height'])
    names={b['name'] for b in geo['bones']};assert len(names)==len(geo['bones'])
    parents={b['name']:b.get('parent') for b in geo['bones']}
    for name in names:
        seen=set();cur=name
        while cur:
            assert cur in names and cur not in seen
            seen.add(cur);cur=parents[cur]
    anim=read(ASSETS/'animations/npc'/f'{ch}.animation.json')['animations']['animation.npc.idle']
    assert anim['loop'] and set(anim['bones'])<=names
    max_seam=0
    for channels in anim['bones'].values():
        for channel,keys in channels.items():
            values=sorted((float(t),v) for t,v in keys.items())
            assert all(math.isfinite(x) for t,v in values for x in v)
            max_seam=max(max_seam,max(abs(a-b) for a,b in zip(values[0][1],values[-1][1])))
    assert max_seam<.001
    report.append(dict(id=ch,cubes=len(cubes),source_preserved=True,texture_bytes_preserved=True,native_clip=idles[ch]['source']['source'],selection=idles[ch]['selection'],loop_seam=max_seam))
write=dict(characters=len(rows),cubes=sum(x['cubes'] for x in report),results=report)
(STAGE/'asset_verification.json').write_text(json.dumps(write,indent=2),encoding='utf8')
print('Verified',write['characters'],'NPCs,',write['cubes'],'cubes; source hashes/textures/hierarchies/loop seams pass')
