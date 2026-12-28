"""Freeze actual6D92 runtime198 writers and compiled6D93 candidates; no selections execute."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, struct, sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from trace_player import resource,array
from divinity_current_native_index import CurrentNativeIndex,BASE
from trace_solar_grenade_geometry_upload import IMAGE,IMAGE_SHA
def pin(path):
    path=_project_path(Path(path));b=path.read_bytes();return dict(path=str(path.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def indices(b,count,first,pool):
    if count<0:raise ValueError('Negative compiled mask count')
    return [] if count==0 else [first] if count==1 else [struct.unpack_from('<h',b,pool[first+i])[0] for i in range(count)]
def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--recursive-report',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);args=ap.parse_args();args.out.mkdir(parents=True,exist_ok=False)
    ledger=json.loads(args.recursive_report.read_text());sources=[];cases=[];dynamic=[]
    for seq in ledger['expanded']:
        if seq['role']!='sequence':continue
        p=_project_path(Path(seq['source']['path']));b=p.read_bytes()
        if pin(p)['sha256']!=seq['source']['sha256']:raise ValueError('Original source changed')
        rt=resource(b,16)[1];nested=rt+0x160;tag,schema,v=struct.unpack_from('<IIQ',b,nested)
        if schema!=0x80806D93:raise ValueError('Actual runtime160 weak schema changed')
        if struct.unpack_from('<II',b,v)!=(int(seq['tag'],16),0x80806D92):raise ValueError('Actual6D92/6D93 reciprocal source changed')
        authored=array(b,v+0x10,12);pool=array(b,v+0x30,2);masks=array(b,v+0x40,8);particles=array(b,v+0x50,4)
        original_runtime=array(b,nested+0x30,8)
        if len(original_runtime)!=len(authored) or any(struct.unpack_from('<Q',b,a)[0]!=0xffffffffffffffff for a in original_runtime):raise ValueError('Runtime particle table template changed')
        entries=[];entry_literals=[]
        for row in authored:
            count,particle_start,mask_start=struct.unpack_from('<hxxihxx',b,row)
            if count<0 or min(mask_start,particle_start)<0:raise ValueError('Compiled candidate ranges invalid')
            candidates=[];candidate_literals=[]
            for i in range(count):
                m=masks[mask_start+i];nr,ri,ne,ei=struct.unpack_from('<hhhh',b,m)
                req=indices(b,nr,ri,pool);exc=indices(b,ne,ei,pool);particle=struct.unpack_from('<I',b,particles[particle_start+i])[0]
                candidates.append(dict(mask_offset=m,required_bits=req,excluded_bits=exc,particle=f'{particle:08X}'))
                ints=lambda xs:'new int[]{'+','.join(map(str,xs))+'}'
                candidate_literals.append(f'new NativeSolarDynamicParticles.Candidate({ints(req)},{ints(exc)},0x{particle:08X})')
            #This is a static literal proof, not execution of the native selection or of a formula.
            same=len({x['particle'] for x in candidates})==1
            fallback=bool(candidates and not candidates[-1]['required_bits'] and not candidates[-1]['excluded_bits'])
            entries.append(dict(source_offset=row,source12=b[row:row+12].hex(),candidate_count=count,mask_start=mask_start,particle_start=particle_start,candidates=candidates,context_independent_resource_proven=same and fallback,
                proven_resource=candidates[0]['particle'] if same and fallback else None))
            entry_literals.append(f'new NativeSolarDynamicParticles.Entry({row},List.of('+','.join(candidate_literals)+'))')
        for work in seq['works']:
            if work['kind']!=4:continue
            for at in array(b,work['offset']+0x28,24):
                index=struct.unpack_from('<i',b,at+0x14)[0]
                if index!=-1:
                    if not 0<=index<len(entries):raise ValueError('Source dynamic particle index out of bounds')
                    dynamic.append(dict(sequence=seq['tag'],work=work['index'],particle_row=at,dynamic_index=index,proven_resource=entries[index]['proven_resource']))
        sources.append(dict(sequence=seq['tag'],source=pin(p),runtime_nested160=nested,definition_nested=v,entries=entries))
        cases.append(f'            case 0x{seq["tag"]} -> new NativeSolarDynamicParticles.Source(0x{seq["tag"]},{nested},{v},List.of('+','.join(entry_literals)+'));')
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarDynamicParticleSources.java')
    content='''package com.atlanticpho.destiny2mod.client.render;
import java.util.List;
/** Actual17 source6D92 tables, including all three dynamic particle rows. Unregistered. */
final class NativeSolarDynamicParticleSources {
    static NativeSolarDynamicParticles.Source require(int sequence) {
        return switch(sequence) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Unowned original dynamic particle source");
        };
    }
    private NativeSolarDynamicParticleSources() {}
}
'''
    if java.exists() and java.read_text()!=content:raise ValueError('Preserve differing generated dynamic source')
    java.write_text(content);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);native=[]
    for rv in (0xF42120,0x18F69F0,0x18F6E60,0x38C1F0):
        out=args.out/f'{rv:08X}.asm';n.dump(rv,out);native.append(pin(out))
    for rv in (0xDFC70,0xDFED0,0x2E88E0):
        lines=[]
        for ins in n.md.disasm(n.image[rv:rv+64],BASE+rv):
            lines.append(f'{ins.address:X}: {ins.mnemonic} {ins.op_str}')
            if ins.mnemonic in ('ret','jmp'):break
        out=args.out/f'{rv:08X}_bounded.asm';out.write_text('\n'.join(lines)+'\n');native.append(pin(out))
    snapshots=[]
    for p in (java,java.with_name('NativeSolarDynamicParticles.java')):
        out=args.out/p.name;out.write_bytes(p.read_bytes());snapshots.append(dict(current=pin(p),snapshot=pin(out)))
    report=dict(schema=1,item=2216698406,tool=pin(__file__),recursive=pin(args.recursive_report),image=pin(n.path),sources=sources,dynamic_rows=dynamic,native=native,java=snapshots,
        actual_writer='F42120 registry6D92 method0=2E88E0 tail18F69F0;18F69F0 calls18F6E60 and writes6D92+38/+48 table, same sequence198/1AC read by38C1F0.',
        source_only=True,formulas_evaluated=False,selections_executed=False,callbacks_executed=False,compiled=False,VM_GL_MC_run=False,registered=False,whole_skill_complete=False)
    out=args.out/'report.json';out.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(out),dynamic=dynamic)))
if __name__=='__main__':main()
