"""Lower Work29's actual443750 query/presentation buffers, without evaluating any expression."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
from close_solar_work29_actor_sources import pin,EV
from audit_solar_a752_feedback_curves import typed,JAVA_PREFIX,JAVA_SUFFIX,HANDLERS
from divinity_current_native_index import CurrentNativeIndex,BASE

def ast(code,constants):
 stack=[];pos=0;instructions=[]
 while pos<len(code):
  at=pos;op=code[pos];pos+=1;row=dict(at=at,opcode=op);instructions.append(row)
  if op in(0x29,0x42,0x43,0x45,0x4a,0x4c):
   arg=code[pos];pos+=1;row['arg']=arg
   if op==0x42:stack.append(dict(op='v',constants=[constants[arg]]))
   elif op==0x4a:
    assert arg in(0,1);stack.append(dict(op='input',index=arg))
   elif op==0x4c:
    result=stack.pop();assert arg==0 and not stack and pos==len(code);return result,instructions
   else:
    child=stack.pop()
    if op==0x29:stack.append(dict(op='swizzle',args=[child],components=[arg>>k&3 for k in(6,4,2,0)]))
    else:
     count=2 if op==0x43 else 5;assert arg+count<=len(constants)
     stack.append(dict(op='lerp'if op==0x43 else'spline4',args=[child],constants=constants[arg:arg+count]))
  elif op==0x2a:stack.append(dict(op='saturate',args=[stack.pop()]))
  else:
   assert op in(2,3,15),hex(op);b=stack.pop();a=stack.pop();stack.append(dict(op={2:'subtract',3:'multiply',15:'cubic'}[op],args=[a,b]))
 raise ValueError('Missing source expression output')

def emit(node):
 op=node['op']
 if op=='input':return f'input{node["index"]}'
 args=[emit(v)for v in node.get('args',[])]
 args +=['v('+','.join(f'0x{w:08X}'for w in c)+')'for c in node.get('constants',[])]
 if op=='v':return args[0]
 args +=[str(x)for x in node.get('components',[])]
 return op+'('+','.join(args)+')'

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 n=CurrentNativeIndex();programs=[];cases=[];observed=set()
 specs=[('80C3576A',_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin')),[(0,6176)]),
  ('80C359DC',EV/'solar_grenade_ff_package_sources_run1/raw/80C359DC.bin',[(0,7200),(1,11312)]),
  ('80C357D6',EV/'solar_grenade_ff_package_sources_run1/raw/80C357D6.bin',[(22,30944)]),
  ('80C3115E',_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run9/raw/80C3115E.bin')),[(21,23072),(34,34528)])]
 for tag,path,works in specs:
  b=path.read_bytes()
  for work,base in works:
   assert struct.unpack_from('<q',b,base+0x1d8+0x68)[0]==0
   for off in [0x98,0xc8,0x108,0x180]+[0x1d8+x for x in range(0x70,0x2b1,0x40)]:
    at=base+off;codes=typed(b,at,1,0x80800009);consts=typed(b,at+16,16,0x80800090)
    code=bytes(b[x]for x in codes);constants=[list(struct.unpack_from('<4I',b,x))for x in consts];tree,ins=ast(code,constants)
    observed.update(x['opcode']for x in ins)
    key=tag.lower()+':'+str(work)+':'+format(off,'x');cases.append('            case "'+key+'" -> '+emit(tree)+';')
    programs.append(dict(sequence=tag,work=work,relative_offset=off,file_offset=at,source=pin(path),code=code.hex(),constant_bits=constants,ast=tree,instructions=ins))
 table={}
 for op in sorted(observed):
  target=struct.unpack_from('<I',n.image,0x446690+op*4)[0]
  if op!=2:assert target==HANDLERS[op]
  table[f'{op:02X}']=f'{target:08X}'
 # Include a complete static dispatcher and its verified handler bodies as namespace evidence.
 q=a.out/'00443750.asm';n.dump(0x443750,q)
 prefix=JAVA_PREFIX.replace("A752's 33 feedback curves","Work29's 84 query/presentation curves").replace('audit_solar_a752_feedback_curves.py','close_solar_work29_curves.py').replace('NativeSolarFeedbackCurves','NativeSolarWork29Curves')
 prefix=prefix.replace('sample(int resourceTag, int offset, float time, float seed)','sample(int resourceTag, int work, int offset, float time, float seed)').replace('+ ":" + Integer.toHexString(offset)','+ ":" + work + ":" + Integer.toHexString(offset)')
 suffix=JAVA_SUFFIX.replace('    private static Vec4 multiply', '    private static Vec4 subtract(Vec4 a, Vec4 b) { return new Vec4(a.x-b.x,a.y-b.y,a.z-b.z,a.w-b.w); }\n    private static Vec4 multiply')
 java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarWork29Curves.java');java.write_text(prefix+'\n'.join(cases)+'\n'+suffix,encoding='utf8')
 report=dict(schema=1,skill=2216698406,tool=pin(__file__),image=pin(n.path),programs=programs,opcode_namespace='443750/446690 object expressions',handler_table=table,
   implementation_helper_provenance=pin(_project_path(ROOT/'tools/destiny_skill_assets/latest/audit_solar_a752_feedback_curves.py')),namespace_dump=pin(q),java=pin(java),
   inputs=dict(falloff98='input0=1-28B0C0 radial proximity',presentation180='input0=1-28B0C0 proximity at frame scale*source178',
    context2fff='1810810: input0=actual absolute source time; input1=1-proximity. Source2FFF68 optional modifier pointer is null in all six.'),
   remaining=['Native geometry/query/filter scene delivery and actual feedback recipients','Additional feedback resources A6D4/A6D5/A6D6/A5AE own curves and clocks','Whole-skill assembly and user-permitted validation'],
   source_only=True,formulas_executed=False,native_VM_GL_MC_executed=False,compiled=False,registered=False,whole_skill_complete=False)
 q=a.out/'report.json';q.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(q),programs=len(programs),ops=table)))
if __name__=='__main__':main()
