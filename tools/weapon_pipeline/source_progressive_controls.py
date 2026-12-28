"""Export owned firing controls before composition/FK, preserving sparse masks.

The recovered native codecs supply every stored component. Absent components
are omitted, not replaced with an authored zero or an assumed rest value.
"""
import argparse
import gc
import struct
from pathlib import Path
import numpy as np
from source_motion import read, write, sha, component_body
from source_activity_layers import ActivityAssets
from check_source_pose_layers_native import create, adapt_clip
from decode_latest import LatestRuntime, array as array_start
from inspect_clips import inspect, array


SAMPLES_PER_SOURCE_FRAME=4
SAMPLING_POLICY='native_components_linear_nlerp_v2'
VERIFICATION_POLICY='native_codec_adaptive_v1'
SAMPLING_LIMITS=dict(position_mc38=.005,rotation_degrees=.02,scale=.00001)


def interpolated_components(document, phases):
    """Float32 equivalent of NativeControlClip, used only for export QA."""
    axis=np.asarray(document['phase_axis'],dtype=np.float32)
    phases=np.asarray(phases,dtype=np.float32)
    first=np.maximum(0,np.searchsorted(axis,phases,side='right')-1)
    second=np.minimum(first+1,len(axis)-1)
    t=np.zeros(len(phases),dtype=np.float32);active=first!=second
    t[active]=(phases[active]-axis[first[active]])/(axis[second[active]]-axis[first[active]])
    result={}
    for name,component in document['components'].items():
        if not component['control_indices']:
            result[name]=np.empty((len(phases),0,{'scale':1,'rotation_xyzw':4,'translation':3}[name]),dtype=np.float32)
            continue
        values=np.asarray(component['values'],dtype=np.float32)
        a,b=values[first],values[second];weight=t[:,None,None]
        if name=='rotation_xyzw':
            dot=(a[:,:,0]*b[:,:,0]+a[:,:,2]*b[:,:,2])+(a[:,:,1]*b[:,:,1]+a[:,:,3]*b[:,:,3])
            sign=np.where(dot<0,np.float32(-1),np.float32(1))[:,:,None]
            value=a+weight*(sign*b-a)
            square=(value[:,:,0]*value[:,:,0]+value[:,:,2]*value[:,:,2])+(value[:,:,1]*value[:,:,1]+value[:,:,3]*value[:,:,3])
            inverse=(1/np.sqrt(square.astype(np.float64))).astype(np.float32)
            value*=inverse[:,:,None]
            value[t==0]=a[t==0];value[t==1]=b[t==1]
        else:value=a+(b-a)*weight
        if not np.isfinite(value).all():raise ValueError('Nonfinite interpolated source component')
        result[name]=value
    return result


def verify_sampling(runtime, raw, header, document):
    """Compare unseen midpoint/random phases with actual recovered codec calls."""
    axis=np.asarray(document['phase_axis'],dtype=np.float32)
    rng=np.random.default_rng(int(sha(raw)[:8],16))
    phases=np.unique(np.asarray([0,1,*rng.uniform(0,1,96),*((axis[:-1]+axis[1:])*.5)],dtype=np.float32))
    original=sample_components(runtime,raw,header,phases=phases)
    sampled=interpolated_components(document,phases);errors={}
    for name,values in sampled.items():
        expected=np.asarray(original['components'][name]['values'],dtype=np.float64)
        if not expected.size:error=0.
        elif name=='rotation_xyzw':
            values=values.astype(np.float64)
            cosine=np.abs(np.sum(values*expected,axis=-1))/np.sqrt(np.sum(values*values,axis=-1)*np.sum(expected*expected,axis=-1))
            error=float(np.max(np.degrees(2*np.arccos(np.clip(cosine,0,1)))))
        elif name=='translation':error=float(np.max(np.linalg.norm(values.astype(np.float64)-expected,axis=-1))*38)
        else:error=float(np.max(np.abs(values.astype(np.float64)-expected)))
        errors[{'rotation_xyzw':'rotation_degrees','translation':'position_mc38','scale':'scale'}[name]]=error
    return dict(samples_per_source_frame=document['samples_per_source_frame'],tested_phases=len(phases),
                max_errors=errors,passed=all(errors[k]<=v for k,v in SAMPLING_LIMITS.items()))


