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
vec4 nativeValue11=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbfa34f72u,0xc051a7b9u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x40634f72u,0x3f800000u,0x00000000u)));r3.yz=nativeValue11.yz;
vec4 nativeValue12=((r3).xxxx)*((r3).xxxx);r3.x=nativeValue12.x;
vec4 nativeValue13=sourceSat(fma((r3).yyyy,(r3).xxxx,(r3).zzzz));r3.x=nativeValue13.x;
vec4 nativeValue14=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r3.x=nativeValue14.x;
vec4 nativeValue15=sourceSat((r1).wwww);r3.y=nativeValue15.y;
vec4 nativeValue16=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc393d1ceu,0x3e473e25u,0x00000000u,0xc038290fu)),uintBitsToFloat(uvec4(0x42a899c5u,0x3f92cd6cu,0x00000000u,0x3fc49cedu)));r4.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r3).yyyy)*((r3).yyyy);r3.z=nativeValue17.z;
vec4 nativeValue18=fma((r4).xyxx,(r3).zzzz,(r4).zwzz);r4.xy=nativeValue18.xy;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e503687u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue21.zw;
vec4 nativeValue22=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue22.zw;
vec4 nativeValue23=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue23.zw;
vec4 nativeValue24=fract((r4).zzzw);r4.zw=nativeValue24.zw;
vec4 nativeValue25=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue25.xy;
vec4 nativeValue26=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue26.xy;
vec4 nativeValue27=sourceSat(((r4).yyyy)+((r4).xxxx));r3.w=nativeValue27.w;
vec4 nativeValue28=fma((r3).wwww,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r3.w=nativeValue28.w;
vec4 nativeValue29=((r3).wwww)*((r3).xxxx);r3.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((C_cb0[7]).xxxx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r3.w=nativeValue30.w;
vec4 nativeValue31=fma((r3).wwww,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r3.w=nativeValue31.w;
vec4 nativeValue32=((r3).wwww)*((r3).xxxx);r4.z=nativeValue32.z;
vec4 nativeValue33=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc4fafc9du,0x41cf7faeu,0xbfdee1ceu,0x00000000u)),uintBitsToFloat(uvec4(0x43980d3bu,0xc1bb0676u,0x40a4618bu,0x00000000u)));r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r3).yyyy,uintBitsToFloat(uvec4(0xbea9ac9bu,0x4084cc83u,0xc0a2dd18u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f4af816u,0x3fd8d003u,0x00000000u)));r6.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r5).xyzx,(r3).zzzz,(r6).xyzx);r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3ed9999au,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=fract((r6).xyzx);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r5).xxxy)+((r5).xxxy);r3.xw=nativeValue43.xw;
vec4 nativeValue44=((r3).wwww)+((r3).xxxx);r3.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r4.w=nativeValue45.w;
vec4 nativeValue46=fma((r3).yyyy,uintBitsToFloat(uvec4(0x41505cb4u,0x3e73471fu,0xbea9ac9bu,0xbfcd0faeu)),uintBitsToFloat(uvec4(0xc102c3a4u,0x3ed98f1du,0x3f800000u,0x3f708605u)));r5.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((r5).xxyx,(r3).zzzz,(r5).zzwz);r3.xz=nativeValue47.xz;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3eb5c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r5).yyyz)+((r5).xxxy);r3.yw=nativeValue50.yw;
vec4 nativeValue51=((r3).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r3.yw=nativeValue51.yw;
vec4 nativeValue52=((r3).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r3.yw=nativeValue52.yw;
vec4 nativeValue53=fract((r3).yyyw);r3.yw=nativeValue53.yw;
vec4 nativeValue54=((r3).xzxx)*((r3).ywyy);r3.xy=nativeValue54.xy;
vec4 nativeValue55=((r3).xyxx)+((r3).xyxx);r3.xy=nativeValue55.xy;
vec4 nativeValue56=sourceSat(((r3).yyyy)+((r3).xxxx));r3.x=nativeValue56.x;
vec4 nativeValue57=((r3).xxxx)*(uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r3.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r5.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint((r5).xxxx)));r0.x=nativeValue59.x;
uint nativeUavAddress60=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r1).xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r1.xyz=nativeValue61.xyz;
uint nativeUavAddress62=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r2).xyzw;
vec4 nativeValue63=(r0).yzyy;r4.xy=nativeValue63.xy;
uint nativeUavAddress64=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r4).xyzw;
vec4 nativeValue65=(r0).wwww;r3.y=nativeValue65.y;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue66.zw;
uint nativeUavAddress67=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
