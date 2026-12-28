"""Export only each super actor's original, typed CUI programs.

The source root contains named current-build read_tags rounds, not weapon
templates. Unresolved named inputs omit their actual primitive; no zero value,
gun spread, charge duration or substitute graphic is supplied.
"""
import argparse
import hashlib
import json
from pathlib import Path
import struct
import sys

ROOT = Path(__file__).resolve().parents[3]
sys.path.insert(0, str(ROOT / 'tools/weapon_pipeline'))
from inspect_clips import array
from source_motion import component_body
from hud_program_links import overrides
from hud_settings import decode_wrapper
from hud_graphics import expressions
from hud_primitives import primitives
from hud_mc_reticles import compile_program

ACTORS = {
    'golden': ('80C2E045', '80A5BFFA', ('80A5BFF8', '80A5BFF9'), '80C36C44'),
    'hammer_of_sol': ('80C2FAAB', '80C2FAA6', ('80C2FA70', '80C2FA70'), '80C2FA6F'),
    'burning_maul': ('80C2F2E9', '80C2F282', ('80C2F281', None), '80C2F280'),
}
INVENTORY = {
    375052469: ('golden_deadshot', 'golden'), 375052468: ('golden_marksman', 'golden'),
    2747500761: ('hammer_of_sol', 'hammer_of_sol'), 2747500760: ('burning_maul', 'burning_maul'),
    2274196886: ('daybreak', None), 2274196887: ('well_of_radiance', None),
    2274196884: ('song_of_flame', None), 375052471: ('blade_barrage', None),
    2722573682: ('spectral_blades', None), 2021620139: ('glacial_quake', None),
    4260353952: ('sentinel_shield', None), 4260353953: ('ward_of_dawn', None),
    1081893461: ('chaos_reach', None), 3683904166: ('winters_wrath', None),
    1656118680: ('nova_warp', None), 2722573683: ('deadfall', None),
    2722573681: ('moebius', None), 1656118681: ('nova_vortex', None),
    1656118682: ('nova_cataclysm', None), 3769507632: ('gathering_storm', None),
    2625980631: ('silence_squall', None), 4260353955: ('twilight_arsenal', None),
    3769507635: ('storms_edge', None),
}


def sha(data): return hashlib.sha256(data).hexdigest()


class Source:
    def __init__(self, root):
        self.records = {}
        for receipt in sorted(Path(root).glob('*/raw/extraction_*.json')):
            for record in json.loads(receipt.read_text('utf-8-sig')):
                if record['status'] != 'extracted': continue
                if record['source_version'] != '245114.26.10.13.2000.v500_live.main':
                    raise ValueError('Super HUD source version differs')
                old = self.records.setdefault(record['hash'], (receipt.parent, record))
                if old[1]['sha256'] != record['sha256']:
                    raise ValueError('Ambiguous current source identity')

    def get(self, tag, schema):
        folder, rec = self.records[tag]
        data = (folder / (tag + '.bin')).read_bytes()
        if rec['class'] != schema or len(data) != rec['bytes'] or sha(data) != rec['sha256']:
            raise ValueError('Super HUD source identity differs: ' + tag)
        if struct.unpack_from('<Q', data)[0] != len(data):
            raise ValueError('Super HUD source bounds differ: ' + tag)
        return data


