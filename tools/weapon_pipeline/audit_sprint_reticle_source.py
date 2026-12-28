"""Reproduce the sprint activity -> HUD state -> caret source evidence.

Separates source identity, old native consumers, MC adaptation and live-game
verification. The latest executable is not implied by an old native trace.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import struct
from pathlib import Path

from decode_action_selectors import fnv
from hud_mc_reticles import compile_program
from hud_settings import decode_wrapper
from inspect_clips import array
from source_motion import component_body, read, sha, write


def u32(data, at):
    return struct.unpack_from('<I', data, at)[0]


def audit(root):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    fingerprints = {}
    def raw(relative):
        data = (_project_path(root / relative)).read_bytes()
        fingerprints[relative] = sha(data)
        return data

    activity = raw('old_caret_ability_owners/80B81789.bin')
    assert u32(activity, 8) == int(fnv('sprint'), 16)
    components = array(activity, 0x10, 12)
    assert any(u32(activity, at) == 0x80BC3572 for at in components)
    component = raw('old_caret_sandbox_owners/80BC3572.bin')
    body, schema = component_body(component)
    assert schema == 0x808044E0
    assert u32(component, body + 0x1D8) == 0x80BAA2A9
    wrapper_data = raw('old_wrappers/80BAA2A9.bin')
    pairs = array(wrapper_data, 8, 4)
    wrapper = decode_wrapper(wrapper_data, u32(wrapper_data, pairs[0]-8))
    assert wrapper['program'] == '80BFCA74'
    old = raw('old_hud_programs/80BFCA74.bin')
    latest = raw('latest_global_wrappers/raw/80A68014.bin')
    alias = raw('raw/80C39FD5.bin')
    assert latest == alias
    # Every differing word is an explicitly listed format identifier or the
    # constant/output opcode pair. Positions, flags, constants and links match.
    format_changes = {0x80809FBD: 0x80809FB8, 0x80804791: 0x80803BD8,
                      0x80804796: 0x80803BDD, 0x8080479E: 0x80803BE5,
                      0x8080479D: 0x80803BE4, 0x003E0034: 0x004C0042}
    assert len(old) == len(latest) and len(old) % 4 == 0
    differences = []
    for at in range(0, len(old), 4):
        a, b = u32(old, at), u32(latest, at)
        if a != b:
            assert format_changes.get(a) == b, (hex(at), hex(a), hex(b))
            differences.append(dict(offset=at, old=f'{a:08X}', latest=f'{b:08X}'))

    defaults = read(_project_path(root / 'shared_hud_defaults.json'))
    slot = next(s for s in defaults['slots'] if s['link']['field'] == 'field_140')
    assert slot['wrapper']['program'] == '80A68014'
    program = next(p for p in defaults['programs'] if p['tag'] == '80A68014')
    assert program['source_sha256'] == sha(latest)
    assert not any(e['inputs'] for e in program['expressions'])
    compiled, textures, omitted = compile_program(program)
    assert compiled and not textures and not omitted
    evidence = dict(
        method='Follow known HUD consumers and their typed source owners; no shape filter',
        old_sprint_activity=dict(tag='80B81789', name_field_offset=8,
            name_hash=fnv('sprint'), matching_name='sprint', component='80BC3572',
            component_list_offset=0x10, component_list_stride=12,
            component_schema=f'{schema:08X}', component_body_offset=body,
            hud_state_relative_offset=0x1D8, wrapper='80BAA2A9', program='80BFCA74'),
        old_native_consumers=dict(build='SK2999',
            hud_builder='00D896D0', weapon_merge_call='00D8971C',
            subsequent_dynamic_merge_call='00D897A9', dynamic_merge='00D88D70',
            dynamic_list_dispatch='0186AC60', dynamic_entry_dispatch='0186A960',
            ability_hud_merge='00B97C10', ability_definition_field='1D8',
            native_callback_pointer_rva='01D05F20', callback='00B97C10',
            activation='instance+640 nonzero OR selected activity controller is active',
            activation_helpers=['00B9D6D0', '00E94F70'],
            settings_merge='00DE7D30',
            warning='Concrete list-to-callback binding has not been executed; this is static consumer evidence.'),
        latest=dict(program='80A68014', byte_identical_alias='80C39FD5',
            shared_component='80A6801A', shared_wrapper='80A68015',
            shared_component_relative_field='140',
            all_old_latest_word_differences_are_format_identifiers=True,
            format_differences=differences,
            screenshot_comparison='shared_hud_defaults.png',
            visual_matches_user_sprint_references=True,
            latest_sprint_activity_owner_resolved=False),
        selection_corrections=[
            '80C39FD5 was already decoded in sandbox-programs.json; its source activation had not been resolved.',
            '80A68014 and 80C39FD5 are byte-identical aliases; do not search a new glyph for each weapon.',
            '80A9F018 is a different textured caret. Its bow-name preimage is not proof for excluding it.',
            'B35260 is a generic interface dispatcher, not a sprint predicate without receiver identity.',
            'DE7D30 does not update the accumulated program guard. Priority 100 alone does not prove final selection.',
            'The shared default timer path is distinct from the named sprint activity HUD override.'],
        original_resource_identity_supported=True,
        full_latest_state_machine_verified=False, live_game_trace_performed=False,
        minecraft_resources_modified=False, source_sha256=fingerprints)
    export = dict(schema=1, state='sprint', source_program=compiled,
                  source_identity_basis='Old named sprint activity plus unchanged latest geometry and user screenshots',
                  latest_aliases=['80A68014', '80C39FD5'],
                  textures=[], original_runtime_state_machine_ported=False,
                  mc_state_switch_policy='Use Minecraft sprint state; this is an explicit MC adaptation',
                  installed=False)
    return evidence, export


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root', type=Path)
    args = parser.parse_args()
    evidence, export = audit(args.root)
    write(args.root / 'sprint_source_conclusion.json', evidence)
    write(args.root / 'shared_sprint_reticle.json', export)
    print(dict(old_activity=evidence['old_sprint_activity']['tag'],
               latest_program=export['source_program']['source_tag'],
               primitives=len(export['source_program']['primitives']), textures=0,
               installed=export['installed']))
