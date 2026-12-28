"""Compose a bounded choice sheet from unmodified, cited Bungie artwork."""
from pathlib import Path
import argparse, json, hashlib
from PIL import Image, ImageDraw, ImageFont

CHOICES = [
    (1292345561, '蓝白装备箱'), (925906007, '终端式补给箱'),
    (2890789115, '模块补给箱'), (1734290428, '蓝色纪念箱'),
    (1044534005, '金色至日箱'), (1392806621, '白金至日箱'),
    (3002413498, '布瑞科技箱'), (3002413503, '黑铁纹章箱'),
    (776232536, '活动圆筒箱 · 一阶'), (776232539, '活动圆筒箱 · 二阶'),
    (776232538, '活动圆筒箱 · 三阶'), (394562660, '冰蓝回礼盒'),
]

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    out=parser.parse_args().out
    rows=json.loads((out/'prepared_icon_sources.json').read_bytes())
    indexed={r['hash']:r for r in rows if r.get('candidate_only')}
    selected=[]
    for i,(h,label) in enumerate(CHOICES):
        row=dict(indexed[h]);row.update(choice=chr(65+i),display_label_zh=label,
            label_note='Chinese descriptive label for comparison, not asserted to be official localization.',
            artwork_modified=False,installed_in_runtime=False)
        selected.append(row)
    font='C:/Windows/Fonts/msyh.ttc'
    title=ImageFont.truetype(font,27);body=ImageFont.truetype(font,19)
    small=ImageFont.truetype('C:/Windows/Fonts/segoeui.ttf',16)
    im=Image.new('RGB',(1280,1095),(17,22,30));draw=ImageDraw.Draw(im)
    draw.text((28,20),'任务奖励宝箱候选 · 命运 2 原版图标',font=title,fill='#F0F2F7')
    draw.text((28,61),'A–L 均来自 Bungie 官方图像；名称用于辨认。图像未重绘，尚未选入 MOD。',font=body,fill='#B8C5D8')
    for i,row in enumerate(selected):
        x=20+(i%4)*315;y=110+(i//4)*318
        draw.rounded_rectangle((x,y,x+295,y+298),radius=8,fill='#19222D',outline='#35495D')
        icon=Image.open(row['preview']).convert('RGBA')
        icon.thumbnail((112,112),Image.Resampling.NEAREST)
        im.paste(icon,(x+(295-icon.width)//2,y+20),icon)
        draw.text((x+17,y+153),row['choice']+'  '+row['display_label_zh'],font=body,fill='#F5F6F9')
        name=row['name'];parts=name.rsplit(' ',1) if len(name)>29 else [name]
        for j,s in enumerate(parts):draw.text((x+17,y+194+20*j),s,font=small,fill='#AABFD4')
        draw.text((x+17,y+260),'Hash '+str(row['hash']),font=small,fill='#7694B4')
    path=out/'reward_chest_candidates_A-L.png';im.save(path)
    (out/'reward_chest_candidates_A-L.json').write_text(json.dumps({'selection_pending':True,'source':'Bungie official Manifest and CDN','sheet':str(path),'sheet_sha256':hashlib.sha256(path.read_bytes()).hexdigest(),'candidates':selected},ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(path)

if __name__=='__main__':main()
