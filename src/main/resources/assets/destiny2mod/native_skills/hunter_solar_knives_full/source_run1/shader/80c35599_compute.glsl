#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[173];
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.y=nativeValue14.y;
vec4 nativeValue15=((r1).yyyy)+((C_cb0[21]).xxxx);r2.x=nativeValue15.x;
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
vec4 nativeValue28=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue29.x;
vec4 nativeValue30=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue30.y;
vec4 nativeValue31=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue31.x;
vec4 nativeValue32=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue32.z;
vec4 nativeValue33=((r2).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2f800000u,0x00000000u)));r3.yz=nativeValue33.yz;
vec4 nativeValue34=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2fe00000u,0x2fe00000u,0x2fe00000u,0x2fe00000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue37.y;
vec4 nativeValue38=((r2).yyyy)*((C_cb0[22]).xxxx);r2.y=nativeValue38.y;
vec4 nativeValue39=((r2).yyyy)/((r1).wwww);r4.w=nativeValue39.w;
vec4 nativeValue40=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue40.x;
vec4 nativeValue41=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue41.y;
vec4 nativeValue42=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue43.x;
vec4 nativeValue44=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue44.y;
vec4 nativeValue45=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue45.y;
vec4 nativeValue46=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue46.x;
vec4 nativeValue47=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue47.x;
vec4 nativeValue48=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue48.z;
vec4 nativeValue49=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.x=nativeValue49.x;
vec4 nativeValue50=inversesqrt((r2).xxxx);r2.x=nativeValue50.x;
vec4 nativeValue51=((r2).xxxx)*((r5).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)*(uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x00000000u)));r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(lessThan((C_cb0[167]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue53.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue54=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r5.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue55.xyz;
}else{
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan((C_cb0[167]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r2.w=nativeValue56.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue57=(-((C_cb0[170]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r0).wwww,(r7).xyzx,(C_cb0[170]).xyzx);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((C_cb0[169]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r0).wwww,(r7).xyzw,(C_cb0[169]).xyzw);r7.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r2.w=nativeValue61.w;
vec4 nativeValue62=inversesqrt((r2).wwww);r2.w=nativeValue62.w;
vec4 nativeValue63=((r2).wwww)*((r7).xyzw);r5.xyzw=nativeValue63.xyzw;
}else{
vec4 nativeValue64=(-((C_cb0[170]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=((C_cb0[170]).xyzx)+(-((C_cb0[171]).xyzx));r8.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r2.w=nativeValue66.w;
vec4 nativeValue67=sqrt((r2).wwww);r2.w=nativeValue67.w;
vec4 nativeValue68=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue68.w;
vec4 nativeValue69=((r7).xyzx)/((r2).wwww);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot(((r8).xyzx).xyz,((r7).xyzx).xyz));r6.w=nativeValue70.w;
vec4 nativeValue71=((r6).wwww)+((r6).wwww);r6.w=nativeValue71.w;
vec4 nativeValue72=fma((r6).wwww,(r7).xyzx,-((r8).xyzx));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r6.w=nativeValue73.w;
vec4 nativeValue74=sqrt((r6).wwww);r6.w=nativeValue74.w;
vec4 nativeValue75=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue75.w;
vec4 nativeValue76=((r7).xyzx)/((r6).wwww);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r7).xyzx,(r2).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r7).xyzx)+(-((C_cb0[170]).xyzx));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[167]).xxxx))*0xffffffffu);r2.w=nativeValue80.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue81=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r2.w=nativeValue81.w;
vec4 nativeValue82=sqrt((r2).wwww);r2.w=nativeValue82.w;
vec4 nativeValue83=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue83.w;
vec4 nativeValue84=((C_cb0[171]).xyzx)+(-((C_cb0[172]).xyzx));r9.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r8).xyzx)/((r2).wwww);r10.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r9).xyzx).xyz,((r10).xyzx).xyz));r6.w=nativeValue86.w;
vec4 nativeValue87=((r6).wwww)+((r6).wwww);r6.w=nativeValue87.w;
vec4 nativeValue88=fma((r6).wwww,(r10).xyzx,-((r9).xyzx));r9.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r6.w=nativeValue89.w;
vec4 nativeValue90=sqrt((r6).wwww);r6.w=nativeValue90.w;
vec4 nativeValue91=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue91.w;
vec4 nativeValue92=((r9).xyzx)/((r6).wwww);r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r9).xyzx,(r2).wwww,(C_cb0[170]).xyzx);r9.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r9).xyzx)+(-((C_cb0[171]).xyzx));r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue95.xyz;
}
vec4 nativeValue96=((r0).wwww)*((r0).wwww);r2.w=nativeValue96.w;
vec4 nativeValue97=((r0).wwww)*((r2).wwww);r6.w=nativeValue97.w;
vec4 nativeValue98=((r2).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r7.w=nativeValue98.w;
vec4 nativeValue99=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r7).wwww));r8.w=nativeValue99.w;
vec4 nativeValue100=((r8).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue100.w;
vec4 nativeValue101=fma((r6).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r7).wwww);r7.w=nativeValue101.w;
vec4 nativeValue102=fma(-((r2).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).wwww);r6.w=nativeValue102.w;
vec4 nativeValue103=((r0).wwww)+((r6).wwww);r6.w=nativeValue103.w;
vec4 nativeValue104=fma((r2).wwww,(r0).wwww,-((r2).wwww));r2.w=nativeValue104.w;
vec4 nativeValue105=((r7).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r9.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r8).wwww,(C_cb0[170]).xyzx,(r9).xyzx);r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r6).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r2).wwww,(r7).xyzx,(r8).xyzx);r6.xyz=nativeValue108.xyz;
vec4 nativeValue109=(-((C_cb0[169]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=fma((r0).wwww,(r7).xyzw,(C_cb0[169]).xyzw);r7.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.y=nativeValue111.y;
vec4 nativeValue112=inversesqrt((r0).yyyy);r0.y=nativeValue112.y;
vec4 nativeValue113=((r0).yyyy)*((r7).xyzw);r5.xyzw=nativeValue113.xyzw;
}
}
vec4 nativeValue114=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue116.y;
vec4 nativeValue117=-((r0).yyyy);r7.w=nativeValue117.w;
vec4 nativeValue118=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue119.w;
vec4 nativeValue120=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.y=nativeValue127.y;
vec4 nativeValue128=-((r0).yyyy);r9.w=nativeValue128.w;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r8).xyzx);r9.xyz=nativeValue129.xyz;
vec4 nativeValue130=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((r5).wwww,(r8).xyzw,(r9).xyzw);r5.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue133.xyz;
vec4 nativeValue134=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue134.y;
vec4 nativeValue135=-((r0).yyyy);r8.w=nativeValue135.w;
vec4 nativeValue136=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue137.w;
vec4 nativeValue138=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue138.xyzw;
vec4 nativeValue139=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=((r0).yyzw)+(-((r7).xxyz));r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=((r2).zxyz)*(-((r5).yzxy));r6.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r2).yzxy,-((r5).zxyz),-((r6).xyzx));r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=vec4(dot(((r2).xyzx).xyz,(-((r5).xyzx)).xyz));r2.w=nativeValue146.w;
vec4 nativeValue147=-((r2).wwww);r6.w=nativeValue147.w;
vec4 nativeValue148=((r2).xyzx)*((r5).wwww);r2.xyz=nativeValue148.xyz;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue149.w;
vec4 nativeValue150=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=((r2).yzxy)*((r5).zxyz);r6.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((r5).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r5).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma((r2).wwww,(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue154.xyz;
vec4 nativeValue155=((r0).yzwy)+((r2).xyzx);r2.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r5).wwww)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x00000000u,0x00000000u)));r6.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=fma((r5).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3dcccccdu,0xbdcccccdu,0x3dcccccdu)),(r6).xyzw);r6.xyzw=nativeValue157.xyzw;
vec4 nativeValue158=((r5).zzxy)*((r6).yyzx);r0.yzw=nativeValue158.yzw;
vec4 nativeValue159=fma((r5).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue159.yzw;
vec4 nativeValue160=fma((r5).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue160.yzw;
vec4 nativeValue161=fma((r6).wwww,(r5).xyzx,(r0).yzwy);r4.xyz=nativeValue161.xyz;
vec4 nativeValue162=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue162.y;
vec4 nativeValue163=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue163.x;
uint nativeUavAddress164=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress164<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress164]=(r4).xyzw;
vec4 nativeValue165=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue165.yzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue166.w;
uint nativeUavAddress167=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r2).xyzw;
vec4 nativeValue168=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue168.xz;
uint nativeUavAddress169=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress169<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress169]=(r1).xyzw;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue170.w;
uint nativeUavAddress171=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress171<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress171]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
