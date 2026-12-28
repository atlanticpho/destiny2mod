"""Compare decoded source animation expressions with the original float4 VM."""
import argparse
import math
import random
from pathlib import Path
from check_hud_graphics_native import NativeVm,IMAGE_SHA
from hud_graphics import decode,vector_evaluate
from source_motion import read,write


def check(root,image):
    program=read(Path(root)/'converted/source_animation_parameters.json')
    native=NativeVm(image);rng=random.Random(20261006);cases=[];unresolved=[]
    for key,source in program['parameters'].items():
        if source['status']!='expression':continue
        code=bytes.fromhex(source['bytecode'])
        try:parsed=decode(code,source['constants'],source['dependencies'])
        except ValueError as error:unresolved.append(dict(parameter=key,reason=str(error)));continue
        row=dict(parsed,bytecode=list(code),constants=source['constants'],inputs=[dict(hash=h) for h in source['dependencies']])
        for index in range(12):
            inputs={h:([float(index)]*4 if index<3 else [rng.uniform(-1.,2.) for _ in range(4)]) for h in source['dependencies']}
            actual=native.run(row,inputs);expected=vector_evaluate(parsed['expression'],inputs)
            error=0.
            for a,b in zip(actual,expected):
                if not(math.isfinite(a) and math.isfinite(b)):
                    if not(math.isnan(a) and math.isnan(b) or a==b):raise AssertionError((key,a,b))
                else:
                    error=max(error,abs(a-b))
                    # Length uses SSE reciprocal-square-root refinement, whose
                    # last bit is architecture-specific; retain a stated bound.
                    if abs(a-b)>3e-5*max(1.,abs(a)):
                        raise AssertionError((key,index,inputs,actual,expected,error))
            cases.append(dict(parameter=key,input_case=index,maximum_error=error))
    return dict(native_image_sha256=IMAGE_SHA,source_program_sha256=program['sha256'],
        original_expression_vm_executed=True,cases=cases,unresolved=unresolved,
        latest_executable_parity_verified=False,runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('root');p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();report=check(a.root,a.image);write(a.output,report)
    print('PASS',len(report['cases']),'original VM cases;',len(report['unresolved']),'unsupported expressions explicit')
