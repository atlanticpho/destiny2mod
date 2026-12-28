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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbec5bf05u,0xc005e50cu,0x3eaa03e6u,0x40b35e53u)),uintBitsToFloat(uvec4(0x3fbd39dau,0x3f800000u,0x00000000u,0xc0935e53u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(fma((r5).xxxx,(r0).zzzz,(r5).yyyy));r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3c343958u,0x3c343958u,0x3c343958u,0x3c343958u)),uintBitsToFloat(uvec4(0x3b83126fu,0x3b83126fu,0x3b83126fu,0x3b83126fu)));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat(fma((C_cb0[5]).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).wwww)*((r0).zzzz);r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r1).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,uintBitsToFloat(uvec4(0xbfb9999au,0x3f6ad730u,0x3f0c80e9u,0x00000000u)),uintBitsToFloat(uvec4(0x3ee66666u,0xbff2b218u,0x3efe9835u,0x00000000u)));r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r0).wwww)*((r0).wwww);r5.x=nativeValue22.x;
vec4 nativeValue23=fma((r6).xxxx,(r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue23.y;
vec4 nativeValue24=sourceMin((r5).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue24.y;
vec4 nativeValue25=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r5.y=nativeValue25.y;
vec4 nativeValue26=((r0).zzzz)*((r5).yyyy);r7.y=nativeValue26.y;
vec4 nativeValue27=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f5f92c0u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue27.xyz;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue28.xyw;
vec4 nativeValue29=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=fract((r8).xyzx);r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r5).zzwz)*((r8).xxyx);r0.yz=nativeValue33.yz;
vec4 nativeValue34=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue34.yz;
vec4 nativeValue35=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue37.y;
vec4 nativeValue38=fma((r0).yyyy,uintBitsToFloat(uvec4(0x43340000u,0x43340000u,0x43340000u,0x43340000u)),uintBitsToFloat(uvec4(0x42f00000u,0x42f00000u,0x42f00000u,0x42f00000u)));r0.y=nativeValue38.y;
vec4 nativeValue39=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbea56a59u,0xc02b8d71u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3fd1346au,0x00000000u)));r5.yz=nativeValue39.yz;
vec4 nativeValue40=fma((r6).yzyy,(r5).xxxx,(r5).yzyy);r5.xy=nativeValue40.xy;
vec4 nativeValue41=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f111117u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r6).yyyz)+((r6).xxxy);r0.zw=nativeValue43.zw;
vec4 nativeValue44=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue44.zw;
vec4 nativeValue45=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue45.zw;
vec4 nativeValue46=fract((r0).zzzw);r0.zw=nativeValue46.zw;
vec4 nativeValue47=((r5).xxxy)*((r0).zzzw);r0.zw=nativeValue47.zw;
vec4 nativeValue48=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue48.zw;
vec4 nativeValue49=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)*((r0).yyyy);r7.z=nativeValue50.z;
vec4 nativeValue51=sourceSat((r4).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f08420fu,0x403e8002u,0x3ec6db73u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf8151e7u,0x3f1c9247u,0x00000000u)));r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ed3a062u,0x3f206d40u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r6).yyzw)+((r6).xxyz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=fract((r0).yyzw);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r5).xxyz)*((r0).yyzw);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbea58c8eu,0xbef07bfeu,0xbd9be22eu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f09bb49u,0x3db44806u,0x00000000u)));r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue65.x;
uint nativeUavAddress66=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r1).xyzw;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue67.xyzw;
uint nativeUavAddress68=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r2).xyzw;
vec4 nativeValue69=(r3).xxxx;r5.w=nativeValue69.w;
uint nativeUavAddress70=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r5).xyzw;
vec4 nativeValue71=(r3).yyyz;r7.xw=nativeValue71.xw;
uint nativeUavAddress72=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r7).xyzw;
vec4 nativeValue73=(r3).wwww;r4.x=nativeValue73.x;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue74.w;
uint nativeUavAddress75=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
