"""Audit original projectile and weapon firing paths from the installed inventory.

Admission follows declared barrel members, reciprocal native owners and typed
entity/sequence tables. Null entity slots do not mean absent ballistic VFX.
Names select review candidates, never establish runtime dispatch or attachments.
"""
import argparse
from collections import Counter, defaultdict
import re
import shutil
import struct
import subprocess
from pathlib import Path

from source_motion import read, write, sha, component_body, source_names
from source_named_fields import decode_class
from source_barrel_recoil import owned_pair
from source_fire_effects import sequence_nodes
from inspect_clips import array

NULL={'00000000','FFFFFFFF','0000000000000000','FFFFFFFFFFFFFFFF'}

def proof(path):
    path=Path(path);data=path.read_bytes()
    return dict(path=str(path.resolve()),sha256=sha(data),bytes=len(data))

def checked(folder,tag,schema=None):
    path=folder/'raw'/f'{tag}.bin';data=path.read_bytes();meta=read(path.with_suffix('.json'))
    if sha(data)!=meta['sha256'].lower():raise ValueError('Raw source SHA changed: '+str(path))
    actual=meta['metadata']['Reference']['Hash32']
    if schema is not None and actual!=schema:raise ValueError('Wrong schema: '+str(path))
    return data,dict(tag=tag,schema=f'{actual:08X}',**proof(path))

def installed(resources,workbench):
    rows=[]
    for entry in read(resources/'assets/destiny2mod/generated_weapons.json'):
        slug=entry['gun_id'].split(':')[1]
        inv=resources/'assets/destiny2_gunpack/native'/f'{slug}_inventory.json'
        row=dict(weapon=slug,generated_entry=entry)
        if not inv.exists():row.update(status='missing_inventory');rows.append(row);continue
        item=read(inv);h=item.get('hash',item.get('inventory_hash'));row.update(inventory_hash=h,name=item.get('name'),element=item.get('element'),weapon_type=item.get('type'),inventory_proof=proof(inv))
        folder=workbench/str(h);root=None;binding=None
        # Explicit versioned fresh-source run labels precede older latest.json;
        # never choose an arbitrary run by filesystem mtime.
        fresh=sorted(p for p in (folder/'runs').glob('latest_*') if re.fullmatch(r'latest_\d{8}_'+str(h),p.name))
        if fresh:root=fresh[-1];binding='explicit_latest_source_run_date'
        elif (folder/'latest.json').exists():
            latest=read(folder/'latest.json')
            if latest.get('id')!=slug:raise ValueError('Latest owner mismatch '+slug)
            root=Path(latest['root']);binding='owned_latest_json'
        if root is None:row.update(status='missing_source_root');rows.append(row);continue
        if not root.resolve().is_relative_to((folder/'runs').resolve()):raise ValueError('Run outside owned folder')
        api=root/'api_inventory.json'
        if not api.exists():api=folder/'api_inventory.json'
        if api.exists() and read(api).get('hash')!=h:raise ValueError('Source inventory mismatch')
        row.update(root=str(root),root_binding=binding,status='source_resolved')
        for report in (root/'converted/source_weapon_package.json',root/'direct_export_report.json'):
            if report.exists():row.setdefault('run_report_proofs',[]).append(proof(report))
        rows.append(row)
    return rows

def barrels(root):
    source=root/'source';result=[];missing=[];declared=[]
    path=source/'components.json'
    if not path.exists():return [],['components.json'],[]
    for component in read(path):
        tag=component['hash'];data,pr=checked(source,tag,0x80809B06);body,schema=component_body(data)
        type_path=source/'raw'/f'{schema:08X}.bin'
        if not type_path.exists():
            if 0x80810000<=schema<0x82000000:missing.append(f'{schema:08X}')
            continue
        try:definition=decode_class(type_path.read_bytes())
        except ValueError:continue
        related=[f for n,f in definition['fields'].items() if any(s in n.lower() for s in ('barrel','ballist','projectile','tracer','shot','fire_effect','beam'))]
        declared.extend(dict(component=tag,definition=f'{schema:08X}',body=body,field=f) for f in related)
        field=definition['fields'].get('barrel')
        if field is None:continue
        if field['schema']!='8080BD8B' or field['flags']!=31:raise ValueError('Unsupported declared barrel layout')
        base=body+field['offset'];reciprocal=owned_pair(data,base,tag,0x80802A9B,0x8080BD8B)
        links=[]
        for offset in (0xC90,0xCA8):
            at=base+offset;prefix=struct.unpack_from('<II',data,at-8);suffix=struct.unpack_from('<Q',data,at+8)[0]
            h=f'{struct.unpack_from("<Q",data,at)[0]:016X}'
            null32=prefix==(0xFFFFFFFF,1) and h=='0000000000000000' and suffix==0
            if not null32 and (prefix!=(0xFFFFFFFF,0) or suffix!=0):raise ValueError('Unknown barrel entity wrapper '+tag)
            links.append(dict(hash64=h,barrel_relative_offset=offset,hash64_offset=at,reference_bytes=data[at-8:at+16].hex(),reference_variant=prefix[1],status='null' if null32 or h in NULL else 'requires_live_resolution',dispatch_slot_name_recovered=False))
        result.append(dict(component=tag,component_proof=pr,definition_proof=proof(type_path),component_body=body,declared_barrel=field,barrel_base=base,reciprocal=reciprocal,entity_links=links,
            ballistic_fields_status='native barrel schema declared; other ballistic/shot slots require schema decode, not byte-pattern guesses'))
    return result,sorted(set(missing)),declared

