"""Read latest BScript class declarations through their serialized pointers.

Field names and offsets come from each component's own type resource. This
does not infer a member by scanning for a familiar tag or copy another gun.
"""
import struct


def component_type_pair(data,tag):
    """Declared definition plus the reciprocal runtime class reference.

    The schema before the component body is the definition type. The owned
    reference at its start supplies the instance type; they are not synonyms.
    Only package-defined classes use this helper, not arbitrary native bodies.
    """
    from source_motion import component_body
    body,definition=component_body(data)
    if not 0x80810000<=definition<0x82000000:raise ValueError('Not a package class definition')
    if body+16>len(data):raise ValueError('Truncated component type reference')
    owner,instance,back=struct.unpack_from('<IIQ',data,body)
    if owner!=int(tag,16) or not 0x80810000<=instance<0x82000000:
        raise ValueError('Component runtime type owner/schema mismatch')
    if back+16>len(data):raise ValueError('Component runtime type backlink outside resource')
    if struct.unpack_from('<IIQ',data,back)!=(owner,definition,body):
        raise ValueError('Component type reciprocal reference mismatch')
    return dict(definition=f'{definition:08X}',instance=f'{instance:08X}',
        body_offset=body,configuration_offset=back)


def pointer(data, at, size=1):
    if at < 0 or at+8 > len(data):raise ValueError('BScript pointer outside resource')
    dest=at+struct.unpack_from('<q',data,at)[0]
    if dest < 0 or dest+size > len(data):raise ValueError('BScript target outside resource')
    return dest


def string(data, at):
    dest=pointer(data,at);end=data.find(b'\0',dest)
    if end < 0:raise ValueError('Unterminated BScript name')
    return data[dest:end].decode('utf-8')


def decode_class(data):
    if len(data)<0x30 or struct.unpack_from('<Q',data)[0]!=len(data):
        raise ValueError('Invalid BScript type resource size')
    declaration=pointer(data,0x28,0x30)
    if struct.unpack_from('<I',data,declaration-4)[0]!=0x808000ef:
        raise ValueError('Unsupported BScript class declaration')
    members=pointer(data,declaration+0x28,24)
    if struct.unpack_from('<I',data,members-4)[0]!=0x8080010f:
        raise ValueError('Unsupported BScript member table')
    count,instance_size=struct.unpack_from('<QI',data,members)
    start=members+24
    if count>4096 or start+count*24>len(data):raise ValueError('BScript members outside resource')
    fields={}
    for index in range(count):
        at=start+index*24;name=string(data,at)
        schema,offset,flags,reserved=struct.unpack_from('<4I',data,at+8)
        if name in fields:raise ValueError('Duplicate BScript member name')
        fields[name]=dict(name=name,schema=f'{schema:08X}',offset=offset,
                          flags=flags,reserved=reserved,descriptor_offset=at)
    return dict(name=string(data,declaration),instance_size=instance_size,
                declaration_offset=declaration,member_table_offset=members,fields=fields)


def decode_interface_accessor(data, profile='latest'):
    """Latest 80809B23 descriptor rows. Selector meaning is not an opcode guess."""
    from source_damage_labels import typed_rows
    if len(data)<32 or struct.unpack_from('<Q',data)[0]!=len(data):
        raise ValueError('Invalid interface accessor size')
    entries=[]
    profiles={'latest':0x80809B25,'sk2999':0x80809C56}
    if profile not in profiles:raise ValueError('Unsupported interface accessor profile')
    row_schema=profiles[profile]
    row_data=data
    if profile=='sk2999' and struct.unpack_from('<Q',data,16)[0]:
        head=pointer(data,24,16)
        if head<4 or struct.unpack_from('<I',data,head-4)[0]!=0x80809FBD:
            raise ValueError('Unsupported old interface array layout')
        row_data=bytearray(data)
        struct.pack_into('<I',row_data,head-4,0x80809FB8)
    for at in typed_rows(row_data,16,24,row_schema):
        owner,selector,reserved0,reserved1=struct.unpack_from('<IIQQ',data,at)
        if reserved0 or reserved1:raise ValueError('Unsupported interface accessor row')
        entries.append(dict(offset=at,owner_schema=f'{owner:08X}',selector=selector))
    definition,instance=struct.unpack_from('<II',data,8)
    # Other interface signatures use the same row container (e.g. damage
    # propagation). Preserve their declared signature for existing callers;
    # callers resolving float properties must additionally require the pair.
    return dict(definition_interface=f'{definition:08X}',instance_interface=f'{instance:08X}',
                entries=entries,selector_semantics_verified=False)


def hud_fields(definition):
    """Select declared tag members; methods and unrelated classes are ignored."""
    result=[]
    for name in ('hud_state','hud_state_ironsights'):
        field=definition['fields'].get(name)
        if field is None:continue
        if field['schema']!='80809FC3' or field['flags']!=0x10009:
            raise ValueError('Unsupported declared HUD state member '+name)
        if field['offset']+24>definition['instance_size']:
            raise ValueError('HUD state field exceeds declared instance')
        result.append(field)
    return result


def weapon_curves(data,body,definition):
    """Named owners plus explicit latest structure layouts, never byte scanning."""
    from hud_transition import decode_scalar_curve
    result=[]
    for name,schema,relative_offsets in (
        ('crosshair_opacity_expression','80808632',[0x10]),
        ('aim_down_sights_parameters','808038F3',[8+56*i for i in range(9)])):
        field=definition['fields'].get(name)
        if field is None:continue
        owner=dict(field=name,declared_member=field,curves=[],runtime_channel_semantics_verified=False)
        if field['schema']!=schema:
            owner.update(status='unsupported',reason='Unknown named curve owner schema')
        else:
            owner['status']='decoded'
            for index,relative in enumerate(relative_offsets):
                at=body+field['offset']+relative
                try:
                    if at+48>body+definition['instance_size']:raise ValueError('Curve exceeds declared instance')
                    decoded=decode_scalar_curve(data,at,'latest',input_name='source_scalar_input')
                    owner['curves'].append(dict(index=index,relative_offset=relative,status='decoded',**decoded))
                except ValueError as error:
                    owner['status']='partially_decoded'
                    owner['curves'].append(dict(index=index,relative_offset=relative,offset=at,
                                                status='unsupported',reason=str(error)))
        result.append(owner)
    return result
