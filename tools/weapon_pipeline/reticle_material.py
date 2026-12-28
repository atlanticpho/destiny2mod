"""Source TFX expressions and a bytecode-identified reticle pixel program.

This is deliberately not a weapon-name/profile match. Unknown GPU programs or
TFX instructions remain unsupported; absent runtime inputs never become zero.
Opcode layout: Charm TfxBytecode_EoF, TfxBytecodeOp and InterpreterHLSL.
"""
import copy
import hashlib
import math

PIXEL_SHA = '69793bb69221899ccd558bfc14d6174bdac9b4ad44886fe3784eb815e1456bba'
MONO_PIXEL_SHA = '2d2cc20b6c5e0d99d1171a7e5d2b43a6b913237adbdddd0bb5f56437bfe4d416'
AFFINE_PIXEL_SHA = 'd5ffefeab272f980f7640c7f71dca353636c80aef8089ee59e91c17c05a9af20'
FLOW_PIXEL_SHA = '6d4f23b329ffb4df3c4c8d1b541cc982074fc5c6661fdd48faf4aaf8f53ac020'
BOW_PIXEL_SHA = 'a00b50079e22930c177880d87b1f63c294e5385775f7c8434002b7acd5be2332'
VERTEX_SHA = '0b6a0191c3b2ee748515fe13dad3719b19a98a00393b9279d1b71e8cc1995242'
UV_PIXEL_SHA = '08ce010a899a693741edf352385c801627ff5688008483754387f75095985569'
WEIGHTED_PIXEL_SHA = '6e89eb1215717fa8cb9b8ba843f31b6af20f9ada8237260a45e9eba96851c561'
EXTERNS = {1:'Frame', 2: 'View', 74: 'Reticle', 95: 'UiHdrTransform'}
# Resolved against the installed Charm wordlist, checked using D2 FNV-1.
CHANNEL_NAMES = {'79FD498A': 'parent.fp_iron_sight', '97394C37': 'arrow_load'}


def thermal_live(e,fixed_inputs=None):
    """Retain thermal TFX with the existing explicit MC input adapters.

    This expression conversion is shared by image tooling and Blender's pure
    material preflight; importing it requires no image-processing packages.
    """
    e=copy.deepcopy(e)
    if e.get('op')=='input':
        kind=e.get('kind');key=e.get('key')
        aliases={'CD887E17':'MC_RENEGADES_HEAT','03961246':'MC_RENEGADES_OVERHEATED','FAA7B860':'MC_RENEGADES_VENTING'}
        if kind=='object_channel' and key in (fixed_inputs or {}):return dict(op='constant',value=fixed_inputs[key])
        if kind=='object_channel' and key in aliases:return dict(op='input',kind=kind,key=aliases[key])
        if kind=='float' and e.get('extern')==1 and e.get('index') in (0,1):return e
        if kind=='float' and e.get('extern')==1 and e.get('index')==8:return dict(op='constant',value=[0.]*4)
        if kind=='global_channel' and key in ('7','25'):return dict(op='constant',value=[0.]*4)
        raise ValueError('Unbound thermal input '+str(e))
    if 'args' in e:e['args']=[thermal_live(a,fixed_inputs) for a in e['args']]
    if 'arg' in e:e['arg']=thermal_live(e['arg'],fixed_inputs)
    return e


def vector(value):
    result = [float(v) for v in value]
    if len(result) != 4 or not all(math.isfinite(v) for v in result):
        raise ValueError('Expected a finite float4')
    return result


