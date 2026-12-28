"""Review additional native chest/package artwork without installing runtime assets."""
from pathlib import Path
import argparse, concurrent.futures, gzip, hashlib, io, json, math, re, sys
from PIL import Image, ImageDraw, ImageFont
from research_native_vendor_assets import fetch, dump

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source',type=Path,required=True)
    parser.add_argument('--out',type=Path,required=True)
    args=parser.parse_args();out=args.out
    out.mkdir(exist_ok=True)
    inventory=json.loads(gzip.decompress((args.source/'DestinyInventoryItemDefinition.json.gz').read_bytes()))
    prior=json.loads((args.source/'reward_chest_candidates_A-L.json').read_bytes())
    seen={r['source_url'].rsplit('/',1)[-1] for r in prior['candidates']};candidates=[]
    for key,value in inventory.items():
        props=value.get('displayProperties',{});name=props.get('name','');icon=props.get('icon','')
        if icon and icon.rsplit('/',1)[-1] not in seen and re.search(r'\b(chest|cache|treasure|package|crate|bundle|gift|reward|supplies|supply)\b',name,re.I) and value.get('itemType') not in [2,3]:
            seen.add(icon.rsplit('/',1)[-1]);candidates.append(dict(hash=int(key),name=name,type=value.get('itemTypeDisplayName'),icon=icon,itemType=value.get('itemType'),description=props.get('description','')))
    dump(out/'expanded_candidates_metadata.json',candidates)
    # Discovery set is intentionally broader than final chest choices. Pixel
    # review, not name matching, decides which images belong in a choice sheet.
    extra={3581456570,893607020,2616355862,749765567,849765943,1471131842,
           1431165322,1504542608,871210651,1280758692,43190569,2664698780,
           1949350697,3213081167,2239210988,504466517,1472484362,
           3527564903,3631905979,515071966,3851215879,13476582,823286729,
           2853747581,1402876745,611329864,2963870201}
    rows=[r for r in candidates if r['type'] in ['Package','Holiday Gift'] or r['hash'] in extra]
    rawroot=out/'raw_icons';pngroot=out/'png_icons';rawroot.mkdir(exist_ok=True);pngroot.mkdir(exist_ok=True)
    version=json.loads((args.source/'manifest_source_receipt.json').read_bytes())['version']
    def prepare(row):
        url='https://www.bungie.net'+row['icon'];rawpath=rawroot/Path(row['icon']).name
        if not rawpath.exists():rawpath.write_bytes(fetch(url))
        raw=rawpath.read_bytes();im=Image.open(io.BytesIO(raw));im.load();png=pngroot/(str(row['hash'])+'.png');im.convert('RGBA').save(png)
        return dict(row,source_url=url,source_kind='current_official_inventory_definition',manifest_version=version,
                    source_sha256=hashlib.sha256(raw).hexdigest(),png_sha256=hashlib.sha256(png.read_bytes()).hexdigest(),
                    size=list(im.size),preview=str(png),installed_in_runtime=False)
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:prepared=list(pool.map(prepare,rows))
    dump(out/'expanded_prepared_sources.json',prepared)
    for page in range(math.ceil(len(prepared)/20)):
        sub=prepared[page*20:(page+1)*20];im=Image.new('RGB',(1200,1270),'#101820');d=ImageDraw.Draw(im)
        font=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',16)
        d.text((22,20),'Native artwork pixel review / additional candidates',font=font,fill='white')
        for i,row in enumerate(sub):
            x=(i%4)*300;y=70+(i//4)*240
            d.rectangle((x+8,y,x+290,y+230),outline='#445568')
            icon=Image.open(row['preview']).convert('RGBA');icon.thumbnail((96,96),Image.Resampling.NEAREST);im.paste(icon,(x+100,y+12),icon)
            name=row['name']
            d.text((x+18,y+120),str(page*20+i+1)+' '+name[:31],font=font,fill='white')
            d.text((x+18,y+144),name[31:62],font=font,fill='white')
            d.text((x+18,y+177),str(row['hash']),font=font,fill='#83A6C8')
            d.text((x+18,y+200),row['type'] or 'No item type label',font=font,fill='#83A6C8')
        im.save(out/f'pixel_review_{page+1}.png')
    print(json.dumps({'downloaded':len(prepared),'review_pages':math.ceil(len(prepared)/20)}))

if __name__=='__main__':main()
