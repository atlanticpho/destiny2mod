"""Attach source material passes to the verified current motion assembly."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,shutil
from pathlib import Path
from current_weapon_motion import np
from source_motion import read,write
from source_dye_materials import build as dyes
from source_lens_assets import extract
from source_lens_runtime import build as lenses
from source_surface_routes import build as routes
from source_sword_visual import references
from shared_textures import install_references
from bind_current_weapon_audio import GAME,CHARM,PW

def run(root,resources=None,*,game=GAME,charm=CHARM,powershell=PW):
    root=_project_path(Path(root));slug='weapon_'+root.name;out=_project_path(root/'converted/current_runtime');shared=_project_path(root.parent/'_shared')
    if read(out/'assembly_report.json')['source_pose_backend']!='current_native_MC_action_actor_v1':raise ValueError('Verified assembly required')
    result={}
    result['dyes']=dyes(root,slug,shared,resources,output_directory=out)
    assets=extract(root,game,charm,powershell,str(shared))
    result['lens_assets']=dict(surfaces=len(assets['surfaces']),resource_gaps=assets['resource_gaps'])
    live=lenses(root,slug,output_directory=out);result['layers']=len(live['layers']);result['gaps']=live['gaps']
    result['routes']=routes(root,slug,live,output_directory=out)
    from source_opaque_fallback import build as build_opaque_snapshot
    result['source_opaque']=build_opaque_snapshot(root,slug,runtime_directory=out)
    from source_surface_emission import bind as bind_emission
    bind_emission(out/'textures/gun/uv',slug)
    # Material manifests own their shared content hashes; copy exactly those.
    # dyes() returns a short diagnostic count, not its texture dependencies.
    # Read the manifest actually consumed by the runtime; otherwise fresh
    # installs only work when old shared files happen to be left in resources.
    manifest=read(out/'textures/gun/uv'/(slug+'.dye.json'))
    deps={r['content_sha256']:r for r in references([live,manifest])}
    if resources:install_references(list(deps.values()),shared,resources)
    result['shared_textures']=list(deps.values())
    result['shared_root']=str(shared)
    write(out/'current_materials.json',result)
    print('CURRENT_MATERIAL_BOUND',root.name,result['layers'],len(result['gaps']),flush=True)
    return result
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root');p.add_argument('--resources')
    p.add_argument('--game',default=GAME);p.add_argument('--charm',default=CHARM);p.add_argument('--powershell',default=PW)
    a=p.parse_args();run(a.root,a.resources,game=a.game,charm=a.charm,powershell=a.powershell)
