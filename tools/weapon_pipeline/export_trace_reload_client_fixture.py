"""Build actual-client reload expectations from the owned original object poses.

This fixture never supplies animation data to the runtime. The client compares
its rendered bones with these independently re-evaluated source samples.
"""
import argparse
from pathlib import Path
import numpy as np
from export_animations import local_channels
from source_motion import read,write,sha


def export(repo,output):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    repo=Path(repo);resources=repo/'src/main/resources/assets/destiny2_gunpack'
    cases=[]
    for identity,tag in ((4103414242,'80A8A395'),(1363238943,'80A8A43C')):
        slug=f'weapon_{identity}'
        root=Path(f'E:/A1/weapons/workbench/{identity}/runs/latest_20261007_{identity}')
        rigpath=root/'converted/first_person/rig.json';rig=read(rigpath)
        skeleton=read(root/'converted/native'/f'{slug}_player_rig.json')['source']
        source=root/'animation_research/player_decoded'/f'{tag}.npz'
        poses=np.load(source)['object_poses']
        channels,error,_=local_channels(poses,skeleton,rig,rig['source_roles']['camera'])
        animationpath=resources/'animations'/f'{slug}_native.animation.json'
        animation=read(animationpath)['animations'][f'native.{tag.lower()}']
        times=sorted(map(float,animation['bones']['lefthand']['rotation']))
        if len(times)!=len(poses) or error>1e-5:raise ValueError('Source timing/mapping mismatch')
        nodes={name:{kind:np.asarray(values).tolist() for kind,values in track.items()}
               for name,track in channels.items() if name in animation['bones']}
        for ammo in (1,0):
            cases.append(dict(weapon=slug,ammo=ammo,clip=f'native.{tag.lower()}',
                length=animation['animation_length'],times=times,nodes=nodes,
                source=dict(path=str(source),sha256=sha(source.read_bytes()),rig_sha256=sha(rigpath.read_bytes()),
                            installed_animation_sha256=sha(animationpath.read_bytes())),
                source_roundtrip_error=error))
    report=dict(schema=1,contract='original object poses mapped independently; rendered MC consumer only',
                inject_runtime=False,cases=cases)
    write(output,report);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--repo',default='.',type=Path);p.add_argument('--out',required=True,type=Path)
    a=p.parse_args();r=export(a.repo,a.out);print('Original reload client cases:',len(r['cases']))
