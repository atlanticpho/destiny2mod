"""Build a typed/direct dependency extraction queue for the owned Work frontier.

Only known native definition slots are followed. No effects, bytecode programs,
shaders, native callbacks, renderers, or game processes are executed.
"""
import argparse,sqlite3,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base

FULL=base.EV/'solar_grenade_full_source_closure_run1'

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--inventory',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True);p.add_argument('--raw',type=Path,required=True)
    p.add_argument('--extra-raw',type=Path,action='append',default=[]);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh typed dependency queue required')
    a.out.mkdir(parents=True);inventory=base.read(a.inventory);edges=[];tags=set(inventory['missing_source_tags'])
    database=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    def edge(tag,offset,value,role):
        if value in (0,0xffffffff):return
        target=f'{value:08X}';tags.add(target);edges.append(dict(source=tag,field_offset=offset,target=target,role=role))
    known_rows={r['particle']:r for r in base.read(FULL/'known_full_particle_CPU_inventory.json')['rows']}
    known_particles={tag:Path(r['particle_source']['path'])for tag,r in known_rows.items()}
    def locate(tag):
        return next((folder/(tag+'.bin')for folder in [a.raw]+a.extra_raw if Path(base.wp(folder/(tag+'.bin'))).exists()),a.raw/(tag+'.bin'))
    particles=[]
    for tag in inventory['particle_references']:
        path=locate(tag)
        if not Path(base.wp(path)).exists():path=known_particles.get(tag,path)
        if not Path(base.wp(path)).exists():continue
        raw=base.raw(path);assert len(raw)==72
        if Path(base.wp(path.with_suffix('.json'))).exists():
            meta=base.read(path.with_suffix('.json'));assert meta['metadata']['Reference']['Hash32']==0x80806920
        else:
            # Earlier locked bulk extraction records metadata in its manifest,
            # not per-file JSON. Reuse only the already-typed inventory's exact
            # source SHA; never infer a schema merely from the72-byte length.
            assert tag in known_rows and base.ref(path)['sha256']==known_rows[tag]['particle_source']['sha256']
        slots={offset:f'{base.u32(raw,offset):08X}'for offset in (0,8,12,20,24)}
        for offset,role in ((0,'CPU_program'),(8,'birth_Compute'),(12,'update_Compute'),(20,'prepare_Compute'),(24,'raster_material')):
            edge(tag,offset,base.u32(raw,offset),role)
        direct,flags,h64=struct.unpack_from('<IIQ',raw,32)
        if not flags&1 and h64:
            matches=sorted(set(database.execute('select hash32,class from hash64 where hash64=?',(f'{h64:016X}',)).fetchall()))
            assert len(matches)==1 and matches[0][1]==0x80806929,(tag,matches)
            edge(tag,40,matches[0][0],'typed_original_model_container_6929')
        particles.append(dict(particle=tag,source=base.ref(path),slots=slots,source_model_reference=dict(direct=f'{direct:08X}',flags=flags,hash64=f'{h64:016X}')))
    definitions=[]
    for tag,role in inventory['definitions'].items():
        path=locate(tag)
        if not Path(base.wp(path)).exists():continue
        raw=base.raw(path)
        if role=='light_definition':
            for offset,label in ((0xD0,'raster'),(0xD4,'alternate_raster'),(0xD8,'volumetric_raster0'),(0xDC,'volumetric_raster1'),
                (0xE0,'Compute'),(0xE4,'alternate_Compute'),(0xE8,'shader_parameter_buffer'),(0xEC,'visibility_parameter_buffer')):
                edge(tag,offset,base.u32(raw,offset),label)
        elif role=='screen_definition':
            for offset in (0x40,0x44):edge(tag,offset,base.u32(raw,offset),'original_screen_parameter_buffer')
            # Original output12 selects texture use. Preserve direct declarations
            # in the source graph but do not claim a LUT branch is actually used.
            for offset in (0x2C,0x30):edge(tag,offset,base.u32(raw,offset),'declared_LUT_texture_actual_branch_requires_AST')
        elif role=='sound_definition':edge(tag,24,base.u32(raw,24),'original_audio_bank')
        elif role=='model_override_definition':
            for at in base.array(raw,0x70,4):edge(tag,at,base.u32(raw,at),'original_model_override_material')
            edge(tag,0x80,base.u32(raw,0x80),'original_model_override_parameter_buffer')
        elif role=='work_feedback_definition':
            # Native191B090 uses actual typed3005 rows/36 bytes; these four
            # fields dispatch the distinct31D8/31C2/31D3/31C7 families.
            for row in base.array(raw,8,36):
                for offset,label in ((4,'original_feedback31D8'),(8,'original_feedback31C2'),
                                     (12,'original_feedback31D3'),(20,'original_feedback31C7')):
                    edge(tag,row+offset,base.u32(raw,row+offset),label)
        definitions.append(dict(tag=tag,role=role,source=base.ref(path)))
    # Parent independently proved Work39 renderer type24 consumes6A78 fields.
    path=locate('80A5AD20')
    if Path(base.wp(path)).exists():
        raw=base.raw(path);assert base.u32(raw,0x14)==0
        edge('80A5AD20',0x18,base.u32(raw,0x18),'type24_frame_TFX_parameter_buffer')
        for row in base.array(raw,0x20,12):
            edge('80A5AD20',row,base.u32(raw,row),'type24_row_material')
            edge('80A5AD20',row+4,base.u32(raw,row+4),'type24_row_TFX_parameter_buffer')
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),inventory=base.ref(a.inventory),
        particles=particles,definitions=definitions,edges=edges,extraction_tags=sorted(tags),
        source_only=True,all_owned_resources_exhaustive=False,complete_skill=False,whole_skill_test_allowed=False,
        shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False))
    (a.out/'tags.txt').write_text('\n'.join(sorted(tags))+'\n',encoding='ascii')
    print(dict(particles=len(particles),definitions=len(definitions),dependency_edges=len(edges),extraction_tags=len(tags)))

if __name__=='__main__':main()
