"""Rebuild current materials at source crop density, in an isolated staging root.

Animations, positions, hierarchy, sockets and source files stay byte-identical.
The atlas may exceed 2K because each owned source plate retains its own pixels.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,copy,os,shutil,subprocess
from pathlib import Path
from PIL import Image
from source_motion import read,write,sha
from atlas_budget import native_layout
from material_pipeline import pack,configure_chart_surface
from source_plates import plate
from source_dye_materials import build as dyes
from source_thermal_body import build as thermal
from source_surface_emission import bind as emission
from source_sword_visual import references
from shared_textures import install_references

REPO=_project_path(Path(__file__)).resolve().parents[2]
SUFFIXES=['','_n','_s','_r','_m','_i','_emission','_dye_base']


def release_input_link(link,target):
    # Drop only this stage's verified read-only junction, never its source.
    if link.is_junction():
        if link.resolve()!=Path(target).resolve():raise ValueError('Stage input junction changed target')
        link.rmdir()

def remap_geo(doc,old,new):
    by={c['key'].lower():c for c in new['charts']}
    for geo in doc['minecraft:geometry']:
        geo['description'].update(texture_width=new['width'],texture_height=new['height'])
        for bone in geo['bones']:
            mesh=bone.get('poly_mesh')
            if not mesh:continue
            chart=_chart_for_bone(old,bone['name']);a=chart['rect'];b=by[chart['key'].lower()]['rect']
            mesh['uvs']=[[(b[0]+(u*old['width']-a[0])*b[2]/a[2])/new['width'],
                1-(b[1]+((1-v)*old['height']-a[1])*b[3]/a[3])/new['height']] for u,v in mesh['uvs']]
    return doc

def remap_layer(layer,old,new):
    if not layer.get('bones'):return
    keys={_chart_for_bone(old,n)['key'].lower() for n in layer['bones'] if n.startswith('mesh_')}
    if len(keys)!=1:raise ValueError('Multiple charts in a single source layer')
    key=next(iter(keys));a=next(c for c in old['charts'] if c['key'].lower()==key)['rect'];b=next(c for c in new['charts'] if c['key'].lower()==key)['rect']
    # Original atlas UV = scale * rebuilt atlas UV + bias.
    su=new['width']*a[2]/b[2]/old['width'];sv=new['height']*a[3]/b[3]/old['height']
    bu=(a[0]-b[0]*a[2]/b[2])/old['width'];bv=1-(a[1]+(new['height']-b[1])*a[3]/b[3])/old['height']
    if layer.get('uv_transform'):
        u,v,x,y=layer['uv_transform'];layer['uv_transform']=[u*su,v*sv,u*bu+x,v*bv+y]
    if 'atlas_rect' in layer:layer['atlas_rect']=b

def prepare_stage(source,work,resources):
    source=_project_path(Path(source)).resolve();work=_project_path(Path(work)).resolve();resources=_project_path(Path(resources)).resolve();slug='weapon_'+source.name
    root=work/source.name;root.mkdir(parents=True,exist_ok=False);out=_project_path(root/'converted/current_runtime');shared=source.parent/'_shared'
    # No source-writing converter runs below. A local junction only avoids
    # duplicating native binaries; all generated paths are in this new root.
    subprocess.run(['powershell','-NoProfile','-Command',"New-Item -ItemType Junction -Path '"+str(_project_path(root/'source'))+"' -Target '"+str(source/'source')+"' | Out-Null"],check=True)
    for name in ['api_inventory.json']:
        shutil.copy2(source/name,_project_path(root/name))
    shutil.copytree(source/'converted/current_runtime',out)
    for name in ['rig.json','source_lens_assets.json']:
        p=source/'converted'/name
        if p.exists():shutil.copy2(p,_project_path(root/'converted'/name))
    old=read(source/'converted/material_plan.json');new=copy.deepcopy(old)
    for chart in new['charts']:
        chart['size']=chart['crop'][2:]
        configure_chart_surface(_project_path(root/'source'),chart)
    new['width'],new['height']=native_layout(new['charts'])
    new.update(texel_density='source_crop_1_to_1',uv_layout='native_density_maxrects',
               source_plan_sha256=sha((source/'converted/material_plan.json').read_bytes()))
    write(_project_path(root/'converted/material_plan.json'),new);write(_project_path(root/'before_plan.json'),old)
    assets=resources/'assets/destiny2_gunpack'
    # Production is the authoritative input for independently installed body
    # layers; do not regress them to an older conversion cache.
    for folder in ['native','textures/gun/uv','geo_models/gun']:
        for p in (assets/folder).glob(slug+'*'):
            if p.is_file():dest=out/folder/p.name;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dest)
    g=out/'geo_models/gun'/(slug+'_geo.json');original_geo=read(g);write(_project_path(root/'before_geo.json'),original_geo)
    write(g,remap_geo(copy.deepcopy(original_geo),old,new))
    dest=_project_path(root/'converted/textures/gun/uv');dest.mkdir(parents=True)
    for channel,name in [('albedo',slug),('normal',slug+'_base_normal')]:
        atlas=Image.new('RGBA',(new['width'],new['height']))
        for r in new['charts']:
            cx,cy,cw,ch=r['crop'];pw,ph=r['plate_size'];x,y,w,h=r['rect']
            if r.get('surface_kind')=='texture_free_cold':
                value=r['cold_surface']['rgba8']['color' if channel=='albedo' else 'n']
                atlas.paste(tuple(value),(x,y,x+w,y+h));continue
            with plate(_project_path(root/'source'),r['entity'],channel,[r['part']]) as im:
                if im.size!=(pw,ph):raise ValueError('Source plate dimension differs from original plan')
                tile=im.convert('RGBA').crop((cx,ph-cy-ch,cx+cw,ph-cy));assert tile.size==(w,h)
                atlas.paste(tile,(x,y))
        atlas.save(dest/(name+'.png'))
    return root,old,new,original_geo


def run(source,work,resources,resume=False):
    source=_project_path(Path(source)).resolve();work=_project_path(Path(work)).resolve();resources=_project_path(Path(resources)).resolve();slug='weapon_'+source.name
    root=work/source.name
    if resume:
        old=read(root/'before_plan.json');new=read(root/'converted/material_plan.json');original_geo=read(root/'before_geo.json')
    else:
        root,old,new,original_geo=prepare_stage(source,work,resources)
    out=root/'converted/current_runtime';dest=root/'converted/textures/gun/uv';shared=source.parent/'_shared'
    assets=resources/'assets/destiny2_gunpack';g=out/'geo_models/gun'/(slug+'_geo.json')
    library=_project_path(Path(os.environ['APPDATA']))/'Blender Foundation/Blender/4.3/scripts/addons/D2MapImporter/blends/D2GearShader.blend'
    with (_project_path(root/'blender.log')).open('w',encoding='utf8') as log:
        subprocess.run(['E:/Blender 4.3/blender.exe','--background','--factory-startup','--threads','2','--python-exit-code','1','--python',str(_project_path(REPO/'tools/weapon_pipeline/blender_materials.py')),'--',str(root),slug,str(library)],stdout=log,stderr=subprocess.STDOUT,check=True)
    pack(root,slug)
    for suffix in SUFFIXES:
        p=dest/(slug+suffix+'.png')
        if p.exists():shutil.copy2(p,out/'textures/gun/uv'/p.name)
    # Material-index output is regenerated by the owned source dye compiler.
    dyes(root,slug,shared,output_directory=out)
    lens=out/'native'/(slug+'_lens.json');profile=read(lens)
    thermal_materials=sorted({l['material'] for l in profile['layers'] if l.get('gear_variant')==87})
    for layer in profile['layers']:
        if layer.get('gear_variant')!=87:remap_layer(layer,old,new)
    for layer in profile.get('distortions',[]):remap_layer(layer,old,new)
    write(lens,profile)
    route=out/'native'/(slug+'_surface_routes.json')
    if route.exists():
        routes=read(route)
        for r in routes['routes']:
            r['rect']=next(c['rect'] for c in new['charts'] if c['entity']==r['entity'] and c['part']['index']==r['part'])
        for suffix in ['', '_emission']:
            p=out/'textures/gun/uv'/(slug+suffix+'.png');im=Image.open(p).convert('RGBA')
            for r in routes['routes']:
                if r['material'] in thermal_materials:continue
                x,y,w,h=r['rect'];im.paste((0,0,0,0),(x,y,x+w,y+h))
            im.save(p)
        write(route,routes)
    if thermal_materials:thermal(source.name,asset_root=out,source_root=root,report_root=_project_path(root/'proofs'),include_materials=thermal_materials)
    emission(out/'textures/gun/uv',slug)
    return install_stage(source,work,resources)


def install_stage(source,work,resources):
    """Deliver the completed atlas without repeating its source bake."""
    source=_project_path(Path(source)).resolve();resources=_project_path(Path(resources)).resolve()
    root=_project_path(Path(work)).resolve()/source.name;slug='weapon_'+source.name
    out=root/'converted/current_runtime';assets=resources/'assets/destiny2_gunpack';shared=source.parent/'_shared'
    new=read(root/'converted/material_plan.json');original_geo=read(root/'before_geo.json')
    g=out/'geo_models/gun'/(slug+'_geo.json');lens=out/'native'/(slug+'_lens.json');route=out/'native'/(slug+'_surface_routes.json')
    # Restore precisely the existing motion/position/hierarchy contract.
    check=read(g)
    for a,b in zip(original_geo['minecraft:geometry'][0]['bones'],check['minecraft:geometry'][0]['bones']):
        aa=copy.deepcopy(a);bb=copy.deepcopy(b)
        if 'poly_mesh' in aa:aa['poly_mesh'].pop('uvs');bb['poly_mesh'].pop('uvs')
        if aa!=bb:raise ValueError('Non-UV model change')
    dye=read(out/'textures/gun/uv'/(slug+'.dye.json'))
    from package_current_weapon import runtime_texture_files
    display=read(out/'display/guns'/(slug+'_display.json'))
    documents=[read(p) for folder in ('native','display/guns','geo_models/gun')
               for p in (out/folder).rglob('*.json')]
    texture_files,texture_dependencies=runtime_texture_files(out,documents,
        [display[k] for k in ('texture','slot','hud') if k in display])
    deps={r['content_sha256']:r for r in references([
        read(_project_path(root/'converted/source_dye_materials.json'))['shared_textures'],read(lens)])}
    deps.update(texture_dependencies)
    install_references(list(deps.values()),shared,resources)
    changes=[]
    copies=[(p,assets/p.relative_to(out)) for p in (g,lens,route) if p.is_file()]
    copies.extend((p,resources/relative) for p,relative in texture_files)
    for p,target in copies:
        if not p.is_file():continue
        before=sha(target.read_bytes()) if target.exists() else None
        backup=_project_path(root/'before_resources'/target.relative_to(resources));backup.parent.mkdir(parents=True,exist_ok=True)
        if target.exists():shutil.copy2(target,backup)
        target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,target)
        changes.append(dict(path=str(target),before=before,sha256=sha(target.read_bytes())))
    for digest in deps:
        p=resources/'assets/destiny2_shared/textures/by_content'/(digest+'.png')
        changes.append(dict(path=str(p),sha256=sha(p.read_bytes())))
    result=dict(weapon=slug,stage=str(root),atlas=[new['width'],new['height']],charts=[dict(key=c['key'],source_crop=c['crop'][2:],runtime_crop=c['rect'][2:]) for c in new['charts']],changes=changes,source_pixels_resampled=False,client_verified=False)
    write(_project_path(root/'receipt.json'),result)
    release_input_link(root/'source',source/'source')
    print('NATIVE_DENSITY_READY',slug,result['atlas'],flush=True);return result

def _material_donors(source, supplied, tags, admitted_programs=()):
    """Admit metadata only from the same complete raw material bytes."""
    from source_dye_recipes import PROGRAMS
    from source_texture_free_surface import PROGRAMS as UNIFORM_PROGRAMS
    from source_gear_shell import PROGRAMS as SHELL_PROGRAMS
    from source_partial_gear_color import SOURCE_SURFACE_PROGRAMS
    regular=set(PROGRAMS)|set(SHELL_PROGRAMS)|set(UNIFORM_PROGRAMS)|set(SOURCE_SURFACE_PROGRAMS)
    accepted=regular|set(admitted_programs)
    rows=[]
    own=source/'source/materials/materials.json'
    if own.exists():
        rows.extend(dict(material=m['material'],source_root=str(source),metadata_path=str(own),record_index=i)
                    for i,m in enumerate(read(own)) if m['material'] in tags)
    for item in supplied or []:
        path=_project_path(Path(item)).resolve()
        if path.is_file():
            document=read(path)
            if not isinstance(document,dict) or 'records' not in document:raise ValueError('Material donor index requires records')
            rows.extend(r for r in document['records'] if r.get('material') in tags)
        else:
            catalog=path/'source/materials/materials.json'
            if not catalog.is_file():raise FileNotFoundError(catalog)
            rows.extend(dict(material=m['material'],source_root=str(path),metadata_path=str(catalog),record_index=i)
                        for i,m in enumerate(read(catalog)) if m['material'] in tags)
    metadata={};result={}
    # A later explicit material source can contain newly extracted texture
    # metadata. Admit it first, with the same raw/material/program checks.
    for row in reversed(rows):
        tag=row['material']
        if tag in result:continue
        owned=source/'source/raw'/(tag+'.bin')
        donor=_project_path(Path(row['source_root']))
        raw=donor/'source/raw'/(tag+'.bin')
        binary=_project_path(Path(row.get('pixel_bin') or donor/'source/materials'/(tag+'_Pixel.bin')))
        hlsl=_project_path(Path(row.get('pixel_hlsl') or donor/'source/materials'/(tag+'_Pixel.hlsl')))
        if not all(p.is_file() for p in (owned,raw,binary,hlsl)):continue
        raw_bytes=owned.read_bytes()
        if raw_bytes!=raw.read_bytes():continue
        digest=sha(binary.read_bytes())
        if digest not in accepted:continue
        if row.get('raw_sha256') and row['raw_sha256']!=sha(raw_bytes):continue
        if row.get('pixel_sha256') and row['pixel_sha256']!=digest:continue
        path=_project_path(Path(row.get('metadata_path') or donor/'source/materials/materials.json'))
        if path not in metadata:metadata[path]=read(path)
        candidates=metadata[path]
        index=row.get('record_index')
        material=candidates[index] if index is not None else next(m for m in candidates if m['material']==tag)
        if material['material']!=tag or 'Pixel' not in material.get('stages',{}):continue
        result[tag]=dict(material=copy.deepcopy(material),binary=binary,hlsl=hlsl,program=digest,
                         source_root=str(donor),raw_sha256=sha(raw_bytes),uniform=digest in UNIFORM_PROGRAMS,
                         opaque_only=digest not in regular)
    return result


def _unique_charts(plan):
    result={}
    for chart in plan['charts']:
        key=chart['key'].lower()
        if key in result:
            other=result[key]
            if chart['rect']!=other['rect'] or chart['crop']!=other['crop']:
                raise ValueError('Ambiguous current chart key: '+chart['key'])
        else:result[key]=chart
    return result


def _chart_for_bone(plan,name):
    explicit=[c for c in plan['charts'] if name in c.get('bone_names',[])]
    if explicit:return explicit[0]
    key=name[5:].rsplit('_',1)[0].lower()
    return next(c for c in plan['charts'] if c['key'].lower()==key)


def _partition_current_chart(chart,names,reference,current,extent,actual):
    """A rigid source part may have been packed separately for each mesh owner."""
    import numpy as np
    from convert import mesh_owners
    part=chart['part'];count=len(part['vertex_indices'])
    bone_ids={int(i) for row in part['weights'] for i in row['indices']}
    owners=mesh_owners(part,bone_ids)
    if owners is None:return None
    lookup={int(v):i for i,v in enumerate(part['vertex_indices'])};output=[]
    for name in names:
        try:owner=int(name.rsplit('_',1)[1])
        except ValueError:return None
        selected=[i for i,value in enumerate(owners) if value==owner]
        selected_ids=set(selected);sub=copy.deepcopy(part)
        for field,value in part.items():
            if field!='triangles' and isinstance(value,list) and len(value)==count:
                sub[field]=[copy.deepcopy(value[i]) for i in selected]
        sub['triangles']=[tri for tri in part['triangles'] if all(lookup[int(v)] in selected_ids for v in tri)]
        uv=np.asarray(sub['uv'],dtype=float);pw,ph=chart['plate_size']
        a=np.asarray(reference[name]['uvs'],dtype=float)
        b=np.asarray(current[name]['uvs'],dtype=float)
        if uv.shape!=a.shape or not sub['triangles']:return None
        cx,cy,cw,ch=chart['crop'];rx,ry,rw,rh=chart['rect']
        predicted=np.stack([rx+(uv[:,0]*pw-cx)*rw/cw,ry+(cy+ch-uv[:,1]*ph)*rh/ch],axis=-1)
        a=a*[extent[0],-extent[1]]+[0,extent[1]]
        if float(np.max(abs(a-predicted)))>1e-5:return None
        low=np.floor(uv.min(0)*[pw,ph]).astype(int);high=np.ceil(uv.max(0)*[pw,ph]).astype(int)
        native=uv*[pw,-ph]+[0,ph];b=b*[actual[0],-actual[1]]+[0,actual[1]]
        bounds=[];scales=[];error=0.
        for axis in range(2):
            x=native[:,axis];y=b[:,axis];dx=x-x.mean();divisor=float(dx@dx)
            if divisor<1e-16:return None
            scale=float(dx@(y-y.mean())/divisor);bias=float(y.mean()-scale*x.mean())
            error=max(error,float(np.max(abs(y-(scale*x+bias)))))
            start=low[0] if axis==0 else ph-high[1];end=high[0] if axis==0 else ph-low[1]
            left=scale*start+bias;right=scale*end+bias
            if scale<=0 or error>1e-5 or max(abs(left-round(left)),abs(right-round(right)))>1e-4:return None
            bounds.append((round(left),round(right)));scales.append(scale)
        rect=[bounds[0][0],bounds[1][0],bounds[0][1]-bounds[0][0],bounds[1][1]-bounds[1][0]]
        result=copy.deepcopy(chart)
        result.update(key=chart['key']+'__owner_'+str(owner),source_chart_key=chart['key'],bone_names=[name],
                      part=sub,crop=[int(low[0]),int(low[1]),int(high[0]-low[0]),int(high[1]-low[1])],rect=rect,
                      installed_uv_affine=dict(scale=scales,max_uv_error_pixels=error))
        output.append(result)
    return output


def _validate_current_plan(source,plan,geometry):
    """Recover the installed rectangles from paired UV vertices when repacked."""
    import numpy as np
    extent=[plan['width'],plan['height']]
    actual=[geometry['minecraft:geometry'][0]['description'][k] for k in ('texture_width','texture_height')]
    if any([g['description']['texture_width'],g['description']['texture_height']]!=actual
           for g in geometry['minecraft:geometry']):raise ValueError('Mixed installed atlas extents')
    current={b['name']:b['poly_mesh'] for g in geometry['minecraft:geometry'] for b in g['bones'] if b.get('poly_mesh')}
    references=[]
    for folder in ('geo_models/gun','first_person/geo_models/gun','current_runtime/geo_models/gun'):
        for path in (source/'converted'/folder).glob('*.json'):
            doc=read(path)
            if any([g['description']['texture_width'],g['description']['texture_height']]!=extent
                   for g in doc.get('minecraft:geometry',[])):continue
            reference={b['name']:b['poly_mesh'] for g in doc['minecraft:geometry'] for b in g['bones'] if b.get('poly_mesh')}
            if not current.keys()<=reference.keys():continue
            if actual==extent and all(current[name]['uvs']==reference[name]['uvs'] for name in current):
                return copy.deepcopy(plan)
            # Paired vertices are evidence only if all mesh data except UVs
            # agree. Bone pivots/hierarchy remain owned by the installed model.
            if all({k:v for k,v in current[n].items() if k!='uvs'}==
                   {k:v for k,v in reference[n].items() if k!='uvs'} for n in current):
                references.append((path,reference))
    for path,reference in references:
        pairs={}
        for name,mesh in current.items():
            key=name[5:].rsplit('_',1)[0].lower()
            a=np.asarray(reference[name]['uvs'],dtype=float);b=np.asarray(mesh['uvs'],dtype=float)
            if a.shape!=b.shape or a.ndim!=2 or a.shape[1]!=2:break
            a=a*[extent[0],-extent[1]]+[0,extent[1]]
            b=b*[actual[0],-actual[1]]+[0,actual[1]]
            pairs.setdefault(key,[]).append((a,b))
        else:
            result=copy.deepcopy(plan);proof=[];valid=True;charts=[]
            for chart in result['charts']:
                parts=pairs.get(chart['key'].lower())
                if not parts:valid=False;break
                source_uv=np.concatenate([p[0] for p in parts]);installed_uv=np.concatenate([p[1] for p in parts])
                bounds=[];scales=[];error=0.
                for axis in range(2):
                    x=source_uv[:,axis];y=installed_uv[:,axis];dx=x-x.mean()
                    divisor=float(dx@dx)
                    if divisor<1e-16:valid=False;break
                    scale=float(dx@(y-y.mean())/divisor);bias=float(y.mean()-scale*x.mean())
                    error=max(error,float(np.max(abs(y-(scale*x+bias)))))
                    a=scale*chart['rect'][axis]+bias;b=a+scale*chart['rect'][axis+2]
                    if scale<=0 or error>1e-5 or max(abs(a-round(a)),abs(b-round(b)))>1e-4:
                        valid=False;break
                    bounds.append((round(a),round(b)));scales.append(scale)
                if not valid:
                    names=[n for n in current if n[5:].rsplit('_',1)[0].lower()==chart['key'].lower()]
                    partitions=_partition_current_chart(chart,names,reference,current,extent,actual) if len(names)>1 else None
                    if not partitions:break
                    charts.extend(partitions);proof.extend(dict(key=p['key'],**p['installed_uv_affine']) for p in partitions)
                    valid=True;continue
                x,y=bounds[0][0],bounds[1][0];w=bounds[0][1]-x;h=bounds[1][1]-y;g=plan.get('gutter',4)
                if min(w,h)<=0 or x<g or y<g or x+w+g>actual[0] or y+h+g>actual[1]:
                    valid=False;break
                chart['rect']=[x,y,w,h]
                charts.append(chart)
                proof.append(dict(key=chart['key'],scale=scales,max_uv_error_pixels=error))
            if valid:
                result.update(charts=charts,width=actual[0],height=actual[1],
                              installed_uv_provenance=dict(kind='paired_source_mesh_uv_affine',
                                                          reference=str(path),charts=proof))
                return result
    raise ValueError('Installed UVs have no proven source chart correspondence')


def _paste_chart(image,tile,rect,gutter):
    import numpy as np
    x,y,w,h=rect
    if tile.size!=(w,h):raise ValueError('Chart pixels would be resized')
    padded=Image.fromarray(np.pad(np.asarray(tile.convert('RGBA')),
                                 ((gutter,gutter),(gutter,gutter),(0,0)),mode='edge'))
    image.paste(padded,(x-gutter,y-gutter));padded.close()


def _move_chart(image,previous,before,after,gutter):
    ax,ay,aw,ah=before;bx,by,bw,bh=after
    if (aw,ah)!=(bw,bh):raise ValueError('Preserved chart changed pixel density')
    tile=previous.crop((ax-gutter,ay-gutter,ax+aw+gutter,ay+ah+gutter))
    image.paste(tile,(bx-gutter,by-gutter))
    if image.crop((bx-gutter,by-gutter,bx+bw+gutter,by+bh+gutter)).tobytes()!=tile.tobytes():
        raise ValueError('Preserved chart pixels changed')
    tile.close()


def _dye_triangles(record):
    from source_dye_materials import vertex_slot
    part=record['part'];x,y,w,h=record['rect'];cx,cy,cw,ch=record['crop'];pw,ph=record['plate_size']
    indices={int(v):i for i,v in enumerate(part['vertex_indices'])};triangles=[]
    for triangle in part['triangles']:
        vertices=[indices[int(v)] for v in triangle]
        slots=[vertex_slot(part['colour_slots'][i]) for i in vertices]
        if len(set(slots))!=1:raise ValueError('Dye slot varies within the source triangle')
        atlas=[c for i in vertices for c in (x+(part['uv'][i][0]*pw-cx)*w/cw,
                                           y+(cy+ch-part['uv'][i][1]*ph)*h/ch)]
        detail=[c for i in vertices for c in part['uv1'][i]]
        triangles.append([round(c,7) for c in atlas+detail]+[slots[0]])
    return triangles


def _source_dye_chart(source,record):
    """Describe an owned common chart using the formal dye compiler's readers."""
    import re
    from source_dye_recipes import PROGRAMS
    from source_gear_shell import PROGRAMS as SHELL_PROGRAMS
    from source_dye_materials import normal_decode,base_metallic_scale_bias
    part=record['part'];tag=part['material']
    path=source/'materials'/(tag+'_Pixel.bin');digest=sha(path.read_bytes())
    recipe=PROGRAMS.get(digest)
    if recipe is None or digest in SHELL_PROGRAMS or part['render_stage']!='GenerateGbuffer':return None
    stage=next(m for m in read(source/'materials/materials.json') if m['material']==tag)['stages']['Pixel']
    cb=stage['cbuffer'];hlsl=(source/'materials'/(tag+'_Pixel.hlsl')).read_text(encoding='utf-8-sig')
    e=recipe.get('emission');emission=None
    if e:
        gain=cb[e['cb_index']][0] if e['kind']=='dye' else 1
        if 'multiplier_cb_index' in e:gain*=cb[e['multiplier_cb_index']][0]
        emission=dict(kind=e['kind'],dynamic=e.get('dynamic',False),gain=gain,
                      mask_power=e.get('mask_power',1),color=cb[e['cb_index']][:3])
    index=re.search(r'cb0\[(\d+)\]\.x \+ 128\.5',hlsl)
    result=dict(material=tag,source_program=digest,rect=record['rect'],recipe=copy.deepcopy(recipe),
                base_iridescence=cb[int(index.group(1))][0] if index else -1,
                normal_decode=normal_decode(hlsl,cb),emission=emission,triangles=_dye_triangles(record))
    metallic=base_metallic_scale_bias(stage,hlsl,recipe)
    if metallic is not None:result['base_metallic_scale_bias']=metallic
    return result


