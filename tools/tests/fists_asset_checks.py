"""Current native Fists assets; no editor-generated substitute poses or JAR needed."""
import hashlib
import json
import math
import struct
from pathlib import Path
R=Path(__file__).resolve().parents[2]
assets=R/'src/main/resources/assets/destiny2mod'
clips=assets/'guardian_animations'
def read(p):return json.loads(p.read_text(encoding='utf-8'))
for retired in ('fists_cast','fists_punch','fists_slam','fists_land','fists_idle'):
    assert not (clips/(retired+'.json')).exists(),retired
contract=read(R/'src/main/resources/data/destiny2mod/guardian_native_sequence_actions.json')
actions={r['action']:r for r in contract['actions']}
bound={r['source_key']:actions[r['action']] for r in contract['bindings'] if r['inventory_hash']==119041299}
for action in bound.values():
    path=clips/(action['clip']+'.json');clip=read(path)
    assert hashlib.sha256(path.read_bytes()).hexdigest()==action['source_runtime_sha256']
    assert clip['source_composition'] and clip['native_auxiliary_math'] and clip['auxiliary_streams_included']
    assert clip['completed_body_coverage']['rig_nodes']==72
    assert clip['source_composition_proof']['sha256']
    assert not any(k.startswith('weapon.') for k in clip['tracks']), 'Unarmed action must not add held weapon tracks'
    for key,track in clip['tracks'].items():
        assert track[0][0]==0 and track[-1][0]<=clip['length_ticks']
        assert all(len(row)==4 and all(math.isfinite(v) for v in row) for row in track)
        assert all(a[0]<b[0] for a,b in zip(track,track[1:])),key
requests=read(R/'src/main/resources/data/destiny2mod/native_fists_HUD_equipment.json')['works']
# Attached actor sequences can introduce body requests absent from the root
# skill graph. Validate the complete installed scope, not just the base table.
linked=read(assets/'native_skills/arc/fists_model_linked/parameter/arc_fists_model_linked_work_contracts.json')['works']
for row in linked:
    if row['kind']!=18:continue
    raw=bytes.fromhex(row['original_work_bytes'])
    requests.append(dict(kind=18,action=f'{int.from_bytes(raw[36:40],"little"):08X}',original_bytes=raw.hex()))
for row in requests:
    if row['kind']!=18 or row['action']=='13D833A4':continue
    action=bound[row['action']];clip=read(clips/(action['clip']+'.json'))
    assert clip['source_clip']==action['source_clip'] and clip['inventory_hash']==119041299
    assert clip['interpolation']=='linear' and clip['source_contract']['sha256']
    raw=bytes.fromhex(row['original_bytes'])
    assert int.from_bytes(raw[36:40],'little')==int(row['action'],16)
    assert raw[0x2B]==0,'Unimplemented original control suppression field'
profiles=[]
for name in ('guardian_ground_profiles.json','guardian_airborne_profiles.json'):
    profiles.extend(r for r in read(assets/name)['profiles'] if r['context'].startswith('fists_of_havoc'))
cycles=[]
def visit(value):
    if isinstance(value,dict):
        if 'clip' in value:cycles.append(value)
        else:
            for child in value.values():visit(child)
    elif isinstance(value,list):
        for child in value:visit(child)
for profile in profiles:visit(profile)
assert cycles and {p['context'] for p in profiles}>={'fists_of_havoc','fists_of_havoc_crouch'}
for cycle in cycles:
    assert cycle['native_composition'] and cycle['source_sha256']
    clip=read(clips/(cycle['clip']+'.json'))
    assert clip['source_clip']==cycle['source_clip']
    assert clip['interpolation']=='linear'
