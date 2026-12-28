"""Latest weapon-owned object channel graph, preserving feedback and providers.

Only acyclic expressions over explicitly bound engine leaves may be lowered.
A feedback edge is not a request to recursively evaluate or substitute zero.
"""
import math
import struct
from pathlib import Path
from source_motion import read, sha, write
from reticle_material import evaluate

# Naming evidence is not a runtime binding. In particular, error_fraction's
# matching FNV name does not recover the engine's accuracy-cone calculation.
NAMES = {'32CC5402': 'rounds_loaded', '59E4FF8D': 'weapon_firing',
         'F061CA4E': 'error_fraction', '2292BDBC': 'recoil_fraction', '1067404C':'targeting_state'}
RUNTIME_BINDINGS = {'32CC5402', '59E4FF8D', '7AA347DD', '6A1C27EE', '2814F006', 'BB5A90E4',
                    '1067404C', '7B8F8685'}
RENDER_BINDINGS = {'79FD498A', '9F7F13A9', '64590948'}


def decode(code, constants, inputs):
    stack = []; pos = 0
    def pop():
        if not stack: raise ValueError('Object expression stack underflow')
        return stack.pop()
    while pos < len(code):
        op = code[pos]; pos += 1
        if op in (0x42, 0x4a, 0x4c, 0x29):
            if pos == len(code): raise ValueError('Truncated object operand')
            index = code[pos]; pos += 1
            if op == 0x42:
                if index >= len(constants): raise ValueError('Object constant index')
                stack.append(dict(op='constant', value=constants[index]))
            elif op == 0x4a:
                if index >= len(inputs): raise ValueError('Object input index')
                stack.append(dict(op='input', kind='object_channel', key=inputs[index]))
            elif op == 0x29:
                stack.append(dict(op='swizzle', components=[(index >> s) & 3 for s in (6,4,2,0)], arg=pop()))
            else:
                result = pop()
                if index or stack or pos != len(code): raise ValueError('Unsupported object output layout')
                return result
        elif op == 0x2a: stack.append(dict(op='saturate', arg=pop()))
        elif op == 0x28: stack.append(dict(op='swizzle', components=[0]*4, arg=pop()))
        elif op == 0x1a: stack.append(dict(op='floor',arg=pop()))
        elif op in (0x45,0x46,0x47):
            if pos==len(code):raise ValueError('Truncated object curve operand')
            index=code[pos];pos+=1;count=5 if op==0x45 else 10
            if index+count>len(constants):raise ValueError('Object curve constants outside buffer')
            if op==0x47:
                # Current 245048 object VM 446235 calls C2EBB0 with the
                # preceding stack value as fallback and the top as curve x.
                curve=pop();fallback=pop()
                stack.append(dict(op='spline8_chain',constants=constants[index:index+count],args=[fallback,curve]))
            else:stack.append(dict(op='spline4' if op==0x45 else 'spline8',constants=constants[index:index+count],arg=pop()))
        elif op == 0x0a:
            # Current object VM 443BEA compares top < previous and inverts
            # that mask. This is not TFX opcode 0x0a / less_than.
            b = pop(); a = pop()
            stack.append(dict(op='not_less_than', args=[b,a]))
        elif op in (1,2,3,0x08,0x0f):
            b = pop(); a = pop()
            # Current245114 56E8C2 MINPS keeps previous/top operand order.
            stack.append(dict(op={1:'add',2:'subtract',3:'multiply',0x08:'min',0x0f:'cubic'}[op], args=[a,b]))
        else: raise ValueError(f'Unsupported object opcode {op:#x}')
    raise ValueError('Object expression has no output')


