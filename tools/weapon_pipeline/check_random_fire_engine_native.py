"""Prove the old kind-15 consumer and the latest indexed-random expression.

These are separate proofs. Latest parameter kind 15 is NOT asserted to share
the old ordinal's meaning until a schema/consumer correspondence is recovered.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import math
import struct
from pathlib import Path
from check_source_animation_engine_inputs_native import NativeEngineInputs
from check_hud_graphics_native import IMAGE_SHA
from hud_graphics import vector_evaluate
from source_motion import read,write


def check():
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    image=_project_path(Path('E:/A1/fallen/blockbench_native_animation/research/old_executable_synthetic_image.bin'))
    backend=NativeEngineInputs(image);native=backend.native;vm=native.vm;u=vm.uc;r=vm.reg;h=vm.heap
    if struct.unpack('<I',u.mem_read(vm.base+0x10527a8+15*4,4))[0]!=0x10526a6:
        raise ValueError('Original kind-15 dispatch changed')
    inventory=read('build/ads-native-fire-20261006/control-all-weapons/summary.json')['weapons']
    root=_project_path(Path(next(w['root'] for w in inventory if w['weapon']=='weapon_1393021133')))
    program=read(_project_path(root/'converted/source_animation_parameters.json'));source=program['parameters']['1:60']
    engine=program['parameters']['1:200']
    if source['dependencies']!=['1:200'] or engine['engine_kind_raw']!=15 or engine['hash']!='ED6F67C7':
        raise ValueError('Owned latest input path changed')
    expression=dict(bytecode=bytes.fromhex(source['bytecode']),instructions=source['instructions'],
                    constants=source['constants'],inputs=[dict(hash='1:200')])
    cases=[]
    for angle in (0.,.5,1.,2.,math.pi):
        quaternion=[0.,math.sin(angle/2),0.,math.cos(angle/2)]
        for velocity in ((0.,0.,0.,0.),(.2,.3,.4,0.),(3.,4.,0.,0.),(-2.,.7,-.6,99.),(300.,400.,0.,0.)):
            backend.velocity(velocity,quaternion)
            u.mem_write(h+0x8504,bytes([15]))
            for reg,value in ((r.UC_X86_REG_RCX,h+0x8500),(r.UC_X86_REG_RDX,h+0x1000),(r.UC_X86_REG_R8,h+0x8000)):
                u.reg_write(reg,value)
            native._call(0x10524d0)
            actual=list(struct.unpack('<4f',u.mem_read(h+0x8000,16)))
            available=bool(u.reg_read(r.UC_X86_REG_RAX)&255)
            length=math.sqrt(sum(v*v for v in velocity[:3]));error=max(abs(v-length) for v in actual)
            if not available or error>max(2e-6,length*1e-6):raise AssertionError((velocity,quaternion,actual,length))
            random=list(vm.run(expression,{'1:200':actual}));python=vector_evaluate(source['expression'],{'1:200':actual})
            if random!=python:raise AssertionError(('indexed expression',actual,random,python))
            cases.append(dict(world_velocity=velocity,root_quaternion=quaternion,old_kind15=actual,
                              latest_expression_on_explicit_old_input=random,length_maximum_error=error))
    result=dict(native_image_sha256=IMAGE_SHA,source_program=program['tag'],source_program_sha256=program['sha256'],
        source_parameter=source,source_engine_leaf=engine,old_functions=['010524D0','0104F960','0104FA00','00457BE0','003B7A80'],
        old_kind15_operation='length of inverse-root-rotated physics world linear velocity; W discarded',
        native_physics_read_executed=True,latest_expression_arithmetic_native_verified=True,
        latest_kind15_to_old_kind15_mapping_verified=False,
        production_engine_binding_authorized=False,
        remaining='Need latest kind-15 producer/schema correspondence; identical ordinal is insufficient.',cases=cases)
    write('build/ads-native-fire-20261006/random-engine-kind15-native.json',result)
    print('PASS',len(cases),'old engine and latest-expression probes; latest engine ABI remains unproved')


if __name__=='__main__':check()
