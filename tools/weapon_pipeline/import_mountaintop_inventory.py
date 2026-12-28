"""Resolve classic Mountaintop sockets, stats, descriptions and icons via Bungie's live manifest.

The API provides investment stats and descriptions, not executable perk tuning. The
explicit MC adaptation below must not be represented as extracted Destiny constants.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import io
import json
import re
import urllib.request
from pathlib import Path
from PIL import Image

API = 'https://www.bungie.net/Platform/Destiny2/Manifest/'
ORIGIN = 'https://www.bungie.net'
HASH = '3993415705'
STAT_KEYS = {'4284893193': 'rpm', '3614673599': 'blast_radius', '2523465841': 'velocity',
             '155624089': 'stability', '3871231066': 'magazine', '4188031367': 'reload',
             '943549884': 'handling', '1345609583': 'aim_assistance', '2715839340': 'recoil_direction',
             '2714457168': 'airborne_effectiveness', '3555269338': 'zoom'}
# MC policies; raw API investment deltas remain in the exported evidence.
POLICIES = {
    'micro_missile_frame': ('PERK1', 'FRAME', {}),
    'hard_launch': ('PERK2', 'UTILITY', {'velocity': .15, 'recoil': .10, 'blast_radius': -.05}),
    'volatile_launch': ('PERK2', 'UTILITY', {'blast_radius': .15, 'velocity': -.05, 'handling': -.05}),
    'spike_grenades': ('PERK2', 'UTILITY', {'direct_damage': .125, 'recoil': -.10}),
    'sticky_grenades': ('PERK2', 'UTILITY', {'sticky_grenades': 1}),
    'rangefinder': ('PERK2', 'UTILITY', {'aim_velocity': .10, 'aim_range': .10, 'aim_zoom': .10}),
    'rampage': ('PERK3', 'DAMAGE', {}),
}


def read(path, fallback=None):
    return json.loads(path.read_text(encoding='utf-8')) if path.exists() else fallback


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def fetch(url):
    with urllib.request.urlopen(url, timeout=180) as response:
        return response.read()


def main(repo, weapon):
    cache = _project_path(repo / 'build')
    manifest = json.loads(fetch(API))['Response']
    old = read(cache / 'mountaintop-manifest.json', {})
    same = old.get('Response', old).get('version') == manifest['version']

    def component(name, lang='en'):
        filename = ('bungie-items.json' if lang == 'en' else 'mountaintop-items-zh-chs.json') if name == 'DestinyInventoryItemDefinition' else 'mountaintop-' + name + '.json'
        path = cache / filename
        if not same or not path.exists():
            path.write_bytes(fetch(ORIGIN + manifest['jsonWorldComponentContentPaths'][lang][name]))
        return read(path)

    items = component('DestinyInventoryItemDefinition')
    chinese = component('DestinyInventoryItemDefinition', 'zh-chs')
    plugs = component('DestinyPlugSetDefinition')
    buckets = component('DestinyInventoryBucketDefinition')
    stats = component('DestinyStatDefinition')
    write(cache / 'mountaintop-manifest.json', {'Response': manifest})
    item = items[HASH]
    assert item['displayProperties']['name'] == 'The Mountaintop'
    assert item['equippingBlock']['ammoType'] == 2 and item['defaultDamageType'] == 1
    assets = _project_path(repo / 'src/main/resources/assets/destiny2mod')
    gunpack = _project_path(repo / 'src/main/resources/assets/destiny2_gunpack')
    definitions_path = _project_path(repo / 'src/main/resources/data/destiny2mod/weapon_perks.json')
    definitions = read(definitions_path)
    known = {p['id']: p for p in definitions['perks']}
    icons = read(assets / 'inspect_icons.json', {})
    sources = {}

    def icon(key, definition):
        url = ORIGIN + definition['displayProperties']['icon']
        raw = fetch(url)
        image = Image.open(io.BytesIO(raw)).convert('RGBA')
        assert image.size == (96, 96), (key, image.size)
        path = assets / 'textures/gui/inspect/icons' / (key + '.png')
        path.parent.mkdir(parents=True, exist_ok=True)
        image.save(path)
        icons[key] = 'destiny2mod:textures/gui/inspect/icons/' + key + '.png'
        sources[key] = {'inventory_hash': definition['hash'], 'url': url, 'source_sha256': hashlib.sha256(raw).hexdigest()}
        return path

    evidence = {'manifest_version': manifest['version'], 'api': API, 'inventory_hash': int(HASH),
                'item': item, 'socket_columns': [], 'stats': {}, 'icons': sources,
                'mc_policy': 'API names/descriptions/icons/socket membership/raw investment stats; MC perk tuning is explicit adapter policy.'}
    pool = {'origin': []}
    for index, column in enumerate(('archetypes', 'barrels', 'magazines', 'trait1', 'trait2')):
        socket = item['sockets']['socketEntries'][index]
        plug_set = plugs[str(socket.get('randomizedPlugSetHash') or socket['reusablePlugSetHash'])]
        hashes = [p['plugItemHash'] for p in plug_set['reusablePlugItems'] if p.get('currentlyCanRoll', True)]
        initial = socket['singleInitialItemHash']
        hashes = list(dict.fromkeys([initial] + hashes))
        members = []
        pool[column] = []
        for h in hashes:
            definition = items[str(h)]
            slug = re.sub(r'[^a-z0-9]+', '_', definition['displayProperties']['name'].lower()).strip('_')
            slot, kind, params = POLICIES[slug]  # New unsupported perks require an implementation, never a guessed fallback.
            cn = chinese[str(h)]['displayProperties']
            entry = known.get(slug)
            if entry is None:
                entry = {'id': slug, 'slot': slot, 'type': kind, 'params': params}
                definitions['perks'].append(entry)
                known[slug] = entry
            entry.update(name=cn['name'], description=cn['description'], inventory_hash=h)
            # Preserve the already implemented shared Rampage policy.
            if slug != 'rampage':
                entry.update(type=kind, params=params)
            pool[column].append('destiny2mod:' + slug)
            members.append({'hash': h, 'id': slug, 'display_en': definition['displayProperties'],
                            'display_zh': cn, 'investment_stats': definition.get('investmentStats', [])})
            icon('perk/' + slug, definition)
        evidence['socket_columns'].append({'column': column, 'socket': socket, 'members': members})
    pool['fixed_archetype'] = pool['archetypes'][0]
    masterworks = [items[str(s['singleInitialItemHash'])] for s in item['sockets']['socketEntries']
                   if 'masterworks.stat.' in items.get(str(s['singleInitialItemHash']), {}).get('plug', {}).get('plugCategoryIdentifier', '')]
    pool['masterwork_stats'] = list(dict.fromkeys(STAT_KEYS[str(s['statTypeHash'])]
        for masterwork in masterworks for s in masterwork.get('investmentStats', []) if str(s['statTypeHash']) in STAT_KEYS))
    assert pool['masterwork_stats'], 'No source masterwork stat resolved'
    evidence['masterworks'] = masterworks
    pool['initial_plugs'] = {'barrel': pool['barrels'][0], 'magazine': pool['magazines'][0]}
    pool['source_inventory_hash'] = int(HASH)
    write(_project_path(repo / 'src/main/resources/data/destiny2_gunpack/weapon_perk_pools/mountaintop.json'), pool)
    write(definitions_path, definitions)
    weapon_icon = icon('weapon/mountaintop', item)
    write(assets / 'inspect_icons.json', icons)
    for folder in ('slot', 'hud'):
        path = gunpack / 'textures/gun' / folder / 'mountaintop.png'
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(weapon_icon.read_bytes())
    views = read(assets / 'inspect_views.json', {})
    # Inventory metadata may change the label, never the measured display frame.
    if 'destiny2_gunpack:mountaintop' in views:
        views['destiny2_gunpack:mountaintop']['type'] = chinese[HASH]['itemTypeDisplayName']
        write(assets / 'inspect_views.json', views)
    display_path = weapon / 'converted/display/guns/mountaintop_display.json'
    display = read(display_path)
    display.update(slot='destiny2_gunpack:gun/slot/mountaintop', hud='destiny2_gunpack:gun/hud/mountaintop')
    write(display_path, display)
    write(gunpack / 'display/guns/mountaintop_display.json', display)
    source_stats = {STAT_KEYS[h]: s['value'] for h, s in item['stats']['stats'].items() if h in STAT_KEYS}
    evidence['stats'] = {h: {'name': stats[h]['displayProperties']['name'], **s} for h, s in item['stats']['stats'].items()}
    bucket = item['equippingBlock']['equipmentSlotTypeHash']
    evidence['equipment_bucket'] = buckets[str(bucket)]
    for base in (gunpack, _project_path(repo / 'src/main/resources/data/destiny2_gunpack')):
        path = base / 'data/guns/mountaintop_data.json'
        data = read(path)
        data.update(element='kinetic', ammo='destiny2_gunpack:special_ammo', ammo_amount=source_stats['magazine'],
                    rpm=source_stats['rpm'], source_stats=source_stats, source_inventory_hash=int(HASH),
                    source_equipment_bucket=bucket, movement_speed={'base': .0625, 'aim': .0625, 'reload': .0625})
        write(path, data)
    for locale, localized in [('zh_cn', chinese[HASH]), ('en_us', item)]:
        lang_path = gunpack / 'lang' / (locale + '.json')
        lang = read(lang_path, {})
        lang['destiny2_gunpack.gun.mountaintop.name'] = localized['displayProperties']['name']
        lang['item.destiny2mod.mountaintop_gun'] = localized['displayProperties']['name']
        lang['destiny2_gunpack.gun.mountaintop.desc'] = localized.get('flavorText', '')
        write(lang_path, lang)
    tag_path = _project_path(repo / 'src/main/resources/data/destiny2mod/tags/item/kinetic_weapons.json')
    tag = read(tag_path, {'replace': False, 'values': []})
    tag['values'] = list(dict.fromkeys(tag['values'] + ['destiny2mod:mountaintop_gun']))
    write(tag_path, tag)
    write(weapon / 'source/api_inventory.json', evidence)
    write(gunpack / 'native/mountaintop_inventory.json', evidence)
    write(_project_path(repo / 'docs/mountaintop-api-import.json'), {'manifest_version': manifest['version'], 'inventory_hash': int(HASH),
          'equipment_bucket': bucket, 'pool': pool, 'source_stats': source_stats, 'icons': sources,
          'mc_perk_adaptation': POLICIES, 'source': API})
    print(json.dumps({'hash': HASH, 'version': manifest['version'], 'pool': pool, 'icons': len(sources)}))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('weapon', type=Path)
    parser.add_argument('--repo', type=Path, default=_project_path(Path(__file__)).resolve().parents[2])
    args = parser.parse_args()
    main(args.repo, args.weapon)
