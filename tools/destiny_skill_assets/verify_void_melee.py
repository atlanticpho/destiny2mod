"""Cross-check the packaged Void melee consumers against the local authored routes."""
import argparse
import hashlib
import json
from pathlib import Path
import struct

def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))

def check(runs, assets):
    packet = runs/'void-melee-routing-20261213'
    actor = packet/'actor'
    selection = read(runs/'void-native-field-export-20261212/conditional-key-joins.json')
    edges = {(r['owner'],r['target'],r['field']) for r in read(actor/'typed-links.json')}
    sources = {r['tag']: Path(r['file']) for r in read(actor/'raw-assets.json')}
    def raw(tag):
        path = runs/'void-appearance-missing-20261212/raw'/(tag+'.bin')
        return (path if path.exists() else sources[tag]).read_bytes()
    refs = set()
    for path in [actor/'routes.txt', packet/'check.txt']:
        for line in path.read_text(encoding='utf-8-sig').splitlines():
            if not line.startswith('80'): continue
            owner, at, tag, key = line.split()
            refs.add((owner,int(at),tag,int(key,16)))
    def verify_ref(owner, at, target):
        actual = struct.unpack_from('<IIQ',raw(owner),at-8)
        assert actual[:2] == (0xffffffff,0)
        assert (owner,at,target,actual[2]) in refs
    def component(entity, seq):
        assert (entity,seq,'Components') in edges, (entity,seq)
    for inv, key, owner, offset, field, entity, seq in [
        (2299867342,'1DF38157','80C30FA6',10240,40,'80C33D7B','80C39DF8'),
        (4220332374,'F2CCC305','80A5B1EE',15136,40,'80C3114F','80C36022'),
        (1139822081,'AF27EE11','80C30F9F',10360,40,'80C34D14','80C3DD33'),
        (1139822080,'6FC577F8','80C30F9F',12312,552,'80C3E1E8','80C3E1DA'),
        (4220332375,'F9EA302D','80C37AB6',25152,480,'80C37E1E','80C32D58')]:
        record, = [r for r in selection if r['inventory_hash']==inv and r['parameter_key']==key]
        data = raw(owner)
        offsets = [x['pointer_offset'] for x in record['matches'] if x['owner']==owner]
        assert offset in [i+struct.unpack_from('<q',data,i)[0] for i in offsets]
        verify_ref(owner,offset+field,entity)
        component(entity,seq)
    for root,controller,off,entity,seq in [
        ('80C34D14','80C34D08',5200,'80C351A9','80C3DD43'),
        ('80C34D14','80C34D08',5336,'80C34D18','80C3DD48'),
        ('80C33D7B','80C33D75',3384,'80C3501C','80C39DFF')]:
        component(root,controller)
        verify_ref(controller,off,entity)
        component(entity,seq)
    for owner,pos,entity,seq in [
        ('80C3DD48',15400,'80C31AFC','80C3DD74'),
        ('80C3DD48',16536,'80C34D25','80C3DD74'),
        ('80C3DD48',17528,'80C34D34','80C3DD74'),
        ('80C3DD48',18664,'80C34D7B','80C3DDB6'),
        ('80C32D58',6488,'80D9065F','80D91DD8')]:
        assert any(o==owner and e==entity and f.endswith('reference16@'+str(pos-8)) for o,e,f in edges)
        component(entity,seq)
    verify_ref('80C39DFF',5912,'80C3A420')
    package = assets/'native_skills/void_grenades'
    from bind_void_class_and_snare import snare_from_export
    document = read(package/'phase_sequences.json')
    assert document['item_modifiers']==[snare_from_export(runs)]
    item,=document['item_modifiers']
    writes={w['event']:(w['property'],w['link'],w['base'],w['value']) for w in item['writes']}
    assert writes=={'3DDD50F8':(2,'AF27EE11',0,1),'2748AA34':(5,'AF27EE11',0,1)}
    assert set(item['keys'])=={'AF27EE11','8457AEC4','2748AA34'}
    data = document['rows']
    hit, = [r for r in data if r['phase']=='void_hit']
    assert 2299867342 in hit['inventories']
    cases = {2299867342,4220332374,4220332375,1139822081,1139822080}
    sounds = read(package/'phase_audio.json')
    assert not sounds['unresolved']
    audio = {(w['sequence'],w['work']) for w in sounds['works'] if w['inventory_hash'] in cases}
    emitters = read(package/'emitters.json')
    work = {(w['sequence'],w['work_index']):w for w in emitters['works']}
    selected = [r for r in data if r['inventory'] in cases]
    bodies = {(w['sequence'],w['work']):w for w in read(package/'recipient_materials.json')['works']}
    expected_bodies = {('80D91DD8',i) for i in (11,12,13)} | {('80C3E1DA',i) for i in (25,26,27)}
    assert set(bodies)==expected_bodies | {('80A5B9A5',1)}
    for key,clip in [('BC48B30D','80A8A9BC'),('5BE3C8ED','80A8A9C7'),('B8A94EC3','80A8A9BB')]:
        target, = (assets/'guardian_animations').glob('native_245048_void_*_'+clip[-4:].lower()+'.json')
        profile = read(target)
        assert profile['source_key']==key and profile['source_clip']==clip and profile['target_view']=='tp'
        source = runs.parents[1]/'art/abilities/d2_skills_245048_20261010/raw'/(clip+'.bin')
        assert hashlib.sha256(source.read_bytes()).hexdigest()==profile['source_sha256']
        assert {'leftArm.rotation','leftArm.joint_rotation','rightArm.rotation'} <= set(profile['tracks'])
    assert read(assets/'guardian_fp_profiles.json')['grenade_actions']['5BE3C8ED']['source_clip']=='80A8A5AB'
    counts = [0,0,0]
    for row in selected:
        seq = row['sequence']
        tag = seq['sequence']
        assert hashlib.sha256(raw(tag)).hexdigest()==seq['source']['sha256']
        for route in row['routes']['routes']:
            if route['kind'] in (2,3,4): assert route['name'] in row['root_sockets']
        for w in seq['works']:
            key = (tag,w['index'])
            if tag=='80C39DF8':
                assert row['tracked_target_distance'] and '118C9247' in row['flight_expressions']
            if key in expected_bodies:
                assert w['kind']==5 and row['caster_surface'] and key[1] not in row['timing_only']
                item = bodies[key]
                payload = raw(tag)[w['offset']:w['offset']+288]
                assert payload.hex()==item['original_work'] and payload[32]==255
                assert raw(item['source_resource']).hex()==item['original_definition']
                assert item['required_object_channel_keys']==(['87847466'] if tag=='80D91DD8' else ['6A1BA590'])
            if w['kind']==6:
                assert key in audio
                counts[1]+=1
            elif w['kind']==4:
                counts[0]+=1
                for part in work[key]['particles']:
                    idx = part['dynamic_index']
                    if idx<0: continue
                    proof = part['dynamic_selection_proof']
                    assert proof['last_mask_empty']
                    assert {v['particle'] for v in proof['candidates']} == {row['constant_particle_slots'][idx]}
                    counts[2]+=1
    assert len(selected)==9 and counts==[64,11,4],counts
    print('5 melee abilities, 9 sequences, 64 Work4, 11 Work6, 4 constant dynamic slots')

