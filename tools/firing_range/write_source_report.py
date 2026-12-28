"""Create a reproducible source inventory and measured dimensional anchors."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,hashlib
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
OUT=_project_path(ROOT/'art/firing_range/source_24238629')
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
bounds=read(OUT/'instance_bounds.json')
frame=[b for b in bounds if b['mesh']=='80B02B69' and b['min'][2]>-227 and b['max'][2]<-224]
lo=np.min([b['min'] for b in frame],axis=0);hi=np.max([b['max'] for b in frame],axis=0)
kit=[]
for tag,label in [('80B02B96','5 x 5 floor module'),('80B02ED4','2.5 x 2.5 floor module'),('80B02DF1','1.5 x 3 inset panel'),('80B02DFD','narrow structural rail'),('80B03390','solid edge beam; formerly misidentified as guardrail'),('80B03618','control pedestal'),('80B02B69','truss')]:
    matching=[b for b in bounds if b['mesh']==tag and b['map']=='80B038C0']
    source=read(OUT/'meshes'/f'{tag}.json')
    kit.append(dict(mesh=tag,label=label,instances=len(matching),example_world_bounds=matching[0],materials=sorted({p['material'] for p in source['parts']})))
packages=[]
for p in sorted(_project_path(Path('E:/SteamLibrary/steamapps/common/Destiny 2/packages')).glob('*tower_shooting_range*.pkg')):
    packages.append(dict(file=str(p),size=p.stat().st_size,sha256=hashlib.file_digest(p.open('rb'),'sha256').hexdigest()))
manifest=dict(steam_build_id='24238629',version_scope='current local installation; online latest build not verified',activity_name='tower_shooting_range',activity_tag='80B03CF2',bubble_tag='80B03CC2',packages=packages,static_maps=[dict(hash=m['hash'],instances=len(m['instances']),mesh_references=m['mesh_count']) for m in read(OUT/'static_instances.json')],unique_static_meshes=len(list((OUT/'meshes').glob('*.json'))),static_geometry_failures=read(OUT/'extraction_failures.json'),measurable_instances=len(bounds),source_units='Unscaled native XYZ, Z up. Values below are source units, not a screenshot estimate.',suspended_frame=dict(mesh='80B02B69',instances=[b['index'] for b in frame],min=lo.tolist(),max=hi.tolist(),size=(hi-lo).tolist()),kit=kit,texture_files_verified=len(read(OUT/'decoded_textures.json')),limitations=['Activity root decoder does not parse this build; static map/bubble/table schemas are decoded independently.','Rendered preview contains original static geometry in diagnostic colours, not original materials or Minecraft output.','Four instances reference meshes with no exported visible parts; excluded from bounds.','Dynamic gameplay entities and their rendered screens are not included in the Blender preview.','Dimension conversion, custom block reconstruction and game-side migration are pending.'])
(OUT/'source_manifest.json').write_text(json.dumps(manifest,indent=2,ensure_ascii=False),encoding='utf-8')
print('Source manifest:',OUT/'source_manifest.json')
