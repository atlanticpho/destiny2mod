"""Correct B11F registry ownership and freeze actual callback/source reductions. Static only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex,registrations,BASE
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_barrel_recoil import owned_pair
FULL=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012/solar_grenade_full_source_closure_run1')
def pin(p):
 p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',required=True,type=Path);a=ap.parse_args()
 if a.out.exists():raise FileExistsError('Fresh static receipt required')
 a.out.mkdir(parents=True);n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
 previous=FULL/'b11f_source_closure_run1/report.json';old=json.loads(previous.read_text());rows=[]
 regs=registrations(n,0x6D6C74,0x6D6D17)
 runtime=next(r for r in regs if r['descriptor']=='0x143ec2970')
 assert runtime['table']=='0x142383110' and [m['callback']for m in runtime['methods']]==[hex(BASE+i)for i in [0x7D9130,0x7D8EF0,0x7D8B50,0x7D9190,0x7D8B20,0x7D8DE0,0x7D8E10]]
 nested=registrations(n,0xFA4421,0xFA6168)
 nested=[r for r in nested if r['descriptor']in ['0x143ed0ad0','0x143ecd290']]
 for x in old['sources']:
  p=_project_path(Path(x['source']['path']));b=p.read_bytes();q=x['body'];rt=x['definition_runtime_pair']['configuration_offset'];sd=q+0x318
  assert pin(p)['sha256']==x['source']['sha256']
  assert struct.unpack_from('<I',b,q+0x5E8)[0]==0x811C9DC5
  assert struct.unpack_from('<i',b,q+0x5F8)[0]==0
  assert b[q+0x610:q+0x620]==bytes.fromhex('ffffffff010000000000000000000000')
  assert all(struct.unpack_from('<q',b,rt+off)[0]==0 for off in [0x318,0x320,0x360,0x3A0,0x3E0,0x420])
  assert all(struct.unpack_from('<i',b,rt+0x350+i*0x40)[0]==-1 for i in range(4))
  assert all(struct.unpack_from('<Q',b,rt+0x354+i*0x40)[0]==0xFFFFFFFFFFFFFFFF for i in range(4))
  pair=owned_pair(b,sd,x['tag'],0x80802EA3,0x80802EA4);sr=pair['configuration_offset']
  assert sr==400 and b[sr+0xB1]==1 and b[sr+0xB3]==0
  duration=x['object_curves'][1]['original_object_curve_AST']['constants'][0][0]
  assert [c['original_object_curve_AST']['bytecode']for c in x['object_curves']]==[[66,0,76,0]]*3
  rows.append(dict(tag=x['tag'],source=pin(p),definition=q,runtime=rt,player_counter_flags=b[q+0x58],
   shared_nested_types={'356C':rt+0x30,'2DBC':rt+0x50,'2EA3':sr},
   main_source_publication_name='811C9DC5',optional_runtime_fields_absent=['318','320','360','3A0','3E0','420'],
   associated_child_reference=b[q+0x610:q+0x620].hex(),source_91B3_condition_count=0,
   effect_key=f'{struct.unpack_from("<I",b,q+0x2A8)[0]:08X}',effect_flags=f'{struct.unpack_from("<I",b,q+0x2AC)[0]:08X}',maximum_count=struct.unpack_from('<I',b,q+0x2B0)[0],
   destruction= dict(pair=pair,duration=duration,duration_bits=struct.pack('<f',duration).hex(),disable_on_nonpositive=bool(b[sd+0x90]),
    original_sequence_interface=b[sd+0xF8:sd+0x130].hex(),original_runtime_sequence_ref=b[sr+0x88:sr+0x98].hex()),curves=x['object_curves']))
 native=[]
 funcs=[0x6D3070,0xFA43D0,0x7D8EF0,0x7D8B50,0x7D9190,0x7D8B20,0x7D8DE0,0x7D8E10,0x7D8D40,0x180B670,0x7D8CB0,0x180E280,0x7DF3D0,0x7DF6A0,0x7DFAA0,0x7DFB80,0xBA3930,0xCD2DC0,0x95B630,0x951DE0,0x952000,0x95AD80,0x95C480,0x95AAC0,0x95CB60,0xB80E30,0xB80A80,0xB80BB0,0xB80D30,0xB809B0]
 for r in funcs:
  p=a.out/'native'/f'{r:08X}.asm';n.dump(r,p);native.append(pin(p))
 for lo,hi in [(0x7D9130,0x7D9183),(0xB809A0,0xB809AA),(0xBA38E0,0xBA392A)]:
  ins=list(n.md.disasm(n.image[lo:hi],BASE+lo));assert ins[-1].address+ins[-1].size==BASE+hi
  p=a.out/'native'/f'{lo:08X}_bounded.asm';p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(p))
 report=dict(status='static_source_conversion_only',source_native=pin(n.path),previous_source=pin(previous),sources=rows,
  registry=regs,nested_registry=nested,native=native,
  correction='Previous b11f_source_closure_run1 exact_reflection_type_join shifted method tables by one registry record. Native registerECX carries a prior descriptor across the next slot load. B11F definition table2383100 has29BC50;3564 runtime table2383110 has7callbacks.7D9130 clears RUNTIME optional pointers, not definition bytes.2383180 getters are another type. Previous raw5defs/15curves remain independently valid.',
  native_inheritance={f'{t:08X}':dict(schema=s.schema(t),fields=declared_fields(s,s.schema(t)))for t in [0x8080B11F,0x80803564,0x80802EAA,0x80802EA9,0x8080356C,0x80802DBC,0x80808646,0x80808621]},
  contracts=dict(main_activation='7D8EF0 adjusts actual player record via7D8D40, skips5E8 typedpublication for all5 source definitions, enumerates actual attached targets into4slots.7D8D40 reads actual2C85+10 bits2/3; bytevalues8/2/2/8/0 are independently retained.',
   attachments='180B670 firstfreeof4;BA38E0->BA3930 empty91B3 array admits. Source610 isdirectFFFFFFFF/hash0. CD2DC0@CD2DF0 skips entire resolution, emptycontext returnsfalse; original180B864 stillstores targetID, no child spawned. Cleanup clears every matching slot, no replacementchild invented.',
   tick='7D8B50 exits at7D8C96 because source runtime318 null; main3564 has no synthetic frame action. Nested2DBC/2EA3 retain their own original callback stages.',
   motion='8621 belongs specifically to8646 inCD28B0. B11F and3564 native bases2EAA/2EA9 derive9AF4/9AF2, not8646. NoB11F callback reads8621; actual actor component inventory must establish a distinct8646-compatible component before creating this payload.',
   lifetime='2EA3 registryB809A0/B80E30/B80A80/B80BB0/B80D30 directly consumes each constant timer.2DBC curve20=-1 andcurve1D8=-1 suppress positivecount/timedoverride branches;flags4 C3106A canpause clock at95B9E6 andoriginaltypedresume mustremain. Authoritative removal usesactualcomponentownership, destruction sequence lookup remains actual typed918C runtimebinding.'),
  admission=dict(consumer='95B630->951DE0/952000',source_reductions='all5 definition1C priority0,byte15=0; equalpriority is not replaceable;maximumcount10/1 preserved;952000-only scene branch bypasses cap/flags1/4;capacity path retains32 related interfaces and16 eligible owners,removes retained prefix backwards with perowner799720 and63C100',actual_scene_inputs='sourcecontext20,targetinterface9 keyrejection,actualcapacitymode bitfield/CD2620+16423C0,actualorderedDD590 effects,actual1743860,perowner799720; no MC visibility default'),
  java=[pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability'/f))for f in ['NativeSolarB11FLifecycle.java','NativeSolarB11FAdmission.java']],
  assembly_java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarChildActors.java')),
  remaining_original_logic=['2DBC95AD80 typedeffect publication consumer and firsttick95B250','356C actual interface230/200 lookup and original outgoing modifier application','918C actual destruction-sequence interface resolution; no source88 sentinel promoted to post-binding default','Scene-backed Work16 componentassembly retains actual publicationflags4/context54/94 and CD28B0 payload defaults as explicit creation inputs'],
  no_tests=True,no_native_execution=True,no_VM=True,no_compile=True,unregistered=True)
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2,ensure_ascii=False)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
