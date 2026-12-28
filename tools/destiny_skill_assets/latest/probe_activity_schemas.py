"""Bounded current-build dynamic-definition probe in one activity package.

The package name scopes extraction only. Literal names are evidence of compiled
types, not ownership of a skill, a player action or an animation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import re
import sqlite3
import struct

from probe_ability_manager import parse_named_members
from trace_runtime_schemas import parse as parse_declared
from trace_player import pointer, resource, u32


PACKAGE_BASENAME = 'w64_crucible_root_043a_1.pkg'
KEYWORD_GROUPS = {
    'ability_or_action_terms': re.compile(r'ability|abilities|charged|grenade|super|melee|dodge|barricade|rift|jump|sprint|airborne', re.I),
    'element_terms': re.compile(r'(?:^|[._])(?:arc|solar|void|stasis)(?:$|[._])', re.I),
    'player_state_terms': re.compile(r'player|biped|character|guardian|locomotion|movement|animation|stateful|action_state', re.I),
}


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--out', type=Path, required=True)
    p.add_argument('--plan', action='store_true')
    a = p.parse_args()
    db = sqlite3.connect(a.out / 'package_index.sqlite3')
    metas = db.execute('SELECT hash,class,size,package FROM entries WHERE class=? AND package LIKE ? ORDER BY hash',
                       (0x80800000, '%' + PACKAGE_BASENAME)).fetchall()
    if not metas or len(metas) > 900 or sum(x[2] for x in metas) > 10000000:
        raise ValueError('Bounded current activity schema scope changed')
    packages = sorted({x[3] for x in metas})
    if len(packages) != 1 or _project_path(Path(packages[0])).name != PACKAGE_BASENAME:
        raise ValueError('Activity schema source package is ambiguous')
    plan = a.out / 'plan_activity_runtime_schemas.txt'
    plan.write_text('\n'.join(f'{h:08X}' for h, _, _, _ in metas) + '\n', encoding='utf-8')
    if a.plan:
        print('activity dynamic definition plan', len(metas), 'bytes', sum(x[2] for x in metas))
        return
    lock = json.loads((a.out / 'source_lock_extended.json').read_text('utf-8'))
    records, missing, declared_refusals, named_refusals = [], [], [], []
    namespace_counts = {}
    matches = {k: [] for k in KEYWORD_GROUPS}
    for h, cls, expected_size, package in metas:
        tag = f'{h:08X}'
        path = a.out / 'raw' / (tag + '.bin')
        if not path.exists():
            missing.append(tag)
            continue
        b = path.read_bytes()
        if len(b) != expected_size:
            declared_refusals.append(dict(hash=tag, error='Raw length differs from package index'))
            continue
        row = dict(hash=tag, class_id=f'{cls:08X}', package=package, bytes=len(b),
                   source_sha256=hashlib.sha256(b).hexdigest(),
                   skill_animation_binding_verified=False, player_component_ownership_verified=False)
        try:
            row['declared_definition'] = parse_declared(b)
        except (ValueError, struct.error) as e:
            declared_refusals.append(dict(hash=tag, error=str(e)))
            records.append(row)
            continue
        reflected = resource(b, 40)
        if reflected and reflected[0] == 0x808000EF:
            name_at = pointer(b, reflected[1])
            name_end = b.find(b'\0', name_at, min(len(b), name_at + 4096))
            if name_end >= 0 and re.fullmatch(rb'[A-Za-z_][A-Za-z0-9_.:]*', b[name_at:name_end]):
                name = b[name_at:name_end].decode('ascii')
                row['reflected_type_name'] = name
                row['reflected_type_name_literal_offset'] = name_at
                namespace = name.split('.')[0]
                namespace_counts[namespace] = namespace_counts.get(namespace, 0) + 1
        try:
            row['named_member_definition'] = parse_named_members(b)
        except (ValueError, struct.error) as e:
            named_refusals.append(dict(hash=tag, error=str(e)))
        literals = row['declared_definition']['literal_strings']
        row['literal_keyword_groups'] = {}
        for group, pattern in KEYWORD_GROUPS.items():
            found = [s for s in literals if pattern.search(s['text'])]
            if found:
                row['literal_keyword_groups'][group] = found
                matches[group].append(dict(hash=tag, literal_evidence=found,
                                            binding_or_skill_ownership_verified=False))
        records.append(row)
    report = dict(source_version=lock['exe_version'], source_exe_sha256=lock['exe_sha256'],
                  scope=dict(package=packages[0], class_id='80800000', expected_files=len(metas),
                             expected_bytes=sum(x[2] for x in metas),
                             package_name_is_not_skill_ownership_evidence=True),
                  records=records, missing=missing, declared_definition_refusals=declared_refusals,
                  named_member_refusals=named_refusals, literal_keyword_candidates=matches,
                  summary=dict(extracted_files=len(records), missing_files=len(missing),
                               parsed_declared_files=sum('declared_definition' in x for x in records),
                               parsed_named_files=sum('named_member_definition' in x for x in records),
                               reflected_type_namespace_counts=namespace_counts,
                               reflected_abilities_namespace_types=[dict(hash=x['hash'], type_name=x['reflected_type_name'])
                                   for x in records if x.get('reflected_type_name', '').startswith('abilities.')],
                               keyword_candidate_counts={k: len(v) for k, v in matches.items()}),
                  static_EXE_schemas_decoded=False, scripts_executed=False, live_process_read=False,
                  skill_animation_bindings_confirmed=0,
                  note='This bounded expansion tests a source-scope gap. Literal ability/player names '
                       'show compiled type metadata, but do not bind source inventory options, player '
                       'release states, animation handles or events.')
    (a.out / 'activity_schema_probe.json').write_text(json.dumps(report, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(report['summary']))
    print('declared refusals', len(declared_refusals), 'named refusals', len(named_refusals), 'skill bindings 0')


if __name__ == '__main__':
    main()
