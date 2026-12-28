"""Publish Golden's own common activation particle subtree.

The two paid variants own C38C62/C38C69. Their groups 3..13 have identical
particle works and clocks. Retain their complete source definitions and the
serial wait. Explicit owned additions retain original CPU programs and the
current Hash64 model binding; shared bytes keep their hash-checked owner.
Missing closures and inputs stay explicit.
"""
from __future__ import annotations
import argparse, copy, hashlib, json, re, struct, sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
sys.path[:0] = [str(ROOT/'tools/weapon_pipeline'), str(Path(__file__).parent)]
from source_fire_effects import sequence_nodes
from trace_player import resource, array
from prepare_thermite_continuation import timeline, emitters
from source_auxiliary_records import snapshot as auxiliary_snapshot

PREFIX = 'native_skills/hunter_golden/activation_source/'
ASSETS = ROOT/'src/main/resources/assets/destiny2mod'
JAVA = ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render'


def enc(value):
    return (json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False)+'\n').encode()


def sha(data):
    return hashlib.sha256(data).hexdigest()


def publish(source, out, current_raw, auxiliary_source, auxiliary_inputs, additional_raw, closure_raw, model_map, model_buffers,
            owned_materials=None, owned_cpu_raw=None, extra_input_raw=()):
    out.mkdir(parents=True, exist_ok=True)
    catalogs = []
    loader = (JAVA/'NativeSolarSourceAssets.java').read_text('utf-8')
    for pin in sorted(JAVA.glob('*Pins.java')):
        text = pin.read_text('utf-8')
        if pin.stem not in loader or re.search(r'RUNTIME_ADMITTED\s*=\s*false', text) or pin.stem == 'NativeHunterGoldenActivationSourceAssetPins':
            continue
        loc = re.search(r'CATALOG\s*=\s*"destiny2mod:([^"\n]+)"', text)
        digest = re.search(r'(?:CATALOG_)?SHA256\s*=\s*"([0-9a-f]{64})"', text)
        if not loc or not digest:
            continue
        payload = (ASSETS/loc[1]).read_bytes()
        if sha(payload) != digest[1]:
            raise ValueError('Changed loaded original catalog: '+pin.stem)
        catalogs.append((pin.stem, json.loads(payload), dict(resource='destiny2mod:'+loc[1], bytes=len(payload), sha256=sha(payload))))
    known = {}
    known_cpu = {}
    for owner, catalog, ref in catalogs:
        for tag, row in catalog.get('CPU', {}).items():
            known_cpu.setdefault(tag, row)
        for row in catalog.get('particles', []):
            old = known.setdefault(row['tag'], (owner, row, ref))
            if old[1]['source']['sha256'] != row['source']['sha256']:
                raise ValueError('Ambiguous source particle '+row['tag'])
    phases = []
    sources = {}
    for tag in ('80C38C62', '80C38C69'):
        path = source/(tag+'.bin')
        raw = path.read_bytes()
        nodes = sequence_nodes(raw)
        for node in nodes:
            if node['group'] == 'work':
                at = node['offset']
                node.update(kind=raw[at+28], flags=f'{struct.unpack_from("<I",raw,at+8)[0]:08X}',
                            configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)),
                            configured_duration_range=list(struct.unpack_from('<2f',raw,at+20)))
        phases.append(dict(mc_phase='ACTIVATION', sequences=[dict(sequence=tag, source=dict(path=str(path), bytes=len(raw), sha256=sha(raw)), nodes=nodes)]))
        sources[tag] = raw
    (out/'source.json').write_bytes(enc(dict(phases=phases)))
    # Existing typed readers preserve the original group predicates and clocks.
    timeline(out, 'source.json', 375052468)
    emitters(out, 'source.json', 375052468)
    complete = json.loads((out/'native_timeline_v2.json').read_bytes())
    full_emitters = json.loads((out/'native_emitters.json').read_bytes())
    selected, admitted, missing, routes, dependencies, auxiliary = [], [], [], [], {}, []
    known_parameters, known_stages, known_textures = {}, {}, {}
    for owner, catalog, ref in catalogs:
        for tag, row in catalog.get('parameters', {}).items():
            known_parameters.setdefault(tag, (owner, row, ref))
        for row in catalog.get('stages', []):
            known_stages.setdefault((row['material'], row['stage']), (owner, row, ref))
        for tag, row in catalog.get('textures', {}).items():
            known_textures.setdefault(tag, (owner, row, ref))
    def require_shared(table, key):
        if key not in table:
            raise ValueError('Missing original activation resource closure: '+str(key))
        owner, row, ref = table[key]
        if owner != 'NativeHunterGoldenActivationSourceAssetPins':
            dependencies[owner] = ref['sha256']
        return row
    def require_parameter(tag):
        row = require_shared(known_parameters, tag)
        payload = (ASSETS/row['resource'].split(':',1)[1]).read_bytes()
        if sha(payload) != row['sha256']:
            raise ValueError('Changed shared auxiliary parameter '+tag)
        definition = json.loads(payload)
        originals=[root/(tag+'.bin') for root in (auxiliary_inputs,*extra_input_raw) if (root/(tag+'.bin')).is_file()]
        if not originals or len({sha(path.read_bytes()) for path in originals})!=1:
            raise ValueError('Missing/ambiguous exact Golden parameter '+tag)
        original = originals[0]
        if sha(original.read_bytes()) != definition['source']['sha256']:
            raise ValueError('Current original auxiliary parameter differs '+tag)
        return definition
    def channel_keys(value):
        if isinstance(value,dict):
            if value.get('op')=='channel':
                yield value['key']
            for child in value.values():
                yield from channel_keys(child)
        elif isinstance(value,list):
            for child in value:
                yield from channel_keys(child)
    # Every admitted omitted Work uses its own current VS/PS. Their
    # original texture payloads are already loaded; do not duplicate PNG/mips.
    own_stages=[]
    if owned_materials is None:
        previous=ASSETS/PREFIX/'catalog.json'
        if previous.exists() and any(r['tag']=='80C38BC5' for r in json.loads(previous.read_bytes()).get('particles',[])):
            raise ValueError('Retain the current Golden closure with explicit --owned-materials and --owned-cpu-raw')
    else:
        converted=json.loads((owned_materials/'stages.json').read_bytes())
        expected={(tag,stage) for tag in ('80C38BC3','80C38BDB','80C38BB6','80A5BE4F',
                  '80C38BE8','80C38BEE','80C38BFD','80C38C05','80C38C10','80C38C19','80C38C20','80C3469D')
                  for stage in ('Vertex','Pixel')}
        if converted['errors'] or {(r['material'],r['stage']) for r in converted['rows']}!=expected:
            raise ValueError('Golden original complete admitted raster closure differs')
        for row in converted['rows']:
            if not row['converted'] or sha(Path(row['source_DXBC']['path']).read_bytes())!=row['source_DXBC']['sha256']:
                raise ValueError('Golden original material input differs')
            for texture in row['material_stage'].get('textures',[]):
                old=require_shared(known_textures,texture['tag'])
                current=texture['native_mips']
                if current['source_sha256']!=old['upload_payload']['sha256'] or current['native_mip_count']!=old['original_mip_count']:
                    raise ValueError('Golden current original texture payload/mip chain differs '+texture['tag'])
            own_stages.append(row)
            known_stages[(row['material'],row['stage'])]=('NativeHunterGoldenActivationSourceAssetPins',row,None)
    # Each addition names its own original particle/CPU/raster. Shared bytes
    # retain their real owner; shader similarity never selects a substitute.
    from solar_cpu_opcode_decoder import decode
    owned, new_cpu = {}, {}
    specs = [(7,'80C38BDE','80C38BDD','80C347BE',0,[2]),
             (27,'80C38C29','80C38C26','80C3483C',0,[4,5,3]),
             (34,'80C347FB','80C347F8','80C346C6',1,[1]),
             (37,'80C34809','80C34808','80C346CD',0,[1])]
    if own_stages:
        specs += [(4,'80C38BD0','80C38BC6','80C3469D',3,[2,3]),
                  (3,'80C38BC5','80C38BC0','80C38BC3',0,[2,3]),
                  (5,'80C38BDC','80C38BD3','80C38BDB',0,[2]),
                  (2,'80C38BBF','80C38BB5','80C38BB6',2,[2,3]),
                  (10,'80C38BE2','80C38BDF','80A5BE4F',0,[2,3]),
                  (13,'80C38BEA','80C38BE5','80C38BE8',0,[2,1]),
                  (14,'80C38BFA','80C38BE5','80C38BEE',0,[2,1]),
                  (15,'80C38C02','80C38BE5','80C38BFD',0,[2,1]),
                  (16,'80C38C08','80C38BE5','80C38C05',0,[2,1]),
                  (17,'80C38C12','80C38C0F','80C38C10',0,[2,3]),
                  (18,'80C38C1A','80C38C14','80C38C19',0,[2,1]),
                  (19,'80C38C21','80C38C1B','80C38C20',0,[2,1])]
    for index, tag, cpu, raster, mode, selectors in specs:
        payload = (additional_raw/(tag+'.bin')).read_bytes()
        if len(payload)!=72 or struct.unpack_from('<I',payload,0)[0]!=int(cpu,16) or struct.unpack_from('<I',payload,24)[0]!=int(raster,16):
            raise ValueError('Original Golden declaration changed '+tag)
        slots={str(o):f'{struct.unpack_from("<I",payload,o)[0]:08X}' for o in (0,4,8,12,20,24)}
        cpu_path=closure_raw/(cpu+'.bin')
        if not cpu_path.exists():cpu_path=additional_raw/(cpu+'.bin')
        if not cpu_path.exists() and owned_cpu_raw is not None:cpu_path=owned_cpu_raw/(cpu+'.bin')
        cpu_payload=cpu_path.read_bytes()
        cpu_owner=next((r for r in catalogs if cpu in r[1].get('CPU',{})),None)
        if cpu_owner:
            cpu_row=cpu_owner[1]['CPU'][cpu]
            if sha(cpu_payload)!=cpu_row['source']['sha256'] or cpu_payload!=(ASSETS/cpu_row['source']['resource'].split(':',1)[1]).read_bytes():
                raise ValueError('Current CPU differs from actual loaded bytes '+cpu)
            ast=json.loads((ASSETS/cpu_row['AST']['resource'].split(':',1)[1]).read_bytes())
            dependencies[cpu_owner[0]]=cpu_owner[2]['sha256']
        else:
            ast=decode(cpu_payload)
            if ast['source_sha256']!=sha(cpu_payload):raise ValueError('Original CPU decoder input differs')
            new_cpu[cpu]=(cpu_payload,enc(ast))
        required=sorted(set(channel_keys(ast['stages'])))
        if cpu_payload[0x154]!=mode or required!=(['5C6FEDF6'] if index==4 else []) or ast['stages'][5]:
            raise ValueError('New original geometry/channel/stage5 consumer required '+tag)
        gpu=bool(struct.unpack_from('<I',cpu_payload,0x44)[0]&0x10)
        if gpu!=(index==27):raise ValueError('Changed original CPU/GPU birth choice '+tag)
        materials=[(raster,'Vertex'),(raster,'Pixel')]
        for offset in (8,12,20):
            if slots[str(offset)]!='FFFFFFFF':materials.append((slots[str(offset)],'Compute'))
        for material_tag,stage in materials:
            material=require_shared(known_stages,(material_tag,stage))
            for texture in material.get('material_stage',{}).get('textures',[]):require_shared(known_textures,texture['tag'])
        source_ref=dict(resource='destiny2mod:'+PREFIX+'particle/'+tag.lower()+'.bin',bytes=72,sha256=sha(payload))
        owned[tag]=dict(index=index,payload=payload,definition=dict(tag=tag,source=source_ref,slots=slots),
                        admission=dict(particle=tag,source=source_ref,original_CPU=cpu,original_raster=raster,geometry_mode=mode,original_selectors=selectors,
                                       GPU_birth=gpu,required_named_channels=required,current_particle_and_CPU_bytes_verified=True))
    # Work34's own Hash64 names this exact typed container. Verify the current
    # Hash64 map, container row, model header AND actual buffers before sharing
    # the already loaded original model. No sphere/model selected by appearance.
    resolution=json.loads((model_map/'resolved64.json').read_bytes())
    if resolution!=[dict(hash64='F374B8F83FF50000',target='80D8A367')]:raise ValueError('Current Golden model Hash64 changed')
    container=(model_map/'raw/80D8A367.bin').read_bytes(); rows=array(container,16,4)
    if len(rows)!=1 or struct.unpack_from('<I',container,rows[0])[0]!=0x80D8A366:raise ValueError('Original Golden container model row changed')
    if struct.unpack_from('<Q',owned['80C347FB']['payload'],40)[0]!=0xF374B8F83FF50000:raise ValueError('Original Work34 model reference changed')
    export=json.loads((model_buffers/'complete_model_buffers.json').read_bytes())
    if [r['model'] for r in export['models']]!=['80D8A366']:raise ValueError('Unexpected original Golden model export')
    model_owner=next((r for r in catalogs if '80D8A366' in r[1].get('models',{})),None)
    if model_owner is None:raise ValueError('Original Golden model owner is not loaded')
    model_ref=model_owner[1]['models']['80D8A366'];model=json.loads((ASSETS/model_ref['resource'].split(':',1)[1]).read_bytes())
    current_model=(closure_raw/'80D8A366.bin').read_bytes();exported=export['models'][0]
    if sha(current_model)!=model['source']['sha256'] or sha(current_model)!=exported['model_sha256'] or model['meshes']!=exported['meshes']:
        raise ValueError('Current Golden model differs from loaded original')
    dependencies[model_owner[0]]=model_owner[2]['sha256']
    for row in export['buffers']:
        buffer_ref=model_owner[1].get('model_buffers',{}).get(row['tag'])
        if buffer_ref is None:raise ValueError('Original model owner has no buffer '+row['tag'])
        if (buffer_ref['stride'] or 0)!=(row['stride'] or 0):raise ValueError('Current original model stride differs')
        for part in ('header','payload'):
            if row[part+'_sha256']!=buffer_ref[part]['sha256'] or Path(row[part]).read_bytes()!=(ASSETS/buffer_ref[part]['resource'].split(':',1)[1]).read_bytes():
                raise ValueError('Current original Golden model buffer differs '+row['tag'])
    mesh=model['meshes'][0];part=mesh['parts'][0]
    if part['primitive_type']!=3 or part['index_offset']!=0 or next(r for r in export['buffers'] if r['tag']==next(b['tag'] for b in mesh['buffers'] if b['role']=='vertex0'))['stride']!=32:
        raise ValueError('Original Golden geometry1 needs another model transport')
    geometry=dict(particle_models={'80C347FB':'80D8A366'},source_mesh_bindings=[dict(particle='80C347FB',CPU='80C347F8',geometry_mode=1,
        hash64_offset=40,hash64='F374B8F83FF50000',container='80D8A367',container_sha256=sha(container),container_model_row=rows[0],
        model='80D8A366',model_source_sha256=sha(current_model),model_owner=model_owner[0],selected_mesh=0,selected_part=0,
        primitive_type=3,index_count=part['index_count'],current_original_model_and_buffers_verified=True)])
    common_work_bytes = {}
    common_group_clocks = None
    common_routes = None
    for seq in complete['sequences']:
        tag = seq['sequence']; raw = sources[tag]
        # Keep group 0/1 as their real ancestors; the original startup subtree
        # is group3, including the serial group10 -> wait28 -> group12.
        group_ids = {0, 1, *range(3, 14)}
        works = [w for w in seq['works'] if w['parent'] in group_ids and (w['kind'] in (4,23,33,39) or w['index'] == 28)]
        work_ids = {w['index'] for w in works}
        groups = copy.deepcopy([g for g in seq['groups'] if g['index'] in group_ids])
        for group in groups:
            group['children'] = [p for p in group['children'] if (p&0xffff == 0 and p>>16 in group_ids) or (p&0xffff == 1 and p>>16 in work_ids)]
            if group['start_predicate'] or group['finish_predicate'] or group['channel_gate']:
                raise ValueError('Activation subtree has an unclosed predicate')
        clock_signature = [{k: g[k] for k in ('index','parent','kind','flags','parent_packed','delay_range','duration_range','repeat_count','repeat_forever','children')} for g in groups]
        if common_group_clocks is None:
            common_group_clocks = clock_signature
        elif common_group_clocks != clock_signature:
            raise ValueError('Golden variants no longer share activation group clocks/order')
        # Interpreter indices are original dense ordinals. Keep every original
        # definition; select the subtree by its ancestors' actual child lists,
        # never by compacting/re-numbering Work or group identities.
        candidate = copy.deepcopy(seq)
        chosen_groups = {g['index']: g for g in groups}
        for group in candidate['groups']:
            if group['index'] in chosen_groups:
                group['children'] = chosen_groups[group['index']]['children']
        selected.append(candidate)
        for work in works:
            if work['kind'] in (23,33,39):
                kind, at = work['kind'], work['offset']
                resource_at = at+(0x28 if kind == 23 else 0x24)
                resource_tag = f'{struct.unpack_from("<I",raw,resource_at)[0]:08X}'
                blob = (auxiliary_source/(resource_tag+'.bin')).read_bytes()
                row = dict(sequence=tag,work=work['index'],kind=kind,offset=at,tag=resource_tag,
                    **auxiliary_snapshot(raw,at,work['runtime']['offset'],kind,tag,work['index']),original_resource=blob.hex())
                if kind in (23,33):
                    curves = []
                    for relative in ((0x30,0x78,0xc0) if kind == 23 else (0x58,0xa0,0xe8)):
                        curve = at+relative
                        code = bytes(raw[p] for p in array(raw,curve,1))
                        constants = [raw[p:p+16] for p in array(raw,curve+16,16)]
                        if code != bytes.fromhex('42004c00') or constants != [struct.pack('<4I',*[0x3f800000]*4)] or array(raw,curve+48,4):
                            raise ValueError('Activation light/screen needs its actual envelope consumer')
                        curves.append(dict(relative_offset=relative,source_raw72=raw[curve:curve+72].hex(),value_bits='3F800000'))
                    if kind == 33 and any(raw[at+p:at+p+4] != bytes(4) for p in (0x98,0xe0)):
                        raise ValueError('Activation light needs its actual source fade consumer')
                    row['owned_constant_envelopes'] = curves
                parameter_tags = []
                if kind == 33:
                    for offset, stages in ((0xd0,('Vertex','Pixel')),(0xe0,('Compute',))):
                        material = f'{struct.unpack_from("<I",blob,offset)[0]:08X}'
                        for stage in stages: require_shared(known_stages,(material,stage))
                    parameter_tags = [f'{struct.unpack_from("<I",blob,o)[0]:08X}' for o in (0xe8,0xec)]
                    row['route'] = struct.unpack_from('<I',raw,at+0x28)[0]
                elif kind == 23:
                    for o in (0x2c,0x30):
                        texture = f'{struct.unpack_from("<I",blob,o)[0]:08X}'
                        if texture != 'FFFFFFFF': require_shared(known_textures,texture)
                    parameter_tags = [f'{struct.unpack_from("<I",blob,o)[0]:08X}' for o in (0x40,0x44)]
                    row['route'] = struct.unpack_from('<I',raw,at+0x24)[0]
                else:
                    row['main_parameters'] = f'{struct.unpack_from("<I",blob,0x18)[0]:08X}'
                    row['elements'] = [dict(material=f'{m:08X}',parameters=f'{p:08X}',flags=f) for p_at in array(blob,0x20,12) for m,p,f in [struct.unpack_from('<3I',blob,p_at)]]
                    for element in row['elements']:
                        for stage in ('Vertex','Pixel'):require_shared(known_stages,(element['material'],stage))
                    parameter_tags = [row['main_parameters']]+[r['parameters'] for r in row['elements']]
                    row['route'] = struct.unpack_from('<I',raw,at+0x28)[0]
                row['verified_original_parameters'] = {p:require_parameter(p)['source']['sha256'] for p in parameter_tags}
                if tag == '80C38C69':
                    first = next(r for r in auxiliary if r['sequence']=='80C38C62' and r['work']==work['index'])
                    for field in ('kind','tag','original_work','original_runtime','original_resource','route'):
                        if row[field] != first[field]:raise ValueError('Golden auxiliary common source differs: '+field)
                auxiliary.append(row)
                continue
            if work['kind'] != 4:
                continue
            emitter = next(e for e in full_emitters['works'] if e['sequence'] == tag and e['work_index'] == work['index'])
            # The common Works have the exact same source payload, including
            # original delays/durations/routes. Offsets/backlinks are not values.
            signature = (work['index'], work['parent'], work['configured_delay_range'], work['configured_duration_range'],
                         [(p['particle'], p['selectors'], p['dynamic_index']) for p in emitter['particles']])
            if tag == '80C38C62':
                common_work_bytes[work['index']] = signature
            elif common_work_bytes.get(work['index']) != signature:
                raise ValueError('Golden variants no longer share exact activation Works')
            absent = [p['particle'] for p in emitter['particles'] if p['particle'] not in known and p['particle'] not in owned]
            row = dict(sequence=tag, work=work['index'], particles=[p['particle'] for p in emitter['particles']])
            if absent:
                missing.append(dict(row, missing_original_closures=absent))
                continue
            refs = []
            own_refs = []
            for particle in emitter['particles']:
                if particle['particle'] in owned:
                    original=owned[particle['particle']]
                    if work['index']!=original['index'] or particle['selectors']!=original['admission']['original_selectors'] or particle['dynamic_index']!=-1:
                        raise ValueError('Original Golden own Work ownership/selector changed')
                    own_refs.append(original['admission'])
                    continue
                owner, definition, ref = known[particle['particle']]
                payload = (ASSETS/definition['source']['resource'].split(':',1)[1]).read_bytes()
                if sha(payload) != definition['source']['sha256']:
                    raise ValueError('Changed exact activation particle '+particle['particle'])
                current_particle = current_raw/(particle['particle']+'.bin')
                if current_particle.read_bytes() != payload:
                    raise ValueError('Current original activation particle differs from loaded source '+particle['particle'])
                cpu = f'{struct.unpack_from("<I",payload,0)[0]:08X}'
                cpu_row = known_cpu[cpu]['source']
                current_cpu = current_raw/(cpu+'.bin')
                if sha(current_cpu.read_bytes()) != cpu_row['sha256']:
                    raise ValueError('Current original activation CPU differs from loaded source '+cpu)
                dependencies[owner] = ref['sha256']; refs.append(dict(particle=particle['particle'], source=definition['source'], catalog=ref, owner=owner))
            admitted.append(dict(row, original_shared_resources=refs, original_owned_resources=own_refs,current_particle_and_CPU_bytes_verified=True))
        rt = resource(raw,16)[1]; de = resource(raw,24)[1]; cache = rt+0x260
        route = dict(sequence=tag,
            groups=[dict(offset=a, fields=list(struct.unpack_from('<4BH',raw,a))) for a in array(raw,de+0x230,6)],
            routes=[dict(offset=a, kind=raw[a], start=raw[a+1], count=raw[a+2], flags=struct.unpack_from('<H',raw,a+4)[0], name=f'{struct.unpack_from("<I",raw,a+8)[0]:08X}', actor=raw[a+12]) for a in array(raw,de+0x240,16)],
            poses=[list(struct.unpack_from('<8I',raw,a)) for a in array(raw,cache+0x30,32)],
            flags=[struct.unpack_from('<H',raw,a)[0] for a in array(raw,cache+0x40,2)],
            external=[list(struct.unpack_from('<8I',raw,a)) for a in array(raw,cache+0x20,32)])
        route_signature = dict(route)
        route_signature.pop('sequence')
        route_signature['groups'] = [r['fields'] for r in route['groups']]
        route_signature['routes'] = [{k:v for k,v in r.items() if k!='offset'} for r in route['routes']]
        if common_routes is None:
            common_routes = route_signature
        elif common_routes != route_signature:
            raise ValueError('Golden variants no longer share exact startup route transforms')
        routes.append(route)
    params = {}; files = {}
    def store(name, value):
        data = value if isinstance(value,bytes) else enc(value); files[name] = data
        return dict(resource='destiny2mod:'+PREFIX+name, bytes=len(data), sha256=sha(data))
    for tag,row in owned.items():
        if store('particle/'+tag.lower()+'.bin',row['payload'])!=row['definition']['source']:raise ValueError('Owned declaration resource changed')
    cpu_definitions={}
    for tag,(raw,ast) in new_cpu.items():
        cpu_definitions[tag]=dict(source=store('cpu/'+tag.lower()+'.bin',raw),AST=store('cpu/'+tag.lower()+'.json',ast))
    content = dict(complete_timeline=complete,
        timeline=dict(format=2, sequences=selected), emitters=full_emitters,
        routes=dict(sequences=routes), geometry=geometry, auxiliary=dict(format=1,works=auxiliary), admission=dict(format=1, items=[375052468,375052469], admitted=admitted,
            admitted_auxiliary=[dict(sequence=r['sequence'],work=r['work'],kind=r['kind'],route=r['route'],tag=r['tag']) for r in auxiliary],
            missing_original_closures=missing, subtree_groups=sorted(group_ids), source_variant_common_subtree_verified=True,
            MC_adapter='Accepted action144 instance and bound published source clock own common startup; no native source action-zero offset claim',
            missing_inputs='Unknown3557489A/parent ports and absent named posed sockets remain unavailable; no constant stand-ins',
            lifetime='Original Work4 end/tail and actual actor teardown; no extension into continuous held flames',
            visual_acceptance=False))
    for name, value in content.items():
        params['hunter_golden_activation_'+name] = store('parameter/'+name+'.json',value)
    stages=[]
    for row in own_stages:
        stage={k:copy.deepcopy(row[k]) for k in ('material','stage','material_stage','TFX','ABI','original_metadata','source_DXBC')}
        wrapper=Path(row['wrapper']['path']).read_bytes()
        if sha(wrapper)!=row['wrapper']['sha256']:raise ValueError('Golden original translated wrapper differs')
        stage.update(body_sha256=row['translated_body']['sha256'],exact_material_bits_present=True,
            wrapper=store('shader/'+row['material'].lower()+'_'+row['stage'].lower()+'.glsl',wrapper))
        stages.append(stage)
    catalog = dict(format=1, item=375052468, items=[375052468,375052469], stages=stages, CPU=cpu_definitions, particles=[row['definition'] for row in owned.values()], parameters=params,
                   textures={},models={},model_buffers={},skeletons={},scene={},dependencies=dependencies,
                   source_only=True,runtime_admitted=True,whole_skill_test_allowed=False,
                   scope='Actual common Golden activation subtree; shared resources stay hash-pinned without copying textures')
    files['catalog.json'] = enc(catalog)
    for name, data in files.items():
        path = ASSETS/PREFIX/name; path.parent.mkdir(parents=True,exist_ok=True); path.write_bytes(data)
    pin = '''package com.atlanticpho.destiny2mod.client.render;
/** Golden's exact common activation subtree; missing branches are not substitutes. */
final class NativeHunterGoldenActivationSourceAssetPins {
 static final String CATALOG="destiny2mod:%scatalog.json";
 static final String SHA256="%s";
 static final boolean RUNTIME_ADMITTED=true;
 private NativeHunterGoldenActivationSourceAssetPins(){}
}
''' % (PREFIX, sha(files['catalog.json']))
    (JAVA/'NativeHunterGoldenActivationSourceAssetPins.java').write_text(pin,'utf-8')
    print(json.dumps(dict(admitted_works=len(admitted),missing_closures=len(missing),new_owned_particle_bytes=72*len(owned),new_CPU=len(new_cpu),new_stages=len(stages),new_textures=0,new_models=0,original_model_bindings=len(geometry['particle_models']),catalog_sha256=sha(files['catalog.json']))))


if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,required=True);p.add_argument('--out',type=Path,required=True);p.add_argument('--current-raw',type=Path,required=True)
    p.add_argument('--auxiliary-source',type=Path,required=True);p.add_argument('--auxiliary-inputs',type=Path,required=True)
    p.add_argument('--additional-raw',type=Path,required=True)
    p.add_argument('--closure-raw',type=Path,required=True);p.add_argument('--model-map',type=Path,required=True);p.add_argument('--model-buffers',type=Path,required=True)
    p.add_argument('--owned-materials',type=Path);p.add_argument('--owned-cpu-raw',type=Path)
    p.add_argument('--extra-input-raw',type=Path,action='append',default=[])
    args=p.parse_args();publish(args.source,args.out,args.current_raw,args.auxiliary_source,args.auxiliary_inputs,args.additional_raw,args.closure_raw,args.model_map,args.model_buffers,args.owned_materials,args.owned_cpu_raw,args.extra_input_raw)
