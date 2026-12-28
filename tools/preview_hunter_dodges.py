"""Render the authored BB dodge keys at real time for review, without launching the game."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,json,numpy as np,cv2,subprocess
from PIL import Image,ImageDraw,ImageFont
from preview_guardian_rig import frame,prepare_animation

ROOT=_project_path(Path(__file__)).resolve().parents[1]
project=json.loads((_project_path(ROOT/'art/guardian_animations/guardian_hunter_reference_20260913.bbmodel')).read_text())
parser=argparse.ArgumentParser(description=__doc__)
parser.add_argument('--output',type=Path,default=_project_path(ROOT/'art/guardian_animations/preview/hunter_20260914'))
args=parser.parse_args()
out=args.output
out.mkdir(parents=True,exist_ok=True)
raw=out/'hunter_dodges_raw.mp4';target=out/'hunter_dodges.mp4'
font=ImageFont.truetype('C:/Windows/Fonts/msyh.ttc',19)
small=ImageFont.truetype('C:/Windows/Fonts/msyh.ttc',14)
direction=np.array([.65,.35,-.8]);direction/=np.linalg.norm(direction)
right=np.cross([0,1,0],direction);right/=np.linalg.norm(right);up=np.cross(direction,right)
names=[k+'_dodge_'+d for k in ('marksman','gambler') for d in ('forward','back','left','right')]
labels=[k+' · BB '+d for k in ('射手闪身','赌徒闪身') for d in ('前','后','左','右')]
anims={a['name']:a for a in project['animations']}
compiled={name:prepare_animation(anims[name]) for name in names}
writer=cv2.VideoWriter(str(raw),cv2.VideoWriter_fourcc(*'mp4v'),60,(1280,768))
assert writer.isOpened()
for f in range(99):
    t=f/60*20
    im=Image.new('RGB',(1280,768),(25,29,38));draw=ImageDraw.Draw(im)
    draw.text((24,12),'猎人动作 · 离线骨架预览 · 原速（并非游戏画面）',font=font,fill='#edf2f8')
    draw.text((976,15),f'{min(t/20,1.2):.3f} 秒   右臂橙 / 左臂蓝',font=small,fill='#a3b1c1')
    for n,name in enumerate(names):
        col=n%4;row=n//4;ox=col*320+160;oy=row*355+345
        def point(v):return (ox+float(v@right)*7,oy-float(v@up)*7)
        draw.text((col*320+24,row*355+58),labels[n],font=font,fill='#edf2f8')
        for axis in ([8,0,0],[0,0,-8]):draw.line([point(np.zeros(3)),point(np.array(axis))],fill='#68ba94',width=2)
        for verts,color in sorted(frame(project,anims[name],min(t,anims[name]['length']*20),facing=True,prepared=compiled[name]),key=lambda p:float(np.mean(p[0],axis=0)@direction)):
            normal=np.cross(verts[1]-verts[0],verts[2]-verts[0]);normal/=max(np.linalg.norm(normal),1e-6)
            shade=.6+.4*abs(float(normal@direction))
            draw.polygon([point(v) for v in verts],fill=tuple(int(c*shade) for c in color),outline=(35,40,48))
    writer.write(cv2.cvtColor(np.asarray(im),cv2.COLOR_RGB2BGR))
writer.release()
subprocess.run(['C:/Users/Administrator/.codebuddy/tools/ffmpeg/ffmpeg.exe','-v','error','-y','-stream_loop','2','-i',str(raw),'-c:v','libx264','-pix_fmt','yuv420p','-crf','20','-movflags','+faststart',str(target)],check=True)
print(target)
