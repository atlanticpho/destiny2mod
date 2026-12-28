"""Read this weapon's accuracy accumulator, independently of radial recoil.

Current 245048 code uses barrel+1180 (reflection field 3949E937), mapped to
definition+BA0. Its four providers start at group+28, whereas recoil starts
at +2C8. Never reuse the recoil fraction, infer an unbound condition, or use
an authored declaration after an unsupported later translator writer.
"""
import argparse
import hashlib
import math
import struct
from pathlib import Path

from hud_transition import decode_scalar_curve
from source_barrel_recoil import (clamped_scalar, discover, owned_pair,
                                  property_default)
from source_motion import read, write
from source_translation_expressions import conditions, lower


PROPERTY_INDICES = {
    'rate_0': 0, 'rate_1': 1, 'rate_2': 2, 'rate_3': 3,
    'growth_0': 6, 'growth_1': 8, 'growth_2': 7, 'growth_3': 9,
    'initial_error_angle': 14, 'final_error_angle': 15,
    'airborne_error_angle': 16, 'recovery_time': 17,
    'ads_initial_scale': 30, 'ads_final_scale': 31,
}


def resolve(root, item,pattern_source=None):
    from source_gameplay import inspect
    root = Path(root)
    report = inspect(root, item, recoil_only=True)
    if pattern_source is not None and not report.get('selected_group'):
        from source_gameplay_patterns import inspect as inspect_pattern
        catalog=read(root/'source/catalog.json')['items'][0]
        binding=inspect_pattern(root,item,catalog,source_directory=pattern_source)
        if binding.get('status')=='decoded':
            report['group_binding']=binding;report['selected_group']=binding['translation_group']
    owners = [(o, g) for o in report['owners'] for g in o['groups']
              if g['hash'] == report.get('selected_group')]
    if len(owners) != 1:
        raise ValueError('No unique owned accuracy translator group')
    owner, group = owners[0]
    barrel = discover(root/'source')
    data = Path(barrel['source_path']).read_bytes()
    base = barrel['barrel']['offset']
    defaults={i:property_default(data,base+16+32*i) for i in range(74)}
    initial={(2,i,-1,'811C9DC5',0):dict(op='constant',value=value['value'])
             for i,value in defaults.items()}
    state, writers = lower(owner, group, current_accuracy_multi=True,initial_state=initial)
    parameters = {}
    for name, index in PROPERTY_INDICES.items():
        key = (2, index, -1, '811C9DC5', 0)
        expression, writer = state.get(key), writers.get(key)
        row = dict(index=index, live_offset=hex(0xe0+0x38*index),
                   definition_offset=hex(16+32*index))
        if expression is None:
            if writer is not None:
                parameters[name] = dict(row, status='unresolved',
                    reason='Unsupported final translator writer', writer=writer)
                continue
            default = defaults[index]
            expression = dict(op='constant', value=default['value'])
            row.update(binding='source_default_no_translator_writer', default=default)
        elif writer is not None:
            row.update(binding='ordered_translator_expression',
                       writer_offset=writer['offset'], writer_order=writer['order'])
        else:row.update(binding='source_default_no_translator_writer',default=defaults[index])
        parameters[name] = dict(row, status='decoded', expression=expression,
                               required_conditions=conditions(expression))
    bounds = clamped_scalar(data, base+0xba0, barrel['component'], label=0xf061ca4e)
    bounds.update(reflection_field_id='3949E937', live_offset='0x1180',
                  definition_offset='0xBA0')
    providers = []
    for index in range(4):
        at = base+0x11c0+0x28+index*0x48
        own = owned_pair(data, at-16, barrel['component'], 0x8080862d, 0x8080862e)
        providers.append(dict(index=index, owner=own,
            **decode_scalar_curve(data, at, 'latest', input_name='previous_accuracy_fraction')))
    pending_conditions = sorted({c for row in parameters.values()
                                 for c in row.get('required_conditions', [])})
    # Preserve these separately from the source curves. A default initialized
    # snapshot or a guessed ADS boolean is not the original live writer.
    pending = [
        'native first selector 6EE0C0/component808036F9+88 live writer and semantics',
        'native second selector character predicate A3BB10 and +220 live writer',
        'native external fire-rate interface barrel+1300/+1308 binding',
        'native warmup gate barrel+1A29 or component808036F9+80 live writer and semantics',
        'native angle modifiers accuracy-component+30/+120 and scope scaling',
    ]
    if pending_conditions:
        pending.append('translator conditions: '+', '.join(pending_conditions))
    missing = [name for name, row in parameters.items() if row['status'] != 'decoded']
    if missing:
        pending.append('unsupported final properties: '+', '.join(missing))
    rate_controls = dict(
        static_scale=dict(value=struct.unpack_from('<f', data, base+0xce8)[0],
            source_offset=base+0xce8, definition_offset='0xCE8', live_offset='0x1310',
            writer='006E79CC..006E79D2: source definition CE8 copied to live1310'),
        warmup_time=dict(value=struct.unpack_from('<f', data, base+0xd50)[0],
            source_offset=base+0xd50, definition_offset='0xD50'),
        warmup_minimum=dict(value=struct.unpack_from('<f', data, base+0xd54)[0],
            source_offset=base+0xd54, definition_offset='0xD54'),
        warmup_gate_flags=dict(value=data[base+0xc79], source_offset=base+0xc79,
            definition_offset='0xC79', selected_bit=0,
            native_selection='bit0 ? component808036F9+80 : barrel+1A29==1'),
        rate_warmup_curve=decode_scalar_curve(data, base+0xd60, 'latest', input_name='warmup_fraction'),
        decay_curve=decode_scalar_curve(data, base+0xd98, 'latest', input_name='zero'),
        warmup_tick_writer='006EE150: live1318 clamps increase dt/definitionD50 or decay dt/(D50/decay_curve(0))',
        external_interface_initialized='006E7B50..006E7B62: live1300 invalid and live1308 zero; later binding not established',
        live1318_installed=False)
    return dict(schema=1, inventory_hash=item['hash'], source_root=str(root),
        source_component=barrel['component'], source_sha256=barrel['source_sha256'],
        translator_component=owner['tag'], translator_sha256=owner['sha256'],
        translator_group=group['hash'], parameters=parameters,
        inventory_pattern_binding=report['group_binding'],
        initial_native_property_defaults=defaults,
        fraction_bounds=bounds, fraction_provider_curves=providers,
        source_fire_rate_controls=rate_controls,
        current_native=dict(exe_sha256='cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3',
            mapped_image_sha256='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064',
            property_index_getter='0093F4C0', shot_accumulation='006ECCD0..006ECFFB',
            translator_instance_method_1='00FD53E0', ordered_dispatch='00FD9560',
            multi_dispatch='00FD9AC0', multi_operator_switch='00FD79F0',
            multi_3='00FD7D0D: C==0 ? 0 : float32(float32(A*B)/C)',
            multi_4='00FD7DCF: B==0 ? 0 : clamp(float32(A/B),0,1)',
            restricted_write='00FD9830: owner-player-input-entity+44C; original script byte+15 gate',
            recovery_rate='006E96D0', native_fire_rate='006EFF30',
            tick_recovery='006EE150', clamped_assignment='002BED60',
            angle_consumer='006E8F90', hud_getter='006F95C0',
            hud_projection_writer='007E5690: tanf(error)/tanf(camera_fov_radians*0.5)*0.5 -> HUD+AE8 -> thud+BB8',
            hud_fov_writer='007E584D: current world camera+D4 radians -> HUD+AF0 -> thud+BC0',
            near_zero_time_rate=10000000.,
            shot_formula='clamp(provider[slot](clamp(previous,0,1)) + growth[slot] + reciprocal(recovery_time)/fire_rate, lower, upper)',
            tick_formula='clamp(previous - dt*reciprocal(recovery_time), lower, upper)',
            angle_formula='lerp(modified_initial_error_angle, modified_final_error_angle, clamp(previous,0,1))',
            provider_input_epsilon=0., native_execution_performed=False),
        required_unbound_inputs=pending, runtime_ready=False, runtime_installed=False)


