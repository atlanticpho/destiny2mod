"""Decode build-245048 native control streams with explicit layout validation.

Class 80808BE0 was established by current package metadata and codec pointers,
NOT by naming. This adapter reuses the math kernels only after validating the
new header/map/payload layout. It does not solve IK or bind an ability.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys
import numpy as np

sys.path.insert(0,str(_project_path(Path(__file__)).resolve().parents[1]))
import native_codec
from preserve_npz import save_or_verify

CLASS=0x80808BE0
CODEC_CLASSES={0x80808B40,0x80808B41,0x80808B42,0x80808B43}


def decode(b):
    if not __debug__:raise RuntimeError('Do not run with -O: reused kernels require their assertions')
    if len(b)<0x198 or struct.unpack_from('<Q',b)[0]!=len(b):
        raise ValueError('Clip size/header mismatch')
    frames,nodes,span,mode=struct.unpack_from('<4H',b,0x140)
    if not 0<frames<=10000 or not 0<nodes<=512 or not 0<span<=512:
        raise ValueError('Invalid current-build dimensions')
    arrays=[np.ones((frames,span,1)),np.zeros((frames,span,4)),np.zeros((frames,span,3))]
    arrays[1][:,:,3]=1
    masks=[np.zeros(span,dtype=bool) for _ in range(3)];diagnostics=[]
    for ptr,maps in [(16,[0xa8,0xb8,0xc8]),(24,[0xd8,0xe8,0xf8])]:
        rel=struct.unpack_from('<q',b,ptr)[0]
        if not rel:continue
        pos=ptr+rel
        if not 4<=pos<len(b)-8 or struct.unpack_from('<I',b,pos-4)[0] not in CODEC_CLASSES:
            raise ValueError('Unexpected codec payload class')
        streams,meta=native_codec.decode_codec(b,pos,1 if ptr==16 else frames)
        for dest,mask,data,off in zip(arrays,masks,streams,maps):
            ids=native_codec.values(b,off,'H').astype(int)
            if len(ids)!=len(data) or len(set(ids))!=len(ids) or np.any(ids>=span) or np.any(mask[ids]):
                raise ValueError('Control map count/range/overlap mismatch')
            if not np.isfinite(data).all():raise ValueError('Non-finite control data')
            dest[:,ids,:]=data.transpose(1,0,2);mask[ids]=True
        diagnostics.append(dict(pointer_offset=ptr,payload_offset=pos,**meta))
    norms=np.linalg.norm(arrays[1],axis=-1)
    if np.any(norms<.9997) or np.any(norms>1.0003):
        raise ValueError('Output quaternion norm outside tolerance')
    arrays[1]/=norms[:,:,None]
    return arrays,masks,dict(frames=frames,model_nodes=nodes,control_channels=span,mode_raw=mode,
        name_hash=f'{struct.unpack_from("<I",b,0x120)[0]:08X}',flags=struct.unpack_from('<I',b,0x11c)[0],
        source_loop_byte=b[0x180],source_additive_byte=b[0x181],codecs=diagnostics,
        fps=None,duration_seconds=None,rig_binding_verified=False,skill_binding_verified=False,
        character_class=None,element=None,skill_inventory_hash=None,view=None,phase=None,variant=None,skeleton=None,
        event_times=None,conversion_status='decoded_controls_not_solved_bone_pose',
        original_decoder_equivalence_verified=False)


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--plan',action='store_true');a=p.parse_args()
    db=sqlite3.connect(a.out/'package_index.sqlite3')
    rows=db.execute('SELECT hash,size,package FROM entries WHERE class=? AND package LIKE ? ORDER BY hash',(CLASS,'%sandbox%')).fetchall()
    if a.plan:
        (a.out/'plan_native_controls.txt').write_text('\n'.join(f'{h:08X}' for h,_,_ in rows)+'\n',encoding='utf-8')
        print('native class candidates',len(rows),'bytes',sum(n for _,n,_ in rows));return
    dest=a.out/'decoded_controls';dest.mkdir(exist_ok=True);catalog=[];unresolved=[];missing=[]
    for h,size,package in rows:
        tag=f'{h:08X}';path=a.out/'raw'/(tag+'.bin')
        if not path.exists():missing.append(tag);continue
        try:
            b=path.read_bytes()
            if len(b)!=size:raise ValueError('Package size mismatch')
            arrays,masks,meta=decode(b)
            save_or_verify(dest/(tag+'.npz'),scale=arrays[0],rotation_xyzw=arrays[1],translation=arrays[2],
                scale_present=masks[0],rotation_present=masks[1],translation_present=masks[2])
            catalog.append(dict(hash=tag,sha256=hashlib.sha256(b).hexdigest(),package=package,**meta))
        except (ValueError,AssertionError,IndexError,struct.error) as e:
            unresolved.append(dict(hash=tag,error=type(e).__name__+': '+str(e)))
    for name,x in [('catalog.json',catalog),('unresolved.json',unresolved),('missing.json',missing)]:
        (dest/name).write_text(json.dumps(x,indent=2)+'\n',encoding='utf-8')
    print('requested',len(rows),'decoded controls',len(catalog),'unresolved',len(unresolved),'not extracted',len(missing))


if __name__=='__main__':main()
