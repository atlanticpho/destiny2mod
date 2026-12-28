"""Latest owned swords -> current native candidate and magazine interfaces.

This audit deliberately does not install an early-cancel duration. The current
native candidate reader and serialized conditions are identified through their
owned runtime class and compiler source index. The scalar producer is source-
named magazine storage, not an attack elapsed-time clock. No cancel is enabled.
"""
import argparse
import hashlib
import json
import struct
from pathlib import Path

from inspect_clips import array
from source_motion import component_body
from source_named_fields import decode_interface_accessor, component_type_pair, decode_class
from divinity_current_native_index import CurrentNativeIndex, BASE, registrations
from current_native_schema_index import CurrentSchemaIndex

WEAPONS = (1270948323, 3366545721, 3487253372)
REGISTRY = (0x6D30BC, 0x6D82B9)


def digest(data):
    return hashlib.sha256(data).hexdigest()


def source_raw(folder, tag):
    path = Path(folder)/(tag+'.bin')
    data = path.read_bytes()
    metadata = json.loads(path.with_suffix('.json').read_text(encoding='utf-8-sig'))
    if digest(data).lower() != metadata['sha256'].lower():
        raise ValueError('Changed original source '+tag)
    return data


def endpoint(data, at, members):
    resource, schema, target, name, ordinal = struct.unpack_from('<IIQII', data, at)
    if resource == 0xFFFFFFFF:
        if (schema,target,ordinal) != (0xFFFFFFFF,0,65535):
            raise ValueError('Malformed unbound entity endpoint')
        return dict(resource='FFFFFFFF',schema='FFFFFFFF',target=0,
                    name_hash=f'{name:08X}',ordinal=ordinal,unbound=True)
    if ordinal >= len(members) or members[ordinal] != resource:
        raise ValueError('Binding endpoint does not belong to the declared entity component')
    return dict(resource=f'{resource:08X}', schema=f'{schema:08X}', target=target,
                name_hash=f'{name:08X}', ordinal=ordinal)


def native_pair(data, resource, at, definition, instance):
    if at < 0 or at+16 > len(data):
        raise ValueError('Native pair out of bounds')
    owner, runtime, configuration = struct.unpack_from('<IIQ', data, at)
    if (owner, runtime) != (int(resource, 16), instance):
        raise ValueError('Native runtime owner or class mismatch')
    if configuration+16 > len(data) or struct.unpack_from('<IIQ', data, configuration) != (owner, definition, at):
        raise ValueError('Native definition reciprocal reference mismatch')
    return configuration


