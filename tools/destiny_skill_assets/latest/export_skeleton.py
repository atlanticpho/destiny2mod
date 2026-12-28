"""Export the confirmed native bind skeleton and validate coordinate algebra.

No control stream is treated as a solved bone pose. GLTF contains full local
bind matrices; BBMODEL is an editable joint-position/hierarchy inspection rig
with neutral group rotations, NOT a playable or retargeted animation project.
"""
import argparse
import hashlib
import json
from pathlib import Path
import uuid
import numpy as np

# Anatomical candidate: source +Y left, +Z up, +X forward -> BB +X left,
# +Y up, -Z forward. Physical unit/FP camera basis remain unverified.
BASIS=np.array([[0.,1,0],[0,0,1],[-1,0,0]])


def matrix(q,t):
    q=np.asarray(q,dtype=float);t=np.asarray(t,dtype=float)
    if not np.isfinite(q).all() or abs(np.linalg.norm(q)-1)>1e-5:raise ValueError('Invalid bind quaternion')
    if not np.isfinite(t).all() or t[3]<=0:raise ValueError('Invalid bind translation/scale')
    x,y,z,w=q/np.linalg.norm(q)
    m=np.eye(4)
    m[:3,:3]=np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],
                     [2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],
                     [2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])*t[3]
    m[:3,3]=t[:3];return m


