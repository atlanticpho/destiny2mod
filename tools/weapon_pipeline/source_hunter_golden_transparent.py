"""Freeze Golden's actual transparent graph ports and its two owned publishers.

Package sources are current245114; callback decoding uses the independently
pinned245048 backend. Unknown live input ownership is never filled from the
serialized zero states or from an unrelated weapon's controller.
"""
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT=Path(__file__).resolve().parents[2]
sys.path[:0]=[str(ROOT/'tools'),str(ROOT/'tools/weapon_pipeline'),
             str(ROOT/'tools/destiny_skill_assets/latest')]
from source_hunter_golden_fp import WORK,source
from source_hunter_golden_export import IMAGE
from current_pose_decoder import IMAGE_SHA
from catalog_body_actions import write,digest
from source_named_fields import decode_class,decode_interface_accessor
from source_object_channels import component,decode
from trace_player import resource,array
from source_fire_effects import sequence_nodes
from divinity_current_native_index import CurrentNativeIndex,registrations,BASE
from current_native_schema_index import CurrentSchemaIndex


def pin(tag):
    paths=list(WORK.glob('*/raw/'+tag+'.bin'))
    raw=source(tag)
    return dict(tag=tag,path=str(paths[0]),sha256=hashlib.sha256(raw).hexdigest(),bytes=len(raw))


def need(value,message):
    if not value:raise ValueError(message)


