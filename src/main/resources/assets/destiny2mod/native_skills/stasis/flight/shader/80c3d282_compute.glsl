#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[186];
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
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r0.zw=nativeValue9.zw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r5.xy=nativeValue13.xy;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r6.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r6).xxxx))&(floatBitsToUint((C_cb0[23]).xxxx)));r6.x=nativeValue17.x;
vec4 nativeValue18=intBitsToFloat(sourceFtoi((r6).xxxx));r6.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r6).xxxx)));r0.y=nativeValue19.y;
vec4 nativeValue20=((C_cb0[22]).xxxx)/((r4).zzzz);r6.x=nativeValue20.x;
vec4 nativeValue21=sourceSat((r5).xxyx);r6.yz=nativeValue21.yz;
vec4 nativeValue22=fma((r6).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3f199999u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3e99999au,0x00000000u)));r6.yz=nativeValue22.yz;
vec4 nativeValue23=sourceSat((r4).wwww);r6.w=nativeValue23.w;
vec4 nativeValue24=fma((r6).wwww,uintBitsToFloat(uvec4(0xbf666666u,0xbf666666u,0xbf666666u,0xbf666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue24.w;
vec4 nativeValue25=sourceSat((r3).wwww);r7.x=nativeValue25.x;
vec4 nativeValue26=(-((r7).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue26.x;
vec4 nativeValue27=fma((r7).xxxx,uintBitsToFloat(uvec4(0xc2c70000u,0xc2c70000u,0xc2c70000u,0xc2c70000u)),uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r7.x=nativeValue27.x;
vec4 nativeValue28=((r0).zzzz)+((r6).xxxx);r8.z=nativeValue28.z;
vec4 nativeValue29=((r4).zzzz)*((r8).zzzz);r8.x=nativeValue29.x;
vec4 nativeValue30=((r6).yyyy)*((C_cb0[184]).xxyz);r7.yzw=nativeValue30.yzw;
vec4 nativeValue31=fma((r7).yyzw,(C_cb0[183]).xxxx,(r1).xxyz);r7.yzw=nativeValue31.yzw;
vec4 nativeValue32=sourceSat((C_cb0[185]).xxxx);r0.z=nativeValue32.z;
vec4 nativeValue33=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)*((r7).yyzw);r7.yzw=nativeValue34.yzw;
vec4 nativeValue35=fma((r7).yzwy,(C_cb0[169]).xxxx,(r3).xyzx);r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=sourceSat(((r7).xxxx)*((C_cb0[185]).xxxx));r0.z=nativeValue36.z;
vec4 nativeValue37=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).zzzz)*((r0).wwww);r8.w=nativeValue38.w;
vec4 nativeValue39=((r8).wwww)*((C_cb0[185]).xxxx);r0.z=nativeValue39.z;
vec4 nativeValue40=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue40.x;
vec4 nativeValue41=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue41.z;
vec4 nativeValue42=sqrt((r0).zzzz);r0.z=nativeValue42.z;
vec4 nativeValue43=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue43.w;
vec4 nativeValue44=((r1).xyzx)/((r0).wwww);r10.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r10.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).zzzz))*0xffffffffu);r0.z=nativeValue46.z;
vec4 nativeValue47=mix((r3).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r0.z=nativeValue48.z;
vec4 nativeValue49=sqrt((r0).zzzz);r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r6.xy=nativeValue50.xy;
vec4 nativeValue51=((r7).yzwy)/((r6).xxxx);r11.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r9).xyzx);r11.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).zzzz))*0xffffffffu);r0.w=nativeValue53.w;
vec4 nativeValue54=mix((r9).xyzx,(r11).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r11.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r10).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((C_cb12[0]).xyxw,(r10).xxxx,(r12).xyxz);r10.xyw=nativeValue56.xyw;
vec4 nativeValue57=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r11).yyyy)*((C_cb12[1]).xywx);r12.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((C_cb12[0]).xyxw,(r11).xxxx,(r12).xyxz);r11.xyw=nativeValue60.xyw;
vec4 nativeValue61=fma((C_cb12[2]).xywx,(r11).zzzz,(r11).xywx);r11.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r11).xyzx)+((C_cb12[3]).xywx);r11.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue63.xy;
vec4 nativeValue64=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue64.xy;
vec4 nativeValue65=((r11).xyxx)/((r11).zzzz);r11.xy=nativeValue65.xy;
vec4 nativeValue66=fma((r11).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r11.xy=nativeValue66.xy;
vec4 nativeValue67=((r10).xyxx)*((C_cb12[12]).xyxx);r10.xy=nativeValue67.xy;
vec4 nativeValue68=intBitsToFloat(sourceFtoi((r10).xyxx));r12.xy=nativeValue68.xy;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue69.zw;
vec4 nativeValue70=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r0.w=nativeValue70.w;
vec4 nativeValue71=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue71.w;
vec4 nativeValue72=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue72.w;
vec4 nativeValue73=((r11).xyxx)*((C_cb12[12]).xyxx);r10.xy=nativeValue73.xy;
vec4 nativeValue74=intBitsToFloat(sourceFtoi((r10).xyxx));r13.xy=nativeValue74.xy;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue75.zw;
vec4 nativeValue76=sourceLoad_t1(floatBitsToUint((r13).xyww)).xyzw;r6.x=nativeValue76.x;
vec4 nativeValue77=fma((r6).xxxx,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r6.x=nativeValue77.x;
vec4 nativeValue78=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r6).xxxx);r6.x=nativeValue78.x;
vec4 nativeValue79=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue79.xyw;
vec4 nativeValue80=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue80.xyw;
vec4 nativeValue81=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r7.x=nativeValue81.x;
vec4 nativeValue82=inversesqrt((r7).xxxx);r7.x=nativeValue82.x;
vec4 nativeValue83=((r7).xxxx)*((r10).xyxw);r10.xyw=nativeValue83.xyw;
vec4 nativeValue84=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xywz;r11.xyw=nativeValue84.xyw;
vec4 nativeValue85=fma((r11).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r11.xyw=nativeValue85.xyw;
vec4 nativeValue86=vec4(dot(((r11).xywx).xyz,((r11).xywx).xyz));r7.x=nativeValue86.x;
vec4 nativeValue87=inversesqrt((r7).xxxx);r7.x=nativeValue87.x;
vec4 nativeValue88=((r7).xxxx)*((r11).xyxw);r11.xyw=nativeValue88.xyw;
vec4 nativeValue89=((r0).wwww)+(-((r6).xxxx));r7.x=nativeValue89.x;
vec4 nativeValue90=vec4(dot(((r10).xywx).xyz,((r11).xywx).xyz));r9.w=nativeValue90.w;
vec4 nativeValue91=(-((r9).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue91.w;
vec4 nativeValue92=(-((r10).zzzz))+((r0).wwww);r0.w=nativeValue92.w;
vec4 nativeValue93=(-((r11).zzzz))+((r6).xxxx);r6.x=nativeValue93.x;
vec4 nativeValue94=((r0).wwww)*((r6).xxxx);r0.w=nativeValue94.w;
vec4 nativeValue95=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan(abs((r7).xxxx),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r7.x=nativeValue96.x;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r7).xxxx)));r0.w=nativeValue97.w;
vec4 nativeValue98=uintBitsToFloat(uvec4(lessThan((r9).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r7.x=nativeValue98.x;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r7).xxxx)));r0.w=nativeValue99.w;
vec4 nativeValue100=((r1).wwww)+((C_cb0[22]).xxxx);r10.x=nativeValue100.x;
vec4 nativeValue101=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.y=nativeValue101.y;
vec4 nativeValue102=((r7).yzwy)/((r6).yyyy);r13.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((r11).xywx).xyz,((r13).xyzx).xyz));r1.w=nativeValue103.w;
vec4 nativeValue104=((r1).wwww)+((r1).wwww);r6.y=nativeValue104.y;
vec4 nativeValue105=fma(-((r6).yyyy),(r11).xywx,(r13).xyzx);r14.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma(-((r1).wwww),(r11).xywx,(r13).xyzx);r13.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((r13).xyzx).xyz,((r13).xyzx).xyz));r1.w=nativeValue107.w;
vec4 nativeValue108=inversesqrt((r1).wwww);r1.w=nativeValue108.w;
vec4 nativeValue109=fma((r13).xyzx,(r1).wwww,-((r14).xyzx));r13.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r13).xyzx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),(r14).xyzx);r13.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((r13).xyzx).xyz,((r13).xyzx).xyz));r1.w=nativeValue111.w;
vec4 nativeValue112=inversesqrt((r1).wwww);r1.w=nativeValue112.w;
vec4 nativeValue113=((r1).wwww)*((r13).xyzx);r13.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r0).zzzz)*((r13).xyzx);r13.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r13).xyzx)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x00000000u)));r13.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r13).xyzx,(C_cb0[22]).xxxx,(r3).xyzx);r14.xyz=nativeValue116.xyz;
vec4 nativeValue117=mix((r9).xyzx,(r14).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=mix((r7).yzwy,(r13).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r13.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.x=nativeValue119.x;
vec4 nativeValue120=(r3).wwww;r10.y=nativeValue120.y;
vec4 nativeValue121=mix((r10).xxxy,(r12).xxxy,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.zw=nativeValue121.zw;
vec4 nativeValue122=uintBitsToFloat(uvec4(lessThan(abs((r6).xxxx),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r1.w=nativeValue122.w;
vec4 nativeValue123=vec4(dot(((r11).xywx).xyz,((r7).yzwy).xyz));r3.w=nativeValue123.w;
vec4 nativeValue124=fma(-((r3).wwww),(r11).xywx,(r7).yzwy);r10.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r6.y=nativeValue125.y;
vec4 nativeValue126=inversesqrt((r6).yyyy);r6.y=nativeValue126.y;
vec4 nativeValue127=((r6).yyyy)*((r10).xyzx);r10.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r10).xyzx).xyz,((r7).yzwy).xyz));r6.y=nativeValue128.y;
vec4 nativeValue129=(-((r6).xxzx))+(uintBitsToFloat(uvec4(0x3c23d70au,0x00000000u,0x3f800000u,0x00000000u)));r6.xz=nativeValue129.xz;
vec4 nativeValue130=((r6).zzzz)*((r6).yyyy);r6.y=nativeValue130.y;
vec4 nativeValue131=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r3.w=nativeValue131.w;
vec4 nativeValue132=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r3).wwww)));r3.w=nativeValue132.w;
vec4 nativeValue133=uintBitsToFloat(uvec4(lessThan((r6).yyyy,(r6).wwww))*0xffffffffu);r6.z=nativeValue133.z;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r6).zzzz)));r1.w=nativeValue134.w;
vec4 nativeValue135=mix((r6).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.y=nativeValue135.y;
vec4 nativeValue136=((r6).yyyy)*((r10).xxyz);r6.yzw=nativeValue136.yzw;
vec4 nativeValue137=mix((r13).xxyz,(r6).yyzw,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.yzw=nativeValue137.yzw;
vec4 nativeValue138=(-((r9).xyzx))+((C_cb12[7]).xyzx);r7.xyz=nativeValue138.xyz;
vec4 nativeValue139=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r7.w=nativeValue139.w;
vec4 nativeValue140=inversesqrt((r7).wwww);r7.w=nativeValue140.w;
vec4 nativeValue141=((r7).wwww)*((r7).xyzx);r7.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r7).xyzx,(r6).xxxx,(r3).xyzx);r7.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r6).yzwy,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue143.xyz;
vec4 nativeValue144=mix((r9).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r7.xyz=nativeValue144.xyz;
vec4 nativeValue145=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue145.w;
vec4 nativeValue146=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue146.xyz;
vec4 nativeValue147=mix((r6).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.xyz=nativeValue147.xyz;
vec4 nativeValue148=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue148.x;
vec4 nativeValue149=mix((r0).wwww,(r3).xxxx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r7.w=nativeValue149.w;
vec4 nativeValue150=((r7).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r3.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r3).xyzx));r3.xyz=nativeValue151.xyz;
vec4 nativeValue152=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.w=nativeValue152.w;
vec4 nativeValue153=-((r0).wwww);r3.w=nativeValue153.w;
vec4 nativeValue154=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue155.w;
vec4 nativeValue156=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=((r3).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r6.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r3).zxyz,-((r6).xyzx));r6.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzx,(r6).xyzx);r3.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r3).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r3).xyzx);r3.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r3).xyzx)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r3.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r3).xyzx)+(-((C_cb12[7]).xyzx));r3.xyz=nativeValue162.xyz;
vec4 nativeValue163=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue163.y;
vec4 nativeValue164=sqrt((r0).yyyy);r8.y=nativeValue164.y;
vec4 nativeValue165=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue165.x;
vec4 nativeValue166=(r0).zzzz;r1.w=nativeValue166.w;
uint nativeUavAddress167=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r1).xyzw;
vec4 nativeValue168=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue168.xyzw;
uint nativeUavAddress169=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r7).xyzw;
uint nativeUavAddress170=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress170<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress170]=(r8).xyzw;
uint nativeUavAddress171=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r4).xyzw;
uint nativeUavAddress172=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress172<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress172]=(r2).xyzw;
vec4 nativeValue173=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue173.y;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.zw=nativeValue174.zw;
uint nativeUavAddress175=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress175<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress175]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