def apply_shot_fraction_reductions(resources, bindings_path, output):
    """Emit only proved TRUE own-data facts, without choosing unknown inputs.

    Current 6E9218..6E924E computes both angle endpoints with the same camera
    factor and airborne addend. Equal f32 angle/ADS-scale literals therefore
    cancel the fraction. This removes an authored HUD addition, not the native
    reticle's other channels, and does not bind the unfinished native runtime.
    """
    bindings_path=Path(bindings_path);document=read(bindings_path)
    if document.get('kind')!='source_accuracy_bindings':
        raise ValueError('Expected decoded owned accuracy bindings')
    owners={}
    for row in document['weapons']:
        if row.get('status')!='source_parameters_decoded':continue
        key=int(row['inventory_hash'])
        if key in owners:raise ValueError('Duplicate decoded accuracy owner')
        owners[key]=row
    plans=[]
    def literal(parameter):
        if parameter.get('status')!='decoded' or parameter.get('required_conditions'):return None
        expression=parameter.get('expression',{})
        if set(expression)!={'op','value'} or expression['op']!='constant':return None
        value=float(expression['value'])
        if not math.isfinite(value):return None
        try:bits=struct.pack('<f',value)
        except (OverflowError,struct.error):return None
        if not math.isfinite(struct.unpack('<f',bits)[0]):return None
        return bits.hex()
    for inventory,row in sorted(owners.items()):
        params=row['parameters'];names=('initial_error_angle','final_error_angle','ads_initial_scale','ads_final_scale')
        bits={name:literal(params[name]) for name in names}
        if any(value is None for value in bits.values()):continue
        if bits[names[0]]!=bits[names[1]] or bits[names[2]]!=bits[names[3]]:continue
        plans.append(dict(inventory_hash=inventory,source_component=row['source_component'],
            source_sha256=row['source_sha256'],translator_component=row['translator_component'],
            translator_sha256=row['translator_sha256'],translator_group=row['translator_group'],
            parameter_literals={name:dict(index=params[name]['index'],expression=params[name]['expression'],
                f32_little_endian=bits[name],binding=params[name]['binding'],
                writer_offset=params[name].get('writer_offset'),writer_order=params[name].get('writer_order')) for name in names}))
    # Resolve both formal data roots, including aliases, before any mutation.
    # CommonGunIndex can be populated by the server datapack rather than the
    # client assets copy. A client-only fact must never silently disappear.
    field='source_accuracy_shot_fraction_independent'
    domains=('assets','data');paths={domain:{} for domain in domains}
    roots={domain:Path(resources)/domain/'destiny2_gunpack/data/guns' for domain in domains}
    proved={plan['inventory_hash'] for plan in plans}
    for domain,root in roots.items():
        if not root.is_dir():raise ValueError('Missing formal GunData root: '+str(root))
        for path in sorted(root.glob('*.json')):
            data=read(path);inventory=data.get('source_inventory_hash')
            if inventory not in owners:continue
            if inventory not in proved and data.get(field) is not None:
                raise ValueError('Unproved owner has an accuracy reduction fact: '+str(path))
            paths[domain].setdefault(inventory,{})[path.name]=(path,data)
    for plan in plans:
        inventory=plan['inventory_hash']
        copies=[paths[domain].get(inventory,{}) for domain in domains]
        if not all(copies):raise ValueError('No paired formal GunData for proved own accuracy')
        if set(copies[0])!=set(copies[1]):raise ValueError('Client/server GunData aliases differ for proved own accuracy')
        plan['formal_data']=[]
        for name in sorted(copies[0]):
            baseline=[{key:value for key,value in copy[name][1].items() if key!=field} for copy in copies]
            if baseline[0]!=baseline[1]:raise ValueError('Client/server GunData differs outside accuracy fact: '+name)
            for domain in domains:
                path,data=paths[domain][inventory][name]
                previous=data.get(field)
                if previous is not None and previous is not True:raise ValueError('Unexpected existing accuracy reduction value')
                plan['formal_data'].append(dict(domain=domain,path=str(path),alias=name,
                    before_sha256=hashlib.sha256(path.read_bytes()).hexdigest()))
    for plan in plans:
        for record in plan['formal_data']:
            path,data=paths[record['domain']][plan['inventory_hash']][record['alias']]
            data[field]=True;write(path,data);record['after_sha256']=hashlib.sha256(path.read_bytes()).hexdigest()
        plan['client_server_equal']=all(
            paths['assets'][plan['inventory_hash']][name][0].read_bytes()==paths['data'][plan['inventory_hash']][name][0].read_bytes()
            for name in paths['assets'][plan['inventory_hash']])
    receipt=dict(schema=2,kind='owned_shot_fraction_independence_reduction',
        input=dict(path=str(bindings_path),sha256=hashlib.sha256(bindings_path.read_bytes()).hexdigest()),
        native_consumer='006E9218..006E924E',
        proof='Equal f32 initial/final error literals and equal ADS scale literals produce identical finite endpoints. Native interpolation a+(b-a)*fraction eliminates the fraction; the same unknown airborne addend occurs at both endpoints.',
        formal_field=field,field_policy='Only provedTRUE emitted; null/absent means unproved, no nativefalse/zero input supplied.',
        consumer='ReticleBloomInput suppresses only its authored per-shot envelope; native HIP program, FOV, colors/brightness and other firing channels are unchanged.',
        decoded_owners=len(owners),proved_owners=len(plans),unproved_owners=len(owners)-len(plans),owners=plans,
        formal_roots={domain:str(root) for domain,root in roots.items()},
        paired_data_files=sum(len(plan['formal_data']) for plan in plans),
        all_proved_client_server_equal=all(plan['client_server_equal'] for plan in plans),
        native_accuracy_runtime_complete=False,compiled=False,client_started=False,test_run=False)
    write(output,receipt)
    return receipt


