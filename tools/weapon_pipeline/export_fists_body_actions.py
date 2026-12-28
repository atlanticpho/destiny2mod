"""Complete the installed Fists action clips through original body math.

Select inputs from the runtime binding table, never a parallel clip list. Output
is staged outside the production tree until every owned target and poison check
has passed. MC terrain/aim corrections remain explicit zero-weight inputs.
"""
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/weapon_pipeline'),
               str(ROOT/'tools/destiny_skill_assets/latest'),
               'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from current_pose_decoder import CurrentPoseDecoder
from current_body_motion import BodyVM
from source_hunter_golden_export import IMAGE, BOOTSTRAP
from source_sword_motion import retarget
from source_motion import skeleton_rows
from catalog_body_actions import EV
from trace_action_graph import typed
from trace_player import resource, u32

ASSETS = ROOT/'src/main/resources/assets/destiny2mod'
BINDINGS = ROOT/'src/main/resources/data/destiny2mod/guardian_native_sequence_actions.json'

def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))

def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')

def sha(value):
    return hashlib.sha256(value).hexdigest()

def run(out, probe, source_clip=None, rotation_error=None):
    out.mkdir(parents=True, exist_ok=True)
    bindings = read(BINDINGS)
    actions = {r['action']: r for r in bindings['actions']}
    owned = [actions[r['action']] for r in bindings['bindings'] if r['inventory_hash'] == 119041299]
    if source_clip is not None:
        owned = [row for row in owned if row['source_clip'] == source_clip]
        if not owned:
            raise ValueError('Source clip is not bound to this owner: '+source_clip)
    tags = {r['source_clip'] for r in owned} | {'80C3AC72', '80C3ABDE', '80C3ACBF'}
    inputs = {t: (EV/'raw'/(t+'.bin')).read_bytes() for t in tags}
    receipts = {}
    for manifest in sorted((EV/'raw').glob('extraction_*.json')):
        for row in read(manifest):
            tag = row.get('hash', '').upper()
            if tag in tags and row.get('status') == 'extracted' and row['sha256'] == sha(inputs[tag]):
                receipts[tag] = row
        if receipts.keys() == tags:
            break
    if receipts.keys() != tags:
        raise ValueError('Original extraction receipts absent: '+str(tags-receipts.keys()))
    receipt = out/'extraction_receipt.json'
    write(receipt, [receipts[t] for t in sorted(receipts)])
    decoder = CurrentPoseDecoder(EV/'raw', '80C3AC72', '80C3ABDE', receipt,
                                 image=IMAGE, frozen_bootstrap=BOOTSTRAP)
    vm = BodyVM(decoder)
    bones = skeleton_rows(decoder.skeleton)
    sockets = inputs['80C3ACBF']
    kind, origin = resource(sockets, 24)
    if kind != 0x8080819D:
        raise ValueError('Original body socket type changed')
    body_targets = {u32(sockets, at+40): (np.array(struct.unpack_from('<8f', sockets, at), dtype='<f4'),
                    u32(sockets, at+36)) for at in typed(sockets, origin+0xB8, 48, 0x808081A9)}
    report = dict(schema=1, inputs={t: sha(b) for t, b in inputs.items()},
                  image_sha256=decoder.native.sha256, binding_sha256=sha(BINDINGS.read_bytes()),
                  tool_sha256=sha(Path(__file__).read_bytes()), clips=[], probe=probe,
                  client_verified=False, visual_acceptance=False,
                  mc_adapter='Original action compositor, primary and auxiliary math; MC external terrain/aim weights zero; unarmed body, no preserved weapon bone')
    for action in owned:
        tag = action['source_clip']; raw = decoder.read_raw(tag)
        if raw[0x181] != 0:
            raise ValueError('Additive action requires a separately recovered live base: '+tag)
        frames = struct.unpack_from('<H', raw, 0x140)[0]
        times = [0., (frames-1)/2, float(frames-1)] if probe else np.arange(2*frames-1)/2
        completed = []; checks = []; max_delta = 0.; samples = {}
        def evaluate(time):
            nonlocal max_delta
            time = float(time)
            if time in samples:
                return samples[time]
            outputs = []
            for poison in ([0xA5, 0x5A] if time in (0., (frames-1)/2, float(frames-1)) else [0xA5]):
                controls, composition = vm.sample(raw, decoder.rig, float(time), poison=poison)
                primary, _ = decoder.vm.solve(controls, poison=poison)
                targets = {}
                for row in vm.build(raw, float(time)):
                    parent, space, flags, key = struct.unpack_from('<hBBI', row, 16)
                    if space != 0 or key not in body_targets:
                        raise ValueError(f'{tag} has unresolved physical target {space}:{key:08X}')
                    local, bone = body_targets[key]
                    targets[(space, key)] = (vm.compose_target(primary[bone], local), bone)
                pose, auxiliary = vm.solve(raw, float(time), primary, targets, poison=poison,
                                           preserve_bone=-1, first_person=False)
                outputs.append(pose)
                max_delta = max(max_delta, float(np.max(np.abs(pose-primary))))
            if len(outputs) == 2:
                if outputs[0].tobytes() != outputs[1].tobytes():
                    raise ValueError('Original completed pose depends on stack poison: '+tag)
                checks.append(dict(frame=float(time), composition=composition, auxiliary=auxiliary,
                                   pose_sha256=sha(outputs[0].tobytes()), poison_independent=True))
            samples[time] = outputs[0]
            return outputs[0]
        sampling = None
        if rotation_error is not None:
            if probe or not 0 < rotation_error <= 1:
                raise ValueError('Adaptive full export requires an angular tolerance in (0,1] degrees')
            from scipy.spatial.transform import Rotation
            # Bound the exported MC interpolant against completed native poses,
            # including the auxiliary solve. A fixed half-frame grid misses
            # rapid elbow/shoulder turns even when its end poses are exact.
            pending = list(zip(times[:-1], times[1:])); accepted = []
            keys = set(float(t) for t in times)
            while pending:
                a, b = pending.pop(); middle = (a+b)*.5
                test_times = np.array([a, middle, b])
                test = retarget(np.asarray([evaluate(t) for t in test_times]), bones, test_times*20/30)
                angular = 0.; positional = 0.
                for channel, rows in test.items():
                    values = np.asarray(rows)[:, 1:]
                    interpolated = (values[0]+values[2])*.5
                    if channel.endswith(('.rotation', '.joint_rotation')):
                        expected = Rotation.from_euler('xyz', values[1], degrees=True)
                        actual = Rotation.from_euler('xyz', interpolated, degrees=True)
                        angular = max(angular, float(np.rad2deg((actual.inv()*expected).magnitude())))
                    elif channel.endswith('.position'):
                        positional = max(positional, float(np.linalg.norm(interpolated-values[1])))
                if angular > rotation_error or positional > .01:
                    if b-a < 1/65536:
                        raise ValueError('Native discontinuity needs an explicit step contract; do not smooth it: '+tag)
                    keys.add(middle); pending.extend(((a,middle),(middle,b)))
                else:
                    accepted.append(dict(start=float(a),end=float(b),angular_error_degrees=angular,position_error_pixels=positional))
            times = np.array(sorted(keys))
            sampling = dict(method='adaptive_completed_native_midpoints',angular_tolerance_degrees=rotation_error,
                            position_tolerance_pixels=.01,intervals=sorted(accepted,key=lambda x:x['start']),
                            native_evaluations=len(samples),MC_interpolation='linear Euler and position; original solved sample values')
        completed = [evaluate(time) for time in times]
        item = dict(action=action['action'], clip=action['clip'], source_clip=tag,
                    source_sha256=sha(raw), samples=len(times), max_auxiliary_component_delta=max_delta,
                    checks=checks, sampling=sampling)
        if not probe:
            old = read(ASSETS/'guardian_animations'/(action['clip']+'.json'))
            tracks = retarget(np.asarray(completed), bones, np.asarray(times)*20/30)
            result = dict(old, tracks=tracks, source_composition=True, native_auxiliary_math=True,
                          auxiliary_streams_included=True, condition='original_composed_body_MC_external_targets',
                          source_composition_proof=dict(path=str(out/'result.json'), source_image_sha256=decoder.native.sha256),
                          source_pose_sha256=sha(np.asarray(completed).tobytes()))
            if sampling is not None:
                result['source_sampling'] = {k:v for k,v in sampling.items() if k != 'intervals'}
            # Keep original source-coverage fields as historical primary-codec
            # facts; they do not describe the completed rig/auxiliary output.
            result.pop('partial_body_reference_policy', None)
            result.pop('source_scope_warning', None)
            result['completed_body_coverage'] = dict(rig_nodes=decoder.count,
                unencoded_controls='original compositor owned rig defaults',
                auxiliary_targets='actual source body sockets', external_terrain_aim_weights=0)
            path = out/'guardian_animations'/(action['clip']+'.json')
            write(path, result)
            item['output_sha256'] = sha(path.read_bytes())
            item['previous_sha256'] = sha((ASSETS/'guardian_animations'/(action['clip']+'.json')).read_bytes())
        report['clips'].append(item)
        write(out/'result.json', report)
        print(json.dumps(dict(tag=tag, samples=len(times), auxiliary_delta=max_delta,
                              requests=[c['auxiliary']['requests'] for c in checks])), flush=True)
    report['complete'] = True
    write(out/'result.json', report)

