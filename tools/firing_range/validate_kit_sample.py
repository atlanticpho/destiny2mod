"""Static asset checks, not a substitute for Minecraft or Blockbench load tests."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import base64,io,json
from PIL import Image

ROOT=_project_path(Path(__file__).resolve().parents[2]/'art/firing_range/block_kit_v1')
ASSET=_project_path(ROOT/'assets/destiny2mod')
textures=list((ASSET/'textures/block/range_sample').glob('*.png'))
for path in textures:
    with Image.open(path) as im: assert im.size==(32,32),path
models=list((ASSET/'models/block/range_sample').glob('*.json'))
counts=[]
for path in models:
    data=json.loads(path.read_text())
    assert 'parent' not in data,path
    for value in data['textures'].values():
        ns,ref=value.split(':');assert ns=='destiny2mod'
        assert (ASSET/'textures'/f'{ref}.png').is_file(),value
    elements=data['elements'];counts.append(len(elements));assert 1<=len(elements)<=12
    bb=json.loads((_project_path(ROOT/'blockbench'/f'{path.stem}.bbmodel')).read_text())
    assert len(bb['elements'])==len(elements)
    assert bb['resolution']=={'width':32,'height':32}
    for t in bb['textures']:
        content=base64.b64decode(t['source'].split(',',1)[1])
        with Image.open(io.BytesIO(content)) as im: assert im.size==(32,32)
        assert content==(ASSET/'textures/block/range_sample'/t['name']).read_bytes()
    for e,b in zip(elements,bb['elements']):
        assert e['from']==b['from'] and e['to']==b['to']
        assert all(0<=a<c<=16 for a,c in zip(e['from'],e['to']))
        assert 'rotation' not in e
        for face,f in e['faces'].items():
            assert f['texture'][1:] in data['textures']
            assert all(0<=v<=16 for v in f['uv'])
            assert b['faces'][face]['uv']==[2*v for v in f['uv']]
    assert set(bb['outliner'])=={e['uuid'] for e in bb['elements']}
def refs(obj):
    if isinstance(obj,dict):
        if 'model' in obj:
            ns,ref=obj['model'].split(':');assert ns=='destiny2mod'
            assert (ASSET/'models'/f'{ref}.json').is_file()
        for v in obj.values():refs(v)
    elif isinstance(obj,list):
        for v in obj:refs(v)
for path in (ASSET/'blockstates').glob('*.json'):refs(json.loads(path.read_text()))
placements=json.loads((_project_path(ROOT/'sample_placements.json')).read_text())
assert len({tuple(p['position']) for p in placements})==len(placements),'Multiple blocks occupy one cell'
for p in placements:
    assert all(v==int(v) for v in p['position']),p
    assert (ASSET/f"models/block/range_sample/{p['model']}.json").is_file()
result={'textures':len(textures),'texture_size':[32,32],'model_templates':len(models),'cube_range':[min(counts),max(counts)],'placements':len(placements),'integer_grid':True,'static_validation':'passed','minecraft_runtime_tested':False,'blockbench_application_tested':False}
(_project_path(ROOT/'validation.json')).write_text(json.dumps(result,indent=2),encoding='utf-8')
print(json.dumps(result))
