"""Freeze Bungie's live manifest and enumerate subclass socket choices, without claiming PKG bindings.

Manifest version and installed EXE version are separate identifiers. Empty plugs
and non-ability sockets are kept in evidence but excluded from coverage counts.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import collections
import hashlib
import json
from pathlib import Path
import urllib.request

SUBCLASSES = {
    'titan': {'arc':2932390016,'solar':2550323932,'void':2842471112,'stasis':613647804},
    'hunter': {'arc':2328211300,'solar':2240888816,'void':2453351420,'stasis':873720784},
    'warlock': {'arc':3168997075,'solar':3941205951,'void':2849050827,'stasis':3291545503},
}
CATEGORIES = {'supers':'super','class_abilities':'class','movement':'movement',
              'melee':'melee','grenades':'grenade','aspects':'aspect','totems':'aspect','fragments':'fragment','trinkets':'fragment'}


def fetch(url):
    with urllib.request.urlopen(url, timeout=120) as r:
        return r.read()


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    p.add_argument('--offline', action='store_true', help='Use this output snapshot only; never silently use stale shared cache')
    a = p.parse_args()
    root = a.out / 'manifest'
    root.mkdir(parents=True, exist_ok=True)
    manifest_path = _project_path(root / 'manifest.json')
    if a.offline:
        manifest = json.loads(manifest_path.read_bytes())
    else:
        raw = fetch('https://www.bungie.net/Platform/Destiny2/Manifest/')
        manifest = json.loads(raw)
        if manifest_path.exists() and json.loads(manifest_path.read_bytes())['Response']['version'] != manifest['Response']['version']:
            raise ValueError('Manifest changed: use a new output directory')
        manifest_path.write_bytes(raw)
    version = manifest['Response']['version']
    paths = manifest['Response']['jsonWorldComponentContentPaths']
    tables, provenance = {}, []
    for lang, table in [('en','DestinyInventoryItemDefinition'),('zh-chs','DestinyInventoryItemDefinition'),('en','DestinyPlugSetDefinition'),
                        ('en','DestinySandboxPerkDefinition'),('zh-chs','DestinySandboxPerkDefinition')]:
        dest = _project_path(root / (lang + '_' + table + '.json'))
        url = 'https://www.bungie.net' + paths[lang][table]
        if not dest.exists():
            if a.offline:
                raise FileNotFoundError(dest)
            dest.write_bytes(fetch(url))
        raw = dest.read_bytes()
        tables[lang,table] = json.loads(raw)
        provenance.append(dict(file=str(dest), url=url, sha256=hashlib.sha256(raw).hexdigest(), bytes=len(raw)))
    items = tables['en','DestinyInventoryItemDefinition']
    zh = tables['zh-chs','DestinyInventoryItemDefinition']
    plugs = tables['en','DestinyPlugSetDefinition']
    def description(item,lang):
        text=item['displayProperties'].get('description','')
        if text:return text,dict(kind='item_display_properties')
        values=[];refs=[];perks=tables[lang,'DestinySandboxPerkDefinition']
        for link in item.get('perks',[]):
            h=link['perkHash'];perk=perks.get(str(h),{});value=perk.get('displayProperties',{}).get('description','')
            if value and value not in values:values.append(value);refs.append(h)
        return '\n\n'.join(values),dict(kind='referenced_sandbox_perk_display_properties',perk_hashes=refs)
    rows, skipped = {}, []
    for cls, elements in SUBCLASSES.items():
        for element, subclass_hash in elements.items():
            subclass = items[str(subclass_hash)]
            if subclass.get('itemType') != 16 or subclass.get('classType') != {'titan':0,'hunter':1,'warlock':2}[cls]:
                raise ValueError('Subclass definition changed; inspect before enumeration')
            for index, socket in enumerate(subclass['sockets']['socketEntries']):
                candidates = [(socket.get('singleInitialItemHash'), dict(kind='initial'))]
                candidates += [(v['plugItemHash'],dict(kind='reusablePlugItems',record=v)) for v in socket.get('reusablePlugItems',[])]
                for field in ('reusablePlugSetHash','randomizedPlugSetHash'):
                    plugset = socket.get(field)
                    if plugset:
                        if str(plugset) not in plugs:
                            raise KeyError(f'Missing plugset {plugset}')
                        candidates += [(v['plugItemHash'],dict(kind=field,plugset_hash=plugset,record=v)) for v in plugs[str(plugset)]['reusablePlugItems']]
                for h, source in candidates:
                    if not h:
                        continue
                    item = items[str(h)]
                    name = item['displayProperties']['name']
                    cat = item.get('plug',{}).get('plugCategoryIdentifier','')
                    typ = CATEGORIES.get(cat.rsplit('.',1)[-1])
                    evidence = dict(subclass_hash=subclass_hash, socket_index=index, item_hash=h, source=source)
                    if not typ or name.startswith('Empty ') or not name:
                        skipped.append(dict(**evidence,name=name,plug_category=cat,reason='empty_or_non_ability_plug'))
                        continue
                    # A category must explicitly belong to this class/shared and element.
                    parts = cat.split('.')
                    if len(parts) != 3 or parts[0] not in (cls,'shared') or parts[1] != element:
                        skipped.append(dict(**evidence,name=name,plug_category=cat,reason='category_not_in_scope'))
                        continue
                    key = cls,element,h
                    if key not in rows:
                        desc,desc_source=description(item,'en');desc_zh,desc_zh_source=description(zh.get(str(h),item),'zh-chs')
                        rows[key] = dict(character_class=cls,element=element,category=typ,inventory_hash=h,
                            name=name,name_zh=zh.get(str(h),item)['displayProperties']['name'],
                            description=desc,plug_category=cat,description_source=desc_source,
                            description_zh=desc_zh,description_zh_source=desc_zh_source,
                            manifest_version=version,reference_paths=[],
                            native_binding='unverified',extracted=False,converted=False,integrated=False,game_verified=False,
                            animation_requirement='passive_or_shared_requires_investigation' if typ in ('aspect','fragment') else 'requires_investigation')
                    rows[key]['reference_paths'].append(evidence)
    records = sorted(rows.values(),key=lambda r:(r['character_class'],r['element'],r['category'],r['inventory_hash']))
    (a.out/'official_catalog.json').write_text(json.dumps(records,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    (_project_path(root/'provenance.json')).write_text(json.dumps(dict(manifest_version=version,tables=provenance,skipped=skipped,
        warning='Manifest does not prove installed-build animation bindings or gameplay parameters'),ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    counts = collections.Counter((r['character_class'],r['element'],r['category']) for r in records)
    print('Manifest',version,'rows',len(records))
    for cls in SUBCLASSES:
        for element in SUBCLASSES[cls]:
            print(cls,element,{cat:counts[cls,element,cat] for cat in CATEGORIES.values()})


if __name__ == '__main__':
    main()
