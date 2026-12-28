"""Identify the exported colour stream consumed by a verified deformation VS.

Alkahest ModelBuffers::bind binds the colour buffer to VS t0; VertexBuffer
creates its SRV as R8G8B8A8_UNORM. This is NOT the mesh's unused +0x0c field.
No animation input or converted/skinned vertex mapping is guessed here.
"""
import math
import struct
from pathlib import Path
from inspect_clips import array
from source_motion import read,sha
from reticle_material import decode, evaluate, vector


def inspect(root,chart,material):
    root=Path(root);source=root/'source';entity=chart['entity'];part=chart['part']['index']
    metadata=read(source/'part_visibility.json')
    candidates=[r for r in metadata if r['entity']==entity and r['part']==part and r['material']==material['material'] and r['stage']==chart['part']['render_stage']]
    if len(candidates)!=1:raise ValueError('Ambiguous deformation part identity')
    row=candidates[0];path=source/'raw'/f"{row['model']}.bin";data=path.read_bytes()
    if sha(data).lower()!=read(path.with_suffix('.json'))['sha256'].lower():raise ValueError('Deformation model SHA')
    meshes=array(data,16,128)
    if not 0<=row['mesh']<len(meshes):raise ValueError('Deformation mesh index')
    mesh=meshes[row['mesh']]
    if struct.unpack_from('<I',data,meshes[0]-8)[0]!=0x80806EC5:raise ValueError('Deformation mesh schema')
    buffer=struct.unpack_from('<I',data,mesh+20)[0]
    if buffer==0xffffffff:raise ValueError('Missing source colour buffer; fallback not proven')
    raw=read(source/'models'/f'{entity}.json');raw=raw if isinstance(raw,list) else [raw]
    choices=[p for p in raw if p['index']==part and p['material']==material['material'] and p['render_stage']==chart['part']['render_stage']]
    if len(choices)!=1:raise ValueError('Ambiguous colour-stream export')
    p=choices[0];colours=p['colours'];indices=p['vertex_indices']
    if not len(colours)==len(indices)==len(p['positions']):raise ValueError('Colour/vertex count mismatch')
    if any(len(v)!=4 or any(not math.isfinite(x) or x<0 or x>1 for x in v) for v in colours):raise ValueError('Invalid normalized colour')
    stage=material['stages']['Vertex'];vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    from source_input_provenance import trace
    provenance=trace(root,{i['key'] for i in vm['inputs'] if i['kind']=='object_channel'})
    return dict(model=row['model'],model_sha256=sha(data),entity=entity,part=part,mesh=row['mesh'],
        vertex_t0_buffer=f'{buffer:08X}',vertex_t0_source='mesh +0x14 colour buffer; R8G8B8A8_UNORM',
        unused_mesh_0c=f'{struct.unpack_from("<I",data,mesh+12)[0]:08X}',
        source_vertex_indices=indices,source_colours=colours,vertex_tfx=vm,input_provenance=provenance,
        data_export_missing=False,runtime_enabled=False,
        remaining=['F061CA4E engine input binding','converted/skinned vertex displacement and optical anchor propagation'])


def displacement(colour, constants):
    """Verified VS prefix: colour G/R select two independently clamped offsets.

    Coordinates are dequantized Destiny metres, BEFORE bone skinning. The
    material's 0th constant supplies X/Z; it must not be silently discarded.
    """
    a=[constants[0][0], constants[1][1]*colour[1], constants[0][0]]
    b=[constants[0][0], constants[3][0]*colour[0], constants[0][0]]
    return [min(constants[2][i],max(-constants[2][i],a[i]))+
            min(constants[4][i],max(-constants[4][i],b[i])) for i in range(3)]


def parameters(profile, inputs):
    cb=[v[:] for v in profile['constants']]
    for k,expr in profile['expressions'].items():cb[int(k)]=evaluate(expr,inputs)
    return cb


