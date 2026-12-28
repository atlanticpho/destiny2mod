"""Owned latest animation parameter programs, distinct from object channels.

8080280D has two indexed tables: state (namespace 1) and action (namespace 0).
Indices in these tables are NOT indices in the animation component's exposed
properties, nor in its companion object-channel graph. Unbound engine inputs,
action inputs, fallbacks and interpolation descriptors remain explicit.
"""
import math
import struct
from source_motion import component_body, sha
from source_layer_selection import typed_array
from hud_graphics import decode as decode_expression


def expression_interpolation(data, at):
    """The expression owns its interpolator at +72; row +16 is a fallback.

    Preserve the latest typed descriptor without assuming the SK2999 ABI.
    The old consumer 1052EC0 follows expression +72, and 104E720 dispatches
    that descriptor through 599020. The source's concrete fields follow its
    latest layout and are not directly passed into that old ABI.
    """
    if at+80>len(data):raise ValueError('Truncated animation expression settings')
    relative=struct.unpack_from('<q',data,at+72)[0]
    if not relative:return None
    target=at+72+relative
    if target<4 or target+4>len(data):raise ValueError('Animation interpolation outside resource')
    schema=struct.unpack_from('<I',data,target-4)[0]
    profiles={0x808095BA:1,0x808095B9:2,0x808095B8:3,
              0x808095B7:4,0x808095B6:5,0x808095B5:6,0x808095B4:7}
    mode=data[target]
    result=dict(offset=target,schema=f'{schema:08X}',mode=mode,execution_recovered=False)
    if schema not in profiles:
        return dict(result,status='unsupported',reason='Unknown typed interpolation descriptor')
    if mode!=profiles[schema]:raise ValueError('Interpolation type/mode mismatch')
    from source_parameter_interpolation import decode_interpolator
    execution=decode_interpolator(data,target,f'{schema:08X}')
    if execution is not None:
        return dict(result,**execution,status='interpolation_decoded',execution_recovered=True)
    return dict(result,status='typed_descriptor_located',prefix_hex=data[target:target+4].hex(),
                native_layout_adapter_verified=False)


def owned_program(component, tag):
    body, schema = component_body(component)
    if schema != 0x8080263C or body + 0x1a0 > len(component):
        raise ValueError('Unsupported animation component')
    target = struct.unpack_from('<I', component, body + 0x140)[0]
    if target in (0, 0xffffffff):
        raise ValueError('Animation component has no parameter program')
    properties = []
    for index, at in enumerate(typed_array(component, body+0xc8, 40, 0x80809591)):
        owner, instance, config = struct.unpack_from('<IIQ', component, at)
        if owner != int(tag, 16) or instance != 0x80809590 or config+16 > len(component):
            raise ValueError('Invalid exposed animation property owner')
        if struct.unpack_from('<IIQ', component, config) != (owner, 0x80809591, at):
            raise ValueError('Animation property backlink mismatch')
        if struct.unpack_from('<II', component, at+24) != (0x808095CE, 0):
            raise ValueError('Unsupported exposed animation property selector')
        properties.append(dict(index=index, offset=at,
                               hash=f'{struct.unpack_from("<I", component, at+32)[0]:08X}'))
    state_count, state_vectors = struct.unpack_from('<II', component, body+0x174)
    action_count, action_vectors = struct.unpack_from('<II', component, body+0x194)
    if state_count != state_vectors or action_count != action_vectors:
        raise ValueError('Animation scalar/vector storage dimensions disagree')
    return dict(component=tag, component_sha256=sha(component), offset=body+0x140,
                target=f'{target:08X}', expected_schema='8080280D', properties=properties,
                parameter_counts={'1':state_count,'0':action_count})


