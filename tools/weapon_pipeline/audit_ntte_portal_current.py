"""Trace current NTTE extra-FX ownership without inventing its trigger or host.

Requires the schema-2 effect-owners action: all original entity components and
the precise selected PatternAudio fields must be retained. Compiler/native
identities are evidence of a type, not evidence of an initialized callback or
the ten-hit Time Slip event. This audit never installs a candidate effect.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import struct
from pathlib import Path

from current_native_schema_index import CurrentSchemaIndex
from decode_action_selectors import fnv
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from source_damage_labels import typed_rows
from source_gameplay_plugs import decode as decode_plug
from source_motion import component_body, read, sha, write
from source_named_fields import decode_interface_accessor
from source_interface_inputs import properties, attach_accessor
from source_object_channels import component as object_graph
from source_render_globals import package_identity
from source_fire_effects import sequence_nodes


def checked(folder, tag):
    path = _project_path(Path(folder))/(tag+'.bin')
    data = path.read_bytes()
    if sha(data) != read(path.with_suffix('.json'))['sha256'].lower():
        raise ValueError('Changed current original bytes: '+tag)
    return data


def endpoint(data, at, members, raw):
    resource, schema, target, namespace, ordinal = struct.unpack_from('<IIQII', data, at)
    if ordinal >= len(members) or members[ordinal] != resource:
        raise ValueError('Entity binding endpoint component ownership mismatch')
    tag = f'{resource:08X}'
    if target+24 > len(checked(raw, tag)):
        raise ValueError('Entity binding property outside original component')
    return dict(resource=tag, interface_schema=f'{schema:08X}', property_offset=target,
        namespace=f'{namespace:08X}', component_ordinal=ordinal)


def interfaces(entity, raw, members):
    result = []
    for at in typed_rows(entity, 80, 40, 0x80809AED):
        runtime, owner, marker = struct.unpack_from('<III', entity, at+12)
        prop = struct.unpack_from('<Q', entity, at+24)[0]
        getter = f'{struct.unpack_from("<I", entity, at+32)[0]:08X}'
        tag = f'{owner:08X}'
        if owner not in members or marker != 0x80809B1F:
            raise ValueError('Unknown entity interface reference layout')
        data = checked(raw, tag)
        relative, original_getter, flags, trailing = struct.unpack_from('<qIIQ', data, prop)
        # The property can carry the original interface variant (including
        # negative signed-16 IDs). Preserve it rather than silently treating
        # every accessor as the zero/default variant.
        variant = struct.unpack_from('<I', entity, at+8)[0] & 0xffff
        if original_getter != int(getter, 16) or flags or trailing != variant:
            raise ValueError('Entity/property accessor or flags differ')
        native_at = prop+relative
        if native_at < 0 or native_at+16 > len(data):
            raise ValueError('Entity interface native owner outside original component')
        actual_owner, actual_runtime, configuration = struct.unpack_from('<IIQ', data, native_at)
        if (actual_owner, actual_runtime) != (owner, runtime):
            raise ValueError('Entity interface native owner/schema mismatch')
        if configuration+16 > len(data):
            raise ValueError('Entity interface configuration outside component')
        back_owner, definition, backlink = struct.unpack_from('<IIQ', data, configuration)
        if back_owner != owner or backlink != native_at:
            raise ValueError('Entity interface reciprocal configuration mismatch')
        accessor_data = checked(raw, getter)
        accessor = decode_interface_accessor(accessor_data)
        if any(row['owner_schema'] != f'{runtime:08X}' for row in accessor['entries']):
            raise ValueError('Accessor selector references another native owner')
        result.append(dict(entity_offset=at, prefix_hex=entity[at:at+12].hex(),
            owner=tag, runtime_schema=f'{runtime:08X}', definition_schema=f'{definition:08X}',
            native_offset=native_at, configuration_offset=configuration, property_offset=prop,
            variant=variant,accessor=getter, accessor_sha256=sha(accessor_data), interface=accessor))
    return result


def native_consumers(native, schemas, registries, root, source_relation):
    """Decode the actual current owner callbacks, not just their inventory.

    The frozen image guards this version-specific consumer contract. Import
    namespaces, component handles and animation sockets are distinct things.
    A proved host-handle setter still does not prove the effect's ten-hit gate.
    """
    def code(rva, expected=None):
        entry = native.entry(rva)
        parts = native.groups[native.owners[entry[0]]] if entry else [(rva, rva+256, None)]
        instructions = []
        for start, end, _ in parts:
            for ins in native.md.disasm(native.image[start:end], BASE+start):
                instructions.append(dict(rva=f'{ins.address-BASE:08X}',
                    assembly=ins.mnemonic+' '+ins.op_str, bytes=ins.bytes.hex()))
                if entry is None and ins.mnemonic == 'ret':
                    break
        if expected:
            by_rva = {i['rva']:i['assembly'] for i in instructions}
            for address, text in expected.items():
                if by_rva.get(f'{address:08X}') != text:
                    raise ValueError(f'Current native consumer changed at {address:08X}')
        return dict(rva=f'{rva:08X}',parts=[dict(start=f'{a:08X}',end=f'{b:08X}')
                    for a,b,_ in parts],instructions=instructions)

    cf6 = schemas.schema('80802CF6')
    descriptors = {r['descriptor'] for r in cf6['native_identities']}
    owner_methods = [r for r in registries if r['descriptor'] in descriptors]
    if len(owner_methods) != 1 or int(owner_methods[0]['methods'][2]['callback'],16) != BASE+0x94FEA0:
        raise ValueError('Current PatternAudio runtime callback no longer matches this trace')
    consumers = [code(0x94FEA0,{0x94FEA0:'jmp 0x14094f100'}),
        code(0x94F100,{0x94F11C:'call 0x1409507d0'}),
        code(0x9507D0,{0x950830:'call 0x140951120',0x95083E:'lea rdx, [rax + 0x48]',
            0x950930:'call 0x14094f7a0'}),
        code(0x94F7A0,{0x94F7EE:'call 0x14063f1d0',
            0x94F840:'mov ebx, dword ptr [rcx + rax + 0x24]',
            0x94F857:'mov eax, dword ptr [rsi + 0x60]',
            0x94F881:'call 0x1409504e0',0x94F886:'lea rcx, [r14 + 0xc8]',
            0x94F8A1:'call 0x140950cf0'}),
        code(0x9504E0,{0x950557:'call 0x140635870',0x9505ED:'test sil, sil',
            0x9505F7:'call 0x1410e9e50'}),
        code(0x950CF0,{0x950D53:'add rcx, 0x2d8',0x950D5F:'jmp 0x1410e7ca0'}),
        code(0x10E7CA0,{0x10E7CA0:'mov dword ptr [rcx + 0x34], edx',0x10E7CA3:'ret '}),
        code(0x950320),code(0x94EE90,{0x94EF0E:'call 0x14063c100'})]
    component_methods = []
    for schema, selectors in [('80808158',(4,5,6,7,8,9))]:
        identity = schemas.schema(schema)
        descriptors = {r['descriptor'] for r in identity['native_identities']}
        rows = [r for r in registries if r['descriptor'] in descriptors]
        if len(rows)!=1:
            raise ValueError('Current extra FX native methods not uniquely registered')
        component_methods.append(dict(schema=schema,registration=rows[0]))
        consumers.extend(code(int(rows[0]['methods'][i]['callback'],16)-BASE) for i in selectors)

    # Follow one real leaf all the way through its declared native accessor.
    # Its formula is preserved, but no MC semantic is inferred from its name.
    gameplay = _project_path(root/'gameplay/1594120904/raw')
    provider = properties(checked(gameplay,'80CF3322'),checked(gameplay,'80CEA147'),
        '80CF3322',{'6379397C'})
    if len(provider)!=1:
        raise ValueError('Current selected barrel input provider changed')
    provider = attach_accessor(provider[0],checked(gameplay,provider[0]['accessor']))
    if provider['owner']['instance_schema'] != '80802A9B' or provider['selector'] != 10:
        raise ValueError('Current barrel interface selector changed')
    desc = {r['descriptor'] for r in schemas.schema('80802A9B')['native_identities']}
    rows = [r for r in registries if r['descriptor'] in desc]
    if len(rows)!=1 or int(rows[0]['methods'][10]['callback'],16)!=BASE+0x6EEE60:
        raise ValueError('Current barrel input method changed')
    consumers.extend([code(0x6EEE60,{0x6EEE81:'call 0x1406eff30'}),code(0x6EFF30)])
    provider.update(registration=rows[0],callback='006EEE60',formula_callback='006EFF30',
        formula_read=True,mc_input_semantics_verified=False)
    return dict(owner_runtime=cf6,owner_registration=owner_methods[0],
        source_relation=source_relation['ownership_routes'],consumer_code=consumers,
        source_slot='AudioEntityParent.Unk60',runtime_child_handle_offset=0xC8,
        child_creation=dict(callback='009504E0',factory='00635870',
            source_parent_owner_actor_offset=0x2C,initial_flag_argument=False,
            sibling_initial_flag_argument=True,
            initial_flag_semantics='Native 10E9E50 flag; full pause/play meaning not assumed'),
        host_assignment=dict(setter='010E7CA0',wrapper='00950CF0',
            child_native_subobject_offset=0x2D8,subobject_host_handle_offset=0x34,
            child_native_host_handle_offset=0x30C,
            host_source='Owner actor kind-8 component handle at +0x24',
            native_host_handle_assignment_verified=True,original_spatial_transform_decoded=False),
        native_lifetime_interface=dict(components=component_methods,
            selector_5='Reads original integer +0x30, populated by descendant counting',
            selector_6='Reads original integer +0x34, populated by descendant counting',
            selector_7='Allocates an unused bit in the +0x48 lifetime lease mask',
            selector_8='Releases a bit in that mask',
            not_evidence_of_ten_hit_stacks=True),
        selected_engine_leaf_provider=provider,
        boundary='This is the actual selected weapon FX creation/host path. Neither the create path nor its lease interface proves the Time Slip ten-hit event or a spatial portal socket.')


def run(root, out):
    root, out = _project_path(Path(root)), _project_path(Path(out))
    source = _project_path(root/'source'); raw = source/'raw'
    catalog = read(source/'catalog.json')
    receipt = read(source/'source_version.json')
    current = package_identity(catalog['game'])
    if receipt != current:
        raise ValueError('Current package/Steam identity changed; re-extract before this audit')
    if len(catalog['items']) != 1 or catalog['items'][0]['inventory_hash'] != 1594120904:
        raise ValueError('This audit requires the selected current No Time To Explain inventory')
    ownership = read(source/'effect_owners.json')
    if ownership.get('schema') != 2:
        raise ValueError('Refresh effect-owners with current route-preserving exporter')
    if ownership['inventory_hash'] != 1594120904 or ownership['pattern'] != catalog['items'][0]['pattern']:
        raise ValueError('Effect owner selection differs from current catalog')
    candidates = [o for o in ownership['owners'] if any(
        r.get('field') == 'AudioEntityParent' and r.get('entity_field') == 'Unk60'
        for r in o['ownership_routes'])]
    if len(candidates) != 1:
        raise ValueError('Owned extra-FX relation changed or became ambiguous')
    candidate = candidates[0]; entity_tag = candidate['entity']
    entity = checked(raw, entity_tag)
    members = [struct.unpack_from('<I', entity, p)[0]
        for p in typed_rows(entity, 8, 12, 0x80809ACD)]
    declared = [int(r['component'], 16) for r in ownership['entity_components'] if r['entity'] == entity_tag]
    if members != declared:
        raise ValueError('Effect owner extraction dropped or reordered original components')
    bindings = [dict(offset=at, first=endpoint(entity, at, members, raw),
        second=endpoint(entity, at+24, members, raw),
        trailing_words=list(struct.unpack_from('<II', entity, at+48)))
        for at in typed_rows(entity, 24, 56, 0x80809A8F)]
    views = interfaces(entity, raw, members)
    graphs = []; native_components = []
    for member in members:
        tag = f'{member:08X}'; data = checked(raw, tag); body, schema = component_body(data)
        if schema == 0x80809597:
            graph = object_graph(data, tag)
            graphs.append(dict(component=tag, sha256=sha(data),
                channels=graph['channels'], namespace_tables=graph['namespace_tables']))
        elif schema != 0x80808179:
            owner, runtime, configuration = struct.unpack_from('<IIQ', data, body)
            if owner != member or struct.unpack_from('<IIQ', data, configuration) != (member, schema, body):
                raise ValueError('Original extra-FX native reciprocal type pair differs')
            native_components.append(dict(component=tag,sha256=sha(data),body_offset=body,
                configuration_offset=configuration,definition_schema=f'{schema:08X}',runtime_schema=f'{runtime:08X}'))
    plug_folder = _project_path(root/'selected-perks'); plug_manifest = read(plug_folder/'manifest.json')
    def plug_bytes(row):
        data = (plug_folder/'raw'/(row['tag']+'.bin')).read_bytes()
        if sha(data) != row['sha256'].lower():
            raise ValueError('Current selected plug source SHA mismatch')
        return data
    table = plug_bytes(plug_manifest['sandbox_perk_map'])
    plugs = [dict(inventory_hash=p['inventory_hash'],tag=p['tag'],sha256=p['sha256'].lower(),
        perks=decode_plug(plug_bytes(p),p['stats_perks_offset'],table)) for p in plug_manifest['plugs']]
    native = CurrentNativeIndex(); schemas = CurrentSchemaIndex(native)
    registries = []
    for start,end in ((0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),
                      (0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66)):
        registries.extend(registrations(native,start,end))
    consumers = native_consumers(native,schemas,registries,root,candidate)
    sequence = sequence_nodes(checked(raw,candidate['component']))
    for node in sequence:
        if node['schema']=='808091D9':
            lo,hi,index,key=struct.unpack_from('<ffII',checked(raw,candidate['component']),node['offset']+64)
            node['scalar_gate']=dict(minimum=lo,maximum=hi,input_index=index,key=f'{key:08X}')
    identities = []
    for schema in sorted({n[k] for n in native_components+views for k in ('definition_schema','runtime_schema')}):
        identity = schemas.schema(schema)
        descriptors = []
        for row in identity['native_identities']:
            at = int(row['descriptor'],16)-BASE
            descriptors.append(dict(**row,first_32_bytes_hex=native.image[at:at+32].hex(),
                descriptor_prefix_nonzero=any(native.image[at:at+32]),
                method_registrations=[r for r in registries if r['descriptor']==row['descriptor']]))
        identities.append(dict(**identity,descriptor_evidence=descriptors))
    result = dict(schema=1,current_source=current,inventory_hash=1594120904,
        source_relation=candidate,entity_sha256=sha(entity),members=[f'{m:08X}' for m in members],
        bindings=bindings,interfaces=views,native_components=native_components,object_graphs=graphs,
        namespace_identity=dict(default=fnv(''),named_parent=fnv('parent'),
            import_table_label_parent_is_not_actor_attachment=True),
        selected_perks=plugs,current_native=dict(image_sha256=native.sha256,
            snapshot='Partial offline bootstrap; not initialized game',schema_identities=identities,
            examined_straight_line_method_groups=len(registries)),
        current_native_consumers=consumers,original_sequence_nodes=sequence,
        native_selected_child_create_verified=True,native_host_handle_assignment_verified=True,
        native_ten_stack_dispatch_verified=False,native_host_attachment_verified=False,
        candidate_effect_is_time_slip_verified=False,production_effect_installed=False,
        remaining='Current selected child creation, host handle assignment, lifecycle methods and one original barrel input formula are traced. Time Slip ten-hit relation, spatial transform and BBE0B10F/224F5F8B host producer semantics remain unproved. Do not install this weapon FX as a portal by appearance, labels or lease counts.')
    write(out,result)
    print('NTTE_CURRENT_SOURCE',current['steam']['build_id'],'bindings',len(bindings),
          'interfaces',len(views),'native_types',len(identities),'portal_installed',False)
    return result


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root',type=Path)
    parser.add_argument('--out',type=Path,required=True)
    args = parser.parse_args();run(args.root,args.out)
