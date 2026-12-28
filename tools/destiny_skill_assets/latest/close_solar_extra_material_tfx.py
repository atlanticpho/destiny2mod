"""Pin current TFX normalize31 and negate32 source without evaluating them."""
import argparse,struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import trace_solar_grenade_geometry_upload as trace
import export_solar_grenade_full_geometry_sources as geometry
from stage_solar_grenade_light_compute import source_tfx

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh current TFX source receipt required')
    a.out.mkdir(parents=True);n=trace.CurrentNativeIndex(trace.IMAGE,trace.IMAGE_SHA);windows=[]
    for start,end in [(0x525448,0x52549C),(0x52542D,0x525448),(0x52549C,0x5254A8)]:
        ins=list(n.md.disasm(n.image[start:end],trace.BASE+start));assert ins[-1].address+ins[-1].size==trace.BASE+end
        path=a.out/'native'/f'{start:08X}.asm';geometry.write_bytes(path,('\n'.join(f'{i.address-trace.BASE:08X}: {i.mnemonic} {i.op_str}'for i in ins)+'\n').encode());windows.append(base.ref(path))
    assert struct.unpack_from('<I',n.image,0x5277DC+31*4)[0]==0x525448
    assert struct.unpack_from('<I',n.image,0x5277DC+32*4)[0]==0x52549C
    constants=[]
    for at,bits in [(0x525448,0x3F000000),(0x525430,0x7F800000)]:
        i=next(n.md.disasm(n.image[at:at+16],trace.BASE+at));target=i.address+i.size+i.operands[1].mem.disp-trace.BASE
        words=list(struct.unpack_from('<4I',n.image,target));assert words==[bits]*4
        constants.append(dict(reader=f'{at:08X}',source_RVA=f'{target:08X}',source_raw_u32=words))
    material=next(x for x in base.read(Path('E:/A2/solar_grenade_recursive_materials_20261013_run3/materials/materials.json'))if x['material']=='80A5BB8A')
    ast=source_tfx(material['stages']['Pixel']);base.save(a.out/'80A5BB8A_Pixel_TFX.json',ast)
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),source_image=base.ref(trace.IMAGE),
        source_material='80A5BB8A',source_TFX=base.ref(a.out/'80A5BB8A_Pixel_TFX.json'),opcode_handlers={'31':'00525448','32':'0052549C'},
        original_source_windows=windows,original_constants=constants,original_math_backend_required=True,
        IEEE_sqrt_substitution_allowed=False,source_only=True,AST_values_evaluated=False,native_VM_executed=False,
        compiled=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(source_material='80A5BB8A',TFX_AST_decoded=True,source_values_evaluated=False))

if __name__=='__main__':main()