def decode_sequence(folder,tag,owner):
    blob,pr=checked(folder,tag,0x80809B06);nodes=sequence_nodes(blob)
    groups={n['index']:n for n in nodes if n['group']=='group'}
    for n in nodes:
        if n['schema']=='808091D9':
            lo,hi,index,channel=struct.unpack_from('<ffII',blob,n['offset']+64)
            n['scalar_gate']=dict(lower=lo,upper=hi,input_index=index,channel=f'{channel:08X}')
        chain=[];seen=set();parent=n['parent']
        while parent>=0:
            if parent in seen or parent not in groups:raise ValueError('Invalid sequence ancestry')
            seen.add(parent);p=groups[parent];chain.append(p['index']);parent=p['parent']
        n['ancestor_indices']=list(reversed(chain))
        if n.get('particle_references'):
            n['particle_ref_fields']=[dict(row=at,particle_field=at+16,particle=f'{struct.unpack_from("<I",blob,at+16)[0]:08X}') for at in array(blob,n['offset']+40,24)]
    return dict(**owner,component=tag,proof=pr,nodes=nodes,native_dispatch_verified=False)

def weapon_sequences(root):
    source=root/'source';owners={};missing=[]
    selected=source/'effect_owners.json'
    if selected.exists():
        for o in read(selected)['owners']:
            if o['schema']=='80808179':owners[o['component']]=dict(**o,ownership='selected PatternAudioUnnamed content group')
    audio=root/'converted/source_weapon_audio_report.json'
    if audio.exists():
        shot=read(audio).get('roles',{}).get('shot',{}).get('component')
        if shot:owners.setdefault(shot,dict(component=shot,ownership='owned firing audio sequence'))
    if (source/'components.json').exists():
        for c in read(source/'components.json'):
            p=source/'raw'/f"{c['hash']}.bin"
            if p.exists() and component_body(p.read_bytes())[1]==0x80808179:owners.setdefault(c['hash'],dict(component=c['hash'],ownership='selected weapon component'))
    result=[]
    for tag,o in owners.items():
        if not (source/'raw'/f'{tag}.bin').exists():missing.append(tag);continue
        try:result.append(decode_sequence(source,tag,{k:v for k,v in o.items() if k!='component'}))
        except ValueError as e:missing.append(dict(component=tag,error=str(e)))
    return result,missing

def bridge(args,action,tags,folder,name):
    tags=sorted(set(tags)-NULL)
    if not tags:return
    folder.mkdir(parents=True,exist_ok=True);request=folder/(name+'.txt');request.write_text('\n'.join(tags)+'\n',encoding='ascii')
    log=folder/(name+'.log')
    with log.open('w',encoding='utf-8') as output:
        subprocess.run([str(args.powershell),'-NoProfile','-File',str(Path(__file__).parent/'charm_bridge.ps1'),'-Action',action,'-OutputDirectory',str(folder),'-TagList',str(request),'-GameDirectory',str(args.game),'-CharmDirectory',str(args.charm),'-SharedTextureDirectory',str(args.shared/'source_textures')],stdout=output,stderr=subprocess.STDOUT,check=True)

