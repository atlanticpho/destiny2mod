"""Stage only the three remaining selected Solar Hunter knife chains.

Original cast gates, true LOD0/model material selection and empty contact
declarations are preserved. No MC gameplay, runtime admission or acceptance.
"""
from __future__ import annotations
import argparse,copy,hashlib,json,re,sqlite3,struct
from pathlib import Path
import prepare_proximity_knife_source as p
from prepare_thermite_continuation import timeline,emitters
from prepare_throwing_hammer_source import save,taglist,parameters
from hud_transition import decode_scalar_curve
from close_solar_work2 import decode as decode_work2

ROOT=p.base.ROOT;S=p.SOURCE;O=S/'remaining_stage1';J=S/'remaining_stagedJava'
PAIRS=[(4016776974,'LIGHTWEIGHT','80C34628','80C33F49','80C33F25','80C377F4','80C3781F'),
       (4016776975,'WEIGHTED','80C34618','80C3DCE4','80C33F25','80C345F4','80C3781F'),
       (4016776972,'TRICK','80C34E2C','80C3DCFD','80C3DCEE','80C34E15','80C34E29')]
FOLDERS=['remaining_wrappers/raw','remaining_components/raw','remaining_extra/raw','remaining_contact_components/raw','remaining_inputs/raw','remaining_auxiliary/raw','remaining_auxiliary_inputs/raw','remaining_parameters/raw','remaining_accessors/raw']
KNOWN=['Solar','Thermite','Fusion','Incendiary','Firebolt','Healing','Tripmine','Swarm','ThrowingHammer','HammerStrike','Barricade','SolarWarlockMelee','ProximityKnife']
def raw(tag):
    for folder in FOLDERS:
        q=S/folder/(tag+'.bin')
        if q.exists():return q
    return p.raw(tag)
def enc(value):return json.dumps(value,ensure_ascii=False,indent=2,allow_nan=False)+'\n'
def read(path):return json.loads(Path(path).read_text('utf8'))
def pose(data,offset):return 'pose('+','.join('0x%08X'%v for v in struct.unpack_from('<8I',data,offset))+')'
def catalogs():
    result=[]
    for family in KNOWN:
        pin=ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/Native{family}SourceAssetPins.java';text=pin.read_text('utf8')
        loc=re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"',text).group(1);sha=re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',text).group(1)
        path=ROOT/'src/main/resources/assets/destiny2mod'/loc;assert hashlib.sha256(path.read_bytes()).hexdigest()==sha
        result.append((pin.stem,sha,read(path)))
    return result
def needs():
    known=[r[2]for r in catalogs()];direct=read(O/'direct_particle_inputs.json')
    cpus=set(direct['programs'])-{tag for c in known for tag in c['CPU']}
    existing={r['material']for c in known for r in c['stages']};materials=set((O/'material_tags.txt').read_text('ascii').splitlines())-existing
    taglist(O/'new_input_tags.txt',cpus|materials);taglist(O/'new_material_tags.txt',materials)
    save(O/'source_dependencies.json',dict(known=[dict(name=n,sha256=s)for n,s,_ in catalogs()],new_CPU=sorted(cpus),new_materials=sorted(materials)))
    print(dict(new_CPU=sorted(cpus),new_materials=sorted(materials)))

