"""Execute every exported recoil provider in pinned SK2999 VM for Java fixtures.

Opcode adaptation is explicit. This proves expression arithmetic, not native
state selection or execution of the latest game's complete recoil controller.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import math
from pathlib import Path
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from hud_graphics import f32, vector_evaluate
from source_motion import read, write


def audit(report,image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    oracle=NativeVm(image);cases=[];weapons=[]
    for row in read(report)['weapons']:
        motion=row.get('angular_motion')
        if not motion:raise ValueError('Missing angular export '+row['weapon'])
        weapons.append(row['weapon'])
        providers=row['decoded_angular_parameters']['barrel_resources']['fraction_provider_curves']
        for slot,p in enumerate(providers):
            program=dict(p,inputs=[dict(hash='previous_recoil_fraction')])
            for previous in [0,.0001,.01,.05,.1,.25,.5,.75,.9,.9499,.95,.9501,.9999,1,1.0001]:
                previous=f32(previous)
                expected=oracle.run(program,{'previous_recoil_fraction':previous})
                expected=expected[0] if all(math.isfinite(x) for x in expected) else 0.
                python=vector_evaluate(p['expression'],{'previous_recoil_fraction':previous})
                python=python[0] if all(math.isfinite(x) for x in python) else 0.
                if abs(python-expected)>1e-6:raise ValueError('Native provider mismatch '+row['weapon'])
                cases.append(dict(weapon=row['weapon'],slot=slot,previous=previous,
                    expression=motion['provider_branches'][slot],expected=expected))
    return dict(image_sha256=IMAGE_SHA,entry_rva='003B7A80',weapons=weapons,cases=cases,
                latest_opcode_adapter=True,native_second_selector_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    for key in ('report','image','output'):p.add_argument('--'+key,type=Path,required=True)
    a=p.parse_args();r=audit(a.report,a.image);write(a.output,r)
    print(f"Native provider fixtures: {len(r['weapons'])} weapons, {len(r['cases'])} cases")
