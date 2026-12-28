"""Compile either admitted Solar sprint aim layer as a complete-pose grid.

Every point executes the current original compositor, rig and auxiliary/IK
before the established MC retarget. Intermediate completed output blending is
an explicit MC adapter, not an assertion of nonlinear native IK equivalence.
Only HOS1467/960 and Maul1503/985 are accepted. Each invocation converts one
owned route; it never regenerates the other super's accepted source output.
"""
import argparse
import copy
import hashlib
import json
import math
from pathlib import Path
import struct
import sys

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/weapon_pipeline'),
               str(ROOT/'tools/destiny_skill_assets/latest')]
import numpy as np
from catalog_body_actions import ASSETS, EV, read, write
from export_catalog_body_actions import Exporter
from source_super_route_composition import Routes
from source_activity_phase import phase_at_source_frame, clip_duration
from source_layer_driver import advance
from current_pose_space import sample as pose_space_sample, authored_mode
from inspect_clips import inspect
from trace_action_graph import typed

CLIP = 'super_layered/solar_2747500761_row_1467'
SPECS = {
    2747500761: dict(bank=1467,route=960,primary='80A8AA60',aim='80A8A82F',node=102688,
                    handle=658,layers=[(10,'80A8A8CD')]),
    2747500760: dict(bank=1503,route=985,primary='80A8AA56',aim='80A8ADC2',node=102456,
                    handle=656,layers=[(10,'80A8A9CA'),(13,'80A8A9C9')]),
}


def bind_dynamic(row, dynamic):
    row['dynamic_aim'] = dynamic
    for layer in row['secondary_layers']:
        if layer.get('node_offset')==dynamic.get('source_node_offset',102688):
            layer['source_clip']=dynamic['aim_clip']
            if 'source_handle' in dynamic:layer['source_handle']=dynamic['source_handle']
            layer['source_sha256']=dynamic['source_sha256']
            layer['status']='current_native_pose_space_dynamic_aim_bound'
            layer['input_boundary']='Actual MC view-history adapter supplies1:60; original1:61/filter/clamp and complete source-output grid are consumed at runtime.'
            layer['runtime_grid_resource']=dynamic['resource']
            for stale in ('original_mode_result','mode_reader','consumer_gate'):
                layer.pop(stale,None)
    row['remaining_inputs']=[item for item in row['remaining_inputs']
        if not (item.get('kind')=='pose_space_vector' and item.get('parameter')=='1:61')]
    row['runtime_inputs_bound']=not row['remaining_inputs']
    row['complete_source_route']=row['route_layers_recovered'] and not row['remaining_inputs']


