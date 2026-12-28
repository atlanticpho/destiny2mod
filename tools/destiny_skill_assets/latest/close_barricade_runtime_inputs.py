"""Only the two selected world sequences' actual channels, routes and sockets.

This keeps source initial receiver state distinct from missing parent imports.
The MC fit is a caller policy, never written into these original pose rows.
"""
import struct
from pathlib import Path
import prepare_barricade_continuation as b
from close_solar_work2 import decode
from inspect_clips import array as wrapper_array

S=b.SOURCE
J=b.base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'


def pose(raw,at):
    return 'pose('+','.join('0x%08X'%x for x in struct.unpack_from('<8I',raw,at))+')'


def main():
    works=[];channels=[];route_defs=[];route_rows=[];socket_defs=[];socket_rows=[];receivers=[]
    for mode,_,wrapper,seq,graph,_ in b.PAIRS:
        path=S/'world_components/raw'/(seq+'.bin');raw=path.read_bytes()
        body=b.base.resource(raw,24)[1];runtime=b.base.resource(raw,16)[1]
        defs=b.base.array(raw,body+0x1f8,56);states=b.base.array(raw,runtime+0xf0,64)
        assert len(defs)==len(states)
        names=[]
        for i,(d,s) in enumerate(zip(defs,states)):
            assert struct.unpack_from('<Q',raw,d+8)[0]==s and struct.unpack_from('<Q',raw,s+8)[0]==d
            name=f'{b.base.u32(raw,d+48):08X}';names.append(name)
            channels.append(dict(sequence=seq,index=i,key=name,definition_offset=d,state_offset=s,
                initial_value_bits=list(struct.unpack_from('<4I',raw,s+32)),
                initial_active_references=b.base.u32(raw,s+48)))
        for node in b.base.sequence_nodes(raw):
            if node['group']!='work' or raw[node['offset']+28]!=2:continue
            at=node['offset'];target=struct.unpack_from('<i',raw,at+40)[0];ex=at+48
            code=bytes(raw[x]for x in b.base.array(raw,ex,1))
            constants=[list(struct.unpack_from('<4I',raw,x))for x in b.base.array(raw,ex+16,16)]
            assert not b.base.array(raw,ex+48,4) # selected three local Work2s have no external inputs
            ast,trace=decode(code,constants,['original_progress_input0'])
            works.append(dict(sequence=seq,work=node['index'],source=b.base.ref(path),raw112=raw[at:at+112].hex(),
                target=target,key=names[target],expression=ast,bytecode=code.hex(),instructions=trace))
        cache=runtime+0x260;pp=b.base.array(raw,cache+0x30,32);ff=b.base.array(raw,cache+0x40,2);ee=b.base.array(raw,cache+0x20,32)
        groups=[];routes=[]
        for at in b.base.array(raw,body+0x230,6):groups.append([at,*struct.unpack_from('<4BH',raw,at)])
        for at in b.base.array(raw,body+0x240,16):
            kind,start,count,unused,flags=struct.unpack_from('<4BH',raw,at);name=b.base.u32(raw,at+8);actor=raw[at+12]
            assert kind in (0,1,2,12) and actor==255
            routes.append([at,kind,start,count,flags,name,actor])
        route_rows.append(dict(sequence=seq,source=b.base.ref(path),groups=groups,routes=routes))
        gg=','.join('new NativeSolarRoutes.Group('+','.join(map(str,r))+')'for r in groups)
        rr=','.join('new NativeSolarRoutes.Route('+','.join(map(str,r[:5]))+',0x%08X,%d)'%(r[5],r[6])for r in routes)
        route_defs.append(f'new NativeSolarRoutes.Definition(0x{seq},List.of({gg}),List.of({rr}),List.of('+','.join(pose(raw,a)for a in pp)+'),List.of('+','.join(str(struct.unpack_from('<H',raw,a)[0])for a in ff)+'),List.of('+','.join(pose(raw,a)for a in ee)+'))')
        component='80C37465' if mode=='TOWERING' else '80C37404'
        path=S/'world_components/raw'/(component+'.bin');raw=path.read_bytes()
        assert b.base.resource(raw,24)[0]==0x8080819D and b.base.resource(raw,16)[0]==0x8080819C
        embedded=b.base.resource(raw,24)[1]+0x68
        schema,name=struct.unpack_from('<II',raw,embedded+0x40);assert schema==0x808081A9
        count,fmt,flags=struct.unpack_from('<iiB',raw,embedded+0x30)
        rows=[];jj=[]
        for at in b.base.array(raw,embedded+0x50,48):
            condition,selector,key,unused=struct.unpack_from('<4I',raw,at+32)
            rows.append(dict(offset=at,condition20=condition,pose_selector24=selector,name28=f'{key:08X}',raw48=raw[at:at+48].hex()))
            jj.append(f'new NativeSolarSockets.Row({at},{condition},{selector},0x{key:08X},'+pose(raw,at)+')')
        # A positive actual9A9D -> C3A559:9AA9 accessor, not a skeleton guess.
        wp=b.WRAPPERS/(wrapper+'.bin');wb=wp.read_bytes();bindings=[]
        for at in wrapper_array(wb,24,56):
            first=struct.unpack_from('<IIQII',wb,at);second=struct.unpack_from('<IIQII',wb,at+24)
            if first[0]!=int(component,16) or first[1]!=0x80809A9D:continue
            assert second[0]==0x80C3A559 and second[1]==0x80809AA9 and second[2]==0xE8
            bindings.append(dict(offset=at,raw56=wb[at:at+56].hex()))
        assert len(bindings)==1
        socket_rows.append(dict(component=component,source=b.base.ref(path),pose_requirement=dict(count=count,format=fmt,flags=flags),rows=rows,wrapper=wrapper,bindings=bindings))
        socket_defs.append(f'new NativeSolarSockets.Definition(0x{component},0x{schema:08X},0x{name:08X},new NativeSolarSockets.PoseRequirement({count},{fmt},{flags}),List.of('+','.join(jj)+'))')
        # C4's source is a graph-owned writable receiver, not a missing input
        # or a sequence Work2 channel. Read that actual state template row.
        bp=S/'world_components/raw'/(graph+'.bin');br=bp.read_bytes();rt=b.base.resource(br,16)[1]
        g=b.base.read(S/'stage1/graphs.json')[mode]['graph'];ch=g['channels']['C4CB9B3E']
        assert ch['bytecode']=='' and ch['forwarding']['entry']['target_hash']=='C4CB9B3E'
        at=b.base.array(br,rt+0x50,16)[ch['index']]
        receivers.append(dict(sequence=seq,graph=graph,key='C4CB9B3E',source=b.base.ref(bp),offset=at,
            initial_value_bits=list(struct.unpack_from('<4I',br,at)),
            conditional_writer='C332FC Work65 / C330D2 Work55; its parent1212 and DF743 gates are not selected by this basic MC policy'))
    b.write(S/'stage2/work2_channels.json',dict(works=works,channels=channels))
    b.write(S/'stage2/runtime_inputs.json',dict(sockets=socket_rows,routes=route_rows,conditional_receivers=receivers,
        A32F6358='No MC parent publication; absent import retains original consumer missing-name branch.',
        source_entity_pose_provider='80C3A559:9AA9 offsetE8; NativeSolarEntityPose reuses actual644ED0/79C230 reader.'))
    template='package com.atlanticpho.destiny2mod.client.render;\nimport java.util.List;\nfinal class CLASS {\nprivate static NativeSolarWork33.Pose pose(int...b){float[]q=new float[4],p=new float[4];for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}return new NativeSolarWork33.Pose(q,p);}\n'
    (J/'NativeBarricadeRouteSources.java').write_text(template.replace('CLASS','NativeBarricadeRouteSources')+'static final List<NativeSolarRoutes.Definition> ALL=List.of('+',\n'.join(route_defs)+');\nstatic NativeSolarRoutes.Definition require(int s){return ALL.stream().filter(r->r.sequence()==s).findFirst().orElseThrow();}\n}\n')
    (J/'NativeBarricadeSocketSources.java').write_text(template.replace('CLASS','NativeBarricadeSocketSources')+'static final List<NativeSolarSockets.Definition> ALL=List.of('+',\n'.join(socket_defs)+');\nstatic NativeSolarSockets.Definition require(int s){return ALL.stream().filter(r->r.componentTag()==s).findFirst().orElseThrow();}\n}\n')
    print(dict(works=len(works),channels=len(channels),sockets=len(socket_rows),receiver_rows=len(receivers)))


if __name__=='__main__':main()
