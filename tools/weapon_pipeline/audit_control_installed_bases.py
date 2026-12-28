"""Compare installed view endpoints with the unrounded native mapped branches.

This separates existing export rounding/holding adaptations from the control
composition correction; it does not interpret a visible discrepancy as a
permitted adaptation without recording the affected bone and channel.
"""
import argparse
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation, Slerp
from source_motion import read, write


def sample(channel, kind, seconds):
    if not isinstance(channel, dict):
        return Rotation.from_euler('xyz', channel, degrees=True) if kind == 'rotation' else np.asarray(channel, float)
    entries = sorted((float(t), value) for t, value in channel.items())
    times = np.asarray([t for t, _ in entries]); data = np.asarray([v for _, v in entries], float)
    if kind == 'rotation':
        rotations = Rotation.from_euler('xyz', data, degrees=True)
        return rotations[0] if len(times) == 1 else Slerp(times, rotations)(np.clip(seconds, times[0], times[-1]))
    return np.asarray([np.interp(seconds, times, data[:, i]) for i in range(3)])


def run(summary, output):
    rows = []
    for entry in read(summary)['weapons']:
        fixture = read(entry['fixture']); weapon = fixture['weapon']
        animations = read(Path('src/main/resources/assets/destiny2_gunpack/animations') / (weapon + '.animation.json'))['animations']
        maximum_position = maximum_component = maximum_rotation = 0.; worst = None; checked = set(); count = 0
        for case in fixture['cases']:
            if case['scope'] not in (0., 1.): continue
            identity = (case['phase'], case['scope'])
            if identity in checked: continue
            checked.add(identity)
            clip = fixture['hip_clip'] if case['scope'] == 0 else fixture['ads_clip']
            animation = animations['native.' + clip.lower()]
            for name, bone in case['bones'].items():
                installed = animation['bones'][name]
                values = {k: sample(installed[k], k, case['phase'] * animation['animation_length'])
                          for k in ('position', 'rotation', 'scale')}
                expected = np.asarray(bone['current_channels'][0]) * 16
                position = float(np.linalg.norm(values['position'] - expected))
                component = float(np.max(np.abs(values['position'] - expected)))
                rotation = float(np.degrees((values['rotation'].inv() * Rotation.from_quat(bone['current_channels'][1])).magnitude()))
                if position > maximum_position:
                    maximum_position = position
                    worst = dict(clip=clip, bone=name, phase=case['phase'], original_unrounded=expected.tolist(), installed=values['position'].tolist())
                maximum_component = max(maximum_component, component); maximum_rotation = max(maximum_rotation, rotation); count += 1
        rows.append(dict(weapon=weapon, compared_bones=count, maximum_position_model_units=maximum_position,
                         maximum_position_component_model_units=maximum_component,
                         maximum_rotation_degrees=maximum_rotation, worst_position=worst))
    result = dict(weapons=rows, installed_to_source_is_distinct_from_control_composition=True,
                  compared_phases=[0, .5, 1], views=['HIP', 'ADS'])
    write(output, result)
    print(len(rows), max(r['maximum_position_component_model_units'] for r in rows),
          max(r['maximum_rotation_degrees'] for r in rows))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(); parser.add_argument('summary'); parser.add_argument('output')
    args = parser.parse_args(); run(args.summary, args.output)