def decode(data, tag, owner):
    if len(data) < 56 or struct.unpack_from('<Q', data)[0] != len(data):
        raise ValueError('Invalid animation parameter resource size')
    if owner['target'] != tag or owner['expected_schema'] != '8080280D':
        raise ValueError('Animation parameter owner mismatch')
    parameters = {}
    for namespace, field in ((1, 8), (0, 24)):
        rows = typed_array(data, field, 24, 0x80802811)
        if 'parameter_counts' in owner and len(rows) != owner['parameter_counts'][str(namespace)]:
            raise ValueError('Parameter count differs from animation component storage')
        for index, at in enumerate(rows):
            name, kind, lanes, reserved = struct.unpack_from('<IBBH', data, at)
            if reserved: raise ValueError('Unsupported animation parameter flags')
            relative, fallback = struct.unpack_from('<qq', data, at+8)
            key = f'{namespace}:{index}'
            row = dict(key=key, namespace=namespace, index=index, offset=at,
                       hash=f'{name:08X}', kind=kind, value_type_raw=lanes,
                       dependencies=[], runtime_binding_available=False)
            if fallback:
                p = at+16+fallback
                if p < 4 or p+4 > len(data):
                    raise ValueError('Animation parameter fallback outside resource')
                fallback_schema=struct.unpack_from('<I',data,p-4)[0]
                row['fallback'] = dict(offset=p,schema=f'{fallback_schema:08X}',execution_recovered=False)
                if fallback_schema in (0x8080282A,0x8080282B):
                    if p+16>len(data):raise ValueError('Truncated animation fallback vector')
                    row['fallback']['value_raw']=list(struct.unpack_from('<4f',data,p))
                    row['fallback']['initial_value_raw']=row['fallback']['value_raw']
                    row['fallback']['initialization_common_to_vector_fallbacks']=True
                    row['fallback']['initialization_evidence']='SK2999 1052D85..1052D9A shared float4 load; concrete previous/constant type mapping unresolved'
            if relative:
                p = at+8+relative
                if p < 4 or p+4 > len(data):
                    raise ValueError('Animation parameter payload outside resource')
                schema = struct.unpack_from('<I', data, p-4)[0]
                row.update(payload_offset=p, payload_schema=f'{schema:08X}')
                if kind == 23 and schema == 0x80802814:
                    if p+80>len(data):raise ValueError('Truncated animation expression settings')
                    auxiliary_index,reserved=struct.unpack_from('<iI',data,p+64)
                    if auxiliary_index< -1 or reserved:
                        raise ValueError('Unsupported animation interpolation state index')
                    row['auxiliary_velocity_index']=None if auxiliary_index==-1 else auxiliary_index
                    interpolation=expression_interpolation(data,p)
                    if interpolation is not None:
                        interpolation['auxiliary_velocity_index']=row['auxiliary_velocity_index']
                        if interpolation['mode'] in (3,4,5) and auxiliary_index==-1:
                            raise ValueError('Stateful interpolation has no auxiliary velocity index')
                        row['interpolation']=interpolation
                    refs = []
                    for q in typed_array(data, p, 4, 0x80802911):
                        target, space = struct.unpack_from('<HH', data, q)
                        refs.append(f'{space}:{target}')
                    code = bytes(data[q] for q in typed_array(data, p+16, 1, 0x80800009))
                    constants = [list(struct.unpack_from('<4f',data,q))
                                 for q in typed_array(data, p+32, 16, 0x80800090)]
                    if any(not math.isfinite(v) for c in constants for v in c):
                        raise ValueError('Nonfinite animation parameter constant')
                    row.update(status='expression', dependencies=refs, bytecode=code.hex(), constants=constants)
                    # These programs use the same one-byte float4 operands as
                    # object/CUI expressions, not the material extern ABI.
                    try:
                        row.update(decode_expression(code, constants, refs), expression_status='decoded')
                    except ValueError as error:
                        row.update(expression_status='unsupported', reason=str(error))
                elif kind == 21 and schema == 0x80802816:
                    if p+8 > len(data): raise ValueError('Truncated exposed animation input')
                    prop_hash, prop_index = struct.unpack_from('<II', data, p)
                    props = owner['properties']
                    if prop_index >= len(props) or props[prop_index]['hash'] != f'{prop_hash:08X}':
                        raise ValueError('Exposed animation input disagrees with owned property')
                    row.update(status='property_input', property_index=prop_index, property_hash=f'{prop_hash:08X}')
                elif kind == 20 and schema == 0x80802817:
                    row.update(status='action_input', input_hash=f'{struct.unpack_from("<I",data,p)[0]:08X}')
                else:
                    row.update(status='unsupported', reason='Unknown animation parameter payload')
            else:
                if kind in (20, 21, 23): raise ValueError('Missing animation parameter payload')
                row.update(status='engine_input', engine_kind_raw=kind)
            parameters[key] = row
    for row in parameters.values():
        if any(key not in parameters for key in row['dependencies']):
            raise ValueError('Animation parameter dependency outside owned tables')
    return dict(schema=1, tag=tag, sha256=sha(data), owner=owner, parameters=parameters,
                parameter_scheduler_recovered=False, animation_composition_recovered=False,
                runtime_installed=False)


