"""Source bow forward families, selected by complete arithmetic contracts.

The two programs are not aliases of the existing optical-band programs.  The
first uses two powered bands and squared view/normal weights.  The second mixes
a texture and two authored vertex-color terms.  SHA values are provenance only;
neither material IDs nor weapon IDs admit a program.
"""
import copy
import re
from pathlib import Path
from source_motion import read, sha
from reticle_material import decode, vector, prune_vector_lanes
from source_material_inputs import compile_outputs
from source_gear_pattern import mask_sampler, body_view_adapter
from shared_textures import import_texture


ARROW_CORE = '''
r0.x = cb0[8].z + v3.x;
r0.x = saturate(cb0[8].y * abs(r0.x) + cb0[8].x);
r0.x = log2(r0.x);
r0.x = cb0[9].x * r0.x;
r0.x = exp2(r0.x);
r0.x = min(1, r0.x);
r0.xyz = cb0[11].xyz * r0.xxx + cb0[10].xyz;
r0.w = cb0[13].z + v3.x;
r0.w = saturate(cb0[13].y * abs(r0.w) + cb0[13].x);
r0.w = log2(r0.w);
r0.w = cb0[14].x * r0.w;
r0.w = exp2(r0.w);
r0.w = min(1, r0.w);
r1.xyz = cb0[16].xyz * r0.www + cb0[15].xyz;
r2.xyz = cb12[14].xyz + -v4.xyz;
r0.w = dot(r2.xyz, r2.xyz);
r0.w = rsqrt(r0.w);
r2.xyz = r2.xyz * r0.www;
r0.w = dot(r2.xyz, v0.xyz);
r0.w = r0.w * r0.w;
r1.w = saturate(r0.w * cb0[17].x + cb0[17].y);
r0.w = saturate(r0.w * cb0[12].x + cb0[12].y);
r1.xyz = r1.xyz * r1.www;
r0.xyz = r0.xyz * r0.www + r1.xyz;
r0.xyz = cb0[18].xxx * r0.xyz;
r1.xyz = cmp(r0.xyz < float3(9.99999997e-007,9.99999997e-007,9.99999997e-007));
r0.xyz = cb13[1].www * r0.xyz;
r0.xyz = cb13[1].xxx * r0.xyz;
r0.w = r1.y ? r1.x : 0;
r0.w = r1.z ? r0.w : 0;
if (r0.w != 0) discard;
'''
ARROW_SCENE = '''
r0.w = cb0[7].x * 0.75;
r0.w = max(0, r0.w);
r1.xyz = -cb12[14].xyz + v4.xyz;
r1.x = dot(r1.xyz, r1.xyz);
r1.x = sqrt(r1.x);
r0.w = r1.x + -r0.w;
r0.w = saturate(1.99999995e-005 * r0.w);
r2.x = sqrt(r0.w);
r0.w = r1.z / r1.x;
r1.x = 0.015625 * r1.x;
r1.x = min(1, r1.x);
r1.z = sqrt(r1.x);
r2.y = r0.w * 0.5 + 0.5;
r2.xyz = t15.SampleLevel(s2_s, r2.xy, 0).xyz;
r0.xyz = r2.xyz * r0.xyz;
r1.xy = cb12[12].zw * v5.xy;
r0.w = t21.SampleLevel(s1_s, r1.xyz, 0).x;
r1.x = t20.SampleLevel(s1_s, r1.xy, 0).w;
r1.x = -1 + r1.x;
r0.w = r0.w * r1.x + 1;
o0.xyz = r0.xyz * r0.www;
o0.w = 0;
return;
'''
BODY_CORE = '''
r0.xy = v3.xy * cb0[11].xy + cb0[11].zw;
r0.xyzw = t4.Sample(s3_s, r0.xy).xyzw;
r0.xyzw = cb0[12].xyzw * r0.xyzw;
r0.xyzw = v5.xxxx * r0.xyzw;
r1.x = cmp(cb0[10].x >= v3.x);
r1.xyzw = r1.xxxx ? cb0[8].xyzw : cb0[9].xyzw;
r0.xyzw = v5.yyyy * r1.xyzw + r0.xyzw;
r0.xyzw = v5.zzzz * cb0[13].xyzw + r0.xyzw;
r0.xyzw = cb0[14].xyzw * r0.xyzw;
r0.xyz = cb0[15].xxx * r0.xyz;
r1.xyz = r0.xyz * r0.www;
r0.xyz = cb13[1].www * r0.xyz;
r0.xyz = cb13[1].xxx * r0.xyz;
r1.xyz = cmp(r1.xyz < float3(9.99999997e-007,9.99999997e-007,9.99999997e-007));
r1.x = r1.y ? r1.x : 0;
r1.x = r1.z ? r1.x : 0;
if (r1.x != 0) discard;
'''
BODY_SCENE = '''
r1.x = cb0[7].x * 0.75;
r1.x = max(0, r1.x);
r1.yzw = -cb12[14].xyz + v4.xyz;
r1.y = dot(r1.yzw, r1.yzw);
r1.y = sqrt(r1.y);
r1.x = r1.y + -r1.x;
r1.x = saturate(1.99999995e-005 * r1.x);
r2.x = sqrt(r1.x);
r1.x = r1.w / r1.y;
r1.y = 0.015625 * r1.y;
r1.y = min(1, r1.y);
r3.z = sqrt(r1.y);
r2.y = r1.x * 0.5 + 0.5;
r1.xyz = t15.SampleLevel(s2_s, r2.xy, 0).xyz;
r0.xyz = r1.xyz * r0.xyz;
r3.xy = cb12[12].zw * v6.xy;
r1.x = t21.SampleLevel(s1_s, r3.xyz, 0).x;
r1.y = t20.SampleLevel(s1_s, r3.xy, 0).w;
r1.y = -1 + r1.y;
r1.x = r1.x * r1.y + 1;
r0.w = r1.x * r0.w;
o0.xyz = r0.xyz * r0.www;
o0.w = 0;
return;
'''
TRIPLE_FLOW_CORE = '''
r0.xy = v3.xy * cb0[8].xy + cb0[8].zw;
r0.xy = t4.Sample(s3_s, r0.xy).xy;
r0.xy = r0.xy * cb0[9].xy + v3.xy;
r0.xy = cb0[9].zw + r0.xy;
r0.zw = r0.xy * cb0[10].xy + cb0[10].zw;
r0.xy = r0.xy * cb0[13].xy + cb0[13].zw;
r0.x = t6.Sample(s3_s, r0.xy).x;
r0.y = t5.Sample(s3_s, r0.zw).x;
r0.y = saturate(r0.y);
r0.y = cb0[12].x * r0.y + cb0[11].x;
r0.x = r0.y * r0.x;
r0.x = saturate(r0.x * cb0[14].x + cb0[14].y);
r1.xyzw = cb0[16].xyzw * r0.xxxx + cb0[15].xyzw;
r0.xyzw = cb0[19].xyzw * r0.xxxx + cb0[18].xyzw;
r2.xyzw = v5.xyzw * cb0[17].xxxx + cb0[17].yyyy;
r1.xyzw = r2.xyzw * r1.xyzw;
r0.xyzw = r2.xyzw * r0.xyzw;
r2.xy = cmp(float2(1,0) < v3.yx);
r0.xyzw = r2.yyyy ? r1.xyzw : r0.xyzw;
r0.xyzw = r2.xxxx ? float4(0,0,0,0) : r0.xyzw;
r0.xyz = cb0[20].xxx * r0.xyz;
r1.xyz = r0.xyz * r0.www;
r0.xyz = cb13[1].www * r0.xyz;
r0.xyz = cb13[1].xxx * r0.xyz;
r1.xyz = cmp(r1.xyz < float3(9.99999997e-007,9.99999997e-007,9.99999997e-007));
r1.x = r1.y ? r1.x : 0;
r1.x = r1.z ? r1.x : 0;
if (r1.x != 0) discard;
'''


