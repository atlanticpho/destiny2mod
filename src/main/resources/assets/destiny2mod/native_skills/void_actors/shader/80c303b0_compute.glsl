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
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceSat((r0).wwww);r3.x=nativeValue10.x;
vec4 nativeValue11=fma((r3).xxxx,uintBitsToFloat(uvec4(0xbfa34f72u,0x3e99999au,0xc051a7b9u,0x00000000u)),uintBitsToFloat(uvec4(0x40634f72u,0x3e4ccccdu,0x3f800000u,0x00000000u)));r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=((r3).xxxx)*((r3).xxxx);r3.y=nativeValue12.y;
vec4 nativeValue13=sourceSat(fma((r4).xxxx,(r3).yyyy,(r4).zzzz));r3.y=nativeValue13.y;
vec4 nativeValue14=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.y=nativeValue14.y;
vec4 nativeValue15=sourceSat((r1).wwww);r3.z=nativeValue15.z;
vec4 nativeValue16=fma((r3).zzzz,uintBitsToFloat(uvec4(0xc36de7c6u,0xbf7f1487u,0x00000000u,0x3e47021du)),uintBitsToFloat(uvec4(0x42911f4eu,0xbe322a6fu,0x00000000u,0x3f79de9cu)));r5.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r3).zzzz)*((r3).zzzz);r3.w=nativeValue17.w;
vec4 nativeValue18=fma((r5).xyxx,(r3).wwww,(r5).zwzz);r5.xy=nativeValue18.xy;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue21.zw;
vec4 nativeValue22=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue22.zw;
vec4 nativeValue23=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue23.zw;
vec4 nativeValue24=fract((r5).zzzw);r5.zw=nativeValue24.zw;
vec4 nativeValue25=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue25.xy;
vec4 nativeValue26=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue26.xy;
vec4 nativeValue27=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue27.x;
vec4 nativeValue28=((r3).yyyy)*((r5).xxxx);r3.y=nativeValue28.y;
vec4 nativeValue29=((r3).yyyy)*(uintBitsToFloat(uvec4(0x3b449ba6u,0x3b449ba6u,0x3b449ba6u,0x3b449ba6u)));r4.z=nativeValue29.z;
vec4 nativeValue30=fma((r3).zzzz,uintBitsToFloat(uvec4(0xc2ef941cu,0x435fcf9au,0xbeb6d86fu,0x3e0924afu)),uintBitsToFloat(uvec4(0x42374d3du,0xc36b8960u,0x3fc540e6u,0xbf91248du)));r5.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4298efa8u,0xc000afbcu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0dcd643u,0x3f53a95du,0x00000000u)));r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r3).wwww)*((r5).wwww);r3.y=nativeValue32.y;
vec4 nativeValue33=fma((r5).xyzx,(r3).wwww,(r6).xyzx);r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e8293d1u,0x3ee112dcu,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r6).xyzx);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue41.xy;
vec4 nativeValue42=((r5).yyyy)+((r5).xxxx);r3.w=nativeValue42.w;
vec4 nativeValue43=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).wwww));r4.w=nativeValue43.w;
vec4 nativeValue44=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3e6010c7u,0x40832897u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc046512fu,0x00000000u,0x00000000u)));r5.xy=nativeValue44.xy;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f4c74dau,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue46.xyw;
vec4 nativeValue47=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=fract((r6).xyzx);r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r5).xxxy)*((r6).xxxy);r3.xw=nativeValue51.xw;
vec4 nativeValue52=((r3).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r3.xw=nativeValue52.xw;
vec4 nativeValue53=((r3).wwww)+((r3).xxxx);r3.x=nativeValue53.x;
vec4 nativeValue54=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx);r3.x=nativeValue54.x;
vec4 nativeValue55=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r3).xxxx));r3.x=nativeValue55.x;
vec4 nativeValue56=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3eccccccu,0x3eccccccu,0x3eccccccu,0x3eccccccu)),uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r3.x=nativeValue56.x;
vec4 nativeValue57=((r3).xxxx)*(uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r5.x=nativeValue57.x;
vec4 nativeValue58=sourceSat(fma((r3).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.x=nativeValue58.x;
vec4 nativeValue59=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3e5645e4u,0x3da06f26u,0xbf0531cau,0x00000000u)),uintBitsToFloat(uvec4(0x3e189efeu,0x3ddf8ca8u,0x3f800000u,0x00000000u)));r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue60.x;
uint nativeUavAddress61=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r1).xyzw;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue62.xyzw;
uint nativeUavAddress63=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r2).xyzw;
vec4 nativeValue64=(r0).yyyy;r3.w=nativeValue64.w;
uint nativeUavAddress65=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r3).xyzw;
vec4 nativeValue66=(r0).zzzz;r4.x=nativeValue66.x;
uint nativeUavAddress67=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r4).xyzw;
vec4 nativeValue68=(r0).wwww;r5.y=nativeValue68.y;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.zw=nativeValue69.zw;
uint nativeUavAddress70=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
