"""Validate exact selected runtime resource lookups, not just stored hashes.

This is a static binding/package diagnostic. No draw, cast or visual acceptance
is implied. Only the knife's declared five sequences and their real consumers
are followed; unrelated source actors are not scanned.
"""
import hashlib,json,re,struct
from pathlib import Path
import complete_proximity_knife_source as c

def main():
    cat=json.loads((c.OUTPUT/'catalog.json').read_text('utf8'));cats=[]
    for family in c.KNOWN:
        pin=(c.ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/Native{family}SourceAssetPins.java').read_text('utf8');loc=re.search(r'CATALOG\s*=\s*"destiny2mod:([^\"]+)"',pin).group(1);cats.append(json.loads((c.ROOT/'src/main/resources/assets/destiny2mod'/loc).read_text('utf8')))
    cats.append(cat);stages={(s['material'],s['stage']):s for q in cats for s in q['stages']};textures={k for q in cats for k in q['textures']};cpus={k for q in cats for k in q['CPU']};particles={s['tag']:s for q in cats for s in q['particles']};parameters={k for q in cats for k in q['parameters']};lookups=[]
    def stage(tag,kind,reader):
        assert(tag,kind)in stages,(reader,tag,kind);lookups.append(dict(tag=tag,stage=kind,reader=reader))
    for row in json.loads((c.O/'direct_particle_inputs.json').read_text('utf8'))['particles']:
        assert row['particle']in particles and row['program']in cpus
        for entry in row['direct_slots'][1:]:
            tag=entry['tag']
            if tag=='FFFFFFFF':continue
            assert any(m==tag for m,s in stages),('particle slot actual material',row['particle'],tag)
    # The CPU category is not geometry mode. Follow the actual byte154 mode1
    # consumer and its particle+40 hash64 model request, not only shader slots.
    geometry=json.loads((c.OUTPUT/'parameter/geometry.json').read_text('utf8'))
    mode1=set();models={k:v for q in cats for k,v in q['models'].items()};buffers={k:v for q in cats for k,v in q['model_buffers'].items()};cpu_refs={k:v for q in cats for k,v in q['CPU'].items()}
    def original_bytes(ref):
        loc=ref['resource'].removeprefix('destiny2mod:');path=c.OUTPUT/loc.removeprefix(c.PREFIX)if loc.startswith(c.PREFIX)else c.ROOT/'src/main/resources/assets/destiny2mod'/loc
        data=path.read_bytes();assert len(data)==ref['bytes']and hashlib.sha256(data).hexdigest()==ref['sha256'];return data
    for row in json.loads((c.O/'direct_particle_inputs.json').read_text('utf8'))['particles']:
        cpu=original_bytes(cpu_refs[row['program']]['source'])
        if cpu[0x154]!=1:continue
        tag=row['particle'];mode1.add(tag);model=geometry['particle_models'][tag];assert model in models
        proof=next(x for x in geometry['source_bindings']if x['particle']==tag)
        assert f'{struct.unpack_from("<Q",c.p.raw(tag).read_bytes(),40)[0]:016X}'==proof['model_hash64']
        source=json.loads((c.ROOT/'src/main/resources/assets/destiny2mod'/models[model]['resource'].removeprefix('destiny2mod:')).read_text('utf8'))
        mesh=source['meshes'][0];vb=next(x['tag']for x in mesh['buffers']if x['role']=='vertex0');ib=next(x['tag']for x in mesh['buffers']if x['role']=='indices')
        assert buffers[vb]['stride']==32 and vb in buffers and ib in buffers
        assert mesh['parts'][0]['primitive_type']==3
    assert mode1==set(geometry['particle_models']),('Missing/extraneous actual mode1 binding',mode1)
    for row in json.loads((c.O/'auxiliary_edges.json').read_text('utf8')):
        if row['sequence']=='80C33BCE':continue # Actual Trick/Weighted gates are false for Prox.
        b=c.p.raw(row['tag']).read_bytes();kind=row['kind']
        if kind==33:
            stage(f'{c.p.base.u32(b,0xd0):08X}','Vertex','NativeSolarMcLightFrame source+D0')
            stage(f'{c.p.base.u32(b,0xd0):08X}','Pixel','NativeSolarMcLightFrame source+D0')
            stage(f'{c.p.base.u32(b,0xe0):08X}','Compute','NativeSolarMcLightFrame source+E0')
            for at in(0xe8,0xec):assert f'{c.p.base.u32(b,at):08X}'in parameters
        elif kind==39:
            assert f'{c.p.base.u32(b,0x18):08X}'in parameters
            for a in c.p.base.array(b,0x20,12):
                material,param,flags=struct.unpack_from('<3I',b,a);stage(f'{material:08X}','Vertex','Work39 actual element');stage(f'{material:08X}','Pixel','Work39 actual element');assert f'{param:08X}'in parameters
        elif kind==23:
            for at in(0x34,0x38):stage(f'{c.p.base.u32(b,at):08X}','Pixel','ScreenFrame actual first/second, separate distortion consumer')
            for at in(0x40,0x44):assert f'{c.p.base.u32(b,at):08X}'in parameters
    stage('80C33F24','Vertex','Actual C3E523 stage0 LOD0');stage('80C33F24','Pixel','Actual C3E523 stage0 LOD0');stage('80C3722D','Vertex','C37232 additional[7]=0');stage('80C3722D','Pixel','C37232 additional[7]=0');stage('80C3A6F1','Vertex','C3A6F6 additional[7]=0');stage('80C3A6F1','Pixel','C3A6F6 additional[7]=0')
    for row in cat['stages']:
        for tex in row['material_stage'].get('textures',[]):assert tex['tag']in textures,(row['material'],'native texture',tex['tag'])
        for tex in row['material_stage'].get('tile_inputs',{}).values():assert tex['tag']in textures,(row['material'],'actual TFX header table',tex['tag'])
    print(dict(runtime_material_lookups=len(lookups),new_stages=len(cat['stages']),new_CPU=len(cat['CPU']),new_particles=len(cat['particles']),actual_geometry1_bindings=len(mode1),original_geometry1_model_buffers_present=True,selected_auxiliary_works=3,declared_unselected_cast_auxiliary_works=4,unselected_branch_shader_not_required=True,static_runtime_binding_closure=True,MC_run=False,visual_acceptance_passed=False))

if __name__=='__main__':main()
