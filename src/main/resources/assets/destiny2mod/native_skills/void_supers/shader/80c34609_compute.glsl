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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).zwxy;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceSat((r3).yyyy);r4.x=nativeValue10.x;
vec4 nativeValue11=sourceSat((r1).wwww);r0.y=nativeValue11.y;
vec4 nativeValue12=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbfbe7065u,0xc393d1ceu,0x3e473e25u,0x00000000u)),uintBitsToFloat(uvec4(0x3ffce0cau,0x42a899c5u,0x3f92cd6cu,0x00000000u)));r5.xyz=nativeValue12.xyz;
vec4 nativeValue13=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*((r5).xxxx);r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f031f36u,0x3f031f36u,0x3f031f36u,0x3f031f36u)),(r0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.x=nativeValue17.x;
vec4 nativeValue18=fma((r4).xxxx,uintBitsToFloat(uvec4(0xbfa34f72u,0x00000000u,0x00000000u,0xc051a7b9u)),uintBitsToFloat(uvec4(0x40634f72u,0x00000000u,0x00000000u,0x3f800000u)));r5.xw=nativeValue18.xw;
vec4 nativeValue19=((r4).xxxx)*((r4).xxxx);r0.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(fma((r5).xxxx,(r0).wwww,(r5).wwww));r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)),uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)));r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xc038290fu,0x4125846au,0xc0df417fu)),uintBitsToFloat(uvec4(0x00000000u,0x3fc49cedu,0x00000000u,0x40df417fu)));r7.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=fma((r5).yzyy,(r0).zzzz,(r7).xyxx);r5.xy=nativeValue23.xy;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r8).yyyz)+((r8).xxxy);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue27.zw;
vec4 nativeValue28=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue28.zw;
vec4 nativeValue29=fract((r5).zzzw);r5.zw=nativeValue29.zw;
vec4 nativeValue30=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue30.xy;
vec4 nativeValue31=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue31.xy;
vec4 nativeValue32=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue32.x;
vec4 nativeValue33=((r0).wwww)*((r5).xxxx);r6.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dc5f959u,0x3f5b4e87u,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r5).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r7).zzwz)*((r5).xxzx);r5.xz=nativeValue40.xz;
vec4 nativeValue41=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue41.xy;
vec4 nativeValue42=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue42.w;
vec4 nativeValue43=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r6.z=nativeValue45.z;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d76ea42u,0x46f3f28eu,0x4008e38fu,0x47afa4e1u)),uintBitsToFloat(uvec4(0xbf99b424u,0xc7b34d68u,0x00000000u,0xc6e5506eu)));r5.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((r5).xyxx,(r0).zzzz,(r5).zwzz);r5.xy=nativeValue47.xy;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f75c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r7).yyyz)+((r7).xxxy);r5.zw=nativeValue50.zw;
vec4 nativeValue51=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue51.zw;
vec4 nativeValue52=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue52.zw;
vec4 nativeValue53=fract((r5).zzzw);r5.zw=nativeValue53.zw;
vec4 nativeValue54=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue54.xy;
vec4 nativeValue55=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue55.xy;
vec4 nativeValue56=sourceSat(((r5).yyyy)+((r5).xxxx));r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r0).wwww,uintBitsToFloat(uvec4(0x43790000u,0x43790000u,0x43790000u,0x43790000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue57.w;
vec4 nativeValue58=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e0924afu,0x3e0924afu,0x3e0924afu,0x3e0924afu)),uintBitsToFloat(uvec4(0xbf91248du,0xbf91248du,0xbf91248du,0xbf91248du)));r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).yyyy)+((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((r0).wwww,(r0).zzzz,(r0).yyyy));r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e5645e4u,0x3da06f26u,0xbf0531cau,0x00000000u)),uintBitsToFloat(uvec4(0x3e189efeu,0x3ddf8ca8u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue62.x;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u));r4.yz=nativeValue63.yz;
uint nativeUavAddress64=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r4).yyxz;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue65.xyzw;
uint nativeUavAddress66=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r1).xyzw;
uint nativeUavAddress67=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r2).xyzw;
vec4 nativeValue68=(r3).zzzz;r5.w=nativeValue68.w;
uint nativeUavAddress69=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r5).xyzw;
vec4 nativeValue70=(r3).wwww;r4.w=nativeValue70.w;
uint nativeUavAddress71=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r4).xzwx;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue72.yz;
uint nativeUavAddress73=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress73<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress73]=(r6).xyzw;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue74.zw;
uint nativeUavAddress75=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
