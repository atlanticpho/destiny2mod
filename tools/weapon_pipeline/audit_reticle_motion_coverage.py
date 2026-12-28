"""Inventory the actual registered reticle consumers, without changing assets."""
import argparse
from collections import Counter
from pathlib import Path
from source_motion import read, write, sha


def audit(resources):
    resources = Path(resources)
    assets = resources/'assets'
    pack = assets/'destiny2_gunpack'
    registry = read(assets/'destiny2mod/generated_weapons.json')
    items = [(r['id']+'_gun', r['gun_id']) for r in registry]
    # These are real separate registrations, including aliases of generated IDs.
    items += [('sweetbusiness_gun', 'destiny2_gunpack:weapon_1345867570'),
              ('sunshot_gun', 'destiny2_gunpack:weapon_2907129557'),
              ('mountaintop_gun', 'destiny2_gunpack:mountaintop'),
              ('mindbenders_gun', 'destiny2_gunpack:mindbendersambition')]
    by_id = {}
    for item, gun in items:
        by_id.setdefault(gun, []).append(item)
    result = []
    for gun, registered_items in sorted(by_id.items()):
        namespace, slug = gun.split(':')
        index_path = assets/namespace/'index/guns'/(slug+'.json')
        index = read(index_path)
        display_id = index['display'].split(':')[-1]
        display_path = assets/namespace/'display/guns'/(display_id+'.json')
        display = read(display_path)
        model_id = display['model'].split(':')[-1]
        geometry_path = assets/namespace/'geo_models'/(model_id+'.json')
        geometry = read(geometry_path)
        bones = {b['name']: b for b in geometry['minecraft:geometry'][0]['bones']}
        chain, target = [], 'muzzle_flash'
        while target in bones and target not in chain:
            chain.insert(0, target)
            target = bones[target].get('parent')
        state_machine = display.get('state_machine')
        native = state_machine in ('destiny2_gunpack:native_source_state_machine',
                                   'destiny2_gunpack:mountaintop_source_state_machine')
        profile_slug = display.get('state_machine_param', {}).get('native_profile', gun).split(':')[-1]
        runtime_path = pack/'native'/(profile_slug+'_runtime.json')
        runtime = read(runtime_path) if native and runtime_path.exists() else None
        ads_action = next((a for a in runtime['selectors']['actions']
                           if 'iron_sight_idle' in a.get('names', [])), None) if runtime else None
        choices = sorted({c['clip'] for group in ads_action.get('choices', []) for c in group}) if ads_action else []
        ads = display.get('crosshairs', {}).get('ads')
        hud_layers = (ads or {}).get('layers', [])
        source_mesh = [i for i, layer in enumerate(hud_layers)
                       if layer.get('native_material') and layer.get('source_mesh')]
        other_hud = [i for i in range(len(hud_layers)) if i not in source_mesh]
        lens_path = pack/'native'/(slug+'_lens.json')
        lens = read(lens_path) if lens_path.exists() else {'layers': []}
        bone_layers, optical = [], []
        for number, layer in enumerate(lens.get('layers', [])):
            anchor = layer.get('aim_anchor')
            program = layer.get('program')
            selected = [b for b in layer.get('bones', []) if b in bones]
            gain = layer.get('ads_gain', [1])
            active_ads = bool(gain and gain[-1] > 0)
            info = dict(index=number, program=program, glyph_variant=layer.get('glyph_variant'),
                        bones=selected, original_bone_count=len(layer.get('bones', [])),
                        full_ads_gain=gain[-1] if gain else None,
                        authored_eye=layer.get('eye_aligned', False), aim_anchor=anchor)
            bone_layers.append(info)
            # Matches captureOptic priority exactly. No optic => generic depth;
            # a body/emission material does not become a missing sight.
            if active_ads and selected and (program in ('d2_lens_radial_cube_v1', 'd2_lens_gear_cube_v1')
                    or anchor and anchor.get('bone') in selected):
                optical.append(number)
        can_capture = native and runtime is not None and bool(choices) and len(chain) >= 2
        if ads and ads.get('hide'):
            hud_mode = 'authored_ads_hidden'
        elif source_mesh:
            hud_mode = 'source_material_and_source_mesh'
        elif ads and (ads.get('source_program') or ads.get('source_program_ref')):
            hud_mode = 'screen_program_without_weapon_motion'
        elif other_hud:
            hud_mode = 'atlas_rectangle_without_weapon_motion'
        elif display.get('show_crosshair', False):
            hud_mode = 'legacy_centered_fallback'
        else:
            hud_mode = 'no_ads_hud_requested'
        problems = []
        if source_mesh and not can_capture:
            problems.append('Visible source mesh lacks a usable authored ADS capture')
        if any(b['original_bone_count'] != len(b['bones']) for b in bone_layers):
            problems.append('A registered bone material refers to a missing geometry bone')
        result.append(dict(gun_id=gun, registered_items=registered_items, type=index.get('type'),
            state_machine=state_machine, native_source_reference=native,
            runtime=str(runtime_path.resolve()) if runtime else None,
            authored_ads_candidates=choices, muzzle_parent_chain=chain[:-1],
            shared_capture_available=can_capture, ads_hud_mode=hud_mode,
            source_mesh_hud_layers=source_mesh, other_hud_layers=other_hud,
            hud_motion_applied=can_capture and hud_mode=='source_material_and_source_mesh',
            physical_bone_layers=bone_layers, physical_optic_motion_candidates=optical,
            no_physical_optic_uses_generic_depth=not bool(optical),
            expected_ads_visibility=('hidden' if hud_mode in ('authored_ads_hidden', 'no_ads_hud_requested') else 'shown'),
            legacy_uncovered=not native and index.get('type')!='sword',
            problems=problems,
            evidence=dict(index=str(index_path.resolve()), display=str(display_path.resolve()),
                geometry=str(geometry_path.resolve()), display_sha256=sha(display_path.read_bytes()),
                lens_profile=str(lens_path.resolve()) if lens_path.exists() else None)))
    sources = ['client/render/AdsReticleMotion.java', 'client/render/NativeWeaponInstance.java',
               'client/render/NativeReticleRenderer.java', 'client/render/NativeLensRenderer.java',
               'client/event/FirstPersonRenderGunEvent.java', 'client/event/RenderCrosshairEvent.java']
    java = resources.parent/'java/com/atlanticpho/destiny2mod'
    return dict(schema=1, scope='Current source registry and real renderer gates; no client execution',
        registered_items=len(items), unique_gun_ids=len(result),
        counts=dict(ads_hud_modes=dict(Counter(r['ads_hud_mode'] for r in result)),
                    shared_capture_available=sum(r['shared_capture_available'] for r in result),
                    hud_motion_applied=sum(r['hud_motion_applied'] for r in result),
                    legacy_uncovered=sum(r['legacy_uncovered'] for r in result),
                    actual_coverage_problems=sum(bool(r['problems']) for r in result)),
        paths=dict(first_person_capture='RenderHand -> NativeSource adsReferenceAnimation -> AdsReticleMotion.capture',
                   source_mesh_hud='RenderCrosshairEvent -> NativeReticleRenderer sourceMesh branch -> offset at aim>.9',
                   bone_material='Bedrock mesh traversal -> NativeLensRenderer.capture using actual bone pose',
                   fixed_hud='Legacy/rectangle/source HUD primitives intentionally do not consume physical optic offset'),
        timing=dict(ads_offset_has_tick_or_time_sampling=False,
                    ads_offset_has_rounding_or_smoothing=False,
                    capture_cleared_each_render_frame=True,
                    weapon_identity='same stack OR same item+nonempty instance UUID+gunId; also slot/world guarded'),
        source_fingerprints=[dict(path=str((java/s).resolve()), sha256=sha((java/s).read_bytes())) for s in sources],
        weapons=result)


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--resources', type=Path, default=Path('src/main/resources'))
    parser.add_argument('--output', type=Path, required=True)
    args=parser.parse_args()
    report=audit(args.resources)
    write(args.output, report)
    print(report['counts'])
