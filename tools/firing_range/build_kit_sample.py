"""Author deterministic 32px pixel materials and low-cube Java/Blockbench sample assets.
No original game mesh, vanilla model parent, or vanilla texture is used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,uuid,base64,random
from PIL import Image,ImageDraw
ROOT=_project_path(Path(__file__)).resolve().parents[2]
OUT=_project_path(ROOT/'art/firing_range/block_kit_v1')
ASSET=OUT/'assets/destiny2mod'
TEX=ASSET/'textures/block/range_sample'
TEX.mkdir(parents=True,exist_ok=True)
def save(p,d):
    p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,ensure_ascii=False,indent=2),encoding='utf-8')
palette={'dark':'#3f4c52','edge':'#263238','light':'#adb6b2','rust':'#b37837','screen':'#132c35','white':'#d9e4cf'}
def tile(name,base):
    im=Image.new('RGB',(32,32),base);d=ImageDraw.Draw(im)
    return im,d
def write_tex(name,im):im.save(TEX/(name+'.png'))
for name,base,edge,highlight in [('floor','#414d51','#29363b','#59656a'),('wall','#a4aca8','#667571','#bdc4b9'),('metal','#57615f','#394442','#7a8580')]:
    im,d=tile(name,base)
    # Deliberately sparse, repeatable pixel shapes; no photographic noise.
    d.rectangle((0,0,31,31),outline=edge);d.line((1,1,30,1),fill=highlight);d.line((1,1,1,30),fill=highlight)
    for x,y in [(3,3),(28,3),(3,28),(28,28)]:d.rectangle((x,y,x+1,y+1),fill=edge);d.point((x,y),fill=highlight)
    if name=='wall':
        d.rectangle((5,7,26,24),outline='#919d96');d.line((6,8,25,8),fill='#b6bdb2');d.rectangle((23,19,25,20),fill='#73877f')
    else:
        for x,y in [(8,10),(21,22),(14,26)]:d.line((x,y,x+2,y),fill=highlight)
    write_tex(name,im)
im,d=tile('trim','#454f4b');d.rectangle((0,0,31,3),fill='#b2b9ab');d.rectangle((0,28,31,31),fill='#283431');d.rectangle((0,6,31,8),fill='#76837a');write_tex('trim',im)
im,d=tile('hazard','#29363b')
for x in range(-32,64,12):d.polygon([(x,0),(x+6,0),(x+38,32),(x+32,32)],fill='#bc873e')
d.line((0,0,31,0),fill='#d5af6e');d.line((0,31,31,31),fill='#243034');write_tex('hazard',im)
im,d=tile('grate','#3a464b');d.rectangle((0,0,31,31),outline='#68746e',width=2)
for y in range(5,28,5):
    d.rectangle((4,y,27,y+2),fill='#1f2e35');d.line((5,y+3,27,y+3),fill='#65716c')
write_tex('grate',im)
im,d=tile('lamp','#49564f');d.rectangle((2,7,29,24),fill='#242f30');d.rectangle((4,10,27,21),fill='#d4dbc0');d.rectangle((5,12,26,18),fill='#faf2cf');d.line((6,10,25,10),fill='#939e84');write_tex('lamp',im)
im,d=tile('crate','#667065');d.rectangle((0,0,31,31),outline='#283731',width=2);d.rectangle((5,5,26,26),outline='#89917b',width=2);d.rectangle((12,3,19,5),fill='#2b3a35');d.rectangle((23,12,28,20),fill='#343f39');d.line((7,23,15,23),fill='#c1b68b');write_tex('crate',im)
im,d=tile('console','#192e33');d.rectangle((0,0,31,31),outline='#718479',width=2)
# Front uses pixels x=4..28, y=2..10; author inside that UV island at 32px/block.
d.rectangle((4,2,27,9),fill='#294951')
for y,end in [(3,24),(5,18),(7,21)]:
    d.point((6,y),fill='#c99849');d.line((9,y,end,y),fill='#9ecac0')
for x in [6,13,20]:d.rectangle((x,10,x+3,11),fill='#a4b6a5')
write_tex('console',im)
im,d=tile('damage','#14282d');d.rectangle((0,0,31,31),outline='#647e78')
# Display values belong to a separate text layer, never baked into repeated tiles.
write_tex('damage',im)
FACES=['north','south','east','west','up','down']
def box(a,b,t='metal',faces=None):
    x,y,z=a;X,Y,Z=b
    uv={'north':[16-X,16-Y,16-x,16-y],'south':[x,16-Y,X,16-y],'east':[16-Z,16-Y,16-z,16-y],'west':[z,16-Y,Z,16-y],'up':[x,z,X,Z],'down':[x,16-Z,X,16-z]}
    return {'from':a,'to':b,'faces':{f:{'texture':'#'+(faces or {}).get(f,t),'uv':uv[f]} for f in FACES}}
models={}
def add(n,e):models[n]=e
add('structure_light',[box([0,0,0],[16,16,16],'wall')]);add('floor',[box([0,0,0],[16,16,16],'floor')])
add('slab',[box([0,0,0],[16,8,16],'floor')]);add('slab_top',[box([0,8,0],[16,16,16],'floor')])
add('stairs',[box([0,0,0],[16,8,16],'floor'),box([0,8,8],[16,16,16],'floor')])
add('stairs_inner',[box([0,0,0],[16,8,16],'floor'),box([0,8,8],[16,16,16],'floor'),box([8,8,0],[16,16,8],'floor')])
add('stairs_outer',[box([0,0,0],[16,8,16],'floor'),box([8,8,8],[16,16,16],'floor')])
add('grate_panel',[box([0,0,0],[16,1,16],'metal',{'up':'grate'})]);add('hazard_panel',[box([0,0,0],[16,1,16],'metal',{'up':'hazard'})])
add('beam',[box([3,0,3],[13,2,13],'trim'),box([6,2,6],[10,14,10],'metal'),box([3,14,3],[13,16,13],'trim')])
add('truss',[box([0,1,6],[16,3,10],'trim'),box([0,13,6],[16,15,10],'trim'),box([0,3,6],[2,13,10]),box([7,3,6],[9,13,10]),box([14,3,6],[16,13,10])])
post=[box([6,0,6],[10,16,10],'trim')]
arms={'north':[[6,3,0,10,5,6],[6,12,0,10,14,6]],'south':[[6,3,10,10,5,16],[6,12,10,10,14,16]],'east':[[10,3,6,16,5,10],[10,12,6,16,14,10]],'west':[[0,3,6,6,5,10],[0,12,6,6,14,10]]}
add('rail_post',post)
for direction,parts in arms.items():add('rail_'+direction,[box(p[:3],p[3:],'trim') for p in parts])
for n,dirs in [('rail_straight',['east','west']),('rail_corner',['north','east']),('rail_t',['north','east','west'])]:add(n,post+sum(([box(p[:3],p[3:],'trim') for p in arms[d]] for d in dirs),[]))
add('gate_closed',[box([0,0,6],[2,16,10],'trim'),box([14,0,6],[16,16,10],'trim'),box([2,3,7],[14,5,9],'hazard'),box([2,12,7],[14,14,9],'hazard')])
add('gate_open',[box([0,0,6],[2,16,10],'trim'),box([14,0,6],[16,16,10],'trim'),box([1,3,8],[3,5,16],'hazard'),box([1,12,8],[3,14,16],'hazard')])
add('track_straight',[box([0,10,4],[16,12,12],'trim'),box([0,12,4],[16,16,6],'hazard'),box([0,12,10],[16,16,12],'metal')])
add('track_corner',[box([0,10,4],[12,12,12],'trim'),box([4,10,0],[12,12,4],'trim'),box([0,12,10],[12,16,12],'metal'),box([10,12,0],[12,16,10],'metal'),box([0,12,4],[4,16,6],'hazard'),box([4,12,0],[6,16,6],'hazard')])
add('conduit',[box([0,6,6],[16,10,10],'metal'),box([0,5,5],[2,11,11],'trim'),box([14,5,5],[16,11,11],'trim')])
add('console',[box([2,0,3],[14,2,13],'floor'),box([5,2,6],[11,11,11],'metal'),box([1,10,4],[15,15,14],'wall'),box([2,11,3],[14,15,4],'metal',{'north':'console'}),box([2,9,1],[14,11,6],'metal',{'up':'console'})])
add('damage_panel',[box([0,0,5],[16,16,9],'metal',{'north':'damage'}),box([0,0,4],[1,16,5],'trim'),box([15,0,4],[16,16,5],'trim')])
add('display_stand',[box([2,0,5],[14,2,11],'floor'),box([7,2,7],[9,16,9],'metal')])
add('spawn_pad',[box([0,0,0],[16,2,16],'floor'),box([1,2,1],[5,3,3],'lamp'),box([11,2,1],[15,3,3],'lamp'),box([1,2,13],[5,3,15],'lamp'),box([11,2,13],[15,3,15],'lamp')])
add('lamp',[box([1,0,4],[15,3,12],'metal'),box([2,0,5],[14,1,11],'lamp'),box([7,3,7],[9,10,9],'metal')])
add('track_lit',models['track_straight']+models['lamp'])
add('crate',[box([0,0,0],[16,16,16],'crate')])
alltex=sorted(p.stem for p in TEX.glob('*.png'))
manifest=[]
for name,elements in models.items():
    used=sorted({f['texture'][1:] for e in elements for f in e['faces'].values()})
    model={'ambientocclusion':True,'textures':{t:'destiny2mod:block/range_sample/'+t for t in used},'elements':elements,'display':{'gui':{'rotation':[30,225,0],'translation':[0,0,0],'scale':[.625,.625,.625]}}}
    model['textures']['particle']=model['textures'][used[0]]
    save(ASSET/f'models/block/range_sample/{name}.json',model)
    elems=[]
    for i,e in enumerate(elements):
        faces={f:{'uv':[v*2 for v in data['uv']],'texture':used.index(data['texture'][1:])} for f,data in e['faces'].items()}
        elems.append({'name':f'{name}_{i}','type':'cube','uuid':str(uuid.uuid5(uuid.NAMESPACE_URL,name+str(i))), 'from':e['from'],'to':e['to'],'faces':faces,'box_uv':False,'origin':[8,8,8],'rotation':[0,0,0],'shade':True,'visibility':True,'export':True})
    textures=[{'name':t+'.png','id':str(i),'uuid':str(uuid.uuid5(uuid.NAMESPACE_URL,t)),'width':32,'height':32,'uv_width':32,'uv_height':32,'source':'data:image/png;base64,'+base64.b64encode((TEX/(t+'.png')).read_bytes()).decode()} for i,t in enumerate(used)]
    save(OUT/f'blockbench/{name}.bbmodel',{'meta':{'format_version':'4.10','model_format':'java_block','box_uv':False},'name':name,'resolution':{'width':32,'height':32},'elements':elems,'outliner':[e['uuid'] for e in elems],'textures':textures})
    manifest.append({'model':name,'cubes':len(elements),'quads_before_culling':sum(len(e['faces']) for e in elements),'textures':used})
rail=[{'apply':{'model':'destiny2mod:block/range_sample/rail_post'}}]
for d in arms:rail.append({'when':{d:'true'},'apply':{'model':'destiny2mod:block/range_sample/rail_'+d}})
save(ASSET/'blockstates/range_sample_rail.json',{'multipart':rail})
save(ASSET/'blockstates/range_sample_slab.json',{'variants':{f'type={state}':{'model':'destiny2mod:block/range_sample/'+model} for state,model in [('bottom','slab'),('top','slab_top'),('double','floor')]}})
save(OUT/'manifest.json',{'status':'unregistered review sample','texture_resolution':[32,32],'models':manifest,'textures':alltex,'screen_values':'separate preview-only text objects, not live damage data'})
print('Authored',len(models),'model templates and',len(alltex),'32x32 materials:',OUT)
