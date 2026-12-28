"""Explicit source-part bindings for every cube in the 32 review templates."""
import copy,json

def bind(models,meta,colors,out):
    audit=json.loads((out/'source_color_audit.json').read_text(encoding='utf-8'))
    bindings={};palette={}
    def key(tag,part):
        row=audit['meshes'][tag][part]
        if row['status']!='opaque_albedo':raise ValueError(f'Unresolved colour binding: {tag}/{part}')
        k=f'src_{tag.lower()}_p{part}'
        colors[k]=tuple(row['srgb']);palette[k]={'mesh':tag,'part':part,'material':row['material'],'srgb':row['srgb'],'normal_incidence':row['normal_incidence']}
        return k
    for name,original in list(models.items()):
        boxes=copy.deepcopy(original);tag=meta[name]['source'].split()[0]
        for i,b in enumerate(boxes):
            old=b['mat'];p=0
            if name in ['plate','slab','slab_top','stairs','stairs_inner','stairs_outer']:
                p=0;b['face_mats']={f:key(tag,1) for f in ['north','south','east','west','down']}
            elif name in ['wall','grate','hazard']:p=0
            elif name=='truss':p=0 if i<2 else 1
            elif name=='terminal':
                p=1 if i==0 else 2 if i<4 else 3 if i==4 else 4
                if i==4:b['source_motif']='terminal_panel'
            elif name=='conduit':p=0
            elif name=='lamp':p=1 if old=='light' else 0;b['source_emissive']=old=='light'
            elif name=='damage_board':p=0 if i<6 or 12<=i<18 else 2 if i<12 else 1
            elif name=='spawn_projector':
                # Base/upper rim and upright: structural metal; panel and arm:
                # painted case. Recessed top pads use the actual green lens.
                p=2 if 4<=i<8 or i>=15 else 3 if i in [9,10] else 1
            elif name in ['return_beacon','rally_banner']:
                p=0 if i==2 else 1
                if i==2:b['source_motif']='banner_cloth'
            elif name=='crate':p=0 if i in [0,2] else 1
            elif name=='framed_case':p=3 if i==0 else 2
            b['mat']=key(tag,p);b['source_part']={'mesh':tag,'part':p}
            b['no_outline']=True
        models[name]=boxes
        bindings[name]=[{'element':i,'source':b['source_part'],'palette':b['mat'],'face_overrides':b.get('face_mats',{}),'motif':b.get('source_motif'),'emissive':b.get('source_emissive',False)} for i,b in enumerate(boxes)]
        meta[name]['colour_source']='source_color_bindings.json'
    return {'scope':'All 32 model templates, every cube. Original opaque material colours reduced to source-part palettes. Source cloth decal is downsampled separately.','palette':palette,'models':bindings,'automatic_outline':False,'runtime_tfx_and_lighting':False,'adaptations':['32 px/block cube surface palettes, not source triangle UV transfer','Normal-incidence static evaluation for view-dependent panels','Native animated numbers, glow overlays and decal blend passes remain unbaked']}