def _remap_dye(old_manifest,old,new,stage_source,root,shared,resources):
    """Keep existing defaults/recipes and replace only owned chart inputs."""
    import hashlib,json
    import numpy as np
    from source_dye_materials import plate_chart,texture_slots
    from shared_textures import import_texture
    manifest=copy.deepcopy(old_manifest)
    if [manifest['width'],manifest['height']]!=[old['width'],old['height']]:
        raise ValueError('Dye input atlas differs from current geometry')
    before=_unique_charts(old);after=_unique_charts(new)
    by_rect={tuple(c['rect']):key for key,c in before.items()}
    def pair(rect):
        key=by_rect.get(tuple(rect))
        if key is None:raise ValueError('Dye metadata rectangle is absent from the current plan')
        return before[key],after[key]
    for chart in manifest['charts']:
        a,b=pair(chart['rect']);ar=a['rect'];br=b['rect']
        if not b.get('preserve_runtime_pixels'):
            chart['triangles']=_dye_triangles(b)
        else:
            for tri in chart['triangles']:
                for axis in range(6):
                    d=axis%2;tri[axis]=br[d]+(tri[axis]-ar[d])*br[d+2]/ar[d+2]
        chart['rect']=br
    for record in after.values():
        if record.get('preserve_runtime_pixels') or record.get('surface_kind') in ('texture_free_cold','source_procedural','texture_free_procedural'):continue
        if any(c['rect']==record['rect'] for c in manifest['charts']):continue
        chart=_source_dye_chart(stage_source,record)
        if chart is not None:manifest['charts'].append(chart)
    for field in ('factory_surfaces','source_shell_material','source_common_emission'):
        block=manifest.get(field)
        entries=block if isinstance(block,list) else block.get('charts',[]) if block else []
        for chart in entries:
            if 'rect' in chart:chart['rect']=pair(chart['rect'])[1]['rect']
    surfaces=manifest.setdefault('factory_surfaces',[])
    snapshots=manifest.setdefault('factory_material_snapshots',{})
    for record in after.values():
        if record.get('factory_material_snapshot'):
            snapshots[record['part']['material']]=copy.deepcopy(record['factory_material_snapshot'])
    for chart in after.values():
        if chart.get('preserve_runtime_pixels') or not chart.get('cold_surface'):continue
        surfaces[:]=[s for s in surfaces if s.get('rect')!=chart['rect']]
        constant=chart['cold_surface']
        surfaces.append(dict(material=chart['part']['material'],entity=chart['entity'],part=chart['part']['index'],
                             rect=chart['rect'],rgba8=constant['rgba8'],channels=constant['channels'],recipe=constant['recipe']))
    gutter=new.get('gutter',4);refs=[];temporary=root/'converted/dye_inputs';temporary.mkdir(parents=True,exist_ok=True)
    for name,reference in list(manifest['inputs'].items()):
        if name not in ('albedo','gstack','normal','slots'):raise ValueError('Unknown dye input channel: '+name)
        namespace,path=reference.split(':',1)
        with Image.open(resources/'assets'/namespace/path) as im:previous=im.convert('RGBA')
        if previous.size!=(old['width'],old['height']):raise ValueError('Dye input dimensions differ from current plan')
        image=Image.new('RGBA',(new['width'],new['height']))
        for key,record in after.items():
            a=before[key]
            if record.get('preserve_runtime_pixels'):
                _move_chart(image,previous,a['rect'],record['rect'],gutter);continue
            if record.get('cold_surface') or record.get('surface_kind') in ('texture_free_procedural','source_procedural','source_opaque_density'):continue
            part=record['part']
            if name=='slots':
                recipe=next((c['recipe'] for c in manifest['charts'] if c['rect']==record['rect']),dict(dye_selection='vertex'))
                if recipe['dye_selection']=='texture':
                    with Image.open(stage_source/'textures'/(record['entity']+'_dyemap.png')) as im:
                        samples=texture_slots(plate_chart(im.convert('RGBA'),record))
                    values=np.zeros((record['rect'][3],record['rect'][2],4),dtype=np.uint8)
                    values[...,2]=samples;values[...,3]=255;tile=Image.fromarray(values)
                else:tile=Image.new('RGBA',tuple(record['rect'][2:]),(0,0,0,255))
            else:
                with Image.open(stage_source/'textures'/(record['entity']+'_'+name+'.png')) as im:
                    tile=plate_chart(im.convert('RGBA'),record)
            _paste_chart(image,tile,record['rect'],gutter);tile.close()
        path=temporary/(name+'.png');image.save(path,optimize=True);image.close();previous.close()
        info=import_texture(path,shared);refs.append(info)
        manifest['inputs'][name]=info['texture'].replace(':',':textures/')+'.png'
    manifest.update(width=new['width'],height=new['height'],texel_density='selected_source_crop_1_to_1')
    manifest['source_hash']=hashlib.sha256(json.dumps({k:v for k,v in manifest.items() if k!='source_hash'},sort_keys=True).encode()).hexdigest()
    return manifest,refs


