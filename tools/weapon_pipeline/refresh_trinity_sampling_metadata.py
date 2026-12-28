"""Refresh only validated Trinity 54/55 sampling proof and obsolete sampling gaps.

Never recompiles a material, changes an object graph, or installs a model/profile.
The standalone report must match the exact current production/input hashes.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,copy,hashlib
from source_motion import read,write,sha
from source_trinity_gear import gpu_acceptance

ROOT=_project_path(Path(__file__)).resolve().parents[2]
DEFAULT=_project_path(Path('E:/A1/weapons/workbench/814876685/runs/latest_20261007_814876685'))
GAP='Original ANISO4 sampling descriptors preserved; quantified cropped-footprint D3D/GL filtering difference remains; full texture sweep not passed'

def refresh(root,out):
    root=_project_path(Path(root));out=_project_path(Path(out));out.mkdir(parents=True,exist_ok=True)
    runtime=read(_project_path(root/'converted/source_lens_runtime.json'));assets=read(_project_path(root/'converted/source_lens_assets.json'))
    approvals={}
    for variant in (54,55):
        layer=next(l for l in runtime['layers']if l.get('gear_variant')==variant)
        surface=next(s for s in assets['surfaces']if s['material']==layer['material'])
        cube=next(i['resource']for i in surface['inputs']if i['stage']=='Pixel'and i['slot']==26)
        acceptance=gpu_acceptance(_project_path(root/'source/lens_effects/materials'),layer,assets['shared_root'],layer['source_gear_constants'],cube)
        assert acceptance['all_original_texture_pixels_passed']is True,acceptance['validation_errors']
        approvals[variant]=acceptance
    report=read(_project_path(root/'direct_export_report.json'))
    slug='weapon_814876685';relative=_project_path(Path(f'assets/destiny2_gunpack/native/{slug}_lens.json'))
    protected=[_project_path(root/'converted/first_person/native'/f'{slug}_lens.json'),_project_path(ROOT/'src/main/resources'/relative),
        _project_path(root/'resourcepack'/relative),_project_path(Path(report['resource_folder']))/relative,
        _project_path(ROOT/f'src/main/resources/assets/destiny2_gunpack/geo_models/gun/{slug}_geo.json'),
        *list((_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/animations')).glob(slug+'*.json'))]
    protected={str(p):sha(p.read_bytes())for p in protected if p.exists()}
    changes=[]
    def patch(node,counts):
        if isinstance(node,dict):
            if node.get('variant')in approvals and 'gpu_acceptance'in node:
                node['gpu_acceptance']=copy.deepcopy(approvals[node['variant']]);counts['proofs']+=1
            for key,value in node.items():
                if key=='gaps'and isinstance(value,list):
                    keep=[v for v in value if not(isinstance(v,dict)and v.get('material')in('80CFA916','80CFA91B')and v.get('reason')==GAP)]
                    counts['removed_obsolete_sampling_gaps']+=len(value)-len(keep);node[key]=keep
                else:patch(value,counts)
        elif isinstance(node,list):
            for value in node:patch(value,counts)
    paths=[_project_path(root/'converted/source_lens_runtime.json'),_project_path(root/'direct_export_report.json'),_project_path(root/'converted/source_weapon_package.json')]
    for path in paths:
        if not path.exists():continue
        before=path.read_bytes();document=read(path);counts=dict(proofs=0,removed_obsolete_sampling_gaps=0)
        patch(document,counts);assert counts['proofs']==2,(path,counts)
        backup=out/'before'/f'{hashlib.sha256(str(path).encode()).hexdigest()[:12]}-{path.name}'
        if not backup.exists():backup.parent.mkdir(parents=True,exist_ok=True);backup.write_bytes(before)
        write(path,document);changes.append(dict(path=str(path),before_sha256=sha(before),after_sha256=sha(path.read_bytes()),**counts))
    assert all(sha(_project_path(Path(path)).read_bytes())==value for path,value in protected.items())
    result=dict(status='passed',scope=__doc__,changes=changes,protected=protected,
        production_shader_sha256=approvals[54]['validated_contract']['production_shader_sha256'],
        gpu_report_sha256=approvals[54]['report_sha256'])
    write(out/'metadata-refresh.json',result);print(result['status'],[(x['proofs'],x['removed_obsolete_sampling_gaps'])for x in changes])

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--root',type=Path,default=DEFAULT)
    p.add_argument('--out',type=Path,default=_project_path(ROOT/'build/trinity-sampling-20261008/metadata-refresh'));a=p.parse_args();refresh(a.root,a.out)
