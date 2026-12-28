#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[156];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14,r15,r16;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000000u)))));r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r6).xxxx)).xyzw;r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r6).yyyy)).xyzw;r8.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r6).zzzz)).xyzw;r6.x=nativeValue16.x;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat((r2).yyyy);r0.w=nativeValue18.w;
vec4 nativeValue19=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f29aa3fu,0x4205e5e0u,0x00000000u,0x41ee9680u)),uintBitsToFloat(uvec4(0xbe8934f0u,0xc26f5a00u,0x00000000u,0xc01d7382u)));r9.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r0).wwww)*((r0).wwww);r10.x=nativeValue20.x;
vec4 nativeValue21=fma((r9).xyxx,(r10).xxxx,(r9).zwzz);r9.xy=nativeValue21.xy;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f5b4e87u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r10.xyw=nativeValue23.xyw;
vec4 nativeValue24=((r10).ywwy)+((r10).xywx);r10.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r10).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r10.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r10.xyz=nativeValue26.xyz;
vec4 nativeValue27=fract((r10).xyzx);r10.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r9).xyxx)*((r10).xyxx);r9.xy=nativeValue28.xy;
vec4 nativeValue29=((r9).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue29.xy;
vec4 nativeValue30=((r9).yyyy)+((r9).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(fma((r10).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x3d75c290u,0x3d75c290u,0x3d75c290u,0x3d75c290u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat((r8).zzzz);r9.x=nativeValue34.x;
vec4 nativeValue35=((r9).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.x=nativeValue35.x;
vec4 nativeValue36=sourceSat((r3).wwww);r9.y=nativeValue36.y;
vec4 nativeValue37=fma((r9).yyyy,uintBitsToFloat(uvec4(0xbe400000u,0xc00c0000u,0xc0000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fb00000u,0x3f800000u,0x40400000u,0x00000000u)));r10.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r9).yyyy)*((r9).yyyy);r9.y=nativeValue38.y;
vec4 nativeValue39=((r9).yyyy)*((r10).zzzz);r9.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(fma((r10).xxxx,(r9).yyyy,(r10).yyyy));r9.y=nativeValue40.y;
vec4 nativeValue41=fma((r9).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r9.y=nativeValue41.y;
vec4 nativeValue42=((r9).yyyy)*((r9).xxxx);r9.x=nativeValue42.x;
vec4 nativeValue43=sourceMin((r9).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.y=nativeValue43.y;
vec4 nativeValue44=fma((r9).yyyy,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r9.y=nativeValue44.y;
vec4 nativeValue45=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),uintBitsToFloat(uvec4(0xbeaaaa9fu,0xbeaaaa9fu,0xbeaaaa9fu,0xbeaaaa9fu))));r9.z=nativeValue45.z;
vec4 nativeValue46=fma((r9).zzzz,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r9.z=nativeValue46.z;
vec4 nativeValue47=((r0).yyyy)+((r3).wwww);r10.w=nativeValue47.w;
vec4 nativeValue48=fma((C_cb0[154]).xyzx,(C_cb0[153]).xxxx,(r1).xyzx);r11.xyz=nativeValue48.xyz;
vec4 nativeValue49=sourceSat((C_cb0[155]).xxxx);r0.y=nativeValue49.y;
vec4 nativeValue50=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue50.y;
vec4 nativeValue51=((r0).yyyy)*((r11).xxyz);r11.yzw=nativeValue51.yzw;
vec4 nativeValue52=fma((r11).yzwy,(C_cb0[141]).xxxx,(r3).xyzx);r12.xyz=nativeValue52.xyz;
vec4 nativeValue53=sourceSat(((r9).zzzz)*((C_cb0[155]).xxxx));r0.y=nativeValue53.y;
vec4 nativeValue54=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*((r4).xxxx);r4.x=nativeValue55.x;
vec4 nativeValue56=((r4).xxxx)*((C_cb0[155]).xxxx);r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue57.y;
vec4 nativeValue58=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue58.y;
vec4 nativeValue59=sqrt((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue60.w;
vec4 nativeValue61=((r1).xyzx)/((r3).wwww);r13.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r13).xyzx,(r0).wwww,(r3).xyzx);r13.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue63.y;
vec4 nativeValue64=mix((r3).xyzx,(r13).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r13.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot(((r11).yzwy).xyz,((r11).yzwy).xyz));r0.y=nativeValue65.y;
vec4 nativeValue66=sqrt((r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=((r0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3727c5acu,0x38d1b717u)));r9.zw=nativeValue67.zw;
vec4 nativeValue68=((r11).yzwy)/((r9).zzzz);r14.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r14).xyzx,(r0).wwww,(r12).xyzx);r14.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.w=nativeValue70.w;
vec4 nativeValue71=mix((r12).xyzx,(r14).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r14.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r13).yyyy)*((C_cb12[1]).xywx);r15.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((C_cb12[0]).xyxw,(r13).xxxx,(r15).xyxz);r13.xyw=nativeValue73.xyw;
vec4 nativeValue74=fma((C_cb12[2]).xywx,(r13).zzzz,(r13).xywx);r13.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r13).xyzx)+((C_cb12[3]).xywx);r13.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r14).yyyy)*((C_cb12[1]).xywx);r15.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb12[0]).xyxw,(r14).xxxx,(r15).xyxz);r14.xyw=nativeValue77.xyw;
vec4 nativeValue78=fma((C_cb12[2]).xywx,(r14).zzzz,(r14).xywx);r14.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r14).xyzx)+((C_cb12[3]).xywx);r14.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r13).xyxx)/((r13).zzzz);r13.xy=nativeValue80.xy;
vec4 nativeValue81=fma((r13).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r13.xy=nativeValue81.xy;
vec4 nativeValue82=((r14).xyxx)/((r14).zzzz);r14.xy=nativeValue82.xy;
vec4 nativeValue83=fma((r14).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r14.xy=nativeValue83.xy;
vec4 nativeValue84=((r13).xyxx)*((C_cb12[12]).xyxx);r13.xy=nativeValue84.xy;
vec4 nativeValue85=intBitsToFloat(sourceFtoi((r13).xyxx));r15.xy=nativeValue85.xy;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r15.zw=nativeValue86.zw;
vec4 nativeValue87=sourceLoad_t1(floatBitsToUint((r15).xyww)).yzwx;r0.w=nativeValue87.w;
vec4 nativeValue88=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue88.w;
vec4 nativeValue89=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue89.w;
vec4 nativeValue90=((r14).xyxx)*((C_cb12[12]).xyxx);r13.xy=nativeValue90.xy;
vec4 nativeValue91=intBitsToFloat(sourceFtoi((r13).xyxx));r16.xy=nativeValue91.xy;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r16.zw=nativeValue92.zw;
vec4 nativeValue93=sourceLoad_t1(floatBitsToUint((r16).xyww)).yzwx;r3.w=nativeValue93.w;
vec4 nativeValue94=fma((r3).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r3.w=nativeValue94.w;
vec4 nativeValue95=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue95.w;
vec4 nativeValue96=sourceLoad_t0(floatBitsToUint((r15).xyzw)).xywz;r13.xyw=nativeValue96.xyw;
vec4 nativeValue97=fma((r13).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r13.xyw=nativeValue97.xyw;
vec4 nativeValue98=vec4(dot(((r13).xywx).xyz,((r13).xywx).xyz));r9.z=nativeValue98.z;
vec4 nativeValue99=inversesqrt((r9).zzzz);r9.z=nativeValue99.z;
vec4 nativeValue100=((r9).zzzz)*((r13).xyxw);r13.xyw=nativeValue100.xyw;
vec4 nativeValue101=sourceLoad_t0(floatBitsToUint((r16).xyzw)).xywz;r14.xyw=nativeValue101.xyw;
vec4 nativeValue102=fma((r14).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r14.xyw=nativeValue102.xyw;
vec4 nativeValue103=vec4(dot(((r14).xywx).xyz,((r14).xywx).xyz));r9.z=nativeValue103.z;
vec4 nativeValue104=inversesqrt((r9).zzzz);r9.z=nativeValue104.z;
vec4 nativeValue105=((r9).zzzz)*((r14).xyxw);r14.xyw=nativeValue105.xyw;
vec4 nativeValue106=((r0).wwww)+(-((r3).wwww));r9.z=nativeValue106.z;
vec4 nativeValue107=vec4(dot(((r13).xywx).xyz,((r14).xywx).xyz));r12.w=nativeValue107.w;
vec4 nativeValue108=(-((r12).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.w=nativeValue108.w;
vec4 nativeValue109=(-((r13).zzzz))+((r0).wwww);r0.w=nativeValue109.w;
vec4 nativeValue110=(-((r14).zzzz))+((r3).wwww);r3.w=nativeValue110.w;
vec4 nativeValue111=((r0).wwww)*((r3).wwww);r0.w=nativeValue111.w;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue112.w;
vec4 nativeValue113=uintBitsToFloat(uvec4(lessThan(abs((r9).zzzz),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r9.z=nativeValue113.z;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r9).zzzz)));r0.w=nativeValue114.w;
vec4 nativeValue115=uintBitsToFloat(uvec4(lessThan((r12).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r9.z=nativeValue115.z;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r9).zzzz)));r0.w=nativeValue116.w;
vec4 nativeValue117=((r1).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r13.x=nativeValue117.x;
vec4 nativeValue118=((r11).yzwy)/((r9).wwww);r15.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r14).xywx).xyz,((r15).xyzx).xyz));r9.z=nativeValue119.z;
vec4 nativeValue120=((r9).zzzz)+((r9).zzzz);r9.w=nativeValue120.w;
vec4 nativeValue121=fma(-((r9).wwww),(r14).xywx,(r15).xyzx);r16.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((r9).zzzz),(r14).xywx,(r15).xyzx);r14.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot(((r14).xyzx).xyz,((r14).xyzx).xyz));r9.z=nativeValue123.z;
vec4 nativeValue124=inversesqrt((r9).zzzz);r9.z=nativeValue124.z;
vec4 nativeValue125=fma((r14).xyzx,(r9).zzzz,-((r16).xyzx));r14.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r9).yyyy,(r14).xxyz,(r16).xxyz);r9.yzw=nativeValue126.yzw;
vec4 nativeValue127=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r12.w=nativeValue127.w;
vec4 nativeValue128=inversesqrt((r12).wwww);r12.w=nativeValue128.w;
vec4 nativeValue129=((r9).yyzw)*((r12).wwww);r9.yzw=nativeValue129.yzw;
vec4 nativeValue130=((r0).yyyy)*((r9).yyzw);r9.yzw=nativeValue130.yzw;
vec4 nativeValue131=((r9).xxxx)*((r9).yyzw);r13.yzw=nativeValue131.yzw;
vec4 nativeValue132=fma((r13).yzwy,(C_cb0[22]).xxxx,(r3).xyzx);r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=mix((r12).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r9.xyz=nativeValue133.xyz;
vec4 nativeValue134=(r1).wwww;r11.x=nativeValue134.x;
vec4 nativeValue135=mix((r11).xyzw,(r13).xyzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r11.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=uintBitsToFloat(uvec4(lessThan(abs((r3).wwww),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu))))*0xffffffffu);r0.w=nativeValue136.w;
vec4 nativeValue137=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu))))*0xffffffffu);r0.y=nativeValue137.y;
vec4 nativeValue138=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue138.y;
vec4 nativeValue139=mix((r9).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue139.xyz;
vec4 nativeValue140=mix((r11).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.xyz=nativeValue140.xyz;
vec4 nativeValue141=sourceMax((r11).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue141.w;
vec4 nativeValue142=mix((r11).xxxx,(r0).wwww,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.w=nativeValue142.w;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue143.x;
uint nativeUavAddress144=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r1).xyzw;
vec4 nativeValue145=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue145.xyzw;
uint nativeUavAddress146=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r10).xyzw;
uint nativeUavAddress147=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress147<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress147]=(r4).xyzw;
uint nativeUavAddress148=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r5).xyzw;
uint nativeUavAddress149=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r2).xyzw;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000007u)))));r0.yzw=nativeValue150.yzw;
uint nativeUavAddress151=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r7).xyzw;
uint nativeUavAddress152=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r8).xyzw;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.yzw=nativeValue153.yzw;
uint nativeUavAddress154=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