def _remap_view(document,uv,output_uv,slug,old,new,manifest,source_view):
    """Preserve view v1/v2 programs; use the same CPU draw's raw source data."""
    import numpy as np
    from source_gear_forward import srgb
    if document.get('schema') not in ('destiny_native_gear_view_v1','destiny_native_gear_view_v2'):
        raise ValueError('Unknown native view schema')
    before=_unique_charts(old);after=_unique_charts(new);gutter=new.get('gutter',4);files=[]
    programs=document.setdefault('emission_programs',[])
    view_programs=document.get('programs',[])
    bindings={}
    for key,data in source_view.items():
        digest=data['program'];payload=data['values']
        view_ids=[i+1 for i,p in enumerate(view_programs) if p.get('source_program')==digest]
        emissions=[(i+1,p) for i,p in enumerate(programs) if p.get('source_program')==digest]
        if len(view_ids)>1 or len(emissions)>1:
            # Cloned raw scales are appended below, so query the original
            # program identity recorded when this chart was first visited.
            emissions=[pair for pair in emissions if pair[1].get('selective_source_scale') is not True]
        if len(view_ids)>1 or len(emissions)>1:raise ValueError('Ambiguous original view program identity')
        emission_id=0;program=None
        if emissions:
            emission_id,program=emissions[0];old_scale=float(program.get('raw_color_scale',1))
            valid=payload['coverage'];maximum=float(payload['raw_color'][valid].max()) if valid.any() else 0.
            if maximum>old_scale:
                candidate=copy.deepcopy(program);candidate.update(raw_color_scale=max(1.,maximum),selective_source_scale=True)
                if candidate not in programs:
                    if len(programs)>=8:raise ValueError('Original view emission program capacity exceeded')
                    programs.append(candidate)
                emission_id=programs.index(candidate)+1;program=candidate
        bindings[key]=(view_ids[0] if view_ids else 0,emission_id,program)
    for field in ('mask','raw_color'):
        if field not in document:continue
        namespace,name=document[field].split(':',1)
        if namespace!='destiny2_gunpack' or Path(name).parent.as_posix()!='textures/gun/uv':
            raise ValueError('Unexpected native view texture location')
        path=uv/Path(name).name
        with Image.open(path) as im:previous=im.convert('RGBA')
        if previous.size!=(old['width'],old['height']):raise ValueError('Native view image dimensions differ')
        image=Image.new('RGBA',(new['width'],new['height']))
        for key,record in after.items():
            a=before[key]
            if record.get('preserve_runtime_pixels'):
                _move_chart(image,previous,a['rect'],record['rect'],gutter);continue
            x,y,w,h=record['rect']
            if field=='raw_color':
                with Image.open(output_uv/(slug+'_emission.png')) as im:tile=im.convert('RGBA').crop((x,y,x+w,y+h))
            else:tile=Image.new('RGBA',(w,h))
            payload=source_view.get(key,{}).get('values')
            view_id,emission_id,program=bindings.get(key,(0,0,None))
            if payload is not None:
                valid=payload['coverage'];value=np.asarray(tile).copy()
                if field=='mask' and view_id:value[...,0][valid]=view_id;value[...,3][valid]=255
                if emission_id:
                    weight=np.clip(payload['emission_weight'],0,1)**program.get('mask_power',1)
                    bits=np.floor(weight*65535+.5).astype(np.uint16)
                    if field=='mask':
                        value[...,1][valid]=emission_id;value[...,2][valid]=(bits>>8).astype(np.uint8)[valid];value[...,3][valid]=255
                    else:
                        raw=payload['raw_color']/program.get('raw_color_scale',1)
                        encoded=np.uint8(np.floor(np.clip(srgb(raw),0,1)*255+.5))
                        value[...,:3][valid]=encoded[valid];value[...,3][valid]=(bits&255).astype(np.uint8)[valid]
                tile.close();tile=Image.fromarray(value)
            _paste_chart(image,tile,record['rect'],gutter);tile.close()
        target=output_uv/path.name;image.save(target,optimize=True);image.close();previous.close();files.append(target)
    path=output_uv/(slug+'.view.json');write(path,document);files.append(path)
    return files,document


