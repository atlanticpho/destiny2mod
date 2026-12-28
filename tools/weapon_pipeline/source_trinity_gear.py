"""Original plate/detail-normal/cube forward programs with explicit extern gaps.

Admission checks the complete normalized source-program token contract, rather
than weapon or material IDs. Pixel-byte hashes are provenance only. This does
not claim bit-identical cross-API ANISO4 filtering or bound native VS inputs.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import hashlib
import json
import re
from pathlib import Path
import numpy as np
from source_motion import read,sha
from reticle_material import decode,vector,prune_vector_lanes,evaluate
from source_material_inputs import compile_outputs
from source_gear_pattern import mask_sampler,body_view_adapter
from source_lens_assets import FACES
from source_entity_plate_mips import reference as plate_reference
from shared_textures import import_texture

ROOT=_project_path(Path(__file__)).resolve().parents[2]
GPU_REPORT=_project_path(ROOT/'build/trinity-sampling-20261008/full-ps-extended.json')
GPU_BASELINE=dict(equation_constant_texture_cases=162,equations_passed=True,
    original_texture_sweep_cases=324,all_original_texture_pixels_passed=False,
    maximum_normalized_error=.10456512123346329,normalized_tolerance=.005,
    threshold_unchanged=True,quantified_cross_api_anisotropic_sampling_difference=True,
    exact_hardware_filter_algorithm_decoded=False)


def validate_gpu_report(report,contract):
    """Admit only a complete unchanged-source GPU report for these exact bytes.

    Reports are build evidence, never a permanent successful flag. A shader,
    program, original plate/cube mip or factory constant change invalidates it.
    """
    errors=[]
    if report.get('status')!='passed':errors.append('GPU report did not pass')
    if report.get('engineering_tolerance')!=.005:errors.append('Changed source engineering threshold')
    if report.get('source_ps_unmodified')is not True:errors.append('Source PS was modified')
    if report.get('production_runtime_modified')is not True or report.get('legacy_aniso_negative_control'):
        errors.append('Report is not the production shader')
    for name,expected in contract.items():
        if report.get(name)!=expected:errors.append('Changed '+name)
    cases=report.get('cases',[])
    if len(cases)<324 or sum(c.get('source_kind')=='constant'for c in cases)<162 or sum(c.get('source_kind')=='source_plate_native_mips'for c in cases)<162:
        errors.append('Incomplete original texture/equation sweep')
    if {c.get('material')for c in cases}!={'80CFA916','80CFA91B'}:errors.append('Incomplete original program pair')
    values=[c.get('max_normalized_error',float('nan'))for c in cases]
    if not values or not np.isfinite(values).all() or max(values)>=.005:
        errors.append('Original source sample sweep outside tolerance')
    if values and np.isfinite(values).all() and report.get('maximum_normalized_error')!=max(values):
        errors.append('Report maximum does not match samples')
    return errors


def gpu_acceptance(folder,plate_refs,shared,gear,cube,materials=None,report_path=GPU_REPORT):
    """Return validated evidence, retaining the historical failed baseline."""
    result=dict(prior_baseline=copy.deepcopy(GPU_BASELINE),all_original_texture_pixels_passed=False,
        quantified_cross_api_anisotropic_sampling_difference=True,
        normalized_tolerance=.005,threshold_unchanged=True,report=str(report_path),
        scope='Exact plate/detail/cube PS sampling and arithmetic under stated scene inputs; not native live providers or complete scene rendering')
    try:
        from PIL import Image
        from native_glsl import load
        folder=_project_path(Path(folder));shared=_project_path(Path(shared));report_path=_project_path(Path(report_path))
        if materials is None:materials={m['material']:m for m in read(folder/'materials.json')}
        def rgba_mips(reference):
            return [np.ascontiguousarray(Image.open(shared/r['asset']).convert('RGBA'),dtype='u1')for r in reference['mips']]
        plate_hashes={kind:[sha(v.tobytes())for v in rgba_mips(plate_refs[field])]
            for field,kind in (('mask','AlbedoPlate'),('normal','NormalPlate'),('gstack','GStackPlate'))}
        faces=[]
        for face in FACES:
            values=[]
            for ref in cube['faces'][face].get('mips',[cube['faces'][face]]):
                image=np.asarray(Image.open(shared/ref['asset']).convert('RGBA'),np.float32)/255
                if cube['srgb']:image[...,:3]=np.where(image[...,:3]<=.04045,image[...,:3]/12.92,((image[...,:3]+.055)/1.055)**2.4)
                values.append(sha(np.ascontiguousarray(image,dtype=np.float32).tobytes()))
            faces.append(values)
        shader=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_trinity.fsh')
        contract=dict(production_shader_sha256=sha(load(shader).encode()),
            source_pixel_sha256={tag:sha((folder/f'{tag}_Pixel.bin').read_bytes())for tag in ('80CFA916','80CFA91B')},
            source_plate_mip_sha256=plate_hashes,source_environment_mip_sha256=faces,
            factory_gear_constants_sha256=sha(np.asarray(gear,'f4').tobytes()),
            source_pixel_cbuffer_sha256={tag:sha(np.asarray(materials[tag]['stages']['Pixel']['cbuffer'],'f4').tobytes())for tag in ('80CFA916','80CFA91B')},
            source_sampler_sha256={tag:sha(json.dumps(materials[tag]['stages']['Pixel']['samplers'],sort_keys=True).encode())for tag in ('80CFA916','80CFA91B')},
            factory_primary_detail_normal_sha256=sha((np.asarray(Image.open(shared/plate_refs['detail_normal']['asset']).convert('RGBA'),np.float32)/255).tobytes()))
        report=read(report_path);errors=validate_gpu_report(report,contract)
        result.update(validation_errors=errors,report_sha256=sha(report_path.read_bytes()),validated_contract=contract)
        if not errors:
            result.update(all_original_texture_pixels_passed=True,equations_passed=True,
                quantified_cross_api_anisotropic_sampling_difference=False,
                equation_constant_texture_cases=sum(c['source_kind']=='constant'for c in report['cases']),
                original_texture_sweep_cases=len(report['cases']),maximum_normalized_error=report['maximum_normalized_error'],
                fractional_mip_compatibility=report['fractional_mip_compatibility'])
    except (OSError,ValueError,KeyError,TypeError)as error:
        result['validation_errors']=[str(error)]
    return result


CONTRACTS={
    'bb27cde78053b137ad08f385ab0ce56e376f447f779529d249d6006e65fe0140':
        (54,37,'56d11552243b56016e2fe18be4851555946aae74b41ec2ed64751828cdebb8d0'),
    'd2262b40137838ba39aac80c64e32cd4cea257847d8ee5ae48ec38311063278d':
        (55,50,'bcda1c0b273bf189a8144480eb6b9608d898397db90fb163a4dcb4fe2e124902'),
}


def token_contract(text):
    text=re.sub(r'//[^\n]*|/\*.*?\*/','',text,flags=re.S)
    tokens=re.findall(r'[A-Za-z_]\w*|0x[0-9a-fA-F]+|\d+(?:\.\d*)?(?:[eE][-+]?\d+)?|[^\s]',text)
    return hashlib.sha256(' '.join(tokens).encode()).hexdigest()


def identify(pixel,vertex):
    contract=CONTRACTS.get(token_contract(pixel))
    if contract is None:return None
    variant,length,expected_vertex=contract
    if token_contract(vertex)!=expected_vertex:raise ValueError('Changed source plate/cube vertex program')
    return variant,length


def uv1_contract(part):
    uv=np.asarray(part['uv'],float);uv1=np.asarray(part['uv1'],float)
    if uv.shape!=uv1.shape or uv.shape!=(len(part['positions']),2):raise ValueError('Missing source detail UV stream')
    if part.get('uv1_provenance',{}).get('convention')!='native_d3d':raise ValueError('Unverified original detail UV convention')
    error=float(np.max(abs(uv1-(uv*[1,-1]+[0,1]))))
    if not np.isfinite(error)or error>1e-6:raise ValueError('Independent UV1 stream cannot be replaced by source UV0')
    slots=np.asarray(part['colour_slots'],float)
    if slots.shape!=(len(uv),4)or not np.allclose(slots,[.333,0,.25,0],atol=1e-7):
        raise ValueError('Forward detail normal consumer currently requires proven Weapon1Primary vertices')
    return dict(convention='native_d3d',source_uv1_provenance=part['uv1_provenance'],
        equivalent_to_top_origin_source_uv0=True,maximum_difference=error,
        shader_adapter='original UV reconstructed with uv_transform; no second UV1 flip',
        actual_gear_slot=0,actual_gear_channel='Weapon1Primary')


def gear_constants(root):
    dyes=sorted(read(_project_path(Path(root)/'source/dyes.json')),key=lambda d:d['channel'])
    if len(dyes)!=3:raise ValueError('Original cb7 requires three complete weapon dye channels')
    cb=np.zeros((63,4),float)
    fields=['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams',
        'RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']
    for i,row in enumerate(dyes):
        for j,key in enumerate(('DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform')):cb[i*3+j]=row['fields'][key]
        for j,prefix in enumerate(('Primary','Secondary')):
            for k,key in enumerate(fields):cb[9+(i*2+j)*9+k]=row['fields'][prefix+key]
    if not np.isfinite(cb).all():raise ValueError('Nonfinite source gear constants')
    return cb.tolist(),dyes


def vertex_policy(stage,variant):
    if variant==54:return dict(object_deformation=False,original_dynamic_vertex_execution_verified=False)
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if vm['status']!='decoded'or set(vm['outputs'])!={'0','1','4'}or len(stage['cbuffer'])!=6:
        raise ValueError('Changed six-constant G/B deformation TFX')
    keys={i.get('key')for i in vm['inputs']if i['kind']=='object_channel'}
    if len(vm['inputs'])!=3 or keys!={'1C433B39','D9C46BC4','D9ED22AC'}:raise ValueError('Changed source deformation input contract')
    inputs={key:[0.]*4 for key in keys};cb=[vector(v)for v in stage['cbuffer']]
    for key,output in vm['outputs'].items():cb[int(key)]=evaluate(prune_vector_lanes(output['expression']),inputs)
    # Both source color groups must stay at their original positions at neutral.
    for colour in ((0,1,0,1),(0,0,1,1),(0,0,0,1)):
        a=np.clip([cb[0][0],cb[1][0]*colour[1],cb[2][0]],-np.asarray(cb[3][:3]),cb[3][:3])
        b=np.clip([cb[2][0],cb[4][0]*colour[2],cb[2][0]],-np.asarray(cb[5][:3]),cb[5][:3])
        if np.max(abs(a+b))>1e-12:raise ValueError('Neutral VS deformation is not identity')
    return dict(object_deformation=True,constant_count=6,source_colour_components=['G','B'],tfx=vm,
        neutral_inputs=inputs,neutral_constants=cb,neutral_displacement_metres=[0,0,0],
        applied_policy='retain source geometry; unresolved original channels explicitly zero',
        source_skinning_order='clamped source offset before bone skinning',
        original_dynamic_vertex_execution_verified=False,
        remaining=['Original 1C433B39/D9C46BC4/D9ED22AC providers and dynamic six-constant G/B VS execution'])


def compile_layer(root,chart,material,folder,shared,bones,uv,reference,geo):
    root=_project_path(Path(root));folder=_project_path(Path(folder));tag=material['material']
    family=identify((folder/f'{tag}_Pixel.hlsl').read_text(),(folder/f'{tag}_Vertex.hlsl').read_text())
    if family is None:return None
    variant,length=family
    stage=material['stages']['Pixel'];cb=[vector(v)for v in stage['cbuffer']]
    if len(cb)!=length or stage['buffer_slot']!=0:raise ValueError('Changed plate/detail/cube pixel constant layout')
    state=material['render_states'];blend=state['blend']['BlendDesc'][0]
    expected=dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15)
    if not state['blend_enabled']or any(blend[k]!=v for k,v in expected.items()):raise ValueError('Unverified source premultiplied forward blend')
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    for output in vm['outputs'].values():output['expression']=prune_vector_lanes(output['expression'])
    from source_world_effects import DAMAGE_CHANNEL
    damage=DAMAGE_CHANNEL[read(_project_path(root/'api_inventory.json'))['element']]
    def element(e):
        if e.get('op')=='input'and e.get('kind')=='object_channel'and e.get('key')=='49FCE899':return dict(op='constant',value=[damage]*4)
        return {k:element(v)if k=='arg'else[element(x)for x in v]if k=='args'else v for k,v in e.items()}
    compiled=copy.deepcopy(vm)
    for o in compiled['outputs'].values():o['expression']=element(o['expression'])
    curves,times,objects,neutral=compile_outputs(compiled,cb)
    neutral=[i for i in neutral if i.get('key')!='49FCE899']
    entity=chart['entity'];parts=read(_project_path(root/'source/models'/f'{entity}.json'));parts=parts if isinstance(parts,list)else[parts]
    source=next(p for p in parts if p['index']==chart['part']['index']and p['material']==tag)
    uv_proof=uv1_contract(source);vs_proof=vertex_policy(material['stages']['Vertex'],variant)
    from source_vertex_deform import map_mesh
    from convert import split_tiled_uv,rigid_bones
    rig=read(_project_path(root/'converted/first_person/rig.json'))
    stream=split_tiled_uv(dict(source,colours=source['tangents']),rigid_bones(source,{b['index']for b in rig['source']}))
    tangents={b['name']:[[t[1],-t[2],-t[0],t[3]]for t in map_mesh(stream,b,rig['units_per_metre'],uv)['colours']]
        for b in geo['bones']if b['name']in bones}
    if not bones or set(tangents)!=set(bones):raise ValueError('Missing source plate/cube tangent mapping')
    gear,dyes=gear_constants(root)
    detail=import_texture(_project_path(root/'source/textures'/f"{dyes[0]['textures'][1]}.png"),shared)
    detail=dict(detail,mips=[dict(detail)])  # Only source mip0 was exported.
    inputs={i['slot']:i['resource']for i in reference.get('inputs',[])if i['stage']=='Pixel'}
    cube=inputs.get(26)
    if not cube or cube['dimension']!='CUBE'or not cube.get('native_mip_chain_preserved'):raise ValueError('Missing original cube mip contract')
    layer=dict(program='d2_lens_gear_pattern_v1',gear_variant=variant,material=tag,bones=bones,
        uv_transform=uv,cbuffer=cb+[[0.]*4 for _ in range(51-length)],ads_gain=[1.]*1001,
        dynamic_constants=curves,time_constants=times,object_constants=objects,
        tangent=[1,0,0,1],tangents=tangents,faces=[cube['faces'][f]for f in FACES],cube_srgb=cube['srgb'],
        source_gear_constants=gear,detail_normal=detail,detail_normal_srgb=False)
    if variant==55:
        from source_trinity_vertices import compile_profile
        layer['vertex_deformation'],vertex_runtime=compile_profile(root,chart,material,geo,uv)
        vs_proof.update(runtime_enabled=True,applied_policy=layer['vertex_deformation']['input_policy'],
            original_dynamic_vertex_execution_verified=vertex_runtime['gpu_acceptance']['original_dynamic_vertex_execution_verified'],
            runtime_proof=vertex_runtime,remaining=vertex_runtime['remaining'])
    plate_proofs={}
    for field,kind,slot in (('mask','AlbedoPlate',2),('normal','NormalPlate',3),('gstack','GStackPlate',4)):
        ref,proof=plate_reference(root,entity,kind,shared)
        if proof['mip_count']<2:raise ValueError('Native source plate mip chain missing')
        wrap,lod,sampler=mask_sampler(stage,vm,slot,ref,allow_anisotropic=True)
        if sampler['descriptor']['filter']!=85:raise ValueError('Source plate requires original anisotropic sampler')
        if field=='mask':layer['pattern_wrap']=wrap;layer['mask_srgb']=proof['srgb']
        elif wrap!=layer['pattern_wrap']or proof['srgb']:raise ValueError('Unverified linear source normal/GStack sampler')
        layer[field]=ref;layer[field+'_lod']=lod;layer[field+'_anisotropy']=sampler['descriptor']['max_anisotropy']
        proof['sampler']=sampler;plate_proofs[field]=proof
    layer['detail_normal_wrap'],layer['detail_normal_lod'],detail_sampler=mask_sampler(stage,vm,1,detail)
    _,layer['cube_lod'],cube_sampler=mask_sampler(stage,vm,5,layer['faces'][0])
    body=body_view_adapter(root,chart,source,layer)
    if body:layer['body_views']=True
    proof=dict(material=tag,variant=variant,pixel_sha256=sha((folder/f'{tag}_Pixel.bin').read_bytes()),
        vertex_sha256=sha((folder/f'{tag}_Vertex.bin').read_bytes()),full_source_token_contract=dict(pixel=token_contract((folder/f'{tag}_Pixel.hlsl').read_text()),vertex=token_contract((folder/f'{tag}_Vertex.hlsl').read_text())),
        tfx=vm,source_plate_mips=plate_proofs,detail_normal_sampler=detail_sampler,cube_sampler=cube_sampler,
        source_uv1=uv_proof,source_vs_deformation=vs_proof,
        detail_normal_source=dict(texture=dyes[0]['textures'][1],gear_slot=0,mip_count=1,original_remaining_mips_exported=False),
        adapter=dict(neutral_object_inputs=neutral,element_channel={'49FCE899':damage},ambient=1,exposure=1,atmosphere=1,screen_visibility=1,body_views=body),
        gpu_acceptance=gpu_acceptance(folder,layer,shared,gear,cube),
        native_runtime_complete=False)
    return layer,proof
