"""Stage all seven A77F-owned native layers without claiming a ground-field phase.

This is a source-only bundle. No renderer may load it as an admitted runtime
profile: unknown parent channels, native particle buffers and phase remain open.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import os
from pathlib import Path
import re
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import prepare_solar_grenade_field_owner as src
from publish_solar_grenade_mesh_layers import wrappers
from export_solar_mc_adapters import shader_reads,live_outputs
import solar_tfx_bindings as tfx
import source_projectile_ribbons as ribbons

def copy(source,target,expected=None):
    value=src.raw(source)
    if expected and src.hashlib.sha256(value).hexdigest()!=expected:raise ValueError('Source bytes changed: '+str(source))
    target=_project_path(Path(src.wp(target)));target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(value)

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,default=src.OUT/'source_bundle_run1')
    ap.add_argument('--source-stage',type=Path,default=src.OUT);ap.add_argument('--raw-inputs',type=Path,default=src.RAW)
    ap.add_argument('--wrapper',default='80A5A77F');ap.add_argument('--sequence',default='80C35721');ap.add_argument('--profile-name',default='solar_grenade_pending_candidates.json')
    args=ap.parse_args();out=args.out.resolve();source_stage=args.source_stage.resolve()
    if _project_path(Path(src.wp(out))).exists():raise FileExistsError('Fresh source-only candidate required')
    resources=out/'resources/assets/destiny2mod';direct=src.read(source_stage/'direct_particle_inputs.json');owner=src.read(source_stage/'item_owned_inventory.json')
    profile=dict(schema=1,kind='unadmitted_source_only_particle_bundle',source_version=direct['source_version'],materials=[],programs=[],bindings=[],
        source_wrapper=args.wrapper,source_sequence=args.sequence,source_inventory_hash=2216698406,native_field_phase_verified=False,
        production_admitted=False,native_dispatch_verified=False,ground_field_assignment=False,
        warning='An exact direct-pattern source reference does not establish a live phase. Work duration alone is not ground-field evidence.')
    summaries=[];textures=set()
    for particle in direct['particles']:
        tag=particle['raster_material'];program=particle['program'];folder=source_stage/f'material_stage_run1/materials/{tag}';material=src.read(folder/'material.json')
        decoded=src.read(source_stage/f'cpu/{program}/decoded.json');shader='native_solar_pending_'+tag.lower();stages={};arrays={};samplers=[];texture_bindings=[]
        for stage,st in material['stages'].items():
            code=src.raw(folder/(stage+'.glsl')).decode('utf8');wrapped,input_rows=wrappers(code,st['abi'],stage)
            if stage=='Vertex'and decoded['geometry_mode']==0:
                wrapped=wrapped.replace('uint(gl_VertexID)','uint(Position.x)').replace('in vec3 NativeNormal;\n','')
            suffix='.vsh'if stage=='Vertex'else'.fsh';path=resources/f'shaders/core/{shader}{suffix}'
            p=_project_path(Path(src.wp(path)));p.parent.mkdir(parents=True,exist_ok=True);p.write_text(wrapped,encoding='utf8',newline='\n')
            arrays.update({b['uniform']:b['rows']for b in st['abi']['cbuffers']})
            if input_rows:arrays['V_inputs']=input_rows
            decoded_tfx=tfx.decode(st['original_material_stage'])
            if decoded_tfx['status']!='decoded':raise ValueError('Unexpected unconverted TFX: '+tag+'/'+stage)
            reads=shader_reads(wrapped);outputs,required=live_outputs(dict(st['original_material_stage'],stage_name=stage),decoded_tfx,reads)
            stages[stage]=dict(material_uniform=('V'if stage=='Vertex'else'P')+'_cb0',source_static_rows=st['original_material_stage']['cbuffer'],
                live_tfx_outputs=outputs,required_inputs=required,source_shader_cb_reads=reads,resource_bindings=decoded_tfx['bindings'],
                texture_loads=st['abi']['texture_loads'],original_dxbc=st['original_dxbc'],original_hlsl=st['original_hlsl'],
                original_shader_body_retained=True)
            for pair in st['abi']['texture_sampler_pairs']:
                slot=int(re.search(r'\d+',pair['source_texture'])[0]);samplers.append(dict(name=pair['uniform']))
                match=[tx for tx in st['texture_inputs']if tx['slot']==slot]
                binding=next(b for b in decoded_tfx['bindings']if b['kind']=='sampler'and b['encoded_target']&31==int(re.search(r'\d+',pair['source_sampler'])[0]))
                source_sampler=next(s for s in st['original_material_stage']['samplers']if s['index']==binding['expression']['index'])
                record=dict(uniform=pair['uniform'],source_texture=pair['source_texture'],native_sampler=source_sampler,source_external=not bool(match))
                if match:
                    tx=match[0];mips=[]
                    for mip in tx['mips']:
                        name=f"native_skills/vfx/solar_pending/{tx['tag'].lower()}_{tx['native_full_byte_sha256'][:12]}_m{mip['mip']}"
                        copy(mip['source']['path'],resources/f'textures/{name}.png',mip['source']['sha256']);textures.add(name)
                        mips.append(dict(texture='destiny2mod:'+name,width=mip['width'],height=mip['height'],source_png_sha256=mip['sha256']))
                    record['source']=dict(texture=mips[0]['texture'],mips=mips,srgb=tx['srgb'],wrap=[source_sampler['address_u']==1,source_sampler['address_v']==1],
                        lod=[source_sampler['mip_bias'],source_sampler['min_lod'],min(source_sampler['max_lod'],len(mips)-1),source_sampler['max_anisotropy']])
                texture_bindings.append(record)
            samplers.extend(dict(name=load['uniform'])for load in st['abi']['texture_loads'])
            for kind in ['original_dxbc','original_hlsl']:copy(st[kind]['path'],out/f'source/materials/{tag}'/_project_path(Path(st[kind]['path'])).name,st[kind]['sha256'])
            copy(folder/(stage+'.glsl'),out/f'source/materials/{tag}/{stage}.glsl')
        src.save(resources/f'shaders/core/{shader}.json',dict(vertex='destiny2mod:'+shader,fragment='destiny2mod:'+shader,
            attributes=['Position','UV0']+(['NativeNormal']if decoded['geometry_mode']==1 else[]),samplers=samplers,uniforms=[]))
        program_path=resources/f'native_skills/vfx/solar_pending/{program.lower()}_source_program.json'
        src.save(program_path,dict(schema=1,kind='decoded_source_particle_program',program=program,decoded_program=decoded,source=src.ref(args.raw_inputs/(program+'.bin')),
            runtime_live_AST_closed=False,phase_assignment=None,unknown_inputs=src.cpu.source_unbound_table(decoded)))
        profile['programs'].append(dict(tag=program,resource='destiny2mod:'+program_path.relative_to(resources).as_posix(),sha256=src.ref(program_path)['sha256'],
            kind='decoded_source_particle_program',runtime_admitted=False))
        item=dict(tag=tag,shader='destiny2mod:'+shader,output='unadmitted_original_PS',register_arrays=arrays,adapter_profile=dict(stages=stages),textures=texture_bindings,
            source_geometry_mode=decoded['geometry_mode'],source_native_outputs=material['native_outputs'],original_render_states=material['original_render_states'],
            original_pixel_dxbc_sha256=material['stages']['Pixel']['original_dxbc']['sha256'],source_particle=particle,
            source_geometry_description='Native mesh'if decoded['geometry_mode']==1 else('Original source buffer ribbon'if decoded['geometry_mode']in [2,4]else'Native quad'),
            production_admitted=False,requires_source_scene_inputs=material['external_pixel_texture_slots'])
        if decoded['geometry_mode']in [2,4]:
            pair=tuple(material['stages'][stage]['original_dxbc']['sha256']for stage in ['Pixel','Vertex'])
            item['existing_projectile_ribbon_family_exact_match']=ribbons.find(pair)
            item['source_buffer_blocker']='Original VS reads V_t2_load records including adjacent segments; no substitute zero buffer or generic quad generated'
        if decoded['geometry_mode']==1 and args.wrapper=='80A5A77F':
            mesh_profile=src.read(_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_skills/vfx/solar_grenade_mesh_profiles.json'))
            item['source_mesh_descriptor']=mesh_profile['materials'][0]['geometry']
            item['source_mesh_identity']='Same original05F7E3C7773B0000 ->80D8A118 ->80D8A117; per-particle raster override is retained'
        if decoded['geometry_mode']==1 and args.wrapper!='80A5A77F':
            import struct
            pb=src.raw(args.raw_inputs/(particle['particle']+'.bin'))
            item['source_model_hash64']=f'{struct.unpack_from("<Q",pb,40)[0]:016X}'
            item['source_mesh_export_missing']=True
        existing=next((m for m in profile['materials']if m['tag']==tag),None)
        if existing is None:
            item['source_particles']=[particle['particle']];profile['materials'].append(item)
        else:existing['source_particles'].append(particle['particle'])
        summaries.append(dict(particle=particle['particle'],program=program,material=tag,geometry_mode=decoded['geometry_mode'],source_work_duration_seconds=particle['source_work']['configured_duration'],
            original_outputs=material['native_outputs']['targets'],original_alpha_zero=bool(material['native_outputs']['zero_alpha_registers']),unknown_CPU_inputs=src.cpu.source_unbound_table(decoded)))
        copy(args.raw_inputs/(program+'.bin'),out/f'source/programs/{program}.bin',decoded['source_sha256'])
        copy(args.raw_inputs/(particle['particle']+'.bin'),out/f'source/particles/{particle["particle"]}.bin',particle['source']['sha256'])
    channel_refs={name:src.ref(source_stage/name)for name in ['source_object_channels.json','parent_object_channels.json']if _project_path(Path(src.wp(source_stage/name))).exists()}
    profile['source_channel_evidence']=channel_refs;profile['source_owner']=src.ref(source_stage/'item_owned_inventory.json')
    profile_path=resources/'native_skills/vfx'/args.profile_name;src.save(profile_path,profile)
    files=[dict(path='src/main/resources/assets/destiny2mod/'+p.relative_to(_project_path(Path(src.wp(resources)))).as_posix(),sha256=src.ref(p)['sha256'],bytes=p.stat().st_size)
        for p in sorted(_project_path(Path(src.wp(resources))).rglob('*'))if p.is_file()]
    receipt=dict(schema=1,tool=src.ref(__file__),source_owner=src.ref(source_stage/'item_owned_inventory.json'),materials=len(profile['materials']),programs=len(profile['programs']),bindings=0,
        resources=len(files),files=files,source_native_mips=len(textures),generated_textures=0,source_PS_VS_body_preserved=True,
        summaries=summaries,source_channel_evidence=channel_refs,source_phase_verified=False,production_admitted=False,production_modified=False,GPU_run=False,MC_run=False,Gradle_run=False)
    src.save(out/'receipt.json',receipt)
    print(json.dumps(dict(receipt=str(out/'receipt.json'),materials=len(profile['materials']),programs=len(profile['programs']),bindings=0,resources=len(files),source_mips=len(textures))))
if __name__=='__main__':main()
