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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yxzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f2e147bu,0x405bd378u,0xbe7286b6u,0xc00f286bu)),uintBitsToFloat(uvec4(0x00000000u,0xc01bd378u,0x3fbca1b6u,0x3f800000u)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f624335u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue15.xyw;
vec4 nativeValue16=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fract((r6).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r5).xxxy)*((r6).xxxy);r0.zw=nativeValue20.zw;
vec4 nativeValue21=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue21.zw;
vec4 nativeValue22=((r0).wwww)+((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0x409ccccdu,0x409ccccdu,0x409ccccdu,0x409ccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.z=nativeValue25.z;
vec4 nativeValue26=sourceSat(fma((C_cb0[1]).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e4ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbf800000u,0x00000000u,0x00000000u))));r5.xy=nativeValue26.xy;
vec4 nativeValue27=fma((r5).xyxx,uintBitsToFloat(uvec4(0x3f59999au,0x3e800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e19999au,0x3f400000u,0x00000000u,0x00000000u)));r5.xy=nativeValue27.xy;
vec4 nativeValue28=((r0).zzzz)*((r5).xxxx);r6.z=nativeValue28.z;
vec4 nativeValue29=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=sourceSat(fma((r5).zzzz,(r0).yyyy,(r5).wwww));r0.y=nativeValue30.y;
vec4 nativeValue31=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3be56042u,0x3be56042u,0x3be56042u,0x3be56042u)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue31.y;
vec4 nativeValue32=sourceSat((r1).wwww);r0.z=nativeValue32.z;
vec4 nativeValue33=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4110994fu,0xbcab367au,0x00000000u,0x3edede12u)),uintBitsToFloat(uvec4(0xc0e4dc3au,0xbf389f0eu,0x3f800000u,0x3e9d1373u)));r7.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue34.w;
vec4 nativeValue35=fma((r7).xxyx,(r0).wwww,(r7).zzwz);r5.xz=nativeValue35.xz;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f0147aeu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue38.xy;
vec4 nativeValue39=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue39.xy;
vec4 nativeValue40=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue40.xy;
vec4 nativeValue41=fract((r7).xyxx);r7.xy=nativeValue41.xy;
vec4 nativeValue42=((r5).xxzx)*((r7).xxyx);r5.xz=nativeValue42.xz;
vec4 nativeValue43=((r5).xxzx)+((r5).xxzx);r5.xz=nativeValue43.xz;
vec4 nativeValue44=sourceSat(((r5).zzzz)+((r5).xxxx));r5.x=nativeValue44.x;
vec4 nativeValue45=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r5.x=nativeValue45.x;
vec4 nativeValue46=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue46.y;
vec4 nativeValue47=((r5).yyyy)*((r0).yyyy);r6.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc4fa0000u,0x42159a63u,0x3ea8ca1du,0x00000000u)),uintBitsToFloat(uvec4(0x43960000u,0xc1f83d48u,0xbe9a0f0au,0x00000000u)));r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x40a2afcfu,0xbeda7610u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f43b667u,0x3ecbbafeu,0x00000000u)));r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r5).xyzx,(r0).wwww,(r7).xyzx);r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3ee147aeu,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r7).yyzw)+((r7).xxyz);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=fract((r0).yyzw);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r5).xxyz)*((r0).yyzw);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy));r0.y=nativeValue60.y;
vec4 nativeValue61=((r0).yyyy)*(uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r5.x=nativeValue61.x;
vec4 nativeValue62=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue62.x;
uint nativeUavAddress63=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r1).xyzw;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue64.xyzw;
uint nativeUavAddress65=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r2).xyzw;
vec4 nativeValue66=(r3).xyxx;r6.xy=nativeValue66.xy;
uint nativeUavAddress67=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r6).xyzw;
vec4 nativeValue68=(r3).zzwz;r5.yz=nativeValue68.yz;
vec4 nativeValue69=(r4).yyyy;r5.w=nativeValue69.w;
uint nativeUavAddress70=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r5).xyzw;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue71.yzw;
uint nativeUavAddress72=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
