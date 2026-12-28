"""Compare actual named weapon curves with the pinned SK2999 scalar VM.

Latest bytecode uses an explicit opcode adapter. This verifies arithmetic,
not the latest runtime channel assignment, resource manager or gameplay.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import math
from pathlib import Path
from check_hud_graphics_native import NativeVm,IMAGE_SHA,ADAPTER
from hud_graphics import vector_evaluate
from source_motion import read,write


def check(report,image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    vm=NativeVm(image);seen=set();failures=[];sources=[];cases=0;max_error=0
    for item in report['items']:
        for definition in item['named_weapon_definitions']:
            tag=definition['component']
            if tag in seen:continue
            seen.add(tag)
            for owner in definition.get('curve_owners',[]):
                for curve in owner['curves']:
                    if curve['status']!='decoded':raise ValueError(curve['reason'])
                    row=dict(curve,inputs=[dict(hash='source_scalar_input')])
                    samples={-0.1,1.1,*[i/40 for i in range(41)]}
                    # Real source spline breakpoints, including both sides.
                    for instruction in curve['instructions']:
                        if instruction['opcode']==0x45:
                            for x in curve['constants'][instruction['index']+4]:
                                samples.update((x-1e-6,x,x+1e-6))
                    sources.append(dict(component=tag,field=owner['field'],index=curve['index'],offset=curve['offset'],
                                        type_tag=definition['type_tag'],type_sha256=definition['type_sha256']))
                    for sample in sorted(samples):
                        inputs={'source_scalar_input':sample}
                        actual=vector_evaluate(curve['expression'],inputs);expected=vm.run(row,inputs);cases+=1
                        error=max(abs(a-b) for a,b in zip(actual,expected));max_error=max(error,max_error)
                        if not all(math.isfinite(a) and math.isfinite(b) and abs(a-b)<=1e-6*max(1,abs(b)) for a,b in zip(actual,expected)):
                            failures.append(dict(component=tag,field=owner['field'],index=curve['index'],input=sample,
                                                 actual=actual,expected=expected))
    return dict(curves=len(sources),cases=cases,max_absolute_error=max_error,failures=failures,sources=sources,
                native_image_sha256=IMAGE_SHA,native_entry_rva='003B7A80',
                latest_opcode_adapter={f'{k:02X}':f'{v:02X}' for k,v in ADAPTER.items()},
                synthetic_source_curves=False,latest_native_execution_verified=False,gameplay_binding_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('report',type=Path)
    p.add_argument('--image',type=Path,required=True);p.add_argument('--output',type=Path,required=True);a=p.parse_args()
    result=check(read(a.report),a.image);write(a.output,result)
    print({key:result[key] for key in ('curves','cases','max_absolute_error')},'failures',len(result['failures']))
    if result['failures']:raise SystemExit(1)
