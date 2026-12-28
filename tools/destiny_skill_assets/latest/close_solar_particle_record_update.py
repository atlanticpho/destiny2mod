"""Freeze the owned particle age/integration/compaction source. No formula runs."""
import argparse
from collections import Counter
from pathlib import Path
import struct
import prepare_solar_grenade_field_owner as base
from divinity_current_native_index import CurrentNativeIndex, BASE
from capstone.x86 import X86_OP_MEM, X86_REG_RIP


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh static receipt required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex();native={}
    for r in [0x76F220,0x775AC0,0x385B70,0x3867B0,0x387830,0x38F0C0,0x18F81B0]:
        path=a.out/'native'/f'{r:08X}.asm';n.dump(r,path);native[f'{r:08X}']=base.ref(path)
    leaf=[]
    for i in n.md.disasm(n.image[0x1912760:0x1912772],BASE+0x1912760):
        leaf.append(i)
        if i.mnemonic=='ret':break
    if not leaf or leaf[-1].mnemonic!='ret':raise ValueError('Geometry table leaf is not complete')
    path=a.out/'native/01912760_leaf.asm'
    path.write_text('\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in leaf)+'\n',encoding='utf8')
    native['01912760']=base.ref(path)
    literal={}
    for r in [0x76F46D,0x76F6B8,0x76F7CE,0x7701FF,0x77014D,0x76FF52,0x76FFBA,0x76FFE9,0x385BBE,0x385BE2,0x3878B9]:
        i=next(n.md.disasm(n.image[r:r+15],BASE+r))
        for op in i.operands:
            if op.type==X86_OP_MEM and op.mem.base==X86_REG_RIP:
                target=i.address+i.size+op.mem.disp-BASE;raw=n.image[target:target+op.size]
                literal[f'{r:08X}']=dict(instruction=i.mnemonic+' '+i.op_str,target=f'{target:08X}',raw=raw.hex(),
                    u32=list(struct.unpack('<'+'I'*(op.size//4),raw)))
    assets=base.ROOT/'src/main/resources/assets/destiny2mod'
    inventory=assets/'native_skills/solar_full/source_run6/catalog.json'
    programs=base.read(inventory)['CPU'];rows=[];modes=Counter();spaces=Counter();optional=Counter()
    for tag,row in programs.items():
        paths={kind:assets/value['resource'].split(':',1)[1] for kind,value in row.items()}
        for kind,path in paths.items():
            pinned=base.ref(path)
            if (pinned['bytes'],pinned['sha256'])!=(row[kind]['bytes'],row[kind]['sha256']):raise ValueError('Staged CPU source hash differs')
        raw=base.raw(paths['source']);decoded=base.read(paths['AST']);pairs=decoded['descriptors']
        table=bytes(value for pair in pairs for value in pair)
        if table!=raw[0x88:0x88+len(table)]:raise ValueError('Source descriptor table mismatch')
        if raw[0x154]not in(0,1,2,4):raise ValueError('A new owned geometry requires its update branch')
        if pairs[55][0]!=255:raise ValueError('Owned neighbour-relaxation branch needs implementation')
        if pairs[46][0]==0:raise ValueError('Owned 77059F bank0 projection branch needs implementation')
        modes[raw[0x154]]+=1;spaces[(raw[0x152],raw[0x153])]+=1
        for descriptor in(30,31,46):optional[descriptor]+=pairs[descriptor][0]!=255
        rows.append(dict(CPU=tag,source=base.ref(paths['source']),decoded=base.ref(paths['AST']),
            force_space152=raw[0x152],force_space153=raw[0x153],geometry154=raw[0x154],
            source_flags44=f'{struct.unpack_from("<I",raw,0x44)[0]:08X}',fallback_duration128_bits=raw[0x128:0x12c].hex(),
            descriptors={str(k):pairs[k]for k in(0,5,6,7,8,9,18,19,20,21,22,23,25,26,27,30,31,42,46,52,53,55)}))
    java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render';frozen={}
    for name in ['NativeSolarParticleRecordUpdate.java','NativeSolarParticleCpu.java','NativeSolarParticleBirthTransformMath.java']:
        source=java/name;dest=a.out/name;dest.write_bytes(base.raw(source));frozen[name]=dict(source=base.ref(source),frozen=base.ref(dest))
    report=dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(n.path),source_inventory=base.ref(inventory),
        original_functions=native,immutable_literals=literal,geometry_tail_table=dict(rva='022ABEB4',raw=n.image[0x22ABEB4:0x22ABEBC].hex()),
        source_programs=rows,program_count=len(rows),geometry_counts=dict(modes),force_space_counts={f'{a}/{b}':v for(a,b),v in spaces.items()},
        optional_descriptor_counts=dict(optional),source_classes=frozen,
        before_birth=['385B70: geometry2/4 preserve dead ribbon endpoints adjoining an originally live record with literal3F7FFFFF',
            '3867B0/387830: stable survivor copy only when1>descriptor42; unordered/NaN is retired',
            'MC allocation keeps source bank0/bank1 record identity and geometry-group ownership; no native allocator copied'],
        original_update=['775AC0 reads actual frame delta from scene+98 then calls76F220',
            'lifetime5 or skipCPU source128; if.0001>lifetime then increment1 else delta/lifetime; unordered takes division',
            'active last tail freezes age; upper-only age42 clamp1; fullCPU writes age0 then stage4',
            'force18/20 source152/153 orientation; optional gravity31; gains19/21; drag22; velocity then position',
            'active tail withsource44bit11clear: clear8/9, stage3, relative attachment position6; keep integrated velocity7',
            'camera distance52 and depth53; angular velocity23 from25/26; angle27 with2*pi',
            '18F81B0 owns source geometry expansion and stage5; collector must invoke it after each logical update',
            'optional elapsed30=lifetime5*age0 after all geometry/stage5',
            'runtimebit18 ribbon joining remains NativeSolarGrenadeSourceGeometry/collector'],
        excluded_by_owned_source=['descriptor55 absent in all105 sources','descriptor46 bank0 projection branch not entered; six present descriptors allbank4'],
        integration_contract=['compactBeforeBirth takes stable record groups before new births; do not compact immediately afterage becomes1',
            'record banks0/1 must not be overwritten by emitter import; import current emitter banks/transforms separately',
            'actual source transformCPU41 andCPU40, camera, delta, scene9C and effectactive provided by MC collector',
            'runtimebit19 must use actual source/MC runtime classification; missing AST writes do not prove that bit',
            'sourceRecordIndex/count preserve original expanded A4/C6 indexing; one helper update per logical record'],
        source_only=True,formulas_evaluated=False,Java_compiled=False,native_executed=False,VM_run=False,GL_run=False,MC_run=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False)
    base.save(a.out/'report.json',report);print(dict(programs=len(rows),native_functions=len(native),source_only=True))


if __name__=='__main__':main()
