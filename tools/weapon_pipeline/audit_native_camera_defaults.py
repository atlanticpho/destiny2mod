"""Recover the SK2999 built-in camera fallback, without claiming loaded globals.

Input: read-only live section snapshots. The getter selects a loaded resource
when its handle is valid; only the handle=-1 branch is recovered here.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse,hashlib,math,struct
from pathlib import Path
from source_motion import write

def recover(directory):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    directory=_project_path(Path(directory))
    text=(directory/'text-1000.bin').read_bytes();data=(directory/'data.bin').read_bytes()
    getter=text[0xb37e40-0x1000:0xb37e92-0x1000]
    reader=text[0x12d5300-0x1000:0x12d5327-0x1000]
    if getter[:2]!=bytes.fromhex('8b05') or getter[6:11]!=bytes.fromhex('83f8ff743f'):
        raise ValueError('Native global handle branch changed')
    if getter[0x4a:0x4d]!=bytes.fromhex('488d05') or getter[0x51]!=0xc3:
        raise ValueError('Native fallback address changed')
    if bytes.fromhex('f30f104020') not in reader or bytes.fromhex('f30f10401c') not in reader:
        raise ValueError('Native FOV member offsets changed')
    fallback=0xb37e91+struct.unpack_from('<i',getter,0x4d)[0]
    handle_address=0xb37e46+struct.unpack_from('<i',getter,2)[0]
    if struct.unpack_from('<I',data,handle_address-0x1f11000)[0]!=0xffffffff:
        raise ValueError('Snapshot uses a loaded resource, not built-in defaults')
    result={}
    for name,off in [('hip',0x1c),('ads',0x20)]:
        value=struct.unpack_from('<f',data,fallback-0x1f11000+off)[0]
        if not 0<value<math.pi:raise ValueError('Invalid native default FOV')
        result[name+'_horizontal_degrees']=math.degrees(value)
    return dict(schema=1,source_build='86657.20.08.23.1800.d2_rc',
        source_kind='native_builtin_fallback',loaded_global_values_recovered=False,
        latest_executable_verified=False,global_getter_rva='00B37E40',fov_reader_rva='012D5300',
        fallback_rva=f'{fallback:08X}',getter_sha256=hashlib.sha256(getter).hexdigest(),
        reader_sha256=hashlib.sha256(reader).hexdigest(),
        fallback_bytes=data[fallback-0x1f11000+0x1c:fallback-0x1f11000+0x24].hex(),**result)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('snapshots',type=Path);p.add_argument('output',type=Path)
    a=p.parse_args();r=recover(a.snapshots);write(a.output,r);print(r)
