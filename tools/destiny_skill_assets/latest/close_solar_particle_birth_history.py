"""Freeze only the two owned776F70 history branches; no expression execution."""
import argparse,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from divinity_current_native_index import CurrentNativeIndex,BASE
from capstone import x86 as cx


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh history receipt required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex();initializers={}
    for start in range(0x39600,0x399F0,0x10):
        rows=list(n.md.disasm(n.image[start:start+32],BASE+start))
        if len(rows)<3:continue
        x,y,z=rows[:3]
        if x.mnemonic not in('movaps','movdqa')or y.mnemonic!=x.mnemonic or z.mnemonic!='ret':continue
        if x.operands[0].type!=cx.X86_OP_REG or x.operands[1].type!=cx.X86_OP_MEM or y.operands[0].type!=cx.X86_OP_MEM or y.operands[1].type!=cx.X86_OP_REG:continue
        if x.operands[1].mem.base!=cx.X86_REG_RIP or y.operands[0].mem.base!=cx.X86_REG_RIP or x.operands[0].reg!=y.operands[1].reg:continue
        source=x.address+x.size+x.operands[1].mem.disp-BASE;dest=y.address+y.size+y.operands[0].mem.disp-BASE
        initializers[dest]=dict(literal=source,initializer=start,code=n.image[start:z.address+z.size-BASE].hex())
    functions={};literals={}
    for start in(0x776F70,0x22B3A0,0x59EF10):
        path=a.out/f'{start:08X}.asm';parts=n.dump(start,path);functions[f'{start:08X}']=base.ref(path)
        for lo,hi,_ in parts:
            for ins in n.md.disasm(n.image[lo:hi],BASE+lo):
                if not ins.operands or ins.operands[0].type!=cx.X86_OP_REG or not ins.reg_name(ins.operands[0].reg).startswith('xmm'):continue
                for op in ins.operands:
                    if op.type!=cx.X86_OP_MEM or op.mem.base!=cx.X86_REG_RIP:continue
                    target=ins.address+ins.size+op.mem.disp-BASE;source=target;proof=None
                    if target>=0x276A000:
                        proof=initializers.get(target)
                        if proof is None:raise ValueError(f'No actual initializer for math source{target:08X}')
                        source=proof['literal']
                    raw=n.image[source:source+op.size]
                    literals[f'{ins.address-BASE:08X}']=dict(target=f'{target:08X}',source=f'{source:08X}',raw=raw.hex(),
                        bits=list(struct.unpack('<'+'I'*(len(raw)//4),raw)),initializer=proof)
    assets=base.ROOT/'src/main/resources/assets/destiny2mod';catalog=assets/'native_skills/solar_full/source_run6/catalog.json';sources=[]
    for tag,row in base.read(catalog)['CPU'].items():
        path=assets/row['source']['resource'].split(':',1)[1];raw=base.raw(path);flags=struct.unpack_from('<I',raw,0x44)[0]
        if flags&0x600:
            astpath=assets/row['AST']['resource'].split(':',1)[1];ast=base.read(astpath)
            sources.append(dict(CPU=tag,source=base.ref(path),decoded=base.ref(astpath),flags44=f'{flags:08X}',descriptor48=ast['descriptors'][48]))
    if {s['CPU']for s in sources}!={'80C310D4','80C33EA4'}:raise ValueError('Owned history scope has changed')
    path=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarParticleBirthHistory.java'
    frozen=a.out/path.name;frozen.write_bytes(base.raw(path))
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),image=base.ref(n.path),catalog=base.ref(catalog),
        owned_sources=sources,source_functions=functions,math_literals=literals,source_class=dict(current=base.ref(path),frozen=base.ref(frozen)),
        original_admission='Copy current; return it when groupIndex>=originalgroupcount orflags44&600==0. HistoryC9=0 also returns current.',
        fraction='float(birthIndex+1)/float(birthCount), supplied by actual original birth interval, unclamped',
        linear='HistoryC9=1 orflag10clear:59EF10 shortest-path NLERP with original four-lane reductions; position andscale linear interpolation',
        curve='HistoryC9>=2 andflag10set: reflect previous segment direction about current, normalize andscale by current segment length; average forend tangent. Third history computesstart tangent similarly. Descriptor48 lerps originaldelta towards each tangent;22B3A0 Hermite retains authored operation order.',
        scale='Curve branch explicitly writes1 via immutable216E0E0 and302F8B0 initializer mask; no BSS mappedzero is used.',
        source_math='RSQRTPS estimate through the same NativeSolarOriginalMath provider, followed by originalrefinement andNaN/infinity masks; noJava sqrt orlibraryslerp',
        required_collector_inputs=['sourceflags44','actualsourcegroupindex/count','oldposes newestfirst withC9','current routedpose','birthindex/count','actualdescriptor48 onlyforcurvebranch'],
        remaining_integration=['The particle collector owns actual history publication, per-frame birth count and invocation; this helper does not advance history or clocks.'],
        source_only=True,formulas_evaluated=False,Java_compiled=False,native_executed=False,VM_run=False,GL_run=False,MC_run=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(owned_history_sources=len(sources),source_only=True))


if __name__=='__main__':main()