def annotate(sequences,names):
    for seq in sequences:
        groups={n['index']:n for n in seq['nodes'] if n['group']=='group'}
        for n in seq['nodes']:
            value=names.get(n['name_hash'],[]);n['labels']=value if isinstance(value,list) else [value]
            path=[groups[i] for i in n['ancestor_indices']]+[n]
            labels=[s for p in path for s in (names.get(p['name_hash'],[]) if isinstance(names.get(p['name_hash'],[]),list) else [names[p['name_hash']]])]
            n['path_labels']=labels
            # These labels preserve positive ballistic candidates; unrelated and
            # unlabeled nodes are retained rather than silently filtered away.
            n['ballistic_named_candidate']=any(any(v in s.lower() for v in ('tracer','contrail','beam','ballistic','bullet_trail','projectile')) for s in labels)
            n['muzzle_named_path']=any(any(v in s.lower() for v in ('muzzle','flash_round','flash_long','flash_cone')) for s in labels)

def verify_owners(args,ledger):
    """Compare owned component bytes to a fresh current-package extraction."""
    folder=args.output/'current_owners';owners={b['component'] for w in ledger['weapons'] for b in w.get('barrels',[])}
    bridge(args,'tags',owners,folder,'owned-barrel-components')
    definitions={f'{component_body(checked(folder,t,0x80809B06)[0])[1]:08X}' for t in owners}
    bridge(args,'tags',definitions,folder,'current-class-definitions')
    results=[]
    for w in ledger['weapons']:
        for b in w.get('barrels',[]):
            blob,pr=checked(folder,b['component'],0x80809B06);body,schema=component_body(blob)
            dp=folder/'raw'/f'{schema:08X}.bin';declaration=decode_class(dp.read_bytes());field=declaration['fields'].get('barrel')
            same_owner=pr['sha256']==b['component_proof']['sha256']
            same_definition=sha(dp.read_bytes())==b['definition_proof']['sha256']
            same_field=field==b['declared_barrel'] and body==b['component_body']
            verified=same_owner and same_definition and same_field
            row=dict(weapon=w['weapon'],root=w['root'],component=b['component'],current_component_proof=pr,current_definition_proof=proof(dp),current_declared_barrel=field,
                source_component_sha256=b['component_proof']['sha256'],source_definition_sha256=b['definition_proof']['sha256'],
                current_package_owner_verified=verified,owner_bytes_equal=same_owner,definition_bytes_equal=same_definition,declared_barrel_equal=same_field,
                status='current_source_equal' if verified else 'stale_owned_source_requires_reexport')
            b['current_package_owner_verified']=verified;b['current_package_owner_proof']=row
            results.append(row)
    result=dict(schema=1,extraction='fresh Charm DESTINY2_LATEST owner and actual current definition resource',weapons=results,unique_owners=len(owners),unique_definitions=len(definitions),all_equal=all(r['current_package_owner_verified'] for r in results))
    write(args.output/'current-owner-verification.json',result);write(args.output/'source-ledger.json',ledger)
    print(dict(stage='current_owners',unique=len(owners),verified=sum(r['current_package_owner_verified'] for r in results),total=len(results)),flush=True)

