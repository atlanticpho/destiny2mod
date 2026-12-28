"""Static Solar actor scope source/consumer closure; no expression or native execution."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, collections, hashlib, json, shutil, struct, sys
from pathlib import Path
ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.dont_write_bytecode = True
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent), str(_project_path(ROOT/'build/weapon-tools/python'))]
import numpy as np
from divinity_current_native_index import BASE, CurrentNativeIndex, registrations
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA
from current_native_schema_index import CurrentSchemaIndex
from trace_player import resource, array
from inspect_clips import array as wrapper_array
from source_motion import component_body
EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')

def pin(p):
    p=_project_path(Path(p));b=p.read_bytes()
    return dict(path=str(p.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    if a.out.exists():raise FileExistsError('Fresh static source directory required')
    a.out.mkdir(parents=True);(a.out/'native').mkdir();(a.out/'Java').mkdir()
    n=CurrentNativeIndex(IMAGE,IMAGE_SHA);s=CurrentSchemaIndex(n)
    wrapper=EV/'solar_grenade_ff_package_sources_run1/wrappers/80A5A77F.bin';w=wrapper.read_bytes();components=[];descriptors={}
    for at in wrapper_array(w,8,12):
        tag=f'{struct.unpack_from("<I",w,at)[0]:08X}';p=_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw'))/(tag+'.bin')
        b=p.read_bytes();de,definition=component_body(b);runtime=f'{struct.unpack_from("<I",b,de+4)[0]:08X}'
        components.append(dict(tag=tag,source=pin(p),definition=f'{definition:08X}',runtime=runtime))
        # 6D8A inherits9432's actual methods; this does not substitute another model.
        method_type='80809432' if runtime=='80806D8A' else runtime
        for identity in s.schema(method_type)['native_identities']:descriptors[identity['descriptor']]=dict(runtime=runtime,method_type=method_type,component=tag)
    blocks=[(0x6D30BC,0x6D82B9),(0x93F78C,0x9414D3),(0xFA4421,0xFA6168),(0xCE9641,0xCEAD70),(0xDBFACC,0xDC0CA6),(0xEB9A8C,0xEBAC66),(0x84533C,0x845A93),(0x16D76A6,0x16D965D)]
    owned=[]
    for lo,hi in blocks:
        for row in registrations(n,lo,hi):
            if row['descriptor'] in descriptors:owned.append(dict(**descriptors[row['descriptor']],registration=row,block=[f'{lo:08X}',f'{hi:08X}']))
    # 231F1C contains unrelated zero-method declarations; preserve only its exact
    # source7CDF record rather than rejecting/normalizing those unrelated counts.
    methods=[]
    for i in range(5):
        at=0x2334700+i*16;cb,sig,x,y=struct.unpack_from('<QIHH',n.image,at)
        methods.append(dict(ordinal=i,callback=hex(cb),signature=f'{sig:08X}',raw_flags=[x,y],entry_rva=hex(at)))
    owned.append(dict(**descriptors['0x143e50250'],registration=dict(descriptor='0x143e50250',table='0x142334700',registry_record='0x143e53b98',methods=methods),block=['00232941','00232978']))
    if {r['component'] for r in owned}!={r['tag'] for r in components}:raise ValueError('Owned callback declarations not complete')
    roots={int(m['callback'],16)-BASE:(r['runtime'],m['ordinal'])for r in owned for m in r['registration']['methods']}
    b=np.frombuffer(n.image,dtype='u1');pos=np.flatnonzero((b[0x1000:0x215c000-4]==0xE8)|(b[0x1000:0x215c000-4]==0xE9))+0x1000
    rel=(b[pos+1].astype(np.uint32)|(b[pos+2].astype(np.uint32)<<8)|(b[pos+3].astype(np.uint32)<<16)|(b[pos+4].astype(np.uint32)<<24)).view(np.int32)
    target=pos+5+rel;order=np.argsort(target);target=target[order];pos=pos[order];valid={};cache={}
    def refs(t):
        if t in cache:return cache[t]
        result=[]
        for q in pos[np.searchsorted(target,t,'left'):np.searchsorted(target,t,'right')].tolist():
            e=n.entry(q)
            if not e:continue
            if e[0] not in valid:valid[e[0]]={i.address-BASE for i in n.md.disasm(n.image[e[0]:e[1]],BASE+e[0])if i.mnemonic in ('call','jmp')}
            if q in valid[e[0]]:result.append((n.owners[e[0]],q))
        cache[t]=result;return result
    queue=collections.deque([(0xDAB10,[])]);visited=set();paths=[]
    while queue:
        t,path=queue.popleft()
        if t in visited:continue
        visited.add(t)
        if t in roots:
            paths.append(dict(callback=f'{t:08X}',runtime=roots[t][0],ordinal=roots[t][1],path=path));continue
        for owner,site in refs(t):queue.append((owner,[dict(caller=f'{owner:08X}',callsite=f'{site:08X}',callee=f'{t:08X}')]+path))
        if len(visited)>15000:raise ValueError('Unexpected engine-wide reverse traversal')
    native=[]
    for rv in [0xDAB10,0xE3BD0,0xE17A0,0xE3D80,0xE2A60,0xBDD7E0,0xECF400,0x10EE230,0x10ECFC0,0x661FA0]:
        p=a.out/'native'/f'{rv:08X}.asm';parts=n.dump(rv,p);native.append(dict(file=pin(p),parts=[dict(start=f'{x:08X}',end=f'{y:08X}',sha256=hashlib.sha256(n.image[x:y]).hexdigest())for x,y,_ in parts]))
    for lo,hi in [(0xE1980,0xE1A94),(0xE29F0,0xE2A53),(0xE40C0,0xE4146)]:
        rows=list(n.md.disasm(n.image[lo:hi],BASE+lo))
        if rows[-1].mnemonic!='ret' or rows[-1].address+rows[-1].size!=BASE+hi:raise ValueError('Leaf endpoint differs')
        p=a.out/'native'/f'{lo:08X}-leaf.asm';p.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in rows)+'\n');native.append(dict(file=pin(p),start=f'{lo:08X}',end=f'{hi:08X}',sha256=hashlib.sha256(n.image[lo:hi]).hexdigest()))
    checks=[]
    for rv,expected in {0xE18E3:'cmp dword ptr [rdx], -1',0xE19AE:'mov dword ptr [rax], 0x811c9dc5',0xE1A8B:'dec word ptr [r9 + 0xc8]',0x10ED028:'jle 0x1410ed060',0xECF9F7:'mov dword ptr [rsp + 0x54], 0x811c9dc5',0xDADAB:'je 0x1400dadc1',0x232960:'mov dword ptr [rip + 0x3c2123e], 5'}.items():
        i=next(n.md.disasm(n.image[rv:rv+15],BASE+rv,count=1));actual=i.mnemonic+' '+i.op_str
        if actual!=expected:raise ValueError(f'Instruction differs {rv:X}: {actual}')
        checks.append(dict(rva=f'{rv:08X}',instruction=actual,raw_hex=i.bytes.hex()))
    sequence=_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80C35721.bin'));b=sequence.read_bytes();rt=resource(b,16)[1];de=resource(b,24)[1]
    source_sequence=dict(source=pin(sequence),runtime=rt,definition=de,definition_actor_reference_count=len(array(b,de+0x1B8,64)),runtime_actor_reference_count=len(array(b,rt+0x98,112)),compiled_publication_count=b[de+0x3AB])
    if any(source_sequence[k]for k in ['definition_actor_reference_count','runtime_actor_reference_count','compiled_publication_count']):raise ValueError('A77F sequence publication path differs')
    java=[]
    for name in ['NativeSolarNamedGraph','NativeSolarNamedInputSources','NativeSolarActorScope']:
        p=_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability'/(name+'.java'));q=a.out/'Java'/p.name;shutil.copyfile(p,q);java.append(dict(current=pin(p),snapshot=pin(q)))
    report=dict(schema=1,inventory_hash=2216698406,tool=pin(__file__),source_image=pin(IMAGE),source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),source_wrapper=pin(wrapper),components=components,registered_owned_methods=owned,unique_callback_roots=len(roots),reverse_direct_call_fixed_point=dict(visited_functions=len(visited),depth_bound=None,paths=paths,arbitrary_future_external_events_followed=False),native=native,checked_instructions=checks,A77F_sequence_publication=source_sequence,
        current_base_creation_scope=dict(primary='actual381D+15=0 skips661FA0 named peer branch',same_actor='16 declared components contain only one95B1; E3D80 skips that same graph',controller='2DCC ordinal62 BDD7E0 imports parent only under5F6317D5, not811',feedback='ECF400 creates child as firstactor withfirstnamespace811; DAB10 omits reverse, so owner811 is not bound',sequence='35721 source actor refs andcompiled publication count are0;10ECFC0 exits before10EE230',source_ports_retained=['72AC5D68','D2163A00','FF04497C'],base_source_values='Original35726 source templates retained until an actual admitted provider; not a world-global or permanent zero override',bounded_scope='The basic A77F actual creation/update/termination routes; source future explicit actor admission semantics remain available'),
        bridge_rules=['Source95B1 peer capacity fromeachraw resource, C8/CA zero and8initial rows retained inintegration4','E29F0 namespace-only duplicate test includesinterior holes up tohighwater','E3BD0 firsthole allocation andprovider backlink retained','DAB10 preflights bothdirections; namespaceA811 omitsreverse; sameanchor nonempty equalnamespace rejected','E17A0 skipsboundimports; failedexportlookup leavescurrentvalue','E1980 retiredhole namespace811, activeCount--, trimonlytrailingholes','E1480 restoresoriginaltemplate forselectedprovider andscope only'],unregistered_java=java,integration=pin(EV/'solar_grenade_named_input_integration_run4/integration_spec.json'),generated_catalog_receipt=pin(EV/'solar_grenade_named_graph_java_run6/receipt.json'),source_only=True,registered=False,Java_compiled=False,Java_executed=False,native_or_VM_executed=False,GL_MC_run=False,whole_skill_complete=False,whole_skill_test_allowed=False)
    p=a.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n');print(json.dumps(dict(receipt=pin(p),callback_roots=len(roots),visited=len(visited),paths=len(paths))))

if __name__=='__main__':main()
