"""Execute current schema-entry/hash registration and sword condition blocks.

No unknown consumer is stubbed. Registration tests explicitly supply a
resolved dynamic resource handle and an in-progress sorted registry cursor;
they do not simulate the package cache. Child-provider validity/value tests
remain separate from the child accessor, which is not replaced with a fake.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
from pathlib import Path

from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
import unicorn.x86_const as xr

from audit_sword_next_attack_current import WEAPONS, candidates, source_raw, endpoint, native_pair
from current_native_schema_index import CurrentSchemaIndex, ROOT, SOURCE_TABLE, COUNT
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_motion import component_body
from source_named_fields import component_type_pair, decode_class
from inspect_clips import array


def packed(value):
    return struct.unpack('<I',struct.pack('<f',value))[0]


class Oracle:
    STACK = 0x7001F008
    STOP = 0x600FFFF0
    CANDIDATE, VECTOR, PAYLOAD, CONTEXT = 0x60001000,0x60002000,0x60003000,0x60004000

    def __init__(self,index):
        self.index = index
        self.u = Uc(UC_ARCH_X86,UC_MODE_64)
        self.u.mem_map(BASE,(len(index.image)+4095)&~4095)
        self.u.mem_write(BASE,index.image)
        self.u.mem_map(0x60000000,0x100000)
        self.u.mem_map(0x70000000,0x20000)
        self.reg(xr.UC_X86_REG_RSP,self.STACK)
        self.u.mem_write(self.STACK,struct.pack('<Q',self.STOP))
        self.run(0x1A94E40,self.STOP,50000)
        if struct.unpack('<QI',self.u.mem_read(BASE+0x30975D0,12)) != (BASE+0x3EC9A60,1):
            raise ValueError('Current original initializer did not register its actual group')

    def reg(self,name,value):
        self.u.reg_write(name,value)

    def run(self,rva,stop,count=10000):
        self.u.emu_start(BASE+rva,stop,count=count,timeout=2_000_000)
        if self.u.reg_read(xr.UC_X86_REG_RIP) != stop:
            raise ValueError(f'Current block {rva:X} did not reach its boundary')

    def register(self,row,handle,negative=False):
        at = BASE+int(row['row_rva'],16)
        expected = BASE+int(row['metadata_rva'],16)
        self.reg(xr.UC_X86_REG_R15,at)
        self.reg(xr.UC_X86_REG_R12,0)
        self.reg(xr.UC_X86_REG_RDX,BASE+0x2AB08D0)
        self.run(0x1404D80,BASE+0x1404DA6,40)
        actual = self.u.reg_read(xr.UC_X86_REG_RBP)
        if actual != expected or self.u.reg_read(xr.UC_X86_REG_R8) != row['entry']:
            raise ValueError('Original package/index row decoded a different metadata record')
        if self.u.reg_read(xr.UC_X86_REG_RCX) != BASE+0x2AB08D0+row['package']*160:
            raise ValueError('Original package descriptor address differs')
        identities = row['native_identities']
        if len(identities) != 1:
            raise ValueError('Expected one exact current native name registration')
        identity = identities[0]; descriptor = int(identity['descriptor'],16)
        template = struct.unpack('<Q',self.u.mem_read(descriptor+0x18,8))[0]
        self.u.mem_write(descriptor,struct.pack('<I',0xFFFFFFFF))
        self.u.mem_write(descriptor+8,bytes(8))
        self.u.mem_write(BASE+0x3EC9A6C,struct.pack('<I',identity['identity_ordinal']))
        self.u.mem_write(self.STACK+0x50,struct.pack('<I',handle))
        if negative:
            copied = bytearray(self.index.image[expected-BASE:expected-BASE+row['metadata_size']])
            struct.pack_into('<I',copied,8,int(row['name_hash'],16)^1)
            self.u.mem_write(0x60010000,bytes(copied))
            self.reg(xr.UC_X86_REG_RBP,0x60010000)
        self.reg(xr.UC_X86_REG_RSP,self.STACK)
        self.reg(xr.UC_X86_REG_R13,BASE+0x30975D8)
        self.reg(xr.UC_X86_REG_R12,0)
        self.reg(xr.UC_X86_REG_RSI,0)
        self.run(0x1404DCB,BASE+0x1404E78,1000)
        bound = struct.unpack('<Q',self.u.mem_read(descriptor+8,8))[0]
        assigned = struct.unpack('<I',self.u.mem_read(descriptor,4))[0]
        if negative:
            if bound or assigned != 0xFFFFFFFF:
                raise ValueError('Mismatched metadata hash was incorrectly registered')
        elif bound != expected or assigned != handle:
            raise ValueError('Original registration did not bind the expected descriptor')
        elif struct.unpack('<QI',self.u.mem_read(template,12)) != (descriptor,handle):
            raise ValueError('Original registration did not update its native template')
        return dict(source=row['schema'],metadata=row['metadata_rva'],name_hash=row['name_hash'],
            descriptor=hex(descriptor),resolved_handle_fixture=hex(handle),
            metadata_written=hex(bound),dynamic_id_written=hex(assigned),negative_hash_control=negative)

    def predicate(self,payload,handle,current_bits):
        c,v,p,context = self.CANDIDATE,self.VECTOR,self.PAYLOAD,self.CONTEXT
        self.u.mem_write(c+0x18,struct.pack('<I',1))
        self.u.mem_write(c+0x20,struct.pack('<q',v-(c+0x30)))
        self.u.mem_write(v,struct.pack('<q',p-v))
        self.u.mem_write(p-4,struct.pack('<I',handle))
        self.u.mem_write(p,payload)
        self.u.mem_write(context,bytes(40))
        self.u.mem_write(context+0x18,struct.pack('<I',0xFFFFFFFF))
        self.u.mem_write(self.STACK,struct.pack('<Q',self.STOP))
        for reg,value in ((xr.UC_X86_REG_RSP,self.STACK),(xr.UC_X86_REG_RCX,c),
                          (xr.UC_X86_REG_R8,context),(xr.UC_X86_REG_R9,context),
                          (xr.UC_X86_REG_XMM1,current_bits)):
            self.reg(reg,value)
        accesses = []
        hook = self.u.hook_add(UC_HOOK_CODE,lambda _,address,size,data:
            accesses.append(hex(address-BASE)) if address in (BASE+0xFA4080,BASE+0x232F50) else None)
        try:
            self.run(0xB28160,self.STOP,5000)
        finally:
            self.u.hook_del(hook)
        if accesses:
            raise ValueError('Invalid-context fixture unexpectedly used a child accessor')
        return self.u.reg_read(xr.UC_X86_REG_RAX)&0xFF

    def child_comparison(self,threshold_bits,child_bits):
        self.reg(xr.UC_X86_REG_XMM6,threshold_bits)
        self.reg(xr.UC_X86_REG_XMM0,child_bits)
        self.reg(xr.UC_X86_REG_RSI,1)
        self.run(0xB28402,BASE+0xB28527,10)
        return self.u.reg_read(xr.UC_X86_REG_RSI)&0xFF

    def defaults(self,source,body):
        at=0x60020000
        self.u.mem_write(at,source)
        values=[]
        for offset in range(0x48,0x128,0x20):
            self.u.mem_write(self.STACK,struct.pack('<Q',self.STOP))
            self.reg(xr.UC_X86_REG_RSP,self.STACK)
            self.reg(xr.UC_X86_REG_RCX,at+body+offset)
            self.run(0x1847BA0,self.STOP,100)
            bits=self.u.reg_read(xr.UC_X86_REG_XMM0)&0xFFFFFFFF
            values.append(dict(definition_property_offset=hex(offset),
                value=struct.unpack('<f',struct.pack('<I',bits))[0],f32_bits=f'{bits:08X}'))
        return values


def magazine_role(oracle,root,item):
    """Find the owned producer from the original *named* translator member."""
    folder=_project_path(root/'source/raw');pattern=source_raw(folder,item['pattern'])
    members=[struct.unpack_from('<I',pattern,p)[0] for p in array(pattern,8,12)]
    matches=[]
    for at in array(pattern,24,56):
        first=endpoint(pattern,at,members);second=endpoint(pattern,at+24,members)
        if first['schema']!='80809A9F' or second['schema']!='80802BBD':continue
        data=source_raw(folder,first['resource'])
        try:pair=component_type_pair(data,first['resource'])
        except ValueError:continue
        declaration_raw=source_raw(folder,pair['definition'])
        declaration=decode_class(declaration_raw)
        field=declaration['fields'].get('weapon_magazine_component_slot')
        if not field or pair['body_offset']+field['offset']!=first['target']:continue
        if field['schema']!='80809A9F':raise ValueError('Named magazine slot schema differs')
        producer=source_raw(folder,second['resource']);prop=second['target']
        relative,getter,flags,trailing=struct.unpack_from('<qIIQ',producer,prop)
        if flags or trailing:raise ValueError('Magazine provider property reference differs')
        body=prop+relative
        native_pair(producer,second['resource'],body,0x80801F74,0x80802EBA)
        defaults=oracle.defaults(producer,body)
        if [v['value'] for v in defaults]!=[50.,50.,50.,0.,0.,1.,1.]:
            raise ValueError('Actual source magazine defaults differ')
        matches.append(dict(binding_offset=hex(at),translator=first['resource'],
            translator_definition=pair['definition'],translator_class_name=declaration['name'],
            named_member=field,definition_slot=hex(first['target']),
            declaration_sha256=hashlib.sha256(declaration_raw).hexdigest(),
            producer=second['resource'],producer_sha256=hashlib.sha256(producer).hexdigest(),
            producer_definition='80801F74',producer_instance='80802EBA',
            property_offset=hex(prop),getter=f'{getter:08X}',original_defaults=defaults,
            original_default_reader_rva='01847BA0',
            role='source-named weapon_magazine_component_slot provider, not an attack elapsed-time clock'))
    if len(matches)!=1:raise ValueError('Owned named magazine provider ambiguous')
    return matches[0]


def check(workbench):
    native = CurrentNativeIndex(); schemas = CurrentSchemaIndex(native); oracle = Oracle(native)
    expected = {0x808038CA:('80F0BBFE','0x143eb6b10',16),
                0x808038CB:('E9EF3D51','0x143eb6af0',12)}
    registrations = []
    for schema,(name,descriptor,size) in expected.items():
        row = schemas.schema(schema)
        if (row['name_hash'],row['native_identities'][0]['descriptor'],row['declared_value_size']) != (name,descriptor,size):
            raise ValueError('Current formal condition identity differs')
        registrations.append(oracle.register(row,schema,negative=True))
        registrations.append(oracle.register(row,0x150011+(schema==0x808038CB)))
    # Explicit native class-section controls of the generic schema index.
    for schema in (0x808036F2,0x80802EBA):
        row = schemas.schema(schema)
        explicit = native.type_identity(schema)
        if len(explicit)!=1 or explicit[0]['metadata_rva'] != row['metadata_rva']:
            raise ValueError('Source package/index mapping disagrees with explicit native class section')
        registrations.append(oracle.register(row,0x150020+len(registrations)))
    rows = [];roles=[]
    for weapon in WEAPONS:
        root = _project_path(Path(workbench))/str(weapon)/'runs/latest_import_20261006'
        catalog = json.loads((_project_path(root/'source/catalog.json')).read_text(encoding='utf-8-sig'))
        if catalog['strategy'] != 'DESTINY2_LATEST':
            raise ValueError('Latest owned source required')
        roles.append(dict(weapon=weapon,**magazine_role(oracle,root,catalog['items'][0])))
        for tag in catalog['items'][0]['resources']:
            source = source_raw(_project_path(root/'source/raw'),tag); body,kind = component_body(source)
            if kind != 0x808036B6:
                continue
            for candidate_row in candidates(source,body,schemas):
                for entry in candidate_row['entries']:
                    for condition in entry['conditions']:
                        schema = int(condition['schema'],16)
                        if schema not in expected:
                            raise ValueError('Unverified source condition in tested candidate')
                        payload = bytes.fromhex(condition['payload_hex'])
                        threshold_bits = struct.unpack_from('<I',payload)[0]
                        threshold = struct.unpack('<f',payload[:4])[0]
                        identity = dict(weapon=weapon,component=tag,condition_offset=condition['offset'],
                            schema=condition['schema'],threshold=threshold,
                            original_payload_hex=payload.hex(),action_hash=entry['action_hash'])
                        if schema==0x808038CB:
                            cases=[]
                            for label,bits,wanted in (('before',threshold_bits-1,0),('equal',threshold_bits,1),('after',threshold_bits+1,1)):
                                actual=oracle.predicate(payload,0x150012,bits)
                                if actual!=wanted:raise ValueError(('Direct threshold differs',identity,label,actual))
                                cases.append(dict(case=label,current_f32_bits=f'{bits:08X}',accepted=bool(actual)))
                            rows.append(dict(**identity,predicate='direct_current_scalar',cases=cases))
                        else:
                            actual=oracle.predicate(payload,0x150011,packed(0))
                            if actual!=1:raise ValueError(('Original invalid-context guard differs',identity))
                            cases=[]
                            if threshold>0:
                                for label,bits,wanted in (('before',threshold_bits-1,0),('equal',threshold_bits,1),('after',threshold_bits+1,1)):
                                    accepted=oracle.child_comparison(threshold_bits,bits)
                                    if accepted!=wanted:raise ValueError(('Child scalar comparison differs',identity,label))
                                    cases.append(dict(case=label,child_f32_bits=f'{bits:08X}',accepted=bool(accepted)))
                            rows.append(dict(**identity,predicate='conditional_child_scalar',
                                signed_child_selector=struct.unpack_from('<b',payload,12)[0],
                                invalid_parent_context_accepted=True,child_comparison_cases=cases,
                                actual_child_accessor_executed=False))
    return dict(status='passed_current_original_condition_identity_and_bounded_predicates',
        current_image_sha256=native.sha256,compiler_container_rva=hex(ROOT),source_index_rva=hex(SOURCE_TABLE),
        source_index_count=COUNT,formal_mapping={f'{k:08X}':schemas.schema(k) for k in expected},
        original_native_registration_checks=registrations,source_conditions=len(rows),rows=rows,
        source_named_magazine_provider_roles=roles,
        predicate_cases=sum(len(row.get('cases',[]))+len(row.get('child_comparison_cases',[]))+
            int(row.get('invalid_parent_context_accepted',False)) for row in rows),
        native_initializers_executed=['01A94E40','01A892E0','014052E0'],
        original_entry_decode_block=['01404D80','01404DA6'],original_hash_writer_block=['01404DCB','01404E78'],
        whole_direct_reader_and_real_cookie_check_executed=True,unknown_functions_stubbed=[],
        fixtures=['Native registration supplies resolved dynamic handles and sorted table cursor; package cache allocation is outside this check',
                  'Source payload copied unchanged, serialized type replaced with the corresponding bound dynamic ID',
                  'Parent context invalid in whole child-reader cases; positive child scalar comparison runs only the original comparison tail'],
        original_child_provider_bound=False,clock_units_bound=False,production_cancel_enabled=False)


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--workbench',type=Path,default=_project_path(Path('E:/A1/weapons/workbench')))
    parser.add_argument('--output',type=Path,default=_project_path(Path('build/sword-acceptance-20261008/current-condition-native-check.json')))
    args=parser.parse_args(); result=check(args.workbench)
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print('PASS: current formal CA/CB registration, native boundaries for',result['source_conditions'],'original conditions; child provider/clock remain unbound')
