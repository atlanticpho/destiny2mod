"""Independent stored-sample comparison and rejection checks for the eye exporter."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import ast
import hashlib
import struct
import sys
from pathlib import Path
import numpy as np
from export_eye_channels import ROOT, REPO, TAGS, decode

# Reuse the existing independently authored SK2999 scalar-storage reader only
# after verifying that these latest dense blocks satisfy its strict dimensions.
reader=_project_path(Path('E:/A1/fallen/blockbench_native_animation/recipe/native_aux_streams.py'))
tree=ast.parse(reader.read_text(encoding='utf-8'))
functions=[node for node in tree.body if isinstance(node,ast.FunctionDef) and node.name in ('array','read_stream')]
assert len(functions)==2
# Load only these pure source-storage routines, avoiding unrelated model-building
# imports and their optional Blender/mesh dependencies. Their code is unmodified.
namespace={'np':np,'struct':struct,'SLOTS':{0x20:1}}
exec(compile(ast.Module(body=functions,type_ignores=[]),str(reader),'exec'),namespace)
read_stream=namespace['read_stream']

report=[]
for role,tag in TAGS.items():
    data=(_project_path(ROOT/'source/raw'/f'{tag}.bin')).read_bytes()
    frames=struct.unpack_from('<H',data,0x140)[0]
    direct=decode(data)
    independent=read_stream(data,0x20,frames)
    for values,track in zip(direct.values(),independent['tracks']):
        np.testing.assert_allclose(values,np.array(track['values'])[:,0],rtol=0,atol=1e-15)
    values=np.array(direct['C9759679']);packed=np.rint(values*65535).astype(int)
    error=float(abs(packed/65535-values).max());assert error<=.5/65535+1e-12
    report.append(dict(role=role,samples=frames,all_scalar_tracks_match=True,threshold_pack_error=error))
    for offset,value in [(0x118,3),(0x140,0)]:
        broken=bytearray(data);struct.pack_into('<I' if offset==0x118 else '<H',broken,offset,value)
        try:decode(broken)
        except ValueError:pass
        else:raise AssertionError('Malformed source accepted')
output=dict(clips=report,malformed_partition_and_frame_count_rejected=True,
            independent_reader_sha256=hashlib.sha256(reader.read_bytes()).hexdigest(),
            scope='Original dense stored samples and mask ordering; independent latest executable interpolation not tested')
(_project_path(REPO/'docs/ghost/eye_channel_checks.json')).write_text(json.dumps(output,indent=2)+'\n')
print(json.dumps(output,indent=2))
