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
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.y=nativeValue14.y;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r5).xyxx));r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue16.x;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r4).yyyy);r5.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x41f26c9bu,0x41f26c9bu,0x41f26c9bu,0x41f26c9bu))));r1.w=nativeValue18.w;
vec4 nativeValue19=fma((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e3d883cu,0x40c91112u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc0a91112u)));r5.zw=nativeValue19.zw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f5dca6du,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r6).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r5).zzzw)*((r6).xxxy);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r5.zw=nativeValue27.zw;
vec4 nativeValue28=((r5).wwww)+((r5).zzzz);r5.z=nativeValue28.z;
vec4 nativeValue29=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz));r5.z=nativeValue30.z;
vec4 nativeValue31=sourceSat((r3).xxxx);r5.w=nativeValue31.w;
vec4 nativeValue32=fma((r5).wwww,uintBitsToFloat(uvec4(0x3ed55561u,0xbfcaaaa8u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e2aaac1u,0x3f800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue32.xy;
vec4 nativeValue33=((r5).wwww)*((r5).wwww);r5.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(fma((r6).xxxx,(r5).wwww,(r6).yyyy));r5.w=nativeValue34.w;
vec4 nativeValue35=fma((r5).wwww,uintBitsToFloat(uvec4(0x41880000u,0x41880000u,0x41880000u,0x41880000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r5.w=nativeValue35.w;
vec4 nativeValue36=((r3).xxxx)+((r5).yyyy);r5.y=nativeValue36.y;
vec4 nativeValue37=((r4).yyyy)*((r5).yyyy);r6.w=nativeValue37.w;
vec4 nativeValue38=((r0).yzwy)+(-((C_cb0[4]).xyzx));r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r7).xyzx)+((r7).xyzx);r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r0).yzwy)+(-((C_cb0[3]).xyzx));r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=textureLod(C_t3_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).wwww)*((r8).xyzx);r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r8).xyzx,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r1).xyzx)+(-((r7).xyzx));r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r1).wwww,(r8).xyzx,(r7).xyzx);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r5).zzzz)*((C_cb0[189]).xyzx);r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r8).xyzx,(C_cb0[188]).xxxx,(r7).xyzx);r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=sourceSat(((C_cb0[190]).xxxx)+((C_cb0[190]).xxxx));r1.w=nativeValue53.w;
vec4 nativeValue54=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue54.w;
vec4 nativeValue55=((r1).wwww)*((r7).xyzx);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r7).xyzx,(C_cb0[163]).xxxx,(r0).yzwy);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r3).yyyy)*((C_cb0[190]).xxxx);r1.w=nativeValue57.w;
vec4 nativeValue58=fma((r1).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue58.z;
vec4 nativeValue59=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue59.w;
vec4 nativeValue60=sqrt((r1).wwww);r1.w=nativeValue60.w;
vec4 nativeValue61=((r1).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.z=nativeValue61.z;
vec4 nativeValue62=((r1).xyzx)/((r5).zzzz);r9.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r0).yzwy);r9.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue64.w;
vec4 nativeValue65=mix((r0).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r9.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.w=nativeValue66.w;
vec4 nativeValue67=sqrt((r1).wwww);r1.w=nativeValue67.w;
vec4 nativeValue68=((r1).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3727c5acu,0x38d1b717u)));r5.zw=nativeValue68.zw;
vec4 nativeValue69=((r7).xyzx)/((r5).zzzz);r10.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r5.z=nativeValue71.z;
vec4 nativeValue72=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r5).zzzz),uvec4(0u)));r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue78.xyw;
vec4 nativeValue79=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue81.xy;
vec4 nativeValue82=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue82.xy;
vec4 nativeValue83=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue83.xy;
vec4 nativeValue84=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue84.xy;
vec4 nativeValue85=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue85.xy;
vec4 nativeValue86=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue86.xy;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue87.zw;
vec4 nativeValue88=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzxw;r5.z=nativeValue88.z;
vec4 nativeValue89=fma((r5).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r5.z=nativeValue89.z;
vec4 nativeValue90=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).zzzz);r5.z=nativeValue90.z;
vec4 nativeValue91=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue91.xy;
vec4 nativeValue92=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue92.xy;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue93.zw;
vec4 nativeValue94=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r7.w=nativeValue94.w;
vec4 nativeValue95=fma((r7).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r7.w=nativeValue95.w;
vec4 nativeValue96=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r7).wwww);r7.w=nativeValue96.w;
vec4 nativeValue97=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue97.xyw;
vec4 nativeValue98=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue98.xyw;
vec4 nativeValue99=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r8.w=nativeValue99.w;
vec4 nativeValue100=inversesqrt((r8).wwww);r8.w=nativeValue100.w;
vec4 nativeValue101=((r8).wwww)*((r9).xyxw);r9.xyw=nativeValue101.xyw;
vec4 nativeValue102=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r11.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r8.w=nativeValue104.w;
vec4 nativeValue105=inversesqrt((r8).wwww);r8.w=nativeValue105.w;
vec4 nativeValue106=((r8).wwww)*((r11).xyzx);r11.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r10).xyxx))*0xffffffffu);r12.xy=nativeValue107.xy;
vec4 nativeValue108=uintBitsToFloat(uvec4(lessThan((r10).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r10.xy=nativeValue108.xy;
vec4 nativeValue109=uintBitsToFloat((floatBitsToUint((r10).xxxx))&(floatBitsToUint((r12).xxxx)));r8.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r12).yyyy))&(floatBitsToUint((r8).wwww)));r8.w=nativeValue110.w;
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r10).yyyy))&(floatBitsToUint((r8).wwww)));r8.w=nativeValue111.w;
vec4 nativeValue112=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r5.y=nativeValue112.y;
vec4 nativeValue113=(-((r9).zzzz))+((r5).zzzz);r8.w=nativeValue113.w;
vec4 nativeValue114=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r8).wwww))*0xffffffffu);r9.z=nativeValue114.z;
vec4 nativeValue115=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy,notEqual(floatBitsToUint((r9).zzzz),uvec4(0u)));r3.x=nativeValue115.x;
vec4 nativeValue116=((r5).zzzz)+(-((r7).wwww));r5.y=nativeValue116.y;
vec4 nativeValue117=vec4(dot(((r9).xywx).xyz,((r11).xyzx).xyz));r5.z=nativeValue117.z;
vec4 nativeValue118=(-((r5).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue118.z;
vec4 nativeValue119=(-((r10).zzzz))+((r7).wwww);r7.w=nativeValue119.w;
vec4 nativeValue120=((r7).wwww)*((r8).wwww);r8.w=nativeValue120.w;
vec4 nativeValue121=uintBitsToFloat(uvec4(lessThan((r8).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r8.w=nativeValue121.w;
vec4 nativeValue122=uintBitsToFloat(uvec4(lessThan(abs((r5).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r5.y=nativeValue122.y;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r8).wwww)));r5.y=nativeValue123.y;
vec4 nativeValue124=uintBitsToFloat(uvec4(lessThan((r5).zzzz,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r5.z=nativeValue124.z;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r5).zzzz))&(floatBitsToUint((r5).yyyy)));r5.y=nativeValue125.y;
vec4 nativeValue126=((r7).xyzx)/((r5).wwww);r9.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((r11).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue127.z;
vec4 nativeValue128=((r5).zzzz)+((r5).zzzz);r5.w=nativeValue128.w;
vec4 nativeValue129=fma(-((r5).wwww),(r11).xyzx,(r9).xyzx);r10.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma(-((r5).zzzz),(r11).xyzx,(r9).xyzx);r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue131.z;
vec4 nativeValue132=inversesqrt((r5).zzzz);r5.z=nativeValue132.z;
vec4 nativeValue133=fma((r9).xyzx,(r5).zzzz,-((r10).xyzx));r9.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),(r10).xyzx);r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.z=nativeValue135.z;
vec4 nativeValue136=inversesqrt((r5).zzzz);r5.z=nativeValue136.z;
vec4 nativeValue137=((r5).zzzz)*((r9).xyzx);r9.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r1).wwww)*((r9).xyzx);r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x00000000u)));r9.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r9).xyzx,(C_cb0[22]).xxxx,(r0).yzwy);r10.xyz=nativeValue140.xyz;
vec4 nativeValue141=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r8.xyz=nativeValue141.xyz;
vec4 nativeValue142=mix((r7).xxyz,(r9).xxyz,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r5.yzw=nativeValue142.yzw;
vec4 nativeValue143=uintBitsToFloat(uvec4(lessThan(abs((r7).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r1.w=nativeValue143.w;
vec4 nativeValue144=vec4(dot(((r11).xyzx).xyz,((r7).xyzx).xyz));r8.w=nativeValue144.w;
vec4 nativeValue145=fma(-((r8).wwww),(r11).xyzx,(r7).xyzx);r9.xyz=nativeValue145.xyz;
vec4 nativeValue146=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r9.w=nativeValue146.w;
vec4 nativeValue147=inversesqrt((r9).wwww);r9.w=nativeValue147.w;
vec4 nativeValue148=((r9).wwww)*((r9).xyzx);r9.xyz=nativeValue148.xyz;
vec4 nativeValue149=vec4(dot(((r9).xyzx).xyz,((r7).xyzx).xyz));r7.x=nativeValue149.x;
vec4 nativeValue150=((r7).xxxx)*(uintBitsToFloat(uvec4(0x3f7851ecu,0x3f7851ecu,0x3f7851ecu,0x3f7851ecu)));r7.y=nativeValue150.y;
vec4 nativeValue151=uintBitsToFloat(uvec4(lessThan(abs((r8).wwww),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu))))*0xffffffffu);r7.z=nativeValue151.z;
vec4 nativeValue152=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).zzzz)));r7.z=nativeValue152.z;
vec4 nativeValue153=uintBitsToFloat(uvec4(lessThan((r7).xxxx,uintBitsToFloat(uvec4(0x3d53224fu,0x3d53224fu,0x3d53224fu,0x3d53224fu))))*0xffffffffu);r7.x=nativeValue153.x;
vec4 nativeValue154=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).xxxx)));r1.w=nativeValue154.w;
vec4 nativeValue155=mix((r7).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.x=nativeValue155.x;
vec4 nativeValue156=((r7).xxxx)*((r9).xyzx);r9.xyz=nativeValue156.xyz;
vec4 nativeValue157=mix((r5).yyzw,(r9).xxyz,notEqual(floatBitsToUint((r7).zzzz),uvec4(0u)));r5.yzw=nativeValue157.yzw;
vec4 nativeValue158=(-((r8).xyzx))+((C_cb12[7]).xyzx);r9.xyz=nativeValue158.xyz;
vec4 nativeValue159=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.x=nativeValue159.x;
vec4 nativeValue160=inversesqrt((r7).xxxx);r7.x=nativeValue160.x;
vec4 nativeValue161=((r7).xxxx)*((r9).xyzx);r9.xyz=nativeValue161.xyz;
vec4 nativeValue162=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r7.x=nativeValue162.x;
vec4 nativeValue163=fma((r9).xyxz,(r7).xxxx,(r0).yzyw);r7.xyw=nativeValue163.xyw;
vec4 nativeValue164=fma((r5).yzyw,(C_cb0[22]).xxxx,(r7).xyxw);r7.xyw=nativeValue164.xyw;
vec4 nativeValue165=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r8.w=nativeValue165.w;
vec4 nativeValue166=sqrt((r8).wwww);r8.w=nativeValue166.w;
vec4 nativeValue167=sourceMin((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue167.x;
vec4 nativeValue168=inversesqrt((r9).xxxx);r9.x=nativeValue168.x;
vec4 nativeValue169=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r9).xxxx);r9.x=nativeValue169.x;
vec4 nativeValue170=(-((r1).xxyz))+((r5).yyzw);r5.yzw=nativeValue170.yzw;
vec4 nativeValue171=fma((r9).xxxx,(r5).yyzw,(r1).xxyz);r5.yzw=nativeValue171.yzw;
vec4 nativeValue172=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r9.x=nativeValue172.x;
vec4 nativeValue173=sqrt((r9).xxxx);r9.x=nativeValue173.x;
vec4 nativeValue174=((r8).wwww)/((r9).xxxx);r8.w=nativeValue174.w;
vec4 nativeValue175=((r5).yyzw)*((r8).wwww);r5.yzw=nativeValue175.yzw;
vec4 nativeValue176=mix((r8).xyxz,(r7).xyxw,notEqual(floatBitsToUint((r7).zzzz),uvec4(0u)));r7.xyw=nativeValue176.xyw;
vec4 nativeValue177=uintBitsToFloat((floatBitsToUint((r7).zzzz))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue177.w;
vec4 nativeValue178=mix((r7).xywx,(r0).yzwy,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue178.xyz;
vec4 nativeValue179=mix((r5).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue179.xyz;
vec4 nativeValue180=((r7).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx));r0.yzw=nativeValue180.yzw;
vec4 nativeValue181=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz),-((r0).yzwy));r1.xyz=nativeValue181.xyz;
vec4 nativeValue182=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz));r0.y=nativeValue182.y;
vec4 nativeValue183=-((r0).yyyy);r1.w=nativeValue183.w;
vec4 nativeValue184=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r8.xyz=nativeValue184.xyz;
vec4 nativeValue185=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue185.w;
vec4 nativeValue186=((r1).xyzw)+((r8).xyzw);r1.xyzw=nativeValue186.xyzw;
vec4 nativeValue187=((r1).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r0.yzw=nativeValue187.yzw;
vec4 nativeValue188=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue188.yzw;
vec4 nativeValue189=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue189.yzw;
vec4 nativeValue190=fma((r1).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue190.yzw;
vec4 nativeValue191=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xxyz);r0.yzw=nativeValue191.yzw;
vec4 nativeValue192=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue192.yzw;
vec4 nativeValue193=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue193.y;
vec4 nativeValue194=sqrt((r0).yyyy);r7.w=nativeValue194.w;
vec4 nativeValue195=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue195.x;
uint nativeUavAddress196=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress196<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress196]=(r6).xyzw;
vec4 nativeValue197=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue197.xyzw;
uint nativeUavAddress198=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress198<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress198]=(r7).xyzw;
uint nativeUavAddress199=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress199<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress199]=(r3).xyzw;
uint nativeUavAddress200=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress200<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress200]=(r4).xyzw;
vec4 nativeValue201=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue201.w;
uint nativeUavAddress202=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress202<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress202]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
