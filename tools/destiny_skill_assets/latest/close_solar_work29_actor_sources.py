"""Decode all six owned Work29 definitions and emit their actual typed child source.
Reads BIN/native instructions only. No expression, Java, native, VM, renderer or game execution.
"""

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
from current_native_schema_index import CurrentSchemaIndex
from audit_solar_collision_sources import typed_array
from hud_transition import decode_scalar_curve
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
JAVA=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render')
def pin(p):
 p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def h(x):return f'0x{x:08X}'
def jl(xs):return 'List.of('+','.join(xs)+')'
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
 specs=[('80C3576A',_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin')),[(0,6176)]),
 ('80C359DC',EV/'solar_grenade_ff_package_sources_run1/raw/80C359DC.bin',[(0,7200),(1,11312)]),
 ('80C357D6',EV/'solar_grenade_ff_package_sources_run1/raw/80C357D6.bin',[(22,30944)]),
 ('80C3115E',_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run9/raw/80C3115E.bin')),[(21,23072),(34,34528)])]
 works=[];java=[];conditionjava=[]
 for tag,p,sourceworks in specs:
  b=p.read_bytes()
  for wi,at in sourceworks:
   assert struct.unpack_from('<I',b,at-4)[0]==0x80803f24
   assert struct.unpack_from('<I',b,at+0x84)[0]==0 and b[at+0x4ca]==1 and b[at+0x512:at+0x514]==bytes(2)
   publication=typed_array(b,at+0x1c8,s);assert publication['count']==0
   def inputs(where):
    result=[];jj=[]
    for row in typed_array(b,where,s)['rows']:
     off=row['offset'];expr=decode_scalar_curve(b,off,'latest',input_names=['source_time','bound_owner_input'])
     ind=typed_array(b,off+48,s);assert ind['element_schema']=='80800007'and ind['count']==1
     index=struct.unpack_from('<I',b,ind['rows'][0]['offset'])[0];key=struct.unpack_from('<I',b,off+64)[0]
     mode='BOUND'
     if expr['bytecode']!=[0x4a,1,0x4c,0]:
      assert expr['bytecode']==[0x42,0,0x4a,1,0x42,1,0x15,0x4c,0]and expr['constants']==[[10.]*4,[10.]*4]
      mode='TEN_TIMES_BOUND_PLUS_TEN'
     else:assert not expr['constants']
     result.append(dict(row=row,expression=expr,index_array=ind,index=index,key=f'{key:08X}',mode=mode))
     jj.append(f'new NativeSolarWork29Actor.CreationInput({h(key)},{index},{off},NativeSolarWork29Actor.Expression.{mode})')
    return result,jl(jj)
   top,topjava=inputs(at+0x150);direction,scalar=struct.unpack_from('<II',b,at+0x170)
   assert(direction,scalar)==(0x12422c84,0x42aae780)
   children=[];childjava=[];nested=[]
   def descend(arrayat,ancestors,nestedinputs,nestedjava):
    arr=typed_array(b,arrayat,s);assert arr['count']==0 or arr['element_schema']=='80803F2A'
    for row in arr['rows']:
     r=row['offset'];assert struct.unpack_from('<I',b,r)[0]==0
     c=r+0x58+struct.unpack_from('<q',b,r+0x58)[0];typ=struct.unpack_from('<I',b,c-4)[0]
     size=s.schema(typ)['declared_value_size'];source=dict(row=row,offset=c,schema=f'{typ:08X}',raw=b[c:c+size].hex())
     if typ==0x8080211b:
      conditions=typed_array(b,c+0x10,s);conditionrows=[]
      for cr in conditions['rows']:
       co=cr['offset'];target=co+8+struct.unpack_from('<q',b,co+8)[0];ct=struct.unpack_from('<I',b,target-4)[0]
       assert ct in(0x808042cb,0x808042d5)
       conditionrows.append(dict(row=cr,offset=target,schema=f'{ct:08X}',raw=b[target:target+s.schema(ct)['declared_value_size']].hex()))
       if ct==0x808042cb:
        pointer=target+0x60;mask=pointer+struct.unpack_from('<q',b,pointer)[0]
        assert b[target+0x58]==0 and struct.unpack_from('<I',b,mask-4)[0]==0x8080976e
        required=list(struct.unpack_from('<14I',b,mask));excluded=list(struct.unpack_from('<14I',b,mask+56))
        assert not any(excluded)and b[mask+112:mask+116]==bytes.fromhex('00010000')
        conditionrows[-1]['compiled_mask']=dict(offset=mask,raw=b[mask:mask+116].hex(),required=required)
       else:
        ia=typed_array(b,target+8,s);assert ia['element_schema']=='8080920F'and ia['count']==1
        ir=ia['rows'][0]['offset'];assert b[ir:ir+4]==bytes(4)
        key=struct.unpack_from('<I',b,ir+4)[0];assert key==(0x520e036d if tag=='80C3576A'else 0x52cd99d5)
        left=decode_scalar_curve(b,target+0x18,'latest',input_names=[f'original_{key:08X}'])
        right=decode_scalar_curve(b,target+0x58,'latest',input_names=[f'original_{key:08X}'])
        assert left['bytecode']==[0x4a,0,0x4c,0]and not left['constants']
        assert right['bytecode']==[0x42,0,0x4c,0]and right['constants']==[[.5,0.,0.,1.]]and b[target+0x88]==5
        conditionrows[-1].update(input=ia,key=f'{key:08X}',left=left,right=right,mode=5,inverted=b[co]==1)
      assert len(conditionrows)==2 and b[c+8]==0 and b[conditions['rows'][0]['offset']]==0
      conditionjava.append(f'        new NativeSolarWork29Conditions.Source({h(int(tag,16))},{c+8},new int[]{{'+','.join(h(v)for v in required)+'},'+h(key)+','+str(conditionrows[1]['inverted']).lower()+')')
      ni,nj=inputs(c+0x50);gate=dict(offset=c,selector=b[c],condition=c+8)
      nested.append(dict(**source,conditions=conditions,condition_children=conditionrows,inputs=ni))
      descend(c+0x30,ancestors+[gate],ni,nj);continue
     assert typ in(0x80803f31,0x80803f32,0x80803f33,0x80803f34)
     aj=jl([f'new NativeSolarWork29Dispatch.Nested({g["offset"]},{g["selector"]},{g["condition"]})'for g in ancestors])
     actor='null';component='null';actorselector=-1
     if typ in(0x80803f31,0x80803f32):
      direct,flags,hash64=struct.unpack_from('<IIQ',b,c+8);actorselector=b[c+24]if typ==0x80803f31 else-1
      actor=f'new NativeSolarWork29Actor.Source({h(int(tag,16))},{wi},{c},{h(typ)},new NativeSolarWork16.Reference({h(direct)},{h(flags)},0x{hash64:016X}L),new NativeSolarWork29Actor.Inputs({topjava},{h(direction)},{h(scalar)}),{nestedjava})'
      source.update(reference=dict(direct=f'{direct:08X}',flags=flags,hash64=f'{hash64:016X}'),selector=actorselector,creation150=top,nestedCreation50=nestedinputs)
     else:
      curves=[]
      for off,value in [(0x30,1.),(0x70,1.),(0xb0,0.)]:
       expr=decode_scalar_curve(b,c+off,'latest',input_names=['source_time','bound_owner_input'])
       assert expr['bytecode']==[0x42,0,0x4c,0]and expr['constants']==[[value]*4];curves.append(expr)
      direct=struct.unpack_from('<I',b,c+8)[0];selector=b[c+0xf0]if typ==0x80803f33 else-1
      component=f'new NativeSolarWork29Dispatch.Component({h(direct)},{selector},{c})'
      source.update(direct=f'{direct:08X}',selector=selector,curves=curves)
     source['ancestors']=ancestors;children.append(source)
     childjava.append(f'new NativeSolarWork29Dispatch.Child({r},{c},{h(typ)},{aj},{actorselector},{actor},{component})')
   descend(at+0x160,[],[],'List.of()')
   works.append(dict(sequence=tag,index=wi,offset=at,source=pin(p),raw=b[at:at+0x520].hex(),inputs=top,children=children,nested=nested,
       repeat_interval_bits=0,source4ca=True,source512=False,source513=False,publication1c8=publication))
   java.append(f'        new NativeSolarWork29Dispatch.Work({h(int(tag,16))},{wi},{at},{jl(childjava)})')
 assert len(works)==6 and sum(len(w['children'])for w in works)==12
 text='''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Frozen original Work29 typed source, generated without running any source expression. */
final class NativeSolarWork29Sources {
    private NativeSolarWork29Sources() {}
    static final List<NativeSolarWork29Dispatch.Work> ALL=List.of(
'''+',\n'.join(java)+''');
    static final List<NativeSolarWork29Conditions.Source> CONDITIONS=List.of(
'''+',\n'.join(conditionjava)+''');
    static NativeSolarWork29Conditions.Source condition(int sequence,int offset) {
        return CONDITIONS.stream().filter(c->c.sequence()==sequence&&c.original91b3Offset()==offset).findFirst()
            .orElseThrow(()->new IllegalArgumentException("Not a frozen original Work29 condition"));
    }
    static NativeSolarWork29Dispatch.Work find(int sequence,int workIndex) {
        return ALL.stream().filter(w->w.sequence()==sequence&&w.workIndex()==workIndex).findFirst()
            .orElseThrow(()->new IllegalArgumentException("Not a frozen original Work29"));
    }
}
'''
 (JAVA/'NativeSolarWork29Sources.java').write_text(text,encoding='utf8')
 native=[]
 for at in [0x172c0c0,0x172c6b0,0x17296b0,0x17291b0,0x636f30,0xd92c0,0x144b1b0,0x1449fb0,
       0x1723270,0x854cf0,0x854490,0x84db40,0x1743860,0x1612350,0x17c87b0,0xba3930,0xba1f90,0xc0ee80,0x256a30,0xd7020,0xedb040]:
  q=a.out/'native'/f'{at:08X}.asm';n.dump(at,q);native.append(pin(q))
 leaf=[]
 for begin,end in [(0x164a340,0x164a36f),(0x4441b1,0x4441f9),(0xc51830,0xc5183b),(0xc50e70,0xc50e7d),(0x164a450,0x164a469)]:
  ins=list(n.md.disasm(n.image[begin:end],BASE+begin));assert ins[-1].address+ins[-1].size==BASE+end
  q=a.out/'native'/f'{begin:08X}_bounded.asm';q.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');leaf.append(pin(q))
 report=dict(schema=1,skill=2216698406,tool=pin(__file__),image=pin(n.path),works=works,native=native,bounded=leaf,
   upstream=pin(EV/'solar_grenade_full_source_closure_run1/work29_consumer_closure_run3/report.json'),
   corrections=['3F33 and3F34 both use172C6B0 component activation; first17296B0 comparison is a different type and is not owned by these children.',
    'One creation expression is10*bound1+10 using separate MULPS/ADDPS. Do not flatten it to pass-through.',
    'D92C0 creates a component allocation whose root2C is the selected entity;636F30 writes root+0 flags, not entity+4.'],
   java=[pin(JAVA/x)for x in ['NativeSolarWork29Actor.java','NativeSolarWork29Dispatch.java','NativeSolarWork29Sources.java','NativeSolarWork29Conditions.java','NativeSolarRelatedActorFactory.java','NativeSolarChildActors.java']]+[pin(JAVA.parent.parent/'ability/NativeSolarActorSelection.java')],
   remaining=['Actual1726180 spatial target query/async pools and fullWork29 lifecycle binding',
    'Actual actor relationship/977A/named520E036D-or52CD99D5 scene queries for source-converted1723270 and91B3',
    '172C6B0 request/4099 delivery concrete scene binding; separateEDB040 is proven no-publication by all six source1C8 count0',
    'D92C0/CD2DC0 original resource admission/authority and concreteMCFactory publication stages'],
   expressions_executed=False,native_executed=False,compiled=False,VM_GL_MC_run=False,registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
 q=a.out/'report.json';q.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(q)))
if __name__=='__main__':main()
