"""Stage the one grenade's converted source for MC; no compilation or effects.

Source catalog construction is an adapter concern. It does not import entire
package/global libraries, infer cast reachability or admit a renderer.
"""
import argparse
import copy
import hashlib
import re
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from solar_particle_dxbc_source import source_canvas_wrapper

FULL = base.EV / 'solar_grenade_full_source_closure_run1'


def normalize_register_abi(original):
    """Close resource types from actual readers, including sample-only stages."""
    abi=copy.deepcopy(original)
    dimensions=dict(abi.get('resource_dimensions',{}))
    def dimension(register,value):
        prior=dimensions.setdefault(register,value)
        if prior!=value:raise ValueError('Conflicting actual source resource readers: '+register)
    for row in abi['texture_sampler_pairs'].values():dimension(row['texture'],row['dimension'])
    for register,row in abi['loads'].items():
        if isinstance(row,dict):dimension(register,row['dimension'])
    for instruction in abi['original_instructions']:
        match=re.match(r'ld_indexable\((texture2d|texture3d|buffer)\)',instruction['opcode'])
        if not match:continue
        value={'texture2d':'2D','texture3d':'3D','buffer':'Buffer'}[match.group(1)]
        registers=[re.match(r'(t[0-9]+)(?:\.|$)',operand) for operand in instruction['operands']]
        for register in registers:
            if register:dimension(register.group(1),value)
    for register,kind in list(abi['loads'].items()):
        if isinstance(kind,dict):continue
        if register not in dimensions:raise ValueError('Legacy Load lacks an actual dimension reader: '+register)
        if kind!=abi['resources'][register]:raise ValueError('Legacy Load scalar declaration differs')
        abi['loads'][register]=dict(type=kind,dimension=dimensions[register])
    if set(abi['resources'])-dimensions.keys():raise ValueError('Legacy ABI resource lacks an actual reader')
    abi['resource_dimensions']=dimensions
    return abi


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--resource-run',default='source_run11');a=p.parse_args()
    if not re.fullmatch(r'source_run[0-9]+',a.resource_run):raise ValueError('Lowercase source resource directory required')
    RESOURCE='native_skills/solar_full/'+a.resource_run+'/'
    destination=base.ROOT/'src/main/resources/assets/destiny2mod'/RESOURCE
    if a.out.exists() or destination.exists():raise FileExistsError('Fresh source staging and receipt required')
    a.out.mkdir(parents=True);destination.mkdir(parents=True);files={};contracts=[]
    def store(name,data):
        # Minecraft ResourceLocation paths are case-sensitive and lowercase.
        # Keep authored tag keys intact; normalize only the host file address.
        name=name.lower()
        if not re.fullmatch(r'[a-z0-9/._-]+',name) or '..' in Path(name).parts:
            raise ValueError('Invalid Minecraft source resource path: '+name)
        data=data.encode('utf8')if isinstance(data,str)else data
        path=destination/name;path.parent.mkdir(parents=True,exist_ok=True);path.write_bytes(data)
        row=dict(resource='destiny2mod:'+RESOURCE+name,bytes=len(data),sha256=hashlib.sha256(data).hexdigest())
        files[name]=row;return row
    def pinned(ref):
        data=base.raw(ref['path'])
        if len(data)!=ref['bytes']or hashlib.sha256(data).hexdigest()!=ref['sha256']:raise ValueError('Source pin differs: '+ref['path'])
        return data
    def read(path):
        contracts.append(base.ref(path));return base.read(path)
    bits={}
    for path in [Path('E:/A2/solar_grenade_original_material_bits_20261013_run2/original_material_static_bits.json'),
                 Path('E:/A2/solar_grenade_dynamic_particle_material_bits_20261014_run1/original_material_static_bits.json'),
                 Path('E:/A2/solar_grenade_screen34_38_material_bits_20261014_run1/original_material_static_bits.json'),
                 Path('E:/A2/solar_grenade_feedback_colour_material_bits_20261014_run1/original_material_static_bits.json'),
                 Path('E:/A2/solar_grenade_lowres_group1_material_bits_20261014_run1/original_material_static_bits.json')]:
        for row in read(path):bits[(row['material'],row['stage'])]=row
    stages={};origin_reports={}
    for row in read(FULL/'renderer_device_wrappers_run1/report.json')['stages']:
        key=(row['material'],row['stage'])
        origin=row['source_contract']['path']
        if origin not in origin_reports:origin_reports[origin]=read(Path(origin))
        original=next(r for r in origin_reports[origin]['rows']if r['material']==row['material']and r.get('stage',row['stage'])==row['stage'])
        contract=original.get('source_material_contract',{})
        metadata=dict(render_states=original.get('source_material',{}).get('render_states',contract.get('source_render_states')),
            original_state_selectors=original.get('original_state_selectors',contract.get('original_state_selectors')))
        stages[key]=dict(material=row['material'],stage=row['stage'],material_stage=row['original_material_stage'],
            TFX=row['original_TFX'],ABI=row['actual_stage_register_ABI'],wrapper=row['source_canvas_wrapper'],
            body=row['source_body'],source_DXBC=row['original_DXBC'],metadata=metadata)
    for name in ['light_grid_resolve_DXBC_source_run2','dynamic_particle_compute_source_run1','dynamic_particle_raster_source_run1','screen34_38_raster_source_run2','feedback_colour_raster_source_run2','lowres_group1_raster_source_run1']:
        for row in read(FULL/name/'report.json')['rows']:
            if not row['converted']:raise ValueError('Failed stage cannot be staged')
            stage=row.get('stage','Compute');key=(row['material'],stage)
            material=row['source_material'];metadata=dict(render_states=material.get('render_states'),original_state_selectors=row.get('original_state_selectors'))
            material_stage=material['stages'][stage]if stage!='Compute'else material
            stages[key]=dict(material=row['material'],stage=stage,material_stage=material_stage,
                TFX=row['source_TFX'],ABI=row['ABI'],wrapper=row.get('source_canvas_wrapper'),
                body=row['translated_body'],source_DXBC=row['source_DXBC'],metadata=metadata)
    screen_reports=[base.EV/'solar_grenade_screen_effect_closure_run4/report.json',Path('E:/A2/solar_ad9e_screen_closure_20261013_run3/report.json')]
    for report in screen_reports:
        data=read(report)
        material_path=data.get('source_materials',{}).get('path')
        if material_path is None:material_path='E:/A2/solar_grenade_child_screen_materials_20261013_run1/materials/materials.json'
        originals={r['material']:r for r in read(Path(material_path))}
        for material in data.get('full_shader_ports',data.get('materials',[])):
            tag=material['material']
            for stage,row in material['stages'].items():
                stages[(tag,stage)]=dict(material=tag,stage=stage,material_stage=originals[tag]['stages'][stage],
                    TFX=row.get('parameter_AST',row.get('TFX')),ABI=row['ABI'],wrapper=row['unadmitted_wrapper'],
                    body=row['translated_body'],source_DXBC=row.get('original_dxbc',row.get('original',{}).get('.bin')),
                    metadata=dict(render_states=material['render_states'],original_state_selectors=material['state_selection']))
    views=read(Path('E:/A2/solar_grenade_compute_texture_views_20261014_run3/receipt.json'))
    view_by_tag={r['tag']:r for r in views['rows']}
    # An earlier four-output inventory incorrectly selected category19. The
    # owned CPU category/group bytes actually select category7/group1. These
    # six category19-only helpers have no owned particle/material consumer.
    # Keep their old research snapshots, but exclude them from the live catalog.
    unowned_category19={'80C0D192','80C0D195','80C0D198','80C0D1A3','80C0D3F8','80C0D365'}
    excluded_stages=[]
    for key in list(stages):
        if key[0]in unowned_category19:
            excluded_stages.append(dict(material=key[0],stage=key[1],reason='Unowned category19 helper; actual owned four-output path is category7/group1'))
            del stages[key]
    output=[]
    for key,row in sorted(stages.items()):
        row['ABI']=normalize_register_abi(row['ABI'])
        body=pinned(row['body']).decode('utf8');wrapper=pinned(row['wrapper'])if row['wrapper']else source_canvas_wrapper(body,row['ABI'],row['stage']).encode('utf8')
        source_bits=bits.get(key)
        # The two downstream global light programs have no extracted owned
        # material defaults. Keep their real JSON defaults and ABI explicitly;
        # actual material CB presence is a separate frame-adapter decision.
        mat=copy.deepcopy(row['material_stage'])
        if source_bits:mat['cbuffer_u32']=source_bits['cbuffer_u32']
        for texture in mat['textures']:
            if 'srgb'not in texture:
                actual=view_by_tag[texture['tag']];texture.update(srgb=actual['srgb'],dimension=actual['dimension'])
        output.append(dict(material=row['material'],stage=row['stage'],material_stage=mat,TFX=row['TFX'],ABI=row['ABI'],
            original_metadata=row['metadata'],source_DXBC=row['source_DXBC'],
            body_sha256=row['body']['sha256'],wrapper=store('shader/'+row['material']+'_'+row['stage'].lower()+'.glsl',wrapper),
            exact_material_bits_present=source_bits is not None))
    inventory=read(FULL/'dynamic_particle_closure_run1/merged_CPU_inventory.json')
    cpu={}
    for tag,row in inventory['programs'].items():
        if not row['decoded']:raise ValueError('All declared CPU programs must be decoded')
        cpu[tag]=dict(source=store('cpu/'+tag+'.bin',pinned(row['source'])),
            AST=store('cpu/'+tag+'.json',pinned(row['decoded_program'])))
    particles=[]
    queue=read(FULL/'recursive_dependency_queue_run21/report.json')
    for row in queue['particles']:
        particles.append(dict(tag=row['particle']if 'particle'in row else row['tag'],
            source=store('particle/'+(row['particle']if 'particle'in row else row['tag'])+'.bin',pinned(row['source'])),slots=row['slots']))
    parameters={}
    for row in read(FULL/'all_owned_parameters_run3/report.json')['rows']:
        if not row['decoded']:raise ValueError('Unconverted parameter cannot be staged')
        parameters[row['tag']]=store('parameter/'+row['tag']+'.json',pinned(row['AST']))
    for row in read(FULL/'type24_owned_parameters_run1/report.json')['rows']:
        parameters[row['tag']]=store('parameter/'+row['tag']+'.json',pinned(row['resource']))
    textures={}
    for texture_report in ['solar_grenade_native_texture_upload_20261014_run1','solar_grenade_screen38_texture_upload_20261014_run1',
                           'solar_grenade_missing_staged_texture_upload_20261014_run1']:
        for row in read(Path('E:/A2')/texture_report/'report.json')['rows']:
            entry=copy.deepcopy(row);entry['upload_payload']=store('texture/'+row['tag']+'.bin',pinned(row['upload_payload']));textures[row['tag']]=entry
    #A list of copied files alone cannot prove material dependencies complete.
    #Resolve every actual staged static-texture edge before publishing its pin.
    texture_consumers={}
    for row in output:
        for texture in row['material_stage']['textures']:
            texture_consumers.setdefault(texture['tag'],[]).append(row['material']+':'+row['stage'])
    missing_textures={tag:consumers for tag,consumers in texture_consumers.items() if tag not in textures}
    if missing_textures:raise ValueError('Staged material texture dependencies absent: '+str(missing_textures))
    models={};model_buffers={}
    for folder in ['solar_grenade_complete_model_buffers_20261013_run1','solar_grenade_child_complete_model_buffers_20261013_run1','solar_grenade_recursive_complete_model_buffers_20261013_run1']:
        source=read(Path('E:/A2')/folder/'complete_model_buffers.json')
        for row in source['buffers']:
            header=base.ref(row['header']);payload=base.ref(row['payload'])
            if header['sha256']!=row['header_sha256']or payload['sha256']!=row['payload_sha256']:raise ValueError('Frozen model buffer differs')
            model_buffers[row['tag']]=dict(stride=row['stride'],
                header=store('model/buffer/'+row['tag']+'_header.bin',pinned(header)),
                payload=store('model/buffer/'+row['tag']+'.bin',pinned(payload)))
        for row in source['models']:
            original=base.ref(row['original_model']);raw=pinned(original)
            if original['sha256']!=row['model_sha256']:raise ValueError('Frozen model header differs')
            model_output=copy.deepcopy(row);model_output['source']=store('model/'+row['model']+'.bin',raw)
            model_output.update(source_model_scale=list(struct.unpack_from('<4f',raw,80)),
                source_model_translation=list(struct.unpack_from('<4f',raw,96)),source_UV_transform=list(struct.unpack_from('<4f',raw,112)),
                transforms_applied=False,UV_flipped=False)
            import json
            models[row['model']]=store('model/'+row['model']+'.json',json.dumps(model_output,separators=(',',':'))+'\n')
    skeletons={}
    skeleton=read(FULL/'owned_skeleton_source_run1/report.json')
    skeletons[skeleton['tag']]=store('model/'+skeleton['tag']+'.json',json.dumps(skeleton,separators=(',',':'))+'\n')
    from stage_solar_grenade_light_compute import source_tfx
    globals_path=Path('E:/A2/solar_grenade_render_globals_20261013_run1/render_globals.json');globals=read(globals_path)
    scopes={}
    for scope in globals['scopes']:
        if scope['name']in ['frame','view','postprocess','player_centered_cascaded_grid','transparent','transparent_advanced']:
            scopes[scope['name']]=dict(source=scope,AST={stage:source_tfx(row)for stage,row in scope['stages'].items()})
    scene={}
    for key,value in dict(frameScopes=scopes,renderGlobals=globals,
            renderStates=read(base.EV/'solar_render_states_closure_run1/report.json'),
            sceneTargets=read(base.EV/'solar_scene_targets_closure_run1/report.json'),
            lightGridPipeline=read(FULL/'light_grid_pipeline_source_run3/report.json'),
            lightGridScope=read(FULL/'light_grid_scope_source_run1/report.json'),
            particleLowResolution=read(Path('E:/A2/solar_particle_t10_producer_20261014_run4/report.json')),
            particleOtherTargets=read(Path('E:/A2/solar_particle_other_pass_targets_20261014_run3/report.json')),
            modelEntities=dict(entities=read(FULL/'port_resources_run3/assets/destiny2mod/native_skills/vfx/solar_grenade_full_source/complete_models.json')['skeletons']),
            particleGeometry=read(FULL/'recursive_geometry_port_run3/report.json')).items():
        import json
        scene[key]=store('scene/'+key+'.json',json.dumps(value,ensure_ascii=False,separators=(',',':'))+'\n')
    catalog=dict(item=2216698406,format=1,stages=output,CPU=cpu,particles=particles,parameters=parameters,textures=textures,scene=scene,
        models=models,model_buffers=model_buffers,skeletons=skeletons,
        ownership='Declared or conditional grenade dependency, plus the concrete shared render passes used by those dependencies; shared resources are not exclusive Solar assets',
        excluded_unowned_stages=excluded_stages,
        source_only=True,runtime_admitted=False,whole_skill_test_allowed=False)
    import json
    catalog_ref=store('catalog.json',json.dumps(catalog,ensure_ascii=False,separators=(',',':'))+'\n')
    java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSourceAssetPins.java'
    java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n/** Staged source data only; no renderer registration. */\nfinal class NativeSolarSourceAssetPins {\n'
        +'    static final String CATALOG="'+catalog_ref['resource']+'";\n'
        +'    static final String SHA256="'+catalog_ref['sha256']+'";\n'
        +'    private NativeSolarSourceAssetPins() {}\n}\n',encoding='utf8')
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_contracts=contracts,
        catalog=catalog_ref,staged_resource_directory=str(destination),pins_java=base.ref(java),
        stages=len(output),materials=len({r['material']for r in output}),CPU=len(cpu),particles=len(particles),parameters=len(parameters),textures=len(textures),
        models=len(models),model_buffers=len(model_buffers),skeletons=len(skeletons),
        files=len(files),bytes=sum(r['bytes']for r in files.values()),excluded_unowned_stages=excluded_stages,
        static_texture_consumers=texture_consumers,missing_static_texture_dependencies=missing_textures,
        source_files_copied=True,resource_hashes_checked=True,shader_compiled=False,Java_compiled=False,
        source_formulas_evaluated=False,VM_run=False,GL_run=False,MC_run=False,registered=False,packaged=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(stages=len(output),materials=len({r['material']for r in output}),CPU=len(cpu),particles=len(particles),textures=len(textures),source_only=True))


if __name__=='__main__':main()
