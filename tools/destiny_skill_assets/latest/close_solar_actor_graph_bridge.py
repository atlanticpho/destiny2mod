"""Archive actual Solar actor/property/group bridge inputs, without executing them."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent),
               str(_project_path(ROOT/'build/weapon-tools/python'))]
from inspect_clips import array as wrapper_array
from divinity_current_native_index import CurrentNativeIndex
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')

def pin(path):
    path = _project_path(Path(path))
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())

def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--group-report', type=Path, required=True)
    ap.add_argument('--bindings-report', type=Path, required=True)
    ap.add_argument('--integration-spec', type=Path, default=EV/'solar_grenade_named_input_integration_run4/integration_spec.json')
    ap.add_argument('--out', type=Path, required=True)
    args = ap.parse_args()
    args.out.mkdir(parents=True, exist_ok=False)
    native = CurrentNativeIndex(IMAGE, IMAGE_SHA)
    work2_path = EV/'solar_work2_closure_run1/report.json'
    work2 = json.loads(work2_path.read_text())
    groups = json.loads(args.group_report.read_text())
    bindings = json.loads(args.bindings_report.read_text())
    integration_path = args.integration_spec
    graphs = json.loads(integration_path.read_text())['source_graphs']
    recursive = json.loads(_project_path(Path(groups['recursive']['path'])).read_text())
    wrappers = {row['tag']: _project_path(Path(row['source']['path'])) for row in recursive['expanded']
                if row['role'] == 'wrapper'}
    ports = []
    for declaration in work2['works']:
        owner = declaration['owner']
        work = declaration['work']['index']
        target = declaration['target_index28']
        state = next(row for row in work2['source_channel_rows']
                     if row['owner'] == owner and row['index'] == target)
        path = _project_path(Path(state['source']['path']))
        if pin(path)['sha256'] != state['source']['sha256']:
            raise ValueError('Original Work2 source changed')
        data = path.read_bytes()
        definition = state['definition_offset']+16
        key = struct.unpack_from('<I', data, definition+32)[0]
        accessor = struct.unpack_from('<I', data, definition+8)[0]
        if key != int(declaration['target_key'],16) or accessor != 0x80C3A7E8:
            raise ValueError('Actual Work2 interface key/accessor changed')
        matched = []
        for wrapper_tag, wrapper_path in wrappers.items():
            wrapper = wrapper_path.read_bytes()
            for at in wrapper_array(wrapper,24,56):
                first = struct.unpack_from('<IIQII',wrapper,at)
                second = struct.unpack_from('<IIQII',wrapper,at+24)
                if second[:3] != (int(owner,16),0x808098D2,definition):
                    continue
                graph = f'{first[0]:08X}'
                if graph not in graphs or first[1] != 0x808095B0:
                    raise ValueError('Actual graph publication endpoint changed')
                record = graphs[graph]['graph']['channels'][f'{key:08X}']
                matched.append(dict(wrapper=wrapper_tag, wrapper_source=pin(wrapper_path),
                    binding_offset=at, graph=graph, graph_interface_offset=first[2],
                    graph_channel_index=record['index'], key=f'{key:08X}'))
        if len(matched) != 1:
            raise ValueError('Work2 source port is not unique')
        ports.append(dict(sequence=owner, work=work, target_index=target,
            runtime_offset=state['state_offset'], definition_interface_offset=definition,
            accessor='80C3A7E8', selector=0, actual_wrapper_port=matched[0],
            initial_value_bits=state['initial_value_bits'],
            initial_active_references=state['initial_active_references'],
            work_source=declaration, getter='16473E0', activation='E01B0/DFF00/1448EB0/E04B0',
            sampling='E2F50 then E2370 at the actual original graph stage'))
    # The separate lifetime provider is an actual owned self_destruction port.
    ad9e_path = wrappers['80A5AD9E']
    ad9e = ad9e_path.read_bytes()
    first = struct.unpack_from('<IIQII',ad9e,2200)
    second = struct.unpack_from('<IIQII',ad9e,2224)
    if first[:3] != (0x80C357D9,0x808095B0,3600) or second[:3] != (0x80C3576D,0x808098D2,3120):
        raise ValueError('Actual AD9E lifetime wrapper binding changed')
    life = dict(wrapper=pin(ad9e_path), binding_offset=2200, graph='80C357D9', channel=6,
        key='414428AF', component='80C3576D', runtime_offset=592,
        definition_interface_offset=3120, accessor='80C3A792', selector=10,
        getter='B80960', original_active_B1=1,
        duration_expression='2*42771EB3+(3.5+8FB45D39)',
        source_contract=pin('E:/A2/solar_ad9e_screen_closure_20261013_run3/report.json'))
    native_sources = []
    for rva in (0xE01B0,0xDFF00,0x1448EB0,0xE04B0,0xE2F50,0xE2370):
        path = args.out/f'{rva:08X}.asm'
        native.dump(rva,path)
        native_sources.append(pin(path))
    leaf = args.out/'016473E0_getter_leaf.asm'
    leaf.write_text('\n'.join(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}'
        for ins in native.md.disasm(native.image[0x16473E0:0x16473F0],0x140000000+0x16473E0))+'\n')
    native_sources.append(pin(leaf))
    authored = []
    for relative in (
        'ability/NativeSolarNamedGraph.java','ability/NativeSolarNamedInputSources.java',
        'ability/NativeSolarActorScope.java','client/render/NativeSolarSequenceGraphBindings.java',
        'client/render/NativeSolarSequenceGroupSources.java','client/render/NativeSolarMcActorGraphBridge.java',
        'client/render/NativeSolarWork2.java','client/render/NativeSolarObjectExpressions.java',
        'client/render/NativeSolarAd9eScreen.java','client/render/NativeSolarSourceInputs.java',
        'client/render/NativeSolarSourceGroup.java','client/render/NativeSolarSequenceOwner.java'):
        path = _project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod'/relative)
        snapshot = args.out/path.name
        snapshot.write_bytes(path.read_bytes())
        authored.append(dict(current=pin(path),snapshot=pin(snapshot)))
    report = dict(schema=1,item=2216698406,tool=pin(__file__),image=pin(native.path),
        actual_work2_ports=ports, actual_lifetime_port=life,
        group_declarations=pin(args.group_report), group_count=len(groups['groups']),
        sequence_graph_bindings=pin(args.bindings_report),binding_count=len(bindings['binding_rows']),
        source_graphs=pin(integration_path),graph_count=len(graphs),
        scope_admission=pin(EV/'solar_grenade_actor_scope_owned_admission_run1/report.json'),
        native=native_sources, unregistered_java=authored,
        behavior=['Actual source allocation identity is separate from MC carrier identity',
                  'Literal graph construction followed by actualE2680 creation snapshot',
                  'E04B0 enables dependencies without writing the current property value',
                  '16473E0 always copies the local Work2 value; active refcount controls polling',
                  'E2F50 false getter still stores value and clears only its own dirty bit',
                  '55range predicates and13kind6 gates read current actual graph at the original branch',
                  '4kind3 predicates retain24B definitions plus typed116B masks',
                  'actorID-1 is false; validactor977A miss uses original zero-tags branch',
                  'Source actor pose, camera conversion, clock, original bounds/flags and distance scale are actual owner inputs',
                  'Explicit actor retirement clears exact owner/scope; ordinary recovery does not retire released actors'],
        required_whole_skill_owner_inputs=['Original entity977A buffers and actor2C mapping',
                  'Original644930 flag and16CB190/343/3A8 completion policy',
                  'Original graph stage scheduling andE2370 forwarding/job admission',
                  'Actual source-space transform/childpose and sourceframe clock',
                  'Remaining whole-skill owned callbacks/resources and production registration'],
        source_only=True, expressions_evaluated=False,native_executed=False,compiled=False,
        VM_GL_MC_run=False,registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
    path = args.out/'report.json'
    path.write_text(json.dumps(report,indent=2)+'\n')
    print(json.dumps(dict(receipt=pin(path),work2_ports=len(ports),groups=len(groups['groups']),
                          bound_ports=len(bindings['binding_rows']))))

if __name__ == '__main__':
    main()
