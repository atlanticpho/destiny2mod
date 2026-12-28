"""Run original E30F60 ADS producer, including E2FDD0 and E32E10.

No execution hooks replace weight, selection, phase, or clip-duration logic.
Fixture handles resolve a minimal actor, bank, and absolute ADS clip. Scope
curve handle -1 exposes the supplied runtime scope amount directly.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import struct
from check_source_layer_driver_native import NativeLayerDriver
from check_hud_graphics_native import IMAGE_SHA
from source_activity_dispatch import weights, replacement_time
from source_motion import write


class NativeDispatch(NativeLayerDriver):
    def run_dispatch(self, scope, seconds, source_duration, available=True):
        b=bytearray(0x10000)
        def put(at, fmt, *v): struct.pack_into(fmt, b, at, *v)
        # Engine handle page: handles 0..4 map actor, controller, bank,
        # weapon definition, and the ADS clip respectively.
        put(0x1000,'<Q',self.heap+0x2000)
        put(0x2008,'<Q',self.heap+0x3000)
        put(0x2030,'<II',0x1000,0)
        self.uc.mem_write(self.base+0x2439c70,struct.pack('<Q',self.heap+0x1000))
        put(0x3030,'<i',-1);put(0x3088,'<f',scope)
        put(0x40d0,'<i',2);put(0x611c,'<i',-1)
        put(0x713c,'<h',19)
        scheduler=0x9000;output=0xa000
        put(scheduler+0x20,'<iii',1,3,0)
        # Only the current main action is active; no transition in progress.
        a=scheduler+0x88;b[a+9]=1
        put(a+0xc,'<I',0x9fac79c9)
        put(a+0x10,'<iii',-1,-1,3)
        put(a+0x20,'<ff',source_duration,seconds)
        b[scheduler+0x198:scheduler+0x198+0x54]=b'\xff'*0x54
        if available:put(scheduler+0x198+12,'<iii',-1,4,-1)
        self.uc.mem_write(self.heap,bytes(b))
        self.call(0xE30F60,(self.heap+scheduler,self.heap+output))
        raw=self.uc.mem_read(self.heap+output,0xac);count=raw[0xa8]
        rows=[dict(zip(('handle0','handle1','bank_row','weight','seconds'),
                 struct.unpack_from('<iiiff',raw,i*20))) for i in range(count)]
        return rows


def check(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    native=NativeDispatch(image);cases=[]
    for available in (False, True):
        for scope in (0.,.00005,.0001,.00011,.125,.5,.875,1.):
            for seconds in (0.,.1,.41666667,.83333333,1.25):
                duration=25/30.;rows=native.run_dispatch(scope,seconds,duration,available)
                hip=sum(r['weight'] for r in rows if r['bank_row']==3)
                ads=sum(r['weight'] for r in rows if r['handle1']==4)
                expected=weights(scope,1.,available)
                assert max(abs(hip-expected[0]),abs(ads-expected[1]))<1e-6,(rows,expected)
                for r in rows:
                    if r['handle1']==4:
                        assert abs(r['seconds']-replacement_time(seconds,duration,18/30.))<2e-7
                cases.append(dict(scope=scope,seconds=seconds,available=available,activities=rows))
    return dict(native_build='SK2999',native_image_sha256=IMAGE_SHA,cases=cases,
        producer_rvas=['00E30F60','00E2FDD0','00E32E10','00F527F0','00F50230','00A5D730'],
        original_ads_replacement_executed=True,normalized_phase_verified=True,
        missing_ads_keeps_hip_weight=True,weight_or_time_hooks=False,
        scope_curve_input_fixture=True,latest_executable_parity_verified=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--image',required=True)
    p.add_argument('--output',required=True);a=p.parse_args();write(a.output,check(a.image))
    print('PASS original ADS activity replacement: 80 cases, no weight/phase hooks')
