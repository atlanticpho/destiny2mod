"""Decode owned Work29 BA38E0 predicates and emit source ASTs; never evaluate them."""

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
from audit_solar_collision_sources import typed_array

def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n);resources={};works=[];cases=[]
 def ints(v):return 'new int[]{'+','.join(f'0x{x:08X}'for x in v)+'}'
 def group(b,at):
  arr=typed_array(b,at+8,s);assert arr['element_schema']=='808091B7';assert b[at]in(0,1)
  result=dict(offset=at,mode=b[at],byte1=b[at+1],array=arr,rows=[]);jj=[]
  for row in arr['rows']:
   r=row['offset'];q=r+8+struct.unpack_from('<q',b,r+8)[0];typ=struct.unpack_from('<I',b,q-4)[0]
   z=dict(row_offset=r,inverted=b[r]==1,offset=q,schema=f'{typ:08X}',raw=b[q:q+s.schema(typ)['declared_value_size']].hex())
   assert b[r]in(0,1)
   if typ==0x808091b1:
    z['group'],term=group(b,q)
   elif typ==0x808091b0:
    tag,flags,h64=struct.unpack_from('<IIQ',b,q+8);assert flags==1 and h64==0
    path=_project_path(Path(f'E:/A2/solar_grenade_work29_conditions_20261014_run1/raw/{tag:08X}.bin'))
    rb=path.read_bytes();assert struct.unpack_from('<I',rb,0)[0]==len(rb)
    sub,expr=group(rb,8);resources[f'{tag:08X}']=dict(source=pin(path),schema='808091B2',group=sub)
    z['reference']=dict(direct=f'{tag:08X}',flags=flags,hash64=h64);term=f'new Reference({q},0x{tag:08X},{expr})'
   elif typ==0x808042c9:
    mask=struct.unpack_from('<I',b,q)[0];z['type_mask']=f'{mask:08X}';term=f'new TypeMask({q},0x{mask:08X})'
   elif typ==0x808042d8:
    term=f'new HasParent({q})'
   elif typ==0x808042cb:
    assert b[q+0x58]==0;m=q+0x60+struct.unpack_from('<q',b,q+0x60)[0];assert struct.unpack_from('<I',b,m-4)[0]==0x8080976e
    req=list(struct.unpack_from('<14I',b,m));exc=list(struct.unpack_from('<14I',b,m+56));skip1=b[m+112]!=0;skip2=b[m+113]!=0
    z['mask']=dict(offset=m,raw=b[m:m+116].hex(),required=req,excluded=exc,skip_required=skip1,skip_excluded=skip2)
    term=f'new Tags({q},{m},{ints(req)},{ints(exc)},{str(skip1).lower()},{str(skip2).lower()})'
   else:raise ValueError(hex(typ))
   result['rows'].append(z);jj.append(f'new Row({r},{str(z["inverted"]).lower()},{term})')
  return result,f'new Group({at},{b[at]},List.of('+','.join(jj)+'))'
 specs=[('80C3576A',_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin')),[(0,6176)]),
  ('80C359DC',EV/'solar_grenade_ff_package_sources_run1/raw/80C359DC.bin',[(0,7200),(1,11312)]),
  ('80C357D6',EV/'solar_grenade_ff_package_sources_run1/raw/80C357D6.bin',[(22,30944)]),
  ('80C3115E',_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run9/raw/80C3115E.bin')),[(21,23072),(34,34528)])]
 for tag,path,rows in specs:
  b=path.read_bytes()
  for work,at in rows:
   tree,expr=group(b,at+0x30);works.append(dict(sequence=tag,work=work,source=pin(path),definition=at,group=tree))
   cases.append(f'            case "{tag.lower()}:{work}" -> new Source(0x{tag},{work},{expr});')
 java=JAVA/'NativeSolarWork29PresentationConditionSources.java'
 java.write_text('''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
import static com.atlanticpho.destiny2mod.client.render.NativeSolarWork29PresentationConditions.*;
/** Generated from the six original Work29 source groups. Unregistered. */
final class NativeSolarWork29PresentationConditionSources {
    private NativeSolarWork29PresentationConditionSources() {}
    static Source require(int sequence,int work) {
        return switch(Integer.toHexString(sequence)+":"+work) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Unowned presentation predicate");
        };
    }
}
''',encoding='utf8')
 native=[]
 for rva in [0xba3850,0xba3930,0xba1f90,0x1441320,0x17c87b0,0x941e0,0x940f0,0x93d20]:
  q=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,q);native.append(pin(q))
 for begin,end,last in [(0xba38e0,0xba392a,'jmp'),(0x256850,0x256855,'jmp'),(0xba1ef0,0xba1f4a,'ret'),(0xba1f60,0xba1f6b,'jmp'),(0xc52530,0xc52553,'ret'),(0xc524e0,0xc52500,'ret'),(0xc50e70,0xc50e7d,'jmp')]:
  ins=list(n.md.disasm(n.image[begin:end],BASE+begin));assert ins[-1].address+ins[-1].size==BASE+end and ins[-1].mnemonic==last
  q=a.out/'native'/f'{begin:08X}_bounded.asm';q.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(q))
 registration=[]
 for schema,slot,table,consumer in [('808091B0',0x28672d0,0x21ff1a8,0xba1ef0),('808091B1',0x28672c8,0x21ff190,0xba1f60),('808042C9',0x2a6e060,0x223f388,0xc52530),('808042D8',0x2a6dfc0,0x223f298,0xc524e0)]:
  descriptor=struct.unpack_from('<Q',n.image,slot)[0]-BASE
  identities=[v for v in s.schema(schema)['native_identities']if int(v['descriptor'],16)==BASE+descriptor]
  assert len(identities)==1 # Immutable identity join, never uninitialized descriptor BSS contents.
  assert struct.unpack_from('<Q',n.image,table+8)[0]==BASE+consumer
  registration.append(dict(schema=schema,identity=identities[0],slot=f'{slot:08X}',descriptor=f'{descriptor:08X}',vtable=f'{table:08X}',consumer=f'{consumer:08X}'))
 report=dict(schema=1,skill=2216698406,tool=pin(__file__),image=pin(n.path),resources=resources,works=works,native=native,registration=registration,
  java=[pin(java),pin(JAVA/'NativeSolarWork29PresentationConditions.java'),pin(JAVA/'NativeSolarChildActors.java')],
  rules=dict(context='BA38E0 resolves each entity+4C; BA3930 builds owner/entity pairs via D85E0. All these actual leaves use context+4, the recipient entity.',
   composition='91B0 resource body+8 ->BA3850;91B1 ->256850 ->BA3850; mode0 AND,mode1 OR, short-circuit; empty groups returntrue.91B7 rowbyte0==1 inverts result.',
   type='42C9/C52530 checks source mask bit entity+8 using low13-bit entity pool index; x86 variable shift count masked31.',parent='42D8/C524E0 returns entity+3C!=-1, without interpreting a human-readable actor category.',
   tags='42CB/C50E70 passes definition+58/context+4 to0941E0. Source mode0 and complete116-byte976E masks; actor-1 false; actual977A miss zero tags.',
   components='Node shares NativeSolarComponentRoot flags0 and per-component source definitions. initializeOriginalDa1f0 remains an explicit actual lifecycle stage.'),
  remaining=['Concrete MC source entity pool/type byte/parent/977A bindings and Work29 recipient scene delivery',
   'BA1F90 protected registry pointer decoding remains distinct from proven type registration and suffix dispatch',
   'Whole-skill assembly and then permitted whole-skill validation'],
  source_only=True,expressions_executed=False,compiled=False,native_VM_GL_MC_executed=False,registered=False,whole_skill_complete=False)
 q=a.out/'report.json';q.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(pin(q)))
if __name__=='__main__':main()
