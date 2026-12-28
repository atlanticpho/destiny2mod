"""Source-derived PlayerGear conversion for any rigid exported weapon.

Opaque and decal materials receive owned atlas charts. Independent transparent
and refraction passes share an empty coordinate cell and retain their source
textures and per-part UV transforms in the native material profile.
"""
import argparse
import hashlib
import json
import math
from pathlib import Path
import numpy as np
from PIL import Image
from convert import read,write,mesh_owners,split_tiled_uv
from blender_source_color import require_color_inputs
from source_plates import separate_pass


def material_export_request(source):
    """Use actual renderable model materials to complete the source export."""
    source=Path(source);tags=set()
    from source_parts import renderable
    for entity in read(source/'catalog.json')['items'][0]['entities']:
        parts=read(source/'models'/f'{entity}.json');parts=[parts] if isinstance(parts,dict) else parts
        tags.update(p['material'] for p in renderable(source,entity,parts) if p['triangles'])
    path=source/'materials/materials.json';rows=read(path) if path.exists() else []
    rows=[rows] if isinstance(rows,dict) else rows;known={r['material']:r for r in rows}
    tags.update(known)
    missing=[]
    for tag in sorted(tags):
        material=known.get(tag)
        if not material or not material.get('stages') or not (source/'raw'/(tag+'.bin')).is_file():
            missing.append(tag);continue
        if any(not (source/'materials'/f'{tag}_{stage}{suffix}').is_file()
               for stage in material['stages'] for suffix in ('.bin','.hlsl')):missing.append(tag)
    return sorted(tags),missing


def configure_chart_surface(source,record):
    """Compact empty forward cells and identified UV-independent surfaces."""
    if separate_pass(record['part']):
        record.update(surface_kind='separate_forward',size=[8,8])
        return record
    if record['part']['render_stage']=='Decals':
        from source_decal_surface import recipe,native_size
        surface=recipe(source,record)
        if surface is None:raise ValueError('Unregistered source decal material: '+record['part']['material'])
        record.update(surface_kind='source_decal',source_decal_recipe=surface,size=native_size(source,record))
        return record
    if record['part']['render_stage']!='GenerateGbuffer':return record
    from source_partial_gear_color import source_surface_recipe
    procedural=source_surface_recipe(source,record)
    if procedural is not None:
        record.update(surface_kind='source_procedural',procedural_surface=procedural)
        return record
    from source_texture_free_surface import cold_surface
    surface=cold_surface(source,record)
    if surface is None:
        require_color_inputs(source,record)
    else:
        record.update(surface_kind='texture_free_cold',cold_surface=surface,size=[8,8])
    return record


