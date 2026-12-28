"""Decode the growing owned particle CPU graph without evaluating its VM.

No temporary/default lanes, emission counts or host channels are fabricated.
The exact instruction AST and remaining source providers are retained.
"""
import argparse
from collections import Counter
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import solar_cpu_opcode_decoder as decoder
import compile_solar_closed_cpu_streams as cpu

def required_inputs(program):
    rows=cpu.source_unbound_table(program)
    for stage,writes in enumerate(program['stages']):
        for write in writes:
            for node in cpu.walk(write['expression']):
                if node.get('op')=='scene_vector':
                    rows.append(dict(kind='scene_vector',index=node['index'],stage=stage,
                        source_instruction_offset=write['offset'],native_handler='C2D743 ->979D30',
                        original_context='38F0C0 VMcontext+28 indexed float4 list',provider_bound=False,
                        missing_slot_fallback_allowed=False))
    return rows

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--queue',type=Path,required=True)
    p.add_argument('--raw',type=Path,action='append',required=True);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh recursive particle decode required')
    a.out.mkdir(parents=True);queue=base.read(a.queue);programs={};rows=[];missing=set()
    old=base.read(base.EV/'solar_grenade_full_source_closure_run1/known_full_particle_CPU_inventory.json')
    old_programs={r['program']:Path(r['program_source']['path'])for r in old['rows']}
    for source in queue['particles']:
        tag=source['slots'][0]if 0 in source['slots']else source['slots']['0']
        if tag not in programs:
            path=next((folder/(tag+'.bin')for folder in a.raw if Path(base.wp(folder/(tag+'.bin'))).exists()),old_programs.get(tag))
            if path is None:
                missing.add(tag);programs[tag]=dict(decoded=False,missing=True)
                rows.append(dict(particle=source['particle'],particle_source=source['source'],program=tag,source_slots=source['slots']))
                continue
            try:
                program=decoder.decode(base.raw(path))
                assert program['source_sha256']==base.ref(path)['sha256']
                target=a.out/'CPU'/(tag+'.json');base.save(target,program)
                programs[tag]=dict(source=base.ref(path),decoded_program=base.ref(target),decoded=True,
                    geometry_mode=program['geometry_mode'],render_float4_stride=base.raw(path)[0x14C],
                    source_default_state_rows=len(program['defaults']),required_source_inputs=required_inputs(program))
            except Exception as error:programs[tag]=dict(source=base.ref(path),decoded=False,error=f'{type(error).__name__}: {error}')
        rows.append(dict(particle=source['particle'],particle_source=source['source'],program=tag,source_slots=source['slots']))
    report=dict(item=2216698406,tool=base.ref(__file__),source_queue=base.ref(a.queue),rows=rows,programs=programs,
        particle_count=len(rows),unique_programs=len(programs),decoded_programs=sum(x['decoded']for x in programs.values()),
        missing_programs=sorted(missing),source_only=True,AST_values_evaluated=False,source_VM_executed=False,
        shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,complete_skill=False,whole_skill_test_allowed=False,runtime_admitted=False)
    base.save(a.out/'report.json',report)
    print(dict(particles=len(rows),programs=len(programs),decoded=report['decoded_programs'],
        geometries=dict(Counter(x.get('geometry_mode')for x in programs.values()if x['decoded'])),errors={k:v.get('error')for k,v in programs.items()if not v['decoded']}))

if __name__=='__main__':main()
