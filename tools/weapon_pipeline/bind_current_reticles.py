"""Attach owned Reticle-stage meshes to a current weapon's ADS display.

Uses the established source material/mesh converter and explicit MC projection
adapter. Never substitutes another weapon's reticle or edits other HUD states.
"""
import argparse,copy,shutil
from pathlib import Path
from source_motion import read,write,sha
from reticle_resources import convert
from shared_textures import install_references


def bind(root,resources=None):
    root=Path(root);resources=Path(resources) if resources is not None else None;slug='weapon_'+root.name
    out=root/'converted/current_runtime';converted=out/'reticles'
    manifest=root/'source/reticles/reticle_surfaces.json'
    source=read(manifest)
    if source['inventory_hash']!=int(root.name):raise ValueError('Reticle owner mismatch')
    source_sha=sha(manifest.read_bytes())
    if not source['parts']:
        return dict(inventory_hash=int(root.name),status='no_owned_reticle_stage',layers=0,source_sha256=source_sha)
    receipt_path=converted/'binding.json';result_path=converted/'reticles.json';projection=converted/'reticles.mc_display.json'
    prior=read(receipt_path) if receipt_path.exists() else {}
    inventory_path=root/'api_inventory.json'
    damage_channel=None
    if inventory_path.exists():
        from source_world_effects import DAMAGE_CHANNEL
        item=read(inventory_path)
        if item['hash']!=source['inventory_hash']:raise ValueError('Damage channel owner mismatch')
        damage_channel=DAMAGE_CHANNEL.get(item.get('element'))
    reusable=(prior.get('source_sha256')==source_sha and result_path.exists() and projection.exists()
        and prior.get('damage_channel')==damage_channel
        and prior.get('converted_sha256')==sha(result_path.read_bytes())
        and prior.get('projected_sha256')==sha(projection.read_bytes()))
    result=read(result_path) if reusable else convert(manifest,result_path,root.parent/'_shared',damage_channel=damage_channel)
    if result.get('inventory_hash')!=int(root.name) or result.get('source_manifest_sha256')!=source_sha:
        raise ValueError('Converted reticle owner/source differs')
    if not result['mc_projection_ready']:
        raise ValueError(str(dict(inventory=root.name,gaps=read(converted/'reticles.mc_display.json')['source_geometry_gaps'])))
    fragment=read(projection)['display_fragment']['crosshairs']['ads']
    # Original long virtual depth can reduce a source card to subpixel size
    # under MC projection. Keep its mesh/UV/shape and use one viewport-relative
    # readability floor for this entire batch, never weapon-specific artwork.
    for layer in fragment['layers']:layer['source_mesh']['minimum_reference_extent']=12
    refs={t['texture']:t for s in result['surfaces'] for t in s['textures']}
    if resources is not None:install_references(list(refs.values()),root.parent/'_shared',resources)
    paths=[out/'display/guns'/f'{slug}_display.json']
    if resources is not None:paths.append(resources/'assets/destiny2_gunpack/display/guns'/f'{slug}_display.json')
    updates=[]
    for path in paths:
        display=read(path);previous=display.setdefault('crosshairs',{}).get('ads',{})
        changed=previous!=fragment;backup=None
        if changed:
            # Staged displays are reproducible outputs. Only an actual installed
            # display keeps the existing backup behaviour.
            if resources is not None and path.is_relative_to(resources):
                backup=converted/'display_backups'/sha(path.read_bytes())/(path.name)
                if not backup.exists():backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,backup)
            display['crosshairs']['ads']=copy.deepcopy(fragment);write(path,display)
        updates.append(dict(path=str(path),sha256=sha(path.read_bytes()),previous_style=previous,
                            backup=str(backup) if backup is not None else None,changed=changed))
    if reusable and not any(row['changed'] for row in updates):
        return {k:v for k,v in prior.items() if k!='displays'}
    receipt=dict(inventory_hash=int(root.name),status='source_mesh_mc_projection_adapter',layers=len(fragment['layers']),
        source_sha256=source_sha,damage_channel=damage_channel,converted_sha256=sha(result_path.read_bytes()),projected_sha256=sha(projection.read_bytes()),
        displays=updates,mc_readability_minimum_pixels_at_720_height=12,native_engine_visibility_texture_recovered=False,client_verified=False)
    write(receipt_path,receipt)
    return {k:v for k,v in receipt.items()if k!='displays'}


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('--resources',type=Path,required=True)
    a=p.parse_args();print(bind(a.root,a.resources))
