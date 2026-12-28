"""Prepare cited Bungie vendor/bounty sprites and review original reward icons."""
from pathlib import Path
import argparse, concurrent.futures, gzip, hashlib, io, json, math, textwrap
from PIL import Image, ImageDraw, ImageFont
from research_native_vendor_assets import ORIGIN, fetch, dump

VENDORS={'zavala':'69482069','shaxx':'3603221665','banshee':'672118013',
         'hawthorne':'3347378076','drifter':'248695599','saladin':'895295461','ikora':'1976548992'}
# These are source bindings, not runtime preload lists. Historical definitions
# removed from the live Manifest are explicitly labeled with their discovery URL.
HISTORIC=[
 ('zavala',None,'Vanguard bounty card (2023)','26d3f918601665b8cf975d8ec53e596e.jpg','https://www.light.gg/db/compare/551010'),
 ('drifter',3697234118,'Scout Rifle Gamble','6d504c94da597c4c1749834732df1b1a.jpg','https://www.light.gg/db/compare/451293'),
]
REWARDS=[1580259662,1734290428,1044534005,1392806621,925906007,1280758692,43190569,
2890789115,3581456570,394562660,776232536,776232539,776232538,1471131842,2800872395,
3980931274,3002413498,3002413489,3002413503,2664698780,1949350697,3527564903,3160771177,1292345561]
LAYOUT_URL='https://www.bungie.net/pubassets/pkgs/148/148338/Reputation_Rewards_Initial_EN.jpg'

