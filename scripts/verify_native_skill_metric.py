"""Re-read the common eye-height anchor and its current original consumer.

Development source diagnostic only. The tiny original read block executes in
scratch memory; socket selection, camera providers and the game do not run.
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
from trace_player import array,resource,u32
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from trace_current_named_socket_consumers import native_local_read

PINS={
    '80C304B0':'0e024b9be3a40209f4842f550ac419f4b6b246b8d1794e38f7cbcd3ec63b20e1',
    '80C3ACBF':'a99e9cdd5e9009e3b27440bb16006117a9dc2ed63a0ee7f1342317650dc6e0a9',
    '80C3ABDE':'42d7fb1cccf93d1141fb5ecbd1e64bb4320656d25a1b280d9824cff8373a8afc'}

def f32(x):return struct.unpack('<f',struct.pack('<f',x))[0]
def sha(x):return hashlib.sha256(x).hexdigest()
def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,default=_project_path(ROOT/'build/native-skill-metric-anchor-check.json'));a=p.parse_args()
    raw=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/raw');data={}
    for tag,digest in PINS.items():
        data[tag]=(raw/(tag+'.bin')).read_bytes();assert sha(data[tag])==digest
    actor,component,skeleton=(data[k]for k in('80C304B0','80C3ACBF','80C3ABDE'))
    assert{0x80C3ACBF,0x80C3ABDE}<={u32(actor,at)for at in array(actor,8,12)}
    definition=resource(component,24);assert definition==(0x8080819D,424)
    rows=array(component,definition[1]+0xB8,48);selected=[at for at in rows if u32(component,at+40)==0x973771A3];assert selected==[2176]
    offset=selected[0];row=component[offset:offset+48];v=struct.unpack('<8f4I',row)
    assert v[:4]==(0,0,0,1)and v[4:6]==(0,0)and struct.unpack_from('<I',row,24)[0]==0x3FD47AE2 and v[8:10]==(0,0)
    assert abs(v[7]-1)<1e-6
    origin=resource(skeleton,24)[1];nodes=array(skeleton,origin+0x90,16);bind=array(skeleton,origin+0xA0,32)
    parent=struct.unpack_from('<Iiii',skeleton,nodes[v[9]]);parent_bind=struct.unpack_from('<8f',skeleton,bind[v[9]])
    assert parent[0]==0xE5685C1A and parent[1]==-1 and parent_bind==(0,0,0,1,0,0,0,1)
    metric=_project_path(ROOT/'src/main/resources/data/destiny2mod/native_skill_metric.json');m=json.loads(metric.read_text('utf8'))
    assert m['policy']=='DEFAULT_GUARDIAN_CAMERA_TO_MC_STANDING_EYE'and not m['native_metre_claim']and not m['dynamic_camera_recovered']
    anchor=m['source_anchor'];assert anchor['component_sha256']==PINS['80C3ACBF']and anchor['row_bytes_hex']==row.hex()and anchor['translation_z']==v[6]
    n=CurrentNativeIndex(_project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    registry=registrations(n,0xEB9A8C,0xEBAC66)
    getter=next(r for r in registry if r['descriptor']=='0x1432d40f0')
    assert getter['methods'][0]['callback']=='0x140ce9560'and n.image[0xCE9560:0xCE9565].hex()=='488d4130c3'
    checks=[]
    for at,want in[(0x17E82F3,'mov eax, dword ptr [rip + 0x10ab5cf]'),(0x17E8329,'call 0x140b9f230')]:
        ins=next(n.md.disasm(n.image[at:at+16],BASE+at));actual=ins.mnemonic+' '+ins.op_str;assert actual==want
        checks.append(dict(rva=f'{at:08X}',instruction=actual,raw=ins.bytes.hex()))
    assert u32(n.image,0x28938C8)==0x973771A3
    receipt=dict(schema=1,status='PASS_DEVELOPMENT_SOURCE_ANCHOR',source_raw_sha256=PINS,
        source_image_sha256=n.sha256,source_metric=dict(path=str(metric),sha256=sha(metric.read_bytes())),
        named_row=dict(file_offset=offset,raw48=row.hex(),quaternion=v[:4],translation_scale=v[4:8],condition20=v[8],parent24=v[9],name28=f'{v[10]:08X}',opaque2C=f'{v[11]:08X}'),
        parent_root=dict(index=0,name_hash=f'{parent[0]:08X}',parent=parent[1],object_bind=parent_bind),
        actual_reader=checks,component_getter=dict(rva='00CE9560',raw='488d4130c3',operation='this+30'),
        isolated_original_read_block=native_local_read(n),
        common_metric=dict(mc_standing_eye_height=f32(m['mc_standing_eye_height']),source_default_eye_height=v[6],source_units_per_block_float32=f32(v[6]/f32(m['mc_standing_eye_height'])),formula='source default root-to-fp_camera / MC standing eye height; one uniform ratio'),
        boundaries=['Default row and original static reader are proved; actual live row selection and dynamic camera overrides remain unknown.',
            'Calibration is an explicit MC same-reference policy, not a native metre or complete standing body-height claim.',
            'Parent bind has unit scale. Live actor world instance scale is not asserted recovered.',
            'Scratch execution exercises only the original local-row read block; no query/provider/game execution or visual acceptance.'])
    a.out.parent.mkdir(parents=True,exist_ok=True);blob=(json.dumps(receipt,ensure_ascii=False,indent=2)+'\n').encode();a.out.write_bytes(blob)
    print(json.dumps(dict(path=str(a.out),sha256=sha(blob),status=receipt['status'],metric=receipt['common_metric'])))
if __name__=='__main__':main()
