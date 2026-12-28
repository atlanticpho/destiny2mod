"""Preserve B11F inherited subobjects and real current native identities.

This does not mistake reflection getters for the component's business ctor.
No native function, curve expression, shader, VM or game is executed.
"""
import argparse,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import trace_solar_grenade_geometry_upload as trace
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_barrel_recoil import owned_pair
from hud_transition import decode_scalar_curve

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--inventory',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True)
    p.add_argument('--registration-proof',type=Path,default=Path('E:/A2/solar_b11f_lifecycle_closure_20261014_run1/report.json'))
    a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh B11F source receipt required')
    a.out.mkdir(parents=True);n=trace.CurrentNativeIndex(trace.IMAGE,trace.IMAGE_SHA);schemas=CurrentSchemaIndex(n);types={}
    for tag in ['8080B11F','80803564','80802EAA','80809AF4','80802C85','8080B7D1','80802DBD','80802EA4','80802EA3','808091B3','80803562','80803563','8080356A','8080B120','8080918C','8080918B','80803568','80803569']:
        r=schemas.schema(tag);types[tag]=dict(schema=r,declaration=declared_fields(schemas,r))
    leaves=[]
    # The old run1 shifted the registration mov/lea dataflow by one row.
    # 180E890/180E200 belong to another descriptor, not runtime3564.
    for start,end in [(0x7D9130,0x7D9183)]:
        ins=list(n.md.disasm(n.image[start:end],trace.BASE+start));assert ins[-1].mnemonic=='ret'and ins[-1].address+ins[-1].size==trace.BASE+end
        for i in ins:
            if i.mnemonic.startswith('j'):assert trace.BASE+start<=i.operands[0].imm<trace.BASE+end
        path=a.out/(f'{start:08X}.asm');path.write_text('; Complete bounded leaf including all branch returns\n'+'\n'.join(f'{i.address-trace.BASE:08X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');leaves.append(base.ref(path))
    sources=[];seen=set();g=base.read(a.inventory)
    for owner in g['expanded']:
        for row in owner.get('components',[]):
            if row['body_schema']!='8080B11F'or row['tag']in seen:continue
            tag=row['tag'];seen.add(tag);data=base.raw(row['source']['path']);body=row['body_offset']
            pair=owned_pair(data,body,tag,0x80803564,0x8080B11F)
            destruct=body+0x100+0x198+0x80
            nested=owned_pair(data,destruct,tag,0x80802EA3,0x80802EA4)
            curves=[]
            for offset,label in [(body+0x100+0x198+0x20,'2DBD curve20'),(destruct+0x98,'2EA4 timer98'),(body+0x100+0x198+0x1D8,'2DBD curve1D8')]:
                record=dict(label=label,source_offset=offset)
                try:record['original_object_curve_AST']=decode_scalar_curve(data,offset+16,'latest',input_name='original_object_input0')
                except Exception as error:record.update(decoded=False,error=f'{type(error).__name__}: {error}',source_header=data[offset:offset+96].hex())
                curves.append(record)
            source=dict(tag=tag,source=row['source'],body=body,definition_runtime_pair=pair,
                source_inherited_B7D1_offset=body+0x100,source_inherited_2DBD_offset=body+0x100+0x198,
                source_nested_2EA4=nested,object_curves=curves,
                actual_optional_array_counts=dict(B120_620=base.u32(data,body+0x620),type356A_638=base.u32(data,body+0x638),condition91B3_5F8=base.u32(data,body+0x5F8)),
                raw_3563_record_628=data[body+0x628:body+0x638].hex(),
                original_postload_fixup_optional_pointer_words={f'{off:X}':f'{struct.unpack_from("<Q",data,body+off)[0]:016X}'for off in [0x360,0x3A0,0x3E0,0x420]},
                full_native_definition_bytes=data[body:body+1880].hex(),full_source_runtime_bytes=data[pair['configuration_offset']:pair['configuration_offset']+1072].hex())
            sources.append(source)
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),inventory=base.ref(a.inventory),source_image=base.ref(trace.IMAGE),
        schemas=types,sources=sources,complete_native_leafs=leaves,
        exact_reflection_type_join=dict(definition=dict(schema='8080B11F',descriptor='143EC2950',slot='02A81A20',table='02383100',count=1,methods=['0029BC50']),
            instance=dict(schema='80803564',descriptor='143EC2970',slot='02A81A28',table='02383110',count=7,
                methods=['007D9130','007D8EF0','007D8B50','007D9190','007D8B20','007D8DE0','007D8E10'])),
        registration_proof=base.ref(a.registration_proof),
        registration_correction=dict(supersedes='b11f_source_closure_run1 registration only; raw fields and 15 curves remain source evidence',
            old_definition_table='02383110',old_instance_table='02383180',reason='Delayed mov/lea dataflow was attributed to the following registration row'),
        reflection_registration_is_not_business_activation=True,
        actual_component_ctor_and_8621_creation_context_consumer_closed=False,
        owned_nested_resource_consumers_exhaustive=False,source_only=True,native_code_executed=False,curves_evaluated=False,
        shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(sources=len(sources),curves=sum(len(r['object_curves'])for r in sources),decoded_curves=sum('original_object_curve_AST'in c for r in sources for c in r['object_curves']),business_activation_closed=False))

if __name__=='__main__':main()
