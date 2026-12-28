"""Direct-DXBC source conversion of additional owned GPU particle stages only."""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import solar_particle_dxbc_source as dxbc
import export_solar_grenade_full_geometry_sources as geometry
from stage_solar_grenade_light_compute import source_tfx

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,required=True)
    p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh original GPU particle source conversion required')
    a.out.mkdir(parents=True);rows=[]
    for material in base.read(a.source/'compute/materials.json'):
        tag=material['material'];binary=a.source/'compute'/(tag+'_Compute.bin')
        assembly=dxbc.compute.disassemble(base.raw(binary));row=dict(material=tag,source_material=material,source_DXBC=base.ref(binary),converted=False)
        asm=a.out/(tag+'.asm');geometry.write_bytes(asm,assembly.encode());row['original_disassembly']=base.ref(asm)
        try:
            body,abi=dxbc.lower(assembly,'Compute','')
            target=a.out/(tag+'.glsl');geometry.write_bytes(target,body.encode())
            wrapper=a.out/(tag+'_unadmitted.comp');geometry.write_bytes(wrapper,dxbc.source_canvas_wrapper(body,abi,'Compute').encode())
            row.update(converted=True,translated_body=base.ref(target),unadmitted_wrapper=base.ref(wrapper),ABI=abi,source_TFX=source_tfx(material))
        except Exception as e:row['error']=f'{type(e).__name__}: {e}'
        rows.append(row)
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),lowerer=base.ref(dxbc.__file__),
        source_freeze=base.ref(a.source/'source_freeze_compute.json'),rows=rows,stages=len(rows),converted=sum(r['converted']for r in rows),
        source_only=True,shader_compiled=False,formulas_evaluated=False,VM_run=False,GL_run=False,MC_run=False,
        whole_skill_test_allowed=False,complete_skill=False,runtime_admitted=False))
    print(dict(stages=len(rows),converted=sum(r['converted']for r in rows),errors=[r.get('error')for r in rows if not r['converted']]))

if __name__=='__main__':main()