def publish(args):
    """Publish owned per-run proofs using one freshly extracted resource cache."""
    ledger=read(args.output/'source-ledger.json');folder=args.output/'entity_sources'
    resources={r['particle']:r for r in read(args.output/'particle-resources.json')}
    materials={r['material']:r for r in read(folder/'materials/materials.json')}
    packages=args.game/'packages'
    fingerprint=sha('\n'.join(f'{p.name}:{p.stat().st_size}:{p.stat().st_mtime_ns}' for p in sorted(packages.glob('*.pkg'))).encode())
    # All original bytes are held once in a named shared cache. Per-run files
    # are immutable byte-identical copies for the existing compiler interface.
    shared=args.shared/'source_projectile_chains'/fingerprint
    shutil.copytree(folder,shared,dirs_exist_ok=True)
    rows=[];entity_map={r['entity']:r for r in ledger['entities']}
    for weapon in ledger['weapons']:
        if any(b.get('current_package_owner_verified') is False for b in weapon.get('barrels',[])):
            rows.append(dict(weapon=weapon['weapon'],status='stale_owned_source_requires_reexport'));continue
        entities={l.get('entity') for b in weapon.get('barrels',[]) for l in b['entity_links'] if l.get('entity')}
        if len(entities)!=1:
            rows.append(dict(weapon=weapon['weapon'],status='no_unique_entity',entity_count=len(entities)));continue
        entity=entity_map[entities.pop()]
        if len(entity['sequences'])!=1:
            rows.append(dict(weapon=weapon['weapon'],status='no_unique_entity_sequence',entity=entity['entity'],sequence_count=len(entity['sequences'])));continue
        root=Path(weapon['root']);target=root/'source/projectile_effects';seq=entity['sequences'][0]
        particles={p for n in seq['nodes'] for p in n.get('particles',[])}
        tags={entity['entity'],*[c['component'] for c in entity['components']],*particles};mats=set()
        for p in particles:
            deps=resources[p]['dependencies'];tags.update((deps['program'],deps['material']));mats.add(deps['material'])
        for tag in tags:
            for ext in ('bin','json'):
                src=shared/'raw'/f'{tag}.{ext}';dest=target/'raw'/src.name
                if not src.exists():continue
                dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(src,dest)
        for tag in mats:
            for stage in ('Pixel','Vertex'):
                for ext in ('bin','hlsl'):
                    src=shared/'materials'/f'{tag}_{stage}.{ext}';dest=target/'materials'/src.name
                    if src.exists():dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(src,dest)
        write(target/'materials/materials.json',[materials[m] for m in sorted(mats)])
        barrels=[dict(b,root=str(root)) for b in weapon['barrels']]
        report=dict(schema=1,status='typed_projectile_owned_resources_extracted',weapon_barrels=barrels,
            entity_proof=entity['proof'],components=entity['components'],sequence=seq,nodes=seq['nodes'],
            particles=[resources[t] for t in sorted(particles)],particle_count=len(particles),
            packages_fingerprint=fingerprint,shared_source_directory=str(shared),
            extraction_source='Charm DESTINY2_LATEST; each unique owned entity freshly extracted once and shared',
            reused_muzzle_effect=False,native_sequence_execution=False,runtime_modified=False,visual_acceptance=False)
        write(target/'source_chain_audit.json',report)
        rows.append(dict(weapon=weapon['weapon'],root=str(root),element=weapon.get('element'),entity=entity['entity'],sequence=seq['component'],source_folder=str(target),source_audit=str(target/'source_chain_audit.json'),status='published_owned_source',particle_count=len(particles)))
    write(args.output/'published-sources.json',rows);print(dict(stage='publish',statuses=dict(Counter(r['status'] for r in rows))),flush=True)

