#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[172];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue12.yz;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r0).zzzz)).xyzw;r7.xy=nativeValue14.xy;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue17.z;
vec4 nativeValue18=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue18.yz;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue19.y;
vec4 nativeValue20=((C_cb0[22]).xxxx)/((r5).xxxx);r0.z=nativeValue20.z;
vec4 nativeValue21=sourceSat((r2).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f29aa3fu,0x4205e5e0u,0x00000000u,0x41ee9680u)),uintBitsToFloat(uvec4(0xbe8934f0u,0xc26f5a00u,0x00000000u,0xc01d7382u)));r8.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=((r0).wwww)*((r0).wwww);r4.w=nativeValue23.w;
vec4 nativeValue24=fma((r8).xyxx,(r4).wwww,(r8).zwzz);r8.xy=nativeValue24.xy;
vec4 nativeValue25=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f5b4e87u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue26.xyw;
vec4 nativeValue27=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue29.xyz;
vec4 nativeValue30=fract((r9).xyzx);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue31.xy;
vec4 nativeValue32=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue32.xy;
vec4 nativeValue33=((r8).yyyy)+((r8).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue34.w;
vec4 nativeValue35=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue35.w;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0xbd23d70au,0xbd23d70au,0xbd23d70au,0xbd23d70au)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r0.w=nativeValue36.w;
vec4 nativeValue37=sourceSat((r6).wwww);r4.w=nativeValue37.w;
vec4 nativeValue38=fma((r4).wwww,uintBitsToFloat(uvec4(0x3dccccceu,0x3dccccceu,0x3dccccceu,0x3dccccceu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r4.w=nativeValue38.w;
vec4 nativeValue39=sourceSat((r3).xxxx);r8.x=nativeValue39.x;
vec4 nativeValue40=fma((r8).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbe400000u,0xc00c0000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fb00000u,0x3f800000u,0x40400000u)));r8.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r8).xxxx)*((r8).xxxx);r8.x=nativeValue41.x;
vec4 nativeValue42=((r8).xxxx)*((r8).wwww);r8.w=nativeValue42.w;
vec4 nativeValue43=sourceSat(fma((r8).yyyy,(r8).xxxx,(r8).zzzz));r8.x=nativeValue43.x;
vec4 nativeValue44=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r8.x=nativeValue44.x;
vec4 nativeValue45=((r4).wwww)*((r8).xxxx);r4.w=nativeValue45.w;
vec4 nativeValue46=sourceMin((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue46.x;
vec4 nativeValue47=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.x=nativeValue47.x;
vec4 nativeValue48=sourceSat((r1).wwww);r8.y=nativeValue48.y;
vec4 nativeValue49=((r8).yyyy)*((C_cb0[171]).xxxx);r8.y=nativeValue49.y;
vec4 nativeValue50=((r0).zzzz)+((r3).xxxx);r3.x=nativeValue50.x;
vec4 nativeValue51=fma((C_cb0[170]).xyzx,(C_cb0[169]).xxxx,(r1).xyzx);r9.xyz=nativeValue51.xyz;
vec4 nativeValue52=sourceSat((C_cb0[171]).xxxx);r0.z=nativeValue52.z;
vec4 nativeValue53=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue53.z;
vec4 nativeValue54=((r0).zzzz)*((r9).xxyz);r9.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r9).yzwy,(C_cb0[157]).xxxx,(r4).xyzx);r10.xyz=nativeValue55.xyz;
vec4 nativeValue56=sourceSat(((r8).yyyy)*(uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u))));r0.z=nativeValue56.z;
vec4 nativeValue57=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).zzzz)*((r3).yyyy);r3.y=nativeValue58.y;
vec4 nativeValue59=((r3).yyyy)*((C_cb0[171]).xxxx);r0.z=nativeValue59.z;
vec4 nativeValue60=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue60.z;
vec4 nativeValue61=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue61.z;
vec4 nativeValue62=sqrt((r0).zzzz);r0.z=nativeValue62.z;
vec4 nativeValue63=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.y=nativeValue63.y;
vec4 nativeValue64=((r1).xxyz)/((r8).yyyy);r8.yzw=nativeValue64.yzw;
vec4 nativeValue65=fma((r8).yyzw,(r0).wwww,(r4).xxyz);r8.yzw=nativeValue65.yzw;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).zzzz))*0xffffffffu);r0.z=nativeValue66.z;
vec4 nativeValue67=mix((r4).xxyz,(r8).yyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r8.yzw=nativeValue67.yzw;
vec4 nativeValue68=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r0.z=nativeValue68.z;
vec4 nativeValue69=sqrt((r0).zzzz);r0.z=nativeValue69.z;
vec4 nativeValue70=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r11.xy=nativeValue70.xy;
vec4 nativeValue71=((r9).yyzw)/((r11).xxxx);r11.xzw=nativeValue71.xzw;
vec4 nativeValue72=fma((r11).xxzw,(r0).wwww,(r10).xxyz);r11.xzw=nativeValue72.xzw;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).zzzz))*0xffffffffu);r0.w=nativeValue73.w;
vec4 nativeValue74=mix((r10).xxyz,(r11).xxzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r11.xzw=nativeValue74.xzw;
vec4 nativeValue75=((r8).zzzz)*((C_cb12[1]).xywx);r12.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb12[0]).xywx,(r8).yyyy,(r12).xyzx);r12.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb12[2]).xxyw,(r8).wwww,(r12).xxyz);r8.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r8).yyzw)+((C_cb12[3]).xxyw);r8.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r11).zzzz)*((C_cb12[1]).xywx);r12.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb12[0]).xywx,(r11).xxxx,(r12).xyzx);r12.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb12[2]).xxyw,(r11).wwww,(r12).xxyz);r11.xzw=nativeValue81.xzw;
vec4 nativeValue82=((r11).xxzw)+((C_cb12[3]).xxyw);r11.xzw=nativeValue82.xzw;
vec4 nativeValue83=((r8).yyzy)/((r8).wwww);r8.yz=nativeValue83.yz;
vec4 nativeValue84=fma((r8).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.yz=nativeValue84.yz;
vec4 nativeValue85=((r11).xxzx)/((r11).wwww);r11.xz=nativeValue85.xz;
vec4 nativeValue86=fma((r11).xxzx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r11.xz=nativeValue86.xz;
vec4 nativeValue87=((r8).yyzy)*((C_cb12[12]).xxyx);r8.yz=nativeValue87.yz;
vec4 nativeValue88=intBitsToFloat(sourceFtoi((r8).yzyy));r12.xy=nativeValue88.xy;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue89.zw;
vec4 nativeValue90=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r0.w=nativeValue90.w;
vec4 nativeValue91=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue91.w;
vec4 nativeValue92=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue92.w;
vec4 nativeValue93=((r11).xxzx)*((C_cb12[12]).xxyx);r8.yz=nativeValue93.yz;
vec4 nativeValue94=intBitsToFloat(sourceFtoi((r8).yzyy));r13.xy=nativeValue94.xy;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue95.zw;
vec4 nativeValue96=sourceLoad_t1(floatBitsToUint((r13).xyww)).yxzw;r8.y=nativeValue96.y;
vec4 nativeValue97=fma((r8).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r8.y=nativeValue97.y;
vec4 nativeValue98=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r8).yyyy);r8.y=nativeValue98.y;
vec4 nativeValue99=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r12.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r12).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r12.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r12).xyzx).xyz,((r12).xyzx).xyz));r8.z=nativeValue101.z;
vec4 nativeValue102=inversesqrt((r8).zzzz);r8.z=nativeValue102.z;
vec4 nativeValue103=((r8).zzzz)*((r12).xyzx);r12.xyz=nativeValue103.xyz;
vec4 nativeValue104=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xyzw;r13.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r13).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r13.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((r13).xyzx).xyz,((r13).xyzx).xyz));r8.z=nativeValue106.z;
vec4 nativeValue107=inversesqrt((r8).zzzz);r8.z=nativeValue107.z;
vec4 nativeValue108=((r8).zzzz)*((r13).xyzx);r13.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r0).wwww)+(-((r8).yyyy));r8.z=nativeValue109.z;
vec4 nativeValue110=vec4(dot(((r12).xyzx).xyz,((r13).xyzx).xyz));r10.w=nativeValue110.w;
vec4 nativeValue111=(-((r10).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r10.w=nativeValue111.w;
vec4 nativeValue112=(-((r8).wwww))+((r0).wwww);r0.w=nativeValue112.w;
vec4 nativeValue113=(-((r11).wwww))+((r8).yyyy);r8.y=nativeValue113.y;
vec4 nativeValue114=((r0).wwww)*((r8).yyyy);r0.w=nativeValue114.w;
vec4 nativeValue115=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat(uvec4(lessThan(abs((r8).zzzz),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r8.z=nativeValue116.z;
vec4 nativeValue117=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r8).zzzz)));r0.w=nativeValue117.w;
vec4 nativeValue118=uintBitsToFloat(uvec4(lessThan((r10).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r8.z=nativeValue118.z;
vec4 nativeValue119=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r8).zzzz)));r0.w=nativeValue119.w;
vec4 nativeValue120=((r1).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.x=nativeValue120.x;
vec4 nativeValue121=((r9).yzwy)/((r11).yyyy);r11.xyz=nativeValue121.xyz;
vec4 nativeValue122=vec4(dot(((r13).xyzx).xyz,((r11).xyzx).xyz));r8.z=nativeValue122.z;
vec4 nativeValue123=((r8).zzzz)+((r8).zzzz);r8.w=nativeValue123.w;
vec4 nativeValue124=fma(-((r8).wwww),(r13).xyzx,(r11).xyzx);r14.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma(-((r8).zzzz),(r13).xyzx,(r11).xyzx);r11.xyz=nativeValue125.xyz;
vec4 nativeValue126=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r8.z=nativeValue126.z;
vec4 nativeValue127=inversesqrt((r8).zzzz);r8.z=nativeValue127.z;
vec4 nativeValue128=fma((r11).xyzx,(r8).zzzz,-((r14).xyzx));r11.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r8).xxxx,(r11).xxyz,(r14).xxyz);r8.xzw=nativeValue129.xzw;
vec4 nativeValue130=vec4(dot(((r8).xzwx).xyz,((r8).xzwx).xyz));r10.w=nativeValue130.w;
vec4 nativeValue131=inversesqrt((r10).wwww);r10.w=nativeValue131.w;
vec4 nativeValue132=((r8).xxzw)*((r10).wwww);r8.xzw=nativeValue132.xzw;
vec4 nativeValue133=((r0).zzzz)*((r8).xxzw);r8.xzw=nativeValue133.xzw;
vec4 nativeValue134=((r4).wwww)*((r8).xxzw);r12.yzw=nativeValue134.yzw;
vec4 nativeValue135=fma((r12).yyzw,(C_cb0[22]).xxxx,(r4).xxyz);r8.xzw=nativeValue135.xzw;
vec4 nativeValue136=mix((r10).xxyz,(r8).xxzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r8.xzw=nativeValue136.xzw;
vec4 nativeValue137=(r1).wwww;r9.x=nativeValue137.x;
vec4 nativeValue138=mix((r9).xyzw,(r12).xyzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r9.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=uintBitsToFloat(uvec4(lessThan(abs((r8).yyyy),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu))))*0xffffffffu);r0.w=nativeValue139.w;
vec4 nativeValue140=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u))))*0xffffffffu);r0.z=nativeValue140.z;
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue141.z;
vec4 nativeValue142=mix((r8).xzwx,(r4).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r4.xyz=nativeValue142.xyz;
vec4 nativeValue143=mix((r9).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r1.xyz=nativeValue143.xyz;
vec4 nativeValue144=sourceMax((r9).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue144.w;
vec4 nativeValue145=mix((r9).xxxx,(r0).wwww,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r1.w=nativeValue145.w;
vec4 nativeValue146=((r4).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r8.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r8).xyzx));r8.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue148.z;
vec4 nativeValue149=-((r0).zzzz);r8.w=nativeValue149.w;
vec4 nativeValue150=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r9.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue151.w;
vec4 nativeValue152=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r8).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r9.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r8).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r8).xyzx);r8.xyz=nativeValue156.xyz;
vec4 nativeValue157=((r8).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue159.y;
vec4 nativeValue160=sqrt((r0).yyyy);r4.w=nativeValue160.w;
vec4 nativeValue161=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue161.x;
uint nativeUavAddress162=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r1).xyzw;
vec4 nativeValue163=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue163.xyzw;
uint nativeUavAddress164=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r4).xyzw;
uint nativeUavAddress165=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r3).xyzw;
uint nativeUavAddress166=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress166<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress166]=(r5).xyzw;
uint nativeUavAddress167=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r2).xyzw;
vec4 nativeValue168=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue168.yz;
uint nativeUavAddress169=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r6).xyzw;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.zw=nativeValue170.zw;
uint nativeUavAddress171=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r7).xyzw;
}
return;
}

void main(){d2SourceCompute();}
