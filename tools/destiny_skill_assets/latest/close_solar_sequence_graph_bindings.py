"""Join every owned sequence input row to its actual wrapper graph port; no evaluation."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline'))]
from trace_player import resource,array
from inspect_clips import array as wrapper_array
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--recursive-report',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--replace-owned-snapshot',type=Path);ap.add_argument('--integration-spec',type=Path,default=EV/'solar_grenade_named_input_integration_run4/integration_spec.json');a=ap.parse_args()
 if a.out.exists():raise FileExistsError('Fresh static directory required')
 a.out.mkdir(parents=True);r=json.loads(a.recursive_report.read_text());integration=a.integration_spec;g=json.loads(integration.read_text())['source_graphs'];pack=EV/'solar_grenade_ff_package_sources_run1'
 sequences={x['tag']:x for x in r['expanded']if x['role']=='sequence'};wrappers={x['tag']:_project_path(Path(x['source']['path']))for x in r['expanded']if x['role']=='wrapper'}
 for t in ['80A5A74D','80A5A77F','80A5A7BD','80C372C1']:wrappers[t]=pack/'wrappers'/(t+'.bin')
 rows=[];unresolved=[]
 for wt,wp in wrappers.items():
  w=wp.read_bytes();members={f'{struct.unpack_from("<I",w,x)[0]:08X}'for x in wrapper_array(w,8,12)}
  for tag in sorted(members.intersection(sequences)):
   sp=_project_path(Path(sequences[tag]['source']['path']));b=sp.read_bytes();rt=resource(b,16)[1];bound=array(b,rt+0x100,48)
   for index,at in enumerate(bound):
    de=struct.unpack_from('<Q',b,at+8)[0];key=f'{struct.unpack_from("<I",b,de+0x20)[0]:08X}';links=[]
    for x in wrapper_array(w,24,56):
     first=struct.unpack_from('<IIQII',w,x);second=struct.unpack_from('<IIQII',w,x+24)
     if first[0]==int(tag,16) and first[2]==de:links.append(dict(wrapper_binding_offset=x,first=[f'{v:X}'for v in first],second=[f'{v:X}'for v in second]))
    entry=dict(wrapper=wt,wrapper_source=pin(wp),sequence=tag,sequence_source=pin(sp),bound_index=index,bound_row=at,source_definition=de,key=key,bindings=links)
    if len(links)!=1:unresolved.append(dict(**entry,reason='Actual wrapper binding cardinality'));continue
    endpoint=struct.unpack_from('<IIQII',w,links[0]['wrapper_binding_offset']+24);graph=f'{endpoint[0]:08X}'
    if graph not in g or endpoint[1]!=0x808095CF or key not in g[graph]['graph']['channels']:unresolved.append(dict(**entry,reason='Actual graph/getter source not resolved'));continue
    channel=g[graph]['graph']['channels'][key];entry.update(graph=graph,graph_channel_index=channel['index'],graph_source=g[graph]['source'],graph_interface_offset=endpoint[2]);rows.append(entry)
 rowcode=',\n'.join('        new Row('+','.join([f'0x{v}'for v in [x['wrapper'],x['sequence']]]+[str(x['bound_index']),f"0x{x['graph']}",str(x['graph_channel_index']),f"0x{x['key']}"])+')'for x in rows)
 content='''package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Actual owned wrapper9591-to95CF ports; source conversion only, not registered. */
final class NativeSolarSequenceGraphBindings {
    record Row(int wrapper, int sequence, int boundIndex, int graph, int channelIndex, int key) {}
    record Query(boolean present, NativeSolarNamedGraph.Vec4 value) {}
    private record Port(Row source, NativeSolarNamedGraph graph) {}
    private static final List<Row> SOURCE = List.of(
'''+rowcode+''');

    static final class Bound {
        private final Map<Integer, Port> ports = new HashMap<>();
        private final int wrapper;
        private final int sequence;
        private final long allocation;
        private Bound(int wrapper, int sequence, long allocation,
                      Map<Integer, NativeSolarNamedGraph> actualOwnedGraphs) {
            this.wrapper = wrapper;
            this.sequence = sequence;
            this.allocation = allocation;
            for (Row source : SOURCE) {
                if (source.wrapper() != wrapper || source.sequence() != sequence) continue;
                NativeSolarNamedGraph graph = actualOwnedGraphs.get(source.graph());
                if (graph != null && (graph.source().resourceTag() != source.graph()
                        || graph.owner().actorAllocationIdentity() != allocation)) {
                    throw new IllegalArgumentException("Original sequence input crossed actor allocation");
                }
                if (ports.put(source.boundIndex(), new Port(source, graph)) != null)
                    throw new IllegalArgumentException("Duplicate original bound input index");
            }
        }

        int originalWrapper() { return wrapper; }
        int originalSequence() { return sequence; }
        long originalAllocation() { return allocation; }

        /** A missing provider remains distinct from a valid original source-template zero. */
        Query query(int originalBoundIndex) {
            Port port = ports.get(originalBoundIndex);
            return port == null || port.graph() == null ? new Query(false, null)
                    : new Query(true, port.graph().current(port.source().channelIndex()));
        }

        boolean passes(int originalBoundIndex, NativeSolarSourceGroup.Range range) {
            Query result = query(originalBoundIndex);
            return result.present() && range.contains(Float.intBitsToFloat(result.value().xBits()));
        }

        /**9205 reads current values at its original stage; never evaluates a different graph early. */
        float[] readOriginalFloat4(int originalBoundIndex) {
            Query result = query(originalBoundIndex);
            if (!result.present()) throw new IllegalArgumentException("Missing original9205 bound input");
            var v = result.value();
            return new float[]{Float.intBitsToFloat(v.xBits()), Float.intBitsToFloat(v.yBits()),
                    Float.intBitsToFloat(v.zBits()), Float.intBitsToFloat(v.wBits())};
        }
    }

    static Bound bind(int originalWrapper, int originalSequence, long actualAllocation,
                      Map<Integer, NativeSolarNamedGraph> actualOwnedGraphs) {
        return new Bound(originalWrapper, originalSequence, actualAllocation, Map.copyOf(actualOwnedGraphs));
    }
    private NativeSolarSequenceGraphBindings() {}
}
'''
 java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarSequenceGraphBindings.java')
 if java.exists() and java.read_text()!=content:
  if not a.replace_owned_snapshot or java.read_bytes()!=a.replace_owned_snapshot.read_bytes():raise ValueError('Preserve differing owned Java')
 java.write_text(content);snapshot=a.out/java.name;snapshot.write_bytes(java.read_bytes())
 report=dict(schema=1,item=2216698406,tool=pin(__file__),recursive_source=pin(a.recursive_report),graph_integration=pin(integration),sequence_count=len(sequences),binding_rows=rows,unresolved=unresolved,unregistered_java=dict(current=pin(java),snapshot=pin(snapshot)),semantics='Sequence bound index selects runtime100 row48; source definition+20 key joins actual wrapper9591 to95CF. It is not the graph channel index.',source_only=True,expressions_evaluated=False,native_executed=False,compiled=False,VM_GL_MC_run=False,registered=False,whole_skill_test_allowed=False)
 p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(p),rows=len(rows),unresolved=len(unresolved))))
if __name__=='__main__':main()
