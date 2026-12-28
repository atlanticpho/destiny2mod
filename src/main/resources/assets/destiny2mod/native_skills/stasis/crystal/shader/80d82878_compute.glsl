#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[191];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.y=nativeValue14.y;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r5).xyxx));r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue16.x;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r4).yyyy);r5.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x41f26c9bu,0x41f26c9bu,0x41f26c9bu,0x41f26c9bu))));r1.w=nativeValue18.w;
vec4 nativeValue19=fma((r1).wwww,uintBitsToFloat(uvec4(0x3ead82dcu,0x406b2563u,0x3dc5d95eu,0x40c7c1f0u)),uintBitsToFloat(uvec4(0x00000000u,0xc02b2563u,0x00000000u,0xc0a7c1eeu)));r6.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f4d4196u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r7).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).xxxy)*((r7).xxxy);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r5.zw=nativeValue27.zw;
vec4 nativeValue28=((r5).wwww)+((r5).zzzz);r5.z=nativeValue28.z;
vec4 nativeValue29=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz));r5.z=nativeValue30.z;
vec4 nativeValue31=sourceSat((r3).xxxx);r5.w=nativeValue31.w;
vec4 nativeValue32=fma((r5).wwww,uintBitsToFloat(uvec4(0x3ed55561u,0xbfcaaaa8u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e2aaac1u,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue32.xy;
vec4 nativeValue33=((r5).wwww)*((r5).wwww);r5.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(fma((r6).xxxx,(r5).wwww,(r6).yyyy));r5.w=nativeValue34.w;
vec4 nativeValue35=fma((r5).wwww,uintBitsToFloat(uvec4(0x41880000u,0x41880000u,0x41880000u,0x41880000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r5.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f5a5eabu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue37.xyw;
vec4 nativeValue38=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=fract((r7).xyzx);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r6).zwzz)*((r7).xyxx);r6.xy=nativeValue42.xy;
vec4 nativeValue43=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue43.xy;
vec4 nativeValue44=((r6).yyyy)+((r6).xxxx);r1.w=nativeValue44.w;
vec4 nativeValue45=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r1).wwww);r1.w=nativeValue45.w;
vec4 nativeValue46=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r1).wwww));r1.w=nativeValue46.w;
vec4 nativeValue47=((r3).xxxx)+((r5).yyyy);r5.y=nativeValue47.y;
vec4 nativeValue48=((r4).yyyy)*((r5).yyyy);r6.w=nativeValue48.w;
vec4 nativeValue49=((r0).yzwy)+(-((C_cb0[5]).xyzx));r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r0).yzwy)+(-((C_cb0[4]).xyzx));r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=textureLod(C_t3_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r5).wwww)*((r8).xyzx);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r8).xyzx)*((C_cb0[22]).xxxx);r8.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r8).xyzx);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r1).xyzx)+(-((r7).xyzx));r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r1).wwww,(r8).xyzx,(r7).xyzx);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r5).zzzz)*((C_cb0[189]).xyzx);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r8).xyzx,(C_cb0[188]).xxxx,(r7).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[190]).xxxx));r1.w=nativeValue64.w;
vec4 nativeValue65=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue65.w;
vec4 nativeValue66=((r1).wwww)*((r7).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r7).xyzx,(C_cb0[163]).xxxx,(r0).yzwy);r8.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r3).yyyy)*((C_cb0[190]).xxxx);r1.w=nativeValue68.w;
vec4 nativeValue69=fma((r1).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue69.z;
vec4 nativeValue70=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue70.w;
vec4 nativeValue71=sqrt((r1).wwww);r1.w=nativeValue71.w;
vec4 nativeValue72=((r1).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.z=nativeValue72.z;
vec4 nativeValue73=((r1).xyzx)/((r5).zzzz);r9.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r0).yzwy);r9.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue75.w;
vec4 nativeValue76=mix((r0).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.w=nativeValue77.w;
vec4 nativeValue78=sqrt((r1).wwww);r1.w=nativeValue78.w;
vec4 nativeValue79=((r1).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3727c5acu,0x38d1b717u)));r5.zw=nativeValue79.zw;
vec4 nativeValue80=((r7).xyzx)/((r5).zzzz);r10.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r5.z=nativeValue82.z;
vec4 nativeValue83=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r5).zzzz),uvec4(0u)));r10.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue85.xyw;
vec4 nativeValue86=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue89.xyw;
vec4 nativeValue90=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue92.xy;
vec4 nativeValue93=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue93.xy;
vec4 nativeValue94=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue94.xy;
vec4 nativeValue95=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue95.xy;
vec4 nativeValue96=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue96.xy;
vec4 nativeValue97=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue97.xy;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue98.zw;
vec4 nativeValue99=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzxw;r5.z=nativeValue99.z;
vec4 nativeValue100=fma((r5).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r5.z=nativeValue100.z;
vec4 nativeValue101=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).zzzz);r5.z=nativeValue101.z;
vec4 nativeValue102=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue102.xy;
vec4 nativeValue103=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue103.xy;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue104.zw;
vec4 nativeValue105=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r7.w=nativeValue105.w;
vec4 nativeValue106=fma((r7).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r7.w=nativeValue106.w;
vec4 nativeValue107=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r7).wwww);r7.w=nativeValue107.w;
vec4 nativeValue108=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue108.xyw;
vec4 nativeValue109=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue109.xyw;
vec4 nativeValue110=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r8.w=nativeValue110.w;
vec4 nativeValue111=inversesqrt((r8).wwww);r8.w=nativeValue111.w;
vec4 nativeValue112=((r8).wwww)*((r9).xyxw);r9.xyw=nativeValue112.xyw;
vec4 nativeValue113=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r11.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r8.w=nativeValue115.w;
vec4 nativeValue116=inversesqrt((r8).wwww);r8.w=nativeValue116.w;
vec4 nativeValue117=((r8).wwww)*((r11).xyzx);r11.xyz=nativeValue117.xyz;
vec4 nativeValue118=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r10).xyxx))*0xffffffffu);r12.xy=nativeValue118.xy;
vec4 nativeValue119=uintBitsToFloat(uvec4(lessThan((r10).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r10.xy=nativeValue119.xy;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r10).xxxx))&(floatBitsToUint((r12).xxxx)));r8.w=nativeValue120.w;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r12).yyyy))&(floatBitsToUint((r8).wwww)));r8.w=nativeValue121.w;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r10).yyyy))&(floatBitsToUint((r8).wwww)));r8.w=nativeValue122.w;
vec4 nativeValue123=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r5.y=nativeValue123.y;
vec4 nativeValue124=(-((r9).zzzz))+((r5).zzzz);r8.w=nativeValue124.w;
vec4 nativeValue125=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r8).wwww))*0xffffffffu);r9.z=nativeValue125.z;
vec4 nativeValue126=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy,notEqual(floatBitsToUint((r9).zzzz),uvec4(0u)));r3.x=nativeValue126.x;
vec4 nativeValue127=((r5).zzzz)+(-((r7).wwww));r5.y=nativeValue127.y;
vec4 nativeValue128=vec4(dot(((r9).xywx).xyz,((r11).xyzx).xyz));r5.z=nativeValue128.z;
vec4 nativeValue129=(-((r5).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue129.z;
vec4 nativeValue130=(-((r10).zzzz))+((r7).wwww);r7.w=nativeValue130.w;
vec4 nativeValue131=((r7).wwww)*((r8).wwww);r8.w=nativeValue131.w;
vec4 nativeValue132=uintBitsToFloat(uvec4(lessThan((r8).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r8.w=nativeValue132.w;
vec4 nativeValue133=uintBitsToFloat(uvec4(lessThan(abs((r5).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r5.y=nativeValue133.y;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r8).wwww)));r5.y=nativeValue134.y;
vec4 nativeValue135=uintBitsToFloat(uvec4(lessThan((r5).zzzz,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r5.z=nativeValue135.z;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r5).zzzz))&(floatBitsToUint((r5).yyyy)));r5.y=nativeValue136.y;
vec4 nativeValue137=((r7).xyzx)/((r5).wwww);r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r11).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue138.z;
vec4 nativeValue139=((r5).zzzz)+((r5).zzzz);r5.w=nativeValue139.w;
vec4 nativeValue140=fma(-((r5).wwww),(r11).xyzx,(r9).xyzx);r10.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma(-((r5).zzzz),(r11).xyzx,(r9).xyzx);r9.xyz=nativeValue141.xyz;
vec4 nativeValue142=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue142.z;
vec4 nativeValue143=inversesqrt((r5).zzzz);r5.z=nativeValue143.z;
vec4 nativeValue144=fma((r9).xyzx,(r5).zzzz,-((r10).xyzx));r9.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),(r10).xyzx);r9.xyz=nativeValue145.xyz;
vec4 nativeValue146=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue146.z;
vec4 nativeValue147=inversesqrt((r5).zzzz);r5.z=nativeValue147.z;
vec4 nativeValue148=((r5).zzzz)*((r9).xyzx);r9.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r1).wwww)*((r9).xyzx);r9.xyz=nativeValue149.xyz;
vec4 nativeValue150=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x00000000u)));r9.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r9).xyzx,(C_cb0[22]).xxxx,(r0).yzwy);r10.xyz=nativeValue151.xyz;
vec4 nativeValue152=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r8.xyz=nativeValue152.xyz;
vec4 nativeValue153=mix((r7).xxyz,(r9).xxyz,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r5.yzw=nativeValue153.yzw;
vec4 nativeValue154=uintBitsToFloat(uvec4(lessThan(abs((r7).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r1.w=nativeValue154.w;
vec4 nativeValue155=vec4(dot(((r11).xyzx).xyz,((r7).xyzx).xyz));r8.w=nativeValue155.w;
vec4 nativeValue156=fma(-((r8).wwww),(r11).xyzx,(r7).xyzx);r9.xyz=nativeValue156.xyz;
vec4 nativeValue157=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r9.w=nativeValue157.w;
vec4 nativeValue158=inversesqrt((r9).wwww);r9.w=nativeValue158.w;
vec4 nativeValue159=((r9).wwww)*((r9).xyzx);r9.xyz=nativeValue159.xyz;
vec4 nativeValue160=vec4(dot(((r9).xyzx).xyz,((r7).xyzx).xyz));r7.x=nativeValue160.x;
vec4 nativeValue161=((r7).xxxx)*(uintBitsToFloat(uvec4(0x3f7851ecu,0x3f7851ecu,0x3f7851ecu,0x3f7851ecu)));r7.y=nativeValue161.y;
vec4 nativeValue162=uintBitsToFloat(uvec4(lessThan(abs((r8).wwww),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu))))*0xffffffffu);r7.z=nativeValue162.z;
vec4 nativeValue163=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).zzzz)));r7.z=nativeValue163.z;
vec4 nativeValue164=uintBitsToFloat(uvec4(lessThan((r7).xxxx,uintBitsToFloat(uvec4(0x3d53224fu,0x3d53224fu,0x3d53224fu,0x3d53224fu))))*0xffffffffu);r7.x=nativeValue164.x;
vec4 nativeValue165=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).xxxx)));r1.w=nativeValue165.w;
vec4 nativeValue166=mix((r7).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.x=nativeValue166.x;
vec4 nativeValue167=((r7).xxxx)*((r9).xyzx);r9.xyz=nativeValue167.xyz;
vec4 nativeValue168=mix((r5).yyzw,(r9).xxyz,notEqual(floatBitsToUint((r7).zzzz),uvec4(0u)));r5.yzw=nativeValue168.yzw;
vec4 nativeValue169=(-((r8).xyzx))+((C_cb12[7]).xyzx);r9.xyz=nativeValue169.xyz;
vec4 nativeValue170=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.x=nativeValue170.x;
vec4 nativeValue171=inversesqrt((r7).xxxx);r7.x=nativeValue171.x;
vec4 nativeValue172=((r7).xxxx)*((r9).xyzx);r9.xyz=nativeValue172.xyz;
vec4 nativeValue173=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r7.x=nativeValue173.x;
vec4 nativeValue174=fma((r9).xyxz,(r7).xxxx,(r0).yzyw);r7.xyw=nativeValue174.xyw;
vec4 nativeValue175=fma((r5).yzyw,(C_cb0[22]).xxxx,(r7).xyxw);r7.xyw=nativeValue175.xyw;
vec4 nativeValue176=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r8.w=nativeValue176.w;
vec4 nativeValue177=sqrt((r8).wwww);r8.w=nativeValue177.w;
vec4 nativeValue178=sourceMin((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue178.x;
vec4 nativeValue179=inversesqrt((r9).xxxx);r9.x=nativeValue179.x;
vec4 nativeValue180=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r9).xxxx);r9.x=nativeValue180.x;
vec4 nativeValue181=(-((r1).xxyz))+((r5).yyzw);r5.yzw=nativeValue181.yzw;
vec4 nativeValue182=fma((r9).xxxx,(r5).yyzw,(r1).xxyz);r5.yzw=nativeValue182.yzw;
vec4 nativeValue183=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r9.x=nativeValue183.x;
vec4 nativeValue184=sqrt((r9).xxxx);r9.x=nativeValue184.x;
vec4 nativeValue185=((r8).wwww)/((r9).xxxx);r8.w=nativeValue185.w;
vec4 nativeValue186=((r5).yyzw)*((r8).wwww);r5.yzw=nativeValue186.yzw;
vec4 nativeValue187=mix((r8).xyxz,(r7).xyxw,notEqual(floatBitsToUint((r7).zzzz),uvec4(0u)));r7.xyw=nativeValue187.xyw;
vec4 nativeValue188=uintBitsToFloat((floatBitsToUint((r7).zzzz))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue188.w;
vec4 nativeValue189=mix((r7).xywx,(r0).yzwy,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue189.xyz;
vec4 nativeValue190=mix((r5).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue190.xyz;
vec4 nativeValue191=((r7).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx));r0.yzw=nativeValue191.yzw;
vec4 nativeValue192=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz),-((r0).yzwy));r1.xyz=nativeValue192.xyz;
vec4 nativeValue193=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz));r0.y=nativeValue193.y;
vec4 nativeValue194=-((r0).yyyy);r1.w=nativeValue194.w;
vec4 nativeValue195=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r8.xyz=nativeValue195.xyz;
vec4 nativeValue196=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue196.w;
vec4 nativeValue197=((r1).xyzw)+((r8).xyzw);r1.xyzw=nativeValue197.xyzw;
vec4 nativeValue198=((r1).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r0.yzw=nativeValue198.yzw;
vec4 nativeValue199=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue199.yzw;
vec4 nativeValue200=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue200.yzw;
vec4 nativeValue201=fma((r1).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue201.yzw;
vec4 nativeValue202=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xxyz);r0.yzw=nativeValue202.yzw;
vec4 nativeValue203=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue203.yzw;
vec4 nativeValue204=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue204.y;
vec4 nativeValue205=sqrt((r0).yyyy);r7.w=nativeValue205.w;
vec4 nativeValue206=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue206.x;
uint nativeUavAddress207=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress207<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress207]=(r6).xyzw;
vec4 nativeValue208=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue208.xyzw;
uint nativeUavAddress209=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress209<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress209]=(r7).xyzw;
uint nativeUavAddress210=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress210<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress210]=(r3).xyzw;
uint nativeUavAddress211=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress211<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress211]=(r4).xyzw;
vec4 nativeValue212=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue212.zw;
uint nativeUavAddress213=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress213<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress213]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
