#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[142];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.y=nativeValue10.y;
vec4 nativeValue11=((r1).yyyy)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=((r0).wwww)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x300ae45cu,0x00000000u)));r3.yz=nativeValue32.yz;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x2e2e45c3u,0x2e2e45c3u,0x2e2e45c3u,0x2e2e45c3u)),uintBitsToFloat(uvec4(0xbfab9179u,0xbfab9179u,0xbfab9179u,0xbfab9179u)));r0.w=nativeValue33.w;
vec4 nativeValue34=((r3).yyyy)*((r3).yyyy);r3.w=nativeValue34.w;
vec4 nativeValue35=sourceSat(fma((r0).wwww,(r3).wwww,(r3).zzzz));r0.w=nativeValue35.w;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue36.w;
vec4 nativeValue37=((r3).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2d8d3e0cu)));r2.zw=nativeValue37.zw;
vec4 nativeValue38=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f666666u,0x2f7df666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3dcccccdu,0xbd79e27au)));r3.zw=nativeValue38.zw;
vec4 nativeValue39=((r0).wwww)*((r3).zzzz);r0.w=nativeValue39.w;
vec4 nativeValue40=((r2).zzzz)*((r2).zzzz);r3.z=nativeValue40.z;
vec4 nativeValue41=fma((r3).wwww,(r3).zzzz,(r2).wwww);r3.z=nativeValue41.z;
vec4 nativeValue42=sourceMax((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.z=nativeValue42.z;
vec4 nativeValue43=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3eccccccu,0x3eccccccu,0x3eccccccu,0x3eccccccu)),uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r1.z=nativeValue43.z;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.z=nativeValue44.z;
vec4 nativeValue45=intBitsToFloat(sourceFtoi((r3).zzzz));r3.z=nativeValue45.z;
vec4 nativeValue46=((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma(-((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot((-((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz));r3.w=nativeValue48.w;
vec4 nativeValue49=-((r3).wwww);r5.w=nativeValue49.w;
vec4 nativeValue50=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx,(r4).xyzx);r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzw);r4.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r4).zxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3ee87171u,0x00000000u,0x3ee87171u)));r5.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma(-((r4).yzxy),uintBitsToFloat(uvec4(0x3ee87171u,0x00000000u,0x00000000u,0x00000000u)),(r5).xyzx);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=-((r5).wwww);r6.w=nativeValue55.w;
vec4 nativeValue56=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f641901u,0x3f641901u,0x3f641901u,0x00000000u)),(r5).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r4).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ee87171u,0x3f641901u)),(r6).xyzw);r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r3).z)+32]).zxyz);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((C_cb9[int(floatBitsToInt(r3).z)+32]).xyzx).xyz,((r4).xyzx).xyz));r3.w=nativeValue60.w;
vec4 nativeValue61=-((r3).wwww);r6.w=nativeValue61.w;
vec4 nativeValue62=fma((C_cb9[int(floatBitsToInt(r3).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r3).z)+32]).xyzw,(r6).xyzw);r4.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f4ccccdu,0x2f4ccccdu,0x2f4ccccdu,0x2f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r3.x=nativeValue64.x;
vec4 nativeValue65=((r3).xxxx)*(uintBitsToFloat(uvec4(0x41200000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=(-((r4).zxyx))*((r5).zzxx);r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma(-((r5).zxzz),-((r4).yzxy),(r6).xyzx);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=-((r6).wwww);r7.w=nativeValue68.w;
vec4 nativeValue69=((r4).wwww)*((r5).xyzx);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue70.w;
vec4 nativeValue71=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r4).zxyz)*((r5).yzxy);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r4).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r4).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r5).wwww,(r4).xyzx,(r5).xyzx);r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r5).xxyz)+((C_cb9[int(floatBitsToInt(r3).z)+0]).xxyz);r3.xzw=nativeValue76.xzw;
vec4 nativeValue77=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue77.z;
vec4 nativeValue78=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue78.z;
vec4 nativeValue79=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30c90fdbu,0x40c00000u)));r0.zw=nativeValue79.zw;
vec4 nativeAngle80=(r0).zzzz;
vec4 nativeValue80=sin(nativeAngle80);r5.x=nativeValue80.x;
vec4 nativeValue81=cos(nativeAngle80);r6.x=nativeValue81.x;
vec4 nativeValue82=((r0).wwww)*((r5).xxxx);r5.y=nativeValue82.y;
vec4 nativeValue83=((r0).wwww)*((r6).xxxx);r5.z=nativeValue83.z;
vec4 nativeValue84=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue86.z;
vec4 nativeValue87=-((r0).zzzz);r6.w=nativeValue87.w;
vec4 nativeValue88=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue89.w;
vec4 nativeValue90=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r7).xyzx));r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue97.z;
vec4 nativeValue98=-((r0).zzzz);r8.w=nativeValue98.w;
vec4 nativeValue99=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r7).xyzx);r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=fma((r4).wwww,(r7).xyzw,(r8).xyzw);r4.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r3).wxzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r3).zwxz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r3).xzwx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue104.z;
vec4 nativeValue105=-((r0).zzzz);r7.w=nativeValue105.w;
vec4 nativeValue106=((r3).xzwx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue107.w;
vec4 nativeValue108=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r7).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r3.xzw=nativeValue109.xzw;
vec4 nativeValue110=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r7).zzxy,-((r3).xxzw));r3.xzw=nativeValue110.xzw;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xxyz,(r3).xxzw);r3.xzw=nativeValue111.xzw;
vec4 nativeValue112=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r3).xxzw);r0.yzw=nativeValue112.yzw;
vec4 nativeValue113=((r0).yyzw)+(-((r6).xxyz));r0.yzw=nativeValue113.yzw;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue114.xw;
vec4 nativeValue115=(-((r4).yyzx))*((r5).zzwy);r3.xzw=nativeValue115.xzw;
vec4 nativeValue116=fma((r5).yzwy,-((r4).zxyz),-((r3).xzwx));r6.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r5).yzyy).xy,(-((r4).yzyy)).xy));r3.x=nativeValue117.x;
vec4 nativeValue118=-((r3).xxxx);r6.w=nativeValue118.w;
vec4 nativeValue119=fma((r4).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r4).zzxy)*((r5).yyzx);r3.xzw=nativeValue120.xzw;
vec4 nativeValue121=fma((r4).yyzx,(r5).zzxy,-((r3).xxzw));r3.xzw=nativeValue121.xzw;
vec4 nativeValue122=fma((r4).wwww,(r5).xxyz,(r3).xxzw);r3.xzw=nativeValue122.xzw;
vec4 nativeValue123=fma((r5).wwww,(r4).xxyz,(r3).xxzw);r3.xzw=nativeValue123.xzw;
vec4 nativeValue124=((r0).yzwy)+((r3).xzwx);r4.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r4).yyyy)*((C_cb12[1]).xxyw);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((C_cb12[0]).xxyw,(r4).xxxx,(r0).yyzw);r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((C_cb12[2]).xxyw,(r4).zzzz,(r0).yyzw);r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=((r0).yyzw)+((C_cb12[3]).xxyw);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r0).yyzy)/((r0).wwww);r0.yz=nativeValue129.yz;
vec4 nativeValue130=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue130.yz;
vec4 nativeValue131=((r0).yyzy)*((C_cb12[12]).xxyx);r0.yz=nativeValue131.yz;
vec4 nativeValue132=intBitsToFloat(sourceFtoi((r0).yzyy));r5.xy=nativeValue132.xy;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.zw=nativeValue133.zw;
vec4 nativeValue134=sourceLoad_t0(floatBitsToUint((r5).xyzw)).yxzw;r0.y=nativeValue134.y;
vec4 nativeValue135=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue135.y;
vec4 nativeValue136=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue136.y;
vec4 nativeValue137=(-((r0).wwww))+((r0).yyyy);r0.y=nativeValue137.y;
vec4 nativeValue138=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue138.z;
vec4 nativeValue139=uintBitsToFloat(uvec4(lessThan((r0).yyyy,(C_cb0[141]).xxxx))*0xffffffffu);r0.y=nativeValue139.y;
vec4 nativeValue140=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).zzzz)));r0.y=nativeValue140.y;
vec4 nativeValue141=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r5.w=nativeValue141.w;
vec4 nativeValue142=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue142.y;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue143.x;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue144.xyz;
uint nativeUavAddress145=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r5).xyzw;
vec4 nativeValue146=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue147.w;
uint nativeUavAddress148=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r4).xyzw;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue149.x;
vec4 nativeValue150=(r3).yyyy;r1.w=nativeValue150.w;
uint nativeUavAddress151=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r1).xyzw;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue152.w;
uint nativeUavAddress153=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
