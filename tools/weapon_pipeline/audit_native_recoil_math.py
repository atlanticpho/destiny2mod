"""Execute recovered SK2999 weapon-state functions against the math port.

Offline only. CRT functions and explicitly supplied external inputs are hooked;
spring integration, caps, phase changes and vector interpolation execute the
original instructions. This is not proof of current-build parameter binding or
proof that these weapon-state angles are the player's aim angles.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import hashlib
import json
import math
import random
import struct
from pathlib import Path

import capstone
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
from unicorn.x86_const import (UC_X86_REG_RIP, UC_X86_REG_RSP, UC_X86_REG_RCX,
    UC_X86_REG_RDX, UC_X86_REG_R8, UC_X86_REG_R9, UC_X86_REG_XMM0, UC_X86_REG_XMM1)
from source_recoil_math import (f32, weapon_spring_step, target_return_step, angular_shot_target,
                                scope_parameters, native_zoom_ratio, recoil_fraction_shot, recoil_fraction_decay)
from unicorn.x86_const import UC_X86_REG_RAX, UC_X86_REG_RBX, UC_X86_REG_RDI, UC_X86_REG_XMM2, UC_X86_REG_XMM12, UC_X86_REG_XMM14

BASE = 0x140000000
SHA = '05e1003488d03739f2e9dd7f563f751a8f77bcfe6deee77a8439530ef3b6e26c'


def audit(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    blob = _project_path(Path(image)).read_bytes()
    if hashlib.sha256(blob).hexdigest() != SHA:
        raise ValueError('Unsupported recovered executable')
    # Resolve CRT names through the PE import directory, not from resemblance
    # of the equations or the order of neighboring import thunks.
    pe = struct.unpack_from('<I', blob, 0x3c)[0]
    imports, size = struct.unpack_from('<II', blob, pe+24+112+8)
    symbols = {}
    for at in range(imports, imports+size, 20):
        original, _, _, name, first = struct.unpack_from('<5I', blob, at)
        if not any((original, name, first)):
            break
        if not original:
            continue
        index = 0
        while (pointer := struct.unpack_from('<Q', blob, original+index*8)[0]):
            if not pointer & (1 << 63):
                end = blob.index(b'\0', pointer+2)
                symbols[first+index*8] = blob[pointer+2:end].decode('ascii')
            index += 1
    crt = {0x187e958:'cosf', 0x187e964:'sinf', 0x187e95e:'expf', 0x187e96a:'sqrtf'}
    for rva, name in crt.items():
        if blob[rva:rva+2] != b'\xff\x25':
            raise ValueError('Unexpected math import thunk')
        iat = rva+6+struct.unpack_from('<i', blob, rva+2)[0]
        if symbols.get(iat) != name:
            raise ValueError('Native CRT import identity mismatch')
    u = Uc(UC_ARCH_X86, UC_MODE_64)
    u.mem_map(BASE, (len(blob)+4095)&~4095)
    u.mem_write(BASE, blob)
    scratch, stack, stop = 0x50000000, 0x51000000, 0x52000000
    for p in (scratch, stack, stop):
        u.mem_map(p, 0x10000)
    state, registry, slots, entity = scratch, scratch+0x2000, scratch+0x2100, scratch+0x3000
    source = entity+0x4000
    caps, speed = [0., 0.], 0.
    invoked = {}
    shot_inputs = None
    registrations = None
    definition_reads = []
    scope_inputs = None
    zoom_base_angle = None
    fraction_inputs = None
    fraction_trace=[]
    java_fixtures=[]

    def put(reg, value):
        u.reg_write(reg, struct.unpack('<I', struct.pack('<f', value))[0])

    def get(reg):
        return struct.unpack('<f', struct.pack('<I', u.reg_read(reg)&0xffffffff))[0]

    def hook(uc, address, size, _):
        rva = address-BASE
        if fraction_inputs is not None:
            fraction_trace.append(f'{rva:X}')
            del fraction_trace[:-24]
            if rva==0xcaf55f and 'provider_value' in fraction_inputs:
                uc.emu_stop();return
        if rva in (0x187e958, 0x187e964, 0x187e95e, 0x187e96a):
            functions = {0x187e958:math.cos, 0x187e964:math.sin, 0x187e95e:math.exp, 0x187e96a:math.sqrt}
            put(UC_X86_REG_XMM0, functions[rva](get(UC_X86_REG_XMM0)))
        elif registrations is not None and rva == 0xf3ff30:
            registrations.append(dict(index=u.reg_read(UC_X86_REG_R8),
                                      state_offset=u.reg_read(UC_X86_REG_RCX)-state))
        elif registrations is not None and rva == 0xf3f8f0:
            definition_reads.append(u.reg_read(UC_X86_REG_RCX)-source)
            put(UC_X86_REG_XMM0,1.)
        elif registrations is not None and rva == 0xf41820:
            pass # encrypted scalar storage; registration is the property ABI under test
        elif rva == 0x578d60:
            owner = u.reg_read(UC_X86_REG_RCX)-state
            if owner not in (0x15b0, 0x15e0):
                raise ValueError('Unexpected cap getter')
            put(UC_X86_REG_XMM0, caps[owner == 0x15e0])
        elif fraction_inputs is not None and rva == 0xb8b7f0:
            offset=u.reg_read(UC_X86_REG_RCX)-state
            if offset==0xaa0:value=fraction_inputs['recovery_time']
            elif offset in (0x2c0,0x2f0,0x320,0x350):value=fraction_inputs['base'][(offset-0x2c0)//0x30]
            else:raise ValueError('Unexpected recoil state getter')
            put(UC_X86_REG_XMM0,value)
        elif fraction_inputs is not None and rva==0xcc3550:
            u.reg_write(UC_X86_REG_RAX,int(fraction_inputs['ads']))
        elif fraction_inputs is not None and rva==0xcb6470:
            fraction_inputs['selected_index']=u.reg_read(UC_X86_REG_RDX)
            fraction_inputs['previous']=get(UC_X86_REG_XMM2)
            u.mem_write(u.reg_read(UC_X86_REG_R9),struct.pack('<f',fraction_inputs['provider_value']))
            u.reg_write(UC_X86_REG_RAX,int(fraction_inputs['provider_present']))
        elif fraction_inputs is not None and rva==0x3b9fe0:
            put(UC_X86_REG_XMM0,fraction_inputs['provider_value'])
        elif fraction_inputs is not None and rva==0xda9df0:
            u.reg_write(UC_X86_REG_RAX,1) # downstream mirror/notification only
        elif scope_inputs is not None and rva == 0xb8b7f0:
            offset=u.reg_read(UC_X86_REG_RCX)-state
            if offset not in (0xc80,0xcb0,0xce0):raise ValueError('Unexpected scope parameter')
            put(UC_X86_REG_XMM0,scope_inputs['base'][(offset-0xc80)//0x30])
        elif scope_inputs is not None and rva == 0xcbd190:
            u.reg_write(UC_X86_REG_RAX,source if scope_inputs['present'] else 0)
        elif scope_inputs is not None and rva == 0xde5cb0:
            put(UC_X86_REG_XMM0,scope_inputs['zoom'])
        elif zoom_base_angle is not None and rva == 0x18236e0:
            put(UC_X86_REG_XMM0,zoom_base_angle)
        elif rva == 0xcb3870 and scope_inputs is None:
            put(UC_X86_REG_XMM0, speed)
        elif shot_inputs is not None and rva == 0xb8b7f0:
            offset=u.reg_read(UC_X86_REG_RCX)-state
            if offset not in shot_inputs['fields']:raise ValueError('Unexpected shot field')
            put(UC_X86_REG_XMM0,shot_inputs['fields'][offset])
        elif shot_inputs is not None and rva in (0xcb3750,0xcb36b0,0xcb43e0):
            key={0xcb3750:'cap',0xcb36b0:'speed',0xcb43e0:'period'}[rva]
            put(UC_X86_REG_XMM0,shot_inputs[key])
        elif shot_inputs is not None and rva == 0x4ab120:
            u.reg_write(UC_X86_REG_RAX,scratch+0x9000)
        elif rva != 0x187c480 and not (rva==0xdabd90 and fraction_inputs is None):
            return
        invoked[f'{rva:08X}'] = invoked.get(f'{rva:08X}', 0)+1
        sp = u.reg_read(UC_X86_REG_RSP)
        ret = struct.unpack('<Q', u.mem_read(sp, 8))[0]
        u.reg_write(UC_X86_REG_RSP, sp+8)
        u.reg_write(UC_X86_REG_RIP, ret)

    u.hook_add(UC_HOOK_CODE, hook)

    def call(rva, dt=0.):
        sp = stack+0xff08
        u.mem_write(sp, struct.pack('<Q', stop))
        u.reg_write(UC_X86_REG_RSP, sp)
        u.reg_write(UC_X86_REG_RCX, state)
        for r in (UC_X86_REG_RDX, UC_X86_REG_R8, UC_X86_REG_R9):
            u.reg_write(r, 0)
        put(UC_X86_REG_XMM1, dt)
        u.emu_start(BASE+rva, stop, count=100000)
        if u.reg_read(UC_X86_REG_RIP) != stop:
            raise ValueError('Native function did not return')

    # Execute immutable mask constructors from the original image. No guessed
    # SSE lane masks or comparison tolerances are substituted.
    md = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
    for rva in range(0x61150, 0x613c0, 0x10):
        instructions = list(md.disasm(blob[rva:rva+17], BASE+rva))[:3]
        if (len(instructions) == 3 and instructions[2].mnemonic == 'ret'
                and all(i.mnemonic in ('movaps', 'movdqa') for i in instructions[:2])):
            call(rva)
    tolerance = struct.unpack('<f', u.mem_read(BASE+0x267ac50, 4))[0]
    if not 0 < tolerance < .001:
        raise ValueError('Original vector comparison mask was not initialized')
    u.mem_write(BASE+0x2439c70, struct.pack('<Q', registry))
    u.mem_write(registry, struct.pack('<Q', slots))
    u.mem_write(slots+8, struct.pack('<Q', entity))
    u.mem_write(slots+0x30, struct.pack('<II', 1, 0))

    def setup():
        u.mem_write(state, bytes(0x1800))
        u.mem_write(state+8, struct.pack('<Q', 0x4000))
        u.mem_write(state+0x16f9, b'\x01')
        u.mem_write(state+0xf50, b'\x20')  # notification already dirty

    def check(actual, expected):
        err = max(abs(a-b) for a, b in zip(actual, expected))
        if err > 3e-5*max(1., *(abs(v) for v in expected)):
            raise AssertionError((actual, expected, err))
        return err

    setup();registrations=[]
    call(0xcc2120)
    parameter_registration=registrations;registrations=None
    expected_registration=[dict(index=i,state_offset=0xe0+0x30*i) for i in range(74)]
    if parameter_registration!=expected_registration or definition_reads!=[0x10+0x20*i for i in range(74)]:
        raise AssertionError('Original weapon property registration ABI differs')

    rng = random.Random(20261005)
    spring_cases, return_cases = [], []
    for damping in (-.2, 0., .2, .8, .9999, 1., 1.0001, 1.01, 2.):
        for hz in (0., 1., 7.):
            for dt in (0., 1/240, 1/60, .1):
                setup()
                p = [f32(rng.uniform(-.3, .3)) for _ in range(3)]
                v = [f32(rng.uniform(-2., 2.)) for _ in range(3)]
                damping, hz, dt = map(f32, (damping, hz, dt))
                caps[:] = [.75, .5]
                u.mem_write(state+0x1610, struct.pack('<6f', *v, *p))
                u.mem_write(source+0x1700, struct.pack('<2f', damping, hz))
                u.mem_write(source+0x18e8, struct.pack('<f', 1.))
                expected_p, expected_v = weapon_spring_step(p, v, damping, hz, *caps, dt)
                call(0xccc610, dt)
                actual = struct.unpack('<6f', u.mem_read(state+0x1610, 24))
                error = check(actual, expected_v+expected_p)
                spring_cases.append(dict(damping=damping, hz=hz, dt=dt, max_error=error))
    for p, v in (([.001]*3, [.001]*3), ([0.]*3, [0.]*3)):
        setup()
        u.mem_write(state+0x1610, struct.pack('<6f', *v, *p))
        call(0xccc610, .016)
        assert struct.unpack('<6f', u.mem_read(state+0x1610, 24)) == (0.,)*6

    trajectories = []
    for fps in (30, 60, 144):
        setup()
        p, v = [0., 0., 0.], [1., -.5, .2]
        caps[:] = [3., 1.]
        damping, hz, dt = f32(.6), 4., f32(1/fps)
        u.mem_write(state+0x1610, struct.pack('<6f', *v, *p))
        u.mem_write(source+0x1700, struct.pack('<2f', damping, hz))
        largest = 0.
        for frame in range(fps*2):
            # Repeated impulses exercise retained velocity at the position cap.
            if frame and frame % max(1, fps//10) == 0 and frame < fps:
                v[0] += 1.
                original = struct.unpack('<f', u.mem_read(state+0x1610, 4))[0]
                u.mem_write(state+0x1610, struct.pack('<f', original+1.))
            p, v = weapon_spring_step(p, v, damping, hz, *caps, dt)
            call(0xccc610, dt)
            actual = struct.unpack('<6f', u.mem_read(state+0x1610, 24))
            largest = max(largest, check(actual, v+p))
        trajectories.append(dict(fps=fps, frames=fps*2, max_error=largest))

    for speed in (0., .05, .2):
        for remaining in (0., .01, .1):
            for dt in (0., .005, .1, .5):
                setup()
                speed, remaining, dt = map(f32, (speed, remaining, dt))
                p, t = [f32(x) for x in (.04, -.03)], [f32(x) for x in (.1, .05)]
                u.mem_write(state+0xfd0, struct.pack('<f', remaining))
                u.mem_write(state+0xff0, struct.pack('<4f', *t, 0., 0.))
                u.mem_write(state+0x1000, struct.pack('<4f', *p, 0., 0.))
                expected = target_return_step(p, t, remaining, speed, dt, tolerance)
                call(0xcced10, dt)
                actual_p = list(struct.unpack('<2f', u.mem_read(state+0x1000, 8)))
                actual_t = list(struct.unpack('<2f', u.mem_read(state+0xff0, 8)))
                actual_r = struct.unpack('<f', u.mem_read(state+0xfd0, 4))[0]
                error = check(actual_p+actual_t+[actual_r], expected[0]+expected[1]+[expected[2]])
                return_cases.append(dict(speed=speed, remaining=remaining, dt=dt, max_error=error))
                java_fixtures.append(dict(kind='return',inputs=p+t+[remaining,speed,dt,tolerance],
                                          expected=actual_p+actual_t+[actual_r]))

    # Execute the complete target-generation block, including native RNG,
    # trigonometry, lane masks and norm limiting. Entity/permission checks and
    # the unrelated timer before CAF55F are outside this fixture.
    shot_cases=[]
    for fraction in (0.,.25,1.):
      for cap in (0.,.02,.3):
       for velocity in (0.,.2):
        for seed in (0,0x12345678,0xffffffff):
            setup()
            minimum=list(map(f32,(-.03,.04,.05,.02)))
            maximum=list(map(f32,(.04,-.01,.015,.03)))
            current=list(map(f32,(.008,-.003)))
            multiplier=f32(.7);cap=f32(cap);velocity=f32(velocity);period=f32(.1)
            shot_inputs=dict(fields=dict(zip((0xb00,0xb30,0xb60,0xb90),minimum)),
                             cap=cap,speed=velocity,period=period)
            shot_inputs['fields'].update(zip((0xbc0,0xbf0,0xc20,0xc50),maximum))
            u.mem_write(scratch+0x9000,struct.pack('<I',seed))
            u.mem_write(state+0xf10,struct.pack('<f',fraction))
            u.mem_write(state+0xfd4,struct.pack('<f',multiplier))
            u.mem_write(state+0x16f0,struct.pack('<i',-1))
            u.mem_write(state+0x1000,struct.pack('<4f',*current,0.,0.))
            u.reg_write(UC_X86_REG_RBX,state)
            u.reg_write(UC_X86_REG_RSP,stack+0xf000)
            put(UC_X86_REG_XMM12,1.);put(UC_X86_REG_XMM14,0.)
            u.emu_start(BASE+0xcaf55f,BASE+0xcaf907,count=10000)
            if u.reg_read(UC_X86_REG_RIP)!=BASE+0xcaf907:raise ValueError('Shot block did not finish')
            actual=list(struct.unpack('<2f',u.mem_read(state+0xfe0,8)))
            actual+=list(struct.unpack('<2f',u.mem_read(state+0xff0,8)))
            actual+=list(struct.unpack('<f',u.mem_read(state+0xfd0,4)))
            delta,target,duration,next_seed=angular_shot_target(current,minimum,maximum,fraction,seed,
                                                               multiplier,cap,velocity,period)
            if struct.unpack('<I',u.mem_read(scratch+0x9000,4))[0]!=next_seed:raise AssertionError('Native RNG differs')
            error=check(actual,delta+target+[duration])
            shot_cases.append(dict(fraction=fraction,cap=cap,speed=velocity,seed=seed,max_error=error))
            java_fixtures.append(dict(kind='shot',inputs=current+minimum+maximum+[fraction,multiplier,cap,velocity,period],
                                      seed=seed,next_seed=struct.unpack('<I',u.mem_read(scratch+0x9000,4))[0],expected=actual))
    shot_inputs=None

    # Scope modifiers are read by the actual getters, rather than supplied as
    # the final cap/speeds. External scope selection and camera ratio remain
    # explicit inputs; the ratio's downstream arithmetic is checked separately.
    scope_cases=[]
    for present in (False,True):
      for zoom in (None,0.,.00005,1.,1.7,4.):
       for modifiers in ((1.,1.,1.),(.5,1.,.8),(0.,.5,0.)):
        setup();base=list(map(f32,(.13,.8,.6)));modifiers=list(map(f32,modifiers))
        scope_inputs=dict(base=base,present=present,zoom=zoom)
        u.mem_write(source+0xec,struct.pack('<3f',*modifiers))
        u.mem_write(state+0x16f0,struct.pack('<i',-1 if zoom is None else 0))
        actual=[]
        for rva in (0xcb3750,0xcb36b0,0xcb3870):
            call(rva);actual.append(get(UC_X86_REG_XMM0))
        expected=scope_parameters(base,modifiers if present else [1.]*3,zoom)
        error=check(actual,expected[:3])
        scope_cases.append(dict(scope_present=present,zoom=zoom,modifiers=modifiers,max_error=error))
        java_fixtures.append(dict(kind='scope',inputs=base+list(modifiers if present else [1.]*3),zoom=zoom,expected=actual))
    scope_inputs=None

    zoom_cases=[]
    for forward in (False,True):
      for phase in (0.,.25,.5,1.):
       for a,b in ((1.2,.4),(.3,1.),(0.,0.)):
        setup();zoom_base_angle=f32(1.5)
        # DE2B20 loads xmm0 from +64, xmm1 from +44; 36A100 performs
        # a+(b-a)*phase. The +80 flag reverses phase, not the endpoints.
        u.mem_write(state+0x64,struct.pack('<f',a))
        u.mem_write(state+0x44,struct.pack('<f',b))
        u.mem_write(state+0x80,bytes([int(forward)]))
        call(0xde2b20,phase)
        expected=native_zoom_ratio(phase,a,b,zoom_base_angle,forward)
        error=check([get(UC_X86_REG_XMM0)],[expected])
        zoom_cases.append(dict(forward=forward,phase=phase,endpoints=[a,b],max_error=error))
        java_fixtures.append(dict(kind='zoom',inputs=[phase,a,b,zoom_base_angle],forward=forward,expected=[get(UC_X86_REG_XMM0)]))
    zoom_base_angle=None

    def setup_fraction(current,lower,upper):
        setup()
        # The scalar resource is explicitly supplied, not inferred from a
        # current-build offset. Its original min/max accesses execute below.
        u.mem_write(state+0xef8,struct.pack('<Q',0x5000))
        u.mem_write(state+0xf10,struct.pack('<f',current))
        u.mem_write(state+0xf14,b'\x01') # suppress dirty notification
        u.mem_write(entity+0x5010,struct.pack('<4f',lower,upper,lower,upper))

    fraction_shots=[]
    for ads in (False,True):
     for stance in (False,True):
      for present in (False,True):
       for provider in (-.5,.2,2.):
        current=f32(.3);lower,upper=0.,1.;multiplier=f32(.7)
        setup_fraction(current,lower,upper)
        fraction_inputs=dict(ads=ads,base=[.1,.2,.3,.4],provider_value=provider,provider_present=present)
        u.mem_write(state+0xfd4,struct.pack('<f',multiplier))
        u.reg_write(UC_X86_REG_RBX,state);u.reg_write(UC_X86_REG_RDI,int(stance))
        u.reg_write(UC_X86_REG_RSP,stack+0xf000)
        try:u.emu_start(BASE+0xcaf438,BASE+0xcaf55f,count=10000)
        except Exception as error:
            raise RuntimeError(f'Fraction producer at {u.reg_read(UC_X86_REG_RIP):X}, {fraction_inputs}, {fraction_trace}') from error
        if u.reg_read(UC_X86_REG_RIP)!=BASE+0xcaf55f:raise ValueError('Fraction producer did not finish')
        index=(2 if ads else 0)+(1 if stance else 0)
        if fraction_inputs['selected_index']!=index or fraction_inputs['previous']!=current:
            raise AssertionError('Native state provider inputs differ')
        # Native property order is normal, ADS, stance, ADS+stance.
        base=fraction_inputs['base'][(1 if ads else 0)+(2 if stance else 0)] if present else .1
        expected=recoil_fraction_shot(base,provider,multiplier,lower,upper)
        actual=struct.unpack('<f',u.mem_read(state+0xf10,4))[0]
        fraction_shots.append(dict(ads=ads,stance_condition=stance,provider_present=present,
            provider_value=provider,max_error=check([actual],[expected])))
        java_fixtures.append(dict(kind='fraction_shot',inputs=[base,provider,multiplier,lower,upper],expected=[actual]))

    fraction_decays=[]
    for suspended in (False,True):
     for recovery in (0.,.00005,.5,2.):
      for dt in (0.,.016,2.):
        setup_fraction(.3,0.,1.);fraction_inputs=dict(recovery_time=recovery)
        u.mem_write(state+0x16f9,bytes([int(suspended)]))
        call(0xcced10,dt)
        actual=struct.unpack('<f',u.mem_read(state+0xf10,4))[0]
        expected=recoil_fraction_decay(.3,dt,recovery,0.,1.,suspended)
        fraction_decays.append(dict(suspended=suspended,recovery=recovery,dt=dt,max_error=check([actual],[expected])))
        java_fixtures.append(dict(kind='fraction_decay',inputs=[.3,dt,recovery,0.,1.],suspended=suspended,expected=[actual]))
    fraction_inputs=None

    return dict(image_sha256=SHA, build='SK2999', spring_cases=spring_cases, trajectories=trajectories,
        java_fixtures=java_fixtures,
        shot_target_cases=shot_cases,
        scope_parameter_cases=scope_cases,zoom_ratio_cases=zoom_cases,
        fraction_shot_cases=fraction_shots,fraction_decay_cases=fraction_decays,
        property_registration=parameter_registration,property_definition_offsets=definition_reads,
        terminal_zero_cases=2, return_cases=return_cases, vector_tolerance=tolerance,
        original_functions=['0034C690','00351810','00CCC610','00CCED10','00CC7AD0','00CAF55F..00CAF907','0036A100','00CC2120',
                            '00CB3750','00CB36B0','00CB3870','00DE2B20','00CAF438..00CAF55F','00CBC5B0','00DABD90','00DAAF20'],
        crt_imports_verified={f'{r:08X}':name for r,name in crt.items()},
        hooks_invoked=invoked,
        supplied_inputs=['resource damping and frequency','planar and roll cap getters','return-speed getter',
                         'shot direction getters, state fraction, multiplier, angle cap, outward speed, period and initial RNG',
                         'scope selection, base properties, scope modifiers, camera ratio for scope cases',
                         'remapped zoom phase, angle endpoints and external base angle for zoom cases',
                         'fraction provider result, ADS and unidentified stance conditions, scalar bounds, growth and recovery properties'],
        omitted_side_effects=['unrelated auxiliary timers','stack-cookie check','dirty-state notification'],
        native_math_executed=True, latest_parameter_binding_verified=False,
        gameplay_aim_consumer_verified=False, runtime_installed=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('image', type=Path)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    result = audit(args.image)
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(result, indent=2))
    print(json.dumps({k:len(v) if k.endswith('_cases') and isinstance(v,list) else v for k,v in result.items()
        if k in ('spring_cases','return_cases','shot_target_cases','scope_parameter_cases','zoom_ratio_cases','fraction_shot_cases','fraction_decay_cases',
                 'terminal_zero_cases','runtime_installed','native_math_executed')}))
