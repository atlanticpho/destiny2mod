
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json
p=_project_path(Path('tools/build_arc_class_effects.py'));s=p.read_text().replace("'rotate_xyz' if flat","'emitter_transform_xz' if flat");p.write_text(s)
for folder in ('art/effects/snowstorm','src/main/resources/assets/destiny2mod/guardian_effects'):
 for name in ('healing_rift','empowering_rift'):
  p=_project_path(Path(folder))/(name+'.particle.json');s=p.read_text().replace('rotate_xyz','emitter_transform_xz');p.write_text(s)
r=_project_path(Path('src/main/java/com/atlanticpho/destiny2mod'))
p=r/'client/effects/SnowstormDefinition.java';s=p.read_text();s=s.replace('public final boolean stretch,loop;','public final boolean stretch,loop,groundPlane;');s=s.replace('if(!bill.get("facing_camera_mode").getAsString().equals("lookat_xyz"))throw new IllegalArgumentException("Only Look at XYZ is supported");','groundPlane=bill.get("facing_camera_mode").getAsString().equals("emitter_transform_xz");\n        if(!groundPlane&&!bill.get("facing_camera_mode").getAsString().equals("lookat_xyz"))throw new IllegalArgumentException("Unsupported facing mode");');p.write_text(s)
p=r/'client/effects/SnowstormEffects.java';s=p.read_text();s=s.replace('Vec3 up=right.cross(forward).normalize();double a=', 'Vec3 up=right.cross(forward).normalize();if(d.groundPlane){right=new Vec3(1,0,0);up=new Vec3(0,0,1);}double a=');p.write_text(s)
p=r/'client/render/OrbRenderer.java';s=p.read_text().replace('textures/particle/guardian_arc.png','textures/particle/light_core.png').replace('pose.popPose();','SnowstormEffects.draw("orb_halo",orb.tickCount+partial,true,orb.getId(),pose,BUFFERS,camera.subtract(position));pose.popPose();');p.write_text(s)
