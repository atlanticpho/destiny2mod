"""Build the shared Guardian selection catalogue from the frozen official snapshot.

Capacity/cost are explicit Manifest plug fields, independently checked against
investmentStats. This does not infer gameplay implementation or animation bindings.
No network fetch and no changes to artist animation sources.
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


def sha(path):
    return hashlib.sha256(path.read_bytes()).hexdigest()


def build(source):
    official_path = source / 'official_catalog.json'
    coverage_path = source / 'coverage.json'
    items_path = source / 'manifest/en_DestinyInventoryItemDefinition.json'
    rows = json.loads(official_path.read_bytes())
    coverage = json.loads(coverage_path.read_bytes())
    if isinstance(coverage, dict):
        coverage = coverage['entries']
    statuses = {(r['character_class'], r['element'], r['inventory_hash']): r['mod_status'] for r in coverage}
    items = json.loads(items_path.read_bytes())
    entries, evidence, seen = [], [], set()
    for row in rows:
        key = row['character_class'], row['element'], row['inventory_hash']
        if key in seen or key not in statuses:
            raise ValueError('Duplicate/unmatched catalogue identity: ' + str(key))
        seen.add(key)
        item = items[str(row['inventory_hash'])]
        if item['hash'] != row['inventory_hash'] or item['plug']['plugCategoryIdentifier'] != row['plug_category']:
            raise ValueError('Manifest identity/category mismatch: ' + str(key))
        category = row['category']
        capacity = cost = 0
        if category in ('aspect', 'fragment'):
            field, value_field, stat_hash = ('energyCapacity', 'capacityValue', 2223994109) if category == 'aspect' else ('energyCost', 'energyCost', 119204074)
            declared = item['plug'][field]
            value = declared[value_field]
            stats = [s for s in item['investmentStats'] if s['statTypeHash'] == stat_hash]
            if (type(value) is not int or value <= 0 or len(stats) != 1 or stats[0]['value'] != value
                    or stats[0]['isConditionallyActive'] or declared['energyTypeHash'] != 3440230265):
                raise ValueError('Unverified aspect capacity/fragment cost: ' + str(key))
            if category == 'aspect':
                capacity = value
            else:
                cost = value
            evidence.append(dict(character_class=key[0], element=key[1], inventory_hash=key[2], category=category,
                                 source_field='plug.' + field + '.' + value_field, value=value,
                                 investment_stat=stats[0], energy_type_hash=declared['energyTypeHash']))
        partial = statuses[key] == 'partial_authored_implementation'
        if partial and category in ('aspect', 'fragment'):
            raise ValueError('Passive implementation requires an explicit effect registry, not inherited status')
        entries.append(dict(character_class=key[0], element=key[1], category=category, inventory_hash=key[2],
                            name=row['name'], name_zh=row['name_zh'], description_zh=row['description_zh'],
                            aspect_capacity=capacity, fragment_cost=cost, runtime_available=partial))
    if len(entries) != 433 or len(evidence) != 240:
        raise ValueError('Frozen snapshot scope changed; inspect before updating the runtime registry')
    document = dict(manifest_version=rows[0]['manifest_version'], source_scope='frozen_manifest_selection_metadata',
                    native_skill_animation_binding_verified=False, passive_configuration_is_gameplay=False,
                    entries=entries)
    return document, evidence, [official_path, coverage_path, items_path]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--evidence', type=Path, required=True)
    args = parser.parse_args()
    document, evidence, inputs = build(args.source)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(document, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    report = dict(tool_sha256=sha(_project_path(Path(__file__))), inputs=[dict(path=str(p.resolve()), sha256=sha(p)) for p in inputs],
                  output=dict(path=str(args.output.resolve()), sha256=sha(args.output)), metadata_checks=evidence,
                  entries=len(document['entries']), passive_rows=len(evidence),
                  aspect_capacity_counts=dict(collections.Counter(r['value'] for r in evidence if r['category'] == 'aspect')),
                  fragment_cost_counts=dict(collections.Counter(r['value'] for r in evidence if r['category'] == 'fragment')),
                  original_passive_effects_implemented=False, original_animation_bindings_verified=False)
    args.evidence.parent.mkdir(parents=True, exist_ok=True)
    args.evidence.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('Shared catalogue', report['entries'], 'rows;', report['passive_rows'], 'explicit capacity/cost checks; passive effects remain unavailable')


if __name__ == '__main__':
    main()
