"""Latest typed barrel subobjects, separate from the installed MC controller.

Offsets belong to the explicit 8080BD8B layout. Validate reciprocal serialized
owner/configuration links before reading nested objects. SK2999 consumers use
the same relative curve/spring fields within their subobjects, but different
offsets for those subobjects within the barrel. Latest native execution has
not been verified; do not enable the full solver from this report alone.
"""
import math
import struct
from pathlib import Path
from source_motion import read, sha, component_body
from source_named_fields import decode_class,component_type_pair
from hud_program_links import checked_raw
from hud_transition import decode_scalar_curve
from hud_graphics import vector_evaluate,f32,typed

PROVIDER_EPSILON=struct.unpack('<f',bytes.fromhex('17b7d138'))[0]


def property_default(data,at):
    """F3F8F0: relative typed literal or the property's inline fallback."""
    if at<0 or at+32>len(data):raise ValueError('Property outside resource')
    relative=struct.unpack_from('<q',data,at)[0]
    result=dict(offset=at,relative_target=relative,consumer_rva='00F3F8F0')
    if relative:
        target=at+relative
        if target<0 or target+8>len(data):raise ValueError('Property literal outside resource')
        kind=struct.unpack_from('<b',data,target)[0]
        if kind==0:value=struct.unpack_from('<f',data,target+4)[0]
        elif kind==1:value=float(struct.unpack_from('<i',data,target+4)[0])
        elif kind==2:value=float(struct.unpack_from('<b',data,target+1)[0])
        else:raise ValueError('Unknown property literal type')
        result.update(literal_offset=target,literal_type=kind)
    else:value=struct.unpack_from('<f',data,at+12)[0]
    if not math.isfinite(value):raise ValueError('Nonfinite property default')
    return dict(value=f32(value),**result)


def owned_pair(data,at,tag,instance_schema,definition_schema):
    if at<0 or at+16>len(data):raise ValueError('Native subobject outside resource')
    owner,schema,config=struct.unpack_from('<IIQ',data,at)
    if owner!=int(tag,16) or schema!=instance_schema:
        raise ValueError('Native subobject owner/schema mismatch')
    if config+16>len(data):raise ValueError('Native subobject configuration outside resource')
    back_owner,back_schema,instance=struct.unpack_from('<IIQ',data,config)
    if (back_owner,back_schema,instance)!=(owner,definition_schema,at):
        raise ValueError('Native subobject reciprocal reference mismatch')
    return dict(offset=at,configuration_offset=config,instance_schema=f'{schema:08X}',
                definition_schema=f'{definition_schema:08X}')


def clamped_scalar(data,at,tag,*,label=None):
    """80802ECB/80802ECC counterpart of old 80803C73, consumed by DAAF20.

    First pair limits stored state; second pair limits notification values.
    They are distinct ranges and must not be substituted for each other.
    """
    if at<0 or at+0x48>len(data):raise ValueError('Clamped scalar outside resource')
    owner=owned_pair(data,at,tag,0x80802ecb,0x80802ecc)
    lower,upper,notify_lower,notify_upper=struct.unpack_from('<4f',data,at+16)
    if not all(math.isfinite(v) for v in (lower,upper,notify_lower,notify_upper)):
        raise ValueError('Nonfinite scalar bounds')
    if lower>upper or notify_lower>notify_upper:raise ValueError('Reversed scalar bounds')
    actual_label=struct.unpack_from('<I',data,at+0x40)[0]
    if label is not None and actual_label!=label:raise ValueError('Wrong clamped scalar label')
    return dict(owner=owner,lower=lower,upper=upper,notification_lower=notify_lower,
        notification_upper=notify_upper,label_hash=f'{actual_label:08X}',
        bounds_offset=at+16,consumer_rva='00DAAF20')


def bound_expression(data,at,tag):
    """Source expression with appended dependencies (578D60 -> 5790A0).

    Input zero is supplied by the caller; subsequent inputs come from the
    ordered binding array. A path hash is not itself a resolved MC input.
    """
    owner=owned_pair(data,at,tag,0x80808631,0x80808632)
    dependencies=[];names=['native_clock']
    for index,row in enumerate(typed(data,at+0x40,0x28,0x80809591)):
        link=owned_pair(data,row,tag,0x80809590,0x80809591)
        kind,path_hash=struct.unpack_from('<I4xI',data,row+0x18)
        name=f'native_dependency_{index}';names.append(name)
        dependencies.append(dict(input_index=index+1,input_name=name,owner=link,
            descriptor_kind=f'{kind:08X}',path_hash=f'{path_hash:08X}',
            # FNV-1 preimage from the shipped word list; runtime production of
            # this value must still be resolved, not replaced with an ADS bool.
            path_preimage='parent.fp_iron_sight' if kind==0x808095ce and path_hash==0x79fd498a else None,
            descriptor_hex=data[row+16:row+0x28].hex(),runtime_input_bound=False))
    curve=decode_scalar_curve(data,at+16,'latest',input_names=names)
    used=sorted({names[i['index']] for i in curve.get('instructions',[]) if i['opcode']==0x4a})
    return dict(owner=owner,inputs=names,required_inputs=used,dependencies=dependencies,
        runtime_inputs_bound=not used,consumer_rvas=['00578D60','005790A0'],**curve)


