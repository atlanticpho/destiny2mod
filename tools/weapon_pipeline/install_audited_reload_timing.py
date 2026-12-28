"""Install an explicit, bounded set of raw-audited reload profiles.

Only reload completion fields and their provenance are copied from the staged
export. Other gameplay fields remain untouched. All writes have a backup.
"""
import argparse
import copy
import hashlib
import json
from pathlib import Path
from source_motion import read, write, component_body
from source_named_fields import decode_class
from source_gameplay import decode_tables
from source_reload_timing import compile_timing


def install(resources, audit, hashes, output):
    resources, audit, output = map(Path, (resources, audit, output))
    rows = {r['inventory_hash']:r for r in read(audit/'audit.json')['weapons']}
    edits = {}
    for ident in hashes:
        row = rows[ident]
        report = read(audit/f'{ident}-source_gameplay.json')
        root = Path(row['root'])
        item = read(root/'api_inventory.json')
        timing = compile_timing(item, report)
        if timing is None or timing != read(audit/f'{ident}-source_reload_timing.json'):
            raise ValueError('Staged reload profile mismatch')
        source = timing['source']; raw = root/'source/raw'
        owner = (raw/(source['component']+'.bin')).read_bytes()
        if hashlib.sha256(owner).hexdigest() != source['sha256']:
            raise ValueError('Raw reload owner changed')
        body, definition = component_body(owner)
        groups = decode_tables(owner, body, decode_class((raw/f'{definition:08X}.bin').read_bytes()))
        original = next(o for o in report['owners'] if o['tag']==source['component'])
        if groups != original['groups']:
            raise ValueError('Reload program changed')
        if source.get('binding')=='final_ordered_original_reload_output':
            from source_reload_outputs import owner_interface
            interface=owner_interface(owner,body,decode_class((raw/f'{definition:08X}.bin').read_bytes()),
                                      source['component'],raw)
            if interface!=source.get('reload_interface') or interface!=original.get('reload_interface'):
                raise ValueError('Original reload interface changed')
        durations = report['reload_binding']['seconds']
        paths = [resources/f'data/destiny2_gunpack/data/guns/weapon_{ident}_data.json',
                 resources/f'assets/destiny2_gunpack/data/guns/weapon_{ident}_data.json']
        paths += [root/f'converted/{folder}/guns/weapon_{ident}_data.json'
                  for folder in ('first_person/data', 'data')]
        for path in paths:
            if not path.exists():
                if path in paths[:2]:raise ValueError('Required resource absent: '+str(path))
                continue
            data = read(path)
            if data.get('source_inventory_hash') != ident or data.get('segmented_reload') or data['reload']['type']!='magazine':
                raise ValueError('Incompatible reload destination: '+str(path))
            data['reload']['feed'] = dict(durations)
            data['reload']['cooldown'] = dict(durations)
            data['source_reload_timing'] = copy.deepcopy(timing)
            fields = data.setdefault('source_gameplay', {}).setdefault('installed_fields', [])
            for field in ('reload.feed/cooldown', 'source_reload_timing'):
                if field not in fields:fields.append(field)
            edits[path] = data
        edits[root/'converted/source_gameplay.json'] = report
    output.mkdir(parents=True, exist_ok=False)
    manifest = []
    for i, (path, value) in enumerate(edits.items()):
        backup = output/f'{i:03d}.before.json'
        existed = path.exists()
        if existed:backup.write_bytes(path.read_bytes())
        manifest.append(dict(path=str(path.resolve()), backup=str(backup.resolve()) if existed else None,
                             before_sha256=hashlib.sha256(path.read_bytes()).hexdigest() if existed else None))
    write(output/'manifest.json', manifest)
    for path, value in edits.items():write(path, value)
    result = dict(hashes=hashes, files=len(edits), manifest=str(output/'manifest.json'))
    write(output/'installation.json', result)
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--resources', required=True);p.add_argument('--audit', required=True)
    p.add_argument('--hash', dest='hashes', action='append', type=int, required=True)
    p.add_argument('--output', required=True)
    a=p.parse_args();print(json.dumps(install(a.resources,a.audit,a.hashes,a.output)))
