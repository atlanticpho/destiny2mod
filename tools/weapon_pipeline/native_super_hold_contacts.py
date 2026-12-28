"""Original Solar contact points, with model-root and legacy grip-frame evidence."""
import struct
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from catalog_body_actions import EV,ASSETS,read,write,digest
from trace_action_graph import typed
from trace_player import resource

C=np.array([[0,1,0],[0,0,-1],[-1,0,0]],float)
def matrix(v):
    m=np.eye(4);m[:3,:3]=Rotation.from_quat(v[:4]).as_matrix()*v[7];m[:3,3]=v[4:7];return m
def pose(m):
    scale=np.linalg.norm(m[:3,0]);return np.r_[Rotation.from_matrix(m[:3,:3]/scale).as_quat(),m[:3,3],scale].astype('<f4')

def contacts(weapon,*,publish=True):
    names={'super_2747500761':'hammer_of_sol','super_2747500760':'burning_maul'}
    if weapon not in names:return None
    root=EV/'remaining_actions_mesh_20261012/mesh';source=read(root/'converted_run1'/(names[weapon]+'_source.json'))
    proof=source['grip'];component=root/'props_run3/raw'/Path(proof['component']['path']).name
    if digest(component)!=proof['component']['sha256']:raise ValueError('Own native grip bytes changed')
    raw=component.read_bytes();kind,origin=resource(raw,24)
    if kind!=0x8080819D:raise ValueError('Own native grip component schema changed')
    rows={struct.unpack_from('<I',raw,o+40)[0]:(o,np.array(struct.unpack_from('<8f',raw,o))) for o in typed(raw,origin+0xB8,48,0x808081A9)}
    if rows[0x2E085C75][0]!=proof['offset']:raise ValueError('Own native grip marker changed')
    inverse=np.linalg.inv(matrix(rows[0x2E085C75][1]));result={}
    basis=np.eye(4);basis[:3,:3]=C
    mesh_bindings=read(ASSETS/'guardian_skill_meshes.json')['bindings']
    admitted=next(r for r in mesh_bindings if r.get('mesh','').endswith('/'+names[weapon]+'.json'))
    affine=np.array(admitted['mesh_to_locator']).reshape(4,4).T
    affine_error=float(np.max(np.abs(affine-basis@inverse@basis.T)))
    if affine_error>2e-6:raise ValueError('Stored legacy prop grip mapping changed')
    for key in (0x2E085C75,0x92F2F49E):
        offset,values=rows[key]
        if struct.unpack_from('<I',raw,offset+36)[0]!=0:raise ValueError('Super contact is not on owned rigid root')
        result[(3,key)]=pose(inverse@matrix(values))
    support=result[(3,0x92F2F49E)][4:7]
    evidence=dict(policy='actual_same_prop_native_grip_support_in_inverse_grip_frame',component=str(component),component_sha256=digest(component),
        grip_offset=rows[0x2E085C75][0],support_offset=rows[0x92F2F49E][0],grip_name='2E085C75',support_name='92F2F49E',source_version='245048.26.10.05.2202.v500_live.main',runtime_mesh_inverse_grip_max_error=affine_error)
    path=ASSETS/'guardian_super_hold_contacts.json';manifest=read(path) if path.exists() else dict(schema=1,actor='80C304B0',profiles={})
    manifest['profiles'][weapon.removeprefix('super_')]=dict(support_in_grip_source=(C@support).tolist(),source=evidence,
        model_root_contact_points_source={name:(C@rows[key][1][4:7]).tolist()
            for name,key in [('grip',0x2E085C75),('support',0x92F2F49E)]},
        model=source['model'],mesh_resource='destiny2mod:skill_meshes/'+names[weapon]+'.json',
        mesh_sha256=source['runtime']['sha256'],
        two_handed=weapon=='super_2747500760',
        MC_adapter=('completed Maul body locator is model-root relative; do not apply stored legacy grip inverse again; '
            'same-frame source wrist trajectories drive MC limb fitting, not a permanent grip/support lock'
            if weapon=='super_2747500760' else
            'Hammer of Sol retains its separately admitted legacy grip mapping; no Maul frame assumption'))
    if publish:write(path,manifest)
    return result,evidence
