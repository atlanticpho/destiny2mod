#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[162];
uniform vec4 C_cb12[13];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
layout(std430,binding=1)writeonly buffer OriginalUav_u1{vec4 nativeU_u1[];};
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
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).yzyy);r5.xy=nativeValue13.xy;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f0e81bau,0x3f800000u))))*0xffffffffu);r5.yzw=nativeValue14.yzw;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r5).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.yzw=nativeValue15.yzw;
vec4 nativeValue16=((r5).zwwz)+((r5).yzwy);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fract((r6).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r6).xxyx)+((r6).xxyx);r5.yz=nativeValue20.yz;
vec4 nativeValue21=((r5).zzzz)+((r5).yyyy);r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=((r5).wwww)+((r0).wwww);r0.w=nativeValue23.w;
vec4 nativeValue24=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbe800000u,0x00000000u,0x3f800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3f800000u)));r5.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=sourceSat((r1).wwww);r6.x=nativeValue27.x;
vec4 nativeValue28=((r6).xxxx)*(uintBitsToFloat(uvec4(0x40150753u,0x40150753u,0x40150753u,0x40150753u)));r6.y=nativeValue28.y;
vec4 nativeValue29=fma((r6).xxxx,uintBitsToFloat(uvec4(0xbe184513u,0xbe184513u,0xbe184513u,0xbe184513u)),uintBitsToFloat(uvec4(0xbf970603u,0xbf970603u,0xbf970603u,0xbf970603u)));r6.z=nativeValue29.z;
vec4 nativeValue30=((r6).xxxx)*((r6).xxxx);r6.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(fma((r6).zzzz,(r6).xxxx,(r6).yyyy));r6.x=nativeValue31.x;
vec4 nativeValue32=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc1700000u,0xc1700000u,0xc1700000u,0xc1700000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r6.x=nativeValue32.x;
vec4 nativeValue33=((r0).yyyy)+((r1).wwww);r7.w=nativeValue33.w;
vec4 nativeValue34=((r3).xxyz)+(-((r5).yyzw));r6.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r6).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.yzw=nativeValue35.yzw;
vec4 nativeValue36=textureLod(C_t3_s1,((r6).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r6.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((r6).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r6).xxxx)*((r6).yzwy);r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r6).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r3).xxyz)+(-((r5).yywz));r5.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x41c80000u,0x41c80000u,0x41c80000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue41.yzw;
vec4 nativeValue42=textureLod(C_t3_s1,((r5).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r5.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r5).yyzw)*((C_cb0[22]).xxxx);r5.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x41a00000u,0x41a00000u,0x41a00000u)),(r6).xxyz);r5.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r5).xxxx)*((C_cb0[160]).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r6).xyzx,(C_cb0[159]).xxxx,(r5).yzwy);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceSat((C_cb0[161]).xxxx);r0.y=nativeValue48.y;
vec4 nativeValue49=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r5).xyzx)*((C_cb0[138]).xxxx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r5).xyzx,(C_cb0[138]).xxxx,(r3).xyzx);r8.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r3).wwww)*((C_cb0[161]).xxxx);r0.y=nativeValue53.y;
vec4 nativeValue54=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue54.x;
vec4 nativeValue55=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue55.y;
vec4 nativeValue56=sqrt((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.w=nativeValue57.w;
vec4 nativeValue58=((r1).xyzx)/((r1).wwww);r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue60.y;
vec4 nativeValue61=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue62.y;
vec4 nativeValue63=sqrt((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.w=nativeValue64.w;
vec4 nativeValue65=((r5).xyzx)/((r1).wwww);r10.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue67.y;
vec4 nativeValue68=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue70.xyw;
vec4 nativeValue71=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue77.xy;
vec4 nativeValue78=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue78.xy;
vec4 nativeValue79=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue79.xy;
vec4 nativeValue80=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue80.xy;
vec4 nativeValue81=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue81.xy;
vec4 nativeValue82=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue82.xy;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue83.zw;
vec4 nativeValue84=sourceLoad_t1(floatBitsToUint((r11).xyww)).yxzw;r0.y=nativeValue84.y;
vec4 nativeValue85=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue85.y;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue86.y;
vec4 nativeValue87=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue87.xy;
vec4 nativeValue88=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue88.xy;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue89.zw;
vec4 nativeValue90=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r1.w=nativeValue90.w;
vec4 nativeValue91=fma((r1).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r1.w=nativeValue91.w;
vec4 nativeValue92=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).wwww);r1.w=nativeValue92.w;
vec4 nativeValue93=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue93.xyw;
vec4 nativeValue94=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue94.xyw;
vec4 nativeValue95=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r5.w=nativeValue95.w;
vec4 nativeValue96=inversesqrt((r5).wwww);r5.w=nativeValue96.w;
vec4 nativeValue97=((r5).wwww)*((r9).xyxw);r9.xyw=nativeValue97.xyw;
vec4 nativeValue98=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue98.xyw;
vec4 nativeValue99=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue99.xyw;
vec4 nativeValue100=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r5.w=nativeValue100.w;
vec4 nativeValue101=inversesqrt((r5).wwww);r5.w=nativeValue101.w;
vec4 nativeValue102=((r5).wwww)*((r10).xyxw);r10.xyw=nativeValue102.xyw;
vec4 nativeValue103=((r0).yyyy)+(-((r1).wwww));r5.w=nativeValue103.w;
vec4 nativeValue104=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r6.w=nativeValue104.w;
vec4 nativeValue105=(-((r6).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue105.w;
vec4 nativeValue106=(-((r9).zzzz))+((r0).yyyy);r0.y=nativeValue106.y;
vec4 nativeValue107=(-((r10).zzzz))+((r1).wwww);r1.w=nativeValue107.w;
vec4 nativeValue108=((r0).yyyy)*((r1).wwww);r8.w=nativeValue108.w;
vec4 nativeValue109=uintBitsToFloat(uvec4(lessThan((r8).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r8.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat(uvec4(lessThan(abs((r5).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r5.w=nativeValue110.w;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r5).wwww))&(floatBitsToUint((r8).wwww)));r5.w=nativeValue111.w;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan((r6).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r6.w=nativeValue112.w;
vec4 nativeValue113=uintBitsToFloat((floatBitsToUint((r5).wwww))&(floatBitsToUint((r6).wwww)));r5.w=nativeValue113.w;
vec4 nativeValue114=(abs((r0).yyyy))+(abs((r1).wwww));r6.w=nativeValue114.w;
vec4 nativeValue115=(abs((r0).yyyy))/((r6).wwww);r0.y=nativeValue115.y;
vec4 nativeValue116=vec4(dot(((r10).xywx).xyz,((r5).xyzx).xyz));r6.w=nativeValue116.w;
vec4 nativeValue117=((r6).wwww)+((r6).wwww);r8.w=nativeValue117.w;
vec4 nativeValue118=fma(-((r8).wwww),(r10).xywx,(r5).xyzx);r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r0).yyyy,(r6).xyzx,(r3).xyzx);r6.xyz=nativeValue120.xyz;
vec4 nativeValue121=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue121.y;
vec4 nativeValue122=((r0).yyyy)*((r9).xyzx);r11.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r11).xyzx,(C_cb0[22]).xxxx,(r6).xyzx);r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=mix((r8).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r6.xyz=nativeValue124.xyz;
vec4 nativeValue125=mix((r5).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue126.y;
vec4 nativeValue127=fma(-((r6).wwww),(r10).xywx,(r5).xyzx);r9.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue128.w;
vec4 nativeValue129=inversesqrt((r0).wwww);r0.w=nativeValue129.w;
vec4 nativeValue130=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=vec4(dot(((r9).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue131.w;
vec4 nativeValue132=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r5.x=nativeValue132.x;
vec4 nativeValue133=uintBitsToFloat(uvec4(lessThan(abs((r6).wwww),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu))))*0xffffffffu);r5.y=nativeValue133.y;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).yyyy)));r5.y=nativeValue134.y;
vec4 nativeValue135=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3d888889u,0x3d888889u,0x3d888889u,0x3d888889u))))*0xffffffffu);r0.w=nativeValue135.w;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.y=nativeValue136.y;
vec4 nativeValue137=mix((r5).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.w=nativeValue137.w;
vec4 nativeValue138=((r0).wwww)*((r9).xxyz);r5.xzw=nativeValue138.xzw;
vec4 nativeValue139=mix((r8).xxyz,(r5).xxzw,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r5.xzw=nativeValue139.xzw;
vec4 nativeValue140=(-((r6).xyzx))+((C_cb12[7]).xyzx);r8.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue141.w;
vec4 nativeValue142=inversesqrt((r0).wwww);r0.w=nativeValue142.w;
vec4 nativeValue143=((r0).wwww)*((r8).xyzx);r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue144.w;
vec4 nativeValue145=fma((r8).xyzx,(r0).wwww,(r3).xyzx);r8.xyz=nativeValue145.xyz;
vec4 nativeValue146=fma((r5).xzwx,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue146.xyz;
vec4 nativeValue147=mix((r6).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r6.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue148.y;
vec4 nativeValue149=mix((r6).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r3.xyz=nativeValue149.xyz;
vec4 nativeValue150=mix((r5).xzwx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r7.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue151.x;
uint nativeUavAddress152=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r7).xyzw;
vec4 nativeValue153=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue153.yzw;
uint nativeUavAddress154=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r3).xyzw;
uint nativeUavAddress155=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress155<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress155]=(r4).xyzw;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue156.w;
uint nativeUavAddress157=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress157<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress157]=(r2).xyzw;
uint nativeUavAddress158=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress158<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress158]=(r7).xyzw;
uint nativeUavAddress159=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress159<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress159]=(r3).xyzw;
uint nativeUavAddress160=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress160<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress160]=(r4).xyzw;
uint nativeUavAddress161=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress161<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress161]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
