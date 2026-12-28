"""Restore Solar locomotion's bank-row-owned FFB7 layers before native rig/IK.

The same primary clip occurs in several body-bank rows with different layers.
Do not identify an activity by its clip hash. Only the two actual Solar held
categories are admitted here. Parameter lookup failures follow the existing
104C9D0 clock semantics; an unavailable engine input is never declared zero.
"""
import argparse
import hashlib
import json
import math
import shutil
import sqlite3
import struct
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
sys.path[:0] = [str(ROOT/'tools'), str(ROOT/'tools/weapon_pipeline'),
               str(ROOT/'tools/destiny_skill_assets/latest'),
               'E:/destiny2mod-workspace/toolchains/research-python/weapon']
import numpy as np
from catalog_body_actions import ASSETS, EV, read, write, digest
from decode_action_selectors import decode_registry
from export_catalog_body_actions import Exporter
from inspect_clips import inspect
from source_activity_layers import parameter
from source_layer_driver import decode_time, advance
from source_parameter_runtime import ParameterRuntime, UnavailableInput
from source_animation_parameters import dependency_slice
from current_pose_space import sample as pose_space_sample, authored_mode
from source_activity_phase import phase_at_source_frame, clip_duration
from trace_action_graph import typed
from trace_player import resource, u32

OWN = {'hammer_of_sol':2747500761, 'burning_maul':2747500760}


