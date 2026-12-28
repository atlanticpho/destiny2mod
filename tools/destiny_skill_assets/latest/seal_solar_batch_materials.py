"""Append a manifest to the completed 19-material stage after final-copy failure.

Does not alter material output, rerun extraction/GL/MC, or replace previous tool
snapshots. The corrected exporter can reproduce all output in a fresh directory.
"""
from pathlib import Path
import importlib.util
import json
import os

ROOT=Path(__file__).resolve().parents[3]
spec=importlib.util.spec_from_file_location('solar_export',ROOT/'tools/destiny_skill_assets/latest/export_solar_batch_materials.py')
m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
OUT=m.EV/'solar_batch_materials_run1'


def main():
    if (OUT/'manifest.json').exists():raise ValueError('Already sealed')
    rows=[m.read(p) for p in sorted((OUT/'materials').glob('*/material.json'))]
    if len(rows)!=19 or sum(s.get('gpu_compile',False) for r in rows for s in r['stages'].values())!=38:
        raise ValueError('Expected completed 38-stage material outputs')
    m.save(OUT/'final_copy_failure.json',dict(phase='after all material output, before program source copy',
        error='local texture source variable shadowed dataset source Path; first program copy failed with WinError3',
        original_tool_snapshot=m.ref(OUT/'tools/export_solar_batch_materials.py'),
        corrected_exporter=m.ref(ROOT/'tools/destiny_skill_assets/latest/export_solar_batch_materials.py'),
        production_modified=False,gl_rerun=False))
    m.copy(ROOT/'tools/destiny_skill_assets/latest/export_solar_batch_materials.py',OUT/'tools/export_solar_batch_materials_corrected.py')
    m.copy(__file__,OUT/'tools/seal_solar_batch_materials.py')
    programs=m.read(m.SOURCE/'input_inspection.json')['programs']
    for p in programs:
        tag=p['tag'];m.copy(m.SOURCE/'extraction_batch_run1/direct_inputs/raw'/(tag+'.bin'),OUT/'programs'/tag/'source.bin')
        if p['decoded']:m.copy(m.SOURCE/'decoded_programs'/(tag+'.json'),OUT/'programs'/tag/'decoded.json')
    m.save(OUT/'programs/index.json',programs)
    textures={t['tag']:t for r in rows for s in r['stages'].values() for t in s['texture_inputs']}
    m.save(OUT/'texture_index.json',dict(source_freeze=m.ref(OUT/'source/short_extraction/source_freeze_materials.json'),
        textures=list(textures.values()),original_mips=sum(len(t['mips']) for t in textures.values()),generated_mips=0))
    receipt=dict(schema=1,source_version=m.read(m.SOURCE/'owned_inventory.json')['source_version'],
        source_inventory=m.ref(m.SOURCE/'owned_inventory.json'),materials=19,particles=26,programs=24,decoded_programs=22,
        translated_stages=38,compiled_stages=38,original_unique_textures=len(textures),original_mips=sum(len(t['mips']) for t in textures.values()),
        generated_mips=0,actual_compile_count=sum(not s.get('compile_reused_from') for r in rows for s in r['stages'].values()),
        reused_byte_identical_compile_count=sum(bool(s.get('compile_reused_from')) for r in rows for s in r['stages'].values()),
        failures=[],final_copy_failure_retained=m.ref(OUT/'final_copy_failure.json'),
        known_cpu_decode_failures=[dict(tag=p['tag'],error=p.get('decode_error')) for p in programs if not p['decoded']],
        validation_scope='Full native raster operation syntax compiled; reused only byte-identical earlier stage results. No D3D numeric equivalence, emitted GPU ABI, original sequencer, compositor or visual acceptance.',
        production_modified=False,mc_run=False,full_native_effect=False,complete_solar_element=False)
    m.save(OUT/'batch_receipt.json',receipt)
    m.save(OUT/'index.json',dict(materials=[dict(material=r['material'],particle_ids=r['particle_ids'],profile='materials/'+r['material']+'/material.json',
        stages={k:dict(translated=s['translated'],compiled=s['gpu_compile']) for k,s in r['stages'].items()},blockers=r['blockers']) for r in rows],receipt=m.ref(OUT/'batch_receipt.json')))
    m.text(OUT/'README.md','''# Solar Hammer/Maul exact source material staging

19 material VS/PS pairs: all 38 source register-operation stages translated and syntax compiled. 19 source textures retain 171 original mips, none generated. Every shader keeps native cbuffer, source texture/sampler pairing, alpha/blend and all output targets. Scalar SV IDs/swizzles and GLSL type adaptation are mechanical; D3D `round` uses `roundEven`. The output requires explicit live host/scene/native attribute inputs; no artificial emitter, recolored distortion, white-light or zero-depth substitute is installed.

Reproduce in a NEW directory using `export_solar_batch_materials.py --out <new> --gpu-compile`. Default source stage is solar_source_layers_run1; default short frozen material/mip extraction is E:/A2/solar_native_mips_20261013_run1. For the whole-element dataset supply `--source-stage solar_element_sources_run1 --short-source E:/A2/solar_element_materials_20261013_run2`. Only raster IDs in direct_particle_inputs.json are selected; Compute materials use their own exporter.

The first completed run encountered a source-variable shadowing error only when copying CPU program sources after all 38 material outputs. Existing translated/compiled files were retained, and this sealer appended missing CPU source copies, indices and manifest without repeating GL/MC. Original failing tool snapshot, error receipt and corrected exporter are all preserved. Earlier preflight1 missing-moderngl import and preflight2 GLSL mechanical-type issues remain separately under solar_batch_materials_preflight1/2; preflight3 succeeded. Byte-identical prior stages were reused by SHA; only changed nearest-even VS source was recompiled. No production file or user model/BB was modified.

22 decoded CPU programs are original source expressions, not prepared GPU attributes. Their converted source functions for the wider element are in solar_element_cpu_programs_run2, with 41 undecoded current programs listed separately. This stage is not complete native Hammer, Maul or Solar visual acceptance.
''')
    files=[]
    for folder,dirs,names in os.walk(m.wp(OUT)):
        for name in names:
            p=Path(folder)/name;r=m.ref(p)
            files.append(dict(file=os.path.relpath(str(p),m.wp(OUT)).replace('\\','/'),bytes=r['bytes'],sha256=r['sha256']))
    m.save(OUT/'manifest.json',dict(schema=1,files=sorted(files,key=lambda r:r['file']),production_modified=False))
    print(json.dumps(dict(materials=19,translated_stages=38,compiled_stages=38,original_mips=171,
        manifest_sha256=m.ref(OUT/'manifest.json')['sha256'],mc_run=False)))


if __name__=='__main__':main()
