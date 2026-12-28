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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue10=((r0).zzzz)+((C_cb0[19]).xxxx);r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)+((C_cb0[21]).xxxx);r0.z=nativeValue11.z;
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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue26.z;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue28.x;
vec4 nativeValue29=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue31.x;
vec4 nativeValue32=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue32.x;
vec4 nativeValue33=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xb0ce8ba4u,0xae176fb1u,0xaf838e3bu)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3e9ccf29u,0x3f838e3bu)));r3.yzw=nativeValue33.yzw;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4de147aeu,0x4f51eb85u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r5).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r3).yyzw)*((r5).xxyz);r3.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r3).yyzy)+((r3).yyzy);r3.yz=nativeValue41.yz;
vec4 nativeValue42=((r3).zzzz)+((r3).yyyy);r3.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).yyyy));r3.y=nativeValue43.y;
vec4 nativeValue44=fma((r3).yyyy,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.y=nativeValue44.y;
vec4 nativeValue45=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0xae19999au,0x2e851eb8u,0x00000000u)));r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f4860ddu,0x2f4860ddu,0x2f4860ddu,0x2f4860ddu)),uintBitsToFloat(uvec4(0xbd2f038eu,0xbd2f038eu,0xbd2f038eu,0xbd2f038eu)));r0.w=nativeValue46.w;
vec4 nativeValue47=((r5).xxxx)*((r5).xxxx);r3.z=nativeValue47.z;
vec4 nativeValue48=fma((r0).wwww,(r3).zzzz,(r5).zzzz);r0.w=nativeValue48.w;
vec4 nativeValue49=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue49.w;
vec4 nativeValue50=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e4bc6a8u,0x3e4bc6a8u,0x3e4bc6a8u,0x3e4bc6a8u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue50.w;
vec4 nativeValue51=fma((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x310f13b1u,0x2e8acb86u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf3ec4e7u,0x3f3a9a3du)));r3.zw=nativeValue51.zw;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x4daaaa7eu,0x4e2e147bu,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue54.zw;
vec4 nativeValue55=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue55.zw;
vec4 nativeValue56=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue56.zw;
vec4 nativeValue57=fract((r5).zzzw);r5.zw=nativeValue57.zw;
vec4 nativeValue58=((r3).zzwz)*((r5).zzwz);r3.xz=nativeValue58.xz;
vec4 nativeValue59=((r3).xxzx)+((r3).xxzx);r3.xz=nativeValue59.xz;
vec4 nativeValue60=sourceSat(((r3).zzzz)+((r3).xxxx));r3.x=nativeValue60.x;
vec4 nativeValue61=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)));r2.x=nativeValue61.x;
vec4 nativeValue62=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue62.z;
vec4 nativeValue63=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue63.x;
vec4 nativeValue64=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue64.x;
vec4 nativeValue65=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue65.z;
vec4 nativeValue66=vec4(floatBitsToUint((r0).zzzz));r3.x=nativeValue66.x;
vec4 nativeValue67=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue67.y;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue68.z;
vec4 nativeValue69=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue69.z;
vec4 nativeValue70=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue70.z;
vec4 nativeValue71=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue71.z;
vec4 nativeValue72=inversesqrt((r0).zzzz);r0.z=nativeValue72.z;
vec4 nativeValue73=((r0).zzzz)*((r6).xxyz);r3.xzw=nativeValue73.xzw;
vec4 nativeValue74=((r0).wwww)*((r3).xxzw);r3.xzw=nativeValue74.xzw;
vec4 nativeValue75=vec4(dot(((r3).xzwx).xyz,((r3).xzwx).xyz));r0.z=nativeValue75.z;
vec4 nativeValue76=inversesqrt((r0).zzzz);r0.z=nativeValue76.z;
vec4 nativeValue77=((r0).zzzz)*((r3).xzwx);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r3).yyyy)*((r6).xyzx);r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[94]).xxxx);r0.z=nativeValue79.z;
vec4 nativeValue80=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue80.z;
vec4 nativeValue81=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(sourceFtou((C_cb0[94]).xxxx));r0.z=nativeValue82.z;
vec4 nativeValue83=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.z=nativeValue84.z;
vec4 nativeValue85=inversesqrt((r0).zzzz);r0.z=nativeValue85.z;
vec4 nativeValue86=((r0).zzzz)*((r8).yzxy);r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r9).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue87.z;
vec4 nativeValue88=sqrt((r0).zzzz);r0.z=nativeValue88.z;
vec4 nativeValue89=((r9).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r10.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r9).yzxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r10).xyzx));r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r9).xyzx)/((r0).zzzz);r9.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue92.z;
vec4 nativeValue93=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r10.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r10).xyzx));r10.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue95.w;
vec4 nativeValue96=-((r0).wwww);r10.w=nativeValue96.w;
vec4 nativeValue97=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r11.xyz=nativeValue97.xyz;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.w=nativeValue98.w;
vec4 nativeValue99=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r11).xyzw,(r10).xyzw);r10.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((r10).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r11.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r10).zxyz,-((r11).xyzx));r11.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r10).xyzx,(r11).xyzx);r10.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r10).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r10).xyzx);r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r11.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r9).zxyz,-((r11).xyzx));r11.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzyy)).xy,((r9).yzyy).xy));r0.w=nativeValue106.w;
vec4 nativeValue107=-((r0).wwww);r12.w=nativeValue107.w;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzx,(r11).xyzx);r12.xyz=nativeValue108.xyz;
vec4 nativeValue109=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=fma((r0).zzzz,(r9).xyzw,(r12).xyzw);r9.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r11.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r11).xyzx));r11.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue113.z;
vec4 nativeValue114=-((r0).zzzz);r11.w=nativeValue114.w;
vec4 nativeValue115=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r7.xyz=nativeValue115.xyz;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue116.w;
vec4 nativeValue117=((r7).xyzw)+((r11).xyzw);r7.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r11.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r11).xyzx));r11.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r11).xyzx);r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue121.yzw;
vec4 nativeValue122=((r0).yyzw)+(-((r10).xxyz));r0.yzw=nativeValue122.yzw;
vec4 nativeValue123=((r3).wxzw)*(-((r9).yzxy));r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r3).zwxz,-((r9).zxyz),-((r7).xyzx));r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((r3).xzwx).xyz,(-((r9).xyzx)).xyz));r3.y=nativeValue125.y;
vec4 nativeValue126=-((r3).yyyy);r7.w=nativeValue126.w;
vec4 nativeValue127=((r3).xzwx)*((r9).wwww);r3.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue128.w;
vec4 nativeValue129=((r3).xyzw)+((r7).xyzw);r3.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r3).yzxy)*((r9).zxyz);r7.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r9).yzxy,(r3).zxyz,-((r7).xyzx));r7.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r9).wwww,(r3).xyzx,(r7).xyzx);r3.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r3).wwww,(r9).xyzx,(r3).xyzx);r3.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r6).zzxy)*(-((r9).yyzx));r0.yzw=nativeValue135.yzw;
vec4 nativeValue136=fma((r6).yzxy,-((r9).zxyz),-((r0).yzwy));r7.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((r6).xyzx).xyz,(-((r9).xyzx)).xyz));r0.y=nativeValue137.y;
vec4 nativeValue138=-((r0).yyyy);r7.w=nativeValue138.w;
vec4 nativeValue139=((r6).xyzx)*((r9).wwww);r6.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue140.w;
vec4 nativeValue141=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r6).yyzx)*((r9).zzxy);r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=fma((r9).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=fma((r9).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue144.yzw;
vec4 nativeValue145=fma((r6).wwww,(r9).xxyz,(r0).yyzw);r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma((r8).xyzx,(r5).yyyy,(r0).yzwy);r6.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue147.x;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue148.w;
uint nativeUavAddress149=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r6).xyzw;
vec4 nativeValue150=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r6.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=(C_cb0[3]).zzzz;r3.w=nativeValue151.w;
uint nativeUavAddress152=(floatBitsToUint((r6).xxxx)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r3).xyzw;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue153.xyz;
uint nativeUavAddress154=(floatBitsToUint((r6).yyyy)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r1).xyzw;
vec4 nativeValue155=(r5).xxxx;r2.y=nativeValue155.y;
uint nativeUavAddress156=(floatBitsToUint((r6).zzzz)).x;
if(nativeUavAddress156<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress156]=(r2).xyzw;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue157.yzw;
uint nativeUavAddress158=(floatBitsToUint((r6).wwww)).x;
if(nativeUavAddress158<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress158]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
