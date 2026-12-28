"""Lower actual Work29 feedback resources into source expressions; no execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import audit_solar_a752_feedback_curves as old
from close_solar_child_feedback_curves import decode,java,EXTRA_JAVA,HANDLERS
from close_solar_work29_actor_sources import pin
from divinity_current_native_index import CurrentNativeIndex,BASE

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 n=CurrentNativeIndex();programs=[];resources={};definitions=[];seen=set()
 children=_project_path(Path('E:/A2/solar_grenade_work29_feedback_children_20261014_run1/raw'))
 refs=_project_path(Path('E:/A2/solar_grenade_work29_resource_refs_20261014_run1/raw'))
 specs=[('80C3A6D4',children,'80C3A447'),('80C3A6D5',children,'80C3A44A'),('80C3A6D6',children,'80C3A449'),('80C3A5AE',children,'80C3A448')]+[(tag,refs,'80C3A44C')for tag in ['80C3A64A','80C3BAE4','80C3C553']]
 for tag,directory,template in specs:
  path=directory/(tag+'.bin');b=path.read_bytes();resources[tag]=pin(path)
  metadata=json.loads(path.with_suffix('.json').read_text());assert metadata['sha256'].lower()==resources[tag]['sha256']
  for at in old.SLOTS[template]:
   codes=old.typed(b,at,1,0x80800009);constants=old.typed(b,at+16,16,0x80800090)
   code=bytes(b[x]for x in codes);words=[list(struct.unpack_from('<4I',b,x))for x in constants];tree,trace=decode(code,words)
   seen.update(int(x['opcode'],16)for x in trace);programs.append(dict(resource=tag,offset=at,source_header=b[at:at+48].hex(),code=code.hex(),constants=words,expression=tree,instructions=trace))
  d=dict(tag=tag,source=resources[tag])
  def words(at,count):return [f'{v:08X}'for v in struct.unpack_from('<'+str(count)+'I',b,at)]
  if template=='80C3A447':
   d.update(schema='808031D8',context8=words(8,1),banks=[dict(duration=words(off,1),mode=b[off+4],amplitudes=[words(x,1)[0]for x in [off+0x68,off+0x108,off+0x1a8]],signs=[b[x]for x in [off+0xa0,off+0x140,off+0x1e0]])for off in [0x10,0x1f8]])
  elif template=='80C3A448':d.update(schema='808031C2',source8=words(8,2),durations=[words(x,1)[0]for x in [0x10,0x60]],scalars48=words(0x48,6),source_body=b[:0x90].hex(),resource_references=[])
  elif template=='80C3A449':d.update(schema='808031D3',durations=[words(x,1)[0]for x in [8,0x40,0x78,0xb0]])
  elif template=='80C3A44A':d.update(schema='808031C7',duration=words(8,1),modeC=b[12],modeD=b[13],angles=words(16,2),source48=b[0x48],selector50=b[0x50])
  else:d.update(schema='808031DE',loop18=b[24],rows=[dict(offset=x,raw=b[x:x+36].hex(),mode=b[x],flags=b[x+1],slots={f'{off:X}':f'{struct.unpack_from("<I",b,x+off)[0]:08X}'for off in[4,8,12,16,20]},receiver18=b[x+24],receiver19=b[x+25])for x in old.typed(b,8,36,0x80803005)])
  definitions.append(d)
 prefix=old.JAVA_PREFIX.replace("A752's 33",'Work29 owned').replace('NativeSolarFeedbackCurves','NativeSolarWork29FeedbackCurves').replace('audit_solar_a752_feedback_curves.py','close_solar_work29_feedback.py')
 prefix=prefix.replace('float time, float seed) {','float time, float seed, SourceMath math) {')
 extra=EXTRA_JAVA.replace('public interface SourceMath { float roundIntegerToFloat(float value); }','')
 suffix=old.JAVA_SUFFIX.rsplit('}',1)[0]+extra+'}\n'
 source=prefix+''.join(f'            case "{x["resource"].lower()}:{x["offset"]:x}" -> {java(x["expression"])};\n'for x in programs)+suffix
 source=source.replace('SourceMath math','NativeSolarChildFeedbackCurves.SourceMath math')
 dest=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarWork29FeedbackCurves.java');dest.write_text(source,encoding='utf8')
 table={}
 for op in sorted(seen):
  actual=struct.unpack_from('<I',n.image,0x446690+op*4)[0];assert actual==HANDLERS[op];table[f'{op:02X}']=f'{actual:08X}'
 native=[]
 for rva in [0xa05530,0xa059e0,0x1043890,0x1042c50,0x1042620,0x231820,0x191b090,0x9fe560,0x1810810,0x172c960]:
  q=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,q);native.append(pin(q))
 for begin,end,last in [(0x10d3eb0,0x10d3eec,'jmp'),(0x39680,0x3968f,'ret'),(0x397e0,0x397ef,'ret')]:
  ins=list(n.md.disasm(n.image[begin:end],BASE+begin));assert ins[-1].address+ins[-1].size==BASE+end and ins[-1].mnemonic==last
  q=a.out/'native'/f'{begin:08X}_bounded.asm';q.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(q))
 assert list(struct.unpack_from('<4I',n.image,0x21de320))==[0x322bcc76]*4
 assert list(struct.unpack_from('<4I',n.image,0x21de1d0))==[0xbf800000]*4
 pe=struct.unpack_from('<I',n.image,60)[0];imports=struct.unpack_from('<I',n.image,pe+24+112+8)[0];crt={}
 def cstring(at):return n.image[at:n.image.index(0,at)].decode()
 for at in range(imports,imports+100000,20):
  original,_,_,name,iat=struct.unpack_from('<5I',n.image,at)
  if not name:break
  dll=cstring(name)
  if dll!='api-ms-win-crt-math-l1-1-0.dll':continue
  for j in range(1000):
   x=struct.unpack_from('<Q',n.image,original+j*8)[0]
   if not x:break
   if not x>>63:crt[iat+j*8]=cstring(x+2)
 thunks=[]
 for rva,expected in [(0x1aaff94,'asinf'),(0x1aaff9a,'cosf'),(0x1aaffac,'sinf'),(0x1aafefe,'atan2f')]:
  i=next(n.md.disasm(n.image[rva:rva+16],BASE+rva));slot=rva+i.size+i.operands[0].mem.disp;assert crt[slot]==expected
  thunks.append(dict(rva=f'{rva:08X}',iat=f'{slot:08X}',dll='api-ms-win-crt-math-l1-1-0.dll',name=expected))
 report=dict(schema=1,skill=2216698406,tool=pin(__file__),image=pin(n.path),resources=resources,definitions=definitions,programs=programs,handlers=table,java=pin(dest),
  native=native,original_CRT_imports=thunks,clock_java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarWork29FeedbackClock.java')),
  math_java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarFloatMath.java')),math_cpp=pin(_project_path(ROOT/'tools/destiny_skill_assets/latest/native_solar_math/solar_math.cpp')),
  rules=['BAE4/C553 row0 mode2 is unconditional; row1 mode1 can also dispatch in the same call. A64A rows0/1 remain mutually exclusive.',
   'A6D4 both durations .5/mode2. Bank0 multiplies actualdirection channel; bank1 channel2 unchanged,channels0/1 follow original1043890/asinf/cosf and1042620->231820 pitch/yaw projection.',
   'A6D4 randomsign bytes all0; mandatory candidate seed draw preserved. Direction norm uses RSQRTPS/refinement and immutable initializer302F930=bits322BCC76;302F980=-1.',
   'A6D6 max duration is channel1=.45, channel0=.4, other0; sample before source delta advancement.',
   'A5AE31C2 has two curves durations1/2 and actual scalar fields, with no audio/animation reference fields in its actual consumer.',
   'A6D5 duration0/modes3,1/sourceangles+-1degree/slot0: original time0 admission retained.',
   '1810810 clamps ALL ten2FFF scalar curves, including9FE560/+230.172C960 then multiplies parameter fields4,C,1C,34 by actual recipient falloff.'],
  prior_consumer=pin('E:/A2/solar_child_feedback_curves_20261013_run4/report.json'),
  source_only=True,expressions_executed=False,native_VM_GL_MC_executed=False,compiled=False,registered=False,
  remaining=['Whole Work29 recipient parameters and concrete E88E70 routing','Actual MC feedback queues and scene geometry/settings/recipient adapters','Whole-skill assembly and only then permitted validation'])
 q=a.out/'report.json';q.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(report=pin(q),curves=len(programs))))
if __name__=='__main__':main()
