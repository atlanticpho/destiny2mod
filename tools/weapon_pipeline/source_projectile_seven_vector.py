"""Strict source-only IR for the pinned seven-vector crossbow trail.

This deliberately does not install a runtime mode or replace absent birth-frame,
visibility, sequence or scene providers. Only live material controls whose reads
are completely supplied are sampled. Original complete stages remain in the IR.
"""
from pathlib import Path
import numpy as np
from source_motion import read, sha, u32
from particle_curves import decode, FIELDS
from inspect_clips import array
from source_projectile_lit import Float32Machine
from source_projectile_kinetic import SEEDS, DAMAGE_CHANNEL
from source_lens_assets import native_mips
from shared_textures import import_texture

PAIR = ('23e1923c35c675abe35e0c9e1506fda1d65e5dbcf3ba2569168dba1bfa066f9f',
        '26e3c571f0a981e610d296fe8bd4211e18893d76e90fc45c210231c32b59f631')
PS_TFX = [91,0,88,33,91,1,88,34,91,2,88,35,75,26,1,82,10,93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12,82,117]
VS_TFX = [77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,113,74,27,69,82,115,74,27,77,82,129]
OWNED_INVENTORY_ELEMENTS={1685137410:3,2819552809:4,3146657388:6,3146657389:2}


def pin(path):
    path=Path(path);return dict(path=str(path.resolve()),sha256=sha(path.read_bytes()),bytes=path.stat().st_size)


class WrittenLaneMachine(Float32Machine):
    """Partial-store allocation zeros never satisfy an original source read."""
    def __init__(self,program,element,seed):
        super().__init__(program,{'49FCE899':DAMAGE_CHANNEL[element]},seed)
        self.written={(6,i):15 for i in range(len(program['defaults']))}

    def supply(self,bank,register,field,value):
        lanes=FIELDS[field];v=self.banks.setdefault((bank,register),np.zeros(4,np.float32))
        for i,lane in enumerate(lanes):v[lane]=np.float32(value[i])
        self.written[bank,register]=self.written.get((bank,register),0)|sum(1<<i for i in lanes)

    def evaluate(self,node):
        if node['op']=='read':
            bank,register,field=node['address'];required=sum(1<<i for i in FIELDS[field])
            if self.written.get((bank,register),0)&required!=required:
                raise ValueError(f'Unprovided original particle lanes {bank}:{register}:{field}')
        return super().evaluate(node)

    def apply(self,row):
        if 'target_transform' in row:raise ValueError('This material slice requires a separate transform consumer')
        self.supply(*row['target'],self.evaluate(row['expression']))


