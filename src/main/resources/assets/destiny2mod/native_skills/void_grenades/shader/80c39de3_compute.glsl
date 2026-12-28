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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).zwxy;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceSat((r4).wwxw);r5.xz=nativeValue12.xz;
vec4 nativeValue13=fma((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbfc00000u,0xbf2d02cdu,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f2d02cdu,0x3f000000u)));r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ec962f1u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue16.xy;
vec4 nativeValue17=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue17.xy;
vec4 nativeValue18=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue18.xy;
vec4 nativeValue19=fract((r6).xyxx);r6.xy=nativeValue19.xy;
vec4 nativeValue20=((r0).yyzy)*((r6).xxyx);r0.yz=nativeValue20.yz;
vec4 nativeValue21=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue21.yz;
vec4 nativeValue22=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f3851ecu,0x3f3851ecu,0x3f3851ecu,0x3f3851ecu)),uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x3da3d70au,0x3da3d70au)));r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat((r2).wwww);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfc21084u,0xc4179155u,0x3eee4de4u,0x00000000u)),uintBitsToFloat(uvec4(0x3f042108u,0x41ff2ed0u,0x3d8a02b8u,0x00000000u)));r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).zzzz)*((r0).zzzz);r3.w=nativeValue26.w;
vec4 nativeValue27=fma((r6).xxxx,(r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue27.x;
vec4 nativeValue28=sourceMin((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue28.x;
vec4 nativeValue29=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r6.x=nativeValue29.x;
vec4 nativeValue30=((r0).yyyy)*((r6).xxxx);r7.z=nativeValue30.z;
vec4 nativeValue31=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u))));r0.y=nativeValue31.y;
vec4 nativeValue32=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).yyyy)*((r0).wwww);r7.w=nativeValue33.w;
vec4 nativeValue34=fma((r5).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue34.y;
vec4 nativeValue35=((r5).xxxx)*((r5).xxxx);r0.w=nativeValue35.w;
vec4 nativeValue36=fma((r0).yyyy,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue36.y;
vec4 nativeValue37=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue37.y;
vec4 nativeValue38=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.y=nativeValue38.y;
vec4 nativeValue39=sourceSat(fma((C_cb0[4]).yyyy,uintBitsToFloat(uvec4(0x3de38e2au,0x3de38e2au,0x3de38e2au,0x3de38e2au)),uintBitsToFloat(uvec4(0xbde38e2au,0xbde38e2au,0xbde38e2au,0xbde38e2au))));r0.w=nativeValue39.w;
vec4 nativeValue40=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)*((r0).yyyy);r0.y=nativeValue41.y;
vec4 nativeValue42=fma((r0).zzzz,uintBitsToFloat(uvec4(0x405ddddfu,0xbfd3a733u,0x00000000u,0x40506d33u)),uintBitsToFloat(uvec4(0x3f503697u,0x3f8f738eu,0x00000000u,0xc0b3c497u)));r8.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r6).yzyy,(r3).wwww,(r8).xyxx);r6.xy=nativeValue43.xy;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d962f9du,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r9).yyyz)+((r9).xxxy);r6.zw=nativeValue46.zw;
vec4 nativeValue47=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue47.zw;
vec4 nativeValue48=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue48.zw;
vec4 nativeValue49=fract((r6).zzzw);r6.zw=nativeValue49.zw;
vec4 nativeValue50=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue50.xy;
vec4 nativeValue51=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue51.xy;
vec4 nativeValue52=sourceSat(((r6).yyyy)+((r6).xxxx));r0.w=nativeValue52.w;
vec4 nativeValue53=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue53.w;
vec4 nativeValue54=((r0).wwww)*((r0).yyyy);r6.x=nativeValue54.x;
vec4 nativeValue55=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x41da2e8cu,0x00000000u,0x3fbb9581u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f6544edu)));r0.yw=nativeValue55.yw;
vec4 nativeValue56=fma((r8).zzzw,(r3).wwww,(r0).yyyw);r0.yw=nativeValue56.yw;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3d163023u,0x3e19999au,0x3f800000u))))*0xffffffffu);r8.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=fract((r8).xyzx);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r0).yywy)*((r8).xxzx);r8.xz=nativeValue63.xz;
vec4 nativeValue64=((r8).xxyx)+((r8).xxyx);r0.yz=nativeValue64.yz;
vec4 nativeValue65=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue65.y;
vec4 nativeValue66=sourceSat(fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r6.y=nativeValue66.y;
vec4 nativeValue67=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue67.x;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u));r5.w=nativeValue68.w;
vec4 nativeValue69=(C_cb0[5]).xxxx;r5.y=nativeValue69.y;
uint nativeUavAddress70=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r5).wwxy;
vec4 nativeValue71=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r8.xyzw=nativeValue71.xyzw;
uint nativeUavAddress72=(floatBitsToUint((r8).xxxx)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r1).xyzw;
uint nativeUavAddress73=(floatBitsToUint((r8).yyyy)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r2).xyzw;
vec4 nativeValue74=(r3).xxxy;r5.zw=nativeValue74.zw;
uint nativeUavAddress75=(floatBitsToUint((r8).zzzz)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r5).xyzw;
vec4 nativeValue76=(r3).zzzz;r7.x=nativeValue76.x;
vec4 nativeValue77=(r5).xxxx;r7.y=nativeValue77.y;
uint nativeUavAddress78=(floatBitsToUint((r8).wwww)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r7).xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue79.yz;
vec4 nativeValue80=(r4).zzzw;r6.zw=nativeValue80.zw;
uint nativeUavAddress81=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r6).xyzw;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue82.zw;
uint nativeUavAddress83=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
