#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[145];
uniform vec4 C_cb12[8];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue4.y;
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
vec4 nativeValue15=((r1).zzzz)+((C_cb0[21]).xxxx);r2.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(sourceFtou((r2).xxxx));r2.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r2).xxxx))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r2.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r2).xxxx))^(floatBitsToUint((r2).yyyy)));r2.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r2.x=nativeValue20.x;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r2).yyyy))^(floatBitsToUint((r2).xxxx)));r2.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r2.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r2).xxxx))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r2).yyyy))^(floatBitsToUint((r2).xxxx)));r2.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue26.x;
vec4 nativeValue27=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue28.x;
vec4 nativeValue29=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue29.z;
vec4 nativeValue30=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue30.z;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue31.x;
vec4 nativeValue32=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue32.z;
vec4 nativeValue33=((r2).zzzz)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.w=nativeValue33.w;
vec4 nativeValue34=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2e4cccceu,0x2e4cccceu,0x2e4cccceu,0x2e4cccceu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.z=nativeValue34.z;
vec4 nativeValue35=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f400000u,0x2f400000u,0x2f400000u,0x2f400000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r2.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue38.x;
vec4 nativeValue39=((r4).xxxx)*((C_cb0[22]).xxxx);r4.x=nativeValue39.x;
vec4 nativeValue40=((r4).xxxx)/((r2).wwww);r4.w=nativeValue40.w;
vec4 nativeValue41=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue41.x;
vec4 nativeValue42=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue42.w;
vec4 nativeValue43=fma((r2).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue44.x;
vec4 nativeValue45=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue45.w;
vec4 nativeValue46=fma((r2).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue46.y;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue47.x;
vec4 nativeValue48=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue48.x;
vec4 nativeValue49=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue49.z;
vec4 nativeValue50=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.x=nativeValue50.x;
vec4 nativeValue51=inversesqrt((r2).xxxx);r2.x=nativeValue51.x;
vec4 nativeValue52=((r2).xxxx)*((r5).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).zzzz)*((r5).xxyz);r2.xzw=nativeValue53.xzw;
vec4 nativeValue54=((r2).xxzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x3fc00000u)));r2.xzw=nativeValue54.xzw;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan((C_cb0[139]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r5.x=nativeValue55.x;
if(floatBitsToUint((r5).xxxx).x!=0u){
vec4 nativeValue56=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r5.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue57.xyz;
}else{
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan((C_cb0[139]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r6.w=nativeValue58.w;
if(floatBitsToUint((r6).wwww).x!=0u){
vec4 nativeValue59=(-((C_cb0[142]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r0).wwww,(r7).xyzx,(C_cb0[142]).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=(-((C_cb0[141]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r0).wwww,(r7).xyzw,(C_cb0[141]).xyzw);r7.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r6.w=nativeValue63.w;
vec4 nativeValue64=inversesqrt((r6).wwww);r6.w=nativeValue64.w;
vec4 nativeValue65=((r6).wwww)*((r7).xyzw);r5.xyzw=nativeValue65.xyzw;
}else{
vec4 nativeValue66=(-((C_cb0[142]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((C_cb0[142]).xyzx)+(-((C_cb0[143]).xyzx));r8.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r6.w=nativeValue68.w;
vec4 nativeValue69=sqrt((r6).wwww);r6.w=nativeValue69.w;
vec4 nativeValue70=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue70.w;
vec4 nativeValue71=((r7).xyzx)/((r6).wwww);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r8).xyzx).xyz,((r7).xyzx).xyz));r7.w=nativeValue72.w;
vec4 nativeValue73=((r7).wwww)+((r7).wwww);r7.w=nativeValue73.w;
vec4 nativeValue74=fma((r7).wwww,(r7).xyzx,-((r8).xyzx));r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r7.w=nativeValue75.w;
vec4 nativeValue76=sqrt((r7).wwww);r7.w=nativeValue76.w;
vec4 nativeValue77=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue77.w;
vec4 nativeValue78=((r7).xyzx)/((r7).wwww);r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r7).xyzx,(r6).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r7).xyzx)+(-((C_cb0[142]).xyzx));r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[139]).xxxx))*0xffffffffu);r6.w=nativeValue82.w;
if(floatBitsToUint((r6).wwww).x!=0u){
vec4 nativeValue83=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r6.w=nativeValue83.w;
vec4 nativeValue84=sqrt((r6).wwww);r6.w=nativeValue84.w;
vec4 nativeValue85=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue85.w;
vec4 nativeValue86=((C_cb0[143]).xyzx)+(-((C_cb0[144]).xyzx));r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r8).xyzx)/((r6).wwww);r10.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r9).xyzx).xyz,((r10).xyzx).xyz));r7.w=nativeValue88.w;
vec4 nativeValue89=((r7).wwww)+((r7).wwww);r7.w=nativeValue89.w;
vec4 nativeValue90=fma((r7).wwww,(r10).xyzx,-((r9).xyzx));r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.w=nativeValue91.w;
vec4 nativeValue92=sqrt((r7).wwww);r7.w=nativeValue92.w;
vec4 nativeValue93=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue93.w;
vec4 nativeValue94=((r9).xyzx)/((r7).wwww);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r9).xyzx,(r6).wwww,(C_cb0[142]).xyzx);r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r9).xyzx)+(-((C_cb0[143]).xyzx));r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue97.xyz;
}
vec4 nativeValue98=((r0).wwww)*((r0).wwww);r6.w=nativeValue98.w;
vec4 nativeValue99=((r0).wwww)*((r6).wwww);r7.w=nativeValue99.w;
vec4 nativeValue100=((r6).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r8.w=nativeValue100.w;
vec4 nativeValue101=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r8).wwww));r9.x=nativeValue101.x;
vec4 nativeValue102=((r9).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.x=nativeValue102.x;
vec4 nativeValue103=fma((r7).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r8).wwww);r8.w=nativeValue103.w;
vec4 nativeValue104=fma(-((r6).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww);r7.w=nativeValue104.w;
vec4 nativeValue105=((r0).wwww)+((r7).wwww);r7.w=nativeValue105.w;
vec4 nativeValue106=fma((r6).wwww,(r0).wwww,-((r6).wwww));r6.w=nativeValue106.w;
vec4 nativeValue107=((r8).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r9.yzw=nativeValue107.yzw;
vec4 nativeValue108=fma((r9).xxxx,(C_cb0[142]).xyzx,(r9).yzwy);r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r7).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r6).wwww,(r7).xyzx,(r8).xyzx);r6.xyz=nativeValue110.xyz;
vec4 nativeValue111=(-((C_cb0[141]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=fma((r0).wwww,(r7).xyzw,(C_cb0[141]).xyzw);r7.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.y=nativeValue113.y;
vec4 nativeValue114=inversesqrt((r0).yyyy);r0.y=nativeValue114.y;
vec4 nativeValue115=((r0).yyyy)*((r7).xyzw);r5.xyzw=nativeValue115.xyzw;
}
}
vec4 nativeValue116=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue118.y;
vec4 nativeValue119=-((r0).yyyy);r7.w=nativeValue119.w;
vec4 nativeValue120=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue121.w;
vec4 nativeValue122=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.y=nativeValue129.y;
vec4 nativeValue130=-((r0).yyyy);r9.w=nativeValue130.w;
vec4 nativeValue131=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r8).xyzx);r9.xyz=nativeValue131.xyz;
vec4 nativeValue132=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=fma((r5).wwww,(r8).xyzw,(r9).xyzw);r5.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue135.xyz;
vec4 nativeValue136=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue136.y;
vec4 nativeValue137=-((r0).yyyy);r8.w=nativeValue137.w;
vec4 nativeValue138=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue138.xyz;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue139.w;
vec4 nativeValue140=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r6).xyzx)+(-((r7).xyzx));r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r2).wxzw)*(-((r5).yzxy));r7.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r2).zwxz,-((r5).zxyz),-((r7).xyzx));r7.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r2).xzwx).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue148.y;
vec4 nativeValue149=-((r0).yyyy);r7.w=nativeValue149.w;
vec4 nativeValue150=((r2).xzwx)*((r5).wwww);r8.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue151.w;
vec4 nativeValue152=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r5).zzxy)*((r7).yyzx);r2.xzw=nativeValue153.xzw;
vec4 nativeValue154=fma((r5).yyzx,(r7).zzxy,-((r2).xxzw));r2.xzw=nativeValue154.xzw;
vec4 nativeValue155=fma((r5).wwww,(r7).xxyz,(r2).xxzw);r2.xzw=nativeValue155.xzw;
vec4 nativeValue156=fma((r7).wwww,(r5).xxyz,(r2).xxzw);r2.xzw=nativeValue156.xzw;
vec4 nativeValue157=((r6).xyzx)+((r2).xzwx);r4.xyz=nativeValue157.xyz;
vec4 nativeValue158=((r5).wwww)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x00000000u,0x00000000u,0x00000000u)));r6.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=fma((r5).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3e4ccccdu,0xbe4ccccdu,0x3e4ccccdu)),(r6).xyzw);r6.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=((r5).zzxy)*((r6).yyzx);r2.xzw=nativeValue160.xzw;
vec4 nativeValue161=fma((r5).yyzx,(r6).zzxy,-((r2).xxzw));r2.xzw=nativeValue161.xzw;
vec4 nativeValue162=fma((r5).wwww,(r6).xxyz,(r2).xxzw);r2.xzw=nativeValue162.xzw;
vec4 nativeValue163=fma((r6).wwww,(r5).xxyz,(r2).xxzw);r2.xzw=nativeValue163.xzw;
vec4 nativeValue164=fma((C_cb0[135]).xyzx,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x00000000u)),(r2).xzwx);r5.xyz=nativeValue164.xyz;
vec4 nativeValue165=((r4).zzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx));r2.xzw=nativeValue165.xzw;
vec4 nativeValue166=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r2).xzwx));r6.xyz=nativeValue166.xyz;
vec4 nativeValue167=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue167.y;
vec4 nativeValue168=-((r0).yyyy);r6.w=nativeValue168.w;
vec4 nativeValue169=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue169.xyz;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue170.w;
vec4 nativeValue171=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue171.xyzw;
vec4 nativeValue172=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy);r2.xzw=nativeValue172.xzw;
vec4 nativeValue173=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx,(r6).zzxy,-((r2).xxzw));r2.xzw=nativeValue173.xzw;
vec4 nativeValue174=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xxyz,(r2).xxzw);r2.xzw=nativeValue174.xzw;
vec4 nativeValue175=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz,(r2).xxzw);r2.xzw=nativeValue175.xzw;
vec4 nativeValue176=((r2).xxzw)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue176.yzw;
vec4 nativeValue177=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue177.yzw;
vec4 nativeValue178=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue178.y;
vec4 nativeValue179=sqrt((r0).yyyy);r5.w=nativeValue179.w;
vec4 nativeValue180=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue180.y;
vec4 nativeValue181=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue181.x;
uint nativeUavAddress182=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress182<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress182]=(r5).xyzw;
vec4 nativeValue183=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue183.yzw;
uint nativeUavAddress184=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress184<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress184]=(r4).xyzw;
vec4 nativeValue185=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyw=nativeValue185.xyw;
uint nativeUavAddress186=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress186<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress186]=(r1).xyzw;
vec4 nativeValue187=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f400000u,0x2f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f400000u,0x00000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue187.xy;
uint nativeUavAddress188=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress188<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress188]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
