"""Join only the newly proven owner198 particle delta; no effects are run."""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import write_solar_recursive_emitter_manifest as emitters
import sys

FULL=base.EV/'solar_grenade_full_source_closure_run1'


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh actual dynamic particle closure receipt required')
    a.out.mkdir(parents=True)
    original_path=FULL/'recursive_particle_CPU_decode_run9/report.json';delta_path=FULL/'dynamic_particle_CPU_decode_run1/report.json'
    original=base.read(original_path);delta=base.read(delta_path)
    merged=dict(original);merged['programs']=dict(original['programs'])
    for tag,row in delta['programs'].items():
        if tag in merged['programs']and merged['programs'][tag]!=row:raise ValueError('Original CPU identity changed')
        merged['programs'][tag]=row
    merged['rows']=original['rows']+delta['rows'];merged['particle_count']=len(merged['rows'])
    merged['unique_programs']=len(merged['programs']);merged['decoded_programs']=sum(r['decoded']for r in merged['programs'].values())
    if len({r['particle']for r in merged['rows']})!=len(merged['rows']):raise ValueError('Duplicate actual particle declaration')
    merged.update(tool=base.ref(__file__),source_contracts=[base.ref(original_path),base.ref(delta_path)],
        source_queue=base.ref(FULL/'recursive_dependency_queue_run21/report.json'))
    base.save(a.out/'merged_CPU_inventory.json',merged)
    previous_argv=sys.argv;sys.argv=['static-emitter-manifest','--cpu',str(a.out/'merged_CPU_inventory.json'),'--out',str(a.out/'emitter_manifest106.json')]
    try:emitters.main()
    finally:sys.argv=previous_argv
    shader_reports={k:base.ref(FULL/v/'report.json')for k,v in {
        'GPU_Compute':'dynamic_particle_compute_source_run1','raster':'dynamic_particle_raster_source_run1',
        'CPU_source_text':'dynamic_particle_CPU_source_run1'}.items()}
    if base.read(shader_reports['GPU_Compute']['path'])['converted']!=3 or base.read(shader_reports['raster']['path'])['converted']!=2:
        raise ValueError('Every new original GPU stage must have source conversion')
    bits_path=Path('E:/A2/solar_grenade_dynamic_particle_material_bits_20261014_run1/original_material_static_bits.json');bits=base.read(bits_path)
    if len(bits)!=5 or any(row['external_vector4_container']is not None for row in bits):
        raise ValueError('New native external vector4 resources require recursive closure')
    old=base.read(FULL/'runtime_source_manifest_run5/manifest.json');textures={r['tag']:r for r in old['original_native_texture_payloads']}
    texture_dependencies=[]
    material=base.read(Path('E:/A2/solar_grenade_dynamic_particle_raster_20261014_run1/materials/materials.json'))
    for stage,row in material[0]['stages'].items():
        for texture in row['textures']:
            if texture['tag']not in textures:raise ValueError('New actual native texture needs locked payload extraction')
            actual=textures[texture['tag']]
            if actual['native_payload']['sha256']!=texture['native_mips']['source_sha256']:
                raise ValueError('Owned reused native texture payload differs')
            texture_dependencies.append(dict(stage=stage,slot=texture['slot'],tag=texture['tag'],srgb=texture['srgb'],
                native_payload=actual['native_payload'],native_header=actual['source_header'],native_mip_count=actual['native_mip_count']))
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),
        actual_dynamic_selection=base.ref(base.EV/'solar_dynamic_particle_source_run1/report.json'),
        graph=base.ref(FULL/'recursive_owned_work_run23/report.json'),dependencies=base.ref(FULL/'recursive_dependency_queue_run21/report.json'),
        graph_declared_particles=106,CPU_unique_programs=105,CPU_decoded=merged['decoded_programs'],
        delta_particles=['80C33ED4','80C310B6'],delta_CPU=['80C33ED1','80C310A9'],
        merged_CPU_inventory=base.ref(a.out/'merged_CPU_inventory.json'),emitter_manifest=base.ref(a.out/'emitter_manifest106.json'),
        source_freezes=[base.ref(Path('E:/A2')/folder/name)for folder,name in [
            ('solar_grenade_dynamic_particles_20261014_run1','source_freeze_tags.json'),
            ('solar_grenade_dynamic_particle_dependencies_20261014_run1','source_freeze_tags.json'),
            ('solar_grenade_dynamic_particle_compute_20261014_run1','source_freeze_compute.json'),
            ('solar_grenade_dynamic_particle_raster_20261014_run1','source_freeze_materials.json'),
            ('solar_grenade_dynamic_particle_material_bits_20261014_run1','receipt.json')]],
        shader_source_contracts=shader_reports,original_material_bits=base.ref(bits_path),external_vector4_containers=0,
        reused_original_texture_payloads=texture_dependencies,
        counts=dict(all_GPU_materials=198,all_GPU_stages=328,raster_materials=130,raster_stages=260,Compute_materials=68),
        prior_rejected_generations=[base.ref(FULL/'recursive_owned_work_run22/generation_failure.json'),
            base.ref(FULL/'recursive_dependency_queue_run20/generation_failure.json')],
        remaining=['Actual Work4 18FC410/18FCF50 creation and3867B0/3870C0 per-record allocation integration',
            'Original birth/update/prepare GPU dispatch, raster/MRT/light/screen all-owned frame collection',
            'Original material presence/slot and real scene/camera bridge providers',
            'Source floating environment, whole-skill admission and eventual whole-skill acceptance'],
        source_only=True,formulas_evaluated=False,Java_compiled=False,shader_compiled=False,native_executed=False,
        VM_run=False,GL_run=False,MC_run=False,registered=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(particles=106,CPU=105,new_GPU_stages=5,new_textures=0,source_only=True))


if __name__=='__main__':main()
