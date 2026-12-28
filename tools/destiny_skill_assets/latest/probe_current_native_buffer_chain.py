"""Current source-to-solver buffer dataflow and a bounded getter owner join.

Only static current bytes are read. This deliberately does not assign the
runtime getter's source type from a similar layout or a callback registration.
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

PROJECT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(PROJECT/p)) for p in ('build/weapon-tools/python','tools/weapon_pipeline','tools/destiny_skill_assets/latest')]
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields

OUT=_project_path(Path(__file__)).resolve().parent
ROOT=_project_path(PROJECT/'art/abilities/d2_skills_245048_20261010')
FUNCTIONS=(0xD80F70,0x51D730,0x51AD70,0x16E2950,0xDCB110,0xDC9D80)
LEAVES={0xD7A340:0xD7A347,0xD7A2E0:0xD7A2F5,0xD7A300:0xD7A308,
    0x8A420:0x8A473,0x89830:0x89892,0x87940:0x879A2,0x89D80:0x89DE2}
EXPECTED={
 0xD8111C:'mov rcx, rbx',0xD8112F:'call 0x1403ea360',0xD81134:'mov rcx, rax',
 0xD81137:'call 0x140251120',0xD8113C:'mov r14, rax',
 0xD811C4:'lea rsi, [r14 + 0xc8]',0xD811CB:'movsxd r15, dword ptr [rsi]',
 0xD81213:'mov rax, qword ptr [rsi + 8]',0xD8121C:'lea rdx, [rsi + 0x18]',
 0xD81220:'add rdx, rax',0xD81227:'mov eax, dword ptr [rdx + rcx*4]',
 0xD8122A:'mov dword ptr [rbp + rcx*4 + 0xaa0], eax',
 0xD81291:'lea rax, [rbp + 0xaa0]',0xD81298:'mov qword ptr [rsp + 0x38], rax',
 0xD812B6:'lea rcx, [rbp + 0x90]',0xD812C2:'call 0x14051d730',
 0xD81318:'mov rdx, r14',0xD81326:'call 0x140dcb110',
 0xD81383:'lea rax, [rbp + 0xaa0]',0xD81395:'mov qword ptr [rsp + 0x20], rax',
 0xD8139A:'call 0x140dc9d80',
 0x51D755:'mov rax, qword ptr [rsp + 0xa8]',0x51D773:'mov qword ptr [rsp + 0x50], rax',
 0x51D7A5:'call 0x14051ad70',
 0x51ADBD:'mov r12, qword ptr [rbp + 0x10450]',0x51ADE9:'mov qword ptr [rsp + 0x68], r12',
 0x51B165:'mov rsi, r12',0x51B336:'lea rdi, [rbp + 0x3a0]',0x51B33D:'cmove rdi, rsi',
 0x51B8EB:'mov r10, qword ptr [rbp + 0x158]',0x51B91C:'test r10, r10',
 0x51B9A1:'mov eax, dword ptr [rdx + rcx]',0x51B9A4:'mov dword ptr [rcx], eax',
 0x51BA6A:'mov r9, rdi',0x51BA7B:'call 0x142115690',
 0x51BA82:'mov r9, rdi',0x51BA93:'call 0x14060efe0',
 0x51BA9A:'mov r9, rdi',0x51BAAB:'call 0x14060e250',
 0x51BAB2:'mov r9, rdi',0x51BAC3:'call 0x140610e20',
 0xDC9DAE:'mov r12, qword ptr [rbp + 0x240]',0xDC9DC2:'mov rsi, rcx',
 0xDC9E43:'imul rdi, rax, 0x34',0xDC9E47:'add rdi, qword ptr [rsi + 0x18]',
 0xDC9E4B:'movsx r8, word ptr [rdi + 0x2c]',0xDC9E62:'movups xmm4, xmmword ptr [r12]',
 0xDC9E6A:'movups xmm0, xmmword ptr [r12 + 0x10]',0xDCA92D:'add r12, 0x20',
 0x16E29B4:'movsxd r8, dword ptr [r14 + 0x30]',0x16E29D2:'mov rdx, qword ptr [r14 + 0x38]',
 0x16E29F0:'mov eax, dword ptr [rdx + rcx*4]',0x16E29F3:'mov dword ptr [rsp + rcx*4 + 0x70], eax',
 0x16E2B24:'lea rax, [rsp + 0x70]',0x16E2B31:'mov qword ptr [rsp + 0x38], rax',
 0x16E2B5E:'call 0x140519ca0',0x16E2B9B:'lea rax, [rsp + 0x70]',
 0x16E2BA0:'mov qword ptr [rsp + 0x20], rax',0x16E2BA5:'call 0x140dc9d80',
 0xD7A340:'mov eax, dword ptr [rcx + 0x90]',0xD7A2E0:'mov rdx, qword ptr [rcx + 8]',
 0xD7A2E8:'add rax, rdx',
 0x1A80577:'mov rax, qword ptr [rip + 0xfeac02]',0x1A8058E:'mov ecx, dword ptr [rax]',
 0x1A80590:'lea rax, [rip + 0x8eb589]',0x1A80597:'mov qword ptr [rip + 0x2422312], rax',
 0x1A805A5:'mov dword ptr [rip + 0x24222fd], ecx',0x1A805AB:'mov dword ptr [rip + 0x2422303], 0xf',
}


def sha(data):return hashlib.sha256(data).hexdigest()


def main():
 global ROOT, OUT
 parser=argparse.ArgumentParser(description=__doc__)
 parser.add_argument('--out',type=Path,required=True,help='Existing extracted current bundle root')
 args=parser.parse_args();ROOT=args.out.resolve();OUT=_project_path(ROOT/'current_native_buffer_followup');OUT.mkdir(parents=True,exist_ok=True)
 n=CurrentNativeIndex(_project_path(PROJECT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
 s=CurrentSchemaIndex(n)
 dependencies={_project_path(PROJECT/p):sha((_project_path(PROJECT/p)).read_bytes()) for p in ('tools/weapon_pipeline/divinity_current_native_index.py',
  'tools/weapon_pipeline/current_native_schema_index.py','tools/destiny_skill_assets/latest/probe_current_native_schemas.py')}
 evidence={_project_path(ROOT/'source_lock_extended.json'):'cdbf69cbb492a17a874377cc3cd835dc85085b65ced3c407bff68cc5a4af3aff',
  _project_path(ROOT/'current_rig_getter_probe.json'):'efc60ff5ab3fe6a9a1a3e1d9860331c99302d7bb7d7482868af7b9e115587e4e'}
 for p,digest in evidence.items():
  if sha(p.read_bytes())!=digest:raise ValueError('Frozen current provenance differs '+str(p))
 ranges={f:n.groups[f] for f in FUNCTIONS}
 ranges.update({f:[(f,end,None)] for f,end in LEAVES.items()})
 ranges[0x1A80577]=[(0x1A80577,0x1A805B5,None)]
 instructions={};function_rows=[];artifacts=[]
 asm=OUT/'buffer_chain_asm';asm.mkdir(exist_ok=True)
 for f,parts in ranges.items():
  lines=[]
  for a,b,u in parts:
   code_end=0x51CB7C if (f,a,b)==(0x51AD70,0x51CB5B,0x51CB94) else b
   decoded=list(n.md.disasm(n.image[a:code_end],BASE+a))
   if not decoded or decoded[-1].address+decoded[-1].size!=BASE+code_end:raise ValueError(f'Incomplete current instruction coverage {f:X}:{a:X}..{code_end:X}')
   instructions.update((i.address-BASE,i) for i in decoded)
   lines.append(f'; Original current RVA {a:08X}..{b:08X}, SHA256 {sha(n.image[a:b])}')
   # Complete functions remain hash-bound; only relevant dataflow windows go to ASM.
   lines.extend(f'{i.address-BASE:08X}: {bytes(i.bytes).hex()} {i.mnemonic} {i.op_str}' for i in decoded
    if f!=0x51AD70 or any(lo<=i.address-BASE<hi for lo,hi in ((0x51AD70,0x51AE00),(0x51B140,0x51B1B0),
      (0x51B320,0x51B350),(0x51B8E0,0x51BAE0),(0x51BD70,0x51BE26))))
  path=asm/f'{f:08X}.asm';path.write_text('\n'.join(lines)+'\n',encoding='utf-8')
  artifacts.append(dict(path=str(path.relative_to(PROJECT)),sha256=sha(path.read_bytes())))
  function_rows.append(dict(rva=f'{f:08X}',explicit_bounds=f in LEAVES or f==0x1A80577,
   parts=[dict(start=f'{a:08X}',end=f'{b:08X}',unwind=f'{u:08X}' if u else None,sha256=sha(n.image[a:b])) for a,b,u in parts]))
 assertions=[]
 for rva,expected in EXPECTED.items():
  i=instructions.get(rva)
  if i is None or i.mnemonic+' '+i.op_str!=expected:raise ValueError(f'Current dataflow assertion differs {rva:X}')
  assertions.append(dict(rva=f'{rva:08X}',raw_hex=bytes(i.bytes).hex(),instruction=expected))
 if struct.unpack_from('<Q',n.image,0x2A6B180)[0]!=BASE+0x3E92060:raise ValueError('Getter descriptor slot differs')
 owner=s.schema('80804DF4')
 identity=owner['native_identities']
 if len(identity)!=1 or identity[0]['descriptor']!='0x143e92060' or identity[0]['identity_row_rva']!='0x235a760':
  raise ValueError('Getter registration/source immutable identity join differs')
 if struct.unpack_from('<QII',n.image,0x235A760)!=(BASE+0x3E92060,0x05F2BDD7,0):raise ValueError('Getter source identity row differs')
 methods=[]
 for ordinal in range(15):
  at=0x236BB20+ordinal*16;cb,h,a,b=struct.unpack_from('<QIHH',n.image,at)
  methods.append(dict(ordinal=ordinal,rva=f'{at:08X}',callback_rva=f'{cb-BASE:08X}',signature=f'{h:08X}',flags=[a,b],raw_hex=n.image[at:at+16].hex()))
 if methods[-1]['callback_rva']!='00D7A340' or methods[-1]['signature']!='25FE4BD8':raise ValueError('Current count getter callback differs')
 schema_rows={}
 for tag in ('80804DF4','80802EA9','80809AF2','80808BE0','80808B1F','80809A9E','8080BB25','80809AA0','80809B18','80808B5F'):
  row=s.schema(tag);row['declared_properties']=declared_fields(s,row)
  a=int(row['metadata_rva'],16);row['metadata_raw_hex']=n.image[a:a+row['metadata_size']].hex()
  schema_rows[tag]=row
 report=dict(analysis_tool_sha256=sha(_project_path(Path(__file__)).read_bytes()),current_image_sha256=n.sha256,
  current_image=dict(path=str(n.path.relative_to(PROJECT)),sha256=n.sha256),probe_checks_passed=True,
  evidence_inputs={str(p.relative_to(PROJECT)):d for p,d in evidence.items()},dependencies={str(p.relative_to(PROJECT)):d for p,d in dependencies.items()},
  functions=function_rows,asserted_instructions=assertions,asm_artifacts=artifacts,schemas=schema_rows,
  unwind_embedded_table_not_executed=dict(start='0051CB7C',end='0051CB94',raw_hex=n.image[0x51CB7C:0x51CB94].hex(),
   raw_u32=[f'{v:08X}' for v in struct.unpack_from('<6I',n.image,0x51CB7C)],not_treated_as_instruction_bytes=True),
  registered_getter=dict(owner='80804DF4',descriptor_rva='03E92060',immutable_identity_rva='0235A760',
   descriptor_slot_rva='02A6B180',registration_block=['01A80577','01A805B5'],table_rva='0236BB20',methods=methods,
   actual_51AD70_caller_object_type_verified=False,actual_return_80808BE0_verified=False),
  dataflow=dict(D80F70=[
   '3EA360/251120 return is kept in R14; its source type remains unverified.',
   'R14+C8 count and relative pointer supply count*32 raw bytes copied into caller RBP+AA0.',
   'The same RBP+AA0 pointer is arg8 to51D730 and arg5 toDC9D80.',
   '51D730 prologue delta0x68: entry arg8(+40) is read at newRSP+A8 and becomes51AD70 arg11(newRSP+50).',
   '51AD70 RBP=entryRSP-103F8: arg11(+58) loadsR12 fromRBP+10450, savednewRSP+68, later selectedRSI.',
   'Codec wrappers writeRDI, which is conditionallyRSI or stack scratch; blending/copy paths writeRSI.',
   'DC9D80 RBP=entryRSP-218: arg5(+28) loadsR12 fromRBP+240; each descriptor consumes two16B vectors and advancesR12 by32.'],
   path_16E2950=['R14+30 count and R14+38 pointer copy count*32 into callerRSP+70.',
    'CallerRSP+70 is outputarg8 to519CA0, then arg5 toDC9D80.',
    'Actual R14 owner, initial pointer writer, enclosing dispatcher cache/selection map remain unverified.'],
   vector_consumers=['First16B is normalized as quaternion byDC9D80; second16B contains XYZ and scalarW consumers.',
    'This proves the explicit32B current runtime consumer layout; it does not identify clip-to-rig channel indexing.']),
  rejected_claims=['Registered getter owner80804DF4 is not source80808BE0; callback registration alone cannot join its caller.',
   '9A9E->BB25->9AA0->9B18 base chain has no declared members proving hidden nested handle returnsB5F.',
   'Equal offsets/counts, pooled names and solver finiteness do not prove typed acceptance or skill binding.'],
  confirmed=dict(same_buffer_decoder_to_solver_static_dataflow_verified=True,registered_getter_owner_strict_join_verified=True,
   actual_caller_runtime_object_type_verified=False,source_to_runtime_typed_acceptance_verified=False,
   original_dispatcher_executed=False,actual_clip_channel_to_descriptor_mapping_verified=False,
   control_pose_solver_verified=False,skill_animation_binding_verified=False,fp_retarget_verified=False,tp_retarget_verified=False),
  next_gap='Trace the actual current writer of runtime descriptor and source resource handle type; no cache or source identity is synthesized.')
 path=OUT/'native_buffer_chain_probe.json';path.write_text(json.dumps(report,indent=2)+'\n',encoding='utf-8')
 print(json.dumps(dict(assertions=len(assertions),functions=len(function_rows),report_sha256=sha(path.read_bytes()),confirmed=report['confirmed'])))


if __name__=='__main__':main()
