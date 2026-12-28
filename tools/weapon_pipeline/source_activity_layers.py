"""Owned activity layer plans and the original pose-space/compositor consumers.

Activity weights, clip choices and primary sample frames are explicit caller
inputs. This module does not invent a gameplay activity producer. Secondary
layers resolve their clips through the bank pool; their hash64 points to the
coordinate configuration, not to an animation. Missing conditions fail closed.
"""
import math
import struct
from pathlib import Path
from inspect_clips import array, inspect
from source_layer_selection import typed_array
from source_motion import read, sha


def parameter(data,at):
    index,space=struct.unpack_from('<HB',data,at)
    if index==65535:return None
    if space not in (0,1):raise ValueError('Unknown parameter namespace')
    return f'{space}:{index}'


class ActivityAssets:
    def __init__(self,root):
        self.root=Path(root);self.raw={};self.hash64={}
        for folder in ('player_motion','player_layers'):
            link=self.root/'source'/folder/'hash64_links.json'
            if link.exists():
                for row in read(link):
                    old=self.hash64.setdefault(row['hash64'],row['target'])
                    if old!=row['target']:raise ValueError('Conflicting hash64 owner')
        out=self.root/'converted'
        self.discovery=read(out/'player_motion_discovery.json')['resources']
        self.layer_discovery=read(out/'source_player_layer_discovery.json')
        self.table=self.load(self.layer_discovery['reference']['target'])
        self.bank=self.load(self.discovery['bank']['tag'])
        self.pool=[]
        for at in typed_array(self.bank,8,16,0x80808BDF):
            h=f'{struct.unpack_from("<Q",self.bank,at+8)[0]:016X}'
            self.pool.append(dict(offset=at,hash64=h,clip=self.hash64[h]))
        self.ids=[f'{struct.unpack_from("<I",self.bank,p)[0]:08X}'
                  for p in typed_array(self.bank,72,4,0x80808AEA)]
        self.routes=read(out/'source_action_layer_routes.json')
        from source_activity_dispatch import annotate_names
        annotate_names(self.routes['actions'])
        candidates=list((out/'native').glob('*player_selectors.json'))
        if len(candidates)!=1:raise ValueError('Expected one owned player selector report')
        self.selectors=read(candidates[0])
        annotate_names(self.selectors['actions'])
        self.registry={int(k):v for k,v in self.selectors['token_registry'].items()}
        self.fixed={int(k):v for k,v in self.selectors['source_context'].items()}
        self.primary=typed_array(self.table,8,32,0x808028F9)
        self.secondary=typed_array(self.table,24,24,0x808028F6)

    def load(self,tag):
        if tag not in self.raw:
            paths=[p for folder in ('player_motion','player_layers')
                   if (p:=self.root/'source'/folder/'raw'/(tag+'.bin')).exists()]
            if not paths:raise FileNotFoundError(tag)
            blobs=[p.read_bytes() for p in paths]
            if any(x!=blobs[0] for x in blobs):raise ValueError('Conflicting source clip '+tag)
            self.raw[tag]=blobs[0]
        return self.raw[tag]

    def descriptor(self,kind,index):
        at=(self.primary if kind=='primary' else self.secondary)[index]
        name=f'{struct.unpack_from("<I",self.table,at+16)[0]:08X}'
        lid=struct.unpack_from('<H',self.table,at+20)[0]
        if lid>=len(self.ids) or self.ids[lid]!=name:
            raise ValueError('Descriptor layer ID disagrees with bank name catalog')
        return dict(descriptor_offset=at,name_hash=name,layer_id=lid,
                    flags=self.table[at+22],family=kind,layer_index=index)

    def conditions(self,node,context):
        result=[]
        for at in typed_array(self.table,node,8,0x8080290B):
            dimension,token=struct.unpack_from('<II',self.table,at)
            entry=self.registry.get(dimension,{}).get(context.get(dimension))
            result.append(dict(dimension=dimension,token=f'{token:08X}',
                input=context.get(dimension),matches=None if entry is None else f'{token:08X}' in entry['ancestors']))
        return result

    def node(self,at,secondary=False):
        data=self.table
        pool=[]
        for p in typed_array(data,at+16,8,0x8080290C):
            index,weight=struct.unpack_from('<If',data,p)
            if index>=len(self.pool):raise ValueError('Layer pool index outside owning bank')
            pool.append(dict(index=index,choice_weight=weight,**self.pool[index]))
        result=dict(offset=at,pool=pool,weight_mode=data[at+32],
            literal_weight=struct.unpack_from('<f',data,at+36)[0],
            weight_parameter=parameter(data,at+40))
        if secondary:
            h=f'{struct.unpack_from("<Q",data,at+64)[0]:016X}'
            tag=self.hash64[h];config=self.load(tag)
            p=16+struct.unpack_from('<q',config,16)[0]
            if p<4 or p+20>len(config):raise ValueError('Pose-space configuration offset')
            schema=struct.unpack_from('<I',config,p-4)[0]
            mode=struct.unpack_from('<I',config,p)[0]
            if schema!=0x80808B1B or mode!=1:
                raise ValueError(f'Unsupported coordinate configuration {schema:08X}/{mode}')
            result.update(vector_parameter=parameter(data,at+50),input_kind=data[at+48],
                coordinate=dict(tag=tag,hash64=h,sha256=sha(config),offset=p,
                    schema=f'{schema:08X}',mode=mode,ranges=list(struct.unpack_from('<4f',config,p+4))),
                instance_scope='state_shared' if data[at+52] else 'action_instance',
                latest_coordinate_loader_executed=False)
        else:
            from source_layer_driver import decode_time
            result.update(time_parameter=parameter(data,at+54),
                driver_hex=data[at+32:at+72].hex(),
                clock=decode_time(data,at),
                clip=self.hash64[f'{struct.unpack_from("<Q",data,at+72)[0]:016X}'])
        return result

    def plan(self,action,bank_row,conditions=None):
        matches=[c for a in self.routes['actions'] if action in a['names'] or action==a['action_hash']
                 for v in a['variants'] for c in v['choices'] if c['bank_row']==bank_row]
        if not matches:raise ValueError('No owned action bank-row route')
        if len({c['route_index'] for c in matches})!=1:raise ValueError('Ambiguous bank-row route')
        choice=matches[0];context={**self.fixed,**{int(k):v for k,v in (conditions or {}).items()}}
        layers=[]
        for family,edges in (('primary',choice['clip_layers']),('secondary',choice['secondary_layers'])):
            for edge in edges:
                descriptor=self.descriptor(family,edge['layer_index'])
                groups=array(self.table,descriptor['descriptor_offset'],16)
                nodes=typed_array(self.table,groups[edge['group_index']],72 if family=='secondary' else 80,
                                  0x80802900 if family=='secondary' else 0x80802905)
                selected=None;status='no_match';proof=[]
                for at in nodes:
                    checks=self.conditions(at,context);proof.append(dict(offset=at,conditions=checks))
                    if any(c['matches'] is False for c in checks):continue
                    if any(c['matches'] is None for c in checks):status='unresolved_condition';break
                    selected=self.node(at,family=='secondary');status='resolved';break
                layers.append(dict(**descriptor,group_index=edge['group_index'],status=status,
                                   selected_node=selected,selection_trace=proof))
        return dict(action=action,bank_row=bank_row,clip=choice['clip'],layers=layers,
                    source_table_sha256=sha(self.table),base_activity_weight_source='caller',
                    primary_sample_time_source='caller',original_activity_producer_recovered=False)


