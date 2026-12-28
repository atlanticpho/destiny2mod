"""Common PlayerGear source MRT packing for factory atlases.

Mirrors the runtime synthesizer and is checked against unmodified source DXBC.
The result is material data; Minecraft scene lighting/exposure is not baked.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from PIL import Image
from source_gear_forward import sample, linear, srgb, sat, overlay


def remap(value, p): return sat(p[2] + p[3]*sat(p[0]+p[1]*value))


def gbuffer(color, emission, ao):
    gain=1-sat(np.max(color+emission,axis=-1)-1)
    value=color*gain[...,None]+emission
    value/=np.maximum(1,np.max(value,axis=-1))[...,None]
    code=.5*(sat(ao)+sat(np.log2(np.maximum(0,np.max(emission,axis=-1))+.0078125)*.0769230798+.538461566))
    intensity=np.exp2(sat(code*2-1.00784314)*13-7)-.0078125
    return value,code,value*intensity[...,None]


def shade(albedo,gs,n,detail,dn,fields,prefix,decode,emission,base_metallic_scale_bias=(7.96875,0)):
    p=np.array(fields[prefix+'MaterialParams']);wp=np.array(fields[prefix+'WornMaterialParameters'])
    wear=remap(sat((gs[...,3]-.188235298)*1.231884),fields[prefix+'WearRemap'])
    active=gs[...,3]>=40/255
    tint=np.array(fields[prefix+'AlbedoTint'])[:3];wt=np.array(fields[prefix+'WornAlbedoTint'])[:3]
    old=overlay(wt+(overlay(wt,detail[...,:3])-wt)*sat(wp[0]),albedo[...,:3])
    new=overlay(tint+(overlay(tint,detail[...,:3])-tint)*sat(p[0]),albedo[...,:3])
    color=np.where(active[...,None],old+(new-old)*wear[...,None],albedo[...,:3])
    detail_s=sat(detail[...,3]*sat(gs[...,1]*4)+sat(gs[...,1]-.25))
    r=fields[prefix+'RoughnessRemap'];wr=fields[prefix+'WornRoughnessRemap']
    old=remap(gs[...,1],wr);old+=(remap(detail_s,wr)-old)*sat(wp[2])
    new=remap(gs[...,1],r);new+=(remap(detail_s,r)-new)*sat(p[2])
    smooth=old+(new-old)*wear
    spec=fields['SpecAaTransform'];advanced=fields[prefix+'MaterialAdvancedParams']
    amount=sat(wp[1])+(sat(p[1])-sat(wp[1]))*wear
    smooth=np.minimum(smooth,1+amount*(sat(dn[...,2]+spec[2])-1))
    aa=sat(advanced[1])
    if aa>1e-4:smooth=np.minimum(smooth,(-2*aa-.2)*smooth*-5.00250101-2*aa)
    smooth=np.where(active,smooth,gs[...,1])
    metal=np.where(active,sat(wp[3])+(sat(p[3])-sat(wp[3]))*wear,
                   sat(gs[...,3]*base_metallic_scale_bias[0]+base_metallic_scale_bias[1]))
    xy=n[...,:2]*decode[0]+decode[1]+(dn[...,:2]*spec[0]+spec[1])*amount[...,None]*active[...,None]
    normal=np.concatenate([xy,np.sqrt(np.maximum(0,1-np.sum(xy*xy,axis=-1)))[...,None]],axis=-1)
    normal/=np.maximum(np.linalg.norm(normal,axis=-1,keepdims=True),1e-12)
    e=np.zeros_like(color)
    snapshot=emission.get('factory_snapshot') if emission and emission.get('dynamic') else None
    if emission and (not emission['dynamic'] or snapshot is not None):
        mask=sat((gs[...,2]-.156862751)*1.18604648)**emission['mask_power']
        gain=snapshot['gain'] if snapshot else emission['gain']
        if emission['kind']=='dye':
            tint=fields[prefix+'EmissiveTintColorAndIntensityBias']
            if tint[3]!=0:e=np.array(tint[:3])*gain*(mask*wear*active)[...,None]
        else:e=np.array(snapshot['color'] if snapshot else emission['color'])*gain*mask[...,None]
    o0,o2y,glow=gbuffer(color,e,gs[...,0])
    return dict(color=o0,normal=normal[...,:2]*.5+.5,smoothness=sat(smooth),metal=metal,
                emission=glow,o2y=o2y,raw_color=color,raw_emission=e)


def bake_static_chart(source,record,native=False):
    """Rasterize a supported original material at its source crop density.

    Reuse the same source equations as the native dye synthesizer. The legacy
    six-image route stores pre-emission colour and independent source emission;
    the native route stores o0/o2 and continuous material data instead.
    """
    import hashlib,json
    from source_dye_recipes import PROGRAMS,factory_snapshot as common_snapshot
    from source_dye_materials import normal_decode,base_metallic_scale_bias,texture_slots,vertex_slot
    from source_texture_free_surface import cold_surface
    source=Path(source);part=record['part'];rw,rh=record['rect'][2:]
    constant=record.get('cold_surface') or cold_surface(source,record)
    names=['color','n','s','r','m','emission']+(['i','dye_base'] if native else [])
    if constant is not None:
        return {k:Image.new('RGBA',(rw,rh),tuple(constant['rgba8'][k])) for k in names}
    digest=hashlib.sha256((source/'materials'/(part['material']+'_Pixel.bin')).read_bytes()).hexdigest()
    from source_gear_shell import PROGRAMS as SHELL_PROGRAMS,material as shell_material,extra_coordinates,factory_snapshot
    shell_recipe=SHELL_PROGRAMS.get(digest)
    recipe=PROGRAMS.get(digest) or (dict(dye_selection='vertex') if shell_recipe else None)
    if recipe is None:raise ValueError('Source material has no owned static raster recipe: '+part['material'])
    materials=json.loads((source/'materials/materials.json').read_text(encoding='utf-8-sig'))
    stage=next(m for m in materials if m['material']==part['material'])['stages']['Pixel']
    cb=stage['cbuffer'];hlsl=(source/'materials'/(part['material']+'_Pixel.hlsl')).read_text(encoding='utf-8-sig')
    if shell_recipe:
        snapshot=factory_snapshot(stage,shell_recipe)
        if snapshot is not None:record['_factory_snapshot']=snapshot
    else:
        snapshot=common_snapshot(stage,recipe,part)
        if snapshot is not None:record['_factory_snapshot']=snapshot
    decode=normal_decode(hlsl,cb) if not shell_recipe else None
    metallic=base_metallic_scale_bias(stage,hlsl,recipe) or (7.96875,0)
    dyes=sorted(json.loads((source/'dyes.json').read_text(encoding='utf-8-sig')),key=lambda r:r['channel'])
    if [d['channel'] for d in dyes]!=['Weapon1','Weapon2','Weapon3']:raise ValueError('Missing source weapon dyes')
    cache={}
    def image(name,display=False):
        key=(name,display)
        if key not in cache:
            with Image.open(source/'textures'/(name+'.png')) as im:value=np.asarray(im.convert('RGBA'),dtype=np.float32)/255
            if display:value[...,:3]=linear(value[...,:3])
            cache[key]=value
        return cache[key]
    e=recipe.get('emission');emission=None
    if e:
        gain=cb[e['cb_index']][0] if e['kind']=='dye' else 1.
        if 'multiplier_cb_index' in e:gain*=cb[e['multiplier_cb_index']][0]
        emission=dict(kind=e['kind'],dynamic=e.get('dynamic',False),gain=gain,
                      mask_power=e.get('mask_power',1),color=cb[e['cb_index']][:3])
    if record.get('native_dye_chart') is not None:
        emission=record['native_dye_chart'].get('emission',emission)
    outputs={k:np.zeros((rh,rw,4),np.uint8) for k in names};covered=np.zeros((rh,rw),bool)
    view=({'raw_color':np.zeros((rh,rw,3),np.float32),'emission_weight':np.zeros((rh,rw),np.float32)}
          if record.get('_capture_source_view') else {})
    outputs['n'][:]=[128,128,255,255];outputs['s'][:]=[0,10,0,255]
    cx,cy,cw,ch=record['crop'];pw,ph=record['plate_size']
    uv0=np.asarray(part['uv']);uv1=np.asarray(part['uv1']);lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
    atlas=np.stack([(uv0[:,0]*pw-cx)*rw/cw,(cy+ch-uv0[:,1]*ph)*rh/ch],axis=-1)
    def encode(v,display=False):return np.uint8(np.floor(sat(srgb(v) if display else v)*255+.5))
    for tri in part['triangles']:
        ii=[lookup[int(v)] for v in tri];t=atlas[ii];matrix=np.vstack([t.T,np.ones(3)])
        if abs(np.linalg.det(matrix))<1e-9:continue
        x0,y0=np.maximum([0,0],np.floor(t.min(0)).astype(int));x1,y1=np.minimum([rw,rh],np.ceil(t.max(0)).astype(int))
        if x1<=x0 or y1<=y0:continue
        yy,xx=np.mgrid[y0:y1,x0:x1];weights=np.einsum('ij,jhw->hwi',np.linalg.inv(matrix),np.array([xx+.5,yy+.5,np.ones_like(xx)]))
        inside=weights.min(-1)>=-1e-6
        if not inside.any():continue
        baseuv=weights@uv0[ii];baseuv[...,1]=1-baseuv[...,1];detailuv=weights@uv1[ii]
        gs=sample(image(record['entity']+'_gstack'),baseuv)
        base=sample(image(record['entity']+'_albedo',True),baseuv);norm=sample(image(record['entity']+'_normal'),baseuv)
        if recipe['dye_selection']=='texture':
            slot=texture_slots(np.rint(sample(image(record['entity']+'_dyemap'),baseuv)*255).astype(np.uint8))
        else:
            slots=[vertex_slot(part['colour_slots'][i]) for i in ii]
            if len(set(slots))!=1:raise ValueError('Dye slot changes inside a source triangle')
            slot=np.full(inside.shape,slots[0])
        region=np.s_[y0:y1,x0:x1]
        for number in np.unique(slot[inside]):
            if not 0<=number<6:raise ValueError('Invalid source dye slot')
            row=dyes[int(number)//2];fields=row['fields'];prefix='Primary' if number%2==0 else 'Secondary';details=[]
            for index,key in enumerate(('DetailDiffuseTransform','DetailNormalTransform')):
                transform=np.asarray(fields[key]);coord=detailuv*transform[:2]+transform[2:]
                if part.get('uv1_provenance',{}).get('convention')!='native_d3d':coord[...,1]=1-coord[...,1]
                details.append(sample(image(row['textures'][index],index==0),coord,True))
            if shell_recipe:
                extra=None
                if shell_recipe.get('requires_extra_normal',shell_recipe.get('family')!='dye_emissive' or 'extra_decode' in shell_recipe):
                    bindings=[b for b in part['textures'] if b['slot']==10]
                    if len(bindings)!=1:raise ValueError('Original shell normal binding is missing')
                    extra=sample(image(bindings[0]['hash']),extra_coordinates(baseuv,np.asarray(cb),shell_recipe),True)
                result=shell_material(base,gs,norm,*details,extra,fields,prefix,np.asarray(cb),shell_recipe)
            else:result=shade(base,gs,norm,*details,fields,prefix,decode,emission,metallic)
            # GenerateGbuffer recipes write a material index to o0.a, not
            # transparency. Their coverage comes from the source triangles.
            selected=inside&(slot==number);alpha=np.full(inside.shape,255,np.uint8)
            if recipe.get('static_cutout'):
                cutout=recipe['static_cutout']
                if cb[cutout['dither_cb_index']][0]!=0:raise ValueError('Static cutout has a live dither input')
                selected &= gs[...,cutout['gstack_channel']]>=cb[cutout['threshold_cb_index']][0]
            if view:
                view['raw_color'][region][selected]=result['raw_color'][selected]
                view['emission_weight'][region][selected]=sat((gs[...,2]-.156862751)*1.18604648)[selected]
            values={'color':result['color'] if native else result['raw_color'],
                    'emission':result['emission'] if native else result['raw_emission']/np.maximum(1,np.max(result['raw_emission'],axis=-1))[...,None]}
            for key in ('color','emission'):outputs[key][region][...,:3][selected]=encode(values[key],True)[selected]
            outputs['color'][region][...,3][selected]=alpha[selected]
            outputs['emission'][region][...,3][selected]=np.where(np.any(outputs['emission'][region][...,:3]>0,axis=-1),alpha,0)[selected]
            outputs['n'][region][...,:2][selected]=encode(result['normal'])[selected]
            outputs['n'][region][...,2][selected]=encode(gs[...,0])[selected]
            outputs['s'][region][...,0][selected]=encode(result['smoothness'])[selected]
            outputs['s'][region][...,1][selected]=np.where(result['metal']>=.5,255,10)[selected]
            radiance=np.max(values['emission'],axis=-1)
            outputs['s'][region][...,3][selected]=np.where(radiance>0,np.maximum(1,np.floor(sat(radiance)*254+.5)),255).astype(np.uint8)[selected]
            for key,value in [('r',1-result['smoothness']),('m',result['metal'])]:
                outputs[key][region][...,:3][selected]=np.repeat(encode(value)[...,None],3,axis=-1)[selected]
                outputs[key][region][...,3][selected]=255
            if native:
                active=gs[...,3]>=40/255;advanced=fields[prefix+'MaterialAdvancedParams'][0]
                import re
                index=re.search(r'cb0\[(\d+)\]\.x \+ 128\.5',hlsl)
                base_index=cb[int(index.group(1))][0] if index else -1
                gate=np.where(active,sat(fields[prefix+'MaterialParams'][3]),result['metal'])
                code=np.where(gate<=.0500000007,(np.where(active,advanced,base_index)+128.5)/256,0)
                if 'index' in result:code=sat(result['index'])
                material=np.stack([code,result['metal'],result['o2y'],np.ones_like(code)],axis=-1)
                outputs['i'][region][selected]=encode(material)[selected]
                outputs['dye_base'][region][...,:3][selected]=encode(result['raw_color'],True)[selected]
                outputs['dye_base'][region][...,3][selected]=encode(gs[...,0])[selected]
        coverage=inside
        if recipe.get('static_cutout'):
            cutout=recipe['static_cutout'];coverage=inside&(gs[...,cutout['gstack_channel']]>=cb[cutout['threshold_cb_index']][0])
        covered[region]|=coverage
    # Extend only within this chart; no cross-material sampling or resizing.
    valid=covered.copy()
    for _ in range(4):
        old=valid.copy()
        for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
            neighbor=np.roll(old,(dy,dx),(0,1))
            if dy>0:neighbor[:dy]=False
            if dy<0:neighbor[dy:]=False
            if dx>0:neighbor[:,:dx]=False
            if dx<0:neighbor[:,dx:]=False
            take=~valid&neighbor
            for value in [*outputs.values(),*view.values()]:value[take]=np.roll(value.copy(),(dy,dx),(0,1))[take]
            valid|=take
    if view:record['_source_view_data']=dict(**view,coverage=valid)
    return {key:Image.fromarray(value) for key,value in outputs.items()}


def bake_factory(manifest,destination,slug,shared_root,material):
    """Rebuild covered source charts from neutral inputs; repeated calls never re-tint a prior result."""
    destination=_project_path(Path(destination));cache={}
    def image(path,decode=False):
        key=(path,decode)
        if key not in cache:
            ns,name=path.split(':',1)
            value=np.asarray(Image.open(_project_path(Path(shared_root))/'assets'/ns/name).convert('RGBA'),dtype=float)/255
            if decode:value[...,:3]=linear(value[...,:3])
            cache[key]=value
        return cache[key]
    raw={key:image(path,key=='albedo') for key,path in manifest['inputs'].items() if key!='slots'}
    slots=np.rint(image(manifest['inputs']['slots'])[...,2]*255).astype(int)
    output={key:np.array(Image.open(destination/(slug+suffix+'.png')).convert('RGBA'))
            for key,suffix in [('color',''),('normal','_n'),('specular','_s'),('emission','_emission')]}
    output['material']=np.array(material)
    h,w=slots.shape;output['raw_color']=np.zeros((h,w,4),np.uint8)
    coverage=np.zeros((h,w),bool);dyes={r['channel']:r for r in manifest['default_dyes']}
    def encode(values,display=False):return np.uint8(np.floor(sat(srgb(values) if display else values)*255+.5))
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
            b=((t[5]-t[1])*(xx-t[4])+(t[0]-t[4])*(yy-t[5]))/det;c=1-a-b
            inside=np.minimum(a,np.minimum(b,c))>=-1e-6
            uv=np.stack([a*t[6]+b*t[8]+c*t[10],a*t[7]+b*t[9]+c*t[11]],axis=-1)
            sl=slots[y0:y1+1,x0:x1+1] if chart['recipe']['dye_selection']=='texture' else np.full(inside.shape,int(t[12]))
            for slot in np.unique(sl[inside]):
                if not 0<=slot<6:raise ValueError('Invalid factory source dye slot')
                row=dyes['Weapon'+str(slot//2+1)];f=row['fields'];prefix='Primary' if slot%2==0 else 'Secondary'
                detail=[]
                for index,key in enumerate(('DetailDiffuseTransform','DetailNormalTransform')):
                    transform=np.array(f[key]);coords=uv*transform[:2]+transform[2:]
                    if manifest.get('detail_uv_convention')!='native_d3d':coords[...,1]=1-coords[...,1]
                    detail.append(sample(image(row['textures'][index],index==0),coords,True))
                region=np.s_[y0:y1+1,x0:x1+1];gs=raw['gstack'][region]
                result=shade(raw['albedo'][region],gs,raw['normal'][region],*detail,f,prefix,chart['normal_decode'],chart.get('emission'),
                             chart.get('base_metallic_scale_bias',(7.96875,0)))
                sel=inside&(sl==slot);alpha=output['color'][region][...,3]
                output['color'][region][...,:3][sel]=encode(result['color'],True)[sel]
                output['normal'][region][...,:2][sel]=encode(result['normal'])[sel]
                output['normal'][region][...,2][sel]=encode(gs[...,0])[sel]
                output['specular'][region][...,0][sel]=encode(result['smoothness'])[sel]
                output['specular'][region][...,1][sel]=np.where(result['metal']>=.5,255,10)[sel]
                glow=encode(result['emission'],True);radiance=np.max(result['emission'],axis=-1)
                output['specular'][region][...,3][sel]=np.where(radiance>0,np.maximum(1,np.floor(sat(radiance)*254+.5)),255).astype(np.uint8)[sel]
                output['emission'][region][...,:3][sel]=glow[sel]
                output['emission'][region][...,3][sel]=np.where(glow.max(axis=-1)>0,alpha,0)[sel]
                output['material'][region][...,2][sel]=encode(result['o2y'])[sel]
                output['raw_color'][region][...,:3][sel]=encode(result['raw_color'],True)[sel]
                output['raw_color'][region][...,3][sel]=encode(gs[...,0])[sel]
            covered[y0-ry:y1-ry+1,x0-rx:x1-rx+1]|=inside
        for _ in range(manifest.get('gutter',4)):
            old=covered.copy();new=old.copy()
            for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
                neighbor=np.roll(old,(dy,dx),(0,1))
                if dy>0:neighbor[:dy]=False
                if dy<0:neighbor[dy:]=False
                if dx>0:neighbor[:,:dx]=False
                if dx<0:neighbor[:,dx:]=False
                take=~new&neighbor
                for value in output.values():
                    tile=value[ry:ry+rh,rx:rx+rw];tile[take]=np.roll(tile.copy(),(dy,dx),(0,1))[take]
                new|=take
            covered=new
        g=manifest.get('gutter',4)
        for value in output.values():value[ry-g:ry+rh+g,rx-g:rx+rw+g]=np.pad(value[ry:ry+rh,rx:rx+rw],((g,g),(g,g),(0,0)),mode='edge')
        coverage[ry-g:ry+rh+g,rx-g:rx+rw+g]|=np.pad(covered,((g,g),(g,g)),mode='edge')
    # UV-independent source surfaces must not inherit entity image data or
    # disappear when the common dye factory rebuilds its material channels.
    for surface in manifest.get('factory_surfaces',[]):
        x,y,cw,ch=surface['rect'];g=manifest.get('gutter',4)
        region=np.s_[y-g:y+ch+g,x-g:x+cw+g]
        for key,channel in [('color','color'),('normal','n'),('specular','s'),
                            ('emission','emission'),('material','i'),('raw_color','dye_base')]:
            output[key][region]=surface['rgba8'][channel]
        coverage[region]=True
    # Keep unsupported charts' existing rough/metal channels, changing only source-proven pixels.
    for key,suffix in [('roughness','_r'),('metal','_m')]:
        path=destination/(slug+suffix+'.png');value=np.array(Image.open(path).convert('RGBA'))
        scalar=255-output['specular'][...,0] if key=='roughness' else output['material'][...,1]
        for k in range(3):value[...,k][coverage]=scalar[coverage]
        output[key]=value
    suffixes={'color':'','normal':'_n','specular':'_s','emission':'_emission','material':'_i',
              'raw_color':'_dye_base','roughness':'_r','metal':'_m'}
    for key,value in output.items():Image.fromarray(value).save(destination/(slug+suffixes[key]+'.png'),optimize=True)
    return dict(encoding='native_gbuffer_o0_o2_v1',pixels=int(coverage.sum()),
        color='Source normalized o0; RGB encoded sRGB for Minecraft texture storage',
        material='R=o0.a UNORM8; G=continuous metal; B=o2.y UNORM8; A=covered source chart',
        smoothness='LabPBR _s.r=source smoothness; roughness _r=1-s',
        fallback='Emission PNG clips HDR to RGBA8; ordinary native Gear uses o2.y without this clipping',
        boundaries=['Source scene auxiliary glow/exposure are not inferred.','Source dynamic material CB programs remain in their owned runtime pass.'])
