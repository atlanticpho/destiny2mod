"""Owned material preparation and bake, preserving the original source-plate assembly."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,os,shutil,subprocess,sys,traceback
from pathlib import Path
from current_weapon_motion import np
from source_motion import read,write,sha
from material_pipeline import prepare,pack,material_export_request

REPO=_project_path(Path(__file__)).resolve().parents[2]
PW='C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/powershell/pwsh.EXE'
LIB=_project_path(Path(os.environ['APPDATA']))/'Blender Foundation/Blender/4.3/scripts/addons/D2MapImporter/blends/D2GearShader.blend'

def run(folder):
    root=_project_path(Path(folder));slug='weapon_'+root.name;out=_project_path(root/'converted');source=_project_path(root/'source')
    logdir=_project_path(root/'material_conversion');logdir.mkdir(exist_ok=True)
    def command(label,args):
        with (logdir/(label+'.log')).open('w',encoding='utf8') as log:
            subprocess.run([str(a) for a in args],stdout=log,stderr=subprocess.STDOUT,check=True,cwd=REPO)
    def bridge(action,*extra):
        command(action,[PW,'-NoProfile','-File',_project_path(REPO/'tools/weapon_pipeline/charm_bridge.ps1'),
            '-Action',action,'-OutputDirectory',source,*extra])
    if not (source/'dye_source.json').exists():bridge('dyes','-InventoryHash',root.name)
    materials,missing=material_export_request(source)
    tags=source/'current_material_tags.txt';tags.write_text('\n'.join(materials)+'\n',encoding='ascii')
    if missing:
        bridge('materials','-TagList',tags,'-SharedTextureDirectory',_project_path(root.parent/'_shared/source_textures'))
    if not (out/'material_plan.json').exists():
        backup=logdir/'plate_geometry.json'
        if backup.exists():raise ValueError('Material chart preparation was interrupted; inspect preserved original')
        shutil.copy2(out/'geo_models/gun'/f'{slug}_geo.json',backup)
        prepare(root,slug,texel_density='source_crop_1_to_1')
    plan=read(out/'material_plan.json')
    if plan.get('texel_density')!='source_crop_1_to_1' or any(c['crop'][2:]!=c['rect'][2:] for c in plan['charts']
                                                           if c.get('surface_kind') not in ('texture_free_cold','separate_forward','source_decal')):
        raise ValueError('Cached material plan shrinks source pixels. Migrate it with rebuild_native_density before reimport; never reuse the low-density bake.')
    if not (out/'material_report.json').exists():
        command('blender',[_project_path(Path('E:/Blender 4.3/blender.exe')),'--background','--factory-startup','--threads','2','--python-exit-code','1',
            '--python',_project_path(REPO/'tools/weapon_pipeline/blender_materials.py'),'--',root,slug,LIB])
        pack(root,slug)
    result=read(out/'material_report.json');print('CURRENT_MATERIAL',root.name,result['complete'],flush=True)
    return dict(inventory_hash=int(root.name),material_complete=result['complete'],custom_surfaces=result['custom_surfaces'])

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('ids',nargs='*');a=p.parse_args();rows=[]
    ids=a.ids or [str(r['inventory_hash']) for r in read(a.root/'roster.json')['weapons']]
    for ident in ids:
        try:rows.append(run(a.root/ident))
        except Exception as e:traceback.print_exc();rows.append(dict(inventory_hash=int(ident),error=str(e)))
        write(a.root/'material_conversion_batch.json',rows)
