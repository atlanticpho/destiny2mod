#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[175];
uniform vec4 C_cb13[1];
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).yzwy);r6.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r6).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r6).yzyy,uintBitsToFloat(uvec4(0xc0800000u,0x411ad6b7u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40c00000u,0xc08c6319u,0x00000000u,0x00000000u)));r6.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x3ee81b43u,0x3f0e81bau,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue17.xyw;
vec4 nativeValue18=((r7).yyyw)+((r7).xxxy);r6.zw=nativeValue18.zw;
vec4 nativeValue19=((r6).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r6.zw=nativeValue19.zw;
vec4 nativeValue20=((r6).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r6.zw=nativeValue20.zw;
vec4 nativeValue21=fract((r6).zzwz);r7.yz=nativeValue21.yz;
vec4 nativeValue22=((r6).yyyy)*((r7).yyyy);r7.x=nativeValue22.x;
vec4 nativeValue23=((r7).xxzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r6.yz=nativeValue23.yz;
vec4 nativeValue24=((r6).zzzz)+((r6).yyyy);r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r0).wwww,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.w=nativeValue26.w;
vec4 nativeValue27=sourceSat((r5).xxxx);r6.y=nativeValue27.y;
vec4 nativeValue28=fma((r6).yyyy,uintBitsToFloat(uvec4(0x43954f08u,0xbe5cbccfu,0x00000000u,0xbf4c2e02u)),uintBitsToFloat(uvec4(0xc29e8cdfu,0x3f38ddd7u,0x3f800000u,0x3e94febdu)));r7.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r6).yyyy)*((r6).yyyy);r6.z=nativeValue29.z;
vec4 nativeValue30=fma((r7).xxxy,(r6).zzzz,(r7).zzzw);r6.zw=nativeValue30.zw;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e317e35u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue33.xy;
vec4 nativeValue34=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue34.xy;
vec4 nativeValue35=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue35.xy;
vec4 nativeValue36=fract((r7).xyxx);r7.xy=nativeValue36.xy;
vec4 nativeValue37=((r6).zzwz)*((r7).xxyx);r6.yz=nativeValue37.yz;
vec4 nativeValue38=((r6).yyzy)+((r6).yyzy);r6.yz=nativeValue38.yz;
vec4 nativeValue39=sourceSat(((r6).zzzz)+((r6).yyyy));r6.y=nativeValue39.y;
vec4 nativeValue40=fma((r6).yyyy,uintBitsToFloat(uvec4(0x43160000u,0x43160000u,0x43160000u,0x43160000u)),uintBitsToFloat(uvec4(0x43480000u,0x43480000u,0x43480000u,0x43480000u)));r6.y=nativeValue40.y;
vec4 nativeValue41=sourceSat((r1).wwww);r6.z=nativeValue41.z;
vec4 nativeValue42=fma((r6).zzzz,uintBitsToFloat(uvec4(0xc07959c5u,0xc07959c5u,0xc07959c5u,0xc07959c5u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r6).zzzz,uintBitsToFloat(uvec4(0x3e8369dbu,0x3e8369dbu,0x3e8369dbu,0x3e8369dbu))))*0xffffffffu);r6.z=nativeValue43.z;
vec4 nativeValue44=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r6).zzzz),uvec4(0u)));r6.z=nativeValue44.z;
vec4 nativeValue45=sourceSat(vec4(dot(((r6).zzzz).xy,((r6).wwww).xy)));r6.z=nativeValue45.z;
vec4 nativeValue46=((r6).zzzz)*((r6).yyyy);r6.y=nativeValue46.y;
vec4 nativeValue47=((r5).xxxx)+((C_cb13[0]).xxxx);r6.z=nativeValue47.z;
vec4 nativeValue48=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40eaa811u,0x40eaa811u,0x40eaa811u,0x40eaa811u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r6.z=nativeValue48.z;
vec4 nativeValue49=fma((r6).zzzz,uintBitsToFloat(uvec4(0x409570a4u,0x403f5c29u,0x3f8a3d71u,0x3faccccdu)),uintBitsToFloat(uvec4(0x3f051eb8u,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r7.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=roundEven((r7).xyzw);r8.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r7).xyzw)+(-((r8).xyzw));r7.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma(abs((r7).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r7).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=vec4(dot(((r7).xyzw).xyzw,((r8).xyzw).xyzw));r6.z=nativeValue54.z;
vec4 nativeValue55=((r6).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.z=nativeValue55.z;
vec4 nativeValue56=((r6).zzzz)*((r6).zzzz);r6.w=nativeValue56.w;
vec4 nativeValue57=fma((r6).zzzz,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r6.z=nativeValue57.z;
vec4 nativeValue58=sourceSat(((r6).wwww)*((r6).zzzz));r6.z=nativeValue58.z;
vec4 nativeValue59=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r7.x=nativeValue59.x;
vec4 nativeValue60=((r2).zzzx)+((C_cb13[0]).xxxx);r6.zw=nativeValue60.zw;
vec4 nativeValue61=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40eaa811u,0x40eaa811u,0x40eaa811u,0x40eaa811u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r6.z=nativeValue61.z;
vec4 nativeValue62=fma((r6).zzzz,uintBitsToFloat(uvec4(0x409570a4u,0x403f5c29u,0x3f8a3d71u,0x3faccccdu)),uintBitsToFloat(uvec4(0x3f051eb8u,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r8.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=roundEven((r8).xyzw);r9.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r8).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma(abs((r8).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r9.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r8).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r8.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r6.z=nativeValue67.z;
vec4 nativeValue68=((r6).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.z=nativeValue68.z;
vec4 nativeValue69=((r6).zzzz)*((r6).zzzz);r7.y=nativeValue69.y;
vec4 nativeValue70=fma((r6).zzzz,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r6.z=nativeValue70.z;
vec4 nativeValue71=sourceSat(((r7).yyyy)*((r6).zzzz));r6.z=nativeValue71.z;
vec4 nativeValue72=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r8.y=nativeValue72.y;
vec4 nativeValue73=fma((r6).wwww,uintBitsToFloat(uvec4(0x4208fb12u,0x41af67dfu,0x40fd6dd6u,0x411e64a5u)),uintBitsToFloat(uvec4(0x3f051eb8u,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r9.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=roundEven((r9).xyzw);r10.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r9).xyzw)+(-((r10).xyzw));r9.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma(abs((r9).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r10.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r9).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r9.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=vec4(dot(((r9).xyzw).xyzw,((r10).xyzw).xyzw));r6.z=nativeValue78.z;
vec4 nativeValue79=((r6).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.z=nativeValue79.z;
vec4 nativeValue80=((r6).zzzz)*((r6).zzzz);r6.w=nativeValue80.w;
vec4 nativeValue81=fma((r6).zzzz,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r6.z=nativeValue81.z;
vec4 nativeValue82=sourceSat(((r6).wwww)*((r6).zzzz));r6.z=nativeValue82.z;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.z=nativeValue83.z;
vec4 nativeValue84=fma((r6).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ecccccdu,0x00000000u)),(r8).zyzz);r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbe4ccccdu));r7.zw=nativeValue85.zw;
vec4 nativeValue86=((r7).xzwx)+((r8).xyzx);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r0).yyyy)+((r3).wwww);r8.w=nativeValue87.w;
vec4 nativeValue88=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue88.y;
vec4 nativeValue89=inversesqrt((r0).yyyy);r0.y=nativeValue89.y;
vec4 nativeValue90=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r6).yyyy)*((r7).xxyz);r6.yzw=nativeValue91.yzw;
vec4 nativeValue92=fma((r6).yyzw,(C_cb0[22]).xxxx,(r1).xxyz);r6.yzw=nativeValue92.yzw;
vec4 nativeValue93=((C_cb0[172]).xxxx)*((C_cb0[173]).xyzx);r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r7).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(r6).yyzw);r6.yzw=nativeValue94.yzw;
vec4 nativeValue95=sourceSat((C_cb0[174]).xxxx);r0.y=nativeValue95.y;
vec4 nativeValue96=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue96.y;
vec4 nativeValue97=((r0).yyyy)*((r6).yyzw);r7.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((r7).yyzw,(C_cb0[154]).xxxx,(r3).xxyz);r6.yzw=nativeValue98.yzw;
vec4 nativeValue99=((r4).xxxx)*((C_cb0[174]).xxxx);r0.y=nativeValue99.y;
vec4 nativeValue100=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue100.y;
vec4 nativeValue101=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue101.y;
vec4 nativeValue102=sqrt((r0).yyyy);r0.y=nativeValue102.y;
vec4 nativeValue103=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue103.w;
vec4 nativeValue104=((r1).xyzx)/((r3).wwww);r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue106.y;
vec4 nativeValue107=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r0.y=nativeValue108.y;
vec4 nativeValue109=sqrt((r0).yyyy);r0.y=nativeValue109.y;
vec4 nativeValue110=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x38d1b717u,0x00000000u,0x00000000u)));r10.xy=nativeValue110.xy;
vec4 nativeValue111=((r7).yyzw)/((r10).xxxx);r10.xzw=nativeValue111.xzw;
vec4 nativeValue112=fma((r10).xxzw,uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x3dcccccdu,0x3dcccccdu)),(r6).yyzw);r10.xzw=nativeValue112.xzw;
vec4 nativeValue113=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r3.w=nativeValue113.w;
vec4 nativeValue114=mix((r6).yyzw,(r10).xxzw,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r10.xzw=nativeValue114.xzw;
vec4 nativeValue115=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue116.xyw;
vec4 nativeValue117=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r10).zzzz)*((C_cb12[1]).xywx);r11.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((C_cb12[0]).xywx,(r10).xxxx,(r11).xyzx);r11.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((C_cb12[2]).xxyw,(r10).wwww,(r11).xxyz);r10.xzw=nativeValue121.xzw;
vec4 nativeValue122=((r10).xxzw)+((C_cb12[3]).xxyw);r10.xzw=nativeValue122.xzw;
vec4 nativeValue123=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue123.xy;
vec4 nativeValue124=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue124.xy;
vec4 nativeValue125=((r10).xxzx)/((r10).wwww);r10.xz=nativeValue125.xz;
vec4 nativeValue126=fma((r10).xxzx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x00000000u)));r10.xz=nativeValue126.xz;
vec4 nativeValue127=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue127.xy;
vec4 nativeValue128=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue128.xy;
vec4 nativeValue129=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue129.zw;
vec4 nativeValue130=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzwx;r3.w=nativeValue130.w;
vec4 nativeValue131=fma((r3).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r3.w=nativeValue131.w;
vec4 nativeValue132=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue132.w;
vec4 nativeValue133=((r10).xzxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue133.xy;
vec4 nativeValue134=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue134.xy;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue135.zw;
vec4 nativeValue136=sourceLoad_t1(floatBitsToUint((r12).xyww)).xyzw;r9.x=nativeValue136.x;
vec4 nativeValue137=fma((r9).xxxx,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r9.x=nativeValue137.x;
vec4 nativeValue138=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r9).xxxx);r9.x=nativeValue138.x;
vec4 nativeValue139=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xyzw;r11.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r9.y=nativeValue141.y;
vec4 nativeValue142=inversesqrt((r9).yyyy);r9.y=nativeValue142.y;
vec4 nativeValue143=((r9).yyyy)*((r11).xyzx);r11.xyz=nativeValue143.xyz;
vec4 nativeValue144=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r12.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r12).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r12.xyz=nativeValue145.xyz;
vec4 nativeValue146=vec4(dot(((r12).xyzx).xyz,((r12).xyzx).xyz));r9.y=nativeValue146.y;
vec4 nativeValue147=inversesqrt((r9).yyyy);r9.y=nativeValue147.y;
vec4 nativeValue148=((r9).yyyy)*((r12).xyzx);r12.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r3).wwww)+(-((r9).xxxx));r9.y=nativeValue149.y;
vec4 nativeValue150=vec4(dot(((r11).xyzx).xyz,((r12).xyzx).xyz));r9.w=nativeValue150.w;
vec4 nativeValue151=(-((r9).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue151.w;
vec4 nativeValue152=(-((r9).zzzz))+((r3).wwww);r3.w=nativeValue152.w;
vec4 nativeValue153=(-((r10).wwww))+((r9).xxxx);r9.x=nativeValue153.x;
vec4 nativeValue154=((r3).wwww)*((r9).xxxx);r3.w=nativeValue154.w;
vec4 nativeValue155=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue155.w;
vec4 nativeValue156=uintBitsToFloat(uvec4(lessThan(abs((r9).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r9.y=nativeValue156.y;
vec4 nativeValue157=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r9).yyyy)));r3.w=nativeValue157.w;
vec4 nativeValue158=uintBitsToFloat(uvec4(lessThan((r9).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r9.y=nativeValue158.y;
vec4 nativeValue159=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r9).yyyy)));r3.w=nativeValue159.w;
vec4 nativeValue160=((r1).wwww)+((C_cb0[22]).xxxx);r7.x=nativeValue160.x;
vec4 nativeValue161=((r7).yyzw)/((r10).yyyy);r9.yzw=nativeValue161.yzw;
vec4 nativeValue162=vec4(dot(((r12).xyzx).xyz,((r9).yzwy).xyz));r1.w=nativeValue162.w;
vec4 nativeValue163=fma(-((r1).wwww),(r12).xxyz,(r9).yyzw);r9.yzw=nativeValue163.yzw;
vec4 nativeValue164=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r1.w=nativeValue164.w;
vec4 nativeValue165=inversesqrt((r1).wwww);r1.w=nativeValue165.w;
vec4 nativeValue166=((r1).wwww)*((r9).yyzw);r9.yzw=nativeValue166.yzw;
vec4 nativeValue167=((r0).yyyy)*((r9).yyzw);r9.yzw=nativeValue167.yzw;
vec4 nativeValue168=((r0).wwww)*((r9).yyzw);r10.yzw=nativeValue168.yzw;
vec4 nativeValue169=fma((r10).yyzw,(C_cb0[22]).xxxx,(r3).xxyz);r9.yzw=nativeValue169.yzw;
vec4 nativeValue170=mix((r6).yyzw,(r9).yyzw,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r6.yzw=nativeValue170.yzw;
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.x=nativeValue171.x;
vec4 nativeValue172=mix((r7).yzwx,(r10).yzwx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r10.xyzw=nativeValue172.xyzw;
vec4 nativeValue173=uintBitsToFloat(uvec4(lessThan(abs((r9).xxxx),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r0.y=nativeValue173.y;
vec4 nativeValue174=vec4(dot(((r12).xyzx).xyz,((r7).yzwy).xyz));r0.w=nativeValue174.w;
vec4 nativeValue175=fma(-((r0).wwww),(r12).xxyz,(r7).yyzw);r9.yzw=nativeValue175.yzw;
vec4 nativeValue176=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r1.w=nativeValue176.w;
vec4 nativeValue177=inversesqrt((r1).wwww);r1.w=nativeValue177.w;
vec4 nativeValue178=((r1).wwww)*((r9).yyzw);r9.yzw=nativeValue178.yzw;
vec4 nativeValue179=vec4(dot(((r9).yzwy).xyz,((r7).yzwy).xyz));r1.w=nativeValue179.w;
vec4 nativeValue180=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)));r3.w=nativeValue180.w;
vec4 nativeValue181=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),(r6).xxxx))*0xffffffffu);r0.w=nativeValue181.w;
vec4 nativeValue182=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.w=nativeValue182.w;
vec4 nativeValue183=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3dd79436u,0x3dd79436u,0x3dd79436u,0x3dd79436u))))*0xffffffffu);r1.w=nativeValue183.w;
vec4 nativeValue184=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).wwww)));r0.y=nativeValue184.y;
vec4 nativeValue185=mix((r3).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.w=nativeValue185.w;
vec4 nativeValue186=((r1).wwww)*((r9).yzwy);r7.xyz=nativeValue186.xyz;
vec4 nativeValue187=mix((r10).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r7.xyz=nativeValue187.xyz;
vec4 nativeValue188=(-((r6).yyzw))+((C_cb12[7]).xxyz);r9.yzw=nativeValue188.yzw;
vec4 nativeValue189=vec4(dot(((r9).yzwy).xyz,((r9).yzwy).xyz));r1.w=nativeValue189.w;
vec4 nativeValue190=inversesqrt((r1).wwww);r1.w=nativeValue190.w;
vec4 nativeValue191=((r1).wwww)*((r9).yyzw);r9.yzw=nativeValue191.yzw;
vec4 nativeValue192=(-((r9).xxxx))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r1.w=nativeValue192.w;
vec4 nativeValue193=fma((r9).yzwy,(r1).wwww,(r3).xyzx);r9.xyz=nativeValue193.xyz;
vec4 nativeValue194=fma((r7).xyzx,(C_cb0[22]).xxxx,(r9).xyzx);r9.xyz=nativeValue194.xyz;
vec4 nativeValue195=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r1.w=nativeValue195.w;
vec4 nativeValue196=sqrt((r1).wwww);r1.w=nativeValue196.w;
vec4 nativeValue197=((r1).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r3.w=nativeValue197.w;
vec4 nativeValue198=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue198.w;
vec4 nativeValue199=log2((r3).wwww);r3.w=nativeValue199.w;
vec4 nativeValue200=((r0).zzzz)*((r3).wwww);r0.z=nativeValue200.z;
vec4 nativeValue201=exp2((r0).zzzz);r0.z=nativeValue201.z;
vec4 nativeValue202=(-((r1).xyzx))+((r7).xyzx);r7.xyz=nativeValue202.xyz;
vec4 nativeValue203=fma((r0).zzzz,(r7).xyzx,(r1).xyzx);r7.xyz=nativeValue203.xyz;
vec4 nativeValue204=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.z=nativeValue204.z;
vec4 nativeValue205=sqrt((r0).zzzz);r0.z=nativeValue205.z;
vec4 nativeValue206=((r1).wwww)/((r0).zzzz);r0.z=nativeValue206.z;
vec4 nativeValue207=((r0).zzzz)*((r7).xyzx);r7.xyz=nativeValue207.xyz;
vec4 nativeValue208=mix((r6).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r6.xyz=nativeValue208.xyz;
vec4 nativeValue209=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue209.y;
vec4 nativeValue210=mix((r6).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r8.xyz=nativeValue210.xyz;
vec4 nativeValue211=mix((r7).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue211.xyz;
vec4 nativeValue212=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue212.x;
uint nativeUavAddress213=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress213<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress213]=(r10).xyzw;
vec4 nativeValue214=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue214.xyzw;
uint nativeUavAddress215=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress215<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress215]=(r8).xyzw;
uint nativeUavAddress216=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress216<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress216]=(r4).xyzw;
uint nativeUavAddress217=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress217<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress217]=(r5).xyzw;
uint nativeUavAddress218=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress218<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress218]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
