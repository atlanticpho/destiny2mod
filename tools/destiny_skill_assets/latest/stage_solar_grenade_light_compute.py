"""Full original five Solar light Compute materials, unregistered source port.

Lowers original DXBC hex instructions, preserving three typed3D UAV atomics,
actual8x8x1 threads and every source branch. No source kernel/test is executed.
"""
from __future__ import annotations
import argparse,re,inspect,struct
from pathlib import Path
import prepare_solar_grenade_compute as original
import export_solar_grenade_full_geometry_sources as geometry

base=geometry.base
SOURCE=Path('E:/A2/solar_grenade_light_compute_20261013_run1')


def source_tfx(stage):
    # Builds an expression AST only. It never evaluates an original TFX program
    # or supplies scene/default values. Current524B50 table entry35=526229:
    # vector is top, preceding four rows are matrix, order=(w*r3+z*r2)+(y*r1+x*r0).
    source=inspect.getsource(original.tfx.base.decode)
    source=source.replace('elif op in (74,75,76,77):','elif op in (74,75,76,77,79):').replace("77:'texture'","77:'texture',79:'uav'")
    source=source.replace('elif op in (86,88):','elif op in (86,87,88,89):').replace("kind='texture' if op==86 else 'sampler'","kind={86:'texture',87:'native_buffer_SRV',88:'sampler',89:'uav'}[op]")
    # AST 'lerp' convention is base=args1, target=args0. Opcode19 actually
    # consumes source stack base, target, fraction (525111), unlike the older
    # generic decoder's unverified order. Immediate67/68 already arrange their
    # two constant rows according to that AST convention.
    source=source.replace("dict(op='lerp' if op==19 else 'mad',args=[a,b,c])",
        "dict(op='lerp' if op==19 else 'mad',args=([b,a,c] if op==19 else [a,b,c]),native_handler='525111' if op==19 else '525174')")
    source=source.replace("dict(op='cubic',args=[value,coefficients])",
        "dict(op='cubic',args=[value,coefficients],native_handler='524EBE',original_add_order='(c0*x+c1)*(x*x)+(c2*x+c3)')")
    source=source.replace('            elif op == 32:',"""            elif op == 31:
                stack.append(dict(op='normalize_xyz_native',arg=pop(),native_handler='525448 ->52542D',
                    sum_order='(y*y+x*x)+z*z',original_approximate_instruction='RSQRTPS',
                    refined_order='((0.5-(estimate*estimate)*(0.5*sum))*estimate)+estimate',
                    reciprocal_selection='refined if refined==refined else estimate',
                    result='reciprocal==positiveInfinity ? float4(0) : reciprocal*input.xyzw',
                    original_math_backend_required=True,source_values_evaluated=False))
            elif op == 32:""")
    source=source.replace('            elif op == 26:',"""            elif op == 43:
                stack.append(dict(op='exp2_native',arg=pop(),native_handler='525949',
                    original_integer_instruction='CVTPS2DQ',original_float_instruction='CVTDQ2PS',
                    original_exponent_bits='uint32(n+127)<<23',
                    original_add_order='(c1*r+c0)+(c2*(r*r)); result=polynomial*bitsToFloat(exponent)',
                    original_constant_RVAs=['022077D0','02207800'],
                    original_math_backend_required=True,source_values_evaluated=False))
            elif op == 26:""")
    spline_marker='            elif op in (69,70,72,73):'
    if source.count(spline_marker)!=1:raise ValueError('TFX spline decoder insertion point changed')
    source=source.replace(spline_marker,"""            elif op == 71:
                index=take(1)[0]
                if index+10>len(constants):raise ValueError('Original spline8 fallback constants outside buffer')
                value,fallback=pop(),pop()
                stack.append(dict(op='spline8_fallback',args=[fallback,value],
                    constants=constants[index:index+10],native_handler='526C61 -> C2EBB0',
                    original_reduction='threshold masks XOR shifted masks; polynomial bits XOR-reduced',
                    original_fallback='preceding float4 selected before first threshold',source_values_evaluated=False))
"""+spline_marker)
    marker='            elif op in (82,83):'
    assert source.count(marker)==1
    source=source.replace(marker,"""            elif op == 52:
                right_matrix,left_matrix=pop(),pop()
                if left_matrix.get('kind')!='mat4' or right_matrix.get('kind')!='mat4':
                    raise ValueError('Original matrix product needs two explicit matrices')
                stack.append(dict(op='matrix_product',kind='mat4',args=[left_matrix,right_matrix],
                    native_handler='5260B9',
                    original_row_formula='(right[i].w*left[3]+right[i].z*left[2])+(right[i].y*left[1]+right[i].x*left[0])'))
            elif op == 53:
                vector_value,matrix_value=pop(),pop()
                if matrix_value.get('kind')!='mat4':raise ValueError('Original five-vector transform needs explicit four matrix rows')
                stack.append(dict(op='transform_vec4',args=[matrix_value,vector_value],
                    native_handler='526229',original_add_order='(w*r3+z*r2)+(y*r1+x*r0)'))
            elif op == 81:
                index=str(take(1)[0])
                if index not in result['outputs']:raise ValueError('Original output read has no preceding source writer')
                stack.append(result['outputs'][index]['expression'])
"""+marker)
    namespace=dict(vars(original.tfx.base));exec(source,namespace)
    result=namespace['decode'](dict(stage,tfx_bytecode=stage['bytecode']))
    if result['status']!='decoded':raise ValueError(result.get('reason'))
    result.update(values_evaluated=False,source_AST_only=True)
    return result


