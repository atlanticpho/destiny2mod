#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[177];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}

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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat((r2).xyyx);r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r5).xxxz)*(uintBitsToFloat(uvec4(0x40490fdau,0x00000000u,0x00000000u,0x40147ae1u)));r5.xw=nativeValue16.xw;
vec4 nativeAngle17=(r5).xxxx;
vec4 nativeValue17=sin(nativeAngle17);r5.x=nativeValue17.x;
vec4 nativeValue18=cos(nativeAngle17);r6.x=nativeValue18.x;
vec4 nativeValue19=((r5).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy));r6.yzw=nativeValue20.yzw;
vec4 nativeValue21=fma(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx),(C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy,-((r6).yyzw));r6.yzw=nativeValue21.yzw;
vec4 nativeValue22=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r5.x=nativeValue22.x;
vec4 nativeValue23=-((r5).xxxx);r8.w=nativeValue23.w;
vec4 nativeValue24=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r6).yzwy);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw);r9.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r7).zzxx)*((r8).zxyx);r9.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=fma(-((r7).zzxz),(r8).yyzx,(r9).xxyz);r6.yzw=nativeValue28.yzw;
vec4 nativeValue29=-((r9).wwww);r9.w=nativeValue29.w;
vec4 nativeValue30=fma((r6).xxxx,(r8).xyzx,(r6).yzwy);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=(r6).xxxx;r7.w=nativeValue31.w;
vec4 nativeValue32=fma((r8).wwww,(r7).xyzw,(r9).xyzw);r6.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz,((r6).xyzx).xyz));r5.x=nativeValue35.x;
vec4 nativeValue36=-((r5).xxxx);r8.w=nativeValue36.w;
vec4 nativeValue37=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r6).xyzx,(r7).xyzx);r8.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw,(r8).xyzw);r6.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r6).yzxy)*(uintBitsToFloat(uvec4(0xc0200000u,0x3f000000u,0x80000000u,0x00000000u)));r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r6).zxyz,uintBitsToFloat(uvec4(0x80000000u,0xc0200000u,0x3f000000u,0x00000000u)),-((r7).xyzx));r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot((uintBitsToFloat(uvec4(0xbf000000u,0x40200000u,0x00000000u,0x00000000u))).xy,(-((r6).xzxx)).xy));r5.x=nativeValue41.x;
vec4 nativeValue42=-((r5).xxxx);r7.w=nativeValue42.w;
vec4 nativeValue43=fma((r6).wwww,uintBitsToFloat(uvec4(0xbf000000u,0x00000000u,0x40200000u,0x00000000u)),(r7).xyzw);r7.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r6).zxyz)*((r7).yzxy);r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r6).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r6).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r7).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r6).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=sourceSat((r4).wwww);r5.x=nativeValue49.x;
vec4 nativeValue50=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3d66b1e6u,0x41357bbfu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc1257bbfu,0x00000000u,0x00000000u)));r7.xy=nativeValue50.xy;
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f6a9867u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=fract((r8).xyzx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r7).xyxx)*((r8).xyxx);r7.xy=nativeValue57.xy;
vec4 nativeValue58=((r7).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue58.xy;
vec4 nativeValue59=((r7).yyyy)+((r7).xxxx);r5.x=nativeValue59.x;
vec4 nativeValue60=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx);r5.x=nativeValue60.x;
vec4 nativeValue61=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).xxxx));r5.x=nativeValue61.x;
vec4 nativeValue62=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r5.x=nativeValue62.x;
vec4 nativeValue63=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3ea3d70au,0x3ea3d70au,0x3ea3d70au,0x3ea3d70au)),uintBitsToFloat(uvec4(0xbfd1eb85u,0xbfd1eb85u,0xbfd1eb85u,0xbfd1eb85u)));r5.y=nativeValue63.y;
vec4 nativeValue64=((r5).zzzz)*((r5).zzzz);r5.z=nativeValue64.z;
vec4 nativeValue65=sourceSat(fma((r5).yyyy,(r5).zzzz,(r5).wwww));r5.y=nativeValue65.y;
vec4 nativeValue66=fma((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbe800000u,0x3e800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u)));r5.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r5).wyzw)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r5).zwyz,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r7).xyzx));r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r5).yzyy).xy,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyxx)).xy));r6.w=nativeValue69.w;
vec4 nativeValue70=-((r6).wwww);r7.w=nativeValue70.w;
vec4 nativeValue71=((r5).yzwy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r8.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue72.w;
vec4 nativeValue73=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zzxy);r5.yzw=nativeValue74.yzw;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yyzx,(r7).zzxy,-((r5).yyzw));r5.yzw=nativeValue75.yzw;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r7).xxyz,(r5).yyzw);r5.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xxyz,(r5).yyzw);r5.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r5).yyzw)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xxyz);r5.yzw=nativeValue78.yzw;
vec4 nativeValue79=sourceSat((r1).wwww);r0.w=nativeValue79.w;
vec4 nativeValue80=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x441e469cu,0x417f8180u,0x3fb9b5e1u)),uintBitsToFloat(uvec4(0x00000000u,0xc2c7f110u,0xc1279530u,0xc025f9a0u)));r7.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((r0).wwww,uintBitsToFloat(uvec4(0x4184a764u,0x40ffd076u,0x40684029u,0x400c8fa8u)),uintBitsToFloat(uvec4(0x00000000u,0x3d4f9c20u,0x3dfb7bf2u,0x3e574b40u)));r8.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e1da09du,0xbe9693c0u,0x3fc14489u,0x3efe4b88u)),uintBitsToFloat(uvec4(0xbf785c25u,0x3e457ffau,0x3e9ddfa8u,0x3f1ac83fu)));r9.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r0).wwww)*((r0).wwww);r6.w=nativeValue83.w;
vec4 nativeValue84=fma((r7).xyzw,(r6).wwww,(r8).xyzw);r7.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((r9).xyxx,(r6).wwww,(r9).zwzz);r8.xy=nativeValue85.xy;
vec4 nativeValue86=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3bb60f1bu,0x3d638eb0u,0x3e4ccccdu))))*0xffffffffu);r9.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r9).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r9.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x3edb05b8u,0x3f5ddde3u,0x3f800000u,0x00000000u))))*0xffffffffu);r10.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r10).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue89.xyw;
vec4 nativeValue90=((r9).yzwy)+((r9).xyzx);r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=fract((r9).xyzx);r9.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r7).xyzx)*((r9).xyzx);r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r11).ywwy)+((r11).xywx);r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r9).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue97.xyz;
vec4 nativeValue98=fract((r9).xyzx);r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r8).xyxx)*((r9).xyxx);r8.xy=nativeValue99.xy;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue100.w;
vec4 nativeValue101=((r7).xyxx)*((r0).wwww);r7.xy=nativeValue101.xy;
vec4 nativeValue102=((r8).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue102.xy;
vec4 nativeValue103=((r7).yyyy)+((r7).xxxx);r6.w=nativeValue103.w;
vec4 nativeValue104=fma((r0).wwww,(r7).zzzz,(r6).wwww);r0.w=nativeValue104.w;
vec4 nativeValue105=fma((r7).wwww,(r9).wwww,(r0).wwww);r0.w=nativeValue105.w;
vec4 nativeValue106=((r8).yyyy)+((r8).xxxx);r6.w=nativeValue106.w;
vec4 nativeValue107=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).wwww);r6.w=nativeValue107.w;
vec4 nativeValue108=fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).wwww);r6.w=nativeValue108.w;
vec4 nativeValue109=sourceSat(mix((r0).wwww,(r6).wwww,notEqual(floatBitsToUint((r10).xxxx),uvec4(0u))));r0.w=nativeValue109.w;
vec4 nativeValue110=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.w=nativeValue110.w;
vec4 nativeValue111=((r0).yyyy)+((r1).wwww);r7.w=nativeValue111.w;
vec4 nativeValue112=((r5).zzzz)*((C_cb0[26]).xyzx);r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((C_cb0[25]).xyzx,(r5).yyyy,(r8).xyzx);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((C_cb0[27]).xxyz,(r5).wwww,(r8).xxyz);r5.yzw=nativeValue114.yzw;
vec4 nativeValue115=((r5).yyzw)+((C_cb0[28]).xxyz);r5.yzw=nativeValue115.yzw;
vec4 nativeValue116=(-((r3).xxyz))+((r5).yyzw);r5.yzw=nativeValue116.yzw;
vec4 nativeValue117=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r0.y=nativeValue117.y;
vec4 nativeValue118=sqrt((r0).yyyy);r1.w=nativeValue118.w;
vec4 nativeValue119=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.w=nativeValue119.w;
vec4 nativeValue120=inversesqrt(abs((r1).wwww));r6.w=nativeValue120.w;
vec4 nativeValue121=((r6).wwww)*((C_cb0[22]).xxxx);r6.w=nativeValue121.w;
vec4 nativeValue122=((r6).wwww)*(uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r6.w=nativeValue122.w;
vec4 nativeValue123=inversesqrt((r0).yyyy);r0.y=nativeValue123.y;
vec4 nativeValue124=((r0).yyyy)*((r5).yyzw);r5.yzw=nativeValue124.yzw;
vec4 nativeValue125=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).wwww))*0xffffffffu);r0.y=nativeValue125.y;
vec4 nativeValue126=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue126.w;
vec4 nativeValue127=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r1).wwww)));r0.y=nativeValue127.y;
vec4 nativeValue128=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue128.y;
vec4 nativeValue129=((r0).yyyy)*((r5).yyzw);r5.yzw=nativeValue129.yzw;
vec4 nativeValue130=fma((r5).yyzw,(r6).wwww,(r1).xxyz);r5.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r5).xxxx)*((r8).xyzx);r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=(uintBitsToFloat(uvec4(0xbf949a79u,0xbf949a79u,0xbf949a79u,0xbf949a79u)))*((C_cb0[22]).xxxx);r0.y=nativeValue135.y;
vec4 nativeValue136=exp2((r0).yyyy);r0.y=nativeValue136.y;
vec4 nativeValue137=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue137.y;
vec4 nativeValue138=fma(-((r8).xyzx),(r5).xxxx,(r5).yzwy);r5.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r0).yyyy,(r5).xyzx,(r9).xyzx);r5.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r6).yyyy)*((C_cb0[26]).xyzx);r8.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((C_cb0[25]).xyxz,(r6).xxxx,(r8).xyxz);r6.xyw=nativeValue141.xyw;
vec4 nativeValue142=fma((C_cb0[27]).xyzx,(r6).zzzz,(r6).xywx);r6.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r6).xyzx)+((C_cb0[28]).xyzx);r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=(-((r3).xyzx))+((r6).xyzx);r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.y=nativeValue145.y;
vec4 nativeValue146=sqrt((r0).yyyy);r1.w=nativeValue146.w;
vec4 nativeValue147=log2((r1).wwww);r1.w=nativeValue147.w;
vec4 nativeValue148=((r1).wwww)*(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r1.w=nativeValue148.w;
vec4 nativeValue149=exp2((r1).wwww);r1.w=nativeValue149.w;
vec4 nativeValue150=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue150.w;
vec4 nativeValue151=((r1).wwww)*((C_cb0[22]).xxxx);r1.w=nativeValue151.w;
vec4 nativeValue152=((r1).wwww)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.w=nativeValue152.w;
vec4 nativeValue153=inversesqrt((r0).yyyy);r0.y=nativeValue153.y;
vec4 nativeValue154=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r6).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue155.xyz;
vec4 nativeValue156=(-((r3).yxyy))+((C_cb0[166]).yxyy);r6.xy=nativeValue156.xy;
vec4 nativeValue157=((r6).xyxx)*((C_cb0[166]).wzww);r6.xy=nativeValue157.xy;
vec4 nativeValue158=textureLod(C_t2_s2,((r6).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=textureLod(C_t3_s2,((r6).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r6.xyz=nativeValue159.xyz;
vec4 nativeValue160=sourceMax((r6).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue160.y;
vec4 nativeValue161=((r8).xyzw)/((r0).yyyy);r8.xyzw=nativeValue161.xyzw;
vec4 nativeValue162=((r6).yyyy)/((r0).yyyy);r0.y=nativeValue162.y;
vec4 nativeValue163=(-((r3).xxyz))+((r8).xxyz);r6.yzw=nativeValue163.yzw;
vec4 nativeValue164=vec4(dot(((r6).yzwy).xyz,((r6).yzwy).xyz));r1.w=nativeValue164.w;
vec4 nativeValue165=sqrt((r1).wwww);r1.w=nativeValue165.w;
vec4 nativeValue166=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue166.w;
vec4 nativeValue167=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r5.w=nativeValue167.w;
vec4 nativeValue168=((r1).wwww)/((r5).wwww);r5.w=nativeValue168.w;
vec4 nativeValue169=sourceMin((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue169.w;
vec4 nativeValue170=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue170.w;
vec4 nativeValue171=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue171.y;
vec4 nativeValue172=log2((r5).wwww);r5.w=nativeValue172.w;
vec4 nativeValue173=((r0).yyyy)*((r5).wwww);r0.y=nativeValue173.y;
vec4 nativeValue174=exp2((r0).yyyy);r0.y=nativeValue174.y;
vec4 nativeValue175=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue175.y;
vec4 nativeValue176=((r6).yzwy)/((r1).wwww);r6.xyz=nativeValue176.xyz;
vec4 nativeValue177=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((r6).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue178.xyz;
vec4 nativeValue179=(-((r5).xyzx))+((r1).xyzx);r1.xyz=nativeValue179.xyz;
vec4 nativeValue180=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x00000000u)),(r5).xyzx);r1.xyz=nativeValue180.xyz;
vec4 nativeValue181=((C_cb0[174]).xxxx)*((C_cb0[175]).xyzx);r5.xyz=nativeValue181.xyz;
vec4 nativeValue182=fma((r5).xyzx,uintBitsToFloat(uvec4(0xbb449ba6u,0xbb449ba6u,0xbb449ba6u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue182.xyz;
vec4 nativeValue183=sourceSat(((r0).wwww)*((C_cb0[176]).xxxx));r0.y=nativeValue183.y;
vec4 nativeValue184=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue184.y;
vec4 nativeValue185=((r0).yyyy)*((r1).xyzx);r7.xyz=nativeValue185.xyz;
vec4 nativeValue186=fma((r7).xyzx,(C_cb0[146]).xxxx,(r3).xyzx);r3.xyz=nativeValue186.xyz;
vec4 nativeValue187=((r3).wwww)*((C_cb0[176]).xxxx);r0.y=nativeValue187.y;
vec4 nativeValue188=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue188.x;
uint nativeUavAddress189=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r7).xyzw;
vec4 nativeValue190=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue190.yzw;
uint nativeUavAddress191=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress191<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress191]=(r3).xyzw;
uint nativeUavAddress192=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r4).xyzw;
vec4 nativeValue193=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue193.zw;
uint nativeUavAddress194=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress194<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress194]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
