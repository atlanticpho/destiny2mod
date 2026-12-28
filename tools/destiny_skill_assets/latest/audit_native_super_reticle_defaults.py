"""Bounded current-source HUD null/default and frozen native visibility evidence.

This does not infer the missing equipment callback or the positive producer of
HUD state+C48. In particular, a null held-program is not a centre-dot selector.
"""
import argparse
import json
from pathlib import Path
import struct
import sys

HERE=Path(__file__).resolve().parent
ROOT=HERE.parents[2]
sys.path[:0]=[str(HERE),str(ROOT/'tools/weapon_pipeline')]
from prepare_native_super_reticles import Source,sha
from source_motion import component_body
from hud_settings import decode_wrapper
from hud_cui_links import decode_layout

IMAGE_SHA='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'


def audit(source_root,image,output):
    from divinity_current_native_index import CurrentNativeIndex,BASE
    native=CurrentNativeIndex(image,IMAGE_SHA)
    checkpoint=json.loads((Path(image).parent/'checkpoint.json').read_text('utf8'))
    source_lock=json.loads((Path(source_root)/'golden-hud-owner/source_lock_245114.json').read_text('utf8'))
    source=Source(source_root)
    data=source.get('80A6801A','80809B06');body,schema=component_body(data)
    if schema!=0x808031B6:raise ValueError('Shared HUD definition differs')
    defaults=[]
    for offset,tag in [(0x110,'80A68012'),(0x128,'80A68013'),(0x140,'80A68015')]:
        if struct.unpack_from('<IIQ',data,body+offset)!=(int(tag,16),1,0):
            raise ValueError('Actual shared default source reference differs')
        raw=source.get(tag,'8080325A')
        defaults.append(dict(source_offset=hex(offset),wrapper=tag,sha256=sha(raw),**decode_wrapper(raw)))
    if [x['program'] for x in defaults]!=[None,None,'80A68014']:
        raise ValueError('Actual default program closure changed')
    layout_bytes=source.get('80A9F033','80803C6F');layout=decode_layout(layout_bytes)
    assignments=[a for a in layout['assignments'] if a['node']==125 and a['port']==0x400]
    wires=[c for c in layout['connections'] if c['target']['node']==125 and c['target']['port']==0x201]
    if len(assignments)!=1 or assignments[0]['value'].get('tag')!='80A9F02F' or len(wires)!=1:
        raise ValueError('Original shared centre-dot source differs')
    if wires[0]['source']!=dict(node=110,raw_node=110,path=[0x805],port=658) or wires[0]['converter'] is not None:
        raise ValueError('Original shared centre-dot visibility is not the actual thud bool')
    getter=struct.unpack_from('<Q',native.image,0x29CE450+146*64+40)[0]
    if getter!=BASE+0xE15EA0:raise ValueError('Actual thud centre-dot getter differs')
    exact=[]
    for rva,wanted in {
        0x7E1C72:'call 0x1407e2590',
        0x7E25FD:'call 0x1404cf3a0',
        0x7E2606:'mov eax, dword ptr [rbx + 0x128]',
        0x7E2668:'call 0x1407b53c0',
        0x7E2671:'mov eax, dword ptr [rbx + 0x140]',
        0x7E2679:'mov eax, dword ptr [rbx + 0x110]',
        0x7E26C9:'call 0x1417ea060',
        0xE15EAA:'movzx eax, byte ptr [rcx + 0xd18]',
        0xE07986:'mov r8d, 0xbc30',
        0xE0798C:'lea rcx, [r14 + 0xd0]',
        0xE07993:'mov rdx, rsi',
        0x7E7F36:'mov byte ptr [r15 + 0xc48], 0',
        0x7E7F65:'mov byte ptr [r15 + 0xc48], 0',
    }.items():
        ins=next(native.md.disasm(native.image[rva:rva+16],BASE+rva))
        if ins.mnemonic+' '+ins.op_str!=wanted:raise ValueError('Actual source instruction changed: '+hex(rva))
        exact.append(dict(rva=hex(rva),raw=ins.bytes.hex(),instruction=wanted))
    report=dict(schema=1,source_build='245114.26.10.13.2000.v500_live.main',native_image_sha256=native.sha256,
        native_executable_sha256=checkpoint['executable_sha256'],current_executable_sha256=source_lock['exe_sha256'],
        native_image_matches_current_executable=checkpoint['executable_sha256']==source_lock['exe_sha256'],
        source_only=True,source_initialized=False,native_code_executed=False,game_started=False,
        shared_component=dict(tag='80A6801A',schema='808031B6',sha256=sha(data)),
        defaults=defaults,default_program_unconditional=False,
        conclusion='Actual non-sprint shared wrappers have null programs. No automatic null-to-dot program branch is established.',
        centre_dot=dict(layout='80A9F033',layout_sha256=sha(layout_bytes),assignment=assignments[0],visibility_wire=wires[0],
                        getter='00E15EA0',thud_field='0xD18',hud_state_field='0xC48',
                        positive_writer_resolved=False,source_property267_mapping_proven=False,
                        meaning='Source geometry exists, but this actual boolean must be sourced; held null is insufficient.'),
        exact_frozen_instructions=exact,
        unresolved=['Daybreak held native808034B2 equipment HUD callback / dynamic overrides after direct2CF4 null',
                    'Positive producer and per-super value of HUD state+C48 (thud port658)',
                    'Startup/instant own HUD selection; persistent held actor is not an accepted cast'])
    output=Path(output);output.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print('PASS current source resources and frozen HUD default/centre-dot provenance;',len(exact),
          'instruction checks; current EXE differs from image; no default assigned')


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--source-root',type=Path,required=True);p.add_argument('--image',type=Path,required=True)
    p.add_argument('--python-deps',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();sys.path.insert(0,str(a.python_deps));audit(a.source_root,a.image,a.output)
