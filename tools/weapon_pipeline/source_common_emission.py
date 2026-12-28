"""Preserve live fixed-colour PlayerGear emission through the proven view v2 path.

Only the selected TFX output closure is admitted. Other scene/global material
inputs do not justify dropping an independently known ADS-controlled emitter.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import copy
import numpy as np
from PIL import Image
from source_motion import read, write, sha
from source_gear_forward import linear, srgb, sat
from source_dye_pixels import gbuffer
from source_shell_emission import compile_emission, inputs
from reticle_material import evaluate


def coverage(chart):
    rx,ry,rw,rh=chart['rect'];covered=np.zeros((rh,rw),bool)
    for triangle in chart['triangles']:
        t=np.array(triangle[:6]).reshape(3,2)
        matrix=np.vstack([t.T,np.ones(3)])
        if abs(np.linalg.det(matrix))<1e-9:continue
        x0,y0=np.maximum([rx,ry],np.floor(t.min(0)).astype(int))
        x1,y1=np.minimum([rx+rw,ry+rh],np.ceil(t.max(0)).astype(int))
        if x1<=x0 or y1<=y0:continue
        yy,xx=np.mgrid[y0:y1,x0:x1]
        weights=np.einsum('ij,jhw->hwi',np.linalg.inv(matrix),np.array([xx+.5,yy+.5,np.ones_like(xx)]))
        covered[y0-ry:y1-ry,x0-rx:x1-rx]|=weights.min(-1)>=-1e-6
    return covered


def build(root,slug,manifest,shared_root,destination=None):
    root=_project_path(Path(root));destination=_project_path(Path(destination)) if destination else _project_path(root/'converted/first_person/textures/gun/uv')
    materials={m['material']:m for m in read(_project_path(root/'source/materials/materials.json'))}
    owned=[];gaps=[]
    for chart in manifest['charts']:
        e=chart.get('emission')
        if not e or not e.get('dynamic') or e['kind']!='fixed':continue
        binding,gap=compile_emission(root,materials[chart['material']]['stages']['Pixel'],chart['recipe']['emission'])
        if gap:gaps.append(dict(material=chart['material'],reason=gap));continue
        owned.append((chart,binding))
    if not owned:
        return dict(schema=1,status='not_required' if not gaps else 'source_inputs_unbound',charts=[],gaps=gaps)
    def image(path):return np.array(Image.open(path).convert('RGBA'))
    suffixes={'color':'','specular':'_s','material':'_i','emission':'_emission'}
    output={k:image(destination/(slug+s+'.png')) for k,s in suffixes.items()}
    before={k:v.copy() for k,v in output.items()}
    raw_base=image(destination/(slug+'_dye_base.png'))
    ns,path=manifest['inputs']['gstack'].split(':',1)
    gs=image(_project_path(Path(shared_root))/'assets'/ns/path).astype(float)/255
    metadata=destination/(slug+'.view.json')
    view=read(metadata) if metadata.exists() else dict(schema='destiny_native_gear_view_v1',programs=[])
    viewmask=image(destination/(slug+'_view.png')) if metadata.exists() else np.zeros_like(output['color'])
    old_programs=view.get('emission_programs',[]);programs=[]
    raw=image(destination/(slug+'_shell_raw.png')) if old_programs else output['emission'].copy()
    # Idempotence: shell build may be absent, so remove only our prior entries.
    old_ids=viewmask[...,1].copy()
    for i,p in enumerate(old_programs,1):
        select=old_ids==i
        if p.get('family')=='common_fixed_emission':
            viewmask[select,1:3]=0;raw[select]=output['emission'][select]
        else:
            programs.append(p);viewmask[...,1][select]=len(programs)
    rows=[];encode=lambda v:np.uint8(np.floor(sat(v)*255+.5))
    for chart,binding in owned:
        rx,ry,rw,rh=chart['rect'];region=np.s_[ry:ry+rh,rx:rx+rw]
        covered=coverage(chart);valid=covered.copy()
        for _ in range(manifest.get('gutter',4)):
            old=valid.copy()
            for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
                neighbor=np.roll(old,(dy,dx),(0,1))
                if dy>0:neighbor[:dy]=False
                if dy<0:neighbor[dy:]=False
                if dx>0:neighbor[:,:dx]=False
                if dx<0:neighbor[:,dx:]=False
                valid|=neighbor
        e=chart['emission'];weight=sat((gs[region][...,2]-.156862751)*1.18604648)**e['mask_power']
        source_color=linear(raw_base[region][...,:3]/255)
        active=int(np.count_nonzero(covered&(gs[region][...,3]>=40/255)))
        program=dict(family='common_fixed_emission',material=chart['material'],source_program=chart['source_program'],
                     **binding,raw_color_scale=1.,mask_power=e['mask_power'],
                     raw_color_uses_dye=bool(active),raw_color_source='factory _dye_base.png; before o0/E encoding')
        if program not in programs:programs.append(program)
        programid=programs.index(program)+1
        if programid>8:raise ValueError('Original live Gear emission exceeds runtime program capacity')
        bits=np.floor(weight*65535+.5).astype('uint16')
        viewmask[region][...,1][valid]=programid
        viewmask[region][...,2][valid]=(bits>>8).astype('uint8')[valid]
        viewmask[region][...,3][valid]=255
        raw[region][...,:3][valid]=raw_base[region][...,:3][valid]
        raw[region][...,3][valid]=(bits&255).astype('uint8')[valid]
        # Iris/no native Gear path still receives real source hip emission.
        # This frozen state is a fallback; the normal renderer replaces it live.
        defaults={'79FD498A':[0.]*4,'32CC5402':[0.]*4,'1:0:float':0.,'1:1:float':0.}
        value=np.array(evaluate(binding['expression'],defaults)[:3])
        chart['emission']['source_color_expression']=copy.deepcopy(binding['expression'])
        chart['emission']['factory_snapshot']=dict(color=value.tolist(),gain=1,
            state={'aim':0.0,'rounds':0.0,'frame_seconds':0.0},
            scope='source neutral snapshot for non-native-render paths; live view v2 owns the runtime emission')
        color,code,glow=gbuffer(source_color,value*weight[...,None],gs[region][...,0])
        output['color'][region][...,:3][valid]=encode(srgb(color))[valid]
        output['material'][region][...,2][valid]=encode(code)[valid]
        encoded_glow=encode(srgb(glow))
        output['emission'][region][...,:3][valid]=encoded_glow[valid]
        output['emission'][region][...,3][valid]=np.where(encoded_glow.max(-1)>0,output['color'][region][...,3],0).astype('uint8')[valid]
        radiance=glow.max(-1)
        output['specular'][region][...,3][valid]=np.where(radiance>0,np.maximum(1,np.floor(sat(radiance)*254+.5)),255).astype('uint8')[valid]
        gutter=manifest.get('gutter',4)
        for im in [*output.values(),viewmask,raw]:
            im[ry-gutter:ry+rh+gutter,rx-gutter:rx+rw+gutter]=np.pad(im[region],((gutter,gutter),(gutter,gutter),(0,0)),mode='edge')
        rows.append(dict(material=chart['material'],rect=chart['rect'],emission_program=programid,
                         source_tfx_sha256=binding['source_tfx_sha256'],covered_pixels=int(covered.sum()),
                         nonzero_emission_mask_pixels=int(np.count_nonzero(covered&(weight>0))),
                         covered_dye_active_pixels=active,hip_source_color_gain=value.tolist(),
                         static_fallback='original TFX at ADS=0, frame=0; not a frozen replacement for native live input'))
    output['color'][...,3]=before['color'][...,3]
    for key,suffix in suffixes.items():Image.fromarray(output[key]).save(destination/(slug+suffix+'.png'),optimize=True)
    Image.fromarray(viewmask).save(destination/(slug+'_view.png'),optimize=True)
    Image.fromarray(raw).save(destination/(slug+'_shell_raw.png'),optimize=True)
    view.update(schema='destiny_native_gear_view_v2',mask=f'destiny2_gunpack:textures/gun/uv/{slug}_view.png',
                raw_color=f'destiny2_gunpack:textures/gun/uv/{slug}_shell_raw.png',emission_programs=programs,
                encoding='mask G=program, B=weight high; raw A=weight low; source raw linear RGB / program scale stored sRGB')
    write(metadata,view)
    report=dict(schema=1,status='source_common_emission',charts=rows,gaps=gaps,view_manifest=view,
                alpha_unchanged=bool(np.array_equal(before['color'][...,3],output['color'][...,3])),
                changed_pixels={k:int(np.any(v!=before[k],axis=-1).sum()) for k,v in output.items()})
    write(_project_path(root/'converted/source_common_emission.json'),report)
    return report
