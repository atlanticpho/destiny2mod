#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[196];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t3_s1;
uniform sampler3D C_t3_s2;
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
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r4).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x41f26c9bu,0x41f26c9bu,0x41f26c9bu,0x41f26c9bu))));r1.w=nativeValue15.w;
vec4 nativeValue16=fma((r1).wwww,uintBitsToFloat(uvec4(0x4970f0f1u,0x4970f0f1u,0x4970f0f1u,0x4970f0f1u)),uintBitsToFloat(uvec4(0xc970f0e1u,0xc970f0e1u,0xc970f0e1u,0xc970f0e1u)));r5.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f7fffefu,0x3f800000u,0x00000000u))))*0xffffffffu);r5.yz=nativeValue17.yz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r5).yyyz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.yw=nativeValue18.yw;
vec4 nativeValue19=((r5).wwww)+((r5).yywy);r5.yz=nativeValue19.yz;
vec4 nativeValue20=((r5).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r5.yz=nativeValue20.yz;
vec4 nativeValue21=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.yz=nativeValue21.yz;
vec4 nativeValue22=fract((r5).yyzy);r6.yz=nativeValue22.yz;
vec4 nativeValue23=((r5).xxxx)*((r6).yyyy);r6.x=nativeValue23.x;
vec4 nativeValue24=((r6).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue24.xy;
vec4 nativeValue25=((r5).yyyy)+((r5).xxxx);r1.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r1).wwww));r1.w=nativeValue26.w;
vec4 nativeValue27=((r1).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue27.x;
vec4 nativeValue28=((r1).wwww)*(uintBitsToFloat(uvec4(0xc0e00000u,0xc0e00000u,0xc0e00000u,0xc0e00000u)));r5.y=nativeValue28.y;
vec4 nativeValue29=((r0).wwww)+((r3).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=((r4).wwww)*((r0).wwww);r6.w=nativeValue30.w;
vec4 nativeValue31=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)+((C_cb0[28]).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=(-((r3).xyzx))+((r7).xyzx);r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.y=nativeValue36.y;
vec4 nativeValue37=sqrt((r0).yyyy);r3.w=nativeValue37.w;
vec4 nativeValue38=((r3).wwww)+(uintBitsToFloat(uvec4(0xc0800000u,0xc0800000u,0xc0800000u,0xc0800000u)));r5.z=nativeValue38.z;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3d00adfdu,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r9.xy=nativeValue39.xy;
vec4 nativeValue40=inversesqrt((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)*((r8).xyzx);r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).zzzz))*0xffffffffu);r0.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.z=nativeValue43.z;
vec4 nativeValue44=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r5).zzzz)));r0.y=nativeValue44.y;
vec4 nativeValue45=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((r8).xyzx);r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r10).xxyz,(r9).xxxx,(r3).xxyz);r9.xzw=nativeValue47.xzw;
vec4 nativeAngle48=(r9).yyyy;
vec4 nativeValue48=sin(nativeAngle48);r10.x=nativeValue48.x;
vec4 nativeValue49=cos(nativeAngle48);r11.x=nativeValue49.x;
vec4 nativeValue50=((r10).xxxx)*(uintBitsToFloat(uvec4(0xbf13cd3au,0x3f13cd3au,0x3f13cd3au,0x00000000u)));r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=(-((r7).xxyz))+((r9).xxzw);r11.yzw=nativeValue51.yzw;
vec4 nativeValue52=(-((r10).zzxz))*((r11).wyzw);r12.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r11).zwyz,-((r10).zxzz),-((r12).xyzx));r12.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r11).yzwy).xyz,(-((r10).xzzx)).xyz));r0.y=nativeValue54.y;
vec4 nativeValue55=-((r0).yyyy);r12.w=nativeValue55.w;
vec4 nativeValue56=((r11).yzwy)*((r11).xxxx);r13.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.w=nativeValue57.w;
vec4 nativeValue58=((r12).xyzw)+((r13).xyzw);r12.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r10).zzxz)*((r12).yyzx);r11.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r10).zzzx,(r12).zzxy,-((r11).yyzw));r11.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r11).xxxx,(r12).xyzx,(r11).yzwy);r11.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r12).wwww,(r10).xyzx,(r11).xyzx);r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r7).xyzx)+((r10).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=(-((r9).xzwx))+((r7).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=sourceMax(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)),(C_cb0[22]).xxxx);r0.y=nativeValue65.y;
vec4 nativeValue66=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r7).xyzx,(C_cb0[22]).xxxx,(r9).xzwx);r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue69.xyz;
vec4 nativeValue70=textureLod(C_t3_s1,((r9).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r9).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r9.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=textureLod(C_t3_s2,((r10).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r10).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r10.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r10).xyzx)*((C_cb0[9]).yyyy);r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r10).xyzx)*((C_cb0[22]).xxxx);r10.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x00000000u)),(r10).xyzx);r9.xyz=nativeValue77.xyz;
vec4 nativeValue78=log2((r3).wwww);r0.y=nativeValue78.y;
vec4 nativeValue79=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.y=nativeValue79.y;
vec4 nativeValue80=exp2((r0).yyyy);r0.y=nativeValue80.y;
vec4 nativeValue81=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue81.y;
vec4 nativeValue82=((r0).yyyy)*((r5).yyyy);r0.y=nativeValue82.y;
vec4 nativeValue83=((r0).yyyy)*((C_cb0[22]).xxxx);r0.y=nativeValue83.y;
vec4 nativeValue84=fma((r8).xxyz,(r0).yyyy,(r1).xxyz);r5.yzw=nativeValue84.yzw;
vec4 nativeValue85=((r3).xyzx)+(-((r7).xyzx));r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r1).wwww,(r8).xyzx,(r7).xyzx);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=(-((r9).xxyz))+((r5).yyzw);r5.yzw=nativeValue87.yzw;
vec4 nativeValue88=fma((r1).wwww,(r5).yyzw,(r9).xxyz);r5.yzw=nativeValue88.yzw;
vec4 nativeValue89=((r5).xxxx)*((C_cb0[194]).xyzx);r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r8).xyzx,(C_cb0[193]).xxxx,(r5).yzwy);r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r5).xyzx,(C_cb0[156]).xxxx,(r7).xyzx);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r4).xxxx)*((C_cb0[195]).xxxx);r0.y=nativeValue92.y;
vec4 nativeValue93=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue93.y;
vec4 nativeValue94=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue94.y;
vec4 nativeValue95=sqrt((r0).yyyy);r0.y=nativeValue95.y;
vec4 nativeValue96=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.w=nativeValue96.w;
vec4 nativeValue97=((r1).xyzx)/((r1).wwww);r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r3).xyzx);r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue99.y;
vec4 nativeValue100=mix((r3).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue101.y;
vec4 nativeValue102=sqrt((r0).yyyy);r0.y=nativeValue102.y;
vec4 nativeValue103=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r9.xy=nativeValue103.xy;
vec4 nativeValue104=((r5).xxyz)/((r9).xxxx);r9.xzw=nativeValue104.xzw;
vec4 nativeValue105=fma((r9).xxzw,uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x3dcccccdu,0x3dcccccdu)),(r7).xxyz);r9.xzw=nativeValue105.xzw;
vec4 nativeValue106=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r1.w=nativeValue106.w;
vec4 nativeValue107=mix((r7).xxyz,(r9).xxzw,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r9.xzw=nativeValue107.xzw;
vec4 nativeValue108=((r8).yyyy)*((C_cb12[1]).xywx);r10.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb12[0]).xyxw,(r8).xxxx,(r10).xyxz);r8.xyw=nativeValue109.xyw;
vec4 nativeValue110=fma((C_cb12[2]).xywx,(r8).zzzz,(r8).xywx);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r8).xyzx)+((C_cb12[3]).xywx);r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r9).zzzz)*((C_cb12[1]).xywx);r10.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((C_cb12[0]).xywx,(r9).xxxx,(r10).xyzx);r10.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((C_cb12[2]).xxyw,(r9).wwww,(r10).xxyz);r9.xzw=nativeValue114.xzw;
vec4 nativeValue115=((r9).xxzw)+((C_cb12[3]).xxyw);r9.xzw=nativeValue115.xzw;
vec4 nativeValue116=((r8).xyxx)/((r8).zzzz);r8.xy=nativeValue116.xy;
vec4 nativeValue117=fma((r8).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue117.xy;
vec4 nativeValue118=((r9).xxzx)/((r9).wwww);r9.xz=nativeValue118.xz;
vec4 nativeValue119=fma((r9).xxzx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r9.xz=nativeValue119.xz;
vec4 nativeValue120=((r8).xyxx)*((C_cb12[12]).xyxx);r8.xy=nativeValue120.xy;
vec4 nativeValue121=intBitsToFloat(sourceFtoi((r8).xyxx));r10.xy=nativeValue121.xy;
vec4 nativeValue122=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.zw=nativeValue122.zw;
vec4 nativeValue123=sourceLoad_t1(floatBitsToUint((r10).xyww)).yzwx;r1.w=nativeValue123.w;
vec4 nativeValue124=fma((r1).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r1.w=nativeValue124.w;
vec4 nativeValue125=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).wwww);r1.w=nativeValue125.w;
vec4 nativeValue126=((r9).xzxx)*((C_cb12[12]).xyxx);r8.xy=nativeValue126.xy;
vec4 nativeValue127=intBitsToFloat(sourceFtoi((r8).xyxx));r11.xy=nativeValue127.xy;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue128.zw;
vec4 nativeValue129=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzwx;r3.w=nativeValue129.w;
vec4 nativeValue130=fma((r3).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r3.w=nativeValue130.w;
vec4 nativeValue131=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue131.w;
vec4 nativeValue132=sourceLoad_t0(floatBitsToUint((r10).xyzw)).xywz;r8.xyw=nativeValue132.xyw;
vec4 nativeValue133=fma((r8).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r8.xyw=nativeValue133.xyw;
vec4 nativeValue134=vec4(dot(((r8).xywx).xyz,((r8).xywx).xyz));r5.w=nativeValue134.w;
vec4 nativeValue135=inversesqrt((r5).wwww);r5.w=nativeValue135.w;
vec4 nativeValue136=((r5).wwww)*((r8).xyxw);r8.xyw=nativeValue136.xyw;
vec4 nativeValue137=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xyzw;r10.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r10).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r10.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r5.w=nativeValue139.w;
vec4 nativeValue140=inversesqrt((r5).wwww);r5.w=nativeValue140.w;
vec4 nativeValue141=((r5).wwww)*((r10).xyzx);r10.xyz=nativeValue141.xyz;
vec4 nativeValue142=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r9).xzxx))*0xffffffffu);r11.xy=nativeValue142.xy;
vec4 nativeValue143=uintBitsToFloat(uvec4(lessThan((r9).xxzx,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xz=nativeValue143.xz;
vec4 nativeValue144=uintBitsToFloat((floatBitsToUint((r9).xxxx))&(floatBitsToUint((r11).xxxx)));r5.w=nativeValue144.w;
vec4 nativeValue145=uintBitsToFloat((floatBitsToUint((r11).yyyy))&(floatBitsToUint((r5).wwww)));r5.w=nativeValue145.w;
vec4 nativeValue146=uintBitsToFloat((floatBitsToUint((r9).zzzz))&(floatBitsToUint((r5).wwww)));r5.w=nativeValue146.w;
vec4 nativeValue147=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww,notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r0.w=nativeValue147.w;
vec4 nativeValue148=(-((r8).zzzz))+((r1).wwww);r5.w=nativeValue148.w;
vec4 nativeValue149=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).wwww))*0xffffffffu);r7.w=nativeValue149.w;
vec4 nativeValue150=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww,notEqual(floatBitsToUint((r7).wwww),uvec4(0u)));r11.w=nativeValue150.w;
vec4 nativeValue151=((r1).wwww)+(-((r3).wwww));r0.w=nativeValue151.w;
vec4 nativeValue152=vec4(dot(((r8).xywx).xyz,((r10).xyzx).xyz));r1.w=nativeValue152.w;
vec4 nativeValue153=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue153.w;
vec4 nativeValue154=(-((r9).wwww))+((r3).wwww);r3.w=nativeValue154.w;
vec4 nativeValue155=((r3).wwww)*((r5).wwww);r5.w=nativeValue155.w;
vec4 nativeValue156=uintBitsToFloat(uvec4(lessThan((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.w=nativeValue156.w;
vec4 nativeValue157=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r0.w=nativeValue157.w;
vec4 nativeValue158=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r5).wwww)));r0.w=nativeValue158.w;
vec4 nativeValue159=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r1.w=nativeValue159.w;
vec4 nativeValue160=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r1).wwww)));r0.w=nativeValue160.w;
vec4 nativeValue161=((r5).xyzx)/((r9).yyyy);r8.xyz=nativeValue161.xyz;
vec4 nativeValue162=vec4(dot(((r10).xyzx).xyz,((r8).xyzx).xyz));r1.w=nativeValue162.w;
vec4 nativeValue163=((r1).wwww)+((r1).wwww);r5.w=nativeValue163.w;
vec4 nativeValue164=fma(-((r5).wwww),(r10).xyzx,(r8).xyzx);r9.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma(-((r1).wwww),(r10).xyzx,(r8).xyzx);r8.xyz=nativeValue165.xyz;
vec4 nativeValue166=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r1.w=nativeValue166.w;
vec4 nativeValue167=inversesqrt((r1).wwww);r1.w=nativeValue167.w;
vec4 nativeValue168=fma((r8).xyzx,(r1).wwww,-((r9).xyzx));r8.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),(r9).xyzx);r8.xyz=nativeValue169.xyz;
vec4 nativeValue170=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r1.w=nativeValue170.w;
vec4 nativeValue171=inversesqrt((r1).wwww);r1.w=nativeValue171.w;
vec4 nativeValue172=((r1).wwww)*((r8).xyzx);r8.xyz=nativeValue172.xyz;
vec4 nativeValue173=((r0).yyyy)*((r8).xyzx);r8.xyz=nativeValue173.xyz;
vec4 nativeValue174=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x00000000u)));r8.xyz=nativeValue174.xyz;
vec4 nativeValue175=fma((r8).xyzx,(C_cb0[22]).xxxx,(r3).xyzx);r9.xyz=nativeValue175.xyz;
vec4 nativeValue176=mix((r7).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r7.xyz=nativeValue176.xyz;
vec4 nativeValue177=mix((r5).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r8.xyz=nativeValue177.xyz;
vec4 nativeValue178=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue178.y;
vec4 nativeValue179=vec4(dot(((r10).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue179.w;
vec4 nativeValue180=fma(-((r0).wwww),(r10).xyzx,(r5).xyzx);r9.xyz=nativeValue180.xyz;
vec4 nativeValue181=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r1.w=nativeValue181.w;
vec4 nativeValue182=inversesqrt((r1).wwww);r1.w=nativeValue182.w;
vec4 nativeValue183=((r1).wwww)*((r9).xyzx);r9.xyz=nativeValue183.xyz;
vec4 nativeValue184=vec4(dot(((r9).xyzx).xyz,((r5).xyzx).xyz));r1.w=nativeValue184.w;
vec4 nativeValue185=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f7851ecu,0x3f7851ecu,0x3f7851ecu,0x3f7851ecu)));r5.x=nativeValue185.x;
vec4 nativeValue186=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu))))*0xffffffffu);r0.w=nativeValue186.w;
vec4 nativeValue187=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.w=nativeValue187.w;
vec4 nativeValue188=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3d53224fu,0x3d53224fu,0x3d53224fu,0x3d53224fu))))*0xffffffffu);r1.w=nativeValue188.w;
vec4 nativeValue189=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).wwww)));r0.y=nativeValue189.y;
vec4 nativeValue190=mix((r5).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.w=nativeValue190.w;
vec4 nativeValue191=((r1).wwww)*((r9).xyzx);r5.xyz=nativeValue191.xyz;
vec4 nativeValue192=mix((r8).xyzx,(r5).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r5.xyz=nativeValue192.xyz;
vec4 nativeValue193=(-((r7).xyzx))+((C_cb12[7]).xyzx);r8.xyz=nativeValue193.xyz;
vec4 nativeValue194=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r1.w=nativeValue194.w;
vec4 nativeValue195=inversesqrt((r1).wwww);r1.w=nativeValue195.w;
vec4 nativeValue196=((r1).wwww)*((r8).xyzx);r8.xyz=nativeValue196.xyz;
vec4 nativeValue197=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.w=nativeValue197.w;
vec4 nativeValue198=fma((r8).xyzx,(r1).wwww,(r3).xyzx);r8.xyz=nativeValue198.xyz;
vec4 nativeValue199=fma((r5).xyzx,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue199.xyz;
vec4 nativeValue200=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r1.w=nativeValue200.w;
vec4 nativeValue201=sqrt((r1).wwww);r1.w=nativeValue201.w;
vec4 nativeValue202=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue202.w;
vec4 nativeValue203=inversesqrt((r3).wwww);r3.w=nativeValue203.w;
vec4 nativeValue204=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue204.w;
vec4 nativeValue205=(-((r1).xyzx))+((r5).xyzx);r5.xyz=nativeValue205.xyz;
vec4 nativeValue206=fma((r3).wwww,(r5).xyzx,(r1).xyzx);r5.xyz=nativeValue206.xyz;
vec4 nativeValue207=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue207.w;
vec4 nativeValue208=sqrt((r3).wwww);r3.w=nativeValue208.w;
vec4 nativeValue209=((r1).wwww)/((r3).wwww);r1.w=nativeValue209.w;
vec4 nativeValue210=((r1).wwww)*((r5).xyzx);r5.xyz=nativeValue210.xyz;
vec4 nativeValue211=mix((r7).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r7.xyz=nativeValue211.xyz;
vec4 nativeValue212=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue212.y;
vec4 nativeValue213=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r11.xyz=nativeValue213.xyz;
vec4 nativeValue214=mix((r5).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r6.xyz=nativeValue214.xyz;
uint nativeUavAddress215=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress215<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress215]=(r6).xyzw;
vec4 nativeValue216=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue216.yzw;
uint nativeUavAddress217=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress217<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress217]=(r11).xyzw;
uint nativeUavAddress218=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress218<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress218]=(r4).xyzw;
vec4 nativeValue219=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue219.yzw;
uint nativeUavAddress220=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress220<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress220]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
