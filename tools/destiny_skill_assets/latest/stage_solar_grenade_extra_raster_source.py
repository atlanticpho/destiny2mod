"""Statically lower explicitly owned extra raster batches without redoing prior.

The source material/texture records, all native sampler/MRT outputs and actual
DXBC instruction bits are retained. Nothing is compiled, executed or enabled.
"""
import argparse
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import export_solar_grenade_full_geometry_sources as geometry
import solar_particle_dxbc_source as dxbc
from stage_solar_grenade_light_compute import source_tfx
from stage_solar_grenade_full_raster import state_selection

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--source',type=Path,action='append',required=True)
    p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh extra owned raster source port required')
    a.out.mkdir(parents=True);rows=[];errors=[]
    for folder in a.source:
        freeze=base.read(folder/'source_freeze_materials.json');assert freeze['before_after_frozen']
        for material in base.read(folder/'materials/materials.json'):
            tag=material['material']
            for stage,record in material['stages'].items():
                row=dict(material=tag,stage=stage,source_freeze=base.ref(folder/'source_freeze_materials.json'),
                    source_material=material,original_state_selectors=state_selection(material['render_states']['raw']),converted=False)
                try:
                    binary=folder/'materials'/f'{tag}_{stage}.bin';hlsl=folder/'materials'/f'{tag}_{stage}.hlsl'
                    assembly=dxbc.compute.disassemble(base.raw(binary));body,abi=dxbc.lower(assembly,stage,base.raw(hlsl).decode())
                    target=a.out/'shaders'/f'{tag}_{stage}.glsl';geometry.write_bytes(target,body.encode())
                    original=a.out/'DXBC'/f'{tag}_{stage}.bin';geometry.write_bytes(original,base.raw(binary))
                    asm=a.out/'DXBC'/f'{tag}_{stage}.asm';geometry.write_bytes(asm,assembly.encode())
                    wrapper=a.out/'shaders'/f'{tag}_{stage}_source_canvas_unadmitted.glsl'
                    geometry.write_bytes(wrapper,dxbc.source_canvas_wrapper(body,abi,stage).encode())
                    row.update(converted=True,source_DXBC=base.ref(binary),staged_DXBC=base.ref(original),original_disassembly=base.ref(asm),
                        source_HLSL_interface=base.ref(hlsl),translated_body=base.ref(target),source_canvas_wrapper=base.ref(wrapper),
                        ABI=abi,source_TFX=source_tfx(record),source_sampler_records=record.get('samplers',[]),
                        original_texture_records=record.get('textures',[]),HLSL_arithmetic_used=False)
                except Exception as e:row['error']=f'{type(e).__name__}: {e}';errors.append(dict(material=tag,stage=stage,error=row['error']))
                rows.append(row)
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),DXBC_lowerer=base.ref(dxbc.__file__),
        rows=rows,stages=len(rows),converted=sum(r['converted']for r in rows),errors=errors,source_only=True,
        source_DXBC_bodies_preserved=True,source_MRT_and_branch_bodies_preserved=True,registered=False,
        shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(stages=len(rows),converted=sum(r['converted']for r in rows),errors=errors))

if __name__=='__main__':main()
