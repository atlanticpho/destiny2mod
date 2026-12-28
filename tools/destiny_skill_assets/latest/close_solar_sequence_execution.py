"""Pin actual9479 initializer/frame source and whole callback assembly, without executing either."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from trace_player import resource
from divinity_current_native_index import CurrentNativeIndex,BASE
from trace_solar_grenade_geometry_upload import IMAGE,IMAGE_SHA
def pin(p):
    p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--recursive-report',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=False)
    ledger=json.loads(a.recursive_report.read_text());sources=[]
    for seq in ledger['expanded']:
        if seq['role']!='sequence':continue
        p=_project_path(Path(seq['source']['path']));b=p.read_bytes()
        if pin(p)['sha256']!=seq['source']['sha256']:raise ValueError('Pinned sequence changed')
        rt=resource(b,16)[1];de=resource(b,24)[1]
        if struct.unpack_from('<I',b,rt+0x98)[0] or b[de+0x3AB]:raise ValueError('Actual9479 reference loop is no longer empty')
        weak_offsets=(0x50,0xB0,0xB8)
        if any(struct.unpack_from('<Q',b,rt+o)[0]!=0xffffffffffffffff for o in weak_offsets):raise ValueError('Original invalid weak template changed')
        if struct.unpack_from('<I',b,rt+0x2F0)[0]!=0xffffffff:raise ValueError('Original optional delta interface is no longer invalid')
        sources.append(dict(sequence=seq['tag'],source=pin(p),runtime=rt,definition=de,reference98_count=0,actor_reference3AB_count=0,
            source_weak_templates={f'{o:X}':b[rt+o:rt+o+8].hex() for o in weak_offsets},source_delta_interface2E8=b[rt+0x2E8:rt+0x300].hex(),
            initial_rate378_bits=f'{struct.unpack_from("<I",b,rt+0x378)[0]:08X}',initial_target37C_bits=f'{struct.unpack_from("<I",b,rt+0x37C)[0]:08X}',
            postinitialize_rate378_target37C='10EE7AF/10EE7BC actual immediate writes3F800000'))
    n=CurrentNativeIndex(IMAGE,IMAGE_SHA);native=[]
    for rv in (0x10E8470,0x10EE680,0x10EAF00,0x10EA920,0x10E7FC0,0x10D39A0,0x10EC610,0x10EDE70,0x10EA2A0,0x10EFA40,0x10EA9F0,0x10EDDD0,0x10EA430,0x10EDCB0):
        p=a.out/f'{rv:08X}.asm';n.dump(rv,p);native.append(pin(p))
    thunk=list(n.md.disasm(n.image[0x1AAFFA0:0x1AAFFA6],BASE+0x1AAFFA0))
    if len(thunk)!=1 or thunk[0].mnemonic!='jmp':raise ValueError('Original expf thunk changed')
    iat=thunk[0].address+thunk[0].size+thunk[0].operands[0].mem.disp-BASE
    pe=struct.unpack_from('<I',n.image,0x3c)[0];imports,size=struct.unpack_from('<II',n.image,pe+24+112+8);binding=None
    def z(o):return n.image[o:n.image.find(b'\0',o)].decode('ascii')
    for at in range(imports,imports+size,20):
        oft,stamp,forward,name,first=struct.unpack_from('<IIIII',n.image,at)
        if not any((oft,stamp,forward,name,first)):break
        for ordinal in range(10000):
            value=struct.unpack_from('<Q',n.image,oft+8*ordinal)[0]
            if not value:break
            if first+8*ordinal==iat:
                if value>>63:raise ValueError('Unexpected ordinal math import')
                binding=dict(thunk_rva='01AAFFA0',iat_rva=f'{iat:08X}',dll=z(name),export=z(value+2),import_name_rva=f'{value:08X}')
    if binding is None or binding['export']!='expf' or binding['dll']!='api-ms-win-crt-math-l1-1-0.dll':raise ValueError('Original smoothing math import differs')
    snapshots=[];java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render')
    for name in ('NativeSolarSequenceAssembly.java','NativeSolarSequenceExecution.java','NativeSolarSequenceActivation.java','NativeSolarSequenceActivationSources.java','NativeSolarSequenceTime.java','NativeSolarSequenceFactory.java','NativeSolarTypedWorkFactory.java','NativeSolarActorScene.java','NativeSolarObjectChannels.java','NativeSolarDynamicParticles.java','NativeSolarDynamicParticleSources.java'):
        p=java/name;q=a.out/name;q.write_bytes(p.read_bytes());snapshots.append(dict(current=pin(p),snapshot=pin(q)))
    for rel in ('src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarFloatMath.java','tools/destiny_skill_assets/latest/native_solar_math/solar_math.cpp'):
        p=_project_path(ROOT/rel);q=a.out/p.name;q.write_bytes(p.read_bytes());snapshots.append(dict(current=pin(p),snapshot=pin(q)))
    report=dict(schema=1,item=2216698406,tool=pin(__file__),image=pin(n.path),recursive=pin(a.recursive_report),sources=sources,native=native,expf_original_import=binding,java=snapshots,
        construction='One Node/componentowner allocation shares each actual graph/lifecycle/route/clock/typed Work instance. Native callback dispatch order remains the generic source caller responsibility; assembly never starts all sequences.',
        source_only=True,expressions_evaluated=False,callbacks_executed=False,compiled=False,VM_GL_MC_run=False,registered=False,whole_skill_complete=False,
        remaining=['Actual generic B9EFE0/DBB40 callback order and mandatory world/component queries','Object6E14 four global names and actual6713 local-reference providers','Shared Work27/29 typed1743100 activation and actual renderer/audio/spatial backends'])
    p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(p),sequences=len(sources),expf=binding)))
if __name__=='__main__':main()