routes=read(assets/'guardian_super_motion_routes.json')['clips']
grids=0
for cycle in cycles:
    route=routes.get(cycle['clip'],{})
    if 'dynamic_aim' not in route:continue
    grid=route['dynamic_aim'];clip=read(clips/(cycle['clip']+'.json'))
    assert grid['inventory_hash']==119041299 and grid['owner_context']=='fists_of_havoc'
    assert grid['primary_clip']==cycle['source_clip'] and grid['complete_source_stack_before_rig_aux_ik']
    assert grid['source_handle']['clip']==grid['aim_clip']
    assert grid['current_source_comparison']['byte_identical']
    assert grid['source_sha256']==grid['current_source_comparison']['current']['sha256']
    blob=(assets/grid['resource'].split(':',1)[1]).read_bytes()
    assert hashlib.sha256(blob).hexdigest()==grid['sha256']
    times,axis,channels=grid['time_ticks'],grid['aim_coordinates'],grid['channels']
    assert len(blob)==len(times)*len(axis)*len(channels)*12 and grid['points']==len(times)*len(axis)
    values=struct.unpack('<'+'f'*(len(blob)//4),blob)
    assert all(math.isfinite(v) for v in values)
    neutral=grid['neutral_index'];assert axis[neutral]==0
    for t in range(len(times)):
        for c,channel in enumerate(channels):
            off=((t*len(axis)+neutral)*len(channels)+c)*3
            expected=clip['tracks'][channel][t]
            assert abs(expected[0]-times[t])<1e-5
            assert all(abs(values[off+k]-expected[k+1])<1e-4 for k in range(3))
    assert any(abs(values[c*3+k]-values[(len(axis)-1)*len(channels)*3+c*3+k])>1e-4
               for c in range(len(channels)) for k in range(3)), 'Source view layer must not collapse to neutral'
    grids+=1
assert grids==2,'Both source-owned fast movement routes must consume their omitted layer32'
seismic=read(clips/'native_245048_seismic_strike_a6a7.json')
shoulder=read(clips/'native_245048_priority_action_70b98292_a6a7.json')
assert seismic['inventory_hash']==2708585277 and shoulder['inventory_hash']==119041299
assert seismic['source_action_key']==shoulder['source_action_key']=='70B98292'
assert seismic['tracks']==shoulder['tracks'] and seismic['native_auxiliary_math'] and seismic['auxiliary_streams_included']
assert seismic['completed_pose_reuse']['source_runtime_sha256']==hashlib.sha256((clips/'native_245048_priority_action_70b98292_a6a7.json').read_bytes()).hexdigest()
unsupported=read(clips/'native_245048_seismic_strike_a831.json')
assert unsupported['inventory_hash']==2708585277
assert unsupported['source_clip']=='80A8A831' and unsupported['source_action_key']=='7C73DCC7'
reference=unsupported['source_reference']
assert reference['local_key']=='0DABCB37' and reference['schema']=='80803427'
assert reference['field']==24 and reference['action_record_offset']==33872 and reference['descriptor_index']==693
assert unsupported['source_composition'] and unsupported['native_auxiliary_math'] and unsupported['auxiliary_streams_included']
assert unsupported['source_composition_proof']['sha256'] and unsupported['source_pose_sha256']
assert unsupported['tracks']!=seismic['tracks'],'The distinct original branch must not reuse the supported pose'
assert not any(k.startswith('weapon.') for k in unsupported['tracks'])
for key,track in unsupported['tracks'].items():
    assert track[0][0]==0 and track[-1][0]<=unsupported['length_ticks']
    assert all(len(row)==4 and all(math.isfinite(v) for v in row) for row in track)
    assert all(a[0]<b[0] for a,b in zip(track,track[1:])),key
print('PASS: second Seismic source reference and completed pose retained; branch visual acceptance remains pending')
print('PASS: item-selected Seismic retains its identity and consumes the completed native70B98292 body, not the old primary-only pose')
print(f'PASS: {grids} current-source complete movement grids, payload/neutral consistency and non-neutral pose variation')
print(f'PASS: {len(bound)} source action bindings and {len(cycles)} native locomotion rows; five invented runtime clips absent; client=false visual_acceptance=false')
