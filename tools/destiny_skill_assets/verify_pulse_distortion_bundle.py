"""Read-only original-asset and browser verification for the signed UV study."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import sqlite3
import math
import struct
from pathlib import Path

import verify_pulse_remaining_bundle as previous
import verify_pulse_layer_bundle as common

ROOT = _project_path(Path(__file__)).resolve().parents[2]
SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/html_distortion'
BASE = SOURCE / 'analysis/html_remaining'
sha = lambda data: hashlib.sha256(data).hexdigest()
read = common.read_json


def work8_material(assets, rows):
    record = next(m for m in read(SOURCE / 'analysis/remaining_materials/materials_audit.json')['materials'] if m['tag'] == '80FEA2EA')
    material = common.raw('80FEA2EA', rows)
    assert sha(material) == record['material_sha256']
    layer, actual = assets['layers'][-1], assets['materials']['work8']
    assert layer['textureSlots'] == [1, 2] and layer['textureSamplerSlots'] == [1, 1]
    refs = {common.u32(material, o): f'{common.u32(material, o + 4):08X}' for o in common.typed_array(material, 0x2D0, 8, 0x80807211)}
    assert refs == {1: '80C23B4F', 2: '80C23B4D'}
    native_ps = next(m for m in read(SOURCE / 'analysis/composite_bindings/native_ps_bindings.json')['materials'] if m['id'] == 'work8')
    for stage, off, literal, defaults in [('vs', 0x68, 0x78, 0x98), ('ps', 0x2E8, 0x2F8, 0x318)]:
        saved = record['stages'][stage]
        code = bytes(material[o] for o in common.typed_array(material, off, 1, 0x80800009))
        assert code.hex() == saved['code_hex']
        if stage == 'vs':
            decoded = previous.decode_tfx(code, previous.vector_array(material, literal))
            assert saved['native_execution']['passed'] and len(saved['native_execution']['cases']) == 3
        else:
            assert code.hex() == '4c0049213f03074720'
            decoded = [dict(offset=2, destination=dict(kind='sampler', encoded=33, stage=1, slot=1), source=dict(kind='sampler_table_entry', index=0)),
                       dict(offset=7, destination=dict(kind='texture', encoded=32, stage=1, slot=0), source=dict(kind='extern_resource', extern=3, index=7))]
            assert native_ps['correctedSourceAssignments'] == decoded
        assert decoded == saved['assignments'] == actual['bindings'][stage]
        assert previous.vector_array(material, defaults) == saved['shader_cb0_defaults'] == actual[stage]
        tag = layer[stage]
        offset = 0x48 if stage == 'vs' else 0x2C8
        assert common.u32(material, offset) == int(tag, 16)
        payload = common.package_reference(tag)
        original = common.raw(payload, rows)
        shader = assets['shaders']['work8_' + ('vertex' if stage == 'vs' else 'fragment')]
        assert (DEST / 'assets' / (tag + '.dxbc')).read_bytes() == original
        assert shader['dxbc_sha256'] == sha(original)
        assert shader['glsl_sha256'] == sha(shader['source'].encode('ascii'))
        assert (DEST / shader['path']).read_text(encoding='ascii') == shader['source']
    ps = record['stages']['ps']
    for sampler in ps['samplers']:
        assert common.package_reference(sampler['header']) == sampler['payload']
        payload = common.raw(sampler['payload'], rows)
        assert sha(payload) == sampler['payload_sha256'] and previous.sampler_desc(payload) == sampler['desc']
    assert layer['textureSamplerHeaders'] == [ps['samplers'][0]['header']] * 2
    assert assets['sourceSamplerDescs'][ps['samplers'][0]['header']] == ps['samplers'][0]
    return dict(native_vs_cases=3, original_material_cb_tfx=True, original_dxbc_and_glsl_verified=True, original_texture_sampler_slots=True)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--require-browser', action='store_true')
    args = parser.parse_args()
    manifest = read(DEST / 'asset_manifest.json')
    frozen = read(_project_path(BASE / 'asset_manifest.json'))
    assert sha((_project_path(BASE / 'pulse-preview.html')).read_bytes()) == manifest['baseline_html_sha256'] == 'f2e97d23d805e48f3e141b3104813f3e2befebbbb184fb3d1e42f8a91fdb322a'
    baseline_check = read(_project_path(BASE / 'bundle_check.json'))
    assert baseline_check['passed'] and baseline_check['browser']['verified']
    common.check_files(frozen['output_files'], BASE)
    common.check_files(manifest['source_files'], ROOT)
    common.check_files(manifest['output_files'], DEST)
    assert sha((_project_path(ROOT / manifest['tool']['path'])).read_bytes()) == manifest['tool']['sha256']
    rows = []
    for path in [SOURCE / 'analysis/html_repro/asset_manifest.json', SOURCE / 'analysis/html_layers/asset_manifest.json', _project_path(BASE / 'asset_manifest.json'), DEST / 'asset_manifest.json']:
        data = read(path)
        common.check_files(data['source_files'], ROOT)
        rows += common.records(data['source_files'])
    assets = common.assignment(DEST / 'assets.js', 'D2_PULSE_ASSETS')
    old = common.assignment(_project_path(BASE / 'assets.js'), 'D2_PULSE_ASSETS')
    assert assets['layers'][:-1] == old['layers'] and assets['layers'][-1]['id'] == 'work8'
    for group in ['textures', 'shaders', 'materials', 'sourceSamplerDescs']:
        for key, value in old[group].items():
            assert assets[group][key] == value, ('frozen source changed', group, key)
    for key in ['mesh', 'samplers', 'inventory']:
        assert assets[key] == old[key]
    for path in (_project_path(BASE / 'assets')).iterdir():
        if path.is_file():
            assert (DEST / 'assets' / path.name).read_bytes() == path.read_bytes()
    for name, expected in [('html_repro', 'dae6870881568040d1d8dcf6dd33b95d2eab799518cac81b25245fe4439af680'),
                           ('html_layers', '0e0cbc03fe6c326f5ef6a8fe8859c90e5402f750b7f7fcc3bcab0aa216c62367')]:
        assert sha((SOURCE / 'analysis' / name / 'pulse-preview.html').read_bytes()) == expected
    for name in ['data.js', 'data-extra.js', 'data-gpu.js', 'data-remaining.js', 'data-work20.js']:
        assert (DEST / name).read_bytes() == (_project_path(BASE / name)).read_bytes()
    previous.DEST = DEST
    indexes = {r['path'] for r in rows if _project_path(Path(r['path'])).name == 'package_index.sqlite3'}
    assert len(indexes) == 1
    common.PACKAGE_DB = sqlite3.connect(f'file:{(_project_path(ROOT / next(iter(indexes)))).as_posix()}?mode=ro', uri=True)
    common.DEST = DEST
    material_manifest = read(SOURCE / 'analysis/remaining_materials/source_manifest.json')
    for key in ['rawInputs', 'nativeSectionInputs', 'toolInputs', 'frozenEvidence']:
        common.check_files(material_manifest[key], ROOT)
        rows += common.records(material_manifest[key])
    textures = previous.textures_check(assets, rows)
    material = work8_material(assets, rows)
    data = common.assignment(DEST / 'data-remaining.js', 'D2_PULSE_REMAINING_DATA')
    samples = read(SOURCE / 'analysis/remaining_inputs/work8_samples.json')
    inputs = read(SOURCE / 'analysis/remaining_inputs/inputs_manifest.json')
    common.check_files(inputs['sourceFiles'], ROOT)
    common.check_files(inputs['tools'], ROOT)
    common.check_files(inputs['outputs'], SOURCE / 'analysis/remaining_inputs')
    cpu = previous.cpu_check_one('work8', data['layers']['work8'], samples, inputs['checks']['work8'], rows)
    for name in ['composite_pipeline/native_checks.json', 'composite_bindings/native_ps_bindings.json', 'composite_bindings/signed_consumer_ps_bindings.json']:
        report = read(SOURCE / 'analysis' / name)
        assert report.get('passed', report.get('all_passed'))
    chain = read(SOURCE / 'analysis/composite_distortion/distortion_chain.json')
    assert chain['nativeChecked'] == dict(registryRows=623, scaleCases=5, selectorCases=8) and not chain['requiresNeutralHalfEncoder']
    for name in ['source_manifest.json', 'signed_consumer_manifest.json']:
        proof_manifest = read(SOURCE / 'analysis/composite_bindings' / name)
        assert proof_manifest['passed']
        common.check_files(proof_manifest['sourceFiles'], ROOT)
        common.check_files(proof_manifest['outputs'], ROOT)
    proof_manifest = read(SOURCE / 'analysis/composite_distortion/source_manifest.json')
    common.check_files(proof_manifest['localFiles'], ROOT)
    common.check_files(proof_manifest['externalDependencies'], ROOT)
    target_proof = read(SOURCE / 'analysis/distortion_target/native_target_checks.json')
    assert target_proof['passed'] and all(target_proof['confirmed'].values())
    target_manifest = read(SOURCE / 'analysis/distortion_target/source_manifest.json')
    common.check_files(target_manifest['sources'], ROOT)
    common.check_files(target_manifest['outputs'], ROOT)
    target_meta = assets['distortionTarget']
    assert target_meta['sourceProofSha256'] == sha((SOURCE / 'analysis/distortion_target/native_target_checks.json').read_bytes())
    assert [target_meta[k] for k in ['storageFormat', 'renderViewFormat', 'shaderViewFormat']] == [27,28,28]
    assert target_meta['webglFormat'] == 'RGBA8' and target_meta['clear'] == [0,0,0,0]
    assert manifest['original_named_distortion_target_format_verified']
    category_path = SOURCE / 'analysis/distortion_category/native_category_bridge.json'
    category = read(category_path)
    category_manifest = read(SOURCE / 'analysis/distortion_category/source_manifest.json')
    common.check_files(category_manifest['sourceFiles'], ROOT)
    common.check_files(category_manifest['outputs'], ROOT)
    text = (_project_path(ROOT / 'build/native-d2-probe/text-1000.bin')).read_bytes()
    for fragment in category['originalCode']:
        start,end = int(fragment['rva'],16),int(fragment['endExclusive'],16)
        assert end-start == fragment['bytes'] and sha(text[start-0x1000:end-0x1000]) == fragment['sha256']
    assert category['sourceProgramCategoryRegistrationVerified'] and category['controlledOriginalCategory8BatchMembershipVerified']
    assert category['originalWork8LiveCategory8BatchMembershipVerified'] is False and category['originalCodeModified'] is False
    assert category['actualSourceProgramCategory'] == 8 and category['actualSourceProgramCopySize'] == 16
    program = common.raw('80C23B4A', rows)
    assert program[0x144] == 8 and program[0x147] == 16
    assert assets['categoryBridge'] == dict(sourceProgram='80C23B4A',sourceCategory=8,handlerKind=14,
        controlledCases=6,sourceProofSha256=sha(category_path.read_bytes()),sourceRegistrationVerified=True,originalLiveSkillVerified=False)
    assert [(c['categoryInput'],c['categoryEnabled']) for c in category['nativeCases']] == [(8,True),(7,True),(17,True),(0,True),(22,True),(8,False)]
    for case in category['nativeCases']:
        expected = [int(i == case['categoryInput']) for i in range(23)]
        assert case['registeredCounts'] == case['visibilityCounts'] == case['aggregateCounts'] == expected
        assert case['categoryGroupCounts'] == (expected if case['categoryEnabled'] else [0]*23)
        assert len(case['batches']) == len(case['terminalDispatch']) == int(case['categoryEnabled'])
        if case['categoryEnabled']:
            assert case['batches'][0]['kind'] == case['terminalDispatch'][0]['kind'] == 14
            assert case['terminalDispatch'][0]['category'] == case['categoryInput'] and case['terminalDispatch'][0]['callback'] == '011B3850'
    assert manifest['source_particle_to_category8_verified'] and manifest['original_work8_live_category8_membership_verified'] is False
    target = next(m for m in chain['materials'] if m['material'] == '80B359B7')
    assert assets['signedBranch']['source_instructions'][:3] == target['originalPrefix'][:3]
    assert assets['signedBranch']['ps'] == target['ps'] and assets['signedBranch']['payload'] == target['dxbc']
    assert sha((DEST / 'assets/80B359B5.dxbc').read_bytes()) == assets['signedBranch']['dxbc_sha256']
    original_signed = SOURCE / 'analysis/composite_distortion/raw/80B359B6.bin'
    assert (DEST / 'assets/80B359B5.dxbc').read_bytes() == original_signed.read_bytes()
    from dxbc_assembly import disassemble
    original_asm = [s.strip() for s in disassemble(original_signed.read_bytes()).splitlines()]
    for instruction in assets['signedBranch']['source_instructions']:
        assert original_asm.count(instruction) == 1
    assert sha((DEST / 'assets/signed-uv.fragment.glsl').read_bytes()) == assets['signedBranch']['glsl_sha256']
    assert (DEST / 'assets/signed-uv.fragment.glsl').read_text(encoding='ascii') == assets['signedBranch']['source']
    for key in ['original_scene_distance_publisher_verified', 'distortion_encoder_reconstructed',
                'compositor_reconstructed', 'original_skill_dispatch_verified', 'ready_to_port', 'minecraft_runtime_modified']:
        assert manifest[key] is False
    package = previous.package_check()
    browser = dict(verified=False)
    if args.require_browser:
        evidence = read(DEST / 'browser_verification.json')
        assert evidence['html_sha256'] == sha((DEST / 'pulse-preview.html').read_bytes())
        report_path = DEST / evidence['report']['path']
        assert sha(report_path.read_bytes()) == evidence['report']['sha256']
        report = read(report_path)
        assert report['passed'] and report['shaderProgramsLinked'] and report['cpu']['finite']
        assert report['signedUvOracle']['passed'] and len(report['signedUvOracle']['cases']) == 8
        assert all(c['passed'] and c['error'] == 0 for c in report['signedUvOracle']['cases'])
        expected_cases = [(value, aspect) for aspect in [1, 2] for value in [[0, 0, 0, 0], [.25, .125, 0, 0], [0, 0, .25, .125], [.25, .5, .25, .5]]]
        assert [(c['value'], c['aspect']) for c in report['signedUvOracle']['cases']] == expected_cases
        for case in report['signedUvOracle']['cases']:
            value, aspect, f = case['value'], case['aspect'], common.f32
            expected = [f(f(f(value[0])-f(value[2]))*.1328125+.5), f(f(f(value[1])-f(value[3]))*f(.1328125*aspect)+.5)]
            assert case['expected'] == case['actual'] == expected
        assert report['signedUvOracle']['sourceShader'] == assets['signedBranch']['ps']
        assert report['signedUvOracle']['sourceInstructions'] == assets['signedBranch']['source_instructions']
        format_cases = report['signedUvOracle']['formatCases']
        assert len(format_cases) == 8 and all(c['passed'] and c['error'] <= 1e-6 for c in format_cases)
        assert [(c['bytes'],c['aspect']) for c in format_cases] == [(v,a) for a in [1,2] for v in [[0,0,0,0],[64,32,0,0],[0,0,64,32],[64,128,64,128]]]
        for case in format_cases:
            f = common.f32
            v = [f(x/255) for x in case['bytes']]
            expected = [f(f(v[0]-v[2])*.1328125+.5), f(f(v[1]-v[3])*f(.1328125*case['aspect'])+.5)]
            assert case['expected'] == expected and max(abs(x-y) for x,y in zip(case['actual'],expected)) == case['error']
        assert report['layers']['work8']['changedPixels'] > 0 and report['signedSceneDifference']['changedPixels'] > 0
        assert report['work8Buffer']['nonfinite'] == 0 and report['work8Buffer']['nonzeroPixels'] > 0
        assert report['work8Buffer']['format'] == 'RGBA8 UNORM; original RTV/SRV format28'
        assert report['work8Buffer']['sourceTarget'] == target_meta
        for key in ['min', 'max']:
            values = report['work8Buffer'][key]
            assert len(values) == 4 and all(math.isfinite(v) for v in values)
            byte_values = report['work8Buffer']['byte'+key.capitalize()]
            assert values == [b/255 for b in byte_values] and all(isinstance(b,int) and 0 <= b <= 255 for b in byte_values)
        assert report['work8DepthScene']['changedPixels'] > 0
        assert report['replay']['identical'] and report['rawDataExcludedFromColorComposite']
        assert report['rawDataLayers'] == ['work20', 'work8']
        ids = [l['id'] for l in assets['layers']]
        assert set(report['layers']) == set(report['replay']['layers']) == set(ids)
        assert all(report['layers'][key]['changedPixels'] > 0 for key in ids)
        assert report['colorLayers'] == ids[:6]
        old_browser = read(_project_path(BASE / 'browser_verification.json'))
        # The supplied scene choice affects mode-isolation color hashes; layer
        # replay checks use explicit scenes and must remain exactly unchanged.
        old_result = old_browser.get('result', old_browser.get('validation', old_browser.get('browserResult', old_browser)))
        if old_result is not None:
            for layer in old['layers']:
                assert report['replay']['layers'][layer['id']] == old_result['replay']['layers'][layer['id']]
        assert not report['glErrors'] and not evidence['console_errors']
        for image in evidence['screenshots']:
            assert sha((DEST / image['path']).read_bytes()) == image['sha256']
        browser = dict(verified=True, numeric_cases=8, numeric_max_error=0,
                       rgba8_numeric_cases=8, rgba8_numeric_max_error=max(c['error'] for c in format_cases), work8_buffer_format='RGBA8 UNORM',
                       work8=report['layers']['work8'], signed_scene=report['signedSceneDifference'],
                       console_errors=evidence['console_errors'], screenshots=evidence['screenshots'])
    result = dict(passed=True, verifier_sha256=sha(_project_path(Path(__file__)).read_bytes()), source_files_checked=len(common.CHECKED), baseline_assets_byte_unchanged=True, textures=textures,
                  work8_cpu=cpu, work8_material=material, signed_uv_native_binding_verified=True,
                  signed_uv_original_prefix_verified=True, browser=browser,
                  original_named_distortion_target_format_verified=True,
                  source_particle_to_category8_verified=True, controlled_category_cases=6,
                  html_sha256=sha((DEST / 'pulse-preview.html').read_bytes()),
                  original_skill_dispatch_verified=False, compositor_reconstructed=False, ready_to_port=False)
    (DEST / 'bundle_check.json').write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(json.dumps(result, ensure_ascii=False))


if __name__ == '__main__':
    main()
