"""Close every actually owned Solar graph getter from typed wrapper bindings.

This only decodes locked source records. No graph expression or callback runs.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from collections import Counter
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent),
               str(_project_path(ROOT/'build/weapon-tools/python'))]
from inspect_clips import array as wrapper_array
from trace_player import resource, array
from source_named_fields import decode_interface_accessor
from divinity_current_native_index import CurrentNativeIndex, registrations, BASE
from current_native_schema_index import CurrentSchemaIndex
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
RAW = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/raw')
ACCESSORS = {
    '80C3A6A3': RAW/'80C3A6A3.bin',
    '80C3A59B': _project_path(ROOT/'build/current-pulse-action-chain-20261010/accessor_raw/80C3A59B.bin'),
    '80C36ABF': _project_path(ROOT/'build/current-pulse-action-chain-20261010/accessor_raw/80C36ABF.bin'),
    '80C3A598': _project_path(ROOT/'build/current-pulse-action-chain-20261010/accessor_raw/80C3A598.bin'),
    '80C3A8C5': RAW/'80C3A8C5.bin',
    '80C3A659': EV/'solar_grenade_ad9e_inputs_closure_run2/source/80C3A659.bin',
    '80C3A895': EV/'solar_grenade_group_named_inputs_run1/raw/80C3A895.bin',
    '80C3A771': RAW/'80C3A771.bin',
    '80A5B72C': RAW/'80A5B72C.bin',
    '80C3A7E8': RAW/'80C3A7E8.bin',
    '80C3A792': _project_path(Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run2/raw/80C3A792.bin')),
    '80C3A668': RAW/'80C3A668.bin',
}


def pin(path):
    path = _project_path(Path(path))
    raw = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(raw), sha256=hashlib.sha256(raw).hexdigest())


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--recursive-report', type=Path, required=True)
    ap.add_argument('--integration-spec', type=Path, required=True)
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--replace-owned-snapshot',type=Path)
    args = ap.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    recursive = json.loads(args.recursive_report.read_text())
    graphs = json.loads(args.integration_spec.read_text())['source_graphs']
    native = CurrentNativeIndex(IMAGE, IMAGE_SHA)
    schemas = CurrentSchemaIndex(native)
    native_registrations = []
    for lo, hi in [(0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),
                   (0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66),
                   (0x84533C,0x845A93),(0x16D76A6,0x16D965D)]:
        native_registrations.extend(registrations(native,lo,hi))
    ports = []
    wrappers = []
    for wrapper in recursive['expanded']:
        if wrapper['role'] != 'wrapper':
            continue
        path = _project_path(Path(wrapper['source']['path']))
        if pin(path)['sha256'] != wrapper['source']['sha256']:
            raise ValueError('Original wrapper source changed')
        raw = path.read_bytes()
        components = {c['tag']: c for c in wrapper['components']}
        graph_components = [c for c in wrapper['components'] if c['body_schema'] == '80809597']
        if len(graph_components) != 1:
            raise ValueError('Actual graph owner needs an explicit query-order case')
        graph_tag = graph_components[0]['tag']
        graph_source = graphs[graph_tag]
        graph_raw = _project_path(Path(graph_source['source']['path'])).read_bytes()
        graph_runtime = resource(graph_raw, 16)[1]
        property_rows = array(graph_raw, graph_runtime+0x30, 80)
        by_index = {c['index']: (key, c) for key, c in graph_source['graph']['channels'].items()}
        own_ports = []
        for at in wrapper_array(raw, 24, 56):
            first = struct.unpack_from('<IIQII', raw, at)
            second = struct.unpack_from('<IIQII', raw, at+24)
            if first[0] != int(graph_tag, 16) or first[1] != 0x808095B0:
                continue
            if second[1] != 0x808098D2:
                raise ValueError('Actual graph getter has a new provider interface schema')
            interface = first[2]
            graph_owner, property_schema, property_row = struct.unpack_from('<IIQ', graph_raw, interface)
            if (graph_owner != first[0] or property_schema != 0x808095AF
                    or property_row not in property_rows):
                raise ValueError('Original95B0 interface does not refer to its typed95AF property row')
            graph_index = property_rows.index(property_row)
            if struct.unpack_from('<IIQ', graph_raw, property_row) != (first[0], 0x808095B0, interface):
                raise ValueError('Original95AF/95B0 reciprocal reference differs')
            key = int(by_index[graph_index][0], 16)
            component_tag = f'{second[0]:08X}'
            component = components[component_tag]
            component_path = _project_path(Path(component['source']['path']))
            if pin(component_path)['sha256'] != component['source']['sha256']:
                raise ValueError('Original owned provider source changed')
            provider = component_path.read_bytes()
            provider_interface = second[2]
            definition_row = resource(provider, provider_interface)[1]
            owner, runtime_schema, runtime_row = struct.unpack_from('<IIQ', provider, definition_row)
            other_owner, definition_schema, back = struct.unpack_from('<IIQ', provider, runtime_row)
            if owner != second[0] or owner != other_owner or back != definition_row:
                raise ValueError('Original provider reciprocal reference differs')
            accessor = struct.unpack_from('<I', provider, provider_interface+8)[0]
            provider_key = struct.unpack_from('<I', provider, provider_interface+0x20)[0]
            if provider_key != key:
                raise ValueError('Original graph/provider key mismatch')
            row = dict(wrapper=wrapper['tag'], wrapper_source=pin(path), binding_offset=at,
                graph=graph_tag, graph_source=graph_source['source'], channel=graph_index,
                key=f'{key:08X}', property_row_offset=property_rows[graph_index],
                property_row_hex=graph_raw[property_rows[graph_index]:property_rows[graph_index]+80].hex(),
                graph_interface_offset=interface, graph_namespace=f'{first[3]:08X}', graph_slot=first[4],
                component=component_tag, component_source=pin(component_path),
                provider_interface_offset=provider_interface, provider_namespace=f'{second[3]:08X}',
                provider_slot=second[4], runtime_schema=f'{runtime_schema:08X}',
                definition_schema=f'{definition_schema:08X}', runtime_row=runtime_row,
                definition_row=definition_row, accessor=f'{accessor:08X}')
            accessor_path = ACCESSORS[row['accessor']]
            descriptor = decode_interface_accessor(accessor_path.read_bytes())
            if descriptor['definition_interface'] != '808098D2' or descriptor['instance_interface'] != '808098D3':
                raise ValueError('Actual float4 getter accessor signature changed')
            if len(descriptor['entries']) != 1:
                raise ValueError(f'New actual getter owner-resolution branch:{row["accessor"]} {row["runtime_schema"]} {descriptor}')
            method_owner = descriptor['entries'][0]['owner_schema']
            inheritance = []
            current = row['runtime_schema']
            while current != method_owner:
                schema = schemas.schema(current)
                inheritance.append(schema)
                current = schema['header_type']
                if current in {v['schema'] for v in inheritance}:
                    raise ValueError('Original getter owner inheritance cycle')
            inheritance.append(schemas.schema(current))
            selector = descriptor['entries'][0]['selector']
            identities = {v['descriptor'] for v in schemas.schema(method_owner)['native_identities']}
            matches = [v for v in native_registrations if v['descriptor'] in identities]
            if len(matches) != 1:
                raise ValueError(f'Actual getter registration not unique:{row["runtime_schema"]}')
            row.update(accessor_source=pin(accessor_path), accessor_declaration=descriptor,
                selector=selector, declared_owner_inheritance=inheritance, native_registration=matches[0],
                selected_original_method=matches[0]['methods'][selector])
            if runtime_schema in (0x8080875C,0x80808768):
                lane_count = 4 if runtime_schema == 0x8080875C else 1
                row['original_parameter_default_bits'] = list(struct.unpack_from('<'+'I'*lane_count,provider,definition_row+0x40))
            if runtime_schema == 0x808032A9:
                row['original_team_cached50_bits'] = struct.unpack_from('<I',provider,runtime_row+0x50)[0]
            ports.append(row)
            own_ports.append(row)
        indices = [r['channel'] for r in own_ports]
        if sorted(indices) != list(range(len(property_rows))):
            raise ValueError(f'Actual property stage is not fully bound for{wrapper["tag"]}: {indices}')
        wrappers.append(dict(wrapper=wrapper['tag'], graph=graph_tag, property_count=len(property_rows)))
    report = dict(schema=1, item=2216698406, tool=pin(__file__),
        recursive=pin(args.recursive_report), integration=pin(args.integration_spec), image=pin(native.path),
        wrappers=wrappers, ports=ports,
        distinct_graph_properties=len({(r['graph'], r['channel']) for r in ports}),
        actual_owned_property_instances=len(ports),
        accessor_counts=dict(Counter(r['accessor'] for r in ports)),
        runtime_counts=dict(Counter(r['runtime_schema'] for r in ports)),
        remaining=['Bind each getter to the actually assembled component runtime before E2A60'],
        source_only=True, expressions_evaluated=False, native_executed=False,
        compiled=False, VM_GL_MC_run=False, registered=False, whole_skill_complete=False)
    native_files = []
    leaf_ends = {0x16CADA0:0x16CADAA,0x16CAD70:0x16CAD7F,0x16473E0:0x16473F0,
                 0xB05580:0xB05598}
    for callback in sorted({int(r['selected_original_method']['callback'],16)-BASE for r in ports}):
        path = args.out/f'{callback:08X}.asm'
        if callback in leaf_ends:
            instructions = list(native.md.disasm(native.image[callback:leaf_ends[callback]],BASE+callback))
            if sum(i.size for i in instructions) != leaf_ends[callback]-callback:
                raise ValueError('Original getter leaf extent differs')
            path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in instructions)+'\n')
        else:
            native.dump(callback,path)
        native_files.append(pin(path))
    report['native_getters'] = native_files
    java = _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarGraphPropertySources.java')
    declarations = {}
    for row in ports:
        defaults = row.get('original_parameter_default_bits')
        bits = 'null' if defaults is None else ('Vec4.broadcastBits(' if len(defaults)==1 else 'new Vec4(')+','.join(f'0x{v:08X}'for v in defaults)+')'
        declarations.setdefault(row['wrapper'],[]).append('new Row(0x'+row['wrapper']+',0x'+row['graph']+','+str(row['channel'])
            +',new NativeSolarMcActorGraphBridge.SourcePort(0x'+row['component']+','+str(row['runtime_row'])+','
            +str(row['provider_interface_offset'])+',0x'+row['accessor']+','+str(row['selector'])+',0x'+row['key']
            +'),0x'+row['runtime_schema']+',0x'+f'{int(row["selected_original_method"]["callback"],16)-BASE:08X}'+','+bits+','
            +('null'if'original_team_cached50_bits'not in row else f'0x{row["original_team_cached50_bits"]:08X}')+')')
    content='''package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Preserve getter order within each wrapper. Only actors own mutable parameter values. */
final class NativeSolarGraphPropertySources {
    record Row(int wrapper,int graph,int channel,NativeSolarMcActorGraphBridge.SourcePort port,
               int runtimeSchema,int originalGetter,Vec4 defaultValue,Integer teamCached50Bits) {
        boolean hasDefault(){return defaultValue!=null;}
    }
'''
    for wrapper,rows in declarations.items():
        content+='    private static final Map<NativeSolarMcActorGraphBridge.SourcePort,Row> PORTS_'+wrapper+';\n    static {\n'
        content+=f'        var ports=new LinkedHashMap<NativeSolarMcActorGraphBridge.SourcePort,Row>({len(rows)*4//3+1});\n        Row row;\n'
        for row in rows:
            content+='        row='+row+';\n        ports.put(row.port(),row);\n'
        content+='        PORTS_'+wrapper+'=Collections.unmodifiableMap(ports);\n    }\n'
    content+='    static Map<NativeSolarMcActorGraphBridge.SourcePort,Row> ports(int wrapper){\n        return switch(wrapper){\n'
    for wrapper in declarations:
        content+=f'            case 0x{wrapper} -> PORTS_{wrapper};\n'
    content+='''            default -> Map.of();
        };
    }
    private NativeSolarGraphPropertySources() {}
}
'''
    if java.exists() and java.read_text()!=content:
        if not args.replace_owned_snapshot or java.read_bytes()!=args.replace_owned_snapshot.read_bytes():
            raise ValueError('Preserve differing property source declarations')
    java.write_text(content);snapshot=args.out/java.name;snapshot.write_bytes(java.read_bytes())
    report['unregistered_java'] = dict(current=pin(java),snapshot=pin(snapshot))
    output = args.out/'report.json'
    output.write_text(json.dumps(report, indent=2)+'\n')
    print(json.dumps(dict(receipt=pin(output), properties=report['distinct_graph_properties'],
        instances=len(ports), accessors=report['accessor_counts'], runtime_schemas=report['runtime_counts'])))


if __name__ == '__main__':
    main()
