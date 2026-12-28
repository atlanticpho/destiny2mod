"""Source-only lowering of original Solar raster DXBC register instructions.

HLSL is read only for interface names. Its decompiled arithmetic is never used.
No shader or arithmetic expression is evaluated, compiled, or rendered here.
"""
import re
from export_solar_batch_materials import parse_signature
from prepare_solar_grenade_compute import operand as compute_operand,split_operands

HELPERS='''
float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}
'''


def operand(value):
    # Reuse the exact hex literals and swizzle handling, without numeric casts
    # of DXBC typeless registers. vN/oN have the same raw register shape as rN.
    value=re.sub(r'\b([vo])(\d+)',lambda m:'r'+str(100000+(0 if m[1]=='v' else 10000)+int(m[2])),value)
    result=compute_operand(value)
    result=re.sub(r'\br(10\d{4}|11\d{4})\b',lambda m:('v' if int(m[1])<110000 else 'o')+str(int(m[1])%10000),result)
    return result


def assign(destination,value,index):
    if destination=='oDepth':return f'vec4 nativeValue{index}={value};oDepth=nativeValue{index}.x;'
    match=re.fullmatch(r'([ro]\d+)\.([xyzw]+)',destination)
    if not match:raise ValueError('Untranslated DXBC destination '+destination)
    return f'vec4 nativeValue{index}={value};{match[1]}.{match[2]}=nativeValue{index}.{match[2]};'


