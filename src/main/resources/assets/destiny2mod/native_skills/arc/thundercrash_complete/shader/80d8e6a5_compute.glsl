#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[178];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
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
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r0).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.y=nativeValue14.y;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r5).xyxx));r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue16.x;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r3).wwww);r5.y=nativeValue17.y;
vec4 nativeValue18=sourceSat((r1).yzwy);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=sourceSat((r4).xxxx);r5.z=nativeValue19.z;
vec4 nativeValue20=fma((r5).zzzz,uintBitsToFloat(uvec4(0xbf666666u,0xbf666666u,0xbf666666u,0xbf666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue20.z;
vec4 nativeValue21=fma((r6).xyxz,uintBitsToFloat(uvec4(0x3e800000u,0x3f199999u,0x00000000u,0x400cccbcu)),uintBitsToFloat(uvec4(0x3f400000u,0x3e99999au,0x00000000u,0xbf999978u)));r6.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r6).zzzz)*((r6).zzzz);r5.w=nativeValue22.w;
vec4 nativeValue23=((r5).wwww)*((r6).wwww);r5.w=nativeValue23.w;
vec4 nativeValue24=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.w=nativeValue24.w;
vec4 nativeValue25=((r5).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.w=nativeValue25.w;
vec4 nativeValue26=((r2).wwww)+((r5).yyyy);r7.w=nativeValue26.w;
vec4 nativeValue27=((r6).xxxx)*((C_cb0[176]).xxyz);r6.xzw=nativeValue27.xzw;
vec4 nativeValue28=fma((r6).xxzw,(C_cb0[175]).xxxx,(r0).yyzw);r6.xzw=nativeValue28.xzw;
vec4 nativeValue29=sourceSat((C_cb0[177]).xxxx);r2.w=nativeValue29.w;
vec4 nativeValue30=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue30.w;
vec4 nativeValue31=((r2).wwww)*((r6).xxzw);r6.xzw=nativeValue31.xzw;
vec4 nativeValue32=((r6).xzwx)*((C_cb0[162]).xxxx);r8.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r6).xzwx,(C_cb0[162]).xxxx,(r2).xyzx);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r3).xxxx)*((C_cb0[177]).xxxx);r2.w=nativeValue34.w;
vec4 nativeValue35=fma((r2).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue35.y;
vec4 nativeValue36=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r2.w=nativeValue36.w;
vec4 nativeValue37=sqrt((r2).wwww);r2.w=nativeValue37.w;
vec4 nativeValue38=((r2).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.y=nativeValue38.y;
vec4 nativeValue39=((r0).yzwy)/((r5).yyyy);r10.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r2).xyzx);r10.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r2).wwww))*0xffffffffu);r2.w=nativeValue41.w;
vec4 nativeValue42=mix((r2).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=vec4(dot(((r6).xzwx).xyz,((r6).xzwx).xyz));r2.w=nativeValue43.w;
vec4 nativeValue44=sqrt((r2).wwww);r2.w=nativeValue44.w;
vec4 nativeValue45=((r2).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.y=nativeValue45.y;
vec4 nativeValue46=((r6).xzwx)/((r5).yyyy);r11.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r9).xyzx);r11.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r2).wwww))*0xffffffffu);r2.w=nativeValue48.w;
vec4 nativeValue49=mix((r9).xyzx,(r11).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r11.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r10).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((C_cb12[0]).xyxw,(r10).xxxx,(r12).xyxz);r10.xyw=nativeValue51.xyw;
vec4 nativeValue52=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r11).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb12[0]).xyxw,(r11).xxxx,(r12).xyxz);r11.xyw=nativeValue55.xyw;
vec4 nativeValue56=fma((C_cb12[2]).xywx,(r11).zzzz,(r11).xywx);r11.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r11).xyzx)+((C_cb12[3]).xywx);r11.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue58.xy;
vec4 nativeValue59=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue59.xy;
vec4 nativeValue60=((r11).xyxx)/((r11).zzzz);r11.xy=nativeValue60.xy;
vec4 nativeValue61=fma((r11).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue61.xy;
vec4 nativeValue62=((r10).xyxx)*((C_cb12[12]).xyxx);r10.xy=nativeValue62.xy;
vec4 nativeValue63=intBitsToFloat(sourceFtoi((r10).xyxx));r12.xy=nativeValue63.xy;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue64.zw;
vec4 nativeValue65=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r2.w=nativeValue65.w;
vec4 nativeValue66=fma((r2).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r2.w=nativeValue66.w;
vec4 nativeValue67=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).wwww);r2.w=nativeValue67.w;
vec4 nativeValue68=((r11).xyxx)*((C_cb12[12]).xyxx);r10.xy=nativeValue68.xy;
vec4 nativeValue69=intBitsToFloat(sourceFtoi((r10).xyxx));r13.xy=nativeValue69.xy;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue70.zw;
vec4 nativeValue71=sourceLoad_t1(floatBitsToUint((r13).xyww)).yxzw;r5.y=nativeValue71.y;
vec4 nativeValue72=fma((r5).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r5.y=nativeValue72.y;
vec4 nativeValue73=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).yyyy);r5.y=nativeValue73.y;
vec4 nativeValue74=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue75.xyw;
vec4 nativeValue76=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r8.w=nativeValue76.w;
vec4 nativeValue77=inversesqrt((r8).wwww);r8.w=nativeValue77.w;
vec4 nativeValue78=((r8).wwww)*((r10).xyxw);r10.xyw=nativeValue78.xyw;
vec4 nativeValue79=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xywz;r11.xyw=nativeValue79.xyw;
vec4 nativeValue80=fma((r11).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r11.xyw=nativeValue80.xyw;
vec4 nativeValue81=vec4(dot(((r11).xywx).xyz,((r11).xywx).xyz));r8.w=nativeValue81.w;
vec4 nativeValue82=inversesqrt((r8).wwww);r8.w=nativeValue82.w;
vec4 nativeValue83=((r8).wwww)*((r11).xyxw);r11.xyw=nativeValue83.xyw;
vec4 nativeValue84=((r2).wwww)+(-((r5).yyyy));r8.w=nativeValue84.w;
vec4 nativeValue85=vec4(dot(((r10).xywx).xyz,((r11).xywx).xyz));r9.w=nativeValue85.w;
vec4 nativeValue86=(-((r9).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue86.w;
vec4 nativeValue87=(-((r10).zzzz))+((r2).wwww);r2.w=nativeValue87.w;
vec4 nativeValue88=(-((r11).zzzz))+((r5).yyyy);r5.y=nativeValue88.y;
vec4 nativeValue89=((r2).wwww)*((r5).yyyy);r10.x=nativeValue89.x;
vec4 nativeValue90=uintBitsToFloat(uvec4(lessThan((r10).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r10.x=nativeValue90.x;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan(abs((r8).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r8.w=nativeValue91.w;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r8).wwww))&(floatBitsToUint((r10).xxxx)));r8.w=nativeValue92.w;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan((r9).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r9.w=nativeValue93.w;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r8).wwww))&(floatBitsToUint((r9).wwww)));r8.w=nativeValue94.w;
vec4 nativeValue95=(abs((r2).wwww))+(abs((r5).yyyy));r9.w=nativeValue95.w;
vec4 nativeValue96=(abs((r2).wwww))/((r9).wwww);r2.w=nativeValue96.w;
vec4 nativeValue97=vec4(dot(((r11).xywx).xyz,((r6).xzwx).xyz));r9.w=nativeValue97.w;
vec4 nativeValue98=((r9).wwww)+((r9).wwww);r10.x=nativeValue98.x;
vec4 nativeValue99=fma(-((r10).xxxx),(r11).xywx,(r6).xzwx);r10.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r5).wwww)*((r10).xyzx);r10.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r2).wwww,(r8).xyzx,(r2).xyzx);r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue102.w;
vec4 nativeValue103=((r2).wwww)*((r10).xyzx);r12.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r12).xyzx,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=mix((r9).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=mix((r6).xzwx,(r10).xyzx,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat(uvec4(lessThan(abs((r5).yyyy),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r2.w=nativeValue107.w;
vec4 nativeValue108=fma(-((r9).wwww),(r11).xywx,(r6).xzwx);r10.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r5.w=nativeValue109.w;
vec4 nativeValue110=inversesqrt((r5).wwww);r5.w=nativeValue110.w;
vec4 nativeValue111=((r5).wwww)*((r10).xyzx);r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot(((r10).xyzx).xyz,((r6).xzwx).xyz));r5.w=nativeValue112.w;
vec4 nativeValue113=(-((r6).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue113.x;
vec4 nativeValue114=((r5).wwww)*((r6).xxxx);r5.w=nativeValue114.w;
vec4 nativeValue115=uintBitsToFloat(uvec4(lessThan(abs((r9).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r6.x=nativeValue115.x;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((r6).xxxx)));r6.x=nativeValue116.x;
vec4 nativeValue117=uintBitsToFloat(uvec4(lessThan((r5).wwww,(r5).zzzz))*0xffffffffu);r5.z=nativeValue117.z;
vec4 nativeValue118=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((r5).zzzz)));r2.w=nativeValue118.w;
vec4 nativeValue119=mix((r5).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r5.z=nativeValue119.z;
vec4 nativeValue120=((r5).zzzz)*((r10).xxyz);r6.yzw=nativeValue120.yzw;
vec4 nativeValue121=mix((r9).xxyz,(r6).yyzw,notEqual(floatBitsToUint((r6).xxxx),uvec4(0u)));r6.yzw=nativeValue121.yzw;
vec4 nativeValue122=(-((r8).xyzx))+((C_cb12[7]).xyzx);r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue123.z;
vec4 nativeValue124=inversesqrt((r5).zzzz);r5.z=nativeValue124.z;
vec4 nativeValue125=((r5).zzzz)*((r9).xyzx);r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=(-((r5).yyyy))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r5.y=nativeValue126.y;
vec4 nativeValue127=fma((r9).xxyz,(r5).yyyy,(r2).xxyz);r5.yzw=nativeValue127.yzw;
vec4 nativeValue128=fma((r6).yyzw,(C_cb0[22]).xxxx,(r5).yyzw);r5.yzw=nativeValue128.yzw;
vec4 nativeValue129=mix((r8).xxyz,(r5).yyzw,notEqual(floatBitsToUint((r6).xxxx),uvec4(0u)));r5.yzw=nativeValue129.yzw;
vec4 nativeValue130=uintBitsToFloat((floatBitsToUint((r6).xxxx))&(floatBitsToUint((r2).wwww)));r2.w=nativeValue130.w;
vec4 nativeValue131=mix((r5).yzwy,(r2).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r7.xyz=nativeValue131.xyz;
vec4 nativeValue132=mix((r6).yzwy,(r0).yzwy,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r2.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r7).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx));r0.yzw=nativeValue133.yzw;
vec4 nativeValue134=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz),-((r0).yzwy));r6.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz));r0.y=nativeValue135.y;
vec4 nativeValue136=-((r0).yyyy);r6.w=nativeValue136.w;
vec4 nativeValue137=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r8.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue138.w;
vec4 nativeValue139=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r0.yzw=nativeValue140.yzw;
vec4 nativeValue141=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xxyz);r0.yzw=nativeValue144.yzw;
vec4 nativeValue145=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue146.y;
vec4 nativeValue147=sqrt((r0).yyyy);r2.w=nativeValue147.w;
vec4 nativeValue148=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue148.x;
uint nativeUavAddress149=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r2).xyzw;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue150.xyzw;
uint nativeUavAddress151=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r7).xyzw;
uint nativeUavAddress152=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r3).xyzw;
uint nativeUavAddress153=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r4).xyzw;
uint nativeUavAddress154=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