def prune_vector_lanes(expr):
    """Remove dead SIMD lanes before evaluation, without forgiving live 0/0.

    Source scalar reciprocal often has 0/0 in YZW that a following Merge discards.
    The retained X value is finite. Propagating that lane through its operands
    preserves the source result and avoids serial Python rejecting unused lanes.
    """
    def contains(e,op):return e.get('op')==op or any(contains(a,op) for a in e.get('args',[])) or ('arg'in e and contains(e['arg'],op))
    if not contains(expr,'divide') or not (contains(expr,'merge') or contains(expr,'swizzle')):return expr
    def lane(e,i):
        op=e['op']
        if op=='constant':return dict(op='constant',value=[e['value'][i]]*4)
        if op=='swizzle':return lane(e['arg'],e['components'][i])
        if op=='merge':return lane(e['args'][0],i) if i<e['count'] else lane(e['args'][1],i-e['count'])
        if op in ('add','subtract','multiply','divide','min','max','lerp','mad'):
            return dict(e,args=[lane(a,i) for a in e['args']])
        if op=='cubic':return dict(e,args=[lane(e['args'][0],i),e['args'][1]])
        if op in ('saturate','negate','floor','fract','sin_rotations','cos_rotations'):
            return dict(e,arg=lane(e['arg'],i))
        if op in ('spline4','spline8','gradient4','gradient8'):
            return dict(op='swizzle',components=[i]*4,arg=dict(e,arg=prune_vector_lanes(e['arg'])))
        return dict(op='swizzle',components=[i]*4,arg=e)
    lanes=[lane(expr,i) for i in range(4)]
    return dict(op='merge',count=1,args=[lanes[0],dict(op='merge',count=1,args=[lanes[1],dict(op='merge',count=1,args=lanes[2:])])])


