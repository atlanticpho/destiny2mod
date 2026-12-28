#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[166];
uniform vec4 C_cb12[13];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform samplerBuffer C_t2_load;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.x>=uint(textureSize(C_t2_load)))return C_t2_outOfBounds;return texelFetch(C_t2_load,int(address.x));}
uniform sampler2D C_t1_load;uniform int C_t1_mipCount;uniform vec4 C_t1_outOfBounds;
vec4 sourceLoad_t1(uvec4 address){if(address.w>=uint(C_t1_mipCount))return C_t1_outOfBounds;ivec2 extent=textureSize(C_t1_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t1_outOfBounds;return texelFetch(C_t1_load,ivec2(address.xy),int(address.w));}
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=sourceSat((r2).xxxx);r5.y=nativeValue13.y;
vec4 nativeValue14=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f0a2121u,0x40da2e8eu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0ba2e8eu)));r5.zw=nativeValue14.zw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f6d3a0cu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).zzwz)*((r6).xxyx);r5.yz=nativeValue21.yz;
vec4 nativeValue22=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue22.yz;
vec4 nativeValue23=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue23.y;
vec4 nativeValue24=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue24.y;
vec4 nativeValue25=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue25.y;
vec4 nativeValue26=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r5.y=nativeValue26.y;
vec4 nativeValue27=((r3).xxxx)+((r5).xxxx);r3.x=nativeValue27.x;
vec4 nativeValue28=((r4).xxxx)*((r3).xxxx);r6.w=nativeValue28.w;
vec4 nativeValue29=((C_cb0[163]).xxxx)*((C_cb0[164]).xxyz);r5.xzw=nativeValue29.xzw;
vec4 nativeValue30=fma((r5).xxzw,uintBitsToFloat(uvec4(0x3f400000u,0x00000000u,0x3f400000u,0x3f400000u)),(r1).xxyz);r5.xzw=nativeValue30.xzw;
vec4 nativeValue31=sourceSat((C_cb0[165]).xxxx);r7.x=nativeValue31.x;
vec4 nativeValue32=(-((r7).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue32.x;
vec4 nativeValue33=((r5).xxzw)*((r7).xxxx);r8.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r8).yyzw)*((C_cb0[150]).xxxx);r5.xzw=nativeValue34.xzw;
vec4 nativeValue35=fma((r8).yyzw,(C_cb0[150]).xxxx,(r0).yyzw);r7.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r3).yyyy)*((r7).xxxx);r3.y=nativeValue36.y;
vec4 nativeValue37=((r3).yyyy)*((C_cb0[165]).xxxx);r7.x=nativeValue37.x;
vec4 nativeValue38=fma((r7).xxxx,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue38.z;
vec4 nativeValue39=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r7.x=nativeValue39.x;
vec4 nativeValue40=sqrt((r7).xxxx);r7.x=nativeValue40.x;
vec4 nativeValue41=((r7).xxxx)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r9.x=nativeValue41.x;
vec4 nativeValue42=((r1).xyzx)/((r9).xxxx);r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r0).yzwy);r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r7).xxxx))*0xffffffffu);r7.x=nativeValue44.x;
vec4 nativeValue45=mix((r0).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r7).xxxx),uvec4(0u)));r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot(((r8).yzwy).xyz,((r8).yzwy).xyz));r7.x=nativeValue46.x;
vec4 nativeValue47=sqrt((r7).xxxx);r7.x=nativeValue47.x;
vec4 nativeValue48=((r7).xxxx)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r9.w=nativeValue48.w;
vec4 nativeValue49=((r8).yzwy)/((r9).wwww);r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r7).yzwy);r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r7).xxxx))*0xffffffffu);r7.x=nativeValue51.x;
vec4 nativeValue52=mix((r7).yzwy,(r10).xyzx,notEqual(floatBitsToUint((r7).xxxx),uvec4(0u)));r10.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue54.xyw;
vec4 nativeValue55=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue58.xyw;
vec4 nativeValue59=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue61.xy;
vec4 nativeValue62=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue62.xy;
vec4 nativeValue63=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue63.xy;
vec4 nativeValue64=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue64.xy;
vec4 nativeValue65=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue65.xy;
vec4 nativeValue66=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue66.xy;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue67.zw;
vec4 nativeValue68=sourceLoad_t1(floatBitsToUint((r11).xyww)).xyzw;r7.x=nativeValue68.x;
vec4 nativeValue69=fma((r7).xxxx,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r7.x=nativeValue69.x;
vec4 nativeValue70=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r7).xxxx);r7.x=nativeValue70.x;
vec4 nativeValue71=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue71.xy;
vec4 nativeValue72=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue72.xy;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue73.zw;
vec4 nativeValue74=sourceLoad_t1(floatBitsToUint((r12).xyww)).xyzw;r9.x=nativeValue74.x;
vec4 nativeValue75=fma((r9).xxxx,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r9.x=nativeValue75.x;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r9).xxxx);r9.x=nativeValue76.x;
vec4 nativeValue77=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r10.xyw=nativeValue77.xyw;
vec4 nativeValue78=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue78.xyw;
vec4 nativeValue79=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r9.y=nativeValue79.y;
vec4 nativeValue80=inversesqrt((r9).yyyy);r9.y=nativeValue80.y;
vec4 nativeValue81=((r9).yyyy)*((r10).xyxw);r10.xyw=nativeValue81.xyw;
vec4 nativeValue82=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r11.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r9.y=nativeValue84.y;
vec4 nativeValue85=inversesqrt((r9).yyyy);r9.y=nativeValue85.y;
vec4 nativeValue86=((r9).yyyy)*((r11).xyzx);r11.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r7).xxxx)+(-((r9).xxxx));r9.y=nativeValue87.y;
vec4 nativeValue88=vec4(dot(((r10).xywx).xyz,((r11).xyzx).xyz));r9.w=nativeValue88.w;
vec4 nativeValue89=(-((r9).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue89.w;
vec4 nativeValue90=(-((r9).zzzz))+((r7).xxxx);r7.x=nativeValue90.x;
vec4 nativeValue91=(-((r10).zzzz))+((r9).xxxx);r9.x=nativeValue91.x;
vec4 nativeValue92=((r7).xxxx)*((r9).xxxx);r9.z=nativeValue92.z;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan((r9).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.z=nativeValue93.z;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan(abs((r9).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r9.y=nativeValue94.y;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r9).yyyy))&(floatBitsToUint((r9).zzzz)));r9.y=nativeValue95.y;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan((r9).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r9.z=nativeValue96.z;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r9).zzzz))&(floatBitsToUint((r9).yyyy)));r9.y=nativeValue97.y;
vec4 nativeValue98=(abs((r7).xxxx))+(abs((r9).xxxx));r9.z=nativeValue98.z;
vec4 nativeValue99=(abs((r7).xxxx))/((r9).zzzz);r7.x=nativeValue99.x;
vec4 nativeValue100=((r1).wwww)+((C_cb0[22]).xxxx);r8.x=nativeValue100.x;
vec4 nativeValue101=vec4(dot(((r11).xyzx).xyz,((r8).yzwy).xyz));r1.w=nativeValue101.w;
vec4 nativeValue102=((r1).wwww)+((r1).wwww);r9.z=nativeValue102.z;
vec4 nativeValue103=fma(-((r9).zzzz),(r11).xyzx,(r8).yzwy);r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r5).yyyy)*((r10).xxyz);r10.yzw=nativeValue104.yzw;
vec4 nativeValue105=fma((r7).xxxx,(r5).xzwx,(r0).yzwy);r5.xyz=nativeValue105.xyz;
vec4 nativeValue106=(-((r7).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue106.w;
vec4 nativeValue107=((r5).wwww)*((r10).yzwy);r12.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r12).xyzx,(C_cb0[22]).xxxx,(r5).xyzx);r5.xyz=nativeValue108.xyz;
vec4 nativeValue109=mix((r7).yzwy,(r5).xyzx,notEqual(floatBitsToUint((r9).yyyy),uvec4(0u)));r5.xyz=nativeValue109.xyz;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.x=nativeValue110.x;
vec4 nativeValue111=mix((r8).yzwx,(r10).yzwx,notEqual(floatBitsToUint((r9).yyyy),uvec4(0u)));r7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan(abs((r9).xxxx),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r5.w=nativeValue112.w;
vec4 nativeValue113=fma(-((r1).wwww),(r11).xxyz,(r8).yyzw);r9.yzw=nativeValue113.yzw;
vec4 nativeValue114=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r8.x=nativeValue114.x;
vec4 nativeValue115=inversesqrt((r8).xxxx);r8.x=nativeValue115.x;
vec4 nativeValue116=((r8).xxxx)*((r9).yyzw);r9.yzw=nativeValue116.yzw;
vec4 nativeValue117=vec4(dot(((r9).yzwy).xyz,((r8).yzwy).xyz));r8.x=nativeValue117.x;
vec4 nativeValue118=((r8).xxxx)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r8.y=nativeValue118.y;
vec4 nativeValue119=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu))))*0xffffffffu);r1.w=nativeValue119.w;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r5).wwww))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue120.w;
vec4 nativeValue121=uintBitsToFloat(uvec4(lessThan((r8).xxxx,uintBitsToFloat(uvec4(0x3d888889u,0x3d888889u,0x3d888889u,0x3d888889u))))*0xffffffffu);r8.x=nativeValue121.x;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r5).wwww))&(floatBitsToUint((r8).xxxx)));r5.w=nativeValue122.w;
vec4 nativeValue123=mix((r8).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r8.x=nativeValue123.x;
vec4 nativeValue124=((r8).xxxx)*((r9).yzwy);r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=mix((r7).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=(-((r5).xxyz))+((C_cb12[7]).xxyz);r9.yzw=nativeValue126.yzw;
vec4 nativeValue127=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r8.w=nativeValue127.w;
vec4 nativeValue128=inversesqrt((r8).wwww);r8.w=nativeValue128.w;
vec4 nativeValue129=((r8).wwww)*((r9).yyzw);r9.yzw=nativeValue129.yzw;
vec4 nativeValue130=(-((r9).xxxx))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r8.w=nativeValue130.w;
vec4 nativeValue131=fma((r9).yzwy,(r8).wwww,(r0).yzwy);r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r8).xyzx,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=mix((r5).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r5.xyz=nativeValue133.xyz;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r5).wwww)));r1.w=nativeValue134.w;
vec4 nativeValue135=mix((r5).xyzx,(r0).yzwy,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue135.xyz;
vec4 nativeValue136=mix((r8).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue137.x;
uint nativeUavAddress138=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r7).xyzw;
vec4 nativeValue139=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue139.xyzw;
uint nativeUavAddress140=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r6).xyzw;
uint nativeUavAddress141=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r3).xyzw;
uint nativeUavAddress142=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r4).xyzw;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue143.yzw;
uint nativeUavAddress144=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
