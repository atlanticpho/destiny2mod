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
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbfa34f72u,0x3e99999au,0xc051a7b9u,0x00000000u)),uintBitsToFloat(uvec4(0x40634f72u,0x3e4ccccdu,0x3f800000u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(fma((r5).xxxx,(r0).zzzz,(r5).zzzz));r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat((r1).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0xc36de7c6u,0xbf7f1487u,0x00000000u,0x3e47021du)),uintBitsToFloat(uvec4(0x42911f4eu,0xbe322a6fu,0x00000000u,0x3f79de9cu)));r6.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r0).wwww)*((r0).wwww);r7.x=nativeValue19.x;
vec4 nativeValue20=fma((r6).xyxx,(r7).xxxx,(r6).zwzz);r6.xy=nativeValue20.xy;
vec4 nativeValue21=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e503687u,0x3f800000u))))*0xffffffffu);r7.yzw=nativeValue21.yzw;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r7).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r7).zzzw)+((r7).yyyz);r6.zw=nativeValue23.zw;
vec4 nativeValue24=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue24.zw;
vec4 nativeValue25=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue25.zw;
vec4 nativeValue26=fract((r6).zzzw);r6.zw=nativeValue26.zw;
vec4 nativeValue27=((r6).xyxx)*((r6).zwzz);r6.xy=nativeValue27.xy;
vec4 nativeValue28=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue28.xy;
vec4 nativeValue29=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue29.x;
vec4 nativeValue30=((r0).zzzz)*((r6).xxxx);r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3be56042u,0x3be56042u,0x3be56042u,0x3be56042u)));r5.z=nativeValue31.z;
vec4 nativeValue32=fma((r0).wwww,uintBitsToFloat(uvec4(0xc2ef941cu,0x435fcf9au,0xbeb6d86fu,0x3e0924afu)),uintBitsToFloat(uvec4(0x42374d3du,0xc36b8960u,0x3fc540e6u,0xbf91248du)));r6.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4298efa8u,0xc000afbcu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0dcd643u,0x3f53a95du)));r7.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r7).xxxx)*((r6).wwww);r0.z=nativeValue34.z;
vec4 nativeValue35=fma((r6).xyzx,(r7).xxxx,(r7).yzwy);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e8293d1u,0x3ee112dcu,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=fract((r7).xyzx);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue43.xy;
vec4 nativeValue44=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx));r6.x=nativeValue45.x;
vec4 nativeValue46=sourceSat((C_cb0[3]).xxxx);r6.y=nativeValue46.y;
vec4 nativeValue47=(-((r6).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue47.y;
vec4 nativeValue48=((r6).yyyy)*((r6).xxxx);r5.w=nativeValue48.w;
vec4 nativeValue49=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e6010c7u,0x40832897u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc046512fu,0x00000000u,0x00000000u)));r6.xy=nativeValue49.xy;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f4c74dau,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=fract((r7).xyzx);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r6).xyxx)*((r7).xyxx);r6.xy=nativeValue56.xy;
vec4 nativeValue57=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue57.xy;
vec4 nativeValue58=((r6).yyyy)+((r6).xxxx);r0.y=nativeValue58.y;
vec4 nativeValue59=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue60.y;
vec4 nativeValue61=sourceSat((C_cb0[5]).yyyy);r6.x=nativeValue61.x;
vec4 nativeValue62=((r6).xxxx)*(uintBitsToFloat(uvec4(0x4031e758u,0x4031e758u,0x4031e758u,0x4031e758u)));r6.y=nativeValue62.y;
vec4 nativeValue63=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f479d5eu,0x3f479d5eu,0x3f479d5eu,0x3f479d5eu)),uintBitsToFloat(uvec4(0xc023ceafu,0xc023ceafu,0xc023ceafu,0xc023ceafu)));r6.z=nativeValue63.z;
vec4 nativeValue64=((r6).xxxx)*((r6).xxxx);r6.x=nativeValue64.x;
vec4 nativeValue65=sourceSat(fma((r6).zzzz,(r6).xxxx,(r6).yyyy));r6.x=nativeValue65.x;
vec4 nativeValue66=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r6.x=nativeValue66.x;
vec4 nativeValue67=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue67.y;
vec4 nativeValue68=((r0).yyyy)*(uintBitsToFloat(uvec4(0x43480000u,0x43480000u,0x43480000u,0x43480000u)));r6.x=nativeValue68.x;
vec4 nativeValue69=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz));r0.y=nativeValue69.y;
vec4 nativeValue70=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e5645e4u,0x3da06f26u,0xbf0531cau,0x00000000u)),uintBitsToFloat(uvec4(0x3e189efeu,0x3ddf8ca8u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue71.x;
uint nativeUavAddress72=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r1).xyzw;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue73.xyzw;
uint nativeUavAddress74=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r2).xyzw;
vec4 nativeValue75=(r3).xxxx;r7.w=nativeValue75.w;
uint nativeUavAddress76=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r7).xyzw;
vec4 nativeValue77=(r3).yyyy;r5.x=nativeValue77.x;
uint nativeUavAddress78=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r5).xyzw;
vec4 nativeValue79=(r3).zzwz;r6.yz=nativeValue79.yz;
vec4 nativeValue80=(r4).yyyy;r6.w=nativeValue80.w;
uint nativeUavAddress81=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r6).xyzw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue82.y;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue83.yzw;
uint nativeUavAddress84=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
