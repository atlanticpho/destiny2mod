"""Freeze Work75 postload method mapping and the unselected recipient boundary; static only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from current_native_schema_index import CurrentSchemaIndex
from source_named_fields import decode_interface_accessor
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
RAW=_project_path(Path('E:/A2/solar_work75_receiver_20261014_run1/raw'))
def pin(p):
 p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',required=True,type=Path);a=ap.parse_args()
 a.out.mkdir(parents=True,exist_ok=False);n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
 regs=registrations(n,0x6D30BC,0x6D82B9)
 runtime=next(r for r in regs if r['descriptor']=='0x143eb2610')
 assert runtime['registry_record']=='0x143ec9c58' and runtime['table']=='0x1423848a0'
 assert len(runtime['methods'])==30
 sources=[]
 component=RAW/'80C2FF3C.bin';b=component.read_bytes()
 for tag,at,typ,sel,callback in [('80C2FF29',23912,0x80802E1B,16,0xB3C900),('80C2FF2A',23952,0x8080B789,17,0xB3D030)]:
  p=RAW/(tag+'.bin');raw=p.read_bytes();meta=json.loads(p.with_suffix('.json').read_text())
  assert pin(p)['sha256']==meta['sha256'].lower()
  decoded=decode_interface_accessor(raw)
  assert decoded['entries']==[dict(offset=64,owner_schema='808037A3',selector=sel)]
  assert struct.unpack_from('<I',b,at)[0]==typ and struct.unpack_from('<I',b,at+16)[0]==int(tag,16)
  method=runtime['methods'][sel];assert int(method['callback'],16)==BASE+callback
  sources.append(dict(source=pin(p),declaration=decoded,component_source=pin(component),message_row=at,
   message_schema=s.schema(typ),actual_direct_method=method))
 native=[]
 for r in [0x6D3070,0x10F1850,0x1439760,0x1439910,0x1418B10,0x10F1610,0x160D2C0,
           0x3BA780,0x644880,0xDD570,0x144D2E0,0xB3C900,0xB3D030,0xB3CE20,0x824420]:
  p=a.out/f'{r:08X}.asm';n.dump(r,p);native.append(pin(p))
 for lo,hi in [(0x10F1830,0x10F184C),(0x143FF00,0x143FF8B),(0x1418DF0,0x1418E52)]:
  ins=list(n.md.disasm(n.image[lo:hi],BASE+lo))
  assert ins[-1].address+ins[-1].size==BASE+hi and ins[-1].mnemonic=='ret'
  p=a.out/f'{lo:08X}_bounded.asm';p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(p))
 exact=[]
 for r,wanted in {0x10F1909:'mov rsi, qword ptr [r8 + r15 + 8]',0x10F19B9:'mov qword ptr [rdx], rsi',
  0x10F172D:'movsxd rax, dword ptr [rsi + 4]',0x10F1736:'shl rax, 4',0x10F173A:'add rax, qword ptr [rcx]',
  0x144D4AA:'call 0x141aafe5c',0x3BA7F7:'je 0x1403ba828',0x3BA80B:'call 0x140644880'}.items():
  i=next(n.md.disasm(n.image[r:r+15],BASE+r,count=1));actual=i.mnemonic+' '+i.op_str
  assert actual==wanted,(hex(r),actual,wanted)
  exact.append(dict(rva=f'{r:08X}',bytes=i.bytes.hex(),instruction=actual))
 row=s.schema('808037A3');at=int(row['metadata_rva'],16);hd=at+0x30+struct.unpack_from('<q',n.image,at+0x30)[0]
 assert struct.unpack_from('<IQ',n.image,hd-4)==(0x8080010D,30)
 assert struct.unpack_from('<QI',n.image,0x238AD90)==(BASE+0x3EC9AF0,538)
 report=dict(source_only=True,image=pin(n.path),source_freeze=pin(RAW.parent/'source_freeze_tags.json'),
  producer=pin(EV/'solar_work75_closure_run1/report.json'),source_rows=sources,native=native,exact_instructions=exact,
  registry=runtime,compiler_owner=row,compiler_method_count=30,
  Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarLocalEvent.java')),
  mapping='6D3070 registers538 records through10F1830.10F1850 takes record+8 immutable method pointer and10F19B9 stores it unchanged in allocated native-index entry.10F1610 directly adds serialized selector*16 to that pointer.1418B10 copies the callback; no method filtering, inheritance shift or selector decrement occurs on this path.',
  allocation='3BA780 rejects recipient entity.flags4 bit24 clear; otherwise requires valid mainowner4C and DD570 actual typed B789 receiver query.144D2E0 allocation mode0 clears the declared aligned typed payload and applies the actual compiler constructor when required, then18486A0 writes its four authored fields.144D900 only marks publication.',
  candidate_boundary='C2FF3C is a source candidate, not established as active localplayer78 recipient. Its2E1B4-byte row selector16 mapsB3C900 reading48bytes/event53; itsB78948-byte row selector17 mapsB3D030 reading beyond48/event2. This mismatch is retained, not corrected by an invented index adjustment.',
  remaining=['Select actual active localplayer record78 entity and its admitted component owners/message bindings','Explain or exclude the candidate C2FF3C source/native payload mismatch through actual admission; event53 not forced','Concrete whole-skill message allocator, staged publication and actual typed recipient dispatch'],
  formulas_executed=False,native_executed=False,VM_run=False,compiled=False,MC_run=False,whole_skill_test_allowed=False)
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(pin(p)))
if __name__=='__main__':main()
