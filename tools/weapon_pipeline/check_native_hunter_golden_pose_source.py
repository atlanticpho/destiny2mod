"""Golden TP reference from original selectors/controls, before MC hand fitting.

This deliberately does not read installed animation samples to derive the
reference.  Installed route metadata only identifies the admitted bank domain;
the own actor selector and raw FFB7 plan independently reproduce that domain.
No client is launched, and source actor aim/IK-cache inputs are not invented.
"""
import argparse
import hashlib
import json
import math
import struct
from pathlib import Path
import sys

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/weapon_pipeline'),
               str(ROOT/'tools/destiny_skill_assets/latest'),
               'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from scipy.spatial.transform import Rotation
from source_hunter_golden_export import GoldenExporter, DEFAULT, IMAGE, BOOTSTRAP, matrix
from source_super_route_composition import Routes
from source_activity_phase import phase_at_source_frame, clip_duration
from source_layer_driver import advance
from source_parameter_runtime import ParameterRuntime
from inspect_clips import inspect
from decode_action_selectors import fnv
from trace_player import resource, u32
from trace_action_graph import typed


def controls(exporter, row, frame, ads_frame=None, ads_weight=0):
    """Whole native ordered stack, rather than a completed standing delta."""
    raw = exporter.decoder.read_raw(row['source_clip'])
    layers = [dict(layer_id=0, weight=1., sources=[dict(clip=raw, frame=frame, weight=1.)])]
    progress = phase_at_source_frame(frame, raw, duration_scale=row['plan']['duration_scale'])
    trace = []
    for layer in sorted(row['plan']['layers'], key=lambda x: x['id']):
        source = exporter.decoder.read_raw(layer['source_clip'])
        if layer['id'] == 47:
            if (layer['source_clip'] != '80A8A724' or layer['weight_parameter'] != '1:15'
                    or layer['clock']['parameter'] != '1:19'):
                raise ValueError('Changed Golden original ADS selector')
            if ads_frame is None or ads_weight == 0:
                continue
            time, weight = float(ads_frame), float(ads_weight)
        else:
            if (layer['effective_weight'] != 1 or layer['clock']['mode'] != 2
                    or layer['clock']['parameter'] != '0:111'):
                raise ValueError('Unbound Golden primary layer')
            time = min(inspect(source, layer['source_clip'])['frames']-1,
                       advance(layer['clock'], 0, clip_duration(source), 0,
                               new=True, parameter=progress)*30)
            weight = 1.
        # These Golden sources have no auxiliary rows. Keep this explicit;
        # adding a new source job requires the whole source-stack target map.
        if exporter.vm.build(source, time):
            raise ValueError('Golden overlay now adds uncombined auxiliary jobs')
        layers.append(dict(layer_id=layer['id'], weight=weight,
                           sources=[dict(clip=source, frame=time, weight=1.)]))
        trace.append(dict(layer=layer['id'], source=layer['source_clip'],
                          source_frame=time, weight=weight))
    return exporter.vm.sample_stack(exporter.decoder.rig, layers)[0], trace


def native_pose(exporter, row, frame, ads_frame=None, ads_weight=0):
    value, trace = controls(exporter, row, frame, ads_frame, ads_weight)
    objects = exporter.decoder.vm.solve(value)[0]
    contacts, _ = exporter.contacts('super_375052468', row['source_clip'])
    return exporter.completed_pose(exporter.decoder.read_raw(row['source_clip']),
                                   frame, objects, contacts)[0], trace


def selected_rows():
    selected = json.loads((DEFAULT/'selection/golden-selected-routes.json').read_text())
    routes = Routes()
    result = {}
    for group in selected['ground']:
        if group['sex'] != 'male':
            continue
        rows = list(group['standing']) + [sample['normal'] for motion in group['motions']
                                         for sample in motion['samples']]
        for row in rows:
            # Re-run original current byte-identical bank/layer condition plan.
            plan = routes.plan(row['bank_row'], {int(k): v for k, v in group['context'].items()})
            if [x['source_clip'] for x in plan['layers']] != [x['source_clip'] for x in row['plan']['layers']]:
                raise ValueError('Original Golden selected source layers differ')
            result[row['bank_row']] = dict(row, plan=plan, stance=group['stance'])
    return selected, result, routes


