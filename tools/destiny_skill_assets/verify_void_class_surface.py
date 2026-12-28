"""Check a Void side-camera run and a class run, including actual per-pass framebuffer changes."""
import argparse
import json
from pathlib import Path
import re
from PIL import Image, ImageChops

def client(path):
    log=path.read_text('utf-8',errors='replace')
    assert '/ERROR]' not in log and 'BUILD SUCCESSFUL' in log and '[VoidFx] GL errors=0' in log
    assert 'ok=false' not in log
    out=Path(re.search(r'\[VoidFx\] PASS output=([^\r\n]+)',log)[1])
    return log,out

def measured(out,sequence,work):
    observations=[]
    for before in out.glob(f'layers-*/layer_surface_{sequence}_{work}_*_before_frame_*.png'):
        after=before.with_name(before.name.replace('_before_', '_after_'))
        with Image.open(before) as a, Image.open(after) as b:
            assert a.size==b.size
            rgb=ImageChops.difference(a.convert('RGB'),b.convert('RGB'))
            r,g,b=rgb.split()
            hist=ImageChops.lighter(ImageChops.lighter(r,g),b).histogram()
            observations.append(dict(frame=int(before.stem.split('_')[-1]),changed=sum(hist[1:]),
                                     over_three=sum(hist[4:]),peak=max(i for i,n in enumerate(hist) if n)))
    assert observations and any(s['over_three'] for s in observations),(sequence,work,observations)
    return max(observations,key=lambda o:o['over_three'])

def non_silent(folder,seq,work):
    files=list(folder.glob(f'{seq}-{work}-*.pcm'))
    assert files and any(any(f.read_bytes()) for f in files),(seq,work)

def check(side,classes):
    combat,world=client(side)
    phases=re.findall(r'phase_work=1139822081 seq=(\w+) work=(\d+) ',combat)
    assert sorted(phases)==[('80c3dd33','4'),('80c3dd43','5'),('80c3dd74','2')]
    for seq,work in phases:non_silent(world,seq,work)
    layers={f'{seq}/{work}':measured(world,seq,work)
            for seq,first in [('80c3e1da',25),('80d91dd8',11)] for work in range(first,first+3)}
    print(json.dumps(layers,indent=2))
    log,out=client(classes)
    for inv,seq,work in [(2816982784,'80c32287',20),(2816982785,'80c3227b',20),
                         (2722641740,'80c33171',29),(2722641741,'80c32faf',29),
                         (2209081649,'80c32c70',0),(2209081648,'80c32bee',0)]:
        assert re.search(rf'\[VoidFx\] (class|rift)={inv} paid=true .*ok=true',log)
        assert log.count(f'class_work={inv} {seq}/{work}/start ')==1
        if work==0:
            assert f'class_work={inv} 80c32b1d/19/start ' in log
            assert f'class_work={inv} {seq}/0/companion_stop ' in log
        non_silent(out,seq,work)
        assert len(list(out.glob(f'{inv}-tick-*.png')))>=3
    non_silent(out,'80c32b1d',19)
    print('6 surface works with RGB changes, 6 class casts, 7 class and 3 Snare audio works with PCM')

if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('side',type=Path)
    parser.add_argument('classes',type=Path)
    args=parser.parse_args()
    check(args.side,args.classes)
