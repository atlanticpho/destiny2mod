"""Compile decoded current Solar CPU particle expressions to explicit-input GLSL.

This is the CPU expression VM, not the particle GPU birth/update/prepare program.
No emitted vertex attribute ABI, lifetime descriptor or host-channel meaning is
inferred. Optional private decoder modules add only independently evidenced
instructions. Source input banks/transforms must be initialized by the caller;
no missing bank is silently zeroed. Prior successful syntax compilation is reused
only for identical source bytes and byte-identical generated GLSL.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import hashlib
import importlib.util
import json
import os
import shutil
import struct
import sys
import traceback

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
SOURCE=EV/'solar_source_layers_run1'
FIELDS=((0,1,2,3),(0,1,2),(0,1),(2,3),(0,),(1,),(2,),(3,))


def wp(p):
    s=str(_project_path(Path(p)).resolve())
    return '\\\\?\\'+s if os.name=='nt' and not s.startswith('\\\\?\\') else s


def read(p):
    with open(wp(p),encoding='utf-8-sig') as f:return json.load(f)


def ref(p):
    with open(wp(p),'rb') as f:b=f.read()
    return dict(path=str(_project_path(Path(p)).resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())


def save(p,v):
    p.parent.mkdir(parents=True,exist_ok=True)
    with open(wp(p),'w',encoding='utf8',newline='\n') as f:f.write(json.dumps(v,ensure_ascii=False,indent=2,allow_nan=False)+'\n')


def text(p,v):
    p.parent.mkdir(parents=True,exist_ok=True)
    with open(wp(p),'w',encoding='utf8',newline='\n') as f:f.write(v)


def number(x):
    v=struct.unpack('<f',struct.pack('<f',x))[0]
    return repr(v) if '.' in repr(v) or 'e' in repr(v) else repr(v)+'.0'


def vector(v):return 'vec4('+','.join(number(x) for x in v)+')'


HELPERS='''struct NativeTransform {vec4 position;vec4 quaternion;};
float nativeFloorScalar(float x){
 if((floatBitsToUint(x)&0x7fffffffu)>=0x4b000000u)return x;
 float truncated=float(int(x));return truncated-(x<truncated?1.0:0.0);
}
vec4 nativeFraction(vec4 x){return x-vec4(nativeFloorScalar(x.x),nativeFloorScalar(x.y),nativeFloorScalar(x.z),nativeFloorScalar(x.w));}
vec4 nativeGuardedDivide(vec4 a,vec4 b){
 vec4 r;
 for(int i=0;i<4;i++){
  float opposite=0.0-b[i];float magnitude=opposite>b[i]?opposite:b[i];
  float selected=a[i]<0.0?-1.0:a[i];if(0.0<a[i])selected=1.0;
  r[i]=uintBitsToFloat(0x1fec1e4au)<magnitude?a[i]/b[i]:selected*uintBitsToFloat(0x7f800000u);
 }
 return r;
}
vec4 nativeRandom(inout uint seed){seed=1664525u*seed+1013904223u;return vec4(float(seed>>16u)*0.000015259021893143654);}
vec4 nativeSpline4(vec4 c0,vec4 c1,vec4 c2,vec4 c3,vec4 thresholds,vec4 x){
 bvec4 passed=greaterThanEqual(x,thresholds);
 bvec4 selected=bvec4(passed.x!=passed.y,passed.y!=passed.z,passed.z!=passed.w,passed.w);
 vec4 polynomial=(c0*x+c1)*(x*x)+(c2*x+c3);
 uvec4 bits=floatBitsToUint(polynomial);
 bits=uvec4(selected.x?bits.x:0u,selected.y?bits.y:0u,selected.z?bits.z:0u,selected.w?bits.w:0u);
 return vec4(uintBitsToFloat(bits.x^bits.y^bits.z^bits.w));
}
vec4 nativeSpline8(vec4 c[10],vec4 x){
 if(x.x>=c[9].x)return nativeSpline4(c[4],c[5],c[6],c[7],c[9],x);
 return nativeSpline4(c[0],c[1],c[2],c[3],c[8],x);
}
vec4 nativeJitter(vec4 value){
 vec4 rotations=value.x*vec4(4.670000076293945,2.990000009536743,1.0800000429153442,1.350000023841858)+vec4(0.5199999809265137,0.3700000047683716,0.1599999964237213,0.7900000214576721);
 vec4 a=rotations-roundEven(rotations);
 vec4 products=(abs(a)*vec4(-16.0)+vec4(8.0))*(a*vec4(0.25));
 float v=(products.x+products.z)+(products.y+products.w)+0.5;
 return vec4((-2.0*v+3.0)*(v*v));
}
NativeTransform nativeOffset(NativeTransform t,vec4 offset){
 vec4 q=t.quaternion;vec3 v=offset.xyz;
 vec3 rotated=2.0*(dot(q.xyz,v)*q.xyz+(q.w*q.w-0.5)*v+q.w*cross(q.xyz,v));
 t.position.xyz+=rotated;return t;
}
float nativePairSum(vec4 v){return (v.x+v.z)+(v.y+v.w);}
vec4 nativeRotations(vec4 value,bool sincosMode){
 vec4 x=sincosMode?value.xxyy+vec4(0.0,0.25,0.0,0.25):value+vec4(0.25);
 x-=roundEven(x);vec4 v=(abs(x)*vec4(-16.0)+vec4(8.0))*x;
 return (abs(v)*vec4(0.225)+vec4(0.775))*v;
}
vec4 nativeWander(vec4 value){
 vec4 a=value.x*vec4(4.079999923706055,1.0199999809265137,0.5586591958999634,0.310237854719162)+vec4(0.9200000166893005,0.33000001311302185,0.25999999046325684,0.5400000214576721);
 vec4 b=value.x*vec4(1.8300000429153442,3.0899999141693115,0.38999998569488525,0.8700000047683716)+vec4(0.11999999731779099,0.3700000047683716,0.1599999964237213,0.7900000214576721);
 a-=roundEven(a);b-=roundEven(b);
 a=(abs(a)*vec4(-16.0)+vec4(8.0))*a;
 b=(abs(b)*vec4(-16.0)+vec4(8.0))*b;
 vec4 v=(b*vec4(0.019999999552965164,0.019999999552965164,0.2800000011920929,0.2800000011920929))*a;
 return vec4(nativePairSum(v)+0.5);
}
vec4 nativeIndexedRandom(vec4 value){
 float x=floor(value.x);vec4 products=x*vec4(0.958312451839447,1.2586991786956787,8.789122581481934,66.22077941894531);
 float v=fract(nativePairSum(products));v=v*v*251.0;return vec4(fract(v));
}
vec4 nativeGradient4(vec4 c[6],vec4 x){
 vec4 offsets=x-c[5];vec4 span=vec4(c[5].yzw,1.0)-c[5];vec4 weights;
 for(int i=0;i<4;i++)weights[i]=clamp(abs(span[i])>0.0001?offsets[i]/span[i]:(offsets[i]>=0.0?1.0:0.0),0.0,1.0);
 return c[0]+vec4(nativePairSum(c[1]*weights),nativePairSum(c[2]*weights),nativePairSum(c[3]*weights),nativePairSum(c[4]*weights));
}
vec4 nativeGradient8(vec4 c[11],vec4 x){
 vec4 result=c[0];
 for(int part=0;part<2;part++){
  vec4 thresholds=c[9+part];vec4 span=vec4(thresholds.yzw,1.0)-thresholds;vec4 offsets=x-thresholds;vec4 weights;
  for(int i=0;i<4;i++)weights[i]=clamp(span[i]!=0.0?offsets[i]/span[i]:(x[i]>=thresholds[i]?1.0:0.0),0.0,1.0);
  int base=1+part*4;result+=vec4(nativePairSum(c[base]*weights),nativePairSum(c[base+1]*weights),nativePairSum(c[base+2]*weights),nativePairSum(c[base+3]*weights));
 }
 return result;
}
'''


EXTENDED_OPS={'merge31','normalize_xyz','length4','world_offset_transform',
              'rotate_vector_axis_angle','rotate_transform_in_reference_axes',
              'rotate_transform_about_reference'}
# Appended only if the program uses new instructions, so all previously emitted
# programs without these instructions preserve their exact GLSL bytes.
EXTENDED_HELPERS='''
// 245048 particle dispatch C2EA0C; private seven-opcode evidence.
// Finite mathematical correspondence; native rsqrt/CRT bit identity unclaimed.
vec4 nativeNormalizeXYZ(vec4 v){
 float n=(v.x*v.x+v.y*v.y)+v.z*v.z;
 return n==0.0?vec4(0.0):v*inversesqrt(n);
}
vec4 nativeLength4(vec4 v){
 vec4 s=v*v;float n=(s.x+s.z)+(s.y+s.w);
 return vec4(sqrt(n));
}
vec4 nativeAxisAngleTurns(vec4 axis,vec4 turns){
 vec3 a=nativeNormalizeXYZ(axis).xyz;
 float radians=turns.x*6.2831854820251465;
 float halfAngle=radians*0.5;
 return vec4(a*sin(halfAngle),cos(halfAngle));
}
vec4 nativeQuaternionProduct(vec4 a,vec4 b){
 return vec4(a.w*b.xyz+b.w*a.xyz+cross(a.xyz,b.xyz),
             a.w*b.w-((a.x*b.x+a.y*b.y)+a.z*b.z));
}
vec3 nativeRotateXYZ(vec4 q,vec3 v){
 float d=(q.x*v.x+q.y*v.y)+q.z*v.z;
 return 2.0*(d*q.xyz+(q.w*q.w-0.5)*v+q.w*cross(q.xyz,v));
}
NativeTransform nativeWorldOffset(NativeTransform frame,vec4 offset){
 frame.position.xyz+=offset.xyz;return frame;
}
vec4 nativeRotateVectorAxisAngle(vec4 vector,vec4 axisAngle){
 vec4 q=nativeAxisAngleTurns(axisAngle,vec4(axisAngle.w));
 return vec4(nativeRotateXYZ(q,vector.xyz),0.0);
}
NativeTransform nativeReferenceRotation(NativeTransform frame,NativeTransform reference,vec4 axis,vec4 turns,bool movePosition){
 vec4 delta=nativeAxisAngleTurns(axis,turns);
 vec4 q0=reference.quaternion;
 vec4 inverseQ=q0*vec4(1.0,1.0,1.0,-1.0);
 frame.quaternion=nativeQuaternionProduct(q0,nativeQuaternionProduct(delta,nativeQuaternionProduct(inverseQ,frame.quaternion)));
 if(movePosition){
  // Original 5A divides only inverse translation by reference scale.
  // Do not replace it with a conventional affine/rigid inverse.
  vec3 local=nativeRotateXYZ(inverseQ,frame.position.xyz)-nativeRotateXYZ(inverseQ,reference.position.xyz)/reference.position.w;
  frame.position=vec4(nativeRotateXYZ(q0,nativeRotateXYZ(delta,local))+reference.position.xyz,1.0);
 }
 return frame;
}
'''


class Compiler:
    def __init__(self,program,tag):
        self.program=program;self.tag=tag;self.lines=[];self.n=0;self.constants=[];self.inputs=[]
        self.present=set((6,i) for i in range(len(program['defaults'])))
        self.transforms=set()

    def emit(self,node):
        op=node['op']
        typ='vec4'
        if op=='constant':expr=vector(node['value'])
        elif op=='read':
            bank,reg,field=node['address'];lanes=FIELDS[field];idx=bank*64+reg
            if (bank,reg) not in self.present:self.inputs.append(dict(kind='bank',bank=bank,register=reg,field=field))
            if field==0:expr='banks['+str(idx)+']'
            elif field>=4:expr='vec4(banks['+str(idx)+'].'+'xyzw'[lanes[0]]+')'
            else:expr='banks['+str(idx)+'].'+{1:'xyzz',2:'xyxy',3:'zwzw'}[field]
        elif op=='random':expr='nativeRandom(seed)'
        elif op=='host_scalar':
            self.inputs.append(dict(kind='host_scalar',index=node['index']))
            expr='vec4(hostScalars['+str(node['index'])+'])'
        elif op=='scene_vector':
            indices=sorted({n['index'] for n in terms(self.program) if n['op']=='scene_vector'})
            packed=indices.index(node['index'])
            self.inputs.append(dict(kind='scene_vector',index=node['index'],packed_index=packed,
                contract='Resolved original C2D743 lookup; missing result is an error, not zero'))
            expr='resolvedSceneVectors['+str(packed)+']'
        elif op=='channel':
            keys=sorted({n['key'] for n in terms(self.program) if n['op']=='channel'})
            self.inputs.append(dict(kind='channel',key=node['key'],index=keys.index(node['key'])))
            expr='vec4(channels['+str(keys.index(node['key']))+'])'
        elif op=='read_transform':
            arg=self.emit(node['arg']);expr='transforms[int('+arg+'.x)]';typ='NativeTransform'
            self.inputs.append(dict(kind='transform',dynamic_index_expression=node['arg']))
        elif op in ('offset_transform','world_offset_transform','rotate_transform_in_reference_axes','rotate_transform_about_reference'):
            a=[self.emit(x) for x in node['args']];typ='NativeTransform'
            if op in ('offset_transform','world_offset_transform'):
                expr={'offset_transform':'nativeOffset','world_offset_transform':'nativeWorldOffset'}[op]+'('+','.join(a)+')'
            else:expr='nativeReferenceRotation('+','.join(a)+','+('true' if op=='rotate_transform_about_reference' else 'false')+')'
        elif 'args' in node:
            a=[self.emit(x) for x in node['args']]
            # CPU C2B494 uses x*x and two partial sums. CPU C2B6F4's
            # stack convention is base,target,weight (different from TFX AST).
            if op=='cubic':expr='('+a[1]+'.x*'+a[0]+'+vec4('+a[1]+'.y))*('+a[0]+'*'+a[0]+')+('+a[1]+'.z*'+a[0]+'+vec4('+a[1]+'.w))'
            elif op=='lerp':expr=a[0]+'+('+a[1]+'-'+a[0]+')*'+a[2]
            elif op=='mad':expr=a[0]+'*'+a[1]+'+'+a[2]
            elif op=='merge13':expr='vec4('+a[0]+'.x,'+a[1]+'.xyz)'
            elif op=='merge22':expr='vec4('+a[0]+'.xy,'+a[1]+'.xy)'
            elif op=='merge31':expr='vec4('+a[0]+'.xyz,'+a[1]+'.x)'
            elif op=='rotate_vector_axis_angle':expr='nativeRotateVectorAxisAngle('+','.join(a)+')'
            elif op=='spline8_chain':
                c='Spline'+str(len(self.constants));self.constants.append('const vec4 '+c+'[10]=vec4[10]('+','.join(vector(v) for v in node['constants'])+');')
                expr='('+a[1]+'.x>='+c+'[8].x?nativeSpline8('+c+','+a[1]+'):'+a[0]+')'
            elif op=='divide':expr='nativeGuardedDivide('+a[0]+','+a[1]+')'
            elif op in ['add','subtract','multiply']:expr=a[0]+{'add':'+','subtract':'-','multiply':'*'}[op]+a[1]
            elif op in ['min','max']:expr=op+'('+a[0]+','+a[1]+')'
            elif op=='dot':expr='vec4(nativePairSum('+a[0]+'*'+a[1]+'))'
            else:raise ValueError('Unsupported multi expression '+op)
        else:
            a=self.emit(node['arg'])
            if op=='swizzle':expr=a+'.'+''.join('xyzw'[x] for x in node['components'])
            elif op=='saturate':expr='clamp('+a+',vec4(0.0),vec4(1.0))'
            elif op=='fraction':expr='nativeFraction('+a+')'
            elif op=='splat_x':expr='vec4('+a+'.x)'
            elif op=='jitter':expr='nativeJitter('+a+')'
            elif op=='negate':expr='-'+a
            elif op=='normalize_xyz':expr='nativeNormalizeXYZ('+a+')'
            elif op=='length4':expr='nativeLength4('+a+')'
            elif op=='wander':expr='nativeWander('+a+')'
            elif op=='indexed_random':expr='nativeIndexedRandom('+a+')'
            elif op in ['cos_rotations','sincos_rotations']:expr='nativeRotations('+a+','+('true' if op=='sincos_rotations' else 'false')+')'
            elif op=='lerp_const':expr=vector(node['constants'][0])+'+'+a+'*('+vector(node['constants'][1])+'-'+vector(node['constants'][0])+')'
            elif op in ['spline4','spline8','gradient4','gradient8']:
                c=node['constants']
                if op=='spline4':expr='nativeSpline4('+','.join(vector(v) for v in c)+','+a+')'
                elif op=='spline8':
                    name='Spline'+str(len(self.constants));self.constants.append('const vec4 '+name+'[10]=vec4[10]('+','.join(vector(v) for v in c)+');')
                    expr='nativeSpline8('+name+','+a+')'
                else:
                    name='Gradient'+str(len(self.constants));size=len(c)
                    self.constants.append('const vec4 '+name+'['+str(size)+']=vec4['+str(size)+']('+','.join(vector(v) for v in c)+');')
                    expr='native'+op[0].upper()+op[1:]+'('+name+','+a+')'
            else:raise ValueError('Unsupported unary expression '+op)
        n='term'+str(self.n);self.n+=1
        self.lines.append(typ+' '+n+'='+expr+';')
        return n

    def compile(self):
        outputs=[];stage_records=[]
        channel_keys=sorted({n['key'] for n in terms(self.program) if n['op']=='channel'})
        scene_indices=sorted({n['index'] for n in terms(self.program) if n['op']=='scene_vector'})
        for index,stage in enumerate(self.program['stages']):
            self.lines=[];self.n=0;self.constants=[];self.inputs=[]
            writes=[]
            for row in stage:
                value=self.emit(row['expression'])
                if 'target_transform' in row:
                    self.lines.append('transforms['+str(row['target_transform'])+']='+value+';')
                    self.transforms.add(row['target_transform'])
                    writes.append(dict(transform=row['target_transform']))
                else:
                    bank,reg,field=row['target'];lanes=FIELDS[field];idx=bank*64+reg
                    if field==0:self.lines.append('banks['+str(idx)+']='+value+';')
                    else:self.lines.append('banks['+str(idx)+'].'+''.join('xyzw'[i] for i in lanes)+'='+value+'.'+'xyzw'[:len(lanes)]+';')
                    self.present.add((bank,reg));writes.append(dict(bank=bank,register=reg,field=field))
            inputs=[];seen=set()
            for v in self.inputs:
                k=json.dumps(v,sort_keys=True)
                if k not in seen:inputs.append(v);seen.add(k)
            stage_records.append(dict(index=index,writes=writes,external_inputs=inputs))
            scene_argument=',vec4 resolvedSceneVectors['+str(len(scene_indices))+']' if scene_indices else ''
            outputs.append('void nativeStage'+str(index)+'(inout vec4 banks[448],inout uint seed,float hostScalars[32],float channels['+str(max(1,len(channel_keys)))+'],inout NativeTransform transforms[64]'+scene_argument+'){\n'+'\n'.join(self.constants+self.lines)+'\n}')
        init='void nativeInitializeDefaults(inout vec4 banks[448]){\n'+'\n'.join('banks['+str(6*64+i)+']='+vector(v)+';' for i,v in enumerate(self.program['defaults']))+'\n}'
        extensions=sorted({n['op'] for n in terms(self.program)} & EXTENDED_OPS)
        helpers=HELPERS+(EXTENDED_HELPERS if extensions else '')
        code='// CPU VM expressions only; no GPU particle attribute ABI or implicit external input.\n'+helpers+'\n'+init+'\n'+'\n'.join(outputs)+'\n'
        abi=dict(bank_layout='flat bank*64+register, 7 banks x 64 vec4',channel_keys=channel_keys,source_defaults_only=6,stages=stage_records,
             random='LCG 1664525*seed+1013904223, high16 * native float32 1/65535',
             no_missing_bank_fallback=True,lifetime_descriptor_semantics_bound=False,particle_gpu_attribute_abi_bound=False,
             transform_contract='caller-supplied position vec4/quaternion xyzw; unnormalized native quaternion local-offset operation',
             source_vm_mapping='existing current decode and Machine; math helper correspondence from archived native research; no current original-D3D execution claimed')
        if scene_indices:
            abi['scene_vector_indices']=scene_indices
            abi['scene_vector_provider_bound']=False
            abi['scene_vector_source_contract']='C2D743/979D30: null context explicitly returns0; valid index copies float4; out-of-range retains scratch. Caller must supply resolved source results, never a fabricated missing-slot default.'
        if extensions:
            abi['extended_ast_operations']=extensions
            abi['extended_math_boundaries']={
                'native_evidence':'solar_cpu_opcode_evidence_run3/receipt.json links original six-opcode run2 and earlier 5D proof',
                'finite_mathematical_correspondence':True,'SSE_rsqrt_bit_identity':False,
                'external_CRT_sin_cos_executed':False,'exceptional_nan_overflow_denormal_verified':False,
                'quaternion_normalization':False,'reference_inverse_quaternion':'negative conjugate; source output sign retained',
                '5A_position_scale':'only inverse translation divided by reference.position.w; output.position.w=1',
                'external_transform_slots_bound':False,'source_host_channel_providers_bound':False,
                'native_live_dispatch_verified':False}
        return code,abi


def terms(v):
    if isinstance(v,dict):
        if 'op' in v:yield v
        for child in v.values():yield from terms(child)
    elif isinstance(v,list):
        for child in v:yield from terms(child)


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,default=EV/'solar_batch_cpu_programs_run1')
    ap.add_argument('--source-stage',type=Path,default=SOURCE)
    ap.add_argument('--program-input',type=Path,help='Raw TAG.bin directory; directly decode each current program instead of requiring old input_inspection')
    ap.add_argument('--gpu-compile',action='store_true')
    ap.add_argument('--decoder-module',type=Path,help='Private module path exporting decode(data); never patches shared particle_curves.py')
    ap.add_argument('--prior-compiled-stage',type=Path,help='Reuse verified prior syntax compile only for identical source and generated GLSL bytes')
    args=ap.parse_args();out=args.out.resolve()
    if out.exists():raise ValueError('Never overwrite previous stage')
    out.mkdir(parents=True)
    ctx=None
    if args.gpu_compile:
        sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')));import moderngl
        ctx=moderngl.create_standalone_context(require=330)
    rows=[];source=args.source_stage.resolve();prior_rows={};prior_receipt=None
    if args.prior_compiled_stage:
        prior_receipt=args.prior_compiled_stage.resolve()/'batch_receipt.json'
        previous=read(prior_receipt)
        for row in previous['programs']:
            if row['tag'] in prior_rows:raise ValueError('Duplicate tag in prior receipt')
            prior_rows[row['tag']]=row
    if args.program_input:
        sys.path.insert(0,str(_project_path(ROOT/'tools/weapon_pipeline')))
        from particle_curves import decode
        decoder_path=_project_path(Path(sys.modules[decode.__module__].__file__))
        if args.decoder_module:
            decoder_path=args.decoder_module.resolve()
            spec=importlib.util.spec_from_file_location('_solar_private_decoder',decoder_path)
            module=importlib.util.module_from_spec(spec);spec.loader.exec_module(module)
            if not callable(getattr(module,'decode',None)):raise ValueError('Private decoder has no decode(data)')
            decode=module.decode
        direct=read(source/'direct_particle_inputs.json')
        programs=[]
        for tag in direct['programs']:
            raw=args.program_input/(tag+'.bin')
            record=dict(tag=tag,source=ref(raw),decoded=False)
            try:
                with open(wp(raw),'rb') as f:program=decode(f.read())
                save(out/tag/'decoded.json',program)
                record.update(decoded=True,decoded_path=out/tag/'decoded.json')
            except Exception as exc:record['decode_error']=str(exc)
            programs.append(record)
    else:programs=read(source/'input_inspection.json')['programs']
    for p in programs:
        r=dict(tag=p['tag'],source=p['source'],decoded=p['decoded'],converted=False,gpu_compiled=False,gpu_compiled_now=False,gpu_compile_reused=False,production_admitted=False)
        if not p['decoded']:
            r['failure']=p['decode_error'];rows.append(r);continue
        program=read(p.get('decoded_path',source/'decoded_programs'/(p['tag']+'.json')))
        try:
            code,abi=Compiler(program,p['tag']).compile()
            text(out/p['tag']/'program.glsl',code)
            save(out/p['tag']/'abi.json',abi)
            r.update(converted=True,glsl=ref(out/p['tag']/'program.glsl'),abi=ref(out/p['tag']/'abi.json'))
            previous=prior_rows.get(p['tag'])
            same_source=previous is not None and all(previous.get('source',{}).get(k)==p['source'].get(k) for k in ('bytes','sha256'))
            same_glsl=False
            if same_source and previous.get('converted') and previous.get('gpu_compiled') and previous.get('glsl'):
                prior_file=_project_path(Path(previous['glsl']['path']))
                if ref(prior_file)!=previous['glsl']:raise ValueError('Prior compiled GLSL changed: '+str(prior_file))
                with open(wp(prior_file),'rb') as f:previous_bytes=f.read()
                same_glsl=previous_bytes==code.encode('utf8')
            if same_glsl:
                r.update(gpu_compiled=True,gpu_compile_reused=True,prior_compile_receipt=ref(prior_receipt),prior_glsl=previous['glsl'],
                         syntax_validation='reused_successful_compile_for_identical_source_and_GLSL_bytes')
            elif ctx is not None:
                vertex='#version 330\n'+code+'\nvoid main(){gl_Position=vec4(0.0,0.0,0.0,1.0);}'
                gl=ctx.program(vertex_shader=vertex);gl.release();r.update(gpu_compiled=True,gpu_compiled_now=True,syntax_validation='fresh_GLSL330_syntax_compile')
        except Exception as e:r.update(failure=str(e),traceback=traceback.format_exc())
        rows.append(r)
    shutil.copy2(__file__,out/_project_path(Path(__file__)).name)
    if args.program_input:
        snapshot=out/'decoder_snapshot';snapshot.mkdir()
        shutil.copy2(decoder_path,snapshot/decoder_path.name)
    owner=source/('owned_inventory.json' if (source/'owned_inventory.json').exists() else 'item_owned_inventory.json')
    save(out/'batch_receipt.json',dict(schema=1,source_version=read(owner)['source_version'],source_inventory=ref(owner),tool=ref(__file__),
        programs=rows,converted=sum(r['converted'] for r in rows),gpu_compiled=sum(r['gpu_compiled'] for r in rows),
        gpu_compiled_now=sum(r['gpu_compiled_now'] for r in rows),gpu_compile_reused=sum(r['gpu_compile_reused'] for r in rows),
        decoder_module=ref(decoder_path) if args.program_input else None,prior_compiled_receipt=ref(prior_receipt) if prior_receipt else None,
        validation_scope='Syntax only; no current native SIMD equivalence or bank-to-GPU mapping. Default initializer touches bank6 only; all other inputs explicit.',
        production_modified=False,mc_run=False))
    print(json.dumps(dict(converted=sum(r['converted'] for r in rows),compiled=sum(r['gpu_compiled'] for r in rows),
        gpu_compiled_now=sum(r['gpu_compiled_now'] for r in rows),gpu_compile_reused=sum(r['gpu_compile_reused'] for r in rows),
        failures=[dict(tag=r['tag'],error=r.get('failure')) for r in rows if 'failure' in r]),ensure_ascii=False))
    if ctx:ctx.release()


if __name__=='__main__':main()
