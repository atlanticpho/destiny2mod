#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[161];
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
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r5).wwww);r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat((r2).xyxx);r6.xy=nativeValue15.xy;
vec4 nativeValue16=fma((r6).xxyx,uintBitsToFloat(uvec4(0x3f199999u,0x00000000u,0x400cccbcu,0x00000000u)),uintBitsToFloat(uvec4(0x3e99999au,0x00000000u,0xbf999978u,0x00000000u)));r6.xz=nativeValue16.xz;
vec4 nativeValue17=((r6).yyyy)*((r6).yyyy);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*((r6).zzzz);r0.w=nativeValue18.w;
vec4 nativeValue19=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r0.w=nativeValue20.w;
vec4 nativeValue21=((r0).yyyy)+((r3).wwww);r7.w=nativeValue21.w;
vec4 nativeValue22=((r0).zzzz)*((C_cb0[159]).xxyz);r6.yzw=nativeValue22.yzw;
vec4 nativeValue23=fma((r6).yyzw,(C_cb0[158]).xxxx,(r1).xxyz);r6.yzw=nativeValue23.yzw;
vec4 nativeValue24=sourceSat(((C_cb0[160]).xxxx)+((C_cb0[160]).xxxx));r0.y=nativeValue24.y;
vec4 nativeValue25=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)*((r6).yyzw);r8.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r8).yyzw)*((C_cb0[145]).xxxx);r6.yzw=nativeValue27.yzw;
vec4 nativeValue28=fma((r8).yzwy,(C_cb0[145]).xxxx,(r3).xyzx);r9.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r4).xxxx)*((C_cb0[160]).xxxx);r0.y=nativeValue29.y;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue30.y;
vec4 nativeValue31=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue31.y;
vec4 nativeValue32=sqrt((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue33.z;
vec4 nativeValue34=((r1).xyzx)/((r0).zzzz);r10.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r10.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue36.y;
vec4 nativeValue37=mix((r3).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((r8).yzwy).xyz,((r8).yzwy).xyz));r0.y=nativeValue38.y;
vec4 nativeValue39=sqrt((r0).yyyy);r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue40.z;
vec4 nativeValue41=((r8).yzwy)/((r0).zzzz);r11.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r9).xyzx);r11.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue43.y;
vec4 nativeValue44=mix((r9).xyzx,(r11).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r11.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r10).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((C_cb12[0]).xyxw,(r10).xxxx,(r12).xyxz);r10.xyw=nativeValue46.xyw;
vec4 nativeValue47=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r11).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb12[0]).xyxw,(r11).xxxx,(r12).xyxz);r11.xyw=nativeValue50.xyw;
vec4 nativeValue51=fma((C_cb12[2]).xywx,(r11).zzzz,(r11).xywx);r11.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r11).xyzx)+((C_cb12[3]).xywx);r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r10).xxyx)/((r10).zzzz);r0.yz=nativeValue53.yz;
vec4 nativeValue54=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue54.yz;
vec4 nativeValue55=((r11).xyxx)/((r11).zzzz);r10.xy=nativeValue55.xy;
vec4 nativeValue56=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue56.xy;
vec4 nativeValue57=((r0).yyzy)*((C_cb12[12]).xxyx);r0.yz=nativeValue57.yz;
vec4 nativeValue58=intBitsToFloat(sourceFtoi((r0).yzyy));r12.xy=nativeValue58.xy;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue59.zw;
vec4 nativeValue60=sourceLoad_t1(floatBitsToUint((r12).xyww)).yxzw;r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue61.y;
vec4 nativeValue62=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=((r10).xyxx)*((C_cb12[12]).xyxx);r10.xy=nativeValue63.xy;
vec4 nativeValue64=intBitsToFloat(sourceFtoi((r10).xyxx));r13.xy=nativeValue64.xy;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue65.zw;
vec4 nativeValue66=sourceLoad_t1(floatBitsToUint((r13).xyww)).yzxw;r0.z=nativeValue66.z;
vec4 nativeValue67=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue67.z;
vec4 nativeValue68=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue68.z;
vec4 nativeValue69=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue69.xyw;
vec4 nativeValue70=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue70.xyw;
vec4 nativeValue71=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r3.w=nativeValue71.w;
vec4 nativeValue72=inversesqrt((r3).wwww);r3.w=nativeValue72.w;
vec4 nativeValue73=((r3).wwww)*((r10).xyxw);r10.xyw=nativeValue73.xyw;
vec4 nativeValue74=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xywz;r11.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((r11).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r11.xyw=nativeValue75.xyw;
vec4 nativeValue76=vec4(dot(((r11).xywx).xyz,((r11).xywx).xyz));r3.w=nativeValue76.w;
vec4 nativeValue77=inversesqrt((r3).wwww);r3.w=nativeValue77.w;
vec4 nativeValue78=((r3).wwww)*((r11).xyxw);r11.xyw=nativeValue78.xyw;
vec4 nativeValue79=(-((r0).zzzz))+((r0).yyyy);r3.w=nativeValue79.w;
vec4 nativeValue80=vec4(dot(((r10).xywx).xyz,((r11).xywx).xyz));r9.w=nativeValue80.w;
vec4 nativeValue81=(-((r9).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue81.w;
vec4 nativeValue82=(-((r10).zzzz))+((r0).yyyy);r0.y=nativeValue82.y;
vec4 nativeValue83=(-((r11).zzzz))+((r0).zzzz);r0.z=nativeValue83.z;
vec4 nativeValue84=((r0).zzzz)*((r0).yyyy);r10.x=nativeValue84.x;
vec4 nativeValue85=uintBitsToFloat(uvec4(lessThan((r10).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r10.x=nativeValue85.x;
vec4 nativeValue86=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r3.w=nativeValue86.w;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r10).xxxx)));r3.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat(uvec4(lessThan((r9).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r9.w=nativeValue88.w;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r9).wwww)));r3.w=nativeValue89.w;
vec4 nativeValue90=(abs((r0).zzzz))+(abs((r0).yyyy));r9.w=nativeValue90.w;
vec4 nativeValue91=(abs((r0).yyyy))/((r9).wwww);r0.y=nativeValue91.y;
vec4 nativeValue92=((r1).wwww)+((C_cb0[22]).xxxx);r8.x=nativeValue92.x;
vec4 nativeValue93=vec4(dot(((r11).xywx).xyz,((r8).yzwy).xyz));r1.w=nativeValue93.w;
vec4 nativeValue94=((r1).wwww)+((r1).wwww);r9.w=nativeValue94.w;
vec4 nativeValue95=fma(-((r9).wwww),(r11).xywx,(r8).yzwy);r10.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r0).wwww)*((r10).xxyz);r10.yzw=nativeValue96.yzw;
vec4 nativeValue97=fma((r0).yyyy,(r6).yyzw,(r3).xxyz);r6.yzw=nativeValue97.yzw;
vec4 nativeValue98=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue98.y;
vec4 nativeValue99=((r0).yyyy)*((r10).yzwy);r12.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r12).xxyz,(C_cb0[22]).xxxx,(r6).yyzw);r6.yzw=nativeValue100.yzw;
vec4 nativeValue101=mix((r9).xxyz,(r6).yyzw,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.yzw=nativeValue101.yzw;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.x=nativeValue102.x;
vec4 nativeValue103=mix((r8).yzwx,(r10).yzwx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r9.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=uintBitsToFloat(uvec4(lessThan(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue104.y;
vec4 nativeValue105=fma(-((r1).wwww),(r11).xywx,(r8).yzwy);r10.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r0.w=nativeValue106.w;
vec4 nativeValue107=inversesqrt((r0).wwww);r0.w=nativeValue107.w;
vec4 nativeValue108=((r0).wwww)*((r10).xyzx);r10.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((r10).xyzx).xyz,((r8).yzwy).xyz));r0.w=nativeValue109.w;
vec4 nativeValue110=(-((r6).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue110.w;
vec4 nativeValue111=((r0).wwww)*((r3).wwww);r0.w=nativeValue111.w;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r1.w=nativeValue112.w;
vec4 nativeValue113=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue113.w;
vec4 nativeValue114=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au))))*0xffffffffu);r3.w=nativeValue114.w;
vec4 nativeValue115=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r3).wwww)));r0.y=nativeValue115.y;
vec4 nativeValue116=mix((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.w=nativeValue116.w;
vec4 nativeValue117=((r0).wwww)*((r10).xyzx);r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=mix((r9).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=(-((r6).yzwy))+((C_cb12[7]).xyzx);r10.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r0.w=nativeValue120.w;
vec4 nativeValue121=inversesqrt((r0).wwww);r0.w=nativeValue121.w;
vec4 nativeValue122=((r0).wwww)*((r10).xyzx);r10.xyz=nativeValue122.xyz;
vec4 nativeValue123=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue123.z;
vec4 nativeValue124=fma((r10).xyzx,(r0).zzzz,(r3).xyzx);r10.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r8).xyzx,(C_cb0[22]).xxxx,(r10).xyzx);r10.xyz=nativeValue125.xyz;
vec4 nativeValue126=mix((r6).yzwy,(r10).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue127.y;
vec4 nativeValue128=mix((r6).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r7.xyz=nativeValue128.xyz;
vec4 nativeValue129=mix((r8).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue130.x;
uint nativeUavAddress131=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r9).xyzw;
vec4 nativeValue132=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue132.xyzw;
uint nativeUavAddress133=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r7).xyzw;
uint nativeUavAddress134=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r4).xyzw;
uint nativeUavAddress135=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r5).xyzw;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue136.zw;
uint nativeUavAddress137=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