def decode(stage, strategy='DESTINY2_LATEST'):
    """Compile the supported latest material VM subset to explicit expressions."""
    result = dict(status='unsupported', outputs={}, bindings=[], inputs=[], instructions=[])
    if strategy != 'DESTINY2_LATEST':
        return dict(result, reason='TFX opcode layout is not verified for this strategy')
    stack = []; temps = {}; pos = 0
    try:
        code = bytes(stage.get('tfx_bytecode', []))
        result['bytecode_sha256'] = hashlib.sha256(code).hexdigest()
        constants = [vector(v) for v in stage.get('tfx_constants', [])]
        def take(n):
            nonlocal pos
            if pos+n > len(code): raise ValueError('Truncated operand')
            data = code[pos:pos+n]; pos += n
            return data
        def pop():
            if not stack: raise ValueError('TFX stack underflow')
            return stack.pop()
        def input_node(**fields):
            if fields not in result['inputs']: result['inputs'].append(fields)
            return dict(op='input', **fields)
        while pos < len(code):
            offset = pos; op = take(1)[0]
            result['instructions'].append(dict(offset=offset, opcode=op))
            if stage.get('inspection_frame') and op in (7,24,44):
                # Offline source table 5277dc, handlers 524d2a / 52523a / 5259a3.
                stack.append(dict(op={7:'is_zero',24:'absolute',44:'log2_native'}[op],arg=pop()))
            elif stage.get('inspection_frame') and op == 71:
                index=take(1)[0]
                if index+10>len(constants):raise ValueError('Spline constants outside buffer')
                value,prior=pop(),pop()
                stack.append(dict(op='spline8_fallback',args=[prior,value],constants=constants[index:index+10]))
            elif op == 92:
                key = take(4).hex().upper()
                stack.append(input_node(kind='object_channel', key=key, name=CHANNEL_NAMES.get(key)))
            elif op in (74,75,76,77):
                ext, index = take(2)
                kind = {74:'float',75:'vec4',76:'mat4',77:'texture'}[op]
                stack.append(input_node(kind=kind, extern=ext, name=EXTERNS.get(ext), index=index))
            elif op == 93:
                stack.append(input_node(kind='global_channel', key=str(take(1)[0])))
            elif op == 96:
                slot, mask = take(2)
                stack.append(dict(op='swizzle', components=[(mask>>s)&3 for s in (6,4,2,0)],
                                  arg=input_node(kind='texture_dimensions', key=str(slot))))
            elif op in (97,98):
                slot,mask=take(2)
                tile=stage.get('tile_inputs',{})[str(slot)]
                values=vector(tile['scale_offset'] if op==97 else [tile['tile_count'],tile['array_size'],0,0])
                stack.append(dict(op='constant',value=[values[(mask>>s)&3] for s in (6,4,2,0)]))
                result.setdefault('source_tile_inputs',{})[str(slot)]=tile
            elif op == 84:
                stack.append(temps[take(1)[0]])
            elif op == 85:
                temps[take(1)[0]] = pop()
            elif op == 91:
                stack.append(dict(op='sampler', index=take(1)[0]))
            elif op in (86,88):
                target = take(1)[0]
                result['bindings'].append(dict(kind='texture' if op==86 else 'sampler',
                    encoded_target=target, expression=pop()))
            elif op == 66:
                stack.append(dict(op='constant', value=constants[take(1)[0]]))
            elif op in (67,68):
                index=take(1)[0];arg=pop()
                expression=dict(op='lerp',args=[dict(op='constant',value=constants[index+1]),dict(op='constant',value=constants[index]),arg])
                stack.append(dict(op='saturate',arg=expression) if op==68 else expression)
            elif op in (40,41):
                mask = take(1)[0] if op==41 else 0
                stack.append(dict(op='swizzle', components=[(mask>>s)&3 for s in (6,4,2,0)], arg=pop()))
            elif op == 42:
                stack.append(dict(op='saturate', arg=pop()))
            elif op in (69,70,72,73):
                index = take(1)[0]
                count = {69:5,70:10,72:6,73:11}[op]
                if index+count > len(constants): raise ValueError('Curve constants outside buffer')
                stack.append(dict(op={69:'spline4',70:'spline8',72:'gradient4',73:'gradient8'}[op], constants=constants[index:index+count], arg=pop()))
            elif op == 32:
                stack.append(dict(op='negate',arg=pop()))
            elif op == 26:
                stack.append(dict(op='floor',arg=pop()))
            elif op in (33,34,35):
                stack.append(dict(op={33:'sin_rotations',34:'cos_rotations',35:'sincos_rotations'}[op],arg=pop()))
            elif op in (29,47,48,49):
                stack.append(dict(op={29:'fract',47:'jitter',48:'wander',49:'indexed_random'}[op],arg=pop()))
            elif op in (12,13,14):
                right,left=pop(),pop()
                stack.append(dict(op='merge',count=op-11,args=[left,right]))
            elif op in (19,21):
                c,b,a=pop(),pop(),pop()
                # Current 00525111: ([rdi-10]-[rdi-20])*top+[rdi-20].
                # The AST/evaluator uses target,base,t (also used by opcode67),
                # whereas opcode19's serialized stack is base,target,t.
                stack.append(dict(op='lerp' if op==19 else 'mad',args=[b,a,c] if op==19 else [a,b,c]))
            elif op == 15:
                coefficients,value=pop(),pop()
                stack.append(dict(op='cubic',args=[value,coefficients]))
            elif op in (1,2,3,4,8,9,10,11):
                right, left = pop(), pop()
                stack.append(dict(op={1:'add',2:'subtract',3:'multiply',4:'divide',8:'min',9:'max',10:'less_than',11:'dot'}[op],
                                  args=[left,right]))
            elif op in (82,83):
                target = take(1)[0]; expr = pop()
                # These programs consume one expression per output. Reject unknown
                # stack conventions rather than importing Charm's silent clearing.
                if stack: raise ValueError('Unverified output stack convention')
                result['outputs'][str(target)] = dict(type='mat4' if op==83 else 'vec4', expression=expr)
            else:
                raise ValueError(f'Unsupported opcode {op} at {offset}')
        if stack: raise ValueError('Unconsumed TFX stack')
        result['status'] = 'decoded'
    except (ValueError, IndexError, TypeError, KeyError) as error:
        result['reason'] = str(error)
        # Do not expose a partly executed program as usable.
        result['outputs'] = {}; result['bindings'] = []
    return result