def lower(assembly,stage,hlsl_signature):
    signature,_=parse_signature(hlsl_signature)
    prefix=[];code=[];arrays={};resources={};samplers=set();pairs={};loads={};inputs={};outputs={};instructions=[];serial=0
    expected='vs_5_0' if stage=='Vertex' else 'ps_5_0'
    assert expected in assembly.splitlines()
    for line in assembly.splitlines():
        line=line.strip()
        if not line or line.startswith('//') or line==expected:continue
        op,_,tail=line.partition(' ')
        if op=='dcl_globalFlags':continue
        if op=='dcl_constantbuffer':
            m=re.fullmatch(r'CB(\d+)\[(\d+)\], (?:immediate|dynamic)Indexed',tail)
            if not m:raise ValueError(line)
            arrays['C_cb'+m[1]]=int(m[2]);continue
        if op=='dcl_sampler':
            m=re.fullmatch(r'(s\d+), mode_default',tail)
            if not m:raise ValueError(line)
            samplers.add(m[1]);continue
        if op=='dcl_resource_texture2d':
            m=re.fullmatch(r'\((float|uint|sint),\1,\1,\1\) (t\d+)',tail)
            if not m:raise ValueError(line)
            resources[m[2]]=m[1];continue
        if op=='dcl_input_ps_sgv':
            if stage!='Pixel' or not re.fullmatch(r'constant v\d+\.x, is_front_face',tail):
                raise ValueError('Unclosed pixel system-value declaration '+line)
            m=re.search(r'\b(v\d+)\.x',tail)
            inputs[m[1]]=dict(mask='x',declaration=line,system_value='is_front_face');continue
        if op in ('dcl_input_ps','dcl_input_ps_siv','dcl_input_sgv'):
            m=re.search(r'\b(v\d+)\.([xyzw]+)',tail)
            if not m:raise ValueError(line)
            inputs[m[1]]=dict(mask=m[2],declaration=line);continue
        if op in ('dcl_output','dcl_output_siv'):
            m=re.match(r'(o\d+|oDepth)(?:\.([xyzw]+))?',tail)
            if not m:raise ValueError(line)
            outputs[m[1]]=dict(mask=m[2] or 'x',declaration=line);continue
        if op=='dcl_temps':code.append('vec4 '+','.join(f'r{i}' for i in range(int(tail)))+';');continue
        if op.startswith('dcl_'):raise ValueError('Untranslated raster declaration '+line)
        args=split_operands(tail) if tail else [];instructions.append(dict(opcode=op,operands=args,source=line))
        if op=='ret':code.append('return;');continue
        if op=='loop':code.append('for(;;){');continue
        if op=='endloop':code.append('}');continue
        if op=='breakc_nz':code.append('if(floatBitsToUint('+operand(args[0])+').x!=0u)break;');continue
        if op in ('if_nz','if_z'):
            code.append('if(floatBitsToUint('+operand(args[0])+').x'+('!=' if op=='if_nz' else '==')+'0u){');continue
        if op=='else':code.append('}else{');continue
        if op=='endif':code.append('}');continue
        if op=='sample_indexable(texture2d)(float,float,float,float)':
            tag,swizzle=args[2].split('.');sampler=args[3]
            if resources[tag]!='float' or sampler not in samplers:raise ValueError(line)
            name='C_'+tag+'_'+sampler;pairs[name]=dict(texture=tag,sampler=sampler,type='float',dimension='2D')
            value='texture('+name+',('+operand(args[1])+').xy).'+swizzle
        elif op.startswith('ld_indexable(texture2d)'):
            tag,swizzle=args[2].split('.');kind=resources[tag];name='C_'+tag+'_load';loads[tag]=kind
            value='sourceLoad_'+tag+'(floatBitsToUint('+operand(args[1])+')).'+swizzle
            if kind!='float':value=('uintBitsToFloat' if kind=='uint' else 'intBitsToFloat')+'('+value+')'
        else:
            saturated=op.endswith('_sat');operation=op[:-4] if saturated else op
            values=[operand(x) for x in args[1:]]
            unsigned=['floatBitsToUint('+x+')' for x in values];signed=['floatBitsToInt('+x+')' for x in values]
            value=None
            if operation=='mov':value=values[0]
            elif operation in ('add','mul','div'):value='('+values[0]+')'+{'add':'+','mul':'*','div':'/'}[operation]+'('+values[1]+')'
            elif operation=='mad':value='fma('+','.join(values)+')'
            elif operation in ('min','max'):value=('sourceMin' if operation=='min' else 'sourceMax')+'('+','.join(values)+')'
            elif operation in ('sqrt','rsq','frc','log','exp','round_ni'):value={'sqrt':'sqrt','rsq':'inversesqrt','frc':'fract','log':'log2','exp':'exp2','round_ni':'floor'}[operation]+'('+values[0]+')'
            elif operation in ('dp2','dp3','dp4'):
                mask='xyzw'[:int(operation[-1])];value='vec4(dot(('+values[0]+').'+mask+',('+values[1]+').'+mask+'))'
            elif operation=='ftoi':value='intBitsToFloat(sourceFtoi('+values[0]+'))'
            elif operation=='utof':value='vec4('+unsigned[0]+')'
            elif operation=='itof':value='vec4('+signed[0]+')'
            elif operation in ('and','or','xor','iadd'):
                value='uintBitsToFloat(('+unsigned[0]+')'+{'and':'&','or':'|','xor':'^','iadd':'+'}[operation]+'('+unsigned[1]+'))'
            elif operation in ('lt','ge','eq','ne','ine','ieq','ige','ilt','ult','uge'):
                args_source=signed if operation in ('ige','ilt') else unsigned if operation[0] in 'iu' else values
                relation={'lt':'lessThan','ge':'greaterThanEqual','eq':'equal','ne':'notEqual',
                    'ine':'notEqual','ieq':'equal','ige':'greaterThanEqual','ilt':'lessThan','ult':'lessThan','uge':'greaterThanEqual'}[operation]
                value='uintBitsToFloat(uvec4('+relation+'('+','.join(args_source)+'))*0xffffffffu)'
            elif operation=='movc':value='mix('+values[2]+','+values[1]+',notEqual('+unsigned[0]+',uvec4(0u)))'
            if value is None:raise ValueError('Untranslated raster instruction '+line)
            if saturated:value='sourceSat('+value+')'
        code.append(assign(args[0],value,serial));serial+=1
    prefix += [f'uniform vec4 {name}[{rows}];' for name,rows in arrays.items()]
    prefix += ['uniform sampler2D '+name+';' for name in pairs]
    for tag,kind in loads.items():
        typ={'float':'vec4','uint':'uvec4','sint':'ivec4'}[kind];sampler={'float':'sampler2D','uint':'usampler2D','sint':'isampler2D'}[kind]
        prefix.append(f'uniform {sampler} C_{tag}_load;uniform int C_{tag}_mipCount;uniform {typ} C_{tag}_outOfBounds;')
        prefix.append(f'{typ} sourceLoad_{tag}(uvec4 address){{if(address.w>=uint(C_{tag}_mipCount))return C_{tag}_outOfBounds;'
            f'ivec2 extent=textureSize(C_{tag}_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_{tag}_outOfBounds;'
            f'return texelFetch(C_{tag}_load,ivec2(address.xy),int(address.w));}}')
    declarations=[]
    for row in signature:
        assert row['name'] in (outputs if row['output'] else inputs) or not row['output']
        declarations.append(('out ' if row['output'] else '')+('float' if row['name']=='oDepth' else 'vec4')+' '+row['name'])
    function='d2Source'+stage
    body='\n'.join(prefix)+'\n'+HELPERS+'\nvoid '+function+'('+','.join(declarations)+'){\n'+'\n'.join(code)+'\n}\n'
    return body,dict(signature=signature,function=function,cbuffers=arrays,
        resources=resources,texture_sampler_pairs=pairs,loads=loads,inputs=inputs,outputs=outputs,
        original_instructions=instructions,original_register_bits_retained=True,
        original_ushort_stencil_view_swizzle_requires_binding=True,
        original_mip_counts_and_missing_format_components_require_binding=True,
        HLSL_arithmetic_used=False,compiled=False,executed=False)