def arithmetic(source):
    """Remove declarations/comments; retain every executable main statement."""
    source = re.sub(r'//[^\n]*|/\*.*?\*/', '', source, flags=re.S)
    body = source[source.index('{', source.index('void main'))+1:source.rindex('}')]
    body = re.sub(r'\b(?:float4|uint4)\s+[^;]+;', '', body)
    return re.sub(r'\s+', '', body)


def identify(pixel_source, vertex_source):
    """Match the complete PS contract and required VS interpolant producers."""
    body = arithmetic(pixel_source)
    if body == re.sub(r'\s+', '', ARROW_CORE + ARROW_SCENE):
        variant, length = 46, 19
    elif body == re.sub(r'\s+', '', BODY_CORE + BODY_SCENE):
        variant, length = 47, 16
    elif body == re.sub(r'\s+', '', TRIPLE_FLOW_CORE + BODY_SCENE):
        variant, length = 52, 21
    else:
        return None
    compact = re.sub(r'\s+', '', re.sub(r'//[^\n]*', '', vertex_source))
    required = ['o3.xyzw=v3.xyxy*cb1[6].xyxy+cb1[6].zwzw;',
                'o0.xyz=r1.xyz;', 'o4.xyz=r2.xyz+r0.xyz;']
    if any(s not in compact for s in required):
        raise ValueError('Unsupported bow VS normal/UV/world interpolant contract')
    if variant in (47,52):
        if 'o5.xyzw=t0.Load(r0.x).xyzw;' not in compact or 'outfloat4o5:TEXCOORD8' not in compact:
            raise ValueError('Missing authored bow vertex-color stream')
    elif 'TEXCOORD8' in compact or 't0.Load(' in compact:
        raise ValueError('Unexpected bow-arrow vertex-color program')
    return variant, length


