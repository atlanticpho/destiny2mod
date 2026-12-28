"""Inspect the current player's control-rig tables without solving bone poses.

Record full fields and permutation tables. Test simple bind correspondences
explicitly so equal 72-node counts cannot be mistaken for verified mapping.
"""
import argparse
import hashlib
import json
from pathlib import Path
import struct
import numpy as np
from trace_player import array, resource, u32
from trace_action_graph import typed
from export_skeleton import matrix


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    structure=json.loads((a.out/'player_structure.json').read_text('utf-8'))
    matches=[r for r in structure['components'] if any(x['class_id']=='80808B5F' for x in r['resources'])]
    if len(matches)!=1:raise ValueError('Ambiguous player control-rig component')
    tag=matches[0]['hash'];b=(a.out/'raw'/(tag+'.bin')).read_bytes();r=resource(b,24)
    if not r or r[0]!=0x80808B5F:raise ValueError('Unexpected current control-rig payload')
    origin=r[1];descriptors=typed(b,origin+0xB8,52,0x80808C56);binds=typed(b,origin+0xC8,32,0x80809F4F)
    if len(descriptors)!=len(binds):raise ValueError('Control descriptor/bind count mismatch')
    rows=[];matrices=[]
    for i,(off,bind) in enumerate(zip(descriptors,binds)):
        q=list(struct.unpack_from('<4f',b,bind));t=list(struct.unpack_from('<4f',b,bind+16));matrices.append(matrix(q,t))
        rows.append(dict(index=i,descriptor_offset=off,name_hash=f'{u32(b,off):08X}',raw_descriptor_hex=b[off:off+52].hex(),
            bind_offset=bind,rotation_xyzw=q,translation_scale=t,bind_space_verified=False))
    maps=[]
    for relative in (0xD8,0xF0,0x100):
        values=[struct.unpack_from('<H',b,o)[0] for o in typed(b,origin+relative,2,0x80800006)]
        permutation=len(values)==len(rows) and sorted(values)==list(range(len(rows)))
        if any(i>=len(rows) for i in values):raise ValueError('Control rig index out of range')
        maps.append(dict(header_offset=origin+relative,payload_relative_offset=relative,values=values,
            complete_permutation=permutation,mapping_semantics_verified=False))
    lookup=[]
    for off in typed(b,origin+0x128,8,0x80808BDA):
        h,index=struct.unpack_from('<II',b,off)
        if index>=len(rows):raise ValueError('Control rig lookup index out of bounds')
        lookup.append(dict(offset=off,name_hash=f'{h:08X}',index=index,index_semantics_verified=False))
    aux=[dict(offset=o,name_hash=f'{u32(b,o):08X}',raw_u32=u32(b,o+4)) for o in typed(b,origin+0xA8,8,0x80808C5F)]
    bones=structure['skeletons'][0]['bones'];world=[matrix(x['object_rotation_xyzw'],x['object_translation_scale']) for x in bones]
    local=[m if x['parent']==-1 else np.linalg.inv(world[x['parent']])@m for m,x in zip(world,bones)]
    comparisons=[]
    if len(bones)==len(rows):
        mappings=[('same_index',list(range(len(rows))))]+[(f"raw_map_{r['payload_relative_offset']:X}",r['values']) for r in maps if r['complete_permutation']]
        for name,values in mappings:
            for space,expected in [('local',local),('object',world)]:
                errors=[float(abs(m-expected[j]).max()) for m,j in zip(matrices,values)]
                comparisons.append(dict(mapping=name,skeleton_space=space,matched_under_1e_minus5=sum(e<1e-5 for e in errors),
                    max_error=max(errors),all_match=all(e<1e-5 for e in errors)))
    report=dict(component=tag,source_sha256=hashlib.sha256(b).hexdigest(),marker_class='80808B66',payload_class='80808B5F',payload_offset=origin,
        controls=rows,auxiliary_name_entries=aux,index_tables=maps,name_index_entries=lookup,bind_correspondence_probes=comparisons,
        rig_to_skeleton_mapping_verified=False,control_pose_solver_verified=False,skill_animation_bindings_confirmed=0,
        note='No simple tested same-index/permutation bind comparison matches all bones. Preserve raw tables; do not copy controls into 72 skeleton bones.')
    (a.out/'native_control_rig_structure.json').write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print('control rig descriptors/binds',len(rows),'lookup rows',len(lookup),'full bind correspondences',sum(r['all_match'] for r in comparisons),'pose solver verified false')


if __name__=='__main__':main()
