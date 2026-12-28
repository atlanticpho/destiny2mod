"""Inspect actual regional/raid/treasure icon pixels from Bungie records and loot definitions."""
from pathlib import Path
import argparse,concurrent.futures,hashlib,io,json,math,textwrap
from PIL import Image,ImageDraw,ImageFont
from research_native_vendor_assets import fetch,dump

LOOT={970429841,1854339472,2574691955,3446240490,564097269,1497098106,2657756855,2564476084,2562208865,1116049802,616392721,3155648442,1718784636,1718784638,1718784639,1471199156,1002354686,547540351}

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();out=a.out
    rows=json.loads((out/'activity_chest_distinct_icons.json').read_bytes())
    selected=[r for r in rows if r['table']=='DestinyRecordDefinition' or r['hash'] in LOOT]
    rawroot=out/'activity_raw';pngroot=out/'activity_png';rawroot.mkdir(exist_ok=True);pngroot.mkdir(exist_ok=True)
    version=json.loads((out/'activity_chest_search_receipt.json').read_bytes())['manifest_version']
    def prep(row):
        row=dict(row);url='https://www.bungie.net'+row['icon'];rawpath=rawroot/Path(row['icon']).name
        if not rawpath.exists():rawpath.write_bytes(fetch(url))
        raw=rawpath.read_bytes();im=Image.open(io.BytesIO(raw));im.load();dest=pngroot/(row['table']+'_'+str(row['hash'])+'.png');im.convert('RGBA').save(dest)
        row.update(source_url=url,source_sha256=hashlib.sha256(raw).hexdigest(),png_sha256=hashlib.sha256(dest.read_bytes()).hexdigest(),preview=str(dest),size=list(im.size),manifest_version=version,installed_in_runtime=False)
        return row
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool:prepared=list(pool.map(prep,selected))
    dump(out/'activity_prepared_sources.json',prepared)
    font=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',15)
    for page in range(math.ceil(len(prepared)/20)):
        im=Image.new('RGB',(1200,1170),'#111922');d=ImageDraw.Draw(im)
        for i,r in enumerate(prepared[page*20:(page+1)*20]):
            x=i%4*300;y=40+i//4*225;d.rectangle((x+8,y,x+292,y+215),outline='#3A4E60')
            icon=Image.open(r['preview']).convert('RGBA');icon.thumbnail((100,100),Image.Resampling.NEAREST);im.paste(icon,(x+(300-icon.width)//2,y+10),icon)
            d.text((x+15,y+115),str(page*20+i+1)+' '+r['name'][:31],font=font,fill='white')
            d.text((x+15,y+140),r['name'][31:62],font=font,fill='white')
            d.text((x+15,y+169),str(r['hash'])+' '+r['table'].replace('Destiny','').replace('Definition',''),font=font,fill='#84A5C6')
        im.save(out/f'activity_pixel_review_{page+1}.png')
    print(json.dumps({'images':len(prepared),'pages':math.ceil(len(prepared)/20)}))

if __name__=='__main__':main()
