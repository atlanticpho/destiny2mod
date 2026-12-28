#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[170];
uniform vec4 C_cb12[13];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).xxxy);r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=fma((r6).xyzw,uintBitsToFloat(uvec4(0x3e0a60d4u,0x3f31f384u,0x40dae14cu,0x3f199999u)),uintBitsToFloat(uvec4(0x00000000u,0xbe542aedu,0xc0bae14cu,0x3e99999au)));r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ebd70a4u,0x3f6aaab0u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r7).xyzx)*((r6).xyzx);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r6).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue22.zw;
vec4 nativeValue23=((r0).wwww)+((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue25.z;
vec4 nativeValue26=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf666666u,0xbf666666u,0xbf666666u,0xbf666666u)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat((r4).wwww);r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf666666u,0xbf666666u,0xbf666666u,0xbf666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).yyyy)+((r1).wwww);r6.w=nativeValue29.w;
vec4 nativeValue30=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x00000000u)),(r1).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r3).xyzx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=textureLod(C_t3_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r8).xyzx)*((C_cb0[22]).xxxx);r8.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r8).xyzx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x00000000u)),(r1).xyzx);r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=(-((r7).xyzx))+((r8).xyzx);r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r7).xyzx);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).zzzz)*((C_cb0[168]).xyzx);r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r8).xyzx,(C_cb0[167]).xxxx,(r7).xyzx);r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[169]).xxxx));r0.y=nativeValue44.y;
vec4 nativeValue45=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r7).xyzx,(C_cb0[144]).xxxx,(r3).xyzx);r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r3).wwww)*((C_cb0[169]).xxxx);r0.y=nativeValue48.y;
vec4 nativeValue49=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue49.x;
vec4 nativeValue50=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue52.z;
vec4 nativeValue53=((r1).xyzx)/((r0).zzzz);r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue55.y;
vec4 nativeValue56=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue57.y;
vec4 nativeValue58=sqrt((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r10.xy=nativeValue59.xy;
vec4 nativeValue60=((r7).xxyz)/((r10).xxxx);r10.xzw=nativeValue60.xzw;
vec4 nativeValue61=fma((r10).xxzw,uintBitsToFloat(uvec4(0x3c23d70au,0x00000000u,0x3c23d70au,0x3c23d70au)),(r8).xxyz);r10.xzw=nativeValue61.xzw;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue62.z;
vec4 nativeValue63=mix((r8).xxyz,(r10).xxzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r10.xzw=nativeValue63.xzw;
vec4 nativeValue64=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue65.xyw;
vec4 nativeValue66=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r10).zzzz)*((C_cb12[1]).xywx);r11.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb12[0]).xywx,(r10).xxxx,(r11).xyzx);r11.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb12[2]).xxyw,(r10).wwww,(r11).xxyz);r10.xzw=nativeValue70.xzw;
vec4 nativeValue71=((r10).xxzw)+((C_cb12[3]).xxyw);r10.xzw=nativeValue71.xzw;
vec4 nativeValue72=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue72.xy;
vec4 nativeValue73=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue73.xy;
vec4 nativeValue74=((r10).xxzx)/((r10).wwww);r10.xz=nativeValue74.xz;
vec4 nativeValue75=fma((r10).xxzx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r10.xz=nativeValue75.xz;
vec4 nativeValue76=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue76.xy;
vec4 nativeValue77=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue77.xy;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue78.zw;
vec4 nativeValue79=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzxw;r0.z=nativeValue79.z;
vec4 nativeValue80=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue80.z;
vec4 nativeValue81=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue81.z;
vec4 nativeValue82=((r10).xzxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue82.xy;
vec4 nativeValue83=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue83.xy;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue84.zw;
vec4 nativeValue85=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r1.w=nativeValue85.w;
vec4 nativeValue86=fma((r1).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r1.w=nativeValue86.w;
vec4 nativeValue87=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).wwww);r1.w=nativeValue87.w;
vec4 nativeValue88=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue88.xyw;
vec4 nativeValue89=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue89.xyw;
vec4 nativeValue90=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r8.w=nativeValue90.w;
vec4 nativeValue91=inversesqrt((r8).wwww);r8.w=nativeValue91.w;
vec4 nativeValue92=((r8).wwww)*((r9).xyxw);r9.xyw=nativeValue92.xyw;
vec4 nativeValue93=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r11.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r8.w=nativeValue95.w;
vec4 nativeValue96=inversesqrt((r8).wwww);r8.w=nativeValue96.w;
vec4 nativeValue97=((r8).wwww)*((r11).xyzx);r11.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r0).zzzz)+(-((r1).wwww));r8.w=nativeValue98.w;
vec4 nativeValue99=vec4(dot(((r9).xywx).xyz,((r11).xyzx).xyz));r9.x=nativeValue99.x;
vec4 nativeValue100=(-((r9).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue100.x;
vec4 nativeValue101=(-((r9).zzzz))+((r0).zzzz);r0.z=nativeValue101.z;
vec4 nativeValue102=(-((r10).wwww))+((r1).wwww);r1.w=nativeValue102.w;
vec4 nativeValue103=((r0).zzzz)*((r1).wwww);r0.z=nativeValue103.z;
vec4 nativeValue104=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue104.z;
vec4 nativeValue105=uintBitsToFloat(uvec4(lessThan(abs((r8).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r8.w=nativeValue105.w;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r8).wwww)));r0.z=nativeValue106.z;
vec4 nativeValue107=uintBitsToFloat(uvec4(lessThan((r9).xxxx,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r8.w=nativeValue107.w;
vec4 nativeValue108=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r8).wwww)));r0.z=nativeValue108.z;
vec4 nativeValue109=((r7).xyzx)/((r10).yyyy);r9.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot(((r11).xyzx).xyz,((r9).xyzx).xyz));r8.w=nativeValue110.w;
vec4 nativeValue111=((r8).wwww)+((r8).wwww);r9.w=nativeValue111.w;
vec4 nativeValue112=fma(-((r9).wwww),(r11).xyzx,(r9).xyzx);r10.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma(-((r8).wwww),(r11).xyzx,(r9).xyzx);r9.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r8.w=nativeValue114.w;
vec4 nativeValue115=inversesqrt((r8).wwww);r8.w=nativeValue115.w;
vec4 nativeValue116=fma((r9).xyzx,(r8).wwww,-((r10).xyzx));r9.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),(r10).xyzx);r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r8.w=nativeValue118.w;
vec4 nativeValue119=inversesqrt((r8).wwww);r8.w=nativeValue119.w;
vec4 nativeValue120=((r8).wwww)*((r9).xyzx);r9.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r0).yyyy)*((r9).xyzx);r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x00000000u)));r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r9).xyzx,(C_cb0[22]).xxxx,(r3).xyzx);r10.xyz=nativeValue123.xyz;
vec4 nativeValue124=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=mix((r7).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue126.y;
vec4 nativeValue127=vec4(dot(((r11).xyzx).xyz,((r7).xyzx).xyz));r0.z=nativeValue127.z;
vec4 nativeValue128=fma(-((r0).zzzz),(r11).xyzx,(r7).xyzx);r10.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r8.w=nativeValue129.w;
vec4 nativeValue130=inversesqrt((r8).wwww);r8.w=nativeValue130.w;
vec4 nativeValue131=((r8).wwww)*((r10).xyzx);r10.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r10).xyzx).xyz,((r7).xyzx).xyz));r7.x=nativeValue132.x;
vec4 nativeValue133=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue133.y;
vec4 nativeValue134=((r7).yyyy)*((r7).xxxx);r7.x=nativeValue134.x;
vec4 nativeValue135=uintBitsToFloat(uvec4(lessThan(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.z=nativeValue135.z;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue136.z;
vec4 nativeValue137=uintBitsToFloat(uvec4(lessThan((r7).xxxx,(r0).wwww))*0xffffffffu);r0.w=nativeValue137.w;
vec4 nativeValue138=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.y=nativeValue138.y;
vec4 nativeValue139=mix((r7).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.w=nativeValue139.w;
vec4 nativeValue140=((r0).wwww)*((r10).xyzx);r7.xyz=nativeValue140.xyz;
vec4 nativeValue141=mix((r9).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r7.xyz=nativeValue141.xyz;
vec4 nativeValue142=(-((r8).xyzx))+((C_cb12[7]).xyzx);r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue143.w;
vec4 nativeValue144=inversesqrt((r0).wwww);r0.w=nativeValue144.w;
vec4 nativeValue145=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue145.xyz;
vec4 nativeValue146=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue146.w;
vec4 nativeValue147=fma((r9).xyzx,(r0).wwww,(r3).xyzx);r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r7).xyzx,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue148.xyz;
vec4 nativeValue149=mix((r8).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r8.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue150.y;
vec4 nativeValue151=mix((r8).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r3.xyz=nativeValue151.xyz;
vec4 nativeValue152=mix((r7).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r6.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue153.x;
uint nativeUavAddress154=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r6).xyzw;
vec4 nativeValue155=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue155.xyzw;
uint nativeUavAddress156=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r3).xyzw;
uint nativeUavAddress157=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r4).xyzw;
uint nativeUavAddress158=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r5).xyzw;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue159.zw;
uint nativeUavAddress160=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
