"""Freeze actual Solar sequence completion/lifetime policy, without execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from trace_player import resource
from divinity_current_native_index import CurrentNativeIndex
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA


def pin(path):
    path = _project_path(Path(path)); raw = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(raw), sha256=hashlib.sha256(raw).hexdigest())


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--recursive-report',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    args = ap.parse_args();args.out.mkdir(parents=True,exist_ok=False)
    recursive = json.loads(args.recursive_report.read_text());rows=[];cases=[]
    for entry in recursive['expanded']:
        if entry['role'] != 'sequence':continue
        path=_project_path(Path(entry['source']['path']));raw=path.read_bytes()
        if pin(path)['sha256'] != entry['source']['sha256']:raise ValueError('Original sequence changed')
        runtime_schema,rt=resource(raw,16);definition_schema,de=resource(raw,24)
        if (runtime_schema,definition_schema)!=(0x80809479,0x80808179):raise ValueError('Original sequence reciprocal pair differs')
        values=[raw[rt+0x343],struct.unpack_from('<H',raw,rt+0x382)[0],raw[rt+0x384],
            struct.unpack_from('<i',raw,rt+0x33C)[0],struct.unpack_from('<i',raw,de+0x230)[0],raw[de+0x3A8]]
        rows.append(dict(sequence=entry['tag'],source=pin(path),runtime=rt,definition=de,
            original343=values[0],originalFlags382=values[1],originalReferences384=values[2],
            originalPersistentOwner33C=values[3],definitionPersistentCount230=values[4],definitionFlags3A8=values[5]))
        cases.append('            case 0x'+entry['tag']+' -> new NativeSolarSequenceLifecycle.Source(0x'+entry['tag']+','+','.join(map(str,values))+');')
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSequenceLifecycleSources.java')
    content='''package com.atlanticpho.destiny2mod.client.render;

/** Actual17 owned sequence literal lifecycle fields; source-only. */
final class NativeSolarSequenceLifecycleSources {
    static NativeSolarSequenceLifecycle.Source source(int originalSequence) {
        return switch (originalSequence) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Unowned original sequence");
        };
    }
    private NativeSolarSequenceLifecycleSources() {}
}
'''
    if java.exists() and java.read_text()!=content:raise ValueError('Preserve differing lifecycle sources')
    java.write_text(content)
    native=CurrentNativeIndex(IMAGE,IMAGE_SHA);asm=[]
    for rva in (0x16CB190,0x143FE70,0x10ED1D0,0x10E9940,0x10EAB70,0x10EA430,0x10ECDD0):
        p=args.out/f'{rva:08X}.asm';native.dump(rva,p);asm.append(pin(p))
    snapshots=[]
    for p in [java,java.with_name('NativeSolarSequenceLifecycle.java')]:
        q=args.out/p.name;q.write_bytes(p.read_bytes());snapshots.append(dict(current=pin(p),snapshot=pin(q)))
    report=dict(schema=1,item=2216698406,tool=pin(__file__),image=pin(native.path),recursive=pin(args.recursive_report),
        sequences=rows,native=asm,unregistered_java=snapshots,
        rules=['Branchdecides343/3A8 termination before16CB190 listenercallbacks; termination occurs afterpublication',
            '143FE70 snapshots actual liveweak listener records in source order beforecallbacks',
            'Terminate when runtime343==2 or definition3A8 bit1 and343!=1',
            '10ED1D0 mainowner branch sets382bit5 and only actorbitset admits256F30',
            'Otherowner authority admits63C100; failedauthority only sets382bit5',
            '10E9940 requires33C==-1,definition230>0 and actualpool capacity; writeowner24',
            '10EAB70 releases exact33C then writes-1; Work23 sharedbyte384 is not coalesced'],
        remaining=['Bind actual listener registrations, scene identity/authority bitset and persistent owner pool in whole-skill assembler'],
        source_only=True,compiled=False,expressions_evaluated=False,native_executed=False,
        VM_GL_MC_run=False,registered=False,whole_skill_complete=False)
    output=args.out/'report.json';output.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(output),sequences=len(rows))))


if __name__=='__main__':main()
