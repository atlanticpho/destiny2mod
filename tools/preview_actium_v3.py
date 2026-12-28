
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,json
from pathlib import Path
sys.path.insert(0,'art/brave_titan/tools')
from bb_bridge import ev,call,shot
out=_project_path(Path('art/actium_war_rig/cube_v3/female'))
for view,pos in [('front_close',[-38,26,-65]),('back_close',[38,26,65])]:
 call('set_camera_angle',{'position':pos,'target':[0,18.5,0],'projection':'orthographic'})
 ev('(()=>{Preview.selected.camOrtho.zoom=1.5;Preview.selected.camOrtho.updateProjectionMatrix();return true;})()')
 shot(out/(view+'.png'))
print('Saved close Actium previews')