def map_mesh(part, bone, scale, uv_transform):
    """Match source attributes by position AND UV, then reproduce corner dedup.

    Works after atlas repacking and UV clipping. A coincident UV seam may have
    different colours, so position-only matching would be incorrect.
    """
    import numpy as np
    from convert import vector as basis
    source=np.array([basis(p,scale) for p in part['positions']])
    normals=np.array([basis(n) for n in part['normals']]) if 'normals' in part else None
    suv=np.asarray(part['uv'],float)*[1,-1]+[0,1]
    colours=np.asarray(part['colours'],float)
    mesh=bone['poly_mesh'];pivot=np.asarray(bone.get('pivot',[0,0,0]),float)
    triangles=[]
    if 'triangles' in part and 'vertex_indices' in part:
        lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
        triangles=[[lookup[int(v)] for v in face] for face in part['triangles']]
    positions=[];values=[];corners={}
    # Coincident source faces may intentionally have different colour selectors.
    # A position/UV search cannot distinguish them. Preserve source vertex order
    # only when the complete indexed topology AND every source attribute agree;
    # a changed/reordered user mesh still takes the strict seam resolver below.
    indexed=False
    if (triangles and len(mesh['positions'])==len(source) and normals is not None
            and len(mesh['normals'])==len(source) and len(mesh['uvs'])==len(source)):
        expected=[[[i,i,i] for i in face] for face in triangles]
        indexed=(mesh['polys']==expected
            and np.max(abs(source-np.asarray(mesh['positions'])))<1e-4
            and np.max(abs(normals-np.asarray(mesh['normals'])))<1e-4
            and np.max(abs(suv-(np.asarray(mesh['uvs'])*uv_transform[:2]+uv_transform[2:])))<1e-5)
    for poly in mesh['polys']:
        for corner in poly:
            key=tuple(corner)
            if key in corners:continue
            pi,ni,ui=corner;p=np.asarray(mesh['positions'][pi],float)
            t=np.asarray(mesh['uvs'][ui])*uv_transform[:2]+uv_transform[2:]
            if indexed:
                corners[key]=len(values);positions.append(((p-pivot)*[1,-1,1]).tolist())
                values.append(colours[pi].tolist())
                continue
            match=(np.max(abs(source-p),axis=1)<1e-4)&(np.max(abs(suv-t),axis=1)<1e-5)
            if normals is not None:match&=np.max(abs(normals-np.asarray(mesh['normals'][ni],float)),axis=1)<1e-4
            matches=np.where(match)[0]
            if not len(matches):raise ValueError('Deformation vertex has no source position/UV match')
            if not np.allclose(colours[matches],colours[matches[0]],atol=1e-7) and triangles:
                # Resolve coincident tangent seams using the owning source face.
                face_p=np.array([mesh['positions'][c[0]] for c in poly])
                face_uv=np.array([mesh['uvs'][c[2]] for c in poly])*uv_transform[:2]+uv_transform[2:]
                candidates=[]
                for candidate in matches:
                    for face in triangles:
                        if candidate not in face:continue
                        if all(any(np.max(abs(source[v]-p2))<1e-4 and np.max(abs(suv[v]-t2))<1e-5 for v in face) for p2,t2 in zip(face_p,face_uv)):
                            candidates.append(candidate);break
                if candidates:matches=np.array(candidates)
            if not np.allclose(colours[matches],colours[matches[0]],atol=1e-7):
                raise ValueError('Ambiguous source vertex colour at seam')
            corners[key]=len(values);positions.append(((p-pivot)*[1,-1,1]).tolist())
            values.append(colours[matches[0]].tolist())
    return dict(positions=positions,colours=values)


def compile_profile(root, chart, material, geo, uv_transform,program='colour_clamp_v1'):
    from convert import split_tiled_uv, rigid_bones
    root=Path(root);proof=inspect(root,chart,material)
    vm=proof['vertex_tfx'];stage=material['stages']['Vertex']
    x_axis=program=='colour_x_clamp_v1'
    if program not in ('colour_clamp_v1','colour_x_clamp_v1'):raise ValueError('Unknown deformation program')
    if vm['status']!='decoded' or set(vm['outputs'])!=({'0','3','5'} if x_axis else {'1','3'}):raise ValueError('Unsupported deformation TFX layout')
    if any(i['kind']!='object_channel' for i in vm['inputs']):raise ValueError('Unbound deformation extern')
    cb=[vector(v) for v in stage['cbuffer']]
    if len(cb)!=(7 if x_axis else 5) or any(v<0 for k in ((2,4,6) if x_axis else (2,4)) for v in cb[k][:3]):raise ValueError('Invalid deformation limits')
    rig=read(root/'converted/first_person/rig.json');scale=rig['units_per_metre']
    if not math.isfinite(scale) or scale<=0:raise ValueError('Invalid deformation model scale')
    entity=chart['entity'];rows=read(root/'source/models'/f'{entity}.json');rows=rows if isinstance(rows,list) else [rows]
    part=next(p for p in rows if p['index']==chart['part']['index'])
    part=split_tiled_uv(part,rigid_bones(part,{b['index'] for b in rig['source']}))
    prefix=f"mesh_{entity.lower()}_{part['index']}_"
    meshes={b['name']:map_mesh(part,b,scale,uv_transform) for b in geo['bones'] if b['name'].startswith(prefix) and b.get('poly_mesh')}
    if not meshes:raise ValueError('Missing deformation mesh')
    profile=dict(program=program,constants=cb,
        expressions={k:o['expression'] for k,o in vm['outputs'].items()},
        neutral_inputs={i['key']:[0.]*4 for i in vm['inputs']},
        units_per_metre=scale,meshes=meshes,
        input_policy='Unbound engine leaves remain explicit neutral values; no shot/recoil alias')
    proof.update(runtime_enabled=True,engine_input_bound=False,
        runtime_vertices=sum(len(m['colours']) for m in meshes.values()),
        remaining=['F061CA4E engine input binding; neutral value is not native gameplay parity'])
    return profile,proof


