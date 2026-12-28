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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r2).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4011c71du,0x3fb0f0f1u)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e8e38ebu,0xbf11ed5bu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbfc71c6du,0x3e402de0u,0x00000000u,0x00000000u)));r5.xy=nativeValue14.xy;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r5.z=nativeValue15.z;
vec4 nativeValue16=sourceSat(fma((r5).xxxy,(r5).zzzz,(r0).zzzw));r0.zw=nativeValue16.zw;
vec4 nativeValue17=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3fb33333u,0x3fb33333u,0x3fb33333u,0x3fb33333u)));r6.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0x40348b44u,0x40348b44u,0x40348b44u,0x40348b44u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r7.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3dff0fe0u,0xc4639545u,0x00000000u,0xbfe10c91u)),uintBitsToFloat(uvec4(0xbf99c99bu,0x433183cau,0x00000000u,0x3f64e6f3u)));r5.xyw=nativeValue20.xyw;
vec4 nativeValue21=((r5).zzzz)*((r5).xxxx);r0.z=nativeValue21.z;
vec4 nativeValue22=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x4004ec4eu,0x4004ec4eu,0x4004ec4eu,0x4004ec4eu)),(r0).zzzz));r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r7.zw=nativeValue24.zw;
vec4 nativeValue25=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbe12c732u,0xbfd05f42u,0xbf06bcb6u)),uintBitsToFloat(uvec4(0x00000000u,0x3f80f206u,0x3f800000u,0x3f06bca5u)));r8.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=fma((r5).yyyw,(r5).zzzz,(r8).xxxy);r0.zw=nativeValue26.zw;
vec4 nativeValue27=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e051eb8u,0x00000000u,0x3f800000u))))*0xffffffffu);r5.xyw=nativeValue27.xyw;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r5).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue28.xyw;
vec4 nativeValue29=((r5).ywyy)+((r5).xyxx);r5.xy=nativeValue29.xy;
vec4 nativeValue30=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue30.xy;
vec4 nativeValue31=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue31.xy;
vec4 nativeValue32=fract((r5).xyxx);r5.xy=nativeValue32.xy;
vec4 nativeValue33=((r0).zzzw)*((r5).xxxy);r0.zw=nativeValue33.zw;
vec4 nativeValue34=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue34.zw;
vec4 nativeValue35=sourceSat(((r0).wwww)+((r0).zzzz));r9.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3edc28f6u,0x00000000u,0x3f7fffefu))))*0xffffffffu);r5.xyw=nativeValue36.xyw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r5).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue37.xyw;
vec4 nativeValue38=((r5).yyyw)+((r5).xxxy);r0.zw=nativeValue38.zw;
vec4 nativeValue39=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue39.zw;
vec4 nativeValue40=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue40.zw;
vec4 nativeValue41=fract((r0).zzzw);r0.zw=nativeValue41.zw;
vec4 nativeValue42=((r8).zzzw)*((r0).zzzw);r0.zw=nativeValue42.zw;
vec4 nativeValue43=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue43.zw;
vec4 nativeValue44=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue44.z;
vec4 nativeValue45=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf09b888u,0x41b73197u,0x00000000u,0x42251434u)),uintBitsToFloat(uvec4(0xbebab884u,0xc25bef4bu,0x3f800000u,0xc112f6d2u)));r8.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((r8).xxxy,(r5).zzzz,(r8).zzzw);r0.zw=nativeValue47.zw;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f25feebu,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue50.xy;
vec4 nativeValue51=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue51.xy;
vec4 nativeValue52=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue52.xy;
vec4 nativeValue53=fract((r5).xyxx);r5.xy=nativeValue53.xy;
vec4 nativeValue54=((r0).zzwz)*((r5).xxyx);r0.yz=nativeValue54.yz;
vec4 nativeValue55=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue55.yz;
vec4 nativeValue56=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d64b770u,0x3d496894u,0x3e4ad3e9u,0x00000000u)),uintBitsToFloat(uvec4(0x3bde00d2u,0x3bd4dc66u,0x3c507421u,0x00000000u)));r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue58.x;
uint nativeUavAddress59=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress59<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress59]=(r1).xyzw;
vec4 nativeValue60=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue60.xyzw;
uint nativeUavAddress61=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r2).xyzw;
uint nativeUavAddress62=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r3).xyzw;
vec4 nativeValue63=(r4).xxxx;r5.w=nativeValue63.w;
uint nativeUavAddress64=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r5).xyzw;
uint nativeUavAddress65=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r7).xyzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue66.yz;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x3f8e5604u,0xbde56040u,0x00000000u,0x00000000u));r6.xy=nativeValue67.xy;
vec4 nativeValue68=(r4).yyyy;r6.z=nativeValue68.z;
uint nativeUavAddress69=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r6).xyzw;
vec4 nativeValue70=(r4).zzzw;r9.zw=nativeValue70.zw;
uint nativeUavAddress71=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r9).xyzw;
}
return;
}

void main(){d2SourceCompute();}