def sample_verified(runtime,raw,header,document=None):
    """Increase source sample density only when native codec error requires it."""
    attempts=[]
    for density in (4,8,16,32,64):
        if document is None or document.get('samples_per_source_frame')!=density:
            document=dict(schema=1,source_header=header,**sample_components(runtime,raw,header,samples_per_frame=density))
        verification=verify_sampling(runtime,raw,header,document);attempts.append(verification)
        if verification['passed']:
            proof=dict(status='native_codec_verified',policy=VERIFICATION_POLICY,source_sha256=sha(raw),
                sampler_backend_sha256=runtime.backend_sha256,limits=SAMPLING_LIMITS,
                samples_per_source_frame=density,tested_phases=verification['tested_phases'],
                max_errors=verification['max_errors'],attempts=attempts)
            return document,proof
    raise ValueError('Original control curve exceeds sample precision limit: '+str(attempts))


def instruction_limited_calls(runtime):
    """Same native calls, with an instruction budget instead of a timer thread.

    Unicorn on Windows starts a costly watchdog thread for every timeout call.
    Sampling is bounded to 100000 original instructions and must return at the
    same native boundary; neither a function nor its result is emulated here.
    """
    from native_original_oracle import BASE
    from unicorn.x86_const import UC_X86_REG_RSP,UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9,UC_X86_REG_RAX,UC_X86_REG_RIP
    oracle=runtime.oracle;u=runtime.u
    def call(rva,rcx,rdx,r8,r9,extra=b'',until=None):
        u.mem_write(oracle.STACK,struct.pack('<Q',oracle.STOP))
        if extra:u.mem_write(oracle.STACK+0x28,extra)
        for reg,value in ((UC_X86_REG_RSP,oracle.STACK),(UC_X86_REG_RCX,rcx),(UC_X86_REG_RDX,rdx),(UC_X86_REG_R8,r8),(UC_X86_REG_R9,r9)):
            u.reg_write(reg,value)
        stop=oracle.STOP if until is None else until
        u.emu_start(BASE+rva,stop,count=100000)
        if u.reg_read(UC_X86_REG_RIP)!=stop:raise RuntimeError('Original component call exceeded instruction budget')
        return u.reg_read(UC_X86_REG_RAX)
    oracle._call=call


def sample_components(runtime, raw, header, *, samples_per_frame=SAMPLES_PER_SOURCE_FRAME, phases=None):
    """Use native codecs directly; channel widths belong to the source clip."""
    if len(raw) >= runtime.RIG-runtime.oracle.SOURCE:
        raise ValueError('Source clip overlaps native rig arena')
    runtime.oracle._load_source(raw)
    covered = [sorted({i for block in header['blocks'] for i in block['channel_masks'][kind]}) for kind in range(3)]
    if not isinstance(samples_per_frame,int) or samples_per_frame<1:raise ValueError('Invalid source sample density')
    phases = (np.linspace(0, 1, max(1, (header['frames']-1)*samples_per_frame+1))
              if phases is None else np.asarray(phases,dtype=np.float32))
    if not np.isfinite(phases).all() or np.any(phases<0) or np.any(phases>1):raise ValueError('Invalid native sample phase')
    values = [[], [], []]
    for phase in phases:
        # Sentinel values never leave this function. Only components named by
        # actual sparse masks are read and checked after the native codecs.
        runtime.u.mem_write(runtime.CHANNELS, np.full((header['channels'], 8), np.nan, dtype='<f4').tobytes())
        for block in header['blocks']:
            count = header['frames'] if block['dynamic'] else 1
            context = runtime.oracle.time_context(count, float(phase) if count > 1 else 0.)
            runtime.u.mem_write(runtime.oracle.CONTEXT, struct.pack('<fiiI8f', context['frame_time'],
                context['first'], context['second'], 0, *([context['next_weight']]*4), *([context['first_weight']]*4)))
            for kind, ids in enumerate(block['channel_masks']):
                pointer = runtime.IDS + kind*0x1000
                if ids:
                    runtime.u.mem_write(pointer, np.asarray(ids, dtype='<u2').tobytes())
                runtime.u.mem_write(runtime.RANGES+kind*24, struct.pack('<iiQQ', 0, len(ids)-1, len(ids), pointer))
            runtime.oracle._call(runtime.CODECS[block['codec']], runtime.oracle.SOURCE+block['offset'],
                                  runtime.oracle.CONTEXT, runtime.RANGES, runtime.CHANNELS)
        controls = np.frombuffer(runtime.u.mem_read(runtime.CHANNELS, header['channels']*32), dtype='<f4').reshape(-1,8)
        # Original codec descriptors are scale, quaternion, translation. The
        # stream tuple must not be relabeled using the output float8 order.
        for kind, columns in enumerate((slice(7,8), slice(0,4), slice(4,7))):
            result = controls[covered[kind], columns].copy()
            if not np.isfinite(result).all():
                raise ValueError('Native codec left a declared source component unwritten')
            values[kind].append(result)
    return dict(phase_axis=phases.tolist(), source_duration_seconds=(header['frames']-1)/30.,
                components={name: dict(control_indices=covered[kind], values=np.asarray(values[kind]).tolist())
                            for kind,name in enumerate(('scale','rotation_xyzw','translation'))},
                absent_components_omitted=True, samples_per_source_frame=samples_per_frame,sampling_policy=SAMPLING_POLICY,
                codec_component_order=['scale','rotation_xyzw','translation'],
                sampler_backend=runtime.provenance['backend'], sampler_backend_sha256=runtime.backend_sha256)