def controls(program,element,seed):
    m=WrittenLaneMachine(program,element,seed)
    if program['stages'][7]:raise ValueError('Seven-vector birth stage changed')
    # Stage0 Generic2.z reads inherited Generic1.w. Neither admitted shader
    # reads Generic2, so it is retained in complete IR but excluded from this
    # material-only dependency slice, never resolved by an allocation zero.
    for row in program['stages'][1]:m.apply(row)
    for row in program['stages'][6]:m.apply(row)
    for row in program['stages'][2]:
        if row['target']==[1,5,6]:m.apply(row)  # authored half width
        elif row['target']!=[2,6,2]:raise ValueError('Seven-vector source birth stores changed')
    life=float(m.scalar(10))
    if not .001<life<=5:raise ValueError('Invalid original seven-vector lifetime')
    keep=([1,5,5],[1,5,7],[1,4,3],[1,0,0])
    samples=[]
    for age in np.linspace(0,.999,64,dtype=np.float32):
        bank,index=program['descriptors'][0];m.supply(bank,index//4,4+index%4,[age])
        for row in program['stages'][4]:
            if row['target'] in keep:m.apply(row)
            elif row['target']!=[2,2,7]:raise ValueError('Seven-vector source age stores changed')
        # All retained values are source writes. Birth orientation, world
        # positions, path length and draw visibility are NOT filled here.
        p=m.banks;values=[life*float(age),*p[1,0],p[1,5][2],p[1,5][3],*p[5,1][:3],p[1,5][1]]
        if not np.isfinite(values).all() or not 0<values[5]<5:raise ValueError('Invalid authored seven-vector material controls')
        samples.append([float(v) for v in values])
    return dict(seed=seed,lifetime_seconds=life,
        columns=['seconds','uv_scale_x','uv_scale_y','uv_offset_x','uv_offset_y',
                 'record5_z_half_width','record5_w_radiance','generic1_r','generic1_g','generic1_b','record5_y_uv_fade'],
        samples=samples,runtime_exact_stage_ir_required=True)


def compile_ir(folder,tag,materials,staged,element):
    folder=Path(folder);raw=folder/'raw'/f'{tag}.bin';payload=raw.read_bytes()
    if len(payload)!=72 or read(raw.with_suffix('.json'))['metadata']['Reference']['Hash32']!=0x80806920:
        raise ValueError('Original seven-vector particle identity changed')
    material=f'{u32(payload,24):08X}';mat=materials[material]
    shaders=[folder/'materials'/f'{material}_{stage}.bin' for stage in ('Pixel','Vertex')]
    if tuple(sha(p.read_bytes()) for p in shaders)!=PAIR:raise ValueError('Seven-vector full original DXBC pair differs')
    ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    if ps['bytecode']!=PS_TFX or vs['bytecode']!=VS_TFX:raise ValueError('Seven-vector original TFX differs')
    if material!='80A6C7F7' or tag!='80A6C7F8':raise ValueError('Unowned seven-vector branch')
    # A source-only IR is valid before the engine's global blend-table row is
    # decoded. Preserve the raw state/index and prohibit runtime admission;
    # do not borrow a similar sibling's resolved state.
    blend_resolved='blend' in mat['render_states']
    if blend_resolved:
        expected={'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,
            'SourceAlphaBlend':2,'DestinationAlphaBlend':6,'AlphaBlendOperation':1,'RenderTargetWriteMask':15}
        if not mat['render_states'].get('blend_enabled') or any(
                row.get(k)!=v for row in mat['render_states']['blend']['BlendDesc'][:4] for k,v in expected.items()):
            raise ValueError('Resolved seven-vector original blend row differs')
    sampler=next(s for s in ps['samplers'] if s['index']==2)
    if (sampler['filter'],sampler['address_u'],sampler['address_v'],sampler['address_w'],sampler['mip_bias'],sampler['min_lod'],sampler['max_anisotropy'])!=(21,1,1,1,-.5,0,1):
        raise ValueError('Seven-vector source sampler differs')
    textures=[]
    for slot in range(2):
        texture=next(t for t in ps['textures'] if t['slot']==slot)
        if texture['dimension']!='D2' or max(texture['width'],texture['height'])>2048:raise ValueError('Unadmitted seven-vector source image')
        ref=import_texture(texture['file'],staged);mips=native_mips(texture,staged)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Original seven-vector mip data missing')
        ref.update(slot=slot,mips=mips,srgb=texture['srgb'],wrap=[True,True],native_filter=21,
            lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.])
        textures.append(ref)
    program_tag=f'{u32(payload,0):08X}';program_path=folder/'raw'/f'{program_tag}.bin';program_raw=program_path.read_bytes();program=decode(program_raw)
    if program['source_sha256']!='95aeeef6a13fe35878f71edb08057bfc63820b8466f866021d7119d104b1b42b':
        raise ValueError('Seven-vector original full particle program differs')
    if program_tag!='80A6C7EE' or program['geometry_mode']!=3 or (program['birth_transform'],program['render_transform'])!=(0,1) or program_raw[0x150]!=8:
        raise ValueError('Seven-vector native geometry/birth/render dispatch differs')
    if program['descriptors'][37]!=[1,16] or program['descriptors'][29]!=[1,7] or program['descriptors'][6]!=[1,8]:
        raise ValueError('Seven-vector original angle/distance/position record locations differ')
    return dict(schema='native_projectile_seven_vector_source_ir_v1',particle=tag,material=material,program=program_tag,
        candidate_mode=12,runtime_admitted=False,installed=False,client_tested=False,visual_acceptance=False,
        original_dx_bytecode=[pin(p) for p in shaders],source_pins=[pin(raw),pin(raw.with_suffix('.json')),pin(program_path),pin(program_path.with_suffix('.json'))],
        original_tfx=dict(pixel=PS_TFX,vertex=VS_TFX),original_program=program,textures=textures,
        original_render_states=mat['render_states'],blend_table_resolved=blend_resolved,
        blend_source_proof=mat.get('blend_table_proof'),
        original_geometry=dict(mode=3,record_float4s=7,radial_slices=8,maximum_host_subdivisions=64,maximum_quads_per_source_birth=512,
            slice_provider='01913040 -> float(i)*(1/float(program[150])); i0..7; CB115=Particle69; quaternion half-angle=3.14100003*Particle69',
            birth_angles='778720 descriptor37 ->22EFF0 from actual birth quaternion; record4.xy; not camera-facing side',
            fields={'record0':'authored UV transform','record1.w':'original accumulated path distance','record2.xyz':'source world/reference centre','record2.w':'source normalized age',
                    'record4.xy':'actual born-frame spherical angles','record5.z':'authored half width','record5.w':'authored radiance'}),
        shader_material_constants=dict(mask_exponent=float(ps['cbuffer'][128][0]),mask_power=float(np.float32(2.200000047683716)),
            uv_scale=float(np.float32(.004999999888241291)),angle_start=float(vs['cbuffer'][106][0]),angle_span=float(vs['cbuffer'][107][0])),
        material_dependency_slice=dict(executed_stages=[1,6],birth_target=[1,5,6],age_targets=list(keep for keep in ([1,5,5],[1,5,7],[1,4,3],[1,0,0])),
            excluded_dead_store='stage0 Generic2.z inherited Generic1.w is not read by either admitted material stage',
            allocation_zeros_are_inputs=False),
        reference_controls=[controls(program,element,seed) for seed in SEEDS],
        required_inputs=['actual sequence-owner birth frame, bound through Work4 selectors[0,1] and birth slot0, frozen per source birth',
                         'actual original/explicit MC source reference1 world history and source-units path distance',
                         'actual Particle77 draw visibility; never default from absent TFX cbuffer zeros',
                         *([] if blend_resolved else ['actual global blend-table row8 for raw state8454280; sibling state cannot substitute']),
                         'original depth, exposure, fog and atmospheric providers or a separately declared MC scene adapter',
                         'actual controlled-start caller/emitter lifetime and source birth scheduling; not restored by this material IR'],
        shortest_host_prerequisite='Bind the real owned entity80CEDB96 born world pose before converting descriptor37. A source-proven reconstruction from shot direction/up may be sufficient; current origin/dir fields alone do not establish that equivalence.')


