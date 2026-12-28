#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
uniform vec4 C_cb12[8];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.z=nativeValue14.z;
vec4 nativeValue15=((r1).zzzz)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue28=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue30.x;
vec4 nativeValue31=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.y=nativeValue31.y;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue33.x;
vec4 nativeValue34=((r3).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.z=nativeValue34.z;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue37.w;
vec4 nativeValue38=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue38.y;
vec4 nativeValue39=((r3).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r4.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(floatBitsToUint((r0).wwww));r3.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue42.w;
vec4 nativeValue43=vec4(floatBitsToUint((r0).wwww));r3.z=nativeValue43.z;
vec4 nativeValue44=((r3).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r4.yz=nativeValue44.yz;
vec4 nativeValue45=((r3).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2d67d999u)));r3.zw=nativeValue45.zw;
vec4 nativeValue46=fma((r3).xxxx,uintBitsToFloat(uvec4(0xad0c8366u,0xad0c8366u,0xad0c8366u,0xad0c8366u)),uintBitsToFloat(uvec4(0x3f7a4a9du,0x3f7a4a9du,0x3f7a4a9du,0x3f7a4a9du)));r5.x=nativeValue46.x;
vec4 nativeValue47=((r3).zzzz)*((r3).zzzz);r5.y=nativeValue47.y;
vec4 nativeValue48=fma((r5).xxxx,(r5).yyyy,(r3).wwww);r3.w=nativeValue48.w;
vec4 nativeValue49=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue49.w;
vec4 nativeValue50=fma((r3).wwww,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.w=nativeValue50.w;
vec4 nativeValue51=fma((r3).yyyy,uintBitsToFloat(uvec4(0x2ecccccdu,0x30b15f16u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0915f16u,0x00000000u,0x00000000u)));r5.xy=nativeValue51.xy;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r6).yyyz)+((r6).xxxy);r5.zw=nativeValue54.zw;
vec4 nativeValue55=((r5).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r5.zw=nativeValue55.zw;
vec4 nativeValue56=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.zw=nativeValue56.zw;
vec4 nativeValue57=fract((r5).zzzw);r5.zw=nativeValue57.zw;
vec4 nativeValue58=((r5).xyxx)*((r5).zwzz);r5.xy=nativeValue58.xy;
vec4 nativeValue59=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue59.xy;
vec4 nativeValue60=((r5).yyyy)+((r5).xxxx);r3.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(((r3).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r3.y=nativeValue61.y;
vec4 nativeValue62=((r3).yyyy)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r1.w=nativeValue62.w;
vec4 nativeValue63=fma((r3).xxxx,uintBitsToFloat(uvec4(0x2ea50657u,0x3048420fu,0x2f129931u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf90e6c9u,0x3edacd9fu,0x00000000u)));r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(greaterThanEqual((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ece81aau,0x4f1c28f6u,0x4f800000u))))*0xffffffffu);r6.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=fract((r6).xyzx);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r5).xyxx)+((r5).xyxx);r3.xy=nativeValue71.xy;
vec4 nativeValue72=((r3).yyyy)+((r3).xxxx);r3.x=nativeValue72.x;
vec4 nativeValue73=sourceSat(fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxxx));r3.x=nativeValue73.x;
vec4 nativeValue74=fma((r3).xxxx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)));r1.x=nativeValue74.x;
vec4 nativeValue75=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue75.w;
vec4 nativeValue76=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue76.x;
vec4 nativeValue77=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue77.x;
vec4 nativeValue78=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue78.w;
vec4 nativeValue79=vec4(floatBitsToUint((r0).wwww));r3.x=nativeValue79.x;
vec4 nativeValue80=fma((r3).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue80.y;
vec4 nativeValue81=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue81.w;
vec4 nativeValue82=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue82.w;
vec4 nativeValue83=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue83.z;
vec4 nativeValue84=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue84.w;
vec4 nativeValue85=inversesqrt((r0).wwww);r0.w=nativeValue85.w;
vec4 nativeValue86=((r0).wwww)*((r5).xyzx);r5.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r3).wwww)*((r5).xyxz);r3.xyw=nativeValue87.xyw;
vec4 nativeValue88=((r3).xyxw)*(uintBitsToFloat(uvec4(0x40400000u,0x3f800000u,0x00000000u,0x3f800000u)));r3.xyw=nativeValue88.xyw;
vec4 nativeValue89=vec4(dot(((r3).xywx).xyz,((r3).xywx).xyz));r0.w=nativeValue89.w;
vec4 nativeValue90=inversesqrt((r0).wwww);r0.w=nativeValue90.w;
vec4 nativeValue91=((r0).wwww)*((r3).xywx);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x00000000u)));r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue95.w;
vec4 nativeValue96=-((r0).wwww);r6.w=nativeValue96.w;
vec4 nativeValue97=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue98.w;
vec4 nativeValue99=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue103.xyz;
vec4 nativeValue104=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue106.w;
vec4 nativeValue107=-((r0).wwww);r8.w=nativeValue107.w;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r7.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue113.w;
vec4 nativeValue114=-((r0).wwww);r8.w=nativeValue114.w;
vec4 nativeValue115=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue115.xyz;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue116.w;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=(-((r6).xyzx))+((r8).xyzx);r6.xyz=nativeValue122.xyz;
vec4 nativeValue123=((r3).wxyw)*(-((r7).yzxy));r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r3).ywxy,-((r7).zxyz),-((r8).xyzx));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((r3).xywx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue125.y;
vec4 nativeValue126=-((r0).yyyy);r8.w=nativeValue126.w;
vec4 nativeValue127=((r3).xywx)*((r7).wwww);r9.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue128.w;
vec4 nativeValue129=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r7).zxzy)*((r8).yzyx);r3.xyw=nativeValue130.xyw;
vec4 nativeValue131=fma((r7).yzyx,(r8).zxzy,-((r3).xyxw));r3.xyw=nativeValue131.xyw;
vec4 nativeValue132=fma((r7).wwww,(r8).xyxz,(r3).xyxw);r3.xyw=nativeValue132.xyw;
vec4 nativeValue133=fma((r8).wwww,(r7).xyxz,(r3).xyxw);r3.xyw=nativeValue133.xyw;
vec4 nativeValue134=((r6).xyzx)+((r3).xywx);r6.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r5).zxzy)*(-((r7).yzyx));r3.xyw=nativeValue135.xyw;
vec4 nativeValue136=fma((r5).yzxy,-((r7).zxyz),-((r3).xywx));r8.xyz=nativeValue136.xyz;
vec4 nativeValue137=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r0.y=nativeValue137.y;
vec4 nativeValue138=-((r0).yyyy);r8.w=nativeValue138.w;
vec4 nativeValue139=((r5).xyzx)*((r7).wwww);r5.xyz=nativeValue139.xyz;
vec4 nativeValue140=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue140.w;
vec4 nativeValue141=((r5).xyzw)+((r8).xyzw);r5.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r5).yzyx)*((r7).zxzy);r3.xyw=nativeValue142.xyw;
vec4 nativeValue143=fma((r7).yzyx,(r5).zxzy,-((r3).xyxw));r3.xyw=nativeValue143.xyw;
vec4 nativeValue144=fma((r7).wwww,(r5).xyxz,(r3).xyxw);r3.xyw=nativeValue144.xyw;
vec4 nativeValue145=fma((r5).wwww,(r7).xyzx,(r3).xywx);r5.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r6).zxzy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzyx));r3.xyw=nativeValue146.xyw;
vec4 nativeValue147=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r3).xywx));r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue148.y;
vec4 nativeValue149=-((r0).yyyy);r7.w=nativeValue149.w;
vec4 nativeValue150=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r8.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue151.w;
vec4 nativeValue152=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r7).yzyx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxzy);r3.xyw=nativeValue153.xyw;
vec4 nativeValue154=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzyx,(r7).zxzy,-((r3).xyxw));r3.xyw=nativeValue154.xyw;
vec4 nativeValue155=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyxz,(r3).xyxw);r3.xyw=nativeValue155.xyw;
vec4 nativeValue156=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyxz,(r3).xyxw);r3.xyw=nativeValue156.xyw;
vec4 nativeValue157=((r3).xxyw)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue159.y;
vec4 nativeValue160=sqrt((r0).yyyy);r5.w=nativeValue160.w;
vec4 nativeValue161=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue161.x;
uint nativeUavAddress162=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r5).xyzw;
vec4 nativeValue163=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue164.w;
uint nativeUavAddress165=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r6).xyzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue166.y;
uint nativeUavAddress167=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r1).xyzw;
vec4 nativeValue168=(r3).zzzz;r2.w=nativeValue168.w;
uint nativeUavAddress169=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r2).xyzw;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue170.w;
uint nativeUavAddress171=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
