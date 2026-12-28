"""Static conversion of all owned6640 works; never executes audio or effects."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import sqlite3
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, pin
from source_motion import component_body
from prepare_solar_grenade_field_owner import array


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--recursive-report', type=Path, required=True)
    p.add_argument('--audio-report', type=Path, required=True)
    p.add_argument('--out', type=Path, required=True)
    a = p.parse_args(); a.out.mkdir(parents=True, exist_ok=False)
    owned = json.loads(a.recursive_report.read_text(encoding='utf8'))
    audio = json.loads(a.audio_report.read_text(encoding='utf8'))
    sounds = {r['sound']: r for r in audio['rows']}
    db = sqlite3.connect((_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/package_index.sqlite3')).as_uri()+'?mode=ro', uri=True)
    rows = []
    for sequence in owned['expanded']:
        if sequence['role'] != 'sequence': continue
        path = _project_path(Path(sequence['source']['path'])); blob = path.read_bytes()
        body, schema = component_body(blob)
        if schema != 0x80808179: raise ValueError('Unexpected original sequence body')
        for work in sequence['works']:
            if work['kind'] != 6: continue
            at = work['offset']; record = blob[at:at+112]
            if any(record[0x60:0x68]): raise ValueError('Additional owned audio flags need conversion')
            if array(blob, at+0x28, 8): raise ValueError('Additional original switch behavior')
            direct, flags, h64 = struct.unpack_from('<IIQ', record, 0x50)
            if flags & 1: sound = f'{direct:08X}'
            else:
                matches = sorted(set(db.execute('select hash32 from hash64 where hash64=?', (f'{h64:016X}',)).fetchall()))
                if len(matches) != 1: raise ValueError('Unresolved original sound reference')
                sound = f'{matches[0][0]:08X}'
            audio_source = sounds[sound]; data = _project_path(Path(audio_source['source_sound']['path'])).read_bytes()
            entry, companion = struct.unpack_from('<II', data, 8)
            routing_at = body+0x248+struct.unpack_from('<q', blob, body+0x238)[0]+record[0x68]*6
            routing = blob[routing_at:routing_at+6]
            route_base = body+0x258+struct.unpack_from('<q', blob, body+0x248)[0]
            routes = []
            for index in range(routing[2], routing[2]+routing[3]):
                r = route_base+index*16; kind = blob[r]
                if kind not in (0, 2, 9): raise ValueError('Additional original audio route')
                routes.append(dict(offset=r, kind=kind, socket_name=f'{struct.unpack_from("<I",blob,r+8)[0]:08X}', raw=blob[r:r+16].hex()))
            parameters = []
            for r in array(blob, at+0x38, 72):
                indices = array(blob, r+0x38, 4)
                if struct.unpack_from('<i',blob,r)[0] != 0 or blob[r+0x34] != 0 or len(indices) != 1:
                    raise ValueError('Additional original audio parameter expression')
                parameters.append(dict(offset=r, raw=blob[r:r+72].hex(), name=f'{struct.unpack_from("<I",blob,r+0x30)[0]:08X}',
                    bound_input=struct.unpack_from('<I',blob,indices[0])[0], bound_input_source_offset=indices[0]))
            rows.append(dict(sequence=sequence['tag'], source=pin(path), work=work, record=record.hex(), sound=sound,
                sound_source=audio_source['source_sound'], entry_event=f'{entry:08X}', companion_event=f'{companion:08X}',
                route_group_offset=routing_at, route_group_raw=routing.hex(), routes=routes, parameters=parameters))
    if len(rows) != 13: raise ValueError('Owned Work6 inventory changed')
    n = CurrentNativeIndex(); native = []
    for rva in (0x45A540,0x18C1330,0x18C0710,0x18C0A90,0x18C12C0,0x18C1300,0x18C15E0,
                0x18C0B70,0x18C0C90,0x18C0F70,0xAAAC70,0xAAADA0,0xAAAF20,0xAB1720):
        target = a.out/f'{rva:08X}.asm'; n.dump(rva,target); native.append(pin(target))
    java = _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork6Sources.java')
    definitions = []
    for r in rows:
        route_text = ', '.join('new NativeSolarWork6.Route(%d,%d,0x%s)'%(x['offset'],x['kind'],x['socket_name']) for x in r['routes'])
        parameter_text = ', '.join('new NativeSolarWork6.Parameter(%d,0x%s,%d)'%(x['offset'],x['name'],x['bound_input']) for x in r['parameters'])
        definitions.append('        new NativeSolarWork6.Definition(0x%s,%d,%d,0x%s,0x%s,0x%s,List.of(%s),List.of(%s))'%(
            r['sequence'],r['work']['index'],r['work']['offset'],r['sound'],r['entry_event'],r['companion_event'],route_text,parameter_text))
    java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\nimport java.util.List;\n\n'
        '/** Typed original13-work audio inventory; source-only and unregistered. */\n'
        'final class NativeSolarWork6Sources {\n    private NativeSolarWork6Sources() {}\n'
        '    static final List<NativeSolarWork6.Definition> ALL = List.of(\n'+',\n'.join(definitions)+');\n'
        '    static NativeSolarWork6.Definition require(int sequence, int work) {\n'
        '        return ALL.stream().filter(x -> x.sequence() == sequence && x.workIndex() == work)\n'
        '                .findFirst().orElseThrow(() -> new IllegalArgumentException("Unknown original sound work"));\n'
        '    }\n}\n',encoding='utf8')
    result = dict(item=2216698406,tool=pin(__file__),recursive_inventory=pin(a.recursive_report),audio_inventory=pin(a.audio_report),
        mapped_image=pin(n.path),native=native,works=rows,generated=pin(java),
        callback_source=pin(java.with_name('NativeSolarWork6.java')),original_registry_slots=dict(start='018C1330',end='018C0A90',
        stop='018C0A90',forward='018C12C0',tick='018C15E0',token='018C1300'),
        owned_callback_business_converted=True,actual_mixer_bus_DSP_and_playback_assembly_closed=False,
        source_only=True,whole_skill_test_allowed=False,complete_skill=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,playback_executed=False,registered=False)
    (a.out/'report.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(dict(works=len(rows),parameters=sum(len(x['parameters'])for x in rows),generated=pin(java),source_only=True))


if __name__ == '__main__': main()