def candidates(data, body, schemas=None):
    """Actual 2A1720 array/row/entry traversal, preserving candidate semantics."""
    result = []
    for field in (0x688, 0x698):
        for row in array(data, body+field, 0x80):
            entries = []
            for pointer in array(data, row+0x68, 8):
                at = pointer+struct.unpack_from('<q', data, pointer)[0]
                if at < 0 or at+0x30 > len(data):
                    raise ValueError('Attack candidate outside original component')
                conditions = []
                for condition_pointer in array(data, at+0x18, 8):
                    child = condition_pointer+struct.unpack_from('<q', data, condition_pointer)[0]
                    if child < 4 or child+12 > len(data):
                        raise ValueError('Attack condition outside original component')
                    schema = struct.unpack_from('<I', data, child-4)[0]
                    # The original compiler's package/index rows now formally
                    # join CA/CB to descriptors. Clock/provider units remain a
                    # separate unresolved boundary, not implied by this join.
                    identity = schemas.schema(schema) if schemas is not None and schema in (0x808038CA,0x808038CB) else None
                    size = identity['declared_value_size'] if identity else {0x808038CA:16,0x808038CB:12}.get(schema)
                    conditions.append(dict(offset=child, schema=f'{schema:08X}',
                        payload_hex=data[child:child+(size or 12)].hex(),
                        payload_words=list(struct.unpack_from('<'+str((size or 12)//4)+'I', data, child)),
                        native_descriptor_verified=identity is not None,
                        current_compiler_source_identity=identity,clock_units_verified=False))
                entries.append(dict(offset=at, selection_hash=f'{struct.unpack_from("<I",data,at)[0]:08X}',
                    action_hash=f'{struct.unpack_from("<I",data,at+4)[0]:08X}',
                    prerequisite_token=f'{struct.unpack_from("<I",data,at+0x10)[0]:08X}',
                    conditions=conditions))
            result.append(dict(array_field=field, row_offset=row, input_mask=data[row], entries=entries))
    return result


def owned(root, accessors, schemas=None):
    root = Path(root); folder = root/'source/raw'
    catalog = json.loads((root/'source/catalog.json').read_text(encoding='utf-8-sig'))
    if catalog['strategy'] != 'DESTINY2_LATEST':
        raise ValueError('Latest source required')
    item = catalog['items'][0]
    melee = []
    for tag in item['resources']:
        data = source_raw(folder, tag); body, schema = component_body(data)
        if schema == 0x808036B6:
            melee.append((tag, data, body))
    if len(melee) != 1:
        raise ValueError('Expected exactly one owned melee component')
    tag, data, body = melee[0]
    configuration = native_pair(data, tag, body, 0x808036B6, 0x808036F2)
    slot = configuration+0x720
    owner, schema, target = struct.unpack_from('<IIQ', data, slot)
    if (owner, schema) != (int(tag,16), 0x80809A9F):
        raise ValueError('Changed original activity selector field')
    if struct.unpack_from('<IIQ', data, target) != (owner,0x80809A9E,slot):
        raise ValueError('Activity selector reciprocal reference mismatch')
    pattern = source_raw(folder, item['pattern'])
    members = [struct.unpack_from('<I',pattern,p)[0] for p in array(pattern,8,12)]
    rows = array(pattern,24,56)
    if not rows or struct.unpack_from('<I',pattern,rows[0]-8)[0] != 0x80809A8F:
        raise ValueError('Unknown latest entity binding table')
    bindings = []
    for at in rows:
        first = endpoint(pattern,at,members); second = endpoint(pattern,at+24,members)
        if (first['resource'], first['schema'], first['target']) == (tag,'80809A9F',target):
            if any(struct.unpack_from('<II',pattern,at+48)):
                raise ValueError('Unsupported native timer binding tail')
            bindings.append(dict(offset=at, first=first, second=second))
    if len(bindings) != 1:
        raise ValueError('Missing or ambiguous owned timer provider')
    binding = bindings[0]; provider = binding['second']
    if provider['schema'] != '80802BBD':
        raise ValueError('Different timer interface family')
    timer = source_raw(folder,provider['resource']); prop = provider['target']
    relative, getter, flags, trailing = struct.unpack_from('<qIIQ',timer,prop)
    if flags or trailing:
        raise ValueError('Unknown timer property reference flags')
    timer_body = prop+relative
    timer_configuration = native_pair(timer,provider['resource'],timer_body,0x80801F74,0x80802EBA)
    getter_tag = f'{getter:08X}'; accessor = source_raw(accessors,getter_tag)
    interface = decode_interface_accessor(accessor)
    if (interface['definition_interface'],interface['instance_interface']) != ('80802BBD','80802C3F'):
        raise ValueError('Wrong original timer accessor signature')
    if any(row['owner_schema'] != '80802EBA' for row in interface['entries']):
        raise ValueError('Timer accessor references another native owner')
    magazine_bindings=[]
    for at in rows:
        first=endpoint(pattern,at,members);second=endpoint(pattern,at+24,members)
        if first['schema']!='80809A9F' or second!=provider:continue
        translator=source_raw(folder,first['resource'])
        try:pair=component_type_pair(translator,first['resource'])
        except ValueError:continue
        declaration_raw=source_raw(folder,pair['definition']);declaration=decode_class(declaration_raw)
        field=declaration['fields'].get('weapon_magazine_component_slot')
        if field and field['schema']=='80809A9F' and pair['body_offset']+field['offset']==first['target']:
            magazine_bindings.append(dict(pattern_offset=at,translator=first['resource'],
                definition=pair['definition'],class_name=declaration['name'],field=field,
                declaration_sha256=digest(declaration_raw),binding=dict(first=first,second=second)))
    if len(magazine_bindings)!=1:raise ValueError('Expected one owned named magazine binding')
    return dict(weapon=item['inventory_hash'], component=tag, component_sha256=digest(data),
        definition='808036B6',instance='808036F2',body=body,configuration=configuration,
        pattern=item['pattern'],pattern_sha256=digest(pattern),binding=binding,
        timer=dict(component=provider['resource'],sha256=digest(timer),body=timer_body,
            configuration=timer_configuration,definition='80801F74',instance='80802EBA',
            property_offset=prop,accessor=getter_tag,accessor_sha256=digest(accessor),interface=interface,
            role='source-named weapon_magazine_component_slot',not_attack_elapsed_clock=True,
            named_magazine_binding=magazine_bindings[0],legacy_json_key='timer retained for existing audit readers only'),
        candidate_rows=candidates(data,body,schemas),owned_timer_provider_verified=False,
        owned_magazine_provider_verified=True)


def current(index):
    registry = registrations(index,*REGISTRY)
    result = {}
    for key, schema, count in (('melee',0x808036F2,39),('timer',0x80802EBA,33)):
        identities = index.type_identity(schema)
        if len(identities) != 1:
            raise ValueError('Current compiler runtime identity ambiguous')
        identity = identities[0]
        methods = [r for r in registry if r['descriptor'] == identity['descriptor']]
        if len(methods) != 1 or len(methods[0]['methods']) != count:
            raise ValueError('Current native method registry differs')
        result[key] = dict(identity=identity,registry=methods[0])
    # These are exact decoded current callback/call boundaries, independently
    # identified after the runtime-class joins; no old executable RVA is used.
    expected = {12:0x2A16D0}
    for ordinal,rva in expected.items():
        if int(result['melee']['registry']['methods'][ordinal]['callback'],16) != BASE+rva:
            raise ValueError('Current input selector callback differs')
    timer_expected = {12:0x185FDC0,16:0x123FD0,19:0x123180,24:0x1231B0,25:0x123890}
    for ordinal,rva in timer_expected.items():
        if int(result['timer']['registry']['methods'][ordinal]['callback'],16) != BASE+rva:
            raise ValueError('Current owned timer callback differs')
    calls = {}
    for rva in (0x2A16D0,0x2A1720,0xB28160,0xFA4080,0x1231B0,0x123690,0x123890,0x123FD0,0x185FDC0):
        entry = index.entry(rva)
        if entry is None:
            raise ValueError('Missing current unwind boundary')
        parts = index.groups[index.owners[entry[0]]]
        calls[f'{rva:08X}'] = dict(parts=parts,sha256=digest(b''.join(index.image[a:b] for a,b,_ in parts)))
    wrappers = {}
    for name,rva,slot in (('current_scalar',0x9415C0,0x210),('child_scalar',0x232F50,0x3A8)):
        code = index.image[rva:rva+0x2E]
        instructions = [(i.mnemonic,i.op_str) for i in index.md.disasm(code,BASE+rva)]
        required = [('mov','rax, qword ptr [rcx]'),('mov','rdx, qword ptr [rax + 0x18]'),
                    ('mov','rcx, qword ptr [rcx + 8]'),('add',f'rax, {hex(slot)}'),
                    ('add','rax, rdx'),('mov','rax, qword ptr [rax]'),('jmp','rax')]
        if any(instruction not in instructions for instruction in required):
            raise ValueError('Current scalar interface wrapper differs')
        wrappers[name] = dict(rva=f'{rva:08X}',size=len(code),sha256=digest(code),
            instructions=instructions,relative_calltable_field='interface_view.metadata+0x18',
            callback_address=f'metadata + signed_relative_calltable + {hex(slot)}',
            data_argument='interface_view.data',resolved_callback=None)
    # Native ordinals are taken from the original getter resource. Generated
    # calltable byte offsets are not native ordinals or source row indices.
    timer_semantics = dict(
        resource_limit_getter=dict(ordinal=19,rva='00123180',property='state+0x68'),
        scalar_getter=dict(ordinal=24,rva='001231B0',value='protected_float(state+0x238)'),
        ratio_getter=dict(ordinal=25,rva='00123890',
            value='protected_float(state+0x238) / evaluate(state+0x68), or zero for nonpositive denominator'),
        scalar_setter=dict(ordinal=16,rva='00123FD0',
            value='clamp(value, zero, evaluate(state+0x68)); event-range side effects; protected write state+0x238'),
        advance=dict(ordinal=12,rva='0185FDC0',value='scalar_getter + argument; scalar_setter'),
        tick=dict(rva='00123690',value='sign-adjusted selected rate property * update_context+8; advance',
            input_clock_units_verified=False),
        protected_float_key='Current helper 14953D386; no old key or current live key supplied',
        generated_interface_slot_mapping_verified=False,
        provider_role='source-named magazine/resource storage; scalar operations do not establish attack elapsed time')
    return dict(image=str(index.path),image_sha256=index.sha256,types=result,functions=calls,
        candidate_reader_rva='002A1720',condition_reader_rva='00B28160',
        timer_interface_slots=dict(current_scalar='0x210',child_selector='0x108',child_scalar='0x3A8'),
        scalar_interface_wrappers=wrappers,owned_timer_method_semantics=timer_semantics,
        generated_calltable_boundary=dict(
            original_accessor='80CEBB71: source interface 80802BBD/80802C3F, 26 native ordinals',
            required_runtime_object='Resolved interface metadata, data pointer, metadata+0x18 relative calltable',
            frozen_image='Offline mapped native image, not an initialized live owned sword instance',
            concrete_generated_table_address=None,table_writer_verified_by_this_tool=False,
            independent_postload_writer_audit='tools/weapon_pipeline/audit_current_interface_postload_writer.py',
            no_claim='Original source getter postload has a separate verified writer; this audit does not bind the live actor/child view or its concrete callback'),
        timer_slot_to_registered_getter_verified=False,
        serialized_condition_to_native_descriptor_verified=True,
        native_cancel_deadline_verified=False)


def audit(workbench,accessors,index):
    schemas = CurrentSchemaIndex(index)
    rows = [owned(Path(workbench)/str(w)/'runs/latest_import_20261006',accessors,schemas) for w in WEAPONS]
    native = current(index)
    methods = native['types']['timer']['registry']['methods']
    for row in rows:
        for accessor in row['timer']['interface']['entries']:
            ordinal = accessor['selector']
            if ordinal >= len(methods):
                raise ValueError('Owned accessor ordinal exceeds current registered method table')
            accessor['current_registered_method'] = methods[ordinal]
    return dict(schema=1,source_strategy='DESTINY2_LATEST',weapons=rows,current_native=native,
        owned_source_to_current_candidate_consumer_verified=True,
        owned_source_to_timer_provider_verified=False,
        legacy_timer_claim_rejected='The owned provider is source-named magazine/resource storage, not a verified attack timer',
        owned_source_to_magazine_provider_verified=True,
        previous_attack_timer_interpretation_rejected=True,
        original_next_attack_acceptance_clock_verified=False,production_contract_enabled=False,
        independent_input_request_audit='tools/weapon_pipeline/audit_sword_input_acceptance_current.py',
        missing=['published request: actor+650 concrete callback, accepted attack activity begin/end and next-input gate',
                 'actor property index 4 child interface slots 0x108/0x3A8 and actual animation/activity child provider',
                 'original attack cancel/recovery phase event consumer; magazine threshold is not an elapsed-time deadline'],
        old_subtype_0x58_used=False)


if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--workbench',type=Path,default=Path('E:/A1/weapons/workbench'))
    p.add_argument('--accessors',type=Path,required=True)
    p.add_argument('--output',type=Path,required=True)
    args=p.parse_args(); report=audit(args.workbench,args.accessors,CurrentNativeIndex())
    args.output.parent.mkdir(parents=True,exist_ok=True)
    args.output.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print('PASS: 3 latest owned swords -> current candidate consumer and source-named magazine; early cancel remains incomplete')