def plan():
    O.mkdir(parents=True,exist_ok=True);phases=[];particles=set();aux=[];overrides=[];items=[]
    modifier=p.raw('80C31034').read_bytes()
    from trace_action_graph import typed
    modifiers=typed(modifier,p.base.resource(modifier,24)[1]+0xA8,56,0x8080386B)
    with sqlite3.connect((p.base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        for item,name,wrapper,sequence,model,direct,socket in PAIRS:
            selected=[]
            for ordinal,at in enumerate(modifiers):
                typ,value=p.base.resource(modifier,at+48)
                if typ!=0x80803685:continue
                h64=struct.unpack_from('<Q',modifier,value+0x28)[0]
                targets=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h64:016X}',))))
                if targets==[(int(wrapper,16),0x80809AD8)]:selected.append(dict(ordinal=ordinal,offset=at,local=f'{p.base.u32(modifier,at+16):08X}',key=f'{p.base.u32(modifier,at+20):08X}',value_offset=value,raw56=modifier[at:at+56].hex()))
            matching=selected;actual_local={4016776974:'6CF3A366',4016776975:'0C697E26',4016776972:'9E20CC5F'}[item]
            selected=[r for r in matching if r['local']==actual_local]
            assert len(selected)==(3 if item==4016776972 else 1),(item,selected)
            components=[f'{p.base.u32(raw(wrapper).read_bytes(),a):08X}'for a in p.base.array(raw(wrapper).read_bytes(),8,12)]
            controller=next(t for t in components if p.base.resource(raw(t).read_bytes(),24)[0]==0x80802AA1)
            cb=raw(controller).read_bytes();definition=p.base.resource(cb,24)[1]
            direct_tag,flags,h64=struct.unpack_from('<IIQ',cb,definition+0x240)
            assert direct_tag==0xffffffff and flags==0
            assert sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h64:016X}',))))==[(0x80C37B88,0x80809AD8)]
            assert sequence in components
            items.append(dict(item=item,name=name,selected_modifiers=selected,unselected_same_wrapper_modifiers=[r for r in matching if r not in selected],wrapper=wrapper,sequence=sequence,model=model,direct_component=direct,controller=controller,contact_wrapper='80C37B88',socket_component=socket,source=p.base.ref(raw(wrapper)),source_controller=p.base.ref(raw(controller)),contact_reference_offset=definition+0x240))
    for phase,wrapper,sequence in [('CAST','80C31036','80C33BCE'),*[(name,w,seq)for _,name,w,seq,_,_,_ in PAIRS],('CONTACT','80C37B88','80C33F50')]:
        path=raw(sequence);data=path.read_bytes();nodes=p.base.sequence_nodes(data);runtime=p.base.resource(data,16)[1];states=p.base.array(data,runtime+0xD0,48)
        assert sequence in{f'{p.base.u32(raw(wrapper).read_bytes(),a):08X}'for a in p.base.array(raw(wrapper).read_bytes(),8,12)}
        for node in nodes:
            if node['group']!='work':continue
            at=node['offset'];kind=data[at+28];node.update(kind=kind,flags=f'{p.base.u32(data,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',data,at+12)),configured_duration_range=list(struct.unpack_from('<2f',data,at+20)))
            particles.update(node.get('particles',[]))
            if kind in(23,33,39):
                pointer=states[node['index']]+32;ri=pointer+struct.unpack_from('<q',data,pointer)[0]
                aux.append(dict(sequence=sequence,work=node['index'],kind=kind,offset=at,tag=f'{p.base.u32(data,at+(0x28 if kind==23 else 0x24)):08X}',source=p.base.ref(path),runtime_offset=ri,
                    selection='C33BCE actual item-local predicate; keep conditional'if phase=='CAST'else'current_selected_main'))
            if kind==5:
                target=f'{p.base.u32(data,at+0x24):08X}';assert target=='80C3781D'
                strength=decode_scalar_curve(data,at+0x50,'latest',input_names=['age','bound']);assert strength['expression']==dict(op='constant',value=[1.,1.,1.,1.])
                assert not p.base.array(data,at+0x90,16)and not p.base.array(data,at+0xd8,16)
                ov=raw(target).read_bytes();additional=struct.unpack_from('<24h',ov,0x10);replacement=struct.unpack_from('<24h',ov,0x40);materials=[p.base.u32(ov,a)for a in p.base.array(ov,0x70,4)]
                assert p.base.u32(ov,8)&0x80 and not p.base.u32(ov,12)&0x80 and additional[7]==0 and materials[0]==0x80C37818
                overrides.append(dict(sequence=sequence,work=node['index'],offset=at,override=target,selected_stage=7,selected_material='80C37818',original_work=data[at:at+528].hex(),original_override=ov.hex(),strength=strength,source=p.base.ref(path),source_override=p.base.ref(raw(target))))
        phases.append(dict(mc_phase=phase,wrapper=wrapper,source=p.base.ref(raw(wrapper)),sequences=[dict(sequence=sequence,source=p.base.ref(path),nodes=nodes)]))
    contact=phases[-1]['sequences'][0]['nodes'];assert len([n for n in contact if n['group']=='work'])==1 and not any(n.get('kind')in(4,16,28)for n in contact)
    save(O/'hunter_solar_knife_source.json',dict(format=1,item=4016776974,items=[r['item']for r in items],selected_items=items,phases=phases,modifier=p.base.ref(p.raw('80C31034')),
        selection='Original item-local and native named group predicates retained verbatim; declaration is not runtime selection',
        contact='Actual C37B88 ->C33F50 only Work0 duration.01; no invented burst or related actor',source_only=True,visual_acceptance_passed=False))
    save(O/'model_overrides.json',dict(works=overrides));save(O/'auxiliary_edges.json',aux)
    taglist(O/'particle_tags.txt',particles);taglist(O/'auxiliary_tags.txt',{r['tag']for r in aux});timeline(O,'hunter_solar_knife_source.json',4016776974);emitters(O,'hunter_solar_knife_source.json',4016776974)
    work2=[];data=raw('80C3DCFD').read_bytes();at=0x1748;assert data[at+28]==2
    de=p.base.resource(data,24)[1];rt=p.base.resource(data,16)[1];defs=p.base.array(data,de+0x1f8,56);states=p.base.array(data,rt+0xf0,64);assert len(defs)==len(states)==1
    key=p.base.u32(data,defs[0]+48);assert key==0x5572C77E
    code=bytes(data[a]for a in p.base.array(data,at+48,1));constants=[list(struct.unpack_from('<4I',data,a))for a in p.base.array(data,at+64,16)]
    assert not p.base.array(data,at+96,4);expression,trace=decode_work2(code,constants,['original_progress_input0'])
    save(O/'work2.json',dict(channels=[dict(sequence='80C3DCFD',index=0,key='5572C77E',definition_offset=defs[0],state_offset=states[0],initial_value_bits=list(struct.unpack_from('<4I',data,states[0]+32)),initial_active_references=p.base.u32(data,states[0]+48))],works=[dict(sequence='80C3DCFD',work=2,source=p.base.ref(raw('80C3DCFD')),raw112=data[at:at+112].hex(),target=0,key='5572C77E',expression=expression,bytecode=code.hex(),instructions=trace)]))
    print(dict(phases=len(phases),items=len(items),particles=len(particles),auxiliary=len(aux),overrides=len(overrides)))

