"""Publish the manifest's actual previewVendorHash navigation and original icons."""
import argparse, gzip, hashlib, io, json, shutil
from pathlib import Path
from PIL import Image

def main():
    p=argparse.ArgumentParser();p.add_argument('--manifest',type=Path,required=True);p.add_argument('--cache',type=Path,required=True)
    p.add_argument('--research',type=Path,help='Directory with current preview layouts and localized vendor records')
    p.add_argument('--native-images',type=Path,required=True);p.add_argument('--native-textures',type=Path,required=True);a=p.parse_args()
    vendors=json.loads(gzip.decompress((a.manifest/'DestinyVendorDefinition.json.gz').read_bytes()))
    items=json.loads(gzip.decompress((a.manifest/'DestinyInventoryItemDefinition.json.gz').read_bytes()))
    assets=Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod'
    target=assets/'textures/gui/sprites/sanctuary/native';a.cache.mkdir(parents=True,exist_ok=True)
    receipts={}
    native={r['item']:r for r in json.loads(a.native_images.read_bytes())}
    def icon(item):
        # The API thumbnail is square. The actual item primary image is the
        # 246x108 set-container card; never stretch the API thumbnail into it.
        assert item['uiItemDisplayStyle']=='ui_display_style_set_container'
        row=native[item['hash']];assert len(row['textures'])==1
        tag=row['textures'][0]['tag'];key='ikora_native_'+tag.lower()
        if key not in receipts:
            path=a.native_textures/(tag+'.png');assert Image.open(path).size==(246,108)
            shutil.copyfile(path,target/(key+'.png'))
            receipts[key]=dict(primary=row['primary'],texture=tag,size=[246,108],sha256=hashlib.sha256(path.read_bytes()).hexdigest())
        return key
    def leaves(vendor):
        return [items[str(r['itemHash'])] for r in vendors[str(vendor)]['itemList']]
    branches=[];seen=set()
    for row in vendors['1976548992']['itemList']:
        item=items[str(row['itemHash'])];preview=item.get('preview',{}).get('previewVendorHash')
        if not preview or preview in seen or item['displayProperties']['name'] not in ('Arc','Solar','Void'):continue
        seen.add(preview);categories=[];classes=set();element=item['displayProperties']['name'].lower()
        for sale in vendors[str(preview)]['itemList']:
            category=items[str(sale['itemHash'])];sub=category.get('preview',{}).get('previewVendorHash')
            if not sub:continue
            plugs=[v.get('plug',{}).get('plugCategoryIdentifier','').split('.') for v in leaves(sub)]
            kinds={v[-1] for v in plugs if len(v)>=3 and v[1]==element}
            owners={v[0] for v in plugs if len(v)>=3 and v[0] in ('titan','hunter','warlock')}
            if not kinds:continue
            # Supers determine the branch's class. Some aspect selectors include
            # all three class cards, so classType on the wrapper is insufficient.
            if 'supers' in kinds:classes.update(owners)
            categories.append(dict(item=category['hash'],vendor=sub,icon=icon(category),name=category['displayProperties']['name'],group=sale['categoryIndex'],classes=sorted(owners),kinds=sorted(kinds)))
        assert len(classes)==1,(preview,classes)
        owner=next(iter(classes))
        categories=[c for c in categories if not c['classes'] or owner in c['classes']]
        branches.append(dict(item=item['hash'],vendor=preview,element=element,guardian_class=owner,icon=icon(item),categories=categories))
    assert len(branches)==9,len(branches)
    out=dict(root_vendor=1976548992,branches=branches,textures=receipts,scope='Original Light preview-vendor navigation. Darkness/Prismatic are explicit MC extensions.')
    from prepare_ikora_preview import prepare
    prepare(a.research or a.native_textures.parents[1],assets,out)
    print('Published',len(branches),'native branches and',len(receipts),'original icons')

if __name__=='__main__':main()