def component(data, tag):
    def value(fmt, at):
        if at < 0 or at+struct.calcsize(fmt)>len(data): raise ValueError('Object field out of bounds')
        return struct.unpack_from('<'+fmt, data, at)[0]
    def array(at, schema, width):
        count = value('I', at)
        if not count: return []
        header = at+8+value('q', at+8)
        if value('I',header-4)!=0x80809FB8 or value('Q',header)!=count or value('I',header+8)!=schema:
            raise ValueError('Object array schema mismatch')
        start = header+16
        if count > len(data)//width or start+count*width>len(data): raise ValueError('Object array out of bounds')
        return [start+i*width for i in range(count)]
    body = 24+value('q',24)
    if value('I',body-4)!=0x80809597: raise ValueError('Not a channel component')
    rows = array(body+0x148,0x808095A9,112)
    hashes = [f'{value("I",p):08X}' for p in rows]
    if len(set(hashes)) != len(hashes): raise ValueError('Duplicate channel identity')
    tables = {}
    for field, name in ((0x168, 'local'), (0x178, 'parent'), (0x188, 'external')):
        entries = []
        for p in array(body+field, 0x808095A8, 12):
            namespace, key, index = struct.unpack_from('<III', data, p)
            if index >= len(rows): raise ValueError('Channel namespace index out of bounds')
            key = f'{key:08X}'
            # The parent table can alias a differently named local channel.
            if name != 'parent' and hashes[index] != key:
                raise ValueError('Channel namespace identity mismatch')
            entries.append(dict(offset=p, namespace=f'{namespace:08X}', hash=key,
                                channel_index=index, target_hash=hashes[index]))
        tables[name] = entries
    channels = {}
    for i,p in enumerate(rows):
        refs = [value('I',a) for a in array(p+56,0x80800007,4)]
        if any(r>=len(rows) for r in refs): raise ValueError('Object dependency out of bounds')
        code = bytes(data[a] for a in array(p+8,0x80800009,1))
        constants = [list(struct.unpack_from('<4f',data,a)) for a in array(p+24,0x80800090,16)]
        if any(not math.isfinite(v) for row in constants for v in row): raise ValueError('Nonfinite object constant')
        channel = dict(index=i,offset=p,hash=hashes[i],name=NAMES.get(hashes[i]),
                       inputs=[hashes[r] for r in refs],bytecode=code.hex(),constants=constants,
                       descriptor_hex=data[p+40:p+112].hex(),
                       dependency_mask_words=[value('I',a) for a in array(p+80,0x8080000B,4)])
        first, last, link = struct.unpack_from('<BBH', data, p+104)
        # SK2999 005814B0 interprets these as output propagation, not engine
        # parameter IDs. Preserve the original bytes and link semantics.
        channel['forwarding'] = dict(property_first=first, property_last=last,
            property_range_empty=first>last, namespace_entry=link,
            source_abi='SK2999 005814B0; latest table structure verified')
        if link != 0xffff:
            if link >= len(tables['local']): raise ValueError('Channel forwarding index out of bounds')
            channel['forwarding']['entry'] = tables['local'][link]
        channel['runtime_binding_available'] = hashes[i] in RUNTIME_BINDINGS
        relative=value('q',p+96)
        if relative:
            at=p+96+relative
            channel['interpolation']=dict(offset=at,schema=f'{value("I",at-4):08X}',
                mode=value('I',at),state_index=value('i',at+4),
                initial=[value('f',at+8+i*4) for i in range(4)],
                rise=value('f',at+24),fall=value('f',at+28))
            # The object channel header has a state-slot index at +4. The
            # remaining descriptor has the same extension/coefficients as the
            # recovered animation parameter kernels; acceleration starts +28,
            # after its reset-velocity flag, not at the linear rate offsets.
            from source_parameter_interpolation import decode_interpolator
            normalized=bytearray(data);normalized[at+4:at+8]=bytes(4)
            try:
                spec=decode_interpolator(normalized,at,channel['interpolation']['schema'])
                if spec:
                    spec['object_state_index']=channel['interpolation']['state_index']
                    spec['original_descriptor_hex']=data[at:at+len(bytes.fromhex(spec['bytes_hex']))].hex()
                    channel['interpolation']['spec']=spec
            except ValueError as e:channel['interpolation']['decode_gap']=str(e)
        if code:
            try: channel.update(status='decoded',expression=decode(code,constants,channel['inputs']))
            except ValueError as e: channel.update(status='unsupported',reason=str(e))
        else: channel['status']='engine_leaf'
        channels[hashes[i]]=channel
    return dict(component=tag,sha256=sha(data),channels=channels,namespace_tables=tables)


def load(root):
    """Use only components explicitly owned by this weapon's exported pattern."""
    source=Path(root)/'source';result=[]
    for row in read(source/'components.json'):
        tag=row['hash'];path=source/'raw'/f'{tag}.bin'
        if not path.exists():continue
        data=path.read_bytes()
        if len(data)<32:continue
        body=24+struct.unpack_from('<q',data,24)[0]
        if body<4 or body>len(data) or struct.unpack_from('<I',data,body-4)[0]!=0x80809597:continue
        meta=read(path.with_suffix('.json'))
        if sha(data).lower()!=meta['sha256'].lower():raise ValueError('Object component SHA mismatch')
        result.append(component(data,tag))
    return result


