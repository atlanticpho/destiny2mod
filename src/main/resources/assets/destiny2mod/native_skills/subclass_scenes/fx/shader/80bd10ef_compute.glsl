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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zxyw;r4.yz=nativeValue11.yz;
vec4 nativeValue12=sourceSat((r3).zzzw);r5.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=fma((r5).xyzw,uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x00000000u,0xbedcb07du)),uintBitsToFloat(uvec4(0x3dcccccdu,0x42200000u,0x3f800000u,0x3fb72c1fu)));r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceSat((r1).wwww);r0.y=nativeValue14.y;
vec4 nativeValue15=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f666666u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3f800000u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r5).xyzx)*((r6).xyzx);r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r5).wwww)*((r5).wwww);r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).zzzz)*((r6).wwww);r0.z=nativeValue19.z;
vec4 nativeValue20=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue20.z;
vec4 nativeValue21=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue21.z;
vec4 nativeValue22=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc56196d6u,0xbfa0297cu,0x44b98219u,0x00000000u)),uintBitsToFloat(uvec4(0x43b5d174u,0x3fa82b95u,0xc584b6efu,0x00000000u)));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40cba2e8u,0xbe342e99u,0x457c53adu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f80cf96u,0xc49f4db3u,0x00000000u)));r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).yyyy)*((r0).yyyy);r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r5).xyzx,(r0).wwww,(r6).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d99999au,0x3f666666u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue30.xyz;
vec4 nativeValue31=fract((r6).xyzx);r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue33.xy;
vec4 nativeValue34=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue34.w;
vec4 nativeValue35=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)*((r0).zzzz);r5.y=nativeValue36.y;
vec4 nativeValue37=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x402d96ccu,0xc016db6eu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x4016db6eu)));r0.zw=nativeValue37.zw;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ebcc48bu,0x3f1364e0u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=fract((r6).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).zzwz)*((r6).xxzx);r6.xz=nativeValue44.xz;
vec4 nativeValue45=((r6).xxyx)+((r6).xxyx);r0.yz=nativeValue45.yz;
vec4 nativeValue46=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue47.y;
vec4 nativeValue48=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r5.z=nativeValue49.z;
vec4 nativeValue50=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue50.x;
uint nativeUavAddress51=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress51<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress51]=(r1).xyzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue52.xyzw;
uint nativeUavAddress53=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r2).xyzw;
vec4 nativeValue54=(r3).xxxx;r7.w=nativeValue54.w;
uint nativeUavAddress55=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r7).xyzw;
vec4 nativeValue56=(r3).yyyz;r5.xw=nativeValue56.xw;
uint nativeUavAddress57=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress57<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress57]=(r5).xyzw;
vec4 nativeValue58=(r3).wwww;r4.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue59.w;
uint nativeUavAddress60=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