def _checked_pin(proof):
    path=Path(proof['path'])
    if pin(path)['sha256']!=proof['sha256']:raise ValueError('Original seven-vector source proof changed')
    return read(path)


def owned_work77(folder,node,material):
    """Admit only this own Work's proven constant; never a visibility default."""
    proof_pin=material.get('source77_proof')
    if proof_pin is None:raise ValueError('Seven-vector own Work0 Particle77 producer proof is required')
    proof=_checked_pin(proof_pin)
    if (proof.get('schema'),proof.get('sequence'),proof.get('work_index'),proof.get('work_offset'),proof.get('particle'),proof.get('producer_kind'),proof.get('value'))!=(
            'owned_particle77_source_v1','80A6C80C',0,3096,'80A6C7F8','owned_work_envelope_times_weight',1.0):
        raise ValueError('Unowned seven-vector Particle77 producer')
    if (node['index'],node['parent'],node.get('offset'),node.get('schema'))!=(0,0,3096,'808067B9'):
        raise ValueError('Seven-vector own Work0/group0 selection differs')
    raw=Path(folder)/'raw/80A6C80C.bin';data=raw.read_bytes()
    if sha(data)!='99d5a8d88e419dc5c27ca0e91bba9a443f4523ffca262c1ffaa52ff12b012672' or proof['source_sequence']['sha256']!=sha(data):
        raise ValueError('Seven-vector actual source sequence differs')
    if data[3440:3442]!=bytes([0,1]) or u32(data,3408)!=0x80a6c7f8:
        raise ValueError('Seven-vector actual Work4 particle/frame selectors differ')
    if any(u32(data,3096+offset)!=0 for offset in (0x78,0xc0)):
        raise ValueError('Seven-vector actual source Work fade times differ')
    for offset in (0x38,0x80,0xc8):
        at=3096+offset
        code=bytes(data[p] for p in array(data,at,1));constants=[data[p:p+16] for p in array(data,at+16,16)]
        if code!=bytes.fromhex('42004c00') or constants!=[bytes.fromhex('0000803f')*4]:
            raise ValueError('Seven-vector actual source Work strength differs')
    required={'00774277','00774288','00771E75','00771E83','00771ED3','00771EE2','007732FF','0038EACA','00526EFF'}
    if not required.issubset({row['rva'] for row in proof['checked_instructions']}):
        raise ValueError('Seven-vector native Particle77 writer/qualification chain incomplete')
    if proof['source_image']['sha256']!='215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064':
        raise ValueError('Seven-vector original Particle77 source image differs')
    for source in proof['original_function_pins']:
        if pin(source['path'])['sha256']!=source['sha256']:raise ValueError('Seven-vector actual producer source listing differs')
    return dict(value=1.0,source='owned Work0 envelope times authored weight; not a MC default',
        proof=proof_pin,sequence='80A6C80C',work_index=0,independent_from_record2_w_age_gate=True)