def install(out):
    report = read(out/'result.json')
    if not report.get('complete') or report['probe']:
        raise ValueError('Only a completed full export can be installed')
    if sha(BINDINGS.read_bytes()) != report['binding_sha256']:
        raise ValueError('Runtime action bindings changed during export')
    bindings = read(BINDINGS)
    actions = {r['action']: r for r in bindings['actions']}
    prepared = []
    for row in report['clips']:
        staged = out/'guardian_animations'/(row['clip']+'.json')
        target = ASSETS/'guardian_animations'/staged.name
        if sha(staged.read_bytes()) != row['output_sha256'] or sha(target.read_bytes()) != row['previous_sha256']:
            raise ValueError('Staged or production action changed: '+row['clip'])
        value = read(staged)
        old = read(target)
        # This is an unarmed body action. The shared retarget also emits held
        # weapon locator tracks; those are not part of this runtime contract.
        if set(value['tracks']) - set(old['tracks']) != {'weapon.rotation', 'weapon.position'}:
            raise ValueError('Unexpected retarget channel change')
        value['tracks'] = {k: value['tracks'][k] for k in old['tracks']}
        value['source_composition_proof']['sha256'] = sha((out/'result.json').read_bytes())
        prepared.append((target, value, row))
    installed = []
    for target, value, row in prepared:
        write(target, value)
        actions[row['action']]['source_runtime_sha256'] = sha(target.read_bytes())
        installed.append(dict(path=str(target), source_clip=row['source_clip'],
                              sha256=sha(target.read_bytes()), previous_sha256=row['previous_sha256']))
    # Follow declared pose consumers, preserving each item's own selector and
    # identity. A shared native action must not leave its item-specific copy on
    # an older sample grid after the source owner is re-exported.
    replacements = {target.stem: (target, value, row) for target, value, row in prepared}
    for consumer in sorted((ASSETS/'guardian_animations').glob('*.json')):
        value = read(consumer)
        reuse = value.get('completed_pose_reuse', {})
        selected = replacements.get(reuse.get('source_runtime_clip'))
        if selected is None:
            continue
        target, source, row = selected
        if value['source_clip'] != source['source_clip'] or value['source_action_key'] != source['source_action_key']:
            raise ValueError('Declared pose consumer has a different native action: '+str(consumer))
        previous = sha(consumer.read_bytes())
        value['tracks'] = source['tracks']
        for key in ('source_sampling', 'source_composition_proof', 'source_pose_sha256', 'completed_body_coverage'):
            if key in source:
                value[key] = source[key]
        reuse['source_runtime_sha256'] = sha(target.read_bytes())
        write(consumer, value)
        installed.append(dict(path=str(consumer), source_clip=row['source_clip'],
                              sha256=sha(consumer.read_bytes()), previous_sha256=previous))
    write(BINDINGS, bindings)
    write(out/'installation.json', dict(files=installed, binding_sha256=sha(BINDINGS.read_bytes()),
          export_sha256=sha((out/'result.json').read_bytes()), installer_sha256=sha(Path(__file__).read_bytes())))
    print('Installed', len(installed), 'completed native body actions; no client acceptance claimed')

if __name__ == '__main__':
    p = argparse.ArgumentParser()
    p.add_argument('--out', type=Path, required=True)
    p.add_argument('--probe', action='store_true')
    p.add_argument('--install', action='store_true')
    p.add_argument('--source-clip', help='Restrict conversion to an actually bound source clip')
    p.add_argument('--rotation-error', type=float, help='Adapt native sample spacing to this angular tolerance in degrees')
    a = p.parse_args()
    install(a.out) if a.install else run(a.out, a.probe, a.source_clip, a.rotation_error)
