"""Join current3653+78 expression to its original trigonometric consumer.

This is source/math data-flow evidence, not a live skill or event decoder.
Original imports are identified inside their terminated current PE ILT;
no imported function or game DLL is executed or replaced.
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

sys.dont_write_bytecode=True
PROJECT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(PROJECT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline')]
from divinity_current_native_index import CurrentNativeIndex,BASE
from capstone.x86_const import X86_OP_MEM,X86_REG_RIP

IMAGE='build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin'
IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
PINS={
 'build/current-snare-expression-caller-20261011/root_replay/snare_expression_caller_contract.json':'faba326247db284bebde4be4663f514d45e99c3a7a1e48dcf20b3f67e8f7bb65',
 'build/current-snare-vector-constants-20261011/run2/snare_vector_constant_receipt.json':'5ec000036ec0d5eba6eb7c534a0a8aac133e7a463910465e08f7c96480e8ae2e',
}


def need(v,msg):
    if not v:raise ValueError(msg)


def sha(p):
    return hashlib.sha256(p.read_bytes()).hexdigest()


def run(out):
    need(not out.exists(),'Refuse existing output')
    for rel,h in PINS.items():need(sha(_project_path(PROJECT/rel))==h,'Source evidence drift: '+rel)
    n=CurrentNativeIndex(_project_path(PROJECT/IMAGE),IMAGE_SHA)
    out.mkdir(parents=True)
    instructions={}
    functions=[]
    for entry in (0x10426D0,0x1042C50,0x10438C0,0x1042620):
        parts=n.dump(entry,out/f'{entry:08X}.asm')
        for a,z,u in parts:
            for i in n.md.disasm(n.image[a:z],BASE+a):instructions[i.address-BASE]=i
        functions.append(dict(entry_rva=f'{entry:08X}',parts=[dict(start=f'{a:08X}',end=f'{z:08X}',sha256=hashlib.sha256(n.image[a:z]).hexdigest()) for a,z,u in parts],
                              assembly_sha256=sha(out/f'{entry:08X}.asm')))
    owner=n.owners[n.entry(0x662F20)[0]]
    for a,z,u in n.groups[owner]:
        for i in n.md.disasm(n.image[a:z],BASE+a):instructions[i.address-BASE]=i
    expected={
      0x663616:'movaps xmm7, xmmword ptr [rip + 0x29cc353]',
      0x663679:'call 0x1410426d0',
      0x663682:'lea rcx, [rbx + 0x78]',
      0x663686:'movaps xmm6, xmmword ptr [rip + 0x29cc2d3]',
      0x663699:'mulps xmm7, xmmword ptr [rax]',
      0x6636A2:'cmpleps xmm1, xmm0',
      0x6636AD:'andnps xmm2, xmmword ptr [rip + 0x29cc2cc]',
      0x6636BA:'mulps xmm2, xmm7',
      0x6636C1:'call 0x140442c60',
      0x6636CE:'mulps xmm6, xmmword ptr [rax]',
      0x6636D5:'call 0x141042c50',
      0x6636E5:'call 0x1410438c0',
      0x663704:'call 0x141042620',
      0x663717:'movaps xmmword ptr [rbp], xmm0',
      0x1042C61:'call 0x141aaff9a',
      0x10438D1:'call 0x141aaffac',
    }
    checks=[]
    for at,text in expected.items():
        i=instructions[at];need(i.mnemonic+' '+i.op_str==text,'Original dataflow instruction differs')
        checks.append(dict(rva=f'{at:08X}',instruction=text,raw_hex=i.bytes.hex()))
    pe=struct.unpack_from('<I',n.image,0x3C)[0]
    import_at,import_size=struct.unpack_from('<II',n.image,pe+24+112+8)
    imports=[]
    for thunk,wanted in ((0x1AAFF8E,'acosf'),(0x1AAFF9A,'cosf'),(0x1AAFFAC,'sinf')):
        i=next(n.md.disasm(n.image[thunk:thunk+6],BASE+thunk))
        op=i.operands[0]
        need(i.mnemonic=='jmp' and op.type==X86_OP_MEM and op.mem.base==X86_REG_RIP,'Original import thunk differs')
        slot=i.address+i.size+op.mem.disp-BASE;matches=[]
        for at in range(import_at,import_at+import_size,20):
            oft,stamp,chain,dll,ft=struct.unpack_from('<5I',n.image,at)
            if not any((oft,stamp,chain,dll,ft)):break
            count=0
            while count<1024 and struct.unpack_from('<Q',n.image,oft+count*8)[0]:count+=1
            need(count<1024,'Unterminated current import table')
            if ft<=slot<ft+count*8 and (slot-ft)%8==0:
                ix=(slot-ft)//8;hint=struct.unpack_from('<Q',n.image,oft+ix*8)[0]
                need(not hint>>63,'Unexpected ordinal import')
                name=n.image[hint+2:n.image.index(0,hint+2)].decode('ascii')
                dllname=n.image[dll:n.image.index(0,dll)].decode('ascii')
                matches.append(dict(thunk_rva=f'{thunk:08X}',thunk_raw6_hex=n.image[thunk:thunk+6].hex(),
                    descriptor_rva=f'{at:08X}',descriptor_raw20_hex=n.image[at:at+20].hex(),dll=dllname,
                    terminated_count=count,slot_ordinal=ix,iat_rva=f'{slot:08X}',
                    lookup_rva=f'{oft+ix*8:08X}',lookup_raw8_hex=n.image[oft+ix*8:oft+ix*8+8].hex(),name=name))
        need(len(matches)==1 and matches[0]['name']==wanted and matches[0]['dll']=='api-ms-win-crt-math-l1-1-0.dll',
             'Exact math import identity differs')
        imports.extend(matches)
    constants=json.loads((_project_path(PROJECT/next(k for k in PINS if 'constant' in k))).read_text(encoding='utf-8'))
    need(constants['executed_instructions']==12 and constants['native_stubs']==[], 'Original constants not executed')
    report=dict(status='PASS_current3653_field78_angular_consumer_static_join',tool_sha256=sha(_project_path(Path(__file__))),
        image=dict(path=IMAGE,sha256=IMAGE_SHA),evidence_inputs=PINS,functions=functions,
        checked_instructions=checks,exact_current_imports=imports,
        constants=[dict(destination=w['destination_rva'],bits=w['after_raw16_hex'],source=w['source_rva']) for w in constants['writers']],
        source_dataflow=dict(
            input='XY-derived vector quantity ->10426D0 ->clamped scalar ->acosf; multiply57.295780181884766, select sign using localZ, pass to original source+78 expression',
            output='Original expression result *0.01745329238474369 ->cosf/sinf scalar broadcast ->1042620 consumes localvector, normalized axis and the two trig outputs ->replace localvector',
            source_expression_math_role='angular scalar used by a vector rotation consumer; not demonstrated phase timing or solved bone pose',
            degree_unit_inference='The paired current literals and acosf/cosf/sinf dataflow support degrees at the+78 expression boundary; this is a mathematical interpretation of the original operations, not a gameplay phase or axis name.',
            actual_actor_vector_source='still unresolved',actual_game_vector_values_observed=False),
        boundaries=dict(native_or_imported_functions_executed_in_this_probe=False,
            original_constant_writers_executed_in_separate_pinned_receipt=True,
            native_code_modified=False,math_calls_stubbed=False,
            protected_entry_or_source_type_admission_executed=False,
            actual_skill_activation_or_release_or_hit_verified=False,
            exact_game_math_precision_verified=False,
            named_yaw_pitch_or_target_coordinate_system_verified=False,
            source_clip_or_FP_TP_binding_verified=False,MOD_or_user_assets_modified=False))
    p=out/'snare_angular_consumer_contract.json'
    p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(status=report['status'],receipt=str(p),sha256=sha(p),imports=[x['name'] for x in imports]),indent=2))


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    run(parser.parse_args().out.resolve())
