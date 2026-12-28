"""Small MC reticle adapter. Does not load the Destiny CUI hierarchy.

Original named states and property-matched content overrides are selected. Unknown
bound inputs exclude the affected primitive. Absent widget names use a recorded
source lookup contract, never a guessed gameplay value. A reviewed shared source
program can supply the MC sprint state without loading Destiny's full CUI.
"""
import argparse
import copy
from pathlib import Path
from source_motion import read, write
from reticle_pack import targets, read_pack_json, resource_path
from shared_textures import install_references
from hud_input_contract import absent_inputs

INPUTS = {'C29096C3': 'mc_spread', 'C4255DF6': 'mc_projected_autoaim_angle',
          '4EC47F43': 'mc_fov_ratio', 'A43A8C2E': 'perk_effects_deferred'}


def compile_program(program, input_contract=None):
    expressions = program.get('expressions', [])
    if program.get('primitive_bindings', {}).get('status') != 'decoded':
        return None, [], [{'reason': 'primitive_bindings_not_decoded'}]
    nodes, primitives, omitted, references = [], [], [], {}
    remap = {}; zero_names = set()
    def bind(node, absent):
        if node['op']=='input' and node['hash'] in absent:
            return dict(op='constant',value=[0.0]*4)
        result=copy.deepcopy(node)
        if 'args' in result:result['args']=[bind(a,absent) for a in result['args']]
        return result
    layers = {p['offset']: p for p in program['layers']}
    for source in program['primitive_bindings']['primitives']:
        row = copy.deepcopy(source)
        indices = [row[k] for k in ('thickness_expression', 'opacity_expression', 'rotation_degrees_expression')]
        for key in ('origin', 'start', 'end', 'half_extent', 'previous', 'following'):
            if row.get(key): indices.extend(row[key]['expression_indices'])
        hashes = {i['hash'] for n in indices for i in expressions[n]['inputs']}
        absent = absent_inputs(input_contract, hashes)
        unknown = sorted(hashes - INPUTS.keys() - absent)
        if unknown or any(expressions[n]['status'] != 'decoded' for n in indices):
            omitted.append(dict(offset=row['offset'], reason='unbound_expression', unknown_inputs=unknown))
            continue
        textures = layers[row['offset']].get('textures', [])
        if row['image_container'] != 0xffffffff:
            if len(textures) != 1 or 'shared' not in textures[0]:
                omitted.append(dict(offset=row['offset'], reason='texture_selection_unresolved'))
                continue
            ref = textures[0]['shared']; references[ref['texture']] = ref
            row['texture'] = ref['texture']
        for n in indices:
            if n not in remap:
                remap[n] = len(nodes)
                nodes.append(dict(source_expression_index=n,expression=bind(expressions[n]['expression'],absent),viewport_scaled=expressions[n]['viewport_scaled']))
        zero_names.update(absent)
        for key in ('thickness_expression', 'opacity_expression', 'rotation_degrees_expression'):
            row[key] = remap[row[key]]
        for key in ('origin', 'start', 'end', 'half_extent', 'previous', 'following'):
            if row.get(key): row[key] = [remap[n] for n in row[key]['expression_indices']]
        primitives.append({k: v for k, v in row.items() if k not in ('style', 'schema', 'image_container')})
    if not primitives: return None, [], omitted
    return dict(adapter='mc_three_state_v1', source_tag=program['tag'],
                source_sha256=program['source_sha256'], reference_extent=program['reference_extent'],
                pixel_alignment_raw=program['primitive_bindings'].get('pixel_alignment_raw', -1),
                absent_widget_inputs=sorted(zero_names),
                expressions=nodes, primitives=primitives), list(references.values()), omitted


