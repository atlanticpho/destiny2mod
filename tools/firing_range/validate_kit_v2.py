"""Geometry and surface-behaviour checks; not a Minecraft integration test."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
from PIL import Image
import json,base64,math
from build_kit_v2 import MODELS,normalized_mask,COLORS,surface_at,translated
from model_geometry_v2 import elements as model_elements
from surface_textures import tile
R=_project_path(Path(__file__).resolve().parents[2]/'art/firing_range/block_kit_v2');A=_project_path(R/'assets/destiny2mod')
def read(p):return json.loads(p.read_text(encoding='utf-8'))
def tex(face):return A/'textures/block/range_v2'/f"{face['texture'][1:]}.png"
models=list((A/'models/block/range_v2').rglob('*.json'));used=set();rotated=0
for p in models:
    d=read(p);assert 'parent' not in d
    for v in d['textures'].values():assert v.startswith('destiny2mod:block/range_v2/')
    bb=read(_project_path(R/'blockbench'/p.relative_to(A/'models/block/range_v2').with_suffix('.bbmodel')))
    flat=model_elements(d)
    assert len(bb['elements'])==len(flat)
    children=d.get('children',{'base':d})
    for child in children.values():
        for e in child['elements']:
            assert all(-16<=a<b<=32 for a,b in zip(e['from'],e['to'])),p
            assert e.get('rotation',{}).get('angle',0) in [-45,-22.5,0,22.5,45]
    for t in bb['textures']:
        assert base64.b64decode(t['source'].split(',',1)[1])==(A/'textures/block/range_v2'/t['name']).read_bytes()
    for e,bbe in zip(flat,bb['elements']):
        assert all(abs(v-w)<1e-8 for key in ['from','to'] for v,w in zip(e[key],bbe[key]))
        rotation=e.get('rotation')
        if rotation:
            rotated+=1
            assert rotation['axis'] in 'xyz' and math.isfinite(rotation['angle']) and -180<=rotation['angle']<=180
            assert rotation['rescale'] is False, (p,'rescale would change the tube section')
            angles=[0,0,0];angles['xyz'.index(rotation['axis'])]=rotation['angle']
            assert bbe['rotation']==angles and bbe['origin']==rotation['origin'] and not bbe['rescale'],p
        for f,v in e['faces'].items():
            path=tex(v);used.add(path);im=Image.open(path);assert im.size in [(32,32),(64,64)]
            assert all(0<=n<=16 for n in v['uv'])
            axes={'north':(0,1),'south':(0,1),'east':(2,1),'west':(2,1),'up':(0,2),'down':(0,2)}[f]
            lengths=[e['to'][i]-e['from'][i] for i in axes]
            uv=v['uv'];pixels=[(uv[2]-uv[0])*im.width/16,(uv[3]-uv[1])*im.height/16]
            assert all(abs(a*2-b)<.0001 for a,b in zip(lengths,pixels)),(p,f,'pixel density')
# True I cross section all along the beam, not a pillar with foot/head plates.
beam=MODELS['ibeam_x']
sections=[]
for x in [.5,8,15.5]:
    cells={(y,z) for y in range(16) for z in range(16) if any(b['from'][0]<=x<=b['to'][0] and b['from'][1]<=y+.5<=b['to'][1] and b['from'][2]<=z+.5<=b['to'][2] for b in beam)}
    sections.append(cells)
assert sections[0]==sections[1]==sections[2] and len(sections[0])==56
# Side/cut faces use the source floor edge material, with no painted outline.
slab=read(A/'models/block/range_v2/slab.json');im=Image.open(tex(slab['elements'][0]['faces']['north']))
floor_edge=COLORS[MODELS['slab'][0]['face_mats']['north']]
assert set(im.getdata()).issubset(set(tile(MODELS['slab'][0]['face_mats']['north'])))
# Both parts of the stair have continuous source metal colour on the cut face.
stairs=read(A/'models/block/range_v2/stairs.json');im=Image.open(tex(stairs['elements'][0]['faces']['west']))
assert set(im.getdata()).issubset(set(tile(MODELS['stairs'][0]['face_mats']['west'])))
# Joining surfaces must be coplanar and equal material. Different heights never join.
a=MODELS['plate'];ctx=a+translated(a,(1,0,0))
assert surface_at([16.25,16,8],1,1,a[0]['mat'],ctx)
assert not surface_at([16.25,8,8],1,1,a[0]['mat'],ctx)
assert not surface_at([16.25,16,8],1,1,MODELS['wall'][0]['mat'],ctx)
# Actual scene interior wall tile: no top/left border because neighbours continue it.
scene=read(_project_path(R/'sample_scene.json'));s=next(v for v in scene if v['base']=='wall' and v['position']==[1,1,4])
md=read(A/f"models/block/range_v2/{s['model']}.json");im=Image.open(tex(md['elements'][0]['faces']['north']))
assert set(im.getdata()).issubset(set(tile(MODELS['wall'][0]['mat'])))
assert len({normalized_mask(m) for m in range(256)})==47
board=MODELS['damage_board'];assert max(b['to'][0] for b in board)-min(b['from'][0] for b in board)==32
# Verify actual rotated centre-line endpoints, not just stored angle fields.
def rz(p,r):
    a=math.radians(r['angle']);o=r['origin'];x=p[0]-o[0];y=p[1]-o[1]
    return [o[0]+x*math.cos(a)-y*math.sin(a),o[1]+x*math.sin(a)+y*math.cos(a),p[2]]
for b,y in zip([b for b in MODELS['rail_slope'] if 'rotation' in b and 'visible_faces' not in b],[6.5,15.5]):
    for end,x,Y in [('from',0,y),('to',16,y+16)]:
        actual=rz([b[end][0],y+8,8],b['rotation'])
        assert abs(actual[0]-x)<1e-8 and abs(actual[1]-Y)<1e-8
        assert any('rotation' not in c and all(c['from'][i]<=actual[i]<=c['to'][i] for i in range(3)) for c in MODELS['rail_slope'])
for b in MODELS['truss'][2:]:
    for end,Y in [('from',1),('to',15)]:
        actual=rz([8,b[end][1],sum([b['from'][2],b['to'][2]])/2],b['rotation'])
        assert abs(actual[1]-Y)<1e-8
        assert any(all(c['from'][i]<=actual[i]<=c['to'][i] for i in range(3)) for c in MODELS['truss'][:2])
offset=translated(MODELS['terminal'],(3,2,1))
for a,b in zip(MODELS['terminal'],offset):
    if 'rotation' in a:assert b['rotation']['origin']==[v+d for v,d in zip(a['rotation']['origin'],[48,32,16])]
result={'status':'passed','templates':len(MODELS),'generated_model_files':len(models),'referenced_textures':len(used),'base_density':'32 px/block verified on every face','checks':['continuous I section','source-coloured half-slab cut face without outline','continuous source-coloured stair side','same material/coplanar connection','actual connected wall face has no internal border','47 normalized adjacency masks','single 2-block-wide damage model','embedded BB images match'],'minecraft_runtime_tested':False,'blockbench_application_tested':False}
result['rotated_elements_including_scene_variants']=rotated
result['checks']+=['Java and BB element pivots/angles agree','rigid rotation without section rescaling','slope endpoints fit 1-block rise/run and joints','truss brace endpoints meet chords','translated rotation pivots','exact density on irrational diagonal lengths']
# A true regular octagon has eight side edges, with each perimeter vertex
# belonging to precisely two adjoining facets. Inspect exported cube geometry.
spawn=model_elements(read(A/'models/block/range_v2/spawn_projector.json'))
vertices=[]
for e in spawn[:4]:
    lo=e['from'];hi=e['to']
    for f in set(e['faces'])-{'up','down'}:
        if f in ['north','south']:
            z=lo[2] if f=='north' else hi[2];points=[[lo[0],z],[hi[0],z]]
        else:
            x=lo[0] if f=='west' else hi[0];points=[[x,lo[2]],[x,hi[2]]]
        for x,z in points:
            if 'rotation' in e:
                r=e['rotation'];a=math.radians(r['angle']);ox,_,oz=r['origin'];x,z=ox+(x-ox)*math.cos(a)+(z-oz)*math.sin(a),oz-(x-ox)*math.sin(a)+(z-oz)*math.cos(a)
            vertices.append((round(x,7),round(z,7)))
assert len(set(vertices))==8 and all(vertices.count(v)==2 for v in vertices)
assert len({e['to'][1] for e in spawn[:4]})==4
assert all(Image.open(tex(e['faces']['up'])).mode=='RGB' for e in spawn[:4])
# Test the full cross-section, including areas between the rotated rectangles.
for ix in range(81):
    for iz in range(81):
        x=8+(ix-40)*.29;z=8+(iz-40)*.29
        expected=max(abs(x-8),abs(z-8))<=11 and abs(x-8)+abs(z-8)<=11*math.sqrt(2)
        covered=False
        for e in spawn[:4]:
            X,Z=x,z
            if 'rotation' in e:
                angle=-math.radians(e['rotation']['angle']);dx=x-8;dz=z-8
                X=8+dx*math.cos(angle)+dz*math.sin(angle);Z=8-dx*math.sin(angle)+dz*math.cos(angle)
            covered |= e['from'][0]-1e-9<=X<=e['to'][0]+1e-9 and e['from'][2]-1e-9<=Z<=e['to'][2]+1e-9
        assert covered==expected,(x,z,'octagon union gap or protrusion')
panel=model_elements(read(A/'models/block/range_v2/terminal.json'))
assert panel[4]['rotation']['angle']==15
assert math.sin(math.radians(panel[4]['rotation']['angle']))>0
# Compare each reconstructed source component in the untilted panel frame.
# This catches the previously inverted grip/axle relationship.
from itertools import product
def untilted(p,b):
    r=b['rotation'];a=math.radians(r['angle']);o=r['origin'];dy=p[1]-o[1];dz=p[2]-o[2]
    q=[p[0],o[1]+dy*math.cos(a)-dz*math.sin(a),o[2]+dy*math.sin(a)+dz*math.cos(a)]
    a=math.radians(-15);dy=q[1]-18;dz=q[2]-8
    return [q[0],18+dy*math.cos(a)-dz*math.sin(a),8+dy*math.sin(a)+dz*math.cos(a)]
parts={}
for b in MODELS['terminal']:
    if 'lever_group' in b:
        points=[untilted(p,b) for p in product(*zip(b['from'],b['to']))]
        parts.setdefault(b['lever_group'],[]).extend(points)
source=read(_project_path(R/'lever_source_measurement.json'))['components']
for piece in source:
    group=parts[piece['name']];lo,hi=piece['bounds_panel_frame']
    expected_lo=[8+16*lo[0],1+16*lo[2],7-16*(hi[1]-.4724975777201532)]
    expected_hi=[8+16*hi[0],1+16*hi[2],7-16*(lo[1]-.4724975777201532)]
    # Primitive rotated-box corners can include intentionally hidden inner-side
    # corners; check their outer envelope in this untilted frame.
    assert all(abs(min(v[k] for v in group)-expected_lo[k])<.02 and abs(max(v[k] for v in group)-expected_hi[k])<.02 for k in range(3)),piece['name']
grips=[b for b in MODELS['terminal'] if b.get('part_name','').startswith('lever_bail_lower_grip')]
grip_y=sum(untilted([(a+b)/2 for a,b in zip(c['from'],c['to'])],c)[1] for c in grips)/len(grips)
axle_y=sum(p[1] for p in parts['axle'])/len(parts['axle'])
assert grip_y < axle_y-1.5
assert all(b['mat']!='red' for b in MODELS['terminal'])
bb=read(_project_path(R/'blockbench/terminal.bbmodel'));bail_group=next(g for g in bb['outliner'] if isinstance(g,dict) and g['name']=='hanging_bail')
assert len(bail_group['children'])==6
result['checks']+=['three component bounds match measured source within .02 model units','hanging U-bail grip lies below upper axle','BB bail assembly has an independent upper-axle pivot']
for e in MODELS['truss'][2:]:assert 7<e['from'][2]<e['to'][2]<9
result['checks']+=['8 octagon vertices each shared by two side facets','solid four-cuboid octagon union without alpha-cut lids','6561 cross-section samples have no gaps or protrusions','cap planes avoid exact coplanarity','terminal front normal points upward at +15 degrees','truss joints have no coplanar exterior brace/chord faces']
# Every authored cube must have a resolved source palette. Check exported
# pixels, not only metadata, to prevent stale embedded BB textures.
bindings=read(_project_path(R/'source_color_bindings.json'))
assert len(bindings['models'])==len(MODELS)
for name,boxes in MODELS.items():
    assert len(bindings['models'][name])==len(boxes)
    for b in boxes:
        assert b['mat'] in bindings['palette'] and b['no_outline']
    md=read(A/f'models/block/range_v2/{name}.json')
    for b,e in zip(boxes,model_elements(md)):
        for face,fd in e['faces'].items():
            if b.get('source_motif') and face in ['north','south']:continue
            im=Image.open(tex(fd)).convert('RGB')
            assert set(im.getdata()).issubset(set(tile(b.get('face_mats',{}).get(face,b['mat'])))),(name,face,'unsourced texture pixels')
result['checks']+=['all 32 templates and every cube bound to source part colours','all non-motif face pixels come from baked source texture tiles; no generated outlines']
# Boundary pairs are actually identical in the baked tiles, not just named connected.
for name in bindings['palette']:
    pixels=tile(name)
    assert all(pixels[y*32]==pixels[y*32+31] for y in range(32)),name
    assert pixels[:32]==pixels[-32:],name
# A repeated wall face has matching opposite borders in the exported PNG itself.
wall=read(A/'models/block/range_v2/wall.json')
wi=Image.open(tex(wall['elements'][0]['faces']['north']))
assert all(wi.getpixel((0,y))==wi.getpixel((31,y)) for y in range(32))
assert all(wi.getpixel((x,0))==wi.getpixel((x,31)) for x in range(32))
result['checks']+=['all 32px source tiles have matching opposite borders','exported repeat wall texture borders match']
(_project_path(R/'validation.json')).write_text(json.dumps(result,indent=2),encoding='utf-8');print(json.dumps(result))