def prepare(root,slug,texel_density='source_crop_1_to_1'):
    if texel_density not in (None,'source_crop_1_to_1','preview_2k'):raise ValueError('Unsupported texel density policy')
    source=root/'source';out=root/'converted'
    catalog=read(source/'catalog.json')['items'][0]
    old=read(out/'atlas_layout.json');geo_path=out/'geo_models/gun'/f'{slug}_geo.json'
    geo=read(geo_path);ids={b['index'] for b in read(source/'skeleton.json')}
    records=[];fallbacks=0
    manifest=read(source/'models.json');manifest=[manifest] if isinstance(manifest,dict) else manifest
    empty={r['entity'] for r in manifest if r['parts']==0}
    for entity in catalog['entities']:
        if entity in empty:continue
        parts=read(source/'models'/f'{entity}.json');parts=[parts] if isinstance(parts,dict) else parts
        from source_parts import renderable
        parts=renderable(source,entity,parts)
        for part in parts:
            for i,uv in enumerate(part.get('uv1',[])):
                if not all(isinstance(x,(int,float)) and math.isfinite(x) for x in uv):
                    part['uv1'][i]=part['uv'][i];fallbacks+=1
            part=split_tiled_uv(part,mesh_owners(part,ids))
            if not part['triangles']:continue
            index={int(v):i for i,v in enumerate(part['vertex_indices'])}
            used={index[int(v)] for tri in part['triangles'] for v in tri}
            w,h=old['entities'][entity][2:]
            uv=np.asarray([part['uv'][i] for i in used]);low=np.floor(uv.min(axis=0)*[w,h]).astype(int)
            high=np.ceil(uv.max(axis=0)*[w,h]).astype(int)
            high=np.maximum(low+1,high);size=(high-low).tolist()
            records.append(configure_chart_surface(source,dict(key=f"{entity}_{part['index']}",entity=entity,part=part,
                                crop=[*low.tolist(),*size],plate_size=[w,h],size=size)))
    if not records:raise ValueError('No renderable material parts')
    from atlas_budget import layout,native_layout
    # Production export preserves source density. A 2K downsample is only an
    # explicit preview request; neither omitted arguments nor None select it.
    native=texel_density!='preview_2k'
    width,height=native_layout(records) if native else layout(records)
    by_key={r['key'].lower():r for r in records}
    for bone in geo['minecraft:geometry'][0]['bones']:
        mesh=bone.get('poly_mesh')
        if not mesh:continue
        key=bone['name'][5:].rsplit('_',1)[0];record=by_key[key]
        ax,ay,aw,ah=old['entities'][record['entity']];cx,cy,cw,ch=record['crop'];x,y,rw,rh=record['rect']
        mesh['uvs']=[[(x+((u*old['width']-ax)-cx)*rw/cw)/width,
                     1-(y+((1-v)*old['height']-ay-(ah-cy-ch))*rh/ch)/height] for u,v in mesh['uvs']]
        if record.get('surface_kind')=='source_decal' and record.get('_decal_palette'):
            from source_decal_surface import apply_palette_uvs
            apply_palette_uvs(bone,record,(width,height),ids)
    desc=geo['minecraft:geometry'][0]['description'];desc.update(texture_width=width,texture_height=height)
    write(geo_path,geo)
    dest=out/'textures/gun/uv';dest.mkdir(parents=True,exist_ok=True)
    for channel,name in [('albedo',slug),('normal',slug+'_base_normal')]:
        atlas=Image.new('RGBA',(width,height),(0,0,0,0))
        for r in records:
            cx,cy,cw,ch=r['crop'];pw,ph=r['plate_size'];x,y,w,h=r['rect']
            if separate_pass(r['part']):
                value=(0,0,0,0) if channel=='albedo' else (128,128,255,0)
                atlas.paste(value,(x,y,x+w,y+h));continue
            if r.get('surface_kind')=='source_decal':continue
            if r.get('surface_kind') in ('texture_free_procedural','source_procedural'):continue
            if r.get('surface_kind')=='texture_free_cold':
                value=r['cold_surface']['rgba8']['color' if channel=='albedo' else 'n']
                atlas.paste(tuple(value),(x,y,x+w,y+h));continue
            from source_plates import plate
            with plate(source,r['entity'],channel,[r['part']]) as image:
                tile=image.convert('RGBA').crop((cx,ph-cy-ch,cx+cw,ph-cy))
                if tile.size!=(w,h):
                    if native:raise ValueError('Native material chart would be resampled')
                    tile=tile.resize((w,h),Image.Resampling.LANCZOS)
                atlas.paste(tile,(x,y))
        atlas.save(dest/f'{name}.png')
    report=dict(schema=2,weapon=slug,inventory_hash=catalog['inventory_hash'],width=width,height=height,
                uv_layout='native_density_maxrects' if native else 'cropped_material_charts_maxrects_2k',gutter=4,
                occupied_fraction=sum(w*h for x,y,w,h in {tuple(r['rect']) for r in records})/(width*height),
                charts=records,detail_uv_fallbacks=fallbacks,
                custom_surfaces=[dict(entity=r['entity'],part=r['part']['index'],material=r['part']['material'])
                                 for r in records if r['part']['render_stage']!='GenerateGbuffer'])
    report['texel_density']='source_crop_1_to_1' if native else 'preview_2k'
    write(out/'material_plan.json',report)
    print('MATERIAL_PLAN',slug,len(records),'charts',width,height,flush=True)


