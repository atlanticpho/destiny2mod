"""Read-only installed weapon/VFX closure audit; source support != visual acceptance."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from collections import Counter
from pathlib import Path
from source_motion import read,write,sha
from shared_textures import image_content


def audit(repo,source_ledger,batch):
    repo,source_ledger,batch=map(Path,(repo,source_ledger,batch))
    resources=_project_path(repo/'src/main/resources');native=resources/'assets/destiny2_gunpack/native'
    ledger=read(source_ledger);sources={w['weapon']:w for w in ledger['weapons']}
    generated=read(resources/'assets/destiny2mod/generated_weapons.json')
    names=read(resources/'assets/destiny2_gunpack/lang/zh_cn.json')
    indices={p.stem:p for p in (resources/'data/destiny2_gunpack/index/guns').glob('*.json')}
    receipts={}
    for family in ('projectile','beam'):
        for row in read(batch/family/'install-receipt.json')['rows']:
            receipts[row['weapon']]=(family,row)
    rows=[];errors=[];images={};ref_uses=0
    def check_texture(ref,dest):
        nonlocal ref_uses
        ref_uses+=1;ns,path=ref['texture'].split(':',1)
        file=dest/'assets'/ns/'textures'/(path+'.png');key=str(file)
        if key not in images:
            if not file.is_file():errors.append(dict(kind='missing_texture',path=key));return
            image,digest=image_content(file)
            images[key]=dict(width=image.width,height=image.height,content_sha256=digest)
        image=images[key]
        if image['content_sha256']!=ref['content_sha256']:errors.append(dict(kind='texture_hash',path=key))
        if max(image['width'],image['height'])>2048:errors.append(dict(kind='texture_over_2k',path=key))
    for slug,path in sorted(indices.items()):
        index=read(path);data_key=index['data'].split(':')[1]
        data=read(resources/'data/destiny2_gunpack/data/guns'/f'{data_key}.json')
        source=sources.get(slug,{});a=source.get('ballistic_vfx_audit',{})
        row=dict(weapon=slug,name=names.get(index['name'],source.get('name',slug)),
            inventory_hash=source.get('inventory_hash'),weapon_type=source.get('weapon_type'),
            entities=a.get('entity_tags',[]),owned_named_ballistic_nodes=a.get('firing_named_candidates',0),
            no_native_effect_claim=False,visual_acceptance='pending_current_batch_client')
        if data.get('source_sword'):
            row.update(status='melee_no_projectile',reason='Source sword melee; projectile VFX is not applicable',visual_acceptance='not_applicable')
        elif slug in receipts:
            family,receipt=receipts[slug];profile_name=f'{slug}_{family}_effects.json';p=native/profile_name;j=read(p)
            row.update(status='source_layers_installed',profile_kind=family,layers=len(j['layers']),
                modes=sorted({l['mode'] for l in j['layers']}),omitted=j.get('omitted',[]),
                native_emitter_complete=j.get('native_emitter_complete',False),profile_sha256=sha(p.read_bytes()))
            root=_project_path(Path(source['root']));report=read(_project_path(root/'direct_export_report.json'));active=_project_path(Path(report['resource_folder']))
            destinations=[_project_path(Path(d)) for d in receipt['destinations']]
            if active not in destinations:errors.append(dict(kind='activepack_changed',weapon=slug,path=str(active)))
            for dest in destinations:
                other=dest/'assets/destiny2_gunpack/native'/profile_name
                if not other.exists() or sha(other.read_bytes())!=row['profile_sha256']:
                    errors.append(dict(kind='profile_mismatch',weapon=slug,path=str(other)))
                for layer in j['layers']:
                    refs=layer.get('textures') or [layer['texture']]
                    for ref in refs:
                        check_texture(ref,dest)
                        for mip in ref.get('mips',[]):check_texture(mip,dest)
            fp=_project_path(root/'converted/first_person/native'/profile_name)
            if not fp.is_file() or sha(fp.read_bytes())!=row['profile_sha256']:errors.append(dict(kind='converted_mismatch',weapon=slug))
            rel='assets/destiny2_gunpack/native/'+profile_name
            if report['files'].get(rel)!=row['profile_sha256']:errors.append(dict(kind='report_hash',weapon=slug))
            row['source_package_owner_current']=all(b.get('current_package_owner_verified') for b in source.get('barrels',[]))
        elif not source:
            row.update(status='legacy_source_not_in_current_ledger',reason='Registered index exists; no latest source ownership in this generated-weapon audit',visual_acceptance='not_source_verified')
        elif source.get('weapon_type')==31:
            row.update(status='source_multi_sequence_dispatch_unresolved',reason='Owned arrow entities/sequences exist; selector and attachment dispatch are not recovered',visual_acceptance='not_source_verified')
        elif a.get('entity_tags') and not a.get('entity_sequence_count'):
            row.update(status='source_entity_without_direct_sequence',reason='Typed entity exists but no direct particle sequence; other firing paths remain unresolved',visual_acceptance='not_source_verified')
        else:
            row.update(status='source_empty_entity_slot_dispatch_unresolved',reason='Original entity slots are empty; owned firing audit does not prove absence of native tracer effects',visual_acceptance='not_source_verified')
        rows.append(row)
    generated_slugs={r['gun_id'].split(':')[1] for r in generated}
    if generated_slugs-set(indices):errors.append(dict(kind='missing_generated_indices',weapons=sorted(generated_slugs-set(indices))))
    return dict(schema=1,status='pass' if not errors else 'fail',installed_unique_gun_ids=len(rows),generated_entries=len(generated),
        registered_aliases={'sweetbusiness_gun':'weapon_1345867570','sunshot_gun':'weapon_2907129557'},
        counts=dict(Counter(r['status'] for r in rows)),profiles=len(receipts),
        source_layers=sum(r.get('layers',0) for r in rows),profile_counts=dict(Counter(r.get('profile_kind') for r in rows if r.get('profile_kind'))),
        image_files_checked=len(images),unique_texture_contents=len({i['content_sha256'] for i in images.values()}),texture_reference_uses=ref_uses,
        max_texture_dimension=max((max(i['width'],i['height']) for i in images.values()),default=0),errors=errors,rows=rows,
        boundaries=['The MC world path and spawning cadence remain adapters, not recovered original emitter dispatch.',
                    'Unbound profile guns still reach ClientTracerStore generic visual fallback; that fallback is not native VFX.',
                    'Current batch visual acceptance must be recorded separately from original PS/CPU numerical checks.',
                    'Prism gain channel 9F03B41A is an original engine leaf with unresolved provider semantics.'])

if __name__=='__main__':
    ap=argparse.ArgumentParser();ap.add_argument('--repo',default='.');ap.add_argument('--ledger',default='build/weapon-followup-20261007/eyes/all-projectile-chains/source-ledger.json');ap.add_argument('--batch',default='build/weapon-followup-20261008');ap.add_argument('--output',default='build/weapon-followup-20261008/projectile/final-ready.json')
    a=ap.parse_args();result=audit(a.repo,a.ledger,a.batch);write(_project_path(Path(a.output)),result)
    print({k:v for k,v in result.items() if k not in ('rows','boundaries')})
    if result['errors']:raise SystemExit(1)
