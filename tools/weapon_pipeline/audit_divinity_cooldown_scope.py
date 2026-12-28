"""Bounded source audit for Divinity's render-owned cooldown channel.

This records serialized namespace edge templates separately from instantiated
native registrations. Matching channel hashes and selected art regions do not
establish a parent connection. No runtime profile is written by this tool.
"""
import argparse
import struct
from pathlib import Path

from reticle_material import decode as decode_tfx, evaluate
from source_damage_labels import typed_rows
from source_motion import read, sha, write
from source_object_channels import component
from source_parameter_interpolation import f32, step_state


KEYS = {
    '80CEC379': ('59E4FF8D', 'F273304A', 'A61C0C39'),
    '80D23497': ('F273304A', '1BB3068B'),
    '80D0AEE0': ('1BB3068B',),
}


def input_keys(node):
    result = {node['key']} if node.get('kind') == 'object_channel' else set()
    for value in node.get('args', []): result |= input_keys(value)
    if 'arg' in node: result |= input_keys(node['arg'])
    return result


def run(root, out, image=None):
    if image is not None:
        from source_export_guards import require_legacy_export_safe
        require_legacy_export_safe(None,None,operation="Retired SK2999 cooldown comparison")
    root = Path(root); raw = root / 'source/raw'; fingerprints = {}

    def verified(tag):
        path = raw / (tag + '.bin'); data = path.read_bytes()
        metadata = read(path.with_suffix('.json'))
        digest = sha(data)
        if digest.lower() != metadata['sha256'].lower():
            raise ValueError('Changed source bytes ' + tag)
        fingerprints[tag] = digest
        return data, metadata

    catalog = read(root / 'source/catalog.json')['items'][0]
    if catalog['inventory_hash'] != 4103414242:
        raise ValueError('This bounded audit expects the selected Divinity extraction')
    entities = {}
    for entity, owned in (('80CFDDE0', '80D23497'), ('80CFFE88', '80D0AEE0')):
        data, meta = verified(entity)
        if meta['metadata']['Reference']['Hash32'] != 0x80809AD8:
            raise ValueError('Unexpected entity schema')
        components = [dict(offset=p, tag=f'{struct.unpack_from("<I", data, p)[0]:08X}')
                      for p in typed_rows(data, 8, 12, 0x80809ACD)]
        if owned not in {r['tag'] for r in components}:
            raise ValueError('Entity lost its channel component')
        other = '80CFFE88' if entity == '80CFDDE0' else '80CFDDE0'
        region = [r for r in catalog['art_regions']['regions']
                  if any(a.get('entity') == entity for a in r['alternatives'])]
        if len(region) != 1: raise ValueError('Art region owner changed')
        entities[entity] = dict(sha256=sha(data), components=components,
            art_region=region[0], other_entity_literal_offsets=[i for i in range(len(data)-3)
                if data[i:i+4] == struct.pack('<I', int(other, 16))],
            note='No direct entity reference is not proof that native registration is absent.')

    graphs = {}
    for tag, keys in KEYS.items():
        data, _ = verified(tag); graph = component(data, tag)
        graphs[tag] = dict(component=tag, sha256=graph['sha256'],
            channels={key:graph['channels'][key] for key in keys},
            namespace_tables={scope:[r for r in rows if r['target_hash'] in keys]
                for scope,rows in graph['namespace_tables'].items()})
    top = graphs['80CEC379']['channels']; child = graphs['80D23497']['channels']
    if [top[k]['index'] for k in KEYS['80CEC379']] != [63,82,86]:
        raise ValueError('Source root update indices changed')
    for row, rates in ((top['F273304A'], [1.,1.]), (child['1BB3068B'], [1.,.5])):
        spec = row['interpolation']['spec']
        if (spec['mode'], spec['rates'], spec['object_state_index']) != (2,rates,-1):
            raise ValueError('Source interpolator changed')

    folder = root / 'source/lens_effects/materials'
    material = next(m for m in read(folder / 'materials.json') if m['material'] == '80CFFE7E')
    stage = dict(material['stages']['Pixel'])
    stage['tfx_bytecode'] = stage['bytecode']; vm = decode_tfx(stage)
    if vm['status'] != 'decoded': raise ValueError(vm.get('reason', 'TFX decoding failed'))
    consumers = {slot:row for slot,row in vm['outputs'].items()
                 if '1BB3068B' in input_keys(row['expression'])}
    if set(consumers) != {'12','13','16'}: raise ValueError('Cooldown material consumer changed')
    material_proof = dict(material='80CFFE7E', render_entity='80CFFE88', part_index=8,
        pixel_sha256=sha((folder / '80CFFE7E_Pixel.bin').read_bytes()),
        vertex_sha256=sha((folder / '80CFFE7E_Vertex.bin').read_bytes()),
        tfx=vm, cooldown_outputs=consumers, render_states=material['render_states'],
        note='PS/VS identities and material AST only; no GPU/program admission is asserted.')

    # These are controlled source-input fixtures. Parent propagation occurs
    # before child execution in this hypothetical schedule; this is not an
    # inferred native art-region registration or scheduler.
    sequences = []
    dt = f32(1/60)
    for name, firing in (
        ('held_lifecycle', lambda tick: tick < 120),
        ('one_update_pulse_every_four_updates', lambda tick: tick < 120 and tick % 4 == 0),
    ):
        state = {'F273304A':[0.]*4, 'A61C0C39':[0.]*4, '59E4FF8D':[0.]*4}
        cooldown = [0.]*4; samples = []
        for tick in range(240):
            state['59E4FF8D'] = [float(firing(tick))]*4
            for key in ('F273304A','A61C0C39'):
                row = top[key]; target = [f32(v) for v in evaluate(row['expression'], state)]
                state[key] = step_state(row['interpolation']['spec'], state[key], target, dt)['value'] \
                    if 'interpolation' in row else target
            cooldown = step_state(child['1BB3068B']['interpolation']['spec'], cooldown,
                                  state['F273304A'], dt)['value']
            samples.append(dict(tick=tick, firing=state['59E4FF8D'][0],
                root_F273=state['F273304A'][0], root_A61C=state['A61C0C39'][0],
                child_1BB=cooldown[0]))
        sequences.append(dict(fixture=name, delta_time=dt, samples=samples,
            peak_F273=max(s['root_F273'] for s in samples),
            peak_1BB=max(s['child_1BB'] for s in samples),
            native_parent_registration_verified=False, native_inter_object_order_verified=False))
    if sequences[0]['peak_1BB'] < .99 or sequences[1]['peak_1BB'] > .02:
        raise AssertionError('Source feedback fixture distinction changed')

    native = dict(latest_executable_execution_verified=False, instantiated_source_topology_verified=False)
    if image is not None:
        from check_hud_graphics_native import IMAGE_SHA
        data = Path(image).read_bytes()
        if sha(data) != IMAGE_SHA: raise ValueError('Unverified native reference image')
        import capstone
        md = capstone.Cs(capstone.CS_ARCH_X86, capstone.CS_MODE_64)
        windows = {}
        for name,begin,end in (
            ('register_scopes',0x584040,0x58456B),
            ('register_scope_objects',0x584930,0x584A8D),
            ('propagate_committed_channel',0x5814B0,0x58170B),
            ('set_receiver_and_dirty',0x582A60,0x582B34),
            ('ascending_update_and_commit',0x585F90,0x586530),
        ):
            bytecode=data[begin:end]
            instructions='\n'.join(f'{i.address-0x140000000:08X}: {i.mnemonic} {i.op_str}'
                for i in md.disasm(bytecode,0x140000000+begin))
            target=Path(out).parent / (name + '.asm');target.write_text(instructions+'\n',encoding='utf-8')
            windows[name]=dict(begin=f'{begin:08X}',end_exclusive=f'{end:08X}',
                bytecode_sha256=sha(bytecode),disassembly=str(target.resolve()))
        native.update(reference='SK2999 original x64 compatibility reference', image_sha256=IMAGE_SHA,
            windows=windows, established=[
                '00584040 explicitly registers pairs of live object handles and namespace identities.',
                '00584930 stores reciprocal live object registration records.',
                '005814B0 traverses registered output receivers; the serialized namespace hash is not itself a receiver handle.',
                '00582A60 writes the destination channel and marks it dirty.',
                '00585F90 executes ascending active indices and commits before the next index.',
            ], missing='No executed art-region caller supplies the actual latest 80CFDDE0 / 80CFFE88 handle pairs.')

    result = dict(status='source_chain_decoded_runtime_parent_registration_unverified',
        inventory=4103414242, source_root=str(root), source_fingerprints=fingerprints,
        entities=entities, graphs=graphs, material=material_proof, native=native,
        controlled_input_sequences=sequences,
        recovered_local_order=['59E4FF8D engine value (index63)',
            'F273304A index82 reads previously stored A61C0C39; bounded linear1/1',
            'A61C0C39 index86 reads newly committed F273; saturate((F273+.05)*weapon_firing)',
            '80D23497 index3 bounded linear1/.5 of its resolved parent F273'],
        remaining=[
            'Instantiate and prove the source root-to-art and art-to-art namespace registrations.',
            'Prove inter-object scheduling/propagation timing; local index order alone is insufficient.',
            'Latest executable interpolation parity remains unverified; pinned old code uses an explicit descriptor adapter.',
            'Use the recovered boolean barrel firing lifecycle for this feedback, not an assumed shot-age scalar or one-update pulse.',
            '80CFFE7E still needs complete original PS/VS GPU admission after its live inputs are supported.',
        ], runtime_binding_ready=False, production_modified=False)
    write(out,result)
    return result


if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('root',type=Path);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--image',type=Path)
    a=p.parse_args();report=run(a.root,a.out,a.image)
    print(report['status'],[(s['fixture'],s['peak_1BB']) for s in report['controlled_input_sequences']])
