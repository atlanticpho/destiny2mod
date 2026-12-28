"""Bounded 245048 skill -> prop -> owned sequence -> particle inventory.

This is source ownership, not proof of a selected live branch or particle host.
No names or guessed event meanings are assigned to unknown hashes.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, hashlib, json, sqlite3, struct, sys
from pathlib import Path

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
MESH=EV/'remaining_actions_mesh_20261012/mesh'
sys.path[:0]=[str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from source_fire_effects import sequence_nodes
from trace_player import array, resource, u32

TARGETS=[('shield_throw_run1','props_run4',4220332374,'80C3114F'),
 ('additional_run1','props_run4',3769507632,'80C34DEB'),
 ('publication_run2','props_run3',2625980631,'80C392BD'),
 ('publication_run2','props_run3',2625980631,'80C392C8'),
 ('publication_run2','props_run3',4016776975,'80CEC971'),
 ('publication_run2','props_run3',4016776972,'80CEC971')]

def ref(path):
    path=_project_path(Path(path));data=path.read_bytes()
    return dict(path=str(path.resolve()),bytes=len(data),sha256=hashlib.sha256(data).hexdigest())

def save(path,value):
    path.write_text(json.dumps(value,ensure_ascii=False,indent=2)+'\n',encoding='utf8')

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);a=ap.parse_args()
    out=a.out.resolve();out.mkdir(parents=True,exist_ok=True)
    db=sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    rows=[];tags=set();source_tags=set()
    for publication,source,inventory,entity in TARGETS:
        publication_path=MESH/publication/'publication_index.json'
        contracts=json.loads(publication_path.read_bytes())['contracts']
        contracts=[r for r in contracts if r['inventory_hash']==inventory and r['entity']==entity]
        if len(contracts)!=1:raise ValueError('Source skill/prop contract must be unique')
        contract=contracts[0]
        if contract['configured_item_to_prop_resource_confirmed']is not True:raise ValueError('Unbound prop')
        for key in ['source_item','wrapper','component','source_mesh','evidence']:
            if ref(contract[key]['path'])!=contract[key]:raise ValueError('Changed source '+key)
        source_path=MESH/source/'skill_meshes.json'
        meshes=json.loads(source_path.read_bytes());mesh=next(r for r in meshes if r['entity']==entity)
        ep=MESH/source/'raw'/(entity+'.bin');entity_data=ep.read_bytes()
        owners={f'{u32(entity_data,p):08X}':p for p in array(entity_data,8,12)}
        owned=[]
        for component in mesh['components']:
            tag=component['hash'];cp=MESH/source/'raw'/(tag+'.bin');data=cp.read_bytes();body=resource(data,24)
            if tag not in owners:raise ValueError('Component not entity-owned')
            source_tags.add(tag)
            entry=dict(component=ref(cp),entity_owner_row=owners[tag],entity_owner_raw12_hex=entity_data[owners[tag]:owners[tag]+12].hex(),
                body_schema=f'{body[0]:08X}' if body else None,body_offset=body[1] if body else None)
            if body and body[0]==0x80808179:
                nodes=sequence_nodes(data)
                entry['nodes']=nodes
                for node in nodes:
                    for target in node.get('particles',[]):
                        metadata=db.execute('SELECT class,size,package FROM entries WHERE hash=?',(int(target,16),)).fetchall()
                        if len(metadata)!=1 or metadata[0][0]!=0x80806920:raise ValueError('Owned particle declaration type differs')
                        tags.add(target)
                        node.setdefault('particle_metadata',[]).append(dict(hash=target,schema='80806920',bytes=metadata[0][1],package=metadata[0][2]))
                entry.update(live_branch_verified=False,host_attachment_verified=False,emitter_inputs_verified=False)
            owned.append(entry)
        source_tags.add(entity)
        rows.append(dict(inventory_hash=inventory,name=contract['catalog_contexts'][0]['name_zh'],entity=entity,
            source_contract=ref(contract['evidence']['path']),entity_source=ref(ep),components=owned,
            source_skill_prop_binding='confirmed_configured_reference',live_skill_prop_selection_verified=False,
            complete_native_effect=False))
    save(out/'skill_owned_effects.json',dict(schema=1,source_version=json.loads((EV/'source_lock_extended.json').read_bytes())['exe_version'],
        source_lock=ref(EV/'source_lock_extended.json'),tool=ref(__file__),skills=rows,unique_particles=sorted(tags),
        limitations=['Entity-owned sequences and typed particle references are confirmed source structures.',
        'Sequence start values remain source-local; parent gates, live branch selection, attachment and emitter host are not reconstructed.',
        'Knife prop has no directly owned entity sequence. Absence here does not imply the skill has no effect.',
        'No old 86657 pulse input is used. No texture or preview is promoted to a complete skill effect.']))
    (out/'particle_tags.txt').write_text('\n'.join(sorted(tags))+'\n',encoding='ascii')
    (out/'source_tags.txt').write_text('\n'.join(sorted(source_tags))+'\n',encoding='ascii')
    print('skill rows',len(rows),'unique entities',len(set(r['entity']for r in rows)),'particles',len(tags))

if __name__=='__main__':main()
