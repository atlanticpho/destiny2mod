"""Named sequences whose typed animation requests resolve to one unambiguous key.

Shared melee wrappers and multi-key graphs are not assigned a phase by order.
The imported source work is a conditional cast; original live gates stay open.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import sqlite3
import struct
import subprocess
from pathlib import Path
from collect_named_melee_actions import ROOT, EV, ref, save
from trace_player import resource, pointer, u32
from trace_action_graph import typed
from decode_action_selectors import decode

TARGETS={2028772231:'shiver_strike',2625980631:'silence_and_squall',4260353955:'twilight_arsenal'}


def need(value,message):
    if not value:raise ValueError(message)


def collect(read):
    jp=_project_path(ROOT/'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json');join=json.loads(jp.read_bytes())
    actor=read('80C304B0');component=read('80C2FFB0');kind,origin=resource(component,24)
    need(0x80C2FFB0 in {u32(actor,o)for o in typed(actor,8,12,0x80809ACD)} and kind==0x808025F8,'Body owner differs')
    need((u32(component,origin+0xA8),u32(component,origin+0xB4))==(0x80C2FF98,0x80C2FF9C),'Owned animation lookup differs')
    bank=read('80C2FF98');descriptors=typed(bank,88,48,0x80808BDE);handles=typed(bank,8,16,0x80808BDF)
    actions={r['action_hash']:r for r in decode(read('80C2FF9C'),[{}for _ in descriptors],{})};db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    proof=EV/'source_authoring/thunderclap_work6_conditional_primary_20261011/action_reference/thunderclap_action_clip_contract.json';pd=json.loads(proof.read_bytes())
    need(pd['source']['node_type']=='8080334B' and pd['confirmed']['conditional_authored_action_request_edge'],'Current typed action request contract differs')
    routes=[]
    for inventory,slug in TARGETS.items():
        item,=[r for r in join['records']if r['inventory_hash']==inventory];data=read(item['source_hash']);need(u32(data,136)==inventory,'Item identity differs')
        graphs={};request_rows=[]
        for prop in item['property_rows']:
            need(data[prop['source_offset']:prop['source_offset']+40].hex()==prop['raw40_hex'],'Item property differs')
            wrapper=read(prop['conditional_wrapper'])
            peers={r['inventory_hash']for r in join['records']if r['catalog_contexts'][0]['category']==item['catalog_contexts'][0]['category']and any(p['conditional_wrapper']==prop['conditional_wrapper']for p in r['property_rows'])}
            need(peers=={inventory},'Ambiguous shared skill wrapper')
            for component_offset in typed(wrapper,8,12,0x80809ACD):
                tag=f'{u32(wrapper,component_offset):08X}';path_data=read(tag);schema,at=resource(path_data,24)
                if schema!=0x80808179 or tag in graphs:continue
                graph=path_data;instance=resource(graph,16)[1];source=typed(graph,at+0x1D8,24,0x808091F1);runtime=typed(graph,instance+0xD0,48,0x808091F0)
                need(len(source)==len(runtime),'Source/runtime graph work counts differ');graphs[tag]=dict(definition_offset=at,instance_offset=instance,work_count=len(source),owned_wrapper_offset=component_offset)
                for index,(o,q)in enumerate(zip(source,runtime)):
                    need(struct.unpack_from('<IIQ',graph,o)==(int(tag,16),0x808091F0,q) and struct.unpack_from('<IIQ',graph,q)==(int(tag,16),0x808091F1,o),'Reciprocal graph work differs')
                    entry=resource(graph,o+16)
                    if not entry or entry[0]!=0x8080334B:continue
                    target=entry[1];need(graph[target+0x1C]==0x12,'Typed action dispatch kind differs');key=f'{u32(graph,target+0x24):08X}'
                    request_rows.append(dict(wrapper=prop['conditional_wrapper'],property=prop,graph=tag,source_row=o,source_row_raw24_hex=graph[o:o+24].hex(),
                        runtime_row=q,runtime_row_raw48_hex=graph[q:q+48].hex(),work=index,node_offset=target,node_raw44_hex=graph[target:target+44].hex(),
                        parent_group=struct.unpack_from('<h',graph,target+6)[0],action_key=key,flags_28_2B_hex=graph[target+0x28:target+0x2C].hex(),
                        direct_actor_key=key in actions))
        admitted=[r for r in request_rows if r['direct_actor_key']];keys={r['action_key']for r in admitted}
        need(len(keys)==1,'More than one source action key; phase selection needed')
        key,=keys;action=actions[key];need(action['type']==1 and len(action['choices'])==1 and len(action['choices'][0])==1,'Conditional actor variant selection needed')
        choice,=action['choices'][0];index=choice['bank_row'];at=descriptors[index];handle=handles[u32(bank,at+40)]
        need(bank[at+24:at+40]==bank[handle:handle+16],'Descriptor/handle differs')
        h64=f'{struct.unpack_from("<Q",bank,at+32)[0]:016X}';physical=db.execute('SELECT hash32,class,package,record_offset FROM hash64 WHERE hash64=?',(h64,)).fetchall()
        need(len({(p[0],p[1])for p in physical})==1 and physical[0][1]==0x80808BE0,'Physical source differs')
        routes.append(dict(inventory_hash=inventory,catalog_contexts=item['catalog_contexts'],item_hash=item['source_hash'],item_properties=item['property_rows'],
            owned_graphs=graphs,requests=admitted,unresolved_external_request_work=[r for r in request_rows if not r['direct_actor_key']],
            action_key=key,selector=action,bank_index=index,bank_offset=at,bank_raw48_hex=bank[at:at+48].hex(),handle_raw16_hex=bank[handle:handle+16].hex(),hash64=h64,
            clip_hash=f'{physical[0][0]:08X}',physical_references=[dict(package=p[2],offset=p[3])for p in physical],
            binding_scope='named_unique_wrapper_typed_sequence_single_actor_action_key',native_graph_activation_verified=False,source_phase=None,MC_cast_assignment='explicit presentation adaptation'))
    return dict(source_version='245048.26.10.05.2202.v500_live.main',item_join=ref(jp),typed_action_request_handler_evidence=ref(proof),routes=routes,
        limitations=['Only direct typed334B action requests on these exact owned graphs; no ammo/effect consumer traversal.',
            'External13D833A4 request remains unbound and is not replaced with the admitted clip.',
            'A single static source action does not prove native stage/clock, live graph activation or complete super/melee gameplay.'])


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--finalize',action='store_true');a=ap.parse_args();out=a.out.resolve();inputs={}
    if not a.finalize:
        out.mkdir(parents=True,exist_ok=False);cache={}
        for name in subprocess.check_output(['rg','--files','art/abilities/d2_skills_245048_20261010','build','-g','8???????.bin'],cwd=ROOT,text=True).splitlines():
            p=_project_path(Path(name))
            if p.parts[0]!='build'or p.parts[1].startswith('current'):cache.setdefault(p.stem,_project_path(ROOT/p))
        def read(tag):p=cache[tag];inputs[tag]=ref(p);return p.read_bytes()
        doc=collect(read);tags=sorted(set(inputs)|{r['clip_hash']for r in doc['routes']});(out/'tags.txt').write_text('\n'.join(tags)+'\n',encoding='ascii')
        save(out/'prepare.json',dict(tool=ref(__file__),inputs=inputs,requested_tags=tags,**doc));print(json.dumps(dict(skills=3,clips=3,tags=len(tags))));return
    prep=json.loads((out/'prepare.json').read_bytes());logs=list((out/'raw').glob('extraction_*.json'));need(len(logs)==1,'One fresh extraction required')
    records={r['hash']:r for r in json.loads(logs[0].read_text('utf-8-sig'))};need(set(records)==set(prep['requested_tags']),'Extraction extent differs')
    def read(tag):
        p=out/'raw'/(tag+'.bin');row=records[tag];need(row['status']=='extracted'and row['source_version']==prep['source_version']and row['sha256']==ref(p)['sha256'],'Fresh source differs')
        if tag in prep['inputs']:need(row['sha256']==prep['inputs'][tag]['sha256'],'Source changed during extraction')
        inputs[tag]=dict(**ref(p),package=row['package'],schema=row['class']);return p.read_bytes()
    doc=collect(read)
    for row in doc['routes']:read(row['clip_hash']);row['clip_source']=ref(out/'raw'/(row['clip_hash']+'.bin'))
    save(out/'action_routes.json',dict(tool=ref(__file__),source_lock=ref(EV/'source_lock_extended.json'),inputs=inputs,extraction_receipt=ref(logs[0]),**doc))
    save(out/'conversion_specs.json',{str(k):dict(slug=v,scope='auto',group_policy='original_shared_prefix')for k,v in TARGETS.items()})
    print(json.dumps(dict(skills=3,clips=[r['clip_hash']for r in doc['routes']])))


if __name__=='__main__':main()
