"""Present genuine raid loot containers separately from cosmetic package artwork."""
from pathlib import Path
import argparse,hashlib,json,textwrap
from PIL import Image,ImageDraw,ImageFont

CHOICES=[
(970429841,'深石地窖 · 绿色机械箱','突袭战利品箱物品图'),
(1854339472,'深石地窖 · 红色机械箱','突袭战利品箱物品图'),
(2574691955,'深石地窖 · 黄色机械箱','突袭战利品箱物品图'),
(3446240490,'深石地窖 · 深褐机械箱','突袭战利品箱物品图'),
(564097269,'玻璃宝库 · 石质宝箱','突袭战利品箱物品图'),
(2657756855,'玻璃宝库 · 发光宝箱','突袭战利品箱物品图'),
(2562208865,'玻璃宝库 · 强光宝箱','突袭战利品箱物品图'),
(1116049802,'九界活动 · 黑金箱','Paraversal Haul 容器物品图'),
(3600284667,'梦城谜语箱 · 纹章','原版宝箱成就图标'),
(1718784636,'宝箱标记 · 基础','原版机灵探测模组图标'),
(1718784638,'宝箱标记 · 十字','原版机灵探测模组图标'),
(1718784639,'宝箱标记 · 双环','原版机灵探测模组图标')]

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();out=a.out
    byhash={r['hash']:r for r in json.loads((out/'activity_prepared_sources.json').read_bytes())}
    im=Image.new('RGB',(1280,1090),'#101922');d=ImageDraw.Draw(im)
    title=ImageFont.truetype('C:/Windows/Fonts/msyh.ttc',27);body=ImageFont.truetype('C:/Windows/Fonts/msyh.ttc',18);note=ImageFont.truetype('C:/Windows/Fonts/msyh.ttc',16);small=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',15)
    d.text((26,18),'O  活动战利品箱与宝箱标记 · 命运 2 原版图标',font=title,fill='#F1F5FA')
    d.text((26,61),'前 8 枚为战利品/容器图像，后 4 枚为宝箱相关原版符号。中文标签用于辨认。',font=note,fill='#BDCFDF')
    selected=[]
    for i,(h,label,usage) in enumerate(CHOICES):
        r=dict(byhash[h]);r.update(choice='O'+f'{i+1:02d}',display_label_zh=label,usage_zh=usage,artwork_modified=False)
        selected.append(r);x=12+(i%4)*318;y=112+(i//4)*318
        d.rounded_rectangle((x,y,x+304,y+303),radius=7,fill='#1B2935',outline='#3C5368')
        icon=Image.open(r['preview']).convert('RGBA');scale=min(140/icon.width,140/icon.height);icon=icon.resize((round(icon.width*scale),round(icon.height*scale)),Image.Resampling.NEAREST);im.paste(icon,(x+(304-icon.width)//2,y+14),icon)
        d.text((x+12,y+169),r['choice']+' '+label,font=body,fill='#F1F4FA')
        for n,line in enumerate(textwrap.wrap(r['name'],32)[:2]):d.text((x+12,y+199+n*19),line,font=small,fill='#B3C6D9')
        d.text((x+12,y+244),usage,font=note,fill='#D9B97E' if i>=8 else '#8DAEC8')
        d.text((x+12,y+272),'Hash '+str(h),font=small,fill='#7E9FB9')
    path=out/'reward_chest_candidates_O.png';im.save(path)
    receipt={'pending_user_choice':True,'installed_in_runtime':False,'sheet':str(path),'sheet_sha256':hashlib.sha256(path.read_bytes()).hexdigest(),'source_receipt':str(out/'activity_chest_search_receipt.json'),'candidates':selected,'notes':['All pixels originate from the official Bungie CDN and are bound to the current Manifest snapshot.','The raid containers are inventory item icons; current Manifest existence does not establish current availability for purchase or drops.','Record and Ghost mod symbols are explicitly distinguished from container item art.','Chinese descriptive labels are not claimed as official localized item names.']}
    (out/'reward_chest_candidates_O.json').write_text(json.dumps(receipt,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(path)

if __name__=='__main__':main()
