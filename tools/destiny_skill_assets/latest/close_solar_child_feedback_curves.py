"""Static A71D/A6CF feedback source and curve lowering; no original program execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex,BASE
import audit_solar_a752_feedback_curves as previous
RAW=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run10/raw'))
TEMPLATES={'80C3A818':'80C3A447','80C3A819':'80C3A449','80C3A81A':'80C3A448',
 '80C3A81B':'80C3A44B','80C3A722':'80C3A44A','80C3A6D0':'80C3A449',
 '80C3A6D1':'80C3A447','80C3A6D2':'80C3A448','80C3A6D3':'80C3A44B'}
HANDLERS={**previous.HANDLERS,0x15:0x4441B1,0x22:0x444582}
def pin(p):
 p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def decode(code,constants):
 stack=[];trace=[];pos=0
 def pop():
  if not stack:raise ValueError('Original expression stack underflow')
  return stack.pop()
 while pos<len(code):
  at=pos;op=code[pos];pos+=1
  if op not in HANDLERS:raise ValueError(f'Unbound feedback opcode {op:02X}')
  row=dict(offset=at,opcode=f'{op:02X}',handler=f'{HANDLERS[op]:08X}');trace.append(row)
  if op in (0x29,0x42,0x43,0x45,0x48,0x4A,0x4C):
   arg=code[pos];pos+=1;row['operand']=arg
   if op==0x42:stack.append(dict(op='constant_bits',words=constants[arg]))
   elif op==0x4A:
    assert arg in (0,1);stack.append(dict(op='input',index=arg))
   elif op==0x29:stack.append(dict(op='swizzle',components=[arg>>i&3 for i in (6,4,2,0)],arg=pop()))
   elif op==0x4C:
    result=pop();assert arg==0 and not stack and pos==len(code);return result,trace
   else:
    count={0x43:2,0x45:5,0x48:6}[op];assert arg+count<=len(constants)
    stack.append(dict(op={0x43:'lerp_const',0x45:'spline4_xor',0x48:'gradient4'}[op],constants_bits=constants[arg:arg+count],arg=pop()))
  elif op in (0x22,0x2A):stack.append(dict(op={0x22:'cosine_polynomial',0x2A:'saturate_sse'}[op],arg=pop()))
  elif op==0x15:
   c=pop();b=pop();a=pop();stack.append(dict(op='multiply_then_add_top',args=[a,b,c]))
  else:
   b=pop();a=pop();stack.append(dict(op={3:'multiply',15:'cubic'}[op],args=[a,b]))
 raise ValueError('Missing original output')

def java(node):
 def vec(words):return 'v('+', '.join(f'0x{x:08X}'for x in words)+')'
 op=node['op']
 if op=='input':return f'input{node["index"]}'
 if op=='constant_bits':return vec(node['words'])
 if op in ('multiply','cubic','multiply_then_add_top'):
  return {'multiply_then_add_top':'multiplyThenAddTop'}.get(op,op)+'('+', '.join(java(x)for x in node['args'])+')'
 child=java(node['arg'])
 if op=='swizzle':return 'swizzle('+child+', '+', '.join(map(str,node['components']))+')'
 if op=='saturate_sse':return 'saturate('+child+')'
 if op=='cosine_polynomial':return 'cosinePolynomial('+child+', math)'
 return {'spline4_xor':'spline4','gradient4':'gradient4','lerp_const':'lerp'}[op]+'('+child+', '+', '.join(vec(x)for x in node['constants_bits'])+')'

EXTRA_JAVA='''
    private static Vec4 multiplyThenAddTop(Vec4 a, Vec4 b, Vec4 top) {
        // 4441B1: load second, multiply third, then ADDPS top, product. No FMA.
        return new Vec4(top.x+b.x*a.x, top.y+b.y*a.y, top.z+b.z*a.z, top.w+b.w*a.w);
    }
    public interface SourceMath { float roundIntegerToFloat(float value); }
    public static Vec4 sample(int tag, int offset, float time, float seed) {
        return sample(tag,offset,time,seed,null);
    }
    private static float cosinePolynomial(float x, SourceMath math) {
        // 444582: original float polynomial, not CRT cosine. CVTPS2DQ uses
        // the actual original MXCSR mode via the explicit SSE math bridge.
        if (math == null) throw new IllegalArgumentException("Original CVTPS2DQ math bridge required");
        float shifted = 0.25f+x;
        int absolute = Float.floatToRawIntBits(shifted)&0x7fffffff;
        float rounded = absolute < 0x4b000000 ? math.roundIntegerToFloat(shifted) : shifted;
        float reduced = shifted-rounded;
        float magnitude = -reduced > reduced ? -reduced : reduced;
        float wave = (magnitude * -16.0f + 8.0f)*reduced;
        magnitude = -wave > wave ? -wave : wave;
        return (magnitude*Float.intBitsToFloat(0x3e666666)+Float.intBitsToFloat(0x3f466666))*wave;
    }
    private static Vec4 cosinePolynomial(Vec4 x, SourceMath math) {
        return new Vec4(cosinePolynomial(x.x,math),cosinePolynomial(x.y,math),
                cosinePolynomial(x.z,math),cosinePolynomial(x.w,math));
    }
'''

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True)
 ap.add_argument('--write-unregistered-java',action='store_true');a=ap.parse_args()
 if a.out.exists():raise FileExistsError('Fresh static evidence required')
 a.out.mkdir(parents=True);n=CurrentNativeIndex();programs=[];sources={};definitions=[];observed=set()
 paths={tag:RAW/(tag+'.bin')for tag in TEMPLATES}
 paths['80C3A71D']=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run6/raw/80C3A71D.bin'))
 paths['80C3A6CF']=_project_path(Path('E:/A2/solar_grenade_work27_5_dependencies_20261013_run1/raw/80C3A6CF.bin'))
 slots={tag:previous.SLOTS[template]for tag,template in TEMPLATES.items()}
 slots.update({'80C3A71D':[0x28,0x58],'80C3A6CF':[0x28,0x58]})
 for tag,path in paths.items():
  b=path.read_bytes();sources[tag]=pin(path)
  if path.with_suffix('.json').exists():metadata=json.loads(path.with_suffix('.json').read_text(encoding='utf8'))
  else:
   receipts=list(path.parent.glob('extraction_*.json'))
   matches=[row for receipt in receipts for row in json.loads(receipt.read_text(encoding='utf8'))if row['hash']==tag]
   assert len(matches)==1;metadata=matches[0]
  assert metadata['sha256'].lower()==sources[tag]['sha256']
  for at in slots[tag]:
   code_rows=previous.typed(b,at,1,0x80800009);constant_rows=previous.typed(b,at+16,16,0x80800090)
   code=bytes(b[x]for x in code_rows);constants=[list(struct.unpack_from('<4I',b,x))for x in constant_rows]
   assert struct.unpack_from('<I',b,at+44)[0]==0
   ast,trace=decode(code,constants);observed.update(int(x['opcode'],16)for x in trace)
   programs.append(dict(resource=tag,offset=at,raw_header=b[at:at+48].hex(),code=code.hex(),
    code_offsets=code_rows,constant_offsets=constant_rows,constants=constants,expression=ast,instructions=trace))
  d=dict(tag=tag)
  template=TEMPLATES.get(tag)
  if template=='80C3A447':
   d.update(schema='808031D8',context_scale_bits=f'{struct.unpack_from("<I",b,8)[0]:08X}',
    duration_bits=[f'{struct.unpack_from("<I",b,x)[0]:08X}'for x in [0x10,0x1f8]],
    modes=[b[0x14],b[0x1fc]],amplitude_bits=[f'{struct.unpack_from("<I",b,x)[0]:08X}'for x in [0x78,0x118,0x1b8,0x260,0x300,0x3a0]],
    random_sign_bytes=[b[x]for x in [0xb0,0x150,0x1f0,0x298,0x338,0x3d8]])
  elif template in ('80C3A448','80C3A44B'):
   d.update(schema='808031C2',duration_bits=[f'{struct.unpack_from("<I",b,x)[0]:08X}'for x in [0x10,0x60]],
    source_scalars_and_render48_5C=[f'{struct.unpack_from("<I",b,x)[0]:08X}'for x in range(0x48,0x60,4)],source8_10=b[8:16].hex())
  elif template=='80C3A449':
   d.update(schema='808031D3',duration_bits=[f'{struct.unpack_from("<I",b,x)[0]:08X}'for x in [8,0x40,0x78,0xb0]])
  elif template=='80C3A44A':
   d.update(schema='808031C7',duration_bits=f'{struct.unpack_from("<I",b,8)[0]:08X}',modeC=b[12],modeD=b[13],
    angle_bits=[f'{struct.unpack_from("<I",b,x)[0]:08X}'for x in [16,20]],source48=b[0x48],slot_selector50=b[0x50])
  else:
   d.update(schema='808031DE',loop_byte18=b[24],rows=[dict(offset=x,raw=b[x:x+36].hex(),
    mode=b[x],flags=b[x+1],resources=[f'{struct.unpack_from("<I",b,x+y)[0]:08X}'for y in [4,8,12,16,20]],
    receiver18_19=list(b[x+24:x+26]))for x in previous.typed(b,8,36,0x80803005)])
  definitions.append(d)
 prefix=previous.JAVA_PREFIX.replace("A752's 33",'A71D/A6CF original').replace('NativeSolarFeedbackCurves','NativeSolarChildFeedbackCurves').replace('audit_solar_a752_feedback_curves.py','close_solar_child_feedback_curves.py')
 prefix=prefix.replace('float time, float seed) {','float time, float seed, SourceMath math) {')
 suffix=previous.JAVA_SUFFIX.replace('Unbound original feedback curve','Unbound original child feedback curve')
 suffix=suffix.rsplit('}',1)[0]+EXTRA_JAVA+'}\n'
 source=prefix+''.join(f'            case "{p["resource"].lower()}:{p["offset"]:x}" -> {java(p["expression"])};\n'for p in programs)+suffix
 dest=a.out/'NativeSolarChildFeedbackCurves.java';dest.write_text(source,encoding='utf8')
 if a.write_unregistered_java:(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability'/dest.name)).write_text(source,encoding='utf8')
 handlers={}
 for op in sorted(observed):
  target=HANDLERS[op];assert struct.unpack_from('<I',n.image,0x446690+op*4)[0]==target
  handlers[f'{op:02X}']=f'{target:08X}'
 literals=[]
 for at in [0x444582,0x44458c,0x444598,0x4445c7,0x4445ce,0x4445de,0x4445e5]:
  i=next(n.md.disasm(n.image[at:at+15],BASE+at));target=at+i.size+i.operands[1].mem.disp
  literals.append(dict(instruction=f'{at:08X}',rva=f'{target:08X}',raw=n.image[target:target+16].hex()))
 for at in [0x443750,0xA03060,0xA059E0,0xA05530,0xE89C10,0x191CC80,
            0x191D1A0,0x191D760,0x191D9F0,0xE82CF0,0x13EAEB0,0xA38E90]:n.dump(at,a.out/'native'/f'{at:08X}.asm')
 for start,end in [(0xA9FE90,0xA9FEBD),(0xBA44A0,0xBA44DD),(0xE8C4A0,0xE8C4D1),
                   (0xA3DA30,0xA3DA61),(0xA39F50,0xA39F75)]:
  ins=list(n.md.disasm(n.image[start:end],BASE+start));assert ins[-1].mnemonic=='ret'and ins[-1].address+ins[-1].size==BASE+end
  (a.out/'native'/f'{start:08X}.asm').write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n',encoding='utf8')
 assert struct.unpack_from('<I',n.image,0x191D744+3*4)[0]==0x191D26E
 report=dict(schema=1,item=2216698406,tool=pin(__file__),native=pin(n.path),sources=sources,
  definitions=definitions,programs=programs,handlers=handlers,op22_literals=literals,java=pin(dest),
  source_clock_java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarChildFeedbackClock.java')),
  prior_consumer_contract=pin('E:/A2/solar_a752_feedback_curves_20261013_run2/feedback_curves_contract.json'),
  source_dispatch=['A7823F70+C0 typed211E hash9CDDBAB151BD0000 ->A71D',
   'BA7C/BA7D3F70+C0 typed211E hashDCA18153219C0000 ->A6CF; kind27activation4099route separately owned, not equated with collision84DBC0'],
  source_rules=['Both31DE loop0, rowmode0/1 flags2, row18/19=1/0; two contextcurves sat(input0). Useactual1743780output1C rowcondition.',
   '31D8 A818 bank0mode2 duration.5 amp.5/.5/.5; bank1mode0 duration1 amp.6/.6/.6 randomsign1/1/1. A6D1 bank0mode0 duration0 amp0; bank1mode0 duration.2 amps.3/.5/.5 signbytes0.',
   'A03060 alwaysdrawsseed duringeligible candidate construction, before replacementadmission; optionalrandomsign drawn onlyafter replacementadmission, signnegative iffnewLCG highbitset.',
   '31D8 mode0 bank1 skips A05530 direction/axisangle projection; mode2 bank0 usesoriginaldirectionchannel afterscalar gains.',
   '31D3 sourceexpiry=maxallfourauthoreddurations * state8, evaluatebefore delta increment. A819duration1/1/0/0; A6D0 .18/.12/0/0.',
   '31C2 each source duration is independently scaled/converted to673200ticks; exactend excluded, includingA6D2/A6D3 second1e-4duration.',
   '31C7 A722duration.5,modeC3 at191D26E isrecipient0DE8E0position minusactualcontextorigin45E3E0position; invalidorigin usesoriginalcanonicalvector viaexplicitbridge.',
   '31C7 modeD1 getsactual59E780normal and0DED80forward; E82CF0 cross(normal,cross(direction,normal)), A3B540 normalize, E8C4A0negate; angle13EAEB0 uses acos(clamp(2dot^2/(aa*bb)-1))*.5 andPI-minus fordot<0; signed bydot(cross(normal,forward),negatedprojection).',
   'E89C10 drawsoneLCG thenlerp[-5deg,+5deg], addsorientation; C52580sin/C52570cos returnpair(-cos,sin). A722+50=0 selectsreservedslot0 and+48=0 copiedto1C. Duration .5*state18; original30Hz weightedchunks maintained.'],
  corrections=['run3Java opcode22 CVTPS2DQ assumednearest-even throughMath.rint; freshsource usesexplicitSourceMath.roundIntegerToFloat andactualnativeSSE roundingmode. No program was executed.'],
  remaining=['Scene recipient/settings/category/position/direction andresourceactivation bridge required; no fabricateddefault'],
  source_only=True,expression_programs_executed=False,native_VM_run=False,compiled=False,registered=False,GL_MC_run=False,whole_skill_test_allowed=False)
 out=a.out/'report.json';out.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8');print(json.dumps(dict(report=pin(out),programs=len(programs))))
if __name__=='__main__':main()
