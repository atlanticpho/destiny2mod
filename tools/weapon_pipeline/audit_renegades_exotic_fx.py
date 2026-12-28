"""Check source-derived assets against an actual packaged client audio receipt.

OpenAL channel playback is distinct from human listening or remote-player QA.
The original emitter, mixer DSP and unresolved native FX remain explicit gaps.
"""
import argparse
import hashlib
import json
import math
from pathlib import Path

from source_motion import read, write


def digest(path):
    with path.open('rb') as stream:
        return hashlib.file_digest(stream, 'sha256').hexdigest()


def audit(frozen, client, output):
    import numpy as np
    import soundfile as sf
    frozen, client, output = map(Path, (frozen, client, output))
    if output.exists():
        raise ValueError('Preserve the previous audit receipt')
    resources = frozen / 'resources/main/assets'
    profiles = sorted((resources / 'destiny2_gunpack/native').glob('weapon_*_exotic_audio.json'))
    assert len(profiles) == 14
    sounds = read(resources / 'destiny2_shared/sounds.json')
    receipt = read(client / 'renegades-client-receipt.json')
    launch = read(client / 'packaged-launch-receipt.json')
    lifecycle = read(client / 'exotic-fx-lifecycle.json')
    environment = read(client / 'exotic-fx-environment.json')
    reload = read(client / 'exotic-fx-resource-reload.json')
    assert all(reload[k] == 0 for k in ('sessions', 'loops', 'stopped_channels_pending'))
    assert environment['continuous_burst_accepted_shots'] == 10 and environment['no_mid_burst_tails'] is True
    assert len(receipt['actual_registered_weapons']) == 14
    assert launch['frozen_main_on_classpath'] is False
    assert 'destiny2mod-1.0.0.jar' in receipt['main_code_source']
    assert launch['sha256'] == digest(client / 'mods/destiny2mod-1.0.0.jar')
    assert all(lifecycle[k] == 0 for k in ('sessions', 'loops', 'stopped_channels_pending'))
    assert lifecycle['stopped_channels_released'] > 0
    assert receipt['secondary_energy_draws'] > 0
    expected, roles, files = set(), [], {}
    for path in profiles:
        profile = read(path)
        assert profile['native_producers_recovered'] is False
        for key, source in profile['files'].items():
            target = resources / 'destiny2_shared/sounds/by_content' / (key + '.ogg')
            assert digest(target) == source['sha256']
            if key not in files:
                pcm, rate = sf.read(target, always_2d=True)
                assert np.isfinite(pcm).all() and np.max(np.abs(pcm)) > 0
                assert pcm.shape[1] == source['channels']
                assert abs(len(pcm) / rate - source['duration']) < .002
                files[key] = dict(sha256=source['sha256'], source=source['source'],
                                  source_sha256=source['source_sha256'], channels=pcm.shape[1],
                                  seconds=len(pcm)/rate, peak=float(np.max(np.abs(pcm))))
        for role, data in profile['roles'].items():
            assert data['owned_nodes'] and data['binding']['event_selection_verified']
            for view, phases in data['views'].items():
                for phase, voices in phases.items():
                    for voice in voices:
                        entries = sounds[voice['event'].split(':', 1)[1]]['sounds']
                        assert entries
                        for entry in entries:
                            assert all(math.isfinite(entry[k]) and entry[k] > 0 for k in ('volume', 'pitch'))
                            target = resources / 'destiny2_shared/sounds' / (entry['name'].split(':', 1)[1]+'.ogg')
                            assert target.is_file()
                    if view == 'local' and voices:
                        key = f"{profile['inventory_hash']}:{role}:{phase}"
                        expected.add(key)
                        assert lifecycle['openal_playing'].get(key, 0) > 0, 'No actual OpenAL playback: '+key
            roles.append(dict(weapon=profile['inventory_hash'], role=role, sound=data['sound'],
                              bank=data['bank'], owned_nodes=len(data['owned_nodes'])))
    assert len(roles) == 22
    assert sum(r['role'] == 'overheat' for r in roles) == 12
    for environment_name in ('inside', 'outside'):
        assert environment['openal_playing'].get('4284533075:firing_'+environment_name+':exit', 0) > 0
    secondary = read(resources / 'destiny2_gunpack/native/weapon_3049715579_secondary_energy.json')
    assert {layer['kind'] for layer in secondary['layers']} == {'glow', 'filament'}
    for layer in secondary['layers']:
        assert len(layer['frames']) == len(layer['rows']) == len(layer['sizes']) == 32
        for texture, row in zip(layer['frames'], layer['rows']):
            namespace, name = texture.split(':', 1)
            assert digest(resources / namespace / name) == row['sha256']
    log = (client / 'console.log').read_text(encoding='utf8', errors='replace')
    assert 'RENEGADES_EXOTIC_FX_LIFECYCLE_PASS' in log
    assert 'RENEGADES_EXOTIC_FX_RELOAD_PASS' in log
    assert 'AssertionError' not in log
    assert not any(s in log for s in ('Owned exotic audio failed', 'Praxic secondary particle failed',
                                       'Failed to load sound', 'Unable to play unknown soundEvent: destiny2_shared:renegades_exotic'))
    result = dict(schema=1, jar_sha256=launch['sha256'], client=str(client.resolve()),
                  frozen=str(frozen.resolve()), frozen_manifest_sha256=digest(frozen/'manifest.json'),
                  test_source_sha256=launch['test_source_sha256'],
                  client_receipt_sha256=digest(client/'renegades-client-receipt.json'),
                  lifecycle_sha256=digest(client/'exotic-fx-lifecycle.json'),
                  environment_sha256=digest(client/'exotic-fx-environment.json'),
                  resource_reload_sha256=digest(client/'exotic-fx-resource-reload.json'),
                  unique_ogg_files=len(files), source_roles=roles, audio_files=files,
                  actual_local_roles=sorted(expected), openal_playing=lifecycle['openal_playing'],
                  stopped_channels_released=lifecycle['stopped_channels_released'],
                  secondary_draws=receipt['secondary_energy_draws'], secondary=secondary,
                  verified='Actual packaged MC client, OpenAL playing state, stow channel release, inside/outside geometry selection, secondary draw calls; image review recorded separately',
                  not_verified=['Human listening and loudness acceptance', 'Remote-player playback',
                                'Complete native emitter scheduler, Wwise DSP/RTPC and randomized seek',
                                'Luzaku healing/threadling/nest native visuals, Praxic reflection and remaining combat audio',
                                'Remaining secondary weapon materials and Heirloom impact layers'])
    write(output, result)
    print(json.dumps(dict(roles=len(roles), local_roles=len(expected), files=len(files),
                         secondary_draws=receipt['secondary_energy_draws'], output=str(output))))


if __name__ == '__main__':
    parser = argparse.ArgumentParser()
    parser.add_argument('frozen'); parser.add_argument('client'); parser.add_argument('output')
    args = parser.parse_args()
    audit(args.frozen, args.client, args.output)
