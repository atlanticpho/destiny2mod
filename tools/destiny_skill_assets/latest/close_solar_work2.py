"""Freeze owned91D1 callbacks and lower original expressions to AST, without execution."""
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from trace_player import array, resource


def decode(code, constants, inputs):
    stack=[]; cursor=0; trace=[]
    while cursor<len(code):
        at=cursor; op=code[cursor]; cursor+=1; trace.append(dict(offset=at,opcode=op))
        if op in (0x4a,0x42,0x29,0x4c):
            ix=code[cursor];cursor+=1;trace[-1]['operand']=ix
            if op==0x4a: stack.append(dict(op='input',key=inputs[ix]))
            elif op==0x42:stack.append(dict(op='constant_bits',words=constants[ix]))
            elif op==0x29:stack.append(dict(op='swizzle',components=[ix>>s&3 for s in (6,4,2,0)],arg=stack.pop()))
            else:
                if ix!=0 or len(stack)!=1 or cursor!=len(code):raise ValueError('Output layout differs')
                return stack.pop(),trace
        elif op in (0x2a,0x1a,0x31):
            stack.append(dict(op={0x2a:'saturate',0x1a:'floor',0x31:'noise31'}[op],arg=stack.pop()))
        elif op in (4,15):
            b=stack.pop();a=stack.pop();stack.append(dict(op={4:'guarded_divide',15:'cubic'}[op],args=[a,b]))
        else:raise ValueError(f'Unclosed opcode {op:02X}')
    raise ValueError('Missing source output')


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--recursive-report',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=False)
    n=CurrentNativeIndex();g=json.loads(a.recursive_report.read_text(encoding='utf8'))
    works=[];channels=[];opcodes=set()
    for owner in g['expanded']:
        selected=[w for w in owner.get('works',[]) if w['kind']==2]
        if not selected:continue
        p=Path(owner['source']['path']);source=pin(p)
        if source['sha256']!=owner['source']['sha256']:raise ValueError('Source drift')
        b=p.read_bytes();definition=resource(b,24)[1];runtime=resource(b,16)[1]
        definitions=array(b,definition+0x1f8,56);states=array(b,runtime+0xf0,64)
        if len(definitions)!=len(states):raise ValueError('Channel table shape differs')
        bound=[]
        for row in array(b,runtime+0x100,48):
            target=struct.unpack_from('<Q',b,row+8)[0]
            bound.append(dict(row=row,definition=target,key=f'{struct.unpack_from("<I",b,target+32)[0]:08X}'))
        for index,(d,s) in enumerate(zip(definitions,states)):
            if struct.unpack_from('<Q',b,d+8)[0]!=s or struct.unpack_from('<Q',b,s+8)[0]!=d:
                raise ValueError('Actual channel reciprocal rows differ')
            channels.append(dict(owner=owner['tag'],source=source,index=index,key=f'{struct.unpack_from("<I",b,d+48)[0]:08X}',
                definition_offset=d,definition_raw=b[d:d+56].hex(),state_offset=s,state_raw=b[s:s+64].hex(),
                initial_value_bits=list(struct.unpack_from('<4I',b,s+32)),initial_active_references=struct.unpack_from('<I',b,s+48)[0]))
        for work in selected:
            at=work['offset'];target=struct.unpack_from('<i',b,at+40)[0]
            if b[at+32]!=255:raise ValueError('New external selector requires additional source branch')
            expression_at=at+48
            code=bytes(b[x]for x in array(b,expression_at,1))
            constants=[list(struct.unpack_from('<4I',b,x))for x in array(b,expression_at+16,16)]
            refs=[struct.unpack_from('<I',b,x)[0]for x in array(b,expression_at+48,4)]
            inputs=['original_progress_input0']+[bound[i]['key']for i in refs]
            ast,trace=decode(code,constants,inputs);opcodes.update(i['opcode']for i in trace)
            works.append(dict(owner=owner['tag'],source=source,work=work,raw112=b[at:at+112].hex(),
                selector20=255,clear_on_forced_stop24=b[at+36],target_index28=target,
                target_key=None if target==-1 else f'{struct.unpack_from("<I",b,definitions[target]+48)[0]:08X}',
                namespace2c=f'{struct.unpack_from("<I",b,at+44)[0]:08X}',
                bytecode=code.hex(),constants_bits=constants,bound_input_rows=[bound[i]for i in refs],
                inputs=inputs,ast=ast,instructions=trace))
    native=[]
    for rva in (0x10f05e0,0x1647980,0x1647b20,0x16477d0,0xe01b0,0xdff00,0x10ef890):
        p=a.out/f'{rva:08X}.asm';n.dump(rva,p);native.append(pin(p))
    leaves=[]
    for start,end in ((0x1647740,0x16477cf),(0x1647aa0,0x1647b18),
                      (0x443a24,0x443afc),(0x444345,0x4443aa),(0x444dab,0x444e9c),
                      (0x397e0,0x397ef),(0x398b0,0x398bf)):
        code=list(n.md.disasm(n.image[start:end],BASE+start))
        if code[-1].address+code[-1].size!=BASE+end:raise ValueError('Leaf range differs')
        p=a.out/f'{start:08X}_bounded.asm'
        p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in code)+'\n')
        leaves.append(pin(p))
    handlers={f'{op:02X}':f'{struct.unpack_from("<I",n.image,0x446690+4*op)[0]:08X}'for op in sorted(opcodes)}
    constants={f'{rva:08X}':dict(bits=list(struct.unpack_from('<4I',n.image,rva)),raw=n.image[rva:rva+16].hex())
        for rva in (0x21de310,0x21de1d0,0x21ddea0,0x21d9890,0x21de410,0x218e6d0,0x2207930,0x2207940,0x218c2e8)}
    expected={0x2207930:[0x3f7553f7,0x3fa11d0e,0x410ca03f,0x4284710a],0x2207940:[0x437b0000]*4,
        0x21de310:[0x1fec1e4a]*4,0x21de1d0:[0xbf800000]*4}
    for rva,want in expected.items():
        if constants[f'{rva:08X}']['bits']!=want:raise ValueError('Immutable constants differ')
    report=dict(schema=1,skill=2216698406,source_only=True,tool=pin(__file__),image=pin(n.path),
        recursive_source=pin(a.recursive_report),works=works,source_channel_rows=channels,
        registry=dict(kind=2,table='032AA670',initializer='010F05E0',duration00=None,start08='01647980',
            end10='01647AA0',stop18='01647740',tick30='01647B20',seek38='016477D0',visibility48=None),
        native=native,bounded_source=leaves,object_dispatch=handlers,immutable_constants=constants,
        initialization='398B0 copies21DE310 ->302F910;397E0 copies21DE1D0 ->302F980. Mapped bootstrap zero is rejected.',
        rules=dict(start='E01B0 actual owner consumer admission precedes activeCount++ and tick',
            tick='progress0 ifduration<=0 elseclamp(1-10D2220(clock)/duration,0,1);10EF890 invokes443750 then clears wholefloat4 on any NaN/Infinity',
            natural_end='decrement target activeCount; retain value',forced_stop='ifsource24!=0 thenzero value; alwaysnatural_end',
            seek='update clock first; oldrunning/newnotrunning->forcedstop; oldnotrunning/newrunning->start',
            external_publication='allthree selectorFF bypass D7F60/D58C0'),
        Java=[pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'/name)
              for name in ('NativeSolarWork2.java','NativeSolarObjectExpressions.java')],
        remaining=['Actual E01B0 owner consumer admission/1448EB0 integration',
            'Actual 414428AF bound input and full source owner/channel integration'],
        formulas_executed=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,registered=False,
        whole_skill_complete=False,whole_skill_test_allowed=False)
    p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))


if __name__=='__main__':main()