def dependency_slice(program, key):
    """Preserve feedback and source leaves instead of inventing input defaults."""
    parameters = program['parameters']; visited = set(); cycles = []; leaves = []
    def visit(current, active):
        if current not in parameters: raise ValueError('Unknown animation parameter '+current)
        if current in active:
            cycles.append(list(active[active.index(current):]) + [current]); return
        if current in visited: return
        visited.add(current); row = parameters[current]
        if row['status'] != 'expression': leaves.append(current)
        for target in row['dependencies']: visit(target, (*active, current))
    visit(key, ())
    return dict(root=key, parameters=sorted(visited), leaves=sorted(leaves), cycles=cycles,
                interpolated=[k for k in sorted(visited) if 'interpolation' in parameters[k]],
                unsupported=[k for k in sorted(visited) if parameters[k]['status']=='unsupported'
                             or parameters[k].get('expression_status')=='unsupported'])


def layer_parameter_links(data, layers, program):
    """Resolve serialized parameter references without guessing driver modes.

    Each latest 80-byte clip node carries references at +40 and +54. A 0xffff
    index is absent. Their consumer roles, time conversion and composition
    order still require the native driver; matching a name does not supply it.
    """
    links = []
    for layer in layers:
        for group in layer['groups']:
            for node in group['nodes']:
                at = node['offset']
                if at < 0 or at+80 > len(data): raise ValueError('Layer node outside resource')
                fields = []
                for relative in (40, 54):
                    index, namespace = struct.unpack_from('<HH', data, at+relative)
                    if index == 0xffff: continue
                    key = f'{namespace}:{index}'
                    dep = dependency_slice(program, key)
                    row = program['parameters'][key]
                    fields.append(dict(offset=at+relative, relative_offset=relative, key=key,
                                       hash=row['hash'], dependency_slice=dep))
                links.append(dict(layer_hash=layer['name_hash'], node_offset=at, clip=node['clip'],
                                  driver_hex=data[at+32:at+72].hex(), references=fields))
    return dict(nodes=links, parameter_references_resolved=True,
                consumer_semantics_verified=False, native_driver_executed=False)


def refresh_cached_program(root):
    """Re-decode owned raw data without extracting resources or selecting clips.

    Preserve report fields from other export stages. Only parameter decoding,
    its dependency links and copies of those links in action routes change.
    """
    from pathlib import Path
    from source_motion import read,write,validate_destination
    from source_layer_routes import resolve
    root=Path(root);out=root/'converted';folder=root/'source/player_layers'
    old=read(out/'source_animation_parameters.json')
    component=old['owner']['component']
    owner=owned_program((root/'source/player_motion/raw'/f'{component}.bin').read_bytes(),component)
    raw=validate_destination(folder,dict(tag=owner['target'],expected_schema=owner['expected_schema']))
    program={**old,**decode(raw,owner['target'],owner)}
    discovery=read(out/'source_player_layer_discovery.json');reference=discovery['reference']
    layer_data=validate_destination(folder,dict(tag=reference['target'],expected_schema=reference['expected_schema']))
    if sha(layer_data)!=discovery['source_sha256']:raise ValueError('Cached layer discovery differs from source')
    program['layer_links']=layer_parameter_links(layer_data,discovery['layers'],program)
    slug='weapon_'+str(read(root/'api_inventory.json')['hash'])
    selectors=read(out/'native'/f'{slug}_player_selectors.json')
    routes={**read(out/'source_action_layer_routes.json'),**resolve(layer_data,discovery['layers'],selectors,program)}
    # Validate all related output before changing any cache file.
    write(out/'source_animation_parameters.json',program)
    write(out/'source_action_layer_routes.json',routes)
    modes={};unsupported=[];state=[]
    for key,row in program['parameters'].items():
        interpolation=row.get('interpolation')
        if interpolation:
            mode=str(interpolation['mode']);modes[mode]=modes.get(mode,0)+1
            if not interpolation['execution_recovered']:unsupported.append(key)
        if row.get('auxiliary_velocity_index') is not None:state.append(row['auxiliary_velocity_index'])
    return dict(root=str(root),tag=program['tag'],parameters=len(program['parameters']),
                interpolation_modes=modes,unrecovered_interpolation=unsupported,
                auxiliary_velocity_indices=sorted(state),
                unsupported_expressions=[key for key,row in program['parameters'].items()
                                         if row.get('expression_status')=='unsupported'],
                layer_nodes=len(program['layer_links']['nodes']),action_routes=len(routes['actions']))
