#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};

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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13;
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue30.z;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue34.z;
vec4 nativeValue35=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue37.z;
vec4 nativeValue38=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue39.y;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue40.z;
vec4 nativeValue41=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue42.z;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue43.z;
vec4 nativeValue44=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue44.w;
vec4 nativeValue45=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue45.z;
vec4 nativeValue46=vec4(floatBitsToUint((r0).zzzz));r4.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue47.z;
vec4 nativeValue48=vec4(floatBitsToUint((r0).zzzz));r4.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue49.z;
vec4 nativeValue50=vec4(floatBitsToUint((r0).zzzz));r4.z=nativeValue50.z;
vec4 nativeValue51=((r4).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.z=nativeValue51.z;
vec4 nativeValue52=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue52.z;
vec4 nativeValue53=vec4(floatBitsToUint((r0).zzzz));r4.z=nativeValue53.z;
vec4 nativeValue54=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue54.z;
vec4 nativeValue55=vec4(floatBitsToUint((r0).zzzz));r4.w=nativeValue55.w;
vec4 nativeValue56=((r4).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r6.x=nativeValue56.x;
vec4 nativeValue57=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x30024923u,0x00000000u,0x00000000u)));r7.xy=nativeValue57.xy;
vec4 nativeValue58=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x31000000u,0x2d8560c8u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40e00000u,0xbf8ce853u)));r7.zw=nativeValue58.zw;
vec4 nativeValue59=((r7).xxxx)*((r7).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=sourceSat(fma((r7).wwww,(r0).wwww,(r7).yyyy));r0.w=nativeValue60.w;
vec4 nativeValue61=fma((r0).wwww,uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0x42700000u,0x42700000u,0x42700000u,0x42700000u)));r0.w=nativeValue61.w;
vec4 nativeValue62=((r4).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x00000000u,0x2ed65365u)));r7.yw=nativeValue62.yw;
vec4 nativeValue63=fma((r4).xxxx,uintBitsToFloat(uvec4(0x2efdb5d9u,0x2efdb5d9u,0x2efdb5d9u,0x2efdb5d9u)),uintBitsToFloat(uvec4(0x3dafdb0au,0x3dafdb0au,0x3dafdb0au,0x3dafdb0au)));r4.w=nativeValue63.w;
vec4 nativeValue64=((r7).yyyy)*((r7).yyyy);r8.x=nativeValue64.x;
vec4 nativeValue65=fma((r4).wwww,(r8).xxxx,(r7).wwww);r4.w=nativeValue65.w;
vec4 nativeValue66=fma((r4).wwww,uintBitsToFloat(uvec4(0x40266666u,0x40266666u,0x40266666u,0x40266666u)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r4.w=nativeValue66.w;
vec4 nativeValue67=((r4).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f3acf96u,0x00000000u,0x00000000u)));r8.xy=nativeValue67.xy;
vec4 nativeValue68=fma((r4).yyyy,uintBitsToFloat(uvec4(0x2f4d18b1u,0x2f4d18b1u,0x2f4d18b1u,0x2f4d18b1u)),uintBitsToFloat(uvec4(0xbf07e847u,0xbf07e847u,0xbf07e847u,0xbf07e847u)));r4.y=nativeValue68.y;
vec4 nativeValue69=((r8).xxxx)*((r8).xxxx);r7.w=nativeValue69.w;
vec4 nativeValue70=fma((r4).yyyy,(r7).wwww,(r8).yyyy);r4.y=nativeValue70.y;
vec4 nativeValue71=sourceMax((r4).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.y=nativeValue71.y;
vec4 nativeValue72=fma((r4).yyyy,uintBitsToFloat(uvec4(0x40100000u,0x40100000u,0x40100000u,0x40100000u)),uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r1.w=nativeValue72.w;
vec4 nativeValue73=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r4.y=nativeValue73.y;
vec4 nativeValue74=intBitsToFloat(sourceFtoi((r4).yyyy));r4.y=nativeValue74.y;
vec4 nativeValue75=fma((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x2e19999au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x00000000u,0x00000000u)));r8.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r8).wwyy)*(-((C_cb9[int(floatBitsToInt(r4).y)+32]).zxyx));r9.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma(-((r8).wyww),-((C_cb9[int(floatBitsToInt(r4).y)+32]).yzxy),(r9).xyzx);r10.xyz=nativeValue77.xyz;
vec4 nativeValue78=-((r9).wwww);r10.w=nativeValue78.w;
vec4 nativeValue79=((r8).yzwy)*((C_cb9[int(floatBitsToInt(r4).y)+32]).wwww);r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue80.w;
vec4 nativeValue81=((r9).xyzw)+((r10).xyzw);r9.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r9).yyzx)*((C_cb9[int(floatBitsToInt(r4).y)+32]).zzxy);r8.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).yyzx,(r9).zzxy,-((r8).yyzw));r8.yzw=nativeValue83.yzw;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).wwww,(r9).xxyz,(r8).yyzw);r8.yzw=nativeValue84.yzw;
vec4 nativeValue85=fma((r9).wwww,(C_cb9[int(floatBitsToInt(r4).y)+32]).xxyz,(r8).yyzw);r8.yzw=nativeValue85.yzw;
vec4 nativeValue86=((r8).yyzw)+((C_cb9[int(floatBitsToInt(r4).y)+0]).xxyz);r8.yzw=nativeValue86.yzw;
vec4 nativeValue87=((r4).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r5.w=nativeValue87.w;
vec4 nativeValue88=fma((r4).zzzz,uintBitsToFloat(uvec4(0x303c3c3au,0x303c3c3au,0x303c3c3au,0x303c3c3au)),uintBitsToFloat(uvec4(0xbf70f0e9u,0xbf70f0e9u,0xbf70f0e9u,0xbf70f0e9u)));r4.x=nativeValue88.x;
vec4 nativeValue89=uintBitsToFloat(uvec4(greaterThanEqual((r4).zzzz,uintBitsToFloat(uvec4(0x4ea3d70au,0x4f28f5c3u,0x4f800000u,0x00000000u))))*0xffffffffu);r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r9).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r9).yzyy)+((r9).xyxx);r9.xy=nativeValue91.xy;
vec4 nativeValue92=((r9).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r9.xy=nativeValue92.xy;
vec4 nativeValue93=((r9).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue93.xy;
vec4 nativeValue94=fract((r9).xxyx);r9.yz=nativeValue94.yz;
vec4 nativeValue95=((r4).xxxx)*((r9).yyyy);r9.x=nativeValue95.x;
vec4 nativeValue96=((r9).xxzx)+((r9).xxzx);r4.xz=nativeValue96.xz;
vec4 nativeValue97=sourceSat(((r4).zzzz)+((r4).xxxx));r4.x=nativeValue97.x;
vec4 nativeValue98=fma((r4).xxxx,uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0xc1700000u,0xc1700000u,0xc1700000u,0xc1700000u)));r1.x=nativeValue98.x;
vec4 nativeValue99=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue99.z;
vec4 nativeValue100=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue100.z;
vec4 nativeValue101=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30c90fdbu,0x3c8ef998u)));r0.zw=nativeValue101.zw;
vec4 nativeAngle102=(r0).zzzz;
vec4 nativeValue102=sin(nativeAngle102);r4.x=nativeValue102.x;
vec4 nativeValue103=cos(nativeAngle102);r9.x=nativeValue103.x;
vec4 nativeValue104=((r4).wwww)*((r4).xxxx);r10.y=nativeValue104.y;
vec4 nativeValue105=((r4).wwww)*((r9).xxxx);r10.z=nativeValue105.z;
vec4 nativeAngle106=(r0).wwww;
vec4 nativeValue106=sin(nativeAngle106);r4.x=nativeValue106.x;
vec4 nativeValue107=cos(nativeAngle106);r9.x=nativeValue107.x;
vec4 nativeValue108=vec4(dot(((r10).yzyy).xy,((r10).yzyy).xy));r0.z=nativeValue108.z;
vec4 nativeValue109=sqrt((r0).zzzz);r0.z=nativeValue109.z;
vec4 nativeValue110=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.z=nativeValue110.z;
vec4 nativeValue111=((r10).yyyz)/((r0).zzzz);r0.zw=nativeValue111.zw;
vec4 nativeValue112=((r4).xxxx)*((r0).zzwz);r9.yz=nativeValue112.yz;
vec4 nativeValue113=((r7).zzzz)*((r9).xxyz);r4.xzw=nativeValue113.xzw;
vec4 nativeValue114=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue116.z;
vec4 nativeValue117=-((r0).zzzz);r9.w=nativeValue117.w;
vec4 nativeValue118=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r11.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.w=nativeValue119.w;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r11).xyzw,(r9).xyzw);r9.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r11.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r9).zxyz,-((r11).xyzx));r11.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzx,(r11).xyzx);r9.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r9).xyzx);r9.xyz=nativeValue124.xyz;
vec4 nativeValue125=((C_cb9[int(floatBitsToInt(r4).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r11.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r4).y)+32]).zxyz,-((r11).xyzx));r11.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r4).y)+32]).xyzx).xyz));r0.z=nativeValue127.z;
vec4 nativeValue128=-((r0).zzzz);r12.w=nativeValue128.w;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r4).y)+32]).xyzx,(r11).xyzx);r12.xyz=nativeValue129.xyz;
vec4 nativeValue130=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r11.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r4).y)+32]).wwww,(r11).xyzw,(r12).xyzw);r11.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r8).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r12.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r8).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r12).xyzx));r12.xyz=nativeValue133.xyz;
vec4 nativeValue134=vec4(dot(((r8).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue134.z;
vec4 nativeValue135=-((r0).zzzz);r12.w=nativeValue135.w;
vec4 nativeValue136=((r8).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r13.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r13.w=nativeValue137.w;
vec4 nativeValue138=((r12).xyzw)+((r13).xyzw);r12.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=((r12).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r8.yzw=nativeValue139.yzw;
vec4 nativeValue140=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r12).zzxy,-((r8).yyzw));r8.yzw=nativeValue140.yzw;
vec4 nativeValue141=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r12).xxyz,(r8).yyzw);r8.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((r12).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r8).yyzw);r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=((r0).yyzw)+(-((r9).xxyz));r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.xw=nativeValue144.xw;
vec4 nativeValue145=((r10).zzwy)*(-((r11).yyzx));r8.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma((r10).yzwy,-((r11).zxyz),-((r8).yzwy));r9.xyz=nativeValue146.xyz;
vec4 nativeValue147=vec4(dot(((r10).yzyy).xy,(-((r11).yzyy)).xy));r4.y=nativeValue147.y;
vec4 nativeValue148=-((r4).yyyy);r9.w=nativeValue148.w;
vec4 nativeValue149=fma((r11).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=((r9).yyzx)*((r11).zzxy);r8.yzw=nativeValue150.yzw;
vec4 nativeValue151=fma((r11).yyzx,(r9).zzxy,-((r8).yyzw));r8.yzw=nativeValue151.yzw;
vec4 nativeValue152=fma((r11).wwww,(r9).xxyz,(r8).yyzw);r8.yzw=nativeValue152.yzw;
vec4 nativeValue153=fma((r9).wwww,(r11).xxyz,(r8).yyzw);r8.yzw=nativeValue153.yzw;
vec4 nativeValue154=((r0).yzwy)+((r8).yzwy);r9.xyz=nativeValue154.xyz;
vec4 nativeValue155=((r4).wwxz)*(-((r11).yyzx));r0.yzw=nativeValue155.yzw;
vec4 nativeValue156=fma((r4).zwxz,-((r11).zxyz),-((r0).yzwy));r10.xyz=nativeValue156.xyz;
vec4 nativeValue157=vec4(dot(((r4).xzwx).xyz,(-((r11).xyzx)).xyz));r0.y=nativeValue157.y;
vec4 nativeValue158=-((r0).yyyy);r10.w=nativeValue158.w;
vec4 nativeValue159=((r4).xzwx)*((r11).wwww);r4.xyz=nativeValue159.xyz;
vec4 nativeValue160=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue160.w;
vec4 nativeValue161=((r4).xyzw)+((r10).xyzw);r4.xyzw=nativeValue161.xyzw;
vec4 nativeValue162=((r4).yyzx)*((r11).zzxy);r0.yzw=nativeValue162.yzw;
vec4 nativeValue163=fma((r11).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=fma((r11).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=fma((r4).wwww,(r11).xyzx,(r0).yzwy);r4.xyz=nativeValue165.xyz;
vec4 nativeValue166=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000007u,0x00000007u,0x00000007u,0x00000007u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue166.x;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue167.w;
uint nativeUavAddress168=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress168<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress168]=(r4).xyzw;
vec4 nativeValue169=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue169.xyzw;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue170.w;
uint nativeUavAddress171=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r9).xyzw;
vec4 nativeValue172=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue172.y;
uint nativeUavAddress173=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress173<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress173]=(r1).xyzw;
uint nativeUavAddress174=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress174<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress174]=(r2).xyzw;
vec4 nativeValue175=(r7).xxxx;r3.w=nativeValue175.w;
uint nativeUavAddress176=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress176<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress176]=(r3).xyzw;
vec4 nativeValue177=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000005u,0x00000006u,0x00000000u)))));r0.yz=nativeValue177.yz;
vec4 nativeValue178=(r7).yyyy;r5.x=nativeValue178.x;
vec4 nativeValue179=(r8).xxxx;r5.y=nativeValue179.y;
uint nativeUavAddress180=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress180<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress180]=(r5).xyzw;
vec4 nativeValue181=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.yzw=nativeValue181.yzw;
uint nativeUavAddress182=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress182<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress182]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