def derive():
    particles=[];programs=set();materials={'80C37818','80C3DCE6','80C3DCE8','80C33F24'};inputs=set()
    for tag in(O/'particle_tags.txt').read_text('ascii').splitlines():
        path=raw(tag);data=path.read_bytes();assert len(data)==72
        slots=[dict(offset=a,tag=f'{p.base.u32(data,a):08X}')for a in(0,8,12,20,24)]
        programs.add(slots[0]['tag']);materials.update(r['tag']for r in slots[1:]if r['tag']!='FFFFFFFF');inputs.update(r['tag']for r in slots if r['tag']!='FFFFFFFF')
        particles.append(dict(particle=tag,source=p.base.ref(path),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
    save(O/'direct_particle_inputs.json',dict(items=[r[0]for r in PAIRS],particles=particles,programs=sorted(programs),surface_materials=['80C33F24','80C3DCE6','80C3DCE8'],stage7_additional='80C37818'))
    taglist(O/'input_tags.txt',inputs|materials);taglist(O/'material_tags.txt',materials);print(dict(particles=len(particles),CPU=len(programs),materials=len(materials)))

def decode():
    receipt=[];known={tag for _,_,c in catalogs()for tag in c['CPU']}
    for tag in read(O/'direct_particle_inputs.json')['programs']:
        if tag in known:continue
        data=raw(tag).read_bytes();decoded=p.base.decoder.decode(data);save(O/'cpu'/tag/'decoded.json',decoded)
        glsl,abi=p.base.compiler.Compiler(decoded,tag).compile();path=O/'cpu'/tag/'program.glsl';path.write_text(glsl,'utf8');save(path.with_name('abi.json'),abi)
        receipt.append(dict(tag=tag,source=p.base.ref(raw(tag)),AST=p.base.ref(O/'cpu'/tag/'decoded.json'),geometry_mode=decoded['geometry_mode'],unbound_inputs=p.base.cpu.source_unbound_table(decoded)))
    save(O/'cpu_receipt.json',dict(rows=receipt,game_run=False));print(dict(decoded=len(receipt)))

def routes():
    definitions=[]
    for phase in read(O/'hunter_solar_knife_source.json')['phases']:
        for row in phase['sequences']:
            data=raw(row['sequence']).read_bytes();rt=p.base.resource(data,16)[1];de=p.base.resource(data,24)[1];cache=rt+0x260
            poses=p.base.array(data,cache+0x30,32);flags=p.base.array(data,cache+0x40,2);external=p.base.array(data,cache+0x20,32);assert len(poses)==len(flags)
            groups=['new NativeSolarRoutes.Group('+','.join(map(str,[a,*struct.unpack_from('<4BH',data,a)]))+')'for a in p.base.array(data,de+0x230,6)];rows=[]
            for a in p.base.array(data,de+0x240,16):
                kind,start,count,_,mask=struct.unpack_from('<4BH',data,a);name=p.base.u32(data,a+8);selector=data[a+12];assert kind in(0,1,2,3,4,9)and selector==255 and start+count<=len(poses)
                rows.append(f'new NativeSolarRoutes.Route({a},{kind},{start},{count},{mask},0x{name:08X},{selector})')
            vals=[','.join(groups),','.join(rows),','.join(pose(data,a)for a in poses),','.join(str(struct.unpack_from('<H',data,a)[0])for a in flags),','.join(pose(data,a)for a in external)]
            definitions.append(f'new NativeSolarRoutes.Definition(0x{row["sequence"]},'+','.join('List.of('+v+')'for v in vals)+')')
    sockets=[]
    for tag in ['80C3781F','80C34E29']:
        data=raw(tag).read_bytes();at=p.base.resource(data,24)[1]+0x68;schema,name=struct.unpack_from('<II',data,at+0x40);assert schema==0x808081A9
        count,fmt,flags=struct.unpack_from('<iiB',data,at+0x30);rows=[]
        for a in p.base.array(data,at+0x50,48):
            condition,selector,key,_=struct.unpack_from('<4I',data,a+32);assert condition==0 and selector==0
            rows.append(f'new NativeSolarSockets.Row({a},{condition},{selector},0x{key:08X},{pose(data,a)})')
        sockets.append(f'case 0x{tag}->new NativeSolarSockets.Definition(0x{tag},0x{schema:08X},0x{name:08X},new NativeSolarSockets.PoseRequirement({count},{fmt},{flags}),List.of('+','.join(rows)+'));')
    text='''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Generated exact selected source routes/cache/819C rows. No inferred MC bones. */
final class NativeHunterSolarKnifeRouteSources {
 private static NativeSolarWork33.Pose pose(int...b){float[]q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}return new NativeSolarWork33.Pose(q,p);}
 static final List<NativeSolarRoutes.Definition> ALL=List.of(%s);
 static NativeSolarRoutes.Definition require(int sequence){return ALL.stream().filter(r->r.sequence()==sequence).findFirst().orElseThrow();}
 static NativeSolarSockets.Definition socket(int component){return switch(component){%s default->throw new IllegalArgumentException("Unselected Hunter knife socket source");};}
 private NativeHunterSolarKnifeRouteSources(){}
}
'''%(',\n'.join(definitions),'\n'.join(sockets))
    J.mkdir(parents=True,exist_ok=True);(J/'NativeHunterSolarKnifeRouteSources.java').write_text(text,'utf8');print(dict(routes=len(definitions),socket_components=2))

def requirements():
    from decode_solar_grenade_recursive_particles import required_inputs
    old=[r[2]for r in catalogs()];cpu={tag:row for c in old for tag,row in c['CPU'].items()};rows={}
    for tag in read(O/'direct_particle_inputs.json')['programs']:
        if tag in cpu:
            loc=cpu[tag]['AST']['resource'].removeprefix('destiny2mod:');data=read(ROOT/'src/main/resources/assets/destiny2mod'/loc)
        else:data=read(O/'cpu'/tag/'decoded.json')
        rows[tag]=required_inputs(data)
    save(O/'CPU_required_inputs.json',rows)
    selected=set((O/'material_tags.txt').read_text('ascii').splitlines())|{'80C3778D','80C3778E','80C377BE','80C377BF','80C377C8','80C377C9'}
    stages={(r['material'],r['stage']):r for c in old for r in c['stages']}
    for folder in ['remaining_converted_materials','converted_complete_aux_materials_run2']:
        for row in read(S/folder/'stages.json')['rows']:
            if row['material']in selected:stages.setdefault((row['material'],row['stage']),row)
    named=[]
    # Keep this stable material order as the same original dependency catalogs;
    # these are actual selected declarations, not all material-list entries.
    for row in stages.values():
        if row['material']not in selected:continue
        inputs=[v for v in row['TFX'].get('inputs',[])if v['kind']in('named','global','object_channel')or'key'in v]
        if inputs:named.append(dict(material=row['material'],stage=row['stage'],inputs=inputs))
    save(O/'shader_named_required_inputs.json',named)
    assert not any('6CF3A366'in enc(row)for row in rows.values())and'6CF3A366'not in enc(named)
    print(dict(CPU=len(rows),named_global_shader_stages=len(named),basic_local_6CF_is_not_a_reader=True))

def input_contract():
    from source_object_channels import component
    from source_named_fields import decode_interface_accessor
    templates=[];bindings=[]
    for graph in ['80C33F4A','80C3DCFE']:
        path=raw(graph);data=path.read_bytes();decoded=component(data,graph);rt=p.base.resource(data,16)[1];states=p.base.array(data,rt+0x50,16)
        for key in ['D3583E54','790D7C72']:
            row=decoded['channels'].get(key)
            if row is None:continue
            assert not row['bytecode']and not row['inputs']
            at=states[row['index']];parent=[r for r in decoded['namespace_tables']['parent']if r['target_hash']==key]
            assert bool(parent)==(key=='790D7C72')
            templates.append(dict(graph=graph,key=key,source=p.base.ref(path),channel_index=row['index'],channel_offset=row['offset'],state_offset=at,initial_bits=list(struct.unpack_from('<4I',data,at)),parent_namespace=parent,
                mc_policy='MC_UNMODIFIED_PARENT_TEMPLATE_POLICY'if parent else'MC_NO_RESPONSE_RETAIN_RESOURCE_TEMPLATE_POLICY',
                boundary='Read the original serialized resource template for this named input only. Actual native constructor/message/parent writers and live initial state are not recovered; offline zero is not proof of absence.'))
    for _,_,wrapper,_,_,_,_ in PAIRS:
        data=raw(wrapper).read_bytes()
        for at in p.base.array(data,24,56):
            first=struct.unpack_from('<IIQII',data,at);second=struct.unpack_from('<IIQII',data,at+24)
            try:payload=raw(f'{second[0]:08X}').read_bytes();interface=second[2];key=p.base.u32(payload,interface+0x20)
            except(FileNotFoundError,struct.error):continue
            if key not in[0x69420EF1,0xFCE565B9,0xDC44E70B,0x5572C77E,0x19C4F9C0]:continue
            handle=interface+struct.unpack_from('<q',payload,interface)[0];owner,schema,definition=struct.unpack_from('<IIQ',payload,handle);accessor=f'{p.base.u32(payload,interface+8):08X}'
            row=dict(wrapper=wrapper,wrapper_source=p.base.ref(raw(wrapper)),binding_offset=at,graph=f'{first[0]:08X}',graph_interface=first[2],key=f'{key:08X}',component=f'{second[0]:08X}',interface_offset=interface,runtime_offset=handle,runtime_schema=f'{schema:08X}',definition_offset=definition,accessor=accessor,source=p.base.ref(raw(f'{second[0]:08X}')))
            try:row['accessor_definition']=decode_interface_accessor((p.base.SK/'raw'/(accessor+'.bin')).read_bytes()if accessor=='80C3A6A3'else raw(accessor).read_bytes())
            except FileNotFoundError:row['accessor_definition']='Existing independently decoded accessor; no new native interpretation inferred'
            bindings.append(row)
    return dict(source_parent_input_producers_recovered=False,named_resource_templates=templates,actual_wrapper_bindings=bindings,
        actual_source_bounds={'80C33BCE':['19C4F9C0','E729F6E8','9E20CC5F','0C697E26','689896E4','24565B70'],'80C33F49':['19C4F9C0','69420EF1','E729F6E8'],'80C3DCE4':['69420EF1','E729F6E8'],'80C3DCFD':['69420EF1','E729F6E8','DC44E70B']},
        MC_boundaries={'19C4F9C0':'CAST C3E4FC remains a parent import with MC_UNMODIFIED_ZERO and unknown native live producer. FLIGHT C33F4A/C3DCFE has an actual own875C getter and proven constructor/reset baseline0; MC retains that baseline without delivering conditional local46CFDE16/key47902CD1. This is not proof that native hosts never send that event. Light G2 remains unselected under this explicit MC policy.',
            '69420EF1':'Each actual carrier speed/profile.speed; actual native readerC3A887:10/BDAF80 vector length/runtime190 or198; denominator writers not recovered',
            'FCE565B9':'MC actual flying carrier has no accepted contact record, so0; main phase stops on actual contact. Native2DCC selector16/BD3740 reads targetCount220, runtime138/owner-parent sentinel and target flag bit1, whose live writers/categories are not recovered; not an enemy-hit boolean',
            'D3583E54':'This named local receiver retains its serialized resource template until an actual MC response exists; native constructor/message writers remain open',
            '790D7C72':'Trick CPU C3DCF2 reads this exact parent-imported graph key. Its native producer remains unknown; this named MC bridge retains resource template only',
            'E729F6E8':'Actual viewer-owner MC relationship',
            'DC44E70B':'Trick actualA5B72D/C40FF ->A5B72C:15/851E80 owner-local-player context query, independent from Work2',
            '5572C77E':'Actual original Trick Work2 progress expression and its own channel state, not a constant or a DC44 alias'},
        FCE_actual_reader=dict(accessor_source=p.base.ref(raw('80C3A88D')),runtime_schema='80802DCC',selector=16,native_callback='140BD3740',native_disassembly=p.base.ref(O/'FCE_getter.asm'),empty_target_list_result=0,nonempty_target_list_rule='runtime138 == -1 and owner.parent3C != -1 ->1, else firstTarget.flags bit1 ->1/0',live_target_flag_writer_recovered=False),
        required_CPU_inputs=read(O/'CPU_required_inputs.json'),required_shader_named_global_inputs=read(O/'shader_named_required_inputs.json'),
        basic_cast_6CF3A366_used_as_bound_or_CPU_or_selected_shader=False,
        source_basic_cast_items={'4016776974':{'6CF3A366':1,'0C697E26':0,'9E20CC5F':0},'4016776975':{'0C697E26':1,'9E20CC5F':0},'4016776972':{'0C697E26':0,'9E20CC5F':1}},
        **flight_parameter_contract(),
        MC_cast_and_carrier_timing='Existing paid accepted actions and physical MC projectile creation/removal events; native complete runtime not ported',visual_acceptance_passed=False)


def flight_parameter_contract():
    """One actual875C parameter and its real conditional modifier writer.

    Initial values are admitted by the native constructor/reset readers. The
    serialized zero runtime template alone is not used as that proof.
    """
    from divinity_current_native_index import CurrentNativeIndex,BASE,registrations
    from current_native_schema_index import CurrentSchemaIndex
    from source_named_fields import decode_interface_accessor
    from source_object_channels import component
    from trace_action_graph import typed
    native=CurrentNativeIndex();schemas=CurrentSchemaIndex(native)
    identities={r['descriptor']for r in schemas.schema(0x8080875C)['native_identities']}
    methods=[r for a,z in[(0x6D30BC,0x6D82B9),(0xDBFACC,0xDC0CA6)]for r in registrations(native,a,z)if r['descriptor']in identities]
    assert len(methods)==1 and [int(m['callback'],16)-BASE for m in methods[0]['methods']]==[0x1649C30,0x16CADA0]
    def instruction(at):return next(native.md.disasm(native.image[at:at+15],BASE+at))
    for at,mnemonic,operands in[(0x1649C7B,'movups','xmm0, xmmword ptr [rcx + rax + 0x40]'),(0x1649C82,'movups','xmmword ptr [r9 + 0x20], xmm0'),(0x16CADA0,'movups','xmm0, xmmword ptr [rcx + 0x20]'),(0x2C6F8E,'movss','xmm0, dword ptr [rcx]'),(0x2C6FA3,'call','0x14008d920'),(0x2C5669,'cmp','dword ptr [rcx], eax'),(0x2C5C4B,'cmp','dword ptr [rdi + 0x10], eax')]:
        ins=instruction(at);assert(ins.mnemonic,ins.op_str)==(mnemonic,operands),(hex(at),ins.mnemonic,ins.op_str)
    accessor=p.base.SK/'raw/80C3A6A3.bin';decoded=decode_interface_accessor(accessor.read_bytes())
    assert decoded['entries']==[dict(offset=64,owner_schema='8080875C',selector=1)]
    baseline=[]
    for graph,provider in [('80C33F4A','80C37821'),('80C3DCFE','80C34E2A')]:
        path=raw(provider);data=path.read_bytes();root=p.base.resource(data,24)[1];rows=p.base.array(data,root+0xB8,80)
        assert rows[1]==0x470 and p.base.u32(data,0x4A0)==0x19C4F9C0 and p.base.u32(data,0x488)==0x80C3A6A3
        assert struct.unpack_from('<IIQ',data,0x470)==(int(provider,16),0x8080875C,0x240)
        assert struct.unpack_from('<IIQ',data,0x240)==(int(provider,16),0x8080875D,0x470)
        bits=list(struct.unpack_from('<4I',data,0x4B0));assert bits==[0]*4
        graph_data=component(raw(graph).read_bytes(),graph)
        assert not any(r['target_hash']=='19C4F9C0'for r in graph_data['namespace_tables']['parent'])
        baseline.append(dict(graph=graph,key='19C4F9C0',provider=provider,provider_source=p.base.ref(path),parameter_array_offset=root+0xB8,parameter_index=1,serialized_provider_row=0x470,serialized_runtime_row=0x240,provider_interface=0x480,initial_value_offset=0x4B0,initial_bits=bits,accessor='80C3A6A3',accessor_source=p.base.ref(accessor),native_owner='8080875C',native_selector=1,native_constructor='01649C30',native_getter='016CADA0',native_live_value_offset=0x20,mc_policy='MC_SOURCE_CONSTRUCTOR_RESET_BASELINE_WITHOUT_CONDITIONAL_EVENT'))
    modifier=raw('80C31034');data=modifier.read_bytes();root=p.base.resource(data,24)[1];params=p.base.array(data,root+0xB8,16)
    assert params[1]==0x5CB0 and struct.unpack_from('<IffI',data,params[1])==(0x19C4F9C0,0.,1.,0)
    nodes=typed(data,root+0xA8,56,0x8080386B);writers=[]
    for index,at in enumerate(nodes):
        typ,value=p.base.resource(data,at+48)
        if typ!=0x80803849:continue
        first,count=struct.unpack_from('<II',data,value+0x20)
        if first<=1<first+count:writers.append((index,at,value,p.base.u32(data,at+16),p.base.u32(data,at+20)))
    assert writers==[(4,0x29E0,0x38F0,0x46CFDE16,0x47902CD1)]
    cast=component(raw('80C3E4FC').read_bytes(),'80C3E4FC')
    cast_parent=[r for r in cast['namespace_tables']['parent']if r['target_hash']=='19C4F9C0'];assert len(cast_parent)==1
    return dict(flight_19_constructor_baselines=baseline,
        flight_19_conditional_event=dict(source=p.base.ref(modifier),parameter_table_offset=root+0xB8,parameter_index=1,parameter_row=0x5CB0,raw16=data[0x5CB0:0x5CC0].hex(),reset_baseline=0.,event_value=1.,mode=0,node=4,node_offset=0x29E0,local='46CFDE16',key='47902CD1',original_node56=data[0x29E0:0x2A18].hex(),value_schema='80803849',value_offset=0x38F0,range_first=1,range_count=1,query_reader='002C5590 filters actual request local against node+10',apply_reader='002C5B90 filters actual request local against node+10',reset_reader='002C6D70 reads parameter row+4 and broadcasts through08D920',event_reader='002C60E0 mode0 assigns parameter row+8 through08D920',selected_basic_locals=['6486136B','6CF3A366','0C697E26','9E20CC5F'],conditional_local_equals_selected_basic_local=False,MC_delivers_conditional_event=False,native_host_trigger_selection_recovered=False,boundary='The conditional event is proved; its gameplay name and native host trigger are unknown. It is not labelled an optional extension or proved absent.'),
        channel19_scope_boundary=dict(CAST=dict(graph='80C3E4FC',parent_namespace=cast_parent,MC_policy='MC_UNMODIFIED_ZERO',native_parent_live_producer_recovered=False),FLIGHT=dict(graphs=['80C33F4A','80C3DCFE'],own_parameter_getter_and_constructor_baseline_recovered=True,MC_policy='MC_SOURCE_CONSTRUCTOR_RESET_BASELINE_WITHOUT_CONDITIONAL_EVENT',native_host_constructor_and_all_later_writes_ported=False)),
        work5_current_branch_selection=dict(LIGHTWEIGHT=dict(sequence='80C33F49',work=4,material='80C37818',ancestry=[5,3,2],gate='G2 bound0 19C4F9C0 >= .0999',MC_baseline_branch_selected=False,conditional_event_branch_not_declared_absent=True),WEIGHTED=dict(sequence='80C3DCE4',work=1,material='80C37818',ancestry=[3,1],source_group_predicates_empty=True,requires_actual_stage7_draw=True)),
        flight19_native_reader_evidence=dict(image_sha256=native.sha256,native_registration=methods[0],constructor_bytes=native.image[0x1649C30:0x1649C88].hex(),getter_bytes=native.image[0x16CADA0:0x16CADAA].hex(),native_executed=False))

def geometry_contract():
    known=catalogs();assets=ROOT/'src/main/resources/assets/destiny2mod';cpu={k:r for _,_,c in known for k,r in c['CPU'].items()};models={k:r for _,_,c in known for k,r in c['models'].items()};buffers={k:r for _,_,c in known for k,r in c['model_buffers'].items()};mapping={};rows=[];modes={}
    def pinned(ref):
        path=assets/ref['resource'].split(':',1)[1];data=path.read_bytes();assert len(data)==ref['bytes']and hashlib.sha256(data).hexdigest()==ref['sha256'];return data
    with sqlite3.connect((p.base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        for row in read(O/'direct_particle_inputs.json')['particles']:
            tag=row['program'];program=pinned(cpu[tag]['source'])if tag in cpu else raw(tag).read_bytes();mode=program[0x154];modes[row['particle']]=mode
            assert mode in(0,1,2,4),('Unconverted actual Hunter geometry mode',row['particle'],mode)
            if mode!=1:continue
            particle=raw(row['particle']);b=particle.read_bytes();h64=f'{struct.unpack_from("<Q",b,40)[0]:016X}';found=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(h64,))))
            assert len(found)==1 and found[0][1]==0x80806929
            container=f'{found[0][0]:08X}';source=Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run11/raw')/(container+'.bin');data=source.read_bytes();entries=p.base.array(data,16,4);assert len(entries)==1
            model=f'{p.base.u32(data,entries[0]):08X}';model_ref=models[model];definition=json.loads(pinned(model_ref));mesh=definition['meshes'][0];part=mesh['parts'][0];vb=next(x['tag']for x in mesh['buffers']if x['role']=='vertex0');ib=next(x['tag']for x in mesh['buffers']if x['role']=='indices')
            assert buffers[vb]['stride']==32 and part['primitive_type']==3
            assert part['index_offset']*2+part['index_count']*2<=len(pinned(buffers[ib]['payload']))
            pinned(buffers[vb]['header']);pinned(buffers[vb]['payload']);pinned(buffers[ib]['header']);pinned(definition['source'])
            mapping[row['particle']]=model
            rows.append(dict(particle=row['particle'],CPU=tag,CPU_source_sha256=hashlib.sha256(program).hexdigest(),geometry_byte_offset=0x154,geometry_mode=mode,category_byte_offset=0x14e,category=program[0x14e],particle_source=p.base.ref(particle),particle_hash64_offset=40,model_hash64=h64,container=container,container_source=p.base.ref(source),container_model_table=16,container_model_row=entries[0],model=model,model_provider=model_ref,model_source=definition['source'],vertex0=vb,indices=ib,vertex_stride=32,vertex_provider=buffers[vb],index_provider=buffers[ib],selected_mesh=0,selected_part=0,primitive_type=part['primitive_type'],index_offset=part['index_offset'],index_count=part['index_count']))
    assert mapping=={'80C33B7D':'80D8A0B6','80C33F35':'80D8A0B6','80C3DCD4':'80D8A0B6'},mapping
    return dict(particle_models=mapping,actual_geometry_modes=modes,source_mesh_bindings=rows,reader='NativeSolarMcParticleGeometry.mesh uses original model mesh0/part0, layout12 stride32 and original index range; duplicate source stage3 does not create another draw',old_source1_closure_invalid_for='Source1 geometry{} omitted these three actual mode1 bindings; category7 was never evidence of geometry0. CPU/material/rigid-model byte checks do not establish particle geometry closure.',visual_payloads_unchanged=True,visual_acceptance_passed=False)

def repair_geometry(verify=False):
    import copy
    assets=ROOT/'src/main/resources/assets/destiny2mod';old=assets/'native_skills/hunter_solar_knives_full/source_run1';prefix='native_skills/hunter_solar_knives_full/source_run2/';out=assets/prefix
    assert hashlib.sha256((old/'catalog.json').read_bytes()).hexdigest()=='77ceb1b64f1d1b3c5d902e663f1df2c70a4333c899f4c00acf8d76572e3c6e27'
    catalog=copy.deepcopy(read(old/'catalog.json'));contract=read(old/'parameter/inputs.json');geometry=geometry_contract();files={}
    prox=next(sha for name,sha,_ in catalogs()if name=='NativeProximityKnifeSourceAssetPins');assert prox!='2a8acb6ee3b6e98e72a8d3dfaff8efb09b65a524c378fd133490599ff57bc6c1','Wait for the actual repaired Proximity4 pin'
    catalog['dependencies']['NativeProximityKnifeSourceAssetPins']=prox
    def store(name,value):
        files[name]=enc(value).encode('utf8');return dict(resource='destiny2mod:'+prefix+name,bytes=len(files[name]),sha256=hashlib.sha256(files[name]).hexdigest())
    catalog['parameters']['hunter_solar_knife_geometry']=store('parameter/geometry.json',geometry)
    contract['particle_geometry_reader_correction']=dict(actual_mode1_particles=geometry['particle_models'],geometry_mode_field='ActualCPU+154, independent from category+14E',native_mesh_source_recovered=True,MC_particle_world_pose_bridge_unchanged=True,old_empty_geometry_closure_invalid=True)
    catalog['parameters']['hunter_solar_knife_inputs']=store('parameter/inputs.json',contract)
    catalog['geometry_reader_correction']=dict(previous_catalog_sha256='77ceb1b64f1d1b3c5d902e663f1df2c70a4333c899f4c00acf8d76572e3c6e27',original_visual_payloads_unchanged=True,actual_geometry_modes_rechecked=True,model_provider='NativeSolarSourceAssetPins',Proximity_dependency_refreshed=True,visual_acceptance_passed=False)
    files['catalog.json']=enc(catalog).encode('utf8')
    if out.exists()and not verify:raise FileExistsError('Preserve staged Hunter geometry correction')
    for name,data in files.items():
        path=out/name
        if verify:assert path.read_bytes()==data,name
        else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    if verify:assert{q.relative_to(out).as_posix()for q in out.rglob('*')if q.is_file()}==set(files)
    digest=hashlib.sha256(files['catalog.json']).hexdigest();pin=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeHunterSolarKnifeSourceAssetPins.java';text=pin.read_text('utf8');expected=re.sub(r'CATALOG="destiny2mod:[^"]+"','CATALOG="destiny2mod:'+prefix+'catalog.json"',text);expected=re.sub(r'SHA256="[0-9a-f]{64}"','SHA256="'+digest+'"',expected)
    if verify:assert text==expected
    else:pin.write_text(expected,'utf8')
    print(dict(files=len(files),mode1_particles=len(geometry['particle_models']),dependencies=catalog['dependencies'],SHA256=digest,visual_payloads_unchanged=True))


