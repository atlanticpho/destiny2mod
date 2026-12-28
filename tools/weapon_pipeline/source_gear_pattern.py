"""Source scope gear programs: channel tint and derivative-filtered bands."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import numpy as np
from PIL import Image
from source_motion import read, sha
from reticle_material import decode, evaluate, vector,prune_vector_lanes
from shared_textures import import_texture
from source_lens_assets import FACES

PROGRAMS = {
    '6ed4052ca75b0c5ea2701eacfd3851a219ff9c5d51d1aa64f786d5f0193a34d7': (59,35),
    '5c5870b7eb71dcf2ff23987e27a387e3c3c543bbfbe1a89a02affa52d4906fa3': (58,11),
    'b7170c90741c63a5bddcba4b666d66367323357f9aea89e1db1f2e18a8421532': (51,25),
    '532371cdb18ebc64d336cd959504083c9efb6d21f279a7e33e9738828d303d98': (49,20),
    'e4c82e967d0d11696eddd7c7239f5ca3c4ccbdaf44605a442120072d924752cb': (1,21),
    'e92233a3a1902bcf7008066e774eb60aa3d47f0dbd32c504694e5a80dd69091c': (2,33),
    'e1833c8063a24dca461c48aaa812c73870525642277a1c01d39c33b4decffe40': (3,35),
    '102961a5b02b36816787bdf8826486d0536cd65bd8f277bb3d5ac86e74d2c8a3': (4,34),
    '53a0c86704ad590467eee327c151cc620e2f33f8a733190fd03d24dd032bb100': (5,18),
    '9db48698511fae916d69a59e52e8cb7e8ab66d7cc4379a5dd261bed5c05b5f69': (6,33),
    '48228c0f3d86f78f58bf57a22978458c98c2215aecc291d81f72973d9fa312eb': (7,10),
    '463fe5ccba3da14e22187575268da5dc088147c632c99ab8aab64eb76fed4e7f': (8,21),
    'fabdfd492cda85602ce05795861d80a6de087d905cc940bc45445040671aba76': (9,10),
    '1b7508f4d78ea82f63a3a0e2614947839eb9c83a01ac4eb11e6382bc56c88804': (10,19),
    'af6eec7e13c3f5e65de22e0f8a0d43ed23648713f6e3ba2107abd66d345202cd': (11,27),
    'e9455c672a19577943f16a83f56db0da2b059085473772144a340a94f90df650': (12,27),
    'da99beac2f5981721b8c28e64f878596ff64a266356a08faebea8f863d4e6bf6': (13,25),
    'eb4ca168fc79799c868338c9cb39ae0d927c4870773f3963e91e9d282eb248cc': (14,16),
    'f70c151373c139fc6e4ca0e4d1d5c3509c5e4c3e23e1f15bf78b828f410e3836': (15,22),
    'add018456c3decbe71e5f8c1ac5f23aafc8c18c09e15c30d369c26e6af79163f': (16,15),
    'd05869af6f01e49acb60f2c3ca73bce309e5d13b914cdace7b6ce0b4729fcb4f': (17,16),
    'bbe40d1ae7e17d79dbdb4c21db736806524ca7929c40106c92f63d0cc2165128': (18,16),
    'd71f704062811c492bdcbe5a3e320019bd093b2c8e25327d6489793613926f24': (19,58),
    '27a6c7124a3bd5f42ec6e068e36f7c825f0628b14f2ad5f6f548f17db8b56da5': (20,36),
    'b2a14f6f2bda9cacea0d121c7b2b0b29f7407a331117b2d51110a952c8cebf09': (21,11),
    '63b6cb099f6e31f1b1c3e4a7b57c91d31d7f015b49f3685cc85179a5afde490f': (22,10),
    'e76222902c888fdf7ae50c66f1dadce01dc1b55b24fe74ebdb18a5e712d453a6': (23,15),
    '92fb53ef05132b6cf8c4df9479fe561ddc9e6c73459b943ea91c64af5bf3b610': (24,18),
    '30526778b5333ef5c7da19e6b976bc35ce65040df6bbb2325eefe5c9621b9c43': (25,37),
    '82389fea2f4f2df35d6eec29c59c344dfa9f588afae305b0166e68ec111d7eca': (26,52),
    '25f49b082db7f82ca180697ab167b11e4c1abe65502ce9380d7ba2861c9e8a39': (27,31),
    '692455730ffe50094385dae76e739065850636b235ad3d728940a9034ff70ae3': (28,10),
    '020ba6c497bc79773e1550ad6ed04516b823888019fed43ebcf7595136093554': (29,12),
    '4eebeab8625a0c4dba6c01171a6f21e14b1d664bdf19de22a2a225ec151d811d': (30,26),
    '9abae887417dd842781d2c2ce4a4e805f17a82a364fa1cbd22bac4356482a34b': (31,7),
    'b59ac7a1ca13bfbbc6d0966ffff5cac58e33b7b21f08486abc9b493cc58f7370': (32,61),
    'fe57fd4d6931ea191aabf42505bde796758d17f7e7831cc6821eded84f190142': (33,55),
    'ab8367175ab76f868f6fb46d386c9f7995965fcbbdfdf7b2e60fabbea4938c69': (34,77),
    'ec5f7ba120285e4c1e6346b10ab09d21647fb84c805d61c7f403eac283f7e489': (35,59),
    '272a060e5be040b7b20d257cd7060520fdb4d9d490460920d74331acfd02212d': (36,14),
    '408e32b2a7fb1e6cc1747949eadc87bf3f3d878d4f2bd2839564a40985639e92': (37,14),
    'b849a084878efd618ef7784d54999a5e12b5b51c013df72f17c3d8b0d635891f': (38,14),
    'a0ba35d978ea9bfd27052114949c1d1c4a4b38466f252eb0dffc40cc1061da67': (39,14),
}
OPAQUE_VARIANTS={31,32,33,34,35}
NUMERICAL_VARIANTS={14,23,31,36,37,38,39}
OPAQUE_PROGRAMS={p for p,(v,_) in PROGRAMS.items() if v in OPAQUE_VARIANTS}
LIVE_CHANNELS={'79FD498A','32CC5402','9F7F13A9','64590948','0F148B54'}
NO_ENVIRONMENT={7,8,9,10,13,14,16,17,18,21,22,23,24,26,27,28,29,31,32,33,34,36,37,38,39,58}


def body_view_adapter(root, chart, source_part, layer):
    """Admit a source hip-visible body surface to MC item/world views.

    This reuses the selected FP part; it does not recover the native third-
    person visibility bitmap. Optical art regions and authored reticles keep
    their existing first-person path, even if their source flags include hip.
    """
    identity=source_part.get('source_part',{})
    flags=identity.get('flags')
    if (source_part.get('render_stage')!='Transparents'
            or identity.get('stage')!='Transparents'
            or type(flags) is not int or not flags&1 or layer.get('aim_anchor')
            or layer.get('source_opaque')):
        return None
    from source_art_regions import selection
    state=selection(root)
    if state is None:return None  # Absence of optic metadata is not a body proof.
    optical={a['entity'] for r in state['metadata']['regions'] if r['selector'] in (3,17)
             for a in r['alternatives'] if a.get('entity')}
    if chart['entity'] in optical:return None
    path=_project_path(root/'source/reticle_materials/materials/materials.json')
    rows=read(path) if path.exists() else []
    if isinstance(rows,dict):rows=[rows]
    if layer['material'] in {r['material'] for r in rows}:return None
    return dict(source_part=identity,
        source_visibility='Selected source transparent part has hip-view bit 0',
        policy='MC item and held-world views reuse this original body surface',
        native_third_person_visibility_bitmap_verified=False,
        optical_regions_excluded=[3,17],reticle_materials_excluded=True)


def mask_sampler(stage, vm, slot, texture, *, allow_anisotropic=False):
    """Resolve an authored mask sampler through the TFX binding, not its ordinal.

    TFX sampler indices may point past native sampler descriptors into texture
    metadata (glyph programs do this). Only the sampler actually consumed by
    the admitted pixel program is decoded here.
    """
    bindings=[b['expression']['index'] for b in vm['bindings']
              if b['kind']=='sampler' and b['encoded_target']==32+slot
              and b['expression'].get('op')=='sampler']
    if len(bindings)!=1:raise ValueError('Missing or ambiguous source mask sampler binding')
    samplers=[s for s in stage['samplers'] if s['index']==bindings[0]]
    if len(samplers)!=1:raise ValueError('Missing or ambiguous source mask sampler descriptor')
    sampler=samplers[0]
    if sampler['filter'] not in ((20,21,85) if allow_anisotropic else (20,21)):
        raise ValueError('Unsupported source mask filter')
    if sampler['filter']==85 and (type(sampler.get('max_anisotropy')) is not int or not 1<=sampler['max_anisotropy']<=16):
        raise ValueError('Missing or invalid source anisotropic sample limit')
    if sampler['address_u'] not in (1,3) or sampler['address_v'] not in (1,3):
        raise ValueError('Unsupported source mask address mode')
    levels=len(texture.get('mips',[])) or 1
    lod=[float(sampler['mip_bias']),float(sampler['min_lod']),
         min(float(sampler['max_lod']),levels-1),float(sampler['filter']&1)]
    if not np.isfinite(lod).all() or lod[1]<0 or lod[2]<lod[1]:
        raise ValueError('Invalid source mask LOD range')
    return [sampler['address_u']==1,sampler['address_v']==1],lod,dict(
        shader_sampler=slot,tfx_sampler_index=bindings[0],descriptor=sampler,
        exported_mip_levels=levels)


def blade_mask_sampler(stage, vm, texture):
    """The admitted scrolling blade PS uses original trilinear mip sampling."""
    wrap,lod,proof=mask_sampler(stage,vm,3,texture)
    mips=texture.get('mips',[])
    expected=max(texture['width'],texture['height']).bit_length()
    if len(mips)<2 or len(mips)!=expected or lod[3]!=1:
        raise ValueError('Native blade requires its complete original linear mip chain')
    for level,mip in enumerate(mips):
        if (mip['width'],mip['height'])!=(max(1,texture['width']>>level),max(1,texture['height']>>level)):
            raise ValueError('Native blade mip dimensions')
    return wrap,lod,proof


def compile_layer(root, chart, material, folder, shared, bones, uv, reference, geo, *, rig_override=None):
    tag=material['material'];pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes())
    if pixel not in PROGRAMS:return None
    variant,length=PROGRAMS[pixel]
    vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    expected='d3a5d1336b90e46525f35e1c77054e4077e21031922eea668c8c9a5292902777' if variant==11 else '22a6592c3d9bfc96ef6f2aa19a0aa148fe1a77e46429bf1bf79410baa06e3198' if variant in (13,14,16,22,23) else '751225b24009dbd19cdc791645afb78130ea227acbe222ec5137e2beed021942'
    if variant==24:expected='99252e3f8ef77bf1c3e1a9b867463a6054130105e668b7b089faaabd0566a38c'
    if variant==25:expected='06bdc4662e934aa7e146e81586ce9614e8b10bc16d6e6e989feb68a338c57aeb'
    if variant in (26,27):expected='138b3da49e7a2edfd002eec8b48dd68690467d4c6d8e8d7171dbb69aecabd0f3'
    if variant in (36,37,38,39):expected='22a6592c3d9bfc96ef6f2aa19a0aa148fe1a77e46429bf1bf79410baa06e3198'
    if variant==29:expected='22a6592c3d9bfc96ef6f2aa19a0aa148fe1a77e46429bf1bf79410baa06e3198'
    if variant==58:expected='22a6592c3d9bfc96ef6f2aa19a0aa148fe1a77e46429bf1bf79410baa06e3198'
    if variant==59:expected='a1489fd9fdae39ccbf72edb9bb15ca3d76aa53da7046c7ddb455b0f511b516d8'
    if variant==30:expected='7eb9932e1f8252e9c3a53b5b67231b4ee6b90ab96028195ebd96a6c15c6d8b18'
    if variant in OPAQUE_VARIANTS:expected='17965f72a866a8051d5ae5b9b2afaf946956b10db57bde6a30bb00448d694ac7' if variant==34 else 'b2125e3c0fa292771f6fef8ac943f58b973777828ee1ab7853de7a0375016482'
    if vertex!=expected:
        raise ValueError('Unverified gear pattern vertex program')
    if variant==30:
        vs=material['stages']['Vertex']
        if vs['bytecode'] or len(vs['cbuffer'])!=4 or vs['cbuffer'][3][0]<1e-6:
            raise ValueError('Source reflective VS visibility not statically enabled')
    blend=material['render_states']
    if variant in OPAQUE_VARIANTS:
        if blend['blend_enabled']:raise ValueError('Opaque source program unexpectedly blended')
    elif not blend['blend_enabled'] or any(blend['blend']['BlendDesc'][0][k]!=v for k,v in
        dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):
        raise ValueError('Unverified gear pattern blend')
    stage=material['stages']['Pixel'];cb=[vector(v) for v in stage['cbuffer']]
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if len(cb)!=length or vm['status']!='decoded':raise ValueError(f'Gear pattern parameters: expected {length} float4, got {len(cb)}; TFX {vm["status"]}')
    for output in vm['outputs'].values():output['expression']=prune_vector_lanes(output['expression'])
    inputs={};neutral=[];aim_aliases={}
    if variant>=17:
        from source_object_channels import load
        graphs=load(root)
        for v in vm['inputs']:
            if v.get('kind')!='object_channel' or v['key'] in LIVE_CHANNELS:continue
            owners=[g for g in graphs if v['key'] in g['channels']]
            if len(owners)!=1:continue
            c=owners[0]['channels'][v['key']]
            if c.get('expression')==dict(op='input',kind='object_channel',key='79FD498A'):
                aim_aliases[v['key']]=dict(component=owners[0]['component'],sha256=owners[0]['sha256'],channel=c)
    for v in vm['inputs']:
        if v['kind']=='object_channel':
            inputs[v['key']]=[1. if v['key'] in ('9F7F13A9','64590948') else 0.]*4
            if v['key']=='49FCE899' and (variant>=17 or variant==14):
                from source_world_effects import DAMAGE_CHANNEL
                inputs[v['key']]=[DAMAGE_CHANNEL[read(_project_path(root/'api_inventory.json'))['element']]]*4
            elif v['key'] not in LIVE_CHANNELS and v['key'] not in aim_aliases:neutral.append(v)
        elif v['kind']=='texture_dimensions':inputs['texture_dimensions:'+v['key']]=[64,64,6,1]
        elif v.get('kind')=='float' and v.get('extern')==1 and v.get('index') in (0,1,8):inputs[f"1:{v['index']}:float"]=0.
        elif variant in (13,14,16,22,23,24,26,27,30,36,37,38,39,58,59) and v.get('kind')=='global_channel' and v['key']=='25':inputs['global_channel:25']=[0.]*4
        elif variant==59 and v.get('kind')=='global_channel' and v['key']=='7':inputs['global_channel:7']=[0.]*4;neutral.append(v)
        elif variant in (13,15,28,31,32) and v.get('kind')=='vec4' and v.get('extern')==1 and v.get('index')==26:inputs['1:26:vec4']=[0.]*4
        else:raise ValueError('Unbound gear pattern input '+str(v))
    def has_time(e):
        return (e.get('kind')=='float' and e.get('extern')==1 and e.get('index') in (0,1)) or any(has_time(a) for a in e.get('args',[])) or ('arg' in e and has_time(e['arg']))
    def fold(e):
        if e.get('op')=='input' and e.get('kind')=='object_channel' and e['key'] in aim_aliases:
            return dict(op='input',kind='object_channel',key='79FD498A')
        if e.get('op')=='input' and e.get('kind')=='object_channel' and e['key'] in LIVE_CHANNELS:return e
        if e.get('op')=='input' and has_time(e):return e
        if e.get('op')=='input':return dict(op='constant',value=evaluate(e,inputs))
        out=dict(e)
        if 'args' in e:out['args']=[fold(a) for a in e['args']]
        if 'arg' in e:out['arg']=fold(e['arg'])
        def live(n):return n['op']=='input' or any(live(a) for a in n.get('args',[])) or ('arg'in n and live(n['arg']))
        return out if live(out) else dict(op='constant',value=evaluate(out,{}))
    times={k:fold(v['expression']) for k,v in vm['outputs'].items() if has_time(v['expression'])}
    def has_object(e):
        return (e.get('kind')=='object_channel' and e.get('key') in LIVE_CHANNELS-{'79FD498A'}) or any(has_object(a) for a in e.get('args',[])) or ('arg' in e and has_object(e['arg']))
    objects={k:fold(v['expression']) for k,v in vm['outputs'].items() if has_object(v['expression']) and k not in times}
    curves={k:[] for k in vm['outputs']}
    for step in range(1001):
        inputs['79FD498A']=[step/1000]*4
        for key in aim_aliases:inputs[key]=[step/1000]*4
        for k,output in vm['outputs'].items():curves[k].append(evaluate(output['expression'],inputs))
    if variant==13 and ('22' in times or any(abs(v)>1e-8 for row in curves.get('22',[cb[22]]) for v in row)):
        raise ValueError('Scope dither branch needs nonneutral scene input')
    if variant==15 and ('21' in times or any(abs(v)>1e-8 for row in curves.get('21',[cb[21]]) for v in row)):
        raise ValueError('Blade dither branch needs nonneutral scene input')
    entity=chart['entity'];tex=_project_path(root/'source/textures')
    direct_glyph=variant in (36,37,38,39,58)
    has_detail=False
    if not direct_glyph:
        with Image.open(tex/f'{entity}_gstack.png') as im:
            has_detail=bool(np.asarray(im.convert('RGBA'))[:,:,3].max()>=40)
            if variant not in (7,8,9,10,13,14,15,16,19,20,22,23,24,25,26,27,29,30,31,32,33,34,35,49,51,59) and has_detail:raise ValueError('Gear detail normal branch needs dye inputs')
    from source_vertex_deform import map_mesh
    from convert import split_tiled_uv,rigid_bones
    rig=rig_override if rig_override is not None else read(_project_path(root/'converted/first_person/rig.json'))
    raw=read(_project_path(root/'source/models'/f'{entity}.json'));raw=raw if isinstance(raw,list) else [raw]
    source_part=next(p for p in raw if p['index']==chart['part']['index'])
    part=dict(source_part,colours=source_part['tangents'])
    part=split_tiled_uv(part,rigid_bones(part,{b['index'] for b in rig['source']}))
    tangents={}
    for bone in geo['bones'] if variant not in NO_ENVIRONMENT or variant==32 else []:
        if bone['name'] not in bones:continue
        values=map_mesh(part,bone,rig['units_per_metre'],uv)['colours']
        tangents[bone['name']]=[[t[1],-t[2],-t[0],t[3]] for t in values]
    if (variant not in NO_ENVIRONMENT or variant==32) and set(tangents)!=set(bones):raise ValueError('Missing source tangents')
    textures={i['slot']:i['resource'] for i in reference.get('inputs',[]) if i['stage']=='Pixel'}
    environment=variant not in NO_ENVIRONMENT
    cube_slot=4 if variant==59 else 5 if variant in (30,35) else 26
    cube=textures.get(cube_slot)
    if environment and (not cube or cube['dimension']!='CUBE'):raise ValueError('Gear pattern reflection is not a cube')
    mask=None if direct_glyph else import_texture(tex/f'{entity}_albedo.png',shared);mask_srgb=True
    if variant in (13,14,16,22,23,24,26,27,29,30,31,32,33,34,35,36,37,38,39,58):
        mask_slot=0 if variant==36 else 4
        if textures[mask_slot]['dimension']!='D2':raise ValueError('Scope pattern must be a 2D texture')
        mask=textures[mask_slot]['image'];mask_srgb=textures[mask_slot]['srgb']
    layer=dict(program='d2_lens_gear_pattern_v1',gear_variant=variant,material=tag,bones=bones,
        uv_transform=uv,cbuffer=cb+[[0.]*4 for _ in range(max(51,length)-length)],ads_gain=[1.]*1001,
        dynamic_constants=curves,time_constants=times,mask=mask,mask_srgb=mask_srgb,
        normal=None if direct_glyph else import_texture(tex/f'{entity}_normal.png',shared),
        gstack=None if direct_glyph else import_texture(tex/f'{entity}_gstack.png',shared),
        tangent=[1,0,0,1],tangents=tangents,faces=[cube['faces'][f] for f in FACES] if environment else [],cube_srgb=cube['srgb'] if environment else False)
    def lod(sampler,ref):
        levels=len(ref.get('mips',[])) or 1
        if sampler['filter'] not in (20,21,85):raise ValueError('Unverified native texture filter')
        return [float(sampler['mip_bias']),float(sampler['min_lod']),min(float(sampler['max_lod']),levels-1),float(sampler['filter']&1)]
    if environment:
        import re
        slots=set(re.findall(r't'+str(cube_slot)+r'\.(?:Sample\w*|CalculateLevelOfDetail)\(s(\d+)_s', (folder/f'{tag}_Pixel.hlsl').read_text()))
        samplers={s['index']:s for s in stage['samplers']}
        bindings={b['encoded_target']-32:b['expression']['index'] for b in vm['bindings'] if b['kind']=='sampler'}
        if len(slots)==1 and int(next(iter(slots))) in bindings:
            sampler=samplers[bindings[int(next(iter(slots)))]]
            layer['cube_lod']=lod(sampler,layer['faces'][0])
    mask_sampler_proof=None
    plate_proof=None
    if variant==59:
        for key,slot in (('mask',5),('gstack',6),('normal',7)):
            if textures[slot]['dimension']!='D2':raise ValueError('Praxic forward mask is not 2D')
            layer[key]=textures[slot]['image'];layer[key+'_srgb']=textures[slot]['srgb']
            wrap,level,proof=mask_sampler(stage,vm,4,layer[key])
            if key=='mask':layer['pattern_wrap']=wrap;mask_sampler_proof=proof
            elif wrap!=layer['pattern_wrap']:raise ValueError('Independent forward masks need a wrap contract')
            layer[key+'_lod']=level
    if variant==18 and (_project_path(root/'source/entity_plate_mips/source-plate-mips.json')).exists():
        from source_entity_plate_mips import reference as plate_reference
        plate_proof={}
        for field,kind in (('mask','AlbedoPlate'),('normal','NormalPlate'),('gstack','GStackPlate')):
            layer[field],plate_proof[field]=plate_reference(root,entity,kind,shared)
        layer['mask_srgb']=plate_proof['mask']['srgb']
        # Original bbe40d1a samples t0/s1 and t2/s2. s1 and s2 are TFX
        # sampler-table entries, not interchangeable material array ordinals.
        for field,slot in (('mask',1),('gstack',2)):
            wrap,source_lod,sampler_proof=mask_sampler(stage,vm,slot,layer[field],allow_anisotropic=True)
            layer[field+'_lod']=source_lod
            layer[field+'_anisotropy']=sampler_proof['descriptor'].get('max_anisotropy',1) if sampler_proof['descriptor']['filter']==85 else 1
            if field=='mask':layer['pattern_wrap']=wrap
            elif wrap!=layer['pattern_wrap']:raise ValueError('Plate samplers need independent wrap contract')
            plate_proof[field]['sampler']=sampler_proof
    if variant in (14,22,23,36,37,38,39,58):
        # Both native programs sample t4 with s3. Preserve its authored mip
        # chain and independent address modes, including repeating glyphs.
        layer['pattern_wrap'],layer['mask_lod'],mask_sampler_proof=mask_sampler(stage,vm,3,layer['mask'])
    if variant==16:
        layer['pattern_wrap'],layer['mask_lod'],mask_sampler_proof=blade_mask_sampler(stage,vm,layer['mask'])
    if variant in OPAQUE_VARIANTS:layer['source_opaque']=True
    if variant in (26,27,34):
        # VS t0 is the exported R8G8B8A8 color stream, not dye slot metadata.
        from source_vertex_deform import inspect
        color_proof=inspect(root,chart,material)
        color_part=dict(source_part,colours=color_proof['source_colours'])
        color_part=split_tiled_uv(color_part,rigid_bones(color_part,{b['index'] for b in rig['source']}))
        layer['source_vertex_colors']=True
        layer['tangents']={b['name']:map_mesh(color_part,b,rig['units_per_metre'],uv)['colours']
                           for b in geo['bones'] if b['name'] in bones}
    if variant in (26,27,32,34):
        layer['flow_textures']=[textures[s]['image'] for s in (4,5,6)]
        layer['flow_srgb']=[textures[s]['srgb'] for s in (4,5,6)]
        samplers={s['index']:s for s in stage['samplers']}
        bindings={b['encoded_target']-32:b['expression']['index'] for b in vm['bindings'] if b['kind']=='sampler'}
        sampler=samplers[bindings[3 if variant in (26,27) else 1]]
        if variant==32:
            source_samplers=[samplers[bindings[s]] for s in (1,1,2)]
        else:source_samplers=[sampler]*3
        if any(s['address_u'] not in (1,3,4) or s['address_v']!=s['address_u'] for s in source_samplers):raise ValueError('Unsupported scan mask sampler')
        if any(s['address_u']==4 and s.get('border_color')!=[0.,0.,0.,0.] for s in source_samplers):raise ValueError('Unverified scan border color')
        layer['flow_wrap']=[[s['address_u']==1,s['address_v']==1] for s in source_samplers]
        layer['flow_border']=[s['address_u']==4 for s in source_samplers]
        layer['flow_lod']=[lod(s,ref) for s,ref in zip(source_samplers,layer['flow_textures'])]
    if variant in (31,33,34,35):
        samplers={s['index']:s for s in stage['samplers']}
        bindings={b['encoded_target']-32:b['expression']['index'] for b in vm['bindings'] if b['kind']=='sampler'}
        sampler=samplers[bindings[1]]
        if sampler['address_u'] not in (1,3) or sampler['address_v'] not in (1,3):raise ValueError('Unsupported opaque pattern sampler')
        layer['pattern_wrap']=[sampler['address_u']==1,sampler['address_v']==1]
        layer['mask_lod']=lod(sampler,layer['mask'])
        if variant==35:
            layer['pattern_aux']=textures[6]['image'];layer['aux_lod']=lod(sampler,layer['pattern_aux'])
    if objects:layer['object_constants']=objects
    baked_detail=variant in (19,20,25,49,51) and has_detail
    if baked_detail:
        from source_gear_forward import bake
        normal_index=7 if variant==25 else 11 if variant==51 else 4
        _,normal=bake(root,chart,normal_decode=cb[normal_index])
        layer['normal']=import_texture(normal,shared)
        layer['cbuffer'][normal_index]=[2.,-1.,0.,0.]
    if variant==15:
        from source_gear_forward import bake
        color,normal=bake(root,chart,normal_decode=cb[5],albedo_tint=cb[4])
        layer['mask']=import_texture(color,shared);layer['normal']=import_texture(normal,shared)
        from source_forward_dye import build as forward_dye
        layer['dye_base']=forward_dye(root,chart,shared,color,normal,cb,pixel)
    if variant==12:
        if textures[27]['dimension']!='D2':raise ValueError('Lens highlight mask must be 2D')
        layer['pattern_aux']=textures[27]['image']
    deformation=None
    if variant==11:
        from source_vertex_deform import compile_profile
        layer['vertex_deformation'],deformation=compile_profile(root,chart,material,geo,uv,program='colour_x_clamp_v1')
    if variant in (24,25):
        from source_vertex_deform import compile_axis_rotation
        layer['vertex_deformation'],deformation=compile_axis_rotation(root,chart,material,geo,uv)
    body_views=body_view_adapter(root,chart,source_part,layer)
    if body_views:layer['body_views']=True
    return layer,dict(material=tag,pixel_sha256=pixel,vertex_sha256=vertex,vertex_deformation=deformation,parameter_count=length,tfx=vm,
        verified_aim_aliases=aim_aliases,source_mask_sampler=mask_sampler_proof,source_plate_mips=plate_proof,
        adapter=dict(neutral_object_inputs=neutral,body_views=body_views,engine_channels={'32CC5402':'MC magazine plus chamber','9F7F13A9':'MC magazine capacity, minimum one','64590948':'MC equipped reticle visibility = one'},cube_mips='original mip chain with source bias/filter and shader LOD' if layer.get('cube_lod') and len(layer['faces'][0].get('mips',[]))>1 else 'mip zero',flow_mips='original mip chain with source bias/filter' if layer.get('flow_lod') else None,ambient=1,exposure=1,fog_visibility=1),
        detail_normal_proven_disabled=variant!=15 and not has_detail,source_detail_normal_baked=variant==15 or baked_detail,
        cube_box_parallax='MC direction-only probe; original world probe translation unavailable' if variant==15 else None,native_runtime_complete=False)
