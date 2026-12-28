"""Decode EVERY video frame in the requested action ranges (no fps resampling)."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import cv2,json
from PIL import Image,ImageDraw

ROOT=_project_path(Path(__file__)).resolve().parents[1]
VIDEO=_project_path(Path('C:/Users/Administrator/Videos/Captures/Destiny 2 2026-09-13 15-51-57.mp4'))
OUT=_project_path(ROOT/'art/motion_reference/hunter_20260913/fullframes')
WINDOWS={'gambler_forward':(17.9,19.6),'gambler_left':(54,55.6),
 'gambler_back':(93.65,95.15),'gambler_right':(154.65,156.4),
 'marksman_left':(345.65,347.25),'marksman_forward':(376.15,377.7),
 'marksman_right':(412.15,413.7),'marksman_back':(473.3,474.9),
 'triple_jump':(1.8,8.2),'skip_grenade':(229,233),
 'blink_third':(929,934.5),'blink_first':(955.5,957.3),
 'arc_staff':(987,1003.5)}

def extract(name,start,end):
    folder=OUT/name;folder.mkdir(parents=True,exist_ok=True)
    cap=cv2.VideoCapture(str(VIDEO))
    # Seek earlier, then decode sequentially through both boundaries, retaining
    # the decoder's timestamps (the capture is variable-frame-rate).
    cap.set(cv2.CAP_PROP_POS_MSEC,max(0,start-.3)*1000)
    records=[];tiles=[];page=0
    def save_sheet():
        nonlocal page
        canvas=Image.new('RGB',(1920,4*390),(20,24,28));draw=ImageDraw.Draw(canvas)
        for j,(im,record) in enumerate(tiles):
            x=j%4*480;y=j//4*390
            if name in ('triple_jump','blink_first','skip_grenade'):
                im.thumbnail((480,360))
            else:
                iw,ih=im.size;im=im.crop((iw*.22,ih*.18,iw*.70,ih*.95));im.thumbnail((480,360))
            canvas.paste(im,(x+(480-im.width)//2,y))
            draw.text((x+8,y+363),f"#{record['sequence']:03} | {record['time_seconds']:.4f}s",fill='white')
        canvas.save(folder/f'sheet_{page:03}.jpg',quality=91);page+=1;tiles.clear()
    while True:
        ok,frame=cap.read()
        if not ok:break
        timestamp=cap.get(cv2.CAP_PROP_POS_MSEC)/1000
        if timestamp<start:continue
        if timestamp>end:break
        record={'sequence':len(records),'decoder_frame':int(cap.get(cv2.CAP_PROP_POS_FRAMES))-1,
                'time_seconds':timestamp,'file':f'frame_{len(records):04}.jpg'}
        im=Image.fromarray(cv2.cvtColor(frame,cv2.COLOR_BGR2RGB));im.save(folder/record['file'],quality=94)
        records.append(record);tiles.append((im,record))
        if len(tiles)==16:save_sheet()
    if tiles:save_sheet()
    cap.release()
    assert records and all(a['time_seconds']<b['time_seconds'] for a,b in zip(records,records[1:]))
    (folder/'frames.json').write_text(json.dumps({'source':str(VIDEO),'range':[start,end],
        'policy':'every decoded frame; original timestamps; no resampling','frames':records},indent=2),encoding='utf-8')
    print(f'{name}: {len(records)} frames, {page} sheets',flush=True)

if __name__=='__main__':
    import sys
    for name,(a,b) in WINDOWS.items():
        if len(sys.argv)==1 or name in sys.argv[1:]:extract(name,a,b)
