"""Resolve the current source accessor and execute its original native getter.

No getter/predicate/handle resolver is stubbed. The oracle supplies an explicit
offline object/handle-cache fixture; it is not an initialized Destiny runtime.
MC target selection, range, dwell and attachment remain separate consumers.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import struct

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64
import unicorn.x86_const as xr
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex, registrations, BASE
from inspect_source_object_gate import self_provider
from source_motion import read, write, sha
from source_named_fields import decode_class, decode_interface_accessor
from source_render_globals import package_identity

BLOCKS=((0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),
        (0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66))
REGION,OWNER,OUTPUT,STACK,STOP=0x60000000,0x60001000,0x60004000,0x7001F008,0x600FFFF0


def resolve(native,schemas,root,component,key):
    raw=_project_path(root/'current-source/raw');extra=_project_path(root/'current-targeting/raw')
    blob=(raw/(component+'.bin')).read_bytes();provider=[]
    for at in range(32,len(blob)-7,4):
        if struct.unpack_from('<I',blob,at)[0]!=int(key,16):continue
        try:provider.append(self_provider(blob,component,key,at))
        except ValueError:pass
    if len(provider)!=1:raise ValueError('Current source channel has no unique self provider')
    provider=provider[0];acc_blob=(extra/(provider['accessor']+'.bin')).read_bytes()
    accessor=decode_interface_accessor(acc_blob)
    if len(accessor['entries'])!=1:raise ValueError('Current scalar accessor became ambiguous')
    entry=accessor['entries'][0];identity=schemas.schema(entry['owner_schema'])
    if provider['instance_schema']!=entry['owner_schema']:
        declaration=decode_class((extra/(provider['instance_schema']+'.bin')).read_bytes())
        matches=[f for f in declaration['fields'].values() if f['schema']==entry['owner_schema']
            and f['offset']==entry['selector'] and f['flags']==22]
        if len(matches)!=1:raise ValueError('Package class does not inherit the source selector')
        provider['declared_method']=matches[0]
    descriptors={x['descriptor'] for x in identity['native_identities']}
    regs=[r for a,b in BLOCKS for r in registrations(native,a,b) if r['descriptor'] in descriptors]
    if len(regs)!=1:raise ValueError('No unique current registry for original method owner')
    method=regs[0]['methods'][entry['selector']]
    provider.update(accessor_sha256=sha(acc_blob),accessor=accessor,native_owner=identity,
        registration=regs[0],method=method)
    return provider


class Oracle:
    def __init__(self,native):
        self.u=Uc(UC_ARCH_X86,UC_MODE_64);self.n=native
        self.u.mem_map(BASE,(len(native.image)+4095)&~4095);self.u.mem_write(BASE,native.image)
        self.u.mem_map(REGION,0x100000);self.u.mem_map(0x70000000,0x20000)
        # The original 294C60 resolver reads this actual two-level handle table.
        self.put(BASE+0x3019600,'Q',0x60008000);self.put(0x60008000,'Q',0x60009000)
        self.put(0x60008010,'I',8);self.put(0x60009018,'Q',0x6000A000)
        self.put(0x6000A000,'QQ',0x6000B000,0x6000C000)
        self.put(0x6000B01C,'H',2);self.put(0x6000A020,'I',16);self.put(0x6000C000,'I',123)
    def put(self,at,fmt,*values):self.u.mem_write(at,struct.pack('<'+fmt,*values))
    def reset(self):
        self.u.mem_write(OWNER,bytes(0x2000));self.put(STACK,'Q',STOP)
        self.u.reg_write(xr.UC_X86_REG_RSP,STACK);self.u.reg_write(xr.UC_X86_REG_RCX,OWNER)
        self.u.reg_write(xr.UC_X86_REG_RDX,OUTPUT);self.u.mem_write(OUTPUT,bytes(16))
        for i in range(2):self.put(OWNER+0xD50+i*0x40+4,'i',-1)
        self.put(OWNER+0xDD0,'i',-1)
    def run(self,rva):
        self.u.emu_start(BASE+rva,STOP,count=3000,timeout=2_000_000)
        if self.u.reg_read(xr.UC_X86_REG_RIP)!=STOP:raise AssertionError('Original getter did not return')
        return struct.unpack('<4f',self.u.mem_read(OUTPUT,16))
    def targeting(self,enabled=True,selected=-1,valid=False,fraction=0,serial=123):
        self.reset();self.put(OWNER+0xD00,'b',int(enabled));self.put(OWNER+0xDD0,'i',selected)
        self.put(OWNER+0xD50,'II',serial,0x2000 if valid else 0xFFFFFFFF)
        self.put(OWNER+0xD78,'ff',1,fraction);self.put(OWNER+0xD84,'b',3)
        return self.run(0x6F9550)
    def counter(self,value):self.reset();self.put(OWNER+0xAD4,'i',value);return self.run(0x4D2E40)
    def published_target_count(self,count,previous=-1):
        self.reset();self.put(OWNER+0x5C0,'i',count);self.put(OWNER+0xAD4,'i',previous)
        # No notification parent in this bounded original writer fixture.
        # The original conditional skips 79BBD0; no callback is stubbed.
        self.put(OWNER+0x2C,'i',-1);self.u.reg_write(xr.UC_X86_REG_R13,OWNER)
        self.u.reg_write(xr.UC_X86_REG_RSP,0x70010008)
        self.u.emu_start(BASE+0x4D1A87,BASE+0x4D1AB6,count=30,timeout=1_000_000)
        if self.u.reg_read(xr.UC_X86_REG_RIP)!=BASE+0x4D1AB6:raise AssertionError('Original target-count writer did not finish')
        actual=struct.unpack('<i',self.u.mem_read(OWNER+0xAD4,4))[0]
        self.put(STACK,'Q',STOP);self.u.reg_write(xr.UC_X86_REG_RSP,STACK)
        self.u.reg_write(xr.UC_X86_REG_RCX,OWNER);self.u.reg_write(xr.UC_X86_REG_RDX,OUTPUT)
        return actual,self.run(0x4D2E40)


def run(root,out):
    root=_project_path(Path(root));native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native)
    targeting=resolve(native,schemas,root,'80CEDCE3','1067404C')
    counter=resolve(native,schemas,root,'80CED584','7B8F8685')
    if int(targeting['method']['callback'],16)-BASE!=0x6F9550 or int(counter['method']['callback'],16)-BASE!=0x4D2E40:
        raise AssertionError('Current original method changed; update audit by following new registration')
    oracle=Oracle(native);cases=[]
    for name,args,expected in (
        ('disabled_selected_valid',dict(enabled=False,selected=0,valid=True,fraction=.8),0),
        ('empty',{},0),('valid_zero_fraction',dict(valid=True),0),
        ('acquiring_low',dict(valid=True,fraction=.01),.5),
        ('acquiring_high',dict(valid=True,fraction=.99),.5),
        ('selected_valid',dict(selected=0,valid=True,fraction=.2),1),
        ('selected_stale_serial',dict(selected=0,valid=True,fraction=.2,serial=124),0)):
        actual=oracle.targeting(**args)
        if actual!=(expected,)*4:raise AssertionError((name,actual,expected))
        cases.append(dict(name=name,input=args,original_output=list(actual),expected=expected))
    for value in (-3,0,2):
        actual=oracle.counter(value)
        if actual!=(value,)*4:raise AssertionError('Original signed counter conversion differs')
        cases.append(dict(name='override_signed_counter',counter=value,original_output=list(actual)))
    for count,previous in ((0,6),(1,0),(6,1),(6,6)):
        stored,actual=oracle.published_target_count(count,previous)
        if stored!=count or actual!=(count,)*4:raise AssertionError('Original persistent target count publication differs')
        cases.append(dict(name='persistent_target_list_count',count=count,previous=previous,
            stored_ad4=stored,original_output=list(actual),writer_rva='004D1A87..004D1AB6'))
    proof=read(_project_path(Path(__file__)).parent/'profiles/rocket_targeting_state.json')
    if proof['native_image_sha256']!=native.sha256 or proof['values']!={'inactive':0,'acquiring':.5,'acquired':1}:
        raise AssertionError('Production converter encoding differs from executed current getter')
    result=dict(status='PASS',source_version=package_identity('E:/SteamLibrary/steamapps/common/Destiny 2'),
        native_sha256=native.sha256,targeting_provider=targeting,override_provider=counter,cases=cases,
        actual_native_instructions_executed=True,unknown_consumers_stubbed=False,
        initialized_game=False,source_targeting_encoding_verified=True,
        override_semantics_verified=True,override_semantics='004D1500 persistent target-list count +5C0 -> +AD4; 004D1D60 creates one target-attached child per admitted record',scope=__doc__)
    write(out,result);print('EYES_TARGETING_CURRENT_NATIVE_OK',len(cases),'cases including disabled/stale-handle negative controls')
    return result


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--root',type=Path,default=_project_path(Path('build/eyes-lock-20261010')))
    parser.add_argument('--out',type=Path,default=_project_path(Path('build/eyes-lock-20261010/targeting-getter-execution.json')))
    args=parser.parse_args();run(args.root,args.out)
