"""Read-only frame sampling of the user's 2026-09-13 motion references."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import cv2, json
from PIL import Image, ImageDraw
R=_project_path(Path(__file__)).resolve().parents[1];out=_project_path(R/'art/motion_reference/hunter_20260913');out.mkdir(parents=True,exist_ok=True)
video=_project_path(Path('C:/Users/Administrator/Videos/Captures/Destiny 2 2026-09-13 15-51-57.mp4'))
windows={'triple_jump':(2,8,2),'gambler_forward':(17.7,19.5,8),'gambler_left':(52.7,55.3,6),'gambler_back':(92.8,95.2,6),'gambler_right':(152.7,155.2,6),'skip_grenade':(229,232.8,4),'marksman_left':(344.7,346.4,8),'marksman_forward':(375.7,377.4,8),'marksman_right':(410.7,413.2,6),'marksman_back':(471.7,474.3,6),'blink_third':(929,934.3,4),'blink_first':(954.7,956.5,6),'arc_staff_demo':(987,1003.3,2)}
def sheet(path,name,start,end,fps,crop=True):
    cap=cv2.VideoCapture(str(path));times=[start+i/fps for i in range(int((end-start)*fps)+1)]
    w,h=360,300 if crop else 203; canvas=Image.new('RGB',(w*5,(h+23)*((len(times)+4)//5)),(20,24,28));draw=ImageDraw.Draw(canvas)
    for i,t in enumerate(times):
        cap.set(cv2.CAP_PROP_POS_MSEC,t*1000);ok,frame=cap.read()
        if not ok:continue
        im=Image.fromarray(cv2.cvtColor(frame,cv2.COLOR_BGR2RGB));iw,ih=im.size
        if crop:im=im.crop((int(iw*.22),int(ih*.18),int(iw*.70),int(ih*.95)))
        im.thumbnail((w,h));x=(i%5)*w;y=(i//5)*(h+23);canvas.paste(im,(x+(w-im.width)//2,y));draw.text((x+8,y+h),f'{t:.3f}s',fill='white')
    cap.release();canvas.save(out/(name+'.jpg'),quality=88);print(name,flush=True)
if __name__ == '__main__':
    import sys
    windows.update({'marksman_left':(345.65,347.15,10),'marksman_forward':(376,378,8),
        'marksman_back':(473.25,475,8),'marksman_right':(411.5,413.5,8),
        'gambler_right':(154.65,156.25,10),'blink_first':(955.75,957,10),
        'arc_staff_cast_detail':(988.65,990.15,10),'arc_staff_sweep_detail':(992.1,993.7,10),
        'arc_staff_guard_detail':(994.25,996.25,8),'arc_staff_slam_detail':(1000.55,1002,10)})
    for name,(start,end,fps) in windows.items():
        if len(sys.argv)>1 and name not in sys.argv[1:]:continue
        sheet(video,name,start,end,fps,crop=name not in ('triple_jump','skip_grenade','blink_first','arc_staff_demo'))
    second=next(video.parent.glob('*16-44-25.mp4'))
    if len(sys.argv)==1:sheet(second,'vfx_reference',0,38,0.5,False)
    (out/'timings.json').write_text(json.dumps({'video':str(video),'segments':windows,'vfx':str(second)},ensure_ascii=False,indent=2),encoding='utf-8')
