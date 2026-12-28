"""Current-source Thunderclap root Work5 audio for the accepted charge.

No VFX or native charge/release stage semantics are inferred by this export.
The caller reserves a new external research directory before running the tool.
"""
from __future__ import annotations
import argparse
import json
from pathlib import Path
import struct
from prepare_super_work6_audio import ASSETS, extract, export, pin, save, sha
from prepare_solar_grenade_field_owner import array, resource
from prepare_thermite_continuation import predicate
from source_fire_effects import sequence_nodes

PINS = {
    '80DE1204': '2dc5a323305e7cd297166b89ae1b5f5d98bb238a66961dc97028994aa115cf42',
    '80C30FFA': 'd08045173ff48b4a98efc80f02d013ea2bc1c7e7222d67c5b2438f6f2c6f7a00',
    '80C39361': '86b3554fa60a5ebcf39cef6c5cb86e1be5a4d807ffc69791228bfd423d7c2895',
}
PROFILE = 'native_skills/arc/skill_audio.json'


def publish(out):
    out = Path(out)
    raw = extract(sorted(PINS), out/'current-source',
                  'Thunderclap item, wrapper and its own root audio/action sequence')
    for tag, expected in PINS.items():
        if sha(raw/(tag+'.bin')) != expected:
            raise ValueError('Selected Thunderclap ownership changed: '+tag)
    wrapper = (raw/'80C30FFA.bin').read_bytes()
    if struct.unpack_from('<I', wrapper, 212)[0] != 0x80C39361:
        raise ValueError('Thunderclap wrapper no longer owns the selected sequence')
    blob = (raw/'80C39361.bin').read_bytes()
    nodes = sequence_nodes(blob)
    root, = [n for n in nodes if n['group']=='group' and n['index']==0]
    sound, = [n for n in nodes if n['group']=='work' and n['index']==5]
    action, = [n for n in nodes if n['group']=='work' and n['index']==6]
    if (root['parent'], root['start'], sound['parent'], sound['start'],
            sound['schema'], sound['offset'], action['schema'], action['offset']) != (
            -1, 0, 0, 0, '80806640', 18472, '8080334B', 18824):
        raise ValueError('Root Work5 / existing ABF6 action owner changed')
    at = root['offset']
    schedule = dict(kind=blob[at+28], repeat_count=blob[at+29],
        repeat_forever=bool(blob[at+30]), delay_duration=list(struct.unpack_from('<4f',blob,at+12)),
        predicates=[predicate(blob,at,field) for field in (48,56)])
    if schedule != dict(kind=1,repeat_count=0,repeat_forever=False,
                        delay_duration=[0.,0.,0.,0.],predicates=[None,None]):
        raise ValueError('Thunderclap root acquired an additional source gate')
    runtime = resource(blob,16)[1]
    bound = [f'{struct.unpack_from("<I",blob,struct.unpack_from("<Q",blob,p+8)[0]+32)[0]:08X}'
             for p in array(blob,runtime+0x100,48)]
    if bound[1:3] != ['E729F6E8','D16E1FA3']:
        raise ValueError('Actual Thunderclap Work6 bound-input names changed')
    spec = dict(works=[dict(inventory_hash=2708585279, sequence='80C39361', work=5,
        offset=18472, expected_sequence_sha256=PINS['80C39361'],
        phase='MC_thunderclap_charge', native_phase_binding_confirmed=False)],
        host_policy=dict(phase='Accepted Thunderclap charge action14. Port D7610F65 selects 80C39361. W5 and body action W6 share the immediate root; the committed release has a separate actor.',
            position='Actual MC caster world position; original route kind0 is retained.',
            parameters='E729F6E8 uses the actual viewer/owner relationship. D16E1FA3 is retained unresolved and omitted from playback: the complete exported event closure has no consumer for it. No zero/default is invented.',
            native_DSP_complete=False))
    save(out/'spec.json', spec)
    export(out/'spec.json', out/'export', PROFILE, 'native_skills.arc.skills.')
    profile = json.loads((ASSETS/PROFILE).read_text('utf8'))
    # Reject a future source graph that starts consuming the unresolved Work6 input.
    if 'D16E1FA3' in json.dumps(profile['sound_definitions']).upper():
        raise ValueError('Unresolved original Work6 input acquired a consumer')
    save(out/'ownership.json', dict(item=pin(raw/'80DE1204.bin'),
        wrapper=pin(raw/'80C30FFA.bin'), wrapper_member_offset=212,
        sequence=pin(raw/'80C39361.bin'), root=root, root_schedule=schedule,
        bound_keys=bound, sound=sound,
        existing_body_action=action, unresolved_unconsumed_parameter='D16E1FA3',
        profile=pin(ASSETS/PROFILE), MC_run=False, audible_acceptance=False))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    publish(parser.parse_args().out)