def export(source, out, image, bootstrap, install=False, inventory=2747500761):
    source, out = Path(source), Path(out)
    out.mkdir(parents=True, exist_ok=True)
    spec=SPECS[inventory];clip=f'super_layered/solar_{inventory}_row_{spec["bank"]}'
    current = read(ASSETS/'guardian_super_motion_routes.json')
    old = read(ASSETS/'guardian_animations'/(clip+'.json'))
    route = copy.deepcopy(current['clips'][clip])
    if route['bank_row'] != spec['bank'] or route['route_index'] != spec['route'] or route['source_clip'] != spec['primary']:
        raise ValueError('Solar sprint source route differs')
    plan = old['source_route']
    routes=Routes()
    if plan['layer_table_sha256'] != hashlib.sha256(routes.table).hexdigest():
        raise ValueError('Solar source layer table changed')
    layers = plan['layers']
    if [(l['id'],l['source_clip']) for l in layers]!=spec['layers']:
        raise ValueError('Solar source primary layer route differs')
    secondary = next(s for s in plan['secondary_layers'] if s['node_offset']==spec['node'])
    handle=routes.secondary_clip(spec['handle'])
    if (secondary['id'] != 32 or secondary['literal_weight'] != 1
        or secondary['pool_rows']!=[dict(bank_row=spec['handle'],weight=1.0)]
        or handle['clip']!=spec['aim']):
        raise ValueError('Solar source aim secondary differs')
    exporter = Exporter(source, image, bootstrap, publish_contacts=False)
    def owned_raw(tag):
        if tag in exporter.decoder.rows:return exporter.decoder.read_raw(tag)
        receipts=[r for r in read(EV/'raw/extraction_20261010T043211187.json')
                  if r.get('hash')==tag and r.get('status')=='extracted']
        if len(receipts)!=1:raise ValueError('Missing authenticated original animation '+tag)
        receipt=receipts[0];raw=(EV/'raw'/(tag+'.bin')).read_bytes()
        if (receipt['class']!='80808BE0' or receipt['source_version']!='245048.26.10.05.2202.v500_live.main'
            or hashlib.sha256(raw).hexdigest()!=receipt['sha256']):
            raise ValueError('Changed authenticated original animation '+tag)
        return raw
    primary = exporter.decoder.read_raw(route['source_clip'])
    overlays={l['source_clip']:owned_raw(l['source_clip']) for l in layers}
    aim = owned_raw(spec['aim'])
    if any(hashlib.sha256(overlays[l['source_clip']]).hexdigest()!=l['source_sha256'] for l in layers) or authored_mode(aim) != 1:
        raise ValueError('Solar unchanged source layer identity differs')
    header = inspect(primary, route['source_clip'])
    if header['frames'] != 17:
        raise ValueError('HOS sprint primary source frame domain differs')
    at = 0x50 + struct.unpack_from('<q', aim, 0x50)[0]
    xy = [struct.unpack_from('<2f', aim, at) for at in typed(aim, at, 8, 0x80808B3F)]
    axis = [p[0] for p in xy]
    if len(axis) != 5 or axis[2] != 0 or any(y != 0 for x, y in xy) or axis != sorted(set(axis)):
        raise ValueError('HOS source one-dimensional coordinate domain differs')
    selected = [pose_space_sample(exporter.vm, aim, p) for p in xy]
    for i, result in enumerate(selected):
        if result['samples'] != [dict(frame=i, weight=1.0)]:
            raise ValueError('Original authored coordinate does not select its own frame')
    midpoint_proofs = []
    for i in range(len(axis)-1):
        x = (axis[i] + axis[i+1]) / 2
        result = pose_space_sample(exporter.vm, aim, [x, 0.0])
        weights = {s['frame']: s['weight'] for s in result['samples']}
        if set(weights) != {i, i+1} or any(abs(v-.5) > 1e-6 for v in weights.values()):
            raise ValueError('Original pose-space interpolation is not the admitted linear interval')
        midpoint_proofs.append(result)
    contacts, contact_proof = exporter.contacts('super_'+str(inventory), old['source_base'])
    poses = [[] for _ in axis]
    for frame in range(header['frames']):
        controls = exporter.vm.sample(primary, exporter.decoder.rig, float(frame))[0]
        phase = phase_at_source_frame(float(frame), primary, duration_scale=plan['duration_scale'])
        for layer in sorted(layers, key=lambda row: row['id']):
            overlay=overlays[layer['source_clip']]
            if layer['effective_weight'] != 1 or layer['clock']['mode'] != 2 or layer['clock']['parameter'] != '0:111':
                raise ValueError('HOS source layer weight or clock differs')
            source_frame = min(inspect(overlay, layer['source_clip'])['frames']-1,
                advance(layer['clock'], 0, clip_duration(overlay), 0, new=True, parameter=phase)*30)
            if exporter.vm.build(overlay, source_frame):
                raise ValueError('HOS primary overlay gained auxiliary requests')
            controls = exporter.vm.sample(overlay, exporter.decoder.rig, source_frame,
                initial=controls, weight=1.0)[0]
        for i, selection in enumerate(selected):
            if any(exporter.vm.build(aim, sample['frame']) for sample in selection['samples']):
                raise ValueError('HOS aim layer gained auxiliary requests')
            combined = exporter.vm.sample_weighted(aim, exporter.decoder.rig, selection['samples'],
                initial=controls, weight=1.0)[0]
            objects = exporter.decoder.vm.solve(combined)[0]
            completed = exporter.completed_pose(primary, float(frame), objects, contacts)[0]
            poses[i].append(completed)
        print('SOLAR_AIM_COMPLETE_SOURCE_FRAME', inventory, frame, '/', header['frames']-1, flush=True)
    times = np.arange(header['frames'])*20/30
    tracks = [exporter.tracks(np.asarray(p), times, True) for p in poses]
    channels = list(old['tracks'])
    if any(set(tracks[i]) != set(channels) for i in range(len(axis))):
        raise ValueError('HOS source output channels differ')
    differences = []
    for channel in channels:
        a, b = np.asarray(tracks[2][channel]), np.asarray(old['tracks'][channel])
        if a.shape != b.shape:
            raise ValueError('HOS neutral output frame shape differs')
        error = np.abs(a-b)
        if error.max() != 0:
            differences.append(dict(channel=channel, maximum_absolute_difference=float(error.max())))
    neutral_max = max((v['maximum_absolute_difference'] for v in differences), default=0.0)
    write(out/'neutral-comparison.json', dict(bitwise_json_numbers_equal=not differences,
        maximum_absolute_difference=neutral_max, differences=differences,
        source=f'installed row{spec["bank"]} compared with its actual handle-selected aim-zero complete stack'))
    if differences and inventory==2747500761:
        raise ValueError('Neutral complete source output changed; preserve the old route and report, do not fit or overwrite')
    # Time-major, coordinate-major, channel-major, xyz. Static metadata remains
    # in the manifest, never evaluated as a changing native property.
    values = np.empty((len(times), len(axis), len(channels), 3), dtype='<f4')
    for i in range(len(axis)):
        for c, channel in enumerate(channels):
            values[:, i, c, :] = np.asarray(tracks[i][channel])[:, 1:]
    if not np.isfinite(values).all():
        raise ValueError('Nonfinite completed HOS output')
    payload = values.tobytes(); digest = hashlib.sha256(payload).hexdigest()
    relative = 'native/super_motion/'+digest+'.bin'
    target = out/relative; target.parent.mkdir(parents=True, exist_ok=True); target.write_bytes(payload)
    params = Routes().program['parameters']
    dynamic = dict(schema=1, kind='completed_solar_aim_grid', inventory_hash=inventory,
        bank_row=spec['bank'], route_index=spec['route'], primary_clip=spec['primary'], aim_clip=spec['aim'],
        source_node_offset=spec['node'],source_handle=handle,
        primary_source_sha256=hashlib.sha256(primary).hexdigest(),
        primary_layer_source_sha256=hashlib.sha256(overlays[layers[0]['source_clip']]).hexdigest(),
        primary_layer_sources=[dict(id=l['id'],clip=l['source_clip'],sha256=l['source_sha256']) for l in layers],
        source_sha256=hashlib.sha256(aim).hexdigest(), resource='destiny2mod:'+relative,
        sha256=digest, points=85, time_ticks=[row[0] for row in old['tracks'][channels[0]]], aim_coordinates=axis,
        channels=channels, neutral_index=2,
        parameter_program=dict(parameters={key:params[key] for key in ('1:60','1:61')}),
        complete_source_stack_before_rig_aux_ik=True,
        neutral_matches_installed_source_exactly=not differences,
        corrected_secondary_handle=inventory==2747500760,
        previous_wrong_secondary_clip='80A8A62A' if inventory==2747500760 else None,
        neutral_source_correction_maximum=neutral_max,
        source_layer_order=[l['id']for l in layers]+[32],
        source_clamp=[axis[0],axis[-1],0.0,0.0],
        original_coordinate_sampling='003E0870 mode1; authored knots and each interval midpoint validated',
        mc_input_adapter='Actual per-player view direction angular history in seconds; original division10, XY swap and filter.',
        mc_output_adapter='Linear time sampling and quaternion/position blending between completed original output knots; nonlinear IK is not rerun at intermediate coordinates.',
        source_socket=contact_proof, client_verified=False)
    new = copy.deepcopy(current)
    bind_dynamic(new['clips'][clip],dynamic)
    neutral=copy.deepcopy(old);neutral['tracks']=tracks[2]
    neutral['source_route']=copy.deepcopy(plan)
    source_layer=next(s for s in neutral['source_route']['secondary_layers'] if s['node_offset']==spec['node'])
    source_layer.update(source_clip=spec['aim'],source_handle=handle,source_sha256=dynamic['source_sha256'],
        status='current_native_pose_space_sampled_neutral_source',samples=selected[2]['samples'],current_sampler=selected[2],
        coordinate_ranges=[axis[0],axis[-1],0.,0.],input_boundary='Neutral original vector query-miss sample; runtime actual view-history is supplied by the completed dynamic grid.')
    for stale in ('original_mode_result','mode_reader','consumer_gate'):source_layer.pop(stale,None)
    write(out/'neutral-source-clip.json',neutral)
    write(out/'guardian_super_motion_routes.json', new)
    write(out/'conversion-receipt.json', dict(selected_clip=clip, source_points=85,
        payload_bytes=len(payload), payload_sha256=digest,
        unchanged_neutral_slice=not differences, neutral_differences=differences,
        restored_secondary_handle=handle,corrected_secondary_handle=inventory==2747500760,
        original_sampler_knots=selected, original_sampler_midpoints=midpoint_proofs,
        source_provenance=exporter.decoder.provenance, installed=install,
        only_selected_route_changed=True, unrelated_27_routes_preserved=True,
        maul_action_and_hold_resources_modified=False, compilation_run=False, client_launched=False))
    if install:
        destination = ASSETS/relative; destination.parent.mkdir(parents=True, exist_ok=True); destination.write_bytes(payload)
        # Preserve unrelated concurrently edited manifest fields.
        latest = read(ASSETS/'guardian_super_motion_routes.json')
        if latest['clips'][clip] != current['clips'][clip]:
            raise ValueError('Selected source route changed while converting')
        bind_dynamic(latest['clips'][clip],dynamic)
        write(ASSETS/'guardian_animations'/(clip+'.json'),neutral)
        write(ASSETS/'guardian_super_motion_routes.json', latest)
    print('SOLAR_AIM_COMPLETE_GRID', target, len(payload), 'installed', install, flush=True)


