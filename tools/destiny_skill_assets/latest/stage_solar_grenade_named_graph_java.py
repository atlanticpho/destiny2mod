"""Generate original graph definitions and freeze unregistered Java, without compilation."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from trace_player import resource,array
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
def pin(p):
 p=_project_path(Path(p));b=p.read_bytes();return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())
def h(x):return f'0x{x&0xFFFFFFFF:08X}'
def ints(xs):return 'new int[]{'+','.join(h(x)for x in xs)+'}'
def vec(xs):return 'new Vec4('+','.join(h(x)for x in xs)+')'
def bits(xs):return [struct.unpack('<I',struct.pack('<f',x))[0]for x in xs]
def aliases(xs):return 'List.of('+','.join('new Alias('+','.join([h(x['namespace'] and int(x['namespace'],16)),h(int(x['hash'],16)),str(x['channel_index'])])+')'for x in xs)+')'
def main():
 ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--replace-owned-snapshot',type=Path);ap.add_argument('--integration-spec',type=Path,default=EV/'solar_grenade_named_input_integration_run1/integration_spec.json');a=ap.parse_args()
 if a.out.exists():raise FileExistsError('Fresh Java source receipt directory required')
 a.out.mkdir(parents=True)
 upstream=a.integration_spec;spec=json.loads(upstream.read_text(encoding='utf8'));methods=[];cases=[];locks=[];wrapper_cases=[];wrapper_seen=set()
 for tag,record in spec['source_graphs'].items():
  for wrapper in record.get('owned_wrappers',[]):
   if wrapper in wrapper_seen:raise ValueError('New multiple owned graph selection requires query order')
   wrapper_seen.add(wrapper);wrapper_cases.append('            case 0x'+wrapper+' -> 0x'+tag+';')
  p=_project_path(Path(record['snapshot']['path']));actual=pin(p)
  if actual['sha256']!=record['snapshot']['sha256']:raise ValueError('Original graph snapshot changed')
  b=p.read_bytes();graph=record['graph'];rows=list(graph['channels'].values());indexes={r['hash']:r['index']for r in rows};channels=[];state_rows=array(b,resource(b,16)[1]+0x60,16)
  for r in rows:
   initial=[int(v,16)for v in r['source_initial_bits']];constants='List.of('+','.join(vec(bits(c))for c in r['constants'])+')';inter='null';i=r.get('interpolation')
   if i:
    raw=i.get('spec',{}).get('original_descriptor_hex')
    if not raw:raise ValueError('Original interpolator descriptor remains unpreserved')
    if b[i['offset']:i['offset']+len(bytes.fromhex(raw))].hex()!=raw:raise ValueError('Actual interpolator bytes changed')
    state=[0]*4
    if i['state_index']>=0:state=list(struct.unpack_from('<4I',b,state_rows[i['state_index']]))
    inter='new Interpolator('+','.join([h(int(i['schema'],16)),str(i['mode']),str(i['state_index']),vec(bits(i['initial'])),vec(state),'hex("'+raw+'")'])+')'
   publication=struct.unpack_from('<h',b,r['offset']+48)[0];forward=r['forwarding']
   channels.append('            new Channel('+','.join([str(r['index']),h(int(r['hash'],16)),vec(initial),'hex("'+r['bytecode']+'")',constants,ints([indexes[k]for k in r['inputs']]),ints(r['dependency_mask_words']),str(publication),str(forward['property_first']),str(forward['property_last']),str(forward['namespace_entry']),inter])+')')
  name='source'+tag;cases.append('            case '+h(int(tag,16))+' -> '+name+'();')
  tables=graph['namespace_tables'];optional=record['optional_import_range'];peers=record['peer_storage'];rt=resource(b,16)[1];de=resource(b,24)[1];property_count=len(array(b,rt+0x30,80));specials=struct.unpack_from('<3i',b,de+0x128)
  if array(b,rt+0x70,80):raise ValueError('New actual output-property consumer requires typed binding')
  methods.append('    // Locked original'+tag+' SHA256 '+record['source']['sha256']+'\n    private static Source '+name+'() {\n        return new Source('+h(int(tag,16))+', List.of(\n'+',\n'.join(channels)+'\n        ),\n                '+aliases(tables['local'])+',\n                '+aliases(tables['parent'])+',\n                '+aliases(tables['external'])+',\n                '+str(optional[0])+', '+str(optional[1])+', '+str(peers['capacity'])+','+str(property_count)+','+','.join(str(x)for x in specials)+');\n    }\n');locks.append(dict(tag=tag,source=record['source'],channels=len(rows),peer_storage=peers,property_count=property_count,special_channels=list(specials),output_property_count=0))
 content='''package com.atlanticpho.destiny2mod.ability;

import java.util.HexFormat;
import java.util.List;
import java.util.ArrayList;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Alias;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Channel;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Interpolator;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Source;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.Vec4;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.CreationContext;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph.ExpressionRow;

/**
 * Unregistered original245048 graph definitions, generated from locked BINs.
 * Keeps original initial float bits, namespace rows, dependencies, bytecode,
 * constants, forwarding fields and interpolation descriptors. No VM is run.
 * Source actor allocations always receive separate NativeSolarNamedGraph state.
 */
public final class NativeSolarNamedInputSources {
    private NativeSolarNamedInputSources() {}
    public static int graphForOriginalWrapper(int originalWrapper) {
        return switch (originalWrapper) {
'''+ '\n'.join(wrapper_cases)+'''
            default -> throw new IllegalArgumentException("Unknown actual-owned Solar graph wrapper");
        };
    }
    public static Source source(int originalResourceTag) {
        return switch (originalResourceTag) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Not a locked owned Solar input graph");
        };
    }

    /** Original graph allocation followed byE2680 at this actual actor creation request. */
    public static NativeSolarNamedGraph createAtOriginalE2680(long actualActorAllocation,
            int originalGraphTag, CreationContext actualCreationSnapshot) {
        NativeSolarNamedGraph graph = new NativeSolarNamedGraph(
                new NativeSolarNamedGraph.Owner(actualActorAllocation, originalGraphTag),
                source(originalGraphTag));
        graph.initializeOriginalE03C0();
        graph.applyOriginalCreationContext(java.util.Objects.requireNonNull(actualCreationSnapshot));
        // A77F72AC/D216/FF retain their locked source template unless an actual
        // creation import or admitted namespace provider writes them later.
        return graph;
    }

    /** 661FA0@662610: original root8 pass-through rows, at the actual request. */
    public static boolean appendOriginalPrimaryCreation(CreationContext context,
            NativeSolarNamedGraph originalRoot) {
        return appendPassThrough(context, originalRoot, 0x80C34750,
                0x99B1D826,0x8FB45D39,0xFF7B8505,0x9686D294,
                0x42771EB3,0x25A3FBC0,0xDCF6345E,0x8B7D8062);
    }

    /** BE4500@BE4BFE after the original pending1/owner/authority gates. */
    public static boolean appendOriginalPendingCreation(CreationContext context,
            NativeSolarNamedGraph originalPrimary) {
        return appendPassThrough(context, originalPrimary, 0x80C35726,
                0x99B1D826,0x8FB45D39,0x42771EB3,0x25A3FBC0,0xDCF6345E);
    }

    /** 3576A Work13, after original Work admission and transform count selection. */
    public static boolean appendOriginalAd9eCreation(CreationContext context,
            NativeSolarNamedGraph originalPending) {
        return appendPassThrough(context, originalPending, 0x80C3576B,
                0x99B1D826,0x8FB45D39,0x42771EB3,0x25A3FBC0,0xDCF6345E);
    }

    private static boolean appendPassThrough(CreationContext context,
            NativeSolarNamedGraph graph, int originalTag, int... originalKeys) {
        if (graph.source().resourceTag() != originalTag) {
            throw new IllegalArgumentException("Original creation graph owner mismatch");
        }
        List<ExpressionRow> expressions = new ArrayList<>(originalKeys.length);
        for (int key : originalKeys) {
            expressions.add(new ExpressionRow(key, () -> graph.currentByKey(key)));
        }
        return context.appendAtCreationRequest(expressions);
    }

    private static byte[] hex(String value) { return HexFormat.of().parseHex(value); }

'''+ '\n'.join(methods)+'}\n'
 java=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarNamedInputSources.java')
 if java.exists():
  if java.read_text(encoding='utf8')!=content:
   if not a.replace_owned_snapshot or java.read_bytes()!=a.replace_owned_snapshot.read_bytes():raise ValueError('Existing source differs; preserve it for explicit review')
   java.write_text(content,encoding='utf8')
 else:java.write_text(content,encoding='utf8')
 graphjava=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarNamedGraph.java');snapshot=a.out/'NativeSolarNamedGraph.java';snapshot.write_bytes(graphjava.read_bytes());(a.out/java.name).write_bytes(java.read_bytes())
 code_evidence=[EV/'solar_grenade_graph_accessors_run1/000E0C20.asm',EV/'solar_grenade_ff_source_interface_closure_run2/000E3560.asm',EV/'solar_grenade_action_graph_fallback_closure_run2/native/000E0710.asm',EV/'solar_grenade_ff_source_interface_closure_run2/000E1480.asm']
 report=dict(schema=1,inventory_hash=2216698406,tool=pin(__file__),upstream=pin(upstream),source_graphs=locks,original_code_evidence=[pin(p)for p in code_evidence],unregistered_java=[pin(graphjava),pin(java)],snapshot_java=[pin(snapshot),pin(a.out/java.name)],source_channel_count=sum(x['channels']for x in locks),actual_behaviors=['actor/graphallocationownership','literaltemplatebits','originaldependencyOR','creationcapacity32andorderedimportfilter','inlinekeysseparatelocalfirst','localparametersbefore95CEgraphfallback','exactnamespacebindingafteroriginaladmission','ownerandnamespaceunlinkrestoretemplate','perinstanceinterpolatorstoragefromoriginalinstance60array','exact8plus5plus5pass-throughcreationhelpers','explicitoriginalstageonly','literalgraphconstructionthenactualE2680creationsnapshot'],unimplemented_original_consumers=['objectVM/interpolatorkernelsremainexternaloriginalstageconsumers','actualincomingtaglistandwhole-skillactorframebridgeareexplicitcallerinputs'],production_routes_modified=False,Java_compiled=False,Java_executed=False,VM_run=False,GL_MC_run=False,whole_skill_complete=False,partial_test_allowed=False)
 p=a.out/'receipt.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(p)))
if __name__=='__main__':main()