def rig_document(runtime, rig, skeleton):
    rb, sb = component_body(rig)[0], component_body(skeleton)[0]
    descriptors = [dict(index=i, raw_hex=rig[at:at+52].hex()) for i,at in enumerate(array(rig, rb+0xb8, 52))]
    second = np.frombuffer(skeleton, dtype='<f4', count=runtime.bones*8, offset=array_start(skeleton,sb+0xb0)).reshape(-1,8)
    return dict(schema=1, provenance=runtime.provenance, descriptors=descriptors,
                source_groups=[list(struct.unpack_from('<II',rig,at)) for at in array(rig,rb+0xa8,8)],
                controls_rest=runtime.rest.tolist(), skeleton=runtime.skeleton_rows,
                skeleton_second_reference=second.tolist(), native_view_directions=[[1,0,0,0],[1,0,0,0]],
                descriptor_semantics='Exact source bytes; interpreted by the independently verified rig evaluator')


def export(inventory, oracle, destination, include_base_only=True, layer_hashes=('8DAF79C2',),
           action_names=('fire','iron_sight_fire','idle','iron_sight_idle')):
    from source_export_guards import require_current_pose_decoder
    require_current_pose_decoder()
    destination=Path(destination); rows=[]; cache={}
    inventory=inventory if isinstance(inventory,dict) else read(inventory)
    for item in inventory['weapons']:
        root=Path(item['root']); slug=item['weapon']; assets=ActivityAssets(root); plans=[]
        from decode_action_selectors import fnv
        from player_motion import conditional_choices
        for action in action_names:
            actions=[a for a in assets.selectors['actions'] if a['action_hash']==fnv(action)]
            if not actions:
                continue
            if len(actions)!=1:
                raise ValueError('Ambiguous action owner: '+slug+' '+action)
            variants=conditional_choices(actions[0],assets.fixed,assets.registry)
            for variant in variants:
                if variant.get('choices') is None:
                    raise ValueError('Unresolved original action branch: '+slug+' '+action)
                context={**assets.fixed,**variant['runtime_conditions']}
                for choice in variant['choices']:
                    plan=assets.plan(action,choice['bank_row'],context)
                    layers=[l for l in plan['layers'] if l['name_hash'] in layer_hashes]
                    if any(l['status'] not in ('resolved','no_match') for l in layers):
                        raise ValueError('Unresolved original progressive route: '+slug)
                    plans.append(dict(action=action,bank_row=choice['bank_row'],base_clip=choice['clip'],
                                      choice_weight=choice['weight'],conditions=context,progressive_layers=layers))
        layers=[l for p in plans for l in p['progressive_layers'] if l['status']=='resolved']
        if not layers and not include_base_only:
            rows.append(dict(weapon=slug,status='absent_progressive_routes')); continue
        if not plans:
            rows.append(dict(weapon=slug,status='absent_firing_activity_routes')); continue
        tags={p['base_clip'] for p in plans}
        tags.update(l['selected_node']['clip'] for l in layers)
        source={tag:assets.load(tag) for tag in sorted(tags)}
        discovery=assets.discovery
        runtime=LatestRuntime(root/'source/player_motion',discovery['control']['tag'],discovery['skeleton']['tag'],Path(oracle))
        instruction_limited_calls(runtime)
        rig=assets.load(discovery['control']['tag']); skeleton=assets.load(discovery['skeleton']['tag'])
        stack=create(runtime,rig,source)
        rig_path=destination/'rigs'/(sha(rig+skeleton)+'.json')
        rig_doc=rig_document(runtime,rig,skeleton)
        if not rig_path.exists(): write(rig_path,rig_doc)
        clips=[]
        for tag,raw in source.items():
            header=inspect(raw,tag); digest=sha(raw)
            clip_path=destination/'clips'/(digest+'.json')
            if digest not in cache:
                document=read(clip_path) if clip_path.exists() else {}
                if (document.get('source_header')!=header or document.get('sampler_backend_sha256')!=runtime.backend_sha256
                        or document.get('samples_per_source_frame') not in (4,8,16,32,64)
                        or document.get('sampling_policy')!=SAMPLING_POLICY
                        or document.get('codec_component_order')!=['scale','rotation_xyzw','translation']):
                    document=None
                proof_path=clip_path.with_suffix('.sampling.json')
                proof=read(proof_path) if proof_path.exists() else {}
                if (not document or proof.get('policy')!=VERIFICATION_POLICY
                        or proof.get('status')!='native_codec_verified'
                        or proof.get('document_sha256')!=sha(clip_path.read_bytes())
                        or proof.get('source_sha256')!=digest
                        or proof.get('sampler_backend_sha256')!=runtime.backend_sha256
                        or proof.get('samples_per_source_frame')!=document.get('samples_per_source_frame')
                        or proof.get('limits')!=SAMPLING_LIMITS
                        or any(not np.isfinite(proof.get('max_errors',{}).get(k,float('inf')))
                               or proof.get('max_errors',{}).get(k,float('inf'))>v for k,v in SAMPLING_LIMITS.items())):
                    previous=document
                    document,proof=sample_verified(runtime,raw,header,document)
                    if document is not previous:write(clip_path,document)
                    proof['document_sha256']=sha(clip_path.read_bytes());write(proof_path,proof)
                cache[digest]=dict(path=str(clip_path),sha256=sha(clip_path.read_bytes()),sampling_verification=proof)
            _,end=stack.matching_prefix(adapt_clip(raw)[0])
            clips.append(dict(tag=tag,source_sha256=digest,accepted_controls=end+1,
                              source_control_count=header['channels'],composition_mode=header['composition_mode_raw'],**cache[digest]))
        row=dict(schema=1,weapon=slug,root=str(root),status='original_control_curves_exported',
                 plans=plans,clips=clips,rig=dict(path=str(rig_path),sha256=sha(rig_path.read_bytes())),
                 has_progressive_layers=any(l['name_hash']=='8DAF79C2' for l in layers),
                 exported_layer_hashes=sorted(set(l['name_hash'] for l in layers)),
                 original_components_only=True,composition_or_fk_applied=False,runtime_installed=False)
        write(destination/'weapons'/(slug+'.json'),row);rows.append(row)
        print(slug,len(clips),'clips',flush=True)
        del stack,runtime;gc.collect()
    report=dict(schema=1,weapons=rows,unique_clip_streams=len(cache),runtime_installed=False,
                exported=sum(r['status']=='original_control_curves_exported' for r in rows))
    write(destination/'summary.json',report);return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--inventory',required=True,type=Path);p.add_argument('--oracle',required=True,type=Path)
    p.add_argument('--output',required=True,type=Path);a=p.parse_args()
    print(export(a.inventory,a.oracle,a.output)['unique_clip_streams'])
