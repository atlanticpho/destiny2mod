"""Static Work16 factory/transform/publication closure for all30 frozen Solar works.
Reads original BINs and native instructions; never evaluates source expressions,
executes native code, compiles Java, starts a VM, renders or launches the game.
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
def pin(path):
 p=_project_path(Path(path)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def f(bits):return f'Float.intBitsToFloat(0x{bits:08X})'
def vec(bits):return 'new float[]{'+','.join(f(x)for x in bits)+'}'
def h(value):return f'0x{value:08X}'

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
 a.out.mkdir(parents=True,exist_ok=False)
 n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
 p=EV/'solar_work16_distribution_closure_run1/report.json';previous=json.loads(p.read_text(encoding='utf8'))
 assert pin(p)['sha256']=='9cc0a8dc2a85b34ba73e5eec83033097654409d4b5d515ae19cee9615a539142'
 binding_path=EV/'solar_grenade_sequence_graph_bindings_run1/report.json'
 bindings=json.loads(binding_path.read_text(encoding='utf8'))
 assert pin(binding_path)['sha256']=='6e67a2924b007cc0e692fe242380992a4be68afa0d386b3c3a6a04b4bd434fcc'
 prior_bind=EV/'solar_grenade_ad9e_creation_closure_run1/receipt.json'
 distribution={(x['owner'],x['work_index']):x for x in previous['distributions']}
 works=[];java=[]
 for w in previous['works']:
  source=_project_path(Path(w['source']['path']));b=source.read_bytes();at=w['work']['offset'];raw=b[at:at+272]
  assert pin(source)==w['source'] and raw.hex()==w['raw272']
  assert raw[0x20]==255 and raw[0x68]==255 and raw[0x64:0x67]==bytes(3)
  assert raw[0x88:0x8a]==bytes(2) and raw[0xe0:0x100]==bytes(32)
  assert struct.unpack_from('<3I',raw,0x100)==(0x811c9dc5,)*3
  assert struct.unpack_from('<I',raw,0x60)[0]==0 and struct.unpack_from('<q',raw,0x80)[0]==0
  assert struct.unpack_from('<I',raw,0x90)[0]==0 and not(raw[8]&0x18) and raw[0x18:0x1c]==bytes(4)
  assert struct.unpack_from('<4I',raw,0x40)==(0,0,0,0x3f800000)
  arrays=typed_array(b,at+0xa0,s);inputs=[]
  for row in arrays['rows']:
   row_at=row['offset'];expr=decode_scalar_curve(b,row_at,'latest',input_names=['source_time','bound_owner_input'])
   assert expr['bytecode']==[0x4a,1,0x4c,0] and not expr['constants']
   indices=typed_array(b,row_at+48,s)
   assert indices['element_schema']=='80800007' and indices['count']==1
   index=struct.unpack_from('<I',b,indices['rows'][0]['offset'])[0];key=struct.unpack_from('<I',b,row_at+64)[0]
   joins=[v for v in bindings['binding_rows']if v['sequence']==w['owner'] and v['bound_index']==index]
   # The earlier formal Work13 contract closes3576A; the newer49row report
   # covers newly recursive sequences and intentionally does not duplicate it.
   if w['owner']!='80C3576A':assert joins and all(v['key']==f'{key:08X}'for v in joins)
   inputs.append(dict(key=f'{key:08X}',index=index,row=row,expression=expr,index_array=indices,
       bindings=joins,prior_contract=pin(prior_bind)if not joins else None))
  d=distribution.get((w['owner'],w['work']['index']))
  if d:assert raw[0xd0]==0
  ref_tag,ref_flags,ref_hash=struct.unpack_from('<IIQ',raw,0x70)
  assert ref_tag==0xffffffff and ref_flags==0 and ref_hash
  corrected=dict(owner=w['owner'],work=w['work'],source=pin(source),raw272=raw.hex(),
      creation_kind=raw[0x67],resource_reference=dict(direct=f'{ref_tag:08X}',flags=ref_flags,hash64=f'{ref_hash:016X}'),
      frame_selector=struct.unpack_from('<i',raw,0xb0)[0],
      motion_amplitude_b4_bits=list(struct.unpack_from('<2I',raw,0xb4)),
      scale_bc_bits=list(struct.unpack_from('<2I',raw,0xbc)),
      displacement_bits=list(struct.unpack_from('<4I',raw,0x30)),
      rotation_bits=list(struct.unpack_from('<4I',raw,0x40)),
      inputs=inputs,distribution=d,
      source_reductions=dict(authority_selector_negative=True,owned_duration_zero=True,runtime64=False,
          correction64=False,correction65=False,world_offset66=False,copy80_absent=True,
          attachment_kind1_excluded=True,attachment_radius60_zero=True,optional88=False,flag89=False,
          typed90_empty=True,vector_e0_selector_zero=True,vector_e0_value_zero=True,
          namespace100='811C9DC5',local_transform104='811C9DC5',substitution108='811C9DC5'))
  works.append(corrected)
  distribution_java='null'
  if d:
   rows=[]
   for dr in d['rows']:
    vals=dr['bits'];rows.append('new NativeSolarSpawnDistribution.Row('+','.join([f(vals[0]),f(vals[1]),f(vals[2]),str(vals[3]),f(vals[4])])+')')
   distribution_java='new NativeSolarSpawnDistribution.Definition('+','.join([f(x)for x in d['angle58_5c_bits']])+','+str(d['count60'])+',List.of('+','.join(rows)+'))'
  inputs_java='List.of('+','.join('new NativeSolarWork16.CreationInput('+h(int(i['key'],16))+','+str(i['index'])+','+str(i['row']['offset'])+')'for i in inputs)+')'
  args=[h(int(w['owner'],16)),str(w['work']['index']),str(at),str(raw[0x67]),
      f'new NativeSolarWork16.Reference({h(ref_tag)},{h(ref_flags)},0x{ref_hash:016X}L)',
      str(corrected['frame_selector']),vec(corrected['displacement_bits']),vec(corrected['rotation_bits'])]
  args += [f(x)for x in corrected['motion_amplitude_b4_bits']+corrected['scale_bc_bits']]
  args += [distribution_java,inputs_java]
  java.append('        new NativeSolarWork16.Definition('+','.join(args)+')')
 assert len(works)==30 and sum(len(w['inputs'])for w in works)==13
 assert sum(w['creation_kind']==2 for w in works)==27 and sum(w['creation_kind']==0 for w in works)==3
 source_text='''package com.atlanticpho.destiny2mod.client.render;

import java.util.List;

/** Frozen245048 Solar8485 source values. Generated by static BIN decoding;
 * B4/B8 are vector amplitude, not lifetime. No execution or registration. */
final class NativeSolarWork16Sources {
    private NativeSolarWork16Sources() {}
    static final List<NativeSolarWork16.Definition> ALL = List.of(
'''+',\n'.join(java)+''');

    static NativeSolarWork16.Definition find(int ownerResource,int workIndex) {
        return ALL.stream().filter(row -> row.ownerResource()==ownerResource && row.workIndex()==workIndex)
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Not an original Solar Work16"));
    }
}
'''
 (JAVA/'NativeSolarWork16Sources.java').write_text(source_text,encoding='utf8')
 native=[]
 for rva in [0x142e3c0,0x1435b90,0x636f30,0x1115d30,0x1115dd0,0x142ff00,
    0x10e8400,0x10f0060,0x10e7980,0x1435820,0x142fab0,0x1116060,0xcd28b0,
    0x459350,0x22f4c0,0x22dfa0,0x643220]:
  q=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,q);native.append(pin(q))
 bounded=[]
 for begin,end in [(0x10438f0,0x104398a),(0x39670,0x3967f),(0x39680,0x3968f),
    (0x396e0,0x396f1),(0x397e0,0x397ef),(0x39820,0x3982f),(0x39830,0x3983f),(0x3b570,0x3b57f),
    (0x93f620,0x93f648),(0x2338a0,0x2338c8)]:
  instructions=list(n.md.disasm(n.image[begin:end],BASE+begin));assert instructions[-1].address+instructions[-1].size==BASE+end
  q=a.out/'native'/f'{begin:08X}_bounded.asm';q.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n',encoding='utf8')
  bounded.append(pin(q))
 constants=[]
 for leaf,global_rva,literal,expected in [
    (0x39670,0x302f920,0x21a0550,[0x38d1b717]*4),
    (0x39680,0x302f930,0x21de320,[0x322bcc76]*4),
    (0x396e0,0x302f8b0,0x21de490,[0,0,0,0xffffffff]),
    (0x397e0,0x302f980,0x21de1d0,[0xbf800000]*4),
    (0x39820,0x302f9c0,0x21d61f0,[0x3f000000]*4),
    (0x39830,0x302f9b0,0x21d61b0,[0x3e800000]*4),
    (0x3b570,0x31d8ff0,0x21e3670,[0x42c80000]*4)]:
  bits=list(struct.unpack_from('<4I',n.image,literal));assert bits==expected
  pointers=[i for i in range(0x215c000,0x2180000,8)if struct.unpack_from('<Q',n.image,i)[0]==BASE+leaf]
  assert len(pointers)==1
  constants.append(dict(global_rva=f'{global_rva:08X}',initializer=f'{leaf:08X}',crt_pointer=f'{pointers[0]:08X}',
      literal=f'{literal:08X}',bits=[f'{x:08X}'for x in bits],rule='Value derives from immutable literal + bounded original CRT leaf, not snapshot BSS'))
 assert list(struct.unpack_from('<4I',n.image,0x21de1e0))==[0,0,0,0x80000000]
 assert struct.unpack_from('<I',n.image,0x219fc58)[0]==0x322bcc76
 type_slots={}
 for global_rva,tag in [(0x287a138,0x80808621),(0x2879ae0,0x80808646),
    (0x2867588,0x80808ae5),(0x2867490,0x80809449),(0x28674a0,0x80809447)]:
  schema=s.schema(tag);descriptor=struct.unpack_from('<Q',n.image,global_rva)[0]
  assert any(int(i['descriptor'],16)==descriptor for i in schema['native_identities'])
  type_slots[f'{global_rva:08X}']=dict(schema=schema,descriptor=f'{descriptor:X}')
 result=dict(schema=1,skill=2216698406,source_only=True,tool=pin(__file__),image=pin(n.path),
   distribution_contract=pin(p),input_binding_contract=pin(binding_path),works=works,
   correction='Earlier distribution report field lifetime_range_b4_bits is misnamed:1435B90 samples it into quaternion forward vector,8621+20 and9449+0. Duration is work18=0.',
   native=native,bounded=bounded,constants=constants,types=type_slots,
   factory=dict(start='142FED0->142E3C0',selector68='allFF:10E8400 returnsfalse;1115D30 skips10EE230',
    prepare='CD2DC0(resource70,sharedRNG)->CCFB00;79B600(actualweakactor24,resource,owner383bit0)',
    identity='Selectedactor10F12A0,EDA6F0 ownershipactor,owner24 andowner2C are independent actual inputs.',
    context='copy selectedentity C0 quaternion/decodedD0 position;CD25F0 ownership;10E7980 A0 pass-through creation batch capacity32 before kind67 branch',
    frame='10F0060 selectorB0 gets actual459780/E272E0 frames;source limit from owner definition238/249,cap25;distributionCount1 all24',
    transform='offset if squaredxyz>bits322BCC76;rotate by frame quaternion, preservepositionw;SSE compose localidentity and RSQRT normalize',
    ground='owner345bit0 only:7FE2D0 queryA8/maskFFFFFF, startposition+Z10/endposition;success packs height/normal into32B9447',
    attachment='kind67=2 excludes kind1 copy;source60=0 excludesnearbylookup;attachment+40 remains-1 so1116860 skipped',
    RNG='One sourceBC/C0 draw every independent actor even1..1;24 distributions consume2 additional draws;1435B90 consumesamplitude draw even0..0/7..7;resourcepreparation retainsactualsharedRNG',
    motion='1435B90 quaternionXaxis * sortedsourceB4/B8;1116060 E0 selector0 allzerovector rotated;optionalCD28B0(8621,8646) writes20/12/30',
    create='641D60 actual preparedcontext;failure still1115D30 weak-1;successDAB(new,source100=811,parent2C,original27D5134)',
    publish='query8AE5->93F620/2338A0(true);nontrivialmotion and278370 missing/+254=-1 ->9449(linear,angular,literal100,-1,false);optionalground->9447;1115D30 D69A80 copiesowner340/341 thenweak20',
    relation='kind0 context20=selectedactor,90empty;636F30 parentactive/79BD20/54 andflags4bit2 gates;DA640/642260 count<96;D92C0 ->childentry18,D9EE0,1456EA0;parentflags4&3zero activates;def94bits12/13 ->runtimebits3/4;conditionalDBB40/6D18C0 and1454DB0parentpublication;weak18onlyonactualsuccess',
    end_tick='Allsource duration0 flags18clear prove runtime64false/end1115DD0return;source80null proves142FF00skipupdate.'),
   Java=[pin(JAVA/x)for x in ['NativeSolarWork16.java','NativeSolarWork16Sources.java','NativeSolarSpawnTransform.java','NativeSolarSpawnDistribution.java']],
   remaining_original_logic=['Original27D5134 initialization not recovered; preserve actual namespace input and mapped observation separately.'],
   required_scene_bridge=['Actualselected/owner/ownershipactor identities,source weak references,preparationadmission and preparedcontext components',
     'Original459780/E272E0 attachment frames and actualframecapacity per selector',
     'Actualscene7FE2D0 groundquery in original coordinate convention',
     '641D60/D92C0 actualchildentity creation and95B99 input application',
     'DAB actualgraph namespace connections,8AE5 enable and9449/9447 recipients,relatedentity component/publication/activation',
     'SharedcastRNG seed and NativeSolarFloatMath provider alreadyconvertedbutnotcompiled'],
   expressions_evaluated=False,compiled=False,native_executed=False,VM_GL_MC_run=False,registered=False,
   whole_skill_complete=False,whole_skill_test_allowed=False)
 q=a.out/'report.json';q.write_text(json.dumps(result,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(q)))

if __name__=='__main__':main()
