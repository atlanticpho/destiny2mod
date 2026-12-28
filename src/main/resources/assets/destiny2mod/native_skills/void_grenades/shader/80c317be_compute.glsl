#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[154];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[3];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}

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

void d2SourceCompute(){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.zw=nativeValue8.zw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).yyyy)).wxyz;r0.yzw=nativeValue10.yzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).wwww)).xyzw;r1.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r5).xxxx));r5.x=nativeValue13.x;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r4).yyyy);r5.y=nativeValue14.y;
vec4 nativeValue15=((r2).wwww)+((r5).yyyy);r6.w=nativeValue15.w;
vec4 nativeValue16=((r4).yyyy)*((r6).wwww);r7.w=nativeValue16.w;
vec4 nativeValue17=((C_cb0[26]).xxyz)*((C_cb9[int(floatBitsToInt(r5).x)+0]).yyyy);r5.yzw=nativeValue17.yzw;
vec4 nativeValue18=fma((C_cb0[25]).xxyz,(C_cb9[int(floatBitsToInt(r5).x)+0]).xxxx,(r5).yyzw);r5.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r5).x)+0]).zzzz,(r5).yzwy);r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r5).xyzx)+((C_cb0[28]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=(-((r2).xyzx))+((r5).xyzx);r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.w=nativeValue22.w;
vec4 nativeValue23=sqrt((r2).wwww);r5.w=nativeValue23.w;
vec4 nativeValue24=((r5).wwww)+(uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu)));r5.w=nativeValue24.w;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[22]).xxxx);r8.x=nativeValue25.x;
vec4 nativeValue26=inversesqrt((r2).wwww);r2.w=nativeValue26.w;
vec4 nativeValue27=((r2).wwww)*((r5).xyzx);r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).wwww))*0xffffffffu);r2.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r2).wwww)))+(floatBitsToUint((r5).wwww)));r2.w=nativeValue30.w;
vec4 nativeValue31=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).wwww))));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).wwww)*((r5).xyzx);r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r5).xxyz,(r8).xxxx,(r0).yyzw);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=textureLod(C_t1_s1,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyzx)*((C_cb0[22]).xxxx);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r5).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyzw);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[153]).xxxx));r2.w=nativeValue39.w;
vec4 nativeValue40=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue40.w;
vec4 nativeValue41=((r0).yzwy)*((r2).wwww);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r7).xyzx,(C_cb0[136]).xxxx,(r2).xyzx);r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r3).zzzz)*((C_cb0[153]).xxxx);r0.y=nativeValue43.y;
vec4 nativeValue44=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).wwww);r3.w=nativeValue44.w;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue45.x;
uint nativeUavAddress46=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress46<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress46]=(r7).xyzw;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue47.xyzw;
uint nativeUavAddress48=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress48<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress48]=(r6).xyzw;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xy=nativeValue49.xy;
uint nativeUavAddress50=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress50<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress50]=(r3).xyzw;
uint nativeUavAddress51=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress51<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress51]=(r4).xyzw;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.yzw=nativeValue52.yzw;
uint nativeUavAddress53=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