def summarize(args):
    from particle_curves import decode
    from source_projectile_stasis import PAIR as STASIS_PAIR
    from source_projectile_kinetic import PAIR as KINETIC_PAIR
    folder=args.output/'entity_sources';ledger=read(args.output/'source-ledger.json')
    resources={r['particle']:r for r in read(args.output/'particle-resources.json')}
    families=read(Path(__file__).parent/'profiles/projectile_gpu_families.json')['families']
    known={(r['pixel_sha256'],r['vertex_sha256']):r['mode'] for r in families};known[STASIS_PAIR]=3;known[KINETIC_PAIR]=4
    pairs=[]
    def leaves(e):
        yield e
        if 'arg' in e:yield from leaves(e['arg'])
        for c in e.get('args',[]):yield from leaves(c)
    for tag,row in resources.items():
        m=row['dependencies']['material'];program=row['dependencies']['program']
        shaders={s:proof(folder/'materials'/f'{m}_{s}.bin') for s in ('Pixel','Vertex') if (folder/'materials'/f'{m}_{s}.bin').exists()}
        pair=tuple(shaders.get(s,{}).get('sha256') for s in ('Pixel','Vertex'))
        pp=folder/'raw'/f'{program}.bin';vm=dict(status='missing_program')
        if pp.exists():
            try:
                d=decode(pp.read_bytes());terms=[leaf for st in d['stages'] for w in st for leaf in leaves(w['expression'])]
                vm=dict(status='decoded',geometry_mode=d['geometry_mode'],program_proof=proof(pp),host_scalars=sorted({v['index'] for v in terms if v['op']=='host_scalar'}),channels=sorted({v['key'] for v in terms if v['op']=='channel'}))
            except ValueError as e:vm=dict(status='unsupported_program',reason=str(e),program_proof=proof(pp))
        pairs.append(dict(**row,shaders=shaders,pixel_sha256=pair[0],vertex_sha256=pair[1],recognized_mode=known.get(pair),particle_vm=vm,
            status='recognized_shader_pair_requires_material_vm_and_element_admission' if pair in known else 'unsupported_shader_pair',runtime_supported=False))
    by_particle={r['particle']:r for r in pairs};entity_pairs=[]
    for entity in ledger['entities']:
        entries=[]
        for seq in entity['sequences']:
            for node in seq['nodes']:
                for tag in node.get('particles',[]):
                    p=by_particle[tag];entries.append(dict(particle=tag,node=node['index'],sequence=seq['component'],material=p['dependencies']['material'],ps=p['pixel_sha256'],vs=p['vertex_sha256'],mode=p['recognized_mode'],labels=node['path_labels'],particle_vm=p['particle_vm']))
        entity_pairs.append(dict(entity=entity['entity'],weapons=sorted({r['weapon'] for r in entity['owners']}),pairs=entries))
    write(args.output/'shader-pairs-by-entity.json',entity_pairs);write(args.output/'shader-program-support.json',pairs)
    for weapon in ledger['weapons']:
        entity_tags=sorted({l['entity'] for b in weapon.get('barrels',[]) for l in b['entity_links'] if l.get('entity')})
        candidates=[r for r in ledger['weapon_firing_ballistic_candidates'] if r['weapon']==weapon['weapon']]
        possible=[dict(component=s['component'],node=n['index'],schema=n['schema'],labels=n['path_labels'],particles=n.get('particles',[])) for s in weapon.get('weapon_owned_firing_sequences',[]) for n in s['nodes'] if n['group']=='work' and not n['muzzle_named_path']]
        weapon['ballistic_vfx_audit']=dict(entity_tags=entity_tags,entity_sequence_count=sum(len(e['sequences']) for e in ledger['entities'] if e['entity'] in entity_tags),firing_named_candidates=len(candidates),unclassified_non_muzzle_work_nodes=possible,
            status=('missing_inventory_or_source' if 'root' not in weapon else 'owned_entity_sources_closed' if entity_tags else 'entity_slots_empty_firing_path_requires_decode'),
            no_vfx_claim=False,original_event_dispatch_verified=False,barrel_other_ballistic_fields_decoded=False)
    ledger.update(particle_resource_count=len(pairs),shader_program_support=str(args.output/'shader-program-support.json'),packages_fingerprint=sha('\n'.join(f'{p.name}:{p.stat().st_size}:{p.stat().st_mtime_ns}' for p in sorted((args.game/'packages').glob('*.pkg'))).encode()),
        boundaries=['A source entity may have no directly owned 80808179; this does not imply no VFX.',
                    'Empty barrel entity references do not exclude weapon firing beam/tracer resources.',
                    'Ballistic label matches are candidates, not verified event dispatch or muzzle attachments.',
                    'Recognized GPU SHA pairs still require matching material TFX, particle VM, element gates and runtime verification.',
                    'Native barrel ballistic members other than the two typed entity references and decoded shot spread remain unrecovered.'])
    write(args.output/'source-ledger.json',ledger)
    if args.verify_owners or args.extract or args.publish:verify_owners(args,ledger)

