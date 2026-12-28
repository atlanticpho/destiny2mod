"""Re-read selected Incendiary/Fusion/Thermite/Swarm spark bound source branches.

Static development diagnostic. No game, native callback or shader is executed;
the uninitialized mapped global is resolved through its actual constant writer.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[1]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/p))for p in('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest')]
from trace_player import array,resource
from divinity_current_native_index import CurrentNativeIndex,BASE
import solar_cpu_opcode_decoder as decoder

CPU=_project_path(Path('E:/A2/fusion_source_20261016_run1/inputs/raw/80C30525.bin'))
PARTICLE=_project_path(Path('E:/A2/fusion_source_20261016_run1/particles/raw/80C32085.bin'))
CONTRACT=_project_path(ROOT/'src/main/resources/data/destiny2mod/native_solar_spark_source_bounds.json')
CPU_SHA='bcd7f192f150fba9160b91c5c7a9318b5107d579e9f0edd77db2160720dba068'
PARTICLE_SHA='327dbe250e5684967ad8a30a34fe0f767f8843b7e93f8f4bb7211df54af21b4d'
SEQUENCES=[('incendiary',2581086849,'80C378C2',4,10376,10672,11142,11200,'fa44d39d36e9da4c05a6bbf071869b50ac45d51a2de2ccc5b497244c5ba029cb'),
           ('fusion',1013086087,'80C3CABF',6,16216,16512,33846,33920,'2566d8a9209ca8c7663155e8b3276b685e2f6a828eaf53ec97f0831b61d68694')]
ADDITIONAL=[dict(family='thermite',version=8,item=3969294337,particle='80C394D2',cpu='80C394C3',
    cpu_sha='0cc7be05e7a2560fd611913931994216fe90e560591dde37163f46f00390597d',
    ast_sha='48ffa3f0ec4be6fdce3c106ea5df84c2eea64517f7d1fd2e0a8ece384264589f',
    particle_sha='f7e4a58f59e5968da4b0ebc7c4158552d33281fc601fa3e3c49e5a895d7a1dcf',
    selectors=[1,0,0,2],spans=[0,3,3,1],slots=['80C394C3','80C394C4','80C394C7','80C394CA','80C394CD'],
    sequence='80C394D3',sequence_path='E:/A2/thermite_source_20261015_run1/impact_components/raw/80C394D3.bin',
    sequence_sha='64ef4217ce98b16d6014aab6411a086ae799596fbe5c37c1d8fe43683a7f5d9f',
    work=21,offset=27080,row=27376,work_flags=32,work_selectors=[1,2,4],group=2,group_offset=0x745C,route_offset=0x74B0),
    dict(family='swarm',version=7,item=3199702642,particle='80C33974',cpu='80C3396B',
    cpu_sha='8a7081126855263dd55642493fb44d5efbe8fe0d9537a740f9690fe3e42d7cc2',
    ast_sha='89a23ce2d495a9caaef83e529849395c2b3b1fd442b36d6f2f2b6d9a7924fea5',
    particle_sha='cbc0c609849258033387522296b0826eaa2538c8aeb6f962645ce95b8ff266a5',
    selectors=[1,0,0,0,2],spans=[0,4,4,1],slots=['80C3396B','80C3396C','80C304E7','80C33972','80C33973'],
    sequence='80C3B0F0',sequence_path='E:/A2/swarm_source_20261016_run1/child_contact_components/raw/80C3B0F0.bin',
    sequence_sha='3d41fd622cde333f9d889ae4b746630e6435859500cfe7f03c32b35c28565c72',
    work=8,offset=10968,row=11264,work_flags=0,work_selectors=[3,4,2],group=4,group_offset=0x5F28,route_offset=0x5F90)]

def sha(data):return hashlib.sha256(data).hexdigest()
def serialized(value):return (json.dumps(value,ensure_ascii=False,indent=2)+'\n').encode()

def derive():
    raw=CPU.read_bytes();assert sha(raw)==CPU_SHA
    p=PARTICLE.read_bytes();assert sha(p)==PARTICLE_SHA
    slots={f'{offset:02X}':f'{struct.unpack_from("<I",p,offset)[0]:08X}'for offset in(0,8,12,20,24)}
    assert slots=={'00':'80C30525','08':'80A5AE06','0C':'80A5AE03','14':'80C32083','18':'80C30521'}
    ast=decoder.decode(raw);assert ast['source_sha256']==CPU_SHA
    assert ast['geometry_mode']==0 and ast['birth_transform']==2 and ast['render_transform']==1
    assert ast['descriptors'][16]==[2,3] and ast['descriptors'][51]==[5,9]
    assert list(raw[i]for i in array(raw,0x18,1))==[0,1]
    assert list(raw[0x38:0x3C])==[0,1,1,1]
    assert ast['stages'][0][1]['target']==[2,0,7]
    selected=[]
    extra_particles=[];extra_cpus=[]
    for family,item,tag,work,offset,row,group,route,digest in SEQUENCES:
        path=_project_path(Path(f'E:/A2/{family}_source_20261016_run1/impact_components/raw/{tag}.bin'));data=path.read_bytes()
        assert sha(data)==digest;_,definition=resource(data,24)
        assert array(data,definition+0x230,6)[1]==group and array(data,definition+0x240,16)[1]==route
        assert struct.unpack_from('<4BH',data,group)==(1,1,1,1,63)
        assert struct.unpack_from('<4BH',data,route)==(0,1,1,0,63)
        assert data[offset+28]==4 and struct.unpack_from('<I',data,offset+8)[0]==0
        assert struct.unpack_from('<2f',data,offset+12)==(struct.unpack('<f',bytes.fromhex('022b073d'))[0],)*2
        assert struct.unpack_from('<2f',data,offset+20)==(struct.unpack('<f',bytes.fromhex('17b7d138'))[0],)*2
        assert struct.unpack_from('<I',data,row)[0]==2 and struct.unpack_from('<Ii',data,row+16)==(0x80C32085,-1)
        selector=row+16+struct.unpack_from('<q',data,row+8)[0]
        assert data[selector+8:selector+10]==b'\x01\x02'
        selected.append(dict(inventory_hash=item,sequence=tag,sequence_sha256=digest,work=work,work_offset=offset,
            particle_row_offset=row,work_selectors=[1,2],source_route_group=1,group_offset=group,route_offset=route,
            actual_route_kind=0,actual_route_count=1))
    for case in ADDITIONAL:
        base=_project_path(ROOT/f'src/main/resources/assets/destiny2mod/native_skills/{case["family"]}_full/source_run{case["version"]}')
        source=(base/f'cpu/{case["cpu"].lower()}.bin').read_bytes()
        ast_path=base/f'cpu/{case["cpu"].lower()}.json';ast_blob=ast_path.read_bytes();parsed=json.loads(ast_blob)
        assert sha(source)==case['cpu_sha'] and sha(ast_blob)==case['ast_sha']
        decoded=decoder.decode(source)
        assert decoded['source_sha256']==parsed['source_sha256']==case['cpu_sha']
        assert decoded['geometry_mode']==0 and decoded['birth_transform']==3 and decoded['render_transform']==2
        assert list(source[i]for i in array(source,0x18,1))==case['selectors']
        assert list(source[0x38:0x3C])==case['spans'] and struct.unpack_from('<I',source,0x44)[0]==0x10894
        part=(base/f'particle/{case["particle"].lower()}.bin').read_bytes();assert sha(part)==case['particle_sha']
        extra_slots={f'{offset:02X}':f'{struct.unpack_from("<I",part,offset)[0]:08X}'for offset in(0,8,12,20,24)}
        assert list(extra_slots.values())==case['slots']
        data=_project_path(Path(case['sequence_path'])).read_bytes();assert sha(data)==case['sequence_sha']
        _,definition=resource(data,24);group=case['group'];row=case['row'];offset=case['offset']
        assert array(data,definition+0x230,6)[group]==case['group_offset']
        assert array(data,definition+0x240,16)[group]==case['route_offset']
        assert struct.unpack_from('<4BH',data,case['group_offset'])==(group,1,group,1,63)
        assert struct.unpack_from('<4BH',data,case['route_offset'])==(11,group,1,0,63)
        assert data[offset+28]==4 and struct.unpack_from('<I',data,offset+8)[0]==case['work_flags']
        assert struct.unpack_from('<I',data,row)[0]==3
        assert struct.unpack_from('<Ii',data,row+16)==(int(case['particle'],16),-1)
        selector=row+16+struct.unpack_from('<q',data,row+8)[0]
        assert list(data[selector+8:selector+11])==case['work_selectors']
        # 77C6CE -> 77C6E1 reads selectors[birth_span.first], not derived-transform selection.
        physical=case['selectors'][case['spans'][0]];assert physical==1
        assert case['work_selectors'][physical]==group
        selected.append(dict(inventory_hash=case['item'],sequence=case['sequence'],sequence_sha256=case['sequence_sha'],
            work=case['work'],work_offset=offset,particle_row_offset=row,work_selectors=case['work_selectors'],
            source_route_group=group,group_offset=case['group_offset'],route_offset=case['route_offset'],
            actual_route_kind=11,actual_route_count=1))
        extra_particles.append(dict(tag=case['particle'],sha256=case['particle_sha'],slots=extra_slots))
        extra_cpus.append(dict(tag=case['cpu'],sha256=case['cpu_sha'],ast_sha256=case['ast_sha'],geometry_mode=0,
            selectors=case['selectors'],birth_span=case['spans'][:2],render_span=case['spans'][2:],
            actual_first_physical_selector=physical,derived_transform_is_not_the_bound_selector=True,
            source_flags_44='00010894',spatial_cull_padding=struct.unpack_from('<f',source,0x12C)[0]))
    n=CurrentNativeIndex(_project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    expected={
        0x396E0:'movdqa xmm0, xmmword ptr [rip + 0x21a4da8]',
        0x396E8:'movdqa xmmword ptr [rip + 0x2ff61c0], xmm0',
        0x18FCDE8:'call 0x14077c010',
        0x77C05F:'movzx eax, byte ptr [rbx + 0xd0]',0x77C077:'movzx r10d, byte ptr [rcx + r9*2]',
        0x77C08F:'shr eax, 9',0x77C094:'je 0x14077c1a7',
        0x77C6CE:'movzx eax, byte ptr [rbx + 0x38]',0x77C6E1:'movzx eax, byte ptr [rcx]',
        0x77C6E4:'mov byte ptr [rdi + 0xd0], al',
        0x77C1AD:'and r8d, 0x20002',0x77C1CB:'cmp r8d, 0x20002',0x77C1D2:'jne 0x14077c238',
        0x77C238:'movaps xmm0, xmmword ptr [rip + 0x28b3671]',
        0x77C23F:'andnps xmm0, xmmword ptr [r14 + 0x10]',0x77C244:'movups xmmword ptr [rbx], xmm0',
        0x77C247:'cmp r12, 1',0x77C24B:'jbe 0x14077c2a6',
        0x77C3C8:'je 0x14077c3f4',0x77C3CF:'jne 0x14077c3f4',
        0x77C82B:'mov eax, dword ptr [rbx + 0x12c]',0x77C831:'mov dword ptr [rdi + 0x8c], eax',
        0x18FCD96:'movss xmm0, dword ptr [rbx + 0x8c]',0x18FCDF4:'call 0x14077c8e0',
        0x77CA01:'addps xmm3, xmmword ptr [rdx]',
        0x18FD5CE:'call 0x141911e60',0x18FD61A:'mov edx, 0x33',0x18FD61F:'call 0x14075b300',
        0x38FAA4:'mov edx, 0x33',0x38FAA9:'call 0x14075b300',
        0x1911E74:'shufps xmm5, xmm5, 0xff',0x1911EDA:'subps xmm3, xmm5',0x1911F58:'movss dword ptr [rax], xmm3'}
    checks=[]
    for at,want in expected.items():
        ins=next(n.md.disasm(n.image[at:at+16],BASE+at,count=1));actual=ins.mnemonic+' '+ins.op_str
        assert actual==want,(hex(at),actual,want)
        checks.append(dict(rva=f'{at:08X}',instruction=actual,raw=bytes(ins.bytes).hex()))
    assert struct.unpack_from('<4I',n.image,0x21DE490)==(0,0,0,0xFFFFFFFF)
    return dict(schema=2,source_version='245048.26.10.05.2202.v500_live.main',source_image_sha256=n.sha256,
        selected_particle=dict(tag='80C32085',sha256=PARTICLE_SHA,slots=slots),
        selected_cpu=dict(tag='80C30525',sha256=CPU_SHA,geometry_mode=0,selectors=[0,1],birth_span=[0,1],render_span=[1,1]),
        additional_selected_particles=extra_particles,additional_selected_cpus=extra_cpus,
        selected_work_callers=selected,
        runtime_conditions=dict(single_actual_birth_pose=True,geometry_mode=0,previous_bound_merge_mask='00020002',
            previous_bound_merge_selected=False,alternate_metadata_bound='bit9 must be clear',
            separate_caller_bound_override='bit13 && !bit12 is not admitted'),
        result=dict(center='actual birth pose position.xyz',radius_source_units=0,
            consumer='1911E60 -> 75B300 descriptor51 -> bank5[2].y -> Generic26/2.y -> original spark curves'),
        separately_authored_spatial_cull_padding=dict(cpu_offset='12C',value=struct.unpack_from('<f',raw,0x12C)[0],
            effect_offset='8C',consumer='77C8E0 adds to the separate spatial cull bound; not effect first-vector w'),
        mask_initializer=dict(rva='000396E0',source_rva='021DE490',destination_rva='0302F8B0',actual_words=[0,0,0,0xFFFFFFFF],
            original_partial_snapshot_zero_is_not_the_initialized_value=True),
        original_instruction_assertions=checks,
        boundaries=['Only C32085/C30525, C394D2/C394C3 and C33974/C3396B in the actual single-pose non-merging branch are implemented.',
            'Other CPU programs, multiple locations, the old-bound merge branch and separate caller-bound override retain explicit MC policy.',
            'No unnamed +1C state or unknown parent input is supplied or assigned a native meaning.',
            'Source width multiplier remains 1. Source visual payloads, shaders, births and curves are not changed.',
            'This proof does not establish visual completion or user acceptance.'])

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--write-contract',action='store_true')
    p.add_argument('--out',type=Path,default=_project_path(ROOT/'build/solar-spark-source-bounds-check.json'));a=p.parse_args()
    contract=derive();blob=serialized(contract)
    if a.write_contract:CONTRACT.write_bytes(blob)
    assert CONTRACT.read_bytes()==blob,'Current runtime contract differs from fresh native/source derivation'
    helper=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSparkSourceBounds.java')
    text=helper.read_text(encoding='utf-8');assert CPU_SHA in text and '(actualFlags&0x20002)==0x20002' in text and 'birthPoses.size()!=1' in text
    for case in ADDITIONAL:assert case['particle'] in text and case['cpu_sha'] in text
    for family in ('Thermite','Swarm'):
        scene=_project_path(ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/Native{family}ParticleScene.java')
        assert scene.read_text(encoding='utf-8').count('NativeSolarSparkSourceBounds.apply(')==2
    assert '(actualFlags&(1<<9))!=0' in text
    receipt=dict(status='PASS_DEVELOPMENT_SOURCE_BRANCH',contract_path=str(CONTRACT),contract_sha256=sha(blob),
        helper_path=str(helper),helper_sha256=sha(helper.read_bytes()),native_instructions=len(contract['original_instruction_assertions']),
        callers=len(contract['selected_work_callers']),visual_acceptance_passed=False)
    a.out.parent.mkdir(parents=True,exist_ok=True);a.out.write_bytes(serialized(receipt));print(json.dumps(receipt))
if __name__=='__main__':main()
