#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[175];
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
vec4 nativeValue15=sourceSat((r5).yyyy);r0.z=nativeValue15.z;
vec4 nativeValue16=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=((r0).zzzz)*((r0).zzzz);r7.x=nativeValue17.x;
vec4 nativeValue18=fma((r0).wwww,(r7).xxxx,(r0).zzzz);r0.w=nativeValue18.w;
vec4 nativeValue19=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue19.w;
vec4 nativeValue20=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.w=nativeValue20.w;
vec4 nativeValue21=sourceSat((r6).zzzz);r7.x=nativeValue21.x;
vec4 nativeValue22=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f199999u,0x3f199999u,0x3f199999u,0x3f199999u)),uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r7.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf733333u,0xbf733333u,0xbf733333u,0xbf733333u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat((r1).wwww);r7.y=nativeValue24.y;
vec4 nativeValue25=(-((r7).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue25.y;
vec4 nativeValue26=fma((r7).yyyy,uintBitsToFloat(uvec4(0xc1180000u,0xc1180000u,0xc1180000u,0xc1180000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r7.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)+((r3).wwww);r8.w=nativeValue27.w;
vec4 nativeValue28=((r0).wwww)*((C_cb0[173]).xyzx);r9.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r9).xyzx,(C_cb0[172]).xxxx,(r1).xyzx);r9.xyz=nativeValue29.xyz;
vec4 nativeValue30=sourceSat((C_cb0[174]).xxxx);r0.y=nativeValue30.y;
vec4 nativeValue31=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)*((r9).xxyz);r9.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r9).yzwy,(C_cb0[158]).xxxx,(r3).xyzx);r10.xyz=nativeValue33.xyz;
vec4 nativeValue34=sourceSat(((r7).yyyy)*((C_cb0[174]).xxxx));r0.y=nativeValue34.y;
vec4 nativeValue35=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).yyyy)*((r4).xxxx);r4.x=nativeValue36.x;
vec4 nativeValue37=((r4).xxxx)*((C_cb0[174]).xxxx);r0.y=nativeValue37.y;
vec4 nativeValue38=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue38.y;
vec4 nativeValue39=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue39.y;
vec4 nativeValue40=sqrt((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue41.w;
vec4 nativeValue42=((r1).xxyz)/((r0).wwww);r7.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r7).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3c23d70au,0x3c23d70au,0x3c23d70au)),(r3).xxyz);r7.yzw=nativeValue43.yzw;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue44.y;
vec4 nativeValue45=mix((r3).xxyz,(r7).yyzw,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r7.yzw=nativeValue45.yzw;
vec4 nativeValue46=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r0.y=nativeValue46.y;
vec4 nativeValue47=sqrt((r0).yyyy);r0.y=nativeValue47.y;
vec4 nativeValue48=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r11.xy=nativeValue48.xy;
vec4 nativeValue49=((r9).yyzw)/((r11).xxxx);r11.xzw=nativeValue49.xzw;
vec4 nativeValue50=fma((r11).xxzw,uintBitsToFloat(uvec4(0x3c23d70au,0x00000000u,0x3c23d70au,0x3c23d70au)),(r10).xxyz);r11.xzw=nativeValue50.xzw;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.w=nativeValue51.w;
vec4 nativeValue52=mix((r10).xxyz,(r11).xxzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r11.xzw=nativeValue52.xzw;
vec4 nativeValue53=((r7).zzzz)*((C_cb12[1]).xywx);r12.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb12[0]).xywx,(r7).yyyy,(r12).xyzx);r12.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb12[2]).xxyw,(r7).wwww,(r12).xxyz);r7.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r7).yyzw)+((C_cb12[3]).xxyw);r7.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r11).zzzz)*((C_cb12[1]).xywx);r12.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((C_cb12[0]).xywx,(r11).xxxx,(r12).xyzx);r12.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((C_cb12[2]).xxyw,(r11).wwww,(r12).xxyz);r11.xzw=nativeValue59.xzw;
vec4 nativeValue60=((r11).xxzw)+((C_cb12[3]).xxyw);r11.xzw=nativeValue60.xzw;
vec4 nativeValue61=((r7).yyzy)/((r7).wwww);r7.yz=nativeValue61.yz;
vec4 nativeValue62=fma((r7).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.yz=nativeValue62.yz;
vec4 nativeValue63=((r11).xxzx)/((r11).wwww);r11.xz=nativeValue63.xz;
vec4 nativeValue64=fma((r11).xxzx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r11.xz=nativeValue64.xz;
vec4 nativeValue65=((r7).yyzy)*((C_cb12[12]).xxyx);r7.yz=nativeValue65.yz;
vec4 nativeValue66=intBitsToFloat(sourceFtoi((r7).yzyy));r12.xy=nativeValue66.xy;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue67.zw;
vec4 nativeValue68=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r0.w=nativeValue68.w;
vec4 nativeValue69=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue69.w;
vec4 nativeValue70=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue70.w;
vec4 nativeValue71=((r11).xxzx)*((C_cb12[12]).xxyx);r7.yz=nativeValue71.yz;
vec4 nativeValue72=intBitsToFloat(sourceFtoi((r7).yzyy));r13.xy=nativeValue72.xy;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue73.zw;
vec4 nativeValue74=sourceLoad_t1(floatBitsToUint((r13).xyww)).yzwx;r3.w=nativeValue74.w;
vec4 nativeValue75=fma((r3).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r3.w=nativeValue75.w;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue76.w;
vec4 nativeValue77=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r12.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r12).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r12.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r12).xyzx).xyz,((r12).xyzx).xyz));r7.y=nativeValue79.y;
vec4 nativeValue80=inversesqrt((r7).yyyy);r7.y=nativeValue80.y;
vec4 nativeValue81=((r7).yyyy)*((r12).xyzx);r12.xyz=nativeValue81.xyz;
vec4 nativeValue82=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xyzw;r13.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r13).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r13.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r13).xyzx).xyz,((r13).xyzx).xyz));r7.y=nativeValue84.y;
vec4 nativeValue85=inversesqrt((r7).yyyy);r7.y=nativeValue85.y;
vec4 nativeValue86=((r7).yyyy)*((r13).xyzx);r13.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r0).wwww)+(-((r3).wwww));r7.y=nativeValue87.y;
vec4 nativeValue88=vec4(dot(((r12).xyzx).xyz,((r13).xyzx).xyz));r7.z=nativeValue88.z;
vec4 nativeValue89=(-((r7).xxzx))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r7.xz=nativeValue89.xz;
vec4 nativeValue90=(-((r7).wwww))+((r0).wwww);r0.w=nativeValue90.w;
vec4 nativeValue91=(-((r11).wwww))+((r3).wwww);r3.w=nativeValue91.w;
vec4 nativeValue92=((r0).wwww)*((r3).wwww);r0.w=nativeValue92.w;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue93.w;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan(abs((r7).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r7.y=nativeValue94.y;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r7).yyyy)));r0.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan((r7).zzzz,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r7.y=nativeValue96.y;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r7).yyyy)));r0.w=nativeValue97.w;
vec4 nativeValue98=((r1).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.x=nativeValue98.x;
vec4 nativeValue99=((r9).yyzw)/((r11).yyyy);r7.yzw=nativeValue99.yzw;
vec4 nativeValue100=vec4(dot(((r13).xyzx).xyz,((r7).yzwy).xyz));r10.w=nativeValue100.w;
vec4 nativeValue101=((r10).wwww)+((r10).wwww);r11.x=nativeValue101.x;
vec4 nativeValue102=fma(-((r11).xxxx),(r13).xyzx,(r7).yzwy);r11.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma(-((r10).wwww),(r13).xxyz,(r7).yyzw);r7.yzw=nativeValue103.yzw;
vec4 nativeValue104=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r10.w=nativeValue104.w;
vec4 nativeValue105=inversesqrt((r10).wwww);r10.w=nativeValue105.w;
vec4 nativeValue106=fma((r7).yyzw,(r10).wwww,-((r11).xxyz));r7.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((r7).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f333333u,0x3f333333u,0x3f333333u)),(r11).xxyz);r7.yzw=nativeValue107.yzw;
vec4 nativeValue108=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r10.w=nativeValue108.w;
vec4 nativeValue109=inversesqrt((r10).wwww);r10.w=nativeValue109.w;
vec4 nativeValue110=((r7).yyzw)*((r10).wwww);r7.yzw=nativeValue110.yzw;
vec4 nativeValue111=((r0).yyyy)*((r7).yyzw);r7.yzw=nativeValue111.yzw;
vec4 nativeValue112=((r7).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f19999au,0x3f19999au,0x3f19999au)));r12.yzw=nativeValue112.yzw;
vec4 nativeValue113=fma((r12).yyzw,(C_cb0[22]).xxxx,(r3).xxyz);r7.yzw=nativeValue113.yzw;
vec4 nativeValue114=mix((r10).xxyz,(r7).yyzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r7.yzw=nativeValue114.yzw;
vec4 nativeValue115=(r1).wwww;r9.x=nativeValue115.x;
vec4 nativeValue116=mix((r9).xyzw,(r12).xyzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r10.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue117.y;
vec4 nativeValue118=vec4(dot(((r13).xyzx).xyz,((r9).yzwy).xyz));r0.w=nativeValue118.w;
vec4 nativeValue119=fma(-((r0).wwww),(r13).xyzx,(r9).yzwy);r11.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r1.w=nativeValue120.w;
vec4 nativeValue121=inversesqrt((r1).wwww);r1.w=nativeValue121.w;
vec4 nativeValue122=((r1).wwww)*((r11).xyzx);r11.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot(((r11).xyzx).xyz,((r9).yzwy).xyz));r1.w=nativeValue123.w;
vec4 nativeValue124=((r7).xxxx)*((r1).wwww);r1.w=nativeValue124.w;
vec4 nativeValue125=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r0.w=nativeValue125.w;
vec4 nativeValue126=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.w=nativeValue126.w;
vec4 nativeValue127=uintBitsToFloat(uvec4(lessThan((r1).wwww,(r0).zzzz))*0xffffffffu);r0.z=nativeValue127.z;
vec4 nativeValue128=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).zzzz)));r0.y=nativeValue128.y;
vec4 nativeValue129=mix((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.z=nativeValue129.z;
vec4 nativeValue130=((r0).zzzz)*((r11).xyzx);r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=mix((r10).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=(-((r7).yyzw))+((C_cb12[7]).xxyz);r10.yzw=nativeValue132.yzw;
vec4 nativeValue133=vec4(dot(((r10).yzwy).xyz,((r10).yzwy).xyz));r0.z=nativeValue133.z;
vec4 nativeValue134=inversesqrt((r0).zzzz);r0.z=nativeValue134.z;
vec4 nativeValue135=((r0).zzzz)*((r10).yyzw);r10.yzw=nativeValue135.yzw;
vec4 nativeValue136=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue136.z;
vec4 nativeValue137=fma((r10).yyzw,(r0).zzzz,(r3).xxyz);r10.yzw=nativeValue137.yzw;
vec4 nativeValue138=fma((r9).xxyz,(C_cb0[22]).xxxx,(r10).yyzw);r10.yzw=nativeValue138.yzw;
vec4 nativeValue139=mix((r7).yzwy,(r10).yzwy,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r7.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue140.y;
vec4 nativeValue141=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r8.xyz=nativeValue141.xyz;
vec4 nativeValue142=mix((r9).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.xyz=nativeValue142.xyz;
vec4 nativeValue143=sourceMax((r10).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue143.y;
vec4 nativeValue144=mix((r10).xxxx,(r0).yyyy,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r1.w=nativeValue144.w;
vec4 nativeValue145=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue145.x;
uint nativeUavAddress146=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r1).xyzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue147.xyzw;
uint nativeUavAddress148=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r8).xyzw;
uint nativeUavAddress149=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r4).xyzw;
uint nativeUavAddress150=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r5).xyzw;
uint nativeUavAddress151=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r2).xyzw;
vec4 nativeValue152=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue152.y;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue153.w;
uint nativeUavAddress154=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
