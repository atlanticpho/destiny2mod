"""Inventory selected melee variant overrides without promoting them to casts.

Bounded to the eleven unresolved item rows and their exact 386B local keys.
367A -> 365F -> 3662 -> 365C is source configuration, not an animation
request contract. Shared defaults, callback order and matching action-table
keys remain explicitly unbound. Does not execute the native image or decoder.
"""
import argparse
import json
import sqlite3
import struct
from pathlib import Path

from collect_named_melee_actions import ROOT, EV, ref, save
from trace_player import pointer, resource, u32
from trace_action_graph import typed
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from current_native_schema_index import CurrentSchemaIndex
from probe_current_native_schemas import declared_fields
from source_named_fields import decode_interface_accessor


def need(ok, message):
    if not ok:
        raise ValueError(message)


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--accessor-raw', type=Path, required=True)
    args = ap.parse_args()
    out = args.out.resolve()
    out.mkdir(parents=True, exist_ok=False)
    previous = EV/'remaining_actions_mesh_20261012/actions/modules_fresh_run2/modules.json'
    modules = json.loads(previous.read_bytes())
    inputs = {}

    def read(tag):
        p = Path(modules['inputs'][tag]['path'])
        proof = ref(p)
        need(proof['sha256'] == modules['inputs'][tag]['sha256'], 'Frozen module changed')
        inputs[tag] = proof
        return p.read_bytes()

    n = CurrentNativeIndex()
    schemas = CurrentSchemaIndex(n)
    tags = ('8080367A', '80803679', '8080365F', '8080365E', '80803660',
            '8080365D', '80803662', '80803661', '8080365C', '8080365B',
            '80803691', '80803692', '80803693')
    schema_rows = {tag: dict(identity=schemas.schema(tag),
                        fields=declared_fields(schemas, schemas.schema(tag))) for tag in tags}
    need(schema_rows['80803662']['identity']['declared_value_size'] == 96, '3662 stride changed')
    need(schema_rows['80803661']['identity']['declared_value_size'] == 112, '3661 stride changed')
    source = []
    nested = []
    for item in modules['items']:
        if item['inventory_hash'] == 489583098:
            continue
        for prop in item['properties']:
            for member in prop['members']:
                for mod in member['modifiers']:
                    if mod['value_schema'] not in ('8080367A', '8080367D'):
                        continue
                    b = read(member['hash'])
                    at = mod['value_offset']
                    need(b[at:at+80].hex() == mod['value_raw80_hex'], 'Selected value changed')
                    row = dict(inventory_hash=item['inventory_hash'], contexts=item['contexts'],
                               component=member['hash'], property=prop['property'], modifier=mod)
                    if mod['value_schema'] == '8080367D':
                        row['keys'] = [f'{u32(b,at+off):08X}' for off in (16,20)]
                    else:
                        variant_type, variant_at = resource(b, at+16)
                        row['variant_type'] = f'{variant_type:08X}'
                        row['variant_offset'] = variant_at
                        row['variant_raw64_hex'] = b[variant_at:variant_at+64].hex()
                        if variant_type == 0x8080365F:
                            need(struct.unpack_from('<qII', b, variant_at+16) == (-16,0x80C377D8,0),
                                 'Actual multi-variant export changed')
                            for ordinal, entry in enumerate(typed(b,variant_at+48,96,0x80803662)):
                                target_type, target_at = resource(b,entry+24)
                                candidate = dict(inventory_hash=item['inventory_hash'], component=member['hash'],
                                    local_key=prop['property']['local_parameter_key'], modifier_offset=mod['offset'],
                                    source_variant='8080365F', source_variant_offset=variant_at,
                                    row=ordinal,row_schema='80803662',row_offset=entry,raw96_hex=b[entry:entry+96].hex(),
                                    row_key=f'{u32(b,entry+16):08X}',child_variant_type=f'{target_type:08X}',
                                    child_variant_offset=target_at,child_raw160_hex=b[target_at:target_at+160].hex(),
                                    binding_status='candidate_nested_variant_not_animation_request')
                                if target_type == 0x8080365C:
                                    candidate['child_keys'] = [f'{u32(b,target_at+off):08X}' for off in (48,52)]
                                nested.append(candidate)
                        elif variant_type == 0x8080365C:
                            row['candidate_keys'] = [f'{u32(b,variant_at+off):08X}' for off in (48,52)]
                            row['binding_status'] = 'candidate_selected_variant_not_animation_request'
                    source.append(row)

    # Resolve only the candidate key's exact physical source, never call this a
    # named release. The owning TP table and bank came from the frozen modules.
    lookup = read('80C2FF9C')
    bank_path = EV/'raw/80C2FF98.bin'
    bank = bank_path.read_bytes()
    inputs['80C2FF98'] = ref(bank_path)
    labels = {u32(lookup,o): (o,u32(lookup,o+4)) for o in typed(lookup,8,8,0x808025DB)}
    defs = typed(lookup,24,16,0x808025DC)
    desc = typed(bank,88,48,0x80808BDE)
    handles = typed(bank,8,16,0x80808BDF)
    db = sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    for candidate in nested:
        candidate['physical_candidates'] = []
        for key in sorted(set(candidate.get('child_keys',[]))):
            loc, index = labels[int(key,16)]
            d = defs[index]
            need(u32(lookup,d) == 1, 'Conditional candidate selector needs separate context')
            payload = pointer(lookup,d+8)
            for choice in typed(lookup,payload,8,0x808025E6):
                bi = u32(lookup,choice)
                at = desc[bi]
                h = handles[u32(bank,at+40)]
                need(bank[at+24:at+40] == bank[h:h+16], 'Bank reference changed')
                h64 = struct.unpack_from('<Q',bank,at+32)[0]
                found = db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',
                                   (f'{h64:016X}',)).fetchall()
                need(len({(r[0],r[1]) for r in found}) == 1 and found[0][1] == 0x80808BE0,
                     'Candidate physical animation not unique')
                candidate['physical_candidates'].append(dict(action_key=key,label_offset=loc,definition_offset=d,
                    bank_row=bi,bank_offset=at,bank_raw48_hex=bank[at:at+48].hex(),hash64=f'{h64:016X}',
                    clip_hash=f'{found[0][0]:08X}',packages=[dict(package=r[2],record_offset=r[3]) for r in found],
                    named_skill_binding_verified=False,decode_or_conversion_executed=False))
    db.close()

    accessor_path = args.accessor_raw.resolve()/'80C377D8.bin'
    accessor = decode_interface_accessor(accessor_path.read_bytes())
    need((accessor['definition_interface'],accessor['instance_interface']) == ('80803693','80803692'),
         'Actual variant interface changed')
    need([(r['owner_schema'],r['selector']) for r in accessor['entries']] ==
         [('8080365E',0),('8080365E',1),('80803691',2)], 'Actual source methods changed')
    regs = registrations(n,0x6D30BC,0x6D82B9)
    selected_regs = []
    for tag in ('8080365E','80803691'):
        descriptors = {r['descriptor'] for r in schemas.schema(tag)['native_identities']}
        selected_regs.extend(r for r in regs if r['descriptor'] in descriptors)
    artifacts = []
    for rva in (0x666440,0x666F30,0x660130,0x18836A0,0x66F1E0,0x66F130):
        path = out/'asm'/f'{rva:08X}.asm'
        n.dump(rva,path)
        artifacts.append(ref(path))
    # Both methods iterate 3661's 112B rows. They invoke each child's source
    # callbacks; no parent-key overwrite is asserted from these instructions.
    asserted = []
    for rva, wanted in (
        (0x66654A,'lea r8, [rsi + 0x1020]'),
        (0x66655A,'call 0x140b040c0'),
        (0x1883842,'mov dword ptr [rbx + 0x184], r9d'),
        (0x188384D,'mov dword ptr [rbx + 0x180], ecx'),
        (0x1883869,'mov qword ptr [rbx + 0x188], r9'),
        (0x66F21D,'imul rcx, rax, 0x70'),
        (0x66F24A,'call 0x1418834f0'),
        (0x66F254,'call 0x140233e70'),
        (0x66F16E,'imul rcx, rax, 0x70'),
        (0x66F1A7,'call 0x14029de50'),
        (0x666F95,'mov eax, dword ptr [rdi + 0x1024]'),
        (0x666FAB,'mov eax, dword ptr [rdi + 0x1020]')):
        i = next(n.md.disasm(n.image[rva:rva+15],BASE+rva))
        text = i.mnemonic+' '+i.op_str
        need(text == wanted, f'Original instruction differs {rva:X}: {text}')
        asserted.append(dict(rva=f'{rva:08X}',instruction=text,raw_hex=bytes(i.bytes).hex()))
    save(out/'selected_variant_candidates.json',dict(
        status='bounded_selected_variants_no_new_named_animation_binding',
        source_version=modules['source_version'],source_lock=ref(EV/'source_lock_extended.json'),
        tool=ref(__file__),prior_modules=ref(previous),native_image=ref(n.path),inputs=inputs,
        selected_rows=source,nested_candidates=nested,schemas=schema_rows,
        actual_variant_accessor=dict(source=ref(accessor_path),decoded=accessor,registrations=selected_regs),
        asserted_instructions=asserted,asm=artifacts,
        findings=[
            'Withering Blade local9A86D6A8 selects367A ->365F ->two3662 rows ->nested365C keys1704C36C.',
            'This is an exact selected source configuration, not yet an original body/FP request selection edge.',
            'Its same component367D DBF8E420 belongs to unselected localC6F777FA; that sibling cannot be assigned toWithering Blade.',
            '365E methods66F1E0/66F130 iterate112B3661 rows and invoke nested callbacks. No overwrite of34B1+1020/+1024 is established.',
            'The separate367A state branch writes+180/+184/+188, while666F30 returns+1020/+1024. These are not the same fields.'
        ],confirmed=dict(new_named_animation_bindings=0,decoder_executed=False,converted=False,
                         runtime_registry_changed=False,Blockbench_changed=False,game_executed=False),
        boundary='Stop at the source-selected nested variant and original callback loops. No generic consumer graph or ammo sink traversal.'))
    print(json.dumps(dict(selected_override_rows=len(source),nested_candidate_rows=len(nested),new_named_bindings=0)))


if __name__ == '__main__':
    main()
