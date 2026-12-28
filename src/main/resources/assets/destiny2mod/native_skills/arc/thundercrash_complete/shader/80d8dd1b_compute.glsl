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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue12.yz;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r0).zzzz)).xyzw;r7.x=nativeValue14.x;
vec4 nativeValue15=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat((r2).yyyy);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f29aa3fu,0x4205e5e0u,0x00000000u,0x41ee9680u)),uintBitsToFloat(uvec4(0xbe8934f0u,0xc26f5a00u,0x00000000u,0xc01d7382u)));r8.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue18.w;
vec4 nativeValue19=fma((r8).xyxx,(r0).wwww,(r8).zwzz);r8.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3f5b4e87u,0x3f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r9).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r9.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r9).ywwy)+((r9).xywx);r9.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r9).xyzx);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r8).xxxy)*((r9).xxxy);r0.zw=nativeValue26.zw;
vec4 nativeValue27=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue27.zw;
vec4 nativeValue28=((r0).wwww)+((r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((r9).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3d75c290u,0x3d75c290u,0x3d75c290u,0x3d75c290u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.z=nativeValue31.z;
vec4 nativeValue32=sourceSat((r6).zzzz);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat((r3).wwww);r8.x=nativeValue34.x;
vec4 nativeValue35=fma((r8).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbe400000u,0xc00c0000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fb00000u,0x3f800000u,0x40400000u)));r8.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r8).xxxx)*((r8).xxxx);r8.x=nativeValue36.x;
vec4 nativeValue37=((r8).xxxx)*((r8).wwww);r8.w=nativeValue37.w;
vec4 nativeValue38=sourceSat(fma((r8).yyyy,(r8).xxxx,(r8).zzzz));r8.x=nativeValue38.x;
vec4 nativeValue39=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r8.x=nativeValue39.x;
vec4 nativeValue40=((r0).wwww)*((r8).xxxx);r0.w=nativeValue40.w;
vec4 nativeValue41=sourceMin((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue41.x;
vec4 nativeValue42=fma((r8).xxxx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),uintBitsToFloat(uvec4(0xbeaaaa9fu,0xbeaaaa9fu,0xbeaaaa9fu,0xbeaaaa9fu))));r8.y=nativeValue43.y;
vec4 nativeValue44=fma((r8).yyyy,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r8.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)+((r3).wwww);r9.w=nativeValue45.w;
vec4 nativeValue46=fma((C_cb0[155]).xyzx,(C_cb0[154]).xxxx,(r1).xyzx);r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=sourceSat((C_cb0[156]).xxxx);r0.y=nativeValue47.y;
vec4 nativeValue48=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)*((r10).xxyz);r10.yzw=nativeValue49.yzw;
vec4 nativeValue50=fma((r10).yzwy,(C_cb0[142]).xxxx,(r3).xyzx);r11.xyz=nativeValue50.xyz;
vec4 nativeValue51=sourceSat(((r8).yyyy)*((C_cb0[156]).xxxx));r0.y=nativeValue51.y;
vec4 nativeValue52=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue52.y;
vec4 nativeValue53=((r0).yyyy)*((r4).xxxx);r4.x=nativeValue53.x;
vec4 nativeValue54=((r4).xxxx)*((C_cb0[156]).xxxx);r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue55.y;
vec4 nativeValue56=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue56.y;
vec4 nativeValue57=sqrt((r0).yyyy);r0.y=nativeValue57.y;
vec4 nativeValue58=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue58.w;
vec4 nativeValue59=((r1).xxyz)/((r3).wwww);r8.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r8).yyzw,(r0).zzzz,(r3).xxyz);r8.yzw=nativeValue60.yzw;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue61.y;
vec4 nativeValue62=mix((r3).xxyz,(r8).yyzw,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r8.yzw=nativeValue62.yzw;
vec4 nativeValue63=vec4(dot(((r10).yzwy).xyz,((r10).yzwy).xyz));r0.y=nativeValue63.y;
vec4 nativeValue64=sqrt((r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r12.xy=nativeValue65.xy;
vec4 nativeValue66=((r10).yyzw)/((r12).xxxx);r12.xzw=nativeValue66.xzw;
vec4 nativeValue67=fma((r12).xxzw,(r0).zzzz,(r11).xxyz);r12.xzw=nativeValue67.xzw;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue68.z;
vec4 nativeValue69=mix((r11).xxyz,(r12).xxzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r12.xzw=nativeValue69.xzw;
vec4 nativeValue70=((r8).zzzz)*((C_cb12[1]).xywx);r13.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((C_cb12[0]).xywx,(r8).yyyy,(r13).xyzx);r13.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((C_cb12[2]).xxyw,(r8).wwww,(r13).xxyz);r8.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r8).yyzw)+((C_cb12[3]).xxyw);r8.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r12).zzzz)*((C_cb12[1]).xywx);r13.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb12[0]).xywx,(r12).xxxx,(r13).xyzx);r13.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb12[2]).xxyw,(r12).wwww,(r13).xxyz);r12.xzw=nativeValue76.xzw;
vec4 nativeValue77=((r12).xxzw)+((C_cb12[3]).xxyw);r12.xzw=nativeValue77.xzw;
vec4 nativeValue78=((r8).yyzy)/((r8).wwww);r8.yz=nativeValue78.yz;
vec4 nativeValue79=fma((r8).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.yz=nativeValue79.yz;
vec4 nativeValue80=((r12).xxzx)/((r12).wwww);r12.xz=nativeValue80.xz;
vec4 nativeValue81=fma((r12).xxzx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r12.xz=nativeValue81.xz;
vec4 nativeValue82=((r8).yyzy)*((C_cb12[12]).xxyx);r8.yz=nativeValue82.yz;
vec4 nativeValue83=intBitsToFloat(sourceFtoi((r8).yzyy));r13.xy=nativeValue83.xy;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.zw=nativeValue84.zw;
vec4 nativeValue85=sourceLoad_t1(floatBitsToUint((r13).xyww)).yzxw;r0.z=nativeValue85.z;
vec4 nativeValue86=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue86.z;
vec4 nativeValue87=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue87.z;
vec4 nativeValue88=((r12).xxzx)*((C_cb12[12]).xxyx);r8.yz=nativeValue88.yz;
vec4 nativeValue89=intBitsToFloat(sourceFtoi((r8).yzyy));r14.xy=nativeValue89.xy;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r14.zw=nativeValue90.zw;
vec4 nativeValue91=sourceLoad_t1(floatBitsToUint((r14).xyww)).yzwx;r3.w=nativeValue91.w;
vec4 nativeValue92=fma((r3).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r3.w=nativeValue92.w;
vec4 nativeValue93=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue93.w;
vec4 nativeValue94=sourceLoad_t0(floatBitsToUint((r13).xyzw)).xyzw;r13.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r13).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r13.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((r13).xyzx).xyz,((r13).xyzx).xyz));r8.y=nativeValue96.y;
vec4 nativeValue97=inversesqrt((r8).yyyy);r8.y=nativeValue97.y;
vec4 nativeValue98=((r8).yyyy)*((r13).xyzx);r13.xyz=nativeValue98.xyz;
vec4 nativeValue99=sourceLoad_t0(floatBitsToUint((r14).xyzw)).xyzw;r14.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r14).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r14.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r14).xyzx).xyz,((r14).xyzx).xyz));r8.y=nativeValue101.y;
vec4 nativeValue102=inversesqrt((r8).yyyy);r8.y=nativeValue102.y;
vec4 nativeValue103=((r8).yyyy)*((r14).xyzx);r14.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r0).zzzz)+(-((r3).wwww));r8.y=nativeValue104.y;
vec4 nativeValue105=vec4(dot(((r13).xyzx).xyz,((r14).xyzx).xyz));r8.z=nativeValue105.z;
vec4 nativeValue106=(-((r8).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.z=nativeValue106.z;
vec4 nativeValue107=(-((r8).wwww))+((r0).zzzz);r0.z=nativeValue107.z;
vec4 nativeValue108=(-((r12).wwww))+((r3).wwww);r3.w=nativeValue108.w;
vec4 nativeValue109=((r0).zzzz)*((r3).wwww);r0.z=nativeValue109.z;
vec4 nativeValue110=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue110.z;
vec4 nativeValue111=uintBitsToFloat(uvec4(lessThan(abs((r8).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r8.y=nativeValue111.y;
vec4 nativeValue112=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r8).yyyy)));r0.z=nativeValue112.z;
vec4 nativeValue113=uintBitsToFloat(uvec4(lessThan((r8).zzzz,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r8.y=nativeValue113.y;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r8).yyyy)));r0.z=nativeValue114.z;
vec4 nativeValue115=((r1).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r13.x=nativeValue115.x;
vec4 nativeValue116=((r10).yyzw)/((r12).yyyy);r8.yzw=nativeValue116.yzw;
vec4 nativeValue117=vec4(dot(((r14).xyzx).xyz,((r8).yzwy).xyz));r11.w=nativeValue117.w;
vec4 nativeValue118=((r11).wwww)+((r11).wwww);r12.x=nativeValue118.x;
vec4 nativeValue119=fma(-((r12).xxxx),(r14).xyzx,(r8).yzwy);r12.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma(-((r11).wwww),(r14).xxyz,(r8).yyzw);r8.yzw=nativeValue120.yzw;
vec4 nativeValue121=vec4(dot(((r8).yzwy).xyz,((r8).yzwy).xyz));r11.w=nativeValue121.w;
vec4 nativeValue122=inversesqrt((r11).wwww);r11.w=nativeValue122.w;
vec4 nativeValue123=fma((r8).yyzw,(r11).wwww,-((r12).xxyz));r8.yzw=nativeValue123.yzw;
vec4 nativeValue124=fma((r8).xxxx,(r8).yzwy,(r12).xyzx);r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r8.w=nativeValue125.w;
vec4 nativeValue126=inversesqrt((r8).wwww);r8.w=nativeValue126.w;
vec4 nativeValue127=((r8).wwww)*((r8).xyzx);r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r0).yyyy)*((r8).xyzx);r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=((r0).wwww)*((r8).xxyz);r13.yzw=nativeValue129.yzw;
vec4 nativeValue130=fma((r13).yzwy,(C_cb0[22]).xxxx,(r3).xyzx);r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=mix((r11).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=(r1).wwww;r10.x=nativeValue132.x;
vec4 nativeValue133=mix((r10).xyzw,(r13).xyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r10.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu))))*0xffffffffu);r0.z=nativeValue134.z;
vec4 nativeValue135=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu))))*0xffffffffu);r0.y=nativeValue135.y;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue136.y;
vec4 nativeValue137=mix((r8).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=mix((r10).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.xyz=nativeValue138.xyz;
vec4 nativeValue139=sourceMax((r10).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue139.z;
vec4 nativeValue140=mix((r10).xxxx,(r0).zzzz,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.w=nativeValue140.w;
vec4 nativeValue141=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue141.x;
uint nativeUavAddress142=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress142<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress142]=(r1).xyzw;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue143.xyzw;
uint nativeUavAddress144=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r9).xyzw;
uint nativeUavAddress145=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r4).xyzw;
uint nativeUavAddress146=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r5).xyzw;
uint nativeUavAddress147=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress147<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress147]=(r2).xyzw;
vec4 nativeValue148=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue148.yz;
uint nativeUavAddress149=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r6).xyzw;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.yzw=nativeValue150.yzw;
uint nativeUavAddress151=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r7).xyzw;
}
return;
}

void main(){d2SourceCompute();}