def evaluate(expr, inputs):
    op = expr['op']
    if op == 'input':
        key = expr['key'] if expr['kind']=='object_channel' else (f"{expr['kind']}:{expr['key']}" if 'key' in expr else f"{expr['extern']}:{expr['index']}:{expr['kind']}")
        if key not in inputs: raise ValueError(f'Missing runtime input {key}')
        value = inputs[key]
        return vector([value]*4 if expr['kind']=='float' else value)
    if op == 'constant': return vector(expr['value'])
    if op == 'spline8_chain':
        import numpy as np
        fallback,curve=[evaluate(a,inputs) for a in expr['args']]
        if not np.float32(curve[0])>=np.float32(expr['constants'][8][0]):return fallback[:]
        return evaluate(dict(op='spline8',constants=expr['constants'],arg=dict(op='constant',value=curve)),inputs)
    if op == 'dot':
        import numpy as np
        a,b=[np.float32(evaluate(arg,inputs)) for arg in expr['args']]
        v=a*b
        return [float((v[0]+v[2])+(v[1]+v[3]))]*4
    if op == 'merge':
        left,right=[evaluate(a,inputs) for a in expr['args']];n=expr['count']
        return left[:n]+right[:4-n]
    if op in ('lerp','mad','cubic'):
        values=[evaluate(arg,inputs) for arg in expr['args']]
        if op=='cubic':
            x,c=values;return vector([((c[0]*v+c[1])*v+c[2])*v+c[3] for v in x])
        a,b,c=values
        # Native Lerp stack order is target, base, fraction.
        return vector([y+(x-y)*z if op=='lerp' else x*y+z for x,y,z in zip(a,b,c)])
    if op in ('add','subtract','multiply','divide','min','max','less_than','not_less_than'):
        a,b = [evaluate(arg,inputs) for arg in expr['args']]
        fn = dict(add=lambda x,y:x+y, subtract=lambda x,y:x-y,
                  multiply=lambda x,y:x*y, divide=lambda x,y:x/y, min=min,max=max,
                  less_than=lambda x,y:float(x<y), not_less_than=lambda x,y:float(not x<y))[op]
        return vector([fn(x,y) for x,y in zip(a,b)])
    value = evaluate(expr['arg'],inputs)
    if op == 'swizzle': return [value[i] for i in expr['components']]
    if op == 'saturate': return [min(1,max(0,v)) for v in value]
    if op == 'negate': return [-v for v in value]
    if op == 'floor': return [math.floor(v) for v in value]
    if op == 'fract': return [v-math.floor(v) for v in value]
    if op in ('sincos_rotations','jitter','indexed_random'):
        # These material opcodes match Charm's TFX handlers and the audited
        # native vector arithmetic shared by particle expressions.
        from particle_curves import Machine
        return vector(Machine({'defaults':[]}, {}, 0).evaluate(dict(op=op,arg=dict(op='constant',value=value))).tolist())
    if op in ('sin_rotations','cos_rotations'):
        # Installed Charm's rotation estimate, not radians or math.cos.
        def trig(v):
            v += .25 if op=='cos_rotations' else 0
            v -= math.floor(v+.5)
            wave=v*(-16*abs(v)+8)
            return wave*(.225*abs(wave)+.775)
        return [trig(v) for v in value]
    if op == 'wander':
        # Charm TfxBytecodeInterpreterHLSL.bytecode_op_wander, including its
        # polynomial pseudo-sine; using math.sin would change the source motion.
        def wave(v):
            v-=math.floor(v+.5)
            return v*(8-16*abs(v))
        a=[wave(value[0]*f+p) for f,p in zip((4.08,1.02,3/5.37,3/9.67),(.92,.33,.26,.54))]
        b=[wave(value[0]*f+p)*w for f,p,w in zip((1.83,3.09,.39,.87),(.12,.37,.16,.79),(.02,.02,.28,.28))]
        return [.5+sum(x*y for x,y in zip(a,b))]*4
    if op == 'gradient4':
        base,*rows,thresholds=expr['constants'];ends=thresholds[1:]+[1.]
        weights=[min(1,max(0,(v-t)/(e-t))) if e!=t else float(v>=t) for v,t,e in zip(value,thresholds,ends)]
        return vector([b+sum(x*w for x,w in zip(row,weights)) for b,row in zip(base,rows)])
    if op == 'gradient8':
        # Current C2ED10: the fourth interval joins the second knot vector;
        # epsilon-degenerate intervals are inclusive steps, not divisions.
        import numpy as np
        c=np.asarray(expr['constants'],dtype=np.float32);v=np.asarray(value,dtype=np.float32)
        weights=[]
        for knots,end in ((c[9],c[10,0]),(c[10],np.float32(1))):
            span=np.r_[knots[1:],end]-knots;offset=v-knots
            weights.append(np.clip(np.divide(offset,span,out=(offset>=0).astype(np.float32),where=np.abs(span)>np.float32(1e-4)),0,1))
        products=c[1:5]*weights[0]+c[5:9]*weights[1]
        return vector(c[0]+((products[:,0]+products[:,2])+(products[:,1]+products[:,3])))
    if op == 'spline8':
        c=expr['constants'];offset=4 if value[0]>=c[9][0] else 0
        return evaluate(dict(op='spline4',constants=c[offset:offset+4]+[c[9 if offset else 8]],
                             arg=dict(op='constant',value=value)),inputs)
    if op == 'spline4':
        c3,c2,c1,c0,thresholds = expr['constants']
        step = [int(v>=t) for v,t in zip(value,thresholds)]
        weights = [step[i]^step[i+1] for i in range(3)]+[step[3]]
        total = sum(((c3[i]*v+c2[i])*v*v+c1[i]*v+c0[i])*weights[i] for i,v in enumerate(value))
        return [total]*4
    raise ValueError(f'Unsupported expression {op}')