def repair_inputs(verify=False):
    assets=ROOT/'src/main/resources/assets/destiny2mod';old=assets/'native_skills/hunter_solar_knives_full/source_run2';prefix='native_skills/hunter_solar_knives_full/source_run3/';out=assets/prefix
    previous='6504f23bb66a14569c96b9dd4936571d04029e14a24ad4484d9208c9197f1377'
    assert hashlib.sha256((old/'catalog.json').read_bytes()).hexdigest()==previous
    catalog=copy.deepcopy(read(old/'catalog.json'));contract=read(old/'parameter/inputs.json');actual=input_contract();files={}
    contract['actual_wrapper_bindings']=actual['actual_wrapper_bindings'];contract['MC_boundaries']['19C4F9C0']=actual['MC_boundaries']['19C4F9C0']
    for key in ['flight_19_constructor_baselines','flight_19_conditional_event','channel19_scope_boundary','work5_current_branch_selection','flight19_native_reader_evidence']:contract[key]=actual[key]
    data=enc(contract).encode('utf8');files['parameter/inputs.json']=data;catalog['parameters']['hunter_solar_knife_inputs']=dict(resource='destiny2mod:'+prefix+'parameter/inputs.json',bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    catalog['flight_parameter_reader_correction']=dict(previous_catalog_sha256=previous,actual_own875C_19_binding_and_constructor_reset_baseline_recovered=True,CAST_parent19_still_unknown=True,MC_conditional_event_delivered=False,original_visual_payloads_unchanged=True,original_groups_clocks_and_numeric_values_unchanged=True,visual_acceptance_passed=False)
    catalog['scope']=catalog['scope'].replace('Work5 selected stage7','Work5 stage7 addition only when its original group predicates select that Work')
    files['catalog.json']=enc(catalog).encode('utf8')
    if out.exists()and not verify:raise FileExistsError('Preserve staged Hunter parameter correction')
    for name,data in files.items():
        path=out/name
        if verify:assert path.read_bytes()==data,name
        else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    if verify:assert{q.relative_to(out).as_posix()for q in out.rglob('*')if q.is_file()}==set(files)
    # Every original visual payload reference stays exactly as source2.
    original=read(old/'catalog.json')
    for key in original:
        if key not in ['parameters','scope']:assert catalog[key]==original[key],key
    for key,value in original['parameters'].items():
        if key!='hunter_solar_knife_inputs':assert catalog['parameters'][key]==value,key
    digest=hashlib.sha256(files['catalog.json']).hexdigest();pin=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeHunterSolarKnifeSourceAssetPins.java';text=pin.read_text('utf8');expected=re.sub(r'CATALOG="destiny2mod:[^"]+"','CATALOG="destiny2mod:'+prefix+'catalog.json"',text);expected=re.sub(r'SHA256="[0-9a-f]{64}"','SHA256="'+digest+'"',expected)
    if verify:assert text==expected
    else:pin.write_text(expected,'utf8')
    print(dict(files=len(files),SHA256=digest,actual_flight_19_bindings=3,proven_constructor_baselines=2,visual_payloads_unchanged=True,CAST_parent_input_still_unknown=True))

