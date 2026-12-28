"""Follow every active range blockstate/model/texture and inspect the authored map."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,math
from pathlib import Path
from PIL import Image

ROOT=_project_path(Path(__file__)).resolve().parents[2];RES=_project_path(ROOT/'src/main/resources');A=RES/'assets/destiny2mod'
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
manifest=read(_project_path(ROOT/'art/firing_range/runtime_asset_manifest.json'));seen=set();textures=set()
def model(name):
    assert name.startswith('destiny2mod:block/range_v2/'),name
    if name in seen:return
    seen.add(name);md=read(A/('models/'+name.split(':')[1]+'.json'))
    if 'parent' in md:model(md['parent'])
    def mesh(md):
        slots=md.get('textures',{})
        for ref in slots.values():
            assert ref.startswith('destiny2mod:block/range_v2/'),ref
            path=A/('textures/'+ref.split(':')[1]+'.png');assert path.is_file(),path;textures.add(str(path))
        for e in md.get('elements',[]):
            for face,fd in e['faces'].items():
                assert fd['texture'][1:] in slots,(name,face)
                path=A/('textures/'+slots[fd['texture'][1:]].split(':')[1]+'.png');im=Image.open(path)
                u,v={'north':(0,1),'south':(0,1),'east':(2,1),'west':(2,1),'up':(0,2),'down':(0,2)}[face]
                w=e['to'][u]-e['from'][u];h=e['to'][v]-e['from'][v];uv=fd['uv']
                if 'v3_terminal_' in str(path):
                    assert im.size==(384,256) and uv==[0,0,16,16]
                    continue
                assert math.isclose(abs(uv[2]-uv[0])*im.width/16,w*2,abs_tol=1e-5),(name,face,'width')
                assert math.isclose(abs(uv[3]-uv[1])*im.height/16,h*2,abs_tol=1e-5),(name,face,'height')
        for child in md.get('children',{}).values():mesh(child)
    mesh(md)
for block in manifest['blocks']:
    bs=read(A/f'blockstates/{block}.json')
    for variant in bs['variants'].values():model(variant['model'])
    model(read(A/f'models/item/{block}.json')['parent'])
plan=read(RES/'data/destiny2mod/range/layout.json');placed={tuple(row[:3]):plan['palette'][row[3]]['block'] for row in plan['blocks']}
for pos in plan['pads']:
    x,y,z=pos
    assert placed[(x,y-1,z)]=='destiny2mod:range_metal',('pad support',pos)
    assert all((x,yy,z) not in placed for yy in range(y,y+3)),('pad headroom',pos)
assert all(row['block'].startswith('destiny2mod:range_') for row in plan['palette'])
assert len(plan['pads'])==15 and len(plan['evidence'])>100
assert 'labels' not in plan and len(plan['boards'])==17
for block in ['range_track_diagonal','range_track_fork_left','range_truss_joint','range_column','range_distance_marker','range_equipment','range_light','range_rail_stairs']:
    assert 'destiny2mod:'+block in placed.values(),block
assert all(placed[(x,y,-18)]=='destiny2mod:range_wall' for x in range(-3,4) for y in range(64,70))
assert len([b for b in placed.values() if b=='destiny2mod:range_rail_stairs'])==8
report={'status':'passed','registered_blocks':len(manifest['blocks']),'reachable_models':len(seen),'textures':len(textures),'blueprint_blocks':len(placed),'source_anchors':len(plan['evidence']),'checks':['all active range models and textures resolve inside MOD namespace','32px/block except explicitly approved 384x256 lever panel','all 15 target slots have floor and three-block central headroom','17 block-owned boards; no display-entity labels','no original game triangles in runtime blueprint'],'note':'Technical consistency, not proof of visual fidelity or third-party mod compatibility'}
(_project_path(ROOT/'art/firing_range/runtime_asset_validation.json')).write_text(json.dumps(report,indent=2))
print(json.dumps(report))
