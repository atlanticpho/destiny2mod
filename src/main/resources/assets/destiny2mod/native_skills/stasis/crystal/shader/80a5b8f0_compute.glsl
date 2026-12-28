#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[177];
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat((r5).xxxy);r0.zw=nativeValue15.zw;
vec4 nativeValue16=sourceSat((r6).zzzz);r7.x=nativeValue16.x;
vec4 nativeValue17=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f199999u,0x3f199999u,0x3f199999u,0x3f199999u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r7.x=nativeValue17.x;
vec4 nativeValue18=fma((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0xbf733333u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f400000u,0x3f800000u)));r0.zw=nativeValue18.zw;
vec4 nativeValue19=sourceSat((r1).wwww);r7.y=nativeValue19.y;
vec4 nativeValue20=(-((r7).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue20.y;
vec4 nativeValue21=fma((r7).yyyy,uintBitsToFloat(uvec4(0xc1180000u,0xc1180000u,0xc1180000u,0xc1180000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r7.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)+((r3).wwww);r8.w=nativeValue22.w;
vec4 nativeValue23=((r0).zzzz)*((C_cb0[175]).xyzx);r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r9).xyzx,(C_cb0[174]).xxxx,(r1).xyzx);r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=sourceSat((C_cb0[176]).xxxx);r0.y=nativeValue25.y;
vec4 nativeValue26=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)*((r9).xxyz);r9.yzw=nativeValue27.yzw;
vec4 nativeValue28=fma((r9).yzwy,(C_cb0[160]).xxxx,(r3).xyzx);r10.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceSat(((r7).yyyy)*((C_cb0[176]).xxxx));r0.y=nativeValue29.y;
vec4 nativeValue30=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((r4).xxxx);r4.x=nativeValue31.x;
vec4 nativeValue32=((r4).xxxx)*((C_cb0[176]).xxxx);r0.y=nativeValue32.y;
vec4 nativeValue33=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue33.y;
vec4 nativeValue34=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue34.y;
vec4 nativeValue35=sqrt((r0).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue36.z;
vec4 nativeValue37=((r1).xxyz)/((r0).zzzz);r7.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((r7).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3c23d70au,0x3c23d70au,0x3c23d70au)),(r3).xxyz);r7.yzw=nativeValue38.yzw;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue39.y;
vec4 nativeValue40=mix((r3).xxyz,(r7).yyzw,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r7.yzw=nativeValue40.yzw;
vec4 nativeValue41=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r0.y=nativeValue41.y;
vec4 nativeValue42=sqrt((r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r11.xy=nativeValue43.xy;
vec4 nativeValue44=((r9).yyzw)/((r11).xxxx);r11.xzw=nativeValue44.xzw;
vec4 nativeValue45=fma((r11).xxzw,uintBitsToFloat(uvec4(0x3c23d70au,0x00000000u,0x3c23d70au,0x3c23d70au)),(r10).xxyz);r11.xzw=nativeValue45.xzw;
vec4 nativeValue46=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue46.z;
vec4 nativeValue47=mix((r10).xxyz,(r11).xxzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r11.xzw=nativeValue47.xzw;
vec4 nativeValue48=((r7).zzzz)*((C_cb12[1]).xywx);r12.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((C_cb12[0]).xywx,(r7).yyyy,(r12).xyzx);r12.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb12[2]).xxyw,(r7).wwww,(r12).xxyz);r7.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r7).yyzw)+((C_cb12[3]).xxyw);r7.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r11).zzzz)*((C_cb12[1]).xywx);r12.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((C_cb12[0]).xywx,(r11).xxxx,(r12).xyzx);r12.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb12[2]).xxyw,(r11).wwww,(r12).xxyz);r11.xzw=nativeValue54.xzw;
vec4 nativeValue55=((r11).xxzw)+((C_cb12[3]).xxyw);r11.xzw=nativeValue55.xzw;
vec4 nativeValue56=((r7).yyzy)/((r7).wwww);r7.yz=nativeValue56.yz;
vec4 nativeValue57=fma((r7).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.yz=nativeValue57.yz;
vec4 nativeValue58=((r11).xxzx)/((r11).wwww);r11.xz=nativeValue58.xz;
vec4 nativeValue59=fma((r11).xxzx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r11.xz=nativeValue59.xz;
vec4 nativeValue60=((r7).yyzy)*((C_cb12[12]).xxyx);r7.yz=nativeValue60.yz;
vec4 nativeValue61=intBitsToFloat(sourceFtoi((r7).yzyy));r12.xy=nativeValue61.xy;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue62.zw;
vec4 nativeValue63=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzxw;r0.z=nativeValue63.z;
vec4 nativeValue64=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue64.z;
vec4 nativeValue65=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue65.z;
vec4 nativeValue66=((r11).xxzx)*((C_cb12[12]).xxyx);r7.yz=nativeValue66.yz;
vec4 nativeValue67=intBitsToFloat(sourceFtoi((r7).yzyy));r13.xy=nativeValue67.xy;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue68.zw;
vec4 nativeValue69=sourceLoad_t1(floatBitsToUint((r13).xyww)).yzwx;r3.w=nativeValue69.w;
vec4 nativeValue70=fma((r3).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r3.w=nativeValue70.w;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue71.w;
vec4 nativeValue72=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r12.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r12).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r12.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r12).xyzx).xyz,((r12).xyzx).xyz));r7.y=nativeValue74.y;
vec4 nativeValue75=inversesqrt((r7).yyyy);r7.y=nativeValue75.y;
vec4 nativeValue76=((r7).yyyy)*((r12).xyzx);r12.xyz=nativeValue76.xyz;
vec4 nativeValue77=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xyzw;r13.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r13).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r13.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r13).xyzx).xyz,((r13).xyzx).xyz));r7.y=nativeValue79.y;
vec4 nativeValue80=inversesqrt((r7).yyyy);r7.y=nativeValue80.y;
vec4 nativeValue81=((r7).yyyy)*((r13).xyzx);r13.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r0).zzzz)+(-((r3).wwww));r7.y=nativeValue82.y;
vec4 nativeValue83=vec4(dot(((r12).xyzx).xyz,((r13).xyzx).xyz));r7.z=nativeValue83.z;
vec4 nativeValue84=(-((r7).xxzx))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r7.xz=nativeValue84.xz;
vec4 nativeValue85=(-((r7).wwww))+((r0).zzzz);r0.z=nativeValue85.z;
vec4 nativeValue86=(-((r11).wwww))+((r3).wwww);r3.w=nativeValue86.w;
vec4 nativeValue87=((r0).zzzz)*((r3).wwww);r0.z=nativeValue87.z;
vec4 nativeValue88=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue88.z;
vec4 nativeValue89=uintBitsToFloat(uvec4(lessThan(abs((r7).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r7.y=nativeValue89.y;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r7).yyyy)));r0.z=nativeValue90.z;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan((r7).zzzz,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r7.y=nativeValue91.y;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r7).yyyy)));r0.z=nativeValue92.z;
vec4 nativeValue93=((r1).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.x=nativeValue93.x;
vec4 nativeValue94=((r9).yyzw)/((r11).yyyy);r7.yzw=nativeValue94.yzw;
vec4 nativeValue95=vec4(dot(((r13).xyzx).xyz,((r7).yzwy).xyz));r10.w=nativeValue95.w;
vec4 nativeValue96=((r10).wwww)+((r10).wwww);r11.x=nativeValue96.x;
vec4 nativeValue97=fma(-((r11).xxxx),(r13).xyzx,(r7).yzwy);r11.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma(-((r10).wwww),(r13).xxyz,(r7).yyzw);r7.yzw=nativeValue98.yzw;
vec4 nativeValue99=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r10.w=nativeValue99.w;
vec4 nativeValue100=inversesqrt((r10).wwww);r10.w=nativeValue100.w;
vec4 nativeValue101=fma((r7).yyzw,(r10).wwww,-((r11).xxyz));r7.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r7).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f333333u,0x3f333333u,0x3f333333u)),(r11).xxyz);r7.yzw=nativeValue102.yzw;
vec4 nativeValue103=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r10.w=nativeValue103.w;
vec4 nativeValue104=inversesqrt((r10).wwww);r10.w=nativeValue104.w;
vec4 nativeValue105=((r7).yyzw)*((r10).wwww);r7.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r0).yyyy)*((r7).yyzw);r7.yzw=nativeValue106.yzw;
vec4 nativeValue107=((r7).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f19999au,0x3f19999au,0x3f19999au)));r12.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r12).yyzw,(C_cb0[22]).xxxx,(r3).xxyz);r7.yzw=nativeValue108.yzw;
vec4 nativeValue109=mix((r10).xxyz,(r7).yyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r7.yzw=nativeValue109.yzw;
vec4 nativeValue110=(r1).wwww;r9.x=nativeValue110.x;
vec4 nativeValue111=mix((r9).xyzw,(r12).xyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r10.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue112.y;
vec4 nativeValue113=vec4(dot(((r13).xyzx).xyz,((r9).yzwy).xyz));r0.z=nativeValue113.z;
vec4 nativeValue114=fma(-((r0).zzzz),(r13).xyzx,(r9).yzwy);r11.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r1.w=nativeValue115.w;
vec4 nativeValue116=inversesqrt((r1).wwww);r1.w=nativeValue116.w;
vec4 nativeValue117=((r1).wwww)*((r11).xyzx);r11.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r11).xyzx).xyz,((r9).yzwy).xyz));r1.w=nativeValue118.w;
vec4 nativeValue119=((r7).xxxx)*((r1).wwww);r1.w=nativeValue119.w;
vec4 nativeValue120=uintBitsToFloat(uvec4(lessThan(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r0.z=nativeValue120.z;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue121.z;
vec4 nativeValue122=uintBitsToFloat(uvec4(lessThan((r1).wwww,(r0).wwww))*0xffffffffu);r0.w=nativeValue122.w;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.y=nativeValue123.y;
vec4 nativeValue124=mix((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.w=nativeValue124.w;
vec4 nativeValue125=((r0).wwww)*((r11).xyzx);r9.xyz=nativeValue125.xyz;
vec4 nativeValue126=mix((r10).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=(-((r7).yyzw))+((C_cb12[7]).xxyz);r10.yzw=nativeValue127.yzw;
vec4 nativeValue128=vec4(dot(((r10).yzwy).xyz,((r10).yzwy).xyz));r0.w=nativeValue128.w;
vec4 nativeValue129=inversesqrt((r0).wwww);r0.w=nativeValue129.w;
vec4 nativeValue130=((r0).wwww)*((r10).yyzw);r10.yzw=nativeValue130.yzw;
vec4 nativeValue131=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue131.w;
vec4 nativeValue132=fma((r10).yyzw,(r0).wwww,(r3).xxyz);r10.yzw=nativeValue132.yzw;
vec4 nativeValue133=fma((r9).xxyz,(C_cb0[22]).xxxx,(r10).yyzw);r10.yzw=nativeValue133.yzw;
vec4 nativeValue134=mix((r7).yzwy,(r10).yzwy,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r7.xyz=nativeValue134.xyz;
vec4 nativeValue135=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue135.y;
vec4 nativeValue136=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=mix((r9).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.xyz=nativeValue137.xyz;
vec4 nativeValue138=sourceMax((r10).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue138.y;
vec4 nativeValue139=mix((r10).xxxx,(r0).yyyy,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r1.w=nativeValue139.w;
vec4 nativeValue140=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue140.x;
uint nativeUavAddress141=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r1).xyzw;
vec4 nativeValue142=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue142.xyzw;
uint nativeUavAddress143=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress143<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress143]=(r8).xyzw;
uint nativeUavAddress144=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r4).xyzw;
uint nativeUavAddress145=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r5).xyzw;
uint nativeUavAddress146=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r2).xyzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue147.y;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue148.w;
uint nativeUavAddress149=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
