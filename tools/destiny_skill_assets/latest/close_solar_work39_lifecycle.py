"""Freeze the sole owned Work39 lifecycle, source conversion only."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from capstone import x86 as cx


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
    ev=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
    factory=ev/'solar_sequence_factory_sources_run4/report.json';data=json.loads(factory.read_text(encoding='utf8'))
    works=[(s,w)for s in data['sequences'] for w in s['works']if w['native_kind']==39]
    if len(works)!=1:raise ValueError('New owned Work39 scope')
    s,w=works[0];source=_project_path(Path(s['source']['path']));raw=source.read_bytes();at=w['source_offset']
    if (s['sequence'],w['index'],at,w['runtime_schema'])!=('80C357D6',2,19776,'80806A47'):raise ValueError('Work39 identity differs')
    resource,route=struct.unpack_from('<II',raw,at+0x24);offset=struct.unpack_from('<4I',raw,at+0x30)
    if resource!=0x80A5AD20 or route!=1 or any(offset):raise ValueError('Owned source profile expanded')
    rp=ev/'solar_work39_closure_run5/80A5AD20.bin';rb=rp.read_bytes();radius=struct.unpack_from('<I',rb,0x10)[0]
    if radius!=0x3F000000:raise ValueError('Original sphere radius changed')
    n=CurrentNativeIndex();snapshots=[]
    for rva in (0x18F9D40,0x18FA170,0x18FA1D0,0x18FA300,0x18FA570,0x18FA5A0,0x18FA790,0x18FA840,0x18FAB00,
                0xF6C920,0xF6C970,0xB63C30,0x18CECC0):
        out=a.out/f'{rva:08X}.asm';n.dump(rva,out);snapshots.append(pin(out))
    for begin,end in ((0x537A0,0x537AF),(0x1652E30,0x1652E38),(0xD69F10,0xD69F39),(0x45D190,0x45D197)):
        ins=list(n.md.disasm(n.image[begin:end],BASE+begin))
        if ins[-1].mnemonic!='ret' or ins[-1].address+ins[-1].size!=BASE+end:raise ValueError('Original leaf bounds changed')
        out=a.out/f'{begin:08X}_bounded.asm';out.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n');snapshots.append(pin(out))
    # Actual CRT initialization, rather than the partial bootstrap global contents.
    leaf=list(n.md.disasm(n.image[0x537A0:0x537AF],BASE+0x537A0))
    src=leaf[0].address+leaf[0].size+leaf[0].operands[1].mem.disp-BASE
    dst=leaf[1].address+leaf[1].size+leaf[1].operands[0].mem.disp-BASE
    if (src,dst,n.image[src:src+16])!=(0x21D61F0,0x3AB4930,struct.pack('<4I',*([0x3F000000]*4))):raise ValueError('Original inflation writer changed')
    if n.image[0x2278273]!=1 or n.image[0x21DDEA0:0x21DDEB0]!=struct.pack('<4I',*([0x7F800000]*4)):raise ValueError('Literal mismatch')
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork39LifecycleSources.java')
    java.write_text('package com.atlanticpho.destiny2mod.client.render;\n\n'
        '/** Actual owned6A48 declaration; no runtime or formula is evaluated by the generator. */\n'
        'final class NativeSolarWork39LifecycleSources {\n'
        '    private NativeSolarWork39LifecycleSources() {}\n'
        '    private static final NativeSolarWork39Lifecycle.Definition SOURCE =\n'
        '            new NativeSolarWork39Lifecycle.Definition(0x80C357D6,2,19776,0x80A5AD20,1,new float[4],Float.intBitsToFloat(0x3F000000));\n'
        '    static NativeSolarWork39Lifecycle.Definition require(int sequence,int index) {\n'
        '        if(sequence!=SOURCE.sequence()||index!=SOURCE.workIndex())throw new IllegalArgumentException("Unknown original Work39");\n'
        '        return SOURCE;\n    }\n}\n',encoding='utf8')
    result=dict(item=2216698406,tool=pin(__file__),image=pin(n.path),factory=pin(factory),source=pin(source),resource=pin(rp),
        source_record=raw[at:at+256].hex(),runtime_record=w,native=snapshots,generated=pin(java),
        lifecycle=pin(java.with_name('NativeSolarWork39Lifecycle.java')),
        math_receipt=pin(ev/'solar_work39_lifecycle_math_run1/report.json'),
        registry={'00':None,'08':'018FA5A0','10':'018FA790','18':'018FA790','20':None,'28':'018FA790',
                  '30':'018FA840','38':None,'40':'018FA170','48':'018FA570','50':None,'58':'018FAB00','60':None},
        initialized_inflation=dict(global_rva='03AB4930',writer='000537A0',literal='021D61F0',bits=['3F000000']*4),
        remaining=['Actual type24 renderer pool, spatial scene and camera assembly',
                   'Owner stages must dispatch extra registry slots28/40/58',
                   'Whole-skill renderer and query submission still required'],
        source_only=True,callbacks_executed=False,formulas_evaluated=False,compiled=False,
        VM_run=False,GL_run=False,MC_run=False,whole_skill_test_allowed=False,complete_skill=False)
    out=a.out/'report.json';out.write_text(json.dumps(result,indent=2)+'\n');print(dict(report=pin(out),source_only=True))


if __name__=='__main__':main()
