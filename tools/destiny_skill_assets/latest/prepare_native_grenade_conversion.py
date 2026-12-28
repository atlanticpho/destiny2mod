"""Deduplicate named grenade bindings into four reproducible conversion jobs."""
import argparse
import copy
import json
from pathlib import Path
from collect_named_melee_actions import ref, save


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--references',type=Path,required=True);ap.add_argument('--clips-raw',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    d=json.loads(a.references.read_bytes());out=a.out.resolve();out.mkdir(parents=True,exist_ok=False)
    logs=list(a.clips_raw.glob('extraction_*.json'))
    if len(logs)!=1:raise ValueError('One version-locked clip extraction required')
    receipt={r['hash']:r for r in json.loads(logs[0].read_text('utf-8-sig'))};tags={r['clip_hash']for r in d['routes']}
    if set(receipt)!=tags or len(tags)!=4:raise ValueError('Unexpected common grenade clip extent')
    routes=[]
    for tag in sorted(tags):
        group=[r for r in d['routes']if r['clip_hash']==tag];row=copy.deepcopy(group[0]);path=a.clips_raw/(tag+'.bin');entry=receipt[tag]
        if entry['status']!='extracted' or entry['source_version']!=d['source_version'] or ref(path)['sha256']!=entry['sha256']:raise ValueError('Clip source differs')
        row.update(runtime_slug='grenade_cast',source_routes=group,family_inventory_hashes=sorted({r['inventory_hash']for r in group}),clip_source=ref(path))
        row['catalog_contexts'].sort(key=lambda c:c['character_class']!=row['MC_context']['character_class']);routes.append(row)
    save(out/'conversion_routes.json',dict(status='unique_named_grenade_body_clips',source_version=d['source_version'],references=ref(a.references),clip_extraction=ref(logs[0]),tool=ref(__file__),routes=routes))
    save(out/'conversion_specs.json',{str(r['inventory_hash']):dict(slug='grenade_cast',scope='upper_body',group_policy='original_shared_prefix')for r in routes})
    print(json.dumps(dict(conversion_jobs=len(routes),decoder_executed=False)))


if __name__=='__main__':main()
