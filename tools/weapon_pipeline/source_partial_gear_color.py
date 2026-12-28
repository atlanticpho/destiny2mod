"""Recover proven RGB terms without claiming an incomplete material is complete.

Program identities own these rules, not inventory IDs. Unresolved normal,
auxiliary emission and scene inputs retain their previous routes and gap records.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read, write, sha
from source_gear_forward import sample, linear, srgb, sat, overlay
from source_specific_surface import PROGRAMS as SPECIFIC_SURFACE_PROGRAMS
from source_independent_surface import PROGRAM as INDEPENDENT_SURFACE_PROGRAM
from source_dxbc_surface import PROGRAMS as DXBC_SURFACE_PROGRAMS

PROGRAMS = {
    '4fcbf1f81157658f9f817dc91925393ae404380cec572ff8512429e609dbd8bf':
        dict(low_tint=19, high_tint=18, gate_channel=2, gate_scale=7.96875,
             emission_index=15, unresolved=['additional t10 normal', 'scene auxiliary emission', 'live cb15 emission']),
    'e2426f560a3dd047692a0aa7925778d462d7fe9d9d54c5a71d137f750942a114':
        dict(low_tint=19, high_tint=21, gate_channel=3, gate_scale=7.96875, gate_remap=20,
             emission_index=16, view_color_index=13,
             unresolved=['additional t10 normal', 'view-dependent Fresnel color', 'live cb16 emission']),
}

TEXTURE_FREE_PIXEL = '7ca072754e6d04c4542b80a3d98c0e9d1f0b19d85096e15a9ce0de508b714203'
RADIAL_PROGRAMS = {
    '990a0f2056e87b8898f5e5d8953562097f302920ddcbbeee0af08a267443b626': dict(rows=54, smooth=53),
    '1844e6b509d17df332546a16380a0149095f1ed32e9ed82ed5080cd9459fd063': dict(rows=55, smooth=54),
}
SOURCE_SURFACE_PROGRAMS = (frozenset(RADIAL_PROGRAMS) | {TEXTURE_FREE_PIXEL,INDEPENDENT_SURFACE_PROGRAM}
                           | SPECIFIC_SURFACE_PROGRAMS | DXBC_SURFACE_PROGRAMS)


def texture_free_recipe(source, record):
    """Identify the static UV stripe program, which has no image inputs."""
    source = _project_path(Path(source));tag = record['part']['material']
    binary = source/'materials'/(tag+'_Pixel.bin')
    if not binary.exists() or sha(binary.read_bytes()) != TEXTURE_FREE_PIXEL:
        return None
    material = next(m for m in read(source/'materials/materials.json') if m['material']==tag)
    stage = material['stages']['Pixel']
    if stage['buffer_slot']!=0 or stage.get('textures') or stage.get('samplers') or stage['bytecode']:
        raise ValueError('Static UV stripe material input layout differs')
    cb = np.asarray(stage['cbuffer'], dtype=float)
    if cb.shape!=(24,4) or not np.all(np.isfinite(cb)):
        raise ValueError('Static UV stripe material requires its 24 source float4 rows')
    return dict(source_pixel_sha256=TEXTURE_FREE_PIXEL, constant_buffer=cb.tolist(),
                source_texture_reads=[], uniform=False,
                normal_source='source tangent/bitangent and geometry normal; procedural height differences',
                aa_adapter='Source ddx/ddy are replaced by each triangle UV gradient per atlas texel',
                source_screen_derivatives_recovered=False)


def source_surface_recipe(source, record):
    """Own the static UV programs, including the textured radial surface.

    The radial programs bind their own t4 image. Entity colour/normal/gstack
    plates have no place in this route, even when a chart looks like a circle.
    """
    from source_dxbc_surface import recipe as dxbc_recipe
    dxbc=dxbc_recipe(source,record)
    if dxbc is not None:return dxbc
    from source_independent_surface import recipe as independent_recipe
    independent=independent_recipe(source,record)
    if independent is not None:return independent
    from source_specific_surface import recipe as specific_recipe
    specific=specific_recipe(source,record)
    if specific is not None:return specific
    stripe = texture_free_recipe(source, record)
    if stripe is not None:return dict(stripe, kind='static_uv_stripes')
    source=_project_path(Path(source));tag=record['part']['material']
    binary=source/'materials'/(tag+'_Pixel.bin')
    digest=sha(binary.read_bytes()) if binary.exists() else ''
    indices=RADIAL_PROGRAMS.get(digest)
    if indices is None:return None
    material=next(m for m in read(source/'materials/materials.json') if m['material']==tag)
    stage=material['stages']['Pixel'];cb=np.asarray(stage['cbuffer'],dtype=float)
    if stage['buffer_slot']!=0 or cb.shape!=(indices['rows'],4) or not np.isfinite(cb).all():
        raise ValueError(f'{tag}: radial source material constants differ')
    textures=stage.get('textures',[]);samplers=stage.get('samplers',[])
    if len(textures)!=1 or textures[0]['slot']!=4 or textures[0]['dimension']!='D2':
        raise ValueError(f'{tag}: radial source t4 binding differs')
    if len(samplers)!=1 or any(samplers[0][key]!=value for key,value in
            (('filter',21),('address_u',1),('address_v',1))):
        raise ValueError(f'{tag}: radial source linear-repeat sampler differs')
    image=source/'textures'/(textures[0]['tag']+'.png')
    if not image.exists():raise ValueError(f'{tag}: original radial t4 image missing: {image}')
    from reticle_material import decode,evaluate
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if vm['status']!='decoded':raise ValueError(f'{tag}: radial source TFX is not decoded')
    snapshot=dict(policy='source_static_constants')
    if vm['inputs'] or vm['outputs']:
        if vm['inputs']!=[dict(kind='object_channel',key='49FCE899',name=None)] or set(vm['outputs'])!={'12','13'}:
            raise ValueError(f'{tag}: radial source palette program differs')
        from source_world_effects import DAMAGE_CHANNEL
        element=read(source.parent/'api_inventory.json')['element']
        inputs={'49FCE899':[float(DAMAGE_CHANNEL[element])]*4}
        for index,row in vm['outputs'].items():cb[int(index)]=evaluate(row['expression'],inputs)
        snapshot=dict(policy='existing_MC_element_palette',element=element,inputs=inputs,
                      native_element_attribute_evaluator_recovered=False)
    return dict(kind='radial_dual_t4',source_pixel_sha256=digest,constant_buffer=cb.tolist(),
                smoothness_row=indices['smooth'],metal_row=53,uniform=False,
                source_texture_reads=[dict(slot=4,tag=textures[0]['tag'],srgb=bool(textures[0]['srgb']),
                                          file=str(image),sha256=sha(image.read_bytes()))],
                source_tfx=vm,snapshot=snapshot,
                normal_source='geometry normal only; no normal-map texture read',
                sampling_adapter='Original t4 linear-repeat mip0; view-dependent screen LOD is not exported',
                source_screen_lod_recovered=False)


def bake_texture_free_chart(source, record, *, atlas_size):
    """Return PIL color/n/s/r/m/emission/i/dye_base tiles, without reading plates.

    Source UVs, stripes, fixed-offset bump differences and static constants are
    retained. Screen derivatives vary with the view; atlas gradients below are
    the explicit offline AA adapter, not native screen-derivative parity.
    """
    recipe = texture_free_recipe(source, record)
    if recipe is None:raise ValueError('No owned static UV stripe program')
    cb = np.asarray(recipe['constant_buffer']);part=record['part']
    rx,ry,rw,rh=record['rect'];cx,cy,cw,ch=record['crop'];pw,ph=record['plate_size']
    width,height=atlas_size
    ids={int(v):i for i,v in enumerate(part['vertex_indices'])}
    uv=np.asarray(part['uv'],dtype=float);positions=np.asarray(part['positions'],dtype=float)
    normals=np.asarray(part['normals'],dtype=float);tangents=np.asarray(part['tangents'],dtype=float)
    if normals.shape!=positions.shape or tangents.shape!=(len(positions),4):
        raise ValueError('Static UV stripe material requires owned normals and tangents')
    normalize=lambda v:v/np.maximum(np.linalg.norm(v,axis=-1,keepdims=True),1e-12)
    normals=normalize(normals);source_tangent=normalize(tangents[:,:3])
    source_bitangent=np.cross(normals,source_tangent)*tangents[:,3,None]
    # The extractor stores uv0 with a bottom-origin V; source PS v3.xy is D3D.
    native_uv=np.stack([uv[:,0],1-uv[:,1]],axis=-1)
    atlas=np.stack([(uv[:,0]*pw-cx)*rw/cw,(cy+ch-uv[:,1]*ph)*rh/ch],axis=-1)
    defaults={'color':[0,0,0,0],'n':[128,128,255,255],'s':[0,10,0,255],
              'r':[255,255,255,255],'m':[0,0,0,255],'emission':[0,0,0,0],
              'i':[0,0,0,0],'dye_base':[0,0,0,0]}
    output={key:np.full((rh,rw,4),value,np.uint8) for key,value in defaults.items()}
    covered=np.zeros((rh,rw),bool)
    encode=lambda v:np.uint8(np.floor(sat(v)*255+.5))
    smooth=float(sat(min(cb[23,0],1.,0.)))
    for triangle in part['triangles']:
        ii=[ids[int(v)] for v in triangle]
        if np.linalg.norm(np.cross(positions[ii[1]]-positions[ii[0]],positions[ii[2]]-positions[ii[0]]))<1e-14:continue
        t=atlas[ii];matrix=np.vstack([t.T,np.ones(3)])
        if abs(np.linalg.det(matrix))<1e-9:continue
        inverse=np.linalg.inv(matrix)
        x0,y0=np.maximum([0,0],np.floor(t.min(0)).astype(int));x1,y1=np.minimum([rw,rh],np.ceil(t.max(0)).astype(int))
        if x1<=x0 or y1<=y0:continue
        yy,xx=np.mgrid[y0:y1,x0:x1]
        weights=np.einsum('ij,jhw->hwi',inverse,np.array([xx+.5,yy+.5,np.ones_like(xx)]))
        inside=weights.min(-1)>=-1e-6
        if not inside.any():continue
        coords=weights@native_uv[ii];dx=inverse[:,0]@native_uv[ii];dy=inverse[:,1]@native_uv[ii]
        def stripe(q,direction,frequency,threshold,gain):
            phase=(q@direction[:2]+direction[2])*frequency
            footprint=np.hypot(np.dot(dx,direction[:2]),np.dot(dy,direction[:2]))*abs(frequency)
            distance=np.abs(phase-np.floor(phase)-.5)-threshold
            return sat(distance*(gain/max(footprint,1e-12))+.5)
        a=stripe(coords,cb[0],cb[4,0],cb[5,0],cb[6,0])
        b=stripe(coords,cb[7],cb[11,0],cb[12,0],cb[13,0])
        color=(cb[2,:3]+a[...,None]*(cb[3,:3]-cb[2,:3]))*(cb[9,:3]+b[...,None]*(cb[10,:3]-cb[9,:3]))
        def height_at(q):
            h=stripe(q,cb[7],cb[18,0],cb[19,0],cb[20,0])
            return cb[16,0]+h*(cb[17,0]-cb[16,0])
        height_value=height_at(coords)
        bump=normalize(np.stack([(height_value-height_at(coords+[cb[21,0],0]))*cb[22,0],
                                 (height_value-height_at(coords+[0,cb[21,0]]))*cb[22,0],np.ones_like(height_value)],axis=-1))
        n=weights@normals[ii];st=weights@source_tangent[ii];sb=weights@source_bitangent[ii]
        desired=normalize(st*bump[...,0,None]+sb*bump[...,1,None]+n*bump[...,2,None])
        # Convert the source tangent frame to the existing atlas-UV consumer's
        # frame. Atlas rotation, mirrored islands and tangent handedness matter.
        pixel_dx=inverse[:,0]@positions[ii];pixel_dy=inverse[:,1]@positions[ii]
        tangent=pixel_dx*width;bitangent=-pixel_dy*height
        length=max(np.linalg.norm(tangent),np.linalg.norm(bitangent),1e-12)
        tangent=tangent/length;bitangent=bitangent/length;n=normalize(n)
        cross_bn=np.cross(bitangent,n);cross_nt=np.cross(n,tangent);cross_tb=np.cross(tangent,bitangent)
        determinant=np.einsum('i,...i->...',tangent,cross_bn)
        if np.any(inside&(np.abs(determinant)<1e-10)):
            raise ValueError('Static UV stripe triangle has no invertible material tangent frame')
        safe=np.where(np.abs(determinant)<1e-10,1,determinant)
        local=normalize(np.stack([np.sum(desired*cross_bn,axis=-1)/safe,
                                  np.sum(desired*cross_nt,axis=-1)/safe,
                                  np.sum(desired*cross_tb,axis=-1)/safe],axis=-1))
        if np.any(inside&(local[...,2]<-1e-6)):
            raise ValueError('Static UV stripe normal cannot be represented by the current positive-Z normal format')
        region=np.s_[y0:y1,x0:x1];rgb=encode(srgb(color))
        for key in ('color','dye_base'):
            output[key][region][...,:3][inside]=rgb[inside];output[key][region][...,3][inside]=255
        output['n'][region][...,:2][inside]=encode(local[...,:2]*.5+.5)[inside]
        output['s'][region][...,0][inside]=encode(smooth)
        output['r'][region][...,:3][inside]=encode(1-smooth)
        output['i'][region][inside]=[0,0,128,255]
        covered[region]|=inside
    if not covered.any():raise ValueError('Static UV stripe chart has no covered source triangles')
    valid=covered.copy()
    for _ in range(4):
        previous=valid.copy()
        for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
            neighbor=np.roll(previous,(dy,dx),(0,1))
            if dy>0:neighbor[:dy]=False
            if dy<0:neighbor[dy:]=False
            if dx>0:neighbor[:,:dx]=False
            if dx<0:neighbor[:,dx:]=False
            take=~valid&neighbor
            for tile in output.values():tile[take]=np.roll(tile.copy(),(dy,dx),(0,1))[take]
            valid|=take
    return {key:Image.fromarray(tile) for key,tile in output.items()}


def bake_source_surface_chart(source, record, *, atlas_size, native=False):
    """Return the existing eight PNG-channel tiles for an owned UV program."""
    from source_dxbc_surface import recipe as dxbc_recipe,bake as dxbc_bake
    if dxbc_recipe(source,record) is not None:
        return dxbc_bake(source,record,atlas_size=atlas_size,native=native)
    from source_independent_surface import recipe as independent_recipe,bake as independent_bake
    if independent_recipe(source,record) is not None:
        return independent_bake(source,record,atlas_size=atlas_size,native=native)
    from source_specific_surface import recipe as specific_recipe,bake_chart as specific_bake
    if specific_recipe(source,record) is not None:
        return specific_bake(source,record,atlas_size=atlas_size,native=native)
    recipe=source_surface_recipe(source,record)
    if recipe is None:raise ValueError('No owned source UV surface program')
    if recipe['kind']=='static_uv_stripes':
        return bake_texture_free_chart(source,record,atlas_size=atlas_size)
    cb=np.asarray(recipe['constant_buffer']);part=record['part']
    texture=recipe['source_texture_reads'][0]
    with Image.open(texture['file']) as image:pattern=np.asarray(image.convert('RGBA'),dtype=float)/255
    if texture['srgb']:pattern[...,:3]=linear(pattern[...,:3])
    _,_,rw,rh=record['rect'];cx,cy,cw,ch=record['crop'];pw,ph=record['plate_size']
    ids={int(v):i for i,v in enumerate(part['vertex_indices'])};uv=np.asarray(part['uv'],dtype=float)
    positions=np.asarray(part['positions'],dtype=float)
    native_uv=np.column_stack([uv[:,0],1-uv[:,1]])
    atlas=np.stack([(uv[:,0]*pw-cx)*rw/cw,(cy+ch-uv[:,1]*ph)*rh/ch],axis=-1)
    smooth=float(sat(cb[recipe['smoothness_row'],0]));metal=float(sat(cb[53,0]))
    encode=lambda v:np.uint8(np.floor(sat(v)*255+.5))
    defaults={'color':[0,0,0,0],'n':[128,128,255,255],
              's':[int(encode(smooth)),255 if metal>=.5 else 10,0,255],
              'r':[int(encode(1-smooth))]*3+[255],'m':[int(encode(metal))]*3+[255],
              'emission':[0,0,0,0],'i':[0,int(encode(metal)),128,0],'dye_base':[0,0,0,0]}
    output={key:np.full((rh,rw,4),value,np.uint8) for key,value in defaults.items()}
    covered=np.zeros((rh,rw),bool)
    for triangle in part['triangles']:
        ii=[ids[int(v)] for v in triangle]
        if np.linalg.norm(np.cross(positions[ii[1]]-positions[ii[0]],positions[ii[2]]-positions[ii[0]]))<1e-14:continue
        t=atlas[ii];matrix=np.vstack([t.T,np.ones(3)])
        if abs(np.linalg.det(matrix))<1e-9:continue
        x0,y0=np.maximum([0,0],np.floor(t.min(0)).astype(int));x1,y1=np.minimum([rw,rh],np.ceil(t.max(0)).astype(int))
        if x1<=x0 or y1<=y0:continue
        yy,xx=np.mgrid[y0:y1,x0:x1]
        weights=np.einsum('ij,jhw->hwi',np.linalg.inv(matrix),np.array([xx+.5,yy+.5,np.ones_like(xx)]))
        inside=weights.min(-1)>=-1e-6
        if not inside.any():continue
        coords=weights@native_uv[ii]
        a=sat(np.linalg.norm(coords-cb[6,:2],axis=-1)*cb[8,0]+cb[8,1])
        c=cb[0,:3]+a[...,None]*(cb[1,:3]-cb[0,:3])
        p=sample(pattern,coords*cb[9,:2]+cb[9,2:],True)[...,:3]
        q=sample(pattern,coords*cb[10,:2]+cb[10,2:],True)[...,:3]
        noise=sat(p*q*cb[11,0]+cb[11,1])
        b=sat(np.linalg.norm(coords-cb[18,:2],axis=-1)*cb[20,0]+cb[20,1])
        tint=cb[12,:3]+b[...,None]*(cb[13,:3]-cb[12,:3])
        rgb=encode(srgb(cb[21,:3]*tint*(c+noise)));region=np.s_[y0:y1,x0:x1]
        for key in ('color','dye_base'):
            output[key][region][...,:3][inside]=rgb[inside];output[key][region][...,3][inside]=255
        output['i'][region][...,3][inside]=255;covered[region]|=inside
    if not covered.any():raise ValueError('Radial source chart has no covered source triangles')
    valid=covered.copy()
    for _ in range(4):
        previous=valid.copy()
        for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
            neighbor=np.roll(previous,(dy,dx),(0,1))
            if dy>0:neighbor[:dy]=False
            if dy<0:neighbor[dy:]=False
            if dx>0:neighbor[:,:dx]=False
            if dx<0:neighbor[:,dx:]=False
            take=~valid&neighbor
            for tile in output.values():tile[take]=np.roll(tile.copy(),(dy,dx),(0,1))[take]
            valid|=take
    return {key:Image.fromarray(tile) for key,tile in output.items()}


def _native_striped_owners(source, plan, destination, slug):
    """Keep the actual native striped layer's complete mesh out of main maps."""
    from source_dxbc_surface import STRIPED_PIXEL
    root=source.parent;out=destination.parents[2]
    profile=out/'native'/(slug+'_lens.json')
    if not profile.exists():profile=root/'converted/source_lens_runtime.json'
    if not profile.exists():return set()
    geometry=next((p for p in (out/'geo_models/gun'/(slug+'_geo.json'),
        root/'converted/first_person/geo_models/gun'/(slug+'_geo.json'),
        root/'converted/geo_models/gun'/(slug+'_geo.json')) if p.exists()),None)
    if geometry is None:return set()
    bones=[b for g in read(geometry)['minecraft:geometry'] for b in g['bones'] if b.get('poly_mesh')]
    layers=[l for l in read(profile).get('layers',[]) if l.get('source_opaque') and l.get('gear_variant')==32]
    owned=set()
    for chart in plan['charts']:
        part=chart['part'];binary=source/'materials'/(part['material']+'_Pixel.bin')
        if part['render_stage']!='GenerateGbuffer' or not binary.exists() or sha(binary.read_bytes())!=STRIPED_PIXEL:continue
        members={b['name'] for b in bones if b.get('source_part',{}).get('entity')==chart['entity']
            and b['source_part'].get('part')==part['index'] and b['source_part'].get('material')==part['material']
            and b['source_part'].get('stage')=='GenerateGbuffer'}
        if members and any(l.get('material')==part['material'] and members.issubset(set(l.get('bones',[]))) for l in layers):
            owned.add(chart['key'])
    return owned


