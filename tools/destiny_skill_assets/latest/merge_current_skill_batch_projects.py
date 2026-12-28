"""Merge appended animations from copies of one guardian BB project; never overwrite inputs."""
import argparse
import hashlib
import json
from pathlib import Path


def reference(path):
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--base', type=Path, required=True)
    parser.add_argument('--append', type=Path, action='append', required=True)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    out = args.out.resolve()
    if out.exists():
        raise FileExistsError('Preserve existing output: ' + str(out))
    out.mkdir(parents=True)
    record = dict(status='started', tool=reference(Path(__file__).resolve()),
                  inputs=[], Blockbench_executed=False, Minecraft_executed=False)
    try:
        base_path = args.base.resolve()
        base = json.loads(base_path.read_text(encoding='utf-8-sig'))
        record['inputs'].append(reference(base_path))
        original_count = len(base['animations'])
        structure = {k: v for k, v in base.items() if k != 'animations'}
        appended = []
        for path in args.append:
            path = path.resolve()
            incoming = json.loads(path.read_text(encoding='utf-8-sig'))
            if {k: v for k, v in incoming.items() if k != 'animations'} != structure:
                raise ValueError('Model/skeleton/project content differs: ' + str(path))
            record['inputs'].append(reference(path))
            for animation in incoming['animations']:
                matches = [a for a in base['animations'] if a['name'] == animation['name']]
                if matches:
                    if not any(a == animation for a in matches):
                        raise ValueError('Different animation with existing name: ' + animation['name'])
                    continue
                if animation.get('uuid') and any(a.get('uuid') == animation['uuid'] for a in base['animations']):
                    raise ValueError('New animation UUID collides: ' + animation['name'])
                base['animations'].append(animation)
                appended.append(animation['name'])
        target = out / 'guardian_skill_release_batch.bbmodel'
        target.write_text(json.dumps(base, ensure_ascii=False, allow_nan=False, separators=(',', ':')) + '\n', encoding='utf-8')
        record.update(status='merged', output=reference(target),
                      preserved_base_animations=original_count, appended_animations=appended,
                      total_animations=len(base['animations']), model_and_skeleton_preserved=True)
    except Exception as error:
        record.update(status='rejected', error=type(error).__name__ + ': ' + str(error))
        raise
    finally:
        (out / 'merge_index.json').write_text(json.dumps(record, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(dict(index=str(out / 'merge_index.json'), output=record['output']['path'],
                          animation_count=record['total_animations'])))


if __name__ == '__main__':
    main()