def export(source_root, output):
    source = Source(source_root)
    runtime_configs=[]
    implemented={}
    for name in ('guardian_native_roaming_supers.json','guardian_native_super_gameplay.json'):
        path=ROOT/'src/main/resources/data/destiny2mod'/name
        raw=path.read_bytes()
        for row in json.loads(raw)['entries']:
            inventory=row['inventory_hash']
            if inventory in implemented:raise ValueError('Ambiguous implemented super inventory')
            implemented[inventory]=row['behaviour']
        runtime_configs.append(dict(path='data/destiny2mod/'+name,sha256=sha(raw)))
    if implemented!={key:value[0] for key,value in INVENTORY.items()}:
        raise ValueError('Implemented super inventory changed; account for its own original HUD before exporting')
    programs, owners = {}, {}
    for name, (actor, component, wrappers, program) in ACTORS.items():
        actor_data = source.get(actor, '80809AD8')
        rows = array(actor_data, 8, 12)
        if not rows or struct.unpack_from('<I', actor_data, rows[0]-8)[0] != 0x80809ACD:
            raise ValueError('Original actor component list differs')
        if component not in [f'{struct.unpack_from("<I", actor_data, r)[0]:08X}' for r in rows]:
            raise ValueError('HUD component is not owned by this super actor')
        data = source.get(component, '80809B06')
        body, schema = component_body(data)
        if schema != 0x80802CF4 or array(data, body+0x318, 0x2a8):
            raise ValueError('Super HUD needs an actual selected content row')
        links = overrides(data)
        if tuple(x['target'] for x in links) != wrappers:
            raise ValueError('Original super HUD wrapper selection differs')
        settings = []
        for wrapper in dict.fromkeys(w for w in wrappers if w):
            raw = source.get(wrapper, '8080325A')
            decoded = decode_wrapper(raw)
            if decoded['program'] != program:
                raise ValueError('Original wrapper program differs')
            settings.append(dict(wrapper=wrapper, sha256=sha(raw), **decoded))
        raw = source.get(program, '80803BC8')
        expr = expressions(raw)
        bindings = dict(status='decoded', **primitives(raw, len(expr)))
        if any(p['image_container'] != 0xffffffff for p in bindings['primitives']):
            raise ValueError('Texture closure must be exported before admitting this program')
        graphic = dict(tag=program, source_sha256=sha(raw), reference_extent=struct.unpack_from('<H', raw, 8)[0],
                       expressions=expr, primitive_bindings=bindings,
                       layers=[dict(offset=p['offset'], textures=[]) for p in bindings['primitives']])
        compiled, textures, omitted = compile_program(graphic)
        if not compiled or textures:
            raise ValueError('No exact original super primitive can be exported')
        if name != 'burning_maul' and omitted:
            raise ValueError('Previously complete super HUD lost a primitive')
        if name == 'burning_maul' and (len(omitted) != 2 or len(compiled['primitives']) != 1
                or sorted({i for p in omitted for i in p.get('unknown_inputs', [])}) != ['714219A9', 'C33EAB31']):
            raise ValueError('Maul actual unresolved input boundary changed')
        programs[name] = compiled
        owners[name] = dict(actor=actor, actor_sha256=sha(actor_data), component=component,
                           component_sha256=sha(data), wrappers=settings, program=program,
                           source_primitives=len(bindings['primitives']), admitted_primitives=len(compiled['primitives']),
                           omitted_primitives=omitted, complete=not omitted,
                           anchor='screen_center', gun_pose_input=False, synthetic_shot_bloom=False)
    # This actual actor has null slots. This is an unresolved inherited/default
    # branch, not evidence that the source game deliberately has no reticle.
    daybreak = source.get('80A5A9F9', '80809B06')
    if any(x['target'] for x in overrides(daybreak)):
        raise ValueError('Daybreak direct HUD source changed; resolve it before export')
    entries = []
    for inventory, (behaviour, program) in INVENTORY.items():
        status = 'original_complete' if program and owners[program]['complete'] else (
                 'original_partial_unbound_inputs' if program else 'source_program_unresolved')
        entries.append(dict(inventory_hash=inventory, behaviour=behaviour, program=program, status=status,
                            startup_program=None, startup_status='original_startup_selector_unresolved'))
    catalog = dict(schema=1, source_version='245114.26.10.13.2000.v500_live.main', runtime_inventory_coverage=runtime_configs, programs=programs,
                   owners=owners, entries=entries,
                   daybreak_direct_null=dict(actor='80A5AA11', component='80A5A9F9',
                       component_sha256=sha(daybreak), meaning='inherit_or_default_unresolved_not_no_reticle'),
                   selection='authoritative_roaming_inventory_or_matching_accepted_cast_identity',
                   unresolved_policy='suppress_unrelated_weapon_reticle_during_consuming_super_or_accepted_cast',
                   non_consuming_roaming='retain_actual_equipped_weapon_HUD_outside_cast',
                   live_verified=False)
    output = Path(output)
    output.parent.mkdir(parents=True, exist_ok=True)
    content = (json.dumps(catalog, ensure_ascii=False, indent=2)+'\n').encode('utf8')
    output.write_bytes(content)
    print(json.dumps(dict(catalog=str(output), sha256=sha(content), inventories=len(entries),
                          programs=len(programs), complete_inventories=3, partial_inventories=1,
                          copied_textures=0, live_verified=False)))


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--source-root', type=Path, required=True)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    export(args.source_root, args.output)