def source_canvas_wrapper(body,abi,stage):
    """Offscreen source-canvas convention; final MC compositor must bridge it.

    D3D row0 is stored in GL row0 by flipping the original clip Y. Every source
    texture/viewport must use this same convention; MC sampling needs a bridge.
    """
    declarations=[];call=[];stores=[];locals=[]
    for row in abi['signature']:
        name=row['name'];semantic=row['semantic'];upper=semantic.upper()
        if row['output']:
            locals.append(('float' if name=='oDepth' else 'vec4')+' '+name+';');call.append(name)
            if stage=='Vertex' and upper.startswith('SV_POSITION'):
                stores.append('gl_Position=vec4('+name+'.x,-'+name+'.y,2.0*'+name+'.z-'+name+'.w,'+name+'.w);')
            elif stage=='Pixel' and upper=='SV_DEPTH':stores.append('gl_FragDepth='+name+';')
            else:
                location='layout(location='+re.search(r'\d+$',semantic)[0]+') ' if stage=='Pixel' else ''
                declarations.append(location+'out vec4 Native_'+semantic+';');stores.append('Native_'+semantic+'='+name+';')
        elif upper.startswith('SV_VERTEXID'):call.append('uintBitsToFloat(uvec4(uint(gl_VertexID)))')
        elif upper.startswith('SV_INSTANCEID'):call.append('uintBitsToFloat(uvec4(uint(gl_InstanceID)))')
        elif upper.startswith('SV_POSITION'):call.append('gl_FragCoord')
        elif stage=='Pixel' and upper.startswith('SV_ISFRONTFACE'):call.append('uintBitsToFloat(uvec4(gl_FrontFacing?0xffffffffu:0u))')
        else:
            identifier=('Attribute_' if stage=='Vertex' else 'Native_')+semantic
            declarations.append('in vec4 '+identifier+';');call.append(identifier)
    return '#version 430\n'+body+'\n'+'\n'.join(declarations)+'\nvoid main(){'+''.join(locals)+abi['function']+'('+','.join(call)+');'+''.join(stores)+'}\n'