def bind_source_scope(root, chart, layer, proof):
    """Bind vertex inputs only through the selected owner's proven namespace graph.

    Render-wide aliases/neutral values cannot replace a source interpolator.
    A failed closure leaves the explicit prior gap, never an ADS/firing guess.
    """
    from source_material_object_scope import compile_scope
    deform=layer['vertex_deformation']
    keys=set(deform['neutral_inputs'])
    if not keys:return
    try:
        scope=compile_scope(root,chart['entity'],keys)
    except (ValueError,KeyError,FileNotFoundError) as error:
        proof['object_scope_gap']=str(error)
        return
    if set(scope['bindings'])!=keys:raise ValueError('Vertex scope export mismatch')
    layer['object_scope']=scope
    deform['neutral_inputs']={}
    deform['input_policy']='Explicit selected-owner namespace outputs; original local interpolation; MC 60 Hz cross-object schedule'
    proof.update(engine_input_bound=True,object_scope=scope['source_evidence'],
        remaining=['Native live object handles and cross-object registration order remain MC adapters'])


def compile_axis_rotation(root,chart,material,geo,uv_transform):
    """Verified 99252e3f / 06bdc466 VS: quaternion axis rotation before skinning."""
    from convert import split_tiled_uv,rigid_bones,vector as basis
    root=Path(root);stage=material['stages']['Vertex']
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    cb=[vector(v) for v in stage['cbuffer']]
    if len(cb)!=3 or vm['status']!='decoded' or set(vm['outputs'])!={'1'}:
        raise ValueError('Unverified source axis rotation layout')
    if any(i.get('kind')!='object_channel' or i['key']!='79FD498A' for i in vm['inputs']):
        raise ValueError('Unbound source axis rotation input')
    if sum(v*v for v in cb[0][:3])<1e-12:raise ValueError('Zero source rotation axis')
    rig=read(root/'converted/first_person/rig.json');scale=rig['units_per_metre']
    entity=chart['entity'];parts=read(root/'source/models'/f'{entity}.json')
    parts=parts if isinstance(parts,list) else [parts]
    part=next(p for p in parts if p['index']==chart['part']['index'])
    part=split_tiled_uv(dict(part,colours=[[0.,0.,0.,0.] for _ in part['positions']]),rigid_bones(part,{b['index'] for b in rig['source']}))
    prefix=f"mesh_{entity.lower()}_{part['index']}_";meshes={}
    for bone in geo['bones']:
        if not bone['name'].startswith(prefix) or not bone.get('poly_mesh'):continue
        m=map_mesh(part,bone,scale,uv_transform)
        pivot=basis(cb[2][:3],scale);origin=bone.get('pivot',[0,0,0])
        m['rotation_pivot']=[(pivot[k]-origin[k])*(-1 if k==1 else 1) for k in range(3)]
        meshes[bone['name']]=m
    if not meshes:raise ValueError('Missing source axis rotation meshes')
    profile=dict(program='axis_rotation_v1',constants=cb,expressions={'1':vm['outputs']['1']['expression']},
        neutral_inputs={'79FD498A':[0.]*4},units_per_metre=scale,meshes=meshes,
        input_policy='native parent.fp_iron_sight is the MC ADS blend; no authored angle override')
    return profile,dict(vertex_tfx=vm,rotation='q=(axis*sin(3.14100003*cb1.x),cos(3.14100003*cb1.x)); q*p*q^-1 before source bone skinning',
        runtime_enabled=True,engine_input_bound=True)