def main(args):
    args.output.mkdir(parents=True,exist_ok=True);rows=installed(args.resources,args.workbench);seqs=[];hashes=set()
    for row in rows:
        if 'root' not in row:continue
        root=Path(row['root'])
        try:
            row['barrels'],row['missing_class_definitions'],row['declared_ballistic_fields']=barrels(root)
            firing,missing=weapon_sequences(root);row['weapon_owned_firing_sequences']=firing;row['missing_firing_sequences']=missing;seqs+=firing
            for b in row['barrels']:
                hashes.update(l['hash64'] for l in b['entity_links'] if l['status']!='null')
        except (ValueError,FileNotFoundError) as e:row.update(status='source_layout_unresolved',reason=str(e))
    write(args.output/'inventory-plan.json',dict(weapons=rows,entity_hash64=sorted(hashes)))
    print(dict(stage='inventory',weapons=len(rows),hash64=len(hashes),sequences=len(seqs)),flush=True)
    if args.extract:bridge(args,'resolve64',hashes,args.output/'entity_sources','entity-hash64')
    resolved_path=args.output/'entity_sources/resolved64.json';resolved=read(resolved_path) if resolved_path.exists() else []
    mapping={r['hash64']:r.get('target') for r in resolved};entities=defaultdict(list)
    for row in rows:
        for b in row.get('barrels',[]):
            for link in b['entity_links']:
                if link['status']=='null':continue
                link['entity']=mapping.get(link['hash64']);link['status']='resolved' if link['entity'] else 'unresolved_hash64'
                if link['entity']:entities[link['entity']].append(dict(weapon=row['weapon'],root=row['root'],component=b['component'],hash64=link['hash64'],hash64_offset=link['hash64_offset']))
    folder=args.output/'entity_sources';entity_reports=[];components=set()
    for tag,owners in entities.items():
        data,pr=checked(folder,tag,0x80809AD8)
        comp=[dict(entity_table_row=at,component=f'{struct.unpack_from("<I",data,at)[0]:08X}') for at in array(data,8,12)]
        components.update(c['component'] for c in comp)
        entity_reports.append(dict(entity=tag,proof=pr,owners=owners,components=comp,sequences=[]))
    if args.extract:bridge(args,'tags',components,folder,'entity-components')
    for entity in entity_reports:
        for c in entity['components']:
            try:
                blob,pr=checked(folder,c['component'],0x80809B06);body,schema=component_body(blob);c.update(body=body,schema=f'{schema:08X}',proof=pr)
                if schema==0x80808179:
                    seq=decode_sequence(folder,c['component'],dict(entity=entity['entity'],ownership='barrel-owned projectile entity'))
                    entity['sequences'].append(seq);seqs.append(seq)
            except (ValueError,FileNotFoundError) as e:c['error']=str(e)
    requested={n['name_hash'] for s in seqs for n in s['nodes']}
    names_path=args.output/'sequence_names.json';names=read(names_path) if names_path.exists() else {}
    missing=requested-set(names)
    if missing:names.update(source_names(missing,str(args.charm/'wordlist.txt.gz')))
    for h in requested:names.setdefault(h,[])
    write(names_path,names);annotate(seqs,names)
    entity_particles={p for entity in entity_reports for s in entity['sequences'] for n in s['nodes'] for p in n.get('particles',[])}
    firing_candidates=[dict(weapon=row['weapon'],component=s['component'],node=n) for row in rows for s in row.get('weapon_owned_firing_sequences',[]) for n in s['nodes'] if n.get('particles') and n['ballistic_named_candidate'] and not n['muzzle_named_path']]
    firing_particles={p for c in firing_candidates for p in c['node']['particles']}
    write(args.output/'source-ledger.json',dict(schema=1,weapons=rows,entities=entity_reports,weapon_firing_ballistic_candidates=firing_candidates,entity_particle_tags=sorted(entity_particles),weapon_firing_particle_tags=sorted(firing_particles),reused_muzzle_effect=False,runtime_modified=False,visual_acceptance=False))
    print(dict(stage='typed_chains',entities=len(entities),entity_particles=len(entity_particles),firing_candidates=len(firing_candidates),firing_particles=len(firing_particles)),flush=True)
    if args.extract:
        tags=entity_particles|firing_particles;bridge(args,'tags',tags,folder,'particles')
        materials=set();programs=set();particle_rows=[]
        for tag in sorted(tags):
            blob,pr=checked(folder,tag,0x80806920)
            if len(blob)!=72:raise ValueError('Particle schema size changed')
            deps={name:f'{struct.unpack_from("<I",blob,offset)[0]:08X}' for name,offset in [('program',0),('birth',8),('update',12),('prepare',20),('material',24)]}
            materials.add(deps['material']);programs.add(deps['program'])
            particle_rows.append(dict(particle=tag,proof=pr,dependencies=deps))
        bridge(args,'tags',programs|materials,folder,'programs-materials');bridge(args,'materials',materials,folder,'raster-materials')
        write(args.output/'particle-resources.json',particle_rows)
    print(dict(statuses=dict(Counter(r['status'] for r in rows))),flush=True)
    if (args.output/'particle-resources.json').exists():summarize(args)
    if args.publish:publish(args)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--resources',type=Path,default=Path('src/main/resources'))
    p.add_argument('--workbench',type=Path,default=Path('E:/A1/weapons/workbench'))
    p.add_argument('--output',type=Path,required=True);p.add_argument('--extract',action='store_true')
    p.add_argument('--publish',action='store_true')
    p.add_argument('--verify-owners',action='store_true')
    p.add_argument('--game',type=Path,default=Path('E:/SteamLibrary/steamapps/common/Destiny 2'))
    p.add_argument('--charm',type=Path,default=Path('D:/download/Charm_Latest'))
    p.add_argument('--shared',type=Path,default=Path('E:/A1/weapons/workbench/_shared'))
    p.add_argument('--powershell',type=Path,default=Path('C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/native/powershell/pwsh.exe'))
    main(p.parse_args())
