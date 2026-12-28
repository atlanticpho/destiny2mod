"""Roundtrip all new authored clips and verify the shipped class assets."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import json,sys,zipfile,hashlib
from PIL import Image
r=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(r/'tools'))
from guardian_blockbench import import_project
project=_project_path(r/'art/guardian_animations/guardian_hunter_warlock_mc_rig.bbmodel')
d=json.loads(project.read_text(encoding='utf-8'))
lengths={a['name']:round(a['length']*20) for a in d['animations']}
assert len(lengths)==18
out=_project_path(r/'build/arc-classes/roundtrip')
import_project(project,out,lengths)
with zipfile.ZipFile(_project_path(r/'build/libs/destiny2mod-1.0.0.jar')) as jar:
 for name,length in lengths.items():
  clip=json.loads((out/(name+'.json')).read_text())
  assert clip==json.loads(jar.read('assets/destiny2mod/guardian_animations/'+name+'.json')),name
  assert clip['length_ticks']==length
 for name in ('light_core','energy_ring','impact_sparks','lift_wisp','storm_bolt','storm_burst'):
  path='textures/particle/'+name+'.png'
  assert jar.read('assets/destiny2mod/'+path)==(_project_path(r/'art/effects/pixel_composer'/(name+'.png'))).read_bytes()
  im=Image.open(r/'src/main/resources/assets/destiny2mod'/path)
  assert im.width==2*im.height and im.width>=256 and im.getchannel('A').getextrema()[0]==0
 for p in (_project_path(r/'art/effects/snowstorm')).glob('*.particle.json'):
  assert p.read_bytes()==jar.read('assets/destiny2mod/guardian_effects/'+p.name)
 assert 'assets/destiny2mod/armor_models/arc_staff/model.json' in jar.namelist()
 for c in ('ability/ArcClassAbilities','client/gui/GuardianSkillScreen','network/SkillSelectionPacket','network/ArcVisualPacket','network/AttackReleasePacket'):
  assert 'com/atlanticpho/destiny2mod/'+c+'.class' in jar.namelist()
print('PASS: eighteen editable clips match JAR, native effect exports, Arc Staff and skill screen packaged')
