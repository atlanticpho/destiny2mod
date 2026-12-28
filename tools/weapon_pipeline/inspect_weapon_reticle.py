"""Inspect one weapon's authored reticle links and input-dependent geometry.

Consumes hud_program_links output; never assigns a sprint resource by shape.
The PNG is a geometry inspection at explicit sample inputs, not game capture.
"""
import argparse
import math
from pathlib import Path

from hud_mc_reticles import select_source
from hud_primitives import parameters
from source_motion import read, write


def primitive_inputs(program, row):
    indices = {row[k] for k in ('opacity_expression', 'thickness_expression', 'rotation_degrees_expression')}
    for key in ('origin', 'start', 'end', 'previous', 'following', 'half_extent'):
        if row.get(key): indices.update(row[key]['expression_indices'])
    return sorted({v['hash'] for n in indices for v in program['expressions'][n]['inputs']})


def inspect(report):
    selected = {}
    for name in ('hud_state', 'hud_state_ironsights'):
        link, evidence = select_source(report, name)
        selected[name] = dict(link=link, selection=evidence)
    programs = []
    for p in report['graphics_programs']:
        if p.get('primitive_bindings', {}).get('status') != 'decoded':
            raise ValueError('Undecoded primitive bindings: ' + p['tag'])
        rows = []
        for row in p['primitive_bindings']['primitives']:
            opacity = p['expressions'][row['opacity_expression']]['expression']
            rows.append(dict(offset=row['offset'], kind=row['kind'],
                input_hashes=primitive_inputs(p, row), opacity=opacity,
                constant_zero_opacity=opacity['op']=='constant' and opacity['value'][0]==0,
                image_container=None if row['image_container']==0xffffffff else f"{row['image_container']:08X}"))
        programs.append(dict(tag=p['tag'], source_sha256=p['source_sha256'], primitives=rows))
    return dict(inventory_hash=report['inventory_hash'], pattern=report['pattern'],
        content_group=report.get('content_group'), content_selection=report.get('content_selection'),
        source_links=report['program_overrides'], selected_by_mc_adapter=selected,
        programs=programs, sprint_resource=None, sprint_binding_verified=False,
        latest_native_selection_verified=False, minecraft_resources_modified=False,
        note='Named fields and content references are source evidence. Property matching is the existing MC adapter, not a live native state trace.')


def preview(program, path):
    from PIL import Image, ImageDraw, ImageFont
    # A finite input sweep shows geometry dependence. These are not assigned
    # idle/sprint states or an estimate of Destiny's actual gameplay inputs.
    all_inputs={v['hash'] for e in program['expressions'] for v in e['inputs']}
    samples=[]
    for bloom in (0.0, 0.05):
        inputs={key:0.0 for key in all_inputs}
        inputs.update(C29096C3=bloom, C4255DF6=0.0, FF6BAFA5=0.0)
        samples.append(dict(inputs=inputs, geometry=parameters(program, inputs, viewport_extent=720)))
    scale=3; ss=3; width=900; height=330
    image=Image.new('RGB',(width*ss,height*ss),'#151c26');draw=ImageDraw.Draw(image)
    font=ImageFont.truetype('C:/Windows/Fonts/msyh.ttc',17*ss)
    small=ImageFont.truetype('C:/Windows/Fonts/msyh.ttc',13*ss)
    def text(x,y,s,f=font):draw.text((x*ss,y*ss),s,font=f,fill='#bdcde0')
    text(24,16,program['tag']+'  源图形输入对比 · 放大 3 倍')
    for panel,sample in enumerate(samples):
        cx=225+panel*450;cy=160
        text(panel*450+32,55,'bloom = '+str(sample['inputs']['C29096C3']))
        for row in sample['geometry']:
            opacity=max(0,min(1,row['opacity']))
            if opacity<=0 or row['thickness']<=0:continue
            if row['image_container']!=0xffffffff:raise ValueError('Preview needs textured primitive rendering')
            color=tuple(round(b+(255-b)*opacity) for b in (21,28,38))
            for n in range(max(1,row['symmetry_raw'])):
                angle=math.radians(row['rotation_degrees']+n*360/max(1,row['symmetry_raw']))
                for mx in range(2 if row['mirror_x'] else 1):
                    for my in range(2 if row['mirror_y'] else 1):
                        def point(v):
                            x,y=v[0]*(-1 if mx else 1),v[1]*(-1 if my else 1)
                            x,y=x*math.cos(angle)-y*math.sin(angle),x*math.sin(angle)+y*math.cos(angle)
                            return ((cx+scale*(x+row['origin'][0]))*ss,(cy+scale*(y+row['origin'][1]))*ss)
                        if row['kind']=='line_segment':
                            draw.line([point(row['start']),point(row['end'])],fill=color,width=max(1,round(row['thickness']*scale*ss)))
                        else:
                            rx,ry=row['expanded_half_extent'];ix=max(0,rx-row['thickness']);iy=max(0,ry-row['thickness'])
                            for k in range(64):
                                a,z=k*math.pi/32,(k+1)*math.pi/32
                                draw.polygon([point([rx*math.cos(a),ry*math.sin(a)]),point([rx*math.cos(z),ry*math.sin(z)]),
                                    point([ix*math.cos(z),iy*math.sin(z)]),point([ix*math.cos(a),iy*math.sin(a)])],fill=color)
        text(panel*450+32,258,'同一资源的输入采样；不是奔跑状态截图',small)
    text(24,300,'autoaim = 0，其他输入 = 0；720 参考高度。未模拟外层可见性切换。',small)
    image.resize((width,height),Image.Resampling.LANCZOS).save(path)
    return samples


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('report',type=Path);parser.add_argument('--inventory',type=int,required=True)
    parser.add_argument('--output',type=Path,required=True);parser.add_argument('--preview',action='store_true')
    args=parser.parse_args();doc=read(args.report)
    reports=[r for r in doc.get('items',[doc]) if r['inventory_hash']==args.inventory]
    if len(reports)!=1:raise ValueError('Expected one inventory record')
    report=reports[0];result=inspect(report);args.output.mkdir(parents=True,exist_ok=True)
    if args.preview:
        link=result['selected_by_mc_adapter']['hud_state']['link']
        if not link:raise ValueError('Hip selection unresolved')
        program=next(p for p in report['graphics_programs'] if p['tag']==link['program'])
        result['explicit_input_samples']=preview(program,args.output/'hip_input_comparison.png')
    write(args.output/'weapon_reticle_trace.json',result)
    print(dict(inventory=args.inventory,programs=[p['tag'] for p in result['programs']],output=str(args.output),sprint_resource=None))
