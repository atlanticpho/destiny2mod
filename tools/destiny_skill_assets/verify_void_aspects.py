"""Validate the pickup source graph, actor resources and optional client results.
Run from the project root. First argument is the external workspace root.
"""
from pathlib import Path
import sys, re, json, struct, hashlib
sys.path[:0]=['tools/weapon_pipeline','tools/destiny_skill_assets/latest']
root=Path(sys.argv[1])
art=root/'art/abilities/d2_skills_245048_20261010'
runs=root/'research/runs'
h=runs/'void-super-actors-20261213'
pickup=runs/'void-projectile-lifecycle-20261213/twilight-pickup-missing-assets'
s=Path('src/main/resources/assets/destiny2mod')
va=s/'native_skills/void_actors'
def read(f):return json.loads(f.read_text('utf-8-sig'))
def data(tag):
    folder=art if tag.startswith('80C2FF') else h
    return (folder/'raw'/(tag+'.bin')).read_bytes()
def sha(b):return hashlib.sha256(b).hexdigest()
def validate(ref):
    raw=(s/ref['resource'].split(':',1)[1]).read_bytes()
    assert sha(raw)==ref['sha256'] and len(raw)==ref['bytes']
    return raw
from decode_action_selectors import select,decode,decode_registry
from inspect_clips import array
bank_raw=data('80C2FF98')
bank=[dict(bank_offset=at,name=f'{struct.unpack_from("<I",bank_raw,at+16)[0]:08X}',hash64=f'{struct.unpack_from("<Q",bank_raw,at+32)[0]:016X}') for at in array(bank_raw,88,48)]
sels={row['action_hash']:row for row in decode(data('80C2FF9C'),bank,{})}
reg=decode_registry(data('80C2FF9B'),{})

links=dict(re.findall(rb'"hash64": "([A-F0-9]{16})",\s*"target": "([A-F0-9]{8})"',(art/'reference_candidates.json').read_bytes()))
edges=read(h/'links.json')
assert any(edge['owner']=='80C359F9' and edge.get('at')==10520 and edge['target']=='80C35B18' for edge in edges)
assert {'80C35A2B','80C35A30','80C35A0D','80C35AF5'}<={e['target']for e in edges if e['owner']=='80C35B18'and e['field']=='Components'}
assert struct.unpack_from('<II',data('80C35A2B'),588)==(0x19EC2C8B,0x924E78C4)
# 002A1720 traverses both support tables before it returns the row at +8.
# A magazine condition is not an elapsed-time check or a combo index.
from trace_player import resource
attack=data('80C35A30')
body=resource(attack,24)[1]
for offset,expected_rows in [(0x688,[(2,[5152]),(1,[6928])]),(0x698,[(2,[8400,8784]),(1,[13056])])]:
    for row,(mask,expected_at) in zip(array(attack,body+offset,128),expected_rows,strict=True):
        assert attack[row]==mask
        for ptr,at in zip(array(attack,row+104,8),expected_at,strict=True):
            assert ptr+struct.unpack_from('<q',attack,ptr)[0]==at
            assert struct.unpack_from('<I',attack,at+16)[0]==0x811C9DC5
            test,=array(attack,at+24,8)
            cond=test+struct.unpack_from('<q',attack,test)[0]
            assert struct.unpack_from('<IffI',attack,cond-4)==(0x808038CB,1.,-1. if mask==2 else -50.,0)
for offset,expected in [(8400,'80A8A79A'),(8784,'80A8A7B7'),(5156,'80A8A79D'),(6932,'80A8AC99'),(13060,'80A8ACCF')]:
    key='%08X'%struct.unpack_from('<I',data('80C35A30'),offset)[0]
    selected=select(sels[key],{3:'924E78C4'},reg)
    if selected['path']:assert selected['path'][0]['token']=='19EC2C8B'
    choice,=selected['choices']
    if selected['path']:assert not selected['path'][0]['entry_fallback']
    clip=links[choice['hash64'].encode()].decode()
    assert clip==expected
    asset=read(s/'guardian_animations/void_roaming'/(clip.lower()+'.json'))
    assert asset['source_clip']==clip and sha((art/'raw'/(clip+'.bin')).read_bytes())==asset['source_sha256']
    print(offset,key,choice['bank_row'],clip,asset['length_ticks'])