def apply_source_surface(source, plan, destination, slug, *, native=False):
    """Replace owned UV-program charts, never unrelated entity plates."""
    source=_project_path(Path(source));destination=_project_path(Path(destination))
    native_owned=_native_striped_owners(source,plan,destination,slug)
    charts=[c for c in plan['charts'] if not c.get('preserve_runtime_pixels') and
            (c['key'] in native_owned or source_surface_recipe(source,c) is not None)]
    if not charts:return dict(schema=1,status='not_required',charts=[])
    suffixes={'color':'','n':'_n','s':'_s','r':'_r','m':'_m','emission':'_emission','i':'_i','dye_base':'_dye_base'}
    images={key:Image.open(destination/(slug+suffix+'.png')).convert('RGBA')
            for key,suffix in suffixes.items() if (destination/(slug+suffix+'.png')).exists()}
    if any(key not in images for key in ('color','n','s','r','m','emission')):
        raise ValueError('Source UV surface export requires the current six material channels')
    if any(im.size!=(plan['width'],plan['height']) for im in images.values()):
        raise ValueError('Source UV surface target atlas differs from its material plan')
    gutter=plan.get('gutter',4);rows=[]
    for chart in charts:
        if chart['key'] in native_owned:
            from source_opaque_density import clear_main_chart
            recipe=dict(source_pixel_sha256=sha((source/'materials'/(chart['part']['material']+'_Pixel.bin')).read_bytes()),
                        route='Existing source_opaque native layer owns all current chart meshes; main coverage remains zero')
            tiles=clear_main_chart(chart,native=('i' in images or 'dye_base' in images))
        else:
            recipe=source_surface_recipe(source,chart)
            tiles=bake_source_surface_chart(source,chart,atlas_size=(plan['width'],plan['height']),native=native)
        x,y,w,h=chart['rect']
        for key,image in images.items():
            tile=tiles[key];image.paste(tile,(x,y))
            padded=Image.fromarray(np.pad(np.asarray(tile),((gutter,gutter),(gutter,gutter),(0,0)),mode='edge'))
            image.paste(padded,(x-gutter,y-gutter))
        rows.append(dict(material=chart['part']['material'],rect=chart['rect'],
                         program_sha256=recipe['source_pixel_sha256'],recipe=recipe))
    for key,image in images.items():image.save(destination/(slug+suffixes[key]+'.png'),optimize=True);image.close()
    return dict(schema=1,status='source_uv_material',charts=rows,
                scope='Owned source UV surface formula; each recipe records its offline sampling adapter')


