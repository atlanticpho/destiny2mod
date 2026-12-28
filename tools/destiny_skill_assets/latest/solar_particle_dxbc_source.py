"""Static original-DXBC lowering for every Solar Grenade raster stage.

No shader compiler, VM, shader arithmetic, native instruction, GL or Minecraft
execution. HLSL supplies interface names only; source DXBC supplies all code.
"""
import argparse,re
from export_solar_batch_materials import parse_signature
from prepare_solar_grenade_compute import operand as compute_operand,split_operands
from collections import Counter
from pathlib import Path
import prepare_solar_grenade_field_owner as base
import prepare_solar_grenade_compute as compute
import solar_raster_dxbc_source as shared
import export_solar_grenade_full_geometry_sources as geometry

FULL=base.EV/'solar_grenade_full_source_closure_run1'

HELPERS='''
float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}
uint sourceFtou(float a){if(isnan(a)||a<=0.0)return 0u;if(a>=4294967296.0)return 0xffffffffu;return uint(a);}
uvec4 sourceFtou(vec4 a){return uvec4(sourceFtou(a.x),sourceFtou(a.y),sourceFtou(a.z),sourceFtou(a.w));}
uint sourceUdiv(uint a,uint b){return b==0u?0xffffffffu:a/b;}
uint sourceUrem(uint a,uint b){return b==0u?0xffffffffu:a%b;}
uvec4 sourceUdiv(uvec4 a,uvec4 b){return uvec4(sourceUdiv(a.x,b.x),sourceUdiv(a.y,b.y),sourceUdiv(a.z,b.z),sourceUdiv(a.w,b.w));}
uvec4 sourceUrem(uvec4 a,uvec4 b){return uvec4(sourceUrem(a.x,b.x),sourceUrem(a.y,b.y),sourceUrem(a.z,b.z),sourceUrem(a.w,b.w));}
uint sourceBfi(uint width,uint offset,uint insertValue,uint original){width&=31u;offset&=31u;uint mask=width==0u?0u:((1u<<width)-1u)<<offset;return (original&~mask)|((insertValue<<offset)&mask);}
uvec4 sourceBfi(uvec4 w,uvec4 o,uvec4 i,uvec4 b){return uvec4(sourceBfi(w.x,o.x,i.x,b.x),sourceBfi(w.y,o.y,i.y,b.y),sourceBfi(w.z,o.z,i.z,b.z),sourceBfi(w.w,o.w,i.w,b.w));}
'''


def operand(value):
    # Reuse the exact hex literals and swizzle handling, without numeric casts
    # of DXBC typeless registers. vN/oN have the same raw register shape as rN.
    # Indexable temporary lanes retain raw bits and dynamic source indices.
    negative=value.startswith('-');plain=value[1:]if negative else value
    absolute=plain.startswith('|')and plain.endswith('|');plain=plain[1:-1]if absolute else plain
    indexable=re.fullmatch(r'(x\d+|icb)\[([^]]+)\](?:\.([xyzw]+))?',plain)
    if indexable:
        register,index,swizzle=indexable.groups();swizzle=swizzle or'xyzw'
        if len(swizzle)==1:swizzle*=4
        assert len(swizzle)==4
        index=re.sub(r'(r\d+)\.([xyzw])',lambda m:'int(floatBitsToInt('+m[1]+').'+m[2]+')',index)
        result='('+('C_icb'if register=='icb'else register)+'['+index+']).'+swizzle
        if absolute:result='abs('+result+')'
        return '-('+result+')'if negative else result
    value=re.sub(r'\b([vo])(\d+)',lambda m:'r'+str(100000+(0 if m[1]=='v' else 10000)+int(m[2])),value)
    result=compute_operand(value)
    result=re.sub(r'\br(10\d{4}|11\d{4})\b',lambda m:('v' if int(m[1])<110000 else 'o')+str(int(m[1])%10000),result)
    return result


def integer_bits(value):
    # Integer opcode source negation is two's-complement negation, never float
    # unary minus applied to a typeless lane (imax -r0 is used by owned models).
    negative=value.startswith('-');plain=value[1:]if negative else value
    if plain.startswith('|'):raise ValueError('Unclosed integer absolute modifier '+value)
    result='floatBitsToUint('+operand(plain)+')'
    return '(uvec4(0u)-'+result+')'if negative else result


