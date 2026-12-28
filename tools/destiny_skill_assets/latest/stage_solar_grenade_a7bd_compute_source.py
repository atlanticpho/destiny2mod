"""Translate only the three direct A7BD Compute bodies, with no MC pool ABI."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import inspect
from pathlib import Path
import re
import sys
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import prepare_solar_grenade_field_owner as helper
import prepare_solar_grenade_compute as base
from stage_solar_grenade_pending_source_batch import copy

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,default=helper.EV/'solar_grenade_a7bd_candidate_run1/compute_stage_run2');args=ap.parse_args()
    if _project_path(Path(helper.wp(args.out))).exists():raise FileExistsError('Fresh source candidate required')
    source=_project_path(Path('E:/A2/solar_grenade_a7bd_compute_20261013_run1/compute'))
    lowered=inspect.getsource(base.lower)
    anchor="        elif base=='min':value='min('+','.join(v)+')'"
    if lowered.count(anchor)!=1:raise ValueError('Shared compute math anchor changed')
    lowered=lowered.replace(anchor,"        elif base=='sqrt':value='sqrt('+v[0]+')'\n        elif base=='rsq':value='inversesqrt('+v[0]+')'\n"+anchor,1)
    # This exact update kernel has one real 3D source texture. Retain its
    # explicit-LOD fetch; do not replace the force field with generated noise.
    anchor="        if base=='imul':"
    if lowered.count(anchor)!=1:raise ValueError('Shared sampling insertion changed')
    sampling="""        if base.startswith('sample_l_indexable'):
            if base!='sample_l_indexable(texture3d)(float,float,float,float)' or len(args)!=5 or args[2]!='t1.xyzw' or args[3]!='s1':
                raise ValueError('Unadmitted source texture instruction '+line)
            value='textureLod(C_t1_s1,('+operand(args[1])+').xyz,('+operand(args[4])+').x)'
            code.append(assign(args[0],value,temporary));temporary+=1;continue
"""
    lowered=lowered.replace(anchor,sampling+anchor,1)
    # D3D integer source negation is two's-complement negation of register
    # bits. Floating negation of a comparison mask (0xffffffff/NaN) instead
    # flips its sign bit and turns sign(x) into approximately 2^31.
    anchor="u=['floatBitsToUint('+x+')'for x in v]"
    if lowered.count(anchor)!=1:raise ValueError('Shared integer operand anchor changed')
    lowered=lowered.replace(anchor,"u=['(uvec4(0u)-floatBitsToUint('+operand(x[1:])+'))' if x.startswith('-') else 'floatBitsToUint('+operand(x)+')' for x in sources]",1)
    lowered=lowered.replace("elif base=='itof':value='vec4(floatBitsToInt('+v[0]+'))'", "elif base=='itof':value='vec4(ivec4('+u[0]+'))'",1)
    namespace=dict(vars(base));exec(compile(lowered,__file__+'::compute_body','exec'),namespace)
    rows=[]
    for role,tag in [('birth','80C35755'),('update','80C35758'),('prepare','80C35759')]:
        asm=base.disassemble(helper.raw(source/f'{tag}_Compute.bin'));row=dict(role=role,tag=tag,source=helper.ref(source/f'{tag}_Compute.bin'))
        try:
            if not re.search(r'dcl_thread_group\s+64,\s*1,\s*1',asm):raise ValueError('Source thread group differs from shared GLSL declaration')
            glsl,abi=namespace['lower'](asm,'source_only')
            if role=='update':
                if asm.count('dcl_resource_texture3d (float,float,float,float) t1')!=1 or asm.count('sample_l_indexable(texture3d)')!=1:
                    raise ValueError('Expected exact source3D sampling contract')
                glsl=glsl.replace('#version 430\n','#version 430\nuniform sampler3D C_t1_s1;\n',1)
                abi['texture_sampler_inputs']=[dict(uniform='C_t1_s1',source_texture='t1',source_sampler='s1',dimension='Texture3D',
                    original_coordinate_and_lod_preserved=True,original_texture_binding_unresolved=True,generated_substitute=False)]
            abi.update(source_role=role,MC_pool_ABI_restored=False,entrypoint_only=True,source_sqrt='GLSL sqrt/inversesqrt(vec4), no clamp or epsilon',
                integer_source_negation='uint32 two-complement on raw register bits; never floating negation of a boolean mask',
                input_buffer_binding=0,output_buffer_binding=1,record='Original vec4 addressing expressions retained; no old2A record-stride/count/life assumption')
            for filename,content in [(f'{tag}.comp',glsl),(f'{tag}.asm',asm)]:
                p=_project_path(Path(helper.wp(args.out/filename)));p.parent.mkdir(parents=True,exist_ok=True);p.write_text(content,encoding='utf8')
            helper.save(args.out/f'{tag}_abi.json',abi);row.update(converted=True,glsl=helper.ref(args.out/f'{tag}.comp'),abi=helper.ref(args.out/f'{tag}_abi.json'))
            for ext in ['bin','hlsl']:copy(source/f'{tag}_Compute.{ext}',args.out/f'source/{tag}_Compute.{ext}')
        except Exception as e:row.update(converted=False,error=str(e))
        rows.append(row)
    helper.save(args.out/'receipt.json',dict(schema=1,tool=helper.ref(__file__),shared_lowerer=helper.ref(base.__file__),stages=rows,converted=sum(r['converted']for r in rows),
        wrapper='entrypoint only; no old2A pool/count/age/life ABI copied',source_rgb_sizes_lifetimes_unchanged=True,GPU_run=False,MC_run=False,production_modified=False))
    print(dict(out=str(args.out),converted=sum(r['converted']for r in rows),failures=[r for r in rows if not r['converted']]))
if __name__=='__main__':main()
