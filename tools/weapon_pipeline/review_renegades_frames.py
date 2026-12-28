"""Arrange unmodified actual-client frames for visual review; no pass inference."""
import argparse,json,hashlib,math
from pathlib import Path
from PIL import Image,ImageDraw,ImageFont


def review(client,output,ids,stages):
    client=Path(client).resolve();output=Path(output).resolve()
    paths=[client/'screenshots'/f'weapon_{wid}-{stage}.png'for wid in ids for stage in stages]
    missing=[str(p)for p in paths if not p.is_file()]
    if missing:raise FileNotFoundError('\n'.join(missing))
    width,height=640,360;caption=26
    sheet=Image.new('RGB',(width*2,(height+caption)*math.ceil(len(paths)/2)),(20,24,30))
    draw=ImageDraw.Draw(sheet);font=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',17)
    rows=[]
    for i,path in enumerate(paths):
        frame=Image.open(path).convert('RGB');assert frame.width/frame.height==width/height
        x,y=i%2*width,i//2*(height+caption)
        sheet.paste(frame.resize((width,height),Image.Resampling.LANCZOS),(x,y+caption))
        draw.text((x+8,y+3),path.stem,fill='white',font=font)
        rows.append(dict(path=str(path),sha256=hashlib.sha256(path.read_bytes()).hexdigest()))
    output.parent.mkdir(parents=True,exist_ok=True);sheet.save(output,quality=95)
    output.with_suffix('.sources.json').write_text(json.dumps(dict(
        screenshot_sources=rows,operation='Whole-frame uniform resize and captions only',
        image=str(output),visual_review='Not inferred by this script'),indent=2),encoding='utf8')
    print(output)


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('client');p.add_argument('output')
    p.add_argument('--ids',nargs='+',required=True);p.add_argument('--stages',nargs='+',required=True)
    a=p.parse_args();review(a.client,a.output,a.ids,a.stages)
