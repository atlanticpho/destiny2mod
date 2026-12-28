"""Audit a current NPC clip against retained original D2 animation instructions.

Only resource header offsets are adapted. Packed curves, descriptors, reference
transforms and hierarchy payloads remain byte-identical to the source files.
This probe does not assert an idle semantic or publish a runtime animation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import sys, struct, json, hashlib
REPO=_project_path(Path(__file__)).resolve().parents[2]
STAGE=_project_path(REPO/'art/npcs/tower_runtime_20261018')
sys.path.insert(0,str(STAGE/'python_deps'))
sys.path.insert(0,'E:/A1/fallen/blockbench_native_animation/recipe')
import numpy as np
from scipy.spatial.transform import Rotation
import probe_original_control_runtime as control_module
from native_original_animation_runtime import OriginalAnimationRuntime
from probe_original_clip_layer import OriginalClipLayer
from audit_curve_evidence import dec
RAW=STAGE/'latest_animation/raw'
ADAPTED=STAGE/'layout_adapter';ADAPTED.mkdir(exist_ok=True)

def array(data,offset):
    n=struct.unpack_from('<I',data,offset)[0]
    start=offset+24+struct.unpack_from('<q',data,offset+8)[0]
    assert not n or 0<=start<len(data)
    return n,start

def relocate(data,base,mapping):
    output=bytearray(data)
    for old,new in mapping:
        n,start=array(data,base+new)
        struct.pack_into('<IIq',output,base+old,n,0,start-(base+old+24) if n else 0)
    return bytes(output)

def prepare(control='80A876DD',skeleton='80A86D0A'):
    raw=(RAW/(control+'.bin')).read_bytes();base=24+struct.unpack_from('<q',raw,24)[0]
    # Current 0x140-byte descriptor header -> SK2999 0x128-byte descriptor header.
    mapping=[(0x90,0xa8),(0xa0,0xb8),(0xb0,0xc8),(0xc0,0xd8),(0xd8,0xf0),(0xe8,0x100),(0x110,0x128)]
    c=relocate(raw,base,mapping)
    (ADAPTED/(control+'.bin')).write_bytes(c)
    s=(RAW/(skeleton+'.bin')).read_bytes();sb=24+struct.unpack_from('<q',s,24)[0]
    s=relocate(s,sb,[(0x80,0x90),(0x90,0xa0),(0xa0,0xb0),(0xb0,0xc0),(0xc0,0xd0)])
    (ADAPTED/(skeleton+'.bin')).write_bytes(s)
    n,desc=array(c,base+0xa0);ng,g=array(c,base+0x90);ne,ep=array(c,base+0xc0)
    nb,h=array(s,sb+0x80);parents=[struct.unpack_from('<i',s,h+16*i+4)[0] for i in range(nb)]
    descriptors=[];chains=[]
    for i in range(n):
        p=desc+52*i;bone,root,*flags=struct.unpack_from('<2h4B',c,p+44)
        descriptors.append(dict(channel=i,bone=bone,chain_root_bone=root,tail_flags_raw=flags,offset=p))
        if root>=0:chains.append(dict(source_bones=[root,parents[bone],bone]))
    schema=dict(structure_offset=base,descriptors=descriptors,chains=chains,
       groups=[list(struct.unpack_from('<II',c,g+8*i)) for i in range(ng)],
       selected_endpoint_channels=list(struct.unpack_from('<'+'H'*ne,c,ep)))
    control_module.read_control_rig=lambda *_:schema
    dec.RAW=ADAPTED
    runtime=OriginalAnimationRuntime(control,skeleton)
    return runtime

def adapt_clip(clip):
    source=(RAW/(clip+'.bin')).read_bytes()
    b=bytearray(source);b[0x13c:0x144]=source[0x140:0x148]
    (ADAPTED/(clip+'.bin')).write_bytes(b)
    return struct.unpack_from('<H',source,0x140)[0]

def main():
    r=prepare();print('rig',r.bone_count,r.control_count,r.schema['groups'],flush=True)
    layer=OriginalClipLayer(r)
    base=r.solve(r.rest);rest,_=layer.ik.solve_selected(base)
    print('rest finite',np.isfinite(rest).all(),'position error',float(np.nanmax(abs(rest[:,4:7]-r.bind[:,4:7]))),flush=True)
    print('rest rotation error',float(np.degrees((Rotation.from_quat(r.bind[:,:4]).inv()*Rotation.from_quat(rest[:,:4])).magnitude()).max()),flush=True)
    clip='80A86596';source=(RAW/(clip+'.bin')).read_bytes()
    # Current header moves only the four frame/node/span/mode halfwords by 4.
    b=bytearray(source);b[0x13c:0x144]=source[0x140:0x148]
    (ADAPTED/(clip+'.bin')).write_bytes(b)
    frames=struct.unpack_from('<H',source,0x140)[0]
    poses=[];metas=[]
    for f in [0,frames*.25,frames*.5,frames*.75,frames-1]:
        controls,meta=layer.sample(clip,f)
        pose,info=layer.ik.solve_selected(r.solve(controls));poses.append(pose);metas.append(meta)
        print('frame',f,meta,'finite',np.isfinite(pose).all(),'range',pose[:,4:7].min(0),pose[:,4:7].max(0),flush=True)
    np.savez(STAGE/'idle_probe.npz',bind=r.bind,rest=rest,poses=poses)
    (STAGE/'idle_probe.json').write_text(json.dumps(dict(meta=metas,source=clip,source_sha256=hashlib.sha256(source).hexdigest(),adapter='Header offsets only; payload unchanged',accepted=False),indent=2),encoding='utf8')

if __name__=='__main__':main()
