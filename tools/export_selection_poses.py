"""Export actual menu armor and held weapons as editable, textured Blockbench meshes.
Run in Blender for the same quaternion/IK math used by the menu renderer.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,base64,uuid,math
from pathlib import Path
from mathutils import Matrix,Vector

R=_project_path(Path(__file__)).resolve().parents[1];A=_project_path(R/'src/main/resources/assets')
OUT=_project_path(R/'art/class_selection_poses/20260912');OUT.mkdir(parents=True,exist_ok=True)
def uid(n):return str(uuid.uuid5(uuid.NAMESPACE_URL,'d2/selection/'+n))
def point(v):return [round(v[0]*16,6),round(24-v[1]*16,6),round(v[2]*16,6)]
def arm(side,hand):
 s=Vector((side*.3125,.125,0));d=Vector(hand)-s;distance=max(.126,min(.624,d.length));d.normalize()
 along=(.25**2-.375**2+distance**2)/(2*distance);rad=Vector((side*.7,.5,.05))-s;rad-=d*rad.dot(d);rad.normalize()
 e=s+d*along+rad*math.sqrt(max(0,.25**2-along**2));w=s+d*distance
 return (Matrix.Translation(s)@Vector((0,1,0)).rotation_difference((e-s).normalized()).to_matrix().to_4x4(),
         Matrix.Translation(e)@Vector((0,1,0)).rotation_difference((w-e).normalized()).to_matrix().to_4x4()@Matrix.Translation((0,-.25,0)),s,e,w)
for kind,setname,sex,gun,rhand,lhand,direction in [
 ('titan','brave_titan','male','sweetbusiness',(-.17,.53,-.28),(.28,.66,-.36),(.95,.27,-.17)),
 ('hunter','daring_hunter','female','sunshot',(-.47,.43,-.15),(.4,.43,-.2),(-.72,-.6,-.34)),
 ('warlock','wise_warlock','male','riskrunner',(-.37,.7,-.1),(.42,.35,-.2),(-.3,.94,-.17))]:
 textures=[];elements=[];groups={};ra=arm(-1,rhand);la=arm(1,lhand)
 def group(name,origin):
  g=dict(name=name,uuid=uid(kind+'/'+name),origin=point(origin),rotation=[0,0,0],export=True,visibility=True,children=[]);groups[name]=g;return g
 root=group('guardian',(0,0,0));body=group('body',(0,.375,0));root['children'].append(body)
 for n,o in [('head',(0,0,0)),('right_leg',(-.11875,.75,0)),('left_leg',(.11875,.75,0))]:body['children'].append(group(n,o))
 for side,a in [('right',ra),('left',la)]:
  upper=group(side+'_upper_arm',a[2]);lower=group(side+'_forearm',a[3]);upper['children'].append(lower);body['children'].append(upper)
 weapon=group('weapon_'+gun,ra[4]);groups['right_forearm']['children'].append(weapon)
 def texture(path):
  from struct import unpack
  data=path.read_bytes();w,h=unpack('>II',data[16:24])
  index=len(textures);textures.append(dict(name=path.name,id=str(index),uuid=uid(kind+'/'+str(path)),source='data:image/png;base64,'+base64.b64encode(data).decode(),mode='bitmap',saved=False,particle=False,width=w,height=h,uv_width=w,uv_height=h));return index,w,h
 def mesh(name,values,stride,tex,tr,parent):
  index,w,h=tex;verts={};lookup={};faces={}
  for face in range(0,len(values),stride*8):
   keys=[];uv={}
   for i in range(face,face+stride*8,8):
    p=point(tr@Vector(values[i:i+3]));key=tuple(p)
    if key not in lookup:lookup[key]='v'+str(len(verts));verts[lookup[key]]=p
    k=lookup[key];keys.append(k);uv[k]=[values[i+3]*w,values[i+4]*h]
   if len(set(keys))<3:continue
   faces['f'+str(len(faces))]=dict(vertices=list(reversed(keys)),uv=uv,texture=index)
  element=dict(name=name,type='mesh',uuid=uid(kind+'/'+name),origin=[0,0,0],rotation=[0,0,0],visibility=True,vertices=verts,faces=faces)
  elements.append(element);parent['children'].append(element['uuid'])
 for p in sorted((A/'destiny2mod/armor_models'/setname/sex).glob('*.json')):
  data=json.loads(p.read_text());ns,path=data['texture'].split(':');tex=texture(A/ns/path)
  for i,b in enumerate(data['batches']):
   bone=b['bone'];lower=b['segment']=='lower';tr=Matrix.Identity(4);parent=body
   if bone in ('right_arm','left_arm'):
    side=bone.split('_')[0];a=ra if side=='right' else la;tr=a[int(lower)];parent=groups[side+('_forearm' if lower else '_upper_arm')]
   elif bone in ('right_leg','left_leg'):
    tr=Matrix.Translation((-.11875 if bone=='right_leg' else .11875,.75,0));parent=groups[bone]
   elif bone=='head':parent=groups['head']
   mesh(p.stem+'_'+str(i),b['vertices'],4,tex,tr,parent)
 path=A/'destiny2_gunpack/textures/gun/uv/sweetbussiness.png' if kind=='titan' else A/'destiny2mod/class_weapons'/f'{gun}_color.png'
 tr=Matrix.Translation(ra[4])@Vector((0,0,-1)).rotation_difference(Vector(direction).normalized()).to_matrix().to_4x4()
 mesh(gun,json.loads((A/'destiny2mod/class_weapons'/f'{gun}.json').read_text())['vertices'],3,texture(path),tr,weapon)
 doc=dict(meta={'format_version':'4.10','model_format':'free','box_uv':False},name=kind+'_selection_with_'+gun,resolution={'width':1024,'height':1024},elements=elements,outliner=[root],textures=textures,animations=[])
 # Geometry is posed in world space, pivots are the actual shoulder/elbow/wrist.
 # Zero animation rotations therefore reproduce the current menu exactly.
 animators={g['uuid']:dict(name=n,type='bone',keyframes=[dict(uuid=uid(kind+'/'+n+'/pose'),channel='rotation',time=0,interpolation='linear',data_points=[{'x':'0','y':'0','z':'0'}])]) for n,g in groups.items()}
 doc['animations']=[dict(uuid=uid(kind+'/pose'),name='selection_pose',loop='hold',override=False,length=1,snapping=20,animators=animators)]
 file=OUT/(kind+'_selection.bbmodel');file.write_text(json.dumps(doc,separators=(',',':')),encoding='utf-8');print(file,len(elements),'meshes',len(textures),'embedded textures')
