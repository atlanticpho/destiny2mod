"""Explicit optional-visibility MC adapter over unchanged native color shaders.

Only scene t20.w/t21.x providers are disabled mathematically. This generates no
image and does not call any generated texture a native resource. Native source
texture, material arithmetic, mip/sampler/alpha/blend remain archived intact.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import json
import re
import sys

from export_solar_batch_materials import ROOT,EV,read,save,text,ref,data,copy,replace_calls


def occurrences(value,tag,path=''):
    if isinstance(value,dict):
        if any(v==tag for v in value.values() if isinstance(v,str)):yield path
        for key,child in value.items():yield from occurrences(child,tag,path+'/'+key)
    elif isinstance(value,list):
        for i,child in enumerate(value):yield from occurrences(child,tag,path+'/'+str(i))


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source',type=Path,default=EV/'solar_mc_adapters_prop_run1')
    parser.add_argument('--out',type=Path,default=EV/'solar_mc_scene_adapters_run1')
    parser.add_argument('--gpu-link',action='store_true')
    parser.add_argument('--prior-scene-stage',type=Path,help='Reuse unchanged successfully linked wrappers')
    args=parser.parse_args();out=args.out.resolve()
    if out.exists():raise ValueError('Never overwrite source/validation evidence')
    out.mkdir(parents=True)
    direct=read(EV/'solar_element_sources_run1/direct_particle_inputs.json');owners=read(EV/'solar_element_sources_run1/item_owned_inventory.json')
    prop_direct=read(EV/'solar_source_layers_run1/direct_particle_inputs.json');prop_owners=read(EV/'solar_source_layers_run1/owned_inventory.json')
    known={p['particle']for p in direct['particles']};direct['particles'].extend(p for p in prop_direct['particles']if p['particle']not in known)
    rows=[];ctx=None
    if args.gpu_link:
        sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')));import moderngl;ctx=moderngl.create_standalone_context(require=330)
    for entry in read(args.source/'index.json'):
        tag=entry['material'];adapter=read(entry['profile']['path']);original=read(adapter['source_publication_profile']['path']);ps=data(original['stages']['Pixel']['file']['path']).decode('utf8')
        zeroAlpha=bool(re.search(r'\bo0\.w\s*=\s*0;',ps));targets=[int(i) for i in re.findall(r'layout\(location=(\d+)\) out',ps)]
        if not zeroAlpha or targets!=[0] or not original['initial_blend_class']:continue
        # Do not silently take only target0 from native MRT or signed outputs.
        pairs=original['stages']['Pixel']['native_samplers_and_textures'];loads=original['stages']['Pixel']['texture_loads']
        external={p['source_texture'] for p in pairs if not p['texture']};unexpected=external-{'t20','t21'}
        if unexpected:continue
        if any(p['source_texture']!='t10' or 'integer texel x/y' not in p['interpretation'] for p in loads):continue
        if any(not p['native_sampler'] for p in pairs):continue
        if not entry['closed_programs']:continue
        disabled=[]
        def replace_visibility(match,call):
            sampler=call[0]
            source=re.match(r'P_(t\d+)_',sampler)
            if not source or source[1] not in ('t20','t21'):return match[0][:-1]+'('+','.join(call)+')'
            disabled.append(dict(texture=source[1],uniform=sampler,arguments=call[1:]))
            return ('NativeMcDisabledVisibility2D('+call[1]+')' if source[1]=='t20' else 'NativeMcDisabledVisibility3D('+call[1]+')')
        # Restrict the search to the replacement provider names; a retained
        # texture call would otherwise be selected forever by replace_calls.
        pattern=r'(textureLod|texture)(?=\(P_t(?:20|21)_)'
        changed=replace_calls(ps,pattern,replace_visibility)
        for name in sorted({d['uniform']for d in disabled}):changed=re.sub(r'^uniform sampler(?:2D|3D) '+re.escape(name)+r';\s*\n','',changed,flags=re.M)
        helpers='''// MC adaptation: optional screen/distance occlusion disabled explicitly.
// Values below are adapter provider values, never generated native textures.
vec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0.0,0.0,0.0,1.0);}
vec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0.0);}
'''
        changed=changed.replace('#version 330\n','#version 330\n'+helpers,1)
        folder=out/'materials'/tag;vertex=folder/('native_solar_'+tag.lower()+'.vsh');pixel=folder/('native_solar_'+tag.lower()+'.fsh')
        copy(_project_path(Path(original['stages']['Vertex']['file']['path'])),vertex);text(pixel,changed)
        particles=[p['particle']for p in direct['particles'] if p['raster_material']==tag and p['program']in entry['closed_programs']]
        ownerrows=[]
        for item in owners['items']:
            hits={particle:list(occurrences(item,particle))for particle in particles};hits={p:paths for p,paths in hits.items()if paths}
            if hits:ownerrows.append(dict(item_tag=item['item_tag'],inventory_hash=item['inventory_hash'],catalog_contexts=item['catalog_contexts'],particle_reference_paths=hits,native_selected_branch_verified=False))
        for skill in prop_owners['skills']:
            hits={particle:list(occurrences(skill,particle))for particle in particles};hits={p:paths for p,paths in hits.items()if paths}
            if hits:
                contract=skill['source_contract'];ownerrows.append(dict(item_tag=contract['item_hash'],inventory_hash=skill['inventory_hash'],catalog_contexts=contract['catalog_contexts'],
                    particle_reference_paths=hits,source_ownership_scope='original held-prop closure complement',native_selected_branch_verified=False))
        required=[]
        for stage,contract in adapter['stages'].items():
            for uniform,masks in contract['source_shader_cb_reads'].items():
                if uniform==contract['material_uniform']:continue
                required.append(dict(uniform=uniform,source_read_lanes=masks,full_array_rows=original['registerArrays'][uniform],missing_provider='error'))
        sampler_names=[p['uniform']for s in original['stages'].values()for p in s['native_samplers_and_textures']if p['source_texture']not in ('t20','t21')]+[p['uniform']for s in original['stages'].values()for p in s['texture_loads']]
        save(folder/('native_solar_'+tag.lower()+'.json'),dict(vertex=original['shader'],fragment=original['shader'],attributes=['Position','UV0'],samplers=[dict(name=n)for n in sampler_names],uniforms=[]))
        row=dict(material=tag,source_adapter=entry['profile'],source_publication_profile=adapter['source_publication_profile'],shader=original['shader'],registerArrays=original['registerArrays'],
            files=dict(Vertex=ref(vertex),Pixel=ref(pixel)),closed_cpu_programs=[r for r in adapter['cpu_material_parameter_closed']],source_particles=particles,source_owners=ownerrows,
            disabled_optional_visibility=disabled,original_shader_file=original['stages']['Pixel']['file'],native_source_texture_pairs=[p for p in pairs if p['texture']],
            native_render_states=original['render_states'],output_domain='native RGB with zero alpha; ONE/INV_SRC_ALPHA produces source additive RGB',
            external_uniform_arrays=required,MC_adapters=dict(Generic0_y='MC layer visibility 1, explicit source gate provider',Particle77='MC layer visibility 1',
                cb8_row7_rgb='MC scene ambient multiplier; explicit runtime vec3, no replacement native source color',cb13_row1_xw='MC exposure multipliers; explicit runtime floats, 1 disables exposure adjustment',
                t20_t21='optional MC occlusion disabled explicitly: original formula 1+t21.x*(t20.w-1) evaluates to1',
                t10_depth='real current MC depth buffer; original inverse linear-depth equation retained. Supply cb2[0].xy=(1/near,1/far-1/near) in matching source units; no constant depth texture' if loads else None),
            native_engine_input_layout_recovered=False,original_emitter_schedule_bound=False,native_selected_branch_verified=False,MC_event_binding='choose per source_owners catalog context; source ownership alone does not prove native phase',
            source_native_arithmetic_changed=False,external_scene_provider_adapter_changed=True,original_mips_preserved=True,production_admitted=False,MC_run=False,syntax_linked=False)
        prior_path=args.prior_scene_stage/'materials'/tag/'scene_adapter_profile.json' if args.prior_scene_stage else None
        prior=read(prior_path) if prior_path and prior_path.exists() else None
        if prior and prior['syntax_linked'] and prior['files']['Vertex']['sha256']==ref(vertex)['sha256'] and prior['files']['Pixel']['sha256']==ref(pixel)['sha256']:
            row['syntax_linked']=True;row['link_reused_from']=ref(prior_path)
        elif ctx:
            try:
                shader=ctx.program(vertex_shader=data(vertex).decode('utf8'),fragment_shader=changed);shader.release();row['syntax_linked']=True
            except Exception as exc:row['link_failure']=str(exc)
        save(folder/'scene_adapter_profile.json',row);rows.append(dict(material=tag,profile=ref(folder/'scene_adapter_profile.json'),particles=particles,programs=entry['closed_programs'],needs_real_MC_depth=bool(loads),syntax_linked=row['syntax_linked'],link_failure=row.get('link_failure'),production_admitted=False))
    save(out/'index.json',rows);receipt=dict(materials=len(rows),linked=sum(r['syntax_linked']for r in rows),needs_real_MC_depth=sum(r['needs_real_MC_depth']for r in rows),source=ref(args.source/'batch_receipt.json'),production_admitted=0,MC_run=False,tool=ref(__file__))
    save(out/'batch_receipt.json',receipt);copy(_project_path(Path(__file__)),out/_project_path(Path(__file__)).name);print(json.dumps(receipt))
    if ctx:ctx.release()


if __name__=='__main__':main()
