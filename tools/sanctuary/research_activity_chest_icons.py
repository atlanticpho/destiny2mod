"""Find treasure/cache metadata across primary Bungie Manifest tables."""
from pathlib import Path
import argparse, concurrent.futures, gzip, hashlib, json, re
from research_native_vendor_assets import fetch, dump

TABLES=['DestinyRecordDefinition','DestinyObjectiveDefinition','DestinyActivityGraphDefinition','DestinyDestinationDefinition','DestinyActivityDefinition']
WORDS=re.compile(r'\b(chest|chests|cache|caches|treasure|treasures|stash|stashes|loot|hoard|spoils|treasury)\b',re.I)

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--source',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    manifest=json.loads((a.source/'manifest.json').read_bytes())['Response'];receipts=[];matches=[]
    def process(table):
        path=a.out/(table+'.json.gz');url='https://www.bungie.net'+manifest['jsonWorldComponentContentPaths']['en'][table]
        if path.exists():raw=gzip.decompress(path.read_bytes())
        else:
            raw=fetch(url);path.write_bytes(gzip.compress(raw,compresslevel=5,mtime=0))
        data=json.loads(raw);rows=[]
        for h,v in data.items():
            prop=v.get('displayProperties',{});text=' '.join(str(prop.get(k,'')) for k in ['name','description'])+' '+str(v.get('progressDescription',''))
            if WORDS.search(text):rows.append(dict(table=table,hash=int(h),name=prop.get('name',''),description=prop.get('description',''),progressDescription=v.get('progressDescription'),icon=prop.get('icon'),definition=v))
        return dict(table=table,url=url,sha256=hashlib.sha256(raw).hexdigest(),bytes=len(raw),definitions=len(data),matching=len(rows)),rows
    with concurrent.futures.ThreadPoolExecutor(max_workers=2) as pool:
        for receipt,rows in pool.map(process,TABLES):receipts.append(receipt);matches.extend(rows);print(receipt['table'],receipt['matching'],flush=True)
    inventory=json.loads(gzip.decompress((a.source/'DestinyInventoryItemDefinition.json.gz').read_bytes()))
    for h,v in inventory.items():
        prop=v.get('displayProperties',{});text=prop.get('name','')+' '+prop.get('description','')
        if WORDS.search(text):matches.append(dict(table='DestinyInventoryItemDefinition',hash=int(h),name=prop.get('name',''),description=prop.get('description',''),icon=prop.get('icon'),type=v.get('itemTypeDisplayName'),definition=v))
    dump(a.out/'activity_chest_search_receipt.json',dict(manifest_version=manifest['version'],sources=receipts,inventory_source=str(a.source/'manifest_source_receipt.json')))
    dump(a.out/'activity_chest_metadata_matches.json',matches)
    print('matches',len(matches),flush=True)

if __name__=='__main__':main()