def stage(verify=False):
    known=catalogs();used=set();prefix='native_skills/hunter_solar_knives_full/source_run1/';out=S/'remaining_runtime_assets_final'/prefix;files={}
    def provided(kind,tag):
        for i,(_,_,catalog)in enumerate(known):
            if(any(r['tag']==tag for r in catalog[kind])if kind=='particles'else tag in catalog[kind]):used.add(i);return True
        return False
    def store(name,data):
        if isinstance(data,str):data=data.encode('utf8')
        name=name.lower();files[name]=data;return dict(resource='destiny2mod:'+prefix+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
    stages=[];seen={};wanted_textures=set()
    for i,(_,_,catalog)in enumerate(known):
        for row in catalog['stages']:seen[(row['material'],row['stage'])]=i
    for folder in ['remaining_converted_materials','converted_complete_aux_materials_run2']:
        receipt=read(S/folder/'stages.json');assert not receipt['errors']and receipt['converted']==receipt['stage_count']
        for row in receipt['rows']:
            if folder=='converted_complete_aux_materials_run2'and row['material']not in{'80C3778D','80C3778E','80C377BE','80C377BF','80C377C8','80C377C9'}:continue
            key=(row['material'],row['stage'])
            if key in seen:used.add(seen[key]);continue
            seen[key]=-1
            stages.append(dict(material=row['material'],stage=row['stage'],material_stage=row['material_stage'],TFX=row['TFX'],ABI=row['ABI'],original_metadata=row['original_metadata'],source_DXBC=row['source_DXBC'],body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,wrapper=store(f'shader/{row["material"]}_{row["stage"]}.glsl',Path(row['wrapper']['path']).read_bytes())))
            wanted_textures.update(t['tag']for t in row['material_stage'].get('textures',[]))
    direct=read(O/'direct_particle_inputs.json');cpus={};particles=[]
    for tag in direct['programs']:
        if provided('CPU',tag):continue
        data=raw(tag).read_bytes();ast=(O/'cpu'/tag/'decoded.json').read_bytes();assert json.loads(ast)['source_sha256']==hashlib.sha256(data).hexdigest()
        cpus[tag]=dict(source=store('cpu/'+tag+'.bin',data),AST=store('cpu/'+tag+'.json',ast))
    for row in direct['particles']:
        if provided('particles',row['particle']):continue
        particles.append(dict(tag=row['particle'],source=store('particle/'+row['particle']+'.bin',Path(row['source']['path']).read_bytes()),slots={str(r['offset']):r['tag']for r in row['direct_slots']}))
    params={};auxiliary=[]
    def parameter(tag):
        if provided('parameters',tag)or tag in params:return
        path=S/'stage1/parameters'/(tag+'.json')
        value=read(path)if path.exists()else parameters(tag,raw(tag).parent)
        value['tag']=tag;params[tag]=store('parameter/'+tag+'.json',enc(value))
    for row in read(O/'auxiliary_edges.json'):
        data=Path(row['source']['path']).read_bytes();a=row['offset'];kind=row['kind'];resource=raw(row['tag']).read_bytes()
        assert kind==33 # Only the four real selected-item cast lights, no fake projectile/impact light.
        auxiliary.append(dict(row,original_work=data[a:a+304].hex(),original_resource=resource.hex()))
        for offset in [0xe8,0xec]:parameter(f'{p.base.u32(resource,offset):08X}')
    parameter('80C3A7A6')
    params['hunter_solar_knife_auxiliary']=store('parameter/auxiliary.json',enc(dict(items=[r[0]for r in PAIRS],works=auxiliary)))
    for name,path in [('timeline',O/'native_timeline_v2.json'),('emitters',O/'native_emitters.json'),('source_contract',O/'hunter_solar_knife_source.json'),('model_overrides',O/'model_overrides.json'),('work2',O/'work2.json')]:params['hunter_solar_knife_'+name]=store('parameter/'+name+'.json',path.read_bytes())
    params['hunter_solar_knife_geometry']=store('parameter/geometry.json',enc(geometry_contract()))
    params['hunter_solar_knife_inputs']=store('parameter/inputs.json',enc(input_contract()))
    models={};buffers={};model_source=read(S/'remaining_model_buffers/complete_model_buffers.json')
    for row in model_source['models']:
        model=copy.deepcopy(row);data=Path(model['original_model']).read_bytes();assert hashlib.sha256(data).hexdigest()==model['model_sha256']
        model.update(source_model_scale=list(struct.unpack_from('<4f',data,80)),source_model_translation=list(struct.unpack_from('<4f',data,96)),source_UV_transform=list(struct.unpack_from('<4f',data,112)))
        models[model['model']]=store('model/'+model['model']+'.json',enc(model))
    for row in model_source['buffers']:
        if provided('model_buffers',row['tag']):continue
        header=Path(row['header']).read_bytes();payload=Path(row['payload']).read_bytes();assert hashlib.sha256(header).hexdigest()==row['header_sha256']and hashlib.sha256(payload).hexdigest()==row['payload_sha256']
        buffers[row['tag']]=dict(stride=row['stride']or 0,header=store('model_buffer/'+row['tag']+'_header.bin',header),payload=store('model_buffer/'+row['tag']+'_payload.bin',payload))
    textures={};texture_pool={}
    for folder in ['remaining_texture_upload','complete_aux_texture_upload','texture_upload']:
        for row in read(S/folder/'report.json')['rows']:texture_pool.setdefault(row['tag'],row)
    for tag in sorted(wanted_textures):
        if provided('textures',tag):continue
        row=copy.deepcopy(texture_pool[tag]);row['upload_payload']=store('texture/'+tag+'.bin',Path(row['upload_payload']['path']).read_bytes());textures[tag]=row
    dependencies={known[i][0]:known[i][1]for i in sorted(used)if i>=0}
    catalog=dict(item=4016776974,items=[r[0]for r in PAIRS],format=1,stages=stages,CPU=cpus,particles=particles,parameters=params,textures=textures,models=models,model_buffers=buffers,skeletons={},scene={},dependencies=dependencies,source_only=True,runtime_admitted=False,whole_skill_test_allowed=False,
        scope='Three selected basic Hunter knife wrappers and original shared cast gates; exact original LOD0 main0/7 surfaces, Work5 selected stage7 and native Work2 progress. Full source meshes/buffers retained; LOD2 and auxiliary9 are not turned on. Shared contact has no burst. Actual paid/MC carrier lifecycle remains distinct from original runtime.')
    catalog_bytes=enc(catalog);store('catalog.json',catalog_bytes)
    if out.exists()and not verify:raise FileExistsError('Preserve existing staged bundle: '+str(out))
    for name,data in files.items():
        path=out/name
        if verify:assert path.read_bytes()==data,name
        else:path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
    if verify:assert {q.relative_to(out).as_posix()for q in out.rglob('*')if q.is_file()}==set(files)
    sha=hashlib.sha256(catalog_bytes.encode('utf8')).hexdigest();J.mkdir(parents=True,exist_ok=True)
    (J/'NativeHunterSolarKnifeSourceAssetPins.java').write_text('''package com.atlanticpho.destiny2mod.client.render;
/** Selected source staging. Runtime admission is not visual acceptance. */
final class NativeHunterSolarKnifeSourceAssetPins {
 static final String CATALOG="destiny2mod:%scatalog.json";
 static final String SHA256="%s";
 static final boolean RUNTIME_ADMITTED=true;
 private NativeHunterSolarKnifeSourceAssetPins(){}
}
'''%(prefix,sha),'utf8')
    print(dict(files=len(files),stages=len(stages),CPU=len(cpus),particles=len(particles),models=len(models),textures=len(textures),dependencies=dependencies,SHA256=sha,production_modified=False))

def check():
    assets=ROOT/'src/main/resources/assets/destiny2mod';pin=(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeHunterSolarKnifeSourceAssetPins.java').read_text('utf8');loc=re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"',pin).group(1);catalog_path=assets/loc
    assert hashlib.sha256(catalog_path.read_bytes()).hexdigest()==re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"',pin).group(1)
    private=catalog_path.parent;new=read(catalog_path);old=[r[2]for r in catalogs()];all_catalogs=old+[new]
    stages={(r['material'],r['stage'])for c in all_catalogs for r in c['stages']};cpus={k for c in all_catalogs for k in c['CPU']};particles={r['tag']:r for c in all_catalogs for r in c['particles']};textures={k for c in all_catalogs for k in c['textures']};params={k for c in all_catalogs for k in c['parameters']};buffers={k for c in all_catalogs for k in c['model_buffers']}
    def pins(value):
        if isinstance(value,dict):
            if all(k in value for k in ['resource','bytes','sha256']):
                loc=value['resource'].removeprefix('destiny2mod:');path=assets/loc
                data=path.read_bytes();assert len(data)==value['bytes']and hashlib.sha256(data).hexdigest()==value['sha256'],value['resource']
            for v in value.values():pins(v)
        elif isinstance(value,list):
            for v in value:pins(v)
    pins(new)
    inputs=read(assets/new['parameters']['hunter_solar_knife_inputs']['resource'].split(':',1)[1])
    if 'flight_parameter_reader_correction'in new:
        for key,value in flight_parameter_contract().items():assert inputs[key]==value,key
        actual=[r for r in input_contract()['actual_wrapper_bindings']if r['key']=='19C4F9C0'];assert len(actual)==3
        assert [r for r in inputs['actual_wrapper_bindings']if r['key']=='19C4F9C0']==actual
    actual_geometry=geometry_contract();geometry=read(assets/new['parameters']['hunter_solar_knife_geometry']['resource'].split(':',1)[1]);assert geometry['particle_models']==actual_geometry['particle_models'],'Selected geometry1 bindings are required independently from particle category'
    for tag in geometry['particle_models'].values():assert any(tag in c['models']for c in all_catalogs)
    for tag in(O/'particle_tags.txt').read_text('ascii').splitlines():
        particle=particles[tag];assert particle['slots']['0']in cpus
        for offset in ['8','12','20']:
            material=particle['slots'][offset]
            if material!='FFFFFFFF':assert(material,'Compute')in stages,(tag,offset,material)
        material=particle['slots']['24']
        if material!='FFFFFFFF':assert(material,'Vertex')in stages and(material,'Pixel')in stages,(tag,material)
    for stage in new['stages']:
        for tex in stage['material_stage'].get('textures',[]):assert tex['tag']in textures,tex['tag']
    for row in read(assets/new['parameters']['hunter_solar_knife_auxiliary']['resource'].split(':',1)[1])['works']:
        b=bytes.fromhex(row['original_resource']);raster=f'{p.base.u32(b,0xd0):08X}';compute=f'{p.base.u32(b,0xe0):08X}'
        assert(raster,'Vertex')in stages and(raster,'Pixel')in stages and(compute,'Compute')in stages
        for offset in[0xe8,0xec]:assert f'{p.base.u32(b,offset):08X}'in params
    for model in read(S/'remaining_model_buffers/complete_model_buffers.json')['models']:
        for mesh in model['meshes']:
            for buffer in mesh['buffers']:assert buffer['tag']in buffers
            for part in mesh['parts']:
                if part['lod'].endswith('0')and part['render_stage']in[0,7]:assert(part['material'],'Vertex')in stages and(part['material'],'Pixel')in stages
    for row in read(O/'model_overrides.json')['works']:assert(row['selected_material'],'Vertex')in stages and(row['selected_material'],'Pixel')in stages
    report=dict(result='PASS_SELECTED_SOURCE_ASSET_LINKS_ONLY',catalog=p.base.ref(private/'catalog.json'),files=len(list(private.rglob('*'))),new_shader_stages=len(new['stages']),selected_main_LOD0_stages=[0,7],unselected_LOD2_or_auxiliary9_required=False,all_emitter_particle_CPU_compute_raster_links_present=True,actual_geometry1_original_model_links_checked=True,all_selected_cast_light_shader_parameter_links_present=True,all_selected_model_buffer_shader_links_present=True,segment_runtime_ABI_scope='Mode2/4 shader resources present; original t2 layout admission must be checked separately and is not established by this asset check',GPU_executed=False,game_executed=False,visual_acceptance_passed=False)
    save(O/('selected_resource_links_'+private.name+'.json'),report);print(report)

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('action',choices=['plan','derive','decode','routes','requirements','needs','stage','verify','repair_geometry','repair_inputs','check']);parser.add_argument('--verify-current',action='store_true');args=parser.parse_args();(lambda:stage(True))()if args.action=='verify'else repair_geometry(args.verify_current)if args.action=='repair_geometry'else repair_inputs(args.verify_current)if args.action=='repair_inputs'else globals()[args.action]()