def apply_runtime_profiles(resources, bindings_path, keyboard_contract, output):
    """Install owned HIP accuracy with an explicit MC discharge-rate adapter.

    The final admitted MC interval supplies the scalar needed by6ECF98; this
    neither fabricates native operation/C8 nor assumes an absent modifier=1.
    The identified2E08 selector10 support predicate is adapted to actual MC
    onGround; each gun supplies its own property16 additive in radians.
    """
    bindings_path=Path(bindings_path);document=read(bindings_path)
    keyboard_contract=Path(keyboard_contract);keyboard=read(keyboard_contract)
    if document.get('kind')!='source_accuracy_bindings' or keyboard.get('status')!='keyboard_mouse_active_mode_branch_closed':
        raise ValueError('Owned source/keyboard branch contract missing')
    if keyboard.get('binding',{}).get('mc_keyboard_mouse_condition') is not True:
        raise ValueError('Actual MC keyboard branch was not closed')
    if keyboard.get('image_sha256')!='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064':
        raise ValueError('Keyboard proof is for another native source')

    def selected(expression):
        if expression.get('op')=='conditional':
            if expression.get('condition')!='native_owner_entity_flag_38c':
                raise ValueError('Unknown accuracy condition; do not guess')
            return selected(expression['if_true'])
        return {k:([selected(x) if isinstance(x,dict) else x for x in v] if isinstance(v,list)
                   else selected(v) if isinstance(v,dict) else v) for k,v in expression.items()}

    owners={}
    for row in document['weapons']:
        if row.get('status')!='source_parameters_decoded':continue
        inventory=int(row['inventory_hash']);params=row['parameters']
        if inventory in owners:raise ValueError('Duplicate accuracy owner')
        required=['growth_'+str(i) for i in range(4)]+['recovery_time','initial_error_angle','final_error_angle','airborne_error_angle']
        if any(params[name].get('status')!='decoded' for name in required):
            raise ValueError('Unsupported final accuracy property for '+str(inventory))
        providers=[p['expression'] for p in row['fraction_provider_curves']]
        if len(providers)!=4 or [p['index'] for p in row['fraction_provider_curves']]!=list(range(4)):
            raise ValueError('Original accuracy provider order differs')
        profile=dict(schema=1,adapter='source_hip_accuracy_mc_discharge_v1',units='radians',
            device_input='mc_keyboard_mouse_current_source_branch',
            rate_input='mc_accepted_discharge_interval_seconds',
            angle_policy='source_unzoomed_endpoints_mc_support_airborne_additive',
            airborne_input='mc_local_player_on_ground',
            source=dict(inventory_hash=inventory,barrel=row['source_component'],barrel_sha256=row['source_sha256'],
                translator=row['translator_component'],translator_sha256=row['translator_sha256'],group=row['translator_group']),
            fraction_bounds=[row['fraction_bounds']['lower'],row['fraction_bounds']['upper']],
            growth=[selected(params['growth_'+str(i)]['expression']) for i in range(4)],
            providers=providers,recovery_time=selected(params['recovery_time']['expression']),
            initial_error_angle=selected(params['initial_error_angle']['expression']),
            final_error_angle=selected(params['final_error_angle']['expression']),
            airborne_error_angle=selected(params['airborne_error_angle']['expression']))
        owners[inventory]=profile
    if len(owners)!=65:raise ValueError('Expected the current65 owned firearm profiles')

    def curves(value):
        if isinstance(value,dict):
            if value.get('op')=='curve':yield value
            for child in value.values():yield from curves(child)
        elif isinstance(value,list):
            for child in value:yield from curves(child)

    def supplemental_inputs(inventory,missing,resources,origin,existing):
        from perk_pools import compile_pool
        path=Path(resources)/'assets/destiny2_gunpack/native'/f'weapon_{inventory}_inventory.json'
        item=read(path)
        if int(item['hash'])!=inventory:raise ValueError('Accuracy inventory identity differs')
        base={}
        for row in item['investment_stats']:
            key=str(row['statTypeHash'])
            if key in missing and not row.get('isConditionallyActive',False):
                base[key]=base.get(key,0)+row['value']
        sparse_defaults={}
        for key in missing-set(base):
            if key!='2714457168':
                raise ValueError('Original missing investment base unavailable: '+key)
            # Current989380 input20 selects stat index45. Its real caller
            #189F454 uses739600 ->739360.73938A initializes this raw lookup's
            # output to0;73942A admits matching keys only,7394F4 adds their
            # values;739540/545 returns0 for an empty/nonmatching list. This
            # raw base default does not erase socket or live contributions.
            base[key]=0
            sparse_defaults[key]=dict(value=0,rule='native_sparse_investment_lookup_739360',
                initializer='0073938A',key_compare='0073942A',accumulate='007394F4',
                no_match_return='00739540/00739545',factory_input=20,investment_index=45,
                inventory_sha256=hashlib.sha256(path.read_bytes()).hexdigest())
        _,_,bindings=compile_pool(item,[]);columns={b['socket']:b['column'] for b in bindings};slots=[]
        for socket in item['sockets']:
            values={}
            for plug in socket['plugs']:
                selected={}
                for row in plug.get('stats',[]):
                    key=str(row['statTypeHash'])
                    if key in missing and not row.get('isConditionallyActive',False):
                        selected[key]=selected.get(key,0)+row['value']
                # Some old exports retained a socket stat while omitting its
                # raw base. The supplemental base must not add that slot twice.
                for old in existing.get('slots',[]):
                    if old.get('column')!=columns[socket['index']]:continue
                    previous=old.get('values',{}).get(str(plug['hash']),{})
                    for key in list(selected):
                        if key in previous:
                            if previous[key]!=selected[key]:raise ValueError('Owned socket investment differs')
                            del selected[key]
                values[str(plug['hash'])]=selected
            initial=str(socket.get('initial') or 0)
            if initial=='0':values['0']={}
            if initial not in values:raise ValueError('Own supplemental socket initial missing')
            if any(values.values()):slots.append(dict(column=columns[socket['index']],initial=initial,values=values))
        result=dict(schema=1,base=base,slots=slots,curves={},source=origin)
        if sparse_defaults:result['native_sparse_base_defaults']=sparse_defaults
        return result

    domains=('assets','data');plans={domain:{} for domain in domains}
    for domain in domains:
        root=Path(resources)/domain/'destiny2_gunpack/data/guns'
        if not root.is_dir():raise ValueError('Formal GunData root missing')
        for path in sorted(root.glob('*.json')):
            data=read(path);inventory=data.get('source_inventory_hash')
            if inventory not in owners:continue
            profile=owners[inventory];source=profile['source'];stats=data.get('source_perk_stats',{})
            origin=stats.get('source',{})
            if str(origin.get('inventory_hash'))!=str(inventory) or origin.get('component')!=source['translator'] \
                or str(origin.get('sha256','')).lower()!=source['translator_sha256'].lower() or origin.get('group')!=source['group']:
                raise ValueError('Actual GunData investment owner differs from accuracy owner: '+str(path))
            supplied=set(stats.get('base',{}))
            missing={curve['stat'] for curve in curves(profile) if curve['stat'] not in supplied}
            if missing:
                extra=supplemental_inputs(inventory,missing,resources,origin,stats)
                if 'supplemental_stats' in profile and profile['supplemental_stats']!=extra:
                    raise ValueError('Paired supplemental accuracy investments differ')
                profile['supplemental_stats']=extra
            plans[domain].setdefault(inventory,{})[path.name]=dict(path=str(path),profile=profile,source_perk_stats=stats)
    for inventory in owners:
        a,b=(plans[domain].get(inventory,{}) for domain in domains)
        if not a or set(a)!=set(b):raise ValueError('Paired owned GunData aliases missing for '+str(inventory))
    installed=[]
    # Re-read at the narrow mutation point; preserve all other fields changed by
    # concurrent tasks, rather than rewriting a saved preflight GunData object.
    for domain in domains:
        for inventory,aliases in sorted(plans[domain].items()):
            for name,plan in sorted(aliases.items()):
                path=Path(plan['path']);data=read(path)
                if data.get('source_inventory_hash')!=inventory or data.get('source_perk_stats')!=plan['source_perk_stats']:
                    raise ValueError('Owned stat data changed while preparing accuracy: '+str(path))
                data['source_accuracy']=plan['profile'];write(path,data)
                installed.append(dict(domain=domain,inventory_hash=inventory,path=str(path)))
    for inventory in owners:
        for name in plans['assets'][inventory]:
            a,b=(read(plans[domain][inventory][name]['path'])['source_accuracy'] for domain in domains)
            if a!=b:raise ValueError('Installed paired accuracy profiles differ')
    receipt=dict(schema=1,kind='owned_native_hip_accuracy_mc_runtime_installation',owners=len(owners),runtime_installed=True,
        formal_data_files=len(installed),files=installed,field='source_accuracy',
        bindings=str(bindings_path),keyboard_condition_contract=str(keyboard_contract),
        source_math='6ECCD0 original four provider/growth branches;6E96D0 reciprocal recovery;6EE150 continuous game-time recovery;6E91F7 own property16 additive;6E9218..6E924E add to both unzoomed endpoints then interpolate.',
        mc_inputs=['accepted LocalPlayerShoot.presentLocalShot interval in milliseconds, converted to seconds',
            'actual MC gameTime+partialTick clock, seconds',
            'actual client ADS fraction; exact fully-ADS epsilon1e-4',
            'actual onGround and completed MC Pose.CROUCHING for the identified original source stance selector',
            'actual local-player !onGround as the explicit MC support adapter for native2E08 selector10 states0/2',
            'own NativePerkStats current socket investments and live stat effects'],
        hip_projection='native error radians→existing007E5690 tanf projection→original per-gun CUI; fixed screen origin unchanged',
        removed_for_all_owned_profiles='authored3-reference-pixel per-shot addition, including all5 fraction-independent owners',
        source_boundary=['No invented native kind2/C8 value or missing-interface multiplier1: the MC final accepted discharge period is the host binding.',
            'Native support classification includes slope/contact modes and hysteresis; MC actual onGround is an explicit host adapter, not a replay of that state machine.',
            'ADS optical follow and ADS geometry input remain on their existing path. This installation restores HIP core growth/recovery, not the entire native engine accuracy state.'],
        airborne=dict(owners=len(owners),native_predicate='703D90->CDC840:(physics+1E9 & FD)==0',
            source_route='unit80C2FE8F+490 / source+1208 ->80C30355 /80A5BD57 row5 ->2E08 selector10',
            sparse_base_rule='739360: raw absent stat returns0; preserve actual owned sockets and live effects',
            sparse_default_owners=sorted(inv for inv,p in owners.items() if p.get('supplemental_stats',{}).get('native_sparse_base_defaults'))),
        compiled=False,client_started=False,test_run=False)
    write(output,receipt);return receipt


