"""Freeze owned field-coordinate/distortion transport and depth API review.

Only static source/JSON parsing and hashes. Never evaluates an expression,
loads Java, compiles a shader, or creates a graphics/game device.
"""
import argparse
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh static review evidence required')
    args.out.mkdir(parents=True)
    full = base.EV / 'solar_grenade_full_source_closure_run1'
    location_path = full / 'work4_location_selectors_run1/report.json'
    route_path = base.EV / 'solar_route_closure_run3/report.json'
    locations = base.read(location_path)
    routes = base.read(route_path)
    assets = base.ROOT / 'src/main/resources/assets/destiny2mod'
    catalog_path = assets / 'native_skills/solar_full/source_run7/catalog.json'
    catalog = base.read(catalog_path)
    wanted = {'80A5B52A', '80D8EA6D', '80A5B774', '80C30E2B', '80C3578E', '80C3579C'}
    particles = {row['tag']: row for row in catalog['particles']}
    source_rows = []
    for location in locations['rows']:
        raw = base.raw(location['source']['path'])
        if base.ref(location['source']['path'])['sha256'] != location['source']['sha256']:
            raise ValueError('Original sequence changed')
        particle = f'{struct.unpack_from("<I", raw, location["row"] + 16)[0]:08X}'
        if particle not in wanted:
            continue
        cpu = particles[particle]['slots']['0']
        cpu_path = assets / catalog['CPU'][cpu]['source']['resource'].split(':', 1)[1]
        cpu_raw = base.raw(cpu_path)
        reference = cpu_raw[0x41]
        if reference != 1:
            raise ValueError('Owned field reference changed')
        sequence = next(row for row in routes['rows'] if row['sequence'] == location['sequence'])
        if sequence['source']['sha256'] != location['source']['sha256']:
            raise ValueError('Route and Work4 evidence use different source')
        group_index = location['selectors'][reference]
        group = sequence['groups'][group_index]
        route = sequence['routes'][group['fields'][2]]
        initial = sequence['initial_pose_rows'][group['fields'][0]]
        if route['fields'][0] != 1 or route['fields'][3] != 95:
            raise ValueError('The actual reference is no longer the source kind1 route')
        if initial['raw'] != '0000000000000000000000000000803f0000000000000000000000000000803f':
            raise ValueError('Actual source reference is not identity')
        source_rows.append(dict(sequence=location['sequence'], work=location['work'], ordinal=location['ordinal'],
            particle=particle, CPU=cpu, cpu_source=base.ref(cpu_path), work_location=location,
            physical_reference41=reference, sequence_group=group_index, group=group, route=route,
            actual_initial_pose=initial,
            interpretation='CPU reference1 resolves the second actual Work location, not a universal identity index. This owned route is kind1 with literal identity, so the record coordinates are cast-local world coordinates.'))
    if len(source_rows) != 8 or {row['particle'] for row in source_rows} != wanted:
        raise ValueError('Owned field producers/consumers changed')

    distortion = Path('E:/A2/solar_grenade_distortion_consumer_20261014_run1')
    source_material = base.read(distortion / 'materials/materials.json')[0]
    pixel = (distortion / 'materials/80C0D2E0_Pixel.hlsl').read_text()
    for exact in ('r0.xyzw = t6.Sample(s3_s, v1.xy).xyzw;',
                  'r0.xy = r0.xy + -r0.zw;',
                  'r0.xy = r0.xy * cb0[28].xy + v1.xy;'):
        if exact not in pixel:
            raise ValueError('Original distortion expression changed')
    shader_path = Path('E:/A2/solar_grenade_depth_prepasses_20261013_run1/raster_source/materials')
    java = base.ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render'
    report = dict(item=2216698406, tool=base.ref(__file__),
        previous_pass_contract=base.ref('E:/A2/solar_particle_other_pass_targets_20261014_run3/report.json'),
        source_catalog=base.ref(catalog_path), source_locations=base.ref(location_path), source_routes=base.ref(route_path),
        field_coordinate_sources=source_rows,
        field_source_chain={
            'producer': 'CPU B527/D8EA6C stage4 copies bank1 row1.xyz to row2.xyz; original geometry0 transports bank1 rows unchanged. VS B6C0/D8E6B2 forwards TEXCOORD2.xyz to o3.xyz; PS writes o0=o3*weight and o1.w=weight.',
            'consumer': 'B76D/30DB0/35787/35793 sample field with actual record position. 35787 uses r1.xyz,35793 uses r2.xyz. Their27:1 matrix transforms a separate CB9 attraction point, not the field position before sampling.',
            'multi_cast': 'Producer adds castToCommon*o1.w to o0.xyz. Per-consumer RGBA32F transport subtracts ownCastToCommon*field1.w from field0.xyz. Frame1:24.xy also subtracts that offset. Original normalization and force expression are unchanged.',
            'viewport': 'Common topdown view is translated by castToCommon for cast-local geometry; topEye comes from its inverse. CB12 is rebuilt for64x64 using changed matrices/eye and original stage-specific layout. Original field1 parameters and field0.w radius are not translated.',
            'normalization': '231DC0 uses squared-length threshold .0001 and +X fallback. Current prepareFields matches that branch.',
            'ordering': 'Same-frame field raster/publication precedes the owned GPU computation. No previous-frame or fixed empty field is substituted.'},
        distortion=dict(source_lock=base.ref(distortion / 'source_freeze_materials.json'),
            material=base.ref(distortion / 'materials/materials.json'),
            HLSL=base.ref(distortion / 'materials/80C0D2E0_Pixel.hlsl'),
            DXBC=base.ref(distortion / 'materials/80C0D2E0_Pixel.bin'),
            original_TFX_bytecode=source_material['stages']['Pixel']['bytecode'],
            inputs='TFX 77,30,9 ->86,38 binds scope30 texture9 toPS t6. TFX75,30,15 ->82,28 writes scope30 vec15 into CB0 row28.',
            expression='sourceUV + (distortion.xy-distortion.zw)*(.1328125,.1328125*sceneWidth/sceneHeight)',
            MC_transport='MC framebuffer bottom-up sampling reverses only displacement Y; root DISTORTION preserves this term. The unrelated global tone/LUT branch is not ported.'),
        full_category7_state=dict(primary_defaults='8182C082', primary_override='00000000',
            instructions='981C80@981E56 store4738=8182C082;981F05→977420 category7. The81828F82 value belongs to the secondary-view branch@981F0E.',
            group1_defaults='81828FD8', group1_override='00000000'),
        depth_review=dict(source_D32D=base.ref(shader_path/'80C0D32D_Pixel.hlsl'),
            source_D33F=base.ref(shader_path/'80C0D33F_Pixel.hlsl'),
            reviewed_java=base.ref(java/'NativeSolarMcParticleDepth.java'),
            matching=['D32D RG output is(minLinear,maxLinear) under the original reversed-depth projection.',
                      'D33F output is(max,min,mean,saturate((mean-min)/max(.0001,max-min))); current clamp is part of the source formula.'],
            actionable_differences=[
                'HALF outputAt*2 differs from original((outputAt+.5)/OutputSize)*InputSize plus four .5 offsets when sizes are not exactly2:1.',
                'Quarter outputAt*4 differs from original four centers((SVpos+quadrant*.25)/OutputSize)*InputSize, each sampled at four .5 offsets, when sizes are not exactly4:1.',
                'Original D3D Load outside input returns raw0 before linearization. Clamping to the edge is not the same boundary rule.',
                'Original D33F uses pairwise additions within quadrants and UR/UL/LL/LR accumulation with .5/.25 factors; a sequential16-value sum changes float grouping.'],
            integration='Sent to root and Effects; this receipt records the reviewed snapshot, not a claim that later edits are already validated.'),
        reviewed_implementations={name:base.ref(java/name) for name in [
            'NativeSolarMcParticleMrtRenderer.java','NativeSolarFieldOriginAdapter.java','NativeSolarMcFrameTargets.java',
            'NativeSolarMcParticleGeometry.java','NativeSolarRoutes.java','NativeSolarWork4LocationSources.java']},
        validation='Static bytes, source joins and API/formula text review only. No expression evaluation, shader compilation, Java execution, native execution, GL or game test.',
        runtime_admitted=False, whole_skill_test_allowed=False)
    base.save(args.out/'report.json', report)
    print(base.ref(args.out/'report.json'))


if __name__ == '__main__':
    main()
