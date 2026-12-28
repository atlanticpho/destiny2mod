"""Inspect the flat-sky fixture captures, never source artwork or production pixels."""
import argparse
import json
from statistics import median
from pathlib import Path
from PIL import Image


def check(report):
    data=json.loads(report.read_bytes())
    widgets=json.loads((Path(__file__).resolve().parents[2]/
        'src/main/resources/assets/destiny2mod/sanctuary/native_widgets.json').read_bytes())
    props=widgets['properties']
    height=next(t for t in widgets['transitions']['layouts']['rank_height']['events']['08CE970D']
                if t['node']==5722)['keys'][-1]['target']
    homes=[r for r in data['captures'] if r['label'].endswith('-home')]
    assert {r['vendor'] for r in homes}==set(widgets['headers'])
    def close(a,b):
        # Quantization at the intermediate framebuffer blends.
        return max(abs(i-j) for i,j in zip(a,b))<=2

    rows={}
    for capture in homes:
        vendor=capture['vendor']
        h=widgets['headers'][vendor]
        ranked='background_source' in h
        with Image.open(capture['file']) as img:
            im=img.convert('RGB')
        assert im.width*9==im.height*16, 'requires the 16:9 smoke fixture'
        left=round(im.width-im.height*props['5711']['520'])
        bottom=round(height*im.height)
        # Probe the unobstructed strip before the first control, on either
        # side of 5732. These checks are specific to the flat test world.
        x=left+round((im.height*props['5733']['529/2/0'])/2)
        sky=im.getpixel((left-1,bottom))
        body=im.getpixel((x,bottom+2))
        actual=im.getpixel((x,bottom-3))
        alpha=props['5727']['517'] if ranked else 0
        expected=[round(c*(1-alpha)+255*alpha*t) for c,t in zip(body,h.get('tint',[0]*3))]
        line=im.getpixel((x,bottom-1))
        line_alpha=props['5732']['517'] if ranked else 0
        line_expected=[round(c*(1-line_alpha)+255*line_alpha) for c in actual]
        transmission=1
        for layer in ('9','14','20','25'):
            transmission*=1-props[layer]['517']
        rows[vendor]=dict(body=body,header=actual,expected=expected,divider=line,
            body_matches=close(body,[round(c*transmission) for c in sky]),
            tint_matches=close(actual,expected),divider_matches=close(line,line_expected),
            edge_matches=close(im.getpixel((left,bottom+2)),body))
        if ranked:
            def px(node,prop):
                # Normalize authored integral 1080p distances before scaling.
                # Python doubles otherwise turn 73.5 into 73.499998888.
                return round(props[str(node)][prop]*1080)*im.height/1080
            cy=px(5733,'1537')/2
            middle=round(left+px(5733,'529/2/0')+px(5747,'529/2/0')+px(5777,'520')/2)
            # Each source perimeter is a white, one-reference-pixel edge.
            frame=[]
            for direction in (-1,1):
                edge=int(cy+direction*px(5777,'521')/2+0.5)
                frame.append(any(im.getpixel((middle,j))==(255,255,255) for j in range(edge-1,edge+1)))
            rows[vendor]['perimeter_matches']=all(frame)
            # The strip below the ring is blank at its left corner. A single
            # bad texture-atlas fetch used to draw a horizontal streak here.
            tile=round(px(5729,'520'))
            def strip(j):
                start=left+round(px(5754,'1536'))
                return tuple(median(im.getpixel((i,j))[channel] for i in range(start,start+tile)) for channel in range(3))
            rows[vendor]['ring_matches']=all(close(strip(j),actual)
                for node in (5756,5758)
                for j in range(round(cy+px(node,'521')/2)-1,round(cy+px(node,'521')/2)+1))
            # Use a full repeat near either end of the same blank strip.
            # The left-to-right gradient must affect the tile but not its base.
            def pattern(start):
                return [im.getpixel((i,j))[0]-actual[0] for i in range(start,start+tile)
                        for j in range(bottom-tile-1,bottom-1)]
            weak=pattern(left+tile)
            strong=pattern(left+round(px(5747,'1536')))
            rows[vendor]['pattern_peak']=[max(weak),max(strong)]
            # More than half of each row and column is transparent. A single
            # repeating stripe implies an out-of-range atlas fetch.
            clear=all(median(strong[j::tile])==0 and median(strong[j*tile:(j+1)*tile])==0 for j in range(tile))
            rows[vendor]['pattern_matches']=clear and median(strong)==0 and max(strong)>max(weak)>0
            orb_x=left+px(5733,'529/2/0')+px(5747,'529/2/0')+px(5747,'1536')-px(5795,'529/2/2')-px(5795,'520')/2
            orb_y=cy-px(5747,'1537')/2+px(5795,'529/2/1')+px(5795,'521')/2
            # Sample the face away from the central dark line and border.
            def face(image):
                return image.getpixel((round(orb_x-px(5795,'520')/4),round(orb_y)))
            rgb=face(im)
            rows[vendor]['empty_face']=rgb
            rows[vendor]['empty_engrams_matches']=all(u>v for u,v in zip(rgb,actual))
            if vendor=='hawthorne':
                pending=next(c for c in data['captures'] if c['label']=='23-hawthorne-pending-fixture')
                with Image.open(pending['file']) as pic:
                    red,green,blue=face(pic.convert('RGB'))
                rows[vendor]['pending_face']=[red,green,blue]
                rows[vendor]['distorted_engrams_matches']=red>max(blue,green) and (red,green,blue)!=rgb
    previews={}
    for r in data['captures']:
        if r['label'] not in ('17-ikora-categories','21-ikora-void-categories'):continue
        with Image.open(r['file']) as img:
            im=img.convert('RGB')
        y=im.height//2
        # Both margins lie outside the preview catalogue.
        previews[r['label']]=all(close(im.getpixel((x,y)),im.getpixel((im.width-1-x,y)))
                                 for x in range(im.width//12))
    passed=all(all(v for k,v in row.items() if k.endswith('_matches')) for row in rows.values())
    return dict(run=data['run_id'],headers=rows,preview_margins=previews,
                sample_checks_passed=passed and len(previews)==2 and all(previews.values()),
                scope='Flat sky, panel boundary, faction tint, divider, perimeter, ring edges, masked repeats, engram faces and mirrored margins only. No visual signoff.')


if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('report',type=Path)
    args=parser.parse_args()
    result=check(args.report)
    print(json.dumps(result,indent=2))
    raise SystemExit(0 if result['sample_checks_passed'] else 1)
