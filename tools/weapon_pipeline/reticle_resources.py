"""Reticle surfaces and shared texture references; HUD bindings require evidence."""
import argparse
import copy
from pathlib import Path
from source_motion import read,write,sha
from shared_textures import import_texture,install_references
from reticle_material import compile_material
from reticle_preview import write_preview
from reticle_geometry import geometry


def convert(source_manifest,output,shared_root,*,damage_channel=None):
    manifest=read(source_manifest)
    if manifest.get('schema')!=1 or manifest.get('ownership')!='inventory -> entity -> mesh Reticle range -> material stage/texture slot':
        raise ValueError('Unsupported reticle ownership contract')
    surfaces=[];references=[]
    for source in manifest['parts']:
        if source['render_stage']!='Reticle':raise ValueError('Non-reticle part in source reticle ranges')
        surface={k:copy.deepcopy(v) for k,v in source.items() if k!='textures'};surface['textures']=[]
        # Older extraction manifests omitted sampler descriptors. Read the
        # independently extracted same shader only after checking its digest.
        material_folder=Path(source_manifest).parent.parent/'reticle_materials/materials'
        material_list=material_folder/'materials.json'
        if material_list.exists():
            rows=read(material_list);rows=rows if isinstance(rows,list) else [rows]
            for row in rows:
                if row['material']!=surface['material']:continue
                for stage,inputs in surface['material_inputs'].items():
                    binary=material_folder/f"{row['material']}_{stage}.bin"
                    if 'samplers' not in inputs and sha(binary.read_bytes())==inputs['shader_sha256']:
                        inputs['samplers']=row['stages'][stage]['samplers']
        for texture in source['textures']:
            if texture.get('dimension')!='D2':raise ValueError('Reticle texture is not a 2D texture')
            ref=import_texture(texture['file'],shared_root)
            surface['textures'].append(dict(**ref,stage=texture['stage'],slot=texture['slot'],
                source_tag=texture['tag'],source_sha256=texture['source_sha256'],srgb=texture['srgb']))
            references.append(ref)
        kwargs={} if damage_channel is None else {'damage_channel':damage_channel}
        surface['decoded_material']=compile_material(surface,manifest.get('strategy'),**kwargs)
        decoded=surface['decoded_material']
        if decoded.get('recipe',{}).get('program')=='d2_reticle_rgb_flow_v1':
            from source_reticle_motion import compile_motion
            motion=compile_motion(Path(source_manifest).parent.parent.parent)
            decoded['recipe']['motion_parameters']=motion['parameters']
            decoded['motion_source']=motion
        surfaces.append(surface)
    result=dict(schema=1,inventory_hash=manifest['inventory_hash'],pattern=manifest['pattern'],
        source_manifest_sha256=sha(Path(source_manifest).read_bytes()),shared_root=str(Path(shared_root).resolve()),
        surfaces=surfaces,texture_references=len(references),unique_textures=len({r['texture'] for r in references}),
        states={state:dict(status='unresolved',layers=[],reason=reason) for state,reason in [
            ('hip','Weapon HUD layout and state-to-resource link not decoded'),
            ('sprint','Sprint HUD layout and state-to-resource link not decoded'),
            ('ads','Weapon-owned Reticle surfaces extracted; see per-surface decoded material and remaining engine inputs')]},
        runtime_ready=False,uv_preserved=True,tint_baked=False,
        note='Full source textures are shared; UV, material, tint and visibility belong to each usage. No guessed HUD bindings.')
    ads=[i for i,s in enumerate(surfaces) if s['decoded_material'].get('ads_channel_identified')]
    if ads:
        result['states']['ads']=dict(status='material_decoded',surfaces=ads,layers=[],
            input='parent.fp_iron_sight',reason='Source ADS material and input curve decoded; projection and external visibility remain unbound')
    result['decoded_materials']=sum(s['decoded_material']['status']=='decoded' for s in surfaces)
    result['material_preview']='reticles.preview.html'
    # Executable material fragments; deliberately no guessed placement/UV crop.
    # A display layer adds its verified uv/size/offset before using this fragment.
    fragments=[];projected=[];geometry_gaps=[dict(reason=str(e)) for e in manifest.get('errors',[])]
    for index,surface in enumerate(surfaces):
        material=surface['decoded_material']
        if material.get('status')!='decoded' or not material.get('ads_channel_identified'):
            geometry_gaps.append(dict(surface_index=index,reason='Source material or ADS channel unsupported'))
            continue
        recipe=copy.deepcopy(material['recipe'])
        texture=next(t for t in surface['textures'] if t['texture']==recipe['texture'])
        recipe['engine_adapter']='screen_space_sdr'
        fragments.append(dict(surface_index=index,source_material=surface.get('material'),
            texture=texture['texture'],texture_size=[texture['width'],texture['height']],native_material=recipe))
        try:
            mesh=geometry(surface,recipe['vertex_depth_offset'])
            if recipe.get('uv_transform'):
                # The source PS affine coordinates are linear, so applying
                # them to the original UV vertices preserves interpolation.
                a,b=recipe['uv_transform']
                mesh['uv']=[[a[0]*u+a[1]*v+a[2],b[0]*u+b[1]*v+b[2]]for u,v in mesh['uv']]
                if any(not 0<=v<=1 for uv in mesh['uv']for v in uv):raise ValueError('Transformed reticle UV needs an explicit sampler adapter')
            projected.append(dict(texture=texture['texture'],texture_size=[texture['width'],texture['height']],
                native_material=dict(recipe,engine_adapter='source_mesh_mc_projection_sdr'),source_mesh=mesh))
        except (ValueError,KeyError) as error:
            geometry_gaps.append(dict(surface_index=index,reason=str(error)))
    result['mc_projected_display']='reticles.mc_display.json'
    result['projected_layers']=len(projected)
    # Only attach the generated ADS style if every selected source surface is
    # supported. Never silently drop an unsupported layer from a scope.
    projection_ready=bool(surfaces) and len(projected)==len(surfaces) and not geometry_gaps
    result['mc_projection_ready']=projection_ready
    write(Path(output).with_name(result['mc_projected_display']),dict(schema=1,inventory_hash=manifest['inventory_hash'],
        mc_projection_ready=projection_ready,native_optics_recovered=False,source_geometry_gaps=geometry_gaps,
        display_fragment=dict(crosshairs=dict(ads=dict(layers=projected))) if projection_ready else {},
        adapter_note='Source mesh/UV/depth with MC lens projection before camera bob; MC readability scale 2, native Reticle offset/stencil absent, SDR exposure 1. Hip/sprint unchanged.'))
    result['mc_projected_display_sha256']=sha(Path(output).with_name(result['mc_projected_display']).read_bytes())
    result['mc_materials']='reticles.mc_materials.json'
    write(Path(output).with_name(result['mc_materials']),dict(schema=1,inventory_hash=manifest['inventory_hash'],
        materials=fragments,placement_ready=False,
        adapter_note='MC screen-space SDR uses exposure 1, no native scope stencil. Source placement still required; not an installable display.'))
    write(output,result)
    write_preview(result,Path(output).with_name('reticles.preview.html'))
    consumer=Path(shared_root)/'consumers'/str(manifest['inventory_hash'])/(result['source_manifest_sha256']+'.json')
    write(consumer,dict(manifest=str(Path(output).resolve()),references=references))
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source',type=Path);p.add_argument('output',type=Path)
    p.add_argument('--shared-root',required=True,type=Path);p.add_argument('--install-shared',type=Path)
    a=p.parse_args();r=convert(a.source,a.output,a.shared_root)
    if a.install_shared:install_references([t for s in r['surfaces'] for t in s['textures']],a.shared_root,a.install_shared)
    print({k:r[k] for k in ('inventory_hash','texture_references','unique_textures','runtime_ready')})
