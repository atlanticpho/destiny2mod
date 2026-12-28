#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[168];
uniform vec4 C_cb12[13];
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
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).yzwy);r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r6).xyxz,uintBitsToFloat(uvec4(0x3e800000u,0x3f199999u,0x00000000u,0x400cccbcu)),uintBitsToFloat(uvec4(0x3f400000u,0x3e99999au,0x00000000u,0xbf999978u)));r6.xyw=nativeValue14.xyw;
vec4 nativeValue15=((r6).zzzz)*((r6).zzzz);r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*((r6).wwww);r0.z=nativeValue16.z;
vec4 nativeValue17=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).yyyy)+((r3).wwww);r0.y=nativeValue19.y;
vec4 nativeValue20=((r6).xxxx)*((C_cb0[166]).xxyz);r6.xzw=nativeValue20.xzw;
vec4 nativeValue21=fma((r6).xxzw,(C_cb0[165]).xxxx,(r1).xxyz);r6.xzw=nativeValue21.xzw;
vec4 nativeValue22=sourceSat((C_cb0[167]).xxxx);r0.w=nativeValue22.w;
vec4 nativeValue23=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*((r6).xxzw);r7.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r7).yyzw)*((C_cb0[152]).xxxx);r6.xzw=nativeValue25.xzw;
vec4 nativeValue26=fma((r7).yzwy,(C_cb0[152]).xxxx,(r3).xyzx);r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r4).xxxx)*((C_cb0[167]).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue28.y;
vec4 nativeValue29=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue29.w;
vec4 nativeValue30=sqrt((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue31.w;
vec4 nativeValue32=((r1).xyzx)/((r3).wwww);r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue34.w;
vec4 nativeValue35=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r0.w=nativeValue36.w;
vec4 nativeValue37=sqrt((r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue38.w;
vec4 nativeValue39=((r7).yzwy)/((r3).wwww);r10.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue41.w;
vec4 nativeValue42=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue44.xyw;
vec4 nativeValue45=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue48.xyw;
vec4 nativeValue49=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue51.xy;
vec4 nativeValue52=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue52.xy;
vec4 nativeValue53=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue53.xy;
vec4 nativeValue54=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue54.xy;
vec4 nativeValue55=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue55.xy;
vec4 nativeValue56=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue56.xy;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue57.zw;
vec4 nativeValue58=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzwx;r0.w=nativeValue58.w;
vec4 nativeValue59=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue60.w;
vec4 nativeValue61=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue61.xy;
vec4 nativeValue62=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue62.xy;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue63.zw;
vec4 nativeValue64=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r3.w=nativeValue64.w;
vec4 nativeValue65=fma((r3).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r3.w=nativeValue65.w;
vec4 nativeValue66=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue66.w;
vec4 nativeValue67=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue67.xyw;
vec4 nativeValue68=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue68.xyw;
vec4 nativeValue69=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r8.w=nativeValue69.w;
vec4 nativeValue70=inversesqrt((r8).wwww);r8.w=nativeValue70.w;
vec4 nativeValue71=((r8).wwww)*((r9).xyxw);r9.xyw=nativeValue71.xyw;
vec4 nativeValue72=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r11.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r8.w=nativeValue74.w;
vec4 nativeValue75=inversesqrt((r8).wwww);r8.w=nativeValue75.w;
vec4 nativeValue76=((r8).wwww)*((r11).xyzx);r11.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r10).xyxx))*0xffffffffu);r12.xy=nativeValue77.xy;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan((r10).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r10.xy=nativeValue78.xy;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r10).xxxx))&(floatBitsToUint((r12).xxxx)));r8.w=nativeValue79.w;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r12).yyyy))&(floatBitsToUint((r8).wwww)));r8.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r10).yyyy))&(floatBitsToUint((r8).wwww)));r8.w=nativeValue81.w;
vec4 nativeValue82=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r0.y=nativeValue82.y;
vec4 nativeValue83=(-((r9).zzzz))+((r0).wwww);r8.w=nativeValue83.w;
vec4 nativeValue84=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r8).wwww))*0xffffffffu);r9.z=nativeValue84.z;
vec4 nativeValue85=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy,notEqual(floatBitsToUint((r9).zzzz),uvec4(0u)));r12.w=nativeValue85.w;
vec4 nativeValue86=((r0).wwww)+(-((r3).wwww));r0.y=nativeValue86.y;
vec4 nativeValue87=vec4(dot(((r9).xywx).xyz,((r11).xyzx).xyz));r0.w=nativeValue87.w;
vec4 nativeValue88=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue88.w;
vec4 nativeValue89=(-((r10).zzzz))+((r3).wwww);r3.w=nativeValue89.w;
vec4 nativeValue90=((r3).wwww)*((r8).wwww);r9.x=nativeValue90.x;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan((r9).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.x=nativeValue91.x;
vec4 nativeValue92=uintBitsToFloat(uvec4(lessThan(abs((r0).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r0.y=nativeValue92.y;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r9).xxxx)));r0.y=nativeValue93.y;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r0.w=nativeValue94.w;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue95.y;
vec4 nativeValue96=(abs((r3).wwww))+(abs((r8).wwww));r0.w=nativeValue96.w;
vec4 nativeValue97=(abs((r8).wwww))/((r0).wwww);r0.w=nativeValue97.w;
vec4 nativeValue98=((r1).wwww)+((C_cb0[22]).xxxx);r7.x=nativeValue98.x;
vec4 nativeValue99=vec4(dot(((r11).xyzx).xyz,((r7).yzwy).xyz));r1.w=nativeValue99.w;
vec4 nativeValue100=((r1).wwww)+((r1).wwww);r8.w=nativeValue100.w;
vec4 nativeValue101=fma(-((r8).wwww),(r11).xyzx,(r7).yzwy);r9.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r0).zzzz)*((r9).xxyz);r9.yzw=nativeValue102.yzw;
vec4 nativeValue103=fma((r0).wwww,(r6).xxzw,(r3).xxyz);r6.xzw=nativeValue103.xzw;
vec4 nativeValue104=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue104.z;
vec4 nativeValue105=((r0).zzzz)*((r9).yzwy);r10.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r10).xxyz,(C_cb0[22]).xxxx,(r6).xxzw);r6.xzw=nativeValue106.xzw;
vec4 nativeValue107=mix((r8).xxyz,(r6).xxzw,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r6.xzw=nativeValue107.xzw;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.x=nativeValue108.x;
vec4 nativeValue109=mix((r7).yzwx,(r9).yzwx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r8.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue110.y;
vec4 nativeValue111=fma(-((r1).wwww),(r11).xyzx,(r7).yzwy);r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.z=nativeValue112.z;
vec4 nativeValue113=inversesqrt((r0).zzzz);r0.z=nativeValue113.z;
vec4 nativeValue114=((r0).zzzz)*((r9).xyzx);r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r9).xyzx).xyz,((r7).yzwy).xyz));r0.z=nativeValue115.z;
vec4 nativeValue116=(-((r6).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue116.w;
vec4 nativeValue117=((r0).wwww)*((r0).zzzz);r0.z=nativeValue117.z;
vec4 nativeValue118=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r0.w=nativeValue118.w;
vec4 nativeValue119=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.w=nativeValue119.w;
vec4 nativeValue120=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au))))*0xffffffffu);r1.w=nativeValue120.w;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).wwww)));r0.y=nativeValue121.y;
vec4 nativeValue122=mix((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.z=nativeValue122.z;
vec4 nativeValue123=((r0).zzzz)*((r9).xyzx);r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=(-((r6).xzwx))+((C_cb12[7]).xyzx);r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.z=nativeValue126.z;
vec4 nativeValue127=inversesqrt((r0).zzzz);r0.z=nativeValue127.z;
vec4 nativeValue128=((r0).zzzz)*((r9).xyzx);r9.xyz=nativeValue128.xyz;
vec4 nativeValue129=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue129.z;
vec4 nativeValue130=fma((r9).xyzx,(r0).zzzz,(r3).xyzx);r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r7).xyzx,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=mix((r6).xzwx,(r9).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r6.xyz=nativeValue132.xyz;
vec4 nativeValue133=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue133.y;
vec4 nativeValue134=mix((r6).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r12.xyz=nativeValue134.xyz;
vec4 nativeValue135=mix((r7).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue136.x;
uint nativeUavAddress137=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r8).xyzw;
vec4 nativeValue138=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue138.xyzw;
uint nativeUavAddress139=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress139<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress139]=(r12).xyzw;
uint nativeUavAddress140=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r4).xyzw;
uint nativeUavAddress141=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r5).xyzw;
uint nativeUavAddress142=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
