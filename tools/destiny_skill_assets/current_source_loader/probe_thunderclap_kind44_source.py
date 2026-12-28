"""Trace current Thunderclap work33's typed action list without naming effects."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

sys.dont_write_bytecode=True
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/p)) for p in ('tools/weapon_pipeline','build/weapon-tools/python','tools/destiny_skill_assets/latest')]
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource
from trace_action_graph import typed


def sha(p):return hashlib.sha256(_project_path(Path(p)).read_bytes()).hexdigest()
def ref(p):
 p=_project_path(Path(p)).resolve();return dict(path=str(p),bytes=p.stat().st_size,sha256=sha(p))
def read(p):return json.loads(_project_path(Path(p)).read_text('utf-8-sig'))
def need(v,m):
 if not v:raise ValueError(m)


def run(out):
 need(not out.exists(),'Refuse existing output')
 image=_project_path(ROOT/'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin')
 n=CurrentNativeIndex(image,'215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064');s=CurrentSchemaIndex(n)
 sequence=_project_path(ROOT/'build/current-thunderclap-sequence-20261011/root_corrected_replay/thunderclap_sequence_contract.json')
 need(sha(sequence)=='90c38dbd1ab976166d04fcf1b05cf89eb9538b24e635002734da49e32020d780','Changed original sequence')
 work,=[r for r in read(sequence)['works'] if r['index']==33]
 need((work['schema'],work['node_offset'],work['native_dispatch_kind'],work['parent_group'])==('808091C1',34536,44,16),'Changed source work')
 node=bytes.fromhex(work['node_raw_hex'])
 need(struct.unpack_from('<I',node,0x28)[0]==0x80C30FF7,'Changed actual source reference')
 rawdir=_project_path(ROOT/'build/current-thunderclap-secondary-action-20261011/work33_raw')
 extraction,=rawdir.glob('extraction_*.json');er,=read(extraction)
 raw=rawdir/'80C30FF7.bin';b=raw.read_bytes()
 need(er['status']=='extracted' and er['class']=='80809212' and er['bytes']==len(b)==95 and er['sha256']==sha(raw),'Changed typed raw')
 lock=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')
 need(er['source_version']==read(lock)['exe_version'] and struct.unpack_from('<Q',b)[0]==len(b),'Wrong source version/header')
 rows=typed(b,8,16,0x80809214);p,=rows
 need(p==48 and struct.unpack_from('<I',b,p)[0]==0xD1922EE2,'Changed action row')
 cls,q=resource(b,p+8);need((cls,q)==(0x8080439B,72),'Changed action body')
 scalars=list(struct.unpack_from('<2f',b,q+8))
 nested,nq=resource(b,q);need((nested,nq,scalars)==(0x808043A4,92,[0.,1.]),'Changed nested action value')
 need(b[nq:nq+3]==bytes([2,1,1]),'Changed source flags')
 schemas={}
 for tag in ('808091C1','80809212','80809213','80809214','80809216','8080439B','8080439D','808043A4'):
  row=s.schema(tag);schemas[tag]=dict(schema=row,fields=declared_fields(s,row))
 out.mkdir(parents=True);functions=[];instructions={}
 for start in (0x257030,0x2571A0,0x164A4D0,0x256E90):
  dest=out/f'{start:08X}.asm';parts=n.dump(start,dest)
  functions.append(dict(asm=ref(dest),parts=[dict(start=f'{a:08X}',end=f'{z:08X}',raw_hex=n.image[a:z].hex()) for a,z,_ in parts]))
  for a,z,_ in parts:
   instructions.update({i.address-BASE:i for i in n.md.disasm(n.image[a:z],BASE+a)})
 assertions={0x25707F:('mov','ecx, 0x2c'),0x2570E7:('call','0x1410f0340'),
  0x2571F5:('call','0x1410f1130'),0x25720A:('cmp','dword ptr [rbx + 0x28], -1'),
  0x25725F:('mov','r8d, dword ptr [rbx + 0x28]'),0x257304:('call','0x14164a4d0'),
  0x164A50A:('mov','ecx, dword ptr [rax + rcx + 4]'),0x164A516:('call','0x140256e90'),
  0x256EC6:('call','qword ptr [r8 + 8]'),0x256ECA:('cmp','dword ptr [rax], ebx'),
  0x164A853:('call','qword ptr [rax + 0x18]'),0x164A89C:('call','qword ptr [rax + 0x18]')}
 sites=[]
 for at,expected in assertions.items():
  i=instructions[at];need((i.mnemonic,i.op_str)==expected,'Current original consumer site changed')
  sites.append(dict(rva=f'{at:08X}',raw_hex=i.bytes.hex(),instruction=i.mnemonic+' '+i.op_str))
 initial={}
 for at,size in ((0x32ACAD0,4),(0x32ACAD8,8)):
  initial[f'{at:08X}']=dict(raw_hex=n.image[at:at+size].hex(),finite_owned_RIP_references=n.rip_references(at))
 report=dict(status='PASS_current_typed_work33_action_list_and_static_consumer',tool=ref(__file__),
  inputs=[ref(image),ref(sequence),ref(raw),ref(extraction),ref(lock)],source_version=er['source_version'],
  actual_work=work,source_reference_offset=34536+0x28,
  source_action=dict(hash='80C30FF7',outer_class='80809212',actual_row_schema='80809214',row_offset=p,
   name_hash='D1922EE2',row_raw16_hex=b[p:p+16].hex(),body_type='8080439B',body_offset=q,
   body_raw16_hex=b[q:q+16].hex(),source_float_values_8_C=scalars,float_units_or_meanings=None,nested_type='808043A4',nested_offset=nq,
   nested_raw3_hex=b[nq:nq+3].hex(),nested_enum_or_flag_semantics=None),
  current_schemas=schemas,owned_functions=functions,asserted_original_sites=sites,
  action_handler_registry_cold_image=initial,
  static_dataflow=['Current kind44 initializer257030 stores start2571A0 in callback+08 and registers44 through10F0340.',
   '2571A0 obtains the actual source via10F1130; source+28 is consumed as a postloaded runtime resource handle. The serialized physical hash is not a valid fabricated live pool entry.',
   'When admitted and handle valid,2571A0 enumerates16B action rows and forwards each with component/actor context to164A4D0.',
   '164A4D0 obtains the nested resource class from entry+8, resolves its handler via256E90 by calling candidate vtable+08 and comparing returned type.',
   '164A4D0 may forward the unchanged action payload/context to resolved handler vtable+18; concrete439B implementation and invocation remain unresolved.'],
  confirmed=dict(actual_named_source_reference=True,typed_current_action_row=True,current_native_start_consumer_static=True,
   concrete_439B_handler=False,postload_executed=False,actual_work_start=False,source_floats_are_energy_or_damage=False,
   release_or_hit_timing=False,FP_TP=False,MOD_integrated=False,in_game_verified=False),
  boundaries=['Actual sourcefloats[0,1] at+8/+C and three bytes02/01/01 are retained without guessing energy, damage, release or enum meaning.',
   'Registry pointer/count in this cold mirrored image are not the original live registry. No missing handler is invented.',
   'Finite RIP references identify the resolver reads; they do not prove global absence of a publisher.',
   'No action VM, protected code, native game, actor/cache, MOD, animation or user model was modified or executed.'])
 dest=out/'thunderclap_kind44_source_contract.json';dest.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
 print(json.dumps(dict(report=str(dest),sha256=sha(dest),source='80C30FF7',typed_action='8080439B',actual_handler_verified=False)))


if __name__=='__main__':
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
 run(p.parse_args().out.resolve())
