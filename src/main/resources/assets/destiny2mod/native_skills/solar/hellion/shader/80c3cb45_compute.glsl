#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[164];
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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r1).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fbb9b99u,0x3fbb9b99u,0x3fbb9b99u,0x3fbb9b99u)),uintBitsToFloat(uvec4(0xbeee6e65u,0xbeee6e65u,0xbeee6e65u,0xbeee6e65u)));r5.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ea2acfbu,0x3f800000u,0x00000000u))))*0xffffffffu);r5.yz=nativeValue15.yz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyyz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.yw=nativeValue16.yw;
vec4 nativeValue17=((r5).wwww)+((r5).yywy);r5.yz=nativeValue17.yz;
vec4 nativeValue18=((r5).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r5.yz=nativeValue18.yz;
vec4 nativeValue19=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.yz=nativeValue19.yz;
vec4 nativeValue20=fract((r5).yyzy);r6.yz=nativeValue20.yz;
vec4 nativeValue21=((r5).xxxx)*((r6).yyyy);r6.x=nativeValue21.x;
vec4 nativeValue22=((r6).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue22.xy;
vec4 nativeValue23=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue23.w;
vec4 nativeValue24=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.w=nativeValue25.w;
vec4 nativeValue26=sourceSat((r2).yzyy);r5.xy=nativeValue26.xy;
vec4 nativeValue27=fma((r5).xxyx,uintBitsToFloat(uvec4(0x3f199999u,0x00000000u,0x400cccbcu,0x00000000u)),uintBitsToFloat(uvec4(0x3e99999au,0x00000000u,0xbf999978u,0x00000000u)));r5.xz=nativeValue27.xz;
vec4 nativeValue28=((r5).yyyy)*((r5).yyyy);r5.y=nativeValue28.y;
vec4 nativeValue29=((r5).yyyy)*((r5).zzzz);r5.y=nativeValue29.y;
vec4 nativeValue30=sourceMax((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.y=nativeValue30.y;
vec4 nativeValue31=((r5).yyyy)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r5.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)+((r1).wwww);r6.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((C_cb0[162]).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r7).xyzx,(C_cb0[161]).xxxx,(r1).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=sourceSat((C_cb0[163]).xxxx);r0.y=nativeValue35.y;
vec4 nativeValue36=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r7).xyzx)*((C_cb0[148]).xxxx);r8.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r7).xyzx,(C_cb0[148]).xxxx,(r3).xyzx);r9.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r3).wwww)*((C_cb0[163]).xxxx);r0.y=nativeValue40.y;
vec4 nativeValue41=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue41.x;
vec4 nativeValue42=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue42.y;
vec4 nativeValue43=sqrt((r0).yyyy);r0.y=nativeValue43.y;
vec4 nativeValue44=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue44.w;
vec4 nativeValue45=((r1).xyzx)/((r0).wwww);r10.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue47.y;
vec4 nativeValue48=mix((r3).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue49.y;
vec4 nativeValue50=sqrt((r0).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue51.w;
vec4 nativeValue52=((r7).xyzx)/((r0).wwww);r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r9).xyzx);r11.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue54.y;
vec4 nativeValue55=mix((r9).xyzx,(r11).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r11.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r10).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((C_cb12[0]).xyxw,(r10).xxxx,(r12).xyxz);r10.xyw=nativeValue57.xyw;
vec4 nativeValue58=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r11).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((C_cb12[0]).xyxw,(r11).xxxx,(r12).xyxz);r11.xyw=nativeValue61.xyw;
vec4 nativeValue62=fma((C_cb12[2]).xywx,(r11).zzzz,(r11).xywx);r11.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r11).xyzx)+((C_cb12[3]).xywx);r11.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r10).xxxy)/((r10).zzzz);r0.yw=nativeValue64.yw;
vec4 nativeValue65=fma((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue65.yw;
vec4 nativeValue66=((r11).xxxy)/((r11).zzzz);r5.zw=nativeValue66.zw;
vec4 nativeValue67=fma((r5).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue67.zw;
vec4 nativeValue68=((r0).yyyw)*((C_cb12[12]).xxxy);r0.yw=nativeValue68.yw;
vec4 nativeValue69=intBitsToFloat(sourceFtoi((r0).ywyy));r12.xy=nativeValue69.xy;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue70.zw;
vec4 nativeValue71=sourceLoad_t1(floatBitsToUint((r12).xyww)).yxzw;r0.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue72.y;
vec4 nativeValue73=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue73.y;
vec4 nativeValue74=((r5).zzzw)*((C_cb12[12]).xxxy);r5.zw=nativeValue74.zw;
vec4 nativeValue75=intBitsToFloat(sourceFtoi((r5).zwzz));r13.xy=nativeValue75.xy;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue76.zw;
vec4 nativeValue77=sourceLoad_t1(floatBitsToUint((r13).xyww)).yzwx;r0.w=nativeValue77.w;
vec4 nativeValue78=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue78.w;
vec4 nativeValue79=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue79.w;
vec4 nativeValue80=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue80.xyw;
vec4 nativeValue81=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue81.xyw;
vec4 nativeValue82=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r1.w=nativeValue82.w;
vec4 nativeValue83=inversesqrt((r1).wwww);r1.w=nativeValue83.w;
vec4 nativeValue84=((r1).wwww)*((r10).xyxw);r10.xyw=nativeValue84.xyw;
vec4 nativeValue85=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xywz;r11.xyw=nativeValue85.xyw;
vec4 nativeValue86=fma((r11).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r11.xyw=nativeValue86.xyw;
vec4 nativeValue87=vec4(dot(((r11).xywx).xyz,((r11).xywx).xyz));r1.w=nativeValue87.w;
vec4 nativeValue88=inversesqrt((r1).wwww);r1.w=nativeValue88.w;
vec4 nativeValue89=((r1).wwww)*((r11).xyxw);r11.xyw=nativeValue89.xyw;
vec4 nativeValue90=(-((r0).wwww))+((r0).yyyy);r1.w=nativeValue90.w;
vec4 nativeValue91=vec4(dot(((r10).xywx).xyz,((r11).xywx).xyz));r5.z=nativeValue91.z;
vec4 nativeValue92=(-((r5).xxzx))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r5.xz=nativeValue92.xz;
vec4 nativeValue93=(-((r10).zzzz))+((r0).yyyy);r0.y=nativeValue93.y;
vec4 nativeValue94=(-((r11).zzzz))+((r0).wwww);r0.w=nativeValue94.w;
vec4 nativeValue95=((r0).wwww)*((r0).yyyy);r5.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan((r5).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f19999au,0x00000000u))))*0xffffffffu);r5.zw=nativeValue96.zw;
vec4 nativeValue97=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r1.w=nativeValue97.w;
vec4 nativeValue98=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r5).wwww)));r1.w=nativeValue98.w;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r5).zzzz))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue99.w;
vec4 nativeValue100=(abs((r0).wwww))+(abs((r0).yyyy));r5.z=nativeValue100.z;
vec4 nativeValue101=(abs((r0).yyyy))/((r5).zzzz);r0.y=nativeValue101.y;
vec4 nativeValue102=vec4(dot(((r11).xywx).xyz,((r7).xyzx).xyz));r5.z=nativeValue102.z;
vec4 nativeValue103=((r5).zzzz)+((r5).zzzz);r5.w=nativeValue103.w;
vec4 nativeValue104=fma(-((r5).wwww),(r11).xywx,(r7).xyzx);r10.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r5).yyyy)*((r10).xyzx);r10.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r0).yyyy,(r8).xyzx,(r3).xyzx);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue107.y;
vec4 nativeValue108=((r0).yyyy)*((r10).xyzx);r12.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r12).xyzx,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=mix((r9).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=mix((r7).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue112.y;
vec4 nativeValue113=fma(-((r5).zzzz),(r11).xywx,(r7).xyzx);r10.xyz=nativeValue113.xyz;
vec4 nativeValue114=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r1.w=nativeValue114.w;
vec4 nativeValue115=inversesqrt((r1).wwww);r1.w=nativeValue115.w;
vec4 nativeValue116=((r1).wwww)*((r10).xyzx);r10.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r10).xyzx).xyz,((r7).xyzx).xyz));r1.w=nativeValue117.w;
vec4 nativeValue118=((r5).xxxx)*((r1).wwww);r1.w=nativeValue118.w;
vec4 nativeValue119=uintBitsToFloat(uvec4(lessThan(abs((r5).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r5.x=nativeValue119.x;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).xxxx)));r5.x=nativeValue120.x;
vec4 nativeValue121=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au))))*0xffffffffu);r5.y=nativeValue121.y;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).yyyy)));r0.y=nativeValue122.y;
vec4 nativeValue123=mix((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.w=nativeValue123.w;
vec4 nativeValue124=((r1).wwww)*((r10).xxyz);r5.yzw=nativeValue124.yzw;
vec4 nativeValue125=mix((r9).xxyz,(r5).yyzw,notEqual(floatBitsToUint((r5).xxxx),uvec4(0u)));r5.yzw=nativeValue125.yzw;
vec4 nativeValue126=(-((r8).xyzx))+((C_cb12[7]).xyzx);r7.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.w=nativeValue127.w;
vec4 nativeValue128=inversesqrt((r1).wwww);r1.w=nativeValue128.w;
vec4 nativeValue129=((r1).wwww)*((r7).xyzx);r7.xyz=nativeValue129.xyz;
vec4 nativeValue130=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue130.w;
vec4 nativeValue131=fma((r7).xyzx,(r0).wwww,(r3).xyzx);r7.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r5).yzwy,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue132.xyz;
vec4 nativeValue133=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r5).xxxx),uvec4(0u)));r7.xyz=nativeValue133.xyz;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r5).xxxx))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue134.y;
vec4 nativeValue135=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r3.xyz=nativeValue135.xyz;
vec4 nativeValue136=mix((r5).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r6.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue137.x;
uint nativeUavAddress138=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r6).xyzw;
vec4 nativeValue139=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue139.yzw;
uint nativeUavAddress140=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r3).xyzw;
uint nativeUavAddress141=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r4).xyzw;
vec4 nativeValue142=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue142.w;
uint nativeUavAddress143=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
