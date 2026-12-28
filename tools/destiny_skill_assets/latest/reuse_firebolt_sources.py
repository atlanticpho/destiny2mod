"""Reuse byte-identical direct Firebolt inputs from the existing locked batches."""
import argparse
import hashlib
import json
from pathlib import Path

SOURCE = Path('E:/A2/firebolt_source_20261016_run1')
FOLDERS = [Path('E:/A2') / (name + '/raw') for name in (
    'solar_element_owners_20261013_run1', 'solar_seven_grenade_owners_20261013_run1',
    'solar_seven_grenade_components_20261013_run1', 'solar_seven_grenade_particles_20261013_run1',
    'solar_seven_grenade_inputs_20261013_run1', 'solar_element_particles_20261013_run1',
    'solar_element_inputs_20261013_run1')]
FOLDERS += [p for name in ('thermite_source_20261015_run1', 'fusion_source_20261016_run1',
                          'incendiary_source_20261016_run1') for p in (Path('E:/A2')/name).glob('*/raw')]

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('tags',type=Path);ap.add_argument('folder');a=ap.parse_args()
    target=SOURCE/a.folder/'raw';target.mkdir(parents=True,exist_ok=True)
    missing=[];rows=[]
    for tag in a.tags.read_text(encoding='utf-8-sig').splitlines():
        tag=tag.strip()
        if not tag:continue
        paths=[p/(tag+'.bin') for p in FOLDERS if (p/(tag+'.bin')).is_file()]
        if not paths:missing.append(tag);continue
        payloads=[p.read_bytes() for p in paths]
        if any(v!=payloads[0] for v in payloads):raise ValueError('Conflicting locked raw: '+tag)
        path=target/(tag+'.bin');payload=payloads[0]
        if path.exists() and path.read_bytes()!=payload:raise ValueError('Changed target')
        path.write_bytes(payload)
        rows.append(dict(tag=tag,source=str(paths[0]),sha256=hashlib.sha256(payload).hexdigest()))
    (SOURCE/(a.folder+'_missing.txt')).write_text('\n'.join(missing)+'\n',encoding='ascii')
    (SOURCE/(a.folder+'_reuse.json')).write_text(json.dumps(rows,indent=2)+'\n',encoding='utf8')
    print(dict(reused=len(rows),missing=missing))

if __name__=='__main__':main()
