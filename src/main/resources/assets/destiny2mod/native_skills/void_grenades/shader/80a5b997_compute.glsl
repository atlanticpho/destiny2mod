#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[183];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t3_s1;
uniform sampler2D C_t4_s2;
uniform sampler2D C_t5_s2;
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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xywz;r2.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue15.y;
vec4 nativeValue16=((C_cb0[22]).xxxx)/((r4).xxxx);r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat((r4).zwyz);r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((r5).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.z=nativeValue18.z;
vec4 nativeValue19=fma((r5).yzyy,uintBitsToFloat(uvec4(0x40800000u,0x3f000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40000000u,0x3e800000u,0x00000000u,0x00000000u)));r5.xy=nativeValue19.xy;
vec4 nativeValue20=((r0).wwww)+((r3).xxxx);r3.x=nativeValue20.x;
vec4 nativeValue21=((r4).xxxx)*((r3).xxxx);r6.w=nativeValue21.w;
vec4 nativeValue22=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r7).xyzx)+((C_cb0[28]).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=(-((r2).xywx))+((r7).xyzx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue27.y;
vec4 nativeValue28=sqrt((r0).yyyy);r0.w=nativeValue28.w;
vec4 nativeValue29=(-((r5).yyyy))+((r0).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)))*((C_cb0[22]).xxxx);r5.y=nativeValue30.y;
vec4 nativeValue31=inversesqrt((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue35.y;
vec4 nativeValue36=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r7).xxyz,(r5).yyyy,(r1).xxyz);r5.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r2).xywx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r7).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x40a00000u,0x40a00000u,0x40a00000u)),(r5).yyzw);r5.yzw=nativeValue43.yzw;
vec4 nativeValue44=(-((r2).yyyx))+((C_cb0[161]).yyyx);r0.yw=nativeValue44.yw;
vec4 nativeValue45=((r0).yyyw)*((C_cb0[161]).wwwz);r0.yw=nativeValue45.yw;
vec4 nativeValue46=textureLod(C_t4_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=textureLod(C_t5_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceMax((r8).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue48.y;
vec4 nativeValue49=((r7).xyzw)/((r0).yyyy);r7.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r8).yyyy)/((r0).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=(-((r2).xywx))+((r7).xyzx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue52.w;
vec4 nativeValue53=sqrt((r0).wwww);r0.w=nativeValue53.w;
vec4 nativeValue54=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue54.yw;
vec4 nativeValue55=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r7.w=nativeValue55.w;
vec4 nativeValue56=((r0).wwww)/((r7).wwww);r7.w=nativeValue56.w;
vec4 nativeValue57=sourceMin((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue57.w;
vec4 nativeValue58=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue58.w;
vec4 nativeValue59=log2((r7).wwww);r7.w=nativeValue59.w;
vec4 nativeValue60=((r0).yyyy)*((r7).wwww);r0.y=nativeValue60.y;
vec4 nativeValue61=exp2((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*((r8).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=((r7).xyzx)/((r0).wwww);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r7).xxyz,(C_cb0[22]).xxxx,(r5).yyzw);r5.yzw=nativeValue65.yzw;
vec4 nativeValue66=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[182]).xxxx));r0.y=nativeValue66.y;
vec4 nativeValue67=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue67.y;
vec4 nativeValue68=((r0).yyyy)*((r5).yyzw);r7.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r7).yyzw)*((C_cb0[158]).xxxx);r5.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((r7).yzwy,(C_cb0[158]).xxxx,(r2).xywx);r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r3).yyyy)*((C_cb0[182]).xxxx);r0.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue72.z;
vec4 nativeValue73=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue73.y;
vec4 nativeValue74=sqrt((r0).yyyy);r0.y=nativeValue74.y;
vec4 nativeValue75=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue75.w;
vec4 nativeValue76=((r1).xyzx)/((r0).wwww);r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x00000000u)),(r2).xywx);r9.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue78.y;
vec4 nativeValue79=mix((r2).xywx,(r9).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r0.y=nativeValue80.y;
vec4 nativeValue81=sqrt((r0).yyyy);r0.y=nativeValue81.y;
vec4 nativeValue82=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue82.w;
vec4 nativeValue83=((r7).yzwy)/((r0).wwww);r10.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue84.xyz;
vec4 nativeValue85=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue85.y;
vec4 nativeValue86=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue88.xyw;
vec4 nativeValue89=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue92.xyw;
vec4 nativeValue93=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r9).xxxy)/((r9).zzzz);r0.yw=nativeValue95.yw;
vec4 nativeValue96=fma((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue96.yw;
vec4 nativeValue97=((r10).xyxx)/((r10).zzzz);r9.xy=nativeValue97.xy;
vec4 nativeValue98=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue98.xy;
vec4 nativeValue99=((r0).yyyw)*((C_cb12[12]).xxxy);r0.yw=nativeValue99.yw;
vec4 nativeValue100=intBitsToFloat(sourceFtoi((r0).ywyy));r11.xy=nativeValue100.xy;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue101.zw;
vec4 nativeValue102=sourceLoad_t1(floatBitsToUint((r11).xyww)).yxzw;r0.y=nativeValue102.y;
vec4 nativeValue103=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue103.y;
vec4 nativeValue104=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue104.y;
vec4 nativeValue105=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue105.xy;
vec4 nativeValue106=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue106.xy;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue107.zw;
vec4 nativeValue108=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r0.w=nativeValue108.w;
vec4 nativeValue109=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue109.w;
vec4 nativeValue110=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue110.w;
vec4 nativeValue111=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue111.xyw;
vec4 nativeValue112=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue112.xyw;
vec4 nativeValue113=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r8.w=nativeValue113.w;
vec4 nativeValue114=inversesqrt((r8).wwww);r8.w=nativeValue114.w;
vec4 nativeValue115=((r8).wwww)*((r9).xyxw);r9.xyw=nativeValue115.xyw;
vec4 nativeValue116=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue116.xyw;
vec4 nativeValue117=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue117.xyw;
vec4 nativeValue118=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r8.w=nativeValue118.w;
vec4 nativeValue119=inversesqrt((r8).wwww);r8.w=nativeValue119.w;
vec4 nativeValue120=((r8).wwww)*((r10).xyxw);r10.xyw=nativeValue120.xyw;
vec4 nativeValue121=(-((r0).wwww))+((r0).yyyy);r8.w=nativeValue121.w;
vec4 nativeValue122=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r9.x=nativeValue122.x;
vec4 nativeValue123=(-((r9).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue123.x;
vec4 nativeValue124=(-((r9).zzzz))+((r0).yyyy);r0.y=nativeValue124.y;
vec4 nativeValue125=(-((r10).zzzz))+((r0).wwww);r0.w=nativeValue125.w;
vec4 nativeValue126=((r0).wwww)*((r0).yyyy);r9.y=nativeValue126.y;
vec4 nativeValue127=uintBitsToFloat(uvec4(lessThan((r9).xyxx,uintBitsToFloat(uvec4(0x3f19999au,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.xy=nativeValue127.xy;
vec4 nativeValue128=uintBitsToFloat(uvec4(lessThan(abs((r8).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r8.w=nativeValue128.w;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r8).wwww))&(floatBitsToUint((r9).yyyy)));r8.w=nativeValue129.w;
vec4 nativeValue130=uintBitsToFloat((floatBitsToUint((r9).xxxx))&(floatBitsToUint((r8).wwww)));r8.w=nativeValue130.w;
vec4 nativeValue131=(abs((r0).wwww))+(abs((r0).yyyy));r9.x=nativeValue131.x;
vec4 nativeValue132=(abs((r0).yyyy))/((r9).xxxx);r0.y=nativeValue132.y;
vec4 nativeValue133=((r1).wwww)+((C_cb0[22]).xxxx);r7.x=nativeValue133.x;
vec4 nativeValue134=vec4(dot(((r10).xywx).xyz,((r7).yzwy).xyz));r1.w=nativeValue134.w;
vec4 nativeValue135=((r1).wwww)+((r1).wwww);r9.x=nativeValue135.x;
vec4 nativeValue136=fma(-((r9).xxxx),(r10).xywx,(r7).yzwy);r9.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r9).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.yzw=nativeValue137.yzw;
vec4 nativeValue138=fma((r0).yyyy,(r5).yyzw,(r2).xxyw);r5.yzw=nativeValue138.yzw;
vec4 nativeValue139=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue139.y;
vec4 nativeValue140=((r0).yyyy)*((r9).yzwy);r11.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r11).xxyz,(C_cb0[22]).xxxx,(r5).yyzw);r5.yzw=nativeValue141.yzw;
vec4 nativeValue142=mix((r8).xxyz,(r5).yyzw,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r5.yzw=nativeValue142.yzw;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.x=nativeValue143.x;
vec4 nativeValue144=mix((r7).yzwx,(r9).yzwx,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r8.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r0.y=nativeValue145.y;
vec4 nativeValue146=fma(-((r1).wwww),(r10).xywx,(r7).yzwy);r9.xyz=nativeValue146.xyz;
vec4 nativeValue147=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.x=nativeValue147.x;
vec4 nativeValue148=inversesqrt((r7).xxxx);r7.x=nativeValue148.x;
vec4 nativeValue149=((r7).xxxx)*((r9).xyzx);r9.xyz=nativeValue149.xyz;
vec4 nativeValue150=vec4(dot(((r9).xyzx).xyz,((r7).yzwy).xyz));r7.x=nativeValue150.x;
vec4 nativeValue151=((r7).xxxx)*(uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)));r7.y=nativeValue151.y;
vec4 nativeValue152=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),(r5).xxxx))*0xffffffffu);r1.w=nativeValue152.w;
vec4 nativeValue153=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue153.w;
vec4 nativeValue154=uintBitsToFloat(uvec4(lessThan((r7).xxxx,uintBitsToFloat(uvec4(0x3dd79436u,0x3dd79436u,0x3dd79436u,0x3dd79436u))))*0xffffffffu);r5.x=nativeValue154.x;
vec4 nativeValue155=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).xxxx)));r0.y=nativeValue155.y;
vec4 nativeValue156=mix((r7).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r5.x=nativeValue156.x;
vec4 nativeValue157=((r5).xxxx)*((r9).xyzx);r7.xyz=nativeValue157.xyz;
vec4 nativeValue158=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue158.xyz;
vec4 nativeValue159=(-((r5).yzwy))+((C_cb12[7]).xyzx);r9.xyz=nativeValue159.xyz;
vec4 nativeValue160=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.x=nativeValue160.x;
vec4 nativeValue161=inversesqrt((r5).xxxx);r5.x=nativeValue161.x;
vec4 nativeValue162=((r5).xxxx)*((r9).xyzx);r9.xyz=nativeValue162.xyz;
vec4 nativeValue163=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue163.w;
vec4 nativeValue164=fma((r9).xyzx,(r0).wwww,(r2).xywx);r9.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r7).xyzx,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue165.xyz;
vec4 nativeValue166=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue166.w;
vec4 nativeValue167=sqrt((r0).wwww);r0.w=nativeValue167.w;
vec4 nativeValue168=((r0).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r5.x=nativeValue168.x;
vec4 nativeValue169=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue169.x;
vec4 nativeValue170=log2((r5).xxxx);r5.x=nativeValue170.x;
vec4 nativeValue171=((r2).zzzz)*((r5).xxxx);r2.z=nativeValue171.z;
vec4 nativeValue172=exp2((r2).zzzz);r2.z=nativeValue172.z;
vec4 nativeValue173=(-((r1).xyzx))+((r7).xyzx);r7.xyz=nativeValue173.xyz;
vec4 nativeValue174=fma((r2).zzzz,(r7).xyzx,(r1).xyzx);r7.xyz=nativeValue174.xyz;
vec4 nativeValue175=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r2.z=nativeValue175.z;
vec4 nativeValue176=sqrt((r2).zzzz);r2.z=nativeValue176.z;
vec4 nativeValue177=((r0).wwww)/((r2).zzzz);r0.w=nativeValue177.w;
vec4 nativeValue178=((r0).wwww)*((r7).xyzx);r7.xyz=nativeValue178.xyz;
vec4 nativeValue179=mix((r5).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r5.xyz=nativeValue179.xyz;
vec4 nativeValue180=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue180.y;
vec4 nativeValue181=mix((r5).xyzx,(r2).xywx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r6.xyz=nativeValue181.xyz;
vec4 nativeValue182=mix((r7).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r8.xyz=nativeValue182.xyz;
vec4 nativeValue183=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue183.x;
uint nativeUavAddress184=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r8).xyzw;
vec4 nativeValue185=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue185.yzw;
uint nativeUavAddress186=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress186<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress186]=(r6).xyzw;
uint nativeUavAddress187=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress187<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress187]=(r3).xyzw;
uint nativeUavAddress188=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress188<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress188]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
