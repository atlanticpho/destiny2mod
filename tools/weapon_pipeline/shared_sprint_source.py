"""Convert the reviewed shared sprint resource by following its source fields.

The profile supplies a source entry point and reviewed identity, never geometry
or a weapon-specific template. Minecraft supplies its own sprint state.
"""
import argparse
import json
import subprocess
from pathlib import Path

from hud_program_links import checked_raw, graphic_program, reference
from hud_settings import decode_wrapper
from source_motion import component_body, read, sha, write

PROFILE = Path(__file__).with_name('profiles') / 'shared_sprint.json'


def load(shared_root, extract=None, profile=None):
    profile = profile or read(PROFILE)
    source = Path(shared_root) / 'hud_sprint_source'
    def get(tag, schema):
        data = checked_raw(source, tag, schema)
        if data is None and extract:
            extract([tag], source)
            data = checked_raw(source, tag, schema)
        if data is None:
            raise ValueError('Shared sprint source missing: '+tag)
        return data
    component = get(profile['component'], 0x80809B06)
    body, schema = component_body(component)
    if f'{schema:08X}' != profile['component_schema'] or schema != 0x808031B6:
        raise ValueError('Unsupported shared HUD component layout')
    if profile['field'] != 'field_140':
        raise ValueError('Unreviewed shared HUD state field')
    link = reference(component, body+0x140, profile['field'])
    if not link['target']:
        raise ValueError('Shared sprint state reference is absent')
    wrapper_data = get(link['target'], 0x8080325A)
    wrapper = decode_wrapper(wrapper_data)
    if not wrapper['program']:
        raise ValueError('Shared sprint state contains no graphics program')
    program_data = get(wrapper['program'], 0x80803BC8)
    if sha(program_data) != profile['reviewed_program_sha256']:
        raise ValueError('Shared sprint source changed; review its state identity before exporting')
    program = graphic_program(source, wrapper['program'])
    from hud_mc_reticles import compile_program
    compiled, textures, omitted = compile_program(program)
    if not compiled or textures or omitted:
        raise ValueError('Shared sprint source conversion is incomplete')
    content = json.dumps(compiled, sort_keys=True, separators=(',', ':')).encode('utf-8')
    return dict(schema=1, profile=profile['profile'],
                resource='destiny2_shared:by_content/hud_'+sha(content), program=compiled,
                evidence=dict(component=profile['component'], field=profile['field'],
                    wrapper=link['target'], program=wrapper['program'],
                    identity=profile['identity_evidence'],
                    source_sha256=dict(component=sha(component), wrapper=sha(wrapper_data), program=sha(program_data))),
                state_switch='mc_sprint_state', latest_native_state_machine_verified=False)


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--shared-root', required=True, type=Path)
    p.add_argument('--extract-missing', action='store_true')
    p.add_argument('--game', default='E:/SteamLibrary/steamapps/common/Destiny 2')
    p.add_argument('--charm', default='D:/download/Charm_Latest')
    p.add_argument('--powershell', default='pwsh')
    a = p.parse_args()
    def extract(tags, source):
        source.mkdir(parents=True, exist_ok=True)
        listing=source/'required_tags.txt'
        listing.write_text('\n'.join(tags)+'\n', encoding='utf-8')
        subprocess.run([a.powershell, '-NoProfile', '-File', str(Path(__file__).with_name('charm_bridge.ps1')),
            '-Action', 'tags', '-TagList', str(listing), '-OutputDirectory', str(source),
            '-GameDirectory', a.game, '-CharmDirectory', a.charm], check=True)
    source = a.shared_root/'hud_sprint_source'
    profile = read(PROFILE)
    if a.extract_missing:
        missing = [t for t in profile['prefetch'] if not all((source/'raw'/f'{t}.{ext}').is_file() for ext in ('bin','json'))]
        if missing: extract(missing, source)
    binding = load(a.shared_root, extract if a.extract_missing else None, profile)
    write(source/'binding.json', binding)
    print(dict(resource=binding['resource'], program=binding['program']['source_tag'], state='sprint'))
