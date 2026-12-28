"""Freeze actual Work29 target queue/lifecycle branches; never execute a source callback."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
from close_solar_work29_actor_sources import pin,EV,JAVA
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from trace_player import resource,array
from source_fire_effects import sequence_nodes

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n);works=[]
 specs=[('80C3576A',_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin')),[0]),
  ('80C359DC',EV/'solar_grenade_ff_package_sources_run1/raw/80C359DC.bin',[0,1]),
  ('80C357D6',EV/'solar_grenade_ff_package_sources_run1/raw/80C357D6.bin',[22]),
  ('80C3115E',_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run9/raw/80C3115E.bin')),[21,34])]
 for tag,path,indices in specs:
  b=path.read_bytes();rt=resource(b,16)[1];rows=array(b,rt+0xd0,48);nodes=[x for x in sequence_nodes(b)if x['group']=='work']
  for i in indices:
   at=nodes[i]['offset'];q=rows[i]+32;q+=struct.unpack_from('<q',b,q)[0]
   assert struct.unpack_from('<I',b,q-4)[0]==0x80803f20 and s.schema('80803F20')['declared_value_size']==64
   initial=b[q:q+64];assert initial[0x20:0x2c]==bytes(12) and initial[0x2c:0x34]==bytes.fromhex('ffffffffffffffff') and initial[0x34:0x40]==bytes(12)
   assert b[at+0x80]==0 and b[at+0x84:at+0x8c]==bytes(8) and b[at+0x4ca]==1 and b[at+0x512:at+0x514]==bytes(2)
   limits=struct.unpack_from('<II',b,at+0x8c);assert limits==((4,6)if tag=='80C3115E'else(2,4))
   assert struct.unpack_from('<I',b,at+0x1c8)[0]==0
   works.append(dict(sequence=tag,index=i,source=pin(path),definition=at,runtime=q,runtime_schema='80803F20',runtime64=initial.hex(),flags80=0,repeat84_bits='00000000',speed88_bits='00000000',limits=limits,finish4ca=True,
       additional_presentation_source_1d8=b[at+0x1d8:at+0x208].hex(),additional_presentation_consumer_closed=False))
 native=[]
 for rva in [0x10f5c0,0x172a1d0,0x172a2f0,0x172a070,0x1726180,0x17291b0,0x1725ca0,0x1725740,0x1729520]:
  q=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,q);native.append(pin(q))
 for begin,end in [(0x17294d0,0x17294eb),(0x17294f0,0x1729516),(0x1108b0,0x110941),(0x1727db0,0x1727e79),(0x340e10,0x340e1b)]:
  ins=list(n.md.disasm(n.image[begin:end],BASE+begin));assert ins[-1].address+ins[-1].size==BASE+end and ins[-1].mnemonic=='ret'
  q=a.out/'native'/f'{begin:08X}_bounded.asm';q.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(q))
 exact=[]
 for rva,wanted in {0x1725d11:'comiss xmm0, dword ptr [rax + 0x38]',0x1725e83:'jbe 0x141726026',0x1726126:'cmp byte ptr [rsi + rax + 8], 0xc',0x172613c:'call 0x140294000',
     0x1725aa7:'mov byte ptr [rbx + 0x3c], 1',0x1725c14:'mov byte ptr [rbx + 0x3c], r13b',0x1726f63:'test cl, cl',0x1726f65:'je 0x141727033',
     0x172707c:'mov dword ptr [r13 + 0x34], edi',0x1727080:'mov dword ptr [r13 + 0x38], ebx',0x17270a9:'mov dword ptr [r13 + 0x20], edi',
     0x172a177:'mov dword ptr [rdi + 0x20], 0x7f7fffff'}.items():
  # No native execution: compare decoded instruction text at established boundaries.
  i=next(n.md.disasm(n.image[rva:rva+16],BASE+rva));actual=i.mnemonic+' '+i.op_str
  if actual!=wanted:raise ValueError((hex(rva),actual,wanted))
  exact.append(dict(rva=f'{rva:08X}',instruction=actual,bytes=i.bytes.hex()))
 report=dict(schema=1,skill=2216698406,tool=pin(__file__),image=pin(n.path),works=works,native=native,exact=exact,
   java=[pin(JAVA/name)for name in ['NativeSolarWork29.java','NativeSolarWork29Queues.java','NativeSolarWork29Dispatch.java','NativeSolarWorkClock.java','NativeSolarSequenceFactory.java']],
   original_rules=dict(local='Policy304==1; ascending distance; ties insert before existing. elapsed20>delay38 strictly. Source speed88=0 makes delay0.',
    shared='Policy304 outside[0,2) becomes0. Priority43 then44 then sentinel/unsigned deadline. Snapshot selected weak records before dispatch. End filters exact owner+work and forces both pools.',
    budgets='Local invalid records cost1; normal byte8==0C adds1 after dispatch. Shared invalid records cost0; normal byte8==0C costs2 before dispatch; budget guard occurs after each removed record.',
    capacity='Both local and shared jobs use the same two capacity-limited pools. Special allocation failure dispatches immediately; normal failure drops that target.',
    clocks='Callbacks retain the same WorkClock.State; source4CA writes remainingTicks=0. Tick increments runtime20 before strict local drain. End sets elapsed20=FLT_MAX and unlimited local budgets.',
    dispatch='record00 target point, record10 emission origin;17291B0 passes origin10 then point00 to172C0C0. All source80 bit0 clear, preserve1*weight28.'),
   remaining=['Actual source spatial/frame/filter/falloff query conversion and concrete MC entity inputs',
    'Actual source+1D8 presentation branch for A64A/BAE4/C553, also reached by empty AD9E Work22',
    'Actual scene pool initialization/processing phase budgets and owner callback factory binding',
    'Complete skill assembly and only then user-permitted whole-skill validation'],
   source_only=True,expressions_executed=False,compiled=False,native_VM_GL_MC_executed=False,registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
 q=a.out/'report.json';q.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(pin(q)))
if __name__=='__main__':main()