# Verify the forearm-local primary_weapon socket before using the shared
# recovery pose. Source blade points along X, handle to head along Z.
def verify_relic_grip():
    sys.path.insert(0,str(root/'toolchains/research-python/weapon'))
    import numpy as np
    from scipy.spatial.transform import Rotation
    from source_sword_motion import C
    from trace_action_graph import typed
    sockets=(art/'raw/80C3ACBF.bin').read_bytes()
    locator,=[off for off in typed(sockets,resource(sockets,24)[1]+0xB8,48,0x808081A9)
              if struct.unpack_from('<I',sockets,off+40)[0]==0x746FFE9C]
    assert struct.unpack_from('<I',sockets,locator+36)[0]==24
    assert struct.unpack_from('<7f',sockets,locator)==(0,0,0,1,0,0,0)
    # Ground row +24 is a separate structural reference. Confirm its own
    # motion without treating the pointer as a third ordinary swing.
    assert [row for row in (4864,4992,8064,8192) if struct.unpack_from('<q',attack,row+24)[0]]==[8064]
    side=8064+24+struct.unpack_from('<q',attack,8064+24)[0]
    assert side==8328 and struct.unpack_from('<I',attack,side-4)[0]==0x808038D6
    key='%08X'%struct.unpack_from('<I',attack,side+20)[0]
    assert key=='3E65C546'
    other,=select(sels[key],{3:'924E78C4'},reg)['choices']
    assert links[other['hash64'].encode()]==b'80A8A8FC'
    recovered=[]
    for name in ('80A8A79A','80A8A7B7','80A8A79D'):
        with np.load(runs/'void-aspect-playback-20261213/motion/poses'/('80A8A79A_'+name+'_primary.npz')) as poses:
            native=Rotation.from_quat(poses['poses'][:,24,:4]).as_matrix()
        tracks=read(s/'guardian_animations/void_roaming'/(name.lower()+'.json'))['tracks']
        basis=np.eye(3)
        for key in ('rightArm.rotation','rightArm.joint_rotation','weapon.rotation'):
            basis=basis@Rotation.from_euler('xyz',np.asarray(tracks[key])[:,1:],degrees=True).as_matrix()
        np.testing.assert_allclose(C.T@basis@C,native,atol=1e-6)
        recovered.append(native[-1])
    assert np.max(np.abs(np.array(recovered)-recovered[0]))<.01
    assert recovered[0][0,0]>.78 and recovered[0][2,2]>.84
    print('Verified three primary_weapon returns and every socket rotation')
    # Re-evaluate locomotion group lookup independently of the packaged profile.
    movement=data('80C2FF9E')
    groups_raw=data('80C2FF9D')
    nodes=[]
    for off in array(movement,24,36):
        vals=struct.unpack_from('<7I3hH',movement,off)
        nodes.append(dict(offset=off,packed_fields=list(vals[:6]),name_hash=f'{vals[6]:08X}',names=[],
                          greater=vals[7],less=vals[8],result=vals[9],flags=vals[10]))
    groups=array(groups_raw,24,96)
    tree=dict(type=2,conditions=nodes,links=[list(struct.unpack_from('<hh',movement,q))
              for q in array(movement,40,4)],choices=[[i]for i in range(len(groups))])
    ctx={0:'811C9DC5',1:'4866DB53',3:'924E78C4',10:'A4C2F6BD',11:'96B84350',20:'D9E0E1E1',21:'B976E27E'}
    choice=select(tree,ctx,reg)
    assert choice['choices']==[15] and any(r['dimension']==3 and not r['entry_fallback']for r in choice['path'])
    entry,=array(groups_raw,groups[15],32)
    idle=links[('%016X'%struct.unpack_from('<Q',groups_raw,entry+16)[0]).encode()].decode()
    assert idle=='80A8A62E'
    idle_actor=read(s/'guardian_animations/swords/80a8a62e.json')
    assert idle_actor['source_sha256']==sha((art/'raw'/(idle+'.bin')).read_bytes())
    assert struct.unpack_from('<I',data('80C35A12'),2720)[0]==0x746FFE9C
    profiles=[p for manifest in ('guardian_ground_profiles','guardian_airborne_profiles')
              for p in read(s/(manifest+'.json'))['profiles'] if p['context'] in ('sword','sword_crouch')]
    assert len(profiles)==3
    total=0
    for profile in profiles:
        clips=set(re.findall('"clip": "([^"]+)"',json.dumps(profile)))
        for clip in sorted(clips):
            path=s/'guardian_animations/body_sockets'/('native_245048_socket_'+clip.split('/')[-1]+'.json')
            body=s/'guardian_animations'/(clip+'.json')
            so=read(path)
            assert so['body_runtime']['sha256']==sha(body.read_bytes())
            src=so['source_primary']
            raw=art/src['path'].replace('\\','/').split(art.name+'/')[1]
            assert sha(raw.read_bytes())==src['sha256']
            with np.load(raw) as npz:
                point,=np.flatnonzero(npz['name_hashes']==0xEF4BAB19)
                expected=Rotation.from_quat(npz['conditional_object_poses'][:,point,:4]).as_matrix()
            tracks=read(body)['tracks']|so['tracks']
            basis=np.eye(3)
            for key in ('rightArm.rotation','rightArm.joint_rotation','weapon.rotation'):
                basis=basis@Rotation.from_euler('xyz',np.asarray(tracks[key])[:,1:],degrees=True).as_matrix()
            np.testing.assert_allclose(C.T@basis@C,expected,atol=1e-6)
            total+=len(expected)
    assert total==1310
    print('Compared',total,'locomotion keys')