def inspect_installed(resources,patterns=None,source_map=None):
    from source_owned_weapon_parts import source_root
    assets = Path(resources)/'assets/destiny2_gunpack'
    rows = []
    roots=read(source_map) if source_map is not None else {}
    pattern_inventory=({row['inventory_hash'] for row in read(Path(patterns)/'manifest.json')['weapons']}
                       if patterns is not None else set())
    identities=sorted({int(data['source_inventory_hash']) for path in (assets/'data/guns').glob('*.json')
                       if (data:=read(path)).get('source_inventory_hash')})
    for inventory in identities:
        root = Path(roots[str(inventory)]) if str(inventory) in roots else source_root(inventory)
        try:
            path=assets/'native'/f'weapon_{inventory}_inventory.json'
            if not path.is_file() and root is not None:path=root/'api_inventory.json'
            item=read(path)
            if 'hash' not in item:
                raise ValueError('Normalized owned inventory unavailable')
            if root is None:
                raise ValueError('Owned source root unavailable')
            override=patterns if inventory in pattern_inventory else None
            result=resolve(root,item,override)
            missing=any(row['status']!='decoded' for row in result['parameters'].values())
            rows.append(dict(status='source_parameters_partial' if missing else 'source_parameters_decoded', **result))
        except (ValueError, OSError, KeyError) as error:
            rows.append(dict(inventory_hash=int(inventory), status='unresolved', reason=str(error),
                             runtime_installed=False))
    return dict(kind='source_accuracy_bindings', game_started=False,
                runtime_installed=False, weapons=rows)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--resources', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--patterns',type=Path,help='Optional authenticated external source_inventory_pattern output')
    parser.add_argument('--source-map',type=Path,help='Optional inventory-to-external recovered source roots')
    parser.add_argument('--apply-shot-fraction-reductions',type=Path,
        help='Apply strictly proved TRUE own GunData facts from an existing decoded bindings JSON; no source extraction')
    args = parser.parse_args()
    if args.apply_shot_fraction_reductions:
        report=apply_shot_fraction_reductions(args.resources,args.apply_shot_fraction_reductions,args.output)
        print('proved own shot-fraction-independent angle',report['proved_owners'],'unproved',report['unproved_owners'],'runtime verified',False)
    else:
        report = inspect_installed(args.resources,args.patterns,args.source_map)
        write(args.output, report)
        print('source accuracy bindings', len(report['weapons']),
              'decoded', sum(r['status'] == 'source_parameters_decoded' for r in report['weapons']),
              'runtime installed', False)
