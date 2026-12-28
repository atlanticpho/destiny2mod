"""Export weapon-owned transparent material inputs, including typed cube faces.

Resource closure is separate from shader support. This does not replace the
source reflection with a flat colour plate or claim missing externs are decoded.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import subprocess
from source_motion import read,write,sha
from shared_textures import import_texture

FACES=('px','nx','py','ny','pz','nz')

def native_mips(texture,shared,face=None):
    source=texture.get('native_mips')
    if not source:return []
    rows=source['levels']
    if len(rows)!=source['native_mip_count']:raise ValueError('Native mip extent')
    result=[]
    for level,row in enumerate(rows):
        if row['mip']!=level or (row['width'],row['height'])!=(max(1,texture['width']>>level),max(1,texture['height']>>level)):
            raise ValueError('Native mip dimensions')
        path=next(f['file'] for f in row['faces'] if f['face']==face) if face else row['file']
        ref=import_texture(path,shared)
        if (ref['width'],ref['height'])!=(row['width'],row['height']):raise ValueError('Decoded native mip dimensions')
        result.append(ref)
    return result

def cube_reference(texture,shared):
    if texture['dimension']!='CUBE':raise ValueError('Expected cube texture')
    faces=texture.get('faces',[])
    if len(faces)!=6 or set(f['face'] for f in faces)!=set(FACES):raise ValueError('Incomplete or duplicate cube faces')
    result={f['face']:import_texture(f['file'],shared) for f in faces}
    for face,ref in result.items():
        mips=native_mips(texture,shared,face)
        if mips:
            if mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Cube mip0 changed')
            ref['mips']=mips
    sizes={(r['width'],r['height']) for r in result.values()}
    if len(sizes)!=1 or any(w!=h or w!=texture['width'] for w,h in sizes):raise ValueError('Cube face dimensions disagree')
    return dict(dimension='CUBE',face_order=list(FACES),faces=result,srgb=texture['srgb'],
                exported_mip_levels=len(result['px'].get('mips',[])) or 1,native_mip_chain_preserved=bool(result['px'].get('mips')),source_dds=texture['dds'])

def build(root,shared):
    root=_project_path(Path(root));path=_project_path(root/'source/lens_effects/materials/materials.json')
    materials=read(path) if path.exists() else [];surfaces=[];gaps=[]
    if isinstance(materials,dict):materials=[materials]
    programs={};program_references=[]
    for material in materials:
        inputs=[]
        for stage,s in material['stages'].items():
            program=path.parent/f"{material['material']}_{stage}.bin"
            if not program.exists():gaps.append(dict(material=material['material'],stage=stage,reason='Shader binary not exported'))
            else:
                binary=program.read_bytes()
                if not binary.startswith(b'DXBC'):gaps.append(dict(material=material['material'],stage=stage,reason='Invalid shader binary container'))
                else:
                    digest=sha(binary);programs.setdefault(digest,dict(sha256=digest,file=str(program),bytes=len(binary)))
                    program_references.append(dict(material=material['material'],stage=stage,source_shader=s.get('shader'),program_sha256=digest))
            for texture in s.get('textures',[]):
                try:
                    if texture['dimension']=='CUBE':reference=cube_reference(texture,shared)
                    elif texture['dimension']=='D2':
                        ref=import_texture(texture['file'],shared);mips=native_mips(texture,shared)
                        if mips:
                            if mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('2D mip0 changed')
                            ref['mips']=mips
                        reference=dict(dimension='D2',image=ref,srgb=texture['srgb'])
                    else:raise ValueError('Unimplemented texture dimension '+texture['dimension'])
                    inputs.append(dict(stage=stage,slot=texture['slot'],source_tag=texture['tag'],resource=reference))
                except (ValueError,KeyError,FileNotFoundError) as e:gaps.append(dict(material=material['material'],slot=texture['slot'],reason=str(e)))
        surfaces.append(dict(material=material['material'],inputs=inputs,source_externs=material['externs'],
            runtime_ready=False,remaining=['view-dependent reflection and source material TFX execution','native cube mip chain']))
    result=dict(schema=1,surfaces=surfaces,resource_gaps=gaps,shared_root=str(_project_path(Path(shared)).resolve()),
                shader_programs=list(programs.values()),program_references=program_references,
                shader_bytes_complete=bool(materials) and len(program_references)==sum(len(m['stages']) for m in materials),
                runtime_ready=False,source_forward_rgb_recovered=False)
    write(_project_path(root/'converted/source_lens_assets.json'),result)
    return result

def extract(root,game,charm,powershell,shared):
    root=_project_path(Path(root)).resolve();folder=_project_path(root/'source/lens_effects');folder.mkdir(parents=True,exist_ok=True)
    plan=read(_project_path(root/'converted/material_plan.json'))
    from source_art_regions import selected_charts
    from source_gear_pattern import OPAQUE_PROGRAMS
    def active(c):
        if c['part']['render_stage'] in ('Transparents','Distortion'):return True
        p=_project_path(root/'source/materials'/f"{c['part']['material']}_Pixel.bin")
        return p.exists() and sha(p.read_bytes()) in OPAQUE_PROGRAMS
    tags=sorted({c['part']['material'] for c in selected_charts(root,plan['charts']) if active(c)})
    if tags:
        request=folder/'materials.txt';request.write_text('\n'.join(tags)+'\n')
        subprocess.run([powershell,'-NoProfile','-File',str(_project_path(Path(__file__)).with_name('charm_bridge.ps1')),
            '-Action','materials','-TagList',str(request),'-OutputDirectory',str(folder),
            '-GameDirectory',game,'-CharmDirectory',charm,'-SharedTextureDirectory',str(_project_path(Path(shared))/'source_textures')],check=True)
    # Plate-backed programs have no per-material t0/t2 texture records. Follow
    # their entity model parent instead of treating the preview PNG as a source
    # texture with an invented/generated mip chain.
    from source_gear_pattern import PROGRAMS
    plate_entities=set()
    for chart in selected_charts(root,plan['charts']):
        program=_project_path(root/'source/materials'/f"{chart['part']['material']}_Pixel.bin")
        if program.exists() and PROGRAMS.get(sha(program.read_bytes()),(None,None))[0]==18:
            plate_entities.add(chart['entity'])
    if plate_entities:
        from source_entity_plate_mips import extract as extract_plates
        extract_plates(root,plate_entities,game,charm,powershell)
    return build(root,shared)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root',type=Path);p.add_argument('--extract',action='store_true')
    p.add_argument('--shared-root',required=True)
    for key in ('game','charm','powershell'):p.add_argument('--'+key)
    a=p.parse_args()
    if a.extract and not all((a.game,a.charm,a.powershell)):p.error('Extraction paths required')
    result=extract(a.root,a.game,a.charm,a.powershell,a.shared_root) if a.extract else build(a.root,a.shared_root)
    print(dict(surfaces=len(result['surfaces']),resource_gaps=result['resource_gaps'],runtime_ready=False))
