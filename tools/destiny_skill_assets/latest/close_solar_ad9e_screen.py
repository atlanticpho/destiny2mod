"""Preserve AD9E Work23 source, real lifetime provider and colour pass DXBC.

Static resource decoding/disassembly/source translation only. No expressions,
native code, shaders, previews or tests are executed and nothing is registered.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, shutil, struct, sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'build/weapon-tools/python')), str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
from divinity_current_native_index import CurrentNativeIndex, BASE, registrations
from current_native_schema_index import CurrentSchemaIndex
from source_named_fields import decode_interface_accessor
from source_object_channels import component
from source_barrel_recoil import owned_pair
from source_fire_effects import sequence_nodes
from hud_transition import decode_scalar_curve
from trace_player import array, resource
from stage_solar_grenade_light_compute import source_tfx
from stage_solar_grenade_full_raster import state_selection
from solar_raster_dxbc_source import lower, source_canvas_wrapper
from dxbc_assembly import disassemble
from solar_native_rip_candidates import candidates

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
FF = EV/'solar_grenade_ff_package_sources_run1'
DEPENDENCIES = _project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run1'))
NEXT = _project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run2'))
OWNED = _project_path(Path('E:/A2/solar_grenade_recursive_owned_20261013_run1'))
MATERIALS = _project_path(Path('E:/A2/solar_grenade_child_screen_materials_20261013_run1'))

def pin(path):
    path=_project_path(Path(path)).resolve();b=path.read_bytes()
    return dict(path=str(path),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def save(path, value):
    path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf8')

def parameters(tag):
    p=DEPENDENCIES/'raw'/(tag+'.bin');b=p.read_bytes();rows={}
    for name,at,stride in [('bytecode',0x30,1),('constants',0x40,16),('defaults',0x60,16)]:
        indexes=array(b,at,stride)
        values=[b[x]for x in indexes]if stride==1 else[list(struct.unpack_from('<4f',b,x))for x in indexes]
        rows[name]=dict(offset=at,stride=stride,count=len(indexes),source_offsets=indexes,values=values)
    ast=source_tfx(dict(bytecode=rows['bytecode']['values'],tfx_constants=rows['constants']['values']))
    return dict(source=pin(p),arrays=rows,AST=ast,values_evaluated=False)

def executable_initial_settings(native):
    """Read actual PE section records; never infer defaults from snapshot BSS."""
    path=_project_path(Path('E:/SteamLibrary/steamapps/common/Destiny 2/destiny2.exe'))
    raw=path.read_bytes();digest=hashlib.sha256(raw).hexdigest()
    assert digest=='cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3'
    header=struct.unpack_from('<I',raw,0x3c)[0]
    assert raw[header:header+4]==b'PE\0\0'
    count=struct.unpack_from('<H',raw,header+6)[0]
    table=header+24+struct.unpack_from('<H',raw,header+20)[0]
    sections=[]
    for i in range(count):
        at=table+i*40;vs,va,rs,rp=struct.unpack_from('<4I',raw,at+8)
        sections.append(dict(name=raw[at:at+8].rstrip(b'\0').decode('ascii'),header_file_offset=at,
            virtual_address=va,virtual_size=vs,raw_size=rs,raw_pointer=rp))
    settings=[]
    for rva in [0x3468D9C,0x3468DA8,0x3468DB4,0x29764D4,0x29764D8,0x29764DC]:
        section=next(x for x in sections if x['virtual_address']<=rva<x['virtual_address']+x['virtual_size'])
        relative=rva-section['virtual_address'];zero=relative>=section['raw_size']
        at=None if zero else section['raw_pointer']+relative
        bits=0 if zero else struct.unpack_from('<I',raw,at)[0]
        refs=candidates(native,rva) if zero else []
        addresses=[];needle=struct.pack('<Q',BASE+rva);cursor=0
        while (cursor:=native.image.find(needle,cursor))>=0:
            addresses.append(cursor);cursor+=1
        decoded=struct.unpack_from('<I',native.image,rva)[0]
        settings.append(dict(rva=f'{rva:08X}',section=section,source_file_offset=at,raw_PE_bits=f'{bits:08X}',
            source_loader_initial_bits='00000000' if zero else None,
            source_loader_initial_value=0 if zero else None,PE_loader_zero_fill=zero,
            decoded_image_bits=f'{decoded:08X}',decoded_image_value=struct.unpack('<f',struct.pack('<I',decoded))[0],
            decoded_image_value_is_not_asserted_initial_default=not zero,
            raw_section_payload_is_packed=not zero and bits!=decoded,
            current_text_RIP_candidates=refs,absolute_pointer_occurrences=addresses,
            initial_value_only=True,untracked_indirect_writes_not_excluded=True))
    assert [x['source_loader_initial_bits']for x in settings]==['00000000']*3+[None]*3
    assert [x['decoded_image_bits']for x in settings[3:]]==['3D086595','3CA3D70A','3F800000']
    return dict(source=pin(path),settings=settings,
        persistent_captures=[dict(value='3468DA0',guard='3468DA4',callsite='7C595F',input='first admitted row12.y'),
                             dict(value='3468DAC',guard='3468DB0',callsite='7C5996',input='first admitted row12.y')],
        mutable_source_state_required=True,not_a_snapshot_BSS_default=True)

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    if a.out.exists():raise FileExistsError('Fresh evidence directory required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex();schema=CurrentSchemaIndex(n)
    paths={
        'wrapper':FF/'wrappers/80A5AD9E.bin','sequence':FF/'raw/80C357D6.bin','graph':FF/'raw/80C357D9.bin',
        'component':_project_path(Path('E:/A2/solar_grenade_owned_child_meshes_20261013_run1/raw/80C3576D.bin')),
        'accessor':NEXT/'raw/80C3A792.bin'}
    blobs={k:p.read_bytes()for k,p in paths.items()};seq=blobs['sequence'];wrapper=blobs['wrapper'];owner=blobs['component']
    nodes=sequence_nodes(seq);works=[]
    for index,offset,tag,parent in [(11,25000,'80A5AD70',9),(13,26088,'80A5AD78',10)]:
        w=next(x for x in nodes if x['group']=='work'and x['index']==index)
        assert w['offset']==offset and seq[offset+28]==23
        assert struct.unpack_from('<I',seq,offset+0x28)[0]==int(tag,16)
        assert struct.unpack_from('<I',seq,offset+8)[0]==32 and struct.unpack_from('<2f',seq,offset+20)==(5,5)
        curves=[]
        for at in [offset+0x30,offset+0x78,offset+0xC0]:
            c=decode_scalar_curve(seq,at,'latest',input_name='source_work_clock')
            assert c['bytecode']==[0x42,0,0x4C,0]and c['constants']==[[1,1,1,1]]
            curves.append(c)
        d=OWNED/'raw'/(tag+'.bin');b=d.read_bytes()
        assert len(b)==80 and struct.unpack_from('<2I',b,0x2c)==(0x80C3A779,0x80C3A779)
        assert struct.unpack_from('<I',b,0x44)[0]==0x80C381D6
        works.append(dict(node=w,parent_group=parent,source_definition=pin(d),definition_raw=b.hex(),
            work_flags=32,attachment_selector=seq[offset+0x24],duration_range=[5,5],
            weight_and_two_envelope_curves=curves,definition_parameters=[f'{x:08X}'for x in struct.unpack_from('<2I',b,0x40)],
            inner_radius=struct.unpack_from('<f',b,0x10)[0],falloff_width=struct.unpack_from('<f',b,0x14)[0]))
    group=14528;assert seq[group+28]==6 and seq[group+31]==255
    low,high,index,key=struct.unpack_from('<ffII',seq,group+0x40);assert index==2 and key==0x414428AF
    body=resource(seq,16)[1];bound=array(seq,body+0x100,48)[2];interface=struct.unpack_from('<Q',seq,bound+8)[0]
    assert interface==45216 and struct.unpack_from('<I',seq,interface+0x20)[0]==key
    es=[struct.unpack_from('<IIQII',wrapper,1416+x)for x in [0,24]]
    assert es[0][:3]==(0x80C357D6,0x80809591,interface)and es[1][:3]==(0x80C357D9,0x808095CF,3040)
    provider=[struct.unpack_from('<IIQII',wrapper,2200+x)for x in [0,24]]
    assert provider[0][:3]==(0x80C357D9,0x808095B0,3600)and provider[1][:3]==(0x80C3576D,0x808098D2,3120)
    assert struct.unpack_from('<qII',owner,3120)==(-304,0x80C3A792,0)
    pair=owned_pair(owner,2816,'80C3576D',0x80802EA3,0x80802EA4)
    assert pair['configuration_offset']==592
    accessor=decode_interface_accessor(blobs['accessor'])
    assert [(e['owner_schema'],e['selector'])for e in accessor['entries']]==[('80802EA3',10)]
    identity=schema.schema('80802EA3');descriptors={x['descriptor']for x in identity['native_identities']}
    registration=next(x for x in registrations(n,0xFA4421,0xFA6168)if x['descriptor']in descriptors)
    assert registration['methods'][10]['callback']=='0x140b80960'
    lifetime=decode_scalar_curve(owner,2968+16,'latest',input_names=['source_wallclock','8FB45D39','42771EB3'])
    assert lifetime['bytecode']==[66,0,74,2,66,1,74,1,1,21,76,0]
    bindings=[]
    for at in array(owner,2968+0x40,40):bindings.append(dict(offset=at,raw=owner[at:at+40].hex(),key=f'{struct.unpack_from("<I",owner,at+32)[0]:08X}'))
    assert [x['key']for x in bindings]==['8FB45D39','42771EB3']
    assert owner[592+0xb1]==1 and owner[2816+0x90]==0
    parameter={tag:parameters(tag)for tag in ['80A5AD6F','80C381D6','80C381D7']}
    assert parameter['80C381D6']['arrays']['defaults']['values'][12]==[.25,1,0,1]
    assert parameter['80C381D6']['AST']['outputs']=={}
    current=[]
    for rva in [0x769C50,0x76D550,0x76DD80,0x76D920,0x76E860,0x76C6C0,0x1646F80,0x10ED660,0x10EF890,
                0xB80960,0xB80E30,0xB80A80,0xB80780,0xB80860,0xB80BB0,0xB80D30,0x1649AD0,
                0x19107B0,0xF42810,0x76A430,0x18F74F0,0x7796D0,0x77B1D0,0x7BC670,0x7C54D0,
                0x7C39E0,0x7BE090,0x7C5B30,0x7C35E0,0x7BF2D0,0x7C26D0,0x775660,0x18F8130,0x775F20]:
        p=a.out/'native'/f'{rva:08X}.asm';n.dump(rva,p);current.append(pin(p))
    for rva,end in [(0xB809A0,0xB809AA),(0x10D2220,0x10D2257),(0x10D22E0,0x10D2323),(0x52742D,0x527487),
                    (0x18F7970,0x18F7A5A),(0x52D570,0x52D5C1),(0x4441B1,0x4441F9)]:
        ins=list(n.md.disasm(n.image[rva:end],BASE+rva))
        assert ins[-1].address+ins[-1].size==BASE+end
        p=a.out/'native'/f'{rva:08X}_bounded.asm';p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n',encoding='utf8');current.append(pin(p))
    checks=[]
    for rva,expected in {
        0xB80970:'add rcx, 0xa0',0xB80977:'call 0x1410d2220',0xB80986:'movzx eax, byte ptr [rdi + 0xb1]',
        0xB80E40:'add rcx, 0x20',0xB80E44:'call 0x141649ad0',0xB80EEC:'mov qword ptr [rbx + 0xa0], rax',
        0xB80B63:'cmp rax, rcx',0xB80B66:'cmova rax, rcx',0xB80B6D:'mov qword ptr [rbx + 0xa0], rcx',
        0x76CA5E:'mulss xmm6, dword ptr [rax]',0x76AA52:'mulss xmm6, dword ptr [rsp + 0x60]',
        0x76A95E:'mov qword ptr [rbp + 0x44b0], rax',0x527468:'call 0x140f42810',
        0x77B268:'comiss xmm0, xmm1',0x77B27D:'mulss xmm0, dword ptr [r8 + r10 + 0x350]',
        0x7BCB3A:'call 0x1407c54d0',0x7C55F0:'mov edx, 0x14c',0x7C571F:'mov edx, 0x14c',
        0x7C58BA:'mov edx, 0x14d',0x7C3A42:'mov edx, 0x131',0x7BE387:'add edx, 0x168',
        0x76C89E:'mov byte ptr [rdi + 0x18], al',0x76C8B0:'mov byte ptr [rdi + 0x19], al',
        0x76ABBE:'call 0x1418f7970',0x76ABCD:'call 0x140775f20',0x76ABDB:'mov byte ptr [r14 + 0x14], al',
        0x779708:'call 0x140775660',0x779742:'jl 0x140779816',0x7797AE:'divss xmm2, xmm3',
        0x18F8186:'call 0x14052d570',0x18F819E:'seta al',0x4441B8:'mulps xmm0, xmmword ptr [r14]',
        0x4441E8:'addps xmm15, xmm0',
    }.items():
        i=next(n.md.disasm(n.image[rva:rva+15],BASE+rva));actual=i.mnemonic+' '+i.op_str
        assert actual==expected,(hex(rva),actual);checks.append(dict(rva=f'{rva:08X}',instruction=actual,bytes=i.bytes.hex()))
    assert struct.unpack_from('<I',n.image,0x5277DC+92*4)[0]==0x52742D
    materials=[]
    assert json.loads((MATERIALS/'source_freeze_materials.json').read_text())['before_after_frozen']
    raw_materials=json.loads((MATERIALS/'materials/materials.json').read_text())
    assert {x['material']for x in raw_materials}=={'80C0D448','80C0D44B','80C0D3F5','80C0D4A3'}
    for m in raw_materials:
        stages={}
        for name,stage in m['stages'].items():
            p=MATERIALS/'materials'/f'{m["material"]}_{name}'
            asm=disassemble(p.with_suffix('.bin').read_bytes());shader,abi=lower(asm,name,p.with_suffix('.hlsl').read_text())
            dest=a.out/'source_port'/'shaders'/p.name;dest.parent.mkdir(parents=True,exist_ok=True)
            dest.with_suffix('.asm').write_text(asm,encoding='utf8');dest.with_suffix('.glsl').write_text(shader,encoding='utf8')
            wrapperfile=dest.with_name(dest.name+'_unadmitted').with_suffix('.glsl');wrapperfile.write_text(source_canvas_wrapper(shader,abi,name),encoding='utf8')
            assert not stage['textures'],'New owned shader textures must be preserved completely'
            stages[name]=dict(original_dxbc=pin(p.with_suffix('.bin')),original_hlsl=pin(p.with_suffix('.hlsl')),
                original_assembly=pin(dest.with_suffix('.asm')),translated_body=pin(dest.with_suffix('.glsl')),
                unadmitted_wrapper=pin(wrapperfile),ABI=abi,source_constants=stage['cbuffer'],samplers=stage['samplers'],
                TFX=source_tfx(stage),compiled=False,executed=False)
        materials.append(dict(material=m['material'],stages=stages,render_states=m['render_states'],
            state_selection=state_selection(m['render_states']['raw'])))
    graph=component(blobs['graph'],'80C357D9');getter=graph['channels']['414428AF']
    settings=executable_initial_settings(n)
    assert struct.unpack_from('<I',n.image,0x21D9858)[0]==0x3F7FF972
    report=dict(schema=1,item=2216698406,tool=pin(__file__),source_version='245048.26.10.05.2202.v500_live.main',
        native_image=pin(n.path),sources={k:pin(v)for k,v in paths.items()},works=works,parameters=parameter,
        group4=dict(offset=group,minimum=low,maximum_exclusive=high,bound_index=index,bound_row=bound,
            sequence_interface=interface,binding_offset=1416,binding=es,source_initial_value=list(struct.unpack_from('<4f',blobs['graph'],getter['offset']+0x40)),
            initial_is_not_runtime_default=True,native='10ED290 kind6 ->1647370 minimum<=value.x<maximum'),
        remaining_life_provider=dict(wrapper_binding_offset=2200,binding=provider,interface_offset=3120,owner_pair=pair,
            source_accessor=accessor,current_schema=identity,current_registration=registration,source_activeB1=1,
            getter='B80960 broadcasts10D2220(A0) and returnsB1; active status is handled by original graph dispatcher',
            initializer='B80E30 ->1649AD0 instance20 ->source8630@2968 ->10D22E0 ->A0',
            source_expression=lifetime,source_bindings=bindings,formula='2*42771EB3 + (3.5 + 8FB45D39)',
            tick='B80A80: ifB3 check destruction sequence; ifB1 subtract minUnsigned(delta,A0); zero invokesB80BB0',
            destruction='B80BB0 authority799720 ->B3=1 ->B809B0 original sequence; absent/completed ->B80D30 ->637680 or63C100 actor removal',
            inputs_receipt=pin(EV/'solar_grenade_ad9e_inputs_closure_run2/receipt.json')),
        tfx_object_channel=dict(opcode92=0x52742D,source='76C6C0 ->19107B0 copies graph value vector and name into record50;76A95E setsTFXcontext44B0;527468 ->F42810 finds414428AF',
            not_a_material_constant=True,not_a_forever_false_predicate=True),
        original_lifecycle=dict(start='769C50 attachment2 admission772D70 ->76DD80 createpool297C2B0, work duration5',
            work_weights='constant1 9205 and both9204 envelope curves;1646F80 consumes native work time',
            end='76E860 frees pool instance, decrements sequence384',update='76D920 pool age1C and deadline8',
            aggregation='76A430 computes parameterRow0.y*x*z*cylinder, clamps, appliesworkweightifw>.5, instance18 and originalview/scenegates;7796D0 weights/ordersrecords;77B1D0 chooses first row12.x>0',
            common_pipeline=pin(EV/'solar_grenade_screen_effect_closure_run4/report.json')),
        colour_pipeline=dict(row12=[.25,1,0,1],radial_row12_z_zero=True,
            records='77B1D0 output20=row12.x*aggregateWeight,24=row12.y,28=clamp(age/duration),2C/30=LUTresources;0/10=projected positions',
            dispatch='7BC742 ->77B1D0; positive20 ->7BCB3A ->7C54D0',
            passes=[dict(pipeline=0x14C,material='80C0D448',input='first blurred scene target7BC936',output='colourtarget2976060',scope38texture0='input',scope38vector12='projectedXY,depthSign,strength/9',scope38vector13='3468D9C,firstCapturedRow12y,3468DB4,29764D8'),
                    dict(pipeline=0x14C,material='80C0D448',input='previouscolourtarget',output='2976158 radial_blur_bloom_temp',scope38texture0='input',scope38vector12='projectedXY,depthSign,1/9',scope38vector13='3468DA8,secondCapturedRow12y,29764D4,29764DC'),
                    dict(pipeline=0x14D,material='80C0D44B',input='2976158',output='colourtarget2976060',scope38texture0='input',scope38texture1='C3A779',scope38texture2='C3A779',scope38vector12='projectedXY,depthSign,1-clamp((-clipZ+1)*.5)',scope38vector13='clamp(age/duration),0,0,0')],
            persistent_capture='7C595F/7C5996 initialize two separate static values fromfirst admittedrecord row12.y; preserve lifetime',
            composite='ifglobal29760B0 and bloomtarget:7BE090 chooses169 withcolourtarget; otherwise7BD04D->7C39E0 pipeline131 under original blendmode82',
            composite_materials={'131':'80C0D3F5','169':'80C0D4A3'},
            LUT_source=pin(_project_path(Path('E:/A2/solar_grenade_lut_20261013_run2/receipt.json'))),
            settings_defaults_not_taken_from_BSS=True,original_settings=settings),
        aggregation=dict(source='76C6C0 exports ->76A430 appends96byte rows ->7796D0 ->775660/18F8130 ->77B1D0',
            authored_case=dict(priority=1,parameter_mode=0,record14=False,
                category='2 when original sequence owner handle is valid; otherwise3',
                category_source='export18 copies pool15=0; export19 is pool20!=-1; 18F7970 definitionC=FF,radius2+falloff3>0,duration5>0',
                mode_source='775F20: no definition3C or28 and381D6 first3 evaluated rows are not identity',
                weights='same record14/category/priority group: each weight *= max(group weights)/sum(group weights), reverse float32 accumulation'),
            sorting='<=8 selection sort max-to-end; >8 middle-to-first pivot and original two cursor partition; equal rows are not stable',
            comparator=['record14 true before false','signed category ascending','signed priority ascending',
                        'source age ascending; unordered/ties proceed','unsigned resolved resource address52D570 ascending'],
            resource_order_is_explicit_bridge=True,source_hash_not_substituted_for_pool_order=True,
            remaining_priority_branch='true record14 and category<2: category1 max/sum scaled by remaining; max>=0x3F7FF972 clears all lower rows; otherwise remaining*=1-max; other category sums all remaining weights and divides when sum>=1',
            merge='reverse adjacent equal record14/category/priority and same32bit original resource handle: earlier+=later; later=0',
            compact='retain positive weight rows in source sorted order',
            translated=True,executed=False),materials=materials,native_functions=current,checks=checks,
        source_Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarAd9eScreen.java')),
        unresolved_original_logic=['Upstream42771EB3 provider to A7BD actual creation remains with gameplay owner'],
        required_scene_bridge=['original actor transform,view/projection,frame time,authority,render-target format/dimensions/settings',
            'original scene textures and commonpostprocess pipeline inputs','original resource handle identity/order and other active scene screenwork records',
            'mutable renderer settings including first-call captures; source loader initial values are retained separately'],
        source_only=True,source_expressions_evaluated=False,shader_compiled=False,native_VM_run=False,GL_MC_run=False,individual_effect_test_run=False,registered=False,whole_skill_test_allowed=False)
    save(a.out/'report.json',report);print(json.dumps(dict(report=pin(a.out/'report.json'),materials=len(materials),stages=sum(len(x['stages'])for x in materials))))

if __name__=='__main__':main()
