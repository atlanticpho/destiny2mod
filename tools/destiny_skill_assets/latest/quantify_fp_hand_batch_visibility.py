"""Quantify the frozen real schema2 hand batch, without another client run.

Solid-geometry grid/ray diagnostics, not GPU or texture/visibility acceptance.
Uses the pre-palmar-fix three-part geometry of the actual51PNG receipt.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
from pathlib import Path
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent)]
import numpy as np
from PIL import Image, ImageDraw, ImageFont
import check_fp_hand_client_receipt as check
from audit_skill_held_grips import mesh
from review_weighted_knife_batch import blocked


def near_clip(tris,near):
    result=[]
    for tri in tris:
        poly=[];a=tri[-1];inside=a[2]<=-near
        for b in tri:
            b_inside=b[2]<=-near
            if inside!=b_inside:
                t=(-near-a[2])/(b[2]-a[2]);poly.append(a+(b-a)*t)
            if b_inside:poly.append(b)
            a,inside=b,b_inside
        if len(poly)>=3:
            result.extend([[poly[0],poly[i],poly[i+1]] for i in range(1,len(poly)-1)])
    return np.asarray(result).reshape(-1,3,3)


def raster(tris,projection,near,width=160,height=90):
    depth=np.full((height,width),np.inf)
    for tri in near_clip(tris,near):
        homogeneous=np.c_[tri,np.ones(3)]@projection.T
        screen=(homogeneous[:,:2]/homogeneous[:,3:4]*[1,-1]+1)*[width/2,height/2]
        lo=np.maximum(np.floor(screen.min(0)).astype(int),0)
        hi=np.minimum(np.ceil(screen.max(0)).astype(int),[width-1,height-1])
        if np.any(lo>hi):continue
        a,b,c=screen
        denominator=(b[1]-c[1])*(a[0]-c[0])+(c[0]-b[0])*(a[1]-c[1])
        if abs(denominator)<1e-12:continue
        xx,yy=np.meshgrid(np.arange(lo[0],hi[0]+1)+.5,np.arange(lo[1],hi[1]+1)+.5)
        u=((b[1]-c[1])*(xx-c[0])+(c[0]-b[0])*(yy-c[1]))/denominator
        v=((c[1]-a[1])*(xx-c[0])+(a[0]-c[0])*(yy-c[1]))/denominator
        w=1-u-v
        mask=(u>=0)&(v>=0)&(w>=0)
        inv_depth=u/(-tri[0,2])+v/(-tri[1,2])+w/(-tri[2,2])
        value=np.divide(1,inv_depth,out=np.full(inv_depth.shape,np.inf),where=(inv_depth>0)&mask)
        target=depth[lo[1]:hi[1]+1,lo[0]:hi[0]+1]
        np.minimum(target,value,out=target)
    return depth


def projected_mask(points,projection,near):
    clip=np.c_[points,np.ones(len(points))]@projection.T
    ndc=clip[:,:2]/np.where(abs(clip[:,3:4])>1e-12,clip[:,3:4],1)
    return (points[:,2]<=-near)&(abs(ndc[:,0])<=1)&(abs(ndc[:,1])<=1)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--receipt',type=Path,required=True)
    parser.add_argument('--out',type=Path,required=True)
    args=parser.parse_args(); args.out.mkdir(parents=True,exist_ok=True)
    receipt=check.read(args.receipt);rows=[];images=[]
    armor={check.read(p)['texture']:(p,check.read(p)) for p in (check.ASSETS/'armor_models').glob('*/*/gauntlets.json')}
    bindings=check.expected_bindings(check.read(check.ASSETS/'guardian_skill_meshes.json'))
    mesh_cache={}
    colors=np.array([[251,113,133],[249,115,22],[253,224,71],[125,211,252],[56,189,248],[52,211,153]],dtype=np.uint8)
    examples=[]
    for capture in receipt['captures']:
        if capture['item']['view']!='fp':continue
        projection=check.matrix(capture['arms'][0]['projection'])
        near=float((projection[2,3]+projection[3,3])/(projection[2,2]+projection[3,2]))
        parts=[];names=[];near_cuts=[]
        for arm in capture['arms']:
            variants,_=check.rendered_geometry(arm,armor)
            # Skin toggle is not captured. Base is the directly evidenced
            # surface; possible sleeves are recorded by the main checker.
            _,segments,_=variants[0]
            for name,tris in zip(('upper','forearm','hand'),segments):
                parts.append(tris);names.append(('left' if arm['left'] else 'right')+'_'+name)
                hx=near/projection[0,0];hy=near/projection[1,1]
                near_cuts.append(check.near_crossings(tris,near,hx,hy))
        depths=np.array([raster(tris,projection,near) for tris in parts])
        visible=np.isfinite(depths); winner=np.argmin(depths,axis=0); any_visible=visible.any(0)
        screen_parts=[]
        for i,name in enumerate(names):
            front=any_visible&(winner==i)
            screen_parts.append(dict(part=name,solid_projected_coverage_fraction=float(visible[i].mean()),
                nearest_arm_coverage_fraction=float(front.mean()),
                central_half_screen_nearest_arm_fraction=float(front[22:68,40:120].mean()),
                visible_near_cut_triangles=near_cuts[i]))
        row=dict(case_index=capture['caseIndex'],phase=capture['phase'],clip=capture['item']['clip'],category=capture['item']['category'],
            source_clock=capture['normalizedTime'],actual_image=check.fingerprint(check.screenshot_path(capture['png'],args.receipt)),
            solid_arm_union_viewport_fraction=float(any_visible.mean()),part_checks=screen_parts,prop_samples=[])
        clipped_parts=[near_clip(tris,near) for tris in parts]
        for draw in capture['draws']:
            key=draw['view'],draw['clip'],int(draw['hash']),draw['hand'].lower()
            binding=bindings[key]; path=check.resource(binding['mesh'])
            if path not in mesh_cache:mesh_cache[path]=mesh(path)
            positions,faces,_=mesh_cache[path]
            if path.stem=='hunter_knife_current':
                selected=np.flatnonzero(positions[faces].mean(1)[:,1]<-.14)
                sample=np.concatenate([positions[np.unique(faces[selected])],positions[faces[selected]].mean(1)])
                selection='same original knife diagnostic triangle centroid meshY<-.14 (not native part semantics)'
            else:
                sample=np.concatenate([positions,positions[faces].mean(1)])
                sample=sample[::max(1,int(np.ceil(len(sample)/3000)))]
                selection='original same-mesh vertices+triangle centroids, deterministic subsample<=3000'
            camera=check.transform(sample,check.matrix(draw['modelView']))
            viewport=projected_mask(camera,projection,near)
            per_part=[];combined=np.zeros(len(sample),dtype=bool)
            for name,tris in zip(names,clipped_parts):
                hidden=blocked(camera,tris) if len(tris) else np.zeros(len(sample),dtype=bool)
                combined|=hidden
                per_part.append(dict(part=name,blocked_all_sample_count=int(hidden.sum()),
                    blocked_front_and_viewport_sample_count=int((hidden&viewport).sum())))
            row['prop_samples'].append(dict(mesh=check.fingerprint(path),hand=draw['hand'].lower(),sample_selection=selection,
                total_samples=len(sample),front_and_viewport_samples=int(viewport.sum()),
                blocked_by_any_arm_all_samples=int(combined.sum()),blocked_by_any_arm_front_and_viewport_samples=int((combined&viewport).sum()),
                front_and_viewport_unblocked_samples=int((viewport&~combined).sum()),per_part_blocking=per_part))
        rows.append(row)
        if capture['caseIndex'] in (1,4,13,16):
            visual=np.zeros((90,160,3),dtype=np.uint8)+20
            for i in range(len(parts)):visual[any_visible&(winner==i)]=colors[i]
            with Image.open(check.screenshot_path(capture['png'],args.receipt)) as actual:
                actual=actual.convert('RGB');actual.thumbnail((480,270))
                pair=Image.new('RGB',(960,320),'#161a22');pair.paste(actual,((480-actual.width)//2,0))
            pair.paste(Image.fromarray(visual).resize((480,270),Image.Resampling.NEAREST),(480,0))
            draw=ImageDraw.Draw(pair);font=ImageFont.truetype('C:/Windows/Fonts/consola.ttf',14)
            draw.text((8,278),f"Actual case{capture['caseIndex']} phase{capture['phase']} | {capture['item']['category']} | solid arm viewport {any_visible.mean():.1%}",font=font,fill='white')
            draw.text((488,278),'solid nearest arms: L upper/forearm/hand pink/orange/yellow; R lightblue/blue/green',font=font,fill='white')
            examples.append((capture['caseIndex'],capture['phase'],pair))
    for case in sorted({i for i,_,_ in examples}):
        group=sorted([(p,img) for i,p,img in examples if i==case])
        sheet=Image.new('RGB',(960,320*len(group)),'#161a22')
        for i,(_,img) in enumerate(group):sheet.paste(img,(0,i*320))
        path=args.out/f'actual-case{case:02}-part-coverage.png';sheet.save(path);images.append(check.fingerprint(path))
    result=dict(schema=1,actual_receipt=check.fingerprint(args.receipt),tool=check.fingerprint(_project_path(Path(__file__))),
        geometry_reconstruction_tool=check.fingerprint(_project_path(Path(check.__file__))),grid=[160,90],actual_cases=rows,comparison_images=images,
        binding_state='This frozen51PNG batch used identity target-hand geometry bind G; future geometry-only palmar correction is not applied to these calculations.',
        visual_pass=False,camera_pass=None,full_skill_acceptance=False,
        scope='Frozen actual51PNG screenshot/matrix analysis only. No camera, width, source rotation or source offset candidates tested.',
        limitations=['Solid geometry is a diagnostic upper bound; no texture alpha/material/raster draw-order proof.',
            'Near-clipped triangle ray obstruction and160x90 nearest-depth raster are mathematical diagnostics, not GPU output.',
            'Mesh blade partition by original meshY is explicitly geometric, not native semantic part ownership.',
            'Skin sleeve toggles are not witnessed; main receipt checker reports conditional sleeve near cuts separately.',
            'Real screenshots remain the visual evidence; attachment point closure alone does not mean anatomy or contact is correct.'])
    (args.out/'part_visibility_quantification.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(actual_FP_captures=len(rows),images=len(images),out=str(args.out.resolve()))))


if __name__=='__main__':main()