def decode(data,body,definition,tag):
    field=definition['fields']['barrel'];base=body+field['offset']
    if field['schema']!='8080BD8B' or field['flags']!=31:
        raise ValueError('Unsupported declared barrel layout')
    if field['offset']+0x1fc0>definition['instance_size'] or base+0x1fc0>len(data):
        raise ValueError('Barrel exceeds declared instance')
    barrel=owned_pair(data,base,tag,0x80802a9b,0x8080bd8b)
    defaults=[dict(index=i,**property_default(data,base+16+i*32)) for i in range(74)]
    fraction=clamped_scalar(data,base+0xbe8,tag,label=0x2292bdbc)
    fraction.update(label='recoil_fraction',old_state_offset=0xef0,
        old_definition_offset=0xaf0,latest_definition_offset=0xbe8,
        reflection_field_id='42DA9C98',state_reflection_rva='0392BA74',
        definition_reflection_rva='0392D3A8')
    group=owned_pair(data,base+0x11c0,tag,0x80802a8b,0x80802a8c)
    curves=[]
    for index in range(4):
        at=group['offset']+0x2c8+index*0x48
        owner=owned_pair(data,at-16,tag,0x8080862d,0x8080862e)
        curve=decode_scalar_curve(data,at,'latest',input_name='previous_recoil_fraction')
        curves.append(dict(index=index,owner=owner,**curve))
    spring=owned_pair(data,base+0x1850,tag,0x80802a83,0x80802a84)
    damping,hz=struct.unpack_from('<2f',data,spring['offset']+16)
    if not all(math.isfinite(v) for v in (damping,hz)) or hz<0:
        raise ValueError('Invalid spring parameters')
    spring.update(damping_ratio=damping,frequency_hz=hz,
                  damping_offset=spring['offset']+16,frequency_offset=spring['offset']+20,
                  caps_bound=True,shot_impulse_bound=False)
    spring['cap_expressions']={}
    for name,relative,old_relative,field_id in (
        ('planar',0x1870,0x1710,'70AC9CB7'),('roll',0x18c8,0x1768,'55F9E35A')):
        spring['cap_expressions'][name]=dict(**bound_expression(data,base+relative,tag),
            old_barrel_offset=old_relative,latest_barrel_offset=relative,
            reflection_field_id=field_id,units='degrees',spring_consumer_rva='00CCC610')
    spring['cap_runtime_inputs_bound']=all(c['runtime_inputs_bound'] for c in spring['cap_expressions'].values())
    # CB4F00 evaluates these five expressions in the old spring's enclosing
    # barrel. Each expression grew from 0x38 to 0x48 bytes in the latest layout;
    # a single old-to-new offset delta would bind the wrong curves.
    impulse_curves={}
    for name,relative,old_relative,input_name in (
        ('direction',0x1920,0x17c0,'input_angle_degrees'),
        ('magnitude',0x1968,0x17f8,'input_angle_degrees'),
        ('opposition',0x19b0,0x1830,'opposition_angle_degrees'),
        ('roll',0x19f8,0x1868,'input_angle_degrees'),
        ('phase',0x1a50,0x18a0,'impulse_phase')):
        # The magnitude program may read a third input (0x4A 02).
        # Preserve its identity without binding it to a guessed runtime value.
        names=[input_name,'native_impulse_extra_input_1']
        if name=='magnitude':names.append('native_impulse_extra_input_2')
        curve=decode_scalar_curve(data,base+relative,'latest',input_names=names)
        used=sorted({names[i['index']] for i in curve.get('instructions',[]) if i['opcode']==0x4a})
        impulse_curves[name]=dict(old_barrel_offset=old_relative,
            latest_barrel_offset=relative,input_name=input_name,inputs=names,
            required_inputs=used,old_scalar_consumer_compatible=not set(names[1:]).intersection(used),**curve)
    # Named expression owners surrounding the inline direction/opposition
    # programs establish the boundaries of this explicit typed layout.
    impulse_owners=[owned_pair(data,base+relative,tag,0x80808631,0x80808632)
                    for relative in (0x1870,0x18c8,0x1958,0x19e8)]
    timer=struct.unpack_from('<f',data,base+0x1a9c)[0]
    reset=data[base+0x1aa0]
    if not math.isfinite(timer) or reset not in (0,1):raise ValueError('Invalid spring impulse controls')
    spring.update(impulse_curves=impulse_curves,impulse_expression_owners=impulse_owners,
        reset_phase_at_one=bool(reset),timer_value=timer,
        controls_offsets=dict(timer=base+0x1a9c,reset_phase_at_one=base+0x1aa0),
        impulse_curve_binding='explicit_latest_layout_old_consumer_adapter',
        impulse_inputs_bound=False,phase_bounds_bound=True,
        phase_bounds=clamped_scalar(data,base+0x1aa8,tag),
        timer_bounds=clamped_scalar(data,base+0x1af0,tag),
        consumer_rva='00CB4F00')
    recenter=None
    named=definition['fields'].get('simulated_input_recoil_recenter_rate_expression')
    if named:
        if named['schema']!='80808632' or named['offset']+80>definition['instance_size']:
            raise ValueError('Unsupported named recenter expression')
        at=body+named['offset']
        recenter=dict(declared_member=named,**bound_expression(data,at,tag))
        function=definition['fields'].get('simulated_input_recoil_recenter_rate_function')
        if function:
            if function['schema']!='80809B9A' or function['offset']+8>definition['instance_size']:
                raise ValueError('Unsupported recenter function field')
            start=body+function['offset'];raw=data[start:start+8]
            # This member occupies eight bytes. A tag at +16 belongs to the
            # adjacent channel-provider member, not this optional function.
            recenter['function_field']=dict(declared_member=function,offset=start,
                width=8,raw_hex=raw.hex(),is_null=not any(raw),
                nonnull_function_resolved=False)
    return dict(barrel=barrel,declared_member=field,curve_group=group,property_defaults=defaults,
                fraction_bounds=fraction,
                fraction_provider_curves=curves,spring=spring,recenter_rate_expression=recenter)