def card_sheet(rows, target, title, cols=4):
    w,h=300,260; top=75
    im=Image.new('RGB',(cols*w,top+math.ceil(len(rows)/cols)*h),(19,24,31)); d=ImageDraw.Draw(im)
    font=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',17)
    bold=ImageFont.truetype('C:/Windows/Fonts/segoeuib.ttf',22)
    d.text((22,18),title,font=bold,fill=(238,238,238))
    for i,row in enumerate(rows):
        x=(i%cols)*w;y=top+(i//cols)*h
        d.rectangle((x+10,y+6,x+w-10,y+h-8),outline=(65,77,92),width=1)
        icon=Image.open(row['preview']).convert('RGBA'); icon.thumbnail((128,128),Image.Resampling.NEAREST)
        im.paste(icon,(x+(w-icon.width)//2,y+18),icon)
        d.text((x+20,y+152),f'{i+1:02d}  '+row.get('label',row['name']),font=font,fill=(237,237,237))
        for n,line in enumerate(textwrap.wrap(row['name'],width=31)[:2]):
            d.text((x+20,y+180+n*22),line,font=font,fill=(179,193,208))
        d.text((x+20,y+228),str(row.get('hash',row.get('sprite',''))),font=font,fill=(120,148,174))
    im.save(target)

def main():
    a=argparse.ArgumentParser(description=__doc__);a.add_argument('--out',type=Path,required=True)
    a.add_argument('--runtime',type=Path); args=a.parse_args();out=args.out
    vendors=json.loads((out/'vendor_definitions_selected.json').read_bytes())
    linked=json.loads((out/'vendor_item_definitions_selected.json').read_bytes())
    manifest=json.loads((out/'manifest_source_receipt.json').read_bytes())
    items=json.loads(gzip.decompress((out/'DestinyInventoryItemDefinition.json.gz').read_bytes()))
    requests=[]
    for slug,h in VENDORS.items():
        v=vendors[h];requests.append(dict(sprite='vendor_'+slug,hash=int(h),name=v['displayProperties']['name'],
            icon=v['displayProperties']['smallTransparentIcon'],source_kind='current_official_vendor_definition',source_field='displayProperties.smallTransparentIcon'))
    for slug,h,name,icon,url in HISTORIC:
        requests.append(dict(sprite='bounty_'+slug,hash=h,name=name,icon='/common/destiny2_content/icons/'+icon,
            source_kind='historical_bounty_cdn_asset',historical_definition_index=url,
            note='Original image bytes downloaded from Bungie CDN. Historical item binding is from the linked archived Manifest index, not a current sale claim.'))
    clan=linked['4036455306']
    requests.append(dict(sprite='bounty_hawthorne',hash=4036455306,name=clan['displayProperties']['name'],
        icon=clan['displayProperties']['icon'],source_kind='current_official_inventory_definition'))
    for sprite,name in [('currency_glimmer','Glimmer'),('currency_dust','Bright Dust'),
                        ('reward_core','Enhancement Core'),('reward_prism','Enhancement Prism'),('reward_engram','Legendary Engram')]:
        selected=next((v for v in items.values() if v.get('displayProperties',{}).get('name')==name and v.get('itemType') in [8,20]),None)
        if selected is None: selected=next(v for v in items.values() if v.get('displayProperties',{}).get('name')==name)
        requests.append(dict(sprite=sprite,hash=selected['hash'],name=name,icon=selected['displayProperties']['icon'],
                             source_kind='current_official_inventory_definition'))
    candidates={c['hash']:c for c in json.loads((out/'reward_candidates_all.json').read_bytes())}
    for h in REWARDS:
        row=dict(candidates[h]);row.update(sprite='candidate_'+str(h),source_kind='current_official_inventory_definition',candidate_only=True)
        requests.append(row)
    (out/'raw_icons').mkdir(exist_ok=True);(out/'png_icons').mkdir(exist_ok=True)
    def prepare(row):
        url=ORIGIN+row['icon'];rawpath=out/'raw_icons'/Path(row['icon']).name
        if not rawpath.exists(): rawpath.write_bytes(fetch(url))
        raw=rawpath.read_bytes();im=Image.open(io.BytesIO(raw));im.load()
        dest=out/'png_icons'/(row['sprite']+'.png');im.convert('RGBA').save(dest)
        row.update(source_url=url,source_sha256=hashlib.sha256(raw).hexdigest(),
            png_sha256=hashlib.sha256(dest.read_bytes()).hexdigest(),size=list(im.size),preview=str(dest),
            manifest_version=manifest['version'])
        if args.runtime and not row.get('candidate_only'):
            args.runtime.mkdir(parents=True,exist_ok=True)
            target=args.runtime/dest.name;target.write_bytes(dest.read_bytes())
            row['runtime_file']=str(target);row['resource']='destiny2mod:sanctuary/'+row['sprite']
        return row
    with concurrent.futures.ThreadPoolExecutor(max_workers=4) as pool: rows=list(pool.map(prepare,requests))
    screenshot=out/'official_vendor_layout_20210114.jpg'
    if not screenshot.exists(): screenshot.write_bytes(fetch(LAYOUT_URL))
    crop=(1120,590,1216,686)
    cropped=Image.open(screenshot).crop(crop).convert('RGBA')
    dest=out/'png_icons'/'bounty_shaxx.png';cropped.save(dest)
    shaxx=dict(sprite='bounty_shaxx',hash=None,name='Crucible bounty card (official 2021 screenshot)',
        source_kind='derived_from_official_screenshot',source_url=LAYOUT_URL,
        source_article='https://www.bungie.net/7/en/News/article/50006',
        source_sha256=hashlib.sha256(screenshot.read_bytes()).hexdigest(),
        source_size=[1920,1080],crop_xyxy=list(crop),size=list(cropped.size),
        png_sha256=hashlib.sha256(dest.read_bytes()).hexdigest(),preview=str(dest),
        note='Exact pixel crop. No artwork reconstruction. The screenshot establishes this as a Crucible bounty card but does not reveal the specific bounty name or hash.')
    if args.runtime:
        target=args.runtime/dest.name;target.write_bytes(dest.read_bytes())
        shaxx.update(runtime_file=str(target),resource='destiny2mod:sanctuary/bounty_shaxx')
    rows.append(shaxx)
    dump(out/'prepared_icon_sources.json',rows)
    card_sheet([r for r in rows if not r.get('candidate_only')],out/'vendor_bounty_source_review.png','Original vendor and bounty artwork / Bungie source assets',cols=4)
    card_sheet([r for r in rows if r.get('candidate_only')],out/'reward_candidates_review.png','Reward icon review / original Bungie artwork / not final selection',cols=4)
    print(json.dumps({'runtime_icons':sum(not r.get('candidate_only') for r in rows),'reward_candidates':sum(bool(r.get('candidate_only')) for r in rows),'out':str(out)}))

if __name__=='__main__':main()