class NativePoseSpace:
    """Execute original coordinate and 1D/2D pose sample selection routines."""
    def __init__(self,image):
        from check_source_activity_accumulator_native import NativeActivityAccumulator
        from check_source_parameter_interpolation_native import NativeInterpolation
        from unicorn import UC_HOOK_CODE
        # This constructor executes the verified SIMD static constructors and
        # supplies only verified CRT imports. Share that fully initialized VM.
        self.initialized=NativeInterpolation(image)
        self.vm=self.initialized.vm
        self.vm.call=NativeActivityAccumulator.call.__get__(self.vm)
        self.vm.raw_call=NativeActivityAccumulator.raw_call.__get__(self.vm)
        vm=self.vm;u=vm.uc;r=vm.reg;self.hooks=[]
        thunk=0x187e98e;code=bytes(u.mem_read(vm.base+thunk,6))
        if code[:2]!=b'\xff\x25':raise ValueError('atan2f thunk changed')
        iat=vm.base+thunk+6+struct.unpack_from('<i',code,2)[0]
        stub=vm.heap+0xff80;u.mem_write(stub,b'\xc3');u.mem_write(iat,struct.pack('<Q',stub))
        def atan2_hook(uc,address,size,user):
            f=lambda index:struct.unpack('<f',(uc.reg_read(getattr(r,'UC_X86_REG_XMM'+str(index)))&0xffffffff).to_bytes(4,'little'))[0]
            uc.reg_write(r.UC_X86_REG_XMM0,int.from_bytes(struct.pack('<f',math.atan2(f(0),f(1))),'little'))
        self.hooks.append(u.hook_add(UC_HOOK_CODE,atan2_hook,begin=stub,end=stub))
        self.clip=vm.heap+0x10000;u.mem_map(self.clip,0x100000)

    def coordinates(self,node,value):
        if len(value)!=4 or not all(math.isfinite(v) for v in value):raise ValueError('Expected finite float4')
        config=node['coordinate'];mode=config.get('consumer_mode')
        if mode is None:
            # Serialized payload kind is not proven to be the runtime virtual
            # dispatch index. A zero vector is invariant across the observed
            # coordinate consumers for ranges containing zero. Never turn an
            # authored nonzero vector into an assumed direction/angle mapping.
            if all(v==0 for v in value) and config['ranges'][0]<=0<=config['ranges'][1] and config['ranges'][2]<=0<=config['ranges'][3]:
                return [0.,0.]
            raise ValueError('Nonzero pose-space coordinate needs recovered postload consumer mode')
        if mode not in (1,2,3,4):raise ValueError('Coordinate mode requires unbound orientation context')
        vm=self.vm;data=bytearray(32);data[0]=node['input_kind'];data[1]=mode
        struct.pack_into('<4f',data,4,*config['ranges'])
        vm.uc.mem_write(vm.heap+0x8000,bytes(data));vm.uc.mem_write(vm.heap+0x8100,struct.pack('<4f',*value))
        vm.uc.mem_write(vm.heap+0x8200,bytes(16))
        vm.raw_call(0x1048cb0,(vm.heap+0x8000,vm.heap+0x8100,0,vm.heap+0x8200),(vm.heap+0x8204,))
        return list(struct.unpack('<2f',vm.uc.mem_read(vm.heap+0x8200,8)))

    def sample(self,raw,coordinates):
        from check_source_pose_layers_native import adapt_clip
        if len(coordinates)!=2 or not all(math.isfinite(x) for x in coordinates):raise ValueError('Invalid coordinates')
        adapted,header=adapt_clip(raw)
        if len(adapted)>0x100000:raise ValueError('Pose-space source exceeds native clip arena')
        vm=self.vm;vm.uc.mem_write(self.clip,adapted)
        vm.uc.mem_write(vm.heap+0x9000,bytes(64));vm.uc.mem_write(vm.heap+0x9040,struct.pack('<i',-1))
        vm.raw_call(0xc81810,(0,0,self.clip+16,3),(vm.heap+0x9000,vm.heap+0x9020,vm.heap+0x9040),
                    {0:coordinates[0],1:coordinates[1]})
        weights=struct.unpack('<3f',vm.uc.mem_read(vm.heap+0x9000,12))
        frames=struct.unpack('<3i',vm.uc.mem_read(vm.heap+0x9020,12))
        result=[]
        for frame,weight in zip(frames,weights):
            if weight<=0:continue
            if not math.isfinite(weight) or not 0<=frame<header['frames']:raise ValueError('Invalid native pose-space sample')
            result.append(dict(frame=frame,weight=weight))
        if not result or abs(sum(r['weight'] for r in result)-1.)>1e-5:
            raise ValueError('Native pose-space weights do not cover input')
        return result