def lower(graph, key, bindings, active=()):
    if key in active: raise ValueError('Stateful feedback: '+' -> '.join((*active,key)))
    row=graph['channels'][key]
    if row['status']=='engine_leaf':
        if key not in bindings:raise ValueError('Unbound engine leaf '+key)
        return dict(op='input',kind='object_channel',key=bindings[key])
    if row['status']!='decoded':raise ValueError(row['reason'])
    def replace(node):
        if node['op']=='input':return lower(graph,node['key'],bindings,(*active,key))
        return {k:replace(v) if k=='arg' else [replace(x) for x in v] if k=='args' else v for k,v in node.items()}
    return replace(row['expression'])


def lower_render_inputs(graph, key):
    """Inline a proven stateless source path to existing per-render providers.

    These providers are supplied by the renderer after the fixed-clock graph.
    Putting an alias into that graph would instead read an absent/stale value.
    Never erase an original interpolator or feedback state while lowering.
    """
    visited={}
    def channel(current, active=()):
        if current in active:raise ValueError('Stateful feedback: '+' -> '.join((*active,current)))
        row=graph['channels'][current]
        if row.get('interpolation'):raise ValueError('Render lowering would bypass interpolation '+current)
        visited[current]=dict(hash=current,index=row.get('index'),offset=row.get('offset'),
            status=row['status'],bytecode=row.get('bytecode'),inputs=row.get('inputs',[]))
        if row['status']=='engine_leaf':
            if current not in RENDER_BINDINGS:raise ValueError('Unbound render provider '+current)
            return dict(op='input',kind='object_channel',key=current)
        if row['status']!='decoded':raise ValueError(row['reason'])
        def bind(node):
            if node['op']=='input':
                if node.get('kind')!='object_channel':raise ValueError('Unbound render extern')
                return channel(node['key'],(*active,current))
            return {k:bind(v) if k=='arg' else [bind(x) for x in v] if k=='args' else v for k,v in node.items()}
        return bind(row['expression'])
    expression=channel(key)
    return expression,dict(channel=key,component=graph['component'],sha256=graph['sha256'],
        channels=list(visited.values()),expression=expression,
        interpolation_bypassed=False,source_producer_recovered=True,
        binding='Original stateless source expression -> existing per-render input; no new native provider inferred')


def ammo_constants(root, keys, expression):
    """Compile proven ammo dependence; unknown firing feedback stays explicit."""
    graphs=load(root);curves={};evidence=[]
    write(Path(root)/'converted/source_object_channels.json',dict(
        schema=1,components=graphs,engine_adapters={'32CC5402':'MC magazine plus chamber'},
        feedback_scheduler_verified=False))
    for key in sorted(keys):
        owners=[g for g in graphs if key in g['channels']]
        if len(owners)!=1:continue
        graph=owners[0]
        try: ast=lower(graph,key,{'32CC5402':'rounds_loaded'})
        except ValueError:continue
        # A bounded exact integer LUT: require a structurally clamped source
        # input before allowing a constant tail. Endpoint sampling is no proof.
        if not _clamped_ammo(ast):continue
        values=[]
        for rounds in range(257):
            inputs={k:[0.]*4 for k in keys}
            inputs[key]=evaluate(ast,{'rounds_loaded':[float(rounds)]*4})
            values.append(evaluate(expression,inputs))
        curves[key]=values
        evidence.append(dict(channel=key,component=graph['component'],sha256=graph['sha256'],
                             expression=ast,engine_adapter='MC magazine plus chamber -> rounds_loaded'))
    if len(curves)>1:raise ValueError('Multiple ammo channels require joint evaluation')
    return next(iter(curves.values()),None),evidence


