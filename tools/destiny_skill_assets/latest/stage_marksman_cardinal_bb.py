"""Stage three frozen Marksman BB animations on an unchanged current project.

Only research annotations may differ between the source and current projects.
The resulting carrier is accepted by merge_current_skill_batch_projects.py.
"""
import argparse
import hashlib
import json
from pathlib import Path


def ref(path):
    raw = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(raw), sha256=hashlib.sha256(raw).hexdigest())


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--base', type=Path, required=True)
    parser.add_argument('--source', type=Path, required=True)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    base = json.loads(args.base.read_text(encoding='utf-8-sig'))
    source = json.loads(args.source.read_text(encoding='utf-8-sig'))
    excluded = {'animations', 'destiny_research'}
    if {k: v for k, v in base.items() if k not in excluded} != {k: v for k, v in source.items() if k not in excluded}:
        raise ValueError('Model/skeleton/project fields differ beyond research annotation')
    names = {f'native_80a8{h}_conditional_tp_primary' for h in ('ad90', 'ad92', 'adc6')}
    selected = [a for a in source['animations'] if a['name'] in names]
    if len(selected) != 3 or {a['name'] for a in selected} != names:
        raise ValueError('Exactly three frozen cardinal animations required')
    base['animations'] = selected
    target = args.out / 'marksman_cardinal_append.bbmodel'
    target.write_text(json.dumps(base, ensure_ascii=False, allow_nan=False, separators=(',', ':')) + '\n', encoding='utf-8')
    record = dict(tool=ref(Path(__file__)), base=ref(args.base), source=ref(args.source), output=ref(target),
        copied_animation_names=[a['name'] for a in selected],
        all_non_animation_fields_preserved_from_base=True, source_model_skeleton_and_project_fields_match=True,
        sole_permitted_metadata_difference='destiny_research; source annotation retained here',
        original_source_research_annotation=source.get('destiny_research'),
        Blockbench_executed=False, Minecraft_executed=False)
    (args.out / 'staging_index.json').write_text(json.dumps(record, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(carrier=str(target), copied_animations=len(selected))))


if __name__ == '__main__':
    main()
