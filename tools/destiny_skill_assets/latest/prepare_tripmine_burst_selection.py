"""Freeze the selected Tripmine burst's consumers without changing its visuals.

Read the current frozen native image and original BIN declarations afresh.
Decode CPU/parameter programs afresh, then compare with the frozen source_run8
assets. No old report supplies group admission or program-input conclusions.
This exports source evidence only; it never executes a native/CPU/TFX program,
starts Minecraft, or changes production assets.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import hashlib
import json
import sqlite3
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'build/weapon-tools/python')),
               str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]

import prepare_tripmine_continuation as t
from divinity_current_native_index import BASE, CurrentNativeIndex
from source_object_channels import component
from stage_solar_grenade_light_inputs import parameters
from trace_player import resource

S = t.SOURCE
ASSETS = _project_path(ROOT/'src/main/resources/assets')
CATALOG = ASSETS/'destiny2mod/native_skills/tripmine_full/source_run8/catalog.json'
CATALOG_SHA = '77426d25274651b7d61c4173c3f2c91b84e4138e56d3711f8053b6d606e93eb9'
OUT = S/'burst_selection_run1'
PARTICLES = ('80C44B5C', '80C44B5E', '80C44B63')
PARAMETERS = ('80C3C3EC', '80C3C3EE', '80C36BA8',
              '80C3C3F3', '80C3C3F4', '80C3C3F6', '80C3C3F7')
NATIVE_READERS = {
    0xBDE0F7: 'mov r9d, dword ptr [r14 + 0x1b8]',
    0xBDE15F: 'call 0x14160e8e0',
    0xBDE171: 'call 0x140cd2dc0',
    0xBDE1A6: 'call 0x1400db8c0',
    0xBDE1AB: 'mov dword ptr [rdi + 0x20], ebx',
    0xBDE1B4: 'call 0x140cd25f0',
    0xBDE1C1: 'call 0x140636f30',
    0xBDE1EC: 'or dword ptr [rbp], 8',
    0xBDE1F0: 'lea rdx, [r14 + 0x3f8]',
    0xBDE1FD: 'call 0x1400e01b0',
    0xBDE202: 'lea rdx, [r14 + 0x3d0]',
    0xBDE20F: 'call 0x1400e01b0',
    0xBF0B02: 'call 0x140bde040',
}


def require(condition, message):
    if not condition:
        raise ValueError(message)


def pin(path):
    path = _project_path(Path(path)).resolve()
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def named_channels(node):
    """CPU op=channel and TFX kind=object_channel are distinct AST encodings."""
    result = set()
    if isinstance(node, dict):
        if node.get('op') == 'channel' or node.get('kind') == 'object_channel':
            require(isinstance(node.get('key'), str), 'Named read lost its original key')
            result.add(node['key'])
        for value in node.values():
            result.update(named_channels(value))
    elif isinstance(node, list):
        for value in node:
            result.update(named_channels(value))
    return sorted(result)


def require_no_channels(node, label):
    channels = named_channels(node)
    require(not channels, f'{label}: newly consumed named channels require review: {channels}')
    return channels


def asset(ref):
    path = ASSETS/ref['resource'].replace(':', '/', 1)
    data = path.read_bytes()
    require(len(data) == ref['bytes'] and hashlib.sha256(data).hexdigest() == ref['sha256'],
            'Frozen staged bytes changed: '+str(path))
    return path, data


def group_rows(raw):
    result = []
    for node in t.base.sequence_nodes(raw):
        if node['group'] != 'group':
            continue
        at = node['offset']
        kind, repeats, forever, selector = raw[at+28:at+32]
        require(kind == 1, 'C44B68 group is no longer the selected parallel group')
        # The source group declares its start/finish predicate as relative
        # pointers. A zero pointer is absence; an all-zero decoded value is not.
        predicates = [struct.unpack_from('<q', raw, at+field)[0] for field in (48, 56)]
        require(predicates == [0, 0], 'C44B68 group acquired a predicate')
        count = t.base.u32(raw, at+32)
        relative = struct.unpack_from('<q', raw, at+40)[0]
        first = at+56+relative
        require(0 <= first <= len(raw) and first+count*4 <= len(raw), 'Group children leave source')
        result.append(dict(index=node['index'], offset=at, schema=node['schema'],
            source_definition64=raw[at:at+64].hex(), kind=kind,
            flags=t.base.u32(raw, at+8), parent_packed=t.base.u32(raw, at+4),
            delay_range=list(struct.unpack_from('<2f', raw, at+12)),
            duration_range=list(struct.unpack_from('<2f', raw, at+20)),
            repeat_count=repeats, repeat_forever=bool(forever), selector=selector,
            start_predicate=None, finish_predicate=None, channel_gate=None,
            children=list(struct.unpack_from(f'<{count}I', raw, first))))
    require([r['children'] for r in result] == [[1, 65537, 65536], [131072],
            [131073, 196609, 262145, 327681, 393217, 458753]], 'Burst parallel membership changed')
    return result


def selected_works(raw):
    rows, auxiliaries, particles = [], [], []
    for node in t.base.sequence_nodes(raw):
        if node['group'] != 'work':
            continue
        at = node['offset']; kind = raw[at+28]
        row = dict(index=node['index'], offset=at, schema=node['schema'], kind=kind,
            flags=t.base.u32(raw, at+8), parent_packed=t.base.u32(raw, at+4),
            delay_range=list(struct.unpack_from('<2f', raw, at+12)),
            duration_range=list(struct.unpack_from('<2f', raw, at+20)))
        if kind == 4:
            count = t.base.u32(raw, at+0x28)
            start = at+0x40+struct.unpack_from('<q', raw, at+0x30)[0]
            require(count == 1 and 0 <= start <= len(raw)-24, 'Burst particle row changed')
            declared = t.base.u32(raw, start)
            header = start+16+struct.unpack_from('<q', raw, start+8)[0]
            require(t.base.u32(raw, header) == 0x80800009
                    and t.base.u32(raw, header-8) == declared, 'Work4 selector declaration changed')
            selectors = list(raw[header+8:header+8+declared])
            require(selectors == [1] and struct.unpack_from('<i', raw, start+20)[0] == -1,
                    'Burst now selects another route or a dynamic particle')
            tag = f'{t.base.u32(raw, start+16):08X}'
            particles.append(tag)
            row.update(particle=tag, selectors=selectors, particle_row=start,
                       particle_original24=raw[start:start+24].hex())
        elif kind in (23, 33, 39):
            tag = f'{t.base.u32(raw, at+(0x28 if kind == 23 else 0x24)):08X}'
            row['resource'] = tag
            path = S/'explosion_auxiliary/raw'/(tag+'.bin')
            data = path.read_bytes()
            if kind == 39:
                tags = [f'{t.base.u32(data, 0x18):08X}']
                tags += [f'{t.base.u32(data, p+4):08X}' for p in t.base.array(data, 0x20, 12)]
            else:
                tags = [f'{t.base.u32(data, p):08X}' for p in ((0xE8, 0xEC) if kind == 33 else (0x40, 0x44))]
            auxiliaries.append(dict(work=node['index'], kind=kind, resource=tag,
                                    source=pin(path), parameters=tags))
        rows.append(row)
    require([r['kind'] for r in rows] == [6, 0, 4, 4, 4, 39, 33, 23], 'Selected burst Work kinds changed')
    require(tuple(particles) == PARTICLES, 'Selected burst particles changed')
    require(tuple(tag for row in auxiliaries for tag in row['parameters']) == PARAMETERS,
            'Selected burst auxiliary parameter membership changed')
    require(all(r['delay_range'] == [0.0, 0.0] for r in rows), 'Burst acquired a delay')
    return rows, auxiliaries


def export():
    require(pin(CATALOG)['sha256'] == CATALOG_SHA, 'Frozen source_run8 baseline changed')
    catalog = json.loads(CATALOG.read_text('utf8'))
    seq_path = S/'explosion_components/raw/80C44B68.bin'; raw = seq_path.read_bytes()
    require(resource(raw, 24) == (0x80808179, 2960), 'Not the selected C44B68 sequence')
    groups = group_rows(raw); works, auxiliaries = selected_works(raw)
    particle_rows, cpu_rows = [], []
    for tag in PARTICLES:
        path = S/'explosion_particles/raw'/(tag+'.bin'); data = path.read_bytes()
        staged = next(r for r in catalog['particles'] if r['tag'] == tag)
        staged_path, staged_bytes = asset(staged['source'])
        require(data == staged_bytes and len(data) == 72, 'Particle72 bytes differ')
        slots = {str(p): f'{t.base.u32(data, p):08X}' for p in (0, 8, 12, 20, 24)}
        require(slots == staged['slots'], 'Particle slots differ from original BIN')
        particle_rows.append(dict(particle=tag, source=pin(path), staged=pin(staged_path), slots=slots))
    for tag in sorted({r['slots']['0'] for r in particle_rows}):
        path = S/'inputs/raw'/(tag+'.bin'); data = path.read_bytes()
        decoded = t.base.decoder.decode(data)
        keys = require_no_channels(decoded, 'Fresh CPU '+tag)
        source_path, source_bytes = asset(catalog['CPU'][tag]['source'])
        ast_path, ast_bytes = asset(catalog['CPU'][tag]['AST'])
        require(source_bytes == data and json.loads(ast_bytes) == decoded, 'Staged CPU/source AST differs: '+tag)
        cpu_rows.append(dict(program=tag, source=pin(path), staged_source=pin(source_path),
            staged_AST=pin(ast_path), fresh_decode_equal=True, channel_keys=keys,
            geometry_mode=decoded['geometry_mode'], birth_transform=decoded['birth_transform'],
            render_transform=decoded['render_transform']))
    parameter_rows = []
    for tag in PARAMETERS:
        fresh = parameters(tag, S/'explosion_inputs/raw')
        keys = require_no_channels(fresh['AST'], 'Fresh burst parameter '+tag)
        staged_path, staged_bytes = asset(catalog['parameters'][tag])
        staged = json.loads(staged_bytes); staged.pop('tag', None)
        require(staged == fresh, 'Staged parameter/source AST differs: '+tag)
        parameter_rows.append(dict(tag=tag, source=fresh['source'], staged=pin(staged_path),
                                  fresh_decode_equal=True, channel_keys=keys,
                                  bytecode_sha256=fresh['AST']['bytecode_sha256']))
    # Positive controls ensure that both actual AST representations would
    # fail this same check. The warning program is deliberately not admitted
    # as a burst member and its live inputs are not replaced with defaults.
    warning = parameters('80C3C3FE', S/'trigger_inputs/raw')
    require(named_channels(warning['AST']) == ['DC44E70B', 'E729F6E8'], 'TFX channel detector lost the warning reads')
    warning_cpu_path = S/'inputs/raw/80C44B6E.bin'
    warning_cpu = t.base.decoder.decode(warning_cpu_path.read_bytes())
    require(set(named_channels(warning_cpu)) == {'31786B3A', 'C4173DA8', 'DC44E70B', 'E729F6E8'},
            'CPU channel detector lost the warning reads')
    for node in (warning['AST'], warning_cpu):
        try:
            require_no_channels(node, 'Positive control')
        except ValueError:
            pass
        else:
            raise ValueError('Named-channel rejection failed its positive control')
    graph_path = S/'explosion_components/raw/80A5B0EA.bin'
    graph_bytes = graph_path.read_bytes(); graph = component(graph_bytes, '80A5B0EA')
    require(set(graph['channels']) == {'DC44E70B', 'E729F6E8'}, 'Burst parent namespace changed')
    rt = resource(graph_bytes, 16)[1]; values = t.base.array(graph_bytes, rt+0x50, 16)
    initial = [dict(key=key, initial_bits=[f'{x:08X}' for x in struct.unpack_from('<4I', graph_bytes, values[row['index']])])
               for key, row in graph['channels'].items()]
    controller_path = t.FLIGHT/'80C2E130.bin'; controller = controller_path.read_bytes()
    definition = resource(controller, 24)[1]
    direct, flags, hash64 = struct.unpack_from('<IIQ', controller, definition+0x1B8)
    with sqlite3.connect((t.base.SK/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True) as db:
        resolved = sorted(set(db.execute('select hash32,class from hash64 where hash64=?', (f'{hash64:016X}',))))
    require((direct, flags, resolved) == (0xFFFFFFFF, 0, [(0x80C3C3FA, 0x80809AD8)]), 'BDE040 selected wrapper changed')
    native = CurrentNativeIndex(_project_path(ROOT/'build/divinity-world-cage-20261008/current-native-review/current-metadata-stage2-image.bin'))
    readers = []
    for at, want in NATIVE_READERS.items():
        ins = next(native.md.disasm(native.image[at:at+15], BASE+at, count=1))
        got = ins.mnemonic+' '+ins.op_str
        require(got == want, f'Native instruction changed at {at:08X}: {got}')
        readers.append(dict(rva=f'{at:08X}', instruction=got, bytes=ins.bytes.hex()))
    return dict(schema=1, inventory_hash=t.ITEM, native_image=pin(native.path),
        frozen_visual_catalog=pin(CATALOG), sequence='80C44B68', sequence_source=pin(seq_path),
        groups=groups, works=works, particles=particle_rows, CPU=cpu_rows,
        auxiliary=auxiliaries, auxiliary_parameters=parameter_rows,
        positive_controls=dict(TFX_source=warning['source'], TFX_channels=named_channels(warning['AST']),
            CPU_source=pin(warning_cpu_path), CPU_channels=named_channels(warning_cpu),
            same_rejection_function_verified=True),
        native_instructions=readers,
        controller_edge=dict(source=pin(controller_path), offset=definition+0x1B8,
            raw_reference16=controller[definition+0x1B8:definition+0x1C8].hex(),
            selected_wrapper='80C3C3FA', wrapper_source=pin(S/'explosion_wrapper/raw/80C3C3FA.bin')),
        inheritance=dict(source=pin(graph_path), parent_namespace=graph['namespace_tables']['parent'],
            initial_rows=initial, live_values_inferred_from_initial_zeros=False,
            boundary='E729/DC44 are declared inherited parent leaves. They are not read by this selected burst CPU/auxiliary set; they remain real inputs of the separately selected warning/parent consumers. No whole-skill input is declared unused or replaced with zero.'),
        conclusions=[
            'An admitted BF0630 query invokes BF0B02/BDE040, which immediately creates C3C3FA/C44B68. Within this selected sequence its three Work4 and auxiliary layers have no additional group predicate or delay.',
            'BDE040 creates the child before enabling the parent3F8/3D0 getter ports and snapshot160 bit3. Those ports are not particle58/61 creation flags.',
            'The selected burst CPU and seven auxiliary parameter programs contain no named-channel reads. E729/DC44/C417/3178 adaptations cannot directly suppress those programs.',
            'The later .7-second +240 damage-controller delivery does not by itself identify the later visible producer. This selected subchain cannot prove absence of another origin explosion; the distinct orange reference burst remains an open whole-skill gap.',
            'This contract proves only the selected resource/input chain. It does not establish full runtime parity or user visual acceptance.'],
        limits=['Original live E729/DC44 values and native actor-classification mapping remain separate boundaries.',
            'The native Work75 local recipient remains unresolved; no receiver or invented world explosion is admitted by this contract.',
            'Actual paid-cast animation, spatial scale, layer composition and cleanup require real-client development checks and user visual acceptance.'],
        production_visual_payload_changed=False, values_evaluated=False,
        native_executed=False, MC_executed=False, visual_acceptance_passed=False)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, default=OUT)
    args = parser.parse_args()
    result = export()
    payload = (json.dumps(result, ensure_ascii=False, indent=2, allow_nan=False)+'\n').encode('utf8')
    target = args.out/'contract.json'
    if target.exists():
        require(target.read_bytes() == payload, 'Existing frozen burst contract differs; use a fresh evidence directory')
    else:
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(payload)
    print(json.dumps(dict(contract=pin(target), native_instructions=len(result['native_instructions']),
        groups=len(result['groups']), particle_programs=len(result['CPU']),
        auxiliary_programs=len(result['auxiliary_parameters']), fresh_decodes_equal=True,
        named_channel_rejection_positive_controls=True), ensure_ascii=False))


if __name__ == '__main__':
    main()
