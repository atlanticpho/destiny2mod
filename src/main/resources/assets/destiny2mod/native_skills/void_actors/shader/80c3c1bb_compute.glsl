#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue10.w;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).zzzw));r0.zw=nativeValue11.zw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).zzzz)));r0.z=nativeValue12.z;
vec4 nativeValue13=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.y=nativeValue14.y;
vec4 nativeValue15=((r1).yyyy)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue26.w;
vec4 nativeValue27=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue27.x;
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue30.x;
vec4 nativeValue31=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r4.x=nativeValue36.x;
vec4 nativeValue37=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue37.y;
vec4 nativeValue38=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue38.w;
vec4 nativeValue39=vec4(floatBitsToUint((r0).wwww));r4.x=nativeValue39.x;
vec4 nativeValue40=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue40.z;
vec4 nativeValue41=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue41.w;
vec4 nativeValue42=vec4(floatBitsToUint((r0).wwww));r4.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue43.w;
vec4 nativeValue44=vec4(floatBitsToUint((r0).wwww));r4.y=nativeValue44.y;
vec4 nativeValue45=sourceSat((C_cb0[3]).zzzz);r4.z=nativeValue45.z;
vec4 nativeValue46=fma((r4).zzzz,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r4.z=nativeValue46.z;
vec4 nativeValue47=((r4).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x300ae45cu,0x00000000u,0x00000000u)));r5.xy=nativeValue47.xy;
vec4 nativeValue48=fma((r4).xxxx,uintBitsToFloat(uvec4(0x2e2e45c3u,0x2e2e45c3u,0x2e2e45c3u,0x2e2e45c3u)),uintBitsToFloat(uvec4(0xbfab9179u,0xbfab9179u,0xbfab9179u,0xbfab9179u)));r4.x=nativeValue48.x;
vec4 nativeValue49=((r5).xxxx)*((r5).xxxx);r4.w=nativeValue49.w;
vec4 nativeValue50=sourceSat(fma((r4).xxxx,(r4).wwww,(r5).yyyy));r4.x=nativeValue50.x;
vec4 nativeValue51=((r4).xxxx)*((r4).zzzz);r4.x=nativeValue51.x;
vec4 nativeValue52=((r4).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2d8d3e0cu,0x00000000u)));r6.xz=nativeValue52.xz;
vec4 nativeValue53=fma((r4).yyyy,uintBitsToFloat(uvec4(0x2f7df666u,0x2f7df666u,0x2f7df666u,0x2f7df666u)),uintBitsToFloat(uvec4(0xbd79e27au,0xbd79e27au,0xbd79e27au,0xbd79e27au)));r4.y=nativeValue53.y;
vec4 nativeValue54=((r6).xxxx)*((r6).xxxx);r4.z=nativeValue54.z;
vec4 nativeValue55=fma((r4).yyyy,(r4).zzzz,(r6).zzzz);r4.y=nativeValue55.y;
vec4 nativeValue56=sourceMax((r4).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.y=nativeValue56.y;
vec4 nativeValue57=fma((r4).yyyy,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)),uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r4.y=nativeValue57.y;
vec4 nativeValue58=((r4).yyyy)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r2.y=nativeValue58.y;
vec4 nativeValue59=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue59.w;
vec4 nativeValue60=vec4(floatBitsToUint((r0).wwww));r4.y=nativeValue60.y;
vec4 nativeValue61=((r4).xyxx)*(uintBitsToFloat(uvec4(0x41200000u,0x30c90fdbu,0x00000000u,0x00000000u)));r4.xy=nativeValue61.xy;
vec4 nativeAngle62=(r4).yyyy;
vec4 nativeValue62=sin(nativeAngle62);r7.x=nativeValue62.x;
vec4 nativeValue63=cos(nativeAngle62);r8.x=nativeValue63.x;
vec4 nativeValue64=((r4).xxxx)*((r7).xxxx);r7.y=nativeValue64.y;
vec4 nativeValue65=((r4).xxxx)*((r8).xxxx);r7.z=nativeValue65.z;
vec4 nativeValue66=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue66.w;
vec4 nativeValue67=vec4(floatBitsToUint((r0).wwww));r4.x=nativeValue67.x;
vec4 nativeValue68=fma((r4).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.x=nativeValue68.x;
vec4 nativeValue69=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue69.w;
vec4 nativeValue70=vec4(floatBitsToUint((r0).wwww));r4.w=nativeValue70.w;
vec4 nativeValue71=fma((r4).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.y=nativeValue71.y;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue72.w;
vec4 nativeValue73=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue73.w;
vec4 nativeValue74=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.z=nativeValue74.z;
vec4 nativeValue75=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.w=nativeValue75.w;
vec4 nativeValue76=inversesqrt((r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=((r0).wwww)*((r4).xyzx);r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=((C_cb9[int(floatBitsToInt(r0).z)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx);r5.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).yzwy));r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue80.w;
vec4 nativeValue81=-((r0).wwww);r8.w=nativeValue81.w;
vec4 nativeValue82=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue82.xyz;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue83.w;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r8).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy));r5.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx),(r8).zzxy,-((r5).yyzw));r5.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xxyz,(r5).yyzw);r5.yzw=nativeValue87.yzw;
vec4 nativeValue88=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r5).yyzw);r5.yzw=nativeValue88.yzw;
vec4 nativeValue89=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue91.w;
vec4 nativeValue92=-((r0).wwww);r9.w=nativeValue92.w;
vec4 nativeValue93=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r8).xyzx);r9.xyz=nativeValue93.xyz;
vec4 nativeValue94=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue98.w;
vec4 nativeValue99=-((r0).wwww);r9.w=nativeValue99.w;
vec4 nativeValue100=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r10.xyz=nativeValue100.xyz;
vec4 nativeValue101=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue101.w;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r10).xyzw,(r9).xyzw);r9.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=((r9).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r9).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r9).xxyz);r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=((r0).yyzw)+(-((r5).yyzw));r0.yzw=nativeValue107.yzw;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue108.xw;
vec4 nativeValue109=((r7).zzwy)*(-((r8).yyzx));r5.yzw=nativeValue109.yzw;
vec4 nativeValue110=fma((r7).yzwy,-((r8).zxyz),-((r5).yzwy));r9.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((r7).yzyy).xy,(-((r8).yzyy)).xy));r4.w=nativeValue111.w;
vec4 nativeValue112=-((r4).wwww);r9.w=nativeValue112.w;
vec4 nativeValue113=fma((r8).wwww,(r7).xyzw,(r9).xyzw);r7.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r7).yyzx)*((r8).zzxy);r5.yzw=nativeValue114.yzw;
vec4 nativeValue115=fma((r8).yyzx,(r7).zzxy,-((r5).yyzw));r5.yzw=nativeValue115.yzw;
vec4 nativeValue116=fma((r8).wwww,(r7).xxyz,(r5).yyzw);r5.yzw=nativeValue116.yzw;
vec4 nativeValue117=fma((r7).wwww,(r8).xxyz,(r5).yyzw);r5.yzw=nativeValue117.yzw;
vec4 nativeValue118=((r0).yzwy)+((r5).yzwy);r7.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r4).zzxy)*(-((r8).yyzx));r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=fma((r4).yzxy,-((r8).zxyz),-((r0).yzwy));r9.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((r4).xyzx).xyz,(-((r8).xyzx)).xyz));r0.y=nativeValue121.y;
vec4 nativeValue122=-((r0).yyyy);r9.w=nativeValue122.w;
vec4 nativeValue123=((r4).xyzx)*((r8).wwww);r4.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue124.w;
vec4 nativeValue125=((r4).xyzw)+((r9).xyzw);r4.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((r4).yyzx)*((r8).zzxy);r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((r8).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=fma((r8).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=fma((r4).wwww,(r8).xyzx,(r0).yzwy);r4.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue130.x;
vec4 nativeValue131=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue131.w;
uint nativeUavAddress132=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r4).xyzw;
vec4 nativeValue133=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue134.w;
uint nativeUavAddress135=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r7).xyzw;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xzw=nativeValue136.xzw;
uint nativeUavAddress137=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r1).xyzw;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.x=nativeValue138.x;
uint nativeUavAddress139=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress139<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress139]=(r2).xyzw;
vec4 nativeValue140=(r5).xxxx;r3.w=nativeValue140.w;
uint nativeUavAddress141=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress141<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress141]=(r3).xyzw;
vec4 nativeValue142=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue142.y;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue143.w;
uint nativeUavAddress144=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress144<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress144]=(r6).xwww;
}
return;
}

void main(){d2SourceCompute();}