def operand(text):
    # Original helper already preserves exact32bit literals and register bits.
    # Extend only the actual immutable constant-buffer form in these shaders.
    if 'icb[' not in text:return original.operand(text)
    match=re.fullmatch(r'icb\[(r\d+)\.([xyzw]) \+ (\d+)\]\.([xyzw]{4})',text)
    if not match:raise ValueError('Unadmitted original immediate-buffer operand '+text)
    register,lane,offset,swizzle=match.groups()
    return f'(OriginalImmediate[int(floatBitsToInt({register}).{lane})+{offset}]).{swizzle}'


def lower(assembly):
    match=re.search(r'dcl_immediateConstantBuffer\s*\{(.*?)\}\s*dcl_constantbuffer',assembly,re.S)
    if not match:raise ValueError('Missing original immutable constant buffer')
    constants=re.findall(r'\{\s*(0x[0-9a-fA-F]{8}),\s*(0x[0-9a-fA-F]{8}),\s*(0x[0-9a-fA-F]{8}),\s*(0x[0-9a-fA-F]{8})\s*\}',match[1])
    assert len(constants)==6
    assembly=assembly[:match.start()]+assembly[match.end()-len('dcl_constantbuffer'):]
    code=[];arrays={};resources={};samplers=set();pairs={};uavs={};instructions=[];group=None;counter=0
    for line in assembly.splitlines():
        line=line.strip()
        if not line or line.startswith('//') or line=='cs_5_0':continue
        op,_,tail=line.partition(' ')
        if op=='dcl_constantbuffer':
            m=re.fullmatch(r'CB(\d+)\[(\d+)\], immediateIndexed',tail)
            if not m:raise ValueError('Unexpected original CB declaration '+line)
            arrays['C_cb'+m[1]]=int(m[2]);continue
        if op=='dcl_resource_texture2d' or op=='dcl_resource_texture3d':
            m=re.fullmatch(r'\(float,float,float,float\) (t\d+)',tail)
            if not m:raise ValueError('Unexpected original texture declaration '+line)
            resources[m[1]]='2D' if op.endswith('2d') else '3D';continue
        if op=='dcl_uav_typed_texture3d':
            m=re.fullmatch(r'\(uint,uint,uint,uint\) (u\d+)',tail)
            if not m:raise ValueError('Unexpected original UAV declaration '+line)
            uavs[m[1]]=int(m[1][1:]);continue
        if op=='dcl_sampler':samplers.add(tail.split(',')[0]);continue
        if op=='dcl_temps':code.append('vec4 '+','.join(f'r{i}' for i in range(int(tail)))+';');continue
        if op=='dcl_thread_group':group=[int(v.strip()) for v in tail.split(',')];continue
        if op in ('dcl_input','dcl_globalFlags'):continue
        if op.startswith('dcl_'):raise ValueError('Unadmitted original declaration '+line)
        args=original.split_operands(tail) if tail else []
        instructions.append(dict(index=len(instructions),opcode=op,operands=args,source=line))
        if op in ('if_nz','if_z'):
            code.append('if(floatBitsToUint('+operand(tail)+').x'+('!=' if op=='if_nz' else '==')+'0u){');continue
        if op=='else':code.append('}else{');continue
        if op in ('endif','endloop'):code.append('}');continue
        if op=='loop':code.append('for(;;){');continue
        if op=='breakc_nz':code.append('if(floatBitsToUint('+operand(tail)+').x!=0u)break;');continue
        if op=='ret':code.append('return;');continue
        if op=='atomic_iadd':
            assert args[0] in uavs
            code.append('imageAtomicAdd(C_'+args[0]+',ivec3(floatBitsToInt('+operand(args[1])+').xyz),floatBitsToUint('+operand(args[2])+').x);');continue
        if op.startswith('sample_l_indexable'):
            dest,coord,texture,sampler,lod=args
            tag,swizzle=texture.split('.')
            assert tag in resources and sampler in samplers
            name=f'C_{tag}_{sampler}';pairs[name]=dict(texture=tag,sampler=sampler,dimension=resources[tag])
            value=f'textureLod({name},({operand(coord)}).'+('xy' if resources[tag]=='2D' else 'xyz')+f',({operand(lod)}).x).{swizzle}'
            code.append(original.assign(dest,value,counter));counter+=1;continue
        sat=op.endswith('_sat');operation=op[:-4] if sat else op
        dest=args[0];v=[operand(x) for x in args[1:]];u=['floatBitsToUint('+x+')' for x in v]
        value=None
        if operation=='mov':value=v[0]
        elif operation in ('add','mul','div'):value='('+v[0]+')'+{'add':'+','mul':'*','div':'/'}[operation]+'('+v[1]+')'
        elif operation=='mad':value='fma('+','.join(v)+')'
        elif operation=='frc':value='fract('+v[0]+')'
        elif operation=='round_ni':value='floor('+v[0]+')'
        elif operation in ('sqrt','rsq','exp'):value={'sqrt':'sqrt','rsq':'inversesqrt','exp':'exp2'}[operation]+'('+v[0]+')'
        elif operation in ('dp2','dp3','dp4'):
            mask={'dp2':'xy','dp3':'xyz','dp4':'xyzw'}[operation];value='vec4(dot(('+v[0]+').'+mask+',('+v[1]+').'+mask+'))'
        elif operation=='ftou':value='uintBitsToFloat(uvec4('+v[0]+'))'
        elif operation=='utof':value='vec4('+u[0]+')'
        elif operation=='itof':value='vec4(floatBitsToInt('+v[0]+'))'
        elif operation=='ineg':value='uintBitsToFloat(uvec4(0u)-'+u[0]+')'
        elif operation in ('and','or','iadd'):value='uintBitsToFloat(('+u[0]+')'+{'and':'&','or':'|','iadd':'+'}[operation]+'('+u[1]+'))'
        elif operation=='imad':value='uintBitsToFloat('+u[0]+'*'+u[1]+'+'+u[2]+')'
        elif operation in ('lt','ge','ult','ige'):
            relation='lessThan' if operation in ('lt','ult') else 'greaterThanEqual'
            values=u if operation=='ult' else ['floatBitsToInt('+x+')' for x in v] if operation=='ige' else v
            value='uintBitsToFloat(uvec4('+relation+'('+','.join(values)+'))*0xffffffffu)'
        elif operation=='movc':value='mix('+v[2]+','+v[1]+',notEqual('+u[0]+',uvec4(0u)))'
        if value is None:raise ValueError('Original instruction not lowered '+line)
        if sat:value='clamp('+value+',0.0,1.0)'
        code.append(original.assign(dest,value,counter));counter+=1
    assert group==[8,8,1] and sorted(uavs)==['u0','u1','u2']
    prefix='#version 430\nlayout(local_size_x=8,local_size_y=8,local_size_z=1)in;\n'
    prefix+='\n'.join(f'uniform vec4 {key}[{value}];' for key,value in arrays.items())+'\n'
    prefix+='\n'.join('uniform sampler'+r['dimension']+' '+key+';' for key,r in pairs.items())+'\n'
    prefix+='\n'.join(f'layout(r32ui,binding={value})uniform uimage3D C_{key};' for key,value in uavs.items())+'\n'
    # GLSL const constructors preserve each original immutable bit pattern.
    prefix+='const uvec4 OriginalImmediateBits[6]=uvec4[6]('+','.join('uvec4('+','.join(v+'u' for v in row)+')' for row in constants)+');\n'
    prefix+='vec4 OriginalImmediate[6];\n'
    entry='void main(){\nfor(int originalIndex=0;originalIndex<6;originalIndex++)OriginalImmediate[originalIndex]=uintBitsToFloat(OriginalImmediateBits[originalIndex]);\n'+'\n'.join(code)+'\n}\n'
    return prefix+entry,dict(register_arrays=arrays,texture_sampler_pairs=pairs,typed3D_UAVs=uavs,
        original_thread_group=group,instructions=instructions,immediate_constant_raw_bits=constants,
        native_UAV_format_creation_closed=False,port_UAV_format='r32ui required by integer imageAtomicAdd; native creation still to trace',
        original_loops_branches_and_three_atomic_outputs_preserved=True,shader_compiled=False,executed=False)


