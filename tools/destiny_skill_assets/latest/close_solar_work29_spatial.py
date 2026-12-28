"""Freeze Work29 sphere ordering,914C LOS and unregistered MC geometry source; never execute a callback."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex,BASE
from current_native_schema_index import CurrentSchemaIndex
from close_solar_work29_actor_sources import pin,EV,JAVA
from trace_player import resource

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=False)
 n=CurrentNativeIndex();schema=CurrentSchemaIndex(n);rows=[]
 specs=[('80C3576A',_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw/80C3576A.bin')),[(0,6176)]),
  ('80C359DC',EV/'solar_grenade_ff_package_sources_run1/raw/80C359DC.bin',[(0,7200),(1,11312)]),
  ('80C357D6',EV/'solar_grenade_ff_package_sources_run1/raw/80C357D6.bin',[(22,30944)]),
  ('80C3115E',_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run9/raw/80C3115E.bin')),[(21,23072),(34,34528)])]
 for tag,path,works in specs:
  b=path.read_bytes()
  for index,at in works:
   kind,shape=resource(b,at+0x28);assert kind==0x80809138 and b[shape:shape+4]==bytes.fromhex('02000000')
   selected=resource(b,shape+8);filt=None
   if selected:
    cl,f=selected;assert cl==0x8080914c and schema.schema('8080914C')['declared_value_size']==128
    methods=[]
    for ordinal in range(5):
     pair=struct.unpack_from('<4IQ',b,f+ordinal*24)
     assert pair==(0x8080914c,ordinal,int(tag,16),0x8080914c,f)
     methods.append(dict(ordinal=ordinal,source_reference=pair))
    filt=dict(offset=f,source128=b[f:f+128].hex(),methods=methods,radius_bits=f'{struct.unpack_from("<I",b,f+120)[0]:08X}')
   assert struct.unpack_from('<i',b,at+0x48)[0]==-1
   assert resource(b,at+0x148) is None and struct.unpack_from('<I',b,at+0x1c8)[0]==0
   assert b[at+0x84:at+0x8c]==bytes(8)
   mask=((b[at+0x4c9]|0x5ffe6)<<5)|(struct.unpack_from('<b',b,at+0x4c8)[0]&0x33f);assert mask==0xbffcc1
   bound=[]
   for off in [0xc8,0x108]:
    expr=at+off;count=struct.unpack_from('<I',b,expr+0x30)[0]
    ptr=expr+0x38;rel=struct.unpack_from('<q',b,ptr)[0]
    values=list(struct.unpack_from('<'+'I'*count,b,ptr+rel+16)) if count else []
    assert values==([0]if tag=='80C3576A'and off==0xc8 else[])
    bound.append(dict(offset=off,count=count,sequence_bound_indices=values))
   rows.append(dict(sequence=tag,index=index,definition=at,source=pin(path),selector=struct.unpack_from('<I',b,at+0x24)[0],
    displacement70=b[at+0x70:at+0x80].hex(),shape=shape,radius_bits=f'{struct.unpack_from("<I",b,shape+4)[0]:08X}',filter=filt,
    child_count=struct.unpack_from('<I',b,at+0x160)[0],type_mask='1FFFFFFF',physics_mask=f'{mask:08X}',limit48=-1,bound_inputs=bound))
 native=[]
 for rva in [0x1726180,0x28b310,0x28b860,0x145d410,0xbcbc10,0xaf48b0,0x17b49b0,0xaf4710,0x1743860,
  0x16d7650,0x16d6fe0,0x286090,0x22bba0,0x22ca90,0x2812a0,0x26eb50,0x145e020,0x145e130,
  0x7feb80,0x7fcd30,0x28ad20,0x28b0c0,0x10ed660,0x10ef890,0x10f5c0,0x172a070,0x172a1d0,0x10f05e0,0x1430040,0xd68b50]:
  assert n.entry(rva);p=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,p);native.append(pin(p))
 leaves=[]
 for start,end in [(0x44110,0x44121),(0x1452ca0,0x1452ca5),(0x39670,0x3967f),(0x39680,0x3968f),(0x397e0,0x397ef)]:
  ins=list(n.md.disasm(n.image[start:end],BASE+start));assert ins[-1].address+ins[-1].size==BASE+end and ins[-1].mnemonic=='ret'
  p=a.out/'native'/f'{start:08X}_bounded.asm';p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');leaves.append(pin(p))
 table=[]
 for i,wanted in enumerate([0x285c30,0x2853c0,0x145ecb0,0x286090,0x285850]):
  at=0x22357e0+i*16;value,signature,flags=struct.unpack_from('<QII',n.image,at);assert value==BASE+wanted
  table.append(dict(ordinal=i,table_rva=f'{at:08X}',callback_rva=f'{wanted:08X}',signature=f'{signature:08X}',flags=f'{flags:08X}'))
 assert struct.unpack_from('<I',n.image,0x2891ba4)[0]==0x19000
 assert struct.unpack_from('<Q',n.image,0x2164b68)[0]==BASE+0x44110
 constants={f'{at:08X}':n.image[at:at+size].hex()for at,size in[(0x219fc58,4),(0x21de2e0,16),(0x2200320,16),(0x22002f8,4),
  (0x21a0550,16),(0x21de320,16),(0x21de1d0,16),(0x2891ba4,4),(0x2164b68,8)]}
 exact=[]
 for rva,wanted in {0x172663f:'cmp edx, dword ptr [rsp + 0x78]',0x1726645:'cmp esi, 0xa',0x1726684:'inc esi',
  0x17266ea:'addss xmm7, xmm0',0x1726d22:'lea rax, [rip + 0x1b7c957]',0xbcbc74:'cmovb rdx, rcx',
  0x10f699:'lea rax, [rip + 0x161a9d0]',0x10f6a4:'mov qword ptr [rbp - 9], rax',
  0x10f6a8:'mov qword ptr [rbp - 1], rax',0x10f6ac:'mov qword ptr [rbp + 0xf], rax'}.items():
  i=next(n.md.disasm(n.image[rva:rva+16],BASE+rva));actual=i.mnemonic+' '+i.op_str
  assert actual==wanted,(hex(rva),actual,wanted)
  exact.append(dict(rva=f'{rva:08X}',bytes=i.bytes.hex(),instruction=actual))
 report=dict(schema=1,skill=2216698406,tool=pin(__file__),image=pin(n.path),sources=rows,native=native,bounded_leaves=leaves,
  registry914c=dict(owner='016D7650',registered_count=5,table=table,actual_filter_selector=3),constants=constants,exact=exact,
  source_rules=dict(query='9138 sphere: source radius times query-frame scale, source threshold302F920, capacity256 deduplicated physics IDs then unsigned descendingBCBC10; source predicate swap-last removes failures.',
   order='17B49B0 uses19000 type mask and!1743860: first special outputs at front; skip excess normal candidates, remaining normal outputs enter back in reverse order. Final capacity64. Source wrapper limit48=-1.',
   filter='914C selector3->286090, first center ray; ordinary blocked result returns true. AF4710 uses59000 mask, proven44110 initializer sets bit18 over immutable19000. Special blocked ray gets4 directions[P,P cross direction,-second,-P],2 rays each. Filter-call counter includes every special call, so it is not ten additional ordinary candidates.',
   ray='7FE2D0 tail7FEB80 extends nonzero ray by original3BB6D86F(.00558), applies hit-normal/fraction correction and restores original segment range before returning. No screen visibility query.',
   curves='C8 only3576A uses exact sequence-bound0/key99B1D826; otherC8 and all108 are constant1. Actual10EF890 invalid float4 sanitation retained. All148 optional pointers null.98 receives1-proximity.',
   queue='Native end10,stop18,destroy28 all172A070. Prior stop18=null is corrected. Target priority43 reads actual32A3680 only AFTER allocation; priority44/clock are sampled by1726180 once before queue traversal.',
   work16='Additional destruction28=142FEA0 and category58=1430040 are actual. Category resolves created weak20 thenD68B50 typed-interface publication; it is not a direct mutation of owner bytes.'),
  java=[pin(JAVA/name)for name in ['NativeSolarWork29SpatialFilter.java','NativeSolarMcSpatialScene.java','NativeSolarWork29Query.java','NativeSolarWork29.java','NativeSolarWork29Queues.java','NativeSolarWork16.java']],
  mc_inputs=['Same actualActorScene and reversibleSourceSpace','Explicit original entity/collider binding and collision-layer mapping for MC solids/fluids/entities',
   'Actual type8/1743860 exclusion bit/32A3680 priority bit and physics288 disable state','Same sequence route and bound input allocation','Actual policy304/854870 priority/source clocks'],
  remaining=['Assemble the MC scene collision layers and actual source actor state into whole-skill Services and target pools',
   'Actual Work75 controlled-player receiver binding remains external; do not hard-bind the mismatching C2FF3C candidate',
   'Whole-skill integration before any authorized compilation/runtime validation'],
  source_only=True,formulas_executed=False,native_VM_GL_MC_executed=False,compiled=False,registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(pin(p)))
if __name__=='__main__':main()
