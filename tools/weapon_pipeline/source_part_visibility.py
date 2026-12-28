"""Carry source per-view part flags into every rigid split and material clone.

No weapon names, material guesses or geometry edits. Unknown/ambiguous identities
fail before any file is written. Legacy models without source meshes are left alone.
"""
import argparse
import copy
import json
from pathlib import Path
import re
import subprocess

PATTERN = re.compile(r'^mesh_([0-9a-fA-F]{8})_(\d+)_')


def validate_part(row):
    for key in ('mesh', 'part', 'flags', 'visibility_index'):
        if type(row.get(key)) is not int or row[key] < 0:
            raise ValueError(f'Invalid source part {key}: {row}')
    if row['flags'] > 0xffffffff or row['visibility_index'] > 0xffff:
        raise ValueError('Source part field out of range')
    if not re.fullmatch('[0-9A-Fa-f]{8}', row.get('entity', '')):
        raise ValueError('Invalid source entity')
    return dict(row, entity=row['entity'].upper())


def bind_geometry(document, rows):
    doc = copy.deepcopy(document)
    lookup = {}
    for r in rows:
        row = validate_part(r)
        lookup.setdefault((row['entity'], row['part']), []).append(row)
    bound = []
    for geo in doc['minecraft:geometry']:
        for bone in geo['bones']:
            match = PATTERN.match(bone['name'])
            if not match or not bone.get('poly_mesh'):
                continue
            candidates = lookup.get((match[1].upper(), int(match[2])), [])
            old = bone.get('source_part')
            if old:
                candidates = [r for r in candidates if r['mesh'] == old['mesh']]
            if len(candidates) != 1:
                raise ValueError(f'Missing or ambiguous source visibility for {bone["name"]}: {len(candidates)} matches')
            row = candidates[0]
            bone['source_part'] = row
            bone['source_part_flags'] = row['flags']
            bound.append(dict(bone=bone['name'], entity=row['entity'], mesh=row['mesh'], part=row['part'],
                              hip=bool(row['flags'] & 1), ads=bool(row['flags'] & 4)))
    return doc, bound


def rows_for_source(source):
    source = Path(source)
    path = source / 'part_visibility.json'
    if path.exists():
        return json.loads(path.read_text(encoding='utf-8-sig'))
    rows = {}
    for path in sorted((source / 'models').glob('*.json')):
        parts = json.loads(path.read_text(encoding='utf-8-sig'))
        for part in parts if isinstance(parts, list) else [parts]:
            if 'source_part' in part:
                row = validate_part(part['source_part'])
                rows[(row['entity'], row['mesh'], row['part'])] = row
    if not rows:
        raise ValueError('Source per-view part metadata missing; refresh extraction before packaging')
    return list(rows.values())


def apply_file(path, rows):
    path = Path(path)
    original = path.read_text(encoding='utf-8-sig')
    doc, bindings = bind_geometry(json.loads(original), rows)
    path.write_text(json.dumps(doc, ensure_ascii=False, separators=(',', ':')) + '\n', encoding='utf-8')
    return bindings


def ensure_source(root, game, charm, powershell):
    root = Path(root)
    source = root / 'source'
    geos = list((root/'converted/first_person/geo_models/gun').glob('*_geo.json'))
    if not geos:
        raise ValueError('No converted geometry to resolve source part identities')
    entities = set()
    for path in geos:
        doc = json.loads(path.read_text(encoding='utf-8-sig'))
        for geo in doc['minecraft:geometry']:
            for bone in geo['bones']:
                match = PATTERN.match(bone['name'])
                if match and bone.get('poly_mesh'):
                    entities.add(match[1].upper())
    try:
        rows = rows_for_source(source)
        for path in geos:
            bind_geometry(json.loads(path.read_text(encoding='utf-8-sig')), rows)
        return
    except (ValueError, FileNotFoundError):
        pass  # Old extraction cache: refresh raw metadata, never guess flags.
    tags = source/'part_visibility_entities.txt'
    tags.write_text('\n'.join(sorted(entities))+'\n', encoding='utf-8')
    subprocess.run([powershell, '-NoProfile', '-File', str(Path(__file__).with_name('charm_bridge.ps1')),
                    '-Action', 'part-metadata', '-TagList', str(tags), '-OutputDirectory', str(source),
                    '-GameDirectory', game, '-CharmDirectory', charm], check=True)
    for path in geos:
        bind_geometry(json.loads(path.read_text(encoding='utf-8-sig')), rows_for_source(source))


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--metadata', type=Path)
    p.add_argument('--geometry', type=Path, nargs='+')
    p.add_argument('--report', type=Path)
    p.add_argument('--ensure-source', type=Path)
    p.add_argument('--game')
    p.add_argument('--charm')
    p.add_argument('--powershell', default='pwsh')
    p.add_argument('--apply', action='store_true')
    p.add_argument('--backup-dir', type=Path)
    a = p.parse_args()
    if a.ensure_source:
        if not a.game or not a.charm:
            p.error('--ensure-source requires --game and --charm')
        ensure_source(a.ensure_source, a.game, a.charm, a.powershell)
        print('SOURCE_PART_VISIBILITY_READY')
        raise SystemExit(0)
    if not a.metadata or not a.geometry or not a.report:
        p.error('--metadata, --geometry and --report are required for migration')
    if a.apply and not a.backup_dir:
        p.error('--apply requires --backup-dir')
    rows = json.loads(a.metadata.read_text(encoding='utf-8-sig'))
    planned = []
    for path in a.geometry:
        raw = path.read_bytes()
        doc, bindings = bind_geometry(json.loads(raw.decode('utf-8-sig')), rows)
        planned.append((path, raw, doc, bindings))
    # All files resolve before mutation. Preserve exact original bytes for rollback.
    if a.apply:
        a.backup_dir.mkdir(parents=True, exist_ok=True)
        for i, (path, raw, _, _) in enumerate(planned):
            backup = a.backup_dir / f'{i:03d}_{path.name}'
            if backup.exists():
                raise ValueError(f'Backup already exists: {backup}')
            backup.write_bytes(raw)
        for path, _, doc, _ in planned:
            path.write_text(json.dumps(doc, ensure_ascii=False, separators=(',', ':')) + '\n', encoding='utf-8')
    report = dict(applied=a.apply, geometry_unchanged=True, source='SK2999 1226B20 / 1188A20',
                  files=[dict(path=str(path.resolve()), bindings=b) for path, _, _, b in planned])
    a.report.parent.mkdir(parents=True, exist_ok=True)
    a.report.write_text(json.dumps(report, indent=2), encoding='utf-8')
    print(json.dumps(dict(applied=a.apply, files=len(planned), bindings=sum(len(b) for _, _, _, b in planned))))
