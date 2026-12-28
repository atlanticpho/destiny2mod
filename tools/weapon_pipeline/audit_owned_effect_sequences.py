"""Bounded audit of selected weapon FX owners and original intrinsic plug rows.

This exports resource/TFX evidence only. An inventory perk identity, matching
word-list label or selected content-group reference is not an effect dispatch.
"""
import argparse
from pathlib import Path
import struct

from inspect_clips import array
from particle_curves import decode as particle_decode
from reticle_material import decode as material_decode
from source_fire_effects import sequence_nodes
from source_gameplay_plugs import inspect as plug_inspect
from source_motion import read, sha, source_names, u32, write
from source_object_channels import component, load


def checked(path):
    data = path.read_bytes(); metadata = read(path.with_suffix('.json'))
    if sha(data) != metadata['sha256'].lower():
        raise ValueError('Original resource SHA differs: ' + str(path))
    return data, metadata


def walk(node):
    yield node
    if 'arg' in node: yield from walk(node['arg'])
    for child in node.get('args', []): yield from walk(child)


def ancestry(node, groups):
    result = []; seen = set(); parent = node['parent']
    while parent >= 0:
        if parent in seen or parent not in groups:
            raise ValueError('Invalid original effect group ancestry')
        seen.add(parent); row = groups[parent]; result.append(row); parent = row['parent']
    return result


def frozen_property(root, key):
    """Only selected graph namespaces: no new global graph expansion."""
    source = root / 'source'; records = []
    for folder, selected in ((source, 'components.json'), (source/'player_motion', 'catalog.json')):
        if not (folder/selected).exists(): continue
        catalog = read(folder/selected)
        owners = [row['hash'] for row in catalog] if isinstance(catalog, list) else catalog['items'][0]['resources']
        for tag in owners:
            path = folder/'raw'/(tag+'.bin')
            if not path.exists(): continue
            data, _ = checked(path)
            try: graph = component(data, tag)
            except ValueError: continue
            for namespace, entries in graph['namespace_tables'].items():
                for entry in entries:
                    if entry['hash'] != key: continue
                    target = graph['channels'][entry['target_hash']]
                    records.append(dict(source=str(path), component=tag, sha256=sha(data),
                        namespace=namespace, binding=entry, channel=target))
    if any(row['channel']['status'] != 'engine_leaf' for row in records):
        raise ValueError('Frozen property now has a selected non-leaf provider; review required')
    return dict(property=key, status='frozen_unbound_engine_leaf' if records else 'frozen_no_selected_provider', selected_namespace_matches=records,
        selected_weapon_graphs=[dict(component=g['component'], sha256=g['sha256'],
            owns_property=key in g['channels']) for g in load(root)],
        binding_changed=False, semantic_mapping_verified=False,
        note='No weapon input is assigned from a word label or another weapon graph.')


