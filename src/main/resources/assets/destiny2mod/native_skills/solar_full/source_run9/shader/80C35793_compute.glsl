#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[162];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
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
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue11.y;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((C_cb0[10]).xxxx);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)+((r1).wwww);r4.w=nativeValue13.w;
vec4 nativeValue14=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).xyzx);r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).xxyz);r0.yzw=nativeValue16.yzw;
vec4 nativeValue17=((r0).yyzw)+((C_cb0[28]).xxyz);r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=(-((r2).xxyz))+((r0).yyzw);r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.w=nativeValue19.w;
vec4 nativeValue20=sqrt((r1).wwww);r5.x=nativeValue20.x;
vec4 nativeValue21=((r5).xxxx)+(-((C_cb0[10]).zzzz));r5.x=nativeValue21.x;
vec4 nativeValue22=((C_cb0[10]).yyyy)*((C_cb0[22]).xxxx);r5.y=nativeValue22.y;
vec4 nativeValue23=inversesqrt((r1).wwww);r1.w=nativeValue23.w;
vec4 nativeValue24=((r0).yyzw)*((r1).wwww);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).xxxx))*0xffffffffu);r1.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).wwww)))+(floatBitsToUint((r5).xxxx)));r1.w=nativeValue27.w;
vec4 nativeValue28=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))));r1.w=nativeValue28.w;
vec4 nativeValue29=((r0).yyzw)*((r1).wwww);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=fma((r0).yyzw,(r5).yyyy,(r1).xxyz);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=textureLod(C_t1_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r1).xyzx)*((C_cb0[22]).xxxx);r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r1).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x41f00000u,0x41f00000u,0x41f00000u)),(r0).yyzw);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=(-((r2).yxyy))+((C_cb0[150]).yxyy);r1.xy=nativeValue36.xy;
vec4 nativeValue37=((r1).xyxx)*((C_cb0[150]).wzww);r1.xy=nativeValue37.xy;
vec4 nativeValue38=textureLod(C_t2_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=textureLod(C_t3_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=sourceMax((r1).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.z=nativeValue40.z;
vec4 nativeValue41=((r5).xyzw)/((r1).zzzz);r5.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r1).yyyy)/((r1).zzzz);r1.y=nativeValue42.y;
vec4 nativeValue43=(-((r2).xyzx))+((r5).xyzx);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r1.z=nativeValue44.z;
vec4 nativeValue45=sqrt((r1).zzzz);r1.z=nativeValue45.z;
vec4 nativeValue46=sourceMax((r1).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r1.yz=nativeValue46.yz;
vec4 nativeValue47=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue47.w;
vec4 nativeValue48=((r1).zzzz)/((r1).wwww);r1.w=nativeValue48.w;
vec4 nativeValue49=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue49.w;
vec4 nativeValue50=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue50.w;
vec4 nativeValue51=log2((r1).wwww);r1.w=nativeValue51.w;
vec4 nativeValue52=((r1).wwww)*((r1).yyyy);r1.y=nativeValue52.y;
vec4 nativeValue53=exp2((r1).yyyy);r1.y=nativeValue53.y;
vec4 nativeValue54=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=((r5).xxyz)/((r1).zzzz);r1.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r1).xxxx)*((r1).yzwy);r1.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r1).xyzx)*((C_cb0[22]).xxxx);r1.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r1).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).yyzw);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[161]).xxxx));r1.x=nativeValue59.x;
vec4 nativeValue60=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue60.x;
vec4 nativeValue61=((r0).yzwy)*((r1).xxxx);r4.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r4).xyzx,(C_cb0[147]).xxxx,(r2).xyzx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r2).wwww)*((C_cb0[161]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).xxxx);r3.x=nativeValue64.x;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue65.x;
uint nativeUavAddress66=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r4).xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue67.yz;
uint nativeUavAddress68=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r2).xyzw;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue69.w;
uint nativeUavAddress70=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
