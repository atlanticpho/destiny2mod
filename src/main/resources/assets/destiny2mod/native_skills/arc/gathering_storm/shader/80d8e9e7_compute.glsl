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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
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
vec4 nativeValue30=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xb0ce8ba4u,0xae176fb1u,0xaf838e3bu)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3e9ccf29u,0x3f838e3bu)));r3.yzw=nativeValue30.yzw;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4de147aeu,0x4f51eb85u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=fract((r4).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r3).yyzw)*((r4).xxyz);r3.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue38.yz;
vec4 nativeValue39=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue40.y;
vec4 nativeValue41=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3ff33333u,0x3ff33333u,0x3ff33333u,0x3ff33333u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.y=nativeValue41.y;
vec4 nativeValue42=((r0).wwww)*(uintBitsToFloat(uvec4(0xae800000u,0x00000000u,0x2e851eb8u,0x2f800000u)));r1.xzw=nativeValue42.xzw;
vec4 nativeValue43=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f4860ddu,0x2f4860ddu,0x2f4860ddu,0x2f4860ddu)),uintBitsToFloat(uvec4(0xbd2f038eu,0xbd2f038eu,0xbd2f038eu,0xbd2f038eu)));r0.w=nativeValue43.w;
vec4 nativeValue44=((r1).wwww)*((r1).wwww);r3.z=nativeValue44.z;
vec4 nativeValue45=fma((r0).wwww,(r3).zzzz,(r1).zzzz);r0.w=nativeValue45.w;
vec4 nativeValue46=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue46.w;
vec4 nativeValue47=fma((r0).wwww,uintBitsToFloat(uvec4(0x3d8f5c29u,0x3d8f5c29u,0x3d8f5c29u,0x3d8f5c29u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue47.w;
vec4 nativeValue48=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x310f13b1u,0x2e8acb86u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf3ec4e7u,0x3f3a9a3du)));r3.zw=nativeValue48.zw;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x4daaaa7eu,0x4e2e147bu,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue51.xy;
vec4 nativeValue52=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue52.xy;
vec4 nativeValue53=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue53.xy;
vec4 nativeValue54=fract((r4).xyxx);r4.xy=nativeValue54.xy;
vec4 nativeValue55=((r3).zzwz)*((r4).xxyx);r3.xz=nativeValue55.xz;
vec4 nativeValue56=((r3).xxzx)+((r3).xxzx);r3.xz=nativeValue56.xz;
vec4 nativeValue57=sourceSat(((r3).zzzz)+((r3).xxxx));r3.x=nativeValue57.x;
vec4 nativeValue58=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3fe00000u,0x3fe00000u,0x3fe00000u,0x3fe00000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r3.x=nativeValue58.x;
vec4 nativeValue59=sourceSat((C_cb0[3]).zzzz);r3.z=nativeValue59.z;
vec4 nativeValue60=fma((r3).zzzz,uintBitsToFloat(uvec4(0xbf43bbf9u,0xc0324923u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40233826u,0x3f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue60.xy;
vec4 nativeValue61=((r3).zzzz)*((r3).zzzz);r3.z=nativeValue61.z;
vec4 nativeValue62=sourceSat(fma((r4).xxxx,(r3).zzzz,(r4).yyyy));r3.z=nativeValue62.z;
vec4 nativeValue63=fma((r3).zzzz,uintBitsToFloat(uvec4(0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r3.z=nativeValue63.z;
vec4 nativeValue64=((r3).zzzz)*((r3).xxxx);r1.z=nativeValue64.z;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue65.z;
vec4 nativeValue66=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue66.x;
vec4 nativeValue67=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.x=nativeValue67.x;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue68.z;
vec4 nativeValue69=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue69.x;
vec4 nativeValue70=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.y=nativeValue70.y;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue71.z;
vec4 nativeValue72=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue72.z;
vec4 nativeValue73=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.z=nativeValue73.z;
vec4 nativeValue74=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.z=nativeValue74.z;
vec4 nativeValue75=inversesqrt((r0).zzzz);r0.z=nativeValue75.z;
vec4 nativeValue76=((r0).zzzz)*((r4).xxyz);r3.xzw=nativeValue76.xzw;
vec4 nativeValue77=((r0).wwww)*((r3).xxzw);r3.xzw=nativeValue77.xzw;
vec4 nativeValue78=vec4(dot(((r3).xzwx).xyz,((r3).xzwx).xyz));r0.z=nativeValue78.z;
vec4 nativeValue79=inversesqrt((r0).zzzz);r0.z=nativeValue79.z;
vec4 nativeValue80=((r0).zzzz)*((r3).xzwx);r4.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r3).yyyy)*((r4).xyzx);r4.xyz=nativeValue81.xyz;
vec4 nativeValue82=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[94]).xxxx);r0.z=nativeValue82.z;
vec4 nativeValue83=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue83.z;
vec4 nativeValue84=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=uintBitsToFloat(sourceFtou((C_cb0[94]).xxxx));r0.z=nativeValue85.z;
vec4 nativeValue86=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue87.z;
vec4 nativeValue88=inversesqrt((r0).zzzz);r0.z=nativeValue88.z;
vec4 nativeValue89=((r0).zzzz)*((r6).yzxy);r7.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue90.z;
vec4 nativeValue91=sqrt((r0).zzzz);r0.z=nativeValue91.z;
vec4 nativeValue92=((r7).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r7).yzxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r7).xyzx)/((r0).zzzz);r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue95.z;
vec4 nativeValue96=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue98.w;
vec4 nativeValue99=-((r0).wwww);r8.w=nativeValue99.w;
vec4 nativeValue100=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue101.w;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzyy)).xy,((r7).yzyy).xy));r0.w=nativeValue109.w;
vec4 nativeValue110=-((r0).wwww);r10.w=nativeValue110.w;
vec4 nativeValue111=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r9).xyzx);r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=fma((r0).zzzz,(r7).xyzw,(r10).xyzw);r7.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r5).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r5).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(dot(((r5).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue116.z;
vec4 nativeValue117=-((r0).zzzz);r9.w=nativeValue117.w;
vec4 nativeValue118=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue119.w;
vec4 nativeValue120=((r5).xyzw)+((r9).xyzw);r5.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r9).xyzx));r9.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r9).xyzx);r5.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=((r3).wxzw)*(-((r7).yzxy));r5.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r3).zwxz,-((r7).zxyz),-((r5).xyzx));r5.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r3).xzwx).xyz,(-((r7).xyzx)).xyz));r3.y=nativeValue128.y;
vec4 nativeValue129=-((r3).yyyy);r5.w=nativeValue129.w;
vec4 nativeValue130=((r3).xzwx)*((r7).wwww);r3.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue131.w;
vec4 nativeValue132=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r3).yzxy)*((r7).zxyz);r5.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r7).yzxy,(r3).zxyz,-((r5).xyzx));r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r7).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r3).wwww,(r7).xyzx,(r3).xyzx);r3.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r4).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue138.yzw;
vec4 nativeValue139=fma((r4).yzxy,-((r7).zxyz),-((r0).yzwy));r5.xyz=nativeValue139.xyz;
vec4 nativeValue140=vec4(dot(((r4).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue140.y;
vec4 nativeValue141=-((r0).yyyy);r5.w=nativeValue141.w;
vec4 nativeValue142=((r4).xyzx)*((r7).wwww);r4.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue143.w;
vec4 nativeValue144=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=((r4).yyzx)*((r7).zzxy);r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma((r7).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=fma((r7).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r4).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=fma((r6).xyzx,(r1).xxxx,(r0).yzwy);r4.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue150.y;
vec4 nativeValue151=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue151.x;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue152.w;
uint nativeUavAddress153=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress153<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress153]=(r4).xyzw;
vec4 nativeValue154=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue154.yzw;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue155.w;
uint nativeUavAddress156=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r3).xyzw;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue157.x;
uint nativeUavAddress158=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r1).xyzw;
vec4 nativeValue159=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue159.zw;
uint nativeUavAddress160=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
