"""Bounded readback of the packaged Golden TP GPU contract; never edits live assets."""
import collections
import hashlib
import json
from pathlib import Path
import struct
import sys
import zipfile

import numpy as np

ROOT = Path(__file__).resolve().parents[2]
WORK = ROOT.parent / 'destiny2mod-workspace/research/runs/hunter-skills-20261022'
OUT = WORK / 'patches/presentation-tp1'
sys.path.insert(0, str(ROOT / 'tools'))
from artifact_store import ArtifactStore


def sha(value):
    return hashlib.sha256(value).hexdigest()


def ref(path):
    path = Path(path)
    return dict(path=str(path), sha256=sha(path.read_bytes()), bytes=path.stat().st_size)


def matrix(srt):
    x, y, z, w, tx, ty, tz, scale = srt
    result = np.eye(4)
    result[:3, :3] = np.array([
        [1 - 2*(y*y+z*z), 2*(x*y-z*w), 2*(x*z+y*w)],
        [2*(x*y+z*w), 1 - 2*(x*x+z*z), 2*(y*z-x*w)],
        [2*(x*z-y*w), 2*(y*z+x*w), 1 - 2*(x*x+y*y)]]) * scale
    result[:3, 3] = [tx, ty, tz]
    return result


def run():
    candidate = WORK / 'candidate-final3/destiny2mod-1.0.0.jar'
    store = ArtifactStore()
    store.depend_on([candidate, WORK / 'golden-source/qa-fix2'])
    token = store.reserve('hunter-golden-presentation', [OUT])
    OUT.mkdir(parents=True)
    with zipfile.ZipFile(candidate) as z:
        pinned = {}

        def data(resource):
            namespace, relative = resource.split(':', 1)
            name = f'assets/{namespace}/{relative}'
            payload = z.read(name)
            pinned[resource] = dict(sha256=sha(payload), bytes=len(payload))
            current = ROOT / 'src/main/resources' / name
            assert current.read_bytes() == payload, f'Live Golden resource drift: {resource}'
            return payload

        def read(resource):
            return json.loads(data(resource))

        def verified(pin):
            payload = data(pin['resource'])
            assert sha(payload) == pin['sha256']
            if 'bytes' in pin:
                assert len(payload) == pin['bytes']
            return payload

        catalog_resource = 'destiny2mod:native_skills/hunter_golden/source_run1/catalog.json'
        catalog = read(catalog_resource)
        assert pinned[catalog_resource]['sha256'] == 'c5e488f0ae61b0d7806391c4c4938cd0cde41d36a9c0ffaf5ae1d31008a65ea6'
        model = json.loads(verified(catalog['models']['80C3342C']))
        buffers = {}
        for tag, value in catalog['model_buffers'].items():
            verified(value['header'])
            buffers[tag] = verified(value['payload'])
        vertices = np.frombuffer(buffers['80A5BFED'], dtype='<i2').reshape(-1, 12)
        indices = np.frombuffer(buffers['80A5BFF0'], dtype='<u2')
        assert vertices.shape[0] * 4 == len(buffers['80A5BFEF'])
        assert buffers['80C3A649'] == b'\xff'*4
        normalized = np.maximum(vertices[:, :4].astype(np.float32)/np.float32(32767), -1)
        source_multiplier = struct.unpack('<f', bytes.fromhex('33feff46'))[0]
        bones = np.trunc(normalized[:, 3]*np.float32(source_multiplier)).astype(np.int32)
        decode = np.array(model['source_model_translation'])
        positions = np.ones((len(vertices), 4))
        positions[:, :3] = normalized[:, :3]*decode[3]+decode[:3]
        parts = []
        selected = []
        allowed = {'80C33417', '80C3341F', '80C33424'}
        for mesh in model['meshes']:
            for part in mesh['parts']:
                if part['lod'] != 'MainGeom0' or part['render_stage'] not in (0, 7):
                    continue
                seq = indices[part['index_offset']:part['index_offset']+part['index_count']]
                own = np.unique(seq[seq != 65535])
                assert len(seq) == part['index_count'] and int(own.max()) < len(vertices)
                assert part['primitive_type'] == 5 and part['variant_shader_index'] == -1
                tris = 0
                for i in range(2, len(seq)):
                    a, b, c = map(int, seq[i-2:i+1])
                    tris += 65535 not in (a, b, c) and len({a, b, c}) == 3
                row = dict(part=part['part'], material=part['material'], stage=part['render_stage'],
                    indices=len(seq), nondegenerate_index_triangles=tris,
                    unique_vertices=len(own), max_vertex=int(own.max()),
                    bone_counts=dict(collections.Counter(map(int, bones[own]))),
                    selected_without_33426=part['material'] in allowed)
                assert set(row['bone_counts']).issubset(range(8))
                if row['selected_without_33426']:
                    selected.extend(own.tolist())
                parts.append(row)
        own = np.unique(selected)
        assert len(parts) == 6 and len([p for p in parts if p['selected_without_33426']]) == 3
        assert not np.any(np.linalg.norm(vertices[own, 4:7], axis=1) == 0)
        assert not np.any(np.linalg.norm(vertices[own, 8:11], axis=1) == 0)
        stages = []
        for stage in catalog['stages']:
            wrapper = verified(stage['wrapper']).decode()
            verified(stage['original_DXBC'])
            if stage['stage'] == 'Vertex':
                assert stage['ABI']['cbuffers']['C_cb1'] == 32
                assert 'uniform vec4 C_cb1[32];' in wrapper
                assert 'uniform vec4 C_cb1[24];' in verified(stage['original_wrapper']).decode()
            if stage['material'] in ('80C33417', '80C3341F') and stage['stage'] == 'Pixel':
                assert 'discard;' not in wrapper and stage['TFX']['inputs'] == []
            stages.append(dict(material=stage['material'], stage=stage['stage'],
                cbuffers=stage['ABI']['cbuffers'], inputs=stage['TFX']['inputs']))
        v24 = next(s for s in catalog['stages'] if s['material'] == '80C33424' and s['stage'] == 'Vertex')
        assert v24['material_stage']['cbuffer'][3][0] == 1
        for texture in catalog['textures'].values():
            verified(texture['upload_payload'])

        profile = read('destiny2mod:native_skills/hunter/golden_gun/held.json')
        U = json.loads(z.read('data/destiny2mod/native_skill_metric.json'))['source_anchor']['translation_z']/1.62
        # T is the production MC->source axis bridge. R is the explicit inverse
        # bridge from source geometry to the already captured held-local frame.
        T = np.array([[1, 0, 0], [0, 0, -1], [0, 1, 0.]])
        R = np.array([[0, 1, 0], [0, 0, -1], [-1, 0, 0.]])
        assert round(np.linalg.det(T)) == round(np.linalg.det(R)) == 1
        P = np.zeros((4, 4)); f = 1/np.tan(np.deg2rad(70)/2)
        P[0, 0] = f/(16/9); P[1, 1] = f
        P[2, 2] = (500+.05)/(.05-500); P[2, 3] = 2*500*.05/(.05-500); P[3, 2] = -1
        oracle = []; count = 0; max_clip = 0.; max_mc = 0.
        for state in profile['states']:
            verified(state['body'])
            pal = json.loads(verified(state['palette']))
            assert pal['composition_complete'] and pal['fp_suffix_indices'] == list(range(72, 80))
            inverse = np.array([matrix(s) for s in pal['own_inverse_bind_srt']])
            for frame in [pal['frames'][i] for i in sorted({0, len(pal['frames'])//2, len(pal['frames'])-1})]:
                local = np.array([matrix(s) for s in frame['relative_object_srt']]) @ inverse
                for camera, delta in [([0., 2., 0.], [0., 0., 0.]),
                                      ([1e6, 76., -2e6], [0., 0., 0.]),
                                      ([1e6, 76., -2e6], [13., -4., 8.])]:
                    camera = np.array(camera); origin = camera+delta
                    actual = matrix([.1, .2, -.15, np.sqrt(1-.1**2-.2**2-.15**2), .35, -.4, -1.4, 1.])
                    held = np.eye(4); held[:3, :3] = T @ actual[:3, :3] @ R
                    held[:3, 3] = U*T@(camera+actual[:3, 3]-origin)
                    skin = held @ local
                    source_eye = U*T@(camera-origin)
                    float_origin = np.array([.125, -.25, .5])
                    palette = skin.copy(); palette[:, :3, 3] -= source_eye+float_origin
                    source_view = np.eye(4); source_view[:3, :3] = T.T
                    source_view[:3, 3] = U*(origin-camera)
                    source_projection = P.copy(); source_projection[2, 3] *= U
                    VP = source_projection @ source_view
                    transformed = np.einsum('vij,vj->vi', skin[bones[own]], positions[own])
                    shader = np.einsum('vij,vj->vi', palette[bones[own]], positions[own])
                    shader[:, :3] += float_origin
                    expected_clip = transformed @ VP.T
                    # The production rigid adapter places VP*camera in cb12[14].
                    clip = shader[:, :3] @ VP[:, :3].T + VP @ np.r_[source_eye, 1.]
                    mc = positions[own].copy()
                    mc[:, :3] = mc[:, :3] @ R.T/U
                    direct_mc = np.einsum('vij,vj->vi', local[bones[own]], positions[own])
                    direct_mc[:, :3] = direct_mc[:, :3] @ R.T/U
                    direct_mc = direct_mc @ actual.T
                    recovered_mc = transformed[:, :3] @ T/U + origin-camera
                    clip_error = float(np.max(np.abs(clip-expected_clip)))
                    mc_error = float(np.max(np.abs(recovered_mc-direct_mc[:, :3])))
                    assert np.isfinite(clip).all() and clip_error < 1e-9 and mc_error < 1e-9
                    assert np.max(np.abs(clip- U*(direct_mc @ P.T))) < 1e-8
                    max_clip = max(max_clip, clip_error); max_mc = max(max_mc, mc_error)
                    count += len(own)
                oracle.append(dict(phase=state['phase'], source_clip=state['source_clip'], source_time=frame['time_ticks']))

    files = []
    java = 'src/main/java/com/atlanticpho/destiny2mod/'
    for tail in ['client/render/NativeSolarMcMeshRenderer.java', 'client/render/NativeHunterGoldenHeldSource.java',
        'client/render/NativeHunterGoldenPalette.java', 'client/render/NativeHammerOfSolHeldSource.java',
        'client/render/NativeSolarMcSpace.java', 'client/render/NativeSolarMcFrame.java',
        'client/render/NativeSolarMcFrameBindings.java', 'client/render/GuardianPoseSockets.java',
        'client/animation/NativeGuardianGroundPose.java']:
        files.append(ref(ROOT / (java+tail)))
    for tail in ['client/render/NativeSkillMeshRenderer.java', 'client/render/NativeSkillHeldSourceCapture.java',
                 'client/render/NativeSolarMcRenderer.java', 'client/render/NativeSolarSourceAssets.java',
                 'ability/NativeSuperAnimations.java']:
        files.append(ref(WORK / 'candidate-final3/merged' / (java+tail)))
    report = dict(schema=1, scope='read-only c1 packaged Golden + current conditional skin and complete c1 overlay',
        new_java_hunks=[], live_source_mutated=False, client_launched=False, jar_built=False,
        source_inputs=files, resource_pins=pinned, selected_parts=parts,
        submissions_without_33426=dict(opaque=2, transparent=1, unique_vertices=len(own)),
        model_geometry=dict(vb0_stride=24, vb1_stride=4, vertex_count=len(vertices), index_bits=16,
            primitive=5, restart=65535, skin_word='FFFFFFFF', ordinary_source_bone_range=[int(bones[own].min()),int(bones[own].max())],
            bone_palette_rows=[8,31], host_cbuffer_rows=32, native_bound_window_recovered=False),
        material_stages=stages,
        coordinate_oracle=dict(cases=len(oracle)*3, transformed_vertices=count, phases=oracle,
            max_clip_component_error=max_clip, max_mc_position_error=max_mc,
            common_space_origins='camera, camera at large world coordinate, distinct nearby cast origin',
            FP_uses='actual held worldView/projection/cameraOrigin through captureHand; no additional weapon-root translation',
            result='PASS; algebra/CPU original ordinary VS branch, not GL raster or real-client appearance'),
        known_blocker='Pure Golden frame is discarded before held draw by Session empty VFX-cast gate; blade_presentation owns patch',
        remaining_runtime_observations=['Golden-only frame demand creates pending common frame',
            'same-frame TP capture count for inventory family468 and paid branch469 alias',
            '2 opaque draws submit and produce nonzero encoded normal pixels at actual held root',
            '33424 transparent submit may source-discard per real depth;33426 remains gated',
            'FP actual hand capture/projection and TP camera/layer alignment remain visual gates'])
    (OUT/'receipt.json').write_text(json.dumps(report, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    store.complete(token)
    print(json.dumps(dict(result='PASS', receipt=str(OUT/'receipt.json'), parts=len(parts),
        submissions_without_33426=report['submissions_without_33426'], oracle=report['coordinate_oracle']|{'phases':'33 source-frame selections'}), ensure_ascii=False))


def selectors():
    """Check actual socket track admission after the separately verified loader fix."""
    target = OUT/'selector-proof.json'
    candidate = WORK/'candidate-final3/destiny2mod-1.0.0.jar'
    store = ArtifactStore()
    store.depend_on([candidate, OUT/'receipt.json', WORK/'golden-source/qa-fix2'])
    previous = [r for r in store.records() if r['state'] == 'active' and r['paths'] == [str(target)]]
    token = previous[0]['token'] if len(previous) == 1 and not target.exists() else store.reserve('hunter-golden-presentation', [target])
    checked = {}; contexts = []; bindings = []
    required = ['weapon.rotation', 'weapon.position', 'weapon.wrist_source_contract',
                'rightArm.rotation', 'rightArm.bend', 'leftArm.rotation', 'leftArm.bend']
    with zipfile.ZipFile(candidate) as z:
        def resource(name):
            namespace, relative = name.split(':', 1)
            return z.read(f'assets/{namespace}/{relative}')

        def body(clip):
            if clip in checked:
                return
            raw = resource('destiny2mod:guardian_animations/'+clip+'.json')
            data = json.loads(raw)
            tracks = data['tracks']
            assert all(key in tracks for key in required), clip
            timeline = [r[0] for r in tracks['weapon.rotation']]
            for name in ['weapon.position', 'weapon.wrist_source_contract']:
                assert [r[0] for r in tracks[name]] == timeline, (clip, name)
            assert all(row[1:] == [1., 16., 8.] for row in tracks['weapon.wrist_source_contract'])
            assert np.isfinite(np.array(tracks['weapon.position'])).all()
            checked[clip] = dict(sha256=sha(raw), frames=len(timeline), source_clip=data['source_clip'],
                length_ticks=data['length_ticks'], wrist_contract='same-frame [1,16,8]',
                native_inputs_complete=data.get('complete_source_route', False))

        def clips(value):
            if isinstance(value, dict):
                if isinstance(value.get('clip'), str) and value['clip'].startswith('super_layered/'):
                    yield value['clip']
                for child in value.values():
                    yield from clips(child)
            elif isinstance(value, list):
                for child in value:
                    yield from clips(child)

        for name in ['guardian_ground_profiles', 'guardian_airborne_profiles']:
            path = WORK/'golden-source/qa-fix2/resources/assets/destiny2mod'/f'{name}.json'
            table = json.loads(path.read_text(encoding='utf-8'))
            for profile in table['profiles']:
                if profile['context'] not in ['golden_marksman', 'golden_marksman_crouch', 'golden_deadshot', 'golden_deadshot_crouch']:
                    continue
                selected = list(dict.fromkeys(clips(profile)))
                for clip in selected:
                    body(clip)
                contexts.append(dict(table=name, context=profile['context'], selected=selected, table_pin=ref(path)))
        registry = json.loads(resource('destiny2mod:native_skills/hunter/golden_gun/held_bindings.json'))
        assert registry['family_inventory_hash'] == 375052468 and registry['second_branch_family_alias'] == 375052469
        for row in registry['bindings']:
            if row['view'] != 'tp':
                continue
            body(row['body_clip'])
            assert checked[row['body_clip']]['sha256'] == row['body_sha256']
            socket_raw = resource(row['socket_curve'])
            assert sha(socket_raw) == row['socket_sha256']
            socket = json.loads(socket_raw)
            assert socket['locator'] == row['locator'] == 'primary_weapon'
            assert socket['hand'] == row['hand'] == 'right'
            assert socket['target_view'] == 'tp' and socket['body_clip'] == row['body_clip']
            assert row['inventory_hash'] == 375052468
            bindings.append(dict(action=row['action'], body_clip=row['body_clip'],
                body_sha256=row['body_sha256'], socket=row['socket_curve'], socket_sha256=row['socket_sha256']))
        assert [r['action'] for r in bindings] == [144, 186, 187, 188]
    merged = WORK/'candidate-final3/merged/src/main/java/com/atlanticpho/destiny2mod'
    renderer = (merged/'client/render/NativeSkillMeshRenderer.java').read_text(encoding='utf-8')
    family = (merged/'ability/NativeSuperAnimations.java').read_text(encoding='utf-8')
    assert 'case 375052469->375052468L' in family
    assert 'NativeSuperAnimations.heldPropFamily(state.inventoryHash())' in renderer
    assert 'binding.inventoryHash()!=2274196886L' in renderer
    assert 'NativeGuardianGroundPose.presentation(player,partial)' in renderer
    result = dict(schema=1, result='PASS', selected_body_clips=checked, profile_contexts=contexts,
        tp_bindings=bindings, family_alias='375052469 ->375052468, same held actor only; body contexts remain distinct',
        c1_source_pins=[ref(merged/'client/render/NativeSkillMeshRenderer.java'), ref(merged/'ability/NativeSuperAnimations.java')],
        qa_loader_verification=ref(WORK/'golden-source/qa-fix2/loader-verification.json'),
        new_production_hunks=[], requires_assembler='Preserve latest current Daybreak guard, Warlock and equipment261/262 alongside the complete c1 Hunter overlay',
        runtime_capture_contract='owner, paid cast, view and GuardianPoseSockets.frame must all match; no cross-owner fallback',
        live_client_proven=False)
    target.write_text(json.dumps(result, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    store.complete(token)
    print(json.dumps(dict(result='PASS', receipt=str(target), contexts=len(contexts),
        body_clips=len(checked), tp_bindings=len(bindings))))


def empty_groups():
    """Static reader audit of the newly reachable Golden-only common frame."""
    target = OUT/'empty-groups-proof.json'
    renderer = WORK/'patches/presentation-fp1/staged/src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarMcRenderer.java'
    store = ArtifactStore()
    store.depend_on([renderer, OUT/'receipt.json'])
    previous = [r for r in store.records() if r['state'] == 'active' and r['paths'] == [str(target)]]
    token = previous[0]['token'] if len(previous) == 1 and not target.exists() else store.reserve('hunter-golden-presentation', [target])
    assert sha(renderer.read_bytes()) == '7ede0763410a01566c8ac8a8906908786e0dba8c55c699c8be884645f0626161'
    directory = ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'
    proofs = []

    def evidence(path, anchor, fact):
        raw = Path(path).read_bytes(); text = raw.decode('utf-8')
        assert anchor in text
        proofs.append(dict(source=ref(path), line=text[:text.index(anchor)].count('\n')+1,
            anchor=anchor, empty_input_behavior=fact))

    evidence(renderer, 'if(commonSpace==null&&sourceCastsEmpty)',
        'Pure Golden held demand assigns camera-origin commonSpace before the old final mauls.getFirst origin chain. The latter is skipped when commonSpace exists.')
    evidence(renderer, 'targets.capture(camera);',
        'Targets capture, light grid, atmosphere and commonShared are unconditional after valid common camera construction. Cast-frame map lookups occur only within loops over their owning cast lists.')
    evidence(directory/'NativeSolarMcLightFrame.java', 'Frame collect(List<Group> groups',
        'Empty groups skips all registry, viewer, source-light and routed-pose lookups. It still publishes a nonempty 0x70 probe and real current-frame view buffers, then returns an empty light list.')
    evidence(directory/'NativeSolarMcLightRenderer.java', 'addCompute(assets,"80C0D1F5");addCompute(assets,"80C0D1F1");',
        'The two resolve compute stages and all three grid allocations are installed independently of live casts.')
    evidence(directory/'NativeSolarMcLightRenderer.java', 'var snapshot=collector.collect(groups,frame,firstPerson,settings);',
        'prepareGrid clears all three unsigned/floating grid allocations, assembles an empty initial light command list, then resolves/publishes valid three grid views.')
    evidence(directory/'NativeSolarLightGridFrame.java', 'List<Step> steps=new ArrayList<>();for(var command:originalOwnedLightCommands)',
        'An empty initial light command list is allowed. Four cascade D1F5 resolves, three uint unbinds, D1F1 resolve, and three float unbinds are still generated from the valid probe; there is no live-light getFirst.')
    evidence(directory/'NativeSolarMcLightRenderer.java', 'for(var light:prepared.lights().lights())',
        'raster creates and clears diffuse/specular MRTs even with zero lights; skips source-light draws and returns both valid empty contributions.')
    evidence(directory/'NativeSolarMcAtmosphere.java', 'Frame capture(NativeSolarMcFrameBindings.Frame frame',
        'Uses current MC frame fog/exposure and allocated targets only. All sky/transparent scalar bindings are published without a cast registry.')
    evidence(directory/'NativeSolarMcSharedBindings.java', 'var sourceProbe=lights.probe96();',
        'Common shared bindings read the valid probe and exactly three allocated grids; cast offsets are the explicit zero vector for this common frame. Neither a light nor a cast is selected from an empty group.')
    evidence(directory/'NativeSolarMcParticleCollector.java', 'retireAbsent(live);List<Work>works=new ArrayList<>();',
        'Empty views retires prior absent particle owners, leaves work/counters/rasters empty, and enters the same MRT collector with no source clock or registry lookups.')
    evidence(directory/'NativeSolarMcParticleMrtRenderer.java', 'boolean lowPending=false;',
        'Empty raster loop leaves low MRTs and distortion absent and lowPending=false; returns the input scene, null distortion and empty post list. There is no low.get(0) outside a selected/allocated raster branch.')
    evidence(directory/'NativeSolarMcParticleMrtRenderer.java', 'if(rasters.isEmpty())return;',
        'Deferred post-particle rendering exits before reading policy or attempting any post raster.')
    evidence(directory/'NativeSolarMcScreenFrame.java', 'var records=ordering.toArray(NativeSolarAd9eScreen.ScreenRecord[]::new);',
        'Empty views returns empty effects and null colour/radial. Viewer, routes, source programs and payload lookups are inside loops only.')
    evidence(directory/'NativeSolarAd9eScreen.java', 'if (end <= start) return;',
        'The source ordering helper returns immediately for [0,-1]; aggregate sees cursor=-1 and returns zero records without indexing.')
    evidence(directory/'NativeSolarMcScreenRenderer.java', 'if(effects.colour()!=null||effects.radial()!=null)',
        'Empty screen effects and null particle distortion skip colour/radial/custom passes, advance history and return the input scene.')
    evidence(directory/'NativeSolarMcWork39Scene.java', 'for(var row:entries.entrySet())',
        'No source flare entries means no nodeOffsets owner callback. Empty records reach zero-count query stage and no originalDraw loops; other flare families accept their empty cast lists.')
    evidence(directory/'NativeSolarMcColourFeedback.java', 'float[] matrix=new Matrix4f().get(new float[16]);boolean colour=false;',
        'Empty screen/feedback lists retain the explicit identity colour matrix and zero HUD count; the full-view MC composition is still valid and independent of a cast.')
    result = dict(schema=1, result='PASS_STATIC_READER_AUDIT', staged_frame_gate=ref(renderer),
        sourceCastsEmpty=True, goldenHeldFrame=True,
        empty_inputs=['castFrames','offsets','nodeOffsets','lightGroups','screenGroups','particleGroups','per-family frame maps'],
        proofs=proofs, no_new_java_hunks=True, no_client_or_GL_execution=True,
        remaining='Real client must show Golden-only pending frame, same-frame capture, actual GPU submissions and pixels; static empty-group admission is not raster/appearance validation.')
    target.write_text(json.dumps(result, ensure_ascii=False, indent=2)+'\n', encoding='utf-8')
    store.complete(token)
    print(json.dumps(dict(result=result['result'], receipt=str(target), inspected_readers=len(proofs))))


if __name__ == '__main__':
    if sys.argv[1:] == ['selectors']:
        selectors()
    elif sys.argv[1:] == ['empty-groups']:
        empty_groups()
    else:
        run()
