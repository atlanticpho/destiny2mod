"""Generate explicit-input particle CPU source text; never compile or execute.

The historical compiler module is used only as an AST text emitter. No GL
module, compile reuse, VM, native callback, or formula evaluation is invoked.
"""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import export_solar_grenade_full_geometry_sources as geometry
import compile_solar_cpu_programs as emitter

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--cpu',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh CPU source text output required')
    a.out.mkdir(parents=True);inventory=base.read(a.cpu);rows=[]
    for tag,record in inventory['programs'].items():
        row=dict(program=tag,source=record['source'],converted=False)
        try:
            if not record['decoded']:raise ValueError(record['error'])
            ast=base.read(record['decoded_program']['path']);code,abi=emitter.Compiler(ast,tag).compile()
            target=a.out/'CPU'/(tag+'.glsl');geometry.write_bytes(target,code.encode())
            bound=a.out/'CPU'/(tag+'_ABI.json');base.save(bound,abi)
            row.update(converted=True,AST=record['decoded_program'],generated_source=base.ref(target),explicit_input_ABI=base.ref(bound))
        except Exception as error:row['error']=f'{type(error).__name__}: {error}'
        rows.append(row)
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_text_emitter=base.ref(emitter.__file__),
        CPU=base.ref(a.cpu),rows=rows,programs=len(rows),source_text_generated=sum(r['converted']for r in rows),
        source_only=True,formulas_evaluated=False,shader_compiled=False,compiler_device_created=False,VM_run=False,GL_run=False,MC_run=False,
        mathematical_backend_runtime_verified=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(programs=len(rows),source_text_generated=sum(r['converted']for r in rows),errors=[r for r in rows if not r['converted']]))

if __name__=='__main__':main()
