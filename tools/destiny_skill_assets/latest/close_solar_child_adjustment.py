"""Static C3BA84 32E5/32E4 adjustment source, lifecycle and predicates.
No source program, VM, native code, Java, shader or game is executed.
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
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from audit_solar_collision_sources import typed_array
from source_barrel_recoil import owned_pair
from trace_player import resource
from hud_transition import decode_scalar_curve

def pin(p):
 p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
 if a.out.exists():raise FileExistsError('Fresh static evidence required')
 a.out.mkdir(parents=True);n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
 p=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run15/raw/80C3BA84.bin'));b=p.read_bytes()
 assert pin(p)['sha256']=='00b71ca27220b7633bffc449ef936cf3857b3b5e822268863b24c1cdc37f14e1'
 assert resource(b,16)==(0x808032E4,192) and resource(b,24)==(0x808032E5,552)
 arrays={hex(off):typed_array(b,552+off,s)for off in [0x68,0x78]}
 assert arrays['0x68']['count']==0 and arrays['0x78']['element_schema']=='808032E9'
 assert [r['offset']for r in arrays['0x78']['rows']]==[864]
 pair=owned_pair(b,864,'80C3BA84',0x808032E8,0x808032E9)
 curves=[]
 for at,rt,dt in [(688,0x8080862F,0x80808630),(960,0x80808631,0x80808632)]:
  curves.append(dict(pair=owned_pair(b,at,'80C3BA84',rt,dt),curve=decode_scalar_curve(b,at+16,'latest',input_name='original_runtime_scalar')))
 assert curves[0]['curve']['constants']==[[1.0]*4]
 assert curves[1]['curve']['constants']==[[0.4000000059604645,0.0,0.0,1.0]]
 assert all(c['curve']['bytecode']==[0x42,0,0x4C,0]for c in curves)
 predicates=[typed_array(b,864+off+8,s)for off in [0x30,0x48]]
 assert predicates[0]['count']==0 and predicates[1]['element_schema']=='808091B7'
 assert resource(b,1208)==(0x808042CB,1224)
 names=typed_array(b,1224,s);assert names['element_schema']=='80809787' and names['count']==4
 assert all(struct.unpack_from('<I',b,r['offset']+16)[0]==0x80C3A713 for r in names['rows'])
 masks=[]
 for ptr,target in [(896,1052),(1320,1492)]:
  assert ptr+struct.unpack_from('<q',b,ptr)[0]==target
  require=list(struct.unpack_from('<14I',b,target));exclude=list(struct.unpack_from('<14I',b,target+56))
  assert not any(exclude) and b[target+112:target+114]==b'\x00\x01'
  masks.append(dict(pointer=ptr,offset=target,required_words=[f'{x:08X}'for x in require],excluded_words=[f'{x:08X}'for x in exclude],raw=b[target:target+116].hex()))
 assert masks[0]['required_words']==['00000000']*11+['08000000','00000000','00000000']
 assert masks[1]['required_words']==['00000000']*10+['02000000','00000000','34000000','00000000']
 assert b[552+0xE8:552+0xEC]==bytes.fromhex('c59d1c81') and b[552+0xF0:552+0xF5]==bytes(5)
 assert b[864+0x28:864+0x2A]==b'\x01\x01' and b[864+0xB0:864+0xB2]==b'\x01\x00'
 assert struct.unpack_from('<IIIIQ',b,192+0x30)==(0x808032E4,2,0x80C3BA84,0x808032E4,192)
 types={}
 for t in [0x808032E4,0x808032E5,0x808032E6,0x808032E8,0x808032E9,0x80804105,0x808091B3,0x808091B7,0x808042CB,0x8080977D,0x8080977A,0x80803FF7]:
  row=s.schema(t);types[f'{t:08X}']=dict(schema=row,fields=declared_fields(s,row))
 methods=[r for r in registrations(n,0x6D30BC,0x6D82B9)if r['descriptor']in ['0x143ebfe50','0x143ebfe70']]
 assert len(methods)==2 and methods[1]['methods'][2]['callback']=='0x1405072e0'
 assert struct.unpack_from('<Q',n.image,0x223F378)[0]==BASE+0xC50E70
 other_path=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run7/raw/80C3BA5E.bin'));other=other_path.read_bytes()
 assert resource(other,16)==(0x808032E4,192) and resource(other,24)==(0x808032E5,632)
 other_arrays={hex(off):typed_array(other,632+off,s)for off in [0x68,0x78]}
 assert [r['offset']for r in other_arrays['0x78']['rows']]==[944]
 other_curves=[dict(pair=owned_pair(other,at,'80C3BA5E',rt,dt),curve=decode_scalar_curve(other,at+16,'latest',input_names=['original_input0','original_bound_input1']))
  for at,rt,dt in [(768,0x8080862F,0x80808630),(1040,0x80808631,0x80808632)]]
 other_predicates=[typed_array(other,944+off+8,s)for off in [0x30,0x48]]
 assert all(r['count']==0 for r in other_predicates)
 other_inputs=typed_array(other,1040+0x40,s)
 assert other_inputs['element_schema']=='80809591' and [r['offset']for r in other_inputs['rows']]==[1504]
 other_contract=dict(source=pin(other_path),source_freeze=pin(other_path.parent.parent/'source_freeze_tags.json'),definition_offset=632,instance_offset=192,
  arrays=other_arrays,rule_pair=owned_pair(other,944,'80C3BA5E',0x808032E8,0x808032E9),curves=other_curves,predicates=other_predicates,inputs=other_inputs,
  source_input=owned_pair(other,1504,'80C3BA5E',0x80809590,0x80809591),input_namespace_type=f'{struct.unpack_from("<I",other,1528)[0]:08X}',input_name=f'{struct.unpack_from("<I",other,1536)[0]:08X}',
  source_flags=other[632+0xE8:632+0xF8].hex(),rule_flags=other[944+0xB0:944+0xB8].hex(),event_filter_raw=other[960:992].hex(),
  distinction='BA5E sourceF3=1 selectsEDA110 secondarypair;4105requiredkindmask2; both91B3empty. Dynamicinput1 program constants differ fromBA84; neverreplacewith.4',
  resource_frontier_closed=True,java_port_complete=False,
  remaining=['actual9591/95CE input1 provider066031AE and source objectcurve opcode69 evaluation join; noTFX namespace substitution'])
 native=[]
 for r in [0x5071E0,0x5072E0,0x1844710,0xED27C0,0xED7CC0,0xED0660,0x93D20,0x940F0,0x941E0,0xBA3930,0xBA1F90,0x17C87B0,0xEDA110,0xEDA450,0x1A7F9D0,0x84EA40,0x16ECAD0]:
  q=a.out/'native'/f'{r:08X}.asm';n.dump(r,q);native.append(pin(q))
 for start,end in [(0x29BC50,0x29BC53),(0xBA38E0,0xBA392A),(0xC50E70,0xC50E7D)]:
  q=a.out/'native'/f'{start:08X}_leaf.asm';ins=list(n.md.disasm(n.image[start:end],BASE+start))
  assert ins[-1].address+ins[-1].size==BASE+end
  q.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n',encoding='utf8');native.append(pin(q))
 report=dict(schema=1,tool=pin(__file__),image=pin(n.path),source=pin(p),source_freeze=pin(p.parent.parent/'source_freeze_tags.json'),
  source_tag='80C3BA84',definition_schema='808032E5',definition_offset=552,instance_schema='808032E4',instance_offset=192,
  arrays=arrays,rule_pair=pair,curves=curves,predicates=predicates,predicate_42CB_raw=b[1224:1328].hex(),names=names,masks=masks,types=types,methods=methods,native=native,independent_BA5E=other_contract,
  lifecycle=dict(init='5071E0 query643220 original3FF7;valid interface+24 selects host4020.ED27C0 registers runtime32E4+30 (actualsource schema32E4/method2/selfhandle).List538 max16, duplicates reject.294BE0 storesweakhost evenifregistrationrejects',
   cleanup='1844710 resolves294C60 runtimeE0;validhost→ED7CC0 removes samebinding',
   event='EDA110 traverses4020+538/+540 →1A7F9D0→5243A0 source method2→5072E0. Actualcallers84EA40@84ED2D and84F79A apply grouped multiplier/addition.EDA450 processesalternatepassonly;sourceF4=0 omitsBA84',
   filters='SourceE8 sentinel/F0,F1,F2 zero omitname/relationshipfilters.4105bytes18/19=1 omitkindfilters,then093D20 requires eventtagsword11&08000000. First91B3empty;second requiresowneractor2Cvalid thenBA38E0(owneractor,eventactor)',
   predicate='BA38E0 maps actorID toentity+4C andD85E0.91B7noinvert→42CB handler registered17C8932 vtable223F370 slot1C50E70.Onlycompiled42CB+58 maskconsumed;0941E0 queries977A then0940F0 merges three originaltagbuffers.Originalrequiredword10&02000000 orword12&34000000;absentactor/componentfails source nonemptyrequiredmask',
   arithmetic='basisconstant1;admittedonlyrulemodeB0=1 multipliesconstant.4;B1=0 continues(emptyremaining).outputF3/F4false,multiplier1or.4,addition0.EDA110 sendsitprimarychannel;do notname tagbits without originalschemajoin'),
  external_resources=[dict(tag='80C3A713',usage='four9787 source filter rows',already_frozen=True)],
  java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarChildAdjustmentSource.java')),
  scene_inputs=['actual host3FF7/weakidentity forregistration/removal','actual56B eventtagset','actualowneractor2C and original977A three tagbuffers after entity+4C/D85E0 resolution'],
  source_owned_resource_frontier_closed=True,source_default_arithmetic_closed=True,remaining=['MC actor/tag bridge and whole-skill actual invocation; no invented tag defaults','BA1F90 protected registry pointer implementation is not executed; immutable registration and actual source handler join preserved'],
  native_code_executed=False,VM_run=False,compile_run=False,java_run=False,GPU_run=False,MC_run=False,individual_effect_test_run=False)
 q=a.out/'report.json';q.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(q)))
if __name__=='__main__':main()