def discover(source):
    source=Path(source);items=read(source/'catalog.json')['items']
    if len(items)!=1:raise ValueError('One weapon owner required')
    results=[]
    for tag in items[0]['resources']:
        data=checked_raw(source,tag,0x80809b06)
        if data is None:raise ValueError('Missing weapon component '+tag)
        body,schema=component_body(data)
        if not 0x80810000<=schema<0x82000000:continue
        type_tag=f'{schema:08X}';raw=checked_raw(source,type_tag,0x80800000)
        if raw is None:raise ValueError('Missing component declaration '+type_tag)
        definition=decode_class(raw)
        if 'barrel' not in definition['fields']:continue
        pair=component_type_pair(data,tag)
        instance_raw=checked_raw(source,pair['instance'],0x80800000)
        runtime=dict(status='missing',type_pair=pair)
        if instance_raw is not None:
            instance=decode_class(instance_raw);member=instance['fields'].get('barrel')
            if not member or member['schema']!='80802A9B' or member['flags']!=30:
                raise ValueError('Runtime barrel declaration mismatch')
            runtime.update(status='decoded',source_sha256=sha(instance_raw),class_name=instance['name'],
                instance_size=instance['instance_size'],barrel_member=member,
                methods=[f for f in instance['fields'].values() if f['flags']==22])
        results.append(dict(component=tag,source_sha256=sha(data),type_tag=type_tag,
            source_path=str((source/'raw'/f'{tag}.bin').resolve()),
            type_sha256=sha(raw),class_name=definition['name'],runtime_declaration=runtime,**decode(data,body,definition,tag)))
    if len(results)!=1:raise ValueError('Missing or ambiguous declared barrel')
    return dict(schema=1,inventory_hash=items[0]['inventory_hash'],**results[0],
        source_layout='8080BD8B',consumer_evidence=dict(profile='SK2999',
            fraction_provider='00CB6470',old_group_offset=0x1068,latest_group_offset=0x11c0,
            curve_relative_offset=0x2c8,curve_stride=0x48,
            spring='00CCC610',old_spring_offset=0x16f0,latest_spring_offset=0x1850,
            damping_relative_offset=16,frequency_relative_offset=20),
        latest_native_execution_verified=False,full_controller_ready=False,runtime_installed=False)


def fraction_provider(report,index,previous):
    """CB6470 applies an epsilon before the scalar VM; no extra accumulation."""
    if type(index) is not int or not 0<=index<4:raise ValueError('Unknown recoil provider slot')
    if not math.isfinite(previous):raise ValueError('Nonfinite previous recoil state')
    curve=report['fraction_provider_curves'][index]
    if curve['index']!=index:raise ValueError('Recoil provider order mismatch')
    values=vector_evaluate(curve['expression'],{'previous_recoil_fraction':f32(f32(previous)+PROVIDER_EPSILON)})
    return values[0] if all(math.isfinite(x) for x in values) else 0.


if __name__=='__main__':
    import argparse
    from source_motion import write
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--index',type=Path,required=True)
    p.add_argument('--output',type=Path,required=True);args=p.parse_args();rows=[]
    for row in read(args.index):
        if not row.get('root'):
            rows.append(dict(weapon=row['weapon'],status='legacy_no_source_root'));continue
        try:rows.append(dict(weapon=row['weapon'],status='decoded',**discover(Path(row['root'])/'source')))
        except (ValueError,FileNotFoundError) as e:rows.append(dict(weapon=row['weapon'],status='unresolved',reason=str(e)))
    write(args.output,rows)
    from collections import Counter
    print(Counter(r['status'] for r in rows))
