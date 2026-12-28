"""Original bow idle charge layers with an explicit MC phase-consumer adapter.

The native D9ED22AC producer is not claimed as recovered. MC's accepted charge
request supplies the normalized phase consumed by the original absolute clock;
clip selection, sparse controls, compositor and rig remain source-owned.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import json
from pathlib import Path
import numpy as np
from source_motion import read, write, sha
from source_progressive_control_runtime import verify_sampling, pack_curve


LAYER_HASH = 'D3B8D0AC'
HOLD_LAYER_HASH = '8DAF79C2'
JUMP_LAYER_HASH = '00E02030'
CHARGE_ACTIONS=('idle','iron_sight_idle','reload_full','reload_empty',
                'iron_sight_reload_full','iron_sight_reload_empty','jump')


def retain_airborne_charge_layers(bundle):
    """Keep the equipped draw/hold activity under the additive jump response.

    The jump-owned 25 layer only varies the jump response with draw weight;
    it is not the 30 draw or 14 full-draw hold layer. This is an explicit MC
    activity adapter. Every copied descriptor/curve still comes from the same
    selected weapon's original idle plan, and original layer IDs own ordering.
    """
    plans=bundle['plans']
    idle=[p for p in plans if p['action']=='idle']
    jump=[p for p in plans if p['action']=='jump']
    if not jump:return bundle
    if len(idle)!=1 or len(jump)!=1:raise ValueError('Ambiguous airborne holding activity')
    source=idle[0];target=jump[0]
    originals=bundle['provenance']['original_layers']
    inherited=[p for p in originals if p['action']=='idle'
               and p['layer']['name_hash'] in (LAYER_HASH,HOLD_LAYER_HASH)]
    ids={p['layer']['layer_id'] for p in inherited}
    chosen=[l for l in source['layers'] if l['id'] in ids]
    if len(ids)!=2 or len(chosen)!=2:raise ValueError('Missing owned airborne draw/hold layers')
    clips={c['tag']:c for c in bundle['clips']}
    if clips[target['base_clip']]['composition_mode']!=1:
        raise ValueError('Airborne holding adapter requires an additive original response')
    for layer in chosen:
        if clips[layer['clip']]['composition_mode']!=1:
            raise ValueError('Airborne holding adapter requires original additive charge controls')
        old=next((l for l in target['layers'] if l['id']==layer['id']),None)
        if old is not None and old!=layer:raise ValueError('Conflicting airborne source layer')
        if old is None:target['layers'].append(copy.deepcopy(layer))
    target['layers'].sort(key=lambda l:l['id'])
    bundle['airborne_adapter']=dict(kind='retain_owned_equipped_charge_layers_under_additive_response',
        base_action='idle',response_action='jump',response_clip=target['base_clip'],
        retained_layer_ids=sorted(ids),source_activity_producer_recovered=False,
        source_layer_proofs=copy.deepcopy(inherited))
    return bundle


def validate_phase_program(program, key):
    """Admit the decoded clamp/identity cubic, not every one-leaf expression."""
    from source_animation_parameters import dependency_slice
    closure=dependency_slice(program,key)
    if closure['unsupported'] or closure['interpolated'] or len(closure['leaves'])!=1:
        raise ValueError('Unclosed original charge phase expression')
    leaf_key=closure['leaves'][0];leaf=program['parameters'][leaf_key];phase=program['parameters'][key]
    if leaf['status']!='property_input' or leaf['property_hash']!='4A629491':
        raise ValueError('Foreign original charge phase provider')
    if (phase.get('status')!='expression' or phase.get('dependencies')!=[leaf_key]
            or phase.get('bytecode')!='4a0029002a290042000f2a29004c00'
            or phase.get('constants')!=[[0.,0.,1.,0.]]):
        raise ValueError('Unverified original absolute phase transform')
    return closure


def compile_bundle(root, slug, out, source):
    from source_activity_layers import ActivityAssets
    from source_ads_reference import load_reference
    from complete_mountaintop_motion import control_matrices
    from assemble_source_player import resolve_roles
    root, out = _project_path(Path(root)), _project_path(Path(out))
    runtime = read(out/'native'/f'{slug}_runtime.json')
    row = next(r for r in source['weapons'] if r['weapon'] == slug)
    if row['status'] != 'original_control_curves_exported':
        raise ValueError('Charge controls require original codec exports')
    assets = ActivityAssets(root)
    program = read(_project_path(root/'converted/source_animation_parameters.json'))
    plans = []; proofs = []; phase_parameters = set(); tags = set(); hold_parameters=set()
    for plan in row['plans']:
        if plan['action'] not in CHARGE_ACTIONS:
            continue
        context = {**runtime['context'], **runtime.get('action_contexts', {}).get(plan['action'], {})}
        if any(context.get(str(k)) != value for k, value in plan['conditions'].items()):
            continue
        selected = [l for l in plan['progressive_layers'] if l['status'] == 'resolved']
        if not selected:continue
        compiled=[]
        for layer in selected:
            node=layer['selected_node'];clock=node['clock']
            if (layer['flags'] or len(node['pool'])!=1 or not clock['clock_executable']
                    or any(clock['instance_flags_raw'])):raise ValueError('Unsupported source charge layer selection')
            if layer['name_hash']==LAYER_HASH:
                if node['weight_mode']!=1 or node['literal_weight']!=1 or node['weight_parameter'] is not None or clock['mode']!=2:
                    raise ValueError('Unsupported original absolute charge consumer')
                closure=validate_phase_program(program,clock['parameter']);phase_parameters.add(clock['parameter'])
            elif layer['name_hash']==HOLD_LAYER_HASH:
                from source_animation_parameters import dependency_slice
                if node['weight_mode']!=2 or clock['mode']!=3:raise ValueError('Unsupported original hold consumer')
                roots=[node['weight_parameter'],clock['parameter']];keys=set()
                for key in roots:
                    closure=dependency_slice(program,key)
                    if closure['unsupported'] or closure['interpolated'] or closure['leaves']!=['1:35']:
                        raise ValueError('Unclosed original hold expression')
                    keys.update(closure['parameters'])
                leaf=program['parameters']['1:35']
                if leaf['status']!='property_input' or leaf['property_hash']!='3E146348':
                    raise ValueError('Foreign original hold input')
                hold_parameters.update(keys);closure=dict(parameters=sorted(keys))
            elif layer['name_hash']==JUMP_LAYER_HASH:
                if (plan['action']!='jump' or node['weight_mode']!=2 or clock['mode']!=2
                        or clock['parameter']!='0:64'):raise ValueError('Unsupported source airborne charge consumer')
                closure=validate_phase_program(program,node['weight_parameter']);phase_parameters.add(node['weight_parameter'])
            else:raise ValueError('Foreign source charge layer')
            tags.update((plan['base_clip'],node['clip']))
            compiled.append(dict(id=layer['layer_id'],clip=node['clip'],weight_mode=node['weight_mode'],
                literal_weight=node['literal_weight'],weight_parameter=node['weight_parameter'],clock=clock))
            proofs.append(dict(action=plan['action'],conditions=plan['conditions'],layer=layer,
                parameter_closure={k:program['parameters'][k] for k in closure['parameters']}))
        plans.append(dict(action=plan['action'],base_clip=plan['base_clip'],layers=compiled))
    if not {'idle', 'iron_sight_idle'}.issubset(p['action'] for p in plans) or len(phase_parameters) != 1:
        raise ValueError('Charge controls require both source hip and ADS consumers')
    clips = []
    for c in row['clips']:
        if c['tag'] not in tags: continue
        raw = _project_path(Path(c['path'])).read_bytes(); document = json.loads(raw)
        if sha(raw) != c['sha256'] or sha(assets.load(c['tag'])) != c['source_sha256']:
            raise ValueError('Original charge control stream changed')
        verify_sampling(c, document)
        payload = (json.dumps(pack_curve(document), separators=(',', ':'))+'\n').encode()
        relative = _project_path(Path('native/controls'))/(c['source_sha256']+'.json')
        target = out/relative; target.parent.mkdir(parents=True, exist_ok=True); target.write_bytes(payload)
        clips.append({**c, 'resource':'destiny2_gunpack:'+relative.as_posix(), 'resource_sha256':sha(payload),
                      'duration_seconds':document['source_duration_seconds']})
    if {c['tag'] for c in clips} != tags:
        raise ValueError('Missing owned original charge curve')
    rig_path = _project_path(Path(row['rig']['path']))
    if sha(rig_path.read_bytes()) != row['rig']['sha256']:
        raise ValueError('Original charge rig changed')
    source_rig = read(rig_path); weapon_rig = read(out/'rig.json')
    reference = load_reference(root)
    matrices = (control_matrices(reference.target_base) @ np.linalg.inv(control_matrices(reference.source_base))
                if reference.requires_mapping else np.empty((0,4,4)))
    result=dict(schema=2, runtime_enabled=True, plans=plans, clips=clips,
        source_rig=source_rig, weapon_rig=weapon_rig,
        camera_index=resolve_roles(source_rig['skeleton'], weapon_rig['source'])['camera'],
        ads_reference_matrices=matrices.tolist(),
        mc_adapter=dict(kind='accepted_charge_request_to_original_absolute_phase',
            phase_parameter=next(iter(phase_parameters)), source_producer_recovered=False,
            phase='clamped monotonic elapsed time / current server-matched charge duration; held endpoint until release',
            ownership='current local player world, slot, gun id, instance and accepted local precondition token',
            source_program=program['tag'], source_program_sha256=program['sha256']),
        provenance=dict(weapon=slug, source_rig_sha256=row['rig']['sha256'],
            weapon_rig_sha256=sha((out/'rig.json').read_bytes()), mc_reference=reference.evidence,
            original_layers=proofs, full_dynamic_layer_stack_complete=False,
            remaining=['original engine phase and hold input producers']))
    if hold_parameters:
        result['hold_adapter']=dict(kind='accepted_full_draw_to_original_hold_input',source_producer_recovered=False,
            property_hash='3E146348',weight_parameter='1:104',speed_parameter='1:105',
            input='one while the matching unreleased MC charge request is fully drawn, otherwise zero; independent from absolute draw phase',
            parameters=dict(parameters={k:program['parameters'][k] for k in sorted(hold_parameters)}))
    return retain_airborne_charge_layers(result)


def build(root, slug, out, oracle, *, exported=None):
    root, out = _project_path(Path(root)), _project_path(Path(out))
    data = read(out/'data/guns'/f'{slug}_data.json')
    if not data.get('source_bow'):
        return dict(status='not_a_source_bow')
    runtime_path = out/'native'/f'{slug}_runtime.json'; runtime = read(runtime_path)
    if runtime.get('source_progressive', {}).get('runtime_enabled'):
        raise ValueError('Bow charge must be merged with an enabled source control compositor')
    if exported is None:
        if oracle is None: raise ValueError('Original charge controls require native codec oracle')
        from source_progressive_controls import export
        exported = export(dict(weapons=[dict(root=str(root), weapon=slug)]), oracle,
            out/'source_charge_control_export', layer_hashes=(LAYER_HASH,HOLD_LAYER_HASH,JUMP_LAYER_HASH),action_names=CHARGE_ACTIONS)
    bundle = compile_bundle(root, slug, out, exported)
    runtime['source_charge_controls'] = bundle
    write(runtime_path, runtime)
    data['source_bow'].update(animation_binding_ready=True,
        animation_adapter=bundle['mc_adapter']['kind'],
        remaining=['native engine phase and hold input producers',
                   'native arrow physics and exotic dispatch'])
    write(out/'data/guns'/f'{slug}_data.json', data)
    report = dict(schema=1, weapon=slug, status='original_charge_phase_layer_bound',
        runtime_enabled=True, original_plans=bundle['plans'], mc_adapter=bundle['mc_adapter'],
        source_producer_recovered=False, full_dynamic_layer_stack_complete=False)
    write(out/'source_charge_control_export/package_report.json', report)
    return report
