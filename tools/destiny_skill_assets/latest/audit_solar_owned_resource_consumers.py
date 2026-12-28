"""Static catalog/ABI transport audit. No shader, TFX, CPU or Java is run."""
from pathlib import Path
from collections import Counter, defaultdict
import hashlib, json, re, struct

ROOT = Path(__file__).resolve().parents[3]
ASSETS = ROOT / 'src/main/resources/assets/destiny2mod'
SOURCE = ASSETS / 'native_skills/solar_full/source_run6'
JAVA = ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render'
OUT = Path('E:/A2/solar_owned_resource_consumer_audit_20261014_run1')


def pin(path):
    path = Path(path)
    raw = path.read_bytes()
    return dict(path=str(path), bytes=len(raw), sha256=hashlib.sha256(raw).hexdigest())


def walk(value):
    if isinstance(value, dict):
        yield value
        for child in value.values():
            yield from walk(child)
    elif isinstance(value, list):
        for child in value:
            yield from walk(child)


def main():
    catalog = json.loads((SOURCE / 'catalog.json').read_text())
    scopes = json.loads((SOURCE / 'scene/frameScopes.json').read_text())
    families = defaultdict(set)

    def family(name, tags):
        for tag in tags:
            if tag != 'FFFFFFFF':
                families[tag].add(name)

    family('particle', [v for p in catalog['particles'] for k, v in p['slots'].items() if int(k) != 0])
    family('Work5', ['80C3A6F1', '80C3A6F2', '80C3A6F3', '80C3A6F4', '80C3A6F5'])
    for source in catalog['models'].values():
        model = json.loads((ASSETS / source['resource'].split(':', 1)[1]).read_text())
        family('mesh', [part['material'] for mesh in model['meshes'] for part in mesh['parts']])
    for line in (JAVA / 'NativeSolarWork33Sources.java').read_text().splitlines():
        if 'new NativeSolarWork33.Definition(' in line:
            raw = bytes.fromhex(re.findall(r'bytes\("([0-9a-f]+)"\)', line)[-1])
            family('light', [f'{struct.unpack_from("<I", raw, at)[0]:08X}' for at in (0xd0, 0xe0)])
    family('light', ['80C0D1F1', '80C0D1F5'])
    family('flare', ['80A5AD1D', '80A5AD1E', '80A5AD1F', '80C0D541', '80C0D558'])
    family('Work23', re.findall(r'"(80[A-F0-9]{6})"', (JAVA / 'NativeSolarMcScreenRenderer.java').read_text()))
    family('feedback', ['80C0D518', '80C0D2F5'])
    shared = {}
    for stage in ('Vertex', 'Pixel', 'Compute'):
        bindings = {}
        for name in ('frame', 'transparent'):
            ast = scopes[name]['AST'].get(stage)
            if ast:
                for row in ast['bindings']:
                    reg = ('s' if row['kind'] == 'sampler' else 't') + str(row['encoded_target'] & 31)
                    bindings[reg] = row['expression']
        shared[stage] = bindings

    stages = []
    for source in catalog['stages']:
        registers = dict(shared[source['stage']])
        for row in source['TFX']['bindings']:
            prefix = 's' if row['kind'] == 'sampler' else 'u' if row['kind'] == 'uav' else 't'
            registers[prefix + str(row['encoded_target'] & 31)] = row['expression']
        for texture in source['material_stage']['textures']:
            registers['t' + str(texture['slot'])] = dict(op='material_texture', tag=texture['tag'], srgb=texture['srgb'])
        abi = source['ABI']
        required = set(abi['resources']) | set(abi.get('original_typed_UAVs', {}))
        required.update(row['sampler'] for row in abi['texture_sampler_pairs'].values())
        stages.append(dict(material=source['material'], stage=source['stage'],
            family=sorted(families.get(source['material'], {'downstream_not_yet_drawn_by_current_Java'})),
            constant_buffers=abi['cbuffers'], tfx_inputs=source['TFX']['inputs'],
            bindings={reg: registers[reg] for reg in sorted(required & set(registers))},
            requires_explicit_host_registers=sorted(required - set(registers)),
            material_buffer_slot=source['material_stage']['buffer_slot'],
            material_default_rows=len(source['material_stage']['cbuffer']),
            source_wrapper=source['wrapper']))

    refs = {}
    for value in walk(catalog):
        if all(key in value for key in ('resource', 'sha256', 'bytes')):
            refs[value['resource']] = value
    payloads = []
    for name, expected in sorted(refs.items()):
        path = ASSETS / name.split(':', 1)[1]
        actual = pin(path) if path.is_file() else None
        payloads.append(dict(resource=name, expected_bytes=expected['bytes'], expected_sha256=expected['sha256'],
            actual=actual, matches_declared=actual is not None and actual['bytes'] == expected['bytes'] and actual['sha256'] == expected['sha256']))
    files = ['NativeSolarSourceAssets', 'NativeSolarSourceAssetPins', 'NativeSolarOwnedMaterialBindings',
        'NativeSolarMaterialGl', 'NativeSolarMcFrameBindings', 'NativeSolarMcSharedBindings',
        'NativeSolarMcAtmosphere', 'NativeSolarMcLightFrame', 'NativeSolarMcLightRenderer',
        'NativeSolarMcMeshRenderer', 'NativeSolarMcScreenRenderer', 'NativeSolarMcColourFeedback',
        'NativeSolarMcParticleBuffers', 'NativeSolarMcParticleRenderer', 'NativeSolarOwnedParticleRuntime']
    report = dict(item=2216698406, tool=pin(__file__), catalog=pin(SOURCE / 'catalog.json'),
        source_snapshot=[pin(JAVA / (name + '.java')) for name in files],
        counts=dict(stages=dict(Counter(row['stage'] for row in stages)),
            families=dict(Counter('/'.join(row['family']) for row in stages)),
            assets={key: len(catalog[key]) for key in ('CPU', 'particles', 'parameters', 'textures', 'models', 'model_buffers', 'skeletons')},
            pinned_payloads=len(payloads), missing_or_changed_payloads=sum(not row['matches_declared'] for row in payloads)),
        payloads=payloads, stages=stages,
        interpretation='Resource presence, declarations and current source call sites only; declaration coverage does not prove live input values or visible rendering.',
        findings=[
            dict(id='particle-frame-inputs', status='assigned_to_effects',
                scope='Original CB1/CB9/CB10 and scopes26/27/8 require concrete collector transport. Scope80 has sourceDispatch transport. No historical LayerRuntime path is counted.'),
            dict(id='mesh-work5-mask', status='reported_to_gameplay',
                scope='At audit start frame used drawMask returning1 although mask(instance,stage,pool) existed; actual Work5 override slots must use that path.'),
            dict(id='mesh-player-skinned-overrides', status='reported_to_gameplay',
                scope='Actual A6F2/F3/F4 require CB1 rows23/24 and VS t1 uintBuffer. mcSurfaceRows was8rows with no t1; enforce actual branch or provide explicit MC skin transport. A6F1/F5 need7rows.'),
            dict(id='deferred-source-passes', status='reported_to_root',
                scope='D192/D195/D198/D1A3/D365/D3F8 and D49D/D4A3 are staged but had no Java material call sites. Exact needed filter/upres/history branches or explicit MC semantic replacement must be accounted for.'),
            dict(id='mesh-surface-light-order', status='light_split_implemented_root_wiring',
                scope='prepareGrid returns one GridResult; raster only clears two visible MRTs and re-reads updated surface resources, avoiding second accumulation/resolve.'),
            dict(id='D2F5-world-tone-CB7', status='intentional_outside_MC_pass',
                scope='ColourFeedback applies owned mode1 first three matrix dots; original241row worldtone CB7 branch is not submitted, and is not a missing active buffer.'),
            dict(id='remaining-explicit-ABI-registers', status='mesh_only',
                scope='After source TFX, static textures and actual frame/transparent scopes, only five mesh VS t1 and one t2 remain direct host-bound. Owned mesh path supplies skin/viewport; captured MC override branch separately reviewed.')],
        source_only=True, expressions_executed=False, shader_compiled=False, java_compiled=False,
        native_executed=False, VM_run=False, GL_run=False, MC_run=False, whole_skill_verified=False)
    OUT.mkdir(parents=True, exist_ok=True)
    path = OUT / 'report.json'
    path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + '\n', encoding='utf8')
    print(json.dumps(dict(report=pin(path), counts=report['counts']), ensure_ascii=False))


if __name__ == '__main__':
    main()
