"""Source trace muzzle programs with direct, derivative-preserving world PS.

Families are admitted by the original PS/VS pair. Birth direction/position,
visibility, confirmed-shot cadence and scene light are explicit MC inputs;
source life, stages 4 AND 5, colour, mask, and camera-dependent geometry remain.
"""
from pathlib import Path
import copy
import numpy as np
from particle_curves import Machine,FIELDS,decode
from source_motion import read,write,sha,u32
from source_fire_effects import view_ancestry
from source_lens_assets import native_mips
from shared_textures import import_texture,install_references

PROGRAMS={
 ('98e9e68ed0662a40f380ceb27ab848097f06d2e2167d90d4bead173fff4d78b7','fcf66280f657f1bb27ffd5f25db78278b742ce1fbf9483ec01f3dce90a24d4a8'):1,
 ('e81958f018082b1d6d94c174a2b5bece7a32b006b064cbdfa0b29d520ef38c31','a9f06a2fc6b8be4a966149f263dc2b5e67c081d9c7ff5e8fad1155550d44a423'):2,
 ('af794803876faff7806e2d7fe91963ade8217262515a7ffc7fb35fa48f7fab5e','82a4052e5aa36e7140090e2bdac4ab1b88383be767fc9fe11787660531074ff6'):3,
 ('e3f51fd266a24a04c5c65d88e8a0f8ebd85b8109172298e2367f4bed59d72e55','ad08cd3d5a7dbaf300d53ea0cea1fa9d5a32aede9321c73a9d0d3fb2891a458e'):4,
 ('38c3ff68cea384b36431feb03e6bbe18785f5234b8ac52cc28780c33457e7e44','8d892d49e7bff60d10ec423dbb6b41be7a167129bad5a8cc91e886f466dcf19a'):5,
 ('a614bbaa872cb7e0f93adb0a4aaf18d593f7fa9b213cf8c05efeed8e9ab5e72f','27b5cfa0f12a3e6a6a9c13a0a16f0159d8dc70975e9c2beb106b2ff44e540754'):6,
 ('dcb9daea8cd52cfda5ad647401adf66817f830d1e0f3c1ea26d2f5cc282d5587','5ed9f24943cfafe5e3de0952c39e934f939318ea968a12ed38dba0a42cf45fca'):7,
 ('dcb9daea8cd52cfda5ad647401adf66817f830d1e0f3c1ea26d2f5cc282d5587','7cbad18f3c7061cf8d6050a7999f6ab4cac14915d02600763292274414cb4be3'):7,
 ('b2abe23d8b6cee5fc05e82978d7737c4662d6c97f45b9dad9b8a680aac4d0f46','6d4083af13b90bcd0bfa2ee42695b0cab6861bf355bd4710fb05153c1717a5ad'):8,
}

def noise_uniforms(program,seed):
    """Only source Generic0 is retained; its host scalar remains live."""
    source=copy.deepcopy(program)
    def bind(node):
        if isinstance(node,dict):
            if node.get('op')=='channel' and node['key'] in ('59E4FF8D','D9C46BC4'):
                return dict(op='constant',value=[1. if node['key']=='59E4FF8D' else 0.]*4)
            return {k:bind(v) for k,v in node.items()}
        if isinstance(node,list):return [bind(v) for v in node]
        return node
    source=bind(source)
    from source_prism_flash import uniform_expressions
    return uniform_expressions(source,[0],seed)[0]

