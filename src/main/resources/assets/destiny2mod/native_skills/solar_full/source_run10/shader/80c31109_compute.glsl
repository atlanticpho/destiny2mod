#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[159];
uniform vec4 C_cb12[13];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
layout(std430,binding=1)writeonly buffer OriginalUav_u1{vec4 nativeU_u1[];};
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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xywz;r1.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r4).ywwy);r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r5).xyxz,uintBitsToFloat(uvec4(0xbe199998u,0x3f0a2121u,0x00000000u,0x40da2e8eu)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0xc0ba2e8eu)));r5.xyw=nativeValue14.xyw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f6d3a0cu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).yywy)*((r6).xxyx);r5.yz=nativeValue21.yz;
vec4 nativeValue22=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue22.yz;
vec4 nativeValue23=((r5).zzzz)+((r5).yyyy);r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.w=nativeValue26.w;
vec4 nativeValue27=sourceSat((r2).wwww);r1.z=nativeValue27.z;
vec4 nativeValue28=fma((r1).zzzz,uintBitsToFloat(uvec4(0x424dd99du,0x3f007d4eu,0x00000000u,0x3d9ea572u)),uintBitsToFloat(uvec4(0xc1c5d043u,0xbf4550ecu,0x3f800000u,0x3e43fbbdu)));r6.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r1).zzzz)*((r1).zzzz);r5.y=nativeValue29.y;
vec4 nativeValue30=fma((r6).xxyx,(r5).yyyy,(r6).zzwz);r5.yz=nativeValue30.yz;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ea147aeu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue33.xy;
vec4 nativeValue34=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue34.xy;
vec4 nativeValue35=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue35.xy;
vec4 nativeValue36=fract((r6).xyxx);r6.xy=nativeValue36.xy;
vec4 nativeValue37=((r5).yyzy)*((r6).xxyx);r5.yz=nativeValue37.yz;
vec4 nativeValue38=((r5).yyzy)+((r5).yyzy);r5.yz=nativeValue38.yz;
vec4 nativeValue39=sourceSat(((r5).zzzz)+((r5).yyyy));r1.z=nativeValue39.z;
vec4 nativeValue40=fma((r1).zzzz,uintBitsToFloat(uvec4(0x420c0000u,0x420c0000u,0x420c0000u,0x420c0000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r1.z=nativeValue40.z;
vec4 nativeValue41=((r0).yyyy)+((r2).wwww);r6.w=nativeValue41.w;
vec4 nativeValue42=((r3).wwww)*((r6).wwww);r7.w=nativeValue42.w;
vec4 nativeValue43=fma((r2).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue43.yzw;
vec4 nativeValue44=textureLod(C_t3_s1,((r5).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r5.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r1).zzzz)*((r5).yyzw);r5.yzw=nativeValue46.yzw;
vec4 nativeValue47=fma((r5).yyzw,(C_cb0[22]).xxxx,(r1).xxyw);r5.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r5).xxxx)*((C_cb0[157]).xyzx);r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r8).xyzx,(C_cb0[156]).xxxx,(r5).yzwy);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=sourceSat((C_cb0[158]).xxxx);r0.y=nativeValue50.y;
vec4 nativeValue51=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xyzx)*((C_cb0[139]).xxxx);r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r5).xyzx,(C_cb0[139]).xxxx,(r2).xyzx);r9.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r3).xxxx)*((C_cb0[158]).xxxx);r0.y=nativeValue55.y;
vec4 nativeValue56=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue56.y;
vec4 nativeValue57=vec4(dot(((r1).xywx).xyz,((r1).xywx).xyz));r0.y=nativeValue57.y;
vec4 nativeValue58=sqrt((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.z=nativeValue59.z;
vec4 nativeValue60=((r1).xywx)/((r1).zzzz);r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r2).xyzx);r10.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue62.y;
vec4 nativeValue63=mix((r2).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue64.y;
vec4 nativeValue65=sqrt((r0).yyyy);r0.y=nativeValue65.y;
vec4 nativeValue66=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.z=nativeValue66.z;
vec4 nativeValue67=((r5).xyzx)/((r1).zzzz);r11.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r9).xyzx);r11.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue69.y;
vec4 nativeValue70=mix((r9).xyzx,(r11).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r11.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r10).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((C_cb12[0]).xyxw,(r10).xxxx,(r12).xyxz);r10.xyw=nativeValue72.xyw;
vec4 nativeValue73=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r11).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb12[0]).xyxw,(r11).xxxx,(r12).xyxz);r11.xyw=nativeValue76.xyw;
vec4 nativeValue77=fma((C_cb12[2]).xywx,(r11).zzzz,(r11).xywx);r11.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r11).xyzx)+((C_cb12[3]).xywx);r11.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue79.xy;
vec4 nativeValue80=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue80.xy;
vec4 nativeValue81=((r11).xyxx)/((r11).zzzz);r11.xy=nativeValue81.xy;
vec4 nativeValue82=fma((r11).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue82.xy;
vec4 nativeValue83=((r10).xyxx)*((C_cb12[12]).xyxx);r10.xy=nativeValue83.xy;
vec4 nativeValue84=intBitsToFloat(sourceFtoi((r10).xyxx));r12.xy=nativeValue84.xy;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue85.zw;
vec4 nativeValue86=sourceLoad_t1(floatBitsToUint((r12).xyww)).yxzw;r0.y=nativeValue86.y;
vec4 nativeValue87=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue87.y;
vec4 nativeValue88=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue88.y;
vec4 nativeValue89=((r11).xyxx)*((C_cb12[12]).xyxx);r10.xy=nativeValue89.xy;
vec4 nativeValue90=intBitsToFloat(sourceFtoi((r10).xyxx));r13.xy=nativeValue90.xy;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue91.zw;
vec4 nativeValue92=sourceLoad_t1(floatBitsToUint((r13).xyww)).yzxw;r1.z=nativeValue92.z;
vec4 nativeValue93=fma((r1).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r1.z=nativeValue93.z;
vec4 nativeValue94=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue94.z;
vec4 nativeValue95=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue95.xyw;
vec4 nativeValue96=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue96.xyw;
vec4 nativeValue97=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r2.w=nativeValue97.w;
vec4 nativeValue98=inversesqrt((r2).wwww);r2.w=nativeValue98.w;
vec4 nativeValue99=((r2).wwww)*((r10).xyxw);r10.xyw=nativeValue99.xyw;
vec4 nativeValue100=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xywz;r11.xyw=nativeValue100.xyw;
vec4 nativeValue101=fma((r11).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r11.xyw=nativeValue101.xyw;
vec4 nativeValue102=vec4(dot(((r11).xywx).xyz,((r11).xywx).xyz));r2.w=nativeValue102.w;
vec4 nativeValue103=inversesqrt((r2).wwww);r2.w=nativeValue103.w;
vec4 nativeValue104=((r2).wwww)*((r11).xyxw);r11.xyw=nativeValue104.xyw;
vec4 nativeValue105=((r0).yyyy)+(-((r1).zzzz));r2.w=nativeValue105.w;
vec4 nativeValue106=vec4(dot(((r10).xywx).xyz,((r11).xywx).xyz));r5.w=nativeValue106.w;
vec4 nativeValue107=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue107.w;
vec4 nativeValue108=(-((r10).zzzz))+((r0).yyyy);r0.y=nativeValue108.y;
vec4 nativeValue109=(-((r11).zzzz))+((r1).zzzz);r1.z=nativeValue109.z;
vec4 nativeValue110=((r0).yyyy)*((r1).zzzz);r8.w=nativeValue110.w;
vec4 nativeValue111=uintBitsToFloat(uvec4(lessThan((r8).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r8.w=nativeValue111.w;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan(abs((r2).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r2.w=nativeValue112.w;
vec4 nativeValue113=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((r8).wwww)));r2.w=nativeValue113.w;
vec4 nativeValue114=uintBitsToFloat(uvec4(lessThan((r5).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r5.w=nativeValue114.w;
vec4 nativeValue115=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((r5).wwww)));r2.w=nativeValue115.w;
vec4 nativeValue116=(abs((r0).yyyy))+(abs((r1).zzzz));r5.w=nativeValue116.w;
vec4 nativeValue117=(abs((r0).yyyy))/((r5).wwww);r0.y=nativeValue117.y;
vec4 nativeValue118=vec4(dot(((r11).xywx).xyz,((r5).xyzx).xyz));r5.w=nativeValue118.w;
vec4 nativeValue119=((r5).wwww)+((r5).wwww);r8.w=nativeValue119.w;
vec4 nativeValue120=fma(-((r8).wwww),(r11).xywx,(r5).xyzx);r10.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r0).wwww)*((r10).xyzx);r10.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r0).yyyy,(r8).xyzx,(r2).xyzx);r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue123.y;
vec4 nativeValue124=((r0).yyyy)*((r10).xyzx);r12.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r12).xyzx,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=mix((r9).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=mix((r5).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r9.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(lessThan(abs((r1).zzzz),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue128.y;
vec4 nativeValue129=fma(-((r5).wwww),(r11).xywx,(r5).xyzx);r10.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r0.w=nativeValue130.w;
vec4 nativeValue131=inversesqrt((r0).wwww);r0.w=nativeValue131.w;
vec4 nativeValue132=((r0).wwww)*((r10).xyzx);r10.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((r10).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue133.w;
vec4 nativeValue134=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r2.w=nativeValue134.w;
vec4 nativeValue135=uintBitsToFloat(uvec4(lessThan(abs((r5).wwww),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu))))*0xffffffffu);r5.x=nativeValue135.x;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).xxxx)));r5.x=nativeValue136.x;
vec4 nativeValue137=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3d888889u,0x3d888889u,0x3d888889u,0x3d888889u))))*0xffffffffu);r0.w=nativeValue137.w;
vec4 nativeValue138=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.y=nativeValue138.y;
vec4 nativeValue139=mix((r2).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.w=nativeValue139.w;
vec4 nativeValue140=((r0).wwww)*((r10).xxyz);r5.yzw=nativeValue140.yzw;
vec4 nativeValue141=mix((r9).xxyz,(r5).yyzw,notEqual(floatBitsToUint((r5).xxxx),uvec4(0u)));r5.yzw=nativeValue141.yzw;
vec4 nativeValue142=(-((r8).xyzx))+((C_cb12[7]).xyzx);r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue143.w;
vec4 nativeValue144=inversesqrt((r0).wwww);r0.w=nativeValue144.w;
vec4 nativeValue145=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue145.xyz;
vec4 nativeValue146=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue146.w;
vec4 nativeValue147=fma((r9).xyzx,(r0).wwww,(r2).xyzx);r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r5).yzwy,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue148.xyz;
vec4 nativeValue149=mix((r8).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r5).xxxx),uvec4(0u)));r8.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((r5).xxxx))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue150.y;
vec4 nativeValue151=mix((r8).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r6.xyz=nativeValue151.xyz;
vec4 nativeValue152=mix((r5).yzwy,(r1).xywx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue153.x;
uint nativeUavAddress154=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r7).xyzw;
vec4 nativeValue155=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue155.yzw;
uint nativeUavAddress156=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r6).xyzw;
uint nativeUavAddress157=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r3).xyzw;
uint nativeUavAddress158=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r4).xyzw;
uint nativeUavAddress159=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress159<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress159]=(r7).xyzw;
uint nativeUavAddress160=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress160<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress160]=(r6).xyzw;
uint nativeUavAddress161=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress161<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress161]=(r3).xyzw;
uint nativeUavAddress162=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress162<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress162]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