def verify_live(log_path, side=False):
    import re
    log = log_path.read_text(encoding='utf8', errors='replace')
    assert '[VoidFx] PASS output=' in log and '[VoidFx] GL errors=0' in log
    assert 'BUILD SUCCESSFUL' in log and '/ERROR]' not in log
    passes = re.findall(r'\[VoidFx\] inventory=(\d+) paid=true .*?arc=0 .*?ok=true',log)
    ids = ['2299867342','1139822081','1139822080','4220332374','4220332375']
    if not side:
        assert 'actor=2 works=[] expected=0 ok=true' in log
        ids = ['1514173218','1547656727','1016030582'] + ids
    assert passes==ids,passes
    output = Path(re.search(r'\[VoidFx\] PASS output=([^\r\n]+)',log)[1])
    for i,inv in enumerate(ids,3 if side else 0):
        assert len(list(output.glob(f'actor-{i}-{inv}-tick-*.png')))>=5
    print('Verified',len(passes),'casts in',output)

if __name__=='__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('runs', type=Path)
    parser.add_argument('--log',type=Path)
    parser.add_argument('--side-log',type=Path)
    args = parser.parse_args()
    check(args.runs, Path('src/main/resources/assets/destiny2mod'))
    if args.log: verify_live(args.log)
    if args.side_log: verify_live(args.side_log,side=True)
