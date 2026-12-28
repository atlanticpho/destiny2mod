"""Check Daybreak's installed travel coverage against its actual selected bank.

This checks source/consumer resources, not a Minecraft or visual acceptance.
"""
import argparse
import hashlib
import json
import math
import struct
from pathlib import Path

ROOT=Path(__file__).resolve().parents[2]


def read(path):return json.loads(path.read_bytes())


def check(selection,assets):
    selected=read(selection);ground=read(assets/'warlock/daybreak_ground_profiles.json')
    profiles={p['context']:p for p in ground['profiles']};rows=set();normal_count=0
    for original in selected['ground']:
        if original['sex']!='male':continue
        profile=profiles['daybreak'+('_crouch' if original['stance']=='crouch' else '')]
        assert profile['compact_movement'] is False
        assert profile['standing']['source_bank_row']==original['standing'][0]['bank_row']
        rows.add(profile['standing']['source_bank_row'])
        turns=profile['turns']
        assert len(turns)==len(original['turns'])==6
        for turn,source in zip(turns,original['turns']):
            assert (turn['source_bank_row'],turn['source_clip'])==(source['bank_row'],source['source_clip'])
            keys=turn['root_yaw_ticks_degrees']
            delta=turn['facing_delta_degrees']
            assert abs(keys[0][1])<.001 and abs(keys[-1][1]-delta)<.001
            assert all(t1<t2 and (y2-y1)*delta>=-.01 for (t1,y1),(t2,y2) in zip(keys,keys[1:]))
            assert keys[-1][0]==turn['duration_ticks'] and turn['playback']=='mc_once_per_stationary_turn'
            rows.add(turn['source_bank_row'])
        assert sorted(round(turn['facing_delta_degrees']) for turn in turns)==[-120,-120,-60,60,120,120]
        assert len(profile['motion_sets'])==len(original['motions'])==4
        for motion,source in zip(profile['motion_sets'],original['motions']):
            actual={r['source_bank_row'] for r in motion['cycles']}
            expected={r['normal']['bank_row'] for r in source['samples']}
            if 'sprint_cycle' in motion:
                assert motion['direction_source_forward_left']==[1.,0.]
                assert motion['sprint_cycle']['source_bank_row']==1458
                assert motion['sprint_cycle']['source_clip']=='80A8AA56'
                expected.remove(1458);assert 1458 not in actual;rows.add(1458)
            assert actual==expected,(actual,expected)
            speed=[r['cycle_distance_blocks']/r['period_ticks'] for r in motion['cycles']]
            assert all(a<b for a,b in zip(speed,speed[1:]))
            normal_count+=len(actual);rows.update(actual)
    air=read(assets/'warlock/daybreak_air_profiles.json')['profiles'][0]
    assert air['context']=='daybreak'
    assert set(air['actions'])=={'double_jump','airborne','glide_activate','glide','glide_deactivate','land_hard'}
    for name,source in air['actions'].items():
        original=next(r for r in selected['actions'] if r['sex']=='male' and r['stance']=='stand' and r['phase']=='airborne' and r['action']==name)
        assert [r['bank_row'] for r in original['routes']]==[source['source_bank_row']]
        rows.add(source['source_bank_row'])
    landing=air['actions']['land_hard']
    assert landing['source_bank_row']==429 and landing['source_clip']=='80A8AD46'
    assert landing['source_end_ticks']==6 and landing['source_loop_raw']==0
    dynamic=read(assets/'warlock/daybreak_air_motion.json');binding=air['actions']['airborne']['runtime_dynamic']
    assert (dynamic['inventory_hash'],dynamic['bank_row'],dynamic['route_index'],dynamic['source_node_offset'])==(2274196886,1428,932,105216)
    assert (dynamic['primary_clip'],dynamic['secondary_clip'],dynamic['source_handle']['handle_index'])==('80A8AD3B','80A8A77E',448)
    assert dynamic['zero_weight_matches_installed_source_exactly'] and dynamic['complete_source_stack_before_rig_aux_ik']
    assert binding['resource']=='destiny2mod:warlock/daybreak_air_motion.json' and binding['completed_grid_sha256']==dynamic['sha256']
    assert binding['original_D2_input_publisher_replayed'] is False
    assert len(dynamic['time_ticks'])==46 and len(dynamic['weight_coordinates'])==5 and len(dynamic['source_points'])==12 and len(dynamic['source_triangles'])==11
    assert set(dynamic['parameter_program']['parameters'])=={'1:209','1:1','1:210','1:41','1:42'}
    activation=read(assets/'warlock/daybreak_activation_controls.json');activation_binding=air['actions']['glide_activate']['runtime_dynamic']
    assert (activation['inventory_hash'],activation['bank_row'],activation['route_index'],activation['primary_clip'])==(2274196886,1426,930,'80A8A738')
    assert activation_binding['resource']=='destiny2mod:warlock/daybreak_activation_controls.json'
    assert activation_binding['source_layer_ids']==[0,5,10,36,37,38] and activation_binding['native_current_rig_and_auxiliary']
    assert set(activation['parameter_program']['parameters'])=={'1:209','1:1','1:3','1:4'}
    assert [row['vector_parameter'] for row in activation['secondary_layers']]==['1:1','1:3','1:4']
    assert [row['clip'] for row in activation['secondary_layers']]==['80A8A6A9','80A8A736','80A8A744']
    assert activation['action_input']['parameter']=='0:27' and activation['action_input']['input_hash']=='114CDC1E'
    assert activation['action_input']['source_frames']==len(activation['action_input']['values'])==71
    assert activation['action_input']['current_native_executed'] and activation['action_input']['maximum_error']<=2e-7
    assert len(activation['source_rig']['default_auxiliary_rows'])==6 and activation['source_rig']['default_auxiliary_proof']['source_collected_rows']==0
    assert len(activation['current_source_byte_equivalence'])==7 and all(row['identical'] for row in activation['current_source_byte_equivalence'])
    assert activation['curves']['80A8A812']['source_header']['composition_mode_raw']==2
    assert len(dynamic['channels'])==27
    payload=(assets/dynamic['resource'].removeprefix('destiny2mod:')).read_bytes()
    assert hashlib.sha256(payload).hexdigest()==dynamic['sha256'] and len(payload)==46*5*12*27*3*4
    assert all(math.isfinite(value[0]) for value in struct.iter_unpack('<f',payload))
    digests={}
    for bank in sorted(rows):
        path=assets/'guardian_animations/warlock'/f'daybreak_row_{bank}.json';clip=read(path)
        assert clip['source_bank_row']==bank and clip['source_actor']=='80C304B0'
        assert clip['source_composition'] is True and clip['native_auxiliary_math'] is True
        assert len(clip['tracks'])==27
        for name,keys in clip['tracks'].items():
            assert all(len(k)==4 and all(math.isfinite(v) for v in k) for k in keys)
            assert all(a[0]<b[0] for a,b in zip(keys,keys[1:]))
            if name=='weapon.wrist_source_contract':assert all(k[1:]==[1.,16.,8.] for k in keys)
        digests[str(bank)]=hashlib.sha256(path.read_bytes()).hexdigest()
    return dict(installed_native_normal_speed_tiers=normal_count,independent_native_sprint_rows=[1458],
        admitted_ground_and_air_rows=len(rows),land_hard_source_duration_ticks=6,source_output_sha256=digests,
        actual_dynamic_airborne_row=1428,dynamic_air_payload_bytes=len(payload),dynamic_air_payload_sha256=dynamic['sha256'],
        actual_dynamic_activation_row=1426,activation_direction_filters=['1:1','1:3','1:4'],activation_action_curve='114CDC1E',
        dynamic_input_binding='MC_adapter_actual_movement_intent_and_root_local_physics_velocity',
        native_dispatch_threshold_recovered=False,client_run=False,visual_acceptance=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--selection',type=Path,required=True)
    p.add_argument('--assets',type=Path,default=ROOT/'src/main/resources/assets/destiny2mod')
    p.add_argument('--output',type=Path)
    a=p.parse_args();result=check(a.selection,a.assets)
    if a.output:a.output.write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
    print(json.dumps({k:v for k,v in result.items() if k!='source_output_sha256'}))
