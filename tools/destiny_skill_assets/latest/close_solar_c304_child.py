"""Retain C304C9's actual target/steering source and its recursive fallback edges.

Only static typed resource decoding, AST construction and disassembly. No native
instructions, original expression programs, shaders or source ports are run.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,sqlite3,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from trace_player import resource,array
from source_barrel_recoil import owned_pair
from hud_transition import decode_scalar_curve
from audit_solar_collision_sources import typed_array
import prepare_solar_grenade_field_owner as base
EV=base.EV
SOURCE=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run1'))
OWNED=_project_path(Path('E:/A2/solar_grenade_recursive_owned_20261013_run1'))
NEW_SOURCE=_project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run3'))

def pin(p):
    p=_project_path(Path(p)).resolve();b=p.read_bytes()
    return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def expression(blob,offset):
    return decode_scalar_curve(blob,offset,'latest',input_names=[f'original_caller_slot{i}'for i in range(16)])

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh source receipt required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
    db=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    target_path=SOURCE/'raw/80C304C0.bin';steering_path=SOURCE/'raw/80C304C1.bin';wrapper_path=OWNED/'raw/80C304C9.bin'
    b=target_path.read_bytes();motion=steering_path.read_bytes();wrapper=wrapper_path.read_bytes()
    assert resource(b,24)==(0x80802AA1,3760) and resource(b,16)==(0x80802DCC,368)
    assert resource(motion,24)==(0x80802960,776) and resource(motion,16)==(0x80802D47,288)
    components=[f'{struct.unpack_from("<I",wrapper,at)[0]:08X}'for at in array(wrapper,8,12)]
    assert '80C304C0'in components and '80C304C1'in components
    body=3760;fallbacks=[]
    for off in [0x1D0,0x240]:
        direct,flags,h64=struct.unpack_from('<IIQ',b,body+off)
        rows=[]if flags&1 else db.execute('select hash32,class from hash64 where hash64=?',(f'{h64:016X}',)).fetchall()
        if not flags&1:assert len(set(rows))==1
        tag=direct if flags&1 else rows[0][0]
        fallbacks.append(dict(field_offset=off,file_offset=body+off,raw16=b[body+off:body+off+16].hex(),
            target=f'{tag:08X}',target_schema=None if flags&1 else f'{rows[0][1]:08X}',
            consumer='BD3950 terminal9 payload8 unresolved ->definition1D0' if off==0x1D0 else 'BE76B0 targetF0 fallback definition240 ->BE4500'))
    assert [x['target']for x in fallbacks]==['80C304BF','80C3293C']
    groups=[];curves=[];terminal_totals={}
    for g in typed_array(b,body+0x300,s)['rows']:
        at=g['offset'];selectors=typed_array(b,at+0x18,s);actions=[]
        for action in typed_array(b,at+0x50,s)['rows']:
            ap=action['offset'];terms=[]
            for label,atcurve in [('probability',ap+0x160),('selected_scalar',ap+0x1A0)]:
                curves.append(dict(role=f'action{ap}:{label}',program=expression(b,atcurve)))
            for terminal in typed_array(b,ap+0x218,s)['rows']:
                tp=terminal['offset'];kind=b[tp+8];schema,offset=resource(b,tp);size=s.schema(schema)['declared_value_size']
                payload=b[offset:offset+size];term=dict(terminal_offset=tp,kind=kind,payload_offset=offset,
                    payload_schema=f'{schema:08X}',payload_raw=payload.hex(),source_native_branch=f'{struct.unpack_from("<I",n.image,0xBDECD8+kind*4)[0]:08X}')
                if kind==9:
                    assert struct.unpack_from('<IIQ',b,offset+8)==(0xffffffff,1,0)
                    term['actual_fallback']='80C304BF'
                elif kind==0:
                    term['byte0_request_BDE040']=b[offset];term['byte1_optional_interface']=b[offset+1]
                    term['expression28_index']=struct.unpack_from('<i',b,offset+0x28)[0]
                    term['expression38_index']=struct.unpack_from('<i',b,offset+0x38)[0]
                    term['resource10_reference']=b[offset+0x10:offset+0x20].hex()
                elif kind==2:
                    assert struct.unpack_from('<fff',b,offset+8)==(0,0,0)
                    assert b[offset+0x50:offset+0x60]==bytes(16)
                    for label,relative in [('main_curve',0x20),('nested_curve0',0x68),('nested_curve1',0xA0)]:
                        curves.append(dict(role=f'terminal{tp}:{label}',program=expression(b,offset+relative)))
                    term['count_increment']=struct.unpack_from('<i',b,offset)[0]
                    term['scalar4']=struct.unpack_from('<f',b,offset+4)[0]
                    term['actual_curve_input']='BE5252 contactinfo+20 * float bits42652EE1 for curves68/A0; curve20 is authored saturate so original contactnormal is retained'
                    term['absent_source_branches']=['+8 speedrandomization=0','+C targetA4 loss=0','+10 alternatecontactnormal=0','+50/+58 override pointers=0']
                terms.append(term);terminal_totals[kind]=terminal_totals.get(kind,0)+1
            actions.append(dict(offset=ap,word28=struct.unpack_from('<H',b,ap+0x28)[0],raw=b[ap:ap+552].hex(),
                reciprocal=owned_pair(b,ap,'80C304C0',0x808029CE,0x808029CF),terminals_in_source_order=terms,
                native_terminal_order=[t['kind']for t in reversed(terms)]))
        groups.append(dict(offset=at,raw=g['raw_hex'],selectors=selectors,
            selector_source_tags=[f'{struct.unpack_from("<I",b,x["offset"]+8)[0]:08X}'for x in selectors['rows']],
            actions_in_source_order=actions,native_action_order=[x['offset']for x in reversed(actions)]))
    expression_array=typed_array(b,body+0x320,s)
    assert expression_array['element_schema']=='80808632'
    for row in expression_array['rows']:
        curves.append(dict(role='target_expression_table',offset=row['offset'],
            program=expression(b,row['offset']+16)))
    curves.append(dict(role='target_definition88',program=expression(b,body+0x98)))
    motion_expressions=[]
    for off in [0x58,0xB0,0x108,0x170]:
        at=776+off;instance=struct.unpack_from('<Q',motion,at+8)[0]
        motion_expressions.append(dict(offset=at,instance_offset=instance,relative_definition_offset=off,
            raw=motion[at:at+80].hex(),program=expression(motion,at+16)))
    ids={x['descriptor']for x in s.schema('80802D47')['native_identities']}
    methods=next(x for x in registrations(n,0xFA4421,0xFA6168)if x['descriptor']in ids)
    native=[]
    for rva in [0xBD6290,0xBDF300,0xBD8690,0xBDE460,0xBD3950,0xBE4FA0,0xBE5960,0xBD6D80,0xBE4440,
                0xBDFF90,0xBE0F80,0xBDA9A0,0xBDE040,0xBE76B0,0xB9930,0xB8590,0xB8930,0xB8A80,
                0xB7CA0,0xBA7B0,0xB9310,0xB9F20,0xB98D0,0xB8CE0,0xB84A0,0xB9E10,0xB9A20,0xB92B0,
                0xC52590,0xC52810,0xA3B540,0x13EC830,0x10D2540,0x10D3B30,0x398C0,0x397E0,0x39670,
                0x39680,0xB9B40,0x1041FB0,0x1042620,0x22CA90,0x22BBA0,0xB7BC0,0xB8BA0,0xB8D00,0xB9AA0,
                0x13EB0B0,0x446FE0,0x3DB40,0x10D2220,0x10D22E0,0x56DDA0]:
        dest=a.out/'native'/f'{rva:08X}.asm'
        leaves={0xBE4440:0xBE449D,0xBDA9A0:0xBDAA12,0xB8CE0:0xB8CF2,
                0x10D2540:0x10D2552,0x10D3B30:0x10D3B41,0x398C0:0x398CF,0x397E0:0x397EF,0x39670:0x3967F,
                0x39680:0x3968F,0x3DB40:0x3DB54,0x10D2220:0x10D2257,0x10D22E0:0x10D2323,0x56DDA0:0x56DDDC}
        if rva in leaves:
            ins=list(n.md.disasm(n.image[rva:leaves[rva]],BASE+rva))
            assert ins[-1].mnemonic==('jmp'if rva in [0x3DB40,0x56DDA0]else'ret')and ins[-1].address+ins[-1].size==BASE+leaves[rva]
            dest.parent.mkdir(parents=True,exist_ok=True)
            dest.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n',encoding='utf8')
        else:n.dump(rva,dest)
        native.append(pin(dest))
    constants=[]
    for storage,literal,init,entry,value in [(0x302F980,0x21DE1D0,0x397E0,0x2161E98,-1.0),
            (0x302F920,0x21A0550,0x39670,0x2161E68,struct.unpack('<f',bytes.fromhex('17b7d138'))[0]),
            (0x302F9D0,0x21D55B0,0x398C0,0x2161EC0,2.0),
            (0x302F930,0x21DE320,0x39680,0x2161E70,struct.unpack('<f',bytes.fromhex('76cc2b32'))[0])]:
        assert struct.unpack_from('<Q',n.image,entry)[0]==BASE+init
        assert struct.unpack_from('<4f',n.image,literal)==(value,)*4
        ins=list(n.md.disasm(n.image[init:init+15],BASE+init))
        assert len(ins)==3 and ins[-1].mnemonic=='ret'
        assert ins[0].address+ins[0].size+ins[0].operands[1].mem.disp==BASE+literal
        assert ins[1].address+ins[1].size+ins[1].operands[0].mem.disp==BASE+storage
        constants.append(dict(storage_rva=f'{storage:08X}',literal_rva=f'{literal:08X}',
            initializer_rva=f'{init:08X}',initializer_table_entry_rva=f'{entry:08X}',
            raw=n.image[literal:literal+16].hex(),value=value,evidence='Original immutable CRT initializer pointer plus bounded store leaf; not snapshot BSS default'))
    table=n.image[0x22B1FF0:0x22B1FF0+1026*12]
    table_path=a.out/'original_22B1FF0_direction_table.bin';table_path.write_bytes(table)
    contact_motion=dict(java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarChildContactMotion.java')),
        immutable_direction_table=dict(**pin(table_path),source_rva='022B1FF0',count=1026,stride=12),
        constants=constants,shared_rng=dict(multiplier=1664525,increment=1013904223,steps=2,
            first_high16='(high16 * 1026) unsignedshift16 table index',second_high16_scale_bits='37800080',
            upper_angle_bits='3D4CCCCD',state_is_original_shared_provider=True),
        actual_arithmetic='BE4FA0 keeps source normal; applies authored tangent/normal loss curves to target1F0, reflects negative finaldot, accumulates new-old into target200, then rotates only target200 using C52590/C52810',
        original_float_math_bridge=['A3B540 sqrtss / negative CRT sqrt', '1AAFF9A cosine', '1AAFFAC sine'],
        original_scene_bridge=['actual collision point/normal/contact20/contact28 and actor authority',
            'BE4FA0 original counters, event channels470/510/538/498 and optional BDA4A0 contact continuation',
            'original shared RNG state and 643220 interface publication'])
    assert motion[776+0x48:776+0x4d]==bytes([0,1,1,0,0])
    assert motion[776+0x158:776+0x168]==bytes(16)
    assert struct.unpack_from('<4f',motion,776+0x1d0)==(0,0,-1,-1)
    assert struct.unpack_from('<Q',n.image,0x2162CF0)[0]==BASE+0x3DB40
    assert struct.unpack_from('<f',n.image,0x2206158)[0]==28800
    assert struct.unpack_from('<f',n.image,0x21DDF04)[0]==673200
    steering_port=dict(java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarChildSteering.java')),
        actual_absent_source_branches=['def48=0: no plane projection, no ballisticquery, no quaternion rewrite',
            'def158/160=NULL: no accelerationprogram or angularoverride', 'def1D0=0: no lead; def1D4=0: no near target selfdestruction'],
        actual_source_flags49_4A=[1,1],
        clock=dict(consumer='B7CA0@B7F9E andBA7B0@BAC3A ->446FE0 ->141B2A0 unsignedticks remainder ->10D2220',
            periodic_storage_rva='032AF458',initializer='0003DB40',CRT_pointer='02162CF0',literal_seconds_rva='02206158',
            seconds=28800,ticks_per_second=673200,period_ticks=19388160000,
            strength='three const1 curves multiply saturate(446FE0 original8hourperiodicseconds); not delta or targetage'),
        turn='B9F20 requires positive normalizeddot (def48bit1=0), originalaxisconstruction, squaredaxis>.01, nonzero motion/direction, min(sourceacos,40degree*creation158*strength168*delta), originalRodrigues1042620; owner recentcontact<.1001 reflection preserved',
        state='B9930 creation context; B9E10target selectionmode5; B9A20release4/5to3; B92B0clear0; BA7B0rememberedtarget1 andage/accumulator differ fromB7CA0 external step',
        bridge_inputs=['original141B2A0 absoluteclockticks', 'actualowner/targetauthority, B7BC0 validity and1743860/BDB2F0/BE3ED0 actorqueries',
            'actualtransform X-axis/position/velocity andtargetpoint', 'originalrecentcontact timestamp+normal forowner update',
            'targetidentity selection/clear/dirty publication andsourcefloatRSQRT/CRTmath'])
    assert struct.unpack_from('<I',n.image,0x218E8F0)[0]==0x3E99999A
    assert struct.unpack_from('<I',n.image,0x2192028)[0]==0x3F400000
    for at,target in [(0xBE5152,0x218E8F0),(0xBE576B,0x2192028),(0xBD756F,0x2192028)]:
        i=next(n.md.disasm(n.image[at:at+15],BASE+at))
        assert i.mnemonic=='comiss'and i.address+i.size+i.operands[1].mem.disp==BASE+target
    terminal10_port=dict(java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarChildTerminal10.java')),
        source_counts=[0,1,1],absent_random_fields4_8=True,source_cap_incrementC=0,
        nudge='def88 programconst.1 mappedinstance+50; max(.1,epsilon)*.25+.01',
        selected_collision_types=[0,1,8,10],count_limit='signedmin(31,count+sourceincrement); fail whenowner1B8 nonzero andcount>cap',
        scratch_only='13EB0B0 projects original1F0 into scratchoutputs, butnext10D3B30 copiesunchangedinput; no reflected1F0 write',
        actual_writes=['target210+=source nudge*normalized200 ororiginalforward whenlength<=epsilon',
            'target140-=nudge/(length200*target13C) only nonzero length',
            'target200=renormalizedoriginal200 (sourcefloatorder retained)',
            'contact28>immutable2192028(.75) ->BDA4A0 mode2 withpayload18FFFFFFFF',
            'onfailureBC000(2), terminalC0=1/2 C1=3 C2=0 D0/E0clear ifbelowrequestedstate'])
    scalar_fields=[]
    for off,fmt in [(0x48,'I'),(0x4C,'f'),(0x64,'f'),(0x68,'f'),(0x6C,'f'),(0x70,'f'),(0x74,'i'),(0x78,'b'),(0x80,'b'),(0x81,'b'),(0x21C,'f')]:
        scalar_fields.append(dict(offset=off,format=fmt,value=struct.unpack_from('<'+fmt,b,body+off)[0],raw=b[body+off:body+off+struct.calcsize(fmt)].hex()))
    report=dict(schema=1,item=2216698406,tool=pin(__file__),native_image=pin(n.path),
        source_freezes=[pin(SOURCE/'source_freeze_tags.json'),pin(OWNED/'source_freeze_tags.json'),pin(NEW_SOURCE/'source_freeze_tags.json')],
        wrapper=pin(wrapper_path),components=components,target_source=pin(target_path),steering_source=pin(steering_path),
        owned_pairs=dict(target=owned_pair(b,body,'80C304C0',0x80802DCC,0x80802AA1),
            steering=owned_pair(motion,776,'80C304C1',0x80802D47,0x80802960)),
        actual_fallback_edges=fallbacks,target_scalars=scalar_fields,contact_groups=groups,
        native_group_order=[g['offset']for g in reversed(groups)],terminal_kind_counts=terminal_totals,
        scalar_programs=curves,steering_expressions=motion_expressions,
        steering_source_runtime_state=dict(offset16E=motion[288+0x16e],raw_instance=motion[288:288+480].hex(),
            source_initial_is_not_every_future_state=True),
        steering_fields=declared_fields(s,s.schema('80802960')),steering_current_methods=methods,
        steering_port=steering_port,terminal10_port=terminal10_port,
        kind2_motion=contact_motion,contact_controller=dict(
            java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarChildController.java')),
            source_order='reversegroups/actions then terminal9 before2/10/0; kind2 exactcount/timestamp/publication beforemotion; kind0 writesall108 thenBDE040',
            literal_gates=dict(underlying_contact18=dict(rva='0218E8F0',bits='3E99999A',value=.3),
                contact28=dict(rva='02192028',bits='3F400000',value=.75)),
            correction='run6 contact28>0 was incomplete; BD756F andBE576B actuallyreadimmutable .75. kind2 secondcounter requirescontact18>.3. This freshreceipt supersedes those statements.'),
        new_fallback_sources=[pin(NEW_SOURCE/'raw'/f'{tag}.bin')for tag in ['80C304BF','80C3293C','80C335F9','80C36519']],
        original_native_functions=native,source_java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarChildTargetSource.java')),
        contacts=dict(type_order='Source names/loaded parent relation throughBCA7F0, no invented MC category mapping',
            terminal2='BDE660 flags bit2 must be0 andcontact14 nonzero ->BE4FA0; increments sourcecount and evaluates original three curves',
            terminal0='BE5960 optional expression28 indexes -1/0/1; expression38 andresource10 absent; byte0=1 requestsBDE040',
            terminal9='BD3950 payload reference absent in all9 instances ->actual C304BF',
            terminal10='BD6D80 source payload bytes differ per group, preserve original contact/authority gates'),
        remaining=['C304BF/A782 3F70 actionresource/31DEfeedback expansion is tracked separately by childfeedback closure; C3293C wrapper recursion belongs to shared effects resource closure',
            'Source controllers must be scheduled in the shared ownedentity lifecycle with actualengine state before integration',
            'Original collision/authority/RNG/interface publication need explicit engine bridges; do not invent providers or default scene results'],
        source_only=True,expression_programs_executed=False,native_VM_run=False,GL_MC_run=False,compiled=False,
        registered=False,individual_effect_test_run=False,whole_skill_test_allowed=False)
    (a.out/'report.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(a.out/'report.json'),groups=len(groups),terminals=terminal_totals,curves=len(curves))))

if __name__=='__main__':main()