def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    """Exact pair -> mode12 candidate, with explicit live host prerequisites.

    This converts the admitted material/birth controls, not native sequence
    execution, owner physics or scene rendering. The caller installs separately.
    """
    folder=Path(folder)
    ir=compile_ir(folder,tag,materials,shared,element)
    inventory_pin=materials['80A6C7F7'].get('source_inventory_proof')
    if inventory_pin is None:raise ValueError('Seven-vector actual own inventory/element proof is required for every layer')
    inventory_data=_checked_pin(inventory_pin);inventory=inventory_data['hash']
    if OWNED_INVENTORY_ELEMENTS.get(inventory)!=element or inventory_data['element']!=element:
        raise ValueError('Seven-vector actual owned inventory/element binding differs')
    if len(ancestry)!=1 or (ancestry[0].get('index'),ancestry[0].get('offset'),ancestry[0].get('schema'))!=(0,2912,'808091E3'):
        raise ValueError('Seven-vector source group ancestry differs')
    mat=materials['80A6C7F7'];visibility=owned_work77(folder,node,mat)
    if not ir['blend_table_resolved'] or not mat.get('blend_table_proof'):
        raise ValueError('Seven-vector actual global blend row8 proof is required')
    blend=_checked_pin(mat['blend_table_proof'])
    if (blend['index'],blend['stride'],blend['source_image']['sha256'])!=(8,132,'215dfad762392288983f4e95a6503268b57f7ebbae7a2ea98ca10af017fbf064'):
        raise ValueError('Seven-vector actual global blend row source differs')
    if pin(blend['row']['path'])['sha256']!=blend['row']['sha256'] or blend['u32']!=[8]+[1,2,6,1,2,6,1,15]*4:
        raise ValueError('Seven-vector actual global blend row differs')
    variants=[]
    for track in ir['reference_controls']:
        rows=[];life=track['lifetime_seconds']
        for sample in track['samples']:
            # Runtime20-float ABI: 0time,1width,2unused,3..5tint,
            # 6radiance,7..9unused,10..13UV,14neutral adapter slot,
            # 15source77,16..19unused. The age gate is compared at render
            # from live normalized age, never interpolated as a sample bool.
            rows.append([sample[0],sample[5],0,*sample[7:10],sample[6],0,0,0,*sample[1:5],1,visibility['value'],0,0,0,0])
        if any(len(row)!=20 for row in rows):raise ValueError('Seven-vector runtime parameter ABI differs')
        variants.append(dict(seed=track['seed'],lifetime=life,samples=rows))
    return dict(mode=12,node=node['index'],particle=tag,material='80A6C7F7',program='80A6C7EE',
        own_inventory=inventory,own_inventory_element=element,source_inventory_proof=inventory_pin,
        source_group_path=[r['index'] for r in ancestry],source_sequence='80A6C80C',
        pixel_sha256=PAIR[0],vertex_sha256=PAIR[1],program_sha256=ir['original_program']['source_sha256'],
        textures=ir['textures'],mask_exponent=1/ir['shader_material_constants']['mask_exponent'],
        source_mask_divisor=ir['shader_material_constants']['mask_exponent'],source_uv_scale=ir['shader_material_constants']['uv_scale'],
        angle_start=ir['shader_material_constants']['angle_start'],angle_span=ir['shader_material_constants']['angle_span'],
        source_distance_fade=True,source_angular_fade=True,source_linear_head_fade=False,
        source_radial_slices=8,source_trail_record_vectors=7,source_birth_angles_required=True,
        source_normalized_age=True,source_age_cutoff=float(np.float32(.999)),source_age_cutoff_bits='3F7FBE77',
        source_age_gate_in_samples=False,source_age_descriptor=[1,11],
        source_age_producer='Original76F828 writes descriptor0=[1,11], i.e.record2.w, from normalized source age before stage4; this exact program never overwrites that lane. Runtime normalized age is the explicit MC birth/history clock adapter.',
        source_birth_angles_descriptor=37,source_birth_angles_record=[4,0,1],
        source_particle77=visibility,variants=variants,
        source_path_distance_binding='VS o5.x=record1.w independent from o0.x=record1.w*.00499999989. Runtime coord.x must remain raw source path distance; PS head gate=saturate(coord.x*2).',
        source_material_record5_y='No direct PS input; original stage4 already consumes it into record0 UV offset. No extra alpha multiplier.',
        source_soft_depth='Original PS denominator v5.w=record5.z half width. Existing MC hard-depth/neutral-soft policy is a declared scene adapter, not restoration of source soft intersection.',
        scheduling_adapter='MC confirmed projectile source,20Hz birth/history; original controlled-start and native emitter scheduling unresolved',
        geometry_adapter='MC immutable world-metre history/subdivision mapped by units_per_metre; original eight axial slices and width. Actual initial born basis is a separate required source algorithm; owner later physics remains explicit adapter boundary.',
        scene_light_adapter='MC hard world depth, declared neutral soft intersection, exposure/fog/atmosphere policy; no absent native providers inferred',
        curve_sampling_adapter='64 authored float32 age samples per each of8 fixed host seed variants; source AST preserved in source IR; this does not recover native emission seed scheduling.',
        source_blend_proof=mat['blend_table_proof'],source_shader_pins=ir['original_dx_bytecode'],
        native_sequence_execution=False,native_emitter_complete=False,partial_effect=True,visual_acceptance=False)
