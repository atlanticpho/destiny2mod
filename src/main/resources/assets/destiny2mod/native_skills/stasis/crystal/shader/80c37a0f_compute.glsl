#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[181];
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
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue12.w;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r5).xxxx))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.x=nativeValue15.x;
vec4 nativeValue16=intBitsToFloat(sourceFtoi((r5).xxxx));r5.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r5).xxxx)));r0.w=nativeValue17.w;
vec4 nativeValue18=((C_cb0[22]).xxxx)/((r4).zzzz);r5.x=nativeValue18.x;
vec4 nativeValue19=sourceSat((r0).yyyy);r5.y=nativeValue19.y;
vec4 nativeValue20=((r5).yyyy)+(uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r5.z=nativeValue20.z;
vec4 nativeValue21=((r5).yyyy)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r5.w=nativeValue21.w;
vec4 nativeValue22=((r5).yyyy)*((r5).yyyy);r5.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(fma((r5).zzzz,(r5).yyyy,(r5).wwww));r5.y=nativeValue23.y;
vec4 nativeValue24=sourceSat((r2).wwww);r5.z=nativeValue24.z;
vec4 nativeValue25=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3f199999u,0x3f199999u,0x3f199999u,0x3f199999u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r5.z=nativeValue25.z;
vec4 nativeValue26=sourceSat((r4).wwww);r5.w=nativeValue26.w;
vec4 nativeValue27=fma((r5).wwww,uintBitsToFloat(uvec4(0xbf733333u,0xbf733333u,0xbf733333u,0xbf733333u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue27.w;
vec4 nativeValue28=sourceSat((r3).wwww);r6.x=nativeValue28.x;
vec4 nativeValue29=(-((r6).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue29.x;
vec4 nativeValue30=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc1180000u,0xc1180000u,0xc1180000u,0xc1180000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r6.x=nativeValue30.x;
vec4 nativeValue31=((r0).yyyy)+((r5).xxxx);r7.z=nativeValue31.z;
vec4 nativeValue32=((r4).zzzz)*((r7).zzzz);r7.x=nativeValue32.x;
vec4 nativeValue33=fma((r3).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.yzw=nativeValue33.yzw;
vec4 nativeValue34=textureLod(C_t3_s1,((r6).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r6.yzw=nativeValue34.yzw;
vec4 nativeValue35=fma((r6).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r6).yyzw)*((C_cb0[5]).wwww);r6.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((r6).yyzw,(C_cb0[22]).xxxx,(r1).xxyz);r6.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r5).yyyy)*((C_cb0[179]).xyzx);r8.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r8).xxyz,(C_cb0[178]).xxxx,(r6).yyzw);r6.yzw=nativeValue39.yzw;
vec4 nativeValue40=sourceSat((C_cb0[180]).xxxx);r0.y=nativeValue40.y;
vec4 nativeValue41=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*((r6).yyzw);r6.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r6).yzwy,(C_cb0[160]).xxxx,(r3).xyzx);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceSat(((r6).xxxx)*((C_cb0[180]).xxxx));r0.y=nativeValue44.y;
vec4 nativeValue45=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((r0).zzzz);r7.w=nativeValue46.w;
vec4 nativeValue47=((r7).wwww)*((C_cb0[180]).xxxx);r0.y=nativeValue47.y;
vec4 nativeValue48=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue48.x;
vec4 nativeValue49=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue49.y;
vec4 nativeValue50=sqrt((r0).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue51.z;
vec4 nativeValue52=((r1).xyzx)/((r0).zzzz);r9.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue54.y;
vec4 nativeValue55=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((r6).yzwy).xyz,((r6).yzwy).xyz));r0.y=nativeValue56.y;
vec4 nativeValue57=sqrt((r0).yyyy);r0.y=nativeValue57.y;
vec4 nativeValue58=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r5.xy=nativeValue58.xy;
vec4 nativeValue59=((r6).yzwy)/((r5).xxxx);r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue61.z;
vec4 nativeValue62=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue64.xyw;
vec4 nativeValue65=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue68.xyw;
vec4 nativeValue69=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue71.xy;
vec4 nativeValue72=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue72.xy;
vec4 nativeValue73=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue73.xy;
vec4 nativeValue74=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue74.xy;
vec4 nativeValue75=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue75.xy;
vec4 nativeValue76=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue76.xy;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue77.zw;
vec4 nativeValue78=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzxw;r0.z=nativeValue78.z;
vec4 nativeValue79=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue79.z;
vec4 nativeValue80=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue80.z;
vec4 nativeValue81=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue81.xy;
vec4 nativeValue82=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue82.xy;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue83.zw;
vec4 nativeValue84=sourceLoad_t1(floatBitsToUint((r12).xyww)).xyzw;r5.x=nativeValue84.x;
vec4 nativeValue85=fma((r5).xxxx,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r5.x=nativeValue85.x;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).xxxx);r5.x=nativeValue86.x;
vec4 nativeValue87=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue87.xyw;
vec4 nativeValue88=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue88.xyw;
vec4 nativeValue89=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r6.x=nativeValue89.x;
vec4 nativeValue90=inversesqrt((r6).xxxx);r6.x=nativeValue90.x;
vec4 nativeValue91=((r6).xxxx)*((r9).xyxw);r9.xyw=nativeValue91.xyw;
vec4 nativeValue92=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue92.xyw;
vec4 nativeValue93=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue93.xyw;
vec4 nativeValue94=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r6.x=nativeValue94.x;
vec4 nativeValue95=inversesqrt((r6).xxxx);r6.x=nativeValue95.x;
vec4 nativeValue96=((r6).xxxx)*((r10).xyxw);r10.xyw=nativeValue96.xyw;
vec4 nativeValue97=((r0).zzzz)+(-((r5).xxxx));r6.x=nativeValue97.x;
vec4 nativeValue98=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r8.w=nativeValue98.w;
vec4 nativeValue99=(-((r8).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue99.w;
vec4 nativeValue100=(-((r9).zzzz))+((r0).zzzz);r0.z=nativeValue100.z;
vec4 nativeValue101=(-((r10).zzzz))+((r5).xxxx);r5.x=nativeValue101.x;
vec4 nativeValue102=((r0).zzzz)*((r5).xxxx);r0.z=nativeValue102.z;
vec4 nativeValue103=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue103.z;
vec4 nativeValue104=uintBitsToFloat(uvec4(lessThan(abs((r6).xxxx),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r6.x=nativeValue104.x;
vec4 nativeValue105=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r6).xxxx)));r0.z=nativeValue105.z;
vec4 nativeValue106=uintBitsToFloat(uvec4(lessThan((r8).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r6.x=nativeValue106.x;
vec4 nativeValue107=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r6).xxxx)));r0.z=nativeValue107.z;
vec4 nativeValue108=((r1).wwww)+((C_cb0[22]).xxxx);r9.x=nativeValue108.x;
vec4 nativeValue109=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r11.y=nativeValue109.y;
vec4 nativeValue110=((r6).yzwy)/((r5).yyyy);r12.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((r10).xywx).xyz,((r12).xyzx).xyz));r1.w=nativeValue111.w;
vec4 nativeValue112=((r1).wwww)+((r1).wwww);r5.y=nativeValue112.y;
vec4 nativeValue113=fma(-((r5).yyyy),(r10).xywx,(r12).xyzx);r13.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma(-((r1).wwww),(r10).xywx,(r12).xyzx);r12.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r12).xyzx).xyz,((r12).xyzx).xyz));r1.w=nativeValue115.w;
vec4 nativeValue116=inversesqrt((r1).wwww);r1.w=nativeValue116.w;
vec4 nativeValue117=fma((r12).xyzx,(r1).wwww,-((r13).xyzx));r12.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r12).xyzx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),(r13).xyzx);r12.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r12).xyzx).xyz,((r12).xyzx).xyz));r1.w=nativeValue119.w;
vec4 nativeValue120=inversesqrt((r1).wwww);r1.w=nativeValue120.w;
vec4 nativeValue121=((r1).wwww)*((r12).xyzx);r12.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r0).yyyy)*((r12).xyzx);r12.xyz=nativeValue122.xyz;
vec4 nativeValue123=((r12).xyzx)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x00000000u)));r12.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r12).xyzx,(C_cb0[22]).xxxx,(r3).xyzx);r13.xyz=nativeValue124.xyz;
vec4 nativeValue125=mix((r8).xyzx,(r13).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=mix((r6).yzwy,(r12).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r12.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.x=nativeValue127.x;
vec4 nativeValue128=(r3).wwww;r9.y=nativeValue128.y;
vec4 nativeValue129=mix((r9).xxyx,(r11).xxyx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.yz=nativeValue129.yz;
vec4 nativeValue130=uintBitsToFloat(uvec4(lessThan(abs((r5).xxxx),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r1.w=nativeValue130.w;
vec4 nativeValue131=vec4(dot(((r10).xywx).xyz,((r6).yzwy).xyz));r3.w=nativeValue131.w;
vec4 nativeValue132=fma(-((r3).wwww),(r10).xywx,(r6).yzwy);r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.y=nativeValue133.y;
vec4 nativeValue134=inversesqrt((r5).yyyy);r5.y=nativeValue134.y;
vec4 nativeValue135=((r5).yyyy)*((r9).xyzx);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot(((r9).xyzx).xyz,((r6).yzwy).xyz));r5.y=nativeValue136.y;
vec4 nativeValue137=(-((r5).xxzx))+(uintBitsToFloat(uvec4(0x3c23d70au,0x00000000u,0x3f800000u,0x00000000u)));r5.xz=nativeValue137.xz;
vec4 nativeValue138=((r5).zzzz)*((r5).yyyy);r5.y=nativeValue138.y;
vec4 nativeValue139=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue139.w;
vec4 nativeValue140=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r3).wwww)));r3.w=nativeValue140.w;
vec4 nativeValue141=uintBitsToFloat(uvec4(lessThan((r5).yyyy,(r5).wwww))*0xffffffffu);r5.z=nativeValue141.z;
vec4 nativeValue142=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r5).zzzz)));r1.w=nativeValue142.w;
vec4 nativeValue143=mix((r5).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r5.y=nativeValue143.y;
vec4 nativeValue144=((r5).yyyy)*((r9).xxyz);r5.yzw=nativeValue144.yzw;
vec4 nativeValue145=mix((r12).xxyz,(r5).yyzw,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r5.yzw=nativeValue145.yzw;
vec4 nativeValue146=(-((r8).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r6.w=nativeValue147.w;
vec4 nativeValue148=inversesqrt((r6).wwww);r6.w=nativeValue148.w;
vec4 nativeValue149=((r6).wwww)*((r6).xyzx);r6.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r6).xyzx,(r5).xxxx,(r3).xyzx);r6.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r5).yzwy,(C_cb0[22]).xxxx,(r6).xyzx);r6.xyz=nativeValue151.xyz;
vec4 nativeValue152=mix((r8).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue153.w;
vec4 nativeValue154=mix((r6).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=mix((r5).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.xyz=nativeValue155.xyz;
vec4 nativeValue156=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue156.x;
vec4 nativeValue157=mix((r0).zzzz,(r3).xxxx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.w=nativeValue157.w;
vec4 nativeValue158=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r3.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r3).xyzx));r3.xyz=nativeValue159.xyz;
vec4 nativeValue160=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.z=nativeValue160.z;
vec4 nativeValue161=-((r0).zzzz);r3.w=nativeValue161.w;
vec4 nativeValue162=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue162.xyz;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue163.w;
vec4 nativeValue164=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue164.xyzw;
vec4 nativeValue165=((r3).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r5.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue167.xyz;
vec4 nativeValue168=fma((r3).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r3).xyzx);r3.xyz=nativeValue168.xyz;
vec4 nativeValue169=((r3).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r3.xyz=nativeValue169.xyz;
vec4 nativeValue170=((r3).xyzx)+(-((C_cb12[7]).xyzx));r3.xyz=nativeValue170.xyz;
vec4 nativeValue171=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue171.z;
vec4 nativeValue172=sqrt((r0).zzzz);r7.y=nativeValue172.y;
vec4 nativeValue173=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue173.x;
vec4 nativeValue174=(r0).yyyy;r1.w=nativeValue174.w;
uint nativeUavAddress175=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r1).xyzw;
vec4 nativeValue176=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue176.xyzw;
uint nativeUavAddress177=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress177<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress177]=(r6).xyzw;
uint nativeUavAddress178=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r7).xyzw;
uint nativeUavAddress179=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress179<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress179]=(r4).xyzw;
uint nativeUavAddress180=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