verify_relic_grip()
row,=[r for r in read(va/'phase_sequences.json')['rows']if 'relic'in r]
rel=row['relic']
cat=read(va/'catalog.json')
model=json.loads(validate(cat['models'][rel['model']]))
assert validate(model['source'])==data('80C35A08')
mesh,=model['meshes']
assert [p['render_stage']for p in mesh['parts']]==[0,7,7,8]
assert sorted(p['material'] for p in mesh['parts'])==rel['materials']
for buf in mesh['buffers']:
    if buf['role']=='single_pass_skinning':continue
    entry=cat['model_buffers'][buf['tag']]
    assert validate(entry['header'])==data(buf['tag'])
    body='%08X'%read(h/'raw'/(buf['tag']+'.json'))['metadata']['Reference']['Hash32']
    assert validate(entry['payload'])==(pickup/'raw'/(body+'.bin')).read_bytes()
defined=set(rel['inputs'])
for name,expr in rel['expressions'].items():
    assert set(expr['inputs'])<=defined
    defined.add(name)
for st in cat['stages']:
    if st['material'] not in rel['materials']:continue
    assert {q['key'] for q in st['TFX']['inputs'] if q['kind']=='object_channel'}<=defined
    validate(st['wrapper'])
print('Validated',rel['entity'],rel['model'],rel['materials'],len(defined),'ports')
# Verify every static work before client QA. A row can contain alternative
# selections, so this is intentionally independent of the work start count.
phases=read(va/'phase_sequences.json')['rows']
emitters=read(va/'emitters.json')['works']
aux=read(va/'auxiliary.json')['works']
audio=read(va/'phase_audio.json')
expected={'guard_cast','guard_hands','guard_body','guard_end','guard_hit','guard_wave',
          'soul_cast','soul_appear','soul_spark','soul_wait','soul_flight','soul_exit','soul_fade',
          'siphon','siphon_view','axe_air','soul_arrive','soul_end','soul_drain','soul_target',
          'soul_link','soul_mark','siphon_link','axe_state','axe_equip','axe_effect','axe_release','axe_clash','axe_held'}
seen=set()
for r in phases:
    if r['phase'] not in expected:continue
    seq=r['sequence']['sequence']
    assert r['phase'] not in seen
    seen.add(r['phase'])
    works=r['sequence']['works']
    for kind,items,index in [({4},emitters,'work_index'),({23,33,39},aux,'work'),({6},audio['works'],'work')]:
        actual=[x[index] for x in items if x['sequence']==seq]
        target=[x['index'] for x in works if x['kind'] in kind and
                (seq,x['index']) not in {('80C31E20',23),('80C33513',0)}]
        assert sorted(actual)==sorted(target),(seq,kind,actual,target)
        assert set(actual).isdisjoint(r['timing_only'])
assert seen==expected
equipped=pickup.parent/'twilight-equipped-entities-20261214'
def equipped_source(name):return (equipped/'raw'/(name+'.bin')).read_bytes()
assert struct.unpack_from('<Q',data('80C35A12'),3008)[0]==0x2B8F5F1111000000
assert struct.unpack_from('<Q',data('80C35A12'),3056)[0]==0xBA1E3A0C339B0000
assert struct.unpack_from('<Q',attack,8368)[0]==0xFCD2FF83DBBB0000
assert [attack[at+0x110] for at in [5152,6928,8400,8784,13056]]==[10,1,10,10,1]
for at in [9712,9808,11616,11712]:
    assert struct.unpack_from('<I',attack,at-4)[0]==0x808038CD
    assert abs(struct.unpack_from('<f',attack,at+16)[0]-.18)<1e-6