def restore_selected(source,work,resources,material_source=None,install=True,resume=False,current_plan=None,source_opaque_only=False):
    """Restore owned static charts; preserve all other current runtime pixels."""
    from source_dye_pixels import bake_static_chart
    from source_partial_gear_color import source_surface_recipe,bake_source_surface_chart
    source=_project_path(Path(source)).resolve();work=_project_path(Path(work)).resolve()
    resources=_project_path(Path(resources)).resolve()
    supplied=material_source if isinstance(material_source,(list,tuple)) else [material_source] if material_source else []
    inventory=read(source/'source/catalog.json')['items'][0]['inventory_hash'];slug='weapon_'+str(inventory)
    assets=resources/'assets/destiny2_gunpack';uv=assets/'textures/gun/uv'
    original_geo=read(assets/'geo_models/gun'/(slug+'_geo.json'))
    plan_path=_project_path(Path(current_plan)).resolve() if current_plan else source/'converted/material_plan.json'
    plan_root=plan_path.parent.parent
    old=_validate_current_plan(plan_root,read(plan_path),original_geo);new=copy.deepcopy(old)
    before=_unique_charts(old);tags={c['part']['material'] for c in old['charts'] if c['part']['render_stage']=='GenerateGbuffer'}
    from source_opaque_density import bindings as opaque_bindings,clear_main_chart,rebuild as rebuild_opaque
    opaque=opaque_bindings(assets,slug,old,original_geo)
    donors=_material_donors(source,supplied,tags,{b['program'] for b in opaque.values()})
    selected=[];preserved=[]
    current_keys={_chart_for_bone(old,b['name'])['key'].lower() for g in original_geo['minecraft:geometry']
                  for b in g['bones'] if b.get('poly_mesh')}
    from source_partial_gear_color import SOURCE_SURFACE_PROGRAMS
    for chart in new['charts']:
        donor=donors.get(chart['part']['material'])
        special=opaque.get(chart['key'].lower())
        wrong_uniform=donor and donor['uniform'] and not (chart.get('surface_kind')=='texture_free_cold' and chart['rect'][2:]==[8,8])
        wrong_procedural=(donor and donor['program'] in SOURCE_SURFACE_PROGRAMS and
                          special is None and
                          chart.get('surface_kind') not in ('texture_free_procedural','source_procedural'))
        wrong_opaque=(special is not None and
                      (special['proof'].get('source_pixels_resampled') is not False or
                       special['proof'].get('rect')!=chart['rect'] or
                       special['proof'].get('runtime_crop')!=chart['crop'][2:]))
        compressed=chart['rect'][2:]!=chart['crop'][2:] and not (donor and donor['uniform'])
        owned=(chart['part']['render_stage']=='GenerateGbuffer' and donor and
               (not source_opaque_only or special is not None) and
               (not donor['opaque_only'] or special is not None) and
               chart['key'].lower() in current_keys and (compressed or wrong_uniform or wrong_procedural or wrong_opaque))
        if owned:chart.pop('preserve_runtime_pixels',None);chart['size']=chart['crop'][2:];selected.append(chart['key'])
        else:chart['preserve_runtime_pixels']=True;chart['size']=chart['rect'][2:];preserved.append(chart['key'])
    if not selected:raise ValueError('No source-supported charts with matching raw material bytes')
    suffixes=['','_n','_s','_r','_m','_emission']
    for suffix in ('_i','_dye_base','_dye_weights'):
        if (uv/(slug+suffix+'.png')).exists():suffixes.append(suffix)
    dye_source=uv/(slug+'.dye.json');old_manifest=read(dye_source) if dye_source.exists() else None
    native=old_manifest is not None or '_i' in suffixes
    if native and '_i' not in suffixes:raise ValueError('Native source material requires the existing i channel')
    for suffix in suffixes:
        with Image.open(uv/(slug+suffix+'.png')) as im:
            if im.size!=(old['width'],old['height']):raise ValueError('Current channel differs from current atlas extent')
    # Native dye synthesis recomputes raw colour. Keep this new CPU scratch
    # channel for selected view/raw producers even when it was never installed.
    if native and '_dye_base' not in suffixes:suffixes.append('_dye_base')
    root=work/str(inventory)
    if resume:
        if read(root/'before_plan.json')!=old or read(root/'before_geo.json')!=original_geo:
            raise ValueError('Selective stage inputs changed; refusing to overwrite another layout')
    root.mkdir(parents=True,exist_ok=resume)
    stage_source=root/'source';stage_source.mkdir(exist_ok=resume)
    if (source/'source/materials').is_dir():
        shutil.copytree(source/'source/materials',stage_source/'materials',dirs_exist_ok=resume)
    else:(stage_source/'materials').mkdir(exist_ok=resume)
    for name in ('catalog.json','dyes.json','dye_source.json','native_shader.py'):
        path=source/'source'/name
        if path.exists():shutil.copy2(path,stage_source/name)
    if (source/'api_inventory.json').is_file():shutil.copy2(source/'api_inventory.json',root/'api_inventory.json')
    material_path=stage_source/'materials/materials.json'
    materials=read(material_path) if material_path.exists() else []
    materials=[m for m in materials if m['material'] not in donors]
    for tag,donor in donors.items():
        materials.append(donor['material'])
        for key,suffix in (('binary','_Pixel.bin'),('hlsl','_Pixel.hlsl')):
            shutil.copy2(donor[key],stage_source/'materials'/(tag+suffix))
    write(stage_source/'materials/materials.json',materials)
    junction=str(stage_source/'textures').replace("'","''");target=str(source/'source/textures').replace("'","''")
    if (stage_source/'textures').exists():
        if not (stage_source/'textures').is_junction() or (stage_source/'textures').resolve()!=(source/'source/textures').resolve():
            raise ValueError('Stage textures are not the owned read-only source junction')
    else:subprocess.run(['powershell','-NoProfile','-Command',f"New-Item -ItemType Junction -Path '{junction}' -Target '{target}' | Out-Null"],check=True)
    for chart in new['charts']:
        if chart.get('preserve_runtime_pixels'):continue
        if chart['key'].lower() in opaque:
            binding=opaque[chart['key'].lower()]
            chart.update(surface_kind='source_opaque_density',
                         source_opaque_program=binding['program'])
            continue
        procedural=source_surface_recipe(stage_source,chart)
        if procedural is not None:chart.update(surface_kind='source_procedural',procedural_surface=procedural)
        else:configure_chart_surface(stage_source,chart)
    unique=_unique_charts(new)
    layout=list(unique.values());new['width'],new['height']=native_layout(layout,gutter=new.get('gutter',4))
    for chart in new['charts']:chart['rect']=unique[chart['key'].lower()]['rect']
    new.update(texel_density='selected_source_crop_1_to_1',uv_layout='selected_native_density_maxrects',
               source_plan_sha256=sha(plan_path.read_bytes()),current_plan_source=str(plan_path))
    write(root/'before_plan.json',old);write(root/'before_geo.json',original_geo);write(root/'converted/material_plan.json',new)
    output=root/'converted/current_runtime';output_uv=output/'textures/gun/uv';output_uv.mkdir(parents=True,exist_ok=resume)
    gutter=old.get('gutter',4)
    if gutter!=new.get('gutter',4):raise ValueError('Preserved chart gutters differ')
    maps={'color':'','n':'_n','s':'_s','r':'_r','m':'_m','emission':'_emission','i':'_i','dye_base':'_dye_base'}
    rebuilt={suffix:Image.new('RGBA',(new['width'],new['height'])) for suffix in suffixes}
    previous={}
    for suffix in suffixes:
        path=uv/(slug+suffix+'.png')
        if path.exists():
            with Image.open(path) as im:previous[suffix]=im.convert('RGBA')
    dye_by_rect={tuple(c['rect']):c for c in (old_manifest or {}).get('charts',[])}
    view_source=uv/(slug+'.view.json');source_view={}
    view_document=read(view_source) if view_source.exists() else None
    view_programs={p.get('source_program') for name in ('programs','emission_programs')
                   for p in (view_document or {}).get(name,[])}
    for key,chart in unique.items():
        a=before[key]
        if chart.get('preserve_runtime_pixels'):
            for suffix in previous:_move_chart(rebuilt[suffix],previous[suffix],a['rect'],chart['rect'],gutter)
            continue
        # Pass the original neutral snapshot and live expression to the CPU
        # baker. The original expression remains in the native manifest.
        record=copy.deepcopy(chart)
        if tuple(a['rect']) in dye_by_rect:record['native_dye_chart']=dye_by_rect[tuple(a['rect'])]
        if key in opaque:
            tiles=clear_main_chart(record,native=native)
        elif chart.get('surface_kind') in ('texture_free_procedural','source_procedural'):
            tiles=bake_source_surface_chart(stage_source,record,atlas_size=(new['width'],new['height']),native=native)
        else:
            if donors[chart['part']['material']]['program'] in view_programs:record['_capture_source_view']=True
            tiles=bake_static_chart(stage_source,record,native=native)
        if '_source_view_data' in record:
            source_view[key]=dict(program=donors[chart['part']['material']]['program'],values=record['_source_view_data'])
        if '_factory_snapshot' in record:chart['factory_material_snapshot']=copy.deepcopy(record['_factory_snapshot'])
        for channel,suffix in maps.items():
            if suffix in rebuilt:_paste_chart(rebuilt[suffix],tiles[channel],chart['rect'],gutter)
        for tile in tiles.values():tile.close()
        if '_dye_weights' in rebuilt:
            # This categorical auxiliary belongs to its existing producer;
            # it may only move unchanged. New common dye inputs use slots.
            if a['rect'][2:]!=chart['rect'][2:]:raise ValueError('Selected chart has an independent dye_weights producer')
            _move_chart(rebuilt['_dye_weights'],previous['_dye_weights'],a['rect'],chart['rect'],gutter)
    for suffix,image in rebuilt.items():
        image.save(output_uv/(slug+suffix+'.png'),optimize=True);image.close()
        if suffix in previous:previous[suffix].close()
    for chart in new['charts']:
        snapshot=unique[chart['key'].lower()].get('factory_material_snapshot')
        if snapshot is not None:chart['factory_material_snapshot']=copy.deepcopy(snapshot)
    write(root/'converted/material_plan.json',new)
    geo=remap_geo(copy.deepcopy(original_geo),old,new)
    for a,b in zip(original_geo['minecraft:geometry'],geo['minecraft:geometry']):
        if len(a['bones'])!=len(b['bones']):raise ValueError('Bone count changed')
        for aa,bb in zip(a['bones'],b['bones']):
            aa=copy.deepcopy(aa);bb=copy.deepcopy(bb)
            if 'poly_mesh' in aa:aa['poly_mesh'].pop('uvs');bb['poly_mesh'].pop('uvs')
            if aa!=bb:raise ValueError('Non-UV model change')
    geometry=output/'geo_models/gun'/(slug+'_geo.json');write(geometry,geo);files=[geometry]
    shared=work/'_shared';refs=[];manifest=None
    if old_manifest:
        manifest,refs=_remap_dye(old_manifest,old,new,stage_source,root,shared,resources)
        path=output_uv/dye_source.name;write(path,manifest);files.append(path)
    if view_source.exists():
        view_files,view_document=_remap_view(view_document,uv,output_uv,slug,old,new,manifest,source_view)
        files.extend(view_files)
        if manifest:
            import hashlib,json
            for field in ('source_shell_material','source_common_emission'):
                if manifest.get(field) and manifest[field].get('view_manifest') is not None:
                    manifest[field]['view_manifest']=view_document
            manifest['source_hash']=hashlib.sha256(json.dumps({k:v for k,v in manifest.items() if k!='source_hash'},sort_keys=True).encode()).hexdigest()
            write(output_uv/dye_source.name,manifest)
    for suffix in ('_view','_shell_raw'):
        if (uv/(slug+suffix+'.png')).exists() and not (output_uv/(slug+suffix+'.png')).exists():
            raise ValueError('Atlas auxiliary has no owning native view manifest: '+suffix)
    lens_source=assets/'native'/(slug+'_lens.json')
    if lens_source.exists():
        profile=read(lens_source)
        for layer in profile.get('layers',[]):remap_layer(layer,old,new)
        for layer in profile.get('distortions',[]):remap_layer(layer,old,new)
        path=output/'native'/lens_source.name;write(path,profile);files.append(path)
    route_source=assets/'native'/(slug+'_surface_routes.json')
    if route_source.exists():
        routes=read(route_source)
        for route in routes['routes']:
            route['rect']=next(c['rect'] for c in new['charts'] if c['entity']==route['entity'] and c['part']['index']==route['part'])
        path=output/'native'/route_source.name;write(path,routes);files.append(path)
    # The native scene layer still owns these clear main charts. Its fallback
    # and Iris MRT atlas must use the same new source-density rectangles.
    files.extend(rebuild_opaque(assets,slug,old,new,original_geo,output,opaque))
    from related_atlas_models import stage_related
    for target,document in stage_related(assets,slug,original_geo,geo):
        path=output/target.relative_to(assets);write(path,document);files.append(path)
    # Use the same runtime consumer closure as formal packaging. In particular,
    # native dye synthesis does not read the static factory dye_base bake.
    from package_current_weapon import runtime_texture_files
    texture_files,_=runtime_texture_files(output,[],['destiny2_gunpack:gun/uv/'+slug])
    files=[p for p in files if p.suffix.lower()!='.png']
    files.extend(p for p,_ in texture_files)
    files=list(dict.fromkeys(files))
    if install:install_references(refs,shared,resources)
    changes=[]
    for path in files:
        target=assets/path.relative_to(output);before_sha=sha(target.read_bytes()) if target.exists() else None
        if install:
            backup=root/'before_resources'/target.relative_to(resources);backup.parent.mkdir(parents=True,exist_ok=True)
            if target.exists():shutil.copy2(target,backup)
            target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,target)
        changes.append(dict(path=str(target),staged=str(path),before=before_sha,sha256=sha(path.read_bytes())))
    result=dict(weapon=slug,stage=str(root),atlas=[new['width'],new['height']],
                restored_charts=sorted(set(selected)),preserved_charts=sorted(set(preserved)),
                preserved_runtime_pixels=True,source_pixels_resampled=False,native_encoding=native,
                source_opaque_charts=sorted(opaque),
                source_opaque_dependencies=(read(output_uv/(slug+'.opaque_fallback.json')).get('dependencies') if opaque else None),
                material_sources={tag:{k:d[k] for k in ('source_root','raw_sha256','program')} for tag,d in donors.items()},
                shared_textures=refs,changes=changes,installed=install,client_verified=False)
    write(root/'receipt.json',result)
    release_input_link(stage_source/'textures',source/'source/textures')
    print('SELECTED_NATIVE_DENSITY_READY',slug,result['atlas'],flush=True);return result


