"""Register API plug data without enabling unimplemented gameplay effects."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import urllib.request
import urllib.error
import time
from pathlib import Path
from PIL import Image
from perk_pools import CATEGORIES,compile_pool
from shared_textures import import_texture
from source_motion import read,write

EXTRA_CATEGORIES={'grips','stocks','scopes','sights','batteries','bowstrings','arrows'}


def download_icon(url):
    """Retry transient CDN/TLS failures without accepting incomplete image data."""
    for attempt in range(4):
        try:
            with urllib.request.urlopen('https://www.bungie.net'+url,timeout=45) as response:
                payload=response.read(4*1024*1024+1)
            if len(payload)>4*1024*1024:raise ValueError('Oversized perk icon')
            return payload
        except (urllib.error.URLError,TimeoutError,ConnectionError):
            if attempt==3:raise
            time.sleep(2**attempt)


def shared_root(root):
    root=_project_path(Path(root))
    reticles=read(_project_path(root/'converted/reticles.json')) if (_project_path(root/'converted/reticles.json')).exists() else {}
    return _project_path(Path(reticles['shared_root'])) if reticles.get('shared_root') else _project_path((root.parents[2] if root.parent.name=='runs' else root.parent)/'_shared')


def compile_metadata_pool(item,known):
    existing={int(p['inventory_hash']) for p in known if p.get('inventory_hash')}
    definitions={}
    for socket in item['sockets']:
        for plug in socket['plugs']:
            category=plug.get('category','')
            if category not in CATEGORIES and category not in EXTRA_CATEGORIES:continue
            tag=int(plug['hash'])
            if tag in existing:continue
            if not 0<tag<=0xffffffff or not plug.get('name'):raise ValueError('Invalid source perk identity')
            definitions[tag]=dict(id='source_'+str(tag),name=plug['name'],description=plug.get('description',''),
                inventory_hash=tag,slot='PERK2' if CATEGORIES.get(category)=='trait' else 'PERK1',
                type='SOURCE_METADATA',params={},source_category=category,source_stats=plug.get('stats',[]),
                source_icon_url=plug.get('icon',''),effect_implemented=False)
    generated=list(definitions.values())
    pool,missing,bindings=compile_pool(item,[*known,*generated])
    pool.update(source_perks=generated,source_sockets=item['sockets'])
    by_hash={p['inventory_hash']:'destiny2mod:'+p['id'] for p in [*known,*generated] if p.get('inventory_hash')}
    pool['source_extra_perks']=[by_hash[b['initial_hash']] for b in bindings
        if b['column'] is None and b['initial_hash'] in by_hash]
    if item.get('tier')==6:
        for binding in bindings:
            initial=by_hash.get(binding['initial_hash'])
            if not initial:continue
            if binding['column']=='archetypes':pool['fixed_archetype']=initial
            elif binding['column'] in ('trait1','trait2'):pool.setdefault('fixed_traits',[]).append(initial)
    return pool,missing,bindings


def build(root,out,item,known,shared):
    pool,missing,bindings=compile_metadata_pool(item,known)
    cache=_project_path(Path(root)/'source/perk_icons');cache.mkdir(parents=True,exist_ok=True)
    references=[]
    for definition in pool['source_perks']:
        url=definition['source_icon_url']
        if not url.startswith('/common/') or '?' in url or '..' in url:raise ValueError('Invalid source perk icon path')
        path=cache/(hashlib.sha256(url.encode()).hexdigest()+'.png')
        if not path.exists():
            payload=download_icon(url)
            import io
            with Image.open(io.BytesIO(payload)) as image:image.verify()
            path.write_bytes(payload)
        with Image.open(path) as image:
            if image.width>1024 or image.height>1024:raise ValueError('Oversized perk icon dimensions')
        ref=import_texture(path,shared);references.append(ref)
        definition.update(icon=ref['texture'].replace(':',':textures/')+'.png',icon_width=ref['width'],icon_height=ref['height'])
    write(_project_path(Path(out))/'native'/('weapon_'+str(item['hash'])+'_perk_icons.json'),dict(schema=1,references=references,shared_root=str(shared)))
    return pool,missing,bindings
