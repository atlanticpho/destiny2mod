"""Author native Pixel Composer nodes; pixels are rendered/exported by Pixel Composer."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy,json,math,random,struct,zlib
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[1]
OUT=_project_path(ROOT/'art/effects/pixel_composer')
def read(path): return json.loads(path.read_text(encoding='utf-8-sig').rstrip('\0'))
d=read(_project_path(ROOT/'art/effects/source_templates/arc-source.json'))
saber=next(n for n in d['nodes'] if n['type']=='Node_MK_Saber')
composite=next(n for n in read(_project_path(ROOT/'art/effects/source_templates/pxc-compose.json'))['nodes'] if n['type']=='Node_Composite')
export=next(n for n in read(_project_path(ROOT/'art/effects/source_templates/pxc-sample.json'))['nodes'] if n['type']=='Node_Export')
def val(inp,value,unit=0):
    inp['r']={'d':value};inp['unit']=unit;inp['m']=1
    inp.pop('from_node',None);inp.pop('from_index',None)
def segment(a,b,frame,index,width=1.0):
    n=copy.deepcopy(saber);n.update(id=f'arc_{frame}_{index}',iname=f'Arc{frame}_{index}',name=f'Frame {frame+1} / branch {index}',x=frame*240,y=index*80)
    n['attri']['show_preview']=False
    val(n['inputs'][0],[256,128]);n['inputs'][0]['attri']['use_project_dimension']=0
    val(n['inputs'][1],a);val(n['inputs'][2],b);val(n['inputs'][3],width)
    val(n['inputs'][4],json.dumps({'keys':[{'time':0.,'value':float(0xffffddaa)}],'type':0}))
    val(n['inputs'][5],1.3);val(n['inputs'][8],2.8)
    return n
nodes=[]
for frame in range(8):
    rng=random.Random(431+frame);ox=frame%4*64;oy=frame//4*64
    points=[(ox+6+i*6.5,oy+32+(rng.uniform(-12,12) if i not in (0,8) else 0)) for i in range(9)]
    lines=list(zip(points,points[1:]))
    for k in (2,4,6):
        a=points[k];b=(a[0]+rng.uniform(-8,8),a[1]+(-1 if k%4 else 1)*12)
        c=(b[0]+rng.uniform(-5,5),min(oy+58,max(oy+6,b[1]+(-8 if b[1]<a[1] else 8))))
        lines.extend([(a,b),(b,c)])
    for i,(a,b) in enumerate(lines):nodes.append(segment(a,b,frame,i,1.1 if i<8 else .65))
c=copy.deepcopy(composite);c.update(id='arc_atlas',iname='ArcAtlas',name='Guardian arc - 8 frame atlas',x=2020,y=80)
c['inputs']=c['inputs'][:3]
val(c['inputs'][2],[256,128]);c['inputs'][2]['attri']['use_project_dimension']=0
layer=composite['inputs'][3:11]
for i,n in enumerate(nodes):
    ins=copy.deepcopy(layer);ins[0]['from_node']=n['id']
    val(ins[1],[0,0]);val(ins[6],[0,0]);val(ins[7],i)
    c['inputs'].extend(ins)
c['attri'].update(layer_visible=[True]*len(nodes),layer_selectable=[True]*len(nodes),layer_order=list(range(len(nodes))))
nodes.append(c)
e=copy.deepcopy(export);e.update(id='arc_export',iname='ArcExport',name='Export guardian_arc.png',x=2320,y=80)
e['attri']['clear_directory']=False
e['inputs'][0]['from_node']=c['id'];e['inputs'][0]['from_index']=0
val(e['inputs'][1],str(OUT).replace('\\','/')+'/');val(e['inputs'][2],'%dguardian_arc');val(e['inputs'][3],0);val(e['inputs'][12],[0,0])
nodes.append(e)
d['nodes']=nodes;d['previewNode']=c['id'];d['inspectingNode']=e['id'];d['attributes']['surface_dimension']=[256,128]
d['attributes']['export_dir']=str(OUT);d['animator'].update(frames_total=1,framerate=20,frame_range_start=0,frame_range_end=0)
seed=(OUT/'arc_source.pxc').read_bytes();offset=struct.unpack_from('<I',seed,4)[0]
(OUT/'guardian_arc.pxc').write_bytes(seed[:offset]+zlib.compress(json.dumps(d).encode()+b'\0'))
print('Authored',len(nodes),'native nodes')
