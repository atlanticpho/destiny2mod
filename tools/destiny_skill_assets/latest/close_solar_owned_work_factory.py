"""Generate every actual27/38/5 callback declaration and6CEF model selection source."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,hashlib,json,struct,sys
from pathlib import Path
ROOT=_project_path(Path(__file__)).resolve().parents[3];sys.dont_write_bytecode=True
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'build/weapon-tools/python'))]
from source_damage_labels import typed_rows

def pin(path):
    path=_project_path(Path(path));raw=path.read_bytes();return dict(path=str(path.resolve()),bytes=len(raw),sha256=hashlib.sha256(raw).hexdigest())
def hx(value):return f'0x{value&0xFFFFFFFF:08X}'
def fl(bits):return 'Float.intBitsToFloat(0x'+bits+')'
def vector(bits):return 'new NativeSolarNamedGraph.Vec4('+','.join(hx(v)for v in bits)+')'
def expression(row):
    return 'new NativeSolarOwnedWorkFactory.Expression('+str(row['offset'])+',hex("'+row['bytecode']+'"),List.of('+','.join(vector(bits)for bits in row['constants_bits'])+'),new int[]{'+','.join(map(str,row['bound_indices']))+'})'
def save(java,content):
    if java.exists()and java.read_text()!=content:raise ValueError('Preserve differing source declaration:'+str(java))
    java.write_text(content)

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--owned-work-report',type=Path,required=True);ap.add_argument('--sequence-factory-report',type=Path,required=True);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args();a.out.mkdir(parents=True,exist_ok=False);owned=json.loads(a.owned_work_report.read_text());factory=json.loads(a.sequence_factory_report.read_text());runtime={(s['sequence'],w['index']):w for s in factory['sequences']for w in s['works']};cases=[];rows=[]
    for sequence in owned['sequences']:
        for work in sequence['works']:
            original=runtime[(sequence['tag'],work['index'])]
            if original['source_offset']!=work['offset']or original['source_schema']!=work['schema']or original['native_kind']!=work['kind']:
                raise ValueError('Actual Work/runtime source identity differs')
            source27='null';material='-1';attachments='false'
            if work['kind']==27:
                if work['flags188_189'][1]!=0:raise ValueError('New alternate persistent Work27 branch')
                source27='new NativeSolarOwnedWorkCallbacks.Source27(0x'+work['component']+','+str(bool(work['flags188_189'][0])).lower()+','+fl(work['period_bits'])+','+','.join(str(bool(v)).lower()for v in work['flags194_196'])+',0x'+work['key18c']+')'
            elif work['kind']==38:
                if work['flags24_27']!=[0,0,0,1]:raise ValueError('New Work38 flags')
            elif work['kind']==5:
                material='0x'+work['material_override'];attachments=str(bool(work['include_attachments'])).lower()
            else:raise ValueError('Unowned source kind')
            case='            case "'+sequence['tag']+':'+str(work['index'])+'" -> new NativeSolarOwnedWorkFactory.Definition(0x'+sequence['tag']+','+str(work['index'])+','+str(work['offset'])+','+str(work['kind'])+',hex("'+work['raw_declared_hex']+'"),'+source27+','+material+','+attachments+',List.of('+','.join(expression(e)for e in work.get('expressions',[]))+'));'
            cases.append(case);rows.append(dict(sequence=sequence['tag'],work=work,runtime=original))
    folder=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render');java=folder/'NativeSolarOwnedWorkSources.java';content='''package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import com.atlanticpho.destiny2mod.ability.NativeSolarOwnedWorkCallbacks;
import java.util.HexFormat;
import java.util.List;

/** All33 Work27,8 Work38 and3 Work5 source declarations. Unregistered. */
final class NativeSolarOwnedWorkSources {
    static NativeSolarOwnedWorkFactory.Definition source(int sequence,int workIndex) {
        String key=String.format(java.util.Locale.ROOT,"%08X:%d",sequence,workIndex);
        return switch(key) {
'''+ '\n'.join(cases)+'''
            default -> throw new IllegalArgumentException("Unowned original27/38/5 Work");
        };
    }
    private static byte[] hex(String source) { return HexFormat.of().parseHex(source); }
    private NativeSolarOwnedWorkSources() {}
}
''';save(java,content)
    material_source=_project_path(Path(owned['sources']['80C3A6F6']['original']['path']));b=material_source.read_bytes()
    if pin(material_source)['sha256']!=owned['sources']['80C3A6F6']['original']['sha256']:raise ValueError('Original6CEF source changed')
    materials=[struct.unpack_from('<I',b,p)[0]for p in typed_rows(b,0x70,4,0x80800014)];additional=list(struct.unpack_from('<24h',b,0x10));replacement=list(struct.unpack_from('<24h',b,0x40));masks=struct.unpack_from('<II',b,8);priority=struct.unpack_from('<I',b,0x84)[0];constant=struct.unpack_from('<I',b,0x80)[0]
    material_java=folder/'NativeSolarModelOverrideSources.java';material_content='''package com.atlanticpho.destiny2mod.client.render;

/** Original owned6CEF; every material/parameter field retains its source identity. */
final class NativeSolarModelOverrideSources {
    static NativeSolarModelOverrides.Definition source(int resource) {
        if(resource!=0x80C3A6F6)throw new IllegalArgumentException("Unowned original6CEF");
        return new NativeSolarModelOverrides.Definition(resource,'''+','.join(hx(v)for v in masks)+',new short[]{'+','.join(map(str,additional))+'},new short[]{'+','.join(map(str,replacement))+'},new int[]{'+','.join(hx(v)for v in materials)+'},Float.intBitsToFloat('+hx(priority)+'),'+hx(constant)+''');
    }
    private NativeSolarModelOverrideSources() {}
}
''';save(material_java,material_content)
    snapshots=[]
    for p in [java,material_java,folder/'NativeSolarOwnedWorkFactory.java',folder/'NativeSolarModelOverrides.java',folder/'NativeSolarGraphExpressions.java',_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarOwnedWorkCallbacks.java')]:
        q=a.out/p.name;q.write_bytes(p.read_bytes());snapshots.append(dict(current=pin(p),snapshot=pin(q)))
    report=dict(schema=1,item=2216698406,tool=pin(__file__),owned_work=pin(a.owned_work_report),sequence_factory=pin(a.sequence_factory_report),works=rows,unregistered_java=snapshots,
        material=dict(source=pin(material_source),mask8=f'{masks[0]:08X}',maskC=f'{masks[1]:08X}',additional10=additional,replacement40=replacement,materials=[f'{v:08X}'for v in materials],priority84_bits=f'{priority:08X}',constant80=f'{constant:08X}'),
        rules=['Per-index callback states share actual SequenceFactory clock,Work29 modifies that exact State27',
            'Work5 selected actor is read after allocation/storage; retained1C clock is read after344010 publication',
            '9432 four slots retain byteflags/exacthandles,firstinvalid or strict greaterpriority replacement,firstmatching removal',
            '3434E0 selection consumes actual drawmask/pass; sourceindex-1 yields nooverride',
            'All owned6CEF replacement40 entries=-1; additional10 materialordinal7 selects source materialindex0'],
        remaining=['Actual27 request construction and1743100/4099 service,38 relation bridge and5 pool/model queries must join whole actor scene',
            '3434E0 actual90byte parameters,Work5 renderer model-mask publication and whole owned raster assembly remain source work'],
        source_only=True,expressions_evaluated=False,callbacks_executed=False,native_executed=False,compiled=False,VM_GL_MC_run=False,registered=False,whole_skill_complete=False)
    p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(p),works=len(rows),materials=len(materials))))
if __name__=='__main__':main()
