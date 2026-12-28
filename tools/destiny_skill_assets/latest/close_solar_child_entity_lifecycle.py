"""Static C31069/C31163 owned data, timer branches and actor removal contract.

No original expressions, native code, VM, Java, shaders or game are executed.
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
from probe_current_native_schemas import declared_fields
from trace_player import resource
from audit_solar_collision_sources import typed_array
from source_barrel_recoil import owned_pair
from hud_transition import decode_scalar_curve
RAW=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run7/raw'))
TAGS={'80C31069':'7759eab2287981cee0e3c95a1bdf3761ec05c43166934bb9830dd211a30d3a0a',
      '80C31163':'cac0d02f3cf778816f1eaaa53badfdd654aa07aaa20d571c907d699db216f274'}

def pin(p):
 p=_project_path(Path(p)).resolve();b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
 if a.out.exists():raise FileExistsError('Fresh static receipt required')
 a.out.mkdir(parents=True);n=CurrentNativeIndex();s=CurrentSchemaIndex(n);types={};sources=[]
 def schema(t):
  key=f'{t:08X}'
  if key not in types:
   row=s.schema(t);types[key]=dict(schema=row,declaration=declared_fields(s,row))
  return s.schema(t)
 def payload(b,p):
  target=resource(b,p)
  if target is None:return None
  tag,at=target;size=schema(tag)['declared_value_size']
  assert 0<=at and at+size<=len(b)
  return dict(pointer_offset=p,schema=f'{tag:08X}',offset=at,size=size,raw=b[at:at+size].hex())
 for tag,digest in TAGS.items():
  path=RAW/(tag+'.bin');b=path.read_bytes();assert pin(path)['sha256']==digest
  assert resource(b,16)==(0x80804020,224) and resource(b,24)==(0x80803FFC,3224)
  body=3224;runtime=224;schema(0x80803FFC);schema(0x80804020)
  parameters=[]
  for i in range(14):
   at=body+0x48+i*32
   assert struct.unpack_from('<q',b,at)[0]==0
   parameters.append(dict(index=i,definition_offset=0x48+i*32,file_offset=at,
    raw=b[at:at+32].hex(),default_bits=f'{struct.unpack_from("<I",b,at+12)[0]:08X}',
    value=struct.unpack_from('<f',b,at+12)[0],consumer='ED8390..ED8436 ->1847BA0 source+C ->2E68D0; optional source pointer absent'))
  arrays={f'{off:X}':typed_array(b,body+off,s)for off in [0x210,0x220,0x230,0x3D0,0x3E0,0x3F0,0x400,0x410,0x420,0x430,0x440,0x450,0x668,0x678]}
  groups=[]
  for row in arrays['210']['rows']:
   ga=row['offset'];assert b[ga-4:ga]==bytes.fromhex('91408080') or arrays['210']['element_schema']=='80804091'
   schema(0x80804091);nested={f'{off:X}':typed_array(b,ga+off,s)for off in [0x68,0x78,0x88,0x98,0xA8,0x110,0x128,0x138]}
   conditions=[]
   for c in nested['68']['rows']:
    ca=c['offset'];schema(0x8080405C)
    cr=typed_array(b,ca+8,s);ar=typed_array(b,ca+24,s)
    for r in cr['rows']:r['payload']=payload(b,r['offset'])
    for r in ar['rows']:r['payload']=payload(b,r['offset'])
    conditions.append(dict(source=c,conditions=cr,actions=ar))
   actions=[]
   for row in nested['78']['rows']:
    p=payload(b,row['offset']);actions.append(p)
    if p['schema']=='80804087':
     at=p['offset'];names=[]
     for off in [16,24]:
      pos=at+off+struct.unpack_from('<q',b,at+off)[0]
      end=b.index(0,pos);names.append(dict(field=off,offset=pos,source_utf8=b[pos:end].decode('utf8')))
     p['original_string_fields']=names
     p['float_words_0_4_8_C']=[f'{x:08X}'for x in struct.unpack_from('<4I',b,at)]
   groups.append(dict(source=dict(offset=ga,raw=b[ga:ga+368].hex()),
    name10=f'{struct.unpack_from("<I",b,ga+16)[0]:08X}',arrays=nested,conditions=conditions,actions=actions))
  interfaces=[]
  for off in [0x260,0x280,0x2A0,0x2C0,0x2E0,0x300,0x320,0x340,0x360,0x380,0x3A8]:
   at=body+off;rel=struct.unpack_from('<q',b,at)[0];interfaces.append(dict(field_offset=off,
    pointer_target=at+rel,accessor=f'{struct.unpack_from("<I",b,at+8)[0]:08X}',raw=b[at:at+32].hex()))
   assert at+rel==body
  rule=b[body+0x688:body+0x6D8]
  assert rule[0x40]==rule[0x42]==0 and struct.unpack_from('<f',rule,0x44)[0]==100
  assert struct.unpack_from('<f',b,body+0x208)[0]==100
  assert b[runtime+0x954:runtime+0x95C]==bytes(8)
  assert arrays['230']['count']==0 and b[runtime+0x8D8:runtime+0x8E0]==bytes(8)
  owned=[];compiled=[]
  for row in arrays['410']['rows']:
   at=row['offset'];owned.append(owned_pair(b,at,tag,0x808040E0,0x808040E1));schema(0x808040E0);schema(0x808040E1)
   windows=[dict(definition_offset=off,bits=[f'{x:08X}'for x in struct.unpack_from('<II',b,at+off)],
    values=list(struct.unpack_from('<ff',b,at+off)))for off in [0x18,0x20,0x28,0x30]]
   expected_hold=2.200000047683716 if tag=='80C31069' else 4.0
   expected_decay=4 if tag=='80C31069' else 10
   assert [w['values']for w in windows]==[[0.03333333507180214,expected_decay],[expected_hold,expected_decay]]*2
   curves=[decode_scalar_curve(b,at+off,'latest',input_name='actual_8556A0_damage_input')for off in [0x58,0x88]]
   assert all(c['bytecode']==[0x42,0,0x4C,0] and c['constants']==[[expected_hold]*4]for c in curves)
   compiled.append(dict(source=row,reciprocal=owned[-1],four_windows=windows,delay_curves=curves,
    default2136_offset=at+0x40,default2136_raw=b[at+0x40:at+0xE8].hex(),
    source_flags8=b[at+0x48],source_recovery_time90=struct.unpack_from('<f',b,at+0xD0)[0]))
  assert all(struct.unpack_from('<i',b,g['source']['offset']+0xF8)[0]==0 for g in groups)
  assert all({p['schema'] for p in g['actions']}=={'80804088','80804087','8080AF16','80804078'}for g in groups)
  for row in arrays['440']['rows']:
   owned.append(owned_pair(b,row['offset'],tag,0x80804003,0x80804004))
  sources.append(dict(tag=tag,source=pin(path),definition_offset=body,runtime_offset=runtime,
   definition_schema='80803FFC',runtime_schema='80804020',parameters=parameters,arrays=arrays,
   groups=groups,inline_interfaces=interfaces,owned_pairs=owned,compiled_40E1=compiled,
   actual_group_F8_indices=[struct.unpack_from('<i',b,g['source']['offset']+0xF8)[0]for g in groups],
   default_rule=dict(schema='80803FFA',file_offset=body+0x688,raw=rule.hex(),byte40=0,byte42=0,value44=100),
   source_runtime_timer_bytes=b[runtime+0x954:runtime+0x95C].hex(),
   scalar208=dict(value=100,consumer='ED8444 copies to runtime470; ECFDF0 uses multiplier, not timer')))
 native=[]
 for r in [0xED81A0,0xED7BF0,0xED5330,0xED2550,0xED4190,0xED7990,0x5EA770,0xECFDF0,0x8486A0,0xEDAB60,0x2E6700,0x2E68D0,0xED46B0,0xED6690,
           0x848F90,0xECFA70,0x852C40,0x853730,0x853320,0x855C30,0x853470,0x8537A0,0x16EF1A0,0x16EF270,0x8556A0,0x855460,0x853180,0x852DD0,0x1722070,
           0x110820,0xECC8B0,0xECDE10,0xECE0B0,0xECE410]:
  p=a.out/'native'/f'{r:08X}.asm';n.dump(r,p);native.append(pin(p))
 for start,end in [(0x1847BA0,0x1847BE1),(0xED10A0,0xED1126),(0x855A10,0x855A91),
                   (0xED7250,0xED727D),(0x16F1BB0,0x16F1C33),(0x853D80,0x853D88)]:
  p=a.out/'native'/f'{start:08X}.asm'
  instructions=list(n.md.disasm(n.image[start:end],BASE+start))
  assert instructions and instructions[-1].address+instructions[-1].size==BASE+end
  p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n',encoding='utf8');native.append(pin(p))
 literals={f'{r:08X}':n.image[r:r+size].hex()for r,size in [(0x219FC04,4),(0x218E914,4),(0x21E3670,16)]}
 assert literals['0219FC04']=='17b7d138' and literals['0218E914']=='0000c842'
 assert literals['021E3670']=='0000c842'*4
 selected_types=[]
 for slot,tag in [(0x2A779C8,0x80804081),(0x2A779D0,0x80804080),(0x2A779E0,0x8080407E),(0x2A779F0,0x8080407C),
                  (0x2A77748,0x808040D4),(0x2A77750,0x808040D3),(0x2A77758,0x808040D2)]:
  row=schema(tag);descriptor=struct.unpack_from('<Q',n.image,slot)[0]
  assert any(int(i['descriptor'],16)==descriptor for i in row['native_identities'])
  selected_types.append(dict(slot_rva=hex(slot),descriptor=hex(descriptor),schema=row))
 stage3path=_project_path(ROOT/'build/current-native-bootstrap-followup-20261011/current-native-stage3-image.bin');stage3=stage3path.read_bytes()
 assert hashlib.sha256(stage3).hexdigest()=='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'
 start,end=0x8213A71,0x8213AB9;ins=list(n.md.disasm(stage3[start:end],BASE+start))
 assert ins[-1].mnemonic=='jmp' and ins[-1].op_str=='0x140852e13' and ins[-1].address+ins[-1].size==BASE+end
 assert any(i.address==BASE+0x8213AA8 and i.mnemonic=='movaps' and i.op_str=='xmm6, xmm3'for i in ins)
 prologue=a.out/'native'/'08213A71_stage3_original_prologue.asm'
 prologue.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n',encoding='utf8')
 protected_prologue=dict(stage3=pin(stage3path),stage2_same_bytes=n.image[start:end]==stage3[start:end],source=pin(prologue),
  provenance=[pin(_project_path(ROOT/p))for p in ['build/divinity-world-cage-20261008/current-native-review/current-native-recovery-receipt.json','build/current-native-bootstrap-followup-20261011/bootstrap_followup_receipt.json']],
  business_inputs='original prologue08213A71..08213AB9 copiesXMM3 deltaSeconds toXMM6,EDX group toEBP,R8 changebits toRSI,RCX context toR14 then jmp852E13; caller85366C prepares these inputs',
  scope='Read existing same-executable stage3 only. Protected852DD0 entry-to-prologue reachability remains unresolved; no new snapshot/native/VM execution')
 report=dict(schema=1,tool=pin(__file__),image=pin(n.path),sources=sources,types=types,native=native,literals=literals,
  lifecycle=dict(initializer='ED81A0 explicitly sets 958=0,928=-1,950=0 and source208->470; source instance954 and958 are zero bytes, never snapshot BSS defaults',
   default_rule='ED10A0 selected928=-1 =>definition688; both source rule40/42 zero,rule44=100',
   arm954='ED4190: rule42 && rule44>=100 && rule40 selects 5EA770+4, otherwise+0; writes954 then definition300 publication',
   arm958='ED7990 writes 5EA770+8 to958 then same definition300 publication',
   near_event='ED2550 authoritybit && !(flags494&9) && !rule40 && ((dy*dy+dx*dx)+dz*dz)<100; copy16EAAF0 68B to364;mode4A6=2;dirty ifactor2Cvalid;arm958',
   source_frame_bypass='ED6690@ED6A27 ->1722070(source definition,global2A77BC0 descriptor143EA74A0);1722070 scans onlydefinition230. Both source arrays empty, so optional motion path exits. Source runtime8D8 is null;ED5330@ED5393 skips toED6337 regardlessflags494bit4. No entire generic transform solver required for these frozen source definitions',
   expiry='ED6337..ED642C threshold.0001; subtract actual context+8 delta andMAXSS zero;954 expiry calls14110C0(actualdef2E0,true);958 expiry authority andflags494&9==0 calls1721460->ECFDF0, replica calls7A0970/637680/79BE50 then clears958',
   cleanup='ED7BF0 checks0D6990; true andlinked950=>ED2220(parent8E0,actor24),ED1A00;false=>clear32E4F40 generation bit;flag494&20=>7D5180'),
  compiled_state_dispatch=dict(actual_group_index='848F90@8493AD EDA860 ->4091+F8=0 ->ED9F10 bound ->855A10 definition410[0]40E1/runtime4B8[0]40E0',
   initializer='ED6690 loops source410 ->852C40 ->853730 ->855C30.110820 queries407C; source4091+78 omits it, so original2136+4=1 remains.853320 storescurrent +ED7250 state98 ->853D80 publication',
   original_hit='849605/849618 write current andstate98.849727..84976C uses16EF1A0 for40E0+20/+38 with actual selected value decrease, +50/+68 with actual caller2F8/855EC0',
   tick='ED46B0->ECFA70 loops source210/F8 ->852C40. flags494bit1 clear:853470; set:8537A0. Both call16EF270 for all4windows with actual context qword delta',
   window_update='16EF1A0 accumulated = min_upper_1(seconds(remaining_decay)*(inverse*oldAccumulated)+incoming); source pair converts max(hold,0)/max(decay,0) to ticks and inverse=max(decay,0)>=.0001 ?1/decay:1',
   window_tick='16EF270 consumes unsigned min(delta,hold) ifhold neither0 nor-1 and returns; only otherwise consumes decay. Surplus delta never spills between clocks',
   delay='8556A0 selects2136+18/+48 curve unless actual live override>=0; both source curves constant2.2 forC31069,4 forC31163; optional actor modifier5 explicit. Actual groupkind4 skips mode0/1 external settings; source2136flags8=1 skips parameter fallback',
   distinction='Serialized4091+78 4087 fields are4/2.2 versus10/1; actual compiled40E1 second hold is2.2 versus4. Never substitute the former into actual40E1 consumers'),
  recovery=dict(duration='855460 original2128override0>=0 otherwise2136+90=4/10; actor modifier6 only when live actor920!=-1. Source actor920=-1',
   scheduling='853470 remaining(deadline-now)>0 changeswaiting420, clearsrecovering424 andpublishes40D2 whenremaining<=delta; neverrecoverssameframe. Withremaining0, source2136flags8bit1 permits852DD0,subjecttoflags94 latch.8537A0 skipsrecoverybutticksall4windows',
   arithmetic='852DD0 original business prologue preservesXMM3 delta; ifceiling90>current andduration>.0001, next=current+delta/duration, capceiling; EDA0E0 chooses84FCE0/853320 actualcurrentpublication orED4190. ED7250 writes98;completionclearsrecoveringbit,otherwiseactivebit',
   source_optional_actions='110820 scans4091+78. Sourceonly4088/4087/AF16/4078. ECDE10 query4080 absent (noeffect); ECE0B0 queries4081/407E absent; original2136+98 absent(noextraactor)',
   typed_messages='ECC8B0 began40D4;ECE0B0 completed40D3;853470 cooldown40D2. Each3BA780/144D550/144D900 publishes8B payload(byte0=groupkind4,dword4=name066031AE). Began/completed sender144D710(actor24);cooldown144D800;recipientactor2C'),
  selected_type_identities=selected_types,protected_original_prologue=protected_prologue,
  java=[pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability'/f))for f in ['NativeSolarChildEntityLifecycle.java','NativeSolarChildDamageWindows.java','NativeSolarChildRecovery.java']],
  scene_inputs=['actual5EA770 configuration decoded source+1BF8 values0/4/8','actual actor authority/identity, removal and dirty publication','actual selectedrule928 and eventcontext16EAAF0','actual frame delta and frame-prefix changed state'],
  original_logic_open=['4091 source78 actions4088/4087/AF16/4078 remaining consumers; 405C conditions3F43/actions3F37 actual event selection','protected ECFDF0 and8466C0 prefix business inputs;852DD0 protectedentry reachability to preservedoriginalprologue','MC actor damage admission and typedgroupmessage recipients requireexplicitbridge; cannotinventDestinyworldstate'],
  full_component_restored=False,native_code_executed=False,VM_run=False,java_run=False,compile_run=False,GPU_run=False,MC_run=False,individual_effect_test_run=False)
 p=a.out/'report.json';p.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
