"""Export independent unrounded Python mapper fixtures for all installed rigs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from source_motion import read,write,sha
from export_animations import local_channels,JSON_REFLECTION,RUNTIME_BASIS


def run():
    folder=_project_path(Path('build/ads-native-fire-20261006/portable-rig'))
    native=read(folder/'fixtures.json');indices={w['weapon']:w['fixture_index'] for w in native['weapons']}
    result=[]
    for row in read('build/weapon-recoil-all-20261005/inventory-verification.json')['weapons']:
        root=_project_path(Path(row['root']));path=_project_path(root/'converted/first_person/rig.json')
        if not path.exists():path=_project_path(root/'converted/rig.json')
        rig=read(path);owner=native['fixtures'][indices[row['weapon']]];skeleton=owner['rig']['skeleton']
        selected=sorted({0,1,8,16,*np.linspace(17,len(owner['samples'])-1,8).astype(int).tolist()})
        poses=np.asarray([owner['samples'][i]['expected_object_poses'] for i in selected])
        channels,roundtrip,_=local_channels(poses,skeleton,rig,2)
        rest={}
        for bone in rig['source']:
            parent=bone['parent'];origin=np.asarray(bone['position'])
            if parent!=-1:origin=origin-rig['source'][parent]['position']
            rest[rig['bone_names'][str(bone['index'])]]=RUNTIME_BASIS@origin*rig.get('units_per_metre',16)
        for name,hand in rig.get('hands',{}).items():rest[name]=JSON_REFLECTION@hand['rest_pivot_pixels']
        samples=[]
        for j,i in enumerate(selected):
            expected={}
            for name,values in channels.items():
                rot=Rotation.from_euler('xyz',values['rotation'][j],degrees=True)
                matrix=np.eye(4);matrix[:3,:3]=rot.as_matrix()*values['scale'][j]
                matrix[:3,3]=rest[name]+JSON_REFLECTION@values['position'][j]
                expected[name]=dict(position=values['position'][j].tolist(),rotation_xyzw=rot.as_quat().tolist(),
                    scale=values['scale'][j].tolist(),rest=rest[name].tolist(),matrix=matrix.tolist())
            samples.append(dict(label=owner['samples'][i]['label'],object_poses=poses[j].tolist(),expected=expected))
        result.append(dict(weapon=row['weapon'],weapon_rig=rig,source_skeleton=skeleton,samples=samples,
            rig_source=dict(path=str(path),sha256=sha(path.read_bytes())),python_roundtrip=roundtrip))
    write(folder/'mapper-fixtures.json',dict(schema=1,weapons=result,
        exporter_sha256=sha(_project_path(Path('tools/weapon_pipeline/export_animations.py')).read_bytes()),rounded=False))
    print(len(result),sum(len(r['samples']) for r in result),flush=True)


if __name__=='__main__':run()
