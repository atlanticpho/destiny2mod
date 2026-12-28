"""Keep source dye inputs in the exported package, independent of factory baking.

Material programs are selected by source bytecode identity. Unknown programs
remain factory surfaces and are reported; never apply a guessed whole-gun tint.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, copy, hashlib, json, re
from pathlib import Path
import numpy as np
from PIL import Image
from source_dye_recipes import PROGRAMS
from shared_textures import import_texture, install_references

SCHEMA='destiny_native_dye_v1'
def read(path):return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))
def write(path,data):
    path=_project_path(Path(path));path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(data,ensure_ascii=False,separators=(',',':'))+'\n',encoding='utf-8')

def vertex_slot(value):
    slot=int(round(value[0]/.333))-1 if value[0]>.1 else int(round(value[1]/.333))+2
    if not 0<=slot<6:raise ValueError('Invalid source dye slot')
    return slot

def texture_slots(rgba):
    """Original PlayerGear t3 preclassification, before view-dependent edges."""
    rgb=np.asarray(rgba,dtype=np.float32)[...,:3]/255
    red,green,blue=np.moveaxis(rgb,-1,0)
    blue=np.where(green-blue<.00470588217,green,blue)
    return np.where(blue>=.5,4,np.where(green>=.5,2,0))+(red>=.5)

def plate_chart(image, record):
    """Sample a chart through normalized UVs, independently of plate resolution.

    `crop` is expressed in albedo-plate pixels with a bottom-origin V. Shader
    textures share normalized UVs, not pixel coordinates: a half-resolution
    dyemap must cover the same surface as the full-resolution albedo.
    """
    sx,sy,sw,sh=record['crop'];pw,ph=record['plate_size']
    _,_,cw,ch=record['rect']
    if min(pw,ph,sw,sh,cw,ch)<=0:raise ValueError('Invalid material chart extent')
    box=(sx,ph-sy-sh,sx+sw,ph-sy)
    def resize_independent(im,extent=None):
        # Texture samplers filter channels independently. Pillow's RGBA
        # resize instead premultiplies RGB by A, which destroys gstack.B
        # emission where A is an undyed/metal scalar (including exact zero).
        return Image.merge(im.mode,tuple(c.resize((cw,ch),Image.Resampling.BILINEAR,box=extent)
                                         for c in im.split()))
    if image.size==(pw,ph):
        return resize_independent(image.crop(box))
    iw,ih=image.size
    box=(box[0]*iw/pw,box[1]*ih/ph,box[2]*iw/pw,box[3]*ih/ph)
    # Pillow accepts fractional source boxes. Retain them rather than rounding
    # a half-texel boundary and shifting all subsequent material assignments.
    return resize_independent(image,box)

def normal_decode(hlsl,cb):
    # t1 is the owned base normal. Derive its decode immediately after its read,
    # not from arbitrary constants sharing the same numeric values.
    match=re.search(r'(r\d+)\.(xy|zw)\s*=\s*t1\.Sample[^;]+\.xy\s*;\s*\1\.\2\s*=\s*\1\.\2\s*\*\s*cb0\[(\d+)\]\.xx\s*\+\s*cb0\[\3\]\.yy',hlsl)
    if not match:raise ValueError('Source normal decode expression not identified')
    return cb[int(match.group(3))][:2]

def base_metallic_scale_bias(stage,hlsl,recipe):
    """Read only an owned t2.A affine branch proven by this bytecode recipe."""
    if 'base_metallic_constant_cb_index' in recipe:
        index=recipe['base_metallic_constant_cb_index']
        # The identified 6C01 variant uses this scalar in the undyed material
        # interpolation. It does not read the gstack alpha as base metalness.
        if not re.search(r'r\d+\.y\s*=\s*cb0\['+str(index)+r'\]\.x\s*;',hlsl):
            raise ValueError('Owned constant base metallic expression missing')
        from reticle_material import decode
        vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
        if vm['status']!='decoded' or str(index) in vm['outputs']:
            raise ValueError('Static source base metallic is overwritten or unresolved')
        value=stage['cbuffer'][index][0]
        if not np.isfinite(value):raise ValueError('Invalid constant source base metallic field')
        return (0.,float(value))
    if 'base_metallic_cb_index' not in recipe:return None
    index=recipe['base_metallic_cb_index']
    sample=re.search(r'(r\d+)\.xyzw\s*=\s*t2\.Sample[^;]+;',hlsl)
    if not sample or not re.search(r'=\s*'+sample.group(1)+r'\.w\s*\*\s*cb0\['+str(index)+r'\]\.x\s*\+\s*cb0\['+str(index)+r'\]\.y\s*;',hlsl):
        raise ValueError('Owned gstack alpha metallic affine expression missing')
    from reticle_material import decode
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if vm['status']!='decoded' or str(index) in vm['outputs']:
        raise ValueError('Static source metallic field is overwritten or unresolved')
    result=stage['cbuffer'][index][:2]
    if len(result)!=2 or not np.all(np.isfinite(result)):raise ValueError('Invalid source metallic affine field')
    return result

def material_indices(manifest,gstack,slots):
    """Preserve native Gbuffer A and continuous metalness; no palette is baked into RGB."""
    w,h=manifest['width'],manifest['height'];result=np.zeros((h,w,4),dtype=np.uint8)
    gs=np.asarray(gstack,dtype=np.float64)/255;slot_map=np.asarray(slots)[...,2]
    dyes={row['channel']:row['fields'] for row in manifest['default_dyes']}
    def remap(v,p):return np.clip(np.clip(v*p[1]+p[0],0,1)*p[3]+p[2],0,1)
    for chart in manifest['charts']:
        rx,ry,rw,rh=chart['rect'];covered=np.zeros((rh,rw),bool)
        for t in chart['triangles']:
            det=(t[3]-t[5])*(t[0]-t[4])+(t[4]-t[2])*(t[1]-t[5])
            if abs(det)<1e-9:continue
            x0=max(rx,int(np.floor(min(t[0],t[2],t[4]))));x1=min(rx+rw-1,int(np.ceil(max(t[0],t[2],t[4]))))
            y0=max(ry,int(np.floor(min(t[1],t[3],t[5]))));y1=min(ry+rh-1,int(np.ceil(max(t[1],t[3],t[5]))))
            if x1<x0 or y1<y0:continue
            yy,xx=np.mgrid[y0:y1+1,x0:x1+1];xx=xx+.5;yy=yy+.5
            a=((t[3]-t[5])*(xx-t[4])+(t[4]-t[2])*(yy-t[5]))/det
            b=((t[5]-t[1])*(xx-t[4])+(t[0]-t[4])*(yy-t[5]))/det
            mask=(a>=-1e-6)&(b>=-1e-6)&(1-a-b>=-1e-6)
            local_slots=slot_map[y0:y1+1,x0:x1+1] if chart['recipe']['dye_selection']=='texture' else np.full(mask.shape,int(t[12]))
            alpha=gs[y0:y1+1,x0:x1+1,3];active=alpha>=40/255
            scale,bias=chart.get('base_metallic_scale_bias',(7.96875,0));native_metal=np.clip(alpha*scale+bias,0,1)
            for slot in np.unique(local_slots[mask]):
                fields=dyes['Weapon'+str(int(slot)//2+1)];pre='Primary' if slot%2==0 else 'Secondary'
                params=fields[pre+'MaterialParams'];worn=fields[pre+'WornMaterialParameters']
                wear=remap(np.clip((alpha-.188235298)*1.231884,0,1),fields[pre+'WearRemap'])
                metal=np.where(active,np.clip(worn[3],0,1)+(np.clip(params[3],0,1)-np.clip(worn[3],0,1))*wear,native_metal)
                gate=np.where(active,np.clip(params[3],0,1),native_metal)
                index=np.where(active,fields[pre+'MaterialAdvancedParams'][0],chart.get('base_iridescence',-1))
                code=np.where(gate<=.0500000007,(index+128.5)/256,0)
                sel=mask&(local_slots==slot);tile=result[y0:y1+1,x0:x1+1]
                tile[...,0][sel]=np.floor(np.clip(code,0,1)[sel]*255+.5).astype(np.uint8)
                tile[...,1][sel]=np.floor(np.clip(metal,0,1)[sel]*255+.5).astype(np.uint8)
                tile[...,3][sel]=255
            covered[y0-ry:y1-ry+1,x0-rx:x1-rx+1]|=mask
        # Nearest within this chart only; match the normal/colour atlas gutter policy.
        tile=result[ry:ry+rh,rx:rx+rw]
        for _ in range(manifest.get('gutter',4)):
            old=covered.copy();new=old.copy()
            for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
                source=np.roll(old,(dy,dx),(0,1))
                if dy>0:source[:dy]=False
                if dy<0:source[dy:]=False
                if dx>0:source[:,:dx]=False
                if dx<0:source[:,dx:]=False
                take=~new&source;tile[take]=np.roll(tile.copy(),(dy,dx),(0,1))[take];new|=take
            covered=new
        g=manifest.get('gutter',4)
        result[ry-g:ry+rh+g,rx-g:rx+rw+g]=np.pad(tile,((g,g),(g,g),(0,0)),mode='edge')
    for surface in manifest.get('factory_surfaces',[]):
        x,y,cw,ch=surface['rect'];g=manifest.get('gutter',4)
        result[y-g:y+ch+g,x-g:x+cw+g]=surface['rgba8']['i']
    return Image.fromarray(result)

def build(root,slug,shared_root,resource_root=None,output_directory=None):
    root=_project_path(Path(root));source=_project_path(root/'source');out=_project_path(root/'converted');shared_root=_project_path(Path(shared_root))
    plan=read(out/'material_plan.json');w,h=plan['width'],plan['height']
    native_density=plan.get('texel_density')=='source_crop_1_to_1'
    if max(w,h)>(8192 if native_density else 2048):raise ValueError('Dye material exceeds declared atlas budget')
    if native_density and any(r['rect'][2:]!=r['crop'][2:] for r in plan['charts']
                              if r.get('surface_kind') not in ('texture_free_cold','separate_forward')
                              and r['part']['render_stage']!='Decals'):
        raise ValueError('Native-density plan contains resampled source charts')
    if native_density:
        from source_decal_surface import native_size
        for record in plan['charts']:
            if record['part']['render_stage']!='Decals':continue
            density=record.get('_decal_density',{}).get('size') or native_size(source,record)
            if record['rect'][2:]!=density:
                raise ValueError('Native decal chart differs from its source sampler density: '+record['key'])
    dest=(_project_path(Path(output_directory)) if output_directory else out/'first_person')/'textures/gun/uv';dest.mkdir(parents=True,exist_ok=True)
    temp=out/'dye_inputs';temp.mkdir(exist_ok=True)
    refs=[]
    def shared(path):
        info=import_texture(path,shared_root);refs.append(info)
        return info['texture'].replace(':',':textures/')+'.png'
    neutral={key:Image.new('RGBA',(w,h),(0,0,0,0)) for key in ('albedo','gstack','normal')}
    slot_image=Image.new('RGBA',(w,h),(0,0,0,255))
    materials={r['material']:r for r in read(source/'materials/materials.json')}
    charts=[];unsupported=[];factory_surfaces=[]
    for record in plan['charts']:
        part=record['part'];material=part['material'];binary=source/'materials'/f'{material}_Pixel.bin'
        from source_texture_free_surface import cold_surface
        constant=record.get('cold_surface') or cold_surface(source,record)
        if constant is not None:
            factory_surfaces.append(dict(material=material,entity=record['entity'],part=part['index'],
                rect=record['rect'],rgba8=constant['rgba8'],channels=constant['channels'],recipe=constant['recipe']))
            continue
        digest=hashlib.sha256(binary.read_bytes()).hexdigest() if binary.exists() else ''
        recipe=PROGRAMS.get(digest)
        if part['render_stage']!='GenerateGbuffer' or not recipe:
            unsupported.append(dict(material=material,program=digest,stage=part['render_stage'],reason='independent source material program; factory retained'));continue
        # Independent native shell programs own their undyed metal/normal and
        # emission equations. Keep them out of common runtime dye replacement.
        from source_gear_shell import PROGRAMS as SHELL_PROGRAMS
        if digest in SHELL_PROGRAMS:
            unsupported.append(dict(material=material,program=digest,reason='independent source shell material; factory converter handles original equations'));continue
        cb=materials[material]['stages']['Pixel']['cbuffer']
        hlsl=(source/'materials'/f'{material}_Pixel.hlsl').read_text(encoding='utf-8-sig')
        try:decode=normal_decode(hlsl,cb)
        except ValueError as ex:
            unsupported.append(dict(material=material,program=digest,reason=str(ex)));continue
        x,y,cw,ch=record['rect'];sx,sy,sw,sh=record['crop'];pw,ph=record['plate_size']
        for channel in neutral:
            im=Image.open(source/'textures'/f"{record['entity']}_{channel}.png").convert('RGBA')
            tile=plate_chart(im,record)
            neutral[channel].paste(tile,(x,y))
        if recipe['dye_selection']=='texture':
            im=plate_chart(Image.open(source/'textures'/f"{record['entity']}_dyemap.png").convert('RGBA'),record)
            idx=texture_slots(im)
            values=np.zeros((ch,cw,4),dtype=np.uint8);values[...,2]=idx;values[...,3]=255
            slot_image.paste(Image.fromarray(values),(x,y))
        ids={int(v):i for i,v in enumerate(part['vertex_indices'])};triangles=[]
        for tri in part['triangles']:
            v=[ids[int(j)] for j in tri];slots=[vertex_slot(part['colour_slots'][j]) for j in v]
            if len(set(slots))!=1:raise ValueError('Dye slot varies within source triangle')
            atlas=[coord for j in v for coord in (x+(part['uv'][j][0]*pw-sx)*cw/sw,y+(sy+sh-part['uv'][j][1]*ph)*ch/sh)]
            detail=[coord for j in v for coord in part['uv1'][j]]
            triangles.append([round(t,7) for t in atlas+detail]+[slots[0]])
        e=recipe.get('emission');emission=None
        if e:
            gain=cb[e['cb_index']][0] if e['kind']=='dye' else 1
            if 'multiplier_cb_index' in e:gain*=cb[e['multiplier_cb_index']][0]
            emission=dict(kind=e['kind'],dynamic=e.get('dynamic',False),gain=gain,
                mask_power=e.get('mask_power',1),color=cb[e['cb_index']][:3])
        native_index=re.search(r'cb0\[(\d+)\]\.x \+ 128\.5',hlsl)
        chart=dict(material=material,source_program=digest,rect=record['rect'],recipe=recipe,
            base_iridescence=cb[int(native_index.group(1))][0] if native_index else -1,
            normal_decode=decode,emission=emission,triangles=triangles)
        remap=base_metallic_scale_bias(materials[material]['stages']['Pixel'],hlsl,recipe)
        if remap is not None:chart['base_metallic_scale_bias']=remap
        charts.append(chart)
    inputs={}
    for name,im in {**neutral,'slots':slot_image}.items():
        path=temp/(name+'.png');im.save(path,optimize=True);inputs[name]=shared(path)
    rows=copy.deepcopy(read(source/'dyes.json'))
    for row in rows:
        if 'locked' not in row:raise ValueError('Dye locking provenance missing; refresh source dyes')
        resolved=[]
        for texture in row['textures']:
            path=source/'textures'/(texture+'.png');im=Image.open(path)
            if max(im.size)>2048:
                im.thumbnail((2048,2048),Image.Resampling.LANCZOS);path=temp/(texture+'.png');im.save(path)
            resolved.append(shared(path))
        row['textures']=resolved
    prefix='destiny2_gunpack:textures/gun/uv/'+slug
    manifest=dict(schema=SCHEMA,source_inventory_hash=read(source/'catalog.json')['items'][0]['inventory_hash'],
        width=w,height=h,gutter=plan.get('gutter',4),inputs=inputs,default_dyes=rows,charts=charts,
        factory_surfaces=factory_surfaces,
        factory=dict(color=prefix+'.png',normal=prefix+'_n.png',specular=prefix+'_s.png',emission=prefix+'_emission.png',material=prefix+'_i.png'),
        unsupported=unsupported,complete=not unsupported,
        output_encoding='native_gbuffer_o0_o2_v1',
        boundaries=['Categorical dyemap selection; source view-dependent derivative edge filtering excluded',
            'MC lighting and LDR LabPBR adapter; source scene exposure and conductor IDs not reproduced',
            'Dynamic emission remains owned by its original runtime layer'])
    conventions={c['part'].get('uv1_provenance',{}).get('convention','legacy_preview') for c in plan['charts']}
    if len(conventions)!=1:raise ValueError('Mixed detail UV conventions; refresh all source parts')
    manifest['detail_uv_convention']=next(iter(conventions))
    if native_density:manifest['texel_density']='source_crop_1_to_1'
    manifest['source_hash']=hashlib.sha256(json.dumps(manifest,sort_keys=True).encode()).hexdigest()
    from source_dye_pixels import bake_factory
    factory_report=bake_factory(manifest,dest,slug,shared_root,material_indices(manifest,neutral['gstack'],slot_image))
    # The generic pack stage is the legacy six-map output. Independent source
    # programs retained by this native manifest also need the native o0/o2 PNG
    # encoding; their shader's emission cannot reuse the legacy colour split.
    from source_partial_gear_color import apply_source_surface
    apply_source_surface(source,plan,dest,slug,native=True)
    # These independent programs retain their original undyed branch and
    # additional normal; they cannot be substituted by common dye equations.
    from source_gear_shell import build as build_shell
    shell=build_shell(root,slug,dest)
    if shell['charts']:
        # Keep rebuild diagnostics out of the runtime/cache identity. The source
        # contract is stable even when a second build changes zero pixels.
        manifest['source_shell_material']={k:shell[k] for k in ('charts','scope','view_manifest')}
        manifest['source_hash']=hashlib.sha256(json.dumps({k:v for k,v in manifest.items() if k!='source_hash'},sort_keys=True).encode()).hexdigest()
        factory_report['source_shell_material']=shell
    from source_common_emission import build as build_common_emission
    common=build_common_emission(root,slug,manifest,shared_root,dest)
    if common['charts'] or common.get('gaps'):
        manifest['source_common_emission']={k:common[k] for k in ('status','charts','gaps')}
        factory_report['source_common_emission']=common
        manifest['source_hash']=hashlib.sha256(json.dumps({k:v for k,v in manifest.items() if k!='source_hash'},sort_keys=True).encode()).hexdigest()
    from material_pipeline import apply_native_decals
    decals=apply_native_decals(source,plan,dest,slug)
    if decals['charts']:
        manifest['source_decal_material']=decals;factory_report['source_decal_material']=decals
        manifest['source_hash']=hashlib.sha256(json.dumps({k:v for k,v in manifest.items() if k!='source_hash'},sort_keys=True).encode()).hexdigest()
    write(dest/(slug+'.dye.json'),manifest)
    write(out/'source_dye_materials.json',dict(schema=1,manifest=str(dest/(slug+'.dye.json')),
        charts=len(charts),unsupported=unsupported,shared_textures=refs,complete=not unsupported,factory=factory_report))
    if resource_root:install_references(refs,shared_root,resource_root)
    return dict(weapon=slug,charts=len(charts),unsupported=len(unsupported),shared=len(set(r['content_sha256'] for r in refs)))

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--weapon',required=True)
    p.add_argument('--shared-root',type=Path,required=True);p.add_argument('--resource-root',type=Path)
    a=p.parse_args();print(build(a.root,a.weapon,a.shared_root,a.resource_root))
