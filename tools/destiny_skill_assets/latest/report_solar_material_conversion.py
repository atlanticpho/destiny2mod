"""Seal aggregate, non-acceptance evidence for full Solar material conversion."""
from pathlib import Path
import argparse
import collections
import importlib.util
import json
import os

ROOT=Path(__file__).resolve().parents[3]
spec=importlib.util.spec_from_file_location('solar_export',ROOT/'tools/destiny_skill_assets/latest/export_solar_batch_materials.py')
m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,default=m.EV/'solar_element_materials_report_run1')
    args=ap.parse_args();out=args.out.resolve()
    if out.exists():raise ValueError('Preserve prior report evidence')
    out.mkdir(parents=True)
    base=m.EV/'solar_element_materials_run1';patch=m.EV/'solar_element_materials_repairs_run1';cpu=m.EV/'solar_element_cpu_programs_run2'
    direct=m.read(m.EV/'solar_element_sources_run1/direct_particle_inputs.json')
    index=m.read(base/'index.json');receipt=m.read(base/'batch_receipt.json');repair=m.read(patch/'batch_receipt.json');programs=m.read(cpu/'batch_receipt.json')
    overlays={(r['material'],r['stage']):r for r in repair['repaired_stages']}
    cpubyid={r['tag']:r for r in programs['programs']}
    records=[]
    for x in index['materials']:
        tag=x['material'];profile=m.read(base/x['profile']);stages={}
        for s,st in profile['stages'].items():
            override=overlays.get((tag,s))
            stages[s]=dict(syntax_compiled=override['shader_compiled'] if override else st['gpu_compile'],
                translated_function=override['translated_function'] if override else st.get('translated_function'),
                stage_wrapper=override['stage_wrapper'] if override else st.get('stage_wrapper'),
                source_dxbc=st['original_dxbc'],source_shader_id=st['shader_id'],numeric_equivalence_verified=False,
                correction_profile=m.ref(patch/'materials'/tag/(s+'_repair.json')) if override else None)
        bound_particles=[]
        for p in direct['particles']:
            if p['raster_material']!=tag:continue
            program=cpubyid[p['program']]
            bound_particles.append(dict(particle=p['particle'],program=p['program'],decoded=program['decoded'],
                cpu_expression_converted=program['converted'],gpu_attribute_mapping_verified=False,
                unknown_opcode_failure=program.get('failure'),particle_source=p['source']))
        records.append(dict(material=tag,profile=m.ref(base/x['profile']),particles=bound_particles,stages=stages,
            pixel_external_texture_slots=profile['external_pixel_texture_slots'],native_outputs=profile['native_outputs'],
            blend_index=profile['original_render_states']['blend_index'],
            full_original_mip_input_count=sum(len(t['mips']) for s in profile['stages'].values() for t in s['texture_inputs']),
            source_buffer_load_view_candidates=[dict(stage=s,**load) for s,st in profile['stages'].items() for load in st.get('abi',{}).get('texture_loads',[]) if 'linear element buffer' in load['interpretation']],
            runtime_abi_bound=False,native_sequencer_bound=False,production_admitted=False,mc_visual_verified=False))
    summary=dict(schema=1,source_version=receipt['source_version'],source_dataset='item-owned Solar wrappers; does not include separate prop-only complement unless explicitly listed by root',
        material_count=receipt['materials'],particle_count=receipt['particles'],cpu_program_count=receipt['programs'],
        translated_and_syntax_compiled_stages=sum(s['syntax_compiled'] for r in records for s in r['stages'].values()),
        source_unique_textures=receipt['original_unique_textures'],source_original_mips=receipt['original_mips'],generated_mips=0,
        cpu_decoded=sum(p['decoded'] for p in programs['programs']),cpu_converted=sum(p['converted'] for p in programs['programs']),
        cpu_unknown_opcode_count=sum(not p['decoded'] for p in programs['programs']),
        materials_requiring_external_pixel_textures=sum(bool(r['pixel_external_texture_slots']) for r in records),
        native_multi_target_materials=sum(len(r['native_outputs']['targets'])>1 for r in records),
        material_blend_indices=dict(collections.Counter(str(r['blend_index']) for r in records)),
        material_buffer_load_view_candidates=sum(bool(r['source_buffer_load_view_candidates']) for r in records),
        numeric_equivalence_current_original_d3d=False,original_emission_and_gpu_attributes_bound=False,
        new_production_source_layers=0,mc_run=False,complete_solar_element=False,
        evidence=dict(base_receipt=m.ref(base/'batch_receipt.json'),base_manifest=m.ref(base/'manifest.json'),
            repair_receipt=m.ref(patch/'batch_receipt.json'),repair_overlay=m.ref(patch/'overlay_index.json'),
            cpu_receipt=m.ref(cpu/'batch_receipt.json'),short_source_freeze=m.ref(Path('E:/A2/solar_element_materials_20261013_run2/source_freeze_materials.json'))))
    m.save(out/'summary.json',summary);m.save(out/'effective_material_index.json',records)
    m.copy(__file__,out/'report_solar_material_conversion.py')
    m.text(out/'README.md','''# Whole-element Solar material staging, not acceptance

The source dataset is root's item-owned inventory: 296 particle declarations, 265 CPU programs and 238 raster materials. The separate 26 prop-owned Hammer/Maul particle dataset has its own sealed stage and is not silently counted twice or assumed covered here.

`solar_element_materials_run1` preserves original 75 textures / 612 mip PNGs and translates every VS/PS stage. 471 stages compiled initially. `solar_element_materials_repairs_run1` separately fixes only five failed mechanical translations and keeps the originals: vector shift output cast, and exact positive-infinity constant bit patterns. Together 476 source stages compile. This proves syntax, not native numeric equivalence. Four PS stages retain infinity; D3D saturate(NaN) vs GLSL clamp(NaN) remains unverified. The full original cbuffers/TFX/static values, sampler pairs, source render states, native alpha and every MRT output remain in material profiles. No missing input receives an invented zero or white value. Native scalar texture Load addressing exposed as samplerBuffer is an explicit candidate view requiring original DXBC declaration confirmation before runtime admission.

`solar_element_cpu_programs_run2` converts and syntax-compiles 224 decoded CPU expression programs; 41 unknown-opcode programs remain explicit failures. These functions are not original GPU birth/update/prepare output, and their banks are not raster vertex attributes. Each ABI keeps required bank/channel/host-scalar/transform inputs explicit; defaults write only native bank6. The compiler's unused indexed_random helper constant was corrected after run2; none of the 224 actual ASTs uses indexed_random, so existing active source expressions are unaffected. Current-original SIMD equivalence has not been claimed.

No Java, production resources, MC/Gradle process, accepted FP animation, BB, model or original research output was changed. Shader and CPU syntax conversion totals must not be presented as original-effect, whole-Solar, first-person, multiplayer or visual acceptance. Root's continuation owns further GPU streams, MC event adaptation, composition and visual verification. Reproduce with export_solar_batch_materials.py using --source-stage and --short-source; the root-source dataset does not require the earlier input_inspection layout. Use only a fresh output directory.
''')
    files=[]
    for folder,dirs,names in os.walk(m.wp(out)):
        for name in names:
            p=Path(folder)/name;r=m.ref(p);files.append(dict(file=os.path.relpath(str(p),m.wp(out)).replace('\\','/'),bytes=r['bytes'],sha256=r['sha256']))
    m.save(out/'manifest.json',dict(files=sorted(files,key=lambda r:r['file']),production_modified=False))
    print(json.dumps(summary,ensure_ascii=False))


if __name__=='__main__':main()
