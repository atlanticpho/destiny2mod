#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[95];
uniform vec4 C_cb13[1];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[92]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[94]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[93]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xywz;r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r3).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue14.z;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb13[0]).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=fract((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat((r4).xxyx);r6.yz=nativeValue17.yz;
vec4 nativeValue18=((r0).yyyy)+((r6).yyyy);r6.x=nativeValue18.x;
vec4 nativeValue19=fma((r6).zzzz,uintBitsToFloat(uvec4(0xbf12492cu,0xbf12492cu,0xbf12492cu,0xbf12492cu)),uintBitsToFloat(uvec4(0x3fc92496u,0x3fc92496u,0x3fc92496u,0x3fc92496u)));r0.y=nativeValue19.y;
vec4 nativeValue20=((r6).zzzz)*((r6).zzzz);r0.z=nativeValue20.z;
vec4 nativeValue21=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ac49ba6u,0x3ac49ba6u,0x3ac49ba6u,0x3ac49ba6u)),uintBitsToFloat(uvec4(0x3a03126fu,0x3a03126fu,0x3a03126fu,0x3a03126fu)));r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat((r1).wwww);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc56196d6u,0xbfa0297cu,0x44b98219u,0x00000000u)),uintBitsToFloat(uvec4(0x43b5d174u,0x3fa82b95u,0xc584b6efu,0x00000000u)));r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40cba2e8u,0xbe342e99u,0x457c53adu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f80cf96u,0xc49f4db3u,0x00000000u)));r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r7).xyzx,(r0).wwww,(r8).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d99999au,0x3f666666u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=fract((r8).xyzx);r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue36.xy;
vec4 nativeValue37=((r7).yyyy)+((r7).xxxx);r3.w=nativeValue37.w;
vec4 nativeValue38=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).wwww));r3.w=nativeValue38.w;
vec4 nativeValue39=((r0).yyyy)*((r3).wwww);r7.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f5b4e87u,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=fract((r8).xyzx);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r8).xyxx)+((r8).xyxx);r8.xy=nativeValue46.xy;
vec4 nativeValue47=((r8).yyyy)+((r8).xxxx);r0.y=nativeValue47.y;
vec4 nativeValue48=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=((r8).wwww)+((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue50.y;
vec4 nativeValue51=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc2432cddu,0x412e4849u,0x00000000u,0x4139ece0u)),uintBitsToFloat(uvec4(0x41ca9a82u,0xc1ad316fu,0x00000000u,0xbf5d24c0u)));r8.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((r8).xxxy,(r0).wwww,(r8).zzzw);r0.yw=nativeValue52.yw;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ea66666u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r8).yzyy)+((r8).xyxx);r8.xy=nativeValue55.xy;
vec4 nativeValue56=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue56.xy;
vec4 nativeValue57=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue57.xy;
vec4 nativeValue58=fract((r8).xyxx);r8.xy=nativeValue58.xy;
vec4 nativeValue59=((r0).yywy)*((r8).xxyx);r0.yz=nativeValue59.yz;
vec4 nativeValue60=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue60.yz;
vec4 nativeValue61=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue61.y;
vec4 nativeValue62=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41980000u,0x41980000u,0x41980000u,0x41980000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.z=nativeValue62.z;
vec4 nativeValue63=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u));r6.w=nativeValue64.w;
uint nativeUavAddress65=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r6).wwxy;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue66.xyzw;
uint nativeUavAddress67=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r1).xyzw;
uint nativeUavAddress68=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r2).xyzw;
vec4 nativeValue69=(r3).xyxx;r5.xy=nativeValue69.xy;
vec4 nativeValue70=(r6).yyyy;r5.w=nativeValue70.w;
uint nativeUavAddress71=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r5).xyzw;
vec4 nativeValue72=(r3).zzzz;r7.w=nativeValue72.w;
uint nativeUavAddress73=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r7).xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue74.y;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue75.zw;
uint nativeUavAddress76=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