def select_source(report, field):
    named = [p for p in report['program_overrides'] if p['scope']=='weapon_definition' and p['field']==field and p.get('program')]
    if not named and report.get('source_state_signature_contract'):
        # A weapon may leave its named default null and supply both programs in
        # its own selected content row. Resolve state by the complete authored
        # property signature witnessed by named declarations, never by shape,
        # array order, or copying an anchor weapon's graphics program.
        contract=report['source_state_signature_contract'].get(field)
        if contract:
            def signature(row):
                value=row.get('settings') or {}
                return (tuple(tuple(p) for p in value.get('properties',[])),value.get('program_guard'))
            expected=(tuple(tuple(p) for p in contract['properties']),contract['program_guard'])
            owners={p['component'] for p in report.get('content_selection',[]) if p['status']=='matched'}
            candidates=[p for p in report['program_overrides'] if p.get('program')
                and (p['scope']=='content_group' or p['scope']=='component_default' and p['component'] not in owners)
                and signature(p)==expected]
            if len({p['program'] for p in candidates})==1:
                selected=candidates[0]
                return selected,dict(selection='owned_content_named_property_signature_mc_adapter',
                    scope=selected['scope'],wrapper=selected.get('target'),component=selected['component'],
                    source_sha256=selected['source_sha256'],state_contract=contract,
                    native_full_selection_verified=False)
    if len({p['program'] for p in named}) != 1:
        return None, dict(status='missing_or_ambiguous_source',candidates=sorted({p['program'] for p in named}))
    base=named[0]
    components={p['component'] for p in report.get('content_selection',[]) if p['status']=='matched'}
    selected_rows=[p for p in report['program_overrides'] if (p['scope']=='content_group' or
            (p['scope']=='component_default' and p.get('component') not in components))]
    active=[p for p in selected_rows if p.get('program')]
    if not active:return base,dict(selection='named_source',wrapper=base.get('target'))
    def signature(p):
        s=p.get('settings')
        return None if not s else (tuple(tuple(pair) for pair in s['properties']),s['program_guard'])
    # Match the complete source display-property signature, never the row index
    # or a weapon name. This is an explicit MC selection adapter.
    signatures={signature(p) for p in named}
    peers=[p for p in report['program_overrides'] if p['scope']=='weapon_definition' and p['field']!=field and p.get('program')]
    if None in signatures or len(signatures)!=1 or signatures & {signature(p) for p in peers}:
        return None,dict(status='content_override_selection_unresolved',reason='state_signatures_not_unique')
    matches=[p for p in active if signature(p) in signatures]
    if not matches and len(selected_rows)==2 and any(p.get('status')=='absent' for p in selected_rows):
        peer_signatures={signature(p) for p in peers}
        if all(signature(p) in peer_signatures for p in active):
            return base,dict(selection='empty_content_state_named_fallback_mc_adapter',wrapper=base.get('target'),
                             native_full_selection_verified=False)
    if len({p['program'] for p in matches})!=1:
        return None,dict(status='content_override_selection_unresolved',reason='no_unique_property_match')
    chosen=matches[0]
    return chosen,dict(selection='source_property_match_mc_adapter',scope=chosen['scope'],
                       wrapper=chosen.get('target'),matched_named_wrapper=base.get('target'),
                       component=chosen.get('component'),source_sha256=chosen.get('source_sha256'),
                       native_full_selection_verified=False)


def selected_empty_hip(report):
    """An explicit null program in a matched hip wrapper is distinct from missing data."""
    contract = report.get('source_state_signature_contract',{}).get('hud_state')
    if not contract or not contract.get('witnesses') or report.get('required_tags'):
        return None
    selected = {(r['component'],r['row_offset']) for r in report.get('content_selection',[])
                if r.get('status')=='matched' and r.get('content_group') is not None
                and r['content_group']==report.get('content_group') and 'row_offset' in r}
    candidates = []
    for row in report['program_overrides']:
        if row.get('scope')=='weapon_definition' and row.get('field')=='hud_state' and row.get('target'):
            return None
        if (row.get('scope')!='content_group' or
                (row.get('component'),row.get('row_offset')) not in selected):
            continue
        settings = row.get('settings') or {}
        if ([list(v) for v in settings.get('properties',[])] == contract['properties']
                and settings.get('program_guard') == contract['program_guard']):
            candidates.append(row)
    if len(candidates)!=1:
        return None
    row=candidates[0]
    if (row.get('status')=='wrapper_decoded' and row.get('wrapper_sha256')
            and row['settings'].get('program','missing') is None and row.get('program','missing') is None):
        return row


