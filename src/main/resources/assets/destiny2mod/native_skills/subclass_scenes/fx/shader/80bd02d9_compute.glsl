#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[155];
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
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=sourceSat((r2).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x400aca71u,0x3ed94d51u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f135958u)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ea8f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue15.xyw;
vec4 nativeValue16=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fract((r6).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).zzwz)*((r6).xxyx);r0.yz=nativeValue20.yz;
vec4 nativeValue21=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue21.yz;
vec4 nativeValue22=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue26.y;
vec4 nativeValue27=((r4).xxxx)+((C_cb0[22]).xxxx);r4.x=nativeValue27.x;
vec4 nativeValue28=((C_cb0[152]).xxxx)*((C_cb0[153]).xyzx);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x00000000u)),(r1).xyzx);r6.xyz=nativeValue29.xyz;
vec4 nativeValue30=sourceSat((C_cb0[154]).xxxx);r0.z=nativeValue30.z;
vec4 nativeValue31=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue31.z;
vec4 nativeValue32=((r0).zzzz)*((r6).xyzx);r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r6).xyzx)*((C_cb0[139]).xxxx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r6).xyzx,(C_cb0[139]).xxxx,(r3).xyzx);r8.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r4).yyyy)*((C_cb0[154]).xxxx);r0.z=nativeValue35.z;
vec4 nativeValue36=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).zzzz);r4.z=nativeValue36.z;
vec4 nativeValue37=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue37.z;
vec4 nativeValue38=sqrt((r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue39.w;
vec4 nativeValue40=((r1).xyzx)/((r0).wwww);r9.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).zzzz))*0xffffffffu);r0.z=nativeValue42.z;
vec4 nativeValue43=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue44.z;
vec4 nativeValue45=sqrt((r0).zzzz);r0.z=nativeValue45.z;
vec4 nativeValue46=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue46.w;
vec4 nativeValue47=((r6).xyzx)/((r0).wwww);r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).zzzz))*0xffffffffu);r0.z=nativeValue49.z;
vec4 nativeValue50=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r10.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue52.xyw;
vec4 nativeValue53=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue56.xyw;
vec4 nativeValue57=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r9).xxxy)/((r9).zzzz);r0.zw=nativeValue59.zw;
vec4 nativeValue60=fma((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue60.zw;
vec4 nativeValue61=((r10).xyxx)/((r10).zzzz);r9.xy=nativeValue61.xy;
vec4 nativeValue62=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue62.xy;
vec4 nativeValue63=((r0).zzzw)*((C_cb12[12]).xxxy);r0.zw=nativeValue63.zw;
vec4 nativeValue64=intBitsToFloat(sourceFtoi((r0).zwzz));r11.xy=nativeValue64.xy;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue65.zw;
vec4 nativeValue66=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzxw;r0.z=nativeValue66.z;
vec4 nativeValue67=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue67.z;
vec4 nativeValue68=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue68.z;
vec4 nativeValue69=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue69.xy;
vec4 nativeValue70=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue70.xy;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue71.zw;
vec4 nativeValue72=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r0.w=nativeValue72.w;
vec4 nativeValue73=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue73.w;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue74.w;
vec4 nativeValue75=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue75.xyw;
vec4 nativeValue76=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue76.xyw;
vec4 nativeValue77=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r6.w=nativeValue77.w;
vec4 nativeValue78=inversesqrt((r6).wwww);r6.w=nativeValue78.w;
vec4 nativeValue79=((r6).wwww)*((r9).xyxw);r9.xyw=nativeValue79.xyw;
vec4 nativeValue80=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue80.xyw;
vec4 nativeValue81=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue81.xyw;
vec4 nativeValue82=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r6.w=nativeValue82.w;
vec4 nativeValue83=inversesqrt((r6).wwww);r6.w=nativeValue83.w;
vec4 nativeValue84=((r6).wwww)*((r10).xyxw);r10.xyw=nativeValue84.xyw;
vec4 nativeValue85=(-((r0).wwww))+((r0).zzzz);r6.w=nativeValue85.w;
vec4 nativeValue86=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r7.w=nativeValue86.w;
vec4 nativeValue87=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue87.w;
vec4 nativeValue88=(-((r9).zzzz))+((r0).zzzz);r0.z=nativeValue88.z;
vec4 nativeValue89=(-((r10).zzzz))+((r0).wwww);r0.w=nativeValue89.w;
vec4 nativeValue90=((r0).wwww)*((r0).zzzz);r8.w=nativeValue90.w;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan((r8).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r8.w=nativeValue91.w;
vec4 nativeValue92=uintBitsToFloat(uvec4(lessThan(abs((r6).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r6.w=nativeValue92.w;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r6).wwww))&(floatBitsToUint((r8).wwww)));r6.w=nativeValue93.w;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan((r7).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r7.w=nativeValue94.w;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r6).wwww))&(floatBitsToUint((r7).wwww)));r6.w=nativeValue95.w;
vec4 nativeValue96=(abs((r0).wwww))+(abs((r0).zzzz));r7.w=nativeValue96.w;
vec4 nativeValue97=(abs((r0).zzzz))/((r7).wwww);r0.z=nativeValue97.z;
vec4 nativeValue98=((r1).wwww)+((C_cb0[22]).xxxx);r9.x=nativeValue98.x;
vec4 nativeValue99=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r11.y=nativeValue99.y;
vec4 nativeValue100=vec4(dot(((r10).xywx).xyz,((r6).xyzx).xyz));r1.w=nativeValue100.w;
vec4 nativeValue101=((r1).wwww)+((r1).wwww);r7.w=nativeValue101.w;
vec4 nativeValue102=fma(-((r7).wwww),(r10).xywx,(r6).xyzx);r12.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r0).yyyy)*((r12).xyzx);r12.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r0).zzzz,(r7).xyzx,(r3).xyzx);r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue105.y;
vec4 nativeValue106=((r0).yyyy)*((r12).xyzx);r13.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r13).xyzx,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r6).wwww),uvec4(0u)));r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=mix((r6).xyzx,(r12).xyzx,notEqual(floatBitsToUint((r6).wwww),uvec4(0u)));r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.x=nativeValue110.x;
vec4 nativeValue111=(r3).wwww;r9.y=nativeValue111.y;
vec4 nativeValue112=mix((r9).xxyx,(r11).xxyx,notEqual(floatBitsToUint((r6).wwww),uvec4(0u)));r0.yz=nativeValue112.yz;
vec4 nativeValue113=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r3.w=nativeValue113.w;
vec4 nativeValue114=fma(-((r1).wwww),(r10).xywx,(r6).xyzx);r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r6.w=nativeValue115.w;
vec4 nativeValue116=inversesqrt((r6).wwww);r6.w=nativeValue116.w;
vec4 nativeValue117=((r6).wwww)*((r9).xyzx);r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r9).xyzx).xyz,((r6).xyzx).xyz));r6.x=nativeValue118.x;
vec4 nativeValue119=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r6.y=nativeValue119.y;
vec4 nativeValue120=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu))))*0xffffffffu);r1.w=nativeValue120.w;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue121.w;
vec4 nativeValue122=uintBitsToFloat(uvec4(lessThan((r6).xxxx,uintBitsToFloat(uvec4(0x3d888889u,0x3d888889u,0x3d888889u,0x3d888889u))))*0xffffffffu);r6.x=nativeValue122.x;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r6).xxxx)));r3.w=nativeValue123.w;
vec4 nativeValue124=mix((r6).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.x=nativeValue124.x;
vec4 nativeValue125=((r6).xxxx)*((r9).xyzx);r6.xyz=nativeValue125.xyz;
vec4 nativeValue126=mix((r8).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=(-((r7).xyzx))+((C_cb12[7]).xyzx);r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r6.w=nativeValue128.w;
vec4 nativeValue129=inversesqrt((r6).wwww);r6.w=nativeValue129.w;
vec4 nativeValue130=((r6).wwww)*((r8).xyzx);r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue131.w;
vec4 nativeValue132=fma((r8).xyzx,(r0).wwww,(r3).xyzx);r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r6).xyzx,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue133.xyz;
vec4 nativeValue134=mix((r7).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue134.xyz;
vec4 nativeValue135=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r3).wwww)));r0.w=nativeValue135.w;
vec4 nativeValue136=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r3.xyz=nativeValue136.xyz;
vec4 nativeValue137=mix((r6).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r6.xyz=nativeValue137.xyz;
vec4 nativeValue138=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue138.w;
vec4 nativeValue139=mix((r0).zzzz,(r0).wwww,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r3.w=nativeValue139.w;
vec4 nativeValue140=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue140.x;
vec4 nativeValue141=(r0).yyyy;r6.w=nativeValue141.w;
uint nativeUavAddress142=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r6).xyzw;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue143.xyzw;
uint nativeUavAddress144=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r3).xyzw;
uint nativeUavAddress145=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r4).xyzw;
uint nativeUavAddress146=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r5).xyzw;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue147.yzw;
uint nativeUavAddress148=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