def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path,required=True)
    parser.add_argument('--source',type=Path,default=SOURCE);args=parser.parse_args()
    if args.out.exists():raise FileExistsError('Fresh light Compute source staging required')
    args.out.mkdir(parents=True);rows=[]
    for row in base.read(args.source/'compute/materials.json'):
        tag=row['material'];binary=args.source/'compute'/f'{tag}_Compute.bin'
        assert base.ref(binary)['sha256']==row['dxbc_sha256']
        assembly=original.disassemble(base.raw(binary));code,contract=lower(assembly)
        path=args.out/f'{tag}.comp';geometry.write_bytes(path,code.encode())
        asm=args.out/f'{tag}.asm';geometry.write_bytes(asm,assembly.encode())
        rows.append(dict(material=tag,shader=row['shader'],original_material=row,source_DXBC=base.ref(binary),
            original_disassembly=base.ref(asm),full_translation=base.ref(path),contract=contract,
            original_TFX=source_tfx(row),native_dispatch_and_inputs_closed=False))
    base.save(args.out/'receipt.json',dict(tool=base.ref(__file__),source_freeze=base.ref(args.source/'source_freeze_compute.json'),
        materials=len(rows),unique_shaders=len({r['shader'] for r in rows}),rows=rows,
        source_only=True,production_installed=False,registered=False,complete_skill_source_closed=False,
        whole_skill_test_allowed=False,runtime_admitted=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False))
    print(dict(materials=len(rows),unique_shaders=len({r['shader'] for r in rows}),shader_compiled=False,VM_run=False,GL_run=False,MC_run=False))


if __name__=='__main__':main()
