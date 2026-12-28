
# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json,sys,zipfile
from pathlib import Path
R=_project_path(Path(__file__)).resolve().parents[2];sys.path.insert(0,str(_project_path(R/'tools')))
from guardian_blockbench import import_project
durations={'ballistic_slam':40,'ballistic_land':10,**{'thruster_'+d:8 for d in ['forward','back','left','right']}}
out=_project_path(R/'build/arc-mobility/roundtrip')
import_project(_project_path(R/'art/guardian_animations/guardian_arc_mobility_mc_rig.bbmodel'),out,durations)
with zipfile.ZipFile(_project_path(R/'build/libs/destiny2mod-1.0.0.jar')) as jar:
    for name,length in durations.items():
        d=json.loads((out/(name+'.json')).read_text());assert d==json.loads(jar.read('assets/destiny2mod/guardian_animations/'+name+'.json'))
        assert d['length_ticks']==length and 'body.position' not in d['tracks'] and 'body.rotation' not in d['tracks']
        for track,frames in d['tracks'].items():assert all(abs(v)<1e-3 for v in frames[-1][1:]),(name,track,'incomplete recovery')
    for name in ['ballistic_impact','thruster_trail']:
        assert (_project_path(R/'art/effects/snowstorm'/(name+'.particle.json'))).read_bytes()==jar.read('assets/destiny2mod/guardian_effects/'+name+'.particle.json')
    for name in ['ballistic_slam','thruster']:assert 'assets/destiny2mod/textures/gui/inspect/icons/ability/'+name+'.png' in jar.namelist()
    for name in ['ability/ArcMobility','ability/ArcClassSelection','network/ThrusterRequestPacket']:assert 'com/atlanticpho/destiny2mod/'+name+'.class' in jar.namelist()
print('PASS: six editable mobility clips, neutral recovery, official icons, effects and server packet packaged')