def layer_weight(node,parameters,activity):
    from source_parameter_runtime import UnavailableInput
    mode=node['weight_mode']
    if mode==1:return node['literal_weight']
    # 1049F70 tests only literal mode 1; all other modes query the parameter.
    if node['weight_parameter'] is None:return 0.
    try:return max(0.,min(1.,parameters.read(node['weight_parameter'],activity)[0]))
    except UnavailableInput:return 0.


def compose(stack,base_layers,primary_layers,secondary_layers,sampler,assets,parameters,enabled_layer_ids=None):
    """Full original final stack; all active layer records must be provided.

    Each base/primary record carries actual bank layer ID, total weight and
    sources [(tag, frame, source_weight)]. Secondary records carry the selected
    decoded node, activity identity and original accumulated weight. The
    producer must merge identical shared instances before calling; this entry
    intentionally cannot pretend that activity weights or missing layers are 1.
    """
    stack.begin(enabled_layer_ids);trace=[]
    for row in [*base_layers,*primary_layers]:
        stack.append(row['layer_id'],row['weight'],row['sources'],special=row.get('special',False))
        trace.append(dict(layer_id=row['layer_id'],weight=row['weight'],kind='explicit_sample'))
    grouped={}
    for row in secondary_layers:
        if row['weight']<=0:continue
        node=row['node'];value=row['value'] if 'value' in row else parameters.read(node['vector_parameter'],row['activity'])
        coordinates=sampler.coordinates(node,value)
        tag=row['clip'];samples=sampler.sample(assets.load(tag),coordinates)
        group=grouped.setdefault(row['layer_id'],dict(weight=0.,sources=[]))
        group['weight']+=row['weight']
        group['sources'].extend((tag,s['frame'],row['weight']*s['weight']) for s in samples)
        trace.append(dict(layer_id=row['layer_id'],kind='pose_space',parameter=node['vector_parameter'],
                          value=value,coordinates=coordinates,samples=samples,weight=row['weight']))
    for lid,row in grouped.items():
        if row['weight']<=0:continue
        # 1041770/1044410 normalize the individual pose samples while retaining
        # the clamped total layer contribution, before 10414B0 appends it.
        stack.append(lid,min(1.,row['weight']),[(tag,frame,w/row['weight']) for tag,frame,w in row['sources']])
    snapshot=stack.finalize()
    return dict(controls=stack.evaluate(),trace=trace,stack=snapshot,
                original_activity_producer_recovered=False,latest_coordinate_loader_executed=False)