def audit(root, evidence, wordlist):
    root = Path(root); evidence = Path(evidence); source = root/'source'
    item = read(root/'api_inventory.json'); selected = read(source/'effect_owners.json')
    if selected['inventory_hash'] != item['hash']:
        raise ValueError('Selected effect owner inventory differs')
    materials_path = evidence/'owned-materials/materials/materials.json'
    materials = {m['material']: m for m in read(materials_path)} if materials_path.exists() else {}
    extra = evidence/'owned-particles/raw'; programs = evidence/'owned-programs/raw'
    existing = source/'fire_effects/raw'; mat_folder = evidence/'owned-materials/materials'
    names = set(); sequences = []; particles = {}
    for owner in selected['owners']:
        path = source/'raw'/(owner['component']+'.bin'); data, _ = checked(path)
        nodes = sequence_nodes(data); groups = {n['index']:n for n in nodes if n['group']=='group'}
        for node in nodes:
            names.add(node['name_hash'])
            if node['schema'] == '808091D9':
                lo, hi, index, channel = struct.unpack_from('<ffII', data, node['offset']+64)
                node['scalar_gate'] = dict(minimum=lo, maximum=hi, input_index=index,
                    channel=f'{channel:08X}', runtime_semantics_verified=False)
                names.add(f'{channel:08X}')
            if node['group'] != 'work': continue
            chain = ancestry(node, groups)
            node['parent_chain'] = [dict(index=n['index'], name_hash=n['name_hash'], start=n['start'],
                schema=n['schema'], **({'scalar_gate':n['scalar_gate']} if 'scalar_gate' in n else {})) for n in chain]
            for tag in node.get('particles', []):
                if tag in particles: continue
                p = next((p for p in (extra/(tag+'.bin'), existing/(tag+'.bin')) if p.exists()), None)
                if p is None: raise ValueError('Owned original particle not extracted: '+tag)
                blob, meta = checked(p)
                if len(blob) != 72 or meta['metadata']['Reference']['Hash32'] != 0x80806920:
                    raise ValueError('Original particle resource schema differs')
                program = f'{u32(blob,0):08X}'; material = f'{u32(blob,24):08X}'
                row = dict(particle=tag, source=str(p), sha256=sha(blob), program=program,
                    material=material, source_bytes=blob.hex(), runtime_dispatch_verified=False)
                pp = next((p for p in (programs/(program+'.bin'), existing/(program+'.bin')) if p.exists()), None)
                if pp:
                    pb, _ = checked(pp); row['program_sha256'] = sha(pb)
                    try:
                        decoded = particle_decode(pb); expressions = [v for stage in decoded['stages'] for v in stage]
                        leaves = [leaf for v in expressions for leaf in walk(v['expression'])]
                        channels = sorted({n['key'] for n in leaves if n['op']=='channel'}); names.update(channels)
                        row['particle_vm'] = dict(status='decoded', channels=channels,
                            host_scalars=sorted({n['index'] for n in leaves if n['op']=='host_scalar'}),
                            bank_reads=sorted({tuple(n['address']) for n in leaves if n['op']=='read'}),
                            birth_transform=decoded['birth_transform'], render_transform=decoded['render_transform'],
                            geometry_mode=decoded['geometry_mode'], emission_span_bound=decoded['emission_span_bound'],
                            descriptors=decoded['descriptors'], defaults=decoded['defaults'], stages=decoded['stages'])
                    except ValueError as error: row['particle_vm'] = dict(status='unsupported', reason=str(error))
                if material in materials:
                    row['material'] = dict(tag=material, render_states=materials[material]['render_states'], stages={})
                    for stage, descriptor in materials[material]['stages'].items():
                        vm = material_decode(dict(descriptor, tfx_bytecode=descriptor['bytecode']))
                        row['material']['stages'][stage] = dict(
                            shader_sha256=sha((mat_folder/(material+'_'+stage+'.bin')).read_bytes()),
                            tfx=vm, samplers=descriptor['samplers'],
                            textures=descriptor['textures'], cbuffer=descriptor['cbuffer'])
                particles[tag] = row
        sequences.append(dict(**owner, source=str(path), sha256=sha(data), nodes=nodes,
            sequence_installed=owner['component']==read(root/'converted/source_fire_effects.json')['component'],
            native_sequence_execution_verified=False))
    plugs = plug_inspect(root, item)
    for plug in plugs['plugs']:
        plug['api_socket_labels'] = [dict(socket=s['index'], name=p['name'], category=p['category'])
            for s in item['sockets'] for p in s['plugs'] if p['hash']==plug['inventory_hash']]
    lens = read(root/'converted/source_lens_runtime.json')
    transparent = [c for c in read(root/'converted/material_plan.json')['charts'] if c['part']['render_stage']=='Transparents']
    graphs = load(root); particle_channels = {}
    def visit(graph, key, channels):
        if key in channels: return
        channel = graph['channels'][key]; channels[key] = channel
        for child in channel['inputs']: visit(graph, child, channels)
    for key in sorted({key for p in particles.values() if isinstance(p.get('material'), dict)
                       for key in p.get('particle_vm', {}).get('channels', [])}):
        owners = [g for g in graphs if key in g['channels']]
        if len(owners) == 1:
            channels = {}; visit(owners[0], key, channels)
            names.update(channels)
            leaves = [k for k,c in channels.items() if c['status']=='engine_leaf']
            from inspect_source_object_gate import providers
            particle_channels[key] = dict(component=owners[0]['component'], sha256=owners[0]['sha256'],
                channels=channels, leaves=leaves, selected_scalar_providers=providers(source, evidence/'schema/raw', leaves),
                native_effect_dispatch_verified=False)
        else: particle_channels[key] = dict(status='missing_or_ambiguous_selected_graph_provider', owner_count=len(owners))
    result = dict(schema=1, source_root=str(root), inventory_hash=item['hash'],
        strategy='DESTINY2_LATEST', selected_owner_binding=selected,
        plugs=plugs, sequences=sequences, particles=list(particles.values()),
        labels=source_names(names, wordlist),
        weapon_body_transparent_materials=[dict(entity=c['entity'], part=c['part']['index'], material=c['part']['material'],
            admitted_layers=[dict(material=l['material'], program=l['program'], gear_variant=l.get('gear_variant'),
                bones=l['bones'], mask_lod=l.get('mask_lod'), pattern_wrap=l.get('pattern_wrap'))
                for l in lens['layers'] if l['material']==c['part']['material']]) for c in transparent],
        additional_particle_channel_providers=particle_channels,
        frozen_property=frozen_property(root, 'D9ED22AC'),
        runtime_changed=False, portal_dispatch_verified=False, gun_body_effect_dispatch_verified=False,
        boundaries=[
            'Selected PatternAudioUnnamed references prove resource ownership, not native event selection or spatial attachment.',
            'Word-list labels are original matching hashes; unlabeled nodes retain their hashes.',
            'Particle defaults and descriptor fields are not semantic emission rates, lifetimes or world-space positions.',
            'A source scalar gate is not a decoded Minecraft trigger.',
            'The distinct gun-body materials and selected sequence particles do not prove which sequence is a time portal.'])
    ref_search = evidence/'perk-references/reference_search.json'
    if ref_search.exists():
        result['bounded_perk_reference_search'] = dict(**read(ref_search),
            package_pattern='sandbox', targets=(evidence/'perk-targets.txt').read_text().split(),
            interpretation='No matching serialized hash references in this package scope; not proof that the perk has no engine implementation.')
    return result


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root', type=Path); parser.add_argument('--evidence', type=Path, required=True)
    parser.add_argument('--wordlist', type=Path, default=Path('D:/download/Charm_Latest/wordlist.txt.gz'))
    args = parser.parse_args(); report = audit(args.root, args.evidence, args.wordlist)
    write(args.evidence/'owned-effect-audit.json', report)
    print(dict(sequences=len(report['sequences']), particles=len(report['particles']),
        gun_body_layers=len(report['weapon_body_transparent_materials']),
        particle_vm_gaps=[p['program'] for p in report['particles'] if p.get('particle_vm',{}).get('status')=='unsupported'],
        runtime_changed=False))
