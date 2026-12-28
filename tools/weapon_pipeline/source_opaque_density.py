"""Keep independently rendered source opaque charts at source texel density.

Their existing production shader produces static snapshots inside the primary
atlas, including its actual cutout and vertex colour input. The live material
profile remains the runtime owner when that pass is available.
"""
import copy
import json
from pathlib import Path

import numpy as np
from PIL import Image

from source_motion import read,write,sha
from source_opaque_fallback import Baker,pack_outputs,VERSION

PROGRAMS={
    'ec5f7ba120285e4c1e6346b10ab09d21647fb84c805d61c7f403eac283f7e489':35,
    'b59ac7a1ca13bfbbc6d0966ffff5cac58e33b7b21f08486abc9b493cc58f7370':32,
    'ab8367175ab76f868f6fb46d386c9f7995965fcbbdfdf7b2e60fabbea4938c69':34,
    'fe57fd4d6931ea191aabf42505bde796758d17f7e7831cc6821eded84f190142':33,
    '9abae887417dd842781d2c2ce4a4e805f17a82a364fa1cbd22bac4356482a34b':31,
}
CHANNELS=dict(color='',n='_n',s='_s',r='_r',m='_m',i='_i',emission='_emission')


def _meshes(geometry):
    return {b['name']:b['poly_mesh'] for g in geometry['minecraft:geometry']
            for b in g['bones'] if b.get('poly_mesh')}


def _chart(plan,bone):
    found=[c for c in plan['charts'] if bone in c.get('bone_names',[])]
    if not found:
        key=bone[5:].rsplit('_',1)[0].lower()
        found=[c for c in plan['charts'] if c['key'].lower()==key and not c.get('bone_names')]
    unique={c['key'].lower():c for c in found}
    if len(unique)!=1:raise ValueError('Source opaque bone has no unique current chart: '+bone)
    return next(iter(unique.values()))


def bindings(assets,slug,plan,geometry):
    """Select only existing native layers backed by the installed source proof."""
    assets=Path(assets);profile_path=assets/'native'/(slug+'_lens.json')
    fallback_path=assets/'textures/gun/uv'/(slug+'.opaque_fallback.json')
    if not profile_path.exists() or not fallback_path.exists():return {}
    profile=read(profile_path);fallback=read(fallback_path);meshes=_meshes(geometry)
    proofs={r['material']:r for r in fallback['layers']};result={}
    for layer in profile.get('layers',[]):
        if not layer.get('source_opaque'):continue
        proof=proofs.get(layer['material']);digest=proof.get('source_pixel_sha256') if proof else None
        if digest not in PROGRAMS or PROGRAMS[digest]!=layer.get('gear_variant'):
            raise ValueError('Source opaque fallback has no owned production program: '+layer['material'])
        charts={_chart(plan,n)['key'].lower():_chart(plan,n) for n in layer['bones'] if n in meshes}
        if not charts:continue
        if len(charts)!=1:raise ValueError('Source opaque layer spans different chart inputs')
        key,chart=next(iter(charts.items()))
        if chart['part']['render_stage']!='GenerateGbuffer' or chart['part']['material']!=layer['material']:
            raise ValueError('Source opaque layer differs from its actual chart material')
        current={n for n in meshes if _chart(plan,n)['key'].lower()==key}
        if not current.issubset(set(layer['bones'])):
            raise ValueError('Source opaque layer does not own every installed chart mesh')
        if key in result:raise ValueError('Multiple source opaque owners for one chart')
        result[key]=dict(layer=copy.deepcopy(layer),proof=copy.deepcopy(proof),program=digest)
    return result


def clear_main_chart(chart,native=False):
    """Clear temporary cells before rebuild writes the source snapshot there."""
    size=tuple(chart['rect'][2:]);names=['color','n','s','r','m','emission']+(['i','dye_base'] if native else [])
    values={name:(0,0,0,0) for name in names}
    values.update(n=(128,128,255,255),s=(0,10,0,255),r=(255,255,255,255))
    return {name:Image.new('RGBA',size,values[name]) for name in names}


def mesh_vertices(chart,old,geometry,layer):
    """Reuse current mesh UVs and its native colour stream, without editing it."""
    meshes=_meshes(geometry);x,y,w,h=chart['rect'];rows=[]
    transform=np.asarray(layer['uv_transform'],dtype=float)
    for name in layer['bones']:
        if name not in meshes:continue
        mesh=meshes[name];uv=np.asarray(mesh['uvs'],dtype=float)
        at=np.stack([(uv[:,0]*old['width']-x)/w,
                     ((1-uv[:,1])*old['height']-y)/h],axis=-1)*2-1
        native=uv*transform[:2]+transform[2:]
        colours=layer.get('tangents',{}).get(name) if layer.get('source_vertex_colors') else None
        if layer.get('source_vertex_colors') and (colours is None or len(colours)!=len(mesh['positions'])):
            raise ValueError('Source opaque vertex colours differ from the installed mesh')
        for triangle in mesh['polys']:
            if len(triangle)!=3:raise ValueError('Source opaque factory requires existing triangles')
            vertices=[]
            for position_index,normal_index,uv_index in triangle:
                colour=colours[position_index] if colours is not None else [1.,.5,.5,1.]
                vertices.append([*at[uv_index],*native[uv_index],*colour])
            a,b,c=np.asarray(vertices)[:,:2]
            area=(b[0]-a[0])*(c[1]-a[1])-(b[1]-a[1])*(c[0]-a[0])
            if abs(area)<1e-12:continue
            # Freeze the same front-facing tangent frame as the existing Baker.
            # UV winding is not a new source back-face/material selector.
            if area<0:vertices[1],vertices[2]=vertices[2],vertices[1]
            rows.extend(vertices)
    if not rows:raise ValueError('Source opaque chart has no installed geometry coverage')
    return np.asarray(rows,dtype='f4')


