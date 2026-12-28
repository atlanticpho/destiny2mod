"""Static current Work5 ->9436 ->9432 ->native material override consumption.

No expressions, callbacks, JVM, renderer or game are executed. Interface
methods are joined by original signature and inherited native source types.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,shutil,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
import trace_solar_grenade_geometry_upload as tr
from divinity_current_native_index import registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def need(v,m):
 if not v:raise ValueError(m)
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();need(not a.out.exists(),'Fresh provider receipt required');a.out.mkdir(parents=True);(a.out/'native').mkdir();(a.out/'source').mkdir()
 n=tr.CurrentNativeIndex(tr.IMAGE,tr.IMAGE_SHA);s=CurrentSchemaIndex(n)
 model=EV/'solar_grenade_ff_package_sources_run1/raw/80C3564A.bin';b=model.read_bytes();need(resource(b,16)==(0x80806D8A,192)and resource(b,24)==(0x80806D8F,1200),'Actual model reciprocal type changed');q=a.out/'source/80C3564A.bin';shutil.copyfile(model,q)
 fields={k:dict(metadata=s.schema(k),fields=declared_fields(s,s.schema(k)))for k in ['80806D8A','80806D8F','80809432','80809433','80809436','80804099']}
 need(fields['80806D8A']['fields']['base_declaration_raw_hex'][8:16]=='32948080'and fields['80806D8F']['fields']['base_declaration_raw_hex'][8:16]=='33948080','Original model native inheritance changed')
 regs=registrations(n,0xEB9A8C,0xEBAC66);provider=next(r for r in regs if r['descriptor']=='0x1432cb030');iface=next(r for r in regs if r['descriptor']=='0x1432caf90');joins=[]
 for im,ordinal,callback in zip(iface['methods'],[5,6,7],[0xDCBB0,0x1448F80,0xDCB70]):
  pm=provider['methods'][ordinal];need(im['signature']==pm['signature']and im['callback']=='0x0'and int(pm['callback'],16)==tr.BASE+callback,'Original interface implementation signature changed');joins.append(dict(interface_method=im,provider_method=pm))
 checks={0xDBF7C0:'add rax, 0x48',0xDBF7CA:'jmp rax',0x1448FD6:'shl r8d, 6',0x1449007:'cmp eax, -1',0x1449052:'call 0x1418d7870',0x144905A:'comiss xmm6, xmm7',0x14490C1:'jl 0x141449000',0x14490D3:'mov byte ptr [rsi + rax*2 + 0x95], r14b',0x14490E3:'mov dword ptr [rsi + rax*4 + 0x9c], ebp',0xDCB80:'cmp dword ptr [rcx + rdx*4 + 0x9c], eax',0xDCB91:'mov dword ptr [rcx + rdx*4 + 0x9c], 0xffffffff',0x3435AF:'mov r8d, dword ptr [r14]',0x3435F3:'movsx eax, word ptr [rbx + r10*2 + 0x40]',0x3436B9:'movsx eax, word ptr [rbx + r10*2 + 0x10]',0x34382B:'call 0x141647320',0x343853:'divss xmm0, dword ptr [rdi + 4]',0x343893:'movss xmm1, dword ptr [rdi + 0x1c]',0x343898:'add rcx, 0x90',0x3438A2:'call 0x141646f80',0x3438B9:'add r8, 0x50',0x3438C3:'call 0x1410ed660',0x3438D5:'mulss xmm7, dword ptr [rax]',0x343A1D:'mov eax, dword ptr [rbx + 0x80]',0x343A7B:'add r8, 0x1a0',0x343A86:'call 0x1419107b0'}
 checked=[]
 for at,want in checks.items():
  i=next(n.md.disasm(n.image[at:at+16],tr.BASE+at));actual=i.mnemonic+' '+i.op_str;need(actual==want,f'Native instruction drift{at:X}:{actual}');checked.append(dict(rva=f'{at:08X}',instruction=actual,raw=i.bytes.hex()))
 funcs=[]
 for at in [0xEB9A40,0x1448F80,0x3434E0,0x18DDB40,0x1646F80,0x10F1190,0x10F12A0]:
  p=a.out/'native'/f'{at:08X}.asm';n.dump(at,p);funcs.append(pin(p))
 for lo,hi,label in [(0xDCBB0,0xDCC00,'allfour_getter'),(0xDCB70,0xDCB9D,'firstmatching_remove'),(0xDBF7B0,0xDBF7DC,'9436_method1'),(0x29C5B0,0x29C5D6,'9436_method2'),(0xEDA6F0,0xEDA6FD,'sequence_context24'),(0x18D7870,0x18D78BD,'6CEF_priority84')]:
  ins=list(n.md.disasm(n.image[lo:hi],tr.BASE+lo));p=a.out/'native'/f'{lo:08X}_{label}.asm';p.write_text('\n'.join(f'{i.address-tr.BASE:08X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');funcs.append(pin(p))
 # Resolve the imported operation from PE imports, not a CRT name assumption.
 image=n.image;pe=struct.unpack_from('<I',image,0x3C)[0];imp,size=struct.unpack_from('<II',image,pe+24+112+8);floor=None
 for p in range(imp,imp+size,20):
  oft,ts,fc,name,iat=struct.unpack_from('<5I',image,p)
  if not any((oft,ts,fc,name,iat)):break
  for ix in range(10000):
   v=struct.unpack_from('<Q',image,oft+ix*8)[0]
   if not v:break
   if iat+ix*8==0x4B04764:
    floor=dict(thunk='01AAFF10',slot='04B04764',dll=image[name:image.find(b'\0',name)].decode(),symbol=image[v+2:image.find(b'\0',v+2)].decode(),name_rva=f'{v:08X}')
 need(floor and floor['symbol']=='floorf','Work27 native rounding operation changed')
 java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarOwnedWorkCallbacks.java');jq=a.out/java.name;shutil.copyfile(java,jq)
 report=dict(schema=1,inventory_hash=2216698406,tool=pin(__file__),source_image=pin(tr.IMAGE),source_model=dict(original=pin(model),snapshot=pin(q),runtime_type='80806D8A',definition_type='80806D8F',runtime_body=192,definition_body=1200,inherited9432_flags_raw=b[192+0x94:192+0x9C].hex(),inherited9432_handles=[f'{x:08X}'for x in struct.unpack_from('<4I',b,192+0x9C)]),types=fields,interface_registration=iface,provider_registration=provider,signature_joins=joins,native=funcs,checked_instructions=checked,work27_floor_import=floor,prior_work_receipt=pin(EV/'solar_grenade_owned_work27_38_5_closure_run4/report.json'),slot_correction='Runtime interface entries start+30, stride24. DBF7B0+a48 ismethod1;29C5B0+a60 ismethod2. Earlier run4 textual slot0 is superseded; no source image changed.',rules=dict(append='9436 method1 ->9432 method6 1448F80. Four slots, firstinvalid wins; otherwise only slots with18D7870(existing)>18D7870(incoming) are eligible, greatestpriority selected. Noeligible returns-1. Writes two source flags94/95 andpoolhandle9C. No tag/actor coalescing.',remove='9436 method2 ->9432method7 DCB70. Invalidinput no-op; clears firstequalhandle only, nototherWork/owner sources.',getter='9436method0 ->9432method5 DCBB0 copies allfour flags16+handle32 pairs in source slot order.',material_selection='3434E0 uses actual model9432 slot9C andmask bits, selects original6CEF +40 or+10 signedmaterialindex; absentindex-1returns nooverride, notfallbackasset.',dynamic_work='3434E0 resolvespool entry actor+4 andWorkindex+8,1647320 finds exactWorkdefinition. age=clamp(1-remainingSeconds/runtime4) forpositive duration,else0. finiteclock calls1646F80(source90,retainedruntime1C,currentRemaining,sequenceActor),source50 uses10ED660(age); strength multipliesresults.',material_parameters='3434E0 emitsoriginal90byte override block: age+0,strength+4,modelcontextfields,A6F6shaderconstant+38, originalsequence390 vec4+10,actualsequence1A0objectchannels ->19107B0 atoutput40. Material stages belong to shared effects closure.',selected_actor='10F1190 source20 selector ->10E9AB0 thenvalidcontextB0 actorfallback, thencontext2C. EDA6F0 storedpoolactor isactualcontext24. These are distinct IDs, notone assumedMCowner.'),unregistered_java=dict(source=pin(java),snapshot=pin(jq)),remaining=['Actual9436 actor query/admission and shared modeldraw materials must be wired in the whole-skill integration','Actual4099 Work27 request engine bridge remains separate fromcollision receiver and is not replaced byquerysuccess'],source_only=True,Java_compiled=False,Java_executed=False,native_code_executed=False,VM_run=False,GL_run=False,MC_run=False,registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2,ensure_ascii=False)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
