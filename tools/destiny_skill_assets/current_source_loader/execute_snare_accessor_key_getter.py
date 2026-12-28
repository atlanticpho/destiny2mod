"""Execute Snare's real941540 thunk with a strictly checked AC1 postload model.

Extends the separate, frozen key-getter experiment. Actual interface/source
signature parity is checked from the current2BBF registration. The accessor
callback fixup and 40B interface are declared offline loader allocations;
original postload, original generic resolver bodies, and live activation are
not claimed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

sys.dont_write_bytecode = True
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(Path(__file__)).resolve().parent),
               str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import execute_snare_key_getter as key
from divinity_current_native_index import CurrentNativeIndex, BASE, registrations
from current_native_schema_index import CurrentSchemaIndex
from source_named_fields import decode_interface_accessor
import unicorn.x86_const as ux
import unicorn as u

PINS = {
    'tools/destiny_skill_assets/current_source_loader/execute_snare_key_getter.py':
        '643e71820a4704beeff79c0a9c15c00fb98799cd518dc4b68fdbb4fbf3027915',
    'build/current-snare-key-getter-execution-20261011/run1/snare_key_getter_execution.json':
        '63c7d2a39e3a35b9399bc1f2d4a6cc5cbf5fc4404d1f5cdb87a40c16d30d337f',
    'build/current-snare-action-publisher-20261011/nested_accessor_raw/80C36AC1.bin':
        'db3361e02761a9c0ecb49ed8c7d4fcb897065a7970e70764388a81f83e782dfb',
    'build/current-rig-query-initializer-followup-20261010/accessor_postload_static/accessor_postload_static_probe.json':
        '65ac6d7483b3d454f53eba6ea43e79ee7940750dccfea3e54a937d5342865a2b',
    'build/current-snare-key-getter-execution-20261011/accessor_run1/execute_snare_accessor_key_getter.run1.py':
        'f80a6689d096a73408a0495d01d50235153fc8bc39d6bf3bd9c762b6aa20fcfb',
}


def sha(b):
    return hashlib.sha256(b).hexdigest()


def need(value, reason):
    if not value:
        raise ValueError(reason)


class StrictExperiment(key.Experiment):
    """Admit only the model fields explicitly initialized by this experiment."""
    def __init__(self,*args,**kwargs):
        records=key.MODEL+0x1000;pool=records+0x619*64
        entry=key.MODEL+0x40000+0x1B64*32
        self.known_model_reads=[
            (key.MODEL,key.MODEL+8,'cache root table pointer'),
            (key.MODEL+0x10,key.MODEL+0x14,'cache table stride'),
            (pool+8,pool+16,'source package pool entry pointer'),
            (pool+0x30,pool+0x38,'source package entry stride and mask'),
            (entry+8,entry+16,'actual source resource pointer delta'),
            (key.MODEL+0x30000,key.MODEL+0x30008,'strict current method callback record'),
            (key.MODEL+0x90000,key.MODEL+0x90004,'native key output'),
        ]
        self.known_model_writes=[(key.MODEL+0x90000,key.MODEL+0x90004,'native key output')]
        super().__init__(*args,**kwargs)

    def on_memory(self,vm,access,address,size,value,unused):
        if key.MODEL <= address < key.MODEL+0x100000:
            fields=self.known_model_writes if access==u.UC_MEM_WRITE else self.known_model_reads
            need(any(key.span(address,size,a,z) for a,z,*_ in fields),
                 f'Uninitialized or unadmitted offline model field {address:X}+{size}')
        super().on_memory(vm,access,address,size,value,unused)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    out=parser.parse_args().out.resolve()
    need(not out.exists(),'Refuse existing output')
    inputs,data={},{}
    for path,expected in {**key.PINS,**PINS}.items():
        b=(_project_path(ROOT/path)).read_bytes();h=sha(b)
        need(expected is None or h==expected,'Input SHA changed: '+path)
        inputs[path]=dict(bytes=len(b),sha256=h);data[path]=b
    for path in ('tools/weapon_pipeline/divinity_current_native_index.py',
                 'tools/weapon_pipeline/current_native_schema_index.py',
                 'tools/weapon_pipeline/source_named_fields.py'):
        b=(_project_path(ROOT/path)).read_bytes();inputs[path]=dict(bytes=len(b),sha256=sha(b))
    n=CurrentNativeIndex(_project_path(ROOT/key.IMAGE),expected_sha=key.PINS[key.IMAGE]);s=CurrentSchemaIndex(n)
    # Exact current registry block reached by the actual descriptor's global.
    interface_schema=s.schema('80802BBF')
    descriptor=int(interface_schema['native_identities'][0]['descriptor'],16)
    need(descriptor==BASE+0x3ED87D0,'Interface descriptor changed')
    need(struct.unpack_from('<Q',n.image,0x2A94398)[0]==descriptor,
         'Exact interface global no longer points to descriptor')
    ins=next(n.md.disasm(n.image[0x940052:0x940059],BASE+0x940052))
    need(ins.address+ins.size+ins.operands[1].mem.disp==BASE+0x2A94398,
         'Exact registry RIP edge changed')
    interface_regs=registrations(n,0x93F78C,0x9414D3)
    owners=registrations(n,0x6D30BC,0x6D82B9)

    def unique(rows,tag):
        identities=s.schema(tag)['native_identities'];need(len(identities)==1,'Ambiguous identity')
        matches=[x for x in rows if x['descriptor']==identities[0]['descriptor']]
        need(len(matches)==1,'Missing strict current registry '+tag)
        return matches[0]

    interface=unique(interface_regs,'80802BBF')
    nested=unique(owners,'8080364D');mainreg=unique(owners,'808034B1')
    main_method=dict(mainreg['methods'][12],descriptor=mainreg['descriptor'])
    original=data[list(PINS)[2]];copy=bytearray(original)
    decoded=decode_interface_accessor(original)
    need((decoded['definition_interface'],decoded['instance_interface'],len(decoded['entries']))==
         ('80802BC0','80802BBF',31),'Actual AC1 interface identity/count changed')
    need(len(interface['methods'])==31,'Current interface method count changed')
    loaded=[]
    for ordinal,row in enumerate(decoded['entries']):
        need(row['owner_schema']=='8080364D','Unexpected source owner')
        method=nested['methods'][row['selector']];decl=interface['methods'][ordinal]
        need(method['signature']==decl['signature'],'Current owner/interface signature mismatch')
        at=row['offset']+8
        need(struct.unpack_from('<Q',copy,at)[0]==0,'Source callback was not empty')
        struct.pack_into('<Q',copy,at,int(method['callback'],16))
        loaded.append(dict(interface_ordinal=ordinal,source_row_offset=row['offset'],
                           callback_field_offset=at,owner=row['owner_schema'],selector=row['selector'],
                           callback=method['callback'],signature=method['signature'],
                           owner_registry_entry=method['entry_rva'],
                           interface_registry_entry=decl['entry_rva'],
                           original_callback_qword='0000000000000000',
                           callback_fixup_is_explicit_model=True))
    need((loaded[25]['selector'],loaded[25]['callback'],loaded[25]['signature'])==
         (8,'0x140660ed0','2E060467'),'Getter ordinal parity changed')
    raw=data['build/current-snare-bomb-source-20261011/raw/80C33B64.bin']
    modifier=data['build/current-snare-bomb-source-20261011/raw/80C30F9F.bin']
    aggregate=data['build/current-snare-source-initializer-20261011/root_replay/conditional_aggregate_0.bin']
    key.FUNCTIONS=key.FUNCTIONS+(0x941540,)
    runs=[]
    for use_modifier in (False,True):
        ex=StrictExperiment(n,s,raw,modifier,aggregate,main_method,
                          'AC1_initializer_only' if not use_modifier else 'AC1_conditional_367D_applied')
        ex.call(0x660130,key.SOURCE+key.NESTED,key.SOURCE+key.AGGREGATE)
        if use_modifier:
            ex.mode='modifier_case';ex.finished=False
            ex.vm.reg_write(ux.UC_X86_REG_RBX,key.SOURCE+key.AGGREGATE)
            ex.vm.reg_write(ux.UC_X86_REG_R11,key.MODIFIER+10272)
            ex.vm.emu_start(BASE+0x18837B5,BASE+0x18837DA,count=32)
            need(ex.finished,'Exact typed write block did not finish')
            ex.mode='AC1_conditional_367D_applied'
        accessor_address=key.MODEL+0xA0000;view_address=key.MODEL+0xB0000
        ex.vm.mem_write(accessor_address,bytes(copy))
        # Source-backed explicit 40B interface view: only the two fields the
        # owned thunk reads are initialized. No native materialization claimed.
        ex.vm.mem_write(view_address,struct.pack('<QQ',accessor_address,key.SOURCE+key.NESTED))
        ex.known_model_reads.extend([(accessor_address,accessor_address+len(copy),'source-backed AC1 postload copy'),
                                     (view_address,view_address+16,'two initialized interface view fields')])
        ex.call(0x941540,view_address,ex.out)
        row=ex.report();expected='FC3FDB00' if use_modifier else '811C9DC5'
        need(row['returned_key']==expected,'Actual thunk/getter result changed')
        need(all(x in row['original_instruction_counts'] for x in
                 ('00941577','00660ED0','01A954B4','00666F30')),
             'Original thunk did not reach full embedded callback path')
        slot=0x288+struct.unpack_from('<q',copy,0x18)[0]
        need(slot==loaded[25]['callback_field_offset'],'Actual thunk slot does not match source ordinal')
        row.update(interface_view_address=f'{view_address:X}',source_accessor_address=f'{accessor_address:X}',
                   source_callback_slot_offset=slot,source_ordinal=25,actual_941540_executed=True,
                   original_postload_executed=False,actual_game_interface_materialization=False,
                   explicit_interface_model_fields=dict(table_pointer=f'{accessor_address:X}',
                                                        owner_pointer=f'{key.SOURCE+key.NESTED:X}'),
                   admitted_model_read_fields=[dict(start=f'{a:X}',end=f'{z:X}',basis=label)
                                              for a,z,label in ex.known_model_reads],
                   admitted_model_write_fields=[dict(start=f'{a:X}',end=f'{z:X}',basis=label)
                                               for a,z,label in ex.known_model_writes],
                   unknown_model_field_reads_stop=True)
        runs.append(row)
    out.mkdir(parents=True,exist_ok=False)
    cp=out/'80C36AC1.callbacks-offline-model.bin';cp.write_bytes(copy)
    owner=n.entry(0x93F740)
    report=dict(status='PASS_conditional_Snare_actual_AC1_interface_thunk_key_getter',
                tool=dict(path=str(_project_path(Path(__file__)).resolve()),sha256=sha(_project_path(Path(__file__)).read_bytes())),
                inputs=inputs,interface_schema=interface_schema,interface_registration=interface,
                exact_interface_registry_edge=dict(global_rva='02A94398',instruction_rva='00940052',
                   instruction_raw_hex=n.image[0x940052:0x940059].hex(),
                   straight_line_window=dict(start='0093F78C',end='009414D3',
                     sha256=sha(n.image[0x93F78C:0x9414D3])),
                   full_owned_function=dict(start=f'{owner[0]:08X}',end=f'{owner[1]:08X}',
                     sha256=sha(n.image[owner[0]:owner[1]]))),
                postload_model=dict(source='80C36AC1',definition_interface='80802BC0',
                   instance_interface='80802BBF',source_callback_fields_untouched_on_disk=True,
                   current_owner_interface_signature_parity_verified=True,rows=loaded,
                   original_postload_or_registry_initializer_executed=False,
                   model_basis='Existing pinned1418B10→10F1610 protocol; source owner/selector resolves current16B registry callback and writes row+8. This run applies that explicit model, not the original postloader.'),
                runs=runs,artifacts=[dict(path=str(cp),bytes=len(copy),sha256=sha(copy),
                   synthetic_callbacks_offline_model=True)],
                boundaries=dict(conditional_original_thunk_and_getter_executed=True,
                   original_generic_resolver_bodies_executed=False,native_type_guards_verified=False,
                   unknown_model_fields_readable=False,
                   native_descriptor_ID_changed=False,live_actor_request_published=False,
                   actual_selected_clip=False,actual_skill_release=False,FP_TP_bound=False,
                   clock_units_verified=False,MOD_or_runtime_assets_modified=False),
                next_input='Original source materialization/active override and actual modifier dispatch order remain separate; the actual source interface ordinal25 and current getter callback have now been checked with strict signature parity and original thunk execution.')
    dest=out/'snare_accessor_key_getter_execution.json';b=(json.dumps(report,indent=2)+'\n').encode('utf8');dest.write_bytes(b)
    print(json.dumps(dict(status='PASS',report=str(dest),sha256=sha(b),
                         keys=[x['returned_key'] for x in runs],original941540=True,
                         postload_is_explicit_model=True,live_skill_release=False)))


if __name__=='__main__':
    main()
