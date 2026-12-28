"""Create two source-backed choice sheets after human/model pixel review."""
from pathlib import Path
import argparse, hashlib, json, math, textwrap
from PIL import Image, ImageDraw, ImageFont

GROUPS={
'M':('补给箱与纹章箱',[
(3539260227,'蓝金星纹箱'),(3539260224,'红色纹章箱'),(3539260225,'黑棕补给箱'),(3539260230,'发光蓝色箱'),
(3539260231,'纯金补给箱'),(3539260228,'蓝银花纹箱'),(871210651,'灰色提手补给箱'),(3002413497,'蓝色放射纹箱'),
(3002413496,'黑色橙标箱'),(3002413499,'银蓝冰纹箱'),(3002413501,'灰色布瑞科技箱'),(3002413500,'金色卷纹箱'),
(3002413502,'黑金铁旗纹箱'),(3002413489,'黑白纹章箱'),(3002413488,'紫金条纹箱'),(1878869144,'橙色日纹箱')]),
'N':('节庆礼盒与宝箱相关图标',[
(3980931274,'蓝盒红丝带'),(1280758692,'绿色神秘包裹'),(43190569,'绿色金纹包裹'),(310743553,'紫色商店礼盒'),
(1723273963,'开启的发光礼盒'),(3087039277,'紫色幽影礼盒'),(3282680891,'红金丝带礼盒'),(2961190721,'绿色花纹礼盒'),
(293615869,'青色庆典礼盒'),(1318547448,'蓝色以太补给箱'),(1098001845,'深蓝条纹箱'),(504466517,'红色军团物资箱'),
(611329864,'礼盒线框投影'),(3527564903,'宝箱圆环投影'),(515071966,'全息宝箱传送'),(3851215879,'金币宝藏传送'),
(13476582,'溢宝金箱投影'),(823286729,'海盗开箱表情'),(1402876745,'闪耀礼物传送')])}

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--source',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);args=ap.parse_args();out=args.out
    allrows=json.loads((out/'expanded_prepared_sources.json').read_bytes());byhash={r['hash']:r for r in allrows}
    prior=json.loads((args.source/'reward_chest_candidates_A-L.json').read_bytes())
    prior_pixels={hashlib.sha256(Image.open(r['preview']).convert('RGBA').tobytes()).hexdigest() for r in prior['candidates']}
    fontpath='C:/Windows/Fonts/msyh.ttc';titlefont=ImageFont.truetype(fontpath,26);bodyfont=ImageFont.truetype(fontpath,18);notefont=ImageFont.truetype(fontpath,16);small=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',15)
    report={'pending_user_choice':True,'installed_in_runtime':False,'source_research':str(args.source),'manifest_source_receipt':json.loads((args.source/'manifest_source_receipt.json').read_bytes()),'artifact_store_token':'fd16bddf43a34944a732aef038a11aef','new_candidates':[],'sheets':[],'notes':['Original Bungie source images; no generated or redrawn artwork.','Chinese labels describe appearance; they are not asserted to be official localization.','M: 16 package/container artworks. N: 12 package/container artworks and 7 separate cosmetic icons showing a gift/chest/treasure motif. Cosmetic icons are not claimed to be original mission reward images.','Compared against A-L and omitted exact pixel duplicates; near-identical duplicate gift variants were also omitted after visual review.']}
    used=set()
    for prefix,(title,choices) in GROUPS.items():
        im=Image.new('RGB',(1280,112+math.ceil(len(choices)/4)*295),'#111821');draw=ImageDraw.Draw(im)
        draw.text((25,17),prefix+'  '+title+' · 命运 2 原版图标',font=titlefont,fill='#F0F3F7')
        draw.text((25,58),'新增候选，与 A–L 不重复；中文为辨认标签。原图未重绘，尚未装入 MOD。',font=notefont,fill='#B5C7D9')
        for i,(h,label) in enumerate(choices):
            row=dict(byhash[h]);pixels=hashlib.sha256(Image.open(row['preview']).convert('RGBA').tobytes()).hexdigest()
            assert pixels not in prior_pixels and pixels not in used,(prefix,h,'duplicate image');used.add(pixels)
            cosmetic=row['type'] in ['Ghost Projection','Transmat Effect','Emote']
            choice=prefix+f'{i+1:02d}';row.update(choice=choice,display_label_zh=label,visual_category='cosmetic_chest_or_gift_motif' if cosmetic else 'package_or_container_artwork',original_usage=row['type'],artwork_modified=False)
            report['new_candidates'].append(row)
            x=12+(i%4)*318;y=100+(i//4)*295
            draw.rounded_rectangle((x,y,x+304,y+280),radius=7,fill='#1B2530',outline='#3A4E62')
            icon=Image.open(row['preview']).convert('RGBA');scale=min(128/icon.width,128/icon.height);icon=icon.resize((round(icon.width*scale),round(icon.height*scale)),Image.Resampling.NEAREST);im.paste(icon,(x+(304-icon.width)//2,y+12),icon)
            draw.text((x+12,y+148),choice+' '+label,font=bodyfont,fill='#F2F5FA')
            for j,line in enumerate(textwrap.wrap(row['name'],32)[:2]):draw.text((x+12,y+179+j*19),line,font=small,fill='#ADC2D6')
            usage='原版外观图标 · '+{'Ghost Projection':'投影','Transmat Effect':'传送','Emote':'表情'}[row['type']] if cosmetic else '原版包裹 / 补给物品图标'
            draw.text((x+12,y+225),usage,font=notefont,fill='#D3B076' if cosmetic else '#87A5C5')
            draw.text((x+12,y+250),'Hash '+str(h),font=small,fill='#7E9CBA')
        target=out/f'reward_chest_candidates_{prefix}.png';im.save(target)
        report['sheets'].append({'prefix':prefix,'count':len(choices),'path':str(target),'sha256':hashlib.sha256(target.read_bytes()).hexdigest()})
    (out/'reward_chest_candidates_M-N.json').write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps({'new_candidates':len(report['new_candidates']),'sheets':report['sheets']},ensure_ascii=False))

if __name__=='__main__':main()
