"""Compare recovered firing primitives to bounded pinned original instructions.

External provider values, ADS input and the native firing mode are fixtures.
No successful projectile emission, full barrel scheduler or newest executable
is claimed. Phase-1 continuation is checked after the confirmed-success path.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import itertools
import struct
from check_hud_graphics_native import NativeVm, IMAGE_SHA
from source_motion import write
from source_firing_lifecycle import burst_gate, rate_interval, exit_phase, after_successful_shot


class Oracle:
    def __init__(self, image):
        from unicorn import UC_HOOK_CODE
        self.vm = NativeVm(image)
        self.uc, self.reg = self.vm.uc, self.vm.reg
        self.state, self.override = self.vm.heap, self.vm.heap+0x4000
        self.inputs = {}
        self.calls = []
        self.uc.hook_add(UC_HOOK_CODE, self.hook)

    def ret(self):
        rsp = self.uc.reg_read(self.reg.UC_X86_REG_RSP)
        address = struct.unpack('<Q', self.uc.mem_read(rsp, 8))[0]
        self.uc.reg_write(self.reg.UC_X86_REG_RSP, rsp+8)
        self.uc.reg_write(self.reg.UC_X86_REG_RIP, address)

    def float_out(self, value):
        self.uc.reg_write(self.reg.UC_X86_REG_XMM0, struct.unpack('<I', struct.pack('<f', value))[0])

    def hook(self, uc, address, size, _):
        rva = address-self.vm.base
        if rva == 0xb8b7f0:
            offset = uc.reg_read(self.reg.UC_X86_REG_RCX)-self.state-0xe0
            if offset % 48 or offset//48 not in (22,23,24,25):
                raise ValueError('Unexpected provider read')
            index = offset//48
            self.calls.append(dict(function='provider', index=index))
            self.float_out(self.inputs['minimum' if index in (22,23) else 'maximum'])
            self.ret()
        elif rva == 0xcb3fc0:
            self.calls.append(dict(function='evaluated_source_rate'))
            self.float_out(self.inputs['rate'])
            self.ret()
        elif rva == 0xcc3550:
            self.calls.append(dict(function='ads_fixture'))
            uc.reg_write(self.reg.UC_X86_REG_RAX, int(self.inputs.get('ads', False)))
            self.ret()
        elif rva == 0xcb5df0:
            # Do not execute the protected prologue or fake its subcalls. The
            # decision to enter it is the observation; its state-write window
            # is executed independently below with explicit recovery inputs.
            self.calls.append(dict(function='exit_phase', interrupted=bool(uc.reg_read(self.reg.UC_X86_REG_RDX)&255)))
            self.ret()

    def fixture(self, *, minimum=0, maximum=0, count=0, trigger=False,
                forced=False, rate=10., mode=0, ads=False):
        self.inputs = dict(minimum=minimum, maximum=maximum, rate=rate, ads=ads)
        self.calls=[]
        b=bytearray(0x5000)
        b[0x16f9]=1
        b[0xf50]=(2 if trigger else 0)|(4 if forced else 0)
        struct.pack_into('<i', b, 0x16f0, -1)
        struct.pack_into('<i', b, 0x1710, count)
        struct.pack_into('<q', b, 0x1718, 0x4000-0x1718)
        b[0x4108]=mode
        b[0x4109]=mode
        self.uc.mem_write(self.state, bytes(b))
        rsp=self.vm.stack+0xf0008
        self.uc.mem_write(rsp-0x100, bytes(0x300))
        self.uc.mem_write(rsp, struct.pack('<Q', self.vm.stop))
        self.uc.reg_write(self.reg.UC_X86_REG_RSP, rsp)
        for name in ('RCX','RBX','RSI','RDI'):
            self.uc.reg_write(getattr(self.reg, 'UC_X86_REG_'+name), self.state)
        return rsp

    def run(self, start, end):
        self.uc.emu_start(self.vm.base+start, end, count=30000)
        if self.uc.reg_read(self.reg.UC_X86_REG_RIP) != end:
            raise ValueError('Native lifecycle window did not finish')

    def gate(self, **kw):
        self.fixture(**kw)
        self.uc.reg_write(self.reg.UC_X86_REG_RDX, self.state+0x3000)
        self.uc.reg_write(self.reg.UC_X86_REG_R8, self.state+0x3010)
        self.run(0xcbc8f0, self.vm.stop)
        return tuple(bool(self.uc.mem_read(self.state+off,1)[0]) for off in (0x3000,0x3010))

    def interval(self, rate):
        self.fixture(rate=rate)
        self.run(0xcb43e0, self.vm.stop)
        return struct.unpack('<f',struct.pack('<I',self.uc.reg_read(self.reg.UC_X86_REG_XMM0)&0xffffffff))[0]

    def exit(self, total, active, interrupted):
        rsp=self.fixture()
        self.uc.mem_write(rsp+0x60,struct.pack('<f',active))
        self.uc.mem_write(rsp+0x70,struct.pack('<f',total))
        self.uc.reg_write(self.reg.UC_X86_REG_RBX,int(interrupted))
        self.run(0xcb5e4d,self.vm.base+0xcb5e83)
        return self.uc.mem_read(self.state+0x16f9,1)[0],struct.unpack('<f',self.uc.mem_read(self.state+0x16fc,4))[0]

    def after(self, **kw):
        rsp=self.fixture(**kw)
        self.run(0xcd064b,self.vm.base+0xcd06d0)
        exits=[x for x in self.calls if x['function']=='exit_phase']
        return dict(trigger=bool(self.uc.mem_read(self.state+0xf50,1)[0]&2),
                    exit=bool(exits), interrupted=exits[0]['interrupted'] if exits else None,
                    remaining=struct.unpack('<f',self.uc.mem_read(self.state+0x16fc,4))[0],calls=list(self.calls))

    def successful_event(self, count, bit):
        self.fixture(count=count)
        self.uc.reg_write(self.reg.UC_X86_REG_R12,self.state+0x3000)
        self.uc.reg_write(self.reg.UC_X86_REG_RAX,bit)
        self.run(0xcb7c53,self.vm.base+0xcb7c61)
        return dict(events=self.uc.mem_read(self.state+0x3004,1)[0],
                    count=struct.unpack('<i',self.uc.mem_read(self.state+0x1710,4))[0])

    def mode(self, hip, ads_mode, ads):
        self.fixture(ads=ads)
        config=self.state+0x6000
        self.uc.mem_write(config+0x58,bytes((hip,ads_mode)))
        self.uc.reg_write(self.reg.UC_X86_REG_RDI,self.override)
        self.uc.reg_write(self.reg.UC_X86_REG_RSI,config)
        self.run(0xcf193e,self.vm.base+0xcf195e)
        self.uc.reg_write(self.reg.UC_X86_REG_RCX,self.state)
        self.uc.reg_write(self.reg.UC_X86_REG_RDX,self.state+0x3000)
        self.run(0xcbdd70,self.vm.stop)
        return dict(copied=list(self.uc.mem_read(self.override+0x108,2)),
                    selected=self.uc.mem_read(self.state+0x3000,1)[0])


def check(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    oracle=Oracle(image)
    report=dict(image_sha256=IMAGE_SHA,profile='SK2999',gates=[],intervals=[],exits=[],after_success=[],events=[],modes=[])
    for minimum,maximum,count,forced in itertools.product((0.,1.,3.,3.9),(0.,1.,3.),range(5),(False,True)):
        inputs=dict(minimum=minimum,maximum=maximum,count=count,forced=forced)
        reference=oracle.gate(**inputs)
        actual=burst_gate(minimum,maximum,count,forced)
        if actual!=reference:raise AssertionError((inputs,actual,reference))
        report['gates'].append(dict(**inputs,result=reference))
    for rate in (0.,0.00001,0.00009999,0.0001,-0.0001,1.,10.,12.,15.,60.):
        reference=oracle.interval(rate)
        if rate_interval(rate)!=reference:raise AssertionError(('interval',rate,reference))
        report['intervals'].append(dict(rate=rate,seconds=reference))
    for total,active,interrupted in itertools.product((0.,.1,.5),(0.,.01,.05),(False,True)):
        reference=oracle.exit(total,active,interrupted)
        if exit_phase(total,active,interrupted)!=reference:raise AssertionError(('exit',reference))
        report['exits'].append(dict(total=total,active=active,interrupted=interrupted,result=reference))
    for minimum,maximum,count,trigger,forced,mode in itertools.product((0.,3.),(0.,1.,3.),(1,2,3),(False,True),(False,True),(0,1,2)):
        inputs=dict(minimum=minimum,maximum=maximum,count=count,trigger=trigger,forced=forced,mode=mode,rate=10.)
        reference=oracle.after(**inputs)
        actual=after_successful_shot(minimum=minimum,maximum=maximum,shot_count=count,trigger=trigger,
            forced_stop=forced,firing_mode=mode,source_rate=10.,total_recovery=.1,active_recovery=0.)
        if (actual['phase']!=1)!=reference['exit'] or actual['trigger']!=reference['trigger']:
            raise AssertionError(('after',inputs,actual,reference))
        if not reference['exit'] and actual['remaining']!=reference['remaining']:
            raise AssertionError(('remaining',inputs,actual,reference))
        report['after_success'].append(dict(**inputs,result=reference))
    for count,bit in itertools.product(range(5),(1,2)):
        reference=oracle.successful_event(count,bit)
        if reference!=dict(events=bit,count=count+1):raise AssertionError(('event',reference))
        report['events'].append(dict(previous_count=count,bit=bit,result=reference))
    for hip,ads_mode,ads in itertools.product(range(3),range(3),(False,True)):
        reference=oracle.mode(hip,ads_mode,ads)
        if reference!=dict(copied=[hip,ads_mode],selected=ads_mode if ads else hip):
            raise AssertionError(('mode',reference))
        report['modes'].append(dict(hip=hip,ads_mode=ads_mode,ads=ads,result=reference))
    report.update(original_instructions_executed=True,full_scheduler_executed=False,
        latest_executable_parity_verified=False,mc_lifecycle_bound=False,
        explicit_fixture_inputs=['evaluated source providers','evaluated source rate','ADS input','firing mode'],
        windows=dict(gate='00CBC8F0',interval='00CB43E0',exit=['00CB5E4D','00CB5E83'],
                     after_success=['00CD064B','00CD06D0'],successful_event=['00CB7C53','00CB7C61'],
                     mode_copy=['00CF193E','00CF195E'],mode_selector='00CBDD70'))
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--image',required=True);p.add_argument('--output',required=True)
    a=p.parse_args();report=check(a.image);write(a.output,report)
    print('PASS',sum(len(report[k]) for k in ('gates','intervals','exits','after_success','events','modes')),'native lifecycle cases')
