"""Prepare the exact fifteen BDCA Work4 sources, without production admission.

This deliberately writes a separate staging graph. Existing exporters/readers
are reused read-only; no current catalog, pin, Java source or effect is changed.
"""
from __future__ import annotations

import argparse
import copy
import hashlib
import json
import re
import struct
import subprocess
import sys
from pathlib import Path

import prepare_solar_grenade_field_owner as base
import solar_cpu_opcode_decoder as decoder
from prepare_thermite_continuation import timeline, emitters

ITEM = 2274196887
VERSION = '245114.26.10.13.2000.v500_live.main'
PREFIX = 'native_skills/well/bdca_source/'
TOOLS = Path(__file__).resolve().parent
JAVA = base.ROOT / 'src/main/java/com/atlanticpho/destiny2mod/client/render'
ASSETS = base.ROOT / 'src/main/resources/assets/destiny2mod'


def enc(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n').encode()


def sha(data):
    return hashlib.sha256(data).hexdigest()


def read(path):
    return json.loads(Path(path).read_text('utf-8-sig'))


def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    data = value if isinstance(value, bytes) else enc(value)
    if path.exists() and path.read_bytes() != data:
        raise FileExistsError('Preserve different staging source: ' + str(path))
    path.write_bytes(data)


def pinned(ref):
    data = base.raw(ref['path'])
    if len(data) != ref['bytes'] or sha(data) != ref['sha256']:
        raise ValueError('Changed original source: ' + ref['path'])
    return data


def taglist(path, tags):
    write(path, ('\n'.join(sorted(tags)) + '\n').encode('ascii'))


def prepare(source, out):
    report = read(source / 'report.json')
    if report['source_version'] != VERSION or len(report['work4_rows']) != 15:
        raise ValueError('Different BDCA inventory/version')
    for row in report['source_inputs'] + report['source_locks']:
        pinned(row)
    lock = source / 'well_cpu_source_lock_245114.json'
    if read(lock)['exe_version'] != VERSION:
        raise ValueError('Same-version source lock required')
    raw = source / 'raw'
    binary = (raw / '80C3BDCA.bin').read_bytes()
    nodes = base.sequence_nodes(binary)
    for node in nodes:
        if node['group'] != 'work':
            continue
        at = node['offset']
        node.update(kind=binary[at + 28], flags=f'{base.u32(binary, at+8):08X}',
                    configured_delay_range=list(struct.unpack_from('<2f', binary, at+12)),
                    configured_duration_range=list(struct.unpack_from('<2f', binary, at+20)))
    actual = {n['index']: n for n in nodes if n['group'] == 'work' and n['kind'] == 4}
    particles, materials, rows = set(), set(), []
    for work in report['work4_rows']:
        node = actual[work['work']]
        expected = [p['particle'] for p in work['particles']]
        if node['offset'] != work['source_offset'] or node['particles'] != expected or work['native_channel_gates']:
            raise ValueError('BDCA typed ownership differs: ' + str(work['work']))
        for row in work['particles']:
            declaration = pinned(row['particle_source'])
            cpu = pinned(row['cpu_source'])
            slots = {str(a): f'{base.u32(declaration, a):08X}' for a in (0, 8, 12, 20, 24)}
            if len(declaration) != 72 or slots['0'] != row['cpu'] or slots['24'] != row['material']:
                raise ValueError('Different original particle slots')
            particles.add(row['particle'])
            materials.update(value for a, value in slots.items() if a != '0' and value != 'FFFFFFFF')
            rows.append(dict(work=work['work'], particle=row['particle'], CPU=row['cpu'], slots=slots,
                             geometry=cpu[0x154], record_rows=cpu[0x14c],
                             cpu_named_channels=row['cpu_named_channels'], routes=row['routes'],
                             source_particle=row['particle_source'], source_CPU=row['cpu_source'],
                             admission='requires_real_named_port' if row['cpu_named_channels'] else 'source_graph_only'))
    if len(actual) != 15 or len(particles) != 15:
        raise ValueError('Incomplete fifteen Work4 selection')
    write(out / 'inputs.json', dict(schema=1, item=ITEM, version=VERSION,
          original_report=base.ref(source/'report.json'), activation_contract=base.ref(source/'activation_contract.json'),
          source_lock=base.ref(lock), sequence=base.ref(raw/'80C3BDCA.bin'), rows=rows,
          source_material_tags=sorted(materials), runtime_admitted=False, production_modified=False))
    write(out / 'source.json', dict(item=ITEM, format=1, phases=[dict(mc_phase='BDCA_SOURCE_START',
          wrapper='80C2F62B', sequences=[dict(sequence='80C3BDCA', source=base.ref(raw/'80C3BDCA.bin'), nodes=nodes)])]))
    timeline(out, 'source.json', ITEM)
    emitters(out, 'source.json', ITEM)
    taglist(out / 'material_tags.txt', materials)
    model_keys = {f'{struct.unpack_from("<Q", pinned(row["source_particle"]), 40)[0]:016X}'
                  for row in rows if row['geometry'] == 1}
    taglist(out / 'model_hash64.txt', model_keys)
    print('BDCA_PREPARED particles=15 materials=' + str(len(materials)), flush=True)


def command(out, name, args):
    log = out / (name + '.log')
    if log.exists():
        raise FileExistsError('Do not silently rerun a completed/failed extraction: ' + str(log))
    print('BDCA_STAGE ' + name, flush=True)
    with log.open('w', encoding='utf8') as stream:
        result = subprocess.run([str(a) for a in args], stdout=stream, stderr=subprocess.STDOUT)
    if result.returncode:
        raise RuntimeError(f'{name} failed ({result.returncode}); see {log}')


def extract(source, out, shell):
    inputs = read(out / 'inputs.json')
    lock = inputs['source_lock']['path']
    common = ['-TagList', out/'material_tags.txt', '-SourceLock', lock]
    command(out, 'extract_materials', [shell, '-NoProfile', '-File', TOOLS/'extract_solar_owned_materials.ps1',
            *common, '-OutputDirectory', out/'materials'])
    command(out, 'material_bits', [shell, '-NoProfile', '-File', TOOLS/'export_solar_material_static_bits.ps1',
            *common, '-OutputDirectory', out/'material-bits'])
    command(out, 'convert_materials', [sys.executable, '-B', TOOLS/'convert_thermite_materials.py',
            '--materials', out/'materials', '--bits', out/'material-bits', '--out', out/'converted', '--item', ITEM])
    textures, cubes = set(), set()
    for material in read(out/'materials/materials/materials.json'):
        for stage in material['stages'].values():
            for texture in stage['textures']:
                textures.add(texture['tag'])
                if texture['dimension'] == 'CUBE':
                    cubes.add(texture['tag'])
    taglist(out/'texture_tags.txt', textures)
    command(out, 'native_textures', [shell, '-NoProfile', '-File', TOOLS/'export_locked_native_texture_set.ps1',
            '-TagList', out/'texture_tags.txt', '-SourceLock', lock, '-OutputDirectory', out/'native-textures'])
    native = read(out/'native-textures/receipt.json')
    if native['failures'] or native['source_version'] != VERSION:
        raise ValueError('Incomplete same-version native textures')
    cube_args = [arg for tag in sorted(cubes) for arg in ('--cube-tag', tag)]
    command(out, 'texture_upload', [sys.executable, '-B', TOOLS/'prepare_solar_native_texture_upload.py',
            '--source', out/'native-textures/receipt.json', '--out', out/'texture-upload', '--item', ITEM, *cube_args])
    extract_models(source, out, shell)


def extract_models(source, out, shell):
    inputs=read(out/'inputs.json');lock=inputs['source_lock']['path']
    # Original geometry1 identity is particle72+40 Hash64 -> typed container,
    # then its sole original model-array row. Resolve from the current locked
    # Tiger map, not the historical index or a particle-name/model table.
    models = set()
    if any(row['geometry'] == 1 for row in inputs['rows']):
        if not (out/'model-containers/receipt.json').exists():
            command(out, 'model_containers', [shell, '-NoProfile', '-File', TOOLS/'extract_well_bdca_model_containers.ps1',
                    '-TagList', out/'model_hash64.txt', '-SourceLock', lock, '-OutputDirectory', out/'model-containers'])
        model_receipt=read(out/'model-containers/receipt.json')
        if model_receipt['source_version']!=VERSION or model_receipt['source_lock_sha256']!=inputs['source_lock']['sha256'] or not model_receipt['before_after_frozen']:
            raise ValueError('Different geometry1 model-resolution provenance')
        resolved = read(out/'model-containers/resolved64.json')
        records=read(out/'model-containers/extra_tags.json')
        extracted = {row['hash']:row for row in (records if isinstance(records,list) else [records])}
        links = []
        for row in resolved:
            tag = row['target']; metadata = extracted[tag]
            if metadata['class'] != '80806929' or metadata['status']!='extracted':
                raise ValueError('Different actual geometry1 container type')
            path = out/'model-containers/raw'/(tag+'.bin'); binary=path.read_bytes()
            elements=base.array(binary,16,4)
            if len(elements)!=1:
                raise ValueError('Multiple original geometry1 models require an explicit source contract')
            model=f'{base.u32(binary,elements[0]):08X}';models.add(model)
            links.append(dict(hash64=row['hash64'],container=tag,source=base.ref(path),model=model,
                              model_array_offset=elements[0],container_schema='80806929'))
        write(out/'model-links.json',links)
        taglist(out/'model_tags.txt', models)
        command(out, 'model_buffers', [shell, '-NoProfile', '-File', TOOLS/'export_solar_grenade_complete_model_buffers.ps1',
                '-ModelTagList', out/'model_tags.txt', '-SourceLock', lock, '-OutputDirectory', out/'model-buffers'])


def known_sources():
    known = {k: {} for k in ('CPU', 'particles', 'stages', 'textures', 'models', 'model_buffers')}
    owners = {}
    loader = (JAVA/'NativeSolarSourceAssets.java').read_text('utf8')
    for pin in sorted(JAVA.glob('*SourceAssetPins.java')):
        if pin.stem=='NativeWellBdcaSourceAssetPins' or pin.stem not in loader:
            continue
        text = pin.read_text('utf8')
        match = re.search(r'CATALOG\s*=\s*"destiny2mod:([^"]+)"', text)
        if not match:
            continue
        path = ASSETS/match[1]
        data = path.read_bytes()
        digest = re.search(r'SHA256\s*=\s*"([0-9a-f]{64})"', text).group(1)
        if sha(data) != digest:
            raise ValueError('Active source catalog is not its pinned bytes: ' + pin.stem)
        catalog = json.loads(data)
        for kind in known:
            values = catalog.get(kind, {})
            pairs = ((r['tag'], r) for r in values) if kind == 'particles' else (
                (((r['material'], r['stage']), r) for r in values) if kind == 'stages' else values.items())
            for tag, row in pairs:
                if tag in known[kind] and known[kind][tag] != row:
                    # Existing special shared-stage catalogs can name the same
                    # original material. The actual resource reader is still
                    # the authority when the staged graph is appended.
                    continue
                known[kind][tag] = row
                owners[kind, tag] = (pin.stem, digest)
    return known, owners


def stage(source, out, publication=None, install=False):
    destination=publication or out
    inputs = read(out/'inputs.json')
    known, owners = known_sources()
    files, dependencies, sharing = {}, {}, []
    def store(name, value):
        name = name.lower()
        data = value if isinstance(value, bytes) else enc(value)
        if name in files and files[name] != data:
            raise ValueError('Different duplicate staging resource')
        files[name] = data
        return dict(resource='destiny2mod:'+PREFIX+name, bytes=len(data), sha256=sha(data))
    def shared(kind, tag):
        if tag not in known[kind]:
            return None
        owner, digest = owners[kind, tag]
        dependencies[owner] = digest
        sharing.append(dict(kind=kind, tag=list(tag) if isinstance(tag, tuple) else tag, owner=owner, catalog_sha256=digest))
        return known[kind][tag]
    catalog = dict(item=ITEM, format=1, family='well_BDCA_fifteen_original_Work4_staging',
        stages=[], CPU={}, particles=[], parameters={}, textures={}, models={}, model_buffers={},
        skeletons={}, scene={}, source_only=True, runtime_admitted=install,
        whole_skill_test_allowed=False, dependencies=dependencies)
    for row in inputs['rows']:
        tag = row['particle']; data = pinned(row['source_particle']); old = shared('particles', tag)
        if old:
            if old['source']['sha256'] != sha(data) or old['slots'] != row['slots']:
                raise ValueError('Different shared original particle: '+tag)
        else:
            catalog['particles'].append(dict(tag=tag, source=store('particle/'+tag+'.bin', data), slots=row['slots']))
        tag = row['CPU']; data = pinned(row['source_CPU']); old = shared('CPU', tag)
        if old:
            if old['source']['sha256'] != sha(data):
                raise ValueError('Different shared original CPU: '+tag)
        elif tag not in catalog['CPU']:
            catalog['CPU'][tag] = dict(source=store('cpu/'+tag+'.bin', data), AST=store('cpu/'+tag+'.json', decoder.decode(data)))
    converted = read(out/'converted/stages.json')
    if converted['errors'] or converted['converted'] != converted['stage_count']:
        raise ValueError('Incomplete original shader conversion')
    required = set()
    for row in converted['rows']:
        tag = (row['material'], row['stage']); old = shared('stages', tag)
        required.update(t['tag'] for t in row['material_stage']['textures'])
        if old:
            signature = lambda s: [{k:t.get(k) for k in ('slot','tag','srgb','dimension','width','height')} for t in s['textures']]
            fields = ('samplers','buffer_slot','bytecode','tile_inputs','shader')
            def bits(stage, field, decoded):
                if field in stage:
                    return stage[field]
                if stage.get(decoded)==[]:
                    return []  # A truly empty old source field has no bits to lose.
                raise ValueError('Old shared nonempty field lacks exact static bits: '+str(tag)+' '+field)
            if (old['source_DXBC']['sha256'] != row['source_DXBC']['sha256'] or old['TFX'] != row['TFX']
                or signature(old['material_stage']) != signature(row['material_stage'])
                or any(bits(old['material_stage'],field,decoded)!=bits(row['material_stage'],field,decoded)
                       for field,decoded in (('cbuffer_u32','cbuffer'),('tfx_constants_u32','tfx_constants')))
                or any(old['material_stage'].get(k) != row['material_stage'].get(k) for k in fields)):
                raise ValueError('Different shared source stage inputs: '+str(tag))
        else:
            catalog['stages'].append(dict(material=row['material'], stage=row['stage'],
                material_stage=row['material_stage'], TFX=row['TFX'], ABI=row['ABI'],
                original_metadata=row['original_metadata'], source_DXBC=row['source_DXBC'],
                body_sha256=row['translated_body']['sha256'], exact_material_bits_present=True,
                wrapper=store('shader/'+row['material']+'_'+row['stage']+'.glsl', pinned(row['wrapper']))))
    for row in read(out/'texture-upload/report.json')['rows']:
        row = copy.deepcopy(row); tag = row['tag']; old = shared('textures', tag)
        if old:
            if old['upload_payload']['sha256'] != row['upload_payload']['sha256']:
                raise ValueError('Different shared full native texture: '+tag)
        else:
            row['upload_payload'] = store('texture/'+tag+'.bin', pinned(row['upload_payload']))
            catalog['textures'][tag] = row
    if required - set(known['textures']) - set(catalog['textures']):
        raise ValueError('Missing exact texture payload')
    models = {}
    exported = read(out/'model-buffers/complete_model_buffers.json') if (out/'model-buffers').exists() else {'models':[], 'buffers':[]}
    for model in exported['models']:
        model = copy.deepcopy(model); tag = model['model']; data = Path(model['original_model']).read_bytes()
        if sha(data) != model['model_sha256']:
            raise ValueError('Changed original model')
        old = shared('models', tag)
        if old:
            original = read(ASSETS/old['resource'].split(':',1)[1])
            if original['model_sha256'] != sha(data):
                raise ValueError('Different shared original model')
        else:
            model.update(source=store('model/'+tag+'_source.bin', data),
                source_model_scale=list(struct.unpack_from('<4f',data,80)),
                source_model_translation=list(struct.unpack_from('<4f',data,96)),
                source_UV_transform=list(struct.unpack_from('<4f',data,112)))
            catalog['models'][tag] = store('model/'+tag+'.json',model)
        for row in inputs['rows']:
            if row['geometry'] == 1:
                models[row['particle']] = tag
    for row in exported['buffers']:
        tag=row['tag']; header=Path(row['header']).read_bytes(); payload=Path(row['payload']).read_bytes()
        if sha(header)!=row['header_sha256'] or sha(payload)!=row['payload_sha256']:
            raise ValueError('Changed original model buffer')
        old=shared('model_buffers',tag)
        if old:
            if old['payload']['sha256']!=sha(payload) or old['header']['sha256']!=sha(header):
                raise ValueError('Different shared model buffer')
        else:
            catalog['model_buffers'][tag]=dict(stride=row['stride'] or 0,
                header=store('buffer/'+tag+'_header.bin',header),payload=store('buffer/'+tag+'_payload.bin',payload))
    raw=(source/'raw/80C3BDCA.bin').read_bytes(); runtime=base.resource(raw,16)[1]; definition=base.resource(raw,24)[1]; cache=runtime+0x260
    routes=dict(sequence='80C3BDCA', groups=[dict(offset=a,fields=list(struct.unpack_from('<4BH',raw,a))) for a in base.array(raw,definition+0x230,6)],
        routes=[dict(offset=a,kind=raw[a],start=raw[a+1],count=raw[a+2],flags=struct.unpack_from('<H',raw,a+4)[0],name=f'{base.u32(raw,a+8):08X}',actor=raw[a+12]) for a in base.array(raw,definition+0x240,16)],
        poses=[list(struct.unpack_from('<8I',raw,a)) for a in base.array(raw,cache+0x30,32)],
        flags=[struct.unpack_from('<H',raw,a)[0] for a in base.array(raw,cache+0x40,2)],
        external=[list(struct.unpack_from('<8I',raw,a)) for a in base.array(raw,cache+0x20,32)])
    contract=read(source/'activation_contract.json')
    original_timeline=read(out/'native_timeline_v2.json')
    selected_timeline=copy.deepcopy(original_timeline)
    # Original order, delays and clocks remain unchanged. Select only this
    # particle subtree; actor action108's separately gated root is not guessed.
    selected={0:[('g',1)],1:[('g',2),('g',4),('g',5),('g',8)],2:[('g',3),('w',1)],3:[('w',0)],
              4:[('w',i) for i in (2,3,4,5,6)],6:[('w',i) for i in (7,8,9)],7:[('w',i) for i in (10,11,12,13,14,15,16,18)]}
    for index,children in selected.items():
        selected_timeline['sequences'][0]['groups'][index]['children']=[(i<<16)|(1 if kind=='w' else 0) for kind,i in children]
    wait=selected_timeline['sequences'][0]['works'][19]
    if wait['kind']!=0 or wait['flags']!='00000004' or wait['configured_delay_range']!=[struct.unpack('<f',struct.pack('<f',.15))[0]]*2:
        raise ValueError('Original BDCA serial Work19 wait differs')
    auxiliary=read(ASSETS/PREFIX/'parameter/auxiliary.json')
    if auxiliary['source_sequence_sha256']!=sha(raw) or {(w['work'],w['kind']) for w in auxiliary['works']}!={(1,23),(7,23),(8,23),(10,23),(11,23),(12,33)}:
        raise ValueError('Keep the six original Well screen/light sources; do not regenerate a particle-only graph')
    body=read(ASSETS/PREFIX/'parameter/body_overlays.json')
    if body['sequence']!='80C3BDCA' or {w['work'] for w in body['works']}!={0,4}:
        raise ValueError('Keep both original Well body works; do not regenerate a particle-only graph')
    current=read(ASSETS/PREFIX/'catalog.json')
    for stage in current['stages']:
        if stage['material'] not in ('80A5A89E','80C2F5F1'):continue
        if any(s['material']==stage['material'] and s['stage']==stage['stage'] for s in catalog['stages']):continue
        row=copy.deepcopy(stage);ref=row['wrapper'];payload=(ASSETS/ref['resource'].split(':',1)[1]).read_bytes()
        if sha(payload)!=ref['sha256']:raise ValueError('Changed original Well body shader')
        row['wrapper']=store('shader/'+row['material']+'_'+row['stage']+'.glsl',payload);catalog['stages'].append(row)
    catalog['dependencies']['NativeBurningMaulSourceAssetPins']=current['dependencies']['NativeBurningMaulSourceAssetPins']
    admission=dict(source_start=contract, selected_work4=[r['work'] for r in inputs['rows']],selected_work23=[1,7,8,10,11],selected_work33=[12],
        particle_subtree_root_children={str(k):v for k,v in selected.items()},
        clock_adapter='Actual paid START acceptedStart/publication; NativeSkillClientClock continuous receipt ordinal. No action108 absolute-zero equivalence claim.',
        field_start_replaced_particles=[r['particle'] for r in inputs['rows']],
        serial_wait=dict(group=9,work=19,delay_seconds=wait['configured_delay_range'][0],next_group=10),
        unresolved={'3557489A':'Work6 CPU original named input; requires its real provider',
          'TP_action108_absolute_clock':'Action108 is separately channel0/channel2 gated; original zero offset to actual MC action is unproved',
          'continuous6492':'Separate actor request provider remains unresolved; BDCA is initial, with no invented continuous loop'},
        staging_only=not install, production_installed=install, GPU_executed=False, visual_acceptance=False)
    sockets=dict(component='80C3ACBF',requirement=contract['actual_bones']['requirement'],
        rows=[contract['actual_bones'][name] for name in ('chest','right_hand')],
        MC_adapter=contract['actual_bones']['MC_adapter'])
    for name,value in (('timeline',original_timeline),('particles_timeline',selected_timeline),('emitters',read(out/'native_emitters.json')),
            ('routes',dict(sequences=[routes])),('geometry',dict(particle_models=models)),('sockets',sockets),('admission',admission),('auxiliary',auxiliary),('body_overlays',body)):
        catalog['parameters']['well_bdca_'+name]=store('parameter/'+name+'.json',value)
    digest=sha(enc(catalog));store('catalog.json',catalog)
    for name,data in files.items():
        write(destination/'resources/assets/destiny2mod'/PREFIX/name,data)
        if install:
            target=ASSETS/PREFIX/name;target.parent.mkdir(parents=True,exist_ok=True);target.write_bytes(data)
    if install:
        pin='package com.atlanticpho.destiny2mod.client.render;\n/** Original BDCA Work4 graph; paid START is an explicit MC clock adapter. */\nfinal class NativeWellBdcaSourceAssetPins {\n static final String CATALOG="destiny2mod:'+PREFIX+'catalog.json";\n static final String SHA256="'+digest+'";\n static final boolean RUNTIME_ADMITTED=true;\n private NativeWellBdcaSourceAssetPins(){}\n}\n'
        write(destination/'NativeWellBdcaSourceAssetPins.java',pin.encode());(JAVA/'NativeWellBdcaSourceAssetPins.java').write_text(pin,'utf8')
    write(destination/'sharing.json',sharing)
    write(destination/'receipt.json',dict(schema=1,item=ITEM,catalog_sha256=digest,resource_prefix=PREFIX,
        files=len(files),new_CPU=len(catalog['CPU']),new_particles=len(catalog['particles']),
        new_stages=len(catalog['stages']),new_textures=len(catalog['textures']),new_models=len(catalog['models']),
        dependencies=dependencies,inputs=base.ref(out/'inputs.json'),tool=base.ref(__file__),
        source_graph_prepared=True,runtime_admitted=install,production_modified=install,MC_run=False,GL_run=False,visual_acceptance=False))
    print('BDCA_GRAPH_STAGED '+json.dumps(read(destination/'receipt.json')),flush=True)


if __name__ == '__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('action',choices=('prepare','extract','models','stage'))
    parser.add_argument('--source',type=Path,required=True)
    parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--shell',default='pwsh')
    parser.add_argument('--publication',type=Path)
    parser.add_argument('--install',action='store_true')
    args=parser.parse_args()
    args.out.mkdir(parents=True,exist_ok=True)
    {'prepare':prepare,'extract':lambda s,o:extract(s,o,args.shell),
     'models':lambda s,o:extract_models(s,o,args.shell),
     'stage':lambda s,o:stage(s,o,args.publication,args.install)}[args.action](args.source,args.out)
