"""Mechanical source-only lowering of the four original depth prepass kernels.

No graphics context or shader compiler is used. Image format binding is an
explicit owner contract; these declarations only use original write-only UAVs.
"""
import re
import prepare_solar_grenade_compute as base
from solar_raster_dxbc_source import HELPERS


def operand(value):
    for name,replacement in (
        ('vThreadIDInGroupFlattened','uintBitsToFloat(uvec4(gl_LocalInvocationIndex))'),
        ('vThreadIDInGroup','uintBitsToFloat(uvec4(gl_LocalInvocationID,0u))')):
        if value.startswith(name):
            suffix=value[len(name):].lstrip('.') or 'xxxx'
            if len(suffix)==1:suffix*=4
            if len(suffix)!=4:raise ValueError('Unexpected original thread operand')
            return '('+replacement+').'+suffix
    return base.operand(value)


def lower(assembly):
    code=[];prefix=[];shared={};structured={};textures={};images={};arrays={};instructions=[];serial=0;group=None
    for line in assembly.splitlines():
        line=line.strip()
        if not line or line.startswith('//') or line=='cs_5_0':continue
        line=re.sub(r'ld_structured_indexable\(structured_buffer, stride=4\)\(mixed,mixed,mixed,mixed\)','ld_structured',line)
        op,_,tail=line.partition(' ')
        if op=='dcl_globalFlags':continue
        if op=='dcl_constantbuffer':
            m=re.fullmatch(r'CB(\d+)\[(\d+)\], (?:immediate|dynamic)Indexed',tail)
            if not m:raise ValueError(line)
            arrays['C_cb'+m[1]]=int(m[2]);continue
        if op=='dcl_resource_texture2d':
            m=re.fullmatch(r'\(float,float,float,float\) (t\d+)',tail)
            if not m:raise ValueError(line)
            textures[m[1]]=True;continue
        if op=='dcl_uav_typed_texture2d':
            m=re.fullmatch(r'\(float,float,float,float\) (u\d+)',tail)
            if not m:raise ValueError(line)
            images[m[1]]=int(m[1][1:]);continue
        if op=='dcl_uav_structured':
            m=re.fullmatch(r'(u\d+), 4',tail)
            if not m:raise ValueError(line)
            structured[m[1]]=int(m[1][1:]);continue
        if op=='dcl_tgsm_structured':
            m=re.fullmatch(r'(g\d+), 4, (\d+)',tail)
            if not m:raise ValueError(line)
            shared[m[1]]=int(m[2]);continue
        if op=='dcl_temps':code.append('vec4 '+','.join(f'r{i}' for i in range(int(tail)))+';');continue
        if op=='dcl_input':continue
        if op=='dcl_thread_group':group=[int(x) for x in tail.split(',')];continue
        if op.startswith('dcl_'):raise ValueError('Untranslated declaration '+line)
        args=base.split_operands(tail) if tail else []
        instructions.append(dict(opcode=op,operands=args,source=line))
        if op in ('if_nz','if_z'):
            code.append('if(floatBitsToUint('+operand(tail)+').x'+('!=' if op=='if_nz' else '==')+'0u){');continue
        if op=='else':code.append('}else{');continue
        if op in ('endif','endloop'):code.append('}');continue
        if op=='loop':code.append('for(;;){');continue
        if op=='breakc_nz':code.append('if(floatBitsToUint('+operand(tail)+').x!=0u)break;');continue
        if op=='ret':code.append('return;');continue
        if op=='sync_g_t':code.append('memoryBarrierShared();barrier();');continue
        if op=='store_uav_typed':
            tag,mask=args[0].split('.')
            if tag not in images or mask!='xyzw':raise ValueError(line)
            code.append('imageStore(C_'+tag+',ivec2(floatBitsToInt('+operand(args[1])+').xy),'+operand(args[2])+');');continue
        if op in ('store_structured','ld_structured'):
            tagmask=args[0] if op=='store_structured' else args[3]
            tag,mask=tagmask.split('.')
            if tag not in shared and tag not in structured:raise ValueError(line)
            index=operand(args[1]);offset=operand(args[2])
            if args[2]!='l(0x00000000)' or mask not in ('x','xxxx'):raise ValueError('Source structured stride/lane needs explicit translation '+line)
            address='C_'+tag+'[floatBitsToUint('+index+').x]'
            if op=='store_structured':
                statement=address+'=floatBitsToUint('+operand(args[3])+').x;'
                if tag in structured:statement='if(floatBitsToUint('+index+').x<uint(C_'+tag+'.length())){'+statement+'}'
                code.append(statement)
            else:
                value=address
                if tag in structured:value='(floatBitsToUint('+index+').x<uint(C_'+tag+'.length())?'+address+':0u)'
                code.append(base.assign(args[0],'uintBitsToFloat(uvec4('+value+'))',serial));serial+=1
            continue
        if op=='atomic_umin':
            tag=args[0]
            if tag not in structured:raise ValueError(line)
            # DXBC structured atomics address contains structure index and byte offset.
            address=operand(args[1])
            code.append('if(floatBitsToUint('+address+').x<uint(C_'+tag+'.length()))atomicMin(C_'+tag+'[floatBitsToUint('+address+').x+floatBitsToUint('+address+').y/4u],floatBitsToUint('+operand(args[2])+').x);');continue
        if op.startswith('ld_indexable(texture2d)'):
            tag,swizzle=args[2].split('.')
            if tag not in textures:raise ValueError(line)
            value='sourceRawDepthLoad(C_'+tag+',floatBitsToUint('+operand(args[1])+')).'+swizzle
            code.append(base.assign(args[0],value,serial));serial+=1;continue
        sat=op.endswith('_sat');operation=op[:-4] if sat else op
        if operation=='imul':
            if args[0]!='null':raise ValueError('Source high integer multiply not yet translated')
            dest=args[1];sources=args[2:]
        else:dest=args[0];sources=args[1:]
        v=[operand(x) for x in sources];u=['floatBitsToUint('+x+')' for x in v];value=None
        if operation=='mov':value=v[0]
        elif operation in ('add','mul','div'):value='('+v[0]+')'+{'add':'+','mul':'*','div':'/'}[operation]+'('+v[1]+')'
        elif operation=='mad':value='fma('+','.join(v)+')'
        elif operation in ('min','max'):value=('sourceMin' if operation=='min' else 'sourceMax')+'('+','.join(v)+')'
        elif operation in ('log','exp','round_ni'):value={'log':'log2','exp':'exp2','round_ni':'floor'}[operation]+'('+v[0]+')'
        elif operation=='ftou':value='uintBitsToFloat(sourceFtou('+v[0]+'))'
        elif operation=='utof':value='vec4('+u[0]+')'
        elif operation in ('and','iadd','imul','ishl','ushr'):
            symbol={'and':'&','iadd':'+','imul':'*','ishl':'<<','ushr':'>>'}[operation]
            right='('+u[1]+' & uvec4(31u))' if operation in ('ishl','ushr') else u[1]
            value='uintBitsToFloat(('+u[0]+')'+symbol+'('+right+'))'
        elif operation=='imad':value='uintBitsToFloat('+u[0]+'*'+u[1]+'+'+u[2]+')'
        elif operation=='bfi':
            value='uintBitsToFloat(uvec4('+','.join('bitfieldInsert(('+u[3]+').'+c+',('+u[2]+').'+c+',int(('+u[1]+').'+c+'&31u),int(('+u[0]+').'+c+'&31u))' for c in 'xyzw')+'))'
        elif operation in ('lt','ult','uge','ieq'):
            relation={'lt':'lessThan','ult':'lessThan','uge':'greaterThanEqual','ieq':'equal'}[operation]
            values=v if operation=='lt' else u
            value='uintBitsToFloat(uvec4('+relation+'('+','.join(values)+'))*0xffffffffu)'
        elif operation=='movc':value='mix('+v[2]+','+v[1]+',notEqual('+u[0]+',uvec4(0u)))'
        if value is None:raise ValueError('Untranslated original depth instruction '+line)
        if sat:value='sourceSat('+value+')'
        code.append(base.assign(dest,value,serial));serial+=1
    if group is None:raise ValueError('Missing original thread group')
    prefix=['#version 430',f'layout(local_size_x={group[0]},local_size_y={group[1]},local_size_z={group[2]})in;']
    prefix += [f'uniform vec4 {name}[{count}];' for name,count in arrays.items()]
    prefix += [f'uniform sampler2D C_{name};' for name in textures]
    prefix += [f'layout(binding={slot})uniform writeonly image2D C_{name};' for name,slot in images.items()]
    prefix += [f'layout(std430,binding={slot})buffer Original_{name}{{uint C_{name}[];}};' for name,slot in structured.items()]
    prefix += [f'shared uint C_{name}[{count}];' for name,count in shared.items()]
    prefix.append(HELPERS)
    prefix.append('uint sourceFtou(float a){if(isnan(a)||a<=0.0)return 0u;if(a>=4294967296.0)return 0xffffffffu;return uint(a);}\nuvec4 sourceFtou(vec4 a){return uvec4(sourceFtou(a.x),sourceFtou(a.y),sourceFtou(a.z),sourceFtou(a.w));}')
    # All t0 loads in these original kernels address the one-level depth SRV.
    # DXBC ld uses .w as the mip component (HLSL Texture2D.Load uses .z).
    if textures:prefix.append('vec4 sourceRawDepthLoad(sampler2D source,uvec4 address){if(address.w!=0u||any(greaterThanEqual(address.xy,uvec2(textureSize(source,0)))))return vec4(0.0,0.0,0.0,1.0);return texelFetch(source,ivec2(address.xy),0);}')
    return '\n'.join(prefix)+'\nvoid main(){\n'+'\n'.join(code)+'\n}\n',dict(
        original_thread_group=group,register_arrays=arrays,structured_uint_buffers=structured,
        typed_2D_UAVs=images,shared_uint_counts=shared,source_textures=list(textures),
        instructions=instructions,image_view_formats_supplied_by_original_creation_contract=True,
        original_input_contract='t0: single-level raw depth SRV, original DXGI 21; dimensions and image/buffer bindings required from the original owner',
        DXBC_load_mip_component='w',structured_atomic_byte_offset='original D733 sets address.y=0 immediately before atomic_umin',
        all_original_branches_retained=True,source_only=True,compiled=False,executed=False)
