"""Freeze Work29 recipient/parameter source and its disabled independent publication."""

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
from trace_player import resource

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 n=CurrentNativeIndex();works=[];native=[]
 specs=[('80C3576A',_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin')),[(0,6176,5)]),
  ('80C359DC',EV/'solar_grenade_ff_package_sources_run1/raw/80C359DC.bin',[(0,7200,3),(1,11312,4)]),
  ('80C357D6',EV/'solar_grenade_ff_package_sources_run1/raw/80C357D6.bin',[(22,30944,4)]),
  ('80C3115E',_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run9/raw/80C3115E.bin')),[(21,23072,8),(34,34528,10)])]
 for tag,path,rows in specs:
  b=path.read_bytes()
  for index,at,radius in rows:
   schema,q=resource(b,at+0x28);assert schema==0x80809138 and b[q]==2
   assert struct.unpack_from('<f',b,q+4)[0]==radius and struct.unpack_from('<f',b,at+0x178)[0]==3
   assert struct.unpack_from('<q',b,at+0x1b0)[0]==0 and struct.unpack_from('<IIQ',b,at+0x1b8)==(0xffffffff,1,0)
   assert struct.unpack_from('<q',b,at+0x1d8+0x68)[0]==0
   feedback=struct.unpack_from('<I',b,at+0x1e0)[0];assert feedback=={'80C3576A':0x80c3a64a,'80C359DC':0x80c3bae4,'80C357D6':0x80c3c553,'80C3115E':0x80c3a64a}[tag]
   assert b[at+0x510]==2 and b[at+0x4ca]==1
   works.append(dict(sequence=tag,index=index,source=pin(path),definition=at,shape=dict(schema='80809138',offset=q,raw=b[q:q+16].hex(),radius=radius),scale178=3,feedback=f'{feedback:08X}',source510=2,source4ca=True))
 for rva in [0x1726180,0x172c960,0x1810810,0x9fe560,0x13fcd70,0x583820,0x28ad20,0x28b0c0,0x16555d0,0x1655380,0x854750,0xa078c0,0xa41bc0,0x10f1190]:
  q=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,q);native.append(pin(q))
 for begin,end in [(0x7fec0,0x7fec3),(0x10438f0,0x104398a)]:
  ins=list(n.md.disasm(n.image[begin:end],BASE+begin));assert ins[-1].mnemonic=='ret'and ins[-1].address+ins[-1].size==BASE+end
  q=a.out/'native'/f'{begin:08X}_bounded.asm';q.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(q))
 exact=[]
 for rva,wanted in {0x16555f7:'call 0x14007fec0',0x16555fc:'test al, al',0x16555fe:'je 0x1416559ea',0x7fec0:'xor al, al',0x7fec2:'ret ',0x172c9f6:'mov ebx, dword ptr [rax + 0x60]',0x172ca53:'movss xmm1, dword ptr [rbp - 0x75]'}.items():
  i=next(n.md.disasm(n.image[rva:rva+16],BASE+rva));assert i.mnemonic+' '+i.op_str==wanted;exact.append(dict(rva=f'{rva:08X}',bytes=i.bytes.hex(),instruction=wanted))
 report=dict(schema=1,skill=2216698406,tool=pin(__file__),image=pin(n.path),works=works,native=native,exact=exact,
  conditions=pin('E:/A2/solar_work29_presentation_conditions_20261014_run2/report.json'),
  feedback=pin('E:/A2/solar_work29_feedback_20261014_run2/report.json'),curves=pin('E:/A2/solar_work29_curves_20261014_run1/report.json'),
  java=[pin(JAVA/'NativeSolarWork29Presentation.java'),pin(JAVA/'NativeSolarWork29.java')],
  rules=dict(recipients='Actual13FCD70 occupied-index order. Preferplayer938 componentowner;583820 onlyif938==-1; skipbothinvalid. Useowner2C as recipient.',
   source_frame='Same1726180 queryframe with onlyW multipliedbysource178=3;28AD20 actualpoint selection remains a scene geometry input.',
   radius='28B0C0 actualsphere radius*frameW,RSQRTPS refineddistance;absradius<=.0001 ->normalized1;clamp1-normalized.Onlypositiveproximity.',
   context='172C960 first6F2BB0 queryandcomponent60 validity;A36B50 receiverposition;1810810 samples actualabsolute181B60 clockseparatelyforeachrecipient.',
   parameters='All10scalarcurvesclamp0..1;source2FFF68null excludesextra9FE560modifier.172C960 multipliesparameters4,C,1C,34 byweight180.4/28/2C initialized1,38false.',
   direction='10438F0 refinedlength;divideall4lanesbylength,abs(length)<=.0001 picks originalZfallback;source4CA true.',
   independent_publication='17276B6->16555D0. Immutablebounded7FEC0 xor al,al;ret forces16555FE->16559EA. It produces no publication in this current image. No BSS or absent audio slot used as evidence.'),
  remaining=['Concrete MC queryOriginal1726180 sphere/collision914C selection and source scene property inputs',
   'Actual playerregistry/context60/frame/settings bridges and E88E70 feedback queue/backend',
   'Whole-skill assembly and only then permitted validation'],
  source_only=True,expressions_executed=False,native_VM_GL_MC_executed=False,compiled=False,registered=False,whole_skill_complete=False)
 q=a.out/'report.json';q.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(pin(q)))
if __name__=='__main__':main()