def apply_texture_free(source, plan, destination, slug):
    """Compatibility entry point; new producers use apply_source_surface."""
    return apply_source_surface(source,plan,destination,slug)


def color(albedo, gs, detail, fields, prefix, cb, recipe):
    """Original o0.rgb at the explicitly frozen zero-emission factory state."""
    if np.any(np.asarray(cb[recipe['emission_index']])[:3] != 0):
        raise ValueError('Partial color formula requires zero factory emission')
    wear = sat((gs[..., 3] - .188235298) * 1.231884)
    a, b, c, d = fields[prefix + 'WearRemap']
    wear = sat(sat(wear * b + a) * d + c)
    def dye(worn):
        tint = np.asarray(fields[prefix + ('WornAlbedoTint' if worn else 'AlbedoTint')])[:3]
        amount = sat(fields[prefix + ('WornMaterialParameters' if worn else 'MaterialParams')][0])
        return overlay(tint + (overlay(tint, detail[..., :3]) - tint) * amount, albedo[..., :3])
    old, new = dye(True), dye(False)
    gate = sat(gs[..., recipe['gate_channel']] * recipe['gate_scale'])
    if 'gate_remap' in recipe:
        r=cb[recipe['gate_remap']];gate=gate*r[1]+r[0]
    low, high = np.asarray(cb[recipe['low_tint']])[:3], np.asarray(cb[recipe['high_tint']])[:3]
    undyed = albedo[..., :3] * (low + (high - low) * gate[..., None])
    value = np.where((gs[..., 3] >= 40 / 255)[..., None], old + (new - old) * wear[..., None], undyed)
    # Keep the original GBuffer normalization, even for unusually bright input.
    value *= (1 - sat(np.max(value, axis=-1) - 1))[..., None]
    return value / np.maximum(1, np.max(value, axis=-1))[..., None]