def compile_material(surface, strategy, *, damage_channel=None):
    stages = surface.get('material_inputs', {})
    programs = {name:decode(stage,strategy) for name,stage in stages.items()}
    result = dict(status='unsupported', programs=programs, runtime_ready=False)
    pixel, vertex = stages.get('Pixel',{}), stages.get('Vertex',{})
    mono=pixel.get('shader_sha256')==MONO_PIXEL_SHA
    affine=pixel.get('shader_sha256')==AFFINE_PIXEL_SHA
    flow=pixel.get('shader_sha256')==FLOW_PIXEL_SHA
    bow=pixel.get('shader_sha256')==BOW_PIXEL_SHA
    uv_transform=pixel.get('shader_sha256')==UV_PIXEL_SHA
    weighted=pixel.get('shader_sha256')==WEIGHTED_PIXEL_SHA
    if pixel.get('shader_sha256') not in (PIXEL_SHA,MONO_PIXEL_SHA,AFFINE_PIXEL_SHA,FLOW_PIXEL_SHA,BOW_PIXEL_SHA,UV_PIXEL_SHA,WEIGHTED_PIXEL_SHA) or vertex.get('shader_sha256') != VERTEX_SHA:
        return dict(result, reason='GPU bytecode is not a verified reticle program')
    if any(p['status']!='decoded' for p in programs.values()):
        return dict(result, reason='Unsupported material TFX')
    if pixel.get('buffer_slot')!=0 or vertex.get('buffer_slot')!=0:
        return dict(result, reason='Material parameter buffer is not cb0')
    textures = [t for t in surface['textures'] if t['stage']=='Pixel' and t['slot']==6]
    if len(textures)!=1: return dict(result, reason='Pixel texture slot 6 is missing or ambiguous')
    try:
        states=surface.get('render_states',{})
        blend=states.get('blend',{}).get('BlendDesc',[{}])[0]
        expected={'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,
                  'SourceAlphaBlend':2,'DestinationAlphaBlend':6,'AlphaBlendOperation':1,'RenderTargetWriteMask':15}
        if states.get('blend_enabled') is not True or any(blend.get(k)!=v for k,v in expected.items()):
            return dict(result,reason='Unsupported or unresolved source blend state')
        cb = [vector(v) for v in pixel['cbuffer']]
        outputs = programs['Pixel']['outputs']
        # Damage-type tint is constant for an equipped fixed-element weapon.
        # Reduce only a verified green-channel expression; keep the full TFX as evidence.
        bound_tint=False
        if (damage_channel is not None and pixel['shader_sha256']==PIXEL_SHA and '5' in outputs
                and any(v.get('key')=='49FCE899' for v in programs['Pixel']['inputs'])):
            cb[5]=evaluate(outputs['5']['expression'],{'49FCE899':[damage_channel]*4})
            if not all(math.isfinite(v) for v in cb[5]):raise ValueError('Non-finite reticle tint')
            outputs={k:v for k,v in outputs.items() if k!='5'}
            result['fixed_damage_input']=damage_channel
            bound_tint=True
        if any(str(i) in outputs for i in ((3,4,6) if mono else (3,4,5,6,7,9) if uv_transform else (3,6,7,8,10) if weighted else (3,5,6,8) if bow else (3,4,5,6,17,19) if flow else (3,4,5,6,8) if affine else (3,4,5,7))):
            return dict(result, reason='Static colour parameters are dynamically overridden')
        control = (dict(op='multiply',args=[outputs['4']['expression'],outputs['7']['expression']]) if bow
                   else outputs['5' if mono else '8' if uv_transform else '9' if weighted else '18' if flow else '7' if affine else '6']['expression'])
        if '15' in programs['Vertex']['outputs']:
            return dict(result,reason='Dynamic reticle depth offset is not supported')
        recipe = dict(program='d2_reticle_rg_mask_v1', texture=textures[0]['texture'],
            srgb=textures[0]['srgb'], red_tint=cb[4][:3], green_tint=cb[5][:3],
            opacity=cb[3][0], gain=cb[7][0], control=control,
            pixel_sha256=PIXEL_SHA, vertex_sha256=VERTEX_SHA,
            source_blend=surface.get('render_states'),
            vertex_depth_offset=vector(vertex['cbuffer'][15])[0])
        if mono:
            # PS 80CFB7A7 sums R and G with the same tint. B gates coverage.
            recipe.update(green_tint=cb[4][:3],gain=cb[6][0],pixel_sha256=MONO_PIXEL_SHA)
        if uv_transform:
            recipe.update(green_tint=cb[7][:3],gain=cb[9][0],pixel_sha256=UV_PIXEL_SHA,uv_transform=[cb[5][:3],cb[6][:3]])
        if weighted:
            recipe.update(program='d2_reticle_rgb_weighted_v1',red_tint=cb[6][:3],green_tint=cb[7][:3],
                blue_tint=cb[8][:3],alpha_weights=[cb[i][3]for i in (6,7,8)],gain=cb[10][0],pixel_sha256=WEIGHTED_PIXEL_SHA)
        if bow:
            # 80CF9712: the same source RG-mask arithmetic with an additional
            # arrow_load multiplier and shifted constant rows. The installed
            # source dictionary resolves 97394C37 uniquely to arrow_load.
            recipe.update(red_tint=cb[5][:3],green_tint=cb[6][:3],gain=cb[8][0],
                pixel_sha256=BOW_PIXEL_SHA,arrow_load_input=True,
                arrow_load_adapter='MC loaded-arrow boolean; native continuous nock input timing not recovered')
        if affine:
            # Shader 80CF6833: additive red bias, green color ramp and blue
            # alpha ramp; this is not the older two-color RG mask program.
            recipe.update(program='d2_reticle_rgb_affine_v1',opacity=1,gain=cb[8][0],
                affine=[cb[3][0],cb[3][1],cb[6][0],cb[6][1]],pixel_sha256=AFFINE_PIXEL_SHA)
        if flow:
            noise=[t for t in surface['textures'] if t['stage']=='Pixel' and t['slot']==7]
            if len(noise)!=1 or len(cb)!=34:raise ValueError('Flow reticle source layout')
            samplers={s['index']:s for s in pixel['samplers']}
            bindings={b['encoded_target']-32:b['expression']['index'] for b in programs['Pixel']['bindings'] if b['kind']=='sampler'}
            sampler=samplers[bindings[2]]
            if any(sampler[k] not in (1,3) for k in ('address_u','address_v')):raise ValueError('Unsupported flow sampler')
            recipe.update(program='d2_reticle_rgb_flow_v1',opacity=1,gain=cb[19][0],
                affine=[cb[3][0],cb[3][1],cb[17][0],cb[17][1]],pixel_sha256=FLOW_PIXEL_SHA,
                flow_texture=noise[0]['texture'],flow_srgb=noise[0]['srgb'],
                flow_wrap=[sampler['address_u']==1,sampler['address_v']==1],
                flow_color=cb[6][:3],flow_parameters=cb[7:17],
                dynamic_parameters={k:v['expression'] for k,v in outputs.items() if 7<=int(k)<=16},
                motion_input='0E36F79F: source saturate(look+movement); MC normalized look/movement adapter',
                frame_input='elapsed MC world seconds; native frame epoch not reproduced')
        channels = [v for v in programs['Pixel']['inputs'] if v['kind']=='object_channel']
        if bound_tint:channels=[c for c in channels if c['key']!='49FCE899']
        ads = any(c['name']=='parent.fp_iron_sight' for c in channels) and all(c['key'] in ({'79FD498A','97394C37'} if bow else {'79FD498A','0E36F79F'} if flow else {'79FD498A'}) for c in channels)
        samples = [dict(input=x, control=evaluate(control,{'79FD498A':[x]*4,**({'97394C37':[1]*4} if bow else {})}))
                   for x in (0,.5,.98,.99,.995,1)] if ads else []
        return dict(result,status='decoded',recipe=recipe,ads_channel_identified=ads,control_samples=samples,
            unresolved=['Reticle external visibility texture (t7), supplied by engine',
                        'Reticle/View projection and eye offsets',
                        'Frame exposure and UiHdrTransform runtime values'],
            note='Pixel RGB mask math decoded; display placement and engine inputs are not supplied by this material.')
    except (KeyError,IndexError,ValueError) as error:
        return dict(result,reason=f'Incomplete material contract: {error}')


