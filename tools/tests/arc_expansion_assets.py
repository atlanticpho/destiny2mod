"""Ground-contact poses, editable exports, official glyph provenance and shipped effects."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,sys,hashlib,zipfile
from pathlib import Path
import numpy as np
from PIL import Image
R=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(R/'tools')))
from revise_arc_reference import rotation,sample
art=_project_path(R/'art/guardian_animations')
project=json.loads((art/'guardian_fists_mc_rig.bbmodel').read_text(encoding='utf-8'))
origins={g['name']:np.array(g['origin']) for g in project['groups']}
for name,tick in [('fists_land',3),('fists_cast',8)]:
    a=next(a for a in project['animations'] if a['name']==name)
    bones={b['name']:b for b in a['animators'].values()}
    def at(name,channel):return np.array(sample([k for k in bones[name]['keyframes'] if k['channel']==channel],tick))
    for name in ['rightArm','leftArm','rightLeg','leftLeg']:
        matrix=rotation(at(name,'rotation'));bend=rotation(at(name+'__bend','rotation'))
        end=origins[name]+at(name,'position')+matrix@np.array([0,-6,0])+matrix@bend@np.array([0,-6,0])
        # Artist's 2026-09-11 landing revision raises the trailing feet while the fists
        # remain near the floor. Do not force the previous flat-footed pose back in.
        assert abs(end[1])<3,(name,'outside landing envelope',end)
    assert at('torso','position')[1]<-5,'Slam only animates arms'
resource=_project_path(R/'src/main/resources/assets/destiny2mod')
with zipfile.ZipFile(_project_path(R/'build/libs/destiny2mod-1.0.0.jar')) as jar:
    for name in ['native_245048_thunderclap_abf6','thunderclap_release']:
        path='guardian_animations/'+name+'.json'
        assert (resource/path).read_bytes()==jar.read('assets/destiny2mod/'+path)
    release=json.loads((resource/'guardian_animations/thunderclap_release.json').read_bytes())
    assert release['source_actions'][0]['clip']=='80A8ABF9' and release['length_ticks']==22
    assert 'assets/destiny2mod/guardian_animations/thunderclap_charge.json' not in jar.namelist()
    for p in (_project_path(R/'art/effects/snowstorm')).glob('*.particle.json'):
        assert p.read_bytes()==jar.read('assets/destiny2mod/guardian_effects/'+p.name),'Stale effect export'
    for name in ['flashbang_grenade','lightning_grenade']:
        model=json.loads(jar.read('assets/destiny2mod/models/effect/'+name+'.json'))
        editor=json.loads((_project_path(R/'art/abilities'/(name+'.bbmodel'))).read_text(encoding='utf-8'))
        assert len(model['cubes'])==len(editor['elements'])
        for cube,element in zip(model['cubes'],editor['elements']):
            for field in ['from','to','origin','rotation']:assert cube[field]==element[field]
    audit=json.loads((_project_path(R/'docs/guardian-skill-icon-sources.json')).read_text())
    assert len(audit)==11
    for name,entry in audit.items():
        raw=(_project_path(R/'art/abilities/official_icons'/(name+'.png'))).read_bytes()
        png=jar.read('assets/destiny2mod/textures/gui/inspect/icons/ability/'+name+'.png')
        assert hashlib.sha256(raw).hexdigest()==entry['sourceSha256']
        assert hashlib.sha256(png).hexdigest()==entry['resourceSha256']
        image=Image.open(resource/'textures/gui/inspect/icons/ability'/(name+'.png'))
        # Official inventory icons retain their opaque backgrounds; super diamonds have alpha.
        expected_alpha=(0,255) if name in ('fists_of_havoc','thundercrash') else (255,255)
        assert image.width==image.height and image.width>=64 and image.mode=='RGBA' and image.getchannel('A').getextrema()==expected_alpha
        assert entry['url'].startswith('https://www.bungie.net/common/destiny2_content/icons/')
print('PASS: full-body ground contact, Thunderclap export, new models/effects and eleven official HUD glyphs')
