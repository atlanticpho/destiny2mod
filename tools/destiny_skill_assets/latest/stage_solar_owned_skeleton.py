"""Preserve every declared original Solar81DE skeletal array, source-only."""
import argparse
from pathlib import Path
import struct
import prepare_solar_grenade_field_owner as base
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_solar_grenade_geometry_upload import CurrentNativeIndex, IMAGE, IMAGE_SHA
from trace_player import array,resource


def main():
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--source',type=Path,required=True);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh owned skeleton source output required')
    a.out.mkdir(parents=True);data=base.raw(a.source);body=resource(data,24)
    if body is None or body[0]!=0x808081DE:raise ValueError('Not the actual81DE skeleton definition')
    at=body[1];s=CurrentSchemaIndex(CurrentNativeIndex(IMAGE,IMAGE_SHA));schemas={}
    for tag in ['808081DE','808081DD','80808642','80809F4F','80800006','808081E1','808081DF']:
        row=s.schema(tag);schemas[tag]=dict(schema=row,fields=declared_fields(s,row))
    definitions=declared_fields(s,s.schema('808081DE'))['fields']
    if [r['byte_offset']for r in definitions]!=[0x90,0xA0,0xB0,0xC0,0xD0,0xF8,0x108]:
        raise ValueError('Current81DE source declaration changed')
    fields=[]
    for name,offset,row_type in [('hierarchy',0x90,'80808642'),('default_object_space',0xA0,'80809F4F'),
            ('inverse_object_space',0xB0,'80809F4F'),('range_index_map',0xC0,'80800006'),
            ('inner_index_map',0xD0,'80800006'),('source_interfaces',0xF8,'808081E1')]:
        stride=schemas[row_type]['schema']['declared_value_size'];indices=array(data,at+offset,stride)
        count=base.u32(data,at+offset);pointer=at+offset+8
        header=pointer+struct.unpack_from('<q',data,pointer)[0]if count else None
        if count and (base.u32(data,header+8)!=int(row_type,16)or struct.unpack_from('<Q',data,header)[0]!=count):
            raise ValueError('Actual skeleton typed row header differs')
        rows=[]
        for index,start in enumerate(indices):
            raw=data[start:start+stride];row=dict(index=index,offset=start,raw_hex=raw.hex())
            if row_type=='80808642':
                value=struct.unpack('<4I',raw);row.update(hash=f'{value[0]:08X}',parent=struct.unpack('<i',raw[4:8])[0],remaining_source_words=list(value[2:]))
            elif row_type=='80809F4F':
                row.update(source_u32_bits=list(struct.unpack('<8I',raw)),source_float8=list(struct.unpack('<8f',raw)))
            elif row_type=='80800006':row.update(source_u16=struct.unpack('<H',raw)[0])
            else:row.update(original_reference_words=list(struct.unpack('<6I',raw)),interpreted_as_new_owned_resource=False)
            rows.append(row)
        fields.append(dict(name=name,definition_offset=offset,row_schema=row_type,stride=stride,count=count,
            original_header_offset=header,rows=rows))
    out=dict(item=2216698406,tag=a.source.stem,source=base.ref(a.source),tool=base.ref(__file__),
        current_native_schema_image=base.ref(IMAGE),actual_definition_body=at,schemas=schemas,fields=fields,
        scalar_81DF_at_108=dict(source_hex=data[at+0x108:at+0x10C].hex(),value=base.u32(data,at+0x108)),
        decoded_node_count=fields[0]['count'],original_inverse_and_index_map_arrays_preserved=True,
        transforms_recomputed_or_defaulted=False,source_only=True,compiled=False,formulas_evaluated=False,
        VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,complete_skill=False,whole_skill_test_allowed=False)
    base.save(a.out/'report.json',out);print(dict(nodes=out['decoded_node_count'],arrays=len(fields),source_only=True))


if __name__=='__main__':main()
