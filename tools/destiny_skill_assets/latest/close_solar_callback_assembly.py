"""Assemble owned Work2 source rows and pin typed callback wiring; no callbacks run."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct, sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from trace_player import resource, array
from close_solar_work2 import decode

def pin(path):
    path=_project_path(Path(path));raw=path.read_bytes()
    return dict(path=str(path.resolve()),bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--recursive-report',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    args=ap.parse_args();args.out.mkdir(parents=True,exist_ok=False)
    report=json.loads(args.recursive_report.read_text());works=[];cases=[]
    for sequence in report['expanded']:
        if sequence['role']!='sequence':continue
        path=_project_path(Path(sequence['source']['path']));b=path.read_bytes()
        if pin(path)['sha256']!=sequence['source']['sha256']:raise ValueError('Original sequence changed')
        r=resource(b,16)[1];d=resource(b,24)[1]
        states=array(b,r+0xF0,64);defs=array(b,d+0x1F8,56);bound=array(b,r+0x100,48)
        for work in sequence['works']:
            if work['kind']!=2:continue
            at=work['offset'];target=struct.unpack_from('<i',b,at+0x28)[0]
            state=states[target];definition=defs[target]
            if struct.unpack_from('<Q',b,state+8)[0]!=definition or struct.unpack_from('<Q',b,definition+8)[0]!=state:
                raise ValueError('Original Work2 channel pair differs')
            expression=at+0x30;code=bytes(b[x]for x in array(b,expression,1))
            constants=[list(struct.unpack_from('<4I',b,x))for x in array(b,expression+16,16)]
            refs=[struct.unpack_from('<I',b,x)[0]for x in array(b,expression+48,4)]
            inputs=['original_progress_input0']
            for index in refs:
                row=bound[index];port=struct.unpack_from('<Q',b,row+8)[0]
                inputs.append(f'{struct.unpack_from("<I",b,port+32)[0]:08X}')
            ast,trace=decode(code,constants,inputs)
            bits=struct.unpack_from('<4I',b,state+32);count=struct.unpack_from('<i',b,state+48)[0]
            row=dict(sequence=sequence['tag'],source=pin(path),work_index=work['index'],source_offset=at,
                source112=b[at:at+112].hex(),channel_state=state,channel_definition=definition,
                original_value_bits=bits,original_active_references=count,ast=ast,instructions=trace)
            works.append(row)
            literal=json.dumps(json.dumps(ast,separators=(',',':')))
            values='new int[]{'+','.join(f'0x{x:08X}'for x in bits)+'}'
            cases.append(f'        if(sequence==0x{sequence["tag"]}&&work=={work["index"]}) return new Source({at},hex("{row["source112"]}"),{values},{count},JsonParser.parseString({literal}).getAsJsonObject());')
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork2Sources.java')
    content='''package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.HexFormat;

/** Three actual91D1 work/channel templates and structurally decoded expressions. Unregistered. */
final class NativeSolarWork2Sources {
    record Source(int sourceOffset,byte[] source112,int[] originalValueBits,
                  int originalActiveReferences,JsonObject expression) {
        Source { source112=source112.clone();originalValueBits=originalValueBits.clone();expression=expression.deepCopy(); }
        @Override public byte[] source112() { return source112.clone(); }
        @Override public int[] originalValueBits() { return originalValueBits.clone(); }
        @Override public JsonObject expression() { return expression.deepCopy(); }
        NativeSolarWork2.Channel newOriginalChannel() {
            float[] value=new float[4];
            for(int lane=0;lane<4;lane++)value[lane]=Float.intBitsToFloat(originalValueBits[lane]);
            return new NativeSolarWork2.Channel(value,originalActiveReferences);
        }
    }
    static Source require(int sequence,int work) {
'''+ '\n'.join(cases)+'''
        throw new IllegalArgumentException("Unowned original Work2");
    }
    private static byte[] hex(String value) { return HexFormat.of().parseHex(value); }
    private NativeSolarWork2Sources() {}
}
'''
    if java.exists()and java.read_text()!=content:raise ValueError('Preserve differing Work2 source')
    java.write_text(content)
    snapshots=[]
    for name in ['NativeSolarWork2Sources.java','NativeSolarTypedWorkFactory.java','NativeSolarSequenceFactory.java']:
        p=java.with_name(name);q=args.out/name;q.write_bytes(p.read_bytes());snapshots.append(dict(current=pin(p),snapshot=pin(q)))
    result=dict(schema=1,item=2216698406,tool=pin(__file__),recursive=pin(args.recursive_report),work2=works,
        unregistered_java=snapshots,construction='Each actual Work index binds one original clock/state; Work2 port binding precedes graph initialization; no callbacks execute during construction.',
        deferred_kinds=[],remaining=['All13 owned kinds bind their actual source callbacks; Work4 uses the mandatory shared Work4Factory',
            'Renderer/particle/audio/world Scene inputs and generic native component dispatch remain whole skill assembly work; callback coverage alone does not establish runtime completeness'],
        source_only=True,callbacks_executed=False,expressions_evaluated=False,compiled=False,VM_GL_MC_run=False,registered=False,whole_skill_complete=False)
    p=args.out/'report.json';p.write_text(json.dumps(result,indent=2)+'\n');print(json.dumps(pin(p)))
if __name__=='__main__':main()
