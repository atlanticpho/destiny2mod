"""Copy original reward icons reached from vendor/faction definitions, unchanged."""
import argparse,gzip,hashlib,io,json,urllib.request,struct,shutil,sys
from pathlib import Path
from PIL import Image

def prepare_current_rewards(root, assets):
    source = root/'vendor-current-rewards-20261210'
    bindings = json.loads((source/'native-item-bindings.json').read_bytes())
    items = {v['inventory_hash']:v for v in json.loads((source/'current-reward-icons.json').read_bytes())}
    sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'weapon_pipeline'))
    from hud_program_links import image_texture_references
    rows=[]
    for sale in bindings:
        if sale.get('kind') != 7:continue
        item=items[sale['inventory_hash']]
        strings=(source/'raw'/f"{item['strings']}.bin").read_bytes()
        assert struct.unpack_from('<i',strings,0x78)[0]==item['icon_index']
        raw=(source/'raw'/f"{item['container']}.bin").read_bytes()
        # These four image records have a single bitmap variant; no inferred
        # choice between alternate Iron Banner reward tiers is made here.
        assert struct.unpack_from('<I',raw,24)[0]==0xffffffff
        bitmap=f'{struct.unpack_from("<I",raw,20)[0]:08X}'
        textures=image_texture_references((source/'raw'/f'{bitmap}.bin').read_bytes())
        assert len(textures)==1
        texture=textures[0]['tag'];png=source/'textures'/f'{texture}.png'
        sprite='reward_'+sale['npc']
        shutil.copyfile(png,assets/'textures/gui/sprites/sanctuary'/f'{sprite}.png')
        rows.append(dict(npc=sale['npc'],sprite=sprite,inventory_hash=sale['inventory_hash'],
            vendor_tag=sale['vendor_tag'],sale=sale['sale'],category=sale['category'],
            header_category_kind=sale['kind'],inventory_index=sale['native_inventory_index'],
            strings=item['strings'],image_index=item['icon_index'],image=item['container'],
            bitmap=bitmap,texture=texture,sha256=hashlib.sha256(png.read_bytes()).hexdigest(),
            getter='19751E0 -> 2B1F70 -> 2D3730 -> 2CCE60 -> D0F780',
            writer='2BE580 -> 65E790 -> C32840; localized+78 -> C9EC10 -> 109A5B0 -> C9EB80 -> CEC180',
            ui_binding='5960[36].11 -> 5854; 274[1024,26,0].2 -> 287.1540'))
    assert {r['npc'] for r in rows}=={'zavala','shaxx','banshee44','drifter'}
    (source/'integrated-reward-bindings.json').write_text(json.dumps(rows,indent=2),encoding='utf-8')
    return rows

def main():
    p=argparse.ArgumentParser();p.add_argument('--research',type=Path,required=True);a=p.parse_args()
    api=a.research/'vendor-api-20261210'
    assets=Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod'
    items=json.loads(gzip.decompress((a.research.parent/'sanctuary-vendor-assets-20261202/DestinyInventoryItemDefinition.json.gz').read_bytes()))
    rows=prepare_current_rewards(a.research,assets)
    material=next(v for v in items.values() if v.get('displayProperties',{}).get('name')=='Ascendant Alloy' and v.get('itemType')==20)
    url='https://www.bungie.net'+material['displayProperties']['icon'];raw=api/'reward_alloy.source'
    if not raw.exists():raw.write_bytes(urllib.request.urlopen(url,timeout=30).read())
    Image.open(io.BytesIO(raw.read_bytes())).convert('RGBA').save(assets/'textures/gui/sprites/sanctuary/reward_alloy.png')
    (api/'rank-material-icon.json').write_text(json.dumps(dict(inventory_hash=material['hash'],source_url=url,sha256=hashlib.sha256(raw.read_bytes()).hexdigest()),indent=2),encoding='utf-8')
    (api/'vendor-reward-icons.json').write_text(json.dumps(rows,indent=2),encoding='utf-8')
    print('Prepared',len(rows),'vendor-owned original reward icons')

if __name__=='__main__':main()
