#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[189];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[4];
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
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.w=nativeValue12.w;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r5.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.y=nativeValue16.y;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r5).xyxx));r5.xy=nativeValue17.xy;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue18.x;
vec4 nativeValue19=((C_cb0[22]).xxxx)/((r4).zzzz);r5.y=nativeValue19.y;
vec4 nativeValue20=sourceSat((r2).zzzz);r5.z=nativeValue20.z;
vec4 nativeValue21=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3f199999u,0x3f199999u,0x3f199999u,0x3f199999u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r5.z=nativeValue21.z;
vec4 nativeValue22=sourceSat((r4).wwww);r5.w=nativeValue22.w;
vec4 nativeValue23=fma((r5).wwww,uintBitsToFloat(uvec4(0xbf733333u,0x4058e38fu,0x3ef38327u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f063e6cu,0x00000000u)));r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e3851ecu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue25.xyw;
vec4 nativeValue26=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=fract((r7).xyzx);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r6).yyzy)*((r7).xxyx);r6.yz=nativeValue30.yz;
vec4 nativeValue31=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r6.yz=nativeValue31.yz;
vec4 nativeValue32=((r6).zzzz)+((r6).yyyy);r5.w=nativeValue32.w;
vec4 nativeValue33=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).wwww);r5.w=nativeValue33.w;
vec4 nativeValue34=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).wwww);r5.w=nativeValue34.w;
vec4 nativeValue35=sourceMin((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue35.w;
vec4 nativeValue36=fma((r5).wwww,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue36.w;
vec4 nativeValue37=sourceSat((r3).wwww);r6.y=nativeValue37.y;
vec4 nativeValue38=(-((r6).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue38.y;
vec4 nativeValue39=fma((r6).yyyy,uintBitsToFloat(uvec4(0xc1180000u,0xc1180000u,0xc1180000u,0xc1180000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r6.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)+((r5).yyyy);r7.z=nativeValue40.z;
vec4 nativeValue41=((r4).zzzz)*((r7).zzzz);r7.x=nativeValue41.x;
vec4 nativeValue42=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).zywz);r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r8).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).ywzy);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r9).xyzx,-((r8).xyzx));r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).wzyw);r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r9).xyzx,(r8).xyzx);r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r8).xyzx);r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r8).yyyy)*((C_cb0[26]).zxyz);r9.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb0[25]).zxzy,(r8).xxxx,(r9).xyxz);r8.xyw=nativeValue50.xyw;
vec4 nativeValue51=fma((C_cb0[27]).zxyz,(r8).zzzz,(r8).xywx);r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+0]).yyyy);r9.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).w)+0]).xxxx,(r9).xyzx);r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r0).w)+0]).zzzz,(r9).xyzx);r9.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r9).xyzx)+((C_cb0[28]).yzxy);r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r3).yzxy)+(-((r9).xyzx));r9.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.y=nativeValue57.y;
vec4 nativeValue58=sqrt((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=(-((r5).wwww))+((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=((C_cb0[10]).wwwz)*((C_cb0[22]).xxxx);r5.yw=nativeValue60.yw;
vec4 nativeValue61=vec4(dot((-((r9).xyzx)).xyz,(-((r9).xyzx)).xyz));r0.w=nativeValue61.w;
vec4 nativeValue62=inversesqrt((r0).wwww);r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)*(-((r9).zxyz));r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r5).yyyy)*((r10).xyzx);r10.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.w=nativeValue65.w;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue66.y;
vec4 nativeValue67=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).wwww)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue67.y;
vec4 nativeValue68=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue68.y;
vec4 nativeValue69=((r8).xyzx)*((r9).xyzx);r11.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r8).zxyz,(r9).yzxy,-((r11).xyzx));r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue71.w;
vec4 nativeValue72=inversesqrt((r0).wwww);r0.w=nativeValue72.w;
vec4 nativeValue73=((r0).wwww)*((r8).xyzx);r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r5).wwww)*((r8).xyzx);r8.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r10).xyzx,(r0).yyyy,(r8).xyzx);r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r1).xyzx)+((r8).xyzx);r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=((C_cb0[186]).xxxx)*((C_cb0[187]).xyzx);r9.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=sourceSat((C_cb0[188]).xxxx);r0.y=nativeValue79.y;
vec4 nativeValue80=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue80.y;
vec4 nativeValue81=((r0).yyyy)*((r8).xyzx);r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r8).xyzx,(C_cb0[156]).xxxx,(r3).xyzx);r9.xyz=nativeValue82.xyz;
vec4 nativeValue83=sourceSat(((r6).yyyy)*((C_cb0[188]).xxxx));r0.y=nativeValue83.y;
vec4 nativeValue84=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue84.y;
vec4 nativeValue85=((r0).yyyy)*((r0).zzzz);r7.w=nativeValue85.w;
vec4 nativeValue86=((r7).wwww)*((C_cb0[188]).xxxx);r0.y=nativeValue86.y;
vec4 nativeValue87=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue87.x;
vec4 nativeValue88=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue88.y;
vec4 nativeValue89=sqrt((r0).yyyy);r0.y=nativeValue89.y;
vec4 nativeValue90=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue90.z;
vec4 nativeValue91=((r1).xxyz)/((r0).zzzz);r6.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((r6).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3c23d70au,0x3c23d70au,0x3c23d70au)),(r3).xxyz);r6.yzw=nativeValue92.yzw;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue93.y;
vec4 nativeValue94=mix((r3).xxyz,(r6).yyzw,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.yzw=nativeValue94.yzw;
vec4 nativeValue95=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r5.y=nativeValue95.y;
vec4 nativeValue96=sqrt((r5).yyyy);r5.y=nativeValue96.y;
vec4 nativeValue97=((r5).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x3727c5acu,0x38d1b717u,0x00000000u)));r6.yz=nativeValue97.yz;
vec4 nativeValue98=((r8).xyzx)/((r6).yyyy);r10.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r9).xyzx);r10.xyz=nativeValue99.xyz;
vec4 nativeValue100=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r5).yyyy))*0xffffffffu);r5.w=nativeValue100.w;
vec4 nativeValue101=mix((r9).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r10.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r0).zzzz)*((C_cb12[1]).xywx);r11.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((C_cb12[0]).xywx,(r0).yyyy,(r11).xyzx);r11.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((C_cb12[2]).xxyw,(r0).wwww,(r11).xxyz);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r0).yyzw)+((C_cb12[3]).xxyw);r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue107.xyw;
vec4 nativeValue108=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue109.xyz;
vec4 nativeValue110=((r0).yyzy)/((r0).wwww);r0.yz=nativeValue110.yz;
vec4 nativeValue111=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue111.yz;
vec4 nativeValue112=((r10).xxxy)/((r10).zzzz);r6.yw=nativeValue112.yw;
vec4 nativeValue113=fma((r6).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r6.yw=nativeValue113.yw;
vec4 nativeValue114=((r0).yyzy)*((C_cb12[12]).xxyx);r0.yz=nativeValue114.yz;
vec4 nativeValue115=intBitsToFloat(sourceFtoi((r0).yzyy));r11.xy=nativeValue115.xy;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue116.zw;
vec4 nativeValue117=sourceLoad_t1(floatBitsToUint((r11).xyww)).yxzw;r0.y=nativeValue117.y;
vec4 nativeValue118=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue118.y;
vec4 nativeValue119=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue119.y;
vec4 nativeValue120=((r6).yyyw)*((C_cb12[12]).xxxy);r6.yw=nativeValue120.yw;
vec4 nativeValue121=intBitsToFloat(sourceFtoi((r6).ywyy));r12.xy=nativeValue121.xy;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue122.zw;
vec4 nativeValue123=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzxw;r0.z=nativeValue123.z;
vec4 nativeValue124=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue124.z;
vec4 nativeValue125=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue125.z;
vec4 nativeValue126=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r10.xyw=nativeValue126.xyw;
vec4 nativeValue127=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue127.xyw;
vec4 nativeValue128=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r5.w=nativeValue128.w;
vec4 nativeValue129=inversesqrt((r5).wwww);r5.w=nativeValue129.w;
vec4 nativeValue130=((r5).wwww)*((r10).xyxw);r10.xyw=nativeValue130.xyw;
vec4 nativeValue131=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r11.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue132.xyz;
vec4 nativeValue133=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r5.w=nativeValue133.w;
vec4 nativeValue134=inversesqrt((r5).wwww);r5.w=nativeValue134.w;
vec4 nativeValue135=((r5).wwww)*((r11).xyzx);r11.xyz=nativeValue135.xyz;
vec4 nativeValue136=(-((r0).zzzz))+((r0).yyyy);r5.w=nativeValue136.w;
vec4 nativeValue137=vec4(dot(((r10).xywx).xyz,((r11).xyzx).xyz));r6.y=nativeValue137.y;
vec4 nativeValue138=(-((r6).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue138.y;
vec4 nativeValue139=(-((r0).wwww))+((r0).yyyy);r0.y=nativeValue139.y;
vec4 nativeValue140=(-((r10).zzzz))+((r0).zzzz);r0.z=nativeValue140.z;
vec4 nativeValue141=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue141.y;
vec4 nativeValue142=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue142.y;
vec4 nativeValue143=uintBitsToFloat(uvec4(lessThan(abs((r5).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r0.w=nativeValue143.w;
vec4 nativeValue144=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue144.y;
vec4 nativeValue145=uintBitsToFloat(uvec4(lessThan((r6).yyyy,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r0.w=nativeValue145.w;
vec4 nativeValue146=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue146.y;
vec4 nativeValue147=((r1).wwww)+((C_cb0[22]).xxxx);r10.x=nativeValue147.x;
vec4 nativeValue148=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.y=nativeValue148.y;
vec4 nativeValue149=((r8).xxyz)/((r6).zzzz);r6.yzw=nativeValue149.yzw;
vec4 nativeValue150=vec4(dot(((r11).xyzx).xyz,((r6).yzwy).xyz));r0.w=nativeValue150.w;
vec4 nativeValue151=((r0).wwww)+((r0).wwww);r1.w=nativeValue151.w;
vec4 nativeValue152=fma(-((r1).wwww),(r11).xyzx,(r6).yzwy);r13.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma(-((r0).wwww),(r11).xxyz,(r6).yyzw);r6.yzw=nativeValue153.yzw;
vec4 nativeValue154=vec4(dot(((r6).yzwy).xyz,((r6).yzwy).xyz));r0.w=nativeValue154.w;
vec4 nativeValue155=inversesqrt((r0).wwww);r0.w=nativeValue155.w;
vec4 nativeValue156=fma((r6).yyzw,(r0).wwww,-((r13).xxyz));r6.yzw=nativeValue156.yzw;
vec4 nativeValue157=fma((r6).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f333333u,0x3f333333u,0x3f333333u)),(r13).xxyz);r6.yzw=nativeValue157.yzw;
vec4 nativeValue158=vec4(dot(((r6).yzwy).xyz,((r6).yzwy).xyz));r0.w=nativeValue158.w;
vec4 nativeValue159=inversesqrt((r0).wwww);r0.w=nativeValue159.w;
vec4 nativeValue160=((r0).wwww)*((r6).yyzw);r6.yzw=nativeValue160.yzw;
vec4 nativeValue161=((r5).yyyy)*((r6).yyzw);r6.yzw=nativeValue161.yzw;
vec4 nativeValue162=((r6).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f19999au,0x3f19999au,0x3f19999au)));r6.yzw=nativeValue162.yzw;
vec4 nativeValue163=fma((r6).yzwy,(C_cb0[22]).xxxx,(r3).xyzx);r13.xyz=nativeValue163.xyz;
vec4 nativeValue164=mix((r9).xyzx,(r13).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue164.xyz;
vec4 nativeValue165=mix((r8).xxyz,(r6).yyzw,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r6.yzw=nativeValue165.yzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.x=nativeValue166.x;
vec4 nativeValue167=(r3).wwww;r10.y=nativeValue167.y;
vec4 nativeValue168=mix((r10).xxxy,(r12).xxxy,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.yw=nativeValue168.yw;
vec4 nativeValue169=uintBitsToFloat(uvec4(lessThan(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r1.w=nativeValue169.w;
vec4 nativeValue170=vec4(dot(((r11).xyzx).xyz,((r8).xyzx).xyz));r3.w=nativeValue170.w;
vec4 nativeValue171=fma(-((r3).wwww),(r11).xyzx,(r8).xyzx);r10.xyz=nativeValue171.xyz;
vec4 nativeValue172=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r5.y=nativeValue172.y;
vec4 nativeValue173=inversesqrt((r5).yyyy);r5.y=nativeValue173.y;
vec4 nativeValue174=((r5).yyyy)*((r10).xyzx);r10.xyz=nativeValue174.xyz;
vec4 nativeValue175=vec4(dot(((r10).xyzx).xyz,((r8).xyzx).xyz));r5.y=nativeValue175.y;
vec4 nativeValue176=(-((r5).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue176.z;
vec4 nativeValue177=((r5).zzzz)*((r5).yyyy);r5.y=nativeValue177.y;
vec4 nativeValue178=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue178.w;
vec4 nativeValue179=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r3).wwww)));r3.w=nativeValue179.w;
vec4 nativeValue180=uintBitsToFloat(uvec4(lessThan((r5).yyyy,(r6).xxxx))*0xffffffffu);r5.z=nativeValue180.z;
vec4 nativeValue181=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r5).zzzz)));r1.w=nativeValue181.w;
vec4 nativeValue182=mix((r5).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r5.y=nativeValue182.y;
vec4 nativeValue183=((r5).yyyy)*((r10).xxyz);r5.yzw=nativeValue183.yzw;
vec4 nativeValue184=mix((r6).yyzw,(r5).yyzw,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r5.yzw=nativeValue184.yzw;
vec4 nativeValue185=(-((r9).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue185.xyz;
vec4 nativeValue186=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r6.w=nativeValue186.w;
vec4 nativeValue187=inversesqrt((r6).wwww);r6.w=nativeValue187.w;
vec4 nativeValue188=((r6).wwww)*((r6).xyzx);r6.xyz=nativeValue188.xyz;
vec4 nativeValue189=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue189.z;
vec4 nativeValue190=fma((r6).xyzx,(r0).zzzz,(r3).xyzx);r6.xyz=nativeValue190.xyz;
vec4 nativeValue191=fma((r5).yzwy,(C_cb0[22]).xxxx,(r6).xyzx);r6.xyz=nativeValue191.xyz;
vec4 nativeValue192=mix((r9).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.xyz=nativeValue192.xyz;
vec4 nativeValue193=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r1).wwww)));r0.z=nativeValue193.z;
vec4 nativeValue194=mix((r6).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r6.xyz=nativeValue194.xyz;
vec4 nativeValue195=mix((r5).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r1.xyz=nativeValue195.xyz;
vec4 nativeValue196=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue196.z;
vec4 nativeValue197=mix((r0).wwww,(r0).zzzz,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.w=nativeValue197.w;
vec4 nativeValue198=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yzxy));r3.xyz=nativeValue198.xyz;
vec4 nativeValue199=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz),-((r3).xyzx));r3.xyz=nativeValue199.xyz;
vec4 nativeValue200=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz));r0.z=nativeValue200.z;
vec4 nativeValue201=-((r0).zzzz);r3.w=nativeValue201.w;
vec4 nativeValue202=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r8.xyz=nativeValue202.xyz;
vec4 nativeValue203=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue203.w;
vec4 nativeValue204=((r3).xyzw)+((r8).xyzw);r3.xyzw=nativeValue204.xyzw;
vec4 nativeValue205=((r3).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r5.yzw=nativeValue205.yzw;
vec4 nativeValue206=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r3).zzxy,-((r5).yyzw));r5.yzw=nativeValue206.yzw;
vec4 nativeValue207=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r3).xyzx,(r5).yzwy);r3.xyz=nativeValue207.xyz;
vec4 nativeValue208=fma((r3).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx,(r3).xyzx);r3.xyz=nativeValue208.xyz;
vec4 nativeValue209=((r3).xyzx)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xyzx);r3.xyz=nativeValue209.xyz;
vec4 nativeValue210=((r3).xyzx)+(-((C_cb12[7]).xyzx));r3.xyz=nativeValue210.xyz;
vec4 nativeValue211=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue211.z;
vec4 nativeValue212=sqrt((r0).zzzz);r7.y=nativeValue212.y;
vec4 nativeValue213=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue213.x;
vec4 nativeValue214=(r0).yyyy;r1.w=nativeValue214.w;
uint nativeUavAddress215=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress215<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress215]=(r1).xyzw;
vec4 nativeValue216=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue216.xyzw;
uint nativeUavAddress217=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress217<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress217]=(r6).xyzw;
uint nativeUavAddress218=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress218<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress218]=(r7).xyzw;
uint nativeUavAddress219=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress219<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress219]=(r4).xyzw;
vec4 nativeValue220=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue220.w;
uint nativeUavAddress221=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress221<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress221]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