def pack(root,slug):
    out=root/'converted';dest=out/'textures/gun/uv';plan=read(out/'material_plan.json')
    def load(suffix):return np.array(Image.open(dest/f'{slug}_{suffix}.png').convert('RGBA'))
    color=np.array(Image.open(dest/f'{slug}.png').convert('RGBA'))
    baked={k:load('baked_'+k) for k in ('color','alpha','metal','rough','emission','normal')}
    normal=load('base_normal');rough=np.full(color.shape[:2],180,np.uint8);metal=np.zeros_like(rough)
    emission=np.zeros_like(color)
    uniform=[r for r in plan['charts'] if r.get('surface_kind')=='texture_free_cold']
    procedural_charts=[r for r in plan['charts'] if r.get('surface_kind') in ('texture_free_procedural','source_procedural')]
    decal_charts=[r for r in plan['charts'] if r['part']['render_stage']=='Decals']
    extra={'_i':np.zeros_like(color),'_dye_base':np.zeros_like(color)} if uniform or procedural_charts or decal_charts else {}
    custom={(r['entity'],r['part']['index']) for r in plan['charts'] if r['part']['render_stage']!='GenerateGbuffer'}
    for r in plan['charts']:
        if r.get('surface_kind') in ('texture_free_cold','texture_free_procedural','source_procedural'):continue
        if (r['entity'],r['part']['index']) in custom:continue
        x,y,w,h=r['rect'];s=np.s_[y:y+h,x:x+w]
        color[s][...,:3]=baked['color'][s][...,:3];color[s][...,3]=baked['alpha'][s][...,0]
        rough[s]=baked['rough'][s][...,0];metal[s]=baked['metal'][s][...,0]
        normal[s]=baked['normal'][s];emission[s][...,:3]=baked['emission'][s][...,:3]
    n=np.full_like(normal,255);n[...,:2]=normal[...,:2];n[color[...,3]==0]=[128,128,255,255]
    source_color=read(out/'source_color_bake.json') if (out/'source_color_bake.json').exists() else {'charts':[]}
    native_color_keys={r['key'] for r in source_color['charts']}
    for r in plan['charts']:
        if separate_pass(r['part']):continue
        if r.get('surface_kind') in ('texture_free_cold','texture_free_procedural','source_procedural'):continue
        if r['key'] not in native_color_keys:continue
        cx,cy,cw,ch=r['crop'];pw,ph=r['plate_size'];x,y,w,h=r['rect']
        with Image.open(root/'source/textures'/f"{r['entity']}_gstack.png") as im:
            ao=im.convert('RGBA').getchannel('R').crop((cx,ph-cy-ch,cx+cw,ph-cy)).resize((w,h),Image.Resampling.BILINEAR)
            n[y:y+h,x:x+w,2]=np.asarray(ao)
    s=np.zeros_like(color);s[...,0]=255-rough;s[...,1]=np.where(metal>=128,255,10)
    radiance=emission[...,:3].max(axis=2).astype(np.float32)/255
    radiance=np.where(radiance<=.04045,radiance/12.92,((radiance+.055)/1.055)**2.4)
    s[...,3]=np.rint(radiance*254).astype(np.uint8);s[...,3][s[...,3]==0]=255
    s[color[...,3]==0]=[0,10,0,255]
    emission[...,3]=np.where((emission[...,:3].max(axis=2)>0)&(color[...,3]>0),color[...,3],0)
    channels={'color':color,'n':n,'s':s,'r':rough,'m':metal,'emission':emission,
              'i':extra.get('_i'),'dye_base':extra.get('_dye_base')}
    for r in uniform:
        x,y,w,h=r['rect'];area=np.s_[y:y+h,x:x+w]
        for key,data in channels.items():
            value=r['cold_surface']['rgba8'][key]
            data[area]=value[0] if data.ndim==2 else value
    if decal_charts:
        from source_decal_surface import decal_tiles
        for r in decal_charts:
            x,y,w,h=r['rect'];area=np.s_[y:y+h,x:x+w]
            tiles=decal_tiles(root/'source',r,native=False)
            try:
                for key,data in channels.items():
                    if data is None:continue
                    if tiles[key].size!=(w,h):raise ValueError('Source decal tile differs from its chart')
                    value=np.asarray(tiles[key]);data[area]=value[...,0] if data.ndim==2 else value
            finally:
                for tile in tiles.values():tile.close()
    empty=dict(color=(0,0,0,0),n=(128,128,255,255),s=(0,10,0,255),
               r=255,m=0,emission=(0,0,0,0),i=(0,0,0,0),dye_base=(0,0,0,0))
    for r in plan['charts']:
        if not separate_pass(r['part']):continue
        x,y,w,h=r['rect'];area=np.s_[y:y+h,x:x+w]
        for key,data in channels.items():
            if data is not None:data[area]=empty[key]
    for suffix,data in [('',color),('_n',n),('_s',s),('_r',rough),('_m',metal),('_emission',emission),*extra.items()]:
        # Extrude each chart separately. Filtering may not sample another material.
        for r in plan['charts']:
            x,y,w,h=r['rect'];g=plan.get('gutter',4)
            tile=data[y:y+h,x:x+w].copy()
            pads=((g,g),(g,g))+(((0,0),) if data.ndim==3 else ())
            data[y-g:y+h+g,x-g:x+w+g]=np.pad(tile,pads,mode='edge')
        Image.fromarray(data).save(dest/f'{slug}{suffix}.png',optimize=True)
    from source_partial_gear_color import apply_source_surface
    procedural=apply_source_surface(root/'source',plan,dest,slug)
    mask=color[...,3]>127
    report=dict(weapon=slug,method='source dyes + PlayerGear shader reconstruction',
                complete=not custom and not plan['detail_uv_fallbacks'],custom_surfaces=plan['custom_surfaces'],
                original_shader_parity_verified=False,
                procedural_surfaces=procedural,
                source_color_bake=source_color,
                emission_compositing='Minecraft base atlas excludes native self-emission; EYES adds the independent source emissive color once',
                emission_hdr_adapter='E / max(1, max(E.rgb)) preserves native hue in the LDR PNG; native HDR brightness and scene exposure are not reproduced',
                native_color_evidence=f'{slug}_baked_native_color.png' if source_color.get('native_color_evidence') else None,
                scope='Common PlayerGear surface bake; custom shader programs and in-game lighting not validated',
                detail_uv_fallbacks=plan['detail_uv_fallbacks'],size=[plan['width'],plan['height']],
                labpbr='1.3',normal='baked PlayerGear normal XY; native-color charts use source gstack R as LabPBR AO B; remaining AO and height 255',
                metal_pixels=int(((metal>=128)&mask).sum()),dielectric_pixels=int(((metal<128)&mask).sum()),
                roughness_levels=int(len(np.unique(rough[mask]))),
                files={p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in dest.glob(f'{slug}*.png')})
    write(out/'material_plan.json',plan)
    write(out/'material_report.json',report);print('MATERIAL_PACK',slug,report['roughness_levels'],'roughness levels',flush=True)


