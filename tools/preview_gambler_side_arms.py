"""Two-panel side-dodge review at original and quarter speed; no game launch."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,json,subprocess,cv2,numpy as np
from PIL import Image,ImageDraw,ImageFont
from preview_guardian_rig import frame,prepare_animation

ROOT=_project_path(Path(__file__)).resolve().parents[1]
project=json.loads((_project_path(ROOT/'art/guardian_animations/guardian_hunter_reference_20260913.bbmodel')).read_text())
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--output',type=Path,default=_project_path(ROOT/'art/guardian_animations/preview/hunter_20260914'))
args=parser.parse_args()
out=args.output
out.mkdir(parents=True,exist_ok=True)
raw=out/'gambler_side_arms_raw.mp4';target=out/'gambler_side_arms.mp4'
anims=[next(a for a in project['animations'] if a['name']=='gambler_dodge_'+s) for s in ('left','right')]
compiled=[prepare_animation(a) for a in anims]
direction=np.array([.22,.18,-1.]);direction/=np.linalg.norm(direction)
right=np.cross([0,1,0],direction);right/=np.linalg.norm(right);up=np.cross(direction,right)
font=ImageFont.truetype('C:/Windows/Fonts/msyh.ttc',24)
small=ImageFont.truetype('C:/Windows/Fonts/msyh.ttc',19)

def render(t,speed):
    image=Image.new('RGB',(1280,720),(25,29,38));draw=ImageDraw.Draw(image)
    draw.text((30,20),'赌徒侧闪 · 用户手动关键帧与左右镜像',font=font,fill='#edf2f8')
    draw.text((30,61),f'BB 文件方向 · 离线预览   {speed}   {t/20:.3f} 秒   leftArm 蓝 / rightArm 橙',font=small,fill='#b9c5d5')
    for i,anim in enumerate(anims):
        ox=i*640+320;oy=570
        def point(v):return (ox+float(v@right)*10,oy-float(v@up)*10)
        draw.text((i*640+50,120),'BB 左：用户手动 K 帧' if i==0 else 'BB 右：左动作的 X 轴镜像',font=small,fill='#edf2f8')
        for z in (-12,-6,0,6,12):
            draw.line([point(np.array([-24,0,z])),point(np.array([24,0,z]))],fill='#35404d',width=1)
        for x in (-18,-9,0,9,18):
            draw.line([point(np.array([x,0,-12])),point(np.array([x,0,12]))],fill='#35404d',width=1)
        for verts,color in sorted(frame(project,anim,t,facing=True,prepared=compiled[i]),key=lambda f:float(np.mean(f[0],axis=0)@direction)):
            normal=np.cross(verts[1]-verts[0],verts[2]-verts[0]);normal/=max(np.linalg.norm(normal),1e-6)
            shade=.6+.4*abs(float(normal@direction))
            draw.polygon([point(v) for v in verts],fill=tuple(int(c*shade) for c in color),outline=(35,40,48))
    return image

writer=cv2.VideoWriter(str(raw),cv2.VideoWriter_fourcc(*'mp4v'),60,(1280,720));assert writer.isOpened()
for rate,label in [(1.,'原速'),(.25,'四分之一速度')]:
    for f in range(round(1.5/rate*60)):
        t=min(24.,f/60*20*rate)
        writer.write(cv2.cvtColor(np.asarray(render(t,label)),cv2.COLOR_RGB2BGR))
writer.release()
render(35/3,'四分之一速度').save(out/'gambler_side_arms.png')
subprocess.run(['C:/Users/Administrator/.codebuddy/tools/ffmpeg/ffmpeg.exe','-v','error','-y','-i',str(raw),'-c:v','libx264','-pix_fmt','yuv420p','-crf','20','-movflags','+faststart',str(target)],check=True)
print(target)