class Routes:
    def __init__(self):
        self.pool = (EV/'raw/80C2FF98.bin').read_bytes()
        self.travel = (EV/'raw/80C2FF9D.bin').read_bytes()
        self.table = (EV/'raw/80C2FFB7.bin').read_bytes()
        self.registry = decode_registry((EV/'raw/80C2FF9B.bin').read_bytes(), {})
        self.descriptors = typed(self.pool, 88, 48, 0x80808BDE)
        self.handles = typed(self.pool, 8, 16, 0x80808BDF)
        self.mapping = [struct.unpack_from('<H',self.table,a)[0]
                        for a in typed(self.table,40,2,0x80800006)]
        self.routes = typed(self.table,56,32,0x808026A0)
        self.layers = read(Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/body-layers.json'))
        self.program = read(Path('E:/destiny2mod-workspace/research/runs/native-weapon-third-person-20261019/body-parameters.json'))
        self.groups = typed(self.travel,24,96,0x80802522)

    def secondary_clip(self, index):
        # 0290C refers to the 16-byte handle array, not the 48-byte primary
        # activity descriptors. The two arrays have different index domains.
        key=f'{struct.unpack_from("<Q",self.pool,self.handles[index]+8)[0]:016X}'
        with sqlite3.connect((EV/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True) as db:
            rows=set(db.execute('SELECT hash32,class FROM hash64 WHERE hash64=?',(key,)))
        if len(rows)!=1 or next(iter(rows))[1]!=0x80808BE0:
            raise ValueError('Secondary handle has no unique original animation: '+key)
        return dict(handle_index=index,hash64=key,clip=f'{next(iter(rows))[0]:08X}')

    def ground_row(self, binding, tag, standing=False):
        group = self.groups[binding['ground_group']]
        candidates = typed(self.travel,group,32,0x80802538) if standing else [
            sample+8 for motion in binding['motions'] for sample in
            typed(self.travel,motion['source_offset']+40,56,0x8080252A)
            if next(s['tag'] for s in motion['samples'] if s['source_offset']==sample)==tag]
        if len(candidates)!=1:
            raise ValueError('Ambiguous actual travel-bank row '+binding['context']+':'+tag)
        # 0252A travel sample's pool-row index is +4; its Hash64 is +24.
        # 02538 standing entries instead carry row+0 and Hash64+16.
        row=u32(self.travel,candidates[0] if standing else candidates[0]-4)
        if self.travel[candidates[0]+16:candidates[0]+24] != self.pool[self.descriptors[row]+32:self.descriptors[row]+40]:
            raise ValueError('Travel-bank descriptor/handle identity differs '+str((binding['context'],tag,standing,row,hex(candidates[0]),self.travel[candidates[0]-8:candidates[0]+40].hex())))
        return row

    def plan(self, row, context):
        def matches(dimension,token):
            current=context[dimension]
            if dimension in self.registry:return token in self.registry[dimension][current]['ancestors']
            if dimension==12 and current in ('DC094287','81808481'):
                # Current3D8600 ->3DA1D0 ->3DA4C0 stores the exact sprint
                # token even though this dimension has no registry ancestry.
                return token==current
            raise ValueError('Unrecovered unregistered source condition')
        route_index=self.mapping[row]
        if route_index==65535:raise ValueError('Actual Solar activity has no layer route')
        at=self.routes[route_index];chosen=[];excluded=[]
        for edge in typed(self.table,at,4,0x808026A2):
            group,layer=struct.unpack_from('<HH',self.table,edge)
            descriptor=self.layers[layer]
            for node in descriptor['groups'][group]['nodes']:
                offset=node['offset'];conditions=[]
                for q in typed(self.table,offset,8,0x8080290B):
                    dim,token=struct.unpack_from('<II',self.table,q)
                    if dim not in context:raise ValueError('Missing actual layer condition')
                    conditions.append(dict(dimension=dim,token=f'{token:08X}',input=context[dim],
                        matches=matches(dim,f'{token:08X}')))
                record=dict(id=struct.unpack_from('<H',self.table,descriptor['offset']+20)[0],layer_index=layer,group=group,layer_name=descriptor['name_hash'],source_clip=node['clip'],
                    source_flags=self.table[descriptor['offset']+22],
                    node_offset=offset,conditions=conditions,weight_mode=self.table[offset+32],
                    literal_weight=struct.unpack_from('<f',self.table,offset+36)[0],
                    weight_parameter=parameter(self.table,offset+40),clock=decode_time(self.table,offset))
                if not all(c['matches'] for c in conditions):excluded.append(record);continue
                if record['weight_mode']==1:record['effective_weight']=record['literal_weight']
                else:
                    missing=ParameterRuntime(self.program);missing.begin(0)
                    try:record['effective_weight']=min(1,max(0,missing.read(record['weight_parameter'])[0]))
                    except UnavailableInput:
                        record['effective_weight']=0
                        record['weight_input_boundary']='original failed parameter query returns zero layer weight; MC does not supply the missing source producer'
                if record['clock']['mode'] not in (1,2,3) or not record['clock']['clock_executable']:
                    raise ValueError('Unrecovered Solar original clock')
                if record['clock']['mode']!=1:
                    if record['clock']['parameter']=='0:111':
                        record['clock_input_binding']='current selected activity-local engine1 normalized source time; 16DFBE0 ->1752520 ->16E69C0'
                    else:
                        missing=ParameterRuntime(self.program);missing.begin(0)
                        try:record['clock_input']=missing.read(record['clock']['parameter'])[0]
                        except UnavailableInput:
                            record['clock_input']=None
                            record['clock_input_boundary']='original failed parameter query initializes new clock to zero and preserves existing clock; missing producer not declared zero'
                chosen.append(record);break
        secondary=[];family=typed(self.table,24,24,0x808028F6)
        missing=ParameterRuntime(self.program);missing.begin(0)
        for edge in typed(self.table,at+16,4,0x808026A2):
            group,index=struct.unpack_from('<HH',self.table,edge);owner=family[index]
            for node in typed(self.table,typed(self.table,owner,16,0x808028FE)[group],72,0x80802900):
                checks=[];unknown=[]
                for q in typed(self.table,node,8,0x8080290B):
                    dim,token=struct.unpack_from('<II',self.table,q)
                    if dim not in context or dim not in self.registry and dim!=12:unknown.append(dict(dimension=dim,token=f'{token:08X}'))
                    else:checks.append(matches(dim,f'{token:08X}'))
                if not all(checks):continue
                if unknown:
                    secondary.append(dict(index=index,id=struct.unpack_from('<H',self.table,owner+20)[0],group=group,node_offset=node,
                        status='unresolved_pose_space_condition',conditions=unknown));break
                weight=parameter(self.table,node+40)
                if self.table[node+32]==1:
                    literal=struct.unpack_from('<f',self.table,node+36)[0]
                    if literal==0:
                        secondary.append(dict(index=index,group=group,node_offset=node,status='original_literal_zero',effective_weight=0));break
                    vector=parameter(self.table,node+50)
                    secondary.append(dict(index=index,id=struct.unpack_from('<H',self.table,owner+20)[0],group=group,node_offset=node,
                        status='active_pose_space_consumer_not_restored',literal_weight=literal,vector_parameter=vector,
                        input_kind=self.table[node+48],
                        parameter_dependencies=dependency_slice(self.program,vector),
                        pool_rows=[dict(bank_row=u32(self.table,q),weight=struct.unpack_from('<f',self.table,q+4)[0])
                                   for q in typed(self.table,node+16,8,0x8080290C)],
                        coordinate_hash64=f'{struct.unpack_from("<Q",self.table,node+64)[0]:016X}',
                        input_boundary='original new vector initializes to zero on missing input; current pose-space sampling consumer remains unconverted'))
                    break
                try:missing.read(weight)
                except UnavailableInput:
                    # 1049F70's actual failed parameter query returns weight0.
                    # Keep the omitted real producer and route, not a zero
                    # supplied to its exposed input or coordinate program.
                    secondary.append(dict(index=index,group=group,node_offset=node,
                        weight_parameter=weight,parameter_dependencies=dependency_slice(self.program,weight),
                        status='disabled_by_original_unavailable_weight_query',effective_weight=0,
                        input_boundary='source exposed-property producer is not supplied by this MC adapter'))
                else:raise ValueError('Solar secondary layer has an available weight and needs pose-space conversion')
                break
        scale=struct.unpack_from('<f',self.pool,self.descriptors[row]+20)[0]
        if not math.isfinite(scale) or scale<=0:raise ValueError('Invalid source activity duration scale')
        return dict(bank_row=row,route_index=route_index,route_offset=at,duration_scale=scale,layers=chosen,excluded_conditions=excluded,
            sampled_activity_weight=1,sampled_global_fade=1,
            mc_sprint_flag=None if 12 not in context else dict(input_token=context[12],source_setter='003D8600 ->003DA1D0 ->003DA4C0',
                source_begin='017C2130',source_clear='00820B50',adapter='actual MC sprint state selects the compact source travel tier; native request publisher not reproduced'),
            secondary_layers=secondary,
            layer_table='80C2FFB7',layer_table_sha256=hashlib.sha256(self.table).hexdigest())


def paired_worker(source,out,image,bootstrap,start,end):
    """Independent source-time slice; no phase or pose state crosses frames.

    Only this admitted 74/206-frame Maul route is accepted. Each original
    rig/auxiliary job receives its complete same-frame controls and targets.
    Workers share read-only original files, never copy the source catalog.
    """
    source=Path(source);out=Path(out);routes=Routes()
    binding=next(p for p in read(source/'super_ground_bindings.json') if p['context']=='burning_maul_crouch')
    context={int(k):v for k,v in binding['source_context'].items()};context[12]='81808481'
    plan=routes.plan(1215,context)
    exporter=Exporter(out,image,bootstrap,publish_contacts=False)
    tags={'80A8A621'}|{l['source_clip'] for l in plan['layers']}
    raw={t:exporter.decoder.read_raw(t) for t in tags};headers={t:inspect(raw[t],t) for t in tags}
    if binding['standing']!='80A8A621' or headers['80A8A621']['frames']!=75 or headers['80A8AB2D']['frames']!=207:
        raise ValueError('Original paired activity identity differs')
    total=math.lcm(74,206)
    if not 0<=start<end<=total or plan['duration_scale']!=1:raise ValueError('Paired worker range/clock differs')
    driver=next(l for l in plan['layers'] if l['source_clip']=='80A8AB2D')
    if driver['clock']['mode']!=1 or driver['clock']['speed']!=1 or not driver['clock']['clock_executable']:
        raise ValueError('Original independent Maul idle clock changed')
    before=[l for l in sorted(plan['layers'],key=lambda l:l['id']) if l['id']<driver['id'] and l['effective_weight']>0]
    if len(before)+1!=len([l for l in plan['layers'] if l['effective_weight']>0]):
        raise ValueError('Paired worker requires the complete source order')
    defaults=np.frombuffer(b''.join(exporter.decoder.rig[a:a+32] for a in typed(exporter.decoder.rig,
        resource(exporter.decoder.rig,24)[1]+0xC8,32,0x80809F4F)),'<f4').reshape(-1,8)
    for layer in before:
        blob=raw[layer['source_clip']];first=exporter.vm.sample(blob,exporter.decoder.rig,0,initial=defaults)[0]
        if any(not np.array_equal(first,exporter.vm.sample(blob,exporter.decoder.rig,float(f),initial=defaults)[0])
               for f in range(1,headers[layer['source_clip']]['frames'])):
            raise ValueError('Paired prelayer is not source-constant')
    # Cache only byte-equivalent primary phases before the independent layer.
    # The original compositor still evaluates that dynamic layer every frame.
    primary=[]
    for frame in range(74):
        controls=exporter.vm.sample(raw['80A8A621'],exporter.decoder.rig,float(frame))[0]
        progress=phase_at_source_frame(float(frame),raw['80A8A621'],duration_scale=1)
        for layer in before:
            blob=raw[layer['source_clip']];phase=min(headers[layer['source_clip']]['frames']-1,
                advance(layer['clock'],0,clip_duration(blob),0,new=True,parameter=progress)*30)
            if exporter.vm.build(blob,phase):raise ValueError('Uncombined paired prelayer auxiliary request')
            controls=exporter.vm.sample(blob,exporter.decoder.rig,phase,initial=controls,weight=layer['effective_weight'])[0]
        primary.append(controls)
    contacts,_=exporter.contacts('super_2747500760','80A8A621');poses=[]
    for frame in range(start,end+1):
        p=float(frame%74);phase=float(frame%206);blob=raw['80A8AB2D']
        if exporter.vm.build(blob,phase):raise ValueError('Uncombined paired overlay auxiliary request')
        controls=exporter.vm.sample(blob,exporter.decoder.rig,phase,initial=primary[int(p)],weight=driver['effective_weight'])[0]
        objects,_=exporter.decoder.vm.solve(controls)
        pose,_=exporter.completed_pose(raw['80A8A621'],p,objects,contacts);poses.append(pose)
        if (frame-start)%300==0:print('SOLAR_WORKER',start,end,frame,flush=True)
    folder=out/'paired-pose-chunks';folder.mkdir(exist_ok=True)
    np.savez_compressed(folder/f'{start:05d}-{end:05d}.npz',poses=np.array(poses),start=start,end=end,
        bank_row=1215,period_source_frames=total,source_clock_frames=np.array([74,206]),duration_scale=1,
        current_image=exporter.decoder.native.sha256)
    print('SOLAR_WORKER_COMPLETE',start,end,flush=True)


def paired_poses(out,period_frames,image_sha):
    rows=[]
    for path in sorted((out/'paired-pose-chunks').glob('*.npz')):
        with np.load(path,allow_pickle=False) as data:
            if int(data['bank_row'])!=1215 or int(data['period_source_frames'])!=period_frames or int(data['duration_scale'])!=1 \
                    or str(data['current_image'])!=image_sha or list(data['source_clock_frames'])!=[74,206]:
                raise ValueError('Independent conversion chunk has another source contract')
            rows.append((int(data['start']),int(data['end']),data['poses'].copy()))
    end=0;pieces=[]
    for start,next,poses in rows:
        if start!=end or len(poses)!=next-start+1:raise ValueError('Paired source-time chunks do not meet')
        if pieces and not np.array_equal(pieces[-1][-1],poses[0]):raise ValueError('Original paired chunk seam differs')
        pieces.append(poses if not pieces else poses[1:]);end=next
    if end!=period_frames:raise ValueError('Run the explicit paired workers before publishing this source route')
    return np.concatenate(pieces)


def route_status(plan):
    unresolved=[]
    for layer in plan['layers']:
        if 'weight_input_boundary' in layer:unresolved.append(dict(kind='layer_weight',layer=layer['id'],
            parameter=layer['weight_parameter'],reason=layer['weight_input_boundary']))
        if 'clock_input_boundary' in layer:unresolved.append(dict(kind='layer_clock',layer=layer['id'],
            parameter=layer['clock']['parameter'],reason=layer['clock_input_boundary']))
    structural=True
    for layer in plan['secondary_layers']:
        state=layer['status']
        if state=='disabled_by_original_unavailable_weight_query':unresolved.append(dict(kind='pose_space_weight',
            parameter=layer['weight_parameter'],reason='Missing in this adapter; not evidence of normal D2 player input being absent or zero'))
        elif state=='current_native_pose_space_sampled_missing_vector':unresolved.append(dict(kind='pose_space_vector',
            parameter=layer['vector_parameter'],reason='Source vector producer is not bound; this export follows only original query-miss new/retained behavior'))
        elif state not in ('disabled_by_original_missing_coordinate_data','original_literal_zero'):
            structural=False;unresolved.append(dict(kind='unrecovered_route',source=layer))
    return dict(route_layers_recovered=structural,runtime_inputs_bound=not unresolved,
        complete_source_route=structural and not unresolved,remaining_inputs=unresolved)


def run(source, out, image, bootstrap, install, reuse_staged=False):
    source=Path(source);out=Path(out);out.mkdir(parents=True,exist_ok=True)
    routes=Routes();ground=read(ASSETS/'guardian_ground_profiles.json');air=read(ASSETS/'guardian_airborne_profiles.json')
    source_ground=read(source/'super_ground_bindings.json');ground_bindings={p['context']:p for p in source_ground}
    source_air={p['context']:p for p in read(source/'super_air_bindings.json')}
    requests=[]
    for profile in ground['profiles']:
        key=profile['context'];family=key.removesuffix('_crouch')
        if family not in OWN:continue
        binding=ground_bindings[key];context={int(k):v for k,v in binding['source_context'].items()}
        for row,standing,sprinting in [(profile['standing'],True,False)]+[
                (c,False,len(m['cycles'])>1 and i==len(m['cycles'])-1 and m['direction_source_forward_left'][0]>.9)
                for m in profile['motion_sets'] for i,c in enumerate(m['cycles'])]:
            tag=row['source_clip'];index=routes.ground_row(binding,tag,standing)
            requests.append(dict(profile=key,inventory=OWN[family],row=row,tag=tag,standing=standing,
                plan=routes.plan(index,{**context,12:'DC094287' if sprinting else '81808481'}),base=binding['standing']))
    for profile in air['profiles']:
        key=profile['context']
        if key not in OWN:continue
        binding=source_air[key];context={int(k):v for k,v in binding['source_context'].items()}
        for action,row in profile['actions'].items():
            choice=binding['actions'][action]['choices']
            if len(choice)!=1:raise ValueError('Ambiguous source air activity')
            requests.append(dict(profile=key,inventory=OWN[key],row=row,tag=row['source_clip'],standing=False,
                plan=routes.plan(choice[0]['bank_row'],context),base=ground_bindings[key]['standing']))
    write(out/'selected-routes.json',[{k:v for k,v in r.items() if k!='row'} for r in requests])
    wanted={'80C3AC72','80C3ABDE','80A8A82F','80A8ADC2','80A8A4A8'}|{r['tag'] for r in requests}|{r['base'] for r in requests}|{
        l['source_clip'] for r in requests for l in r['plan']['layers']}
    # One existing authenticated extraction covers the original body clip set.
    # The current run receipt retains exact original dates/package identities.
    receipt={r['hash'].upper():r for r in read(source/'extraction_receipt.json')}
    for row in read(EV/'raw/extraction_20261010T043211187.json'):
        if row.get('hash','').upper() in wanted and row.get('status')=='extracted':
            receipt.setdefault(row['hash'].upper(),row)
    for tag in wanted:
        coordinate_receipt=source/'pose-space/raw'/(tag+'.json')
        if coordinate_receipt.exists():
            row=read(coordinate_receipt)
            if row['hash']!=tag or row['status']!='extracted':raise ValueError('Owned pose-space source receipt differs')
            row.setdefault('bytes',(coordinate_receipt.with_suffix('.bin')).stat().st_size)
            if tag in receipt and receipt[tag]['sha256']!=row['sha256']:raise ValueError('Original source receipts conflict')
            receipt.setdefault(tag,row)
    if wanted-set(receipt):raise ValueError('Missing authenticated original sources: '+','.join(wanted-set(receipt)))
    (out/'raw').mkdir(exist_ok=True)
    for tag in sorted(wanted):
        origin=source/'raw'/(tag+'.bin')
        if not origin.exists():origin=source/'pose-space/raw'/(tag+'.bin')
        if not origin.exists():origin=EV/'raw'/(tag+'.bin')
        if digest(origin)!=receipt[tag]['sha256']:raise ValueError('Original source receipt differs '+tag)
        shutil.copyfile(origin,out/'raw'/(tag+'.bin'))
    write(out/'extraction_receipt.json',[receipt[t] for t in sorted(wanted)])
    write(out/'body_action_bindings.json',dict(source_version='245048.26.10.05.2202.v500_live.main',profiles=[]))
    exporter=Exporter(out,image,bootstrap,publish_contacts=False)
    completed={};contracts={};published=[];unconverted=[]
    source_cache={};header_cache={}
    def source_raw(tag):
        if tag not in source_cache:source_cache[tag]=exporter.decoder.read_raw(tag)
        return source_cache[tag]
    def source_header(tag):
        if tag not in header_cache:header_cache[tag]=inspect(source_raw(tag),tag)
        return header_cache[tag]
    defaults=np.frombuffer(b''.join(exporter.decoder.rig[a:a+32] for a in typed(exporter.decoder.rig,
        resource(exporter.decoder.rig,24)[1]+0xC8,32,0x80809F4F)),'<f4').reshape(-1,8)
    def sample(tag,time,initial=None):
        raw=source_raw(tag)
        return exporter.vm.sample(raw,exporter.decoder.rig,time,initial=initial)[0]
    def constant(tag):
        raw=source_raw(tag);frames=source_header(tag)['frames']
        first=sample(tag,0,defaults)
        return all(np.array_equal(first,sample(tag,float(f),defaults)) for f in range(1,frames))
    constant_cache={}
    def is_constant(tag):
        if tag not in constant_cache:constant_cache[tag]=constant(tag)
        return constant_cache[tag]
    for request in requests:
        row=request['row'];plan=request['plan'];tag=request['tag'];raw=source_raw(tag);header=source_header(tag)
        for secondary in plan['secondary_layers']:
            if secondary['status']!='active_pose_space_consumer_not_restored':continue
            owned_nodes={102688:('EE514DA815EDF4AD',658,'80A8A82F'),102456:('C5FC38ED6129F4AD',656,'80A8ADC2')}
            if secondary['node_offset'] not in owned_nodes:continue
            coordinate_hash,pool_row,source_clip=owned_nodes[secondary['node_offset']]
            handle=routes.secondary_clip(pool_row)
            if handle['clip']!=source_clip:raise ValueError('Owned aim secondary handle changed')
            secondary['source_handle']=handle
            # This is the current owned sprint node, not a pose selected by
            # appearance. Its actual new-instance missing-vector path keeps
            # the initial vector0; range clamp in its own coordinate mode1
            # leaves [0,0]. Later exposed-property changes are not restored.
            if (secondary['coordinate_hash64']!=coordinate_hash or secondary['vector_parameter']!='1:61'
                or secondary['pool_rows']!=[dict(bank_row=pool_row,weight=1.0)]):
                raise ValueError('Owned current pose-space node differs')
            try:
                missing=ParameterRuntime(routes.program);missing.begin(0);missing.read('1:61')
            except UnavailableInput:pass
            else:raise ValueError('Pose-space vector is no longer an unavailable source query')
            config=source_raw('80A8A4A8');schema,origin=resource(config,16)
            if schema!=0x80808B1B or u32(config,origin)!=1:
                raise ValueError('Current own coordinate configuration changed')
            limits=struct.unpack_from('<4f',config,origin+4)
            if not (limits[0]<=0<=limits[1] and limits[2]<=0<=limits[3]):
                raise ValueError('Zero vector not inside the own coordinate range')
            clipraw=source_raw(source_clip)
            if authored_mode(clipraw)==-1:
                # D79890 returns -1 when the original clipbody+40 relative
                # coordinate-data pointer is null. Current174FB95 then skips
                # this pool entry before calling the pose-space sampler.
                secondary.update(status='disabled_by_original_missing_coordinate_data',source_clip=source_clip,
                    coordinate_tag='80A8A4A8',mode_reader='00D79890',consumer_gate='0174FB95 ->0174FD3A',
                    original_mode_result=-1,input_boundary='own source clip has no coordinate data; original consumer emits no layer sample')
                continue
            if secondary['input_kind']!=3:
                raise ValueError('Owned pose-space coordinate input requires its actual provider')
            selected=pose_space_sample(exporter.vm,clipraw,[0.,0.])
            secondary.update(status='current_native_pose_space_sampled_missing_vector',source_clip=source_clip,
                samples=selected['samples'],current_sampler=selected,coordinate_tag='80A8A4A8',coordinate_ranges=limits,
                coordinate_provider='input_kind3: 009F8880 ->0176A520 direct XY ->0176B980 clamp to own original ranges',
                source_vector_producer='A35489CA aim_velocity; owned 80C2FE8F/80802E74 selector57 ->000C61F0 reads+B38; 00A34480 writes angular velocity',
                input_boundary='original aim_velocity producer recovered; MC accepted-activity adapter does not supply its changing value. Export uses original new-query-miss vector0 behavior, not a claim that normal D2 player input is absent or zero')
        dynamic=[]
        for layer in plan['layers']:
            if layer['effective_weight']<=0:continue
            lt=layer['source_clip'];lr=source_raw(lt)
            layer['source_sha256']=hashlib.sha256(lr).hexdigest()
            if layer['clock']['mode']==1 and not is_constant(lt):dynamic.append(layer)
        if dynamic and (len(dynamic)!=1 or not request['standing']):
            raise ValueError('Independent nonconstant clocks need an original stationary loop route')
        driver=dynamic[0] if dynamic else None
        if driver and driver['clock']['speed']!=1:raise ValueError('Unconverted Solar dynamic clock rate')
        paired=driver is not None and not is_constant(tag)
        if driver and not paired and any(exporter.vm.build(raw,float(f)) for f in range(header['frames'])):
            raise ValueError('Constant primary has noncollapsed original auxiliary requests')
        if paired and (header['loop_raw']!=1 or source_header(driver['source_clip'])['loop_raw']!=1
                       or plan['duration_scale']!=1):
            raise ValueError('Paired source loops require their exact native 30Hz ratio and duration scale')
        period_frames=math.lcm(header['frames']-1,source_header(driver['source_clip'])['frames']-1) if paired else None
        identity=f"{request['inventory']}:{plan['bank_row']}:{request['base']}"
        if identity in completed:
            result=completed[identity]
        else:
            frames=period_frames+1 if paired else source_header(driver['source_clip'])['frames'] if driver else header['frames']
            times=np.arange(frames)*20/30
            clip=f"super_layered/solar_{request['inventory']}_row_{plan['bank_row']}"
            target=ASSETS/'guardian_animations'/(clip+'.json')
            staged=out/'guardian_animations'/(clip+'.json')
            value=read(staged) if reuse_staged and staged.exists() else None
            if value is not None and any(l.get('clock_input_binding') and not is_constant(l['source_clip'])
                                        for l in plan['layers']):
                if value.get('source_phase_contract_version')!=2:value=None
            if value is not None and any(s['status']=='current_native_pose_space_sampled_missing_vector' for s in plan['secondary_layers']):
                if not any(s.get('status')=='current_native_pose_space_sampled_missing_vector'
                           for s in value.get('source_route',{}).get('secondary_layers',[])):
                    value=None
            if value is not None and (value['source_clip']!=tag or value['source_base']!=request['base']
                    or value['source_bank_row']!=plan['bank_row']
                    or value['source_image_sha256']!=exporter.decoder.native.sha256):
                raise ValueError('Staged route has another source identity')
            # A constant control layer can still carry active auxiliary rows.
            # Check every authored frame once before admitting phase collapse.
            for layer in plan['layers']:
                if layer['effective_weight']<=0:continue
                lt=layer['source_clip'];lr=source_raw(lt);lh=source_header(lt)
                if is_constant(lt):
                    if any(exporter.vm.build(lr,float(f)) for f in range(lh['frames'])):
                        raise ValueError('Constant layer carries uncombined animated auxiliary requests '+lt)
            if value is None:
                contacts,evidence=exporter.contacts('super_'+str(request['inventory']),request['base'])
                poses=paired_poses(out,period_frames,exporter.decoder.native.sha256) if paired else []
                for frame in (() if paired else range(frames)):
                    primary_frame=float(frame%(header['frames']-1)) if paired else 0 if driver else float(frame)
                    primary=sample(tag,primary_frame)
                    activity_phase=phase_at_source_frame(primary_frame,raw,duration_scale=plan['duration_scale'])
                    for layer in sorted(plan['layers'],key=lambda l:l['id']):
                        if layer['effective_weight']<=0:continue
                        lt=layer['source_clip'];clock=layer['clock'];lr=source_raw(lt);lh=source_header(lt)
                        if clock['mode']!=1:
                            value_input=activity_phase if layer.get('clock_input_binding') else layer.get('clock_input')
                            phase=min(lh['frames']-1,advance(clock,0,clip_duration(lr),0,new=True,parameter=value_input)*30)
                        elif layer is driver:phase=float(frame%(lh['frames']-1)) if paired else float(frame)
                        else:phase=0. # All controls and auxiliary admission checked.
                        if exporter.vm.build(lr,phase):
                            raise ValueError('Layer adds an active uncombined auxiliary/IK request '+lt)
                        layer['active_auxiliary_rows_at_consumed_samples']=0
                        primary=exporter.vm.sample(lr,exporter.decoder.rig,phase,initial=primary,weight=layer['effective_weight'])[0]
                    for secondary in plan['secondary_layers']:
                        if secondary['status']!='current_native_pose_space_sampled_missing_vector':continue
                        if secondary['id']<max(l['id'] for l in plan['layers']):
                            raise ValueError('Pose-space layer requires interleaved source order')
                        lr=source_raw(secondary['source_clip'])
                        if any(exporter.vm.build(lr,s['frame']) for s in secondary['samples']):
                            raise ValueError('Pose-space sample adds uncombined auxiliary requests')
                        primary=exporter.vm.sample_weighted(lr,exporter.decoder.rig,
                            secondary['samples'],initial=primary,weight=secondary['literal_weight'])[0]
                    objects,_=exporter.decoder.vm.solve(primary)
                    pose,_=exporter.completed_pose(raw,primary_frame,objects,contacts)
                    poses.append(pose)
                    if paired and frame and frame%900==0:print('SOLAR_PAIRED_SOURCE',frame,'/',frames-1,flush=True)
                value=dict(schema=1,length_ticks=max(1,math.ceil(times[-1])),rig='blockbench_local_v2',interpolation='linear',
                    blend_in_ticks=0,blend_out_ticks=0,tracks=exporter.tracks(np.array(poses),times,True),source_clip=tag,
                    source_base=request['base'],source_actor='80C304B0',source_bank_row=plan['bank_row'],
                    source_socket=evidence,source_version='245048.26.10.05.2202.v500_live.main',source_composition=True,
                    native_auxiliary_math=True,source_image_sha256=exporter.decoder.native.sha256,
                    mc_adapter='accepted activity phase; original bank-row layers before original rig/IK; Solar wrist metric once',
                    client_tested=False)
                if paired:
                    tracks=value['tracks'];segments=[]
                    for number,start in enumerate(range(0,frames-1,900)):
                        end=min(start+900,frames-1);name=clip if number==0 else clip+'_part_'+str(number)
                        segments.append(dict(clip=name,start_ticks=float(times[start]),end_ticks=float(times[end])))
                        piece={**value,'length_ticks':math.ceil((end-start)*20/30),
                               'tracks':{k:[[f[0]-float(times[start]),*f[1:]] for f in axis[start:end+1]] for k,axis in tracks.items()}}
                        piece['source_segment']=dict(start_frame=start,end_frame=end,common_period_frames=period_frames,
                            primary_period_frames=header['frames']-1,overlay_period_frames=source_header(driver['source_clip'])['frames']-1,
                            source_fps=30,duration_scale=plan['duration_scale'],independent_clocks=True)
                        write(out/'guardian_animations'/(name+'.json'),piece)
                    value=read(staged);value['paired_clock_segments']=segments
            value['source_route']=plan
            value['source_route_status']=route_status(plan)
            value['source_phase_contract_version']=2
            value['activity_local_engine1']='current 16DFBE0 ->1752520 ->16E69C0; primary frame time / original scaled clip duration'
            value['unavailable_clock_inputs']=[dict(layer=l['id'],parameter=l['clock']['parameter'],boundary=l['clock_input_boundary'])
                for l in plan['layers'] if 'clock_input_boundary' in l]
            write(staged,value)
            paths=[(staged,target)]
            if paired:
                for segment in value['paired_clock_segments'][1:]:
                    piece_path=out/'guardian_animations'/(segment['clip']+'.json');piece=read(piece_path)
                    piece['source_route']=plan;piece['source_phase_contract_version']=2
                    piece['source_route_status']=route_status(plan)
                    piece['activity_local_engine1']=value['activity_local_engine1'];write(piece_path,piece)
                    paths.append((piece_path,ASSETS/'guardian_animations'/(segment['clip']+'.json')))
            if install:
                for origin,destination in paths:destination.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(origin,destination)
            source_loop=0 if paired else source_header(driver['source_clip'])['loop_raw'] if driver else header['loop_raw']
            result=dict(clip=clip,source_end_ticks=600. if paired else float(times[-1]),source_loop_raw=source_loop,
                loop_closure_ticks=20/30 if source_loop==1 and driver is None else 0,source_bank_row=plan['bank_row'],source_route_index=plan['route_index'])
            if 'period_ticks' in row:result['period_ticks']=result['source_end_ticks']+result['loop_closure_ticks']
            completed[identity]=result
            contracts[clip]=dict(inventory_hash=request['inventory'],bank_row=plan['bank_row'],route_index=plan['route_index'],
                **route_status(plan),
                source_clip=tag,layers=plan['layers'],secondary_layers=plan['secondary_layers'],driver=None if driver is None else dict(
                    clip=driver['source_clip'],clock=driver['clock'],duration_seconds=(frames-1)/30 if paired else clip_duration(source_raw(driver['source_clip'])),
                    segments=value.get('paired_clock_segments',[]),source_clocks=None if not paired else dict(
                        primary=dict(clip=tag,duration_seconds=clip_duration(raw),duration_scale=plan['duration_scale'],period_source_frames=header['frames']-1),
                        overlay=dict(clip=driver['source_clip'],duration_seconds=clip_duration(source_raw(driver['source_clip'])),speed=driver['clock']['speed'],period_source_frames=source_header(driver['source_clip'])['frames']-1),
                        shared_source_fps=30,common_period_source_frames=period_frames)))
            published.extend(str(destination) for _,destination in paths);print('SOLAR_ROUTE',identity,frames,[l['source_clip'] for l in plan['layers']],flush=True)
        row.update(result);row.update(route_status(plan));row.pop('complete_source_primary_route',None)
        row.pop('source_route_boundary',None)
    parameter=routes.program['parameters']['0:111']
    if parameter['engine_kind_raw']!=1 or parameter['hash']!='8678B610':raise ValueError('Original clock input changed')
    manifest=dict(schema=1,actor='80C304B0',parameter_program=dict(parameters={'0:111':parameter}),clips=contracts,unconverted=unconverted,
        input_boundary='activity-local engine1 producer recovered and bound to this selected primary source phase; other exposed-property/condition inputs retain their explicit boundaries',
        clock_lifecycle_boundary='MC new standing source entry resets the original independent clocks together. Native AB2D shared-instance inheritance across standing/crouching is not restored.',
        transition_boundary='samples use original activity weight1/global fade1; existing MC ground/air transitions blend the completed poses afterward',
        composition='source 51AD70 masks/layer order -> DC9D80 controls -> original primary auxiliary/IK -> MC retarget',
        primary_clip_deduplication=False)
    # The runtime-owned view input is intentionally not fed into this static
    # neutral exporter. Preserve its separately completed source grid only
    # while every admitted source identity is still exact; otherwise rebuild
    # that selected dynamic route explicitly rather than silently dropping it.
    previous_path=ASSETS/'guardian_super_motion_routes.json'
    if previous_path.exists():
        previous=read(previous_path)
        for key,row in previous.get('clips',{}).items():
            if 'dynamic_aim' not in row:continue
            dynamic=row['dynamic_aim'];current=contracts.get(key)
            identities={
                'super_layered/solar_2747500761_row_1467':(1467,960,'80A8AA60','80A8A8CD','80A8A82F'),
                'super_layered/solar_2747500760_row_1503':(1503,985,'80A8AA56','80A8A9CA','80A8ADC2')}
            expected=identities.get(key)
            if (expected is None or current is None
                    or (current['bank_row'],current['route_index'])!=expected[:2]
                    or hashlib.sha256(source_raw(expected[2])).hexdigest()!=dynamic.get('primary_source_sha256')
                    or hashlib.sha256(source_raw(expected[3])).hexdigest()!=dynamic.get('primary_layer_source_sha256')
                    or hashlib.sha256(source_raw(expected[4])).hexdigest()!=dynamic.get('source_sha256')
                    or any(hashlib.sha256(source_raw(layer['clip'])).hexdigest()!=layer['sha256']
                           for layer in dynamic.get('primary_layer_sources',[]))):
                raise ValueError('Installed dynamic Solar aim source changed; regenerate that complete grid explicitly')
            current['dynamic_aim']=dynamic
            current['remaining_inputs']=[item for item in current['remaining_inputs']
                if not (item.get('kind')=='pose_space_vector' and item.get('parameter')=='1:61')]
            current['runtime_inputs_bound']=not current['remaining_inputs']
            current['complete_source_route']=current['route_layers_recovered'] and not current['remaining_inputs']
            for layer in current['secondary_layers']:
                if layer.get('source_clip')==expected[4]:
                    layer['status']='current_native_pose_space_dynamic_aim_bound'
                    layer['runtime_grid_resource']=dynamic['resource']
                    layer['input_boundary']='Actual MC view history supplies1:60; original1:61 and the own complete source-output grid are consumed at runtime.'
    write(out/'guardian_super_motion_routes.json',manifest)
    write(out/'guardian_ground_profiles.json',ground);write(out/'guardian_airborne_profiles.json',air)
    if install:
        for name,data in [('guardian_super_motion_routes.json',manifest),('guardian_ground_profiles.json',ground),('guardian_airborne_profiles.json',air)]:
            write(ASSETS/name,data)
    write(out/'runtime_export.json',dict(requests=len(requests),distinct_routes=len(completed),installed=install,
        files=published,unconverted=unconverted,unavailable_inputs=manifest['input_boundary'],tests_run=False,game_launched=False))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True);p.add_argument('--image',type=Path,required=True)
    p.add_argument('--bootstrap',type=Path,required=True);p.add_argument('--install',action='store_true')
    p.add_argument('--reuse-staged',action='store_true',help='Reuse this run\'s already converted, source-identical routes')
    p.add_argument('--paired-worker',help='Convert only an inclusive absolute source-frame START:END slice to the shared staging folder')
    a=p.parse_args()
    if a.paired_worker:
        start,end=map(int,a.paired_worker.split(':'));paired_worker(a.source,a.out,a.image,a.bootstrap,start,end)
    else:run(a.source,a.out,a.image,a.bootstrap,a.install,a.reuse_staged)