def decode_tfx(stage):
    """Lower Gradient8Const to two existing Gradient4Const expressions.

    Each four-ramp group keeps the original final endpoint of one.  No source
    data is deleted and no unknown opcode is treated as a constant.  Dedicated
    scratch register 255 is rejected when it already appears in source code.
    """
    stage = copy.deepcopy(stage)
    code = bytes(stage.get('bytecode', stage.get('tfx_bytecode', [])))
    constants = stage.get('tfx_constants', [])
    widths = {op: 0 for op in (1,2,3,4,8,9,10,11,12,13,14,15,19,21,26,29,32,33,34,35,40,42,47,48,49)}
    widths.update({op: 1 for op in (41,66,67,68,69,70,72,73,82,83,84,85,86,88,91,93)})
    widths.update({op: 2 for op in (74,75,76,77,96,97,98)})
    widths[92] = 4
    pos = 0; instructions = []
    while pos < len(code):
        at = pos; op = code[pos]; pos += 1
        if op not in widths or pos+widths[op] > len(code):
            raise ValueError(f'Unsupported/truncated bow TFX opcode {op} at {at}')
        arg = code[pos:pos+widths[op]]; pos += widths[op]
        if op in (84,85) and arg[0] == 255:
            raise ValueError('Bow TFX scratch-register collision')
        instructions.append((at,op,arg))
    lowered = []; evidence = []
    for at,op,arg in instructions:
        if op != 73:
            lowered.extend([op,*arg]); continue
        index = arg[0]
        if index+11 > len(constants):
            raise ValueError('Bow Gradient8 constants outside source table')
        c = copy.deepcopy(constants[index:index+11]); first = len(constants)
        if first+11 > 255: raise ValueError('Bow Gradient8 constant table exceeds byte operand')
        constants.extend([c[0],*c[1:5],c[9],[0.]*4,*c[5:9],c[10]])
        lowered.extend([85,255,84,255,72,first,84,255,72,first+6,1])
        evidence.append(dict(offset=at,source_index=index,constants=c,
            lowering='gradient4(base,rows1..4,knots9)+gradient4(zero,rows5..8,knots10)'))
    stage['tfx_bytecode'] = lowered
    vm = decode(stage)
    if vm['status'] != 'decoded': raise ValueError(vm['reason'])
    vm['original_bytecode_sha256'] = sha(code)
    vm['gradient8_lowerings'] = evidence
    for output in vm['outputs'].values():
        output['expression'] = prune_vector_lanes(output['expression'])
    return vm


