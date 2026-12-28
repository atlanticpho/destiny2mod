
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,json,base64
from pathlib import Path
sys.path.insert(0,'art/brave_titan/tools')
from bb_bridge import ev,call,shot,ROOT
from export_player_armor import bake
out=_project_path(ROOT/'art/arc_staff');out.mkdir(exist_ok=True)
call('create_project',{'name':'guardian_arc_staff','format':'bedrock'})
ev('(()=>{Project.texture_width=128;Project.texture_height=128;Project.box_uv=false;return true;})()')
call('create_texture',{'name':'arc_staff.png','width':128,'height':128,'fill_color':'#b6edff','layer_name':'Arc metal'})
ev('(()=>{const t=Texture.all[0];t.canvas.width=128;t.canvas.height=128;const c=t.canvas.getContext("2d");["#233b55","#79d9ff","#edffff","#b6edff"].forEach((color,i)=>{c.fillStyle=color;c.fillRect(i*32,0,32,128)});t.updateChangesAfterEdit();return true;})()')
call('add_group',{'name':'right_arm','origin':[-5,22,0],'rotation':[0,0,0],'parent':'root','shade':True})
parts=[('shaft',[-5.45,-5,-.45],[-4.55,29,.45],0),('grip',[-5.7,9,-.7],[-4.3,15,.7],0)]
for y in (-5,-3,5,19,27,29):parts.append(('collar'+str(y),[-5.8,y,-.8],[-4.2,y+.7,.8],1))
for y in (-7,30):
 for side in (-1,1):parts.append(('prong'+str(y)+str(side),[-5+side*.85-.3,y,-.55],[-5+side*.85+.3,y+3,.55],2))
for name,a,b,col in parts:
 call('place_cube',{'elements':[{'name':name,'from':a,'to':b,'origin':[-5,12,0]}],'group':'right_arm','texture':'arc_staff.png','faces':[{'face':f,'uv':[col*32+1,1,col*32+30,30]} for f in ['north','south','east','west','up','down']]})
res=call('export_model',{'codec_id':'project','max_content_length':2000000});raw=json.loads(res['content'][0]['text'])['content'];(out/'guardian_arc_staff.bbmodel').write_text(raw,encoding='utf-8');d=json.loads(raw)
texture=_project_path(ROOT/'src/main/resources/assets/destiny2mod/textures/armor/arc_staff.png')
for c in call('get_texture')['content']:
 if c['type']=='image':texture.write_bytes(base64.b64decode(c['data']));(out/'arc_staff.png').write_bytes(texture.read_bytes())
v=[]
for cube in d['elements']:v.extend(bake(cube,'right_arm'))
dest=_project_path(ROOT/'src/main/resources/assets/destiny2mod/armor_models/arc_staff/model.json');dest.parent.mkdir(exist_ok=True);dest.write_text(json.dumps({'schema':1,'texture':'destiny2mod:textures/armor/arc_staff.png','batches':[{'bone':'right_arm','segment':'lower','vertices':v}]}),encoding='utf-8')
call('set_camera_angle',{'position':[-30,22,-60],'target':[-5,12,0],'projection':'orthographic'});ev('(()=>{Preview.selected.camOrtho.zoom=.8;Preview.selected.camOrtho.updateProjectionMatrix();Project.saved=true;return true;})()');shot(out/'preview.png');print('Staff cubes',len(d['elements']))
