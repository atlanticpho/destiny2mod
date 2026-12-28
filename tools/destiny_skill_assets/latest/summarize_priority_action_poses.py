"""One batch pose sheet for MC phase assignment, not native event validation."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path.insert(0,str(_project_path(ROOT/'build/weapon-tools/python')))
import numpy as np
from PIL import Image,ImageDraw,ImageFont


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--index',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    a.out.mkdir(parents=True,exist_ok=False)
    entries=sorted(json.loads(a.index.read_bytes())['clips'],key=lambda c:(c['skill'],c['name']))
    bones=json.loads((_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/player_structure.json')).read_bytes())['skeletons'][0]['bones']
    font=ImageFont.truetype('C:/Windows/Fonts/arial.ttf',14)
    pages=[]
    for page in range((len(entries)+23)//24):
        im=Image.new('RGB',(2000,1500),'#18212a');draw=ImageDraw.Draw(im)
        for cell,c in enumerate(entries[page*24:(page+1)*24]):
            x=(cell%4)*500;y=(cell//4)*250
            runtime=json.loads(_project_path(Path(c['runtime']['path'])).read_bytes())
            z=np.load(c['primary']['path']);poses=z['conditional_object_poses']
            draw.text((x+7,y+3),c['skill'],font=font,fill='white')
            draw.text((x+7,y+22),c['name'].removeprefix('native_245048_priority_action_')+f" | {runtime['length_ticks']} ticks",font=font,fill='#a9cbd9')
            for k,f in enumerate(np.linspace(0,len(poses)-1,5).astype(int)):
                p=poses[f,:,4:7];points=[(x+50+k*98+(float(v[1])*.85-float(v[0])*.5)*70,y+215-float(v[2])*85)for v in p]
                for b in bones:
                    if b['parent']>=0:draw.line((points[b['parent']],points[b['index']]),fill='#ffd482',width=2)
                for j in (1,9,10,13,15,16,18,19):
                    px,py=points[j];draw.ellipse((px-2,py-2,px+2,py+2),fill='#ed807b')
                draw.text((x+12+k*98,y+229),f'{k*25}%',font=font,fill='#b7ccd5')
            draw.rectangle((x,y,x+498,y+248),outline='#3b5666')
        path=a.out/f'poses_{page+1:02d}.png';im.save(path);pages.append(str(path.resolve()))
    print(json.dumps(dict(pages=pages,meaning='Source object-pose summary; MC selection aid only. No native phase/events asserted.')))


if __name__=='__main__':main()
