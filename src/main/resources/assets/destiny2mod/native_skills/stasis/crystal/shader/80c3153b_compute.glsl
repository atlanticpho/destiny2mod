#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[180];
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue16.z;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue17.yz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue18.y;
vec4 nativeValue19=((C_cb0[22]).xxxx)/((r5).xxxx);r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r5).yzyy);r7.xy=nativeValue20.xy;
vec4 nativeValue21=sourceSat((r6).zzzz);r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f199999u,0x3f199999u,0x3f199999u,0x3f199999u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r0.w=nativeValue22.w;
vec4 nativeValue23=fma((r7).xyxx,uintBitsToFloat(uvec4(0x3e800000u,0xbf733333u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f800000u,0x00000000u,0x00000000u)));r7.xy=nativeValue23.xy;
vec4 nativeValue24=sourceSat((r1).wwww);r4.w=nativeValue24.w;
vec4 nativeValue25=(-((r4).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue25.w;
vec4 nativeValue26=fma((r4).wwww,uintBitsToFloat(uvec4(0xc1180000u,0xc1180000u,0xc1180000u,0xc1180000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r4.w=nativeValue26.w;
vec4 nativeValue27=((r0).zzzz)+((r3).xxxx);r3.x=nativeValue27.x;
vec4 nativeValue28=((r7).xxxx)*((C_cb0[178]).xxyz);r7.xzw=nativeValue28.xzw;
vec4 nativeValue29=fma((r7).xxzw,(C_cb0[177]).xxxx,(r1).xxyz);r7.xzw=nativeValue29.xzw;
vec4 nativeValue30=sourceSat((C_cb0[179]).xxxx);r0.z=nativeValue30.z;
vec4 nativeValue31=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue31.z;
vec4 nativeValue32=((r0).zzzz)*((r7).xxzw);r8.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r8).yyzw,(C_cb0[163]).xxxx,(r4).xxyz);r7.xzw=nativeValue33.xzw;
vec4 nativeValue34=sourceSat(((r4).wwww)*((C_cb0[179]).xxxx));r0.z=nativeValue34.z;
vec4 nativeValue35=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).zzzz)*((r3).yyyy);r3.y=nativeValue36.y;
vec4 nativeValue37=((r3).yyyy)*((C_cb0[179]).xxxx);r0.z=nativeValue37.z;
vec4 nativeValue38=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue38.z;
vec4 nativeValue39=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue39.z;
vec4 nativeValue40=sqrt((r0).zzzz);r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue41.w;
vec4 nativeValue42=((r1).xyzx)/((r4).wwww);r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r4).xyzx);r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).zzzz))*0xffffffffu);r0.z=nativeValue44.z;
vec4 nativeValue45=mix((r4).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot(((r8).yzwy).xyz,((r8).yzwy).xyz));r0.z=nativeValue46.z;
vec4 nativeValue47=sqrt((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r10.xy=nativeValue48.xy;
vec4 nativeValue49=((r8).yyzw)/((r10).xxxx);r10.xzw=nativeValue49.xzw;
vec4 nativeValue50=fma((r10).xxzw,uintBitsToFloat(uvec4(0x3c23d70au,0x00000000u,0x3c23d70au,0x3c23d70au)),(r7).xxzw);r10.xzw=nativeValue50.xzw;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).zzzz))*0xffffffffu);r4.w=nativeValue51.w;
vec4 nativeValue52=mix((r7).xxzw,(r10).xxzw,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r10.xzw=nativeValue52.xzw;
vec4 nativeValue53=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue54.xyw;
vec4 nativeValue55=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r10).zzzz)*((C_cb12[1]).xywx);r11.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((C_cb12[0]).xywx,(r10).xxxx,(r11).xyzx);r11.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((C_cb12[2]).xxyw,(r10).wwww,(r11).xxyz);r10.xzw=nativeValue59.xzw;
vec4 nativeValue60=((r10).xxzw)+((C_cb12[3]).xxyw);r10.xzw=nativeValue60.xzw;
vec4 nativeValue61=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue61.xy;
vec4 nativeValue62=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue62.xy;
vec4 nativeValue63=((r10).xxzx)/((r10).wwww);r10.xz=nativeValue63.xz;
vec4 nativeValue64=fma((r10).xxzx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r10.xz=nativeValue64.xz;
vec4 nativeValue65=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue65.xy;
vec4 nativeValue66=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue66.xy;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue67.zw;
vec4 nativeValue68=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzwx;r4.w=nativeValue68.w;
vec4 nativeValue69=fma((r4).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r4.w=nativeValue69.w;
vec4 nativeValue70=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r4).wwww);r4.w=nativeValue70.w;
vec4 nativeValue71=((r10).xzxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue71.xy;
vec4 nativeValue72=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue72.xy;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue73.zw;
vec4 nativeValue74=sourceLoad_t1(floatBitsToUint((r12).xyww)).xyzw;r9.x=nativeValue74.x;
vec4 nativeValue75=fma((r9).xxxx,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r9.x=nativeValue75.x;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r9).xxxx);r9.x=nativeValue76.x;
vec4 nativeValue77=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xyzw;r11.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r9.y=nativeValue79.y;
vec4 nativeValue80=inversesqrt((r9).yyyy);r9.y=nativeValue80.y;
vec4 nativeValue81=((r9).yyyy)*((r11).xyzx);r11.xyz=nativeValue81.xyz;
vec4 nativeValue82=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r12.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r12).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r12.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r12).xyzx).xyz,((r12).xyzx).xyz));r9.y=nativeValue84.y;
vec4 nativeValue85=inversesqrt((r9).yyyy);r9.y=nativeValue85.y;
vec4 nativeValue86=((r9).yyyy)*((r12).xyzx);r12.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r4).wwww)+(-((r9).xxxx));r9.y=nativeValue87.y;
vec4 nativeValue88=vec4(dot(((r11).xyzx).xyz,((r12).xyzx).xyz));r9.w=nativeValue88.w;
vec4 nativeValue89=(-((r9).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue89.w;
vec4 nativeValue90=(-((r9).zzzz))+((r4).wwww);r4.w=nativeValue90.w;
vec4 nativeValue91=(-((r10).wwww))+((r9).xxxx);r9.x=nativeValue91.x;
vec4 nativeValue92=((r4).wwww)*((r9).xxxx);r4.w=nativeValue92.w;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan((r4).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r4.w=nativeValue93.w;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan(abs((r9).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r9.y=nativeValue94.y;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r4).wwww))&(floatBitsToUint((r9).yyyy)));r4.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan((r9).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r9.y=nativeValue96.y;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r4).wwww))&(floatBitsToUint((r9).yyyy)));r4.w=nativeValue97.w;
vec4 nativeValue98=((r1).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r11.x=nativeValue98.x;
vec4 nativeValue99=((r8).yyzw)/((r10).yyyy);r9.yzw=nativeValue99.yzw;
vec4 nativeValue100=vec4(dot(((r12).xyzx).xyz,((r9).yzwy).xyz));r10.x=nativeValue100.x;
vec4 nativeValue101=((r10).xxxx)+((r10).xxxx);r10.y=nativeValue101.y;
vec4 nativeValue102=fma(-((r10).yyyy),(r12).xxyz,(r9).yyzw);r10.yzw=nativeValue102.yzw;
vec4 nativeValue103=fma(-((r10).xxxx),(r12).xxyz,(r9).yyzw);r9.yzw=nativeValue103.yzw;
vec4 nativeValue104=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r10.x=nativeValue104.x;
vec4 nativeValue105=inversesqrt((r10).xxxx);r10.x=nativeValue105.x;
vec4 nativeValue106=fma((r9).yyzw,(r10).xxxx,-((r10).yyzw));r9.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((r9).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f333333u,0x3f333333u,0x3f333333u)),(r10).yyzw);r9.yzw=nativeValue107.yzw;
vec4 nativeValue108=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r10.x=nativeValue108.x;
vec4 nativeValue109=inversesqrt((r10).xxxx);r10.x=nativeValue109.x;
vec4 nativeValue110=((r9).yyzw)*((r10).xxxx);r9.yzw=nativeValue110.yzw;
vec4 nativeValue111=((r0).zzzz)*((r9).yyzw);r9.yzw=nativeValue111.yzw;
vec4 nativeValue112=((r9).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f19999au,0x3f19999au,0x3f19999au)));r11.yzw=nativeValue112.yzw;
vec4 nativeValue113=fma((r11).yyzw,(C_cb0[22]).xxxx,(r4).xxyz);r9.yzw=nativeValue113.yzw;
vec4 nativeValue114=mix((r7).xxzw,(r9).yyzw,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r7.xzw=nativeValue114.xzw;
vec4 nativeValue115=(r1).wwww;r8.x=nativeValue115.x;
vec4 nativeValue116=mix((r8).xyzw,(r11).xyzw,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r10.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=uintBitsToFloat(uvec4(lessThan(abs((r9).xxxx),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.z=nativeValue117.z;
vec4 nativeValue118=vec4(dot(((r12).xyzx).xyz,((r8).yzwy).xyz));r1.w=nativeValue118.w;
vec4 nativeValue119=fma(-((r1).wwww),(r12).xxyz,(r8).yyzw);r9.yzw=nativeValue119.yzw;
vec4 nativeValue120=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r4.w=nativeValue120.w;
vec4 nativeValue121=inversesqrt((r4).wwww);r4.w=nativeValue121.w;
vec4 nativeValue122=((r4).wwww)*((r9).yyzw);r9.yzw=nativeValue122.yzw;
vec4 nativeValue123=vec4(dot(((r9).yzwy).xyz,((r8).yzwy).xyz));r4.w=nativeValue123.w;
vec4 nativeValue124=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue124.w;
vec4 nativeValue125=((r0).wwww)*((r4).wwww);r0.w=nativeValue125.w;
vec4 nativeValue126=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r1.w=nativeValue126.w;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue127.w;
vec4 nativeValue128=uintBitsToFloat(uvec4(lessThan((r0).wwww,(r7).yyyy))*0xffffffffu);r4.w=nativeValue128.w;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r4).wwww)));r0.z=nativeValue129.z;
vec4 nativeValue130=mix((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.w=nativeValue130.w;
vec4 nativeValue131=((r0).wwww)*((r9).yzwy);r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=mix((r10).yzwy,(r8).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=(-((r7).xxzw))+((C_cb12[7]).xxyz);r9.yzw=nativeValue133.yzw;
vec4 nativeValue134=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r0.w=nativeValue134.w;
vec4 nativeValue135=inversesqrt((r0).wwww);r0.w=nativeValue135.w;
vec4 nativeValue136=((r0).wwww)*((r9).yyzw);r9.yzw=nativeValue136.yzw;
vec4 nativeValue137=(-((r9).xxxx))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue137.w;
vec4 nativeValue138=fma((r9).yzwy,(r0).wwww,(r4).xyzx);r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r8).xyzx,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue139.xyz;
vec4 nativeValue140=mix((r7).xzwx,(r9).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue140.xyz;
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue141.z;
vec4 nativeValue142=mix((r7).xyzx,(r4).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r4.xyz=nativeValue142.xyz;
vec4 nativeValue143=mix((r8).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r7.xyz=nativeValue143.xyz;
vec4 nativeValue144=sourceMax((r10).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue144.z;
vec4 nativeValue145=mix((r10).xxxx,(r0).zzzz,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.w=nativeValue145.w;
vec4 nativeValue146=((r4).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r1.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r1).xyzx));r1.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue148.z;
vec4 nativeValue149=-((r0).zzzz);r1.w=nativeValue149.w;
vec4 nativeValue150=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r8.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue151.w;
vec4 nativeValue152=((r1).xyzw)+((r8).xyzw);r1.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r1).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r8.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r1).zxyz,-((r8).xyzx));r8.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r1).xyzx,(r8).xyzx);r1.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r1).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r1).xyzx);r1.xyz=nativeValue156.xyz;
vec4 nativeValue157=((r1).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue159.y;
vec4 nativeValue160=sqrt((r0).yyyy);r4.w=nativeValue160.w;
vec4 nativeValue161=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue161.x;
uint nativeUavAddress162=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r7).xyzw;
vec4 nativeValue163=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue163.xyzw;
uint nativeUavAddress164=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r4).xyzw;
uint nativeUavAddress165=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r3).xyzw;
uint nativeUavAddress166=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r5).xyzw;
uint nativeUavAddress167=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r2).xyzw;
vec4 nativeValue168=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue168.y;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue169.w;
uint nativeUavAddress170=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
