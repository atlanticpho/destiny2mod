"""Verify the packaged Arc skill icons against their recorded official-Bungie provenance.

Offline: every download hash is recorded by tools/fetch_arc_class_icons.py, so this only
re-hashes what is shipped. Catches "icon file swapped without updating the record" and
"skill screen points at an icon that is not packaged".
"""
import json, hashlib, re
from pathlib import Path
from PIL import Image

R = Path(__file__).resolve().parents[2]
RECORDS = R / 'docs/arc-class-icon-sources.json'
OTHER = R / 'docs/guardian-skill-icon-sources.json'
ICONS = R / 'src/main/resources/assets/destiny2mod/textures/gui/inspect/icons/ability'
SCREEN = R / 'src/main/java/com/atlanticpho/destiny2mod/client/gui/GuardianSkillScreen.java'

records = json.loads(RECORDS.read_text(encoding='utf-8'))
slugs = {}
for record in records:
    slug = Path(record['file']).stem
    assert slug not in slugs, 'duplicate record ' + slug
    slugs[slug] = record
    assert record['url'].startswith('https://www.bungie.net/common/destiny2_content/icons/'), slug
    assert '.arc.' in record['plugCategory'], slug
    assert int(record['id']) > 0 and len(record['resourceSha256']) == 64, slug
    png = ICONS / (slug + '.png')
    assert png.exists(), slug
    assert hashlib.sha256(png.read_bytes()).hexdigest() == record['resourceSha256'], slug
    image = Image.open(png)
    assert image.size == (96, 96) and image.mode == 'RGBA', slug

# Icons recorded in the other provenance file (official high resolution skill icons) are
# equally official; everything else on disk would be an unexplained asset.
other_records = json.loads(OTHER.read_text(encoding='utf-8'))
for slug, record in other_records.items():
    png = ICONS / (slug + '.png')
    assert hashlib.sha256(png.read_bytes()).hexdigest() == record['resourceSha256'], slug
recorded = set(slugs) | set(other_records)
indices = R / 'src/main/resources/assets/destiny2mod/native_skills'
urls_by_slug = {}
for element, filename in [('solar', 'solar-class-icon-sources.json'), ('arc', 'arc-native-class-icon-sources.json')]:
    records_by_slug = {r['slug']: r for r in json.loads((R / 'docs' / filename).read_text(encoding='utf-8'))}
    index = json.loads((indices / f'{element}_skill_icons.json').read_text(encoding='utf-8'))
    assert {row['slug'] for row in index['icons']} == records_by_slug.keys(), element
    for row in index['icons']:
        slug = row['slug']
        record = records_by_slug[slug]
        assert row['inventory_hash'] == record['inventory_hash'] and row['url'] == record['url'], slug
        png = ICONS / (slug + '.png')
        assert hashlib.sha256(png.read_bytes()).hexdigest() == record['resourceSha256'], slug
        with Image.open(png) as image:
            assert image.size == (96, 96) and image.mode == 'RGBA', slug
        urls_by_slug[slug] = row['url']
    recorded.update(records_by_slug)
previews = json.loads((R / 'src/main/resources/data/destiny2mod/guardian_branch_previews.json').read_text(encoding='utf-8'))
prismatic = {r['inventory_hash'] for b in previews['branches'] if b['element'] == 'prismatic'
             for options in b['slots'].values() for r in options}
aliases = json.loads((indices / 'prismatic_skill_icons.json').read_text(encoding='utf-8'))
assert aliases['manifest_version'] == previews['manifest_version']
aliased_rows = [r for r in aliases['icons'] if 'slug' in r and 'url' in r]
alias_ids = {r['inventory_hash'] for r in aliased_rows}
assert len(alias_ids) == len(aliased_rows) == 22 and {r['inventory_hash'] for r in aliases['icons']} == prismatic
for row in aliased_rows:
    assert row['url'] == urls_by_slug[row['slug']], row['inventory_hash']
catalog = json.loads((R / 'src/main/resources/data/destiny2mod/guardian_skill_definitions.json').read_text(encoding='utf-8'))
base_ids = {row['inventory_hash'] for row in catalog['entries']
            if row['category'] in {'super', 'class', 'movement', 'melee', 'grenade'}}
base_ids.update(row['inventory_hash'] for b in previews['branches'] for options in b['slots'].values() for row in options)
bindings = {}
passives = {}
legacy = json.loads((R / 'docs/guardian-slot-icon-sources.json').read_bytes())['icons']
for slug, source in legacy.items():
    png = ICONS / (slug + '.png')
    assert hashlib.sha256(png.read_bytes()).hexdigest() == source['sha256'], slug
    with Image.open(png) as image:
        assert image.format == 'PNG'
        image.verify()
recorded.update(legacy)
covered = set()
for index_file in indices.glob('*_skill_icons.json'):
    index = json.loads(index_file.read_bytes())
    for row in index['icons'] + index['passive_icons']:
        item = row['inventory_hash']
        filename = row['source_file'] if 'source_file' in row else row['url'].rsplit('/', 1)[1]
        assert item not in bindings and item not in passives and re.fullmatch('[0-9a-f]{32}\\.(png|jpg)', filename), (item, filename)
        (bindings if item in base_ids else passives)[item] = filename
        slug = row.get('slug')
        if slug:
            assert slug in recorded, (item, slug)
            covered.add(item)
        if slug in legacy:
            assert filename == legacy[slug]['source_file'], item
assert set(bindings) == base_ids
assert len(passives) == 174 and len(covered & base_ids) == 108 and len(covered & passives.keys()) == 63
for slug, source in legacy.items():
    assert (bindings | passives)[source['source_inventory_hash']] == source['source_file'], slug
packaged = {p.relative_to(ICONS).with_suffix('').as_posix() for p in ICONS.rglob('*.png')}
assert packaged == recorded, 'unexpected or missing packaged icons: ' + str(packaged ^ recorded)
atlas = json.loads((R / 'src/main/resources/assets/minecraft/atlases/gui.json').read_text(encoding='utf-8'))
assert {'type': 'minecraft:directory', 'source': 'gui/inspect/icons/ability', 'prefix': 'ability/'} in atlas['sources']

# The skill screen must not reference an icon that is not packaged.
listed = set(re.findall(r'new Choice\("([a-z_]+)"', SCREEN.read_text(encoding='utf-8')))
assert listed, 'skill screen choices not parsed'
missing = sorted(slug for slug in listed if not (ICONS / (slug + '.png')).exists())
assert not missing, 'skill screen icons missing from the pack: ' + str(missing)

print(f'PASS: {len(recorded)} packaged skill icons ({len(legacy)} from the supplied MOD), '
      f'{len(covered & base_ids)}/{len(bindings)} active and {len(covered & passives.keys())}/{len(passives)} passive items pictured, '
      f'{len(alias_ids)} same-source Solar/Arc Prismatic bindings, {len(listed)} literal screen icons')
