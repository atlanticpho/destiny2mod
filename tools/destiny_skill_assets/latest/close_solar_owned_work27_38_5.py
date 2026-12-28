"""Static source closure of every currently owned Solar Work27/38/5.

Only reads locked resources, disassembles the frozen current image, and lowers
bytecode to syntax trees. Never evaluates expressions or runs native callbacks.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,shutil,sqlite3,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
import trace_solar_grenade_geometry_upload as native
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_fire_effects import sequence_nodes
from source_object_channels import component
from source_damage_labels import decode_3f70,typed_rows
from audit_solar_collision_sources import typed_array
from trace_player import array,resource
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
FULL=EV/'solar_grenade_full_source_closure_run1'

def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def require(v,message):
 if not v:raise ValueError(message)
def ast(code,constants,inputs):
 """Syntax only; object opcode13 order checked against current4440D4."""
 stack=[];p=0
 while p<len(code):
  op=code[p];p+=1
  if op in [0x42,0x43,0x4A,0x4C,0x29,0x45]:
   ix=code[p];p+=1
   if op==0x42:stack.append(dict(op='constant',bits=constants[ix]))
   elif op==0x43:stack.append(dict(op='lerp_const',constants_bits=constants[ix:ix+2],arg=stack.pop()))
   elif op==0x4A:stack.append(dict(op='input',key=inputs[ix]))
   elif op==0x29:stack.append(dict(op='swizzle',components=[(ix>>s)&3 for s in [6,4,2,0]],arg=stack.pop()))
   elif op==0x45:stack.append(dict(op='spline4',constants_bits=constants[ix:ix+5],arg=stack.pop()))
   else:
    require(ix==0 and len(stack)==1 and p==len(code),'Unexpected object output');return stack.pop()
  elif op==0x2A:stack.append(dict(op='saturate',arg=stack.pop()))
  elif op in [1,2,3,0x0F]:
   b=stack.pop();a=stack.pop();stack.append(dict(op={1:'add',2:'subtract',3:'multiply',0x0F:'cubic'}[op],args=[a,b]))
  elif op==0x13:
   c=stack.pop();b=stack.pop();a=stack.pop();stack.append(dict(op='lerp_source_order',args=[a,b,c],formula='a+(b-a)*c',native_handler='004440D4'))
  else:raise ValueError(f'Unclosed owned object opcode{op:02X}')
 require(not code,'Missing output');return None
def expression(b,p,inputs):
 code=bytes(b[x]for x in array(b,p,1));constants=[list(struct.unpack_from('<4I',b,x))for x in array(b,p+16,16)];refs=[struct.unpack_from('<I',b,x)[0]for x in array(b,p+48,4)]
 names=['original_reserved_seed']+[inputs[x]for x in refs]
 return dict(offset=p,raw64_hex=b[p:p+64].hex(),bytecode=code.hex(),constants_bits=constants,bound_indices=refs,inputs=names,ast=ast(code,constants,names))

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--recursive-report',type=Path,default=FULL/'recursive_owned_work_run9/report.json');a=ap.parse_args()
 require(not a.out.exists(),'Fresh source evidence directory required');a.out.mkdir(parents=True);(a.out/'source').mkdir();(a.out/'native').mkdir()
 n=native.CurrentNativeIndex(native.IMAGE,native.IMAGE_SHA);s=CurrentSchemaIndex(n);up=json.loads(a.recursive_report.read_text(encoding='utf8'));db=sqlite3.connect((_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/package_index.sqlite3')).as_uri()+'?mode=ro',uri=True)
 sources={}
 def freeze(tag,p):
  p=_project_path(Path(p));digest=pin(p)
  if tag in sources:require(sources[tag]['original']['sha256']==digest['sha256'],'Conflicting same-tag source');return (a.out/'source'/f'{tag}.bin').read_bytes()
  q=a.out/'source'/f'{tag}.bin';shutil.copyfile(p,q);sources[tag]=dict(original=digest,snapshot=pin(q));return q.read_bytes()
 sequences=[];owned_components=set();all_works=[]
 for e in up['expanded']:
  if e['role']!='sequence' or not any(w['kind']in [27,38,5]for w in e['works']):continue
  b=freeze(e['tag'],e['source']['path']);require(hashlib.sha256(b).hexdigest()==e['source']['sha256'],'Recursive source drift');nodes=sequence_nodes(b);rt=resource(b,16)[1];bound=[]
  for p in array(b,rt+0x100,48):
   d=struct.unpack_from('<Q',b,p+8)[0];bound.append(dict(offset=p,definition=d,key=f'{struct.unpack_from("<I",b,d+32)[0]:08X}'))
  inputs=[x['key']for x in bound];groups=[];works=[]
  for row in nodes:
   p=row['offset'];kind=b[p+28]
   if row['group']=='group':
    g=dict(row,kind=kind,flags=struct.unpack_from('<I',b,p+8)[0],source_clock_bits=list(struct.unpack_from('<4I',b,p+12)))
    if kind==6:
     ix=struct.unpack_from('<I',b,p+0x48)[0];g.update(minimum_bits=f'{struct.unpack_from("<I",b,p+0x40)[0]:08X}',maximum_bits=f'{struct.unpack_from("<I",b,p+0x44)[0]:08X}',bound_index=ix,bound_key=inputs[ix],source_hash=f'{struct.unpack_from("<I",b,p+0x4C)[0]:08X}',selector_1f=b[p+31],tail_hex=b[p+0x40:p+0x58].hex())
    groups.append(g);continue
   if kind not in [27,38,5]:continue
   w=dict(row,sequence=e['tag'],kind=kind,flags=struct.unpack_from('<I',b,p+8)[0],source_clock_bits=list(struct.unpack_from('<4I',b,p+12)),schema_size=s.schema(row['schema'])['declared_value_size'])
   w['raw_declared_hex']=b[p:p+w['schema_size']].hex()
   if kind==27:
    tag,flags,h=struct.unpack_from('<IIQ',b,p+0x30);require(flags==1 and h==0,'New component reference representation');tag=f'{tag:08X}';owned_components.add(tag)
    w.update(component=tag,expressions=[expression(b,p+f,inputs)for f in [0x40,0x80,0xC8,0x108,0x148]],flags188_189=list(b[p+0x188:p+0x18A]),key18c=f'{struct.unpack_from("<I",b,p+0x18C)[0]:08X}',period_bits=f'{struct.unpack_from("<I",b,p+0x190)[0]:08X}',flags194_196=list(b[p+0x194:p+0x197]))
   elif kind==38:w['flags24_27']=list(b[p+0x24:p+0x28])
   else:w.update(material_override=f'{struct.unpack_from("<I",b,p+0x24)[0]:08X}',include_attachments=b[p+0x49],range_expression_mode_raw=b[p+0x90:p+0x98].hex(),expressions=[expression(b,p+f,inputs)for f in [0x50,0x98,0xE0]])
   works.append(w);all_works.append(w)
  sequences.append(dict(tag=e['tag'],source=sources[e['tag']],bound_inputs=bound,groups=groups,works=works))
 require({k:sum(w['kind']==k for w in all_works)for k in [27,38,5]}=={27:33,38:8,5:3},'Owned work frontier changed; review new declarations')
 raw27=_project_path(Path('E:/A2/solar_grenade_ba57_work27_components_20261013_run1/raw'));new27=_project_path(Path('E:/A2/solar_grenade_work27_5_components_20261013_run1/raw'));deps=_project_path(Path('E:/A2/solar_grenade_work27_5_dependencies_20261013_run1/raw'));labelraw=_project_path(Path('E:/A2/solar_grenade_a752_dependencies_20261013_run1/raw'));components=[]
 for tag in sorted(owned_components):
  p=raw27/f'{tag}.bin'
  if not p.exists():p=new27/f'{tag}.bin'
  b=freeze(tag,p);de,d=resource(b,24);ins,i=resource(b,16);require((de,d,ins,i)==(0x80803F70,224,0x80803F6F,176),'Actual component type changed');feedback=typed_array(b,d+0xE0,s);refs=[]
  for row in feedback['rows']:
   at=row['offset']+8;direct,flags,h=struct.unpack_from('<IIQ',b,at);matches=[]if flags&1 else db.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',)).fetchall();refs.append(dict(offset=at,direct=f'{direct:08X}',flags=flags,hash64=f'{h:016X}',matches=[dict(tag=f'{x:08X}',schema=f'{y:08X}')for x,y in sorted(set(matches))]))
  components.append(dict(tag=tag,source=sources[tag],definition_offset=d,instance_offset=i,definition_raw_hex=b[d:d+s.schema('80803F70')['declared_value_size']].hex(),labels=decode_3f70(b,d,labelraw),feedback=feedback,feedback_resources=refs,payloads=typed_array(b,d+0xB0,s)))
 for tag,p in [('80C3A713',labelraw/'80C3A713.bin'),('80C3A810',labelraw/'80C3A810.bin'),('80C3A6F6',new27/'80C3A6F6.bin')]+[(p.stem,p)for p in deps.glob('*.bin')]:freeze(tag,p)
 override=(a.out/'source/80C3A6F6.bin').read_bytes();material_rows=typed_rows(override,0x70,4,0x80800014);require(len(material_rows)==5,'Original material overrides changed');material_tags=[f'{struct.unpack_from("<I",override,p)[0]:08X}'for p in material_rows]
 graphb=freeze('80C31067',_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run5/raw/80C31067.bin')));graph=component(graphb,'80C31067');values=array(graphb,resource(graphb,16)[1]+0x50,16)
 for row in graph['channels'].values():
  row['source_initial_bits']=[f'{x:08X}'for x in struct.unpack_from('<4I',graphb,values[row['index']])]
  if row['bytecode']:row['closed_ast']=ast(bytes.fromhex(row['bytecode']),[[struct.unpack('<I',struct.pack('<f',f))[0]for f in c]for c in row['constants']],row['inputs'])
 wrapper=freeze('80C3BA57',_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run4/raw/80C3BA57.bin')));bindings=[dict(offset=p,source=struct.unpack_from('<IIQII',wrapper,p),target=struct.unpack_from('<IIQII',wrapper,p+24))for p in array(wrapper,24,56)if struct.unpack_from('<I',wrapper,p)[0]==0x80C31066]
 checks={0x10F5E0:'mov ecx, 0x1b',0x10F626:'call 0x1410f0340',0x10F745:'mov ecx, 0x26',0x10F771:'call 0x1410f0340',0x34084B:'mov ebx, 8',0x3408B4:'lea ecx, [rbx - 3]',0x34090E:'call 0x1410f0340',0x172A521:'test bpl, bpl',0x172A526:'call 0x141aaff10',0x172A6EE:'call 0x141723270',0x172AD41:'call 0x140edae80',0x172AD5A:'call 0x141743100',0x1743393:'call 0x140845ae0',0x172C085:'cmp dword ptr [rax + 0x4c], edx',0x172C08A:'call 0x14063c100',0x172C091:'call 0x140256f30',0x343231:'call 0x140344010',0x341538:'call 0x1403442d0',0x344136:'call 0x140dbf7b0',0x3443EC:'call 0x14029c5b0',0x4438FE:'sub rsi, 0x10',0x443907:'sub r14, 0x20',0x4440D4:'movups xmm1, xmmword ptr [rsi]',0x4440DB:'subps xmm1, xmmword ptr [r14]',0x444103:'mulps xmm1, xmm15',0x444113:'addps xmm1, xmmword ptr [r14]'}
 checked=[]
 for at,want in checks.items():
  i=next(n.md.disasm(n.image[at:at+16],native.BASE+at));actual=i.mnemonic+' '+i.op_str;require(actual==want,f'Native instruction changed{at:X}:{actual}');checked.append(dict(rva=f'{at:08X}',instruction=actual,raw=i.bytes.hex()))
 require(struct.unpack_from('<I',n.image,0x446690+0x13*4)[0]==0x4440D4,'Current object13 dispatch changed')
 callbacks=[]
 for at,kind,slots in [(0x10F5E9,27,[8]),(0x10F5FC,27,[16,24]),(0x10F60B,27,[48]),(0x10F74E,38,[8]),(0x3408BF,5,[8]),(0x3408D5,5,[16,24,40])]:
  i=next(n.md.disasm(n.image[at:at+16],native.BASE+at));t=i.address+i.size+i.operands[1].mem.disp-native.BASE;callbacks.append(dict(kind=kind,slots=slots,lea_rva=f'{at:08X}',callback=f'{t:08X}'))
 native_files=[]
 for at in [0x10F5C0,0x172AEA0,0x172ADD0,0x172B050,0x172A490,0x172A580,0x172BE70,0x1723270,0xEDAE80,0x1743100,0x3407E0,0x343170,0x3414E0,0x344010,0x3442D0,0x443750]:
  p=a.out/'native'/f'{at:08X}.asm';n.dump(at,p);native_files.append(pin(p))
 for lo,hi,label in [(0x845AE0,0x845B08,'interface4099_slot5'),(0xDBF7B0,0xDBF7DC,'interface9436_slot0'),(0xB1F3F0,0xB1F3F8,'kind5_registration_gate'),(0x1AAFF10,0x1AAFF16,'floorf_import')]:
  p=a.out/'native'/f'{lo:08X}_{label}.asm';p.write_text('\n'.join(f'{i.address-native.BASE:08X}: {i.mnemonic} {i.op_str}'for i in n.md.disasm(n.image[lo:hi],native.BASE+lo))+'\n');native_files.append(pin(p))
 constants=[]
 for at in [0x172AF05,0x172B023,0x172B02E,0x172A500,0x172ACCC]:
  i=next(n.md.disasm(n.image[at:at+16],native.BASE+at));o=next(o for o in i.operands if o.type==3);p=i.address+i.size+o.mem.disp-native.BASE;require(0x215C000<=p<0x276A000,'Not immutable rdata');constants.append(dict(reader=f'{at:08X}',rva=f'{p:08X}',bits=f'{struct.unpack_from("<I",n.image,p)[0]:08X}'))
 schemas={tag:dict(metadata=s.schema(tag),fields=declared_fields(s,s.schema(tag)))for tag in ['80803F2F','80803F1B','808066AD','80803F70','80803F6F','8080211C','8080211E','80806CEF','80804099','80809436']}
 report=dict(schema=1,inventory_hash=2216698406,tool=pin(__file__),source_image=pin(native.IMAGE),source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),recursive_source=pin(a.recursive_report),sources=sources,schemas=schemas,sequences=sequences,work_counts={str(k):sum(w['kind']==k for w in all_works)for k in [27,38,5]},component_definitions=components,callbacks=callbacks,checked_instructions=checked,native=native_files,immutable_constants=constants,kind5_material_override=dict(source='80C3A6F6',source_class='80806CEF',materials=material_tags,shader_constant='80C3A7A6',registration_gate='3407E0 requires B1F3F0() && callerconfig+8!=0; snapshot zero not a default',start='343170 allocates original12byte pool entry, stores source24,actor,Workindex and sends handle via9436',stop='3414E0 ->3442D0 ->29C5B0, then294000 invalidates only this pool handle',renderer='344010 ->DD3E0 selects actual9436 providers,DBF7B0 slot0; source49 optionally iterates actual attachments'),graph31067=dict(source=sources['80C31067'],graph=graph,sequence_bindings=bindings,object13='a+(b-a)*c; current446690[13] ->4440D4; no particle/TFX opcode borrowed'),clock=pin(EV/'solar_grenade_work_clock_closure_run3/report.json'),upstream_work29=pin(FULL/'work29_consumer_closure_run2/report.json'),rules=dict(kind27_start='172AEA0 reset accumulator34; noninstant +195 may preload period+epsilon. Instant remaining8!=-1 and duration4==0 emits172A580(weight1,interval-1,false). Source189 alternate persistent branch retained but all owned declarations zero.',kind27_tick='172B050 skips instantWork; clamp delta to remaining when clock is finite;172A490 period0 emitsdelta with interval-1, positiveperiod accumulates/floorf on tick and preservesremainder. Source196 selects original requestflag.',kind27_stop='172ADD0 slot10/18; noninstantpositive remainder calls172A490(delta0,source194floorflag), so fractional flush is retained.',kind27_activation='172A580 valid source30 component, validselectedactor and!1723270 ->EDAE80 originaltype/availability ->1743100. Native4099 onactor orparent routes845AE0slot5, missroutesEDB2A0/EDD1F0/EDC220. Do not invent a collision receiver.',kind38='All8 actual flags24..27=[0,0,0,1].172BE70 only originalstart; D6A30(sequence24) ->799720, compare sequence2C entity4C withresolvedowner; unequal63C100, equal256F30. No native tick/stop callbacks.'),remaining_actual_consumers=['4099/9436 actual actor provider runtime results remain explicit adapter inputs, no invented query success','A6CF feedback resources/consumer handled by target continuation; A6F1..F5 original shader/texture closure handled by effects','Parent group admission/defaultscope imports and material override provider integration remain whole-skill bindings'],source_only=True,native_code_executed=False,expression_programs_executed=False,Java_compiled=False,registered=False,VM_run=False,GL_run=False,MC_run=False,whole_skill_complete=False,whole_skill_test_allowed=False)
 report['kind5_material_override']['renderer']='344010 ->DD3E0 selects actual9436 providers; DBF7B0+a48 isruntime interface method1 (entries start+30,stride24);29C5B0+a60 method2. 9432 inherited implementation andmaterial draw are closed in provider receipt.'
 report['rules']['kind27_consumed_span']='172A532 multiplies count by period inxmm2;172A549 passes count inxmm1.172A580 therefore receives(weight=count,consumedSpan=count*period), notone period perbatch. Instant/period0 use consumedSpan=-1.'
 provider_receipt=EV/'solar_grenade_kind5_model_provider_closure_run3/report.json'
 if provider_receipt.exists():report['actual_model_provider_chain']=pin(provider_receipt)
 candidate=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarOwnedWorkCallbacks.java')
 if candidate.exists():
  snapshot=a.out/candidate.name;shutil.copyfile(candidate,snapshot);report['unregistered_java']=dict(source=pin(candidate),snapshot=pin(snapshot))
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2,ensure_ascii=False,allow_nan=False)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
