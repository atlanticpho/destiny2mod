#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[176];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t3_s1;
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xzwy;r0.yz=nativeValue9.yz;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue12.w;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r5).xxxx))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.x=nativeValue15.x;
vec4 nativeValue16=intBitsToFloat(sourceFtoi((r5).xxxx));r5.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r5).xxxx)));r0.w=nativeValue17.w;
vec4 nativeValue18=((C_cb0[22]).xxxx)/((r4).zzzz);r5.x=nativeValue18.x;
vec4 nativeValue19=sourceSat((r2).xxzx);r5.yz=nativeValue19.yz;
vec4 nativeValue20=fma((r5).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f199999u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3e99999au,0x00000000u)));r5.yz=nativeValue20.yz;
vec4 nativeValue21=sourceSat((r4).wwww);r5.w=nativeValue21.w;
vec4 nativeValue22=fma((r5).wwww,uintBitsToFloat(uvec4(0xbf666666u,0xbf666666u,0xbf666666u,0xbf666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue22.w;
vec4 nativeValue23=sourceSat((r3).wwww);r6.x=nativeValue23.x;
vec4 nativeValue24=(-((r6).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue24.x;
vec4 nativeValue25=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc2c70000u,0xc2c70000u,0xc2c70000u,0xc2c70000u)),uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r6.x=nativeValue25.x;
vec4 nativeValue26=((r0).yyyy)+((r5).xxxx);r7.z=nativeValue26.z;
vec4 nativeValue27=((r4).zzzz)*((r7).zzzz);r7.x=nativeValue27.x;
vec4 nativeValue28=((r3).xwyz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x3f000000u,0x3f000000u)));r8.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=textureLod(C_t3_s1,((r8).xzwx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r6.yzw=nativeValue29.yzw;
vec4 nativeValue30=fma((r6).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r6).yyzw)*((C_cb0[4]).zzzz);r6.yzw=nativeValue31.yzw;
vec4 nativeValue32=fma((r6).yyzw,(C_cb0[22]).xxxx,(r1).xxyz);r6.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r5).yyyy)*((C_cb0[174]).xyzx);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r9).xxyz,(C_cb0[173]).xxxx,(r6).yyzw);r6.yzw=nativeValue34.yzw;
vec4 nativeValue35=sourceSat((C_cb0[175]).xxxx);r0.y=nativeValue35.y;
vec4 nativeValue36=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).yyyy)*((r6).yyzw);r6.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((r6).yzwy,(C_cb0[155]).xxxx,(r3).xyzx);r9.xyz=nativeValue38.xyz;
vec4 nativeValue39=sourceSat(((r6).xxxx)*((C_cb0[175]).xxxx));r0.y=nativeValue39.y;
vec4 nativeValue40=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)*((r0).zzzz);r7.w=nativeValue41.w;
vec4 nativeValue42=((r7).wwww)*((C_cb0[175]).xxxx);r0.y=nativeValue42.y;
vec4 nativeValue43=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue43.x;
vec4 nativeValue44=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue44.y;
vec4 nativeValue45=sqrt((r0).yyyy);r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue46.z;
vec4 nativeValue47=((r1).xyzx)/((r0).zzzz);r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue49.y;
vec4 nativeValue50=mix((r3).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((r6).yzwy).xyz,((r6).yzwy).xyz));r0.y=nativeValue51.y;
vec4 nativeValue52=sqrt((r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r5.xy=nativeValue53.xy;
vec4 nativeValue54=((r6).yzwy)/((r5).xxxx);r11.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r9).xyzx);r11.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue56.z;
vec4 nativeValue57=mix((r9).xyzx,(r11).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r11.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r10).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((C_cb12[0]).xyxw,(r10).xxxx,(r12).xyxz);r10.xyw=nativeValue59.xyw;
vec4 nativeValue60=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r11).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((C_cb12[0]).xyxw,(r11).xxxx,(r12).xyxz);r11.xyw=nativeValue63.xyw;
vec4 nativeValue64=fma((C_cb12[2]).xywx,(r11).zzzz,(r11).xywx);r11.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r11).xyzx)+((C_cb12[3]).xywx);r11.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r10).xxxy)/((r10).zzzz);r8.zw=nativeValue66.zw;
vec4 nativeValue67=fma((r8).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r8.zw=nativeValue67.zw;
vec4 nativeValue68=((r11).xyxx)/((r11).zzzz);r10.xy=nativeValue68.xy;
vec4 nativeValue69=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue69.xy;
vec4 nativeValue70=((r8).zzzw)*((C_cb12[12]).xxxy);r8.zw=nativeValue70.zw;
vec4 nativeValue71=intBitsToFloat(sourceFtoi((r8).zwzz));r12.xy=nativeValue71.xy;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue72.zw;
vec4 nativeValue73=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzxw;r0.z=nativeValue73.z;
vec4 nativeValue74=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue74.z;
vec4 nativeValue75=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue75.z;
vec4 nativeValue76=((r10).xxxy)*((C_cb12[12]).xxxy);r8.zw=nativeValue76.zw;
vec4 nativeValue77=intBitsToFloat(sourceFtoi((r8).zwzz));r13.xy=nativeValue77.xy;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue78.zw;
vec4 nativeValue79=sourceLoad_t1(floatBitsToUint((r13).xyww)).xyzw;r5.x=nativeValue79.x;
vec4 nativeValue80=fma((r5).xxxx,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r5.x=nativeValue80.x;
vec4 nativeValue81=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).xxxx);r5.x=nativeValue81.x;
vec4 nativeValue82=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue82.xyw;
vec4 nativeValue83=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue83.xyw;
vec4 nativeValue84=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r6.x=nativeValue84.x;
vec4 nativeValue85=inversesqrt((r6).xxxx);r6.x=nativeValue85.x;
vec4 nativeValue86=((r6).xxxx)*((r10).xyxw);r10.xyw=nativeValue86.xyw;
vec4 nativeValue87=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xywz;r11.xyw=nativeValue87.xyw;
vec4 nativeValue88=fma((r11).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r11.xyw=nativeValue88.xyw;
vec4 nativeValue89=vec4(dot(((r11).xywx).xyz,((r11).xywx).xyz));r6.x=nativeValue89.x;
vec4 nativeValue90=inversesqrt((r6).xxxx);r6.x=nativeValue90.x;
vec4 nativeValue91=((r6).xxxx)*((r11).xyxw);r11.xyw=nativeValue91.xyw;
vec4 nativeValue92=((r0).zzzz)+(-((r5).xxxx));r6.x=nativeValue92.x;
vec4 nativeValue93=vec4(dot(((r10).xywx).xyz,((r11).xywx).xyz));r8.z=nativeValue93.z;
vec4 nativeValue94=(-((r8).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.z=nativeValue94.z;
vec4 nativeValue95=(-((r10).zzzz))+((r0).zzzz);r0.z=nativeValue95.z;
vec4 nativeValue96=(-((r11).zzzz))+((r5).xxxx);r5.x=nativeValue96.x;
vec4 nativeValue97=((r0).zzzz)*((r5).xxxx);r0.z=nativeValue97.z;
vec4 nativeValue98=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue98.z;
vec4 nativeValue99=uintBitsToFloat(uvec4(lessThan(abs((r6).xxxx),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r6.x=nativeValue99.x;
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r6).xxxx)));r0.z=nativeValue100.z;
vec4 nativeValue101=uintBitsToFloat(uvec4(lessThan((r8).zzzz,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r6.x=nativeValue101.x;
vec4 nativeValue102=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r6).xxxx)));r0.z=nativeValue102.z;
vec4 nativeValue103=((r1).wwww)+((C_cb0[22]).xxxx);r10.x=nativeValue103.x;
vec4 nativeValue104=((r6).yzwy)/((r5).yyyy);r12.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((r11).xywx).xyz,((r12).xyzx).xyz));r1.w=nativeValue105.w;
vec4 nativeValue106=((r1).wwww)+((r1).wwww);r5.y=nativeValue106.y;
vec4 nativeValue107=fma(-((r5).yyyy),(r11).xywx,(r12).xyzx);r13.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma(-((r1).wwww),(r11).xywx,(r12).xyzx);r12.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((r12).xyzx).xyz,((r12).xyzx).xyz));r1.w=nativeValue109.w;
vec4 nativeValue110=inversesqrt((r1).wwww);r1.w=nativeValue110.w;
vec4 nativeValue111=fma((r12).xyzx,(r1).wwww,-((r13).xyzx));r12.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r12).xyzx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),(r13).xyzx);r12.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot(((r12).xyzx).xyz,((r12).xyzx).xyz));r1.w=nativeValue113.w;
vec4 nativeValue114=inversesqrt((r1).wwww);r1.w=nativeValue114.w;
vec4 nativeValue115=((r1).wwww)*((r12).xyzx);r12.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r0).yyyy)*((r12).xyzx);r12.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x00000000u)));r12.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r12).xyzx,(C_cb0[22]).xxxx,(r3).xyzx);r13.xyz=nativeValue118.xyz;
vec4 nativeValue119=mix((r9).xyzx,(r13).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=mix((r6).yzwy,(r12).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r12.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.x=nativeValue121.x;
vec4 nativeValue122=(r3).wwww;r10.y=nativeValue122.y;
vec4 nativeValue123=mix((r10).xxyx,(r8).xxyx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.yz=nativeValue123.yz;
vec4 nativeValue124=uintBitsToFloat(uvec4(lessThan(abs((r5).xxxx),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r1.w=nativeValue124.w;
vec4 nativeValue125=vec4(dot(((r11).xywx).xyz,((r6).yzwy).xyz));r3.w=nativeValue125.w;
vec4 nativeValue126=fma(-((r3).wwww),(r11).xywx,(r6).yzwy);r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r5.y=nativeValue127.y;
vec4 nativeValue128=inversesqrt((r5).yyyy);r5.y=nativeValue128.y;
vec4 nativeValue129=((r5).yyyy)*((r8).xyzx);r8.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot(((r8).xyzx).xyz,((r6).yzwy).xyz));r5.y=nativeValue130.y;
vec4 nativeValue131=(-((r5).xxzx))+(uintBitsToFloat(uvec4(0x3c23d70au,0x00000000u,0x3f800000u,0x00000000u)));r5.xz=nativeValue131.xz;
vec4 nativeValue132=((r5).zzzz)*((r5).yyyy);r5.y=nativeValue132.y;
vec4 nativeValue133=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r3.w=nativeValue133.w;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r3).wwww)));r3.w=nativeValue134.w;
vec4 nativeValue135=uintBitsToFloat(uvec4(lessThan((r5).yyyy,(r5).wwww))*0xffffffffu);r5.z=nativeValue135.z;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r5).zzzz)));r1.w=nativeValue136.w;
vec4 nativeValue137=mix((r5).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r5.y=nativeValue137.y;
vec4 nativeValue138=((r5).yyyy)*((r8).xxyz);r5.yzw=nativeValue138.yzw;
vec4 nativeValue139=mix((r12).xxyz,(r5).yyzw,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r5.yzw=nativeValue139.yzw;
vec4 nativeValue140=(-((r9).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r6.w=nativeValue141.w;
vec4 nativeValue142=inversesqrt((r6).wwww);r6.w=nativeValue142.w;
vec4 nativeValue143=((r6).wwww)*((r6).xyzx);r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r6).xyzx,(r5).xxxx,(r3).xyzx);r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r5).yzwy,(C_cb0[22]).xxxx,(r6).xyzx);r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=mix((r9).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue147.w;
vec4 nativeValue148=mix((r6).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=mix((r5).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.xyz=nativeValue149.xyz;
vec4 nativeValue150=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue150.x;
vec4 nativeValue151=mix((r0).zzzz,(r3).xxxx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.w=nativeValue151.w;
vec4 nativeValue152=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r3.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r3).xyzx));r3.xyz=nativeValue153.xyz;
vec4 nativeValue154=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.z=nativeValue154.z;
vec4 nativeValue155=-((r0).zzzz);r3.w=nativeValue155.w;
vec4 nativeValue156=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue156.xyz;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue157.w;
vec4 nativeValue158=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r3).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r5.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r3).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r3).xyzx);r3.xyz=nativeValue162.xyz;
vec4 nativeValue163=((r3).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r3.xyz=nativeValue163.xyz;
vec4 nativeValue164=((r3).xyzx)+(-((C_cb12[7]).xyzx));r3.xyz=nativeValue164.xyz;
vec4 nativeValue165=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue165.z;
vec4 nativeValue166=sqrt((r0).zzzz);r7.y=nativeValue166.y;
vec4 nativeValue167=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue167.x;
vec4 nativeValue168=(r0).yyyy;r1.w=nativeValue168.w;
uint nativeUavAddress169=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r1).xyzw;
vec4 nativeValue170=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue170.xyzw;
uint nativeUavAddress171=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r6).xyzw;
uint nativeUavAddress172=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r7).xyzw;
uint nativeUavAddress173=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r4).xyzw;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue174.w;
uint nativeUavAddress175=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
