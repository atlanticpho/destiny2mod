"""Native Pixel Composer Saber/composite graphs; render/export only inside Pixel Composer."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy,json,math,struct,zlib,random
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[1];OUT=_project_path(ROOT/'art/effects/pixel_composer')
def read(p):return json.loads(p.read_text(encoding='utf-8-sig').rstrip('\0'))
base=read(_project_path(ROOT/'art/effects/source_templates/arc-source.json'))
saber=next(n for n in base['nodes'] if n['type']=='Node_MK_Saber')
composite=next(n for n in read(_project_path(ROOT/'art/effects/source_templates/pxc-compose.json'))['nodes'] if n['type']=='Node_Composite')
export=next(n for n in read(_project_path(ROOT/'art/effects/source_templates/pxc-sample.json'))['nodes'] if n['type']=='Node_Export')
def val(i,v):i['r']={'d':v};i['unit']=0;i['m']=1;i.pop('from_node',None);i.pop('from_index',None)
seed=(OUT/'arc_source.pxc').read_bytes();offset=struct.unpack_from('<I',seed,4)[0]
for style in ('light_core','energy_ring','impact_sparks','lift_wisp'):
 d=copy.deepcopy(base);nodes=[]
 def line(a,b,width,glow=2):
  n=copy.deepcopy(saber);i=len(nodes);n.update(id=f'n{i}',iname=f'N{i}',name=style+str(i),x=(i%8)*200,y=(i//8)*100);n['attri']['show_preview']=False
  val(n['inputs'][0],[256,128]);n['inputs'][0]['attri']['use_project_dimension']=0
  val(n['inputs'][1],a);val(n['inputs'][2],b);val(n['inputs'][3],width)
  val(n['inputs'][4],json.dumps({'keys':[{'time':0.,'value':float(0xffffffff)}],'type':0}));val(n['inputs'][5],1.0);val(n['inputs'][8],glow);nodes.append(n)
 for f in range(8):
  x=f%4*64+32;y=f//4*64+32;phase=f/8*math.tau
  if style=='light_core':
   line([x-.2,y],[x+.2,y],8+math.sin(phase)*.6,5.5)
   for k in range(16):
    a=k*math.tau/16;z=(k+1)*math.tau/16;r=13+math.sin(phase)*.6
    line([x+r*math.cos(a),y+r*math.sin(a)],[x+r*math.cos(z),y+r*math.sin(z)],.6,2)
  elif style=='energy_ring':
   for k in range(24):
    a=k*math.tau/24;z=(k+1)*math.tau/24;r=20+math.sin(phase)*1.3
    line([x+r*math.cos(a),y+r*math.sin(a)],[x+r*math.cos(z),y+r*math.sin(z)],.65,2)
  elif style=='impact_sparks':
   rng=random.Random(f+97)
   for k in range(7):
    a=k*math.tau/7+phase*.2;r=5+f*1.8;end=r+5+rng.random()*5
    line([x+r*math.cos(a),y+r*math.sin(a)],[x+end*math.cos(a),y+end*math.sin(a)],.65,1.6)
  else:
   for k in range(10):
    a=(x+math.sin(phase+k*.4)*2,y+18-k*3);b=(x+math.sin(phase+(k+1)*.4)*2,y+15-k*3)
    line(a,b,.4+k*.22,2.5)
 c=copy.deepcopy(composite);c.update(id='atlas',iname='Atlas',name=style+' eight frames',x=1900,y=100);c['inputs']=c['inputs'][:3];val(c['inputs'][2],[256,128]);c['inputs'][2]['attri']['use_project_dimension']=0
 for i,n in enumerate(nodes):
  ins=copy.deepcopy(composite['inputs'][3:11]);ins[0]['from_node']=n['id'];val(ins[1],[0,0]);val(ins[6],[0,0]);val(ins[7],i);c['inputs'].extend(ins)
 c['attri'].update(layer_visible=[True]*len(nodes),layer_selectable=[True]*len(nodes),layer_order=list(range(len(nodes))))
 nodes.append(c);e=copy.deepcopy(export);e.update(id='export',iname='Export',name='Export '+style,x=2200,y=100);e['attri']['clear_directory']=False;e['inputs'][0]['from_node']='atlas';e['inputs'][0]['from_index']=0
 val(e['inputs'][1],str(OUT).replace('\\','/')+'/');val(e['inputs'][2],'%d'+style);val(e['inputs'][3],0);val(e['inputs'][12],[0,0]);nodes.append(e)
 d.update(nodes=nodes,previewNode='atlas',inspectingNode='export');d['attributes']['surface_dimension']=[256,128];d['attributes']['export_dir']=str(OUT);d['animator'].update(frames_total=1,framerate=20,frame_range_start=0,frame_range_end=0)
 (OUT/(style+'.pxc')).write_bytes(seed[:offset]+zlib.compress(json.dumps(d).encode()+b'\0'));print(style,len(nodes))