def install_selected_stage(source,work,resources):
    """Install a completed selective stage without calculating its charts again."""
    source=_project_path(Path(source)).resolve();work=_project_path(Path(work)).resolve()
    resources=_project_path(Path(resources)).resolve()
    inventory=read(source/'source/catalog.json')['items'][0]['inventory_hash'];root=work/str(inventory)
    receipt=read(root/'receipt.json')
    if receipt['weapon']!='weapon_'+str(inventory):raise ValueError('Selective stage inventory differs')
    for row in receipt['changes']:
        staged=Path(row['staged']).resolve();target=Path(row['path']).resolve()
        if not staged.is_relative_to(root) or not target.is_relative_to(resources):
            raise ValueError('Selective stage file escapes its registered roots')
        if sha(staged.read_bytes())!=row['sha256']:raise ValueError('Completed selective stage changed: '+str(staged))
        current=sha(target.read_bytes()) if target.exists() else None
        if current not in (row['before'],row['sha256']):raise ValueError('Installed resource changed after staging: '+str(target))
    install_references(receipt.get('shared_textures',[]),work/'_shared',resources)
    for row in receipt['changes']:
        staged=Path(row['staged']);target=Path(row['path'])
        if target.exists() and sha(target.read_bytes())==row['sha256']:continue
        backup=root/'before_resources'/target.relative_to(resources);backup.parent.mkdir(parents=True,exist_ok=True)
        if target.exists():shutil.copy2(target,backup)
        target.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(staged,target)
    receipt['installed']=True;write(root/'receipt.json',receipt)
    print('SELECTED_NATIVE_DENSITY_INSTALLED',receipt['weapon'],receipt['atlas'],flush=True)
    return receipt


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('source');p.add_argument('work');p.add_argument('resources')
    p.add_argument('--resume',action='store_true');p.add_argument('--selective',action='store_true')
    p.add_argument('--stage-only',action='store_true',help='Generate and verify the selective stage without installing resources')
    p.add_argument('--current-plan',help='Verified current installed layout, with original source root kept separate')
    p.add_argument('--source-opaque-only',action='store_true',help='Restore only existing independently rendered source opaque charts')
    p.add_argument('--install-stage',action='store_true',help='Install the already calculated selective stage without rebaking')
    p.add_argument('--material-source',action='append',help='Matching raw material donor root or donors.json; repeatable')
    a=p.parse_args()
    if a.install_stage:install_selected_stage(a.source,a.work,a.resources)
    elif a.selective or a.material_source or a.current_plan:
        restore_selected(a.source,a.work,a.resources,a.material_source,install=not a.stage_only,resume=a.resume,current_plan=a.current_plan,source_opaque_only=a.source_opaque_only)
    else:run(a.source,a.work,a.resources,resume=a.resume)
