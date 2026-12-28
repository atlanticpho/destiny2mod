"""Validate the current player candidate pool's typed clip-handle array.

The pool array -> Hash64 -> native control link is confirmed structurally.
The component -> pool words remain candidates until those fields are decoded.
No skill, perspective, playback rate, state or event ownership is inferred.
"""
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
from trace_player import array,u32


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--pool',default='80C2FF98');a=p.parse_args();db=sqlite3.connect(a.out/'package_index.sqlite3')
    meta=db.execute('SELECT class,size,package FROM entries WHERE hash=?',(int(a.pool,16),)).fetchall()
    if len(meta)!=1 or meta[0][0]!=0x8080289F:raise ValueError('Unexpected/ambiguous pool candidate class')
    data=(a.out/'raw'/(a.pool+'.bin')).read_bytes()
    if len(data)!=meta[0][1] or struct.unpack_from('<Q',data)[0]!=len(data):raise ValueError('Pool size mismatch')
    offsets=array(data,8,16)
    if not offsets or u32(data,offsets[0]-8)!=0x80808BDF:raise ValueError('Unexpected clip handle array class')
    controls={r['hash']:r for r in json.loads((a.out/'decoded_controls/catalog.json').read_text())}
    records=[];unresolved=[]
    for i,off in enumerate(offsets):
        direct,flag,h64=struct.unpack_from('<IIQ',data,off)
        if direct!=0xFFFFFFFF or flag!=0:raise ValueError('Unobserved clip handle representation; do not guess')
        targets=db.execute('SELECT DISTINCT hash32,class FROM hash64 WHERE hash64=?',(f'{h64:016X}',)).fetchall()
        r=dict(pool=a.pool,index=i,offset=off,hash64=f'{h64:016X}',targets=[dict(hash=f'{h:08X}',class_id=f'{c:08X}') for h,c in targets],
               structural_link_confirmed=len(targets)==1,skill_binding_verified=False,rig_binding_verified=False,
               character_class=None,element=None,skill=None,view=None,phase=None,variant=None,fps=None,duration_seconds=None,event_times=None)
        if len(targets)==1:
            tag=f'{targets[0][0]:08X}';c=targets[0][1];r['source_hash']=tag
            if c!=0x80808BE0:raise ValueError('Clip pool references an unexpected native class')
            known=controls.get(tag)
            r['decode_status']='decoded_controls_only' if known else 'unresolved'
            if known:r.update(frames=known['frames'],model_nodes=known['model_nodes'],control_channels=known['control_channels'],name_hash=known['name_hash'])
        else:unresolved.append(i)
        records.append(r)
    refs=json.loads((a.out/'reference_candidates.json').read_text())
    components={r['hash'] for r in json.loads((a.out/'player_structure.json').read_text())['components']}
    candidate_owners=[r for r in refs['edges'] if r['source'] in components and r['target']==a.pool]
    result=dict(pool=a.pool,class_id='8080289F',sha256=hashlib.sha256(data).hexdigest(),package=meta[0][2],
                array_header_offset=8,array_element_class='80808BDF',records=records,unresolved_indices=unresolved,
                component_owner_candidates=candidate_owners,skill_binding_verified=False)
    (a.out/'player_control_pool.json').write_text(json.dumps(result,indent=2)+'\n')
    print('pool handles',len(records),'structural resolved',len(records)-len(unresolved),'decoded controls',sum(r.get('decode_status')=='decoded_controls_only' for r in records),'skill bindings',0)


if __name__=='__main__':main()
