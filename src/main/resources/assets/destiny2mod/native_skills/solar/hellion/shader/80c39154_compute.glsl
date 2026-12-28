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
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yzxw;r2.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbfa34f72u,0xc051a7b9u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40634f72u,0x3f800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue13.xy;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(fma((r5).xxxx,(r0).yyyy,(r5).yyyy));r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3cccccccu,0x3cccccccu,0x3cccccccu,0x3cccccccu)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat((r1).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0xc393d1ceu,0x3e473e25u,0x00000000u,0xc038290fu)),uintBitsToFloat(uvec4(0x42a899c5u,0x3f92cd6cu,0x00000000u,0x3fc49cedu)));r5.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r0).wwww)*((r0).wwww);r6.x=nativeValue19.x;
vec4 nativeValue20=fma((r5).xyxx,(r6).xxxx,(r5).zwzz);r5.xy=nativeValue20.xy;
vec4 nativeValue21=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e503687u,0x3f800000u))))*0xffffffffu);r6.yzw=nativeValue21.yzw;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r6).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r6).zzzw)+((r6).yyyz);r5.zw=nativeValue23.zw;
vec4 nativeValue24=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue24.zw;
vec4 nativeValue25=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue25.zw;
vec4 nativeValue26=fract((r5).zzzw);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue27.xy;
vec4 nativeValue28=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue28.xy;
vec4 nativeValue29=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue29.x;
vec4 nativeValue30=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue30.y;
vec4 nativeValue31=sourceSat(fma((C_cb0[2]).yyyy,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0xbf19999au,0xbf19999au))));r5.x=nativeValue31.x;
vec4 nativeValue32=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r5.x=nativeValue32.x;
vec4 nativeValue33=((r0).yyyy)*((r5).xxxx);r5.z=nativeValue33.z;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0xc19f50b4u,0x41582499u,0xbea9ac9bu,0x419963abu)),uintBitsToFloat(uvec4(0x416996c4u,0xc1eef5b5u,0x00000000u,0xc034021du)));r7.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r7).xyxx,(r6).xxxx,(r7).zwzz);r6.xy=nativeValue35.xy;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3efae148u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).yyyz)+((r7).xxxy);r0.yw=nativeValue38.yw;
vec4 nativeValue39=((r0).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue39.yw;
vec4 nativeValue40=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue40.yw;
vec4 nativeValue41=fract((r0).yyyw);r0.yw=nativeValue41.yw;
vec4 nativeValue42=((r6).xxxy)*((r0).yyyw);r0.yw=nativeValue42.yw;
vec4 nativeValue43=((r0).yyyw)+((r0).yyyw);r0.yw=nativeValue43.yw;
vec4 nativeValue44=sourceSat(((r0).wwww)+((r0).yyyy));r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*(uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=sourceSat((r2).zzzz);r0.w=nativeValue46.w;
vec4 nativeValue47=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e16f976u,0x40f1745cu,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0b8a78fu,0x3f000000u,0x00000000u)));r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f47ae14u,0x3f63d70au,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=fract((r7).xyzx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue55.xy;
vec4 nativeValue56=((r6).yyyy)+((r6).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue58.w;
vec4 nativeValue59=fma((r0).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).wwww)*((r0).yyyy);r5.w=nativeValue60.w;
uint nativeUavAddress61=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r1).xyzw;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue62.yzw;
uint nativeUavAddress63=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r3).xyzw;
vec4 nativeValue64=(r4).xyxx;r5.xy=nativeValue64.xy;
uint nativeUavAddress65=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r5).xyzw;
vec4 nativeValue66=(r4).zwzz;r2.xy=nativeValue66.xy;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue67.w;
uint nativeUavAddress68=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