def sample(program,aim,seed,mode,material):
    if (program['geometry_mode'],program['birth_transform'],program['render_transform'])!=((5 if mode==2 else 0),0,0):
        raise ValueError('Unimplemented source trace flash transform')
    visibility={1:(1,1),2:(0,1),3:(3,1),4:(1,1),5:(1,1),6:(1,1),7:(1 if material['stages']['Vertex']['bytecode'][2]==1 else 0,1),8:(0,1)}[mode]
    for st in program['stages']:
        for row in st:
            target=row.get('target',[])
            if target[:2]==[5,visibility[0]] and visibility[1] in FIELDS[target[2]]:
                raise ValueError('Source trace visibility is authored, cannot use a host input')
    m=Machine(program,{'D9C46BC4':aim,'59E4FF8D':1},seed,{0:0,1:0})
    for bank,count in ((5,16),(2,16),(1,16)):
        for i in range(count):m.banks[bank,i]=np.zeros(4)
    m.banks[2,2][:3]=[1,0,0]
    m.banks[5,visibility[0]][visibility[1]]=1
    for stage in (7,0,1,6,2,3):m.stage(stage)
    life=m.scalar(10)
    if not .001<life<1:raise ValueError('Unsupported original trace flash lifetime')
    span=m.scalar(66) if mode==2 else 0;density=m.scalar(68) if mode==2 else 0
    from source_spatial_flash import point_count
    count=point_count(program['emission_span_bound'],density) if mode==2 else 1;points=[]
    for fraction in np.linspace(0,1,count) if count>1 else [0.]:
        point=copy.deepcopy(m);rows=[]
        if mode==2:
            bank,index=program['descriptors'][35];point.banks[bank,index//4][index%4]=fraction
            point.banks[1,1][:3]=[span*fraction,0,0]
        for age in np.linspace(0,.999,64):
            bank,index=program['descriptors'][0];point.banks[bank,index//4][index%4]=age
            point.stage(4);point.stage(5)
            p=[point.banks[1,i] for i in range(16)]
            if mode==1:
                if not np.allclose(p[1][:3],0):raise ValueError('Unimplemented moving round source flash')
                row=[age*life,p[2][3],p[3][2]*6.282+p[1][3],.116971001,.533276021,1.,p[3][1],material['stages']['Pixel']['cbuffer'][108][0],p[3][0],0,p[2][2],p[2][1],point.banks[5,1][1],0,0,0,0,*p[1][:3]]
            elif mode==2:
                if not np.allclose(p[0][:3],[1,0,0]):raise ValueError('Unimplemented source needle direction')
                row=[age*life,.5,p[3][0],*p[2][:3],p[3][2],material['stages']['Pixel']['cbuffer'][117][0],0,0,0,0,point.banks[5,0][1] if p[2][3]<=.999 else 0,.03,.5,.03,.3,*p[1][:3]]
            elif mode==3:
                if not np.allclose(p[1][:3],0):raise ValueError('Unimplemented moving source noise flash')
                row=[age*life,p[3][0],p[3][2]*6.282+p[1][3],*p[2][:3],2.,point.banks[5,4][1],p[3][1],0,0,0,point.banks[5,3][1] if p[0][3]<=.999 else 0,0,0,0,0,*p[1][:3]]
            else:
                vis=point.banks[5,visibility[0]][visibility[1]]
                if mode==4:
                    row=[age*life,p[8][2],p[9][1]*6.282+p[3][3],*p[4][:3],p[9][0],p[8][3],0,0,0,0,vis if p[2][3]<=.999 else 0,0,0,0,0,*p[3][:3],*p[0],*p[1],p[7][2],p[7][3],p[8][0],p[8][1]]
                elif mode==5:
                    row=[age*life,p[6][3],p[7][2]*6.282+p[2][3],*p[3][:3],p[7][1],p[7][0],0,0,0,0,vis if p[1][3]<=.999 else 0,0,0,0,0,*p[2][:3],*p[0],1,1,0,0,p[5][3],p[6][0],p[6][1],p[6][2]]
                elif mode==6:
                    row=[age*life,p[4][1],p[5][1]*6.282+p[2][3],*p[2][:3],p[5][0],p[4][3],p[4][2],0,0,0,vis if p[1][3]<=.999 else 0,0,0,0,0,*p[1][:3],p[3][1],p[3][3],p[3][2],p[4][0],0,0,0,0,0,0,0,0]
                elif mode==7:
                    row=[age*life,p[4][3],p[2][3],*p[3][:3],p[5][2],p[5][1],p[5][0],0,0,0,vis if p[1][3]<=.999 else 0,p[2][1],p[2][0],0,.5,*p[1][:3],p[4][2],2.2/p[4][1],0,0,0,0,0,0,0,0,0,0]
                else:
                    row=[age*life,p[4][0],p[2][3],.854589999,.524648011,1,p[4][3],p[4][2],p[4][1],0,0,0,vis if p[1][3]<=.999 else 0,p[2][1],p[2][0],0,.4,*p[1][:3],p[3][3],2.2/p[3][2],0,0,0,0,0,0,0,0,0,0]
                if mode in (7,8) and not np.allclose(p[0][:3],[1,0,0]):raise ValueError('Unimplemented source axial direction')
                if mode in (4,5,6) and not np.allclose(row[17:20],0):raise ValueError('Unimplemented moving source halo')
                if len(row)!=32:raise ValueError('Source trace parameter extent')
            if not np.isfinite(row).all() or row[1]<0 or row[12]<0:raise ValueError('Invalid source trace flash records')
            rows.append([round(float(v),9) for v in row])
        points.append(dict(lifetime=float(life),samples=rows))
    result=points[0].copy()
    if mode==2:result.update(trace_points=points,source_point_count=count,source_span=float(span),source_density=float(density))
    return result

def layers(root,slug,shared):
    root,shared=Path(root),Path(shared);folder=root/'source/fire_effects'
    report=read(root/'converted/source_fire_effects.json');materials={m['material']:m for m in read(folder/'materials/materials.json')}
    groups={n['index']:n for n in report['nodes'] if n['group']=='group'};result=[]
    for node in report['nodes']:
        if len(node.get('particles',[]))!=1:continue
        view,ancestry=view_ancestry(node,groups)
        if view is None:continue
        tag=node['particles'][0];raw=(folder/'raw'/f'{tag}.bin').read_bytes();material=f'{u32(raw,24):08X}'
        pair=tuple(sha((folder/'materials'/f'{material}_{stage}.bin').read_bytes()) for stage in ('Pixel','Vertex'))
        mode=PROGRAMS.get(pair)
        if mode is None:continue
        mat=materials[material];ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
        scene=[93,41,41,0,66,0,1,85,0,66,1,84,0,4,93,37,41,0,84,0,4,32,12]
        base=[91,0,88,33,91,1,88,34];atlas=[97,3,17,82,102,97,4,187,82,103,98,5,0,82,106]
        expected_ps=base+([75,26,0,82,9,75,26,4,82,13] if mode==3 else [91,2,88,35]+(scene+[82,101] if mode in (4,5) else atlas if mode==6 else atlas+scene+[82,100] if mode==7 else [97,3,17,82,110,97,4,187,82,111,98,5,0,82,114]+scene+[82,108]) if mode>=4 else [])
        expected_vs={1:[75,26,1,82,10,74,27,77,82,105],2:[75,26,0,82,9,74,27,77,82,114],3:[75,26,3,82,12,75,26,4,82,13,74,27,77,82,109],4:[75,26,1,82,10,74,27,77,82,108],5:[75,26,1,82,10,74,27,77,82,108],6:[75,26,1,82,10,74,27,77,82,107],7:[75,26,1 if view=='first' else 0,82,10 if view=='first' else 9,74,27,77,82,108],8:[75,26,0,82,9,74,27,77,82,116]}[mode]
        if node['start']!=0 or ps['bytecode']!=expected_ps or vs['bytecode']!=expected_vs:
            raise ValueError('Source trace flash routing changed')
        blend=mat['render_states']['blend']['BlendDesc'][0]
        if not mat['render_states']['blend_enabled'] or any(blend[k]!=v for k,v in {'SourceBlend':2,'DestinationBlend':6,'BlendOperation':1,'RenderTargetWriteMask':15}.items()):raise ValueError('Source trace flash blend changed')
        def texture_ref(slot):
            texture=next(t for t in ps['textures'] if t['slot']==slot);sampler=next(s for s in ps['samplers'] if s['index']==(0 if mode==3 else 1 if mode in (1,2,6) and slot!=1 else 2))
            if texture['dimension']!='D2' or sampler['filter'] not in (20,21) or sampler['address_u'] not in (1,3) or sampler['address_v'] not in (1,3):raise ValueError('Unimplemented source trace flash sampler')
            ref=import_texture(texture['file'],shared);mips=native_mips(texture,shared)
            if mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Source trace flash mip zero mismatch')
            if sampler['filter']==20 and len(mips)!=1:raise ValueError('Unimplemented point mip interpolation')
            ref.update(mips=mips,srgb=texture['srgb'],wrap=[sampler['address_u']==1,sampler['address_v']==1],lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.])
            return ref
        ref=texture_ref(0)
        program_tag=f'{u32(raw,0):08X}';program=decode((folder/'raw'/f'{program_tag}.bin').read_bytes())
        layer=dict(node=node['index'],view=view,source_group_path=[x['index'] for x in ancestry],anchor='muzzle_flash',source_billboard=True,additive=True,trace_flash_mode=mode,source_world_metres=True,
            trace_angle_start=vs['cbuffer'][105][0] if mode==2 else 0,trace_angle_span=vs['cbuffer'][106][0] if mode==2 else 0,
            texture=ref,mask_gamma=2.2,particle=tag,material=material,program=program_tag,program_sha256=program['source_sha256'],pixel_sha256=pair[0],vertex_sha256=pair[1],
            aim_steps=[[sample(program,aim,seed,mode,mat) for seed in (123,456,789,1357,2468,31415,27182,65535)] for aim in np.linspace(0,1,11)],
            adapter='MC confirmed shot birth at current animated muzzle; one source metre is one MC block; source forward birth direction, zero emitter translation/phase, native unbound visibility=1, neutral native exposure/atmosphere and hard MC scene depth; original stages 4+5 and native derivative/mip sampling retained')
        if mode in (4,5):layer.update(atlas=texture_ref(1),distortion=texture_ref(2))
        if mode==6:layer.update(palette=texture_ref(1),atlas=texture_ref(2),distortion=texture_ref(3))
        if mode in (6,7,8):
            h=[ps['tile_inputs'][str(i)] for i in (3,4,5)]
            source=next(t for t in ps['textures'] if t['slot']==(2 if mode==6 else 0))
            if any(x['tag']!=source['tag'] for x in h):raise ValueError('Source trace atlas owner mismatch')
            layer.update(tile_scale=h[0]['scale_offset'][:2],tile_offset=h[1]['scale_offset'][2:],tile_count=h[2]['tile_count'])
        if mode in (7,8):
            i=98 if mode==7 else 106;layer.update(trace_angle_start=vs['cbuffer'][i][0],trace_angle_span=vs['cbuffer'][i+1][0])
        result.append(layer)
        if mode==3:
            if ps['cbuffer'][101]!=[0.,0.,0.,1.] or ps['cbuffer'][103]!=[2.,0.,0.,0.]:raise ValueError('Original noise mask material constants changed')
            layer.update(trace_noise_uniforms=[noise_uniforms(program,seed) for seed in (123,456,789,1357,2468,31415,27182,65535)],source_weapon_firing='59E4FF8D=1 only at successful MC shot birth; source material gain is sampled at that birth, not a guessed provider')
    return result

def merge(root,slug,shared):
    root=Path(root);path=root/'converted/first_person/native'/f'{slug}_muzzle_flash.json';profile=read(path);new=layers(root,slug,shared);nodes={x['node'] for x in new}
    profile['layers']=[x for x in profile['layers'] if x['node'] not in nodes]+new;profile['omitted']=[x for x in profile['omitted'] if x['node'] not in nodes]
    write(path,profile);write(root/'converted/source_muzzle_flash.json',profile)
    return profile

if __name__=='__main__':
    import argparse,shutil
    p=argparse.ArgumentParser();p.add_argument('--root',required=True);p.add_argument('--slug',required=True);p.add_argument('--shared',required=True);p.add_argument('--resources',type=Path)
    a=p.parse_args();j=merge(a.root,a.slug,a.shared)
    if a.resources:
        source=Path(a.root)/'converted/first_person/native'/f'{a.slug}_muzzle_flash.json';target=a.resources/'assets/destiny2_gunpack/native'/source.name;shutil.copy2(source,target)
        refs=[r for layer in j['layers'] for key in ('texture','atlas','distortion','palette') if key in layer for r in layer[key].get('mips',[])];install_references(refs,a.shared,a.resources)
    print('trace source muzzle layers',len(j['layers']),'omitted',len(j['omitted']))