def fnv1(s):
    h=2166136261
    for v in s.encode():h=((h*16777619)&0xffffffff)^v
    return f'{h:08X}'


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--units',type=float,default=16.,help='Candidate display units per source unit, not a proven physical conversion')
    a=p.parse_args()
    if not np.isfinite(a.units) or a.units<=0:raise ValueError('Invalid display units')
    source=a.out/'player_structure.json';data=json.loads(source.read_bytes())
    if len(data['skeletons'])!=1:raise ValueError('Choose an unambiguous source skeleton')
    skeleton=data['skeletons'][0];bones=skeleton['bones'];n=len(bones)
    parents=[b['parent'] for b in bones]
    for i in range(n):
        visited=set();j=i
        while j!=-1:
            if j in visited or not 0<=j<n:raise ValueError('Hierarchy contains cycle/invalid index')
            visited.add(j);j=parents[j]
    world=[matrix(b['object_rotation_xyzw'],b['object_translation_scale']) for b in bones]
    inverse=[matrix(b['inverse_object_rotation_xyzw'],b['inverse_object_translation_scale']) for b in bones]
    inverse_error=max(float(abs(m@im-np.eye(4)).max()) for m,im in zip(world,inverse))
    if inverse_error>1e-5:raise ValueError('Stored object/inverse bind pair mismatch')
    c=np.eye(4);c[:3,:3]=BASIS*a.units;ci=np.linalg.inv(c)
    converted=[c@m@ci for m in world]
    local=[m if parent==-1 else np.linalg.inv(converted[parent])@m for m,parent in zip(converted,parents)]
    rebuilt={}
    def fk(i):
        if i not in rebuilt:rebuilt[i]=local[i] if parents[i]==-1 else fk(parents[i])@local[i]
        return rebuilt[i]
    fk_error=max(float(abs(fk(i)-converted[i]).max()) for i in range(n))
    coordinate_error=max(float(abs(ci@m@c-w).max()) for m,w in zip(converted,world))
    # Reflection must conjugate matrices, with side identifiers exchanged. A
    # second reflection/swap must recover arbitrary nontrivial transforms.
    names={fnv1(f'b_{s}_{part}'):f'b_{s}_{part}' for s in ('l','r') for part in
           ('thigh','calf','foot','toe','upperarm','forearm','hand','clavicle','ball')}
    byhash={b['name_hash']:b['index'] for b in bones};permutation=list(range(n));pairs=[]
    for h,name in names.items():
        if h not in byhash or '_l_' not in name:continue
        other=fnv1(name.replace('_l_','_r_'))
        if other in byhash:
            i,j=byhash[h],byhash[other];permutation[i]=j;permutation[j]=i;pairs.append([i,j])
    reflection=np.diag([-1.,1,1,1]);mirrored=[reflection@converted[j]@reflection for j in permutation]
    twice=[reflection@mirrored[j]@reflection for j in permutation]
    mirror_error=max(float(abs(x-y).max()) for x,y in zip(twice,converted))
    if max(fk_error,coordinate_error,mirror_error)>1e-8:raise ValueError('Coordinate/FK/mirror roundtrip failed')
    dest=a.out/'source_skeleton';dest.mkdir(exist_ok=True)
    config=dict(source_component=skeleton['component'],source_sha256=skeleton['source_sha256'],
        basis=BASIS.tolist(),basis_determinant=float(np.linalg.det(BASIS)),display_units_per_source_unit=a.units,
        basis_status='anatomical_candidate_not_camera_or_runtime_verified',physical_units_verified=False,
        mirroring=dict(method='reflection_conjugation_and_verified_side_exchange',resolved_pairs=pairs,
                       complete_bone_side_map_verified=False),
        fp_retarget_verified=False,tp_retarget_verified=False,animations_exported=0)
    transforms=[dict(index=i,name=names.get(b['name_hash'],'bone_'+b['name_hash']),name_hash=b['name_hash'],
                     parent=parents[i],object_matrix=converted[i].tolist(),local_matrix=local[i].tolist()) for i,b in enumerate(bones)]
    uid=lambda s:str(uuid.uuid5(uuid.NAMESPACE_URL,'destiny2/native/'+skeleton['component']+'/'+s))
    groups=[dict(name=t['name'],origin=converted[i][:3,3].tolist(),rotation=[0,0,0],color=i%8,
                 uuid=uid('group/'+str(i)),export=True,isOpen=False,children=[]) for i,t in enumerate(transforms)]
    elements=[]
    for i,g in enumerate(groups):
        pivot=np.array(g['origin']);key=uid('joint/'+str(i));elements.append(dict(name=g['name']+'_joint',
            type='cube',uuid=key,**{'from':(pivot-.13).tolist(),'to':(pivot+.13).tolist()},
            color=i%8,faces={side:dict(uv=[0,0,1,1],texture=None) for side in ('north','east','south','west','up','down')}))
        g['children'].append(key)
    roots=[]
    for i,g in enumerate(groups):
        if parents[i]==-1:roots.append(g)
        else:groups[parents[i]]['children'].append(g)
    bb=dict(meta=dict(format_version='4.10',model_format='free',box_uv=False),name='native_72_bind_joint_inspection_only',
            model_identifier='',visible_box=[4,4,0],resolution=dict(width=16,height=16),elements=elements,
            outliner=roots,textures=[],animations=[],destiny_research=config)
    nodes=[]
    for i,t in enumerate(transforms):
        node=dict(name=t['name'],matrix=local[i].T.reshape(-1).tolist(),extras=dict(name_hash=t['name_hash'],source_index=i))
        children=[j for j in range(n) if parents[j]==i]
        if children:node['children']=children
        nodes.append(node)
    gltf=dict(asset=dict(version='2.0',generator='destiny_skill_assets/latest/export_skeleton.py'),
              scene=0,scenes=[dict(nodes=[i for i in range(n) if parents[i]==-1])],nodes=nodes,extras=config)
    report=dict(bones=n,source_inverse_bind_max_error=inverse_error,converted_fk_max_error=fk_error,
                coordinate_roundtrip_max_error=coordinate_error,partial_mirror_double_roundtrip_max_error=mirror_error,
                resolved_side_pairs=len(pairs),blockbench_open_verified=False,glTF_full_local_matrices=True,
                bbmodel_preserves='joint_positions_and_hierarchy_only_neutral_rotations',animations_exported=0)
    for filename,value in [('conversion_config.json',config),('bind_matrices.json',transforms),
                           ('native_72_bind_inspection.bbmodel',bb),('native_72_bind.gltf',gltf),('validation.json',report)]:
        (dest/filename).write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(report))


if __name__=='__main__':main()
