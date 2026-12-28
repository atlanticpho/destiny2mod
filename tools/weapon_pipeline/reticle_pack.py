"""Build a folder resource pack for installed weapons matched by source inventory ID."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import copy
import json
import re
from pathlib import Path
from source_motion import read,write,sha
from shared_textures import image_content,install_references


def read_pack_json(path):
    # Existing MOD packs use Gson-compatible comments. Match strings first so
    # URLs and escaped quotes in values are never treated as comments.
    text=_project_path(Path(path)).read_text(encoding='utf-8-sig')
    text=re.sub(r'"(?:\\.|[^"\\])*"|//[^\r\n]*|/\*[\s\S]*?\*/',
        lambda m:m[0] if m[0].startswith('"') else ' ',text)
    return json.loads(text)


def resource_path(root,location,folder,extension='.json',domain='assets'):
    if not isinstance(location,str) or not re.fullmatch(r'[a-z0-9_.-]+:[a-z0-9_./-]+',location):
        raise ValueError('Invalid resource location')
    namespace,name=location.split(':')
    if any(p in ('','..','.') for p in name.split('/')):raise ValueError('Invalid resource path')
    base=(_project_path(Path(root)/domain/namespace/folder)).resolve();path=(base/(name+extension)).resolve()
    if not path.is_relative_to(base):raise ValueError('Resource path escapes pack')
    return path


def targets(resources,inventory):
    resources=_project_path(Path(resources)).resolve();found={}
    for index in sorted((resources/'assets').glob('*/index/guns/**/*.json')):
        entry=read_pack_json(index);data_location=entry.get('data')
        if not data_location:continue
        owner_ids=set()
        for domain in ('data','assets'):
            data=resource_path(resources,data_location,'data/guns',domain=domain)
            if data.exists() and read_pack_json(data).get('source_inventory_hash') is not None:
                owner_ids.add(int(read_pack_json(data)['source_inventory_hash']))
        if inventory not in owner_ids:continue
        if len(owner_ids)!=1:raise ValueError('Client/server weapon inventory identity conflicts: '+str(index))
        display=resource_path(resources,entry['display'],'display/guns')
        if not display.is_file():raise ValueError('Installed target display missing: '+str(display))
        found[str(display)]=dict(display=display,index=index,data_location=data_location)
    if not found:raise ValueError('No installed weapon has source_inventory_hash='+str(inventory))
    # A display used by another item cannot be overridden safely for only this inventory.
    for index in (resources/'assets').glob('*/index/guns/**/*.json'):
        entry=read_pack_json(index)
        if not entry.get('display'):continue
        display=resource_path(resources,entry['display'],'display/guns')
        if str(display) not in found:continue
        if entry.get('data')!=found[str(display)]['data_location']:
            raise ValueError('Target display is shared by different weapon data: '+str(display))
    return list(found.values())


def build(converted,resources,shared_root,output):
    converted=_project_path(Path(converted)).resolve();resources=_project_path(Path(resources)).resolve();output=_project_path(Path(output)).resolve()
    if output.exists():raise ValueError('Output already exists; use a new folder to preserve edits')
    doc=read(converted/'reticles.mc_display.json');manifest=read(converted/'reticles.json')
    inventory=doc['inventory_hash']
    if type(inventory)!=int or inventory!=manifest['inventory_hash']:raise ValueError('Reticle inventory identity mismatch')
    if doc.get('schema')!=1 or not doc.get('mc_projection_ready') or not manifest.get('mc_projection_ready'):
        raise ValueError('Source reticle projection is incomplete')
    # Verify this is still the converter output for this manifest; never install edited/unrelated fragments.
    if manifest.get('mc_projected_display_sha256')!=sha((converted/'reticles.mc_display.json').read_bytes()):
        raise ValueError('Projected display changed or has no converter digest; reconvert first')
    fragment=doc.get('display_fragment',{})
    if set(fragment)!={'crosshairs'} or set(fragment['crosshairs'])!={'ads'}:raise ValueError('Unsupported state fragment')
    layers=fragment['crosshairs']['ads'].get('layers',[])
    if not layers:raise ValueError('Empty projected ADS')
    references={t['texture']:t for s in manifest['surfaces'] for t in s['textures']}
    selected=[]
    for layer in layers:
        usages=[(layer['texture'],layer['texture_size'])]
        material=layer.get('native_material',{})
        if material.get('program')=='d2_reticle_rgb_flow_v1':
            if not material.get('flow_texture'):raise ValueError('Missing flow reticle texture')
            usages.append((material['flow_texture'],None))
        for location,size in usages:
            ref=references.get(location)
            if ref is None:raise ValueError('Layer texture absent from source manifest')
            path=resource_path(shared_root,ref['texture'],'textures','.png')
            image,digest=image_content(path)
            if digest!=ref['content_sha256'] or ref['texture']!='destiny2_shared:by_content/'+digest:
                raise ValueError('Shared texture identity changed')
            if list(image.size)!=[ref['width'],ref['height']] or (size is not None and list(image.size)!=size):
                raise ValueError('Layer texture dimensions mismatch')
            selected.append(ref)
    updates=[]
    for target in targets(resources,inventory):
        base=read_pack_json(target['display']);merged=copy.deepcopy(base)
        crosshairs=merged.setdefault('crosshairs',{})
        if not isinstance(crosshairs,dict):raise ValueError('Target crosshairs must be an object')
        crosshairs['ads']=copy.deepcopy(fragment['crosshairs']['ads'])
        updates.append((target,merged))
    pack=read(resources/'pack.mcmeta')['pack']
    if type(pack.get('pack_format'))!=int:raise ValueError('Missing target pack format')
    # Validate every input above before creating output. This never modifies the installed weapon.
    write(output/'pack.mcmeta',dict(pack=dict(pack,description=f'Destiny source ADS {inventory} / MC projection adapter')))
    installed=install_references(selected,shared_root,output)
    displays=[]
    for target,merged in updates:
        relative=target['display'].relative_to(resources)
        write(output/relative,merged)
        displays.append(dict(file=relative.as_posix(),base_sha256=sha(target['display'].read_bytes()),
            result_sha256=sha((output/relative).read_bytes()),index=str(target['index'])))
    report=dict(schema=1,inventory_hash=inventory,folder=str(output),folder_pack=True,
        requires_mod=True,display_fragment_sha256=manifest['mc_projected_display_sha256'],displays=displays,
        shared_textures=installed,unique_textures=len(installed),preserved_states=['hip','sprint'],
        native_optics_recovered=False,mc_client_visual_acceptance=False,
        note='ADS only; load above the MOD resources. Rebuild this overlay after changing the base display.')
    write(output/'reticle_pack_report.json',report)
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('converted',type=Path);p.add_argument('--resources',type=Path,required=True)
    p.add_argument('--shared-root',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    a=p.parse_args();r=build(a.converted,a.resources,a.shared_root,a.output)
    print(dict(folder=r['folder'],displays=len(r['displays']),unique_textures=r['unique_textures']))
