"""Collect official Bungie vendor metadata and bounded icon candidates for review.

Research preparation only: never called by Minecraft render/tick or first use.
The caller reserves the output with ArtifactStore before downloading tables.
"""
from pathlib import Path
import argparse, gzip, hashlib, json, re, subprocess

ORIGIN = 'https://www.bungie.net'

def fetch(url):
    return subprocess.run(['curl.exe','--fail','--silent','--show-error','--compressed',
                           '--max-time','120',url],check=True,capture_output=True).stdout

def dump(path, obj):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2), encoding='utf-8')

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--offline',action='store_true')
    args=parser.parse_args(); out=args.out
    out.mkdir(parents=True,exist_ok=True)
    mpath=out/'manifest.json'
    prior_version=None
    if mpath.exists():
        prior_version=json.loads(mpath.read_bytes()).get('Response',{}).get('version')
    if not args.offline:
        mpath.write_bytes(fetch(ORIGIN+'/Platform/Destiny2/Manifest/'))
    manifest=json.loads(mpath.read_bytes())['Response']
    tables={}; sources=[]
    for name in ['DestinyVendorDefinition','DestinyInventoryItemDefinition']:
        url=ORIGIN+manifest['jsonWorldComponentContentPaths']['en'][name]
        path=out/(name+'.json.gz')
        if not path.exists() or (not args.offline and prior_version!=manifest['version']):
            if args.offline: raise FileNotFoundError(path)
            print('Fetching '+name,flush=True)
            raw=fetch(url)
            path.write_bytes(gzip.compress(raw,compresslevel=5,mtime=0))
        else: raw=gzip.decompress(path.read_bytes())
        sources.append({'table':name,'url':url,'sha256':hashlib.sha256(raw).hexdigest(),'bytes':len(raw)})
        tables[name]=json.loads(raw)
        print(name+': '+str(len(tables[name]))+' definitions',flush=True)
    vendors=tables['DestinyVendorDefinition']; items=tables['DestinyInventoryItemDefinition']
    selected={k:v for k,v in vendors.items() if any(n in v.get('displayProperties',{}).get('name','') for n in ['Zavala','Shaxx','Banshee','Hawthorne','Drifter','Saladin','Ikora'])}
    dump(out/'vendor_definitions_selected.json',selected)
    selection=[]; seen=set()
    for key,v in items.items():
        prop=v.get('displayProperties',{}); name=prop.get('name',''); icon=prop.get('icon','')
        if re.search(r'\b(cache|chest|package|crate|gift|bundle)\b',name,re.I) and icon and icon not in seen:
            seen.add(icon)
            selection.append({'hash':int(key),'name':name,'type':v.get('itemTypeDisplayName'),'icon':icon,'description':prop.get('description',''),'itemType':v.get('itemType')})
    dump(out/'reward_candidates_all.json',selection)
    linked={str(s['itemHash']) for v in selected.values() for s in v.get('itemList',[]) if str(s.get('itemHash')) in items}
    linked_defs={k:items[k] for k in sorted(linked)}
    dump(out/'vendor_item_definitions_selected.json',linked_defs)
    dump(out/'manifest_source_receipt.json',{'version':manifest['version'],'sources':sources,'selectedVendorCount':len(selected),'linkedItemCount':len(linked_defs),'rewardCandidateCount':len(selection)})
    print(json.dumps({'version':manifest['version'],'vendors':[{ 'hash':k,'name':v['displayProperties']['name'],'categories':[c.get('displayProperties',{}).get('name') for c in v.get('displayCategories',[])]} for k,v in selected.items()],'rewardCandidates':len(selection)},ensure_ascii=False),flush=True)

if __name__=='__main__': main()
