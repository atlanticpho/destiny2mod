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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue27.y;
vec4 nativeValue28=((r2).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.yz=nativeValue28.yz;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue29.z;
vec4 nativeValue30=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue30.y;
vec4 nativeValue31=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue32.z;
vec4 nativeValue33=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue33.y;
vec4 nativeValue34=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue35.z;
vec4 nativeValue36=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue36.y;
vec4 nativeValue37=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.y=nativeValue37.y;
vec4 nativeValue38=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue38.z;
vec4 nativeValue39=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue39.y;
vec4 nativeValue40=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.z=nativeValue40.z;
vec4 nativeValue41=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue41.z;
vec4 nativeValue42=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue42.y;
vec4 nativeValue43=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue44.z;
vec4 nativeValue45=vec4(floatBitsToUint((r0).zzzz));r2.y=nativeValue45.y;
vec4 nativeValue46=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue46.z;
vec4 nativeValue47=vec4(floatBitsToUint((r0).zzzz));r2.z=nativeValue47.z;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue48.z;
vec4 nativeValue49=vec4(floatBitsToUint((r0).zzzz));r2.w=nativeValue49.w;
vec4 nativeValue50=((r2).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r5.yz=nativeValue50.yz;
vec4 nativeValue51=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x303a0be9u,0x00000000u,0x00000000u)));r6.xy=nativeValue51.xy;
vec4 nativeValue52=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f84362au,0xb116aaaau)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc03c26fau,0x4116aaaau)));r6.zw=nativeValue52.zw;
vec4 nativeValue53=((r6).xxxx)*((r6).xxxx);r2.w=nativeValue53.w;
vec4 nativeValue54=sourceSat(fma((r6).zzzz,(r2).wwww,(r6).yyyy));r2.w=nativeValue54.w;
vec4 nativeValue55=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r2.w=nativeValue55.w;
vec4 nativeValue56=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30c78787u,0x303c0000u,0x00000000u,0xb0167c89u)),uintBitsToFloat(uvec4(0x00000000u,0x3e8f850eu,0x3f800000u,0x40319e06u)));r7.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4dae147bu,0x4e7ae148u,0x4f4147aeu))))*0xffffffffu);r8.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x4f70a3d7u,0x4f70a3d7u,0x4f70a3d7u,0x4f70a3d7u))))*0xffffffffu);r6.y=nativeValue59.y;
vec4 nativeValue60=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=fract((r8).xyzx);r8.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=mix(uintBitsToFloat(uvec4(0x350637bdu,0x350637bdu,0x350637bdu,0x350637bdu)),uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),notEqual(floatBitsToUint((r6).yyyy),uvec4(0u)));r6.z=nativeValue65.z;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r8.x=nativeValue66.x;
vec4 nativeValue67=((r7).xyxx)*((r8).xxxx);r7.xy=nativeValue67.xy;
vec4 nativeValue68=vec4(dot(((r6).zzzz).xy,((r6).wwww).xy));r6.z=nativeValue68.z;
vec4 nativeValue69=((r7).yyyy)+((r7).xxxx);r6.w=nativeValue69.w;
vec4 nativeValue70=fma((r8).xxxx,(r7).zzzz,(r6).wwww);r6.w=nativeValue70.w;
vec4 nativeValue71=fma((r7).wwww,(r8).wwww,(r6).wwww);r6.w=nativeValue71.w;
vec4 nativeValue72=mix((r6).wwww,(r6).zzzz,notEqual(floatBitsToUint((r6).yyyy),uvec4(0u)));r6.y=nativeValue72.y;
vec4 nativeValue73=sourceMin((r6).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue73.y;
vec4 nativeValue74=fma((r6).yyyy,uintBitsToFloat(uvec4(0x3f7eb852u,0x3f7eb852u,0x3f7eb852u,0x3f7eb852u)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r6.y=nativeValue74.y;
vec4 nativeValue75=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue75.x;
vec4 nativeValue76=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f4ccccdu,0x2f4ccccdu,0x2f4ccccdu,0x2f4ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.w=nativeValue76.w;
vec4 nativeValue77=((r0).wwww)*((r6).yyyy);r0.w=nativeValue77.w;
vec4 nativeValue78=fma((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x2e7ef49du,0x308b0df8u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0561befu,0x00000000u)));r6.yz=nativeValue78.yz;
vec4 nativeValue79=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f511117u,0x4f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue81.xy;
vec4 nativeValue82=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue82.xy;
vec4 nativeValue83=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue83.xy;
vec4 nativeValue84=fract((r7).xyxx);r7.xy=nativeValue84.xy;
vec4 nativeValue85=((r6).yyzy)*((r7).xxyx);r6.yz=nativeValue85.yz;
vec4 nativeValue86=((r6).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r6.yz=nativeValue86.yz;
vec4 nativeValue87=((r6).zzzz)+((r6).yyyy);r2.z=nativeValue87.z;
vec4 nativeValue88=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue88.z;
vec4 nativeValue89=fma((r2).zzzz,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue89.w;
vec4 nativeValue90=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r2.z=nativeValue90.z;
vec4 nativeValue91=intBitsToFloat(sourceFtoi((r2).zzzz));r2.z=nativeValue91.z;
vec4 nativeValue92=((r2).yyyy)*(uintBitsToFloat(uvec4(0x00000000u,0x30400000u,0x00000000u,0x00000000u)));r6.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r6).wwyy)*(-((C_cb9[int(floatBitsToInt(r2).z)+32]).zxyx));r7.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma(-((r6).wyww),-((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy),(r7).xyzx);r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=-((r7).wwww);r8.w=nativeValue95.w;
vec4 nativeValue96=((r6).yzwy)*((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue97.w;
vec4 nativeValue98=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r2).z)+32]).zzxy);r6.yzw=nativeValue99.yzw;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).yyzx,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww,(r7).xxyz,(r6).yyzw);r6.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r2).z)+32]).xxyz,(r6).yyzw);r6.yzw=nativeValue102.yzw;
vec4 nativeValue103=((r6).yyzw)+((C_cb9[int(floatBitsToInt(r2).z)+0]).xxyz);r6.yzw=nativeValue103.yzw;
vec4 nativeValue104=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r8.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=fract((r8).xyzx);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r7).xyxx)+((r7).xyxx);r2.xy=nativeValue112.xy;
vec4 nativeValue113=((r2).yyyy)+((r2).xxxx);r2.x=nativeValue113.x;
vec4 nativeValue114=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue114.x;
vec4 nativeValue115=fma((r2).xxxx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r1.x=nativeValue115.x;
vec4 nativeValue116=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue116.z;
vec4 nativeValue117=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue117.x;
vec4 nativeValue118=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue118.x;
vec4 nativeAngle119=(r2).xxxx;
vec4 nativeValue119=sin(nativeAngle119);r2.x=nativeValue119.x;
vec4 nativeValue120=cos(nativeAngle119);r7.x=nativeValue120.x;
vec4 nativeValue121=((r0).wwww)*((r2).xxxx);r8.y=nativeValue121.y;
vec4 nativeValue122=((r0).wwww)*((r7).xxxx);r8.z=nativeValue122.z;
vec4 nativeValue123=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue123.z;
vec4 nativeValue124=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue124.w;
vec4 nativeValue125=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue125.z;
vec4 nativeValue126=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue126.z;
vec4 nativeValue127=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30490fdcu,0x30c90fdbu)));r0.zw=nativeValue127.zw;
vec4 nativeAngle128=(r0).zzzz;
vec4 nativeValue128=sin(nativeAngle128);r2.x=nativeValue128.x;
vec4 nativeValue129=cos(nativeAngle128);r7.x=nativeValue129.x;
vec4 nativeAngle130=(r0).wwww;
vec4 nativeValue130=sin(nativeAngle130);r9.x=nativeValue130.x;
vec4 nativeValue131=cos(nativeAngle130);r10.x=nativeValue131.x;
vec4 nativeValue132=((r2).xxxx)*((r9).xxxx);r7.y=nativeValue132.y;
vec4 nativeValue133=((r2).xxxx)*((r10).xxxx);r7.z=nativeValue133.z;
vec4 nativeValue134=((r2).wwww)*((r7).xyxz);r2.xyw=nativeValue134.xyw;
vec4 nativeValue135=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r7.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue137.z;
vec4 nativeValue138=-((r0).zzzz);r7.w=nativeValue138.w;
vec4 nativeValue139=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue140.w;
vec4 nativeValue141=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r7).xyzw);r7.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r9).xyzx);r7.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue145.xyz;
vec4 nativeValue146=((C_cb9[int(floatBitsToInt(r2).z)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r2).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx).xyz));r0.z=nativeValue148.z;
vec4 nativeValue149=-((r0).zzzz);r10.w=nativeValue149.w;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r2).z)+32]).xyzx,(r9).xyzx);r10.xyz=nativeValue150.xyz;
vec4 nativeValue151=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=fma((C_cb9[int(floatBitsToInt(r2).z)+32]).wwww,(r9).xyzw,(r10).xyzw);r9.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r6).wyzw)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r6).zwyz,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue154.xyz;
vec4 nativeValue155=vec4(dot(((r6).yzwy).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue155.z;
vec4 nativeValue156=-((r0).zzzz);r10.w=nativeValue156.w;
vec4 nativeValue157=((r6).yzwy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r11.xyz=nativeValue157.xyz;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.w=nativeValue158.w;
vec4 nativeValue159=((r10).xyzw)+((r11).xyzw);r10.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=((r10).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zzxy));r6.yzw=nativeValue160.yzw;
vec4 nativeValue161=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yyzx),(r10).zzxy,-((r6).yyzw));r6.yzw=nativeValue161.yzw;
vec4 nativeValue162=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xxyz,(r6).yyzw);r6.yzw=nativeValue162.yzw;
vec4 nativeValue163=fma((r10).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r6).yyzw);r0.yzw=nativeValue163.yzw;
vec4 nativeValue164=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue164.yzw;
vec4 nativeValue165=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.xw=nativeValue165.xw;
vec4 nativeValue166=((r8).zzwy)*(-((r9).yyzx));r6.yzw=nativeValue166.yzw;
vec4 nativeValue167=fma((r8).yzwy,-((r9).zxyz),-((r6).yzwy));r7.xyz=nativeValue167.xyz;
vec4 nativeValue168=vec4(dot(((r8).yzyy).xy,(-((r9).yzyy)).xy));r2.z=nativeValue168.z;
vec4 nativeValue169=-((r2).zzzz);r7.w=nativeValue169.w;
vec4 nativeValue170=fma((r9).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue170.xyzw;
vec4 nativeValue171=((r7).yyzx)*((r9).zzxy);r6.yzw=nativeValue171.yzw;
vec4 nativeValue172=fma((r9).yyzx,(r7).zzxy,-((r6).yyzw));r6.yzw=nativeValue172.yzw;
vec4 nativeValue173=fma((r9).wwww,(r7).xxyz,(r6).yyzw);r6.yzw=nativeValue173.yzw;
vec4 nativeValue174=fma((r7).wwww,(r9).xxyz,(r6).yyzw);r6.yzw=nativeValue174.yzw;
vec4 nativeValue175=((r0).yzwy)+((r6).yzwy);r7.xyz=nativeValue175.xyz;
vec4 nativeValue176=((r2).wwxy)*(-((r9).yyzx));r0.yzw=nativeValue176.yzw;
vec4 nativeValue177=fma((r2).ywxy,-((r9).zxyz),-((r0).yzwy));r8.xyz=nativeValue177.xyz;
vec4 nativeValue178=vec4(dot(((r2).xywx).xyz,(-((r9).xyzx)).xyz));r0.y=nativeValue178.y;
vec4 nativeValue179=-((r0).yyyy);r8.w=nativeValue179.w;
vec4 nativeValue180=((r2).xywx)*((r9).wwww);r2.xyz=nativeValue180.xyz;
vec4 nativeValue181=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue181.w;
vec4 nativeValue182=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue182.xyzw;
vec4 nativeValue183=((r2).yyzx)*((r9).zzxy);r0.yzw=nativeValue183.yzw;
vec4 nativeValue184=fma((r9).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue184.yzw;
vec4 nativeValue185=fma((r9).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue185.yzw;
vec4 nativeValue186=fma((r2).wwww,(r9).xyzx,(r0).yzwy);r2.xyz=nativeValue186.xyz;
vec4 nativeValue187=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue187.x;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue188.w;
uint nativeUavAddress189=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress189<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress189]=(r2).xyzw;
vec4 nativeValue190=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue190.xyzw;
vec4 nativeValue191=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue191.w;
uint nativeUavAddress192=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress192<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress192]=(r7).xyzw;
vec4 nativeValue193=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue193.y;
uint nativeUavAddress194=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress194<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress194]=(r1).xyzw;
uint nativeUavAddress195=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress195<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress195]=(r3).xyzw;
uint nativeUavAddress196=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress196<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress196]=(r4).xyzw;
vec4 nativeValue197=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue197.y;
vec4 nativeValue198=(r6).xxxx;r5.x=nativeValue198.x;
vec4 nativeValue199=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue199.w;
uint nativeUavAddress200=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress200<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress200]=(r5).xyzw;
}
return;
}

void main(){d2SourceCompute();}