def compile_states(report, shared_sprint=None, shared_dot=None):
    programs = {p['tag']: p for p in report['graphics_programs']}
    states, refs, details = {}, {}, {}
    for state, field in [('hip', 'hud_state'), ('ads', 'hud_state_ironsights')]:
        selected,evidence=select_source(report,field)
        if selected is None:
            details[state]=evidence;continue
        tag=selected['program']
        program = programs.get(tag)
        if not program:
            details[state] = dict(status='program_missing', program=tag); continue
        compiled, textures, omitted = compile_program(program, report.get('mc_input_contract'))
        from reticle_dynamics import inspect
        details[state] = dict(status='source_geometry_mc_adapter' if compiled else 'no_supported_primitives',
                              program=tag, omitted=omitted, complete_geometry=compiled is not None and not omitted,
                              selection_evidence=evidence,dynamics=inspect(program,report.get('mc_input_contract')),
                              absent_widget_inputs=compiled.get('absent_widget_inputs',[]) if compiled else [])
        if compiled:
            states[state] = dict(source_program=compiled)
            refs.update({r['texture']: r for r in textures})
    # MC chooses a centre dot for an explicit empty weapon HUD program. The
    # shared layout is original; its global provider visibility is not inferred.
    if shared_dot and 'hip' not in states:
        empty = selected_empty_hip(report)
        if empty:
            states['hip']=dict(source_program_ref=shared_dot['resource'])
            details['hip']=dict(status='mc_shared_dot_for_explicit_empty_hip',
                source_link=shared_dot['source_link'], wrapper=empty['target'],
                wrapper_sha256=empty['wrapper_sha256'], component=empty['component'],
                row_offset=empty['row_offset'], native_visibility_verified=False,
                program=shared_dot['program']['source_tag'], complete_geometry=True)
    details['sprint'] = dict(status='mc_legacy_fallback', reason='no_confirmed_source_sprint_reference')
    if shared_sprint:
        states['sprint'] = dict(source_program_ref=shared_sprint['resource'])
        details['sprint'] = dict(status='source_geometry_mc_adapter', complete_geometry=True,
            program=shared_sprint['program']['source_tag'], resource=shared_sprint['resource'],
            selection_evidence=shared_sprint['evidence'], state_switch=shared_sprint['state_switch'],
            latest_native_state_machine_verified=False)
    # Older reports contain the rejected shared-center-dot mapping. Never use
    # mc_shared_sprint as evidence of an original sprint resource.
    return states, list(refs.values()), details


def apply_report(report, resources, shared_root):
    from shared_sprint_source import load
    shared_sprint = load(shared_root) if (Path(shared_root)/'hud_sprint_source').exists() else None
    from hud_shared_reticle import shared_dot_resource
    dot=shared_dot_resource(Path(shared_root)/'hud_weapon_links') if selected_empty_hip(report) else None
    states, refs, details = compile_states(report, shared_sprint, dot)
    updates = []
    if states:
        for target in targets(resources, int(report['inventory_hash'])):
            display = read_pack_json(target['display'])
            crosshairs = display.setdefault('crosshairs', {})
            for state, style in states.items():
                # Optic mesh/material and user-defined layers take precedence.
                old = crosshairs.get(state)
                if old is not None and not ({'source_program','source_program_ref'} & old.keys()):
                    details[state]['installed'] = 'preserved_existing_style'
                    details[state]['complete_geometry'] = False
                    continue
                crosshairs[state] = copy.deepcopy(style)
                details[state]['installed'] = 'source_program'
            updates.append((target['display'], display))
        install_references(refs, shared_root, resources)
        if shared_sprint and any(d.get('installed') == 'source_program' for s,d in details.items() if s=='sprint'):
            write(resource_path(resources,shared_sprint['resource'],'reticle_programs'),shared_sprint['program'])
        if dot and details['hip'].get('installed')=='source_program' and 'source_program_ref' in states['hip']:
            write(resource_path(resources,dot['resource'],'reticle_programs'),dot['program'])
        for path, display in updates: write(path, display)
    return dict(schema=1, inventory_hash=report['inventory_hash'], states=details,
                runtime='mc_hip_sprint_ads', full_cui_required=False,
                input_adapter=INPUTS, pixel_identical_to_destiny=False,
                bloom_runtime=dict(source_expressions=True,native_accumulator_recovered=False,
                    mc_shot_reference_pixels=3,mc_max_reference_pixels=12,reference_extent=720,
                    recovery='source shoot clip length',scope='visual only; ballistics unchanged'),
                source_input_contract=report.get('mc_input_contract'),
                game_visual_acceptance=False, unique_textures=len(refs))


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('report', type=Path); p.add_argument('--resources', type=Path, required=True)
    p.add_argument('--shared-root', type=Path, required=True)
    p.add_argument('--inventory', type=int); p.add_argument('--output', type=Path, required=True)
    args = p.parse_args(); doc = read(args.report)
    reports = doc.get('items', [doc])
    selected = [r for r in reports if args.inventory is None or r['inventory_hash'] == args.inventory]
    if not selected: raise ValueError('Requested inventory is absent from report')
    result = [apply_report(r, args.resources, args.shared_root) for r in selected]
    write(args.output, dict(items=result))
    print(result)
