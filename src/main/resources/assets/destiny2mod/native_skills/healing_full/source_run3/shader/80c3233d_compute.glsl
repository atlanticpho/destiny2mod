#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[189];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r0).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.y=nativeValue14.y;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r5).xyxx));r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue16.x;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r4).xxxx);r5.y=nativeValue17.y;
vec4 nativeValue18=sourceSat((r4).zzyz);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r6).xxyz,uintBitsToFloat(uvec4(0x3e904103u,0x00000000u,0x4098aaaau,0xbf666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0715554u,0x3f800000u)));r6.xzw=nativeValue19.xzw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r7).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).xxxz)*((r7).xxxy);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r5.zw=nativeValue27.zw;
vec4 nativeValue28=((r5).wwww)+((r5).zzzz);r5.z=nativeValue28.z;
vec4 nativeValue29=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz));r5.z=nativeValue30.z;
vec4 nativeValue31=fma((r5).zzzz,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r5.z=nativeValue31.z;
vec4 nativeValue32=sourceSat((r1).zzzz);r5.w=nativeValue32.w;
vec4 nativeValue33=fma((r5).wwww,uintBitsToFloat(uvec4(0x3f199999u,0x3f199999u,0x3f199999u,0x3f199999u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r5.w=nativeValue33.w;
vec4 nativeValue34=((r2).wwww)+((r5).yyyy);r7.w=nativeValue34.w;
vec4 nativeValue35=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=textureLod(C_t3_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x00000000u)),(r0).yzwy);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r2).xyzx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=textureLod(C_t3_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r8).xyzx)*((C_cb0[22]).xxxx);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r8).xyzx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x00000000u)),(r0).yzwy);r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=(-((r6).xyzx))+((r8).xyzx);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r6).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).zzzz)*((C_cb0[187]).xyzx);r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r8).xyzx,(C_cb0[186]).xxxx,(r6).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[188]).xxxx));r2.w=nativeValue49.w;
vec4 nativeValue50=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue50.w;
vec4 nativeValue51=((r2).wwww)*((r6).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r6).xyzx,(C_cb0[163]).xxxx,(r2).xyzx);r8.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r3).xxxx)*((C_cb0[188]).xxxx);r2.w=nativeValue53.w;
vec4 nativeValue54=fma((r2).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue54.y;
vec4 nativeValue55=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r2.w=nativeValue55.w;
vec4 nativeValue56=sqrt((r2).wwww);r2.w=nativeValue56.w;
vec4 nativeValue57=((r2).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.y=nativeValue57.y;
vec4 nativeValue58=((r0).yzwy)/((r5).yyyy);r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r2).xyzx);r9.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r2).wwww))*0xffffffffu);r2.w=nativeValue60.w;
vec4 nativeValue61=mix((r2).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r2.w=nativeValue62.w;
vec4 nativeValue63=sqrt((r2).wwww);r2.w=nativeValue63.w;
vec4 nativeValue64=((r2).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x3727c5acu,0x38d1b717u,0x00000000u)));r5.yz=nativeValue64.yz;
vec4 nativeValue65=((r6).xyzx)/((r5).yyyy);r10.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r2).wwww))*0xffffffffu);r5.y=nativeValue67.y;
vec4 nativeValue68=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r10.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue70.xyw;
vec4 nativeValue71=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue77.xy;
vec4 nativeValue78=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue78.xy;
vec4 nativeValue79=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue79.xy;
vec4 nativeValue80=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue80.xy;
vec4 nativeValue81=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue81.xy;
vec4 nativeValue82=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue82.xy;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue83.zw;
vec4 nativeValue84=sourceLoad_t1(floatBitsToUint((r11).xyww)).yxzw;r5.y=nativeValue84.y;
vec4 nativeValue85=fma((r5).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r5.y=nativeValue85.y;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).yyyy);r5.y=nativeValue86.y;
vec4 nativeValue87=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue87.xy;
vec4 nativeValue88=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue88.xy;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue89.zw;
vec4 nativeValue90=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r8.w=nativeValue90.w;
vec4 nativeValue91=fma((r8).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r8.w=nativeValue91.w;
vec4 nativeValue92=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r8).wwww);r8.w=nativeValue92.w;
vec4 nativeValue93=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue93.xyw;
vec4 nativeValue94=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue94.xyw;
vec4 nativeValue95=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r10.x=nativeValue95.x;
vec4 nativeValue96=inversesqrt((r10).xxxx);r10.x=nativeValue96.x;
vec4 nativeValue97=((r9).xyxw)*((r10).xxxx);r9.xyw=nativeValue97.xyw;
vec4 nativeValue98=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue98.xyw;
vec4 nativeValue99=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue99.xyw;
vec4 nativeValue100=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r11.x=nativeValue100.x;
vec4 nativeValue101=inversesqrt((r11).xxxx);r11.x=nativeValue101.x;
vec4 nativeValue102=((r10).xyxw)*((r11).xxxx);r10.xyw=nativeValue102.xyw;
vec4 nativeValue103=((r5).yyyy)+(-((r8).wwww));r11.x=nativeValue103.x;
vec4 nativeValue104=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r9.x=nativeValue104.x;
vec4 nativeValue105=(-((r9).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue105.x;
vec4 nativeValue106=(-((r9).zzzz))+((r5).yyyy);r5.y=nativeValue106.y;
vec4 nativeValue107=(-((r10).zzzz))+((r8).wwww);r8.w=nativeValue107.w;
vec4 nativeValue108=((r5).yyyy)*((r8).wwww);r5.y=nativeValue108.y;
vec4 nativeValue109=uintBitsToFloat(uvec4(lessThan((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.y=nativeValue109.y;
vec4 nativeValue110=uintBitsToFloat(uvec4(lessThan(abs((r11).xxxx),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r9.y=nativeValue110.y;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r9).yyyy)));r5.y=nativeValue111.y;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan((r9).xxxx,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r9.x=nativeValue112.x;
vec4 nativeValue113=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r9).xxxx)));r5.y=nativeValue113.y;
vec4 nativeValue114=((r6).xyzx)/((r5).zzzz);r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r10).xywx).xyz,((r9).xyzx).xyz));r5.z=nativeValue115.z;
vec4 nativeValue116=((r5).zzzz)+((r5).zzzz);r9.w=nativeValue116.w;
vec4 nativeValue117=fma(-((r9).wwww),(r10).xywx,(r9).xyzx);r11.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma(-((r5).zzzz),(r10).xywx,(r9).xyzx);r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue119.z;
vec4 nativeValue120=inversesqrt((r5).zzzz);r5.z=nativeValue120.z;
vec4 nativeValue121=fma((r9).xyzx,(r5).zzzz,-((r11).xyzx));r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),(r11).xyzx);r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue123.z;
vec4 nativeValue124=inversesqrt((r5).zzzz);r5.z=nativeValue124.z;
vec4 nativeValue125=((r5).zzzz)*((r9).xyzx);r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r2).wwww)*((r9).xyzx);r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x00000000u)));r9.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r9).xyzx,(C_cb0[22]).xxxx,(r2).xyzx);r11.xyz=nativeValue128.xyz;
vec4 nativeValue129=mix((r8).xyzx,(r11).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r8.xyz=nativeValue129.xyz;
vec4 nativeValue130=mix((r6).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(lessThan(abs((r8).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r2.w=nativeValue131.w;
vec4 nativeValue132=vec4(dot(((r10).xywx).xyz,((r6).xyzx).xyz));r5.y=nativeValue132.y;
vec4 nativeValue133=fma(-((r5).yyyy),(r10).xywx,(r6).xyzx);r10.xyz=nativeValue133.xyz;
vec4 nativeValue134=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r5.z=nativeValue134.z;
vec4 nativeValue135=inversesqrt((r5).zzzz);r5.z=nativeValue135.z;
vec4 nativeValue136=((r5).zzzz)*((r10).xyzx);r10.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((r10).xyzx).xyz,((r6).xyzx).xyz));r5.z=nativeValue137.z;
vec4 nativeValue138=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue138.w;
vec4 nativeValue139=((r5).wwww)*((r5).zzzz);r5.z=nativeValue139.z;
vec4 nativeValue140=uintBitsToFloat(uvec4(lessThan(abs((r5).yyyy),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r5.y=nativeValue140.y;
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((r5).yyyy)));r5.y=nativeValue141.y;
vec4 nativeValue142=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(r6).wwww))*0xffffffffu);r5.w=nativeValue142.w;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((r5).wwww)));r2.w=nativeValue143.w;
vec4 nativeValue144=mix((r5).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r5.z=nativeValue144.z;
vec4 nativeValue145=((r5).zzzz)*((r10).xyzx);r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=mix((r9).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=(-((r8).xyzx))+((C_cb12[7]).xyzx);r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue148.z;
vec4 nativeValue149=inversesqrt((r5).zzzz);r5.z=nativeValue149.z;
vec4 nativeValue150=((r5).zzzz)*((r9).xyzx);r9.xyz=nativeValue150.xyz;
vec4 nativeValue151=(-((r8).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r5.z=nativeValue151.z;
vec4 nativeValue152=fma((r9).xyzx,(r5).zzzz,(r2).xyzx);r9.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r6).xyzx,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue153.xyz;
vec4 nativeValue154=mix((r8).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r8.xyz=nativeValue154.xyz;
vec4 nativeValue155=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r2).wwww)));r2.w=nativeValue155.w;
vec4 nativeValue156=mix((r8).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r7.xyz=nativeValue156.xyz;
vec4 nativeValue157=mix((r6).xyzx,(r0).yzwy,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r2.xyz=nativeValue157.xyz;
vec4 nativeValue158=((r7).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx));r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz),-((r0).yzwy));r6.xyz=nativeValue159.xyz;
vec4 nativeValue160=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz));r0.y=nativeValue160.y;
vec4 nativeValue161=-((r0).yyyy);r6.w=nativeValue161.w;
vec4 nativeValue162=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r8.xyz=nativeValue162.xyz;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue163.w;
vec4 nativeValue164=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue164.xyzw;
vec4 nativeValue165=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r0.yzw=nativeValue165.yzw;
vec4 nativeValue166=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue166.yzw;
vec4 nativeValue167=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue167.yzw;
vec4 nativeValue168=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue168.yzw;
vec4 nativeValue169=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xxyz);r0.yzw=nativeValue169.yzw;
vec4 nativeValue170=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue170.yzw;
vec4 nativeValue171=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue171.y;
vec4 nativeValue172=sqrt((r0).yyyy);r2.w=nativeValue172.w;
vec4 nativeValue173=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue173.x;
uint nativeUavAddress174=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r2).xyzw;
vec4 nativeValue175=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue175.xyzw;
uint nativeUavAddress176=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r7).xyzw;
uint nativeUavAddress177=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress177<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress177]=(r3).xyzw;
uint nativeUavAddress178=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress178<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress178]=(r4).xyzw;
vec4 nativeValue179=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue179.w;
uint nativeUavAddress180=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