held=next(z for z in phases if z['phase']=='axe_held')
context=runs/'void-aspect-consumers-20261213/carry-context'
pc=(context/'80C0D77F.bin').read_bytes()
assert sha(pc)=='6f3015a314cc9505db08d4f1342dad7a689d4b7158a813214e7e66efec74e00f'
def ptr(b,i):return i+struct.unpack_from('<q',b,i)[0]
def name(i):return pc[ptr(pc,i):].split(b'\0',1)[0].decode()
def controls(at):
    return {pc[i]:ptr(pc,i+8) for i in array(pc,at,16) if ptr(pc,i+8)!=i+8}
assert name(33696)=='sword_equipped_PC' and name(33704)=='third_person_PC'
assert struct.unpack_from('<I',pc,33720)[0]==int(held['control_tag'],16)
first=controls(32240+56);third=controls(32352+56);sword=controls(33696+56);actions=controls(36832+72)
assert len(sword)==30 and third==sword and len(first)==32
assert set(first)-set(sword)=={0,1,3,4,5} and set(sword)-set(first)=={11,12,13}
assert all(first[i]==sword[i]for i in first.keys()&sword.keys())
assert [(name(actions[k]),name(sword[k])) for k in (11,12,13)]==[
    ('light_attack','melee_PC'),('heavy_attack','fire_primary_PC'),('block','block_PC')]
assert held['controls']==dict(context=name(33696),inherited=27,removed=sorted(first.keys()-sword.keys()),
    routes=[dict(id=k,action=name(actions[k]),output=name(sword[k]))for k in sorted(sword.keys()-first.keys())])
print('PC actions',[(k,name(actions[k]),name(v))for k,v in sword.items()])
component=(context/'80C35E50.bin').read_bytes()
assert sha(component)=='c90de6c52eb76a34a3036244be84f4f188f79ba872d559677daaf0b86adbf06e'
mask=ptr(component,976)
assert mask==1132 and struct.unpack_from('<I',component,mask-4)[0]==0x8080976E
assert struct.unpack_from('<28I',component,mask)==tuple([0]*7+[0xD6000000,0x5FFFF946,0x6D6FEFFD,0x1D5F]+[0]*12+[0x80000002,0x200]+[0]*3)
assert component[1244:1246]==bytes(2) and component[984:986]==bytes([1,1]) and component[1120:1122]==bytes([1,0])
assert struct.unpack_from('<I',component,1536)[0]==0x252D7A83
assert bytes(component[i]for i in array(component,1056,1)).hex()=='4a01290042004201152a2a290045022a290043074c00'
assert [attack[i+272] for i in (5152,6928,8400,8784,13056)]==[10,1,10,10,1]
assert [ptr(attack,x+24)-(x+24) for x in (4864,4992,8064,8192)]==[0,0,240,0]
camera=held['equipped_camera']
assert camera['fov']==dict(writer='80C35B1F',channel='2D5FD4EB',seconds=.5,amplitude=.5,scale=2,
                          slope=2.0272109508514404,knot=.4932889938354492,start=80,end=77)
assert (camera['track'],camera['transition'],len(camera['samples']))==('80C3B209',.5,721)
assert struct.unpack_from('<II',equipped_source('80C35B17'),4216)==(0x80C3B209,1)
assert held['control_tag']=='67769F74' and held['local_writes'][0]['key']=='252D7A83'
assert struct.unpack_from('<Q',equipped_source('80C35B0D'),3288)[0]==0xAD742F4DF36E0000
release,=[x for x in audio['works'] if x['sequence']=='80C35B0D']
assert (release['work'],release['sound'],release['entry_event'])==(1,'80D4C308','35EFB1E6')
release_bank,=[x for x in audio['sound_definitions'] if x['sound']==release['sound']]
nodes=release_bank['nodes']
stop,play=[nodes[x] for x in nodes[release['entry_event']]['actions']]
assert (stop['target'],stop['action_properties']['59'],play['target'])==('1C723191',100.,'36AE5552')
assert {x['original_tag'] for x in audio['media'] if x['id'] in
        {nodes[entry['node']]['media'] for entry in nodes[play['target']]['choices']}}=={'80D66040','80D66041','80D66042'}

# MC planted pose measured against the actual exported vertex positions.
import math
geometry=read(pickup/'models-local-indices/80C35B18_80C35A08.json')
assert geometry['model']==rel['model'] and not geometry['coordinate_transform_added']
points={part['material']:part['positions'] for part in geometry['parts']}
scale=read(s.parents[1]/'data/destiny2mod/native_skill_metric.json')['source_anchor']['translation_z']/1.62
sine,cosine=math.sin(math.radians(18)),math.cos(math.radians(18))
def height(vertex):
    x,y,z=vertex
    return ((.16040768-x)*sine+(1.2107179-z)*cosine)/scale-.105
