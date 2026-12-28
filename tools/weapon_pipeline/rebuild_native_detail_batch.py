"""Refresh proven native detail UVs and rebuild factory materials in a batch.

The evidence is independently extracted from the original auxiliary buffers.
Source positions, UV0, animation, hierarchy and packed geometry are preserved.
Only explicitly listed roots are touched; lens/fallback compilation is separate.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import base64
import copy
import json
import shutil
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read,write,sha
from refresh_source_detail_uv import refresh
from source_dye_materials import build


def without_detail(value):
    if isinstance(value,dict):
        return {k:without_detail(v) for k,v in value.items() if k not in ('uv1','uv1_provenance')}
    if isinstance(value,list):return [without_detail(v) for v in value]
    return value


def canonical(value):
    return sha(json.dumps(value,sort_keys=True,separators=(',',':')).encode())


def rebuild(entry,evidence,shared,out):
    root=_project_path(Path(entry['root']));slug='weapon_'+str(entry['inventory']);work=out/str(entry['inventory'])
    work.mkdir(parents=True,exist_ok=True);backup=work/'before'
    live=_project_path(root/'converted/first_person');textures=live/'textures/gun/uv'
    for path in textures.glob(slug+'*'):
        target=backup/'textures'/path.name;target.parent.mkdir(parents=True,exist_ok=True)
        if not target.exists():shutil.copy2(path,target)
    protected=[p for folder in ('geo_models','animations','source_control_export') for p in (live/folder).rglob('*') if p.is_file()]
    protected+=list((_project_path(root/'source/materials')).glob('*'))
    hashes={str(p):sha(p.read_bytes()) for p in protected}
    source_paths=list((_project_path(root/'source/models')).glob('*.json'))+[_project_path(root/'converted/material_plan.json')]
    geometry={str(p):canonical(without_detail(read(p))) for p in source_paths}
    bbs=list(live.glob('*.bbmodel'))
    for p in bbs:
        target=backup/p.name
        if not target.exists():shutil.copy2(p,target)
    uv=refresh(root,evidence,backup/'source')
    result=build(root,slug,shared)
    pixels={}
    for suffix in ('','_n','_s','_r','_m','_i','_emission'):
        name=slug+suffix+'.png'
        a=np.asarray(Image.open(backup/'textures'/name).convert('RGBA'))
        b=np.asarray(Image.open(textures/name).convert('RGBA'))
        if a.shape!=b.shape or max(b.shape[:2])>2048:raise ValueError('Changed atlas dimensions: '+name)
        pixels[suffix or 'color']=int(np.any(a!=b,axis=-1).sum())
        if not np.array_equal(a[...,3],b[...,3]) and suffix=='':raise ValueError('Changed material coverage: '+name)
    for bb in bbs:
        original=read(bb);value=copy.deepcopy(original)
        if len(value['textures'])!=1:raise ValueError('Embedded atlas identity is ambiguous: '+str(bb))
        value['textures'][0]['source']='data:image/png;base64,'+base64.b64encode((textures/(slug+'.png')).read_bytes()).decode()
        check=copy.deepcopy(value);check['textures'][0]['source']=original['textures'][0]['source']
        if check!=original:raise ValueError('Blockbench geometry changed')
        write(bb,value)
    for p,h in hashes.items():
        if sha(_project_path(Path(p)).read_bytes())!=h:raise ValueError('Protected input changed: '+p)
    for p,h in geometry.items():
        if canonical(without_detail(read(p)))!=h:raise ValueError('Source geometry changed: '+p)
    report=dict(inventory=entry['inventory'],root=str(root),status='rebuilt',result=result,
                uv_parts=len(uv['parts']),changed_pixels=pixels,
                source_positions_uv0_hierarchy_animation_preserved=True,
                blockbench_embedded_color_only=[str(p) for p in bbs],protected_sha256=hashes)
    write(work/'rebuild.json',report)
    return report


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--roots',type=Path,required=True)
    parser.add_argument('--evidence',type=Path,required=True)
    parser.add_argument('--shared-root',type=Path,required=True)
    parser.add_argument('--out',type=Path,required=True)
    args=parser.parse_args();args.out.mkdir(parents=True,exist_ok=True)
    reports=[]
    for entry in read(args.roots):
        report=rebuild(entry,args.evidence,args.shared_root,args.out);reports.append(report)
        write(args.out/'batch-rebuild.json',reports)
        print(json.dumps({k:report[k] for k in ('inventory','uv_parts','changed_pixels')},ensure_ascii=True),flush=True)


if __name__=='__main__':main()