def assign(destination,value,index):
    if destination=='null':return ''
    if destination=='oDepth':return f'vec4 nativeValue{index}={value};oDepth=nativeValue{index}.x;'
    match=re.fullmatch(r'([ro]\d+|x\d+\[[^]]+\])\.([xyzw]+)',destination)
    if not match:raise ValueError('Untranslated DXBC destination '+destination)
    target=re.sub(r'(r\d+)\.([xyzw])',lambda m:'int(floatBitsToInt('+m[1]+').'+m[2]+')',match[1])
    return f'vec4 nativeValue{index}={value};{target}.{match[2]}=nativeValue{index}.{match[2]};'


def dxbc_signature(assembly):
    # Native signatures can pack TEXCOORD1.xyz and TEXCOORD6.w into one o1.
    # Decompiled HLSL splits the second into p1; it is not another DXBC register.
    output=None;rows=[]
    for line in assembly.splitlines():
        if line.strip()=='// Input signature:':output=False;continue
        if line.strip()=='// Output signature:':output=True;continue
        m=re.fullmatch(r'//\s+(\w+)\s+(\d+)\s+([xyzw]+|N/A)\s+(\d+|N/A)\s+(\w+)\s+(float|uint|sint)\s*(.*)',line)
        if not m or output is None:continue
        semantic,index,mask,register,sysvalue,kind,used=m.groups()
        semantic=semantic+index
        name=('o'if output else'v')+register if register!='N/A'else'oDepth'
        rows.append(dict(name=name,semantic=semantic,mask=mask,register=register,system_value=sysvalue,
            scalar_kind=kind,used_mask=used.strip(),output=output))
    assert rows and any(r['output']for r in rows)
    return rows


def source_canvas_wrapper(body,abi,stage):
    if stage=='Compute':
        group=abi['original_thread_group']
        return '#version 430\nlayout(local_size_x='+str(group[0])+',local_size_y='+str(group[1])+',local_size_z='+str(group[2])+')in;\n'+body+'\nvoid main(){'+abi['function']+'();}\n'
    # Store D3D row0 as GL row0. Preserve original packed signature lane masks;
    # leave undefined/unused register lanes undefined rather than inventing them.
    declarations=[];locals=[];assignments=[];stores=[];parameters=[];seen=set()
    for row in abi['signature']:
        name=row['name'];semantic=row['semantic'];upper=semantic.upper();mask=row['mask']
        if name not in seen:
            locals.append(('float 'if name=='oDepth'else'vec4 ')+name+';');parameters.append(name);seen.add(name)
        if row['output']:
            if stage=='Vertex'and upper.startswith('SV_POSITION'):
                stores.append('gl_Position=vec4('+name+'.x,-'+name+'.y,2.0*'+name+'.z-'+name+'.w,'+name+'.w);')
            elif stage=='Pixel'and upper.startswith('SV_DEPTH'):stores.append('gl_FragDepth='+name+';')
            else:
                location='layout(location='+re.search(r'\d+$',semantic)[0]+') 'if stage=='Pixel'else''
                declarations.append(location+'out vec4 Native_'+semantic+';')
                stores.append('Native_'+semantic+'.'+mask+'='+name+'.'+mask+';')
        else:
            # Signature metadata also lists unused registers (including105
            # dormant SV_isFrontFace rows). Only dcl_input consumers define
            # real shader inputs. Keep the local argument undefined, matching
            # source, rather than inventing an unmatched stage varying.
            if name not in abi['inputs']:continue
            if upper.startswith('SV_VERTEXID'):value='uintBitsToFloat(uvec4(uint(gl_VertexID)))'
            elif upper.startswith('SV_INSTANCEID'):value='uintBitsToFloat(uvec4(uint(gl_InstanceID)))'
            elif upper.startswith('SV_POSITION'):value='gl_FragCoord'
            elif upper.startswith('SV_ISFRONTFACE'):
                value='uintBitsToFloat(uvec4(gl_FrontFacing?0xffffffffu:0u))'
            else:
                identifier=('Attribute_'if stage=='Vertex'else'Native_')+semantic
                source_type={'float':'vec4','uint':'uvec4','sint':'ivec4'}[row['scalar_kind']]
                # Stage interfaces are float raw-register carriers; true integer
                # vertex attributes use integer GL declarations and reinterpret.
                if stage=='Pixel':source_type='vec4'
                declarations.append('in '+source_type+' '+identifier+';')
                value=identifier
                if stage=='Vertex'and row['scalar_kind']!='float':
                    value=('uintBitsToFloat'if row['scalar_kind']=='uint'else'intBitsToFloat')+'('+value+')'
            assignments.append(name+'.'+mask+'=('+value+').'+mask+';')
    extension='#extension GL_ARB_derivative_control : require\n'if abi['coarse_derivatives_require_ARB_derivative_control']else''
    return '#version 430\n'+extension+body+'\n'+'\n'.join(declarations)+'\nvoid main(){'+''.join(locals+assignments)+abi['function']+'('+','.join(parameters)+');'+''.join(stores)+'}\n'


