"""Apply source-proven surface fixes and runtime-only cleanup to installed guns.

The caller owns the managed work directory. Geometry and animation are never
rewritten by these operations; source-density restoration is delegated to the
existing rebuild_native_density entry point.
"""
import argparse,copy,hashlib,json,shutil
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read,write,sha
from source_texture_free_surface import cold_surface


def install_file(staged,target,resources,work,changes):
    before=sha(target.read_bytes());after=sha(staged.read_bytes())
    if before==after:return
    relative=target.resolve().relative_to(resources.resolve())
    backup=work/'before_resources'/relative;backup.parent.mkdir(parents=True,exist_ok=True)
    if not backup.exists():shutil.copy2(target,backup)
    if sha(target.read_bytes())!=before:raise ValueError('Resource changed during surface repair: '+str(target))
    shutil.copy2(staged,target)
    changes.append(dict(path=str(target),before=before,sha256=after))


def repair_surfaces(resources,source_root,plan_path,work,slug):
    resources=Path(resources).resolve();source=Path(source_root)/'source';plan=read(plan_path);work=Path(work)
    assets=resources/'assets/destiny2_gunpack';uv=assets/'textures/gun/uv'
    with Image.open(uv/(slug+'.png')) as image:size=image.size
    if list(size)!=[plan['width'],plan['height']]:raise ValueError('Surface plan does not match installed atlas: '+slug)
    constant=[]
    for record in plan['charts']:
        if record['part']['render_stage']!='GenerateGbuffer':continue
        value=cold_surface(source,record)
        if value is not None:constant.append((record,value))
    lens_path=assets/'native'/(slug+'_lens.json');lens=read(lens_path) if lens_path.exists() else {}
    thermal=[layer['atlas_rect'] for layer in lens.get('layers',[]) if layer.get('gear_variant')==87]
    if not constant and not thermal:return dict(weapon=slug,uniform_charts=0,corrected_thermal_metal_pixels=0,changes=[])
    suffixes={'color':'','n':'_n','s':'_s','r':'_r','m':'_m','i':'_i','emission':'_emission'}
    paths={key:uv/(slug+suffix+'.png') for key,suffix in suffixes.items()}
    # In-place repairs keep the existing atlas contract, including all unknown
    # material pixels and every UV coordinate.
    changed=[];uniform_pixels=0;metal_pixels=0
    for key,path in paths.items():
        if not path.exists() or (not constant and key!='s'):continue
        with Image.open(path) as image:data=np.array(image.convert('RGBA'))
        original=data.copy()
        for record,value in constant:
            x,y,w,h=record['rect'];g=plan.get('gutter',4)
            data[y-g:y+h+g,x-g:x+w+g]=value['rgba8'][key]
            if key=='color':uniform_pixels+=(w+2*g)*(h+2*g)
        if key=='s' and thermal:
            with Image.open(paths['m']) as image:metal=np.array(image.convert('RGBA'))[...,0]
            for x,y,w,h in thermal:
                g=plan.get('gutter',4);region=np.s_[y-g:y+h+g,x-g:x+w+g]
                expected=np.where(metal[region]>=128,255,10).astype(np.uint8)
                metal_pixels+=int(np.count_nonzero(data[region][...,1]!=expected))
                data[region][...,1]=expected
        if np.array_equal(data,original):continue
        staged=work/'surfaces'/slug/path.name;staged.parent.mkdir(parents=True,exist_ok=True)
        Image.fromarray(data).save(staged,optimize=True)
        install_file(staged,path,resources,work,changed)
    result=dict(weapon=slug,uniform_charts=len(constant),uniform_pixels=uniform_pixels,
                corrected_thermal_metal_pixels=metal_pixels,changes=changed,geometry_changed=False,animation_changed=False)
    write(work/'surfaces'/slug/'receipt.json',result)
    print('SURFACE_REPAIRED',slug,len(changed),'files',metal_pixels,'metal pixels',flush=True)
    return result


def cleanup(resources,dependency_path,work):
    resources=Path(resources).resolve();work=Path(work);manifest=read(dependency_path)
    rows=manifest.get('cleanup',manifest.get('cleanup_candidates',manifest.get('remove',[])))
    if not rows:raise ValueError('No reviewed cleanup paths')
    removed=[]
    for row in rows:
        raw=row.get('path',row.get('source',row.get('src')));path=Path(raw)
        if not path.is_absolute():path=resources.parents[2]/path
        path=path.absolute();relative=path.resolve().relative_to(resources)
        if path.is_junction() or path.is_symlink() or not path.is_file():raise ValueError('Unexpected cleanup target: '+str(path))
        expected=row.get('sha256')
        if expected and sha(path.read_bytes())!=expected:raise ValueError('Reviewed cleanup image changed: '+str(path))
        removed.append(dict(path=str(path),bytes=path.stat().st_size,sha256=sha(path.read_bytes()),reason=row.get('reason')))
        path.unlink()
        build=resources.parents[2]/'build/resources/main'/relative
        if build.exists():
            if build.is_junction() or build.is_symlink() or not build.resolve().is_relative_to(resources.parents[2]/'build/resources/main'):
                raise ValueError('Unexpected build cleanup target: '+str(build))
            removed.append(dict(path=str(build),bytes=build.stat().st_size,sha256=sha(build.read_bytes()),reason='stale build copy'))
            build.unlink()
    result=dict(files=len(removed),bytes=sum(r['bytes'] for r in removed),removed=removed)
    write(work/'cleanup.json',result);print('CLEANED',result['files'],result['bytes'],'bytes',flush=True);return result


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('stage',choices=['surfaces','cleanup']);p.add_argument('--resources',type=Path,required=True)
    p.add_argument('--work',type=Path,required=True);p.add_argument('--sources',type=Path);p.add_argument('--dependencies',type=Path)
    a=p.parse_args()
    if a.stage=='cleanup':cleanup(a.resources,a.dependencies,a.work)
    else:
        results=[]
        for row in read(a.sources)['records']:
            if row.get('inventory') in (2819552809,3361694401) or not row.get('source_root') or not row.get('installed_extent_matches_plan'):continue
            results.append(repair_surfaces(a.resources,row['source_root'],row['material_plan'],a.work,row['slug']))
        write(a.work/'surfaces.json',results)
