"""Preserve owned original route/cache templates and statically converted consumers."""
import argparse,json,struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex,ROOT,BASE,pin
from source_motion import component_body
from trace_player import array,resource


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--owned',type=Path,required=True)
    p.add_argument('--math',type=Path,required=True);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
    owned=json.loads(a.owned.read_text());rows=[];definitions=[]
    def pose(b,at):return 'pose('+','.join('0x%08X'%x for x in struct.unpack_from('<8I',b,at))+')'
    for s in owned['expanded']:
        if s['role']!='sequence':continue
        path=Path(s['source']['path']);b=path.read_bytes();body,schema=component_body(b)
        if pin(path)['sha256']!=s['source']['sha256']or schema!=0x80808179:raise ValueError('Original sequence changed')
        runtime_type,runtime=resource(b,16)
        if runtime_type!=0x80809479:raise ValueError('Original route runtime type changed')
        #10EDD30 sets2D0=-1 after socket binding, independently of the BIN
        #template's initial marker; NativeSolarRoutes.rebindSockets does likewise.
        template_marker=struct.unpack_from('<I',b,runtime+0x2D0)[0]
        cache=runtime+0x260
        poses=array(b,cache+0x30,32);flags=array(b,cache+0x40,2);external=array(b,cache+0x20,32)
        if len(poses)!=len(flags):raise ValueError('Source route cache counts differ')
        groups=[];routes=[]
        for at in array(b,body+0x230,6):
            start,count,first,number,value=struct.unpack_from('<4BH',b,at)
            if start+count>len(poses):raise ValueError('Group exceeds cache')
            groups.append(dict(offset=at,raw=b[at:at+6].hex(),fields=[start,count,first,number,value]))
        for at in array(b,body+0x240,16):
            kind,start,count,_unused,mode=struct.unpack_from('<4BH',b,at);name=struct.unpack_from('<I',b,at+8)[0];actor=b[at+12]
            if kind not in [0,1,2,3,4,9,10,11,12,13]or actor!=255:raise ValueError('Additional original route behavior')
            if start+count>len(poses):raise ValueError('Route exceeds cache')
            if kind not in (3,4)and(mode&24)!=24:raise ValueError('Additional dynamic route case')
            if kind==13 and not external:raise ValueError('Missing original external route pose')
            routes.append(dict(offset=at,raw=b[at:at+16].hex(),fields=[kind,start,count,mode,name,actor]))
        for g in groups:
            if g['fields'][2]+g['fields'][3]>len(routes):raise ValueError('Group exceeds routes')
        row=dict(sequence=s['tag'],source=pin(path),body=body,runtime=runtime,cache=cache,template_marker=template_marker,groups=groups,routes=routes,
                 initial_pose_rows=[dict(offset=x,raw=b[x:x+32].hex())for x in poses],
                 initial_flags=[dict(offset=x,value=struct.unpack_from('<H',b,x)[0])for x in flags],
                 external_pose_rows=[dict(offset=x,raw=b[x:x+32].hex())for x in external])
        rows.append(row)
        gg=','.join('new NativeSolarRoutes.Group('+','.join(map(str,[g['offset'],*g['fields']]))+')'for g in groups)
        rr=','.join('new NativeSolarRoutes.Route('+','.join(map(str,[r['offset'],*r['fields'][:4]]))+',0x%08X,'%r['fields'][4]+str(r['fields'][5])+')'for r in routes)
        pp=','.join(pose(b,x)for x in poses);ff=','.join(str(struct.unpack_from('<H',b,x)[0])for x in flags)
        ee=','.join(pose(b,x)for x in external)
        definitions.append(f'        new NativeSolarRoutes.Definition(0x{s["tag"]},List.of({gg}),List.of({rr}),List.of({pp}),List.of({ff}),List.of({ee}))')
    target=ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarRouteSources.java'
    target.write_text('package com.atlanticpho.destiny2mod.client.render;\n\nimport java.util.List;\n\n'
        '/** Original17 sequence route and9479 cache templates; source-only. */\n'
        'final class NativeSolarRouteSources {\n    private NativeSolarRouteSources() {}\n'
        '    private static NativeSolarWork33.Pose pose(int... b) {\n'
        '        float[] q=new float[4],p=new float[4];\n'
        '        for(int i=0;i<4;i++){q[i]=Float.intBitsToFloat(b[i]);p[i]=Float.intBitsToFloat(b[i+4]);}\n'
        '        return new NativeSolarWork33.Pose(q,p);\n    }\n'
        '    static final List<NativeSolarRoutes.Definition> ALL=List.of(\n'+',\n'.join(definitions)+');\n'
        '    static NativeSolarRoutes.Definition require(int sequence) {\n'
        '        return ALL.stream().filter(x->x.sequence()==sequence).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown original sequence route"));\n'
        '    }\n}\n',encoding='utf8')
    n=CurrentNativeIndex();native=[]
    for rva in [0x10ED5F0,0x10E9AB0,0x10EC530,0x10EC450,0x10F0060,0x459780,0x10E87E0,0x10ED910,
                0xE27080,0xE25EF0,0xE272E0,0xE26D20,0xE26F40,0x10EDD30,0xB9EAF0,0x22C490,
                0x10EDBE0,0x10F0CC0,0xBF0520]:
        path=a.out/f'{rva:08X}.asm';n.dump(rva,path);native.append(pin(path))
    identity=struct.unpack_from('<4I',n.image,0x21DDF20)
    if identity!=(0,0,0,0x3F800000):raise ValueError('Original kind1 rotation differs')
    external_slots=list(struct.unpack_from('<20i',n.image,0x2203270))
    if external_slots!=[0,1,2,3,0,0,0,0,1,2,0,1,0,0,1,2,3,0,1,0]:raise ValueError('External slot mapping changed')
    for start,end in [(0xE26ED0,0xE26F39),(0x1627520,0x1627526)]:
        path=a.out/f'{start:08X}_bounded.asm';ins=list(n.md.disasm(n.image[start:end],BASE+start))
        if ins[-1].address+ins[-1].size!=BASE+end:raise ValueError('External writer bounds changed')
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');native.append(pin(path))
    result=dict(tool=pin(__file__),owned=pin(a.owned),math_conversion=pin(a.math),source_image=pin(n.path),rows=rows,
        generated=pin(target),native=native,java=pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarRoutes.java'),
        sequences=len(rows),routes=sum(len(r['routes'])for r in rows),groups=sum(len(r['groups'])for r in rows),
        original_cache_templates_preserved=True,external_slots=external_slots,
        remaining=['actual socket B9F230 bindings and B9EAF0 source-animation adapter',
            'owner70/80 pose and entity48 revision adapter','actual external pose publication callers','Work/view/audio/particle concrete bindings'],
        source_only=True,formulas_evaluated=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,
        whole_skill_test_allowed=False,complete_skill=False)
    (a.out/'report.json').write_text(json.dumps(result,indent=2)+'\n');print({k:result[k]for k in ['sequences','routes','groups','source_only']})


if __name__=='__main__':main()
