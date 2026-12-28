#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[163];
uniform vec4 C_cb12[13];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r5).zzwz);r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r6).xxyz,uintBitsToFloat(uvec4(0x4061861au,0x00000000u,0x3ea881a1u,0x3f199999u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f2bbf2fu,0x3e99999au)));r6.xzw=nativeValue14.xzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r7).xyzx);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xxxz)*((r7).xxxy);r0.zw=nativeValue21.zw;
vec4 nativeValue22=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue22.zw;
vec4 nativeValue23=((r0).wwww)+((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue27.z;
vec4 nativeValue28=sourceSat((r2).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).wwww,uintBitsToFloat(uvec4(0x400cccbcu,0x400cccbcu,0x400cccbcu,0x400cccbcu)),uintBitsToFloat(uvec4(0xbf999978u,0xbf999978u,0xbf999978u,0xbf999978u)));r6.x=nativeValue29.x;
vec4 nativeValue30=((r0).wwww)*((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)*((r6).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat((r3).wwww);r6.x=nativeValue34.x;
vec4 nativeValue35=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc1c45564u,0x3f1ae276u,0xbd2aab04u,0x40266e2fu)),uintBitsToFloat(uvec4(0x4161db80u,0xc00d4c06u,0x00000000u,0x3b14e5d6u)));r7.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r6).xxxx)*((r6).xxxx);r6.y=nativeValue36.y;
vec4 nativeValue37=fma((r7).xxyx,(r6).yyyy,(r7).zzwz);r6.yz=nativeValue37.yz;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ea66666u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue39.xyw;
vec4 nativeValue40=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=fract((r7).xyzx);r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r6).yzyy)*((r7).xyxx);r6.xy=nativeValue44.xy;
vec4 nativeValue45=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue45.xy;
vec4 nativeValue46=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue46.x;
vec4 nativeValue47=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx));r6.x=nativeValue48.x;
vec4 nativeValue49=fma((r6).xxxx,uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r6.x=nativeValue49.x;
vec4 nativeValue50=((r0).yyyy)+((r3).wwww);r7.w=nativeValue50.w;
vec4 nativeValue51=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=textureLod(C_t3_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r6).xxxx)*((r8).xyzx);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r6).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r0).zzzz)*((C_cb0[161]).xyzx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r8).xyzx,(C_cb0[160]).xxxx,(r6).xyzx);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=sourceSat((C_cb0[162]).xxxx);r0.y=nativeValue58.y;
vec4 nativeValue59=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((r6).xxyz);r8.yzw=nativeValue60.yzw;
vec4 nativeValue61=((r8).yzwy)*((C_cb0[143]).xxxx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r8).yzwy,(C_cb0[143]).xxxx,(r3).xyzx);r9.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r4).xxxx)*((C_cb0[162]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue64.y;
vec4 nativeValue65=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue65.y;
vec4 nativeValue66=sqrt((r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue67.z;
vec4 nativeValue68=((r1).xyzx)/((r0).zzzz);r10.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r10.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue70.y;
vec4 nativeValue71=mix((r3).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r8).yzwy).xyz,((r8).yzwy).xyz));r0.y=nativeValue72.y;
vec4 nativeValue73=sqrt((r0).yyyy);r0.y=nativeValue73.y;
vec4 nativeValue74=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue74.z;
vec4 nativeValue75=((r8).yzwy)/((r0).zzzz);r11.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r9).xyzx);r11.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue77.y;
vec4 nativeValue78=mix((r9).xyzx,(r11).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r11.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r10).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb12[0]).xyxw,(r10).xxxx,(r12).xyxz);r10.xyw=nativeValue80.xyw;
vec4 nativeValue81=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r11).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb12[0]).xyxw,(r11).xxxx,(r12).xyxz);r11.xyw=nativeValue84.xyw;
vec4 nativeValue85=fma((C_cb12[2]).xywx,(r11).zzzz,(r11).xywx);r11.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r11).xyzx)+((C_cb12[3]).xywx);r11.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r10).xxyx)/((r10).zzzz);r0.yz=nativeValue87.yz;
vec4 nativeValue88=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue88.yz;
vec4 nativeValue89=((r11).xyxx)/((r11).zzzz);r10.xy=nativeValue89.xy;
vec4 nativeValue90=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue90.xy;
vec4 nativeValue91=((r0).yyzy)*((C_cb12[12]).xxyx);r0.yz=nativeValue91.yz;
vec4 nativeValue92=intBitsToFloat(sourceFtoi((r0).yzyy));r12.xy=nativeValue92.xy;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue93.zw;
vec4 nativeValue94=sourceLoad_t1(floatBitsToUint((r12).xyww)).yxzw;r0.y=nativeValue94.y;
vec4 nativeValue95=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue95.y;
vec4 nativeValue96=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue96.y;
vec4 nativeValue97=((r10).xyxx)*((C_cb12[12]).xyxx);r10.xy=nativeValue97.xy;
vec4 nativeValue98=intBitsToFloat(sourceFtoi((r10).xyxx));r13.xy=nativeValue98.xy;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue99.zw;
vec4 nativeValue100=sourceLoad_t1(floatBitsToUint((r13).xyww)).yzxw;r0.z=nativeValue100.z;
vec4 nativeValue101=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue101.z;
vec4 nativeValue102=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue102.z;
vec4 nativeValue103=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue103.xyw;
vec4 nativeValue104=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue104.xyw;
vec4 nativeValue105=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r3.w=nativeValue105.w;
vec4 nativeValue106=inversesqrt((r3).wwww);r3.w=nativeValue106.w;
vec4 nativeValue107=((r3).wwww)*((r10).xyxw);r10.xyw=nativeValue107.xyw;
vec4 nativeValue108=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xywz;r11.xyw=nativeValue108.xyw;
vec4 nativeValue109=fma((r11).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r11.xyw=nativeValue109.xyw;
vec4 nativeValue110=vec4(dot(((r11).xywx).xyz,((r11).xywx).xyz));r3.w=nativeValue110.w;
vec4 nativeValue111=inversesqrt((r3).wwww);r3.w=nativeValue111.w;
vec4 nativeValue112=((r3).wwww)*((r11).xyxw);r11.xyw=nativeValue112.xyw;
vec4 nativeValue113=(-((r0).zzzz))+((r0).yyyy);r3.w=nativeValue113.w;
vec4 nativeValue114=vec4(dot(((r10).xywx).xyz,((r11).xywx).xyz));r9.w=nativeValue114.w;
vec4 nativeValue115=(-((r9).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue115.w;
vec4 nativeValue116=(-((r10).zzzz))+((r0).yyyy);r0.y=nativeValue116.y;
vec4 nativeValue117=(-((r11).zzzz))+((r0).zzzz);r0.z=nativeValue117.z;
vec4 nativeValue118=((r0).zzzz)*((r0).yyyy);r10.x=nativeValue118.x;
vec4 nativeValue119=uintBitsToFloat(uvec4(lessThan((r10).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r10.x=nativeValue119.x;
vec4 nativeValue120=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r3.w=nativeValue120.w;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r10).xxxx)));r3.w=nativeValue121.w;
vec4 nativeValue122=uintBitsToFloat(uvec4(lessThan((r9).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r9.w=nativeValue122.w;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r9).wwww)));r3.w=nativeValue123.w;
vec4 nativeValue124=(abs((r0).zzzz))+(abs((r0).yyyy));r9.w=nativeValue124.w;
vec4 nativeValue125=(abs((r0).yyyy))/((r9).wwww);r0.y=nativeValue125.y;
vec4 nativeValue126=((r1).wwww)+((C_cb0[22]).xxxx);r8.x=nativeValue126.x;
vec4 nativeValue127=vec4(dot(((r11).xywx).xyz,((r8).yzwy).xyz));r1.w=nativeValue127.w;
vec4 nativeValue128=((r1).wwww)+((r1).wwww);r9.w=nativeValue128.w;
vec4 nativeValue129=fma(-((r9).wwww),(r11).xywx,(r8).yzwy);r10.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r0).wwww)*((r10).xxyz);r10.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma((r0).yyyy,(r6).xyzx,(r3).xyzx);r6.xyz=nativeValue131.xyz;
vec4 nativeValue132=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue132.y;
vec4 nativeValue133=((r0).yyyy)*((r10).yzwy);r12.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r12).xyzx,(C_cb0[22]).xxxx,(r6).xyzx);r6.xyz=nativeValue134.xyz;
vec4 nativeValue135=mix((r9).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.xyz=nativeValue135.xyz;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.x=nativeValue136.x;
vec4 nativeValue137=mix((r8).yzwx,(r10).yzwx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r9.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=uintBitsToFloat(uvec4(lessThan(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue138.y;
vec4 nativeValue139=fma(-((r1).wwww),(r11).xywx,(r8).yzwy);r10.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r0.w=nativeValue140.w;
vec4 nativeValue141=inversesqrt((r0).wwww);r0.w=nativeValue141.w;
vec4 nativeValue142=((r0).wwww)*((r10).xyzx);r10.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((r10).xyzx).xyz,((r8).yzwy).xyz));r0.w=nativeValue143.w;
vec4 nativeValue144=(-((r6).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue144.w;
vec4 nativeValue145=((r0).wwww)*((r3).wwww);r0.w=nativeValue145.w;
vec4 nativeValue146=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r1.w=nativeValue146.w;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue147.w;
vec4 nativeValue148=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au))))*0xffffffffu);r3.w=nativeValue148.w;
vec4 nativeValue149=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r3).wwww)));r0.y=nativeValue149.y;
vec4 nativeValue150=mix((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.w=nativeValue150.w;
vec4 nativeValue151=((r0).wwww)*((r10).xyzx);r8.xyz=nativeValue151.xyz;
vec4 nativeValue152=mix((r9).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r8.xyz=nativeValue152.xyz;
vec4 nativeValue153=(-((r6).xyzx))+((C_cb12[7]).xyzx);r10.xyz=nativeValue153.xyz;
vec4 nativeValue154=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r0.w=nativeValue154.w;
vec4 nativeValue155=inversesqrt((r0).wwww);r0.w=nativeValue155.w;
vec4 nativeValue156=((r0).wwww)*((r10).xyzx);r10.xyz=nativeValue156.xyz;
vec4 nativeValue157=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue157.z;
vec4 nativeValue158=fma((r10).xyzx,(r0).zzzz,(r3).xyzx);r10.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r8).xyzx,(C_cb0[22]).xxxx,(r10).xyzx);r10.xyz=nativeValue159.xyz;
vec4 nativeValue160=mix((r6).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue160.xyz;
vec4 nativeValue161=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue161.y;
vec4 nativeValue162=mix((r6).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r7.xyz=nativeValue162.xyz;
vec4 nativeValue163=mix((r8).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue163.xyz;
vec4 nativeValue164=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue164.x;
uint nativeUavAddress165=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r9).xyzw;
vec4 nativeValue166=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue166.xyzw;
uint nativeUavAddress167=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r7).xyzw;
uint nativeUavAddress168=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r4).xyzw;
uint nativeUavAddress169=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r5).xyzw;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue170.yzw;
uint nativeUavAddress171=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
