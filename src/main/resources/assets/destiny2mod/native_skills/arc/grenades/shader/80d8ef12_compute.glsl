#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[157];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r6.x=nativeValue13.x;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r5).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat((r6).xxxx);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f0a2121u,0x40da2e8eu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0ba2e8eu,0x00000000u,0x00000000u)));r7.xy=nativeValue16.xy;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f6d3a0cu,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue18.xyw;
vec4 nativeValue19=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=fract((r8).xyzx);r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xxxy)*((r8).xxxy);r0.zw=nativeValue23.zw;
vec4 nativeValue24=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue24.zw;
vec4 nativeValue25=((r0).wwww)+((r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).yyyy)+((r4).xxxx);r4.x=nativeValue29.x;
vec4 nativeValue30=((C_cb0[154]).xxxx)*((C_cb0[155]).xyzx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x00000000u)),(r1).xyzx);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=sourceSat((C_cb0[156]).xxxx);r0.y=nativeValue32.y;
vec4 nativeValue33=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xyzx)*((C_cb0[141]).xxxx);r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r7).xyzx,(C_cb0[141]).xxxx,(r3).xyzx);r9.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r4).yyyy)*((C_cb0[156]).xxxx);r0.y=nativeValue37.y;
vec4 nativeValue38=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).zzzz);r4.z=nativeValue38.z;
vec4 nativeValue39=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue39.y;
vec4 nativeValue40=sqrt((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue41.w;
vec4 nativeValue42=((r1).xyzx)/((r0).wwww);r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r10.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue44.y;
vec4 nativeValue45=mix((r3).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue46.y;
vec4 nativeValue47=sqrt((r0).yyyy);r0.y=nativeValue47.y;
vec4 nativeValue48=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue48.w;
vec4 nativeValue49=((r7).xyzx)/((r0).wwww);r11.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r9).xyzx);r11.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue51.y;
vec4 nativeValue52=mix((r9).xyzx,(r11).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r10).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb12[0]).xyxw,(r10).xxxx,(r12).xyxz);r10.xyw=nativeValue54.xyw;
vec4 nativeValue55=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r11).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((C_cb12[0]).xyxw,(r11).xxxx,(r12).xyxz);r11.xyw=nativeValue58.xyw;
vec4 nativeValue59=fma((C_cb12[2]).xywx,(r11).zzzz,(r11).xywx);r11.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r11).xyzx)+((C_cb12[3]).xywx);r11.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r10).xxxy)/((r10).zzzz);r0.yw=nativeValue61.yw;
vec4 nativeValue62=fma((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue62.yw;
vec4 nativeValue63=((r11).xyxx)/((r11).zzzz);r10.xy=nativeValue63.xy;
vec4 nativeValue64=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue64.xy;
vec4 nativeValue65=((r0).yyyw)*((C_cb12[12]).xxxy);r0.yw=nativeValue65.yw;
vec4 nativeValue66=intBitsToFloat(sourceFtoi((r0).ywyy));r12.xy=nativeValue66.xy;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue67.zw;
vec4 nativeValue68=sourceLoad_t1(floatBitsToUint((r12).xyww)).yxzw;r0.y=nativeValue68.y;
vec4 nativeValue69=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue69.y;
vec4 nativeValue70=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue70.y;
vec4 nativeValue71=((r10).xyxx)*((C_cb12[12]).xyxx);r10.xy=nativeValue71.xy;
vec4 nativeValue72=intBitsToFloat(sourceFtoi((r10).xyxx));r13.xy=nativeValue72.xy;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue73.zw;
vec4 nativeValue74=sourceLoad_t1(floatBitsToUint((r13).xyww)).yzwx;r0.w=nativeValue74.w;
vec4 nativeValue75=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue75.w;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue77.xyw;
vec4 nativeValue78=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue78.xyw;
vec4 nativeValue79=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r7.w=nativeValue79.w;
vec4 nativeValue80=inversesqrt((r7).wwww);r7.w=nativeValue80.w;
vec4 nativeValue81=((r7).wwww)*((r10).xyxw);r10.xyw=nativeValue81.xyw;
vec4 nativeValue82=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xywz;r11.xyw=nativeValue82.xyw;
vec4 nativeValue83=fma((r11).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r11.xyw=nativeValue83.xyw;
vec4 nativeValue84=vec4(dot(((r11).xywx).xyz,((r11).xywx).xyz));r7.w=nativeValue84.w;
vec4 nativeValue85=inversesqrt((r7).wwww);r7.w=nativeValue85.w;
vec4 nativeValue86=((r7).wwww)*((r11).xyxw);r11.xyw=nativeValue86.xyw;
vec4 nativeValue87=(-((r0).wwww))+((r0).yyyy);r7.w=nativeValue87.w;
vec4 nativeValue88=vec4(dot(((r10).xywx).xyz,((r11).xywx).xyz));r8.w=nativeValue88.w;
vec4 nativeValue89=(-((r8).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue89.w;
vec4 nativeValue90=(-((r10).zzzz))+((r0).yyyy);r0.y=nativeValue90.y;
vec4 nativeValue91=(-((r11).zzzz))+((r0).wwww);r0.w=nativeValue91.w;
vec4 nativeValue92=((r0).wwww)*((r0).yyyy);r9.w=nativeValue92.w;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan((r9).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.w=nativeValue93.w;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan(abs((r7).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r7.w=nativeValue94.w;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r7).wwww))&(floatBitsToUint((r9).wwww)));r7.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan((r8).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r8.w=nativeValue96.w;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r7).wwww))&(floatBitsToUint((r8).wwww)));r7.w=nativeValue97.w;
vec4 nativeValue98=(abs((r0).wwww))+(abs((r0).yyyy));r8.w=nativeValue98.w;
vec4 nativeValue99=(abs((r0).yyyy))/((r8).wwww);r0.y=nativeValue99.y;
vec4 nativeValue100=((r1).wwww)+((C_cb0[22]).xxxx);r10.x=nativeValue100.x;
vec4 nativeValue101=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.y=nativeValue101.y;
vec4 nativeValue102=vec4(dot(((r11).xywx).xyz,((r7).xyzx).xyz));r1.w=nativeValue102.w;
vec4 nativeValue103=((r1).wwww)+((r1).wwww);r8.w=nativeValue103.w;
vec4 nativeValue104=fma(-((r8).wwww),(r11).xywx,(r7).xyzx);r13.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r0).zzzz)*((r13).xyzx);r13.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r0).yyyy,(r8).xyzx,(r3).xyzx);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue107.y;
vec4 nativeValue108=((r0).yyyy)*((r13).xyzx);r14.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r14).xyzx,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=mix((r9).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r7).wwww),uvec4(0u)));r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=mix((r7).xyzx,(r13).xyzx,notEqual(floatBitsToUint((r7).wwww),uvec4(0u)));r9.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.x=nativeValue112.x;
vec4 nativeValue113=(r3).wwww;r10.y=nativeValue113.y;
vec4 nativeValue114=mix((r10).xxyx,(r12).xxyx,notEqual(floatBitsToUint((r7).wwww),uvec4(0u)));r0.yz=nativeValue114.yz;
vec4 nativeValue115=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r3.w=nativeValue115.w;
vec4 nativeValue116=fma(-((r1).wwww),(r11).xywx,(r7).xyzx);r10.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r7.w=nativeValue117.w;
vec4 nativeValue118=inversesqrt((r7).wwww);r7.w=nativeValue118.w;
vec4 nativeValue119=((r7).wwww)*((r10).xyzx);r10.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r10).xyzx).xyz,((r7).xyzx).xyz));r7.x=nativeValue120.x;
vec4 nativeValue121=((r7).xxxx)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r7.y=nativeValue121.y;
vec4 nativeValue122=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu))))*0xffffffffu);r1.w=nativeValue122.w;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue123.w;
vec4 nativeValue124=uintBitsToFloat(uvec4(lessThan((r7).xxxx,uintBitsToFloat(uvec4(0x3d888889u,0x3d888889u,0x3d888889u,0x3d888889u))))*0xffffffffu);r7.x=nativeValue124.x;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r7).xxxx)));r3.w=nativeValue125.w;
vec4 nativeValue126=mix((r7).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r7.x=nativeValue126.x;
vec4 nativeValue127=((r7).xxxx)*((r10).xyzx);r7.xyz=nativeValue127.xyz;
vec4 nativeValue128=mix((r9).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue128.xyz;
vec4 nativeValue129=(-((r8).xyzx))+((C_cb12[7]).xyzx);r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.w=nativeValue130.w;
vec4 nativeValue131=inversesqrt((r7).wwww);r7.w=nativeValue131.w;
vec4 nativeValue132=((r7).wwww)*((r9).xyzx);r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue133.w;
vec4 nativeValue134=fma((r9).xyzx,(r0).wwww,(r3).xyzx);r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r7).xyzx,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=mix((r8).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r3).wwww)));r0.w=nativeValue137.w;
vec4 nativeValue138=mix((r8).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r3.xyz=nativeValue138.xyz;
vec4 nativeValue139=mix((r7).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r7.xyz=nativeValue139.xyz;
vec4 nativeValue140=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue140.w;
vec4 nativeValue141=mix((r0).zzzz,(r0).wwww,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r3.w=nativeValue141.w;
vec4 nativeValue142=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue142.x;
vec4 nativeValue143=(r0).yyyy;r7.w=nativeValue143.w;
uint nativeUavAddress144=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r7).xyzw;
vec4 nativeValue145=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue145.xyzw;
uint nativeUavAddress146=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r3).xyzw;
uint nativeUavAddress147=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress147<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress147]=(r4).xyzw;
uint nativeUavAddress148=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r5).xyzw;
uint nativeUavAddress149=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r2).xyzw;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue150.y;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.yzw=nativeValue151.yzw;
uint nativeUavAddress152=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
