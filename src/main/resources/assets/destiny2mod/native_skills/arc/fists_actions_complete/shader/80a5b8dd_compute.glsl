#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).wxyz;r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=((r1).wwww)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x358637bdu,0x3f400000u,0x40c00000u)));r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=fract((r4).xywz);r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=-((r4).wwww);r5.z=nativeValue12.z;
vec4 nativeValue13=sourceSat((r3).xxxx);r5.w=nativeValue13.w;
vec4 nativeValue14=sourceSat((r1).wwww);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc4c301e0u,0x44a69e39u,0x00000000u,0x455c4bb5u)),uintBitsToFloat(uvec4(0x437e4c00u,0xc56b1486u,0x00000000u,0xc4890c98u)));r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r6).xxxy,(r0).zzzz,(r6).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dda743au,0x3f62221du,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=fract((r6).xyzx);r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).zzwz)*((r6).xxzx);r6.xz=nativeValue24.xz;
vec4 nativeValue25=((r6).xxyx)+((r6).xxyx);r0.yz=nativeValue25.yz;
vec4 nativeValue26=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue27.y;
vec4 nativeValue28=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f933333u,0x3f933333u,0x3f933333u,0x3f933333u)));r0.y=nativeValue28.y;
vec4 nativeValue29=sourceSat((C_cb0[2]).xxxx);r0.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f0a3dc5u,0x3f0a3dc5u,0x3f0a3dc5u,0x3f0a3dc5u)),uintBitsToFloat(uvec4(0x409daf9du,0x409daf9du,0x409daf9du,0x409daf9du)));r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).zzzz)*((r0).zzzz);r6.x=nativeValue31.x;
vec4 nativeValue32=((r0).wwww)*((r6).xxxx);r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ee147aeu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue34.xyw;
vec4 nativeValue35=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=fract((r6).xyzx);r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r0).wwww)*((r6).xxxx);r6.x=nativeValue39.x;
vec4 nativeValue40=((r6).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue40.zw;
vec4 nativeValue41=((r0).wwww)+((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue42.z;
vec4 nativeValue43=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue43.z;
vec4 nativeValue44=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue44.z;
vec4 nativeValue45=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue45.y;
vec4 nativeValue46=sourceSat((C_cb0[3]).xxxx);r0.z=nativeValue46.z;
vec4 nativeValue47=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=sourceSat((C_cb0[4]).xxxx);r0.z=nativeValue49.z;
vec4 nativeValue50=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue50.z;
vec4 nativeValue51=((r0).zzzz)*((r0).yyyy);r6.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue52.x;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x00000000u,0x00000000u));r7.xy=nativeValue53.xy;
vec4 nativeValue54=(r4).xxxy;r7.zw=nativeValue54.zw;
uint nativeUavAddress55=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r7).xyzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=uintBitsToFloat(uvec4(0xbf266666u,0x3f800000u,0x00000000u,0x00000000u));r5.xy=nativeValue57.xy;
uint nativeUavAddress58=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r5).xyzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue59.xw;
uint nativeUavAddress60=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r4).xxzw;
uint nativeUavAddress61=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r1).xyzw;
uint nativeUavAddress62=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r2).xyzw;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue63.yz;
vec4 nativeValue64=(r3).yzyy;r6.xy=nativeValue64.xy;
vec4 nativeValue65=(r5).wwww;r6.z=nativeValue65.z;
uint nativeUavAddress66=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r6).xyzw;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.yzw=nativeValue67.yzw;
uint nativeUavAddress68=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
