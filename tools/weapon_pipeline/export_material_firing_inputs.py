"""Export owned firing providers for a material consumer, independently of animation.

The output admits only the recovered barrel lifecycle, not any cross-object
namespace registration or material PS/VS. MC supplies accepted shots, held/release,
interruptions, aim and the current accepted interval; none is inferred by timeout.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
from pathlib import Path

from source_animation_providers import export as export_providers
from source_firing_lifecycle import source_provider_program
from source_motion import read, write, sha


def export(root, data, output):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    root, data, output = map(Path, (root, data, output))
    item = read(root / 'api_inventory.json')
    stats = read(data)['source_perk_stats']
    lifecycle = source_provider_program(root)
    providers = export_providers(root, stats)
    if not providers['java_ready'] or providers['blocked_slots'] or providers['required_native_conditions']:
        raise ValueError('Material firing lifecycle has unbound owned providers')
    trigger = lifecycle['trigger']
    if trigger['component'] != lifecycle['barrel_component'] or trigger['source_sha256'] != lifecycle['barrel_source_sha256']:
        raise ValueError('Material trigger / barrel ownership mismatch')
    if str(stats['source']['inventory_hash']) != str(item['hash']):
        raise ValueError('Material lifecycle belongs to another weapon')
    result = dict(schema=1, kind='native_material_firing_input', inventory_hash=item['hash'],
        source_channel='59E4FF8D', providers=providers, trigger=trigger,
        adapter=dict(held='explicit current local or synchronized remote input',
            accepted_shot='actual MC scheduler success, not pre-cancellation GunFireEvent',
            forced_stop='MC death, slot/instance/world change, reload, empty chamber and magazine',
            rate='current accepted inter-shot/inter-bolt interval; no RPM or animation-duration default',
            scope='current continuous MC aiming progress; source selects > 0.5',
            time='same monotonic effect clock as material consumer',
            shot_timeout_is_held=False),
        source_reference=dict(native_gates='SK2999 CBC8F0 / CD064B / CB43E0 / CB5E4D / CBF328',
            latest_resource_owned_providers=True, latest_executable_parity_verified=False,
            final_native_rate_modifiers_complete=False),
        render_object_registration_proved=False, material_program_admitted=False)
    # A current proof is attached only to the exact barrel it was resolved from.
    # Other source components keep their separate, narrower recovered ABI scope.
    proof=read(Path(__file__).parent/'profiles/weapon_firing_current.json')
    if trigger['source_sha256']==proof['barrel_component_sha256']:
        result['source_reference']=dict(current_native=proof,
            latest_resource_owned_providers=True,latest_executable_predicate_verified=True,
            full_native_scheduler_execution_verified=False,
            final_native_rate_modifiers_complete=False)
    if read(data).get('source_rocket_tracking'):
        result['adapter']['accepted_shot']='authoritative actual missile-bolt packet; trigger-level magazine spend is not counted again'
        result['adapter']['forced_stop']='death, instance/slot/world change and reload; MC empty magazine after volley spend does not interrupt the unfinished original minimum-shot gate'
        result['adapter']['rate']='current owned source_rocket_volley.interval_millis, applied to each actual scheduled bolt'
        result['adapter']['source_phase_not_pulse']=True
    write(output, result)
    return dict(inventory_hash=item['hash'], output=str(output.resolve()), sha256=sha(output.read_bytes()),
        source_component=providers['source']['component'], barrel_component=trigger['component'],
        providers=len(providers['providers']), source_held_inferred=False)


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('root', type=Path); p.add_argument('data', type=Path); p.add_argument('output', type=Path)
    args = p.parse_args(); print(export(args.root, args.data, args.output))
