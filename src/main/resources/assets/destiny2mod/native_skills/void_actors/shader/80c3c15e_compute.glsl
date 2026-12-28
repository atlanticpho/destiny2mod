#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=intBitsToFloat(sourceFtoi((r0).yyzy));r0.yz=nativeValue7.yz;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue8.y;
vec4 nativeValue9=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.z=nativeValue10.z;
vec4 nativeValue11=((r1).zzzz)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue12.z;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint((r0).wwww)));r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.z=nativeValue19.z;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue22.z;
vec4 nativeValue23=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue25.x;
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue26.y;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue29.z;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=sourceSat((C_cb0[3]).xxxx);r3.y=nativeValue32.y;
vec4 nativeValue33=fma((r3).yyyy,uintBitsToFloat(uvec4(0x4970f0f1u,0x4970f0f1u,0x4970f0f1u,0x4970f0f1u)),uintBitsToFloat(uvec4(0xc8ea7914u,0xc8ea7914u,0xc8ea7914u,0xc8ea7914u)));r3.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x3ef9209fu,0x3ef920c0u,0x3f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r4).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r4.xyw=nativeValue35.xyw;
vec4 nativeValue36=((r4).yyyw)+((r4).xxxy);r3.yw=nativeValue36.yw;
vec4 nativeValue37=((r3).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r3.yw=nativeValue37.yw;
vec4 nativeValue38=((r3).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r3.yw=nativeValue38.yw;
vec4 nativeValue39=fract((r3).yywy);r4.yz=nativeValue39.yz;
vec4 nativeValue40=((r3).zzzz)*((r4).yyyy);r4.x=nativeValue40.x;
vec4 nativeValue41=((r4).xxzx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r3.yz=nativeValue41.yz;
vec4 nativeValue42=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r3).yyyy));r3.y=nativeValue43.y;
vec4 nativeValue44=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc1700000u,0xc1700000u,0xc1700000u,0xc1700000u)),uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r3.y=nativeValue44.y;
vec4 nativeValue45=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x00000000u,0x2f96e6c9u)));r2.xw=nativeValue45.xw;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f19999au,0x2e3b167fu)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ecccccdu,0xbeb92663u)));r3.zw=nativeValue46.zw;
vec4 nativeValue47=((r3).zzzz)*((r3).yyyy);r3.y=nativeValue47.y;
vec4 nativeValue48=sourceSat((uintBitsToFloat(uvec4(0x41055556u,0x41055556u,0x41055556u,0x41055556u)))*((C_cb0[4]).zzzz));r3.z=nativeValue48.z;
vec4 nativeValue49=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.z=nativeValue49.z;
vec4 nativeValue50=((r2).xxxx)*((r2).xxxx);r4.x=nativeValue50.x;
vec4 nativeValue51=sourceSat(fma((r3).wwww,(r4).xxxx,(r2).wwww));r3.w=nativeValue51.w;
vec4 nativeValue52=((r3).wwww)*((r3).zzzz);r3.w=nativeValue52.w;
vec4 nativeValue53=((r3).wwww)*(uintBitsToFloat(uvec4(0x41480000u,0x41480000u,0x41480000u,0x41480000u)));r3.w=nativeValue53.w;
vec4 nativeValue54=((r3).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2d8d3e0cu,0x00000000u)));r4.yz=nativeValue54.yz;
vec4 nativeValue55=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f7df666u,0x2f7df666u,0x2f7df666u,0x2f7df666u)),uintBitsToFloat(uvec4(0xbd79e27au,0xbd79e27au,0xbd79e27au,0xbd79e27au)));r3.x=nativeValue55.x;
vec4 nativeValue56=((r4).yyyy)*((r4).yyyy);r4.w=nativeValue56.w;
vec4 nativeValue57=fma((r3).xxxx,(r4).wwww,(r4).zzzz);r3.x=nativeValue57.x;
vec4 nativeValue58=sourceMax((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.x=nativeValue58.x;
vec4 nativeValue59=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.x=nativeValue59.x;
vec4 nativeValue60=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r1.w=nativeValue60.w;
vec4 nativeValue61=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.x=nativeValue61.x;
vec4 nativeValue62=intBitsToFloat(sourceFtoi((r3).xxxx));r3.x=nativeValue62.x;
vec4 nativeValue63=((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r3).x)+32]).zxyz));r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma(-((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).x)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot((-((C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx).xyz));r4.z=nativeValue65.z;
vec4 nativeValue66=-((r4).zzzz);r6.w=nativeValue66.w;
vec4 nativeValue67=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r3).x)+32]).xyzw);r5.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r5).zxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3ee87171u,0x00000000u,0x3ee87171u)));r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma(-((r5).yzxy),uintBitsToFloat(uvec4(0x3ee87171u,0x00000000u,0x00000000u,0x00000000u)),(r6).xyzx);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=-((r6).wwww);r7.w=nativeValue72.w;
vec4 nativeValue73=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3f641901u,0x3f641901u,0x3f641901u,0x00000000u)),(r6).xyzx);r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ee87171u,0x3f641901u)),(r7).xyzw);r5.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r3).x)+32]).zxyz);r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((C_cb9[int(floatBitsToInt(r3).x)+32]).xyzx).xyz,((r5).xyzx).xyz));r4.z=nativeValue77.z;
vec4 nativeValue78=-((r4).zzzz);r7.w=nativeValue78.w;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r3).x)+32]).wwww,(r5).xyzx,(r6).xyzx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r3).x)+32]).xyzw,(r7).xyzw);r5.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r0).wwww)*(uintBitsToFloat(uvec4(0x300ae45cu,0x300ae45cu,0x300ae45cu,0x300ae45cu)));r4.z=nativeValue81.z;
vec4 nativeValue82=fma((r0).wwww,uintBitsToFloat(uvec4(0x2e2e45c3u,0x2e2e45c3u,0x2e2e45c3u,0x2e2e45c3u)),uintBitsToFloat(uvec4(0xbfab9179u,0xbfab9179u,0xbfab9179u,0xbfab9179u)));r0.w=nativeValue82.w;
vec4 nativeValue83=sourceSat(fma((r0).wwww,(r4).xxxx,(r4).zzzz));r0.w=nativeValue83.w;
vec4 nativeValue84=((r0).wwww)*((r3).zzzz);r0.w=nativeValue84.w;
vec4 nativeValue85=((r0).wwww)*(uintBitsToFloat(uvec4(0x41a00000u,0x00000000u,0x00000000u,0x00000000u)));r4.xzw=nativeValue85.xzw;
vec4 nativeValue86=(-((r5).zxyx))*((r4).wwxx);r6.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma(-((r4).wxww),-((r5).yzxy),(r6).xyzx);r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=-((r6).wwww);r7.w=nativeValue88.w;
vec4 nativeValue89=((r4).xzwx)*((r5).wwww);r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue90.w;
vec4 nativeValue91=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r5).zzxy)*((r6).yyzx);r4.xzw=nativeValue92.xzw;
vec4 nativeValue93=fma((r5).yyzx,(r6).zzxy,-((r4).xxzw));r4.xzw=nativeValue93.xzw;
vec4 nativeValue94=fma((r5).wwww,(r6).xxyz,(r4).xxzw);r4.xzw=nativeValue94.xzw;
vec4 nativeValue95=fma((r6).wwww,(r5).xxyz,(r4).xxzw);r4.xzw=nativeValue95.xzw;
vec4 nativeValue96=((r4).xxzw)+((C_cb9[int(floatBitsToInt(r3).x)+0]).xxyz);r4.xzw=nativeValue96.xzw;
vec4 nativeValue97=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue97.z;
vec4 nativeValue98=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue98.w;
vec4 nativeValue99=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue99.w;
vec4 nativeAngle100=(r0).wwww;
vec4 nativeValue100=sin(nativeAngle100);r3.x=nativeValue100.x;
vec4 nativeValue101=cos(nativeAngle100);r6.x=nativeValue101.x;
vec4 nativeValue102=((r3).wwww)*((r3).xxxx);r7.y=nativeValue102.y;
vec4 nativeValue103=((r3).wwww)*((r6).xxxx);r7.z=nativeValue103.z;
vec4 nativeValue104=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue104.z;
vec4 nativeValue105=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue105.w;
vec4 nativeValue106=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue106.z;
vec4 nativeValue107=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue107.z;
vec4 nativeValue108=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f860a96u,0x30c90fdbu)));r0.zw=nativeValue108.zw;
vec4 nativeAngle109=(r0).zzzz;
vec4 nativeValue109=sin(nativeAngle109);r3.x=nativeValue109.x;
vec4 nativeValue110=cos(nativeAngle109);r6.x=nativeValue110.x;
vec4 nativeAngle111=(r0).wwww;
vec4 nativeValue111=sin(nativeAngle111);r8.x=nativeValue111.x;
vec4 nativeValue112=cos(nativeAngle111);r9.x=nativeValue112.x;
vec4 nativeValue113=((r3).xxxx)*((r8).xxxx);r6.y=nativeValue113.y;
vec4 nativeValue114=((r3).xxxx)*((r9).xxxx);r6.z=nativeValue114.z;
vec4 nativeValue115=((r3).yyyy)*((r6).xyzx);r3.xyz=nativeValue115.xyz;
vec4 nativeValue116=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue118.z;
vec4 nativeValue119=-((r0).zzzz);r6.w=nativeValue119.w;
vec4 nativeValue120=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue121.w;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r6).xyzw);r6.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.z=nativeValue129.z;
vec4 nativeValue130=-((r0).zzzz);r9.w=nativeValue130.w;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r8).xyzx);r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=fma((r5).wwww,(r8).xyzw,(r9).xyzw);r5.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r4).wxzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r4).zwxz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot(((r4).xzwx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue136.z;
vec4 nativeValue137=-((r0).zzzz);r8.w=nativeValue137.w;
vec4 nativeValue138=((r4).xzwx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r9.xyz=nativeValue138.xyz;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue139.w;
vec4 nativeValue140=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r8).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r4.xzw=nativeValue141.xzw;
vec4 nativeValue142=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r8).zzxy,-((r4).xxzw));r4.xzw=nativeValue142.xzw;
vec4 nativeValue143=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xxyz,(r4).xxzw);r4.xzw=nativeValue143.xzw;
vec4 nativeValue144=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r4).xxzw);r4.xzw=nativeValue144.xzw;
vec4 nativeValue145=((r4).xxzw)+(-((r6).xxyz));r4.xzw=nativeValue145.xzw;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue146.xw;
vec4 nativeValue147=(-((r5).yzxy))*((r7).zwyz);r6.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r7).yzwy,-((r5).zxyz),-((r6).xyzx));r6.xyz=nativeValue148.xyz;
vec4 nativeValue149=vec4(dot(((r7).yzyy).xy,(-((r5).yzyy)).xy));r0.z=nativeValue149.z;
vec4 nativeValue150=-((r0).zzzz);r6.w=nativeValue150.w;
vec4 nativeValue151=fma((r5).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=((r5).zxyz)*((r6).yzxy);r7.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r5).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r5).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r6).wwww,(r5).xyzx,(r6).xyzx);r6.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r4).xzwx)+((r6).xyzx);r6.xyz=nativeValue156.xyz;
vec4 nativeValue157=((r3).zzxy)*(-((r5).yyzx));r4.xzw=nativeValue157.xzw;
vec4 nativeValue158=fma((r3).yzxy,-((r5).zxyz),-((r4).xzwx));r7.xyz=nativeValue158.xyz;
vec4 nativeValue159=vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz));r0.z=nativeValue159.z;
vec4 nativeValue160=-((r0).zzzz);r7.w=nativeValue160.w;
vec4 nativeValue161=((r3).xyzx)*((r5).wwww);r3.xyz=nativeValue161.xyz;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue162.w;
vec4 nativeValue163=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=((r3).yyzx)*((r5).zzxy);r4.xzw=nativeValue164.xzw;
vec4 nativeValue165=fma((r5).yyzx,(r3).zzxy,-((r4).xxzw));r4.xzw=nativeValue165.xzw;
vec4 nativeValue166=fma((r5).wwww,(r3).xyzx,(r4).xzwx);r3.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r3).wwww,(r5).xyzx,(r3).xyzx);r3.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r6).yyyy)*((C_cb12[1]).xxyw);r4.xzw=nativeValue168.xzw;
vec4 nativeValue169=fma((C_cb12[0]).xxyw,(r6).xxxx,(r4).xxzw);r4.xzw=nativeValue169.xzw;
vec4 nativeValue170=fma((C_cb12[2]).xxyw,(r6).zzzz,(r4).xxzw);r4.xzw=nativeValue170.xzw;
vec4 nativeValue171=((r4).xxzw)+((C_cb12[3]).xxyw);r4.xzw=nativeValue171.xzw;
vec4 nativeValue172=((r4).xxxz)/((r4).wwww);r0.zw=nativeValue172.zw;
vec4 nativeValue173=fma((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue173.zw;
vec4 nativeValue174=((r0).zzzw)*((C_cb12[12]).xxxy);r0.zw=nativeValue174.zw;
vec4 nativeValue175=intBitsToFloat(sourceFtoi((r0).zwzz));r5.xy=nativeValue175.xy;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.zw=nativeValue176.zw;
vec4 nativeValue177=sourceLoad_t0(floatBitsToUint((r5).xyzw)).yzxw;r0.z=nativeValue177.z;
vec4 nativeValue178=fma((r0).zzzz,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.z=nativeValue178.z;
vec4 nativeValue179=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue179.z;
vec4 nativeValue180=(-((r4).wwww))+((r0).zzzz);r0.z=nativeValue180.z;
vec4 nativeValue181=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).zzzz))*0xffffffffu);r0.w=nativeValue181.w;
vec4 nativeValue182=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))))*0xffffffffu);r0.z=nativeValue182.z;
vec4 nativeValue183=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).wwww)));r0.z=nativeValue183.z;
vec4 nativeValue184=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r6.w=nativeValue184.w;
vec4 nativeValue185=((r6).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx));r4.xzw=nativeValue185.xzw;
vec4 nativeValue186=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r4).xzwx));r5.xyz=nativeValue186.xyz;
vec4 nativeValue187=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue187.z;
vec4 nativeValue188=-((r0).zzzz);r5.w=nativeValue188.w;
vec4 nativeValue189=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue189.xyz;
vec4 nativeValue190=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue190.w;
vec4 nativeValue191=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue191.xyzw;
vec4 nativeValue192=((r5).yyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy);r4.xzw=nativeValue192.xzw;
vec4 nativeValue193=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx,(r5).zzxy,-((r4).xxzw));r4.xzw=nativeValue193.xzw;
vec4 nativeValue194=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xxyz,(r4).xxzw);r4.xzw=nativeValue194.xzw;
vec4 nativeValue195=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz,(r4).xxzw);r4.xzw=nativeValue195.xzw;
vec4 nativeValue196=((r4).xxzw)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue196.yzw;
vec4 nativeValue197=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue197.yzw;
vec4 nativeValue198=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue198.y;
vec4 nativeValue199=sqrt((r0).yyyy);r3.w=nativeValue199.w;
vec4 nativeValue200=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue200.y;
vec4 nativeValue201=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue201.x;
uint nativeUavAddress202=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress202<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress202]=(r3).xyzw;
vec4 nativeValue203=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue203.yzw;
uint nativeUavAddress204=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress204<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress204]=(r6).xyzw;
vec4 nativeValue205=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue205.xy;
uint nativeUavAddress206=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress206<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress206]=(r1).xyzw;
vec4 nativeValue207=(r4).yyyy;r2.w=nativeValue207.w;
uint nativeUavAddress208=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress208<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress208]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