def run():
    out=WORK/'transparent-publisher-native';out.mkdir(exist_ok=True)
    wrapper=source('80C2E045');rows=[]
    for index,at in enumerate(array(wrapper,24,56)):
        endpoints=[]
        for offset in (0,24):
            tag,schema,position,key,component_index,mode,reserved=struct.unpack_from('<IIQIhbb',wrapper,at+offset)
            need(reserved==0,'New actual wrapper endpoint reserved byte')
            endpoints.append(dict(tag=f'{tag:08X}',schema=f'{schema:08X}',offset=position,
                namespace=f'{key:08X}',component_index=component_index,mode=mode))
        rows.append(dict(index=index,offset=at,endpoints=endpoints,raw56=wrapper[at:at+56].hex()))
    write(out/'held-wrapper-bindings.json',dict(wrapper=pin('80C2E045'),bindings=rows))
    graphraw=source('80C38CD2');graph=component(graphraw,'80C38CD2')
    runtime=resource(graphraw,16)[1];properties=array(graphraw,runtime+0x30,80)
    inputs=[]
    native=CurrentNativeIndex(IMAGE,IMAGE_SHA);schemas=CurrentSchemaIndex(native)
    regs=registrations(native,0x6D30BC,0x6D82B9)+registrations(native,0xEB9A8C,0xEBAC66)
    for key,binding_index,expected_provider,expected_accessor,expected_owner,selector,getter in [
        ('603090C4',64,'80C38CCC','80C3A7E8','8080816E',0,0x16473E0),
        ('A98CE5CA',59,'80C38C70','80C3A2B1','808037E9',20,0x122D40)]:
        row=rows[binding_index];first,second=row['endpoints']
        need((first['tag'],first['schema'],second['tag'],second['schema'])==
             ('80C38CD2','808095B0',expected_provider,'808098D2'),'Actual owned port changed')
        instance=first['offset'];owner,cls,configuration=struct.unpack_from('<IIQ',graphraw,instance)
        need((owner,cls)==(0x80C38CD2,0x808095AF)and configuration in properties,'Graph property type changed')
        index=properties.index(configuration)
        need(graph['channels'][key]['index']==index,'Owned graph channel index changed')
        provider=source(expected_provider);interface=second['offset']
        definition=resource(provider,interface)[1]
        owner,owner_schema,state=struct.unpack_from('<IIQ',provider,definition)
        need(owner==int(expected_provider,16)and owner_schema==int(expected_owner,16),'Provider runtime class changed')
        need(struct.unpack_from('<IIQ',provider,state)==(owner,struct.unpack_from('<I',provider,state+4)[0],definition),
             'Provider reciprocal backlink changed')
        accessor,provider_key=struct.unpack_from('<I',provider,interface+8)[0],struct.unpack_from('<I',provider,interface+32)[0]
        need((accessor,provider_key)==(int(expected_accessor,16),int(key,16)),'Actual accessor/key changed')
        access=decode_interface_accessor(source(expected_accessor))
        need([(r['owner_schema'],r['selector'])for r in access['entries']]==[(expected_owner,selector)],'Accessor signature changed')
        identity=schemas.schema(expected_owner)
        descriptors={r['descriptor']for r in identity['native_identities']}
        registration=[r for r in regs if r['descriptor']in descriptors]
        need(len(registration)==1,'Actual native getter registration not unique')
        method=registration[0]['methods'][selector]
        need(int(method['callback'],16)==BASE+getter,'Getter callback changed')
        inputs.append(dict(key=key,wrapper_binding=row,graph=pin('80C38CD2'),graph_index=index,
            provider=pin(expected_provider),provider_interface=interface,provider_runtime_row=definition,
            provider_definition_row=state,provider_runtime_schema=expected_owner,accessor=pin(expected_accessor),
            accessor_declaration=access,native_identity=identity,registration=registration[0],selected_method=method))
    sequence=source('80C38CCC');definition=resource(sequence,24)[1];runtime=resource(sequence,16)[1]
    channeldefs=array(sequence,definition+0x1F8,56);channelstates=array(sequence,runtime+0xF0,64)
    works=[n for n in sequence_nodes(sequence)if n['schema']=='808091D1']
    need(len(works)==1 and len(channeldefs)==len(channelstates)==1,'Selected owned Work2 channel shape changed')
    work=works[0];at=work['offset'];target=struct.unpack_from('<i',sequence,at+40)[0]
    need(at==0x1440 and target==0 and sequence[at+32]==255,'Owned Work2 target/selector changed')
    bound=array(sequence,runtime+0x100,48)
    need(len(bound)==1,'Golden Work2 original bound source count changed')
    bound_definition=struct.unpack_from('<Q',sequence,bound[0]+8)[0]
    need(struct.unpack_from('<I',sequence,bound_definition+32)[0]==0x79FD498A,'Actual Work2 input key changed')
    expression=at+48;code=bytes(sequence[p]for p in array(sequence,expression,1))
    constants=[list(struct.unpack_from('<4f',sequence,p))for p in array(sequence,expression+16,16)]
    refs=[struct.unpack_from('<I',sequence,p)[0]for p in array(sequence,expression+48,4)]
    need(code.hex()=='4a014c00'and not constants and refs==[0],'Actual Work2 identity expression changed')
    need(rows[45]['endpoints'][0]['offset']==bound_definition and rows[45]['endpoints'][1]['tag']=='80C38CD2',
         'Original Work2 bound graph link changed')
    workproof=dict(sequence=pin('80C38CCC'),work=work,target_index=target,target_key='603090C4',
        channel_definition=channeldefs[0],channel_runtime=channelstates[0],
        source_work_raw112=sequence[at:at+112].hex(),source_timing_float12_to24=list(struct.unpack_from('<4f',sequence,at+12)),
        bytecode=code.hex(),constants=constants,refs=refs,
        expression=decode(code,constants,['original_progress_input0','actual_bound_79FD498A']),
        input_binding=rows[45],input_channel=graph['channels']['79FD498A'],
        original_native_work_kind=2,original_work2_dispatch='1647980 start;1647B20 tick;1647AA0 end;1647740 stop',
        native_sequence_scheduler_reproduced=False)
    weaponclass=decode_class(source('80C39F8A'));weapon=source('80C38C70')
    wb=resource(weapon,24)[1];weaponinput=weaponclass['fields']['weapon_input']
    need(weaponinput['schema']=='808037E7'and wb+weaponinput['offset']==0x3898,'Actual weapon_input field changed')
    scalarproof=dict(source=pin('80C38C70'),class_source=pin('80C39F8A'),declared_field=weaponinput,
        runtime_row=0x3898,definition_row=0x930,state_value_float_offset=0x28,
        getter='122D40 copies+splat runtime28; returns runtime28>0',
        writer='122AD0 branches on runtime20, clamps elapsed ramp using runtime2C/30/34/38, writes runtime28',
        direct_callers=[dict(site='122D96',owner='122D60'),dict(site='122EC5',owner='122EA0'),dict(site='186041E',owner='18603F0')],
        caller_122EA0='bit22 selects incoming float input or zero, then resets other flags/fields',
        unresolved=['Actual live float passed into37E9 update and its input-state admission; protected callbacks122F40/6D13C0 are outside this frozen image',
                    'Native37E9 source runtime state is not the serialized offline zero template'],
        runtime_input_bound=False,static_zero_substitution=False)
    checks=[]
    for rva,want in [(0x16473E0,'movups xmm0, xmmword ptr [rcx + 0x20]'),
                     (0x16473E7,'cmp dword ptr [rcx + 0x30], 0'),
                     (0x122D40,'movss xmm0, dword ptr [rcx + 0x28]'),
                     (0x122C6E,'movss dword ptr [rbx + 0x28], xmm1')]:
        ins=next(native.md.disasm(native.image[rva:rva+15],BASE+rva))
        need(ins.mnemonic+' '+ins.op_str==want,'Actual native producer instruction changed')
        checks.append(dict(rva=f'{rva:08X}',instruction=want,raw=ins.bytes.hex()))
    report=dict(schema=1,source_version='245114.26.10.13.2000.v500_live.main',
        frozen_math_backend_version=245048,frozen_image=dict(path=str(IMAGE),sha256=IMAGE_SHA),
        sources=[pin(t)for t in ['80C2E045','80C38CCC','80C38CD2','80C38C70','80C39F8A','80C3A2B1','80C3A7E8']],
        owned_input_ports=inputs,source_work2_603090C4=workproof,source_scalar_A98CE5CA=scalarproof,
        F273304A_graph_expression=graph['channels']['F273304A'],native_instruction_checks=checks,
        no_default_live_value_invented=True,transparent_runtime_inputs_complete=False,
        production_modified=False,client_run=False)
    write(out/'receipt.json',report)
    print('GOLDEN_TRANSPARENT_OWNED_PORTS',len(inputs),'wrapper_rows',len(rows),'live_fraction_input_unresolved',flush=True)


if __name__=='__main__':run()
