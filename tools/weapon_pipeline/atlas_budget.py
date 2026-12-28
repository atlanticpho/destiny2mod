"""Pack cropped material charts into one 2K page, preserving aspect and gutters."""
import math


def layout(records, limit=2048, gutter=4, allow_downscale=True):
    if not records or limit < 32: raise ValueError('Invalid atlas budget')
    def pack(scale):
        free=[(0,0,limit,limit)];placed={}
        ordered=sorted(records,key=lambda r:(-max(r['size']),-math.prod(r['size']),r['key']))
        for r in ordered:
            w,h=[max(1,math.ceil(v*scale)) for v in r['size']];pw,ph=w+2*gutter,h+2*gutter
            fits=[(min(fw-pw,fh-ph),max(fw-pw,fh-ph),y,x) for x,y,fw,fh in free if fw>=pw and fh>=ph]
            if not fits:return None
            _,_,y,x=min(fits);placed[r['key']]=[x+gutter,y+gutter,w,h]
            split=[]
            for fx,fy,fw,fh in free:
                if x>=fx+fw or x+pw<=fx or y>=fy+fh or y+ph<=fy:split.append((fx,fy,fw,fh));continue
                if x>fx:split.append((fx,fy,x-fx,fh))
                if x+pw<fx+fw:split.append((x+pw,fy,fx+fw-x-pw,fh))
                if y>fy:split.append((fx,fy,fw,y-fy))
                if y+ph<fy+fh:split.append((fx,y+ph,fw,fy+fh-y-ph))
            free=[a for i,a in enumerate(split) if not any(i!=j and a!=b and a[0]>=b[0] and a[1]>=b[1] and a[0]+a[2]<=b[0]+b[2] and a[1]+a[3]<=b[1]+b[3] for j,b in enumerate(split))]
            free=list(dict.fromkeys(free))
        return placed
    lo,hi=0.,1.;best=pack(hi)
    if best is None:
        if not allow_downscale:raise ValueError('Native texel density exceeds atlas extent')
        for _ in range(24):
            mid=(lo+hi)/2;attempt=pack(mid)
            if attempt is None:hi=mid
            else:lo=mid;best=attempt
        if best is None:raise ValueError('Too many charts for atlas budget')
    for r in records:r['rect']=best[r['key']]
    return limit,limit


def native_layout(records, maximum=8192, gutter=4):
    """Keep each source crop at 1:1. Atlas size is not source resolution.

    A full 2K chart plus gutter cannot fit a 2K atlas. Grow the container,
    then trim unused rows/columns; never call an enlarged low-res bake 2K.
    """
    # These cells contain no primary-pass coverage in any channel. Their own
    # source UV transforms remain per chart, so every separate pass can share
    # one neutral cell without sharing material textures or source semantics.
    packed=[];empty=[]
    for record in records:
        if record.get('surface_kind')=='separate_forward' and record['size']==[8,8]:empty.append(record)
        else:packed.append(record)
    if empty:packed.append(empty[0])
    for limit in range(2048,maximum+1,256):
        try:layout(packed,limit,gutter,allow_downscale=False)
        except ValueError:continue
        if empty:
            for record in empty[1:]:record['rect']=empty[0]['rect'].copy()
        assert all(r['rect'][2:]==r['size'] for r in records)
        extent=lambda axis:math.ceil(max(r['rect'][axis]+r['rect'][axis+2]+gutter for r in records)/256)*256
        return extent(0),extent(1)
    raise ValueError('Native charts require multiple pages; refusing downsampling')
