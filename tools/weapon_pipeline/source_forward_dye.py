"""Source PlayerGear dye payload for verified forward program 15.

The source plate UVs/UV1 and slots survive independently of the packed opaque
atlas. Only color and tangent-space normal are consumed by the forward shader.
Its reflection, coverage, lighting and runtime inputs remain in that program.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import hashlib
import json
import shutil
from pathlib import Path
from PIL import Image
from shared_textures import import_texture, install_references
from source_dye_materials import SCHEMA, vertex_slot
from source_motion import read, write

PIXEL='f70c151373c139fc6e4ca0e4d1d5c3509c5e4c3e23e1f15bf78b828f410e3836'


def build(root, chart, shared_root, color, normal, cb, pixel):
    if pixel != PIXEL:
        raise ValueError('Unverified forward PlayerGear dye program')
    root=_project_path(Path(root));shared_root=_project_path(Path(shared_root));source=_project_path(root/'source')
    inventory=read(source/'catalog.json')['items'][0]['inventory_hash']
    part=chart['part'];entity=chart['entity'];w,h=chart['plate_size']
    if w<=0 or h<=0 or max(w,h)>2048:
        raise ValueError('Forward dye source plate exceeds 2K budget')
    slug=f'weapon_{inventory}_forward_{entity.lower()}_{part["index"]}'
    dest=_project_path(root/'converted/first_person/textures/gun/uv');dest.mkdir(parents=True,exist_ok=True)
    prefix='destiny2_gunpack:textures/gun/uv/'+slug
    refs=[]
    def shared(path):
        ref=import_texture(path,shared_root);refs.append(ref)
        if (ref['width'],ref['height'])!=(w,h) and path.name.startswith(entity+'_'):
            raise ValueError('Forward source plate dimensions differ')
        return ref['texture'].replace(':',':textures/')+'.png'
    inputs={name:shared(source/'textures'/f'{entity}_{name}.png') for name in ('albedo','normal','gstack')}
    temp=_project_path(root/'converted/forward_gear');temp.mkdir(parents=True,exist_ok=True)
    slot_path=temp/f'{entity}_{part["index"]}_slots.png'
    Image.new('RGBA',(w,h),(0,0,0,255)).save(slot_path)
    inputs['slots']=shared(slot_path)
    ids={int(v):i for i,v in enumerate(part['vertex_indices'])};triangles=[]
    for tri in part['triangles']:
        indices=[ids[int(j)] for j in tri]
        slots=[vertex_slot(part['colour_slots'][j]) for j in indices]
        if len(set(slots))!=1:
            raise ValueError('Forward dye slot varies within source triangle')
        atlas=[coord for j in indices for coord in (part['uv'][j][0]*w,(1-part['uv'][j][1])*h)]
        detail=[coord for j in indices for coord in part['uv1'][j]]
        triangles.append([round(v,7) for v in atlas+detail]+[slots[0]])
    dyes=copy.deepcopy(read(source/'dyes.json'))
    if sorted(d['channel'] for d in dyes)!=['Weapon1','Weapon2','Weapon3']:
        raise ValueError('Forward dye set incomplete')
    for dye in dyes:
        if 'locked' not in dye:
            raise ValueError('Forward dye locking provenance missing')
        textures=[]
        for name in dye['textures']:
            path=source/'textures'/(name+'.png')
            with Image.open(path) as im:
                if max(im.size)>2048:
                    im.thumbnail((2048,2048),Image.Resampling.LANCZOS)
                    path=temp/(name+'.png');im.save(path)
            textures.append(shared(path))
        dye['textures']=textures
    # The async common material cache expects a complete companion set. S/E are
    # inert here: the forward renderer consumes C/N only, never these placeholders.
    shutil.copy2(color,dest/(slug+'.png'));shutil.copy2(normal,dest/(slug+'_n.png'))
    Image.new('RGBA',(w,h),(128,10,0,255)).save(dest/(slug+'_s.png'))
    Image.new('RGBA',(w,h),(0,0,0,0)).save(dest/(slug+'_emission.png'))
    manifest=dict(schema=SCHEMA,source_inventory_hash=inventory,width=w,height=h,gutter=2,
        inputs=inputs,default_dyes=dyes,
        charts=[dict(material=part['material'],source_program=pixel,rect=[0,0,w,h],
            recipe=dict(dye_selection='vertex'),normal_decode=cb[5][:2],color_tint=cb[4][:3],
            emission=None,triangles=triangles)],
        factory=dict(color=prefix+'.png',normal=prefix+'_n.png',specular=prefix+'_s.png',emission=prefix+'_emission.png'),
        consumed_channels=['color','normal'],unsupported=[],complete=True,
        boundaries=['Forward native reflection, coverage and lighting remain in the original runtime material',
                    'Only source PlayerGear color and normal use the selected dye; no whole-surface RGB tint'])
    manifest['detail_uv_convention']=part.get('uv1_provenance',{}).get('convention','legacy_preview')
    manifest['source_hash']=hashlib.sha256(json.dumps(manifest,sort_keys=True).encode()).hexdigest()
    manifest_path=dest/(slug+'.dye.json');write(manifest_path,manifest)
    report_path=_project_path(root/'converted/source_forward_dyes.json');report=read(report_path) if report_path.exists() else {}
    rows={r['texture']:r for r in report.get('layers',[])}
    texture=prefix.replace(':textures/',':')
    rows[texture]=dict(texture=texture,manifest=str(manifest_path),shared_textures=refs,
                       source_program=pixel,material=part['material'])
    write(report_path,dict(schema=1,layers=list(rows.values())))
    return dict(texture=texture)


def install(root, shared_root, resource_root):
    """Stage only the explicit forward-dye payload, including shared dependencies."""
    path=_project_path(Path(root)/'converted/source_forward_dyes.json')
    report=read(path) if path.exists() else {}
    for row in report.get('layers',[]):
        manifest_path=_project_path(Path(row['manifest']));manifest=read(manifest_path)
        ns,path=row['texture'].split(':',1)
        target=_project_path(Path(resource_root))/'assets'/ns/'textures'/path
        target.parent.mkdir(parents=True,exist_ok=True)
        shutil.copy2(manifest_path,target.with_suffix('.dye.json'))
        for key in ('color','normal','specular','emission'):
            location=manifest['factory'][key];namespace,relative=location.split(':',1)
            source=manifest_path.parent/_project_path(Path(relative)).name
            dest=_project_path(Path(resource_root))/'assets'/namespace/relative
            dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(source,dest)
        install_references(row['shared_textures'],shared_root,resource_root)
    return len(report.get('layers',[]))
