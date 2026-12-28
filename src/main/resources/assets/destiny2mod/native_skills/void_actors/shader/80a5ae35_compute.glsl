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
vec4 nativeValue26=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue26.x;
vec4 nativeValue27=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xb0ce8ba4u,0xae176fb1u,0xaf838e3bu)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3e9ccf29u,0x3f838e3bu)));r2.yzw=nativeValue27.yzw;
vec4 nativeValue28=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4de147aeu,0x4f51eb85u,0x4f800000u))))*0xffffffffu);r4.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r4).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r4.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r4).yzwy)+((r4).xyzx);r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r4).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=fract((r4).xyzx);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r2).yyzw)*((r4).xxyz);r2.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r2).yyzy)+((r2).yyzy);r2.yz=nativeValue35.yz;
vec4 nativeValue36=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue37.y;
vec4 nativeValue38=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3ff33333u,0x3ff33333u,0x3ff33333u,0x3ff33333u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.y=nativeValue38.y;
vec4 nativeValue39=((r0).wwww)*(uintBitsToFloat(uvec4(0xae4ccccdu,0x00000000u,0x2e851eb8u,0x2f800000u)));r1.xzw=nativeValue39.xzw;
vec4 nativeValue40=fma((r0).wwww,uintBitsToFloat(uvec4(0x2f4860ddu,0x2f4860ddu,0x2f4860ddu,0x2f4860ddu)),uintBitsToFloat(uvec4(0xbd2f038eu,0xbd2f038eu,0xbd2f038eu,0xbd2f038eu)));r0.w=nativeValue40.w;
vec4 nativeValue41=((r1).wwww)*((r1).wwww);r2.z=nativeValue41.z;
vec4 nativeValue42=fma((r0).wwww,(r2).zzzz,(r1).zzzz);r0.w=nativeValue42.w;
vec4 nativeValue43=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue43.w;
vec4 nativeValue44=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e0f5c29u,0x3e0f5c29u,0x3e0f5c29u,0x3e0f5c29u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r2).xxxx,uintBitsToFloat(uvec4(0x2f4ccccdu,0x302d0d78u,0x2eba0fd4u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbe42f6e8u,0x3f22f816u,0x00000000u)));r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4dcccccdu,0x4eb4e810u,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r5).yyzw)+((r5).xxyz);r2.xzw=nativeValue48.xzw;
vec4 nativeValue49=((r2).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r2.xzw=nativeValue49.xzw;
vec4 nativeValue50=((r2).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.xzw=nativeValue50.xzw;
vec4 nativeValue51=fract((r2).xxzw);r2.xzw=nativeValue51.xzw;
vec4 nativeValue52=((r4).xxyz)*((r2).xxzw);r2.xzw=nativeValue52.xzw;
vec4 nativeValue53=((r2).xxzx)+((r2).xxzx);r2.xz=nativeValue53.xz;
vec4 nativeValue54=((r2).zzzz)+((r2).xxxx);r2.x=nativeValue54.x;
vec4 nativeValue55=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue55.x;
vec4 nativeValue56=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.z=nativeValue56.z;
vec4 nativeValue57=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue57.z;
vec4 nativeValue58=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue58.x;
vec4 nativeValue59=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.x=nativeValue59.x;
vec4 nativeValue60=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue60.z;
vec4 nativeValue61=vec4(floatBitsToUint((r0).zzzz));r2.x=nativeValue61.x;
vec4 nativeValue62=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.y=nativeValue62.y;
vec4 nativeValue63=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue63.z;
vec4 nativeValue64=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue64.z;
vec4 nativeValue65=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.z=nativeValue65.z;
vec4 nativeValue66=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.z=nativeValue66.z;
vec4 nativeValue67=inversesqrt((r0).zzzz);r0.z=nativeValue67.z;
vec4 nativeValue68=((r0).zzzz)*((r4).xxyz);r2.xzw=nativeValue68.xzw;
vec4 nativeValue69=((r0).wwww)*((r2).xxzw);r2.xzw=nativeValue69.xzw;
vec4 nativeValue70=vec4(dot(((r2).xzwx).xyz,((r2).xzwx).xyz));r0.z=nativeValue70.z;
vec4 nativeValue71=inversesqrt((r0).zzzz);r0.z=nativeValue71.z;
vec4 nativeValue72=((r0).zzzz)*((r2).xzwx);r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r2).yyyy)*((r4).xyzx);r4.xyz=nativeValue73.xyz;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[94]).xxxx);r0.z=nativeValue74.z;
vec4 nativeValue75=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue75.z;
vec4 nativeValue76=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r5.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(sourceFtou((C_cb0[94]).xxxx));r0.z=nativeValue77.z;
vec4 nativeValue78=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue79.z;
vec4 nativeValue80=inversesqrt((r0).zzzz);r0.z=nativeValue80.z;
vec4 nativeValue81=((r0).zzzz)*((r6).yzxy);r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue82.z;
vec4 nativeValue83=sqrt((r0).zzzz);r0.z=nativeValue83.z;
vec4 nativeValue84=((r7).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r7).yzxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r7).xyzx)/((r0).zzzz);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue87.z;
vec4 nativeValue88=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue90.w;
vec4 nativeValue91=-((r0).wwww);r8.w=nativeValue91.w;
vec4 nativeValue92=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue93.w;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzyy)).xy,((r7).yzyy).xy));r0.w=nativeValue101.w;
vec4 nativeValue102=-((r0).wwww);r10.w=nativeValue102.w;
vec4 nativeValue103=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r9).xyzx);r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((r0).zzzz,(r7).xyzw,(r10).xyzw);r7.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r5).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r5).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r5).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue108.z;
vec4 nativeValue109=-((r0).zzzz);r9.w=nativeValue109.w;
vec4 nativeValue110=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue110.xyz;
vec4 nativeValue111=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue111.w;
vec4 nativeValue112=((r5).xyzw)+((r9).xyzw);r5.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r5).zxyz,-((r9).xyzx));r9.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r9).xyzx);r5.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xxyz),(r5).xxyz);r0.yzw=nativeValue116.yzw;
vec4 nativeValue117=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=((r2).wxzw)*(-((r7).yzxy));r5.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r2).zwxz,-((r7).zxyz),-((r5).xyzx));r5.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r2).xzwx).xyz,(-((r7).xyzx)).xyz));r2.y=nativeValue120.y;
vec4 nativeValue121=-((r2).yyyy);r5.w=nativeValue121.w;
vec4 nativeValue122=((r2).xzwx)*((r7).wwww);r2.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue123.w;
vec4 nativeValue124=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r2).yzxy)*((r7).zxyz);r5.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r7).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r7).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r2).wwww,(r7).xyzx,(r2).xyzx);r2.xyz=nativeValue128.xyz;
vec4 nativeValue129=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r4).zzxy)*(-((r7).yyzx));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=fma((r4).yzxy,-((r7).zxyz),-((r0).yzwy));r5.xyz=nativeValue131.xyz;
vec4 nativeValue132=vec4(dot(((r4).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue132.y;
vec4 nativeValue133=-((r0).yyyy);r5.w=nativeValue133.w;
vec4 nativeValue134=((r4).xyzx)*((r7).wwww);r4.xyz=nativeValue134.xyz;
vec4 nativeValue135=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue135.w;
vec4 nativeValue136=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r4).yyzx)*((r7).zzxy);r0.yzw=nativeValue137.yzw;
vec4 nativeValue138=fma((r7).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue138.yzw;
vec4 nativeValue139=fma((r7).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue139.yzw;
vec4 nativeValue140=fma((r4).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue140.yzw;
vec4 nativeValue141=fma((r6).xyzx,(r1).xxxx,(r0).yzwy);r4.xyz=nativeValue141.xyz;
vec4 nativeValue142=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue142.y;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue143.x;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue144.w;
uint nativeUavAddress145=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress145<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress145]=(r4).xyzw;
vec4 nativeValue146=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue147.w;
uint nativeUavAddress148=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r2).xyzw;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue149.x;
uint nativeUavAddress150=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r1).xyzw;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.yzw=nativeValue151.yzw;
uint nativeUavAddress152=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