def rebuild(assets,slug,old,new,geometry,output,owned):
    """Merge all existing special opaque snapshots into the updated main atlas."""
    if not owned:return []
    from rebuild_native_density import _paste_chart,_move_chart
    from source_surface_emission import bind
    assets=Path(assets);output=Path(output);uv=output/'textures/gun/uv'
    metadata=read(assets/'textures/gun/uv'/(slug+'.opaque_fallback.json'))
    previous_texture=slug if metadata.get('merged_into_main') else slug+'_opaque_static'
    before={c['key'].lower():c for c in old['charts']};after={c['key'].lower():c for c in new['charts']}
    atlas={}
    for channel,suffix in CHANNELS.items():
        with Image.open(uv/(slug+suffix+'.png')) as image:atlas[channel]=image.convert('RGBA')
    # This PNG is the compatibility emission pass. Sub-byte source emission
    # can quantize to black; such encoded texels have no drawable RGB coverage.
    # Native emitted material data remains in the unchanged i/s channels.
    encoded=np.asarray(atlas['emission']).copy();empty=np.all(encoded[...,:3]==0,axis=-1)
    cleared_empty_emission_pixels=int(np.count_nonzero(empty&(encoded[...,3]>0)))
    encoded[...,3][empty]=0;atlas['emission'].close();atlas['emission']=Image.fromarray(encoded)
    rows=[];baker=None
    try:
        for key,binding in owned.items():
            chart=after[key]
            if chart['rect'][2:]!=chart['crop'][2:]:raise ValueError('Source opaque fallback chart would be downsampled')
            previous=before[key];proof=binding['proof']
            if (previous['rect'][2:]==chart['rect'][2:] and previous['crop']==chart['crop'] and
                    proof.get('source_pixels_resampled') is False and proof.get('rect')==previous['rect'] and
                    proof.get('runtime_crop')==chart['crop'][2:]):
                for channel,suffix in CHANNELS.items():
                    with Image.open(assets/'textures/gun/uv'/(previous_texture+suffix+'.png')) as original:
                        _move_chart(atlas[channel],original,previous['rect'],chart['rect'],new.get('gutter',4))
                row=copy.deepcopy(proof);row.update(rect=chart['rect'],source_crop=chart['crop'],
                    runtime_crop=chart['rect'][2:],source_pixels_moved_without_rebake=True)
                rows.append(row);continue
            if baker is None:baker=Baker(assets.parent.parent)
            layer=binding['layer'];vertices=mesh_vertices(before[key],old,geometry,layer)
            values,cbhash=baker.draw(layer,chart,vertices=vertices);tiles=pack_outputs(values)
            for channel,tile in tiles.items():
                _paste_chart(atlas[channel],tile,chart['rect'],new.get('gutter',4));tile.close()
            base,emission,normal,material=values;a=base[...,3]>0
            row=copy.deepcopy(binding['proof']);row.update(rect=chart['rect'],source_crop=chart['crop'],
                runtime_crop=chart['rect'][2:],source_pixels_resampled=False,
                constant_snapshot_sha256=cbhash,covered_pixels=int(np.count_nonzero(a)),
                emissive_pixels=int(np.count_nonzero(a&(emission[...,:3].max(-1)>0))),
                max_deferred_emission=float(emission[...,:3].max()),
                coverage_source='actual installed mesh triangles and production source discard',
                vertex_colour_source='actual native layer stream' if layer.get('source_vertex_colors') else None)
            rows.append(row)
        files=[]
        for channel,suffix in CHANNELS.items():
            path=uv/(slug+suffix+'.png');atlas[channel].save(path,optimize=True);files.append(path)
        manifest_path=uv/(slug+'.dye.json')
        if manifest_path.exists():
            manifest=read(manifest_path)
            manifest.update(output_encoding='native_gbuffer_o0_o2_v1',
                            source_opaque_density=dict(texel_density='source_crop_1_to_1',layers=rows))
            manifest['source_hash']=sha(json.dumps({k:v for k,v in manifest.items() if k!='source_hash'},sort_keys=True).encode())
            write(manifest_path,manifest);files.append(manifest_path)
        surface=assets/'textures/gun/uv'/(slug+'.surface.json')
        if surface.exists() and not (uv/surface.name).exists():write(uv/surface.name,read(surface))
        emission_binding=bind(uv,slug)
        surface_path=uv/(slug+'.surface.json')
        if surface_path.exists():files.append(surface_path)
        metadata.update(version=VERSION,width=new['width'],height=new['height'],layers=rows,
                        texture=f'destiny2_gunpack:textures/gun/uv/{slug}.png',merged_into_main=True,
                        texel_density='source_crop_1_to_1',source_pixels_resampled=False,
                        cleared_empty_compatibility_emission_pixels=cleared_empty_emission_pixels,
                        emission_binding=emission_binding)
        if baker is not None:metadata.update(source_shader_sha256=baker.shader_hash,inputs=baker.inputs,dependencies=baker.dependencies)
        path=uv/(slug+'.opaque_fallback.json');write(path,metadata);files.append(path)
        return files
    finally:
        for image in atlas.values():image.close()
        if baker is not None:baker.close()
