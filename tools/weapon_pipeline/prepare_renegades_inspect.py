"""Measure physical body meshes and fit their FIXED item frame in inspection.

The GUI fit is separate from the 38-pixels/metre weapon conversion. ADS-only
planes are not weapon dimensions. Keep their original mesh resources intact.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json
from pathlib import Path
import numpy as np

ROOT=_project_path(Path(__file__)).resolve().parents[2]
ASSETS=_project_path(ROOT/'src/main/resources/assets')
PACK=ASSETS/'destiny2_gunpack'
IDS='3146657388 3146657389 3984776322 1419158093 2819552809 3210792817 1863583117 2873508409 71057630 4062069077 954563454 1685137410 3049715579 4284533075'.split()
def read(path):return json.loads(path.read_text(encoding='utf8'))
def sha(path):return hashlib.sha256(path.read_bytes()).hexdigest()
def main():
    target=ASSETS/'destiny2mod/inspect_views.json';views=read(target);rows=[]
    backup=_project_path(ROOT/'build/renegades-full-motion-20261018/inspect-views-before-fit.json')
    if not backup.exists():backup.write_bytes(target.read_bytes())
    for key in IDS:
        name='weapon_'+key;geo=PACK/f'geo_models/gun/{name}_geo.json'
        rig=_project_path(Path('E:/A1/weapons/renegades_20261018'))/key/'converted/current_runtime/rig.json'
        assert read(rig)['units_per_metre']==38
        bones=read(geo)['minecraft:geometry'][0]['bones'];by_name={b['name']:b for b in bones}
        body=[];excluded=[]
        for bone in bones:
            mesh=bone.get('poly_mesh')
            if not mesh:continue
            if not bone.get('source_part_flags',1)&1:
                excluded.append(bone['name']);continue
            # All these current weapons are converted into object-space bind
            # positions; refuse a future non-neutral hierarchy instead of lying.
            node=bone
            while node:
                assert not any(node.get('rotation',[])),node['name']
                node=by_name.get(node.get('parent'))
            used=sorted({corner[0] for face in mesh['polys'] for corner in face})
            body.extend(np.asarray(mesh['positions'])[used].tolist())
        points=np.asarray(body,dtype=float);lo=points.min(0);hi=points.max(0)
        display=read(PACK/f'display/guns/{name}_display.json')
        assert display['transform']['scale']['thirdperson']==[1,1,1]
        assert display['transform']['scale']['fixed']==[1,1,1]
        physical=(hi-lo)/16
        # GunItemRenderer: centre item -> translate(.5,2,.5) -> flip XY ->
        # inverse FIXED locator -> Bedrock root(0,1.5,0) -> vertex /16.
        fixed=by_name.get('fixed')
        if fixed:
            assert fixed.get('rotation')==[0,90,0]
            center=np.asarray(fixed['pivot']);relative=(points-center)/16
            fitted=np.stack([relative[:,2],relative[:,1],relative[:,0]],axis=1)
        else:
            # Praxic has no FIXED locator. Its mesh root cancels the item offset.
            fitted=points/16*np.array([-1,1,1])
        energy=PACK/f'native/{name}_energy.json'
        energy_length=None
        if key=='3049715579':
            p=read(energy);a=np.asarray(p['anchor'])/16;w=p['width']/2
            energy_length=p['length']
            blade=np.array([[a[0]+sx*w,a[1]+dy,a[2]+sz*w]
                for sx in (-1,1) for sz in (-1,1) for dy in (0,p['length'])])
            fitted=np.concatenate([fitted,blade*np.array([-1,1,1])])
            lo=np.minimum(lo,blade.min(0)*16);hi=np.maximum(hi,blade.max(0)*16)
        bounds=np.concatenate([fitted.min(0),fitted.max(0)]).tolist()
        profile=views.setdefault('destiny2_gunpack:'+name,{})
        profile['fitBounds']=bounds
        if key=='3049715579':profile['roll']=-70
        rows.append(dict(weapon=name,model_sha256=sha(geo),rig=str(rig),rig_sha256=sha(rig),source_units_per_metre=38,
            runtime_pixels_per_block=16,held_scale=1,body_size_blocks=physical.tolist(),
            complete_size_blocks=((hi-lo)/16).tolist(),energy_blade_length_blocks=energy_length,
            excluded_ads_only_meshes=excluded,fit_bounds=bounds,
            fit_frame='centred FIXED item frame before inspection yaw/tilt/roll'))
    target.write_text(json.dumps(views,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    report=_project_path(ROOT/'build/renegades-scale-38-20261018/weapon-scale-inspection-audit.json')
    report.write_text(json.dumps(dict(weapons=rows,views_sha256=sha(target),
        physical_scale_changed=False,visual_validation='pending actual client'),ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    for row in rows:print(row['weapon'],row['body_size_blocks'],row['complete_size_blocks'])
if __name__=='__main__':main()