def run(out):
    if not out.is_dir():
        raise ValueError('Use the already registered Golden research directory')
    exporter = GoldenExporter(DEFAULT/'activation-converted', IMAGE, BOOTSTRAP,
                              publish_contacts=False)
    selected, rows, routes = selected_rows()
    bones = ['b_spine_3', 'b_r_upperarm', 'b_r_forearm', 'b_r_hand',
             'b_l_upperarm', 'b_l_forearm', 'b_l_hand']
    points = []
    # Actual standing, crouch and all four compact movement directions.
    installed = json.loads((ROOT/'src/main/resources/assets/destiny2mod/guardian_ground_profiles.json').read_text())
    admitted = {}
    for profile in installed['profiles']:
        if profile['context'] not in ('golden_marksman', 'golden_marksman_crouch'):
            continue
        for row in [profile['standing']] + [c for m in profile['motion_sets'] for c in m['cycles']]:
            admitted[row['source_bank_row']] = row
    grip_raw = (DEFAULT/'held-components1/raw/80C2E042.bin').read_bytes()
    _, origin = resource(grip_raw, 24)
    sockets = {u32(grip_raw, p+40): (p, struct.unpack_from('<8f', grip_raw, p))
               for p in typed(grip_raw, origin+0xB8, 48, 0x808081A9)}
    grip = matrix(sockets[0x2E085C75][1])
    muzzle = np.asarray(sockets[0x60FECDD4][1][4:7])
    local_axis = muzzle - np.asarray(sockets[0x2E085C75][1][4:7])
    local_axis /= np.linalg.norm(local_axis)
    for bank in sorted(admitted):
        row = rows[bank]
        if not any(x['id'] == 47 for x in row['plan']['layers']):
            continue  # The sprint's separately owned ADC2 grid has no ADS layer.
        frames = inspect(exporter.decoder.read_raw(row['source_clip']), row['source_clip'])['frames']
        for source_frame in sorted(set([0., float((frames-1)//2), float(frames-1)])):
            for label, ads_frame, ads_weight in [('hip', None, 0.), ('ads_entry', 0., 1.), ('ads', 5., 1.)]:
                value, trace = native_pose(exporter, row, source_frame, ads_frame, ads_weight)
                locator = matrix(exporter.vm.compose_target(value[exporter.parent], exporter.locator))
                mesh = locator @ np.linalg.inv(grip)
                axis = mesh[:3, :3] @ local_axis
                axis /= np.linalg.norm(axis)
                tracks = exporter.tracks(value[None, ...], np.asarray([0.]), True)
                points.append(dict(bank=bank, route=row['plan']['route_index'], stance=row['stance'],
                    source=row['source_clip'], source_frame=source_frame, phase=label,
                    ADS_source_frame=ads_frame, ADS_layer_weight=ads_weight, ordered_layers=trace,
                    native_bones={name: dict(index=exporter.ids[fnv(name)],
                        quaternion_xyzw=value[exporter.ids[fnv(name)], :4].tolist(),
                        position_source=value[exporter.ids[fnv(name)], 4:7].tolist()) for name in bones},
                    native_locator_matrix=locator.tolist(), native_mesh_matrix=mesh.tolist(),
                    native_grip_to_muzzle_axis=axis.tolist(),
                    independent_MC_before_palm_fit={k: v[0][1:] for k, v in tracks.items()}))
    program = routes.program['parameters']
    keys = ('1:14','1:15','1:17','1:18','1:19','1:215')
    aim_inputs=[]
    for pitch in [-math.pi/3, 0., math.pi/3]:
        state=ParameterRuntime(dict(parameters={k:program[k] for k in keys}))
        # Native filter steady state; this is the explicit MC input adapter,
        # not recovered native actor input publication.
        for _ in range(240):
            state.begin(1/60,properties={'43A361CE':[1.,0.,0.,0.]},engine={10:[0.,pitch,0.,0.]})
            phase=state.read('1:19')[0];weight=state.read('1:15')[0]
        aim_inputs.append(dict(MC_pitch_radians=pitch, source_phase=phase, source_weight=weight,
            interpretation='Only ADS offset mask/clock; not a closed native gun look target'))
    rb=exporter.vm.rb
    indices=list(struct.unpack_from('<4h', exporter.decoder.rig,
        rb+0xD8+24+struct.unpack_from('<q',exporter.decoder.rig,rb+0xE0)[0]))
    report=dict(schema=1, actor=selected['actor'], category=selected['category'],
        source_version=selected['source_version'], original_byte_equivalence_checked=True,
        backend_image_sha256=exporter.decoder.native.sha256,
        independent_of_installed_animation_samples=True, points=points, input_reference=aim_inputs,
        external_targets=dict(rig='80C3AC72', chain_indices=indices,
            getter='17CAC0 returns control-owner+30', consumer='16E27CB copies row q/p; 16E2828 multiplies row+20',
            actual_writer='16E1E08..16E1E1E writes completed pose q/p; 16E1E53..16E1E57 writes request weight',
            policy='Known original IK/transition feedback cache, not evidence of an actor pitch writer',
            native_actor_look_target_writer_recovered=False),
        acceptance=dict(source_selection_and_before_fit_reference=True, MC_visual_acceptance=False,
            up_down_native_target='unresolved; no invented Euler pitch or external-row values'))
    target=out/'golden-original-pose-reference.json'
    target.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(output=str(target), references=len(points), bank_rows=sorted(admitted),
        bytes=target.stat().st_size, sha256=hashlib.sha256(target.read_bytes()).hexdigest())))


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    run(parser.parse_args().out)
