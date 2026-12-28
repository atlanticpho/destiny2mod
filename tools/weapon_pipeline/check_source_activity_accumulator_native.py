"""Execute original per-activity layer routing and instance accumulation.

Activities and cached parameters are explicit fixtures. This proves the
consumer, not which activities the original weapon state machine activates.
"""
if __name__ == '__main__':
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
import argparse
import struct
from check_source_layer_driver_native import NativeLayerDriver
from check_hud_graphics_native import IMAGE_SHA
from source_motion import write


class NativeActivityAccumulator(NativeLayerDriver):
    def setup_layers(self, independent=False, ignore_global_fade=False):
        self.setup({(1,17):0.25})
        b=bytearray(0x6000)
        base=0xa000
        def put(at,fmt,*values):struct.pack_into(fmt,b,at-base,*values)
        # Original table -> one 24-byte descriptor -> one group -> one node.
        put(0xa008,'<Qq',1,0xa100-0xa020)
        put(0xa100,'<Qq',1,0xa300-0xa118)
        b[0xa116-base]=2 if ignore_global_fade else 0
        put(0xa200,'<Qq',1,0xa220-0xa218)
        put(0xa220,'<HH',0,0)
        put(0xa300,'<Qq',1,0xa340-0xa318)
        put(0xa340,'<Qq',1,0xa3c0-0xa358)
        # No condition table: first node is unconditionally selected.
        b[0xa360-base]=1
        put(0xa364,'<f',0.8)
        put(0xa370,'<f',1.)
        put(0xa374,'<f',2.)
        put(0xa378,'<HH',17,1)
        b[0xa37d-base]=int(independent)
        b[0xa37f-base]=2
        put(0xa3c0,'<Iff',0,1.,0.5)
        # Runtime layer table wrapper -> one 0x78-byte accumulator.
        put(0xb000,'<Qq',1,0xb040-0xb018)
        self.uc.mem_write(self.heap+base,bytes(b))
        self.uc.mem_write(self.heap+0x10e8,struct.pack('<Q',self.heap+0xc000))
        self.uc.mem_write(self.heap+0x1090,struct.pack('<i',0))
        self.uc.mem_write(self.heap+0xc014,b'\x02')

    def raw_call(self, rva, args, stack=(), xmm=None):
        rsp=self.stack+0xf0008
        for n,value in enumerate(stack):
            self.uc.mem_write(rsp+0x28+8*n,struct.pack('<Q',value))
        self.call(rva,args,xmm)

    def begin(self):
        self.call(0x10474a0,(self.heap+0xb000,))

    def contribute(self, activity, activity_weight, global_fade=1.,
                   parameter=0.25, layer_weight=0.8, activity_class=2):
        self.uc.mem_write(self.heap+0x4000+17*16,struct.pack('<4f',*([parameter]*4)))
        self.uc.mem_write(self.heap+0xa364,struct.pack('<f',layer_weight))
        self.uc.mem_write(self.heap+0xc014,bytes([activity_class]))
        fbits=lambda v:struct.unpack('<I',struct.pack('<f',v))[0]
        self.raw_call(0x1047a20,(self.heap+0xa000,self.heap+0xa200,0,activity),
            (fbits(activity_weight),self.heap,0,fbits(1/60),self.heap+0xb000),
            {2:global_fade})
        return self.records()

    def records(self):
        count=struct.unpack('<I',self.uc.mem_read(self.heap+0xb0b0,4))[0]
        if count>4:raise ValueError('Original layer count exceeds capacity')
        result=[]
        for i in range(count):
            raw=self.uc.mem_read(self.heap+0xb040+i*28,28)
            identity,weight,clip_value,pool,group,node,new,updated,kind=struct.unpack_from('<iffHHHBBB',raw)
            time=struct.unpack_from('<f',raw,24)[0]
            result.append(dict(identity=identity,weight=weight,pool=pool,group=group,
                node=node,new=bool(new),updated=bool(updated),activity_class=kind,
                sample_time=time,clip_value=clip_value))
        return result


def check(image):
    from source_export_guards import require_legacy_export_safe
    require_legacy_export_safe(None,None,operation='Retired SK2999 comparison')
    o=NativeActivityAccumulator(image);cases=[]
    for independent in (False,True):
        for ignore_global_fade in (False,True):
            o.setup_layers(independent,ignore_global_fade)
            first=o.contribute(3,.4,.5,parameter=.25)
            second=o.contribute(7,.6,.5,parameter=.75)
            factor=1 if ignore_global_fade else .5
            assert abs(first[0]['weight']-.8*.4*factor)<1e-7
            if independent:
                assert len(second)==2 and [r['identity'] for r in second]==[3,7]
                assert [r['sample_time'] for r in second]==[.5,1.5]
            else:
                assert len(second)==1 and second[0]['identity']==-1
                assert abs(second[0]['weight']-.8*factor)<1e-7
                assert second[0]['sample_time']==.5, 'Shared instance advanced twice'
            o.begin();next_frame=o.contribute(7,.9,parameter=.75)
            assert abs(next_frame[0 if not independent else 1]['weight']-.72)<1e-6
            assert next_frame[0 if not independent else 1]['sample_time']==1.5
            cases.append(dict(independent=independent,ignore_global_fade=ignore_global_fade,
                first=first,second=second,next_frame=next_frame))
    o.setup_layers();o.contribute(3,1.,layer_weight=.8)
    assert o.contribute(7,1.,layer_weight=.8)[0]['weight']==1.
    assert len(o.contribute(9,1.,activity_class=3))==2
    # Original insertion takes the literal un-clamped; only duplicate addition
    # saturates. This distinction catches accidental generic clamp-at-entry.
    o.setup_layers();assert o.contribute(3,1.,layer_weight=1.5)[0]['weight']==1.5
    assert o.contribute(7,1.,layer_weight=1.5)[0]['weight']==1.
    o.setup_layers(independent=True)
    for i in range(4):o.contribute(i,.1*(i+1))
    assert len(o.contribute(4,1.))==4
    o.begin();replaced=o.contribute(4,1.)
    assert replaced[0]['identity']==4 and len(replaced)==4
    return dict(native_build='SK2999',native_image_sha256=IMAGE_SHA,cases=cases,
        consumer_rvas=['010474A0','01047A20','01047590','0104A410','01049F70','0104C9D0'],
        original_route_and_accumulator_executed=True,weight_saturation_verified=True,
        action_identity_and_class_verified=True,once_per_frame_time_verified=True,
        capacity_replacement_verified=True,activity_inputs_explicit=True,
        latest_layout_adapter_verified=False,original_activity_producers_recovered=False,
        runtime_installed=False)


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--image',required=True)
    p.add_argument('--output',required=True);a=p.parse_args();report=check(a.image)
    write(a.output,report);print('PASS original activity routing, shared-layer accumulation and time scheduling')
