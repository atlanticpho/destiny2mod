"""Convert every owned sequence Work/clock/list template; never run a clock."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
import sys
from collections import Counter
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from trace_player import resource,array
from source_fire_effects import sequence_nodes
from divinity_current_native_index import CurrentNativeIndex
from current_native_schema_index import CurrentSchemaIndex
from trace_solar_grenade_geometry_upload import IMAGE,IMAGE_SHA

def pin(path):
    path=_project_path(Path(path));raw=path.read_bytes();return dict(path=str(path.resolve()),bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())
def hx(value):return f'0x{value&0xFFFFFFFF:08X}'
def fl(raw,at):return 'Float.intBitsToFloat('+hx(struct.unpack_from('<I',raw,at)[0])+')'
def ints(values):return 'new int[]{'+','.join(hx(v)for v in values)+'}'

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--recursive-report',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);args=ap.parse_args();args.out.mkdir(parents=True,exist_ok=False)
    n=CurrentNativeIndex(IMAGE,IMAGE_SHA);schemas=CurrentSchemaIndex(n);recursive=json.loads(args.recursive_report.read_text());rows=[];cases=[];methods=[];counts=Counter()
    for entry in recursive['expanded']:
        if entry['role']!='sequence':continue
        path=_project_path(Path(entry['source']['path']));raw=path.read_bytes()
        if pin(path)['sha256']!=entry['source']['sha256']:raise ValueError('Original sequence source changed')
        rt=resource(raw,16)[1];nodes=sequence_nodes(raw);group_nodes=[v for v in nodes if v['group']=='group'];work_nodes=[v for v in nodes if v['group']=='work']
        runtime_groups=array(raw,rt+0xC0,48);runtime_works=array(raw,rt+0xD0,48)
        if len(runtime_groups)!=len(group_nodes)or len(runtime_works)!=len(work_nodes):raise ValueError('Original source/runtime node cardinality differs')
        source=dict(sequence=entry['tag'],source=pin(path),runtime=rt,works=[],groups=[])
        java_works=[];java_groups=[]
        for kind,ns,runtime_rows in [('work',work_nodes,runtime_works),('group',group_nodes,runtime_groups)]:
            for node,row in zip(ns,runtime_rows):
                ptr=row+32;rel=struct.unpack_from('<q',raw,ptr)[0]
                if rel==0:raise ValueError('Original runtime node pointer is null')
                at=ptr+rel;schema=struct.unpack_from('<I',raw,at-4)[0];size=schemas.schema(schema)['declared_value_size'];data=raw[at:at+size]
                if len(data)!=size or size<(36 if kind=='group'else 20):raise ValueError(f'Original runtime node declaration is truncated:{entry["tag"]} {kind} {schema:08X} {size}')
                record=dict(index=node['index'],source_offset=node['offset'],source_schema=node['schema'],name_hash=node['name_hash'],parent_packed=f'{struct.unpack_from("<I",raw,node["offset"]+4)[0]:08X}',runtime_row=row,runtime_offset=at,runtime_schema=f'{schema:08X}',runtime_schema_declaration=schemas.schema(schema),runtime_bytes=data.hex())
                source[kind+'s'].append(record)
                if kind=='work':
                    so=node['offset'];native_kind=raw[so+28];flags=struct.unpack_from('<I',raw,so+8)[0];counts[native_kind]+=1;record.update(native_kind=native_kind,flags=flags,delay_bits=[f'{v:08X}'for v in struct.unpack_from('<2I',raw,so+12)],duration_bits=[f'{v:08X}'for v in struct.unpack_from('<2I',raw,so+20)])
                    definition='new NativeSolarWorkClock.SourceDefinition('+str(native_kind)+','+hx(flags)+','+','.join(fl(raw,so+x)for x in (12,16,20,24))+')'
                    java_works.append('            new NativeSolarSequenceFactory.WorkRow('+','.join([str(node['index']),str(so),'0x'+node['schema'],'0x'+node['name_hash'],'0x'+record['parent_packed'],definition,str(at),hx(schema),'hex("'+data.hex()+'")'])+')')
                else:
                    if schemas.schema(schema)['header_type']!='808091EB'or size!=40:
                        raise ValueError(f'New group runtime declaration requires typed fields:{entry["tag"]} {schema:08X} size{size}')
                    java_groups.append('            new NativeSolarSequenceFactory.GroupRow('+','.join([str(node['index']),str(at),hx(schema),'hex("'+data.hex()+'")'])+')')
        group_count,work_count=struct.unpack_from('<ii',raw,rt+0x310);group_cursor,work_cursor=struct.unpack_from('<HH',raw,rt+0x338);ga=array(raw,rt+0x110,2);wa=array(raw,rt+0x120,2)
        if not 0<=group_count<=len(ga)or not 0<=work_count<=len(wa):raise ValueError('Source active count exceeds its allocation')
        active_groups=[struct.unpack_from('<H',raw,x)[0]for x in ga[:group_count]];active_works=[struct.unpack_from('<H',raw,x)[0]for x in wa[:work_count]];disabled=list(struct.unpack_from('<8I',raw,rt+0x318))
        source.update(active_group_count=group_count,active_work_count=work_count,active_groups=active_groups,active_works=active_works,active_group_allocation=[struct.unpack_from('<H',raw,x)[0]for x in ga],active_work_allocation=[struct.unpack_from('<H',raw,x)[0]for x in wa],group_cursor=group_cursor,work_cursor=work_cursor,disabled_words=disabled)
        name='source'+entry['tag'];cases.append('            case 0x'+entry['tag']+' -> '+name+'();')
        methods.append('    private static NativeSolarSequenceFactory.Source '+name+'() {\n        return new NativeSolarSequenceFactory.Source(0x'+entry['tag']+',List.of(\n'+',\n'.join(java_works)+'\n        ),List.of(\n'+',\n'.join(java_groups)+'\n        ),'+','.join([str(work_cursor),str(group_cursor),ints(active_works),ints(active_groups),ints(disabled)])+');\n    }\n')
        rows.append(source)
    java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSequenceSources.java');content='''package com.atlanticpho.destiny2mod.client.render;

import java.util.HexFormat;
import java.util.List;

/** All17 owned sequence declarations and literal clock/list templates. Unregistered. */
final class NativeSolarSequenceSources {
    static NativeSolarSequenceFactory.Source source(int sequence) {
        return switch(sequence) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Unowned original sequence");
        };
    }
    private static byte[] hex(String source) { return HexFormat.of().parseHex(source); }
'''+ '\n'.join(methods)+'''    private NativeSolarSequenceSources() {}
}
'''
    if java.exists()and java.read_text()!=content:raise ValueError('Preserve differing sequence source definitions')
    java.write_text(content);snapshots=[]
    for p in [java,java.with_name('NativeSolarSequenceFactory.java')]:
        q=args.out/p.name;q.write_bytes(p.read_bytes());snapshots.append(dict(current=pin(p),snapshot=pin(q)))
    report=dict(schema=1,item=2216698406,tool=pin(__file__),image=pin(n.path),recursive=pin(args.recursive_report),sequences=rows,work_counts=dict(counts),unregistered_java=snapshots,
        construction='Each original Work callback binds by source index with that actual clock instance;175groups use exact generated SourceGroup declarations. Literal clock/list state is copied, no implicit root admission.',
        remaining=['Actual9479 post-template initializer/activation continuation and source request admission must be connected in whole actor assembly','Complete actual typed callbacks/settings/shared RNG are required, with no per-kind empty fallback'],source_only=True,clocks_executed=False,expressions_evaluated=False,native_executed=False,compiled=False,VM_GL_MC_run=False,registered=False,whole_skill_complete=False)
    p=args.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(p),sequences=len(rows),works=sum(counts.values()),groups=sum(len(v['groups'])for v in rows),counts=dict(counts))))

if __name__=='__main__':main()
