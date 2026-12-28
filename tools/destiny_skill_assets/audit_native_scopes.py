"""Decode the observed old-build transparent scope bindings, preserving raw extern IDs."""
import hashlib
import sqlite3
import struct
from grenade_vfx import OUT,DEFAULT_OUT,array,ptr,u32,write


def bindings(code):
    result=[];stack=[];i=0
    while i<len(code):
        start=i;op=code[i];i+=1
        if op in (0x3d,0x3f):
            if i+2>len(code):raise ValueError('Truncated scope input')
            stack.append(dict(kind='vec4' if op==0x3d else 'texture',extern=code[i],index=code[i+1]));i+=2
        elif op in (0x43,0x47):
            if i>=len(code) or len(stack)!=1:raise ValueError('Invalid scope assignment')
            value=stack.pop();slot=code[i];i+=1
            if value['kind']!=('vec4' if op==0x43 else 'texture'):raise ValueError('Scope type mismatch')
            if op==0x47 and slot>>5!=1:raise ValueError('Unverified shader stage binding')
            result.append(dict(offset=start,source=value,destination=dict(kind=value['kind'],
                stage='pixel' if op==0x47 and slot>>5==1 else 'constant_buffer',slot=slot&31 if op==0x47 else slot)))
        else:raise ValueError(f'Unknown old-build scope opcode {op:02x}')
    if stack:raise ValueError('Unconsumed scope input')
    return result


def audit():
    digest=lambda data:hashlib.sha256(data).hexdigest()
    source=(OUT/'raw/80B9E57C.bin').read_bytes();db=sqlite3.connect(DEFAULT_OUT/'package_index.sqlite3');records=[]
    for row in array(source,0x10,16,0x80806CB6):
        start=ptr(source,row);name=source[start:source.index(b'\0',start)].decode('ascii')
        if name not in ('transparent','transparent_advanced'):continue
        tag=f'{u32(source,row+12):08X}';raw=(OUT/f'raw/{tag}.bin').read_bytes()
        code=bytes(raw[p] for p in array(raw,0x58,1,0x80800009))
        slot=u32(raw,0xb8);header=u32(raw,0xbc)
        reference,kind,subtype=db.execute('select class,type,subtype from entries where hash=?',(header,)).fetchone()
        if (kind,subtype)!=(32,7):raise ValueError('Expected source constant buffer')
        buffer=(OUT/f'raw/{reference:08X}.bin').read_bytes()
        record=dict(name=name,tag=tag,global_offset=row,sha256=digest(raw),pixel_code_hex=code.hex(),assignments=bindings(code),
            pixel_cb_slot=slot,buffer_header=f'{header:08X}',buffer=f'{reference:08X}',buffer_sha256=digest(buffer),
            defaults=[list(v) for v in struct.iter_unpack('<4f',buffer)])
        records.append(record)
    assert len(records)==2
    report=dict(render_globals_sha256=digest(source),scopes=records,
        raw_extern_ids_preserved=True,engine_surface_identity_verified=False,runtime_cb8_values_verified=False,
        finding='CB8 resource and inline defaults are zero; runtime lighting values cannot be inferred from these defaults')
    write(OUT/'native_transparent_scopes.json',report);return report


if __name__=='__main__':
    result=audit();print(dict(scopes=len(result['scopes']),assignments=sum(len(s['assignments']) for s in result['scopes'])))
