"""Freeze all actual owned Work4 declarations and source callback translation.

Static binary/metadata decoding only. No effect/AST/clock/native callback, Java,
shader, device, emulator or Minecraft execution is performed.
"""
import argparse,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from trace_solar_grenade_geometry_upload import CurrentNativeIndex,IMAGE,IMAGE_SHA,BASE

FULL=base.EV/'solar_grenade_full_source_closure_run1'
JAVA=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh Work4 lifecycle receipt required')
    a.out.mkdir(parents=True);n=CurrentNativeIndex(IMAGE,IMAGE_SHA)
    graph=base.read(FULL/'recursive_owned_work_run21/report.json');definitions=[];methods=[];cases=[]
    for seq in graph['expanded']:
        if seq['role']!='sequence':continue
        data=base.raw(seq['source']['path'])
        if base.ref(seq['source']['path'])['sha256']!=seq['source']['sha256']:raise ValueError('Pinned source sequence changed')
        declarations=[]
        for work in seq['works']:
            if work['kind']!=4:continue
            at=work['offset'];count=struct.unpack_from('<i',data,at+0x28)[0];rel=struct.unpack_from('<q',data,at+0x30)[0]
            array=at+0x40+rel if rel else None
            if count<0 or count and (array is None or array<0 or array+count*24>len(data)):raise ValueError('Source particle rows exceed owned resource')
            rows=[];java_rows=[]
            for i in range(count):
                row=array+24*i;route=struct.unpack_from('<I',data,row)[0];pose_rel=struct.unpack_from('<q',data,row+8)[0]
                pose=row+16+pose_rel if pose_rel else -1
                if pose!=-1 and not 0<=pose<len(data):raise ValueError('Original pose-definition pointer leaves resource')
                particle,index=struct.unpack_from('<Ii',data,row+16)
                source=dict(ordinal=i,offset=row,route_group=route,pose_definition_offset=pose,
                    direct=f'{particle:08X}',dynamic_index=index,original24=data[row:row+24].hex(),
                    actual_reference_consumer='38C1F0: direct row+10 or owner198 relative table+1AC+8*row14',
                    dynamic_binding_closed=index==-1)
                rows.append(source)
                java_rows.append('new NativeSolarWork4.ParticleRow('+','.join([str(i),str(row),str(route),str(pose),f'0x{particle:08X}',str(index)])+')')
            original=data[at:at+56]
            record=dict(sequence=seq['tag'],work_index=work['index'],source_offset=at,source=seq['source'],
                source_prefix56=original.hex(),array_offset=array,rows=rows)
            definitions.append(record)
            declarations.append('            new NativeSolarWork4.Definition(0x'+seq['tag']+','+str(work['index'])+','+str(at)+',List.of('+','.join(java_rows)+'))')
        if not declarations:continue
        cases.append('        result.put(0x'+seq['tag']+',source'+seq['tag']+'());')
        methods.append('    private static List<NativeSolarWork4.Definition> source'+seq['tag']+'() {\n        return List.of(\n'+',\n'.join(declarations)+'\n        );\n    }\n')
    java=JAVA/'NativeSolarWork4Sources.java'
    content='''package com.atlanticpho.destiny2mod.client.render;

import java.util.List;
import java.util.Map;

/** Original Work4 fields consumed by the fixed timeline and its particle installer. */
final class NativeSolarWork4Sources {
    static final Map<Integer,List<NativeSolarWork4.Definition>> SOURCES=prepareSources();
    static NativeSolarWork4.Definition require(int sequence,int work) {
        var rows=SOURCES.get(sequence);
        if(rows==null)throw new IllegalArgumentException("Unowned source particle sequence");
        for(int i=0;i<rows.size();i++){
            var row=rows.get(i);
            if(row.workIndex()==work)return row;
        }
        throw new IllegalArgumentException("Unowned original particle Work");
    }
    private static Map<Integer,List<NativeSolarWork4.Definition>> prepareSources(){
        var result=java.util.LinkedHashMap.<Integer,List<NativeSolarWork4.Definition>>newLinkedHashMap('''+str(len(cases))+''');
'''+ '\n'.join(cases)+'''
        return java.util.Collections.unmodifiableMap(result);
    }
'''+ '\n'.join(methods)+'''    private NativeSolarWork4Sources() {}
}
'''
    if java.exists()and java.read_text()!=content:raise ValueError('Preserve differing Work4 source definitions')
    java.write_text(content,encoding='utf8')
    functions={}
    for entry in [0x769950,0x774200,0x772920,0x7713C0,0x7760E0,0x772F30,0x7734E0,0x772800,
                  0x38C1F0,0x18FC410,0x38B360,0x38B5F0,0x38B990,0x389380,0x77BC10,0x77BD10,
                  0x776840,0x77CA80,0x77CAD0,0x18FD750,0x18FDA00]:
        dest=a.out/'functions'/f'{entry:08X}.asm';n.dump(entry,dest);functions[f'{entry:08X}']=base.ref(dest)
    leaves={0x77BB60:0x77BB79,0x77BB80:0x77BC0E,0x77BDF0:0x77BE0B,0x77BE10:0x77BE9C,
            0x77BDD0:0x77BDEE,0x10D1D50:0x10D1D57}
    for start,end in leaves.items():
        dest=a.out/'functions'/f'{start:08X}.asm'
        instructions=list(n.md.disasm(n.image[start:end],BASE+start))
        if instructions[-1].address+instructions[-1].size!=BASE+end:raise ValueError('Original leaf bounds differ')
        dest.write_text('; Complete bounded leaf: all branches and tail calls retained\n'+'\n'.join(f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n',encoding='utf8')
        functions[f'{start:08X}']=base.ref(dest)
    snapshots={}
    for name in ['NativeSolarWork4.java','NativeSolarWork4Factory.java','NativeSolarWork4Sources.java']:
        dest=a.out/name;dest.write_bytes(base.raw(JAVA/name));snapshots[name]=dict(current=base.ref(JAVA/name),frozen=base.ref(dest))
    dynamic=[dict(sequence=r['sequence'],work=r['work_index'],row=q)for r in definitions for q in r['rows']if q['dynamic_index']!=-1]
    base.save(a.out/'report.json',dict(item=2216698406,source_only=True,tool=base.ref(__file__),source_image=base.ref(IMAGE),
        owned_graph=base.ref(FULL/'recursive_owned_work_run21/report.json'),definitions=definitions,
        works=len(definitions),particle_rows=sum(len(r['rows'])for r in definitions),mandatory_dynamic_rows=dynamic,
        native_functions=functions,source_classes=snapshots,
        source_callbacks={'duration00':None,'start08':'774200','normal_end10':'772920','force_stop18':'7713C0',
            'stop28':'7760E0','tick30':None,'visibility48':'772F30','placement50':'7734E0','owner_flags58':'772800'},
        assembly=dict(factory='NativeSolarWork4Factory implements NativeSolarTypedWorkFactory.AdditionalKinds',
            start='38C1F0 resolves all rows first; live same-definition chain restarts; otherwise actual18FC410 creates first and linked remaining rows',
            duration='774200 uses the same actual Work remaining ticks, with original1 only for sentinel-1',
            source_stop='77CA80 clears emission bit0;80=original141B2A0 clock+78. Child77CAD0 sets80=(clock+head78)+child78 withuint64wrap',
            normal_end='18FD750 stop-clock chain then77BB80 sourceflag12 conditional release; no GPU clear',
            force_stop='7713C0 termination record only if active,38B990,then sourceflagsAC bit6',
            slot28='7760E0 adds38B5F0 detach; sourceflag0 conditional release',
            visibility='389380 honors definition44 bit1 before originalD68020; slot58 copies owner view bytes and policybit20,clearsbit3'),
        remaining=['actual6D92/6D93/6D97 producer for owner198 dynamic particle slots0/1',
            '18FC410/18FCF50 complete actor/CPU allocator creation Scene implementation; no missing row default',
            '38B360 original termination positions and renderer publication must use actual source actor/pool state',
            'actual Work4 effect pool to CPU per-record/three arenas/GPU prepare/raster frame collection',
            'whole-skill MC scene/render/resource assembly and final admission'],
        clocks_executed=False,expressions_evaluated=False,native_executed=False,compiled=False,VM_run=False,
        GL_run=False,MC_run=False,registered=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(works=len(definitions),rows=sum(len(r['rows'])for r in definitions),dynamic_rows=len(dynamic),source_only=True))


if __name__=='__main__':main()
