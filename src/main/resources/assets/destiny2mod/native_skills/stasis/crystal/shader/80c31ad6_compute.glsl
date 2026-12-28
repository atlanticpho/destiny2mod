#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[160];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).wxyz;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r5).xxxx));r5.x=nativeValue13.x;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r5.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue15.x;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r5.y=nativeValue16.y;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r5).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.z=nativeValue18.z;
vec4 nativeValue19=intBitsToFloat(sourceFtoi((r5).yyzy));r5.yz=nativeValue19.yz;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r5).zzzz))+(floatBitsToUint((r5).yyyy)));r5.y=nativeValue20.y;
vec4 nativeValue21=((C_cb0[22]).xxxx)/((r4).xxxx);r5.z=nativeValue21.z;
vec4 nativeValue22=sourceSat((r2).wxzw);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r6).xxyy,uintBitsToFloat(uvec4(0x3f235665u,0x40260dd8u,0x3eeaeafbu,0x40822225u)),uintBitsToFloat(uvec4(0x00000000u,0xbfcc1bb0u,0x00000000u,0xc044444au)));r7.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f50a3d7u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue25.xyw;
vec4 nativeValue26=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue28.xyz;
vec4 nativeValue29=fract((r8).xyzx);r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r7).xxxy)*((r8).xxxy);r6.xw=nativeValue30.xw;
vec4 nativeValue31=((r6).xxxw)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r6.xw=nativeValue31.xw;
vec4 nativeValue32=((r6).wwww)+((r6).xxxx);r5.w=nativeValue32.w;
vec4 nativeValue33=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).wwww);r5.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).wwww));r5.w=nativeValue34.w;
vec4 nativeValue35=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r5.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f59999au,0x00000000u,0x3f800000u))))*0xffffffffu);r6.xyw=nativeValue36.xyw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r6).xyxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue37.xyw;
vec4 nativeValue38=((r6).ywwy)+((r6).xywx);r8.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=fract((r8).xyzx);r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r7).zwzz)*((r8).xyxx);r6.xy=nativeValue42.xy;
vec4 nativeValue43=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue43.xy;
vec4 nativeValue44=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue44.x;
vec4 nativeValue45=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx));r6.x=nativeValue46.x;
vec4 nativeValue47=sourceSat((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=fma((r1).xxxx,uintBitsToFloat(uvec4(0xbe27a744u,0xc2181bf1u,0xc0021084u,0xc2d2c2afu)),uintBitsToFloat(uvec4(0x3f95de59u,0x42db6788u,0x3f800000u,0x4206d241u)));r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r1).xxxx)*((r1).xxxx);r6.y=nativeValue49.y;
vec4 nativeValue50=fma((r7).xyxx,(r6).yyyy,(r7).zwzz);r7.xy=nativeValue50.xy;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f666666u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r8).yyyz)+((r8).xxxy);r7.zw=nativeValue53.zw;
vec4 nativeValue54=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue54.zw;
vec4 nativeValue55=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue55.zw;
vec4 nativeValue56=fract((r7).zzzw);r7.zw=nativeValue56.zw;
vec4 nativeValue57=((r7).xyxx)*((r7).zwzz);r7.xy=nativeValue57.xy;
vec4 nativeValue58=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue58.xy;
vec4 nativeValue59=sourceSat(((r7).yyyy)+((r7).xxxx));r6.w=nativeValue59.w;
vec4 nativeValue60=fma((r6).xxxx,uintBitsToFloat(uvec4(0x43c80000u,0x43c80000u,0x43c80000u,0x43c80000u)),uintBitsToFloat(uvec4(0x42c60000u,0x42c60000u,0x42c60000u,0x42c60000u)));r6.x=nativeValue60.x;
vec4 nativeValue61=fma((r6).wwww,(r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue61.x;
vec4 nativeValue62=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f30a340u,0xc103a006u,0xbfe66666u,0xc1a54e71u)),uintBitsToFloat(uvec4(0x3e03a711u,0x41b52429u,0x3f800000u,0x40c7e929u)));r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r7).xxxy,(r6).yyyy,(r7).zzzw);r6.yw=nativeValue63.yw;
vec4 nativeValue64=uintBitsToFloat(uvec4(greaterThanEqual((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f48f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue66.xy;
vec4 nativeValue67=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue67.xy;
vec4 nativeValue68=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue68.xy;
vec4 nativeValue69=fract((r7).xyxx);r7.xy=nativeValue69.xy;
vec4 nativeValue70=((r6).yyyw)*((r7).xxxy);r6.yw=nativeValue70.yw;
vec4 nativeValue71=((r6).yyyw)+((r6).yyyw);r6.yw=nativeValue71.yw;
vec4 nativeValue72=sourceSat(((r6).wwww)+((r6).yyyy));r6.y=nativeValue72.y;
vec4 nativeValue73=fma((r6).yyyy,uintBitsToFloat(uvec4(0x425c0000u,0x425c0000u,0x425c0000u,0x425c0000u)),uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r6.y=nativeValue73.y;
vec4 nativeValue74=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue74.x;
vec4 nativeValue75=fma((r1).xxxx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r1.x=nativeValue75.x;
vec4 nativeValue76=sourceSat((r3).xxxx);r6.w=nativeValue76.w;
vec4 nativeValue77=fma((r6).wwww,uintBitsToFloat(uvec4(0x43106c4fu,0x3eab89d7u,0xc0000000u,0xbebfd8aeu)),uintBitsToFloat(uvec4(0xc21d89d9u,0xbe62c4d6u,0x3f800000u,0x3e85b142u)));r7.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r6).wwww)*((r6).wwww);r8.x=nativeValue78.x;
vec4 nativeValue79=fma((r7).xyxx,(r8).xxxx,(r7).zwzz);r7.xy=nativeValue79.xy;
vec4 nativeValue80=uintBitsToFloat(uvec4(greaterThanEqual((r6).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e4ccccdu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r8).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r8).yyyz)+((r8).xxxy);r7.zw=nativeValue82.zw;
vec4 nativeValue83=((r7).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r7.zw=nativeValue83.zw;
vec4 nativeValue84=((r7).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r7.zw=nativeValue84.zw;
vec4 nativeValue85=fract((r7).zzzw);r7.zw=nativeValue85.zw;
vec4 nativeValue86=((r7).xyxx)*((r7).zwzz);r7.xy=nativeValue86.xy;
vec4 nativeValue87=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue87.xy;
vec4 nativeValue88=sourceSat(((r7).yyyy)+((r7).xxxx));r6.w=nativeValue88.w;
vec4 nativeValue89=fma((r6).zzzz,uintBitsToFloat(uvec4(0x3fcf52ebu,0x3f28aea7u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eaea2b1u,0x00000000u,0x00000000u)));r7.xy=nativeValue89.xy;
vec4 nativeValue90=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3eb5c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue91.xyw;
vec4 nativeValue92=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=fract((r8).xyzx);r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue96.xy;
vec4 nativeValue97=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue97.xy;
vec4 nativeValue98=((r7).yyyy)+((r7).xxxx);r6.z=nativeValue98.z;
vec4 nativeValue99=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).zzzz);r6.z=nativeValue99.z;
vec4 nativeValue100=fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).zzzz);r6.z=nativeValue100.z;
vec4 nativeValue101=sourceMin((r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue101.z;
vec4 nativeValue102=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue102.z;
vec4 nativeValue103=((r3).xxxx)+((r5).zzzz);r3.x=nativeValue103.x;
vec4 nativeValue104=((r4).xxxx)*((r3).xxxx);r7.w=nativeValue104.w;
vec4 nativeValue105=fma((r0).yzwy,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r1).xxxx)*((r8).xyzx);r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r8).xyzx,(C_cb0[22]).xxxx,(r1).yzwy);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=(-((r0).zyzz))+((C_cb0[139]).yxyy);r9.xy=nativeValue110.xy;
vec4 nativeValue111=((r9).xyxx)*((C_cb0[139]).wzww);r9.xy=nativeValue111.xy;
vec4 nativeValue112=textureLod(C_t2_s2,((r9).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=textureLod(C_t3_s2,((r9).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r9.xyz=nativeValue113.xyz;
vec4 nativeValue114=sourceMax((r9).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.x=nativeValue114.x;
vec4 nativeValue115=((r10).xyzw)/((r1).xxxx);r10.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r9).yyyy)/((r1).xxxx);r1.x=nativeValue116.x;
vec4 nativeValue117=(-((r0).yyzw))+((r10).xxyz);r9.yzw=nativeValue117.yzw;
vec4 nativeValue118=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r5.z=nativeValue118.z;
vec4 nativeValue119=sqrt((r5).zzzz);r5.z=nativeValue119.z;
vec4 nativeValue120=sourceMax((r5).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r5.z=nativeValue120.z;
vec4 nativeValue121=sourceMax((r10).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r8.w=nativeValue121.w;
vec4 nativeValue122=((r5).zzzz)/((r8).wwww);r8.w=nativeValue122.w;
vec4 nativeValue123=sourceMin((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue123.w;
vec4 nativeValue124=(-((r8).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue124.w;
vec4 nativeValue125=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.x=nativeValue125.x;
vec4 nativeValue126=log2((r8).wwww);r8.w=nativeValue126.w;
vec4 nativeValue127=((r1).xxxx)*((r8).wwww);r1.x=nativeValue127.x;
vec4 nativeValue128=exp2((r1).xxxx);r1.x=nativeValue128.x;
vec4 nativeValue129=((r1).xxxx)*((r9).xxxx);r1.x=nativeValue129.x;
vec4 nativeValue130=((r9).yzwy)/((r5).zzzz);r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r1).xxxx)*((r9).xyzx);r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r9).xyzx)*((C_cb0[22]).xxxx);r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue133.xyz;
vec4 nativeValue134=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).zywz);r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r9).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).ywzy);r10.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yzxy,(r10).xyzx,-((r9).xyzx));r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).wzyw);r10.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r10).xyzx,(r9).xyzx);r9.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).xxxx,(C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx,(r9).xyzx);r9.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r9).yyyy)*((C_cb0[26]).zxyz);r10.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((C_cb0[25]).zxzy,(r9).xxxx,(r10).xyxz);r9.xyw=nativeValue142.xyw;
vec4 nativeValue143=fma((C_cb0[27]).zxyz,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue143.xyz;
vec4 nativeValue144=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r5).x)+0]).yyyy);r10.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r5).x)+0]).xxxx,(r10).xyzx);r10.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r5).x)+0]).zzzz,(r10).xyzx);r10.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r10).xyzx)+((C_cb0[28]).yzxy);r10.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r0).zwyz)+(-((r10).xyzx));r10.xyz=nativeValue148.xyz;
vec4 nativeValue149=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r1.x=nativeValue149.x;
vec4 nativeValue150=sqrt((r1).xxxx);r1.x=nativeValue150.x;
vec4 nativeValue151=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.x=nativeValue151.x;
vec4 nativeValue152=((r6).yyyy)*((C_cb0[22]).xxxx);r5.x=nativeValue152.x;
vec4 nativeValue153=vec4(dot((-((r10).xyzx)).xyz,(-((r10).xyzx)).xyz));r5.z=nativeValue153.z;
vec4 nativeValue154=inversesqrt((r5).zzzz);r5.z=nativeValue154.z;
vec4 nativeValue155=((r5).zzzz)*(-((r10).zxyz));r11.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r5).xxxx)*((r11).xyzx);r11.xyz=nativeValue156.xyz;
vec4 nativeValue157=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xxxx))*0xffffffffu);r5.x=nativeValue157.x;
vec4 nativeValue158=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue158.x;
vec4 nativeValue159=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r5).xxxx)))+(floatBitsToUint((r1).xxxx)));r1.x=nativeValue159.x;
vec4 nativeValue160=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xxxx))));r1.x=nativeValue160.x;
vec4 nativeValue161=((r9).xyzx)*((r10).xyzx);r12.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r9).zxyz,(r10).yzxy,-((r12).xyzx));r9.xyz=nativeValue162.xyz;
vec4 nativeValue163=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.x=nativeValue163.x;
vec4 nativeValue164=inversesqrt((r5).xxxx);r5.x=nativeValue164.x;
vec4 nativeValue165=((r5).xxxx)*((r9).xyzx);r9.xyz=nativeValue165.xyz;
vec4 nativeValue166=((r6).xxxx)*((C_cb0[22]).xxxx);r5.x=nativeValue166.x;
vec4 nativeValue167=((r5).xxxx)*((r9).xyzx);r9.xyz=nativeValue167.xyz;
vec4 nativeValue168=fma((r11).xyzx,(r1).xxxx,(r9).xyzx);r9.xyz=nativeValue168.xyz;
vec4 nativeValue169=((r1).yzwy)+((r9).xyzx);r1.xyz=nativeValue169.xyz;
vec4 nativeValue170=(-((r8).xyzx))+((r1).xyzx);r1.xyz=nativeValue170.xyz;
vec4 nativeValue171=fma((r6).wwww,(r1).xyzx,(r8).xyzx);r1.xyz=nativeValue171.xyz;
vec4 nativeValue172=((r5).wwww)*((C_cb0[158]).xxyz);r5.xzw=nativeValue172.xzw;
vec4 nativeValue173=fma((r5).xzwx,(C_cb0[157]).xxxx,(r1).xyzx);r1.xyz=nativeValue173.xyz;
vec4 nativeValue174=sourceSat(((r6).zzzz)*((C_cb0[159]).xxxx));r1.w=nativeValue174.w;
vec4 nativeValue175=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue175.w;
vec4 nativeValue176=((r1).wwww)*((r1).xyzx);r7.xyz=nativeValue176.xyz;
vec4 nativeValue177=fma((r7).xyzx,(C_cb0[137]).xxxx,(r0).yzwy);r1.xyz=nativeValue177.xyz;
vec4 nativeValue178=sourceSat((uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb0[159]).xxxx));r0.y=nativeValue178.y;
vec4 nativeValue179=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue179.y;
vec4 nativeValue180=((r0).yyyy)*((r3).yyyy);r3.y=nativeValue180.y;
vec4 nativeValue181=((r3).yyyy)*((C_cb0[159]).xxxx);r0.y=nativeValue181.y;
vec4 nativeValue182=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue182.z;
vec4 nativeValue183=((r1).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx));r0.yzw=nativeValue183.yzw;
vec4 nativeValue184=fma((r1).yzxy,-((C_cb9[int(floatBitsToInt(r5).y)+32]).zxyz),-((r0).yzwy));r6.xyz=nativeValue184.xyz;
vec4 nativeValue185=vec4(dot(((r1).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx)).xyz));r0.y=nativeValue185.y;
vec4 nativeValue186=-((r0).yyyy);r6.w=nativeValue186.w;
vec4 nativeValue187=((r1).xyzx)*((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww);r8.xyz=nativeValue187.xyz;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue188.w;
vec4 nativeValue189=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue189.xyzw;
vec4 nativeValue190=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r5).y)+32]).zzxy);r0.yzw=nativeValue190.yzw;
vec4 nativeValue191=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue191.yzw;
vec4 nativeValue192=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue192.yzw;
vec4 nativeValue193=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r5).y)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue193.yzw;
vec4 nativeValue194=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).y)+0]).xxyz);r0.yzw=nativeValue194.yzw;
vec4 nativeValue195=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue195.yzw;
vec4 nativeValue196=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue196.y;
vec4 nativeValue197=sqrt((r0).yyyy);r1.w=nativeValue197.w;
vec4 nativeValue198=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue198.x;
uint nativeUavAddress199=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress199<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress199]=(r7).xyzw;
vec4 nativeValue200=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue200.xyzw;
uint nativeUavAddress201=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress201<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress201]=(r1).xyzw;
uint nativeUavAddress202=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress202<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress202]=(r3).xyzw;
uint nativeUavAddress203=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress203<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress203]=(r4).xyzw;
uint nativeUavAddress204=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress204<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress204]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