def shade(recipe, rgba, control, visibility, exposure, hdr, *, flow_samples=None, flow_parameters=None):
    """Reference PS evaluator. Inputs are mandatory, no inferred engine defaults.

    rgba is the texture sample in source SRV space (already linear if sRGB).
    visibility is t7.y. hdr is the five UiHdrTransform scalars in cb0[8..12].
    The returned RGB is the original shader output, before framebuffer blending.
    """
    if (int(visibility)&7)<4: return [0.,0.,0.,0.]
    r,g,b,_=vector(rgba); control=vector(control)
    if recipe['program'] in ('d2_reticle_rgb_affine_v1','d2_reticle_rgb_flow_v1'):
        bias,scale,alpha_bias,alpha_scale=recipe['affine']
        coverage=min(1,max(0,alpha_bias+alpha_scale*min(1,max(0,b))))*control[3]
        if coverage<1e-6:return [0.,0.,0.,0.]
        additional=[0.]*3
        if recipe['program']=='d2_reticle_rgb_flow_v1':
            if flow_samples is None or flow_parameters is None:raise ValueError('Missing source flow samples/parameters')
            total=sum(flow_parameters[k][0]+flow_parameters[k][1]*v for k,v in zip((3,6,9),flow_samples))*flow_parameters[0][0]
            additional=[v*total for v in recipe['flow_color']]
        rgb=[(bias+scale*r+recipe['red_tint'][i]+recipe['green_tint'][i]*min(1,max(0,g))+additional[i])*control[i]*recipe['gain']*exposure*coverage for i in range(3)]
    elif recipe['program']=='d2_reticle_rgb_weighted_v1':
        coverage=sum(x*y for x,y in zip((r,g,b),recipe['alpha_weights']))*control[3]
        rgb=[(recipe['red_tint'][i]*r+recipe['green_tint'][i]*g+recipe['blue_tint'][i]*b)*control[i]*recipe['gain']*exposure*coverage for i in range(3)]
    else:
        coverage=b*control[3]
        rgb=[(recipe['red_tint'][i]*r+recipe['green_tint'][i]*g)*control[i]*recipe['gain']*exposure*coverage for i in range(3)]
    a,scale,gamma,pq,brightness=hdr
    if scale>0: rgb=[max(0,v/scale)**(1/gamma) for v in rgb]
    if a>0:
        rgb=[max(0,max(0,v)**gamma*a*brightness) for v in rgb]
        if pq>0:
            rows=((.627399981,.329299986,.0432999991),(.0691,.919499993,.0114000002),(.0164000001,.0879999995,.895600021))
            transformed=[sum(x*y for x,y in zip(row,rgb))*pq*.0001 for row in rows]
            rgb=[((.8359375+18.8515625*v**.159301758)/(1+18.6875*v**.159301758))**78.84375 for v in transformed]
    return rgb+[coverage*min(1,max(0,recipe['opacity']))]
