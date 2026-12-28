"""Freeze actual custom-screen TFX consumers and their unregistered translations.

Only disassembly, literal decoding and source snapshots; no formula is run.
"""
import argparse,hashlib
from pathlib import Path
from trace_solar_grenade_geometry_upload import CurrentNativeIndex,IMAGE,IMAGE_SHA,BASE
import prepare_solar_grenade_field_owner as base

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh source closure required')
    a.out.mkdir(parents=True);native=CurrentNativeIndex(IMAGE,IMAGE_SHA);functions={}
    for name,start,end in [('opcode46',0x526C30,0x526C61),('opcode47',0x526C61,0x526C9C),
            ('opcode48',0x526C9C,0x526EB6),('spline8_fallback',0xC2EBB0,0xC2ED0E),
            ('spline8',0xC2EFE0,0xC2F118),('one_leaf1',0x458A70,0x458A83),
            ('one_leaf2',0xA96620,0xA9663A),('epsilon_initializer',0x39670,0x39680)]:
        raw=native.image[start:end];lines=[f'{i.address-BASE:08X}: {i.mnemonic} {i.op_str}'for i in native.md.disasm(raw,BASE+start)]
        target=a.out/(name+'.asm');target.write_text('\n'.join(lines)+'\n',encoding='utf8')
        functions[name]=dict(start=f'{start:08X}',end_exclusive=f'{end:08X}',source_bytes_sha256=hashlib.sha256(raw).hexdigest(),assembly=base.ref(target))
    java=base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render';code={}
    for name in ['NativeSolarTfxSplineFallback','NativeSolarTfxGradient','NativeSolarSourceTfx','NativeSolarTextureOriginAdapter','NativeSolarMaterialGl']:
        code[name]=base.ref(java/(name+'.java'))
    base.save(a.out/'report.json',dict(item=2216698406,image=base.ref(IMAGE),functions=functions,source_Java=code,
        binary47=dict(arguments=['preceding_fallback_float4','top_value_float4'],constants=10,
            reduction='polynomial bits AND threshold-transition mask, XOR horizontal reduction',
            selection='first threshold.x selects fallback/first polynomial, second threshold.x selects second polynomial'),
        unary46=dict(constants=10,selection='second threshold.x mask selects one of two polynomial XOR reductions'),
        unary48=dict(constants=6,epsilon_literal_RVA='021A0550',epsilon_literal_bytes=native.image[0x21A0550:0x21A0560].hex(),
            source_add_order='masked x + base; +masked y; +masked z; +masked w'),
        viewport_transport=dict(clipY='preserve',clipZ='2*z-w',SVPositionY='actual framebuffer height - gl_FragCoord.y',
            texture_view_orientation='GL framebuffer views flip source texture V / Load row, uploaded source rows do not',
            derivativeY='negate GL dFdy/Fine/Coarse',original_body_or_wrapper_files_modified=False),
        source_only=True,formulas_evaluated=False,Java_compiled=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,
        registered=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(source_only=True,functions=len(functions),formulas_evaluated=False))

if __name__=='__main__':main()
