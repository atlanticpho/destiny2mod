"""Freeze all owned start gates and current10ECC40/10EAF00 sources; no starts run."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from trace_player import resource
from divinity_current_native_index import CurrentNativeIndex
from trace_solar_grenade_geometry_upload import IMAGE,IMAGE_SHA
def pin(path):
    path=_project_path(Path(path));raw=path.read_bytes();return dict(path=str(path.resolve()),bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())
def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--recursive-report',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--replace-owned-generated',action='store_true');args=ap.parse_args();args.out.mkdir(parents=True,exist_ok=False);r=json.loads(args.recursive_report.read_text());rows=[];cases=[]
    for e in r['expanded']:
        if e['role']!='sequence':continue
        path=_project_path(Path(e['source']['path']));b=path.read_bytes()
        if pin(path)['sha256']!=e['source']['sha256']:raise ValueError('Original sequence changed')
        rt=resource(b,16)[1];de=resource(b,24)[1];root=struct.unpack_from('<I',b,de+0x39C)[0];count=b[de+0x3AB]
        if count!=0:raise ValueError('New nonempty actual actor-reference declaration')
        elapsed=struct.unpack_from('<Q',b,rt+0x90)[0]
        stop_rel=struct.unpack_from('<q',b,de+0x3A0)[0]
        stop=de+0x3A0+stop_rel if stop_rel else -1
        stop_bytes=b[stop:stop+16] if stop>=0 else b''
        if stop_bytes and (len(stop_bytes)!=16 or stop_bytes[0]!=2):raise ValueError('New actual stop predicate requires its complete declared schema')
        row=dict(sequence=e['tag'],source=pin(path),runtime=rt,definition=de,root_packed39C=f'{root:08X}',flags3A8=b[de+0x3A8],mode342=b[rt+0x342],flags345=b[rt+0x345],elapsed90=f'{elapsed:016X}',job_definition_offset68=de+0x68,actor_reference_count3AB=count,
            mode344=b[rt+0x344],mode380=b[rt+0x380],mode381=b[rt+0x381],view_threshold3A9=b[de+0x3A9],request3AA=b[de+0x3AA],
            original_rate378_bits=f'{struct.unpack_from("<I",b,rt+0x378)[0]:08X}',original_target37C_bits=f'{struct.unpack_from("<I",b,rt+0x37C)[0]:08X}',stop_predicate_offset=stop,stop_predicate_bytes=stop_bytes.hex());rows.append(row)
        tail=','.join(map(str,[row['mode344'],row['mode380'],row['mode381'],row['view_threshold3A9'],row['request3AA']]))
        cases.append('            case 0x'+e['tag']+' -> new NativeSolarSequenceActivation.Source(0x'+e['tag']+',0x'+f'{root:08X}'+','+','.join(map(str,[row['flags3A8'],row['mode342'],row['flags345']]))+',0x'+f'{elapsed:016X}'+'L,'+str(de+0x68)+','+str(count)+','+tail+',0x'+row['original_rate378_bits']+',0x'+row['original_target37C_bits']+','+str(stop)+',hex("'+stop_bytes.hex()+'"));')
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSequenceActivationSources.java');content='''package com.atlanticpho.destiny2mod.client.render;

import java.util.HexFormat;

/** Actual17 owned9479 templates, creation/view/time fields and complete owned stop predicates. */
final class NativeSolarSequenceActivationSources {
    static NativeSolarSequenceActivation.Source source(int sequence) {
        return switch(sequence) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Unowned original sequence");
        };
    }
    private static byte[] hex(String value) { return HexFormat.of().parseHex(value); }
    private NativeSolarSequenceActivationSources() {}
}
'''
    if java.exists()and java.read_text()!=content:
        if not args.replace_owned_generated:raise ValueError('Preserve differing activation source; explicit owned replacement required')
        (args.out/'previous_NativeSolarSequenceActivationSources.java').write_bytes(java.read_bytes())
    java.write_text(content);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);native=[]
    for rv in (0x10ECC40,0x10EAF00,0x10E9290,0x10EF020,0x14110C0):
        p=args.out/f'{rv:08X}.asm';n.dump(rv,p);native.append(pin(p))
    code=[]
    for p in [java,java.with_name('NativeSolarSequenceActivation.java')]:
        q=args.out/p.name;q.write_bytes(p.read_bytes());code.append(dict(current=pin(p),snapshot=pin(q)))
    report=dict(schema=1,item=2216698406,tool=pin(__file__),image=pin(n.path),recursive=pin(args.recursive_report),sequences=rows,native=native,unregistered_java=code,
        source_only=True,starts_executed=False,clocks_executed=False,expressions_evaluated=False,native_executed=False,compiled=False,VM_GL_MC_run=False,registered=False,whole_skill_complete=False,
        remaining=['Original10E9290/10EF020 actual owner references and job mask scene binding','Full10EAF00 view/request/elapsed-rate/reference-change continuation and actual controlled start callers remain whole-owner work'])
    p=args.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(p),sequences=len(rows))))
if __name__=='__main__':main()
