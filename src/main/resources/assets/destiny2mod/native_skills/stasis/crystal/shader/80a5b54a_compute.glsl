#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[95];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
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
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue25.z;
vec4 nativeValue26=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue28.z;
vec4 nativeValue29=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue34.x;
vec4 nativeValue35=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue36.z;
vec4 nativeValue37=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue37.x;
vec4 nativeValue38=((r0).wwww)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0xae4ccccdu,0x2e851eb8u)));r3.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f4860ddu,0x2f4860ddu,0x2f4860ddu,0x2f4860ddu)),uintBitsToFloat(uvec4(0xbd2f038eu,0xbd2f038eu,0xbd2f038eu,0xbd2f038eu)));r4.x=nativeValue39.x;
vec4 nativeValue40=((r3).yyyy)*((r3).yyyy);r4.y=nativeValue40.y;
vec4 nativeValue41=fma((r4).xxxx,(r4).yyyy,(r3).wwww);r3.w=nativeValue41.w;
vec4 nativeValue42=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.w=nativeValue42.w;
vec4 nativeValue43=fma((r3).wwww,uintBitsToFloat(uvec4(0x3e0f5c29u,0x3e0f5c29u,0x3e0f5c29u,0x3e0f5c29u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r3.w=nativeValue43.w;
vec4 nativeValue44=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue44.x;
vec4 nativeValue45=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2f4ccccdu,0x302d0d78u,0x2eba0fd4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbe42f6e8u,0x3f22f816u,0x00000000u)));r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4dcccccdu,0x4eb4e810u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=fract((r6).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue53.xy;
vec4 nativeValue54=((r5).yyyy)+((r5).xxxx);r3.x=nativeValue54.x;
vec4 nativeValue55=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue55.x;
vec4 nativeValue56=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3dccccccu,0x3dccccccu,0x3dccccccu,0x3dccccccu)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.z=nativeValue56.z;
vec4 nativeValue57=fma((r0).wwww,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fract((r6).xyzx);r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue65.xy;
vec4 nativeValue66=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue66.w;
vec4 nativeValue67=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww));r0.w=nativeValue67.w;
vec4 nativeValue68=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r5.w=nativeValue68.w;
vec4 nativeValue69=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue69.z;
vec4 nativeValue70=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue70.w;
vec4 nativeValue71=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue71.x;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue72.z;
vec4 nativeValue73=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue73.w;
vec4 nativeValue74=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue74.y;
vec4 nativeValue75=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue75.z;
vec4 nativeValue76=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue76.z;
vec4 nativeValue77=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue77.z;
vec4 nativeValue78=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue78.z;
vec4 nativeValue79=inversesqrt((r0).zzzz);r0.z=nativeValue79.z;
vec4 nativeValue80=((r0).zzzz)*((r6).xyzx);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r3).wwww)*((r6).xyzx);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue82.z;
vec4 nativeValue83=inversesqrt((r0).zzzz);r0.z=nativeValue83.z;
vec4 nativeValue84=((r0).zzzz)*((r6).xyzx);r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)));r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[94]).xxxx);r0.z=nativeValue86.z;
vec4 nativeValue87=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue87.z;
vec4 nativeValue88=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=uintBitsToFloat(sourceFtou((C_cb0[94]).xxxx));r0.z=nativeValue89.z;
vec4 nativeValue90=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.z=nativeValue91.z;
vec4 nativeValue92=inversesqrt((r0).zzzz);r0.z=nativeValue92.z;
vec4 nativeValue93=((r0).zzzz)*((r9).yzxy);r10.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r10).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue94.z;
vec4 nativeValue95=sqrt((r0).zzzz);r0.z=nativeValue95.z;
vec4 nativeValue96=((r10).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r11.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r10).yzxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r11).xyzx));r10.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r10).xyzx)/((r0).zzzz);r10.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue99.z;
vec4 nativeValue100=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r11.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r11).xyzx));r11.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue102.w;
vec4 nativeValue103=-((r0).wwww);r11.w=nativeValue103.w;
vec4 nativeValue104=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r12.xyz=nativeValue104.xyz;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.w=nativeValue105.w;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r12).xyzw,(r11).xyzw);r11.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r11).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r12.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r11).zxyz,-((r12).xyzx));r12.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r11).xyzx,(r12).xyzx);r11.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r11).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r11).xyzx);r11.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r10).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r12.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r10).zxyz,-((r12).xyzx));r12.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzyy)).xy,((r10).yzyy).xy));r0.w=nativeValue113.w;
vec4 nativeValue114=-((r0).wwww);r13.w=nativeValue114.w;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzx,(r12).xyzx);r13.xyz=nativeValue115.xyz;
vec4 nativeValue116=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r10.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((r0).zzzz,(r10).xyzw,(r13).xyzw);r10.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r8).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r12.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r8).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r12).xyzx));r12.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r8).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue120.z;
vec4 nativeValue121=-((r0).zzzz);r12.w=nativeValue121.w;
vec4 nativeValue122=((r8).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue123.w;
vec4 nativeValue124=((r8).xyzw)+((r12).xyzw);r8.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r12.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r12).xyzx));r12.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r12).xyzx);r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r8).xxyz);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r0).yyzw)+(-((r11).xxyz));r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=((r6).zxyz)*(-((r10).yzxy));r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r6).yzxy,-((r10).zxyz),-((r8).xyzx));r8.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r6).xyzx).xyz,(-((r10).xyzx)).xyz));r3.x=nativeValue132.x;
vec4 nativeValue133=-((r3).xxxx);r8.w=nativeValue133.w;
vec4 nativeValue134=((r6).xyzx)*((r10).wwww);r6.xyz=nativeValue134.xyz;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue135.w;
vec4 nativeValue136=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r6).yzxy)*((r10).zxyz);r8.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r10).yzxy,(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r10).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma((r6).wwww,(r10).xyzx,(r6).xyzx);r6.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r0).yzwy)+((r6).xyzx);r5.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r7).zzxy)*(-((r10).yyzx));r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=fma((r7).yzxy,-((r10).zxyz),-((r0).yzwy));r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=vec4(dot(((r7).xyzx).xyz,(-((r10).xyzx)).xyz));r0.y=nativeValue144.y;
vec4 nativeValue145=-((r0).yyyy);r6.w=nativeValue145.w;
vec4 nativeValue146=((r7).xyzx)*((r10).wwww);r7.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue147.w;
vec4 nativeValue148=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=((r6).yyzx)*((r10).zzxy);r0.yzw=nativeValue149.yzw;
vec4 nativeValue150=fma((r10).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue150.yzw;
vec4 nativeValue151=fma((r10).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue151.yzw;
vec4 nativeValue152=fma((r6).wwww,(r10).xxyz,(r0).yyzw);r0.yzw=nativeValue152.yzw;
vec4 nativeValue153=fma((r9).xyzx,(r3).zzzz,(r0).yzwy);r6.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue154.x;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue155.w;
uint nativeUavAddress156=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r6).xyzw;
vec4 nativeValue157=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue157.xyzw;
uint nativeUavAddress158=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r5).xyzw;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue159.x;
uint nativeUavAddress160=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r1).xyzw;
vec4 nativeValue161=(r3).yyyy;r2.z=nativeValue161.z;
uint nativeUavAddress162=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r2).xyzw;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue163.yzw;
uint nativeUavAddress164=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
