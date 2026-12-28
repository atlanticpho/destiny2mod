"""Publish current task art and explicitly approved MC bounty adaptations.

Historical screenshot crops and retired vendor art are not replacement inputs.
"""
import argparse
import hashlib
import json
import shutil
import struct
from pathlib import Path


def prepare(root, assets):
    source=root/'vendor-current-rewards-20261210'
    rows=json.loads((source/'current-task-icons.json').read_text(encoding='utf-8-sig'))
    item=next(r for r in rows if r['inventory_hash']==4036455306)
    strings=(source/'raw'/f"{item['strings']}.bin").read_bytes()
    assert struct.unpack_from('<i',strings,0x78)[0]==item['icon_index']
    image=(source/'raw'/f"{item['container']}.bin").read_bytes()
    assert struct.unpack_from('<II',image,20)==(0x80DF6368,0xffffffff)
    bitmap=(source/'raw/80DF6368.bin').read_bytes()
    assert struct.unpack_from('<I',bitmap,144)[0]==0x80DF6366
    png=source/'textures/80DF6366.png'
    shutil.copyfile(png,assets/'textures/gui/sprites/sanctuary/bounty_hawthorne.png')
    receipt=dict(inventory_hash=4036455306,npc='hawthorne',item=item['item'],strings=item['strings'],
                 image=item['container'],bitmap='80DF6368',texture='80DF6366',
                 sha256=hashlib.sha256(png.read_bytes()).hexdigest(),
                 binding='Current Hawthorne sale 137, Dungeon Diving; item localized icon index -> image variant 0, sole bitmap frame',
                 unavailable=['zavala','shaxx','banshee44','drifter','saladin'],
                 note='No retired bounty or unverified weekly icon is substituted. The MC task definitions remain unchanged.')
    (source/'integrated-task-icon-bindings.json').write_text(json.dumps(receipt,indent=2),encoding='utf-8')
    print('Published current local Hawthorne task bitmap 80DF6366')
    approved=root/'approved-additional-bounties-20261210'
    rows=json.loads((approved/'current-task-icons.json').read_text(encoding='utf-8-sig'))
    owners={2244640102:'shaxx',598621705:'drifter',2910071312:'zavala',3428617830:'banshee44'}
    bindings=[]
    profiles_path=assets/'sanctuary/vendor_ui.json'
    profiles=json.loads(profiles_path.read_text(encoding='utf-8'))
    for row in rows:
        npc=owners[row['inventory_hash']]
        localized=(approved/'raw'/f"{row['strings']}.bin").read_bytes()
        assert struct.unpack_from('<i',localized,0x78)[0]==row['icon_index']
        image=(approved/'raw'/f"{row['container']}.bin").read_bytes()
        bitmap,alternate=struct.unpack_from('<II',image,20)
        assert alternate==0xffffffff
        bitmap=f'{bitmap:08X}'
        raw=(approved/'raw'/f'{bitmap}.bin').read_bytes()
        texture=f'{struct.unpack_from("<I",raw,144)[0]:08X}'
        png=approved/'textures'/f'{texture}.png'
        sprite=f'bounty_{npc}'
        shutil.copyfile(png,assets/'textures/gui/sprites/sanctuary'/f'{sprite}.png')
        next(p for p in profiles['vendors'] if p['id']==npc)['bounty']='destiny2mod:sanctuary/'+sprite
        bindings.append(dict(npc=npc,inventory_hash=row['inventory_hash'],item=row['item'],
            strings=row['strings'],icon_index=row['icon_index'],image=row['container'],bitmap=bitmap,texture=texture,
            sha256=hashlib.sha256(png.read_bytes()).hexdigest(),
            binding='Current Additional Bounties item; user-authorized MC ordinary bounty adaptation on 2026-12-10',
            current_vendor_sale_binding=False,weekly_binding=False))
    profiles_path.write_text(json.dumps(profiles,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    (approved/'integrated-bindings.json').write_text(json.dumps(bindings,indent=2),encoding='utf-8')
    print('Published four approved current Additional Bounties icons; weekly bindings unchanged')


if __name__=='__main__':
    parser=argparse.ArgumentParser();parser.add_argument('--research',type=Path,required=True);a=parser.parse_args()
    prepare(a.research,Path(__file__).resolve().parents[2]/'src/main/resources/assets/destiny2mod')
