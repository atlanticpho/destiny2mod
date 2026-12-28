"""Compatibility experiment, not a verified latest-build animation exporter.

Feed unmodified latest descriptor/rest arrays to the previously recovered old
native evaluator. A passing rest test alone does not establish dynamic/IK parity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import hashlib
import json
import struct
import sys
import numpy as np

OLD=_project_path(Path('E:/A1/fallen/blockbench_native_animation/recipe'))
sys.path.insert(0,str(OLD))
from native_original_oracle import OriginalOracle, IMAGE_SHA256

SOURCE=_project_path(Path('E:/A1/weapons/mountaintop/source'))
OUT=SOURCE.parent/'animation_research';OUT.mkdir(exist_ok=True)

def array(data,offset):
    return offset+24+struct.unpack_from('<q',data,offset+8)[0]

def main():
    oracle=OriginalOracle();u=oracle.uc
    rig=(SOURCE/'raw/80C3496C.bin').read_bytes()
    skeleton=(SOURCE/'raw/80C3496B.bin').read_bytes()
    rb=24+struct.unpack_from('<q',rig,24)[0]
    sb=24+struct.unpack_from('<q',skeleton,24)[0]
    controls=struct.unpack_from('<I',rig,rb+0xb8)[0]
    bones=struct.unpack_from('<I',skeleton,sb+0x90)[0]
    if controls!=76 or bones!=76:raise ValueError('Unexpected selected first-person rig dimensions')
    rig_addr,sk_addr=0x60200000,0x60300000
    channels_addr,bones_addr,view=0x60400000,0x60500000,0x60030000
    u.mem_write(rig_addr,rig);u.mem_write(sk_addr,skeleton)
    pairs=[bones,sk_addr+array(skeleton,sb+0x90),controls,rig_addr+array(rig,rb+0xb8),
           controls,rig_addr+array(rig,rb+0xc8),bones,sk_addr+array(skeleton,sb+0xa0),
           bones,sk_addr+array(skeleton,sb+0xb0)]
    u.mem_write(view,struct.pack('<10Q8f',*pairs,1,0,0,0,1,0,0,0))
    rest=np.frombuffer(rig,dtype='<f4',count=controls*8,offset=array(rig,rb+0xc8)).reshape(-1,8).copy()
    bind=np.frombuffer(skeleton,dtype='<f4',count=bones*8,offset=array(skeleton,sb+0xa0)).reshape(-1,8).copy()
    initial=bind.copy()
    u.mem_write(channels_addr,rest.tobytes());u.mem_write(bones_addr,initial.tobytes())
    oracle._call(0xF61420,view,0,bones-1,controls,struct.pack('<QI4xQ',channels_addr,bones,bones_addr))
    result=np.frombuffer(u.mem_read(bones_addr,bones*32),dtype='<f4').reshape(-1,8).copy()
    valid=bool(np.isfinite(result).all())
    error=float(np.max(np.abs(result[:,4:7]-bind[:,4:7]))) if valid else None
    report=dict(source_rig='80C3496C',source_skeleton='80C3496B',source_strategy='DESTINY2_LATEST',
                evaluator_strategy='SK2999_compatibility_probe_only',old_image_sha256=IMAGE_SHA256,
                finite=valid,max_rest_position_error=error,
                latest_dynamic_evaluation_verified=False,latest_ik_verified=False,
                rig_sha256=hashlib.sha256(rig).hexdigest(),skeleton_sha256=hashlib.sha256(skeleton).hexdigest(),
                bind=bind.tolist(),output=result.tolist())
    (OUT/'latest_rig_compatibility.json').write_text(json.dumps(report,indent=2,allow_nan=False))
    print(json.dumps({k:v for k,v in report.items() if k not in ('bind','output')}))

if __name__=='__main__':main()
