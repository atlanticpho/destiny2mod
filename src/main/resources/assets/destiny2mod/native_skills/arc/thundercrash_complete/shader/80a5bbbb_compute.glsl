#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[182];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r6.x=nativeValue13.x;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r5).zzzz);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)+((r4).yyyy);r4.y=nativeValue15.y;
vec4 nativeValue16=((r5).zzzz)*((r4).yyyy);r4.x=nativeValue16.x;
vec4 nativeValue17=((C_cb0[179]).xxxx)*((C_cb0[180]).xxyz);r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3f400000u,0x3f400000u)),(r1).xxyz);r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=sourceSat((C_cb0[181]).xxxx);r7.x=nativeValue19.x;
vec4 nativeValue20=(-((r7).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue20.x;
vec4 nativeValue21=((r0).yyzw)*((r7).xxxx);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r0).yzwy)*((C_cb0[166]).xxxx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r0).yzwy,(C_cb0[166]).xxxx,(r3).xyzx);r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r4).zzzz)*((C_cb0[181]).xxxx);r7.w=nativeValue24.w;
vec4 nativeValue25=fma((r7).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).wwww);r4.w=nativeValue25.w;
vec4 nativeValue26=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r7.w=nativeValue26.w;
vec4 nativeValue27=sqrt((r7).wwww);r7.w=nativeValue27.w;
vec4 nativeValue28=((r7).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue28.w;
vec4 nativeValue29=((r1).xyzx)/((r8).wwww);r9.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3d0f5c29u,0x3d0f5c29u,0x3d0f5c29u,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r7).wwww))*0xffffffffu);r7.w=nativeValue31.w;
vec4 nativeValue32=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r7).wwww),uvec4(0u)));r9.xyz=nativeValue32.xyz;
vec4 nativeValue33=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r7.w=nativeValue33.w;
vec4 nativeValue34=sqrt((r7).wwww);r7.w=nativeValue34.w;
vec4 nativeValue35=((r7).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue35.w;
vec4 nativeValue36=((r0).yzwy)/((r8).wwww);r10.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3d0f5c29u,0x3d0f5c29u,0x3d0f5c29u,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r7).wwww))*0xffffffffu);r7.w=nativeValue38.w;
vec4 nativeValue39=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r7).wwww),uvec4(0u)));r10.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue41.xyw;
vec4 nativeValue42=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue45.xyw;
vec4 nativeValue46=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue48.xy;
vec4 nativeValue49=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue49.xy;
vec4 nativeValue50=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue50.xy;
vec4 nativeValue51=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue51.xy;
vec4 nativeValue52=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue52.xy;
vec4 nativeValue53=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue53.xy;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue54.zw;
vec4 nativeValue55=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzwx;r7.w=nativeValue55.w;
vec4 nativeValue56=fma((r7).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r7.w=nativeValue56.w;
vec4 nativeValue57=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r7).wwww);r7.w=nativeValue57.w;
vec4 nativeValue58=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue58.xy;
vec4 nativeValue59=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue60.zw;
vec4 nativeValue61=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r8.w=nativeValue61.w;
vec4 nativeValue62=fma((r8).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r8.w=nativeValue62.w;
vec4 nativeValue63=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r8).wwww);r8.w=nativeValue63.w;
vec4 nativeValue64=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue64.xyw;
vec4 nativeValue65=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue65.xyw;
vec4 nativeValue66=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r10.x=nativeValue66.x;
vec4 nativeValue67=inversesqrt((r10).xxxx);r10.x=nativeValue67.x;
vec4 nativeValue68=((r9).xyxw)*((r10).xxxx);r9.xyw=nativeValue68.xyw;
vec4 nativeValue69=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue69.xyw;
vec4 nativeValue70=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue70.xyw;
vec4 nativeValue71=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r11.x=nativeValue71.x;
vec4 nativeValue72=inversesqrt((r11).xxxx);r11.x=nativeValue72.x;
vec4 nativeValue73=((r10).xyxw)*((r11).xxxx);r10.xyw=nativeValue73.xyw;
vec4 nativeValue74=((r7).wwww)+(-((r8).wwww));r11.x=nativeValue74.x;
vec4 nativeValue75=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r9.x=nativeValue75.x;
vec4 nativeValue76=(-((r9).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue76.x;
vec4 nativeValue77=(-((r9).zzzz))+((r7).wwww);r7.w=nativeValue77.w;
vec4 nativeValue78=(-((r10).zzzz))+((r8).wwww);r8.w=nativeValue78.w;
vec4 nativeValue79=((r7).wwww)*((r8).wwww);r9.y=nativeValue79.y;
vec4 nativeValue80=uintBitsToFloat(uvec4(lessThan((r9).xyxx,uintBitsToFloat(uvec4(0x3f19999au,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.xy=nativeValue80.xy;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan(abs((r11).xxxx),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r9.z=nativeValue81.z;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r9).zzzz))&(floatBitsToUint((r9).yyyy)));r9.y=nativeValue82.y;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r9).xxxx))&(floatBitsToUint((r9).yyyy)));r9.x=nativeValue83.x;
vec4 nativeValue84=(abs((r7).wwww))+(abs((r8).wwww));r9.y=nativeValue84.y;
vec4 nativeValue85=(abs((r7).wwww))/((r9).yyyy);r7.w=nativeValue85.w;
vec4 nativeValue86=((r1).wwww)+((C_cb0[22]).xxxx);r11.x=nativeValue86.x;
vec4 nativeValue87=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.y=nativeValue87.y;
vec4 nativeValue88=vec4(dot(((r10).xywx).xyz,((r0).yzwy).xyz));r1.w=nativeValue88.w;
vec4 nativeValue89=((r1).wwww)+((r1).wwww);r9.y=nativeValue89.y;
vec4 nativeValue90=fma(-((r9).yyyy),(r10).xxyw,(r0).yyzw);r9.yzw=nativeValue90.yzw;
vec4 nativeValue91=((r9).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r9.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((r7).wwww,(r7).xyzx,(r3).xyzx);r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue93.w;
vec4 nativeValue94=((r7).wwww)*((r9).yzwy);r10.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r10).xyzx,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r9).xxxx),uvec4(0u)));r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=mix((r0).yyzw,(r9).yyzw,notEqual(floatBitsToUint((r9).xxxx),uvec4(0u)));r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.x=nativeValue98.x;
vec4 nativeValue99=(r3).wwww;r11.y=nativeValue99.y;
vec4 nativeValue100=mix((r11).xyxx,(r12).xyxx,notEqual(floatBitsToUint((r9).xxxx),uvec4(0u)));r8.xy=nativeValue100.xy;
vec4 nativeValue101=uintBitsToFloat(uvec4(lessThan(abs((r8).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r3.w=nativeValue101.w;
vec4 nativeValue102=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u))))*0xffffffffu);r1.w=nativeValue102.w;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue103.w;
vec4 nativeValue104=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r3.xyz=nativeValue104.xyz;
vec4 nativeValue105=mix((r0).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=sourceMax((r8).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue106.y;
vec4 nativeValue107=mix((r8).yyyy,(r0).yyyy,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r3.w=nativeValue107.w;
vec4 nativeValue108=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue108.x;
vec4 nativeValue109=(r8).xxxx;r7.w=nativeValue109.w;
uint nativeUavAddress110=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r7).xyzw;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue111.xyzw;
uint nativeUavAddress112=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r3).xyzw;
uint nativeUavAddress113=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress113<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress113]=(r4).xyzw;
uint nativeUavAddress114=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress114<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress114]=(r5).xyzw;
uint nativeUavAddress115=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress115<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress115]=(r2).xyzw;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue116.y;
vec4 nativeValue117=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.yzw=nativeValue117.yzw;
uint nativeUavAddress118=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress118<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress118]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