def build(root, slug, destination=None):
    root = _project_path(Path(root))
    destination = _project_path(Path(destination)) if destination else _project_path(root / 'converted/first_person/textures/gun/uv')
    plan = read(_project_path(root / 'converted/material_plan.json'))
    from source_art_regions import selected_charts
    charts = selected_charts(root, plan['charts'])
    owned = []
    for chart in charts:
        path = _project_path(root / 'source/materials' / (chart['part']['material'] + '_Pixel.bin'))
        digest = sha(path.read_bytes()) if path.exists() else ''
        if chart['part']['render_stage'] == 'GenerateGbuffer' and digest in PROGRAMS:
            owned.append((chart, digest, PROGRAMS[digest]))
    if not owned:
        return dict(schema=1, status='not_required', charts=[])
    materials = {m['material']: m for m in read(_project_path(root / 'source/materials/materials.json'))}
    dyes = sorted(read(_project_path(root / 'source/dyes.json')), key=lambda row: row['channel'])
    if [row['channel'] for row in dyes] != ['Weapon1', 'Weapon2', 'Weapon3']:
        raise ValueError('Incomplete original dye channels')
    cache = {}
    def image(name, display):
        key = (name, display)
        if key not in cache:
            value = _project_path(np.asarray(Image.open(root / 'source/textures' / (name + '.png')).convert('RGBA'), float) / 255)
            if display:
                value[..., :3] = linear(value[..., :3])
            cache[key] = value
        return cache[key]
    target = destination / (slug + '.png')
    output = np.asarray(Image.open(target).convert('RGBA')).copy()
    before = output.copy()
    rows = []
    for chart, digest, recipe in owned:
        part = chart['part']; rx, ry, rw, rh = chart['rect']; cx, cy, cw, ch = chart['crop']; pw, ph = chart['plate_size']
        cb = np.asarray(materials[part['material']]['stages']['Pixel']['cbuffer'])
        indices = {v: i for i, v in enumerate(part['vertex_indices'])}
        source_uv = np.asarray(part['uv']); detail_uv = np.asarray(part['uv1'])
        atlas_uv = np.stack([rx + (source_uv[:, 0] * pw - cx) * rw / cw,
                             ry + (cy + ch - source_uv[:, 1] * ph) * rh / ch], axis=-1)
        covered = np.zeros((rh, rw), bool)
        for triangle in part['triangles']:
            ids = [indices[v] for v in triangle]; t = atlas_uv[ids]
            matrix = np.vstack([t.T, np.ones(3)])
            if abs(np.linalg.det(matrix)) < 1e-9:
                continue
            x0, y0 = np.maximum([rx, ry], np.floor(t.min(0)).astype(int))
            x1, y1 = np.minimum([rx + rw, ry + rh], np.ceil(t.max(0)).astype(int))
            if x1 <= x0 or y1 <= y0:
                continue
            yy, xx = np.mgrid[y0:y1, x0:x1]
            weights = np.einsum('ij,jhw->hwi', np.linalg.inv(matrix), np.array([xx + .5, yy + .5, np.ones_like(xx)]))
            inside = weights.min(-1) >= -1e-6
            if not inside.any():
                continue
            from source_dye_materials import vertex_slot
            slots = [vertex_slot(part['colour_slots'][i]) for i in ids]
            if len(set(slots)) != 1:
                raise ValueError('Varying original dye slot')
            slot = slots[0]; row = dyes[slot // 2]; fields = row['fields']
            uv = weights @ source_uv[ids]; uv[..., 1] = 1 - uv[..., 1]
            detail = weights @ detail_uv[ids]; transform = np.asarray(fields['DetailDiffuseTransform'])
            detail = detail * transform[:2] + transform[2:]
            if part.get('uv1_provenance',{}).get('convention')!='native_d3d':detail[..., 1] = 1 - detail[..., 1]
            result = color(sample(image(chart['entity'] + '_albedo', True), uv, True),
                           sample(image(chart['entity'] + '_gstack', False), uv, True),
                           sample(image(row['textures'][0], True), detail, True), fields,
                           'Primary' if slot % 2 == 0 else 'Secondary', cb, recipe)
            output[y0:y1, x0:x1, :3][inside] = np.floor(sat(srgb(result)) * 255 + .5).astype('uint8')[inside]
            covered[y0-ry:y1-ry, x0-rx:x1-rx] |= inside
        tile = output[ry:ry+rh, rx:rx+rw, :3]
        valid = covered.copy()
        for _ in range(plan.get('gutter', 4)):
            old = valid.copy()
            for dy, dx in ((0, 1), (0, -1), (1, 0), (-1, 0)):
                neighbor = np.roll(old, (dy, dx), (0, 1))
                if dy > 0: neighbor[:dy] = False
                if dy < 0: neighbor[dy:] = False
                if dx > 0: neighbor[:, :dx] = False
                if dx < 0: neighbor[:, dx:] = False
                take = ~valid & neighbor
                tile[take] = np.roll(tile.copy(), (dy, dx), (0, 1))[take]; valid |= take
        g = plan.get('gutter', 4)
        output[ry-g:ry+rh+g, rx-g:rx+rw+g, :3] = np.pad(tile, ((g, g), (g, g), (0, 0)), mode='edge')
        rows.append(dict(material=part['material'], program_sha256=digest, rect=chart['rect'],
                         covered_pixels=int(covered.sum()), unresolved=recipe['unresolved'],
                         coefficients=dict(low=cb[recipe['low_tint']].tolist(), high=cb[recipe['high_tint']].tolist())))
    Image.fromarray(output).save(target)
    report = dict(schema=1, status='partial_source_color', charts=rows,
                  changed_rgb_pixels=int(np.any(output[..., :3] != before[..., :3], axis=-1).sum()),
                  alpha_unchanged=bool(np.array_equal(output[..., 3], before[..., 3])),
                  output_sha256=sha(target.read_bytes()),
                  scope='Original base RGB at exported zero-emission state before independent view-dependent terms; normal, PBR, auxiliary emission and runtime inputs are not certified')
    write(_project_path(root / 'converted/source_partial_gear_color.json'), report)
    return report
