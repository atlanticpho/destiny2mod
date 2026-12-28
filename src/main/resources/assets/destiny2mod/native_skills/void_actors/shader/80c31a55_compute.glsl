#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[165];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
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
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.y=nativeValue14.y;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r5).xyxx));r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue16.x;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r4).yyyy);r5.y=nativeValue17.y;
vec4 nativeValue18=sourceSat((r4).wwww);r5.z=nativeValue18.z;
vec4 nativeValue19=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r5.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r2).zwzz);r6.xy=nativeValue20.xy;
vec4 nativeValue21=fma((r6).xxyx,uintBitsToFloat(uvec4(0x3f199999u,0x00000000u,0x400cccbcu,0x00000000u)),uintBitsToFloat(uvec4(0x3e99999au,0x00000000u,0xbf999978u,0x00000000u)));r6.xz=nativeValue21.xz;
vec4 nativeValue22=((r6).yyyy)*((r6).yyyy);r5.w=nativeValue22.w;
vec4 nativeValue23=((r5).wwww)*((r6).zzzz);r5.w=nativeValue23.w;
vec4 nativeValue24=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.w=nativeValue24.w;
vec4 nativeValue25=((r5).wwww)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r5.w=nativeValue25.w;
vec4 nativeValue26=((r3).xxxx)+((r5).yyyy);r3.x=nativeValue26.x;
vec4 nativeValue27=((r5).zzzz)*((C_cb0[163]).xxyz);r6.yzw=nativeValue27.yzw;
vec4 nativeValue28=fma((r6).yyzw,(C_cb0[162]).xxxx,(r1).xxyz);r6.yzw=nativeValue28.yzw;
vec4 nativeValue29=sourceSat((C_cb0[164]).xxxx);r5.y=nativeValue29.y;
vec4 nativeValue30=(-((r5).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue30.y;
vec4 nativeValue31=((r5).yyyy)*((r6).yyzw);r7.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r7).yyzw)*((C_cb0[149]).xxxx);r6.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r7).yzwy,(C_cb0[149]).xxxx,(r0).yzwy);r8.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r3).yyyy)*((C_cb0[164]).xxxx);r5.y=nativeValue34.y;
vec4 nativeValue35=fma((r5).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue35.z;
vec4 nativeValue36=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r5.y=nativeValue36.y;
vec4 nativeValue37=sqrt((r5).yyyy);r5.y=nativeValue37.y;
vec4 nativeValue38=((r5).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.z=nativeValue38.z;
vec4 nativeValue39=((r1).xyzx)/((r5).zzzz);r9.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r0).yzwy);r9.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r5).yyyy))*0xffffffffu);r5.y=nativeValue41.y;
vec4 nativeValue42=mix((r0).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r5.y=nativeValue43.y;
vec4 nativeValue44=sqrt((r5).yyyy);r5.y=nativeValue44.y;
vec4 nativeValue45=((r5).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.z=nativeValue45.z;
vec4 nativeValue46=((r7).yzwy)/((r5).zzzz);r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r5).yyyy))*0xffffffffu);r5.y=nativeValue48.y;
vec4 nativeValue49=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue51.xyw;
vec4 nativeValue52=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue55.xyw;
vec4 nativeValue56=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r9).xxyx)/((r9).zzzz);r5.yz=nativeValue58.yz;
vec4 nativeValue59=fma((r5).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.yz=nativeValue59.yz;
vec4 nativeValue60=((r10).xyxx)/((r10).zzzz);r9.xy=nativeValue60.xy;
vec4 nativeValue61=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue61.xy;
vec4 nativeValue62=((r5).yyzy)*((C_cb12[12]).xxyx);r5.yz=nativeValue62.yz;
vec4 nativeValue63=intBitsToFloat(sourceFtoi((r5).yzyy));r11.xy=nativeValue63.xy;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue64.zw;
vec4 nativeValue65=sourceLoad_t1(floatBitsToUint((r11).xyww)).yxzw;r5.y=nativeValue65.y;
vec4 nativeValue66=fma((r5).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r5.y=nativeValue66.y;
vec4 nativeValue67=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).yyyy);r5.y=nativeValue67.y;
vec4 nativeValue68=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue68.xy;
vec4 nativeValue69=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue69.xy;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue70.zw;
vec4 nativeValue71=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzxw;r5.z=nativeValue71.z;
vec4 nativeValue72=fma((r5).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r5.z=nativeValue72.z;
vec4 nativeValue73=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).zzzz);r5.z=nativeValue73.z;
vec4 nativeValue74=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue75.xyw;
vec4 nativeValue76=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r8.w=nativeValue76.w;
vec4 nativeValue77=inversesqrt((r8).wwww);r8.w=nativeValue77.w;
vec4 nativeValue78=((r8).wwww)*((r9).xyxw);r9.xyw=nativeValue78.xyw;
vec4 nativeValue79=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue79.xyw;
vec4 nativeValue80=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue80.xyw;
vec4 nativeValue81=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r8.w=nativeValue81.w;
vec4 nativeValue82=inversesqrt((r8).wwww);r8.w=nativeValue82.w;
vec4 nativeValue83=((r8).wwww)*((r10).xyxw);r10.xyw=nativeValue83.xyw;
vec4 nativeValue84=(-((r5).zzzz))+((r5).yyyy);r8.w=nativeValue84.w;
vec4 nativeValue85=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r9.x=nativeValue85.x;
vec4 nativeValue86=(-((r9).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue86.x;
vec4 nativeValue87=(-((r9).zzzz))+((r5).yyyy);r5.y=nativeValue87.y;
vec4 nativeValue88=(-((r10).zzzz))+((r5).zzzz);r5.z=nativeValue88.z;
vec4 nativeValue89=((r5).zzzz)*((r5).yyyy);r9.y=nativeValue89.y;
vec4 nativeValue90=uintBitsToFloat(uvec4(lessThan((r9).xyxx,uintBitsToFloat(uvec4(0x3f19999au,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.xy=nativeValue90.xy;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan(abs((r8).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r8.w=nativeValue91.w;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r8).wwww))&(floatBitsToUint((r9).yyyy)));r8.w=nativeValue92.w;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r9).xxxx))&(floatBitsToUint((r8).wwww)));r8.w=nativeValue93.w;
vec4 nativeValue94=(abs((r5).zzzz))+(abs((r5).yyyy));r9.x=nativeValue94.x;
vec4 nativeValue95=(abs((r5).yyyy))/((r9).xxxx);r5.y=nativeValue95.y;
vec4 nativeValue96=((r1).wwww)+((C_cb0[22]).xxxx);r7.x=nativeValue96.x;
vec4 nativeValue97=vec4(dot(((r10).xywx).xyz,((r7).yzwy).xyz));r1.w=nativeValue97.w;
vec4 nativeValue98=((r1).wwww)+((r1).wwww);r9.x=nativeValue98.x;
vec4 nativeValue99=fma(-((r9).xxxx),(r10).xywx,(r7).yzwy);r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r5).wwww)*((r9).xxyz);r9.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r5).yyyy,(r6).yyzw,(r0).yyzw);r6.yzw=nativeValue101.yzw;
vec4 nativeValue102=(-((r5).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue102.y;
vec4 nativeValue103=((r5).yyyy)*((r9).yzwy);r11.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r11).xxyz,(C_cb0[22]).xxxx,(r6).yyzw);r6.yzw=nativeValue104.yzw;
vec4 nativeValue105=mix((r8).xxyz,(r6).yyzw,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r6.yzw=nativeValue105.yzw;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.x=nativeValue106.x;
vec4 nativeValue107=mix((r7).yzwx,(r9).yzwx,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r8.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=uintBitsToFloat(uvec4(lessThan(abs((r5).zzzz),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r5.y=nativeValue108.y;
vec4 nativeValue109=fma(-((r1).wwww),(r10).xywx,(r7).yzwy);r9.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.w=nativeValue110.w;
vec4 nativeValue111=inversesqrt((r5).wwww);r5.w=nativeValue111.w;
vec4 nativeValue112=((r5).wwww)*((r9).xyzx);r9.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot(((r9).xyzx).xyz,((r7).yzwy).xyz));r5.w=nativeValue113.w;
vec4 nativeValue114=(-((r6).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue114.x;
vec4 nativeValue115=((r5).wwww)*((r6).xxxx);r5.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r1.w=nativeValue116.w;
vec4 nativeValue117=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue117.w;
vec4 nativeValue118=uintBitsToFloat(uvec4(lessThan((r5).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au))))*0xffffffffu);r6.x=nativeValue118.x;
vec4 nativeValue119=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r6).xxxx)));r5.y=nativeValue119.y;
vec4 nativeValue120=mix((r5).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r5.w=nativeValue120.w;
vec4 nativeValue121=((r5).wwww)*((r9).xyzx);r7.xyz=nativeValue121.xyz;
vec4 nativeValue122=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue122.xyz;
vec4 nativeValue123=(-((r6).yzwy))+((C_cb12[7]).xyzx);r9.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.w=nativeValue124.w;
vec4 nativeValue125=inversesqrt((r5).wwww);r5.w=nativeValue125.w;
vec4 nativeValue126=((r5).wwww)*((r9).xyzx);r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=(-((r5).zzzz))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r5.z=nativeValue127.z;
vec4 nativeValue128=fma((r9).xyzx,(r5).zzzz,(r0).yzwy);r9.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r7).xyzx,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=mix((r6).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r5).yyyy)));r1.w=nativeValue131.w;
vec4 nativeValue132=mix((r6).xyzx,(r0).yzwy,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue132.xyz;
vec4 nativeValue133=mix((r7).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r8.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r6).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx));r0.yzw=nativeValue134.yzw;
vec4 nativeValue135=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz),-((r0).yzwy));r1.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz));r0.y=nativeValue136.y;
vec4 nativeValue137=-((r0).yyyy);r1.w=nativeValue137.w;
vec4 nativeValue138=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r7.xyz=nativeValue138.xyz;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue139.w;
vec4 nativeValue140=((r1).xyzw)+((r7).xyzw);r1.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r1).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=fma((r1).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue144.yzw;
vec4 nativeValue145=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xxyz);r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue147.y;
vec4 nativeValue148=sqrt((r0).yyyy);r6.w=nativeValue148.w;
vec4 nativeValue149=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue149.x;
uint nativeUavAddress150=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r8).xyzw;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue151.xyzw;
uint nativeUavAddress152=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r6).xyzw;
uint nativeUavAddress153=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r3).xyzw;
uint nativeUavAddress154=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r4).xyzw;
uint nativeUavAddress155=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
