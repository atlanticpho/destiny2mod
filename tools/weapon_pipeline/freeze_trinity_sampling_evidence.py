"""Validate current production bytes against standalone Trinity GPU evidence.

Does not build, install profiles or mutate source resources. Rerun the full GPU
sweep after any included shader/source input changes, then rerun this receipt.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse,json,hashlib
from source_motion import read,write
from source_trinity_gear import gpu_acceptance
from native_glsl import load

ROOT=_project_path(Path(__file__)).resolve().parents[2]
RUN=_project_path(Path('E:/A1/weapons/workbench/814876685/runs/latest_20261007_814876685'))
EVIDENCE=_project_path(ROOT/'build/trinity-sampling-20261008')

def run(out):
    runtime=read(RUN/'converted/source_lens_runtime.json')
    assets=read(RUN/'converted/source_lens_assets.json')
    full=read(EVIDENCE/'full-ps-extended.json')
    diagnostic=read(EVIDENCE/'diagnostic.json')
    negative=read(EVIDENCE/'negative-control/full-ps.json')
    baseline=read(EVIDENCE/'baseline-isolated-full-ps-gpu.json')
    shader=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_trinity.fsh')
    expanded=load(shader)
    assert full['production_shader_sha256']==hashlib.sha256(expanded.encode()).hexdigest()
    start=expanded.index('vec4 trinityPlateSample(');end=expanded.index('\n}',start)+2
    control=expanded[:start]+'vec4 trinityPlateSample(sampler2D plate,vec2 uv){return texture(plate,uv);}' + expanded[end:]
    assert negative['production_shader_sha256']==hashlib.sha256(control.encode()).hexdigest()
    include=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_trinity_gear.glsl')
    assert diagnostic['production_include_sha256']==hashlib.sha256(include.read_bytes()).hexdigest()
    assert full['status']==diagnostic['status']=='passed'
    assert full['engineering_tolerance']==diagnostic['engineering_tolerance']==negative['engineering_tolerance']==.005
    assert negative['status']=='failed'and negative['legacy_aniso_negative_control']is True
    assert negative['maximum_normalized_error']==baseline['maximum_normalized_error']
    assert negative['source_pixel_sha256']==full['source_pixel_sha256']==baseline['source_pixel_sha256']
    assert diagnostic['nondegenerate_raw_lod_max_error']==0
    assert all(r['normalized_error']==0 for r in diagnostic['rows']if r['mode']in ('uv','derivatives','level0','level1','level2','level3','level4'))
    approvals={}
    for variant in (54,55):
        layer=next(l for l in runtime['layers']if l.get('gear_variant')==variant)
        surface=next(s for s in assets['surfaces']if s['material']==layer['material'])
        cube=next(i['resource']for i in surface['inputs']if i['stage']=='Pixel'and i['slot']==26)
        acceptance=gpu_acceptance(RUN/'source/lens_effects/materials',layer,assets['shared_root'],layer['source_gear_constants'],cube)
        assert acceptance['all_original_texture_pixels_passed']is True,acceptance['validation_errors']
        assert acceptance['prior_baseline']['all_original_texture_pixels_passed']is False
        approvals[str(variant)]=acceptance
    files=[include,shader,_project_path(ROOT/'tools/weapon_pipeline/source_trinity_gear.py'),_project_path(ROOT/'tools/weapon_pipeline/test_source_trinity_gear.py'),
        _project_path(ROOT/'tools/weapon_pipeline/check_trinity_sampling_gpu.py'),_project_path(ROOT/'tools/weapon_pipeline/check_trinity_gear_gpu.py'),
        _project_path(ROOT/'tools/weapon_pipeline/refresh_trinity_sampling_metadata.py'),_project_path(Path(__file__)),
        EVIDENCE/'full-ps-extended.json',EVIDENCE/'diagnostic.json',EVIDENCE/'negative-control/full-ps.json',EVIDENCE/'baseline-isolated-full-ps-gpu.json']
    receipt=dict(status='passed',scope=__doc__,production_shader_sha256=full['production_shader_sha256'],
        full_original_ps_cases=len(full['cases']),full_original_ps_max_normalized_error=full['maximum_normalized_error'],
        diagnostic_cases=len(diagnostic['rows']),production_first_sample_max_normalized_error=diagnostic['production_sample_max_normalized_error'],
        prior_baseline_max_normalized_error=baseline['maximum_normalized_error'],negative_control_max_normalized_error=negative['maximum_normalized_error'],
        threshold_unchanged=.005,original_anisotropy=4,original_mip_bias=-.5,original_mip_count=5,
        source_ps_unmodified=True,source_mip_bytes_preserved=True,source_sampler_descriptors_preserved=True,
        producer_evidence=approvals,unit_admission_regressions=8,
        file_sha256={str(p.relative_to(ROOT)).replace('\\','/'):hashlib.sha256(p.read_bytes()).hexdigest()for p in files},
        minecraft_runtime_verified=False,minecraft_profile_installed_by_subtask=False,complete_original_scene_claimed=False)
    write(out,receipt)
    print(json.dumps({k:receipt[k]for k in ('status','full_original_ps_cases','full_original_ps_max_normalized_error','diagnostic_cases','production_first_sample_max_normalized_error')}))

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,default=EVIDENCE/'freeze-receipt.json');a=p.parse_args();run(a.out)