def install_candidate(out):
    """Install an already-completed candidate without repeating conversion."""
    out=Path(out);receipt=read(out/'conversion-receipt.json')
    corrected=receipt.get('corrected_secondary_handle',False)
    if receipt['source_points']!=85 or (not corrected and (not receipt['unchanged_neutral_slice'] or receipt['neutral_differences'])):
        raise ValueError('Candidate does not preserve its neutral source slice')
    clip=receipt['selected_clip'];candidate=read(out/'guardian_super_motion_routes.json');chosen=candidate['clips'][clip]
    dynamic=chosen['dynamic_aim'];relative=dynamic['resource'].split(':',1)[1]
    if not relative.startswith('native/super_motion/') or '..' in relative:
        raise ValueError('Foreign completed aim resource')
    payload=(out/relative).read_bytes()
    if hashlib.sha256(payload).hexdigest()!=dynamic['sha256'] or len(payload)!=27540:
        raise ValueError('Changed completed aim candidate')
    if corrected and (clip!='super_layered/solar_2747500760_row_1503'
        or dynamic['aim_clip']!='80A8ADC2' or dynamic['source_handle']['handle_index']!=656):
        raise ValueError('Foreign corrected source handle')
    old=read(ASSETS/'guardian_animations'/(clip+'.json'))
    dynamic['time_ticks']=[row[0] for row in old['tracks'][dynamic['channels'][0]]]
    current=read(ASSETS/'guardian_super_motion_routes.json')
    base=copy.deepcopy(chosen);actual=copy.deepcopy(current['clips'][clip])
    bind_dynamic(base,dynamic);bind_dynamic(actual,dynamic)
    if actual!=base:raise ValueError('Selected source route changed since conversion')
    target=ASSETS/relative;target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(payload)
    bind_dynamic(current['clips'][clip],dynamic)
    neutral_path=out/'neutral-source-clip.json'
    if corrected:
        neutral=read(neutral_path)
        if neutral['source_clip']!=dynamic['primary_clip'] or neutral['source_bank_row']!=dynamic['bank_row']:
            raise ValueError('Foreign corrected neutral source pose')
        write(ASSETS/'guardian_animations'/(clip+'.json'),neutral)
    write(ASSETS/'guardian_super_motion_routes.json',current)
    receipt['installed']=True;receipt['installed_resource']=str(target)
    receipt['runtime_interpolation']='existing MC quaternion/position output blending between completed source knots; not nonlinear IK resampling'
    write(out/'conversion-receipt.json',receipt)
    print('INSTALLED_COMPLETED_SOLAR_AIM',target,flush=True)


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path)
    parser.add_argument('--out', type=Path, required=True)
    parser.add_argument('--image', type=Path)
    parser.add_argument('--bootstrap', type=Path)
    parser.add_argument('--install', action='store_true')
    parser.add_argument('--install-staged',action='store_true')
    parser.add_argument('--inventory',type=int,choices=tuple(SPECS),default=2747500761)
    args=parser.parse_args()
    if args.install_staged:install_candidate(args.out)
    else:
        if any(v is None for v in (args.source,args.image,args.bootstrap)):parser.error('--source, --image and --bootstrap are required for conversion')
        export(args.source, args.out, args.image, args.bootstrap, args.install,args.inventory)
