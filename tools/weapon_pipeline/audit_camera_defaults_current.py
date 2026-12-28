"""Execute the current weapon/scope FOV inheritance against owned source bytes.

The loaded native resource cache and selected-scope pointer are scratch fixtures.
The original selector, zero sentinel, global getter and float reads execute.
No old executable or screenshot-derived framing is used.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import math
from pathlib import Path
import struct

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
import unicorn.x86_const as xr

from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_camera_globals import inspect
from source_motion import read, write, sha, component_body


def audit(globals_source, weapon_source, output):
    native=CurrentNativeIndex(); schemas=CurrentSchemaIndex(native)
    global_report=inspect(globals_source)
    if global_report['source_version']['steam']['build_id']!='25753312':
        raise ValueError('Current camera proof requires verified build 25753312')
    target=global_report['binding']['target']
    raw=(_project_path(Path(globals_source))/'raw'/f'{target}.bin').read_bytes()
    meta=read(_project_path(Path(globals_source))/'raw'/f'{target}.json')
    schema=meta['metadata']['Reference']['Hash32']
    identity=schemas.schema(schema)
    if identity['name_hash']!='E9A6F219' or identity['declared_value_size']!=736:
        raise ValueError('Different current camera-global native type')
    weapon=_project_path(Path(weapon_source)).read_bytes(); body,_=component_body(weapon)
    # Read instruction identities before emulation; changes invalidate this ABI.
    expected={0x6f76be:'f30f10943bb4070000',0x6f76c9:'f30f10943bb0070000',
              0x6f76fa:'e9c161eaff',0x59d8ce:'f30f104028',
              0x59d8dd:'f30f104024',0xd70fd0:'8b05320cb101',
              0xd7101c:'488d05ad245702c3'}
    for at,value in expected.items():
        if native.image[at:at+len(bytes.fromhex(value))]!=bytes.fromhex(value):
            raise ValueError(f'Current FOV instruction differs at {at:X}')
    case_rows=[]
    for mode,scope,authored in [(-1,None,None),(0,None,None),(3,-1.,None),
                                (0,0.,None),(0,math.radians(60),None),
                                (-1,None,math.radians(72)),(0,-1.,math.radians(65))]:
        u=Uc(UC_ARCH_X86,UC_MODE_64);u.mem_map(BASE,(len(native.image)+4095)&~4095);u.mem_write(BASE,native.image)
        heap=0x70000000;u.mem_map(heap,0x200000);stack=heap+0x1e0000
        cache=heap; tables=heap+0x1000; source=heap+0x80000; globals_at=heap+0xc0000
        instance=heap+0x100; override=heap+0x200
        def pack(at,fmt,*values):u.mem_write(at,struct.pack(fmt,*values))
        pack(BASE+0x3019600,'<Q',cache);pack(cache,'<Q',tables)
        for bank,at in [(8,source),(9,globals_at)]:
            pack(tables+bank*0x40+8,'<Q',at);pack(tables+bank*0x40+0x30,'<I',0x1000)
            pack(tables+bank*0x40+0x34,'<I',0)
        u.mem_write(source,weapon);u.mem_write(globals_at,raw)
        pack(BASE+0x2881c08,'<I',9<<13)
        pack(instance,'<I',8<<13);pack(instance+8,'<Q',body)
        if authored is not None:pack(source+body+(0x7b0 if mode==-1 else 0x7b4),'<f',authored)
        if scope is not None:pack(override+0x80,'<f',scope)
        def selected_scope(uc,address,size,user):
            if address==BASE+0x6f9200:
                # Only the external selected-scope lookup is substituted.
                sp=uc.reg_read(xr.UC_X86_REG_RSP)
                uc.reg_write(xr.UC_X86_REG_RAX,0 if scope is None else override)
                uc.reg_write(xr.UC_X86_REG_RIP,struct.unpack('<Q',uc.mem_read(sp,8))[0])
                uc.reg_write(xr.UC_X86_REG_RSP,sp+8)
        u.hook_add(UC_HOOK_CODE,selected_scope)
        end=heap+0x1ff000;pack(stack,'<Q',end)
        u.reg_write(xr.UC_X86_REG_RSP,stack);u.reg_write(xr.UC_X86_REG_RCX,instance)
        u.reg_write(xr.UC_X86_REG_EDX,mode&0xffffffff)
        u.emu_start(BASE+0x6f7640,end,count=500)
        result=struct.unpack('<f',int(u.reg_read(xr.UC_X86_REG_XMM0)).to_bytes(16,'little')[:4])[0]
        declared=struct.unpack_from('<f',weapon,body+(0x7b0 if mode==-1 else 0x7b4))[0] if authored is None else authored
        value=scope if mode!=-1 and scope is not None and scope>=0 else declared
        expected_result=value if abs(value)>=.001 else struct.unpack_from('<f',raw,0x24 if mode==-1 else 0x28)[0]
        if abs(result-expected_result)>1e-7:raise AssertionError((mode,scope,authored,result,expected_result))
        case_rows.append(dict(mode=mode,scope_radians=scope,authored_radians=authored,
                              actual_radians=result,actual_degrees=math.degrees(result)))
    proof=dict(schema=2,source_build='245048.26.10.05.2202.v500_live.main',steam_build_id='25753312',
        source_kind='current_named_loaded_camera_globals',loaded_global_values_recovered=True,
        latest_executable_verified=True,global_getter_rva='00D70FD0',fov_reader_rva='0059D8C0',
        weapon_lookup_rva='006F7640',global_hip_offset=0x24,global_ads_offset=0x28,
        global_target=target,global_schema=f'{schema:08X}',global_sha256=sha(raw),
        image_sha256=native.sha256,source_packages_fingerprint=global_report['source_version']['packages_fingerprint'],
        hip_horizontal_degrees=math.degrees(struct.unpack_from('<f',raw,0x24)[0]),
        ads_horizontal_degrees=math.degrees(struct.unpack_from('<f',raw,0x28)[0]),
        semantics='edx=-1: hip; selected scope/weapon otherwise: ADS; abs(value)<.001 inherits',
        native_type=identity,original_instruction_checks={f'{k:08X}':v for k,v in expected.items()},
        cases=case_rows,cache_and_scope_provider='scratch fixtures, not live game execution',
        visual_parity_verified=False,dynamic_camera_provider_recovered=False)
    write(output,proof);return proof


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--globals',dest='globals_source',required=True,type=Path)
    p.add_argument('--weapon-source',required=True,type=Path);p.add_argument('--output',required=True,type=Path)
    a=p.parse_args();r=audit(a.globals_source,a.weapon_source,a.output)
    print({k:r[k] for k in ('hip_horizontal_degrees','ads_horizontal_degrees','steam_build_id')})