rim=points['80C3598C']
core=points['80C35A06']
assert abs(min(map(height,rim))+.105)<1e-5
assert -.1<min(map(height,core))<0 and 1.74<max(map(height,core))<1.82
assert min(height(v) for v in core if v[0]<-.10)>0
assert min(height(v)for v in core if v[2]<-.7)>1.6
print('Planted axe: edge, head, handle in blocks',*(round(v,3) for v in [min(map(height,rim)),min(map(height,core)),max(map(height,core))]))
for tag,at,channel in [('80C35A12',2656,0x6A1C27EE),('80C35A35',560,0x6530DAFC)]:
    assert struct.unpack_from('<I',data(tag),at)[0]==channel
assert struct.unpack_from('<f',data('80C35A35'),356)[0]==20
for tag,off,schema,slot in [('80C3CA88',64,0x80804309,3),('80A5BC7F',64,0x80803197,41)]:
    assert struct.unpack_from('<II',(pickup/'relic-state-assets/control-raw/raw'/(tag+'.bin')).read_bytes(),off)==(schema,slot)
by_phase={row['phase']:row for row in phases if row['phase'] in expected}
assert [(x['index'],x['key'])for x in by_phase['axe_effect']['local_writes']]==[(0,'5F6E9D04'),(3,'E1D79A7C'),(15,'E1D79A7C')]
assert [w['index']for w in by_phase['axe_effect']['sequence']['works'] if w['kind']==33]==[9,13,17,19,22,31]
assert by_phase['axe_effect']['sequence']['groups'][16]['channel_gate']['key']=='E729F6E8'
# Each Work5 overlay is a separate layer selected from the source bundle,
# with the same single-joint rigid transform as the floor or hand prop.
from trace_player import array
effect=by_phase['axe_effect']
blob=data(effect['sequence']['sequence'])
layers=effect['relic_surfaces']
assert len(layers)==7
for w in effect['sequence']['works']:
    if w['kind']!=5:continue
    at=w['offset']
    layer=layers[str(w['index'])]
    assert w['index'] not in effect['timing_only']
    assert layer['source']=='%08X'%struct.unpack_from('<I',blob,at+36)[0]
    bundle=data(layer['source'])
    slot=struct.unpack_from('<h',bundle,30)[0]
    assert slot>=0 and layer['material']=='%08X'%struct.unpack_from('<I',bundle,array(bundle,112,4)[slot])[0]
    for relative in (80,152,224):
        assert bytes(blob[i] for i in array(blob,at+relative,1)).hex()=='42004c00'
        assert struct.unpack_from('<4f',blob,array(blob,at+relative+16,16)[0])==(layer['strength'],)*4
for material in {x['material']for x in layers.values()}:
    for stage in ['Vertex','Pixel']:
        entry,=[i for i in read(va/'catalog.json')['stages'] if (i['material'],i['stage'])==(material,stage)]
        assert sha((h/'shaders'/f'{material}_{stage}.dxbc').read_bytes())==entry['source_DXBC']['sha256']
        validate(entry['wrapper'])
print('Verified 7 Work5 clocks and 6 shader stages')
for name,expected_writes in [('guard_body',[(0,'F660F33F'),(12,'02A34552')]),('siphon_link',[(2,'6507EFB7')])]:
    row=by_phase[name]
    assert [(x['index'],x['key'])for x in row['local_writes']]==expected_writes
    for write in row['local_writes']:
        work=row['sequence']['works'][write['index']]
        assert work['kind']==2 and write['index'] not in row['timing_only']
        assert bytes.fromhex(write['header'])[:4][::-1].hex().upper()==write['key']
        assert write['key'] in row['flight_inputs'] and write['code'].endswith('4c00')
link=by_phase['siphon_link']
assert {'6507EFB7','45632504','414428AF','5E19D274'}<=set(link['flight_inputs'])|set(link['flight_expressions'])
assert by_phase['soul_drain']['rigid_model']=='80C3402A'
assert by_phase['guard_body']['rigid_model']=='80C31A15'
assert [g['channel_gate']['key']for g in by_phase['guard_body']['sequence']['groups'][10:15]]==['2750200B']*5
for w in audio['works']:
    if w['sequence']=='80C31A64' and 18<=w['work']<=21:
        assert [p['name']for p in w['parameters']]==['2750200B']
for media in audio['media']:
    assert sha((s/media['resource'].split(':')[1]).read_bytes())==media['ogg_sha256']
for idx in (10,11,12,13,14):
    gate=by_phase['guard_body']['sequence']['groups'][idx]['channel_gate']
    assert gate['key']=='2750200B' and abs(gate['minimum']-([.1901,.3901,.5901,.7901,.9999][idx-10]))<1e-5
