"""Close only the two base barricades' selected Work28 world child surfaces."""
import copy
import struct
import prepare_barricade_continuation as b
from close_solar_work2 import decode
from hud_transition import decode_scalar_curve
from prepare_thermite_continuation import timeline
from inspect_clips import array as wrapper_array
from source_barrel_recoil import owned_pair
from divinity_current_native_index import CurrentNativeIndex


def main():
    out=b.SOURCE/'stage4';source=copy.deepcopy(b.base.read(b.SOURCE/'stage1/barricade_source.json'))
    work2=copy.deepcopy(b.base.read(b.SOURCE/'stage2/work2_channels.json'));contracts=[]
    models=b.base.read(b.SOURCE/'terminal_models/entity_models.json')
    # This shared source2D6A's real2EA3 timer config, not a Work duration.
    lp=b.SOURCE/'terminal_components/raw/80A5AE4B.bin';life=lp.read_bytes()
    assert struct.unpack_from('<qII',life,0x330)==(-304,0x80C3A792,0)
    timer_pair=owned_pair(life,0x200,'80A5AE4B',0x80802EA3,0x80802EA4)
    expression_pair=owned_pair(life,0x298,'80A5AE4B',0x8080862F,0x80808630)
    expression=decode_scalar_curve(life,0x2a8,'latest',input_name='source_wallclock')
    assert expression['bytecode']==[66,0,76,0] and expression['constants']==[[struct.unpack('<f',bytes.fromhex('cdcccc3e'))[0]]*4]
    assert life[0x200+0x90]==0 and life[0xf0+0xb1]==1
    native=CurrentNativeIndex();readers=[]
    for rva in [0xB80960,0xB80E30,0xB80A80,0x1649AD0,0xB80BB0,0xB80D30]:
        path=out/'native'/f'{rva:08X}.asm';parts=native.dump(rva,path)
        readers.append(dict(rva=f'{rva:08X}',assembly=b.base.ref(path),parts=[dict(start=f'{lo:08X}',end=f'{hi:08X}',raw=native.image[lo:hi].hex())for lo,hi,_ in parts]))
    parent_path=b.SOURCE/'world_components/raw/80C32F1E.bin';parent=parent_path.read_bytes()
    parent_timer=owned_pair(parent,0x200,'80C32F1E',0x80802EA3,0x80802EA4)
    parent_expression=owned_pair(parent,0x298,'80C32F1E',0x8080862F,0x80808630)
    pc=decode_scalar_curve(parent,0x2a8,'latest',input_name='source_wallclock')
    assert pc['bytecode']==[66,0,76,0]and pc['constants']==[[20]*4]
    assert not b.base.array(parent,0x298+0x40,40)and parent[0x290]==0 and parent[0x1a1]==1
    assert struct.unpack_from('<qII',parent,0x330)==(-304,0x80C3A792,0)
    bindings=[]
    for _,_,wrapper,seq,graph,_ in b.PAIRS:
        p=b.WRAPPERS/(wrapper+'.bin');raw=p.read_bytes();found=[]
        for at in wrapper_array(raw,24,56):
            a=struct.unpack_from('<IIQII',raw,at);c=struct.unpack_from('<IIQII',raw,at+24)
            if c[:3]==(0x80C32F1E,0x808098D2,0x330):
                assert a[0]==int(graph,16)and a[1]==0x808095B0
                found.append(dict(wrapper=wrapper,graph=graph,source=b.base.ref(p),offset=at,raw56=raw[at:at+56].hex()))
        assert len(found)==1;bindings+=found
    parent_lifetime=dict(source=b.base.ref(parent_path),timer_pair=parent_timer,expression_pair=parent_expression,
        source_expression=pc,source_expression8630_raw=parent[0x298:0x2f8].hex(),source_runtime2EA4_raw=parent[0xf0:0x1a8].hex(),
        bound_inputs=[],activeB1=1,source_flag90=0,remaining_key='414428AF',getter='C3A792 selector10 -> B80960 broadcasts10D2220(A0) and returnsB1',
        start='B80E30 ->1649AD0 instance20 ->source862F@298/8630@110 ->constant20.0 ->10D22E0 ->A0',
        update='B80A80 activeB1 subtracts minUnsigned(delta,A0); zero invokesB80BB0 destruction; HP/owner removal may end sooner',
        wrappers=bindings,original_seconds=20,MC_seconds_to_ticks='20Hz bridge ->400 ticks, only these two Solar profiles',
        hold_group3='Independent30-second repeat_forever visual segment, not the lifetime source',
        current_image_sha256=native.sha256,native_readers=readers)
    source['actual_basic_world_lifetime']=parent_lifetime
    for mode,wrapper,seq,model in [('TOWERING_END','80C3C0E6','80A5AE5B','80A5AE59'),('RALLY_END','80C38718','80C339BA','80C339B1')]:
        wp=b.SOURCE/'terminal_children/raw'/(wrapper+'.bin');wb=wp.read_bytes()
        actual=next(x for x in models if x['entity']==wrapper);assert actual['model']==model
        path=b.SOURCE/'terminal_components/raw'/(seq+'.bin');raw=path.read_bytes();de=b.base.resource(raw,24)[1];rt=b.base.resource(raw,16)[1]
        definitions=b.base.array(raw,de+0x1f8,56);states=b.base.array(raw,rt+0xf0,64);assert len(definitions)==len(states)==4
        for i,(d,s)in enumerate(zip(definitions,states)):
            assert struct.unpack_from('<Q',raw,d+8)[0]==s and struct.unpack_from('<Q',raw,s+8)[0]==d
            work2['channels'].append(dict(sequence=seq,index=i,key=f'{b.base.u32(raw,d+48):08X}',definition_offset=d,state_offset=s,
                initial_value_bits=list(struct.unpack_from('<4I',raw,s+32)),initial_active_references=b.base.u32(raw,s+48)))
        nodes=b.base.sequence_nodes(raw)
        for node in nodes:
            if node['group']!='work':continue
            at=node['offset'];kind=raw[at+28];assert kind==2
            node.update(kind=kind,flags=f'{b.base.u32(raw,at+8):08X}',configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)),configured_duration_range=list(struct.unpack_from('<2f',raw,at+20)))
            target=struct.unpack_from('<i',raw,at+40)[0];ex=at+48
            code=bytes(raw[x]for x in b.base.array(raw,ex,1));constants=[list(struct.unpack_from('<4I',raw,x))for x in b.base.array(raw,ex+16,16)]
            assert not b.base.array(raw,ex+48,4)
            ast,trace=decode(code,constants,['original_progress_input0'])
            work2['works'].append(dict(sequence=seq,work=node['index'],source=b.base.ref(path),raw112=raw[at:at+112].hex(),
                target=target,key=f'{b.base.u32(raw,definitions[target]+48):08X}',expression=ast,bytecode=code.hex(),instructions=trace))
        # Actual graph property8 is the shared2D6A remaining-time getter.
        bindings=[]
        for at in wrapper_array(wb,24,56):
            a=struct.unpack_from('<IIQII',wb,at);c=struct.unpack_from('<IIQII',wb,at+24)
            if a[:3]==(0x80A5AE4C,0x808095B0,0xe80):
                assert c[:3]==(0x80A5AE4B,0x808098D2,0x330);bindings.append(dict(offset=at,raw56=wb[at:at+56].hex()))
        assert len(bindings)==1
        base_seq='80C33171' if mode=='TOWERING_END' else '80C32FAF'
        base_raw=(b.SOURCE/'world_components/raw'/(base_seq+'.bin')).read_bytes();at=22880
        selector=b.base.u32(base_raw,at+0xb0);assert selector==(4 if mode=='TOWERING_END' else 5)
        assert base_raw[at+0x67]==2 and struct.unpack_from('<4f',base_raw,at+0x30)==(0,0,0,0)
        assert struct.unpack_from('<4f',base_raw,at+0x40)==(0,0,0,1)and struct.unpack_from('<2f',base_raw,at+0xbc)==(1,1)
        assert not b.base.array(base_raw,at+0xa0,72)
        contracts.append(dict(mc_phase=mode,wrapper=wrapper,sequence=seq,model=model,world_source=b.base.ref(wp),
            parent_sequence=base_seq,parent_work=28,parent_work_offset=at,frame_selector=selector,creation_kind=2,
            selected_route_kind=0,local_translation=[0,0,0,0],local_quaternion=[0,0,0,1],scale_range=[1,1],creation_inputs=[],
            lifetime_source=b.base.ref(lp),lifetime_expression=expression,lifetime_seconds=expression['constants'][0][0],timer_pair=timer_pair,expression_pair=expression_pair,
            lifetime_getter='C3A792 selector10 -> B80960 original2EA3 A0/B1',remaining_key='3FCB5CF1',remaining_bindings=bindings,
            selection='Base B03893DF gate -> group6/group9 -> Work28 actual declared child',
            original_work2_names_are_not_target_channel_names=True))
        source['phases'].append(dict(mc_phase=mode,wrapper=wrapper,source=b.base.ref(wp),actual_entity_model=model,
            graph='80A5AE4C',sequences=[dict(sequence=seq,source=b.base.ref(path),nodes=nodes)]))
    b.write(out/'barricade_source.json',source);b.write(out/'work2_channels.json',work2)
    b.write(out/'terminal_surfaces.json',dict(children=contracts,shared_graph=b.base.read(b.SOURCE/'stage2/terminal_graph.json'),
        MC_boundary='World model transform uses the same explicit MC fit as its parent. Unknown875C A16 producer remains an explicit MC policy. No native entity pool is ported.'))
    timeline(out,'barricade_source.json',2495523340)
    print(dict(terminal_surfaces=len(contracts),total_work2=len(work2['works'])))


if __name__=='__main__':main()
