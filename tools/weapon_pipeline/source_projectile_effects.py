"""Compile barrel-owned projectile VFX, separate from weapon muzzle resources.

Original particle VM curves and exact GPU-family material inputs are retained.
MC supplies entity motion, 20 Hz emission points and element/perspective dispatch;
the native sequence/emitter scheduler is not claimed to be recovered.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, shutil, struct
from pathlib import Path
import numpy as np
from source_motion import read, write, sha, u32
from particle_curves import decode, Machine, FIELDS
from source_fire_effects import sequence_nodes
from source_lens_assets import native_mips
from shared_textures import import_texture, install_references
from decode_action_selectors import fnv

SEEDS=(123,456,789,1357,2468,31415,27182,65535)
ELEMENTS={1:'kinetic',2:'arc',3:'thermal',4:'void',6:'stasis',7:'strand'}
DAMAGE_CHANNEL={1:0,2:2,3:1,4:3,6:5,7:6}

def selected_nodes(nodes,element):
    groups={n['index']:n for n in nodes if n['group']=='group'}
    names={fnv(n):n for n in ('kinetic','thermal','arc','void','stasis','strand','prism','shared','1st','3rd')}
    # Both original names occur in projectile-owned sequences. The API's
    # Solar element selects thermal/solar branches; this is an explicit MC
    # element adapter, not a recovered native sequence executor.
    names[fnv('solar')]='thermal'
    selected=[]
    for n in nodes:
        if not n.get('particles') or n['start']!=0:continue
        ancestry=[];p=n['parent'];seen=set()
        while p>=0:
            if p in seen or p not in groups:raise ValueError('Invalid projectile ancestry')
            seen.add(p);row=groups[p];ancestry.append(row);p=row['parent']
        labels=[names[r['name_hash']] for r in ancestry if r['name_hash'] in names]
        def admitted_group(r):
            if r['start']!=0:return False
            if r['schema']=='808091E3':return True
            gate=r.get('scalar_gate')
            return r['schema']=='808091D9' and gate and gate['channel']=='49FCE899' and gate['lower']<=DAMAGE_CHANNEL[element]<gate['upper']
        if not all(admitted_group(r) for r in ancestry):continue
        if '1st' in labels:continue
        specific=[v for v in labels if v in ELEMENTS.values() or v=='prism']
        if specific and specific!=[ELEMENTS.get(element)]:continue
        if not specific and 'shared' not in labels:continue
        selected.append((n,ancestry))
    return selected

def samples(program,mode,element,seed):
    identity=np.array([[0,0,0,0],[0,0,0,1]],np.float32)
    # The source's unclassified 69420EF1 is explicitly neutral; its effect is
    # kept in the report, never presented as a recovered gameplay input.
    def terms(n):
        yield n
        if 'arg' in n:yield from terms(n['arg'])
        for child in n.get('args',[]):yield from terms(child)
    clock_writes=[(stage,w) for stage,rows in enumerate(program['stages']) for w in rows
                  if any(n['op']=='host_scalar' for n in terms(w['expression']))]
    uniforms=None
    if clock_writes:
        if mode!=2 or any(stage!=1 or w.get('target',[])[:1]!=[5] or any(n['op']=='host_scalar' and n['index']!=1 for n in terms(w['expression'])) for stage,w in clock_writes):
            raise ValueError('Unbound projectile clock outside the verified material stage')
        if any(w.get('target',[])[:2]==[5,0] for stage in (2,3,4,5,6) for w in program['stages'][stage]):
            raise ValueError('Projectile clock requires an additional material stage')
        # A material-only clock may not leak into curves sampled at export.
        # Conservative lane taint makes new particle/physics consumers fail.
        tainted=set()
        for stage in (7,0,1,6,2,3,4,5):
            for w in program['stages'][stage]:
                leaves=list(terms(w['expression']))
                dynamic=any(n['op']=='host_scalar' or (n['op']=='read' and any((n['address'][0],n['address'][1],lane) in tainted for lane in FIELDS[n['address'][2]])) for n in leaves)
                if dynamic and stage not in (7,0,1):raise ValueError('Projectile clock reaches a sampled particle control')
                if dynamic and w.get('target',[])[:1]!=[5]:raise ValueError('Projectile clock escapes material uniforms')
                if 'target' in w:
                    bank,register,field=w['target']
                    for lane in FIELDS[field]:
                        key=(bank,register,lane)
                        if dynamic:tainted.add(key)
                        else:tainted.discard(key)
        from source_prism_flash import uniform_expressions
        uniforms=uniform_expressions(program,[0],seed)
        if not any(n['op']=='host_scalar' for n in terms(uniforms[0])):
            raise ValueError('Projectile clock does not reach the bound mask transform')
    m=Machine(program,{'49FCE899':DAMAGE_CHANNEL[element],'69420EF1':0},seed,host_scalars={1:0},transforms={0:identity})
    for bank in (2,5):
        for i in range(10):m.banks[bank,i]=np.zeros(4)
    if mode==1:
        if any(w.get('target',[])[:2]==[5,3] and 0 in FIELDS[w['target'][2]] for stage in program['stages'] for w in stage):
            raise ValueError('Source visibility has a writer; cannot apply neutral emitter visibility')
        m.banks[5,3][0]=1 # Explicit unobstructed MC emitter visibility.
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<=5:raise ValueError('Unsupported projectile particle lifetime')
    rows=[]
    for age in np.linspace(0,.999,64):
        bank,index=program['descriptors'][0];m.banks[bank,index//4][index%4]=age;m.stage(4)
        p=lambda i:m.banks[1,i]
        if mode==1:
            # Original mode0 VS: v6.y radius, v3.xy aspect, v7.y turn;
            # PS Generic[2] colour, v6.x distortion, v6.zw mask bias/gain.
            row=[life*age,p(6)[1],p(7)[1]*6.282+p(2)[3],*m.banks[5,2][:3],p(7)[0],p(6)[3],p(6)[2],p(6)[0],*p(0),p(3)[0],p(3)[1],m.banks[5,3][0] if p(1)[3]<=.999 else 0,0,0,0]
        else:
            # Original mode2 VS reads an 8-vec4 trail record. The engine
            # length/position fields are supplied by actual MC history.
            row=[life*age,p(6)[0],0,*p(4)[:3],p(6)[3],p(6)[2],p(6)[1],p(5)[3],*p(0),1,1,*m.banks[5,0]]
        if not np.all(np.isfinite(row)) or len(row)!=20 or not 0<=row[1]<5:raise ValueError('Invalid projectile stream')
        rows.append([round(float(x),7) for x in row])
    result=dict(lifetime=float(life),samples=rows)
    if uniforms:
        result.update(uniform_expressions=uniforms,clock_adapter='MC unpaused seconds modulo 28800 -> original host_scalar[1]; live Generic0 mask transform')
    return result

def family(folder,material):
    pair=tuple(sha((folder/'materials'/f'{material}_{stage}.bin').read_bytes()) for stage in ('Pixel','Vertex'))
    # Full SHA equality from the extracted original files, never weapon IDs.
    known=read(_project_path(Path(__file__)).parent/'profiles/projectile_gpu_families.json')
    for row in known['families']:
        if pair==(row['pixel_sha256'],row['vertex_sha256']):return row['mode'],pair
    raise ValueError('Unimplemented projectile GPU pair '+ '/'.join(pair))

def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    raw=(folder/'raw'/f'{tag}.bin').read_bytes()
    if len(raw)!=72 or read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']!=0x80806920:raise ValueError('Invalid native particle')
    material=f'{u32(raw,24):08X}'
    from source_projectile_stasis import PAIR as STASIS_PAIR, compile_layer as compile_stasis
    source_pair=tuple(sha((folder/'materials'/f'{material}_{stage}.bin').read_bytes()) for stage in ('Pixel','Vertex'))
    from source_collection_strips import LAYOUTS, compile_strip
    if source_pair in LAYOUTS:return compile_strip(folder,node,ancestry,tag,materials,shared,element)
    from source_arrow_strips import ARROW_LAYOUTS, compile_arrow
    if source_pair in ARROW_LAYOUTS:return compile_arrow(folder,node,ancestry,tag,materials,shared,element)
    from source_projectile_colour_head import PAIR as COLOUR_HEAD_PAIR, compile_layer as compile_colour_head
    if source_pair==COLOUR_HEAD_PAIR:return compile_colour_head(folder,node,ancestry,tag,materials,shared,element)
    from source_projectile_stretched import PAIR as STRETCHED_PAIR, compile_layer as compile_stretched
    if source_pair==STRETCHED_PAIR:return compile_stretched(folder,node,ancestry,tag,materials,shared,element)
    from source_projectile_seven_vector import PAIR as SEVEN_VECTOR_PAIR, compile_layer as compile_seven_vector
    if source_pair==SEVEN_VECTOR_PAIR:return compile_seven_vector(folder,node,ancestry,tag,materials,shared,element)
    from source_projectile_strand import PAIR as STRAND_PAIR, compile_layer as compile_strand
    if source_pair==STRAND_PAIR:return compile_strand(folder,node,ancestry,tag,materials,shared,element)
    from source_projectile_exotic_trails import PAIRS as EXOTIC_TRAIL_PAIRS, compile_layer as compile_exotic_trail
    if source_pair in EXOTIC_TRAIL_PAIRS:return compile_exotic_trail(folder,node,ancestry,tag,materials,shared,element)
    if source_pair==STASIS_PAIR:return compile_stasis(folder,node,ancestry,tag,materials,shared,element)
    from source_projectile_kinetic import PAIR as KINETIC_PAIR, compile_layer as compile_kinetic
    if source_pair==KINETIC_PAIR:return compile_kinetic(folder,node,ancestry,tag,materials,shared,element)
    from source_projectile_void_core import PAIR as VOID_CORE_PAIR, compile_layer as compile_void_core
    if source_pair==VOID_CORE_PAIR:return compile_void_core(folder,node,ancestry,tag,materials,shared,element)
    from source_projectile_lit import PAIRS as LIT_PAIRS, compile_layer as compile_lit
    if source_pair in LIT_PAIRS:return compile_lit(folder,node,ancestry,tag,materials,shared,element)
    from source_projectile_ribbons import find as find_ribbon, compile_layer as compile_ribbon
    if find_ribbon(source_pair):return compile_ribbon(folder,node,ancestry,tag,materials,shared,element)
    mode,pair=family(folder,material);mat=materials[material]
    ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    prefix=[91,0,88,33,91,1,88,34,91,2,88,35]
    environment=[93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12]
    expected=prefix+[75,26,2 if mode==1 else 0,82,11 if mode==1 else 9]+environment+[82,109 if mode==1 else 114]
    if ps['bytecode']!=expected:raise ValueError('Projectile material TFX changed')
    expectedvs=[75,26,3,82,12,74,27,77,82,123] if mode==1 else [77,27,0,87,66,74,27,76,82,37,74,27,75,82,38,74,27,74,82,113,74,27,77,82,135]
    if vs['bytecode']!=expectedvs:raise ValueError('Projectile vertex TFX changed')
    blend=mat['render_states']['blend']['BlendDesc'][0]
    if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):raise ValueError('Projectile blend changed')
    textures={t['slot']:t for t in ps['textures']};sampler=next(s for s in ps['samplers'] if s['index']==2)
    if sampler['filter']!=21 or sampler['address_u']!=1 or sampler['address_v']!=1:raise ValueError('Unsupported projectile sampler')
    refs=[]
    for slot in range(3 if mode==1 else 2):
        t=textures[slot]
        if t['dimension']!='D2' or max(t['width'],t['height'])>2048:raise ValueError('Unsupported projectile texture')
        ref=import_texture(t['file'],shared);mips=native_mips(t,shared)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Original projectile mips missing')
        ref.update(mips=mips,srgb=t['srgb'],wrap=[True,True],lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.]);refs.append(ref)
    pt=f'{u32(raw,0):08X}';program=decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if program['geometry_mode']!=(0 if mode==1 else 2):raise ValueError('Native geometry mode changed')
    return dict(node=node['index'],particle=tag,material=material,mode=mode,source_group_path=[r['index'] for r in ancestry],
        pixel_sha256=pair[0],vertex_sha256=pair[1],program=pt,program_sha256=program['source_sha256'],textures=refs,
        mask_exponent=1 if mode==1 else 1/ps['cbuffer'][134][0],
        angle_start=0 if mode==1 else vs['cbuffer'][106][0],angle_span=90 if mode==1 else vs['cbuffer'][107][0],
        variants=[samples(program,mode,element,seed) for seed in SEEDS])

def build(root,slug,shared,output_root=None):
    root=_project_path(Path(root));folder=_project_path(root/'source/projectile_effects');source_out=_project_path(root/'converted/first_person')
    out=_project_path(Path(output_root))/'first_person' if output_root is not None else source_out
    proof=read(folder/'source_chain_audit.json')
    barrels=proof.get('weapon_barrels',[proof.get('weapon_barrel')])
    barrel=next(b for b in barrels if b and _project_path(Path(b['root'])).resolve()==root.resolve())
    raw=(_project_path(root/'source/raw'/f"{barrel['component']}.bin")).read_bytes()
    if sha(raw)!=barrel['component_proof']['sha256']:raise ValueError('Barrel proof stale')
    for link in barrel['entity_links']:
        if raw[link['hash64_offset']:link['hash64_offset']+8]!=bytes.fromhex(link['hash64'])[::-1]:raise ValueError('Projectile link changed')
    if len({x['entity'] for x in barrel['entity_links']})!=1:raise ValueError('Multiple projectile entities need original slot dispatch')
    seq=proof['sequence'];seqraw=(folder/'raw'/f"{seq['component']}.bin").read_bytes()
    if sha(seqraw)!=seq['proof']['sha256']:raise ValueError('Source sequence proof stale')
    nodes=sequence_nodes(seqraw)
    for node in nodes:
        if node['schema']=='808091D9':
            low,high,index,channel=struct.unpack_from('<ffII',seqraw,node['offset']+64)
            node['scalar_gate']=dict(lower=low,upper=high,input_index=index,channel=f'{channel:08X}')
    materials={m['material']:m for m in read(folder/'materials/materials.json')}
    inputs=source_out if (source_out/'native'/f'{slug}_inventory.json').exists() else _project_path(root/'converted')
    item=read(inputs/'native'/f'{slug}_inventory.json');element=item['element'];layers=[];omitted=[]
    for node,ancestors in selected_nodes(nodes,element):
        for tag in node['particles']:
            try:layers.append(compile_layer(folder,node,ancestors,tag,materials,shared,element))
            except (ValueError,KeyError,FileNotFoundError,StopIteration) as e:omitted.append(dict(node=node['index'],particle=tag,reason=str(e)))
    result=dict(schema=1,source='barrel_owned_projectile_entity',source_entity=proof['entity_proof']['tag'],source_sequence=seq['component'],
        barrel=barrel,units_per_metre=read(inputs/'rig.json')['units_per_metre'],layers=layers,omitted=omitted,packages_fingerprint=proof['packages_fingerprint'],
        emission_interval=.05,adapter='MC immutable confirmed projectile world path and 20 Hz births; render-head vertex and subsegment tessellation change geometry only, never births/lifetimes; ribbon width and UV distance use source world metres independently of rig scale; element/perspective choose named original groups; native particle lifetime/size/color/UV/masks retained; neutral scene exposure and environment, hard depth with no original soft intersection',
        unknown_inputs={'69420EF1':dict(value=0,semantics='unresolved; explicit neutral host adapter')},
        native_sequence_execution=False,native_emitter_complete=False,partial_effect=True,visual_acceptance=False)
    profile_path=out/'native'/f'{slug}_projectile_effects.json'
    if layers:write(profile_path,result)
    elif profile_path.exists():profile_path.unlink()
    write(_project_path((Path(output_root) if output_root is not None else root/'converted')/'source_projectile_effects.json'),result)
    return result

def install(root,slug,shared,destinations):
    result=build(root,slug,shared);fp=_project_path(Path(root)/'converted/first_person');refs=[]
    for layer in result['layers']:
        for ref in layer['textures']:refs.extend([ref,*ref.get('mips',[])])
    for dest in destinations:
        dest=_project_path(Path(dest));target=dest/'assets/destiny2_gunpack/native'/f'{slug}_projectile_effects.json';target.parent.mkdir(parents=True,exist_ok=True)
        if result['layers']:
            shutil.copy2(fp/'native'/target.name,target);install_references(refs,shared,dest)
        elif target.exists():target.unlink()
    report_path=_project_path(Path(root)/'direct_export_report.json')
    if report_path.exists():
        report=read(report_path);current=_project_path(Path(report.get('resource_folder',''))).resolve()
        if current in [_project_path(Path(d)).resolve() for d in destinations]:
            report['files']={p.relative_to(current).as_posix():sha(p.read_bytes()) for p in sorted(current.rglob('*')) if p.is_file()}
            report['projectile_effects']=dict(source_entity=result['source_entity'],layers=len(result['layers']),native_emitter_complete=False)
            write(report_path,report)
    return result

if __name__=='__main__':
    ap=argparse.ArgumentParser();ap.add_argument('--root',required=True);ap.add_argument('--slug',required=True);ap.add_argument('--shared',required=True);ap.add_argument('--install',action='append',default=[])
    a=ap.parse_args();r=install(a.root,a.slug,a.shared,a.install);print({'layers':len(r['layers']),'omitted':r['omitted']})