def lower(assembly,stage,hlsl_signature):
    signature=[] if stage=='Compute'else dxbc_signature(assembly)
    prefix=[];code=[];arrays={};resources={};dimensions={};samplers=set();pairs={};loads={};inputs={};outputs={};instructions=[];serial=0
    uavs={};uav_loads={};thread_group=None;immediates=[]
    immediate_match=re.search(r'dcl_immediateConstantBuffer\s*\{((?:\s*\{[^}]+\},?)+)\s*\}',assembly)
    if immediate_match:
        immediates=[re.findall(r'0x[0-9a-fA-F]{8}',row)for row in re.findall(r'\{([^}]+)\}',immediate_match[1])]
        assert immediates and all(len(row)==4 for row in immediates)
        assembly=assembly[:immediate_match.start()]+assembly[immediate_match.end():]
        prefix += ['const uvec4 OriginalImmediateBits['+str(len(immediates))+']=uvec4['+str(len(immediates))+']('+','.join('uvec4('+','.join(x+'u'for x in row)+')'for row in immediates)+');',
            'vec4 C_icb['+str(len(immediates))+'];']
        code.append('for(int nativeImmediateIndex=0;nativeImmediateIndex<'+str(len(immediates))+';nativeImmediateIndex++)C_icb[nativeImmediateIndex]=uintBitsToFloat(OriginalImmediateBits[nativeImmediateIndex]);')
    expected={'Vertex':'vs_5_0','Pixel':'ps_5_0','Compute':'cs_5_0'}[stage]
    assert expected in assembly.splitlines()
    for line in assembly.splitlines():
        line=line.strip()
        if not line or line.startswith('//') or line==expected:continue
        op,_,tail=line.partition(' ')
        if op=='dcl_globalFlags':continue
        if op=='dcl_thread_group':
            assert stage=='Compute';thread_group=[int(x.strip())for x in tail.split(',')];continue
        if op=='dcl_uav_typed_buffer':
            m=re.fullmatch(r'\((float),\1,\1,\1\) (u\d+)',tail)
            if not m:raise ValueError('Unclosed original typed UAV declaration '+line)
            uavs[m[2]]=dict(scalar_kind=m[1],dimension='Buffer',source_binding=int(m[2][1:]));continue
        if op=='dcl_uav_typed_texture3d':
            m=re.fullmatch(r'\((uint|float|sint),\1,\1,\1\) (u\d+)',tail)
            if not m:raise ValueError('Unclosed original typed3D UAV declaration '+line)
            uavs[m[2]]=dict(scalar_kind=m[1],dimension='3D',source_binding=int(m[2][1:]));continue
        if op=='dcl_constantbuffer':
            m=re.fullmatch(r'CB(\d+)\[(\d+)\], (?:immediate|dynamic)Indexed',tail)
            if not m:raise ValueError(line)
            arrays['C_cb'+m[1]]=int(m[2]);continue
        if op=='dcl_sampler':
            m=re.fullmatch(r'(s\d+), mode_default',tail)
            if not m:raise ValueError(line)
            samplers.add(m[1]);continue
        if op in ('dcl_resource_texture2d','dcl_resource_texture3d','dcl_resource_texturecube','dcl_resource_buffer'):
            m=re.fullmatch(r'\((float|uint|sint),\1,\1,\1\) (t\d+)',tail)
            if not m:raise ValueError(line)
            resources[m[2]]=m[1];dimensions[m[2]]={'dcl_resource_texture2d':'2D','dcl_resource_texture3d':'3D','dcl_resource_texturecube':'Cube','dcl_resource_buffer':'Buffer'}[op];continue
        if op=='dcl_input_ps_sgv':
            if stage!='Pixel' or not re.fullmatch(r'constant v\d+\.x, is_front_face',tail):
                raise ValueError('Unclosed pixel system-value declaration '+line)
            m=re.search(r'\b(v\d+)\.x',tail)
            inputs[m[1]]=dict(mask='x',declaration=line,system_value='is_front_face');continue
        if op in ('dcl_input','dcl_input_ps','dcl_input_ps_siv','dcl_input_sgv'):
            thread=re.fullmatch(r'vThreadID\.([xyzw]+)',tail)if stage=='Compute'else None
            if thread:inputs['vThreadID']=dict(mask=thread[1],declaration=line);continue
            m=re.search(r'\b(v\d+)\.([xyzw]+)',tail)
            if not m:raise ValueError(line)
            inputs[m[1]]=dict(mask=m[2],declaration=line);continue
        if op in ('dcl_output','dcl_output_siv'):
            m=re.match(r'(o\d+|oDepth)(?:\.([xyzw]+))?',tail)
            if not m:raise ValueError(line)
            outputs[m[1]]=dict(mask=m[2] or 'x',declaration=line);continue
        if op=='dcl_temps':code.append('vec4 '+','.join(f'r{i}' for i in range(int(tail)))+';');continue
        if op=='dcl_indexableTemp':
            m=re.fullmatch(r'(x\d+)\[(\d+)\], ([1-4])',tail)
            if not m:raise ValueError(line)
            code.append('vec4 '+m[1]+'['+m[2]+'];');continue
        if op.startswith('dcl_'):raise ValueError('Untranslated raster declaration '+line)
        args=split_operands(tail) if tail else [];instructions.append(dict(opcode=op,operands=args,source=line))
        if op=='ret':code.append('return;');continue
        if op=='loop':code.append('for(;;){');continue
        if op=='endloop':code.append('}');continue
        if op=='switch':code.append('switch(floatBitsToUint('+operand(args[0])+').x){');continue
        if op=='case':
            literal=re.fullmatch(r'l\((0x[0-9a-fA-F]{8}|-?[0-9]+)\)',args[0])
            if not literal:raise ValueError('Original switch case must be a literal integer')
            raw=int(literal[1],16 if literal[1].startswith('0x')else 10)&0xffffffff
            code.append('case '+str(raw)+'u:');continue
        if op=='default':code.append('default:');continue
        if op=='endswitch':code.append('}');continue
        if op=='break':code.append('break;');continue
        if op=='breakc_nz':code.append('if(floatBitsToUint('+operand(args[0])+').x!=0u)break;');continue
        if op in ('if_nz','if_z'):
            code.append('if(floatBitsToUint('+operand(args[0])+').x'+('!=' if op=='if_nz' else '==')+'0u){');continue
        if op=='else':code.append('}else{');continue
        if op=='endif':code.append('}');continue
        if op=='store_uav_typed':
            tag,mask=args[0].split('.')
            if mask!='xyzw' or tag not in uavs:raise ValueError('Unclosed original UAV store '+line)
            if uavs[tag]['dimension']=='Buffer':
                code.append('uint nativeUavAddress'+str(serial)+'=('+integer_bits(args[1])+').x;')
                code.append('if(nativeUavAddress'+str(serial)+'<uint(nativeU_'+tag+'.length()))nativeU_'+tag+'[nativeUavAddress'+str(serial)+']='+operand(args[2])+';')
            else:
                address='nativeUavAddress'+str(serial);code.append('uvec3 '+address+'=('+integer_bits(args[1])+').xyz;')
                value=operand(args[2]);kind=uavs[tag]['scalar_kind']
                if kind!='float':value=('floatBitsToUint'if kind=='uint'else'floatBitsToInt')+'('+value+')'
                code.append('if(all(lessThan('+address+',uvec3(imageSize(OriginalUav_'+tag+')))))imageStore(OriginalUav_'+tag+',ivec3('+address+'),'+value+');')
            serial+=1;continue
        if op=='atomic_iadd':
            tag=args[0];assert uavs[tag]['dimension']=='3D'and uavs[tag]['scalar_kind']=='uint'
            address='nativeAtomicAddress'+str(serial);code.append('uvec3 '+address+'=('+integer_bits(args[1])+').xyz;')
            code.append('if(all(lessThan('+address+',uvec3(imageSize(OriginalUav_'+tag+')))))imageAtomicAdd(OriginalUav_'+tag+',ivec3('+address+'),('+integer_bits(args[2])+').x);');serial+=1;continue
        if op in ('discard_z','discard_nz'):
            test='==0u' if op=='discard_z' else '!=0u'
            code.append('if(floatBitsToUint('+operand(args[0])+').x'+test+')discard;');continue
        if op=='sincos':
            angle='nativeAngle'+str(serial);code.append('vec4 '+angle+'='+operand(args[2])+';')
            code.append(assign(args[0],'sin('+angle+')',serial));serial+=1
            code.append(assign(args[1],'cos('+angle+')',serial));serial+=1;continue
        if op=='udiv':
            left,right=integer_bits(args[2]),integer_bits(args[3])
            # DXBC writes quotient and remainder simultaneously. Either output
            # may alias either source register (D40D's tile address does so).
            # Snapshot both operands before emitting either masked assignment.
            dividend,divisor='nativeDividend'+str(serial),'nativeDivisor'+str(serial)
            code.append('uvec4 '+dividend+'='+left+','+divisor+'='+right+';')
            left,right=dividend,divisor
            code.append(assign(args[0],'uintBitsToFloat(sourceUdiv('+left+','+right+'))',serial));serial+=1
            code.append(assign(args[1],'uintBitsToFloat(sourceUrem('+left+','+right+'))',serial));serial+=1;continue
        if op=='imul':
            left,right=integer_bits(args[2]),integer_bits(args[3])
            if args[0]!='null':
                code.append('ivec4 nativeHigh'+str(serial)+',nativeLow'+str(serial)+';imulExtended(ivec4('+left+'),ivec4('+right+'),nativeHigh'+str(serial)+',nativeLow'+str(serial)+');')
                code.append(assign(args[0],'intBitsToFloat(nativeHigh'+str(serial)+')',serial));serial+=1
                code.append(assign(args[1],'intBitsToFloat(nativeLow'+str(serial-1)+')',serial));serial+=1
            else:code.append(assign(args[1],'uintBitsToFloat('+left+'*'+right+')',serial));serial+=1
            continue
        if op.startswith('ld_uav_typed_indexable(texture3d)'):
            tag,swizzle=args[2].split('.');kind=uavs[tag]['scalar_kind']
            if uavs[tag]['dimension']!='3D' or kind not in ('uint','sint'):
                raise ValueError('Original typed UAV load needs its pinned image format '+line)
            uav_loads[tag]=dict(type=kind,dimension='3D')
            value='sourceLoadUav_'+tag+'('+integer_bits(args[1])+').'+swizzle
            value=('uintBitsToFloat'if kind=='uint'else'intBitsToFloat')+'('+value+')'
        elif op.startswith('sample_indexable(')or op.startswith('sample_l_indexable('):
            tag,swizzle=args[2].split('.');sampler=args[3]
            if resources[tag]!='float' or sampler not in samplers:raise ValueError(line)
            dimension=dimensions[tag];assert dimension in ('2D','3D','Cube')
            name='C_'+tag+'_'+sampler;pairs[name]=dict(texture=tag,sampler=sampler,type='float',dimension=dimension)
            coord='('+operand(args[1])+').'+('xy'if dimension=='2D'else'xyz')
            value=('textureLod('+name+','+coord+',('+operand(args[4])+').x)'if op.startswith('sample_l_')else'texture('+name+','+coord+')')+'.'+swizzle
        elif op=='lod':
            tag=args[2].split('.')[0];sampler=args[3];dimension=dimensions[tag]
            if dimension!='Cube' or resources[tag]!='float' or sampler not in samplers:raise ValueError('Unclosed original LOD query '+line)
            name='C_'+tag+'_'+sampler;pairs[name]=dict(texture=tag,sampler=sampler,type='float',dimension=dimension)
            if args[2]!=tag+'.x':raise ValueError('Original LOD result swizzle needs its actual mapping '+line)
            value='vec4(textureQueryLod('+name+',('+operand(args[1])+').xyz).x)'
        elif op.startswith('gather4_indexable(texture2d)'):
            tag,swizzle=args[2].split('.');sampler,component=args[3].split('.')
            assert resources[tag]=='float'and dimensions[tag]=='2D'and sampler in samplers
            name='C_'+tag+'_'+sampler;pairs[name]=dict(texture=tag,sampler=sampler,type='float',dimension='2D')
            value='textureGather('+name+',('+operand(args[1])+').xy,'+str('xyzw'.index(component))+').'+swizzle
        elif op=='resinfo_indexable(texture2d)(float,float,float,float)':
            # C36A7B PS reads only the dimensions of its actually bound t4
            # view at mip0, then performs an integer texel load. Microsoft
            # resinfo returns float width/height here, not their reciprocals:
            # https://learn.microsoft.com/en-us/windows/win32/direct3dhlsl/resinfo--sm4---asm-
            # Do not invent mip-count/OOB/array semantics for other shaders.
            match=re.fullmatch(r't\d+\.([xyzw]{4})',args[2])if len(args)==3 else None
            destination=re.fullmatch(r'[ro]\d+\.([xyzw]+)',args[0])if len(args)==3 else None
            if not match or not destination or args[1]!='l(0x00000000)' or any(match[1]['xyzw'.index(lane)] not in 'xy' for lane in destination[1]):
                raise ValueError('Unclosed original resource-dimension query '+line)
            tag,swizzle=args[2].split('.')
            if resources[tag]!='float' or dimensions[tag]!='2D':raise ValueError('Actual float Texture2D view required '+line)
            loads[tag]=dict(type='float',dimension='2D')
            value='vec4(vec2(textureSize(C_'+tag+'_load,0)),0.0,0.0).'+swizzle
        elif op.startswith('ld_indexable(texture2d)')or op.startswith('ld_indexable(texture3d)')or op.startswith('ld_indexable(buffer)'):
            tag,swizzle=args[2].split('.');kind=resources[tag];name='C_'+tag+'_load';loads[tag]=dict(type=kind,dimension=dimensions[tag])
            value='sourceLoad_'+tag+'(floatBitsToUint('+operand(args[1])+')).'+swizzle
            if kind!='float':value=('uintBitsToFloat' if kind=='uint' else 'intBitsToFloat')+'('+value+')'
        else:
            saturated=op.endswith('_sat');operation=op[:-4] if saturated else op
            values=[operand(x) for x in args[1:]]
            integer_operation=operation in ('and','or','xor','iadd','ineg','ishl','ushr','ishr','imad','imax','umin','bfi','utof','itof','ine','ieq','ige','ilt','ult','uge')
            unsigned=[integer_bits(x)for x in args[1:]]if integer_operation else['floatBitsToUint('+x+')'for x in values]
            signed=['floatBitsToInt(uintBitsToFloat('+x+'))'for x in unsigned]
            value=None
            if operation=='mov':value=values[0]
            elif operation in ('add','mul','div'):value='('+values[0]+')'+{'add':'+','mul':'*','div':'/'}[operation]+'('+values[1]+')'
            elif operation=='mad':value='fma('+','.join(values)+')'
            elif operation in ('min','max'):value=('sourceMin' if operation=='min' else 'sourceMax')+'('+','.join(values)+')'
            elif operation in ('sqrt','rsq','frc','log','exp','round_ni','round_pi','round_ne','round_z'):value={'sqrt':'sqrt','rsq':'inversesqrt','frc':'fract','log':'log2','exp':'exp2','round_ni':'floor','round_pi':'ceil','round_ne':'roundEven','round_z':'trunc'}[operation]+'('+values[0]+')'
            elif operation in ('deriv_rtx_coarse','deriv_rty_coarse'):value=('dFdxCoarse'if operation=='deriv_rtx_coarse'else'dFdyCoarse')+'('+values[0]+')'
            elif operation in ('dp2','dp3','dp4'):
                mask='xyzw'[:int(operation[-1])];value='vec4(dot(('+values[0]+').'+mask+',('+values[1]+').'+mask+'))'
            elif operation=='ftoi':value='intBitsToFloat(sourceFtoi('+values[0]+'))'
            elif operation=='ftou':value='uintBitsToFloat(sourceFtou('+values[0]+'))'
            elif operation=='utof':value='vec4('+unsigned[0]+')'
            elif operation=='itof':value='vec4('+signed[0]+')'
            elif operation=='ineg':value='uintBitsToFloat(uvec4(0u)-'+unsigned[0]+')'
            elif operation in ('and','or','xor','iadd'):
                value='uintBitsToFloat(('+unsigned[0]+')'+{'and':'&','or':'|','xor':'^','iadd':'+'}[operation]+'('+unsigned[1]+'))'
            elif operation in ('ishl','ushr'):value='uintBitsToFloat(('+unsigned[0]+')'+('<<'if operation=='ishl'else'>>')+'('+unsigned[1]+'&uvec4(31u)))'
            elif operation=='ishr':value='intBitsToFloat(('+signed[0]+')>>('+unsigned[1]+'&uvec4(31u)))'
            elif operation=='imad':value='uintBitsToFloat('+unsigned[0]+'*'+unsigned[1]+'+'+unsigned[2]+')'
            elif operation=='imax':value='intBitsToFloat(max('+','.join(signed)+'))'
            elif operation=='umin':value='uintBitsToFloat(min('+','.join(unsigned)+'))'
            elif operation=='bfi':value='uintBitsToFloat(sourceBfi('+','.join(unsigned)+'))'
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
    for tag,row in uavs.items():
        if row['dimension']=='Buffer':prefix.append(f'layout(std430,binding={row["source_binding"]})writeonly buffer OriginalUav_{tag}{{vec4 nativeU_{tag}[];}};')
        elif row['scalar_kind']=='float':prefix.append(f'layout(binding={row["source_binding"]})writeonly uniform image3D OriginalUav_{tag};')
        else:
            kind=row['scalar_kind'];prefix.append(f'layout({"r32ui"if kind=="uint"else"r32i"},binding={row["source_binding"]})uniform {"u"if kind=="uint"else"i"}image3D OriginalUav_{tag};')
    for tag,row in uav_loads.items():
        typ='uvec4'if row['type']=='uint'else'ivec4'
        prefix.append(f'uniform {typ} C_{tag}_outOfBounds;')
        prefix.append(f'{typ} sourceLoadUav_{tag}(uvec4 address){{if(any(greaterThanEqual(address.xyz,uvec3(imageSize(OriginalUav_{tag})))))return C_{tag}_outOfBounds;return imageLoad(OriginalUav_{tag},ivec3(address.xyz));}}')
    prefix += ['uniform sampler'+r['dimension']+' '+name+';' for name,r in pairs.items()]
    for tag,load in loads.items():
        kind,dimension=load['type'],load['dimension']
        typ={'float':'vec4','uint':'uvec4','sint':'ivec4'}[kind];sampler={'float':'sampler','uint':'usampler','sint':'isampler'}[kind]+dimension
        if dimension=='Buffer':
            prefix.append(f'uniform {sampler} C_{tag}_load;uniform {typ} C_{tag}_outOfBounds;')
            prefix.append(f'{typ} sourceLoad_{tag}(uvec4 address){{if(address.x>=uint(textureSize(C_{tag}_load)))return C_{tag}_outOfBounds;return texelFetch(C_{tag}_load,int(address.x));}}')
            continue
        prefix.append(f'uniform {sampler} C_{tag}_load;uniform int C_{tag}_mipCount;uniform {typ} C_{tag}_outOfBounds;')
        lanes='xyz'if dimension=='3D'else'xy';integer_vector='ivec3'if dimension=='3D'else'ivec2';unsigned_vector='uvec3'if dimension=='3D'else'uvec2'
        prefix.append(f'{typ} sourceLoad_{tag}(uvec4 address){{if(address.w>=uint(C_{tag}_mipCount))return C_{tag}_outOfBounds;'
            f'{integer_vector} extent=textureSize(C_{tag}_load,int(address.w));if(any(greaterThanEqual(address.{lanes},{unsigned_vector}(extent))))return C_{tag}_outOfBounds;'
            f'return texelFetch(C_{tag}_load,{integer_vector}(address.{lanes}),int(address.w));}}')
    declarations=[];seen=set()
    for row in signature:
        assert row['name'] in (outputs if row['output'] else inputs) or not row['output']
        if row['name']in seen:continue
        seen.add(row['name'])
        declarations.append(('out ' if row['output'] else '')+('float' if row['name']=='oDepth' else 'vec4')+' '+row['name'])
    function='d2Source'+stage
    body='\n'.join(prefix)+'\n'+HELPERS+'\nvoid '+function+'('+','.join(declarations)+'){\n'+'\n'.join(code)+'\n}\n'
    return body,dict(signature=signature,function=function,cbuffers=arrays,
        resources=resources,resource_dimensions=dimensions,texture_sampler_pairs=pairs,loads=loads,inputs=inputs,outputs=outputs,
        original_typed_UAVs=uavs,original_typed_UAV_loads=uav_loads,original_thread_group=thread_group,original_immediate_constant_bits=immediates,original_UAV_out_of_range_store_discarded=True,
        original_instructions=instructions,original_register_bits_retained=True,
        original_ushort_stencil_view_swizzle_requires_binding=True,
        original_mip_counts_and_missing_format_components_require_binding=True,
        coarse_derivatives_require_ARB_derivative_control=any(i['opcode'].startswith('deriv_')for i in instructions),
        HLSL_arithmetic_used=False,compiled=False,executed=False)

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True)
    p.add_argument('--source-port',type=Path,default=FULL/'full_raster_port_run5/receipt.json');a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh source DXBC lowering required')
    a.out.mkdir(parents=True);port=a.source_port;source=base.read(port)
    rows=[];allops=Counter();errors=Counter()
    for material in source['materials']:
        for stage,record in material['stages'].items():
            tag=material['material'];dxbc=record['source_dxbc']['original'];hlsl=record['source_hlsl']['original']
            assert base.ref(dxbc['path'])['sha256']==dxbc['sha256']
            assembly=compute.disassemble(base.raw(dxbc['path']))
            asm=a.out/'original_disassembly'/f'{tag}_{stage}.asm';geometry.write_bytes(asm,assembly.encode())
            instructions=[]
            for line in assembly.splitlines():
                text=line.strip()
                if not text or text.startswith('//')or text in ('vs_5_0','ps_5_0'):continue
                op,_,tail=text.partition(' ');allops[op]+=1
                instructions.append(dict(opcode=op,tail=tail,source=text))
            row=dict(material=tag,stage=stage,source_DXBC=dxbc,source_HLSL_interface=hlsl,
                original_disassembly=base.ref(asm),instruction_inventory=instructions,
                source_material_contract=material,converted=False)
            try:
                body,abi=lower(assembly,stage,base.raw(hlsl['path']).decode())
                target=a.out/'source_shaders'/f'{tag}_{stage}.glsl';geometry.write_bytes(target,body.encode())
                wrapper=a.out/'source_shaders'/f'{tag}_{stage}_source_canvas_unadmitted.glsl'
                canvas=source_canvas_wrapper(body,abi,stage)
                geometry.write_bytes(wrapper,canvas.encode())
                row.update(converted=True,translated_body=base.ref(target),source_canvas_wrapper=base.ref(wrapper),ABI=abi)
            except Exception as error:
                message=f'{type(error).__name__}: {error}';row['error']=message;errors[message]+=1
            rows.append(row)
    report=dict(schema=1,item=2216698406,tool=base.ref(__file__),shared_lowerer=base.ref(shared.__file__),
        source_port=base.ref(port),stage_count=len(rows),converted_stages=sum(r['converted']for r in rows),
        opcode_inventory=dict(sorted(allops.items())),untranslated_errors=dict(errors),rows=rows,
        source_DXBC_bodies_preserved=True,HLSL_arithmetic_used=False,
        complete_skill=False,whole_skill_test_allowed=False,source_only=True,registered=False,
        runtime_admitted=False,shader_compiled=False,VM_run=False,GL_run=False,MC_run=False)
    base.save(a.out/'report.json',report)
    print(dict(stages=len(rows),converted=report['converted_stages'],ops=report['opcode_inventory'],errors=report['untranslated_errors']))

if __name__=='__main__':main()