class ActivityComposer:
    """Connect all selected layers to lazy parameters and persistent clocks.

    The caller supplies the game's active action records, their weights/classes,
    base frames and resolved clip durations. Supplying those MC adapter inputs
    is different from asserting the original activity producer is recovered.
    """
    def __init__(self,assets,stack,sampler,parameters,durations):
        from source_layer_driver import LayerClock
        self.assets=assets;self.stack=stack;self.sampler=sampler
        self.parameters=parameters;self.durations=durations;self.clocks=LayerClock()
        self.active=set();self.secondary_values={}
        # The original helper's 100k instruction cap was sized for one layer.
        # A complete stack legitimately exceeds it. Resume only its compositor
        # at the stopped instruction, with a bounded additional budget; code
        # and registers are unchanged and other native failures still propagate.
        if not getattr(stack.o,'full_stack_budget',False):
            from unicorn.x86_const import UC_X86_REG_RIP,UC_X86_REG_RAX
            original=stack.o._call
            def bounded_call(rva,*args,**kwargs):
                try:return original(rva,*args,**kwargs)
                except RuntimeError as error:
                    if rva!=0x1044fe0 or not str(error).startswith('Native call did not return:'):raise
                    stack.o.uc.emu_start(stack.o.uc.reg_read(UC_X86_REG_RIP),stack.o.STOP,count=2000000,timeout=3000000)
                    if stack.o.uc.reg_read(UC_X86_REG_RIP)!=stack.o.STOP:raise RuntimeError('Full original compositor exceeded 2.1M instructions') from error
                    return stack.o.uc.reg_read(UC_X86_REG_RAX)
            stack.o._call=bounded_call;stack.o.full_stack_budget=True

    def frame(self,activities,dt,global_fade):
        from source_parameter_runtime import UnavailableInput
        from hud_graphics import f32
        if not math.isfinite(global_fade) or not 0<=global_fade<=1:raise ValueError('Invalid activity fade')
        self.clocks.begin();instances={};base=[];trace=[]
        for activity in activities:
            weight=activity['weight'];identity=activity['identity'];kind=activity['class']
            if not math.isfinite(weight) or not 0<=weight<=1:raise ValueError('Invalid activity weight')
            plan=self.assets.plan(activity['action'],activity['bank_row'],activity.get('conditions'))
            if weight<=0:continue
            base.append((plan['clip'],activity['base_frame'],weight))
            for layer in plan['layers']:
                if layer['status']=='no_match':continue
                if layer['status']!='resolved':raise ValueError('Activity layer has unresolved conditions')
                node=layer['selected_node'];outer=weight if layer['flags']&2 else f32(weight*global_fade)
                contribution=f32(outer*layer_weight(node,self.parameters,identity))
                if contribution<=0:continue
                if layer['family']=='primary':
                    if not node['clock']['clock_executable']:raise ValueError('Nonzero instance flags need original postloader')
                    scope=None  # Zero latest instance flags, validated old shared path.
                else:scope=identity if node['instance_scope']=='action_instance' else None
                key=(layer['family'],layer['layer_id'],layer['group_index'],node['offset'],kind,scope)
                if key in instances:
                    instances[key]['weight']=min(1.,f32(instances[key]['weight']+contribution));continue
                clip=node.get('clip')
                if clip is None:
                    choices=node['pool']
                    if len(choices)!=1:raise ValueError('Pose-space pool choice needs original RNG input')
                    clip=choices[0]['clip']
                record=dict(layer_id=layer['layer_id'],weight=contribution,node=node,clip=clip,
                            activity=identity,family=layer['family'])
                if layer['family']=='primary':
                    duration=self.durations[clip]
                    seconds=self.clocks.sample(key,node['clock'],duration,dt,self.parameters,identity)
                    record['frame']=f32(seconds*30.)
                else:
                    try:self.secondary_values[key]=self.parameters.read(node['vector_parameter'],identity)
                    except UnavailableInput:
                        # 104CBB0 preserves old vector on lookup failure; new
                        # instances initialize the vector from its zero local.
                        self.secondary_values.setdefault(key,[0.]*4)
                    record['value']=list(self.secondary_values[key])
                instances[key]=record
                trace.append(dict(layer_id=layer['layer_id'],family=layer['family'],node=node['offset'],
                                  activity=identity,weight=contribution))
        for key in self.active-set(instances):
            self.clocks.release(key);self.secondary_values.pop(key,None)
        self.active=set(instances)
        groups={};secondary=[]
        for record in instances.values():
            group=groups.setdefault((record['family'],record['layer_id']),[]);group.append(record)
            if len(group)>4:raise ValueError('Native accumulator capacity exceeded; replacement policy required')
        primary=[]
        for (family,lid),rows in groups.items():
            if family=='secondary':secondary.extend(rows);continue
            total=sum(row['weight'] for row in rows)
            primary.append(dict(layer_id=lid,weight=min(1.,total),
                sources=[(row['clip'],row['frame'],row['weight']/total) for row in rows]))
        total=sum(w for _,_,w in base)
        if total<=0:raise ValueError('No active base action')
        # 1040330 reads this hash from 1FCF07C, looks up its bank catalog ID,
        # normalizes source contributions and sets the base layer weight to 1.
        base_id=self.assets.ids.index('4CF9B596')
        base_layer=dict(layer_id=base_id,weight=1.,sources=[(c,t,w/total) for c,t,w in base])
        self.last_inputs=([base_layer],primary,secondary)
        result=compose(self.stack,[base_layer],primary,secondary,self.sampler,self.assets,self.parameters)
        result['activity_trace']=trace
        result['activity_producer']='explicit caller weights/classes/base times'
        return result