for idx,gate_key in [(63,'A0004B74'),(64,'EE373A6A'),(65,'EE373A6A')]:
    assert by_phase['siphon']['sequence']['groups'][idx]['channel_gate']['key']==gate_key
player=by_phase['soul_target']['sequence']
assert player['bound_keys'][player['groups'][1]['start_predicate']['source_channel_index']]=='E0862153'
# Layer 27 contains the actual arm rotation. The bank main alone holds the bind pose.
same=runs/'void-projectile-lifecycle-20261213/aspect-root-assets/requested-actions-245298-20261214/raw'
for tag in ['80C2FFB7','80A8ACCB','80A8ACAF','80A8ACAE','80A8ACB2','80A8ACB4']:
    assert (same/(tag+'.bin')).read_bytes()==(art/'raw'/(tag+'.bin')).read_bytes()
assert (same/'80A8ACAF.bin').read_bytes()[384]==1
bb=data('80C2FFB7')
for row,clip in [(2115,'80A8ACCB'),(2117,'80A8ACAF'),(2116,'80A8ACAE')]:
    idx=struct.unpack_from('<H',bb,array(bb,40,2)[row])[0]
    offset=array(bb,56,32)[idx]
    group,=[struct.unpack_from('<H',bb,x)[0] for x in array(bb,offset,4) if struct.unpack_from('<H',bb,x+2)[0]==27]
    layer=array(bb,8,32)[27]
    node,=array(bb,array(bb,layer,16)[group],80)
    assert links[('%016X'%struct.unpack_from('<Q',bb,node+72)[0]).encode()].decode()==clip
    track=read(s/'guardian_animations/void_roaming'/(clip.lower()+'.json'))['tracks']['leftArm.rotation']
    assert max(k[1] for k in track)-min(k[1] for k in track)>1
fp=read(s/'guardian_fp_profiles.json')['aspect_actions']
source=runs/'void-aspect-consumers-20261213/guard3'
fbank=(source/'80C35403.bin').read_bytes()
for row,clip in [(111,'80A8BA6B'),(114,'80A8BA69')]:
    start=array(fbank,88,48)[row]
    assert f'80C35403 {start+32} 64 {clip}' in (source/'edges.txt').read_text()
    key='%08X'%struct.unpack_from('<I',fbank,start+16)[0]
    segment=read(va/(fp[key]['clip']+'.json'))
    assert (source.parent/'guard'/(clip+'.bin')).read_bytes()==(art/'raw'/(clip+'.bin')).read_bytes()
    assert all(pose[1]<0 for pose in segment['segment_frames']['leftArm'])
    assert all(pose[1]>0 for pose in segment['segment_frames']['rightArm'])
    assert segment['action_hash']==key and segment['source_clip']==clip
    assert segment['source_sha256']==sha((art/'raw'/(clip+'.bin')).read_bytes())
    assert segment['all_arm_owner_lanes_accepted'] and all(len({tuple(k[4:12])for k in arm})>2 for arm in segment['segment_frames'].values())
for clip in ('80A8ACCB','80A8ACAF','80A8ACAE'):
    asset=read(s/'guardian_animations/void_roaming'/(clip.lower()+'.json'))
    assert asset['source_clip']==clip and sha((art/'raw'/(clip+'.bin')).read_bytes())==asset['source_sha256']
for tag in ('80C31A15','80C334DD','80C3402A','80D8A37D','80D8D8EC','80D8DA5F'):
    mesh,=json.loads(validate(cat['models'][tag]))['meshes']
    if tag=='80C31A15':
        assert [(p['part'],p['render_stage'],p['primitive_type']) for p in mesh['parts']]==[(0,7,5),(3,7,5),(5,7,5)]
    for buf in mesh['buffers']:
        if buf['role']=='single_pass_skinning':
            assert tag=='80C31A15' and buf['tag']=='80C3A649' and mesh['rigid_joint']==0
            continue
        for key in ('header','payload'):validate(cat['model_buffers'][buf['tag']][key])