def compile_runtime(root,layers,proof):
    """Source graph with an explicit fixed-clock / shot-event MC adapter."""
    graphs=load(root);selected={};constants={};failures=[]
    from source_bow_native_inputs import discover as discover_bow
    bow=discover_bow(root)
    from source_spin_inputs import discover as discover_spin
    spin=discover_spin(root,graphs)
    from source_bow_actor_direction import discover as discover_actor
    actor=discover_actor(root,graphs) if bow else None
    from source_scalar_material_inputs import discover as discover_scalar
    scalar=discover_scalar(root,graphs)
    scalar_keys={p['hash'] for p in scalar['properties']} if scalar else set()
    bindings=RUNTIME_BINDINGS|({'8C2B3422','F7B1BF03','E0DE5647'} if bow else set())|({'BF74EA1A'} if spin else set())|({'50BC8D0A'} if actor else set())|scalar_keys
    by_material={p['material']:p for p in proof}
    allowed={'input','constant','swizzle','saturate','add','subtract','multiply','divide','cubic','lerp','mad','spline4','spline8','spline8_chain','gradient4','gradient8','merge','floor','negate','not_less_than'}
    def inputs(n):
        if n['op'] not in allowed:raise ValueError('Unsupported runtime object operator '+n['op'])
        if n['op']=='input':
            if n.get('kind')!='object_channel':raise ValueError('Unbound engine extern')
            return {n['key']}
        return set().union(*(inputs(x) for x in n.get('args',[])),inputs(n['arg']) if 'arg' in n else set())
    def collect(g,key,out):
        if key in out:return
        c=g['channels'][key];out[key]=c
        if c['status']=='engine_leaf':
            if key not in bindings:raise ValueError('Unbound engine channel '+key)
        elif c['status']=='decoded':
            inputs(c['expression'])
            for k in c['inputs']:collect(g,k,out)
        else:raise ValueError(c['reason'])
        if 'interpolation' in c:
            t=c['interpolation']
            mode=t.get('mode',0);spec=t.get('spec')
            if (not spec or mode not in range(1,8) or t.get('schema')!=f'{0x808095BB-mode:08X}'
                    or spec.get('mode')!=mode or t['state_index'] < -1 or any(v!=0 for v in t['initial'])):
                raise ValueError('Unsupported channel interpolation '+key)
    for layer in layers:
        mode=layer['program'];gain={'d2_body_band_depth_v1':17,'d2_body_band_v1':15,'d2_body_gear_add_v1':9,'d2_body_gear_depth_v1':23}.get(mode)
        if mode=='d2_lens_gear_pattern_v1' and layer.get('gear_variant',0)>=17:
            evidence=by_material[layer['material']]
            neutral={n['key'] for n in evidence.get('adapter',{}).get('neutral_object_inputs',[]) if n.get('kind')=='object_channel'}
            bound={};unbound={};render_aliases={};resolved=set()
            for slot,output in evidence.get('tfx',{}).get('outputs',{}).items():
                original=output['expression'];used={};inline={}
                def bind(n):
                    if n['op']=='input':
                        if n.get('kind')=='object_channel':
                            key=n['key']
                            if key in RENDER_BINDINGS:return n
                            # This is the already declared elemental adapter,
                            # not a newly inferred engine provider. Rebinding
                            # a charge-dependent output must keep its original
                            # compiler-selected MC element in the same AST.
                            element=evidence.get('adapter',{}).get('element_channel',{})
                            if key in element:
                                value=element[key]
                                if key!='49FCE899' or not isinstance(value,(int,float)) or not math.isfinite(value):
                                    raise ValueError('Unverified material scalar adapter '+key)
                                return dict(op='constant',value=[float(value)]*4)
                            owners=[g for g in graphs if key in g['channels']]
                            if len(owners)==1:
                                candidate={}
                                try:collect(owners[0],key,candidate)
                                except ValueError as e:
                                    try:
                                        lowered,alias=lower_render_inputs(owners[0],key)
                                        inputs(lowered)
                                    except (KeyError,ValueError):pass
                                    else:
                                        inline[key]=alias
                                        return lowered
                                    if key not in neutral:raise
                                    unbound[key]=str(e);return dict(op='constant',value=[0.]*4)
                                if used and used['component']!=owners[0]['component']:raise ValueError('Multiple source shader graph owners')
                                used.setdefault('component',owners[0]['component']);used.setdefault('sha256',owners[0]['sha256']);used.setdefault('channels',{}).update(candidate)
                                return n
                            if key in neutral:
                                unbound[key]='No owned source provider';return dict(op='constant',value=[0.]*4)
                            raise ValueError('Missing source provider '+key)
                        if n.get('kind')=='float' and n.get('extern')==1 and n.get('index')==8:
                            return dict(op='constant',value=[0.]*4) # existing explicit MC frame adapter
                        if n.get('kind')=='float' and n.get('extern')==1 and n.get('index') in (0,1):return n
                        if n.get('kind')=='global_channel' and n.get('key')=='25':return dict(op='constant',value=[0.]*4)
                        if layer.get('gear_variant')==59 and n.get('kind')=='global_channel' and n.get('key')=='7':return dict(op='constant',value=[0.]*4)
                        raise ValueError('Material input needs the time/extern evaluator')
                    return {k:bind(v) if k=='arg' else [bind(x) for x in v] if k=='args' else v for k,v in n.items()}
                try:
                    expression=bind(original)
                    if not used and not inline:continue
                    def timed(n):return (n.get('kind')=='float' and n.get('extern')==1 and n.get('index') in (0,1)) or any(timed(x) for x in n.get('args',[])) or ('arg'in n and timed(n['arg']))
                    # Native arrow TFX intentionally yields infinite slopes
                    # for collapsed bands. Preserve IEEE arithmetic through
                    # the material evaluator; do not invent nonzero widths.
                    is_timed=timed(expression) or layer.get('gear_variant')==46
                    if not is_timed:inputs(expression)
                    if used:
                        if selected and selected['component']!=used['component']:raise ValueError('Multiple runtime channel owners')
                        selected.setdefault('component',used['component']);selected.setdefault('sha256',used['sha256']);selected.setdefault('channels',{}).update(used['channels'])
                        resolved.update(used['channels'])
                    if is_timed:
                        layer.setdefault('time_constants',{})[slot]=expression;layer.get('object_constants',{}).pop(slot,None)
                    else:
                        layer.setdefault('object_constants',{})[slot]=expression;layer.get('time_constants',{}).pop(slot,None)
                    bound[slot]=expression
                    for key,alias in inline.items():
                        render_aliases.setdefault(key,dict(**alias,output_slots=[]))['output_slots'].append(slot)
                except (KeyError,ValueError) as e:
                    if used or inline:failures.append(dict(material=layer['material'],slot=slot,reason=str(e)))
            if bound:
                constants[layer['material']]=sorted(bound,key=int)
                evidence['runtime_object_slots']=sorted(bound,key=int)
                evidence['unresolved_object_inputs_retained_as_neutral']=unbound
                evidence['runtime_bound_object_inputs']=sorted(resolved|render_aliases.keys())
                initialized=sorted(resolved & scalar_keys)
                if initialized:
                    evidence['source_scalar_initialization']=dict(
                        channels=initialized,original_typed_initialization_recovered=True,
                        dynamic_writer_recovered=False,
                        boundary='Authored initial value is installed once; subsequent source state publication is not recovered.')
                adapter=evidence.get('adapter',{})
                if 'neutral_object_inputs' in adapter:
                    adapter['neutral_object_inputs']=[n for n in adapter['neutral_object_inputs'] if n.get('key') not in resolved|render_aliases.keys()]
                if render_aliases:
                    evidence['source_render_input_aliases']=list(render_aliases.values())
                    vertex=evidence.get('source_vs_deformation')
                    if vertex:
                        vertex_keys={i.get('key') for i in vertex.get('tfx',{}).get('inputs',[]) if i.get('kind')=='object_channel'}
                        vertex['resolved_provider_aliases']=[v for k,v in render_aliases.items() if k in vertex_keys]
                        if vertex.get('constant_count')==6 and 'D9C46BC4' in render_aliases:
                            vertex['remaining']=(['D9ED22AC original native producer; its explicit zero is not original gameplay parity']
                                if vertex.get('runtime_enabled') else
                                ['D9ED22AC provider and dynamic six-constant G/B VS execution; D9C46BC4 source alias resolved, vertex consumer not yet enabled'])
            continue
        slots=[str(gain)] if gain is not None else ['39','41'] if mode=='d2_gear_flow_v1' else ['19'] if mode=='d2_lens_gear_pattern_v1' and layer.get('gear_variant')==15 else ['14'] if mode=='d2_lens_gear_pattern_v1' and layer.get('gear_variant')==16 else []
        if not slots:continue
        try:
            expr={s:by_material[layer['material']]['tfx']['outputs'][s]['expression'] for s in slots}
            keys=set().union(*(inputs(n) for n in expr.values()))-{'79FD498A'}
            owners=[g for g in graphs if keys<=g['channels'].keys()]
            if len(owners)!=1:raise ValueError('Missing or ambiguous channel owner')
            g=owners[0];local={}
            for k in keys:collect(g,k,local)
            if selected and selected['component']!=g['component']:raise ValueError('Multiple runtime channel owners')
            selected.setdefault('component',g['component']);selected.setdefault('sha256',g['sha256']);selected.setdefault('channels',{}).update(local)
            layer['object_constants']=expr;constants[layer['material']]=slots
        except (KeyError,ValueError) as e:failures.append(dict(material=layer['material'],reason=str(e)))
    if not selected:return None,failures
    selected['channels']=sorted(selected['channels'].values(),key=lambda c:c['index'])
    if bow:selected['bow_charge']=bow
    if actor and any(c['hash']=='50BC8D0A' for c in selected['channels']):selected['actor_direction']=actor
    if spin and any(c['hash']=='BF74EA1A' for c in selected['channels']):selected['spin_input']=spin
    if scalar:
        properties=[p for p in scalar['properties'] if p['hash'] in {c['hash'] for c in selected['channels']}]
        if properties:selected['scalar_initialization']=dict(scalar,properties=properties)
    selected['adapter']=dict(reference='SK2999 00585F90 / 00599140; latest descriptor ABI adaptation',
        clock_hz=60,weapon_firing='successful shot pulse by default; a source native_material_firing profile supplies its verified held/release/accepted-shot lifecycle when present',
        rounds_loaded='MC magazine plus chamber',latest_native_execution_verified=False)
    if any(c['hash']=='7AA347DD' for c in selected['channels']):
        selected['adapter']['charge_input']=dict(
            channel='7AA347DD', source_name='weapon_charge_fraction',
            mapping='existing accepted MC charge request elapsed / current attribute-and-perk charge duration; remote uses matching server charge session',
            source_producer_recovered=bool(bow),
            ownership='current player/entity, world, held slot and weapon instance; cancellation/discharge clears local request, local release freezes its accepted fraction until discharge; remote release ends its server charge session',
            scope='Current native getters 5/7/8/9 with owned duration and cancellation coefficients; MC input lifecycle adapter' if bow else 'Only this original leaf is supplied; sibling native charge/arrow providers remain unbound')
    if any(c['hash']=='6A1C27EE' for c in selected['channels']):
        selected['adapter']['sword_inputs']=dict(equipped='actual held source sword',melee_energy='synchronized MC sword guard energy divided by capacity',extra_blade_channel_BB5A90E4='zero: native optional external override unavailable')
    if any(c['hash']=='1067404C' for c in selected['channels']):
        from source_rocket_tracking import targeting_encoding
        selected['adapter']['rocket_targeting']=dict(targeting_state='original inactive 0, acquiring .5, acquired 1; MC dwell/LOS policy',
            encoding=targeting_encoding(),marked_target_count_7B8F8685='004D1500 persistent target-list count +5C0 -> +AD4, getter 004D2E40; actual current MC locked targets, not launched missile count',native_scalar_enum_verified=True,
            weapon_firing='native_material_firing owned providers and current 006EE6C0 phase1 predicate; each authoritative bolt advances the phase, not a one-step pulse',
            evidence='80CEDCE5 CF0637C7=1067404C+7B8F8685; 80CEDCE3 selector54 get_targeting_state_channel')
    write(Path(root)/'converted/source_object_runtime.json',dict(**selected,material_constants=constants,gaps=failures))
    return selected,failures


def _clamped_ammo(node):
    # Supported source shape: outer swizzles/saturates/identity polynomial
    # around saturate(rounds_loaded.x * positive constant >= 1/256).
    if node['op'] in ('swizzle','saturate'):return _clamped_ammo_inner(node)
    return False


def _clamped_ammo_inner(n):
    if n['op']=='saturate' and n['arg']['op']=='multiply':
        a,b=n['arg']['args']
        if a.get('op')=='swizzle' and a.get('components')==[0]*4:a=a['arg']
        return (a.get('op')=='input' and a.get('key')=='rounds_loaded' and b.get('op')=='constant'
                and len(b['value'])==4 and all(v==0 or v>=1/256 for v in b['value']))
    if n['op'] in ('swizzle','saturate'):return _clamped_ammo_inner(n['arg'])
    if n['op']=='cubic' and n['args'][1].get('op')=='constant':return _clamped_ammo_inner(n['args'][0])
    return False
