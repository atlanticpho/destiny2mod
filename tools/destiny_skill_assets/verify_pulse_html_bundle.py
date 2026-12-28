"""Verify source-based preview data independently of its browser renderer.

This checks exported bytes and playback data, not original grenade dispatch
or visual equivalence to a live game capture. Browser checks are separate.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ast
import base64
import hashlib
import json
import math
import re
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[2]
DEST = _project_path(ROOT / 'art/abilities/d2_pulse_86657/analysis/html_repro')


def sha(raw):
    return hashlib.sha256(raw).hexdigest()


def strict_json(raw):
    def invalid(value):
        raise ValueError('Non-finite JSON constant: '+value)
    return json.loads(raw, parse_constant=invalid)


def static_assignment(path, variable):
    raw = path.read_text(encoding='utf-8-sig')
    match = re.fullmatch(r'\s*window\.'+re.escape(variable)+r'\s*=\s*(\{.*\})\s*;?\s*', raw, re.S)
    assert match, f'{path.name} must be a static JSON assignment'
    return strict_json(match.group(1))


def finite_vector(value, size):
    assert len(value) == size
    assert all(isinstance(v, (int, float)) and math.isfinite(v) for v in value)


def data_check(data):
    assert data['schemaVersion'] == 1
    assert 0 < data['dt'] <= 1/60
    result = {}
    for name, expected in [('lightning', ('80BFB10F','80F2F00E','80F2F014')),
                           ('shell', ('80BFB111','80FC707E','80BC051A'))]:
        layer = data[name]
        assert tuple(layer[k].upper() for k in ('program','particle','sequence')) == expected
        program = (_project_path(ROOT/'art/abilities/d2_pulse_86657/raw'/(expected[0]+'.bin'))).read_bytes()
        assert list(program[0x80:0x82]) == [1,15 if name == 'lightning' else 7]
        assert layer['workIndex'] == 2
        frames = layer['frames']
        assert len(frames) > 100
        previous_time = -math.inf
        seen_ids = set()
        totals = dict(frames=len(frames),births=0,maximum_alive=0)
        for frame in frames:
            assert math.isfinite(frame['time']) and frame['time'] > previous_time
            previous_time = frame['time']
            assert frame['recordWeight'] == 1
            assert isinstance(frame['emitterEnabled'], bool)
            assert 0 <= frame['birthCount'] <= 20
            totals['births'] += frame['birthCount']
            particles = frame['particles']
            ids = [p['id'] for p in particles]
            assert len(ids) == len(set(ids))
            assert len(ids) <= (20 if name == 'lightning' else 1)
            totals['maximum_alive'] = max(totals['maximum_alive'],len(ids))
            new_ids = set(ids)-seen_ids
            assert len(new_ids) == frame['birthCount'], (name,frame['time'])
            seen_ids.update(ids)
            for p in particles:
                finite_vector(p['position'],3)
                finite_vector(p['velocity'],3)
                assert math.isfinite(p['lifetime']) and p['lifetime'] > 0
                assert math.isfinite(p['ageSeconds']) and p['ageSeconds'] >= 0
                assert 0 <= p['age'] <= 1 and p['bornAt'] <= frame['time']+1e-6
                assert len(p['attributes']) == 8
                for vec in p['attributes']:
                    finite_vector(vec,4)
                # Descriptor bank1 scalar15 for lightning, scalar7 for shell.
                # The shell's p3.w is a curve result, not its age field.
                age_register = 3 if name == 'lightning' else 1
                assert abs(p['attributes'][age_register][3]-p['age']) < 1e-6
                assert p['attributes'][2][:3] == p['position']
                assert p['attributes'][1][:3] == p['velocity']
            for vec in frame['emitterBank5']:
                finite_vector(vec,4)
        assert totals['maximum_alive'] > 0 and totals['births'] > 0
        assert frames[-1]['time'] >= data['durationSeconds']-data['dt']
        result[name] = totals
    return result


def check_files(records, base):
    for record in records:
        path = base / record['path']
        raw = path.read_bytes()
        assert len(raw) == record['bytes'] and sha(raw) == record['sha256'], record['path']
    return len(records)


def asset_check(assets, manifest):
    from PIL import Image
    source_count = check_files(manifest['source_files'], ROOT)
    output_count = check_files(manifest['output_files'], DEST)
    assert manifest['original_assets_only'] and not manifest['minecraft_assets_used']
    assert not manifest['generated_art_used'] and not manifest['network_dependencies']
    assert sha((_project_path(ROOT/'tools/destiny_skill_assets/build_pulse_html_preview.py')).read_bytes()) == manifest['analysis_script_sha256']
    assert len(assets['textures']) == 7 and len(assets['shaders']) == 4
    levels = 0
    source_inputs = manifest['source_inputs']
    for tag, texture in assets['textures'].items():
        without_pixels = {**texture,'levels':[{k:v for k,v in level.items() if k != 'rgba_base64'} for level in texture['levels']]}
        assert without_pixels == manifest['textures'][tag]
        assert texture['mip_generation'] is False and texture['vertical_flip'] is False
        pieces = []
        for part in texture['pieces']:
            matches = [p for p in source_inputs if _project_path(Path(p)).name == part['tag']+'.bin']
            assert len(matches) == 1
            raw = (_project_path(ROOT/matches[0])).read_bytes()
            assert len(raw) == part['bytes'] and sha(raw) == part['sha256']
            pieces.append(raw)
        encoded = b''.join(pieces)
        expected_offset = 0
        assert len(texture['levels']) == texture['mip_count']
        for level in texture['levels']:
            i = level['level']
            assert (level['width'],level['height']) == (max(1,texture['width']>>i),max(1,texture['height']>>i))
            assert level['encoded_offset'] == expected_offset
            compressed = encoded[expected_offset:expected_offset+level['encoded_bytes']]
            assert sha(compressed) == level['encoded_sha256']
            expected_offset += len(compressed)
            rgba = base64.b64decode(level['rgba_base64'], validate=True)
            assert len(rgba) == level['width']*level['height']*4 and sha(rgba) == level['rgba_sha256']
            with Image.open(DEST/level['png']) as image:
                assert image.convert('RGBA').tobytes() == rgba
            levels += 1
        assert expected_offset == len(encoded)
    for record in assets['shaders'].values():
        assert sha(record['source'].encode('ascii')) == record['glsl_sha256']
        # The emitter's shader-text digest uses LF; output_files separately
        # authenticates filesystem bytes, including Windows line endings.
        assert (DEST/record['path']).read_text(encoding='ascii') == record['source']
        assert sha((DEST/'assets'/f"{record['tag']}.dxbc").read_bytes()) == record['dxbc_sha256']
    mesh = assets['mesh']
    assert {k:v for k,v in mesh.items() if not k.endswith('_base64')} == manifest['mesh']
    assert assets['samplers'] == manifest['samplers']
    for name, record in assets['shaders'].items():
        assert {k:v for k,v in record.items() if k != 'source'} == manifest['shaders'][name]
    for name, field, expected in [('vertices','vertex',559*32),('indices','index',2880*2)]:
        raw = base64.b64decode(mesh[name+'_base64'],validate=True)
        assert len(raw) == expected and sha(raw) == mesh[field+'_sha256']
        assert raw == (DEST/'assets'/('sphere_'+name+'.bin')).read_bytes()
    assert levels == 52
    return dict(source_files=source_count,output_files=output_count,textures=7,mip_levels=levels,shaders=4)


def main():
    data = static_assignment(DEST/'data.js','D2_PULSE_DATA')
    timeline = data_check(data)
    assets = static_assignment(DEST/'assets.js','D2_PULSE_ASSETS')
    asset_manifest = strict_json((DEST/'asset_manifest.json').read_text(encoding='utf-8-sig'))
    assets_checked = asset_check(assets,asset_manifest)
    input_manifest = strict_json((DEST/'inputs_manifest.json').read_text(encoding='utf-8-sig'))
    input_sources = check_files(input_manifest['sourceFiles']+input_manifest['tools'],ROOT)
    input_outputs = check_files(input_manifest['outputs'],ROOT)
    package = strict_json((DEST/'package_manifest.json').read_text(encoding='utf-8-sig'))
    check_files(package['inputs'],DEST)
    html = (DEST/package['output']).read_bytes()
    assert sha(html) == package['output_sha256'] and len(html) == package['output_bytes']
    assert package['analysis_script_sha256'] == sha((_project_path(ROOT/'tools/destiny_skill_assets/package_pulse_html.py')).read_bytes())
    scripts = re.findall(r'<script>\s*(.*?)\s*</script>',html.decode('utf-8'),re.S)
    assert len(scripts) == len(package['inputs']) == 3
    for script, record in zip(scripts,package['inputs'],strict=True):
        original = (DEST/record['path']).read_bytes().decode('utf-8-sig').strip()
        assert script.strip() == re.sub(r'</script',r'<\\/script',original,flags=re.I)
    assert not re.search(r'<script[^>]+src=',html.decode('utf-8'),re.I)
    browser = strict_json((DEST/'browser_verification.json').read_text(encoding='utf-8-sig'))
    assert browser['passed'] and not browser['glErrors'] and not browser['browser_console_errors']
    assert (_project_path(ROOT/browser['html_path'])).read_bytes() == html
    assert browser['html_sha256'] == package['output_sha256']
    assert browser['replay']['identical'] and browser['depthScene']['changedPixels'] > 0
    assert all(browser['layers'][layer]['changedPixels'] > 0 for layer in ('lightning','shell'))
    for record in browser['screenshots']:
        assert sha((DEST/record['path']).read_bytes()) == record['sha256']
    for name in ('index.html','renderer.js','assets.js','data.js','asset_manifest.json','inputs_manifest.json'):
        assert (DEST/name).is_file(), name
    for name in ('build_pulse_html_preview.py','export_pulse_html_inputs.py','serve_pulse_html.py'):
        ast.parse((_project_path(ROOT/'tools/destiny_skill_assets'/name)).read_text(encoding='utf-8-sig'))
    for name in ('asset_manifest.json','inputs_manifest.json'):
        strict_json((DEST/name).read_text(encoding='utf-8-sig'))
    files = [dict(path=p.relative_to(DEST).as_posix(),bytes=p.stat().st_size,sha256=sha(p.read_bytes()))
             for p in sorted(DEST.rglob('*')) if p.is_file() and p.name != 'bundle_check.json']
    result = dict(passed=True,analysis_script_sha256=sha(_project_path(Path(__file__)).read_bytes()),
                  timeline=timeline,assets=assets_checked,input_sources=input_sources,input_outputs=input_outputs,
                  browser_render_verified=True,html_sha256=package['output_sha256'],files=files,
                  meaning='Export integrity and controlled playback data; browser/GPU checks reported separately',
                  actual_skill_dispatch_verified=False,live_visual_equivalence_verified=False,
                  minecraft_runtime_files_written=False,ready_to_port=False)
    (DEST/'bundle_check.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(json.dumps(dict(passed=True,timeline=timeline,files=len(files),ready_to_port=False)))


if __name__ == '__main__':
    main()