def apply_native_decals(source,plan,destination,slug):
    """Restore source decals after the common factory rebuilds native channels."""
    charts=[r for r in plan['charts'] if r['part']['render_stage']=='Decals']
    if not charts:return dict(charts=[])
    from source_decal_surface import decal_tiles
    destination=Path(destination)
    suffixes=dict(color='',n='_n',s='_s',r='_r',m='_m',i='_i',emission='_emission',dye_base='_dye_base')
    images={};rows=[];gutter=plan.get('gutter',4)
    try:
        for key,suffix in suffixes.items():
            with Image.open(destination/(slug+suffix+'.png')) as image:images[key]=image.convert('RGBA')
        for record in charts:
            x,y,w,h=record['rect'];tiles=decal_tiles(source,record,native=True)
            try:
                for key,image in images.items():
                    tile=tiles[key]
                    if tile.size!=(w,h):raise ValueError('Source decal tile differs from its chart')
                    padded=Image.fromarray(np.pad(np.asarray(tile),((gutter,gutter),(gutter,gutter),(0,0)),mode='edge'))
                    image.paste(padded,(x-gutter,y-gutter));padded.close()
            finally:
                for tile in tiles.values():tile.close()
            rows.append(dict(key=record['key'],material=record['part']['material'],rect=record['rect']))
        for key,image in images.items():image.save(destination/(slug+suffixes[key]+'.png'),optimize=True)
    finally:
        for image in images.values():image.close()
    return dict(charts=rows,route='original source decal program; factory snapshot, separate from entity plate')


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('stage',choices=['prepare','pack']);p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--texel-density',choices=['source_crop_1_to_1','preview_2k'],default='source_crop_1_to_1')
    a=p.parse_args()
    if a.stage=='prepare':prepare(a.root,a.weapon,texel_density=a.texel_density)
    else:pack(a.root,a.weapon)