print('Validated',len(seen),'aspect source sequences and audio media')
if len(sys.argv)>2:
    log=Path(sys.argv[2]).read_text('utf-8-sig',errors='replace')
    assert '[VoidFx] PASS output=' in log and 'BUILD SUCCESSFUL' in log and '[VoidFx] FAIL' not in log
    assert re.findall(r'axes tick=(\d+) count=(\d+)',log)==[('74','3'),('95','2'),('139','2')]
    cases={}
    for item,tick,hp,player,melee,grenade,ability,carry in re.findall(
            r'fixture item=(\d+) tick=(\d+) target=(\S+) hp=(\S+) melee=(\d+) grenade=(\d+) class=(\d+) carry=(\w+)',log):
        cases.setdefault(item,{})[int(tick)]=(float(hp),float(player),int(melee),int(grenade),int(ability),carry)
    def values(item,idx,*ticks):return [cases[str(item)][t][idx]for t in ticks]
    assert len(cases)==5
    assert '[VoidFx] GL errors=0' in log
    assert 'siphon primed=true' in log
    # Render and server clocks can diverge during frame capture.
    pulses=[case[0] for tick,case in sorted(cases['2299867342'].items()) if 24<=tick<=80]
    diffs=[a-b for a,b in zip(pulses,pulses[1:]) if a!=b]
    assert len(diffs)==3 and all(abs(d-7/3)<.001 for d in diffs),pulses
    release=97 if 'click=key.keyboard.z' in log else 45
    assert values(1016030582,0,24)[0]>values(1016030582,0,release)[0]
    mid_release='[VoidFx] mixed tick=' in log
    alternate='equipped_sword active, no block/reload attack' in log
    if release==97:
        assert re.findall(r'\[VoidFx\] click=key\.(\S+)',log)==[
            'keyboard.z','keyboard.v','keyboard.v','keyboard.v','keyboard.c','keyboard.c','keyboard.f',
            'mouse.right','mouse.left','mouse.left','mouse.right','mouse.right','keyboard.f22' if alternate else 'mouse.left','mouse.right']+(
                ['mouse.right','keyboard.f23' if alternate else 'mouse.right'] if mid_release else ['mouse.right'] if 'relic expired, original hand restored' in log else ['mouse.right','mouse.right'] if 'relic stance tick=' in log else [])
        if 'pickup ack age=' in log:
            assert re.findall(r'pickup ack age=(\d+) waited=\d+ remaining=(\d+)',log)==[('86','2'),('156','1'),('211','0')]
        if 'relic stance tick=' in log:
            assert 'hands=empty axes unchanged=' in log and 'separate landings=' in log
            assert re.findall(r'relic stance tick=(\d+)',log)==['224','241','256']
        assert 'event=WAVE' in log and '[VoidFx] GL errors=0' in log
        assert 'siphon extra target=' in log
        assert 'event=AIR_SLASH' in log and 'event=AIR_THROW' in log
        assert values(4260353955,5,164,174,203)==['true','true','false']
        beforeAir,afterAir,afterThrow=values(4260353955,0,164,174,203)
        assert beforeAir>afterAir>afterThrow
        assert values(1016030582,3,74)[0]>values(1016030582,3,45)[0]
    assert min(values(2209081648,1,60,74))>values(2209081648,1,45)[0]
    assert values(2209081649,3,45)[0]-values(2209081649,3,74)[0]>45
    assert values(2299867342,4,45)[0]-values(2299867342,4,74)[0]>45
    assert values(4260353955,5,90,101,114,138)==['true','true','true','false']
    hp=values(4260353955,0,90,101,114,138)
    assert all(a>b for a,b in zip(hp,hp[1:])),hp
    if release==97:
        print('Air strike and rethrow',beforeAir,afterAir,afterThrow)
    print('Five fixtures and two ground slash impacts checked',hp)
    captures=Path(re.search(r'\[VoidFx\] PASS output=(.*)',log)[1].strip())
    seqs={r['sequence']['sequence']for r in by_phase.values()}
    expected_audio={(x['sequence'],x['work'],x['sound'])for x in audio['works']if x['sequence'] in seqs}
    if 'relic expired, original hand restored' not in log:
        expected_audio={e for e in expected_audio if e[0] not in ('80C35A29','80C35AF4')}
    else:
        assert len(expected_audio)==32
        if 'relic exhausted test' in log:
            assert re.findall(r'relic exhausted test tick=\d+ remaining=(\d+)',log)==list('543210')
        else:assert len(re.findall('relic expiry tick=',log))==(2 if mid_release else 5)
    if 'local ground expiry fixture' in log:
        events=re.findall(r'\[VoidRelicWork\] id=(\d+) seq=80c35aed work=(\d+) kind=(\d+) seconds=([0-9.]+) held=([0-9.]+)',log)
        opposing='opposing team ground expiry fixture' in log
        other=(1<<63)-4
        all_work={int(w)for _,w,_,_,_ in events}
        for kind in [2,4,5,33]:
            wanted={w['index']for w in effect['sequence']['works']if w['kind']==kind}
            if not opposing:wanted-={21,22,23}
            if mid_release:
                # Released after 4s gate but before 2s. Reject late held-only starts.
                assert 2<min(float(left)for _,_,_,left,h in events if float(h)==1)<4
                wanted-={10,12,13,14}
            actual={int(w)for _,w,k,_,_ in events if int(k)==kind}
            assert actual==wanted,(kind,actual^wanted)
        for owner,w,k,remaining,held in events:
            if int(w)in [21,22,23]:assert int(owner)==other and float(held)==0
            if int(w)in [6,10,14,16,18,20]:
                expected_seconds={6:4,10:2,14:1,16:4,18:2,20:1}[int(w)]
                assert expected_seconds-1<float(remaining)<=expected_seconds+0.0001
                assert float(held)==(int(w)<16)
        print("Timed relic works",sorted(all_work),"opposing team",opposing)
    if 'relic audio tick=' in log:
        sound_events=re.findall(r'relic audio tick=(\d+) id=(\d+) seq=(\w+) work=(\d+) host=(-?\d+)',log)
        starts=[(int(age),key,host) for age,key,seq,work,host in sound_events if seq=='80c35b0d']
        assert len(starts)==3 and len({key for _,key,_ in starts})==3,starts
        # Audio callbacks can precede the next fixture age increment. Bracket
        # them with observed held/released samples on the same client clock.
        assert 128<=starts[0][0]<139 and 191<=starts[1][0]<203,starts
        if 'relic exhausted test' in log:
            assert 495<starts[2][0]<=507,starts
        elif mid_release:
            assert 453<=starts[2][0]<460,starts
            assert re.findall(r'mixed tick=(\d+) local=(\w+)',log)==[('335','CLASH'),('367','AIR_SLASH'),('399','AIR_SLASH')]
            assert [float(x) for x in re.findall(r'adjustment source=.*? result=([.\d]+)',log)]==[5,10,10,7,10,10,10,10,10]
            lens={int(t):(float(h),owns)for t,h,owns in re.findall(r'lens tick=(\d+) horizontal=([.\d]+) owns=(\w+)',log)}
            assert lens[447]==(80,'true') and lens[524]==(0,'false')
            assert min(h for h,_ in lens.values()if h>0)==77 and any(77<h<80 for h,_ in lens.values())
            assert any((k,q,w,h)==(starts[2][1],'80c35a29','3',starts[2][2])for _,k,q,w,h in sound_events)
        else:
            assert 501<starts[2][0]<=529,starts
        for age,key,host in starts[:2]:
            assert any(int(t)<age and (k,q,h)==(key,'80c35a29',host) for t,k,q,w,h in sound_events),sound_events
        if alternate:
            mix=re.findall(r'mix tick=(\d+) tag=(\w+) host=(-?\d+) leaf=(\w+) dt=(-?[.\d]+) fade=([.\d]+)',log)
            history=[(tag,float(dt),float(fade))for _,tag,host,leaf,dt,fade in mix if host==starts[2][2]]
            assert [(tag,dt)for tag,dt,fade in history if dt<0]==[('80d4c2c5',-1),('80d4c308',-1)],history
            steps=[(dt,v)for tag,dt,v in history if tag=='80d4c2c5' and dt>=0]
            assert steps[0]==(0,1) and steps[-1][1]==0 and steps[-1][0]>=.09999,steps
            assert all(abs(max(0,1-10*dt)-v)<.0001 for dt,v in steps),steps
            print('Interrupted countdown, no deferred replay',history)
        print('Release hosts',starts)
    pcm=set()
    for path in captures.glob('*.pcm'):
        seq,work,sound,channels=path.stem.upper().split('-')
        if seq not in seqs:continue
        buf=path.read_bytes()
        assert len(buf)%(2*int(channels))==0 and any(buf),path
        pcm.add((seq,int(work),sound))
    if 'injected relic clash presentation' in log or 'reciprocal relic clash target=' in log:
        assert {int(x) for x in re.findall(r'sequence=80d8282b work=(\d+)',log)}==set(range(13))
        assert len(re.findall('sequence=80c35b0d work=1 kind=6',log))==3
    elif 'relic camera tick=' in log:
        assert len(re.findall('sequence=80c35b0d work=1 kind=6',log))==3
        assert 'sequence=80d8282b' not in log
    else:
        expected_audio={e for e in expected_audio if e[0]!='80C35B0D'}
    player_only={('80C34122',1,'80D4AFF0')}
    expected_capture=expected_audio if 'injected local player recipient' in log else expected_audio-player_only
    print('Captured',len(pcm),'of',len(expected_audio),'audio works, missing',sorted(expected_audio-pcm))
    assert pcm==expected_capture, (expected_capture-pcm,pcm-expected_capture)
