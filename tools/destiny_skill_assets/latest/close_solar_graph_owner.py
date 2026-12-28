"""Freeze actual owned graph stages, original bytecode shapes and candidate owner; no VM."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from collections import Counter
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from divinity_current_native_index import CurrentNativeIndex,BASE
from trace_solar_grenade_geometry_upload import IMAGE,IMAGE_SHA
from trace_player import resource,array

def pin(path):
 path=_project_path(Path(path));b=path.read_bytes();return dict(path=str(path.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def shape(code,constant_count,input_count):
 depth=0;maximum=0;pos=0;instructions=[]
 while pos<len(code):
  start=pos;op=code[pos];pos+=1;operand=None
  if op in (0x42,0x4A,0x4C,0x29,0x43,0x45,0x46,0x47):
   if pos==len(code):raise ValueError('Truncated original operand')
   operand=code[pos];pos+=1
  if op in (0x42,0x4A):
   if operand>=(constant_count if op==0x42 else input_count):raise ValueError('Source input/constant leaves buffer')
   depth+=1
  elif op==0x4C:
   if operand!=0 or depth!=1 or pos!=len(code):raise ValueError('Original output shape changed')
   depth-=1
  else:
   arity=3 if op in (0x13,0x15,0x16) else 2 if op in (1,2,3,4,5,6,0xA,0xF,0x47) else 1 if op in (0x28,0x29,0x2A,0x1A,0x43,0x45,0x46) else None
   if arity is None:raise ValueError(f'Unclosed actual object opcode{op:X}')
   if depth<arity:raise ValueError('Original object stack underflow')
   depth+=1-arity
   if op in (0x43,0x45,0x46,0x47) and operand+{0x43:2,0x45:5,0x46:10,0x47:10}[op]>constant_count:raise ValueError('Source curve constant leaves buffer')
  maximum=max(maximum,depth);instructions.append(dict(offset=start,opcode=f'{op:02X}',operand=operand))
 if depth!=0 or not instructions or instructions[-1]['opcode']!='4C':raise ValueError('Source program has no complete output')
 return dict(maximum_stack_depth=maximum,instructions=instructions)

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--integration-spec',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
 a.out.mkdir(parents=True,exist_ok=False);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);g=json.loads(a.integration_spec.read_text())['source_graphs'];rows=[];programs=[];ops=Counter();interpolators=[]
 for tag,entry in g.items():
  p=_project_path(Path(entry['source']['path']));b=p.read_bytes()
  if pin(p)['sha256']!=entry['source']['sha256']:raise ValueError('Original graph changed')
  rt=resource(b,16)[1];de=resource(b,24)[1];getters=array(b,rt+0x30,80);outputs=array(b,rt+0x70,80)
  if outputs:raise ValueError('New consumed output properties require actual typed setter')
  special=list(struct.unpack_from('<3i',b,de+0x128))
  if special[0]!=-1 or special[2]!=-1:raise ValueError('New time/scalar actor input requires source provider')
  rows.append(dict(tag=tag,source=pin(p),runtime=rt,definition=de,channel_count=len(entry['graph']['channels']),property_count=len(getters),output_property_count=len(outputs),special_channels=special))
  for key,ch in entry['graph']['channels'].items():
   code=bytes.fromhex(ch['bytecode'])
   if code:
    parsed=shape(code,len(ch['constants']),len(ch['inputs']));programs.append(dict(graph=tag,key=key,index=ch['index'],bytecode=ch['bytecode'],shape=parsed))
    ops.update(i['opcode']for i in parsed['instructions'])
   interp=ch.get('interpolation')
   if interp:
    raw=bytes.fromhex(interp['spec']['original_descriptor_hex'])
    if interp['mode']not in (2,3,4)or struct.unpack_from('<q',raw,8)[0]!=0:raise ValueError('New actual interpolator threshold branch')
    interpolators.append(dict(graph=tag,key=key,index=ch['index'],source=interp))
 native=[]
 for rv in (0xE03C0,0x8A24B0,0xE1740,0xE2A60,0xE0DD0,0xE0C20,0xDF760,0xE2F50,0xE3560,0xE2370,0xE08F0,0xE1480,0xD5290,0x2309C0,0x1449440):
  p=a.out/f'{rv:08X}.asm';n.dump(rv,p);native.append(pin(p))
 handlers=[]
 for op in ops:
  rv=struct.unpack_from('<I',n.image,0x446690+int(op,16)*4)[0]
  p=a.out/f'object_opcode{op}_entry.asm';ins=list(n.md.disasm(n.image[rv:rv+192],BASE+rv));p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n')
  handlers.append(dict(opcode=op,original_handler=f'{rv:08X}',bounded_prefix=pin(p)))
 initializer=a.out/'00039670_epsilon_initializer.asm';ins=list(n.md.disasm(n.image[0x39670:0x3967F],BASE+0x39670))
 if [i.mnemonic for i in ins]!=['movaps','movaps','ret']:raise ValueError('Actual epsilon initializer changed')
 if ins[0].address+ins[0].size+ins[0].operands[1].mem.disp!=BASE+0x21A0550 or ins[1].address+ins[1].size+ins[1].operands[0].mem.disp!=BASE+0x302F920:raise ValueError('Actual epsilon initializer bindings changed')
 initializer.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n')
 authored=[]
 for folder,name in [('ability','NativeSolarNamedGraph'),('ability','NativeSolarNamedInputSources'),('ability','NativeSolarActorScope'),('ability','NativeSolarActorState'),('ability','NativeSolarActorTagSources'),('ability','NativeSolarOwnedWorkCallbacks'),('client/render','NativeSolarGraphOwner'),('client/render','NativeSolarGraphExpressions'),('client/render','NativeSolarMcActorGraphBridge'),('client/render','NativeSolarSequenceGraphBindings'),('client/render','NativeSolarSequenceGroupSources'),('client/animation/statemachine','NativeParameterInterpolation')]:
  p=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod'/folder/(name+'.java'));q=a.out/p.name;q.write_bytes(p.read_bytes());authored.append(dict(current=pin(p),snapshot=pin(q)))
 report=dict(schema=1,item=2216698406,tool=pin(__file__),image=pin(n.path),integration=pin(a.integration_spec),graphs=rows,programs=programs,opcode_counts=dict(ops),interpolators=interpolators,native=native,handlers=handlers,
  epsilon=dict(initializer=pin(initializer),source='021A0550',target='0302F920',immutable_bits=n.image[0x21A0550:0x21A0560].hex()),
  unregistered_java=authored,behavior=['E03C0 OR-all dirty before E2680 snapshot','E2A60 RNG(actor2C) and first getter/computed stages dt0','E1740 getterstage before computedstage, activeCE only clears whenbothfalse','E2370 no owned outputproperties; exactalias namespacehead propagation','E08F0 headinsertion, existingimport retained, exactprovider unlink','Original bit iterator caches currentword but reads laterword atactualadvance','All37 actual programs structurally decoded, no recursivefeedback evaluation','Statevelocity fromliteral source, current modes2/3/4 retain independent slots'],
  remaining=['Bind every actual owned propertygetter before initializeOriginalActor; no absentgetter zero fallback','Actualsource actor publications/flags/977A query registry supplied by shared ChildActors','Root16CB190/343/3A8 and Work23 owner references require their concrete sequence/component policy','Whole skill callback assembly, source resources and renderer admission remain incomplete','Existing recovered interpolation helper is reused; current numerical runtime equivalence has not been tested'],
  source_only=True,programs_evaluated=False,native_executed=False,compiled=False,VM_GL_MC_run=False,registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(p),graphs=len(rows),channels=sum(x['channel_count']for x in rows),properties=sum(x['property_count']for x in rows),programs=len(programs),interpolators=len(interpolators))))
if __name__=='__main__':main()