def compile_layer(root, chart, material, folder, shared, bones, uv, reference, geo, *, allow_unverified_probe=False):
    folder=Path(folder); root=Path(root); tag=material['material']
    identity=identify((folder/f'{tag}_Pixel.hlsl').read_text(), (folder/f'{tag}_Vertex.hlsl').read_text())
    if identity is None:return None
    variant,length=identity
    state=material['render_states'];blend=state['blend']['BlendDesc'][0]
    if not state['blend_enabled'] or any(blend[k]!=v for k,v in dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):
        raise ValueError('Unverified bow forward blend')
    stage=material['stages']['Pixel'];cb=[vector(v) for v in stage['cbuffer']]
    if len(cb)!=length or stage['buffer_slot']!=0:raise ValueError('Changed bow forward constant contract')
    vm=decode_tfx(stage)
    if variant==46:
        from source_bow_native_inputs import discover
        if not discover(root):raise ValueError('Bow arrow requires owned current native charge getter quartet')
    # The source elemental selector is established by the existing shared
    # material adapter, not an invented firing/draw mapping.
    from source_world_effects import DAMAGE_CHANNEL
    damage=DAMAGE_CHANNEL[read(root/'api_inventory.json')['element']]
    def bind_element(e):
        if e.get('op')=='input' and e.get('kind')=='object_channel' and e.get('key')=='49FCE899':
            return dict(op='constant',value=[damage]*4)
        return {k:bind_element(v) if k=='arg' else [bind_element(x) for x in v] if k=='args' else v for k,v in e.items()}
    compiled=copy.deepcopy(vm)
    for o in compiled['outputs'].values():o['expression']=bind_element(o['expression'])
    if variant==46:
        # Zero width is an intentional source state, including infinite band
        # slopes. Do not evaluate/fold it with Python division, sample it into
        # an ADS LUT, or add an invented epsilon. NativeMaterialTime retains
        # IEEE float arithmetic. The current source graph is bound below by
        # compile_runtime; the original PS passed collapsed-band DXBC/GLSL
        # comparison as well as visible arrow states.
        def arrow_input(e):
            if e.get('op')=='input':
                if e.get('kind')=='object_channel' and e.get('key')=='07AA2D14':return e
                if e.get('kind')=='float' and e.get('extern')==1 and e.get('index') in (0,1):return e
                if e.get('kind')=='global_channel' and e.get('key')=='25':return dict(op='constant',value=[0.]*4)
                raise ValueError('Unbound bow arrow input '+str(e))
            return {k:arrow_input(v) if k=='arg' else [arrow_input(a) for a in v] if k=='args' else v for k,v in e.items()}
        curves={};objects={};neutral=[]
        times={slot:arrow_input(output['expression']) for slot,output in compiled['outputs'].items()}
    else:curves,times,objects,neutral=compile_outputs(compiled,cb)
    neutral=[i for i in neutral if i.get('key')!='49FCE899']
    if not bones:raise ValueError('Missing bow forward mesh')
    tex=root/'source/textures';entity=chart['entity']
    layer=dict(program='d2_lens_gear_pattern_v1',gear_variant=variant,material=tag,bones=bones,
        uv_transform=uv,cbuffer=cb+[[0.]*4 for _ in range(51-length)],ads_gain=[1.]*1001,
        dynamic_constants=curves,time_constants=times,object_constants=objects,
        mask=import_texture(tex/f'{entity}_albedo.png',shared),mask_srgb=True,
        normal=import_texture(tex/f'{entity}_normal.png',shared),gstack=import_texture(tex/f'{entity}_gstack.png',shared),
        tangent=[1,0,0,1],faces=[],cube_srgb=False)
    color_proof=None;sampler_proof=None
    if variant in (47,52):
        textures={i['slot']:i['resource'] for i in reference.get('inputs',[]) if i['stage']=='Pixel'}
        texture=textures[4]
        if texture['dimension']!='D2':raise ValueError('Bow body mask is not 2D')
        layer.update(mask=texture['image'],mask_srgb=texture['srgb'])
        layer['pattern_wrap'],layer['mask_lod'],sampler_proof=mask_sampler(stage,vm,3,layer['mask'])
        from source_vertex_deform import inspect,map_mesh
        from convert import split_tiled_uv,rigid_bones
        color_proof=inspect(root,chart,material)
        rig=read(root/'converted/first_person/rig.json')
        # material_plan already contains the atlas triangle's UV clipping.
        # Replacing its colors with the pre-clip source stream mismatches the
        # vertex counts. Start from the verified original part and clip every
        # attribute together so newly created edge vertices interpolate color.
        raw=read(root/'source/models'/f'{entity}.json')
        raw=raw if isinstance(raw,list) else [raw]
        source=next(p for p in raw if p['index']==chart['part']['index'] and p['material']==tag)
        part=dict(source,colours=color_proof['source_colours'])
        part=split_tiled_uv(part,rigid_bones(part,{b['index'] for b in rig['source']}))
        if len(part['colours'])!=len(part['positions']):raise ValueError('Bow UV clipping lost vertex colors')
        layer['source_vertex_colors']=True
        layer['tangents']={b['name']:map_mesh(part,b,rig['units_per_metre'],uv)['colours'] for b in geo['bones'] if b['name'] in bones}
        if variant==52:
            inputs=[textures[i] for i in (4,5,6)]
            if any(t['dimension']!='D2' for t in inputs):raise ValueError('Bow flow texture dimension')
            samplers=[mask_sampler(stage,vm,3,t['image']) for t in inputs]
            if any(s[2]['descriptor']['filter']!=21 for s in samplers):raise ValueError('Bow dependent sampler needs verified native MIN_MAG_MIP_LINEAR')
            layer.update(flow_textures=[t['image'] for t in inputs],flow_srgb=[t['srgb'] for t in inputs],
                flow_wrap=[s[0] for s in samplers],flow_lod=[s[1] for s in samplers])
            sampler_proof={'textures':[t['tag'] if 'tag'in t else t['image'] for t in inputs],
                'samplers':[s[2] for s in samplers]}
    part=next(b for b in geo['bones'] if b['name'] in bones)
    body=body_view_adapter(root,chart,dict(render_stage=chart['part']['render_stage'],source_part=part.get('source_part',{})),layer)
    if body:layer['body_views']=True
    return layer,dict(material=tag,variant=variant,pixel_sha256=sha((folder/f'{tag}_Pixel.bin').read_bytes()),
        vertex_sha256=sha((folder/f'{tag}_Vertex.bin').read_bytes()),tfx=vm,source_mask_sampler=sampler_proof,
        source_vertex_color=color_proof,
        admission='complete PS arithmetic plus VS interpolant contract; original DXBC/RGBA8 and SRGB8 mip oracle; SHA is provenance only',
        adapter=dict(neutral_object_inputs=neutral,element_channel={'49FCE899':damage},exposure=1,ambient=1,atmosphere=1,screen_visibility=1,body_views=body),
        native_runtime_complete=False)
