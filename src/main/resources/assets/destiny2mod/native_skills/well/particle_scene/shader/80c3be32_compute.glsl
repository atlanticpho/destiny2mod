#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[155];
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
vec4 nativeValue31=((r2).yyyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue31.y;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue32.x;
vec4 nativeValue33=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue34.x;
vec4 nativeValue35=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue35.z;
vec4 nativeValue36=((r2).yyyz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2f800000u,0x2f800000u)));r3.zw=nativeValue36.zw;
vec4 nativeValue37=fma((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x30000000u,0xb21c0000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x42200000u)));r2.zw=nativeValue37.zw;
vec4 nativeValue38=sourceSat((C_cb0[3]).wwww);r4.x=nativeValue38.x;
vec4 nativeValue39=(-((r4).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue39.x;
vec4 nativeValue40=((r2).zzzz)*((r4).xxxx);r2.z=nativeValue40.z;
vec4 nativeValue41=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue43.w;
vec4 nativeValue44=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue44.y;
vec4 nativeValue45=((r2).yyyy)*((C_cb0[22]).xxxx);r2.y=nativeValue45.y;
vec4 nativeValue46=((r2).yyyy)/((r1).wwww);r4.w=nativeValue46.w;
vec4 nativeValue47=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue47.x;
vec4 nativeValue48=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue48.y;
vec4 nativeValue49=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x30c90fdbu,0x00000000u,0x3c8ef998u)));r2.yw=nativeValue49.yw;
vec4 nativeAngle50=(r2).yyyy;
vec4 nativeValue50=sin(nativeAngle50);r5.x=nativeValue50.x;
vec4 nativeValue51=cos(nativeAngle50);r6.x=nativeValue51.x;
vec4 nativeValue52=((r5).xxxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r5.y=nativeValue52.y;
vec4 nativeValue53=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r5.z=nativeValue53.z;
vec4 nativeValue54=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue54.x;
vec4 nativeValue55=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue55.y;
vec4 nativeValue56=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue56.x;
vec4 nativeValue57=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue57.x;
vec4 nativeValue58=((r2).wwww)*((r2).xxxx);r2.x=nativeValue58.x;
vec4 nativeValue59=((r2).xyxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x30c90fdbu,0x00000000u,0x00000000u)));r2.xy=nativeValue59.xy;
vec4 nativeAngle60=(r2).xxxx;
vec4 nativeValue60=sin(nativeAngle60);r2.x=nativeValue60.x;
vec4 nativeValue61=cos(nativeAngle60);r6.x=nativeValue61.x;
vec4 nativeAngle62=(r2).yyyy;
vec4 nativeValue62=sin(nativeAngle62);r7.x=nativeValue62.x;
vec4 nativeValue63=cos(nativeAngle62);r8.x=nativeValue63.x;
vec4 nativeValue64=((r2).xxxx)*((r7).xxxx);r6.y=nativeValue64.y;
vec4 nativeValue65=((r2).xxxx)*((r8).xxxx);r6.z=nativeValue65.z;
vec4 nativeValue66=((r2).zzzz)*((r6).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((C_cb0[149]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue67.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue68=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r6.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue69.xyz;
}else{
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan((C_cb0[149]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r2.w=nativeValue70.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue71=(-((C_cb0[152]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r0).wwww,(r8).xyzx,(C_cb0[152]).xyzx);r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=(-((C_cb0[151]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r0).wwww,(r8).xyzw,(C_cb0[151]).xyzw);r8.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r2.w=nativeValue75.w;
vec4 nativeValue76=inversesqrt((r2).wwww);r2.w=nativeValue76.w;
vec4 nativeValue77=((r2).wwww)*((r8).xyzw);r6.xyzw=nativeValue77.xyzw;
}else{
vec4 nativeValue78=(-((C_cb0[152]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=((C_cb0[152]).xyzx)+(-((C_cb0[153]).xyzx));r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r2.w=nativeValue80.w;
vec4 nativeValue81=sqrt((r2).wwww);r2.w=nativeValue81.w;
vec4 nativeValue82=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue82.w;
vec4 nativeValue83=((r8).xyzx)/((r2).wwww);r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r9).xyzx).xyz,((r8).xyzx).xyz));r7.w=nativeValue84.w;
vec4 nativeValue85=((r7).wwww)+((r7).wwww);r7.w=nativeValue85.w;
vec4 nativeValue86=fma((r7).wwww,(r8).xyzx,-((r9).xyzx));r8.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r7.w=nativeValue87.w;
vec4 nativeValue88=sqrt((r7).wwww);r7.w=nativeValue88.w;
vec4 nativeValue89=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue89.w;
vec4 nativeValue90=((r8).xyzx)/((r7).wwww);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r8).xyzx,(r2).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r8).xyzx)+(-((C_cb0[152]).xyzx));r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue93.xyz;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[149]).xxxx))*0xffffffffu);r2.w=nativeValue94.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue95=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r2.w=nativeValue95.w;
vec4 nativeValue96=sqrt((r2).wwww);r2.w=nativeValue96.w;
vec4 nativeValue97=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue97.w;
vec4 nativeValue98=((C_cb0[153]).xyzx)+(-((C_cb0[154]).xyzx));r10.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r9).xyzx)/((r2).wwww);r11.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot(((r10).xyzx).xyz,((r11).xyzx).xyz));r7.w=nativeValue100.w;
vec4 nativeValue101=((r7).wwww)+((r7).wwww);r7.w=nativeValue101.w;
vec4 nativeValue102=fma((r7).wwww,(r11).xyzx,-((r10).xyzx));r10.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r7.w=nativeValue103.w;
vec4 nativeValue104=sqrt((r7).wwww);r7.w=nativeValue104.w;
vec4 nativeValue105=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue105.w;
vec4 nativeValue106=((r10).xyzx)/((r7).wwww);r10.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r10).xyzx,(r2).wwww,(C_cb0[152]).xyzx);r10.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r10).xyzx)+(-((C_cb0[153]).xyzx));r10.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue109.xyz;
}
vec4 nativeValue110=((r0).wwww)*((r0).wwww);r2.w=nativeValue110.w;
vec4 nativeValue111=((r0).wwww)*((r2).wwww);r7.w=nativeValue111.w;
vec4 nativeValue112=((r2).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r8.w=nativeValue112.w;
vec4 nativeValue113=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r8).wwww));r9.w=nativeValue113.w;
vec4 nativeValue114=((r9).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue114.w;
vec4 nativeValue115=fma((r7).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r8).wwww);r8.w=nativeValue115.w;
vec4 nativeValue116=fma(-((r2).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww);r7.w=nativeValue116.w;
vec4 nativeValue117=((r0).wwww)+((r7).wwww);r7.w=nativeValue117.w;
vec4 nativeValue118=fma((r2).wwww,(r0).wwww,-((r2).wwww));r2.w=nativeValue118.w;
vec4 nativeValue119=((r8).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r10.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r9).wwww,(C_cb0[152]).xyzx,(r10).xyzx);r10.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r7).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r2).wwww,(r8).xyzx,(r9).xyzx);r7.xyz=nativeValue122.xyz;
vec4 nativeValue123=(-((C_cb0[151]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=fma((r0).wwww,(r8).xyzw,(C_cb0[151]).xyzw);r8.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.y=nativeValue125.y;
vec4 nativeValue126=inversesqrt((r0).yyyy);r0.y=nativeValue126.y;
vec4 nativeValue127=((r0).yyyy)*((r8).xyzw);r6.xyzw=nativeValue127.xyzw;
}
}
vec4 nativeValue128=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue129.xyz;
vec4 nativeValue130=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue130.y;
vec4 nativeValue131=-((r0).yyyy);r8.w=nativeValue131.w;
vec4 nativeValue132=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue132.xyz;
vec4 nativeValue133=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue133.w;
vec4 nativeValue134=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue139.xyz;
vec4 nativeValue140=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r6).xyzx).xyz));r0.y=nativeValue141.y;
vec4 nativeValue142=-((r0).yyyy);r10.w=nativeValue142.w;
vec4 nativeValue143=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r9).xyzx);r10.xyz=nativeValue143.xyz;
vec4 nativeValue144=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=fma((r6).wwww,(r9).xyzw,(r10).xyzw);r6.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue148.y;
vec4 nativeValue149=-((r0).yyyy);r9.w=nativeValue149.w;
vec4 nativeValue150=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue151.w;
vec4 nativeValue152=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue153.xyz;
vec4 nativeValue154=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r9).xyzx);r7.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue156.yzw;
vec4 nativeValue157=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue157.yzw;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xw=nativeValue158.xw;
vec4 nativeValue159=((r5).zwyz)*(-((r6).yzxy));r7.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r5).yzwy,-((r6).zxyz),-((r7).xyzx));r7.xyz=nativeValue160.xyz;
vec4 nativeValue161=vec4(dot(((r5).yzyy).xy,(-((r6).yzyy)).xy));r2.w=nativeValue161.w;
vec4 nativeValue162=-((r2).wwww);r7.w=nativeValue162.w;
vec4 nativeValue163=fma((r6).wwww,(r5).xyzw,(r7).xyzw);r5.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=((r5).yzxy)*((r6).zxyz);r7.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r6).yzxy,(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r6).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r5).wwww,(r6).xyzx,(r5).xyzx);r5.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r0).yzwy)+((r5).xyzx);r5.xyz=nativeValue168.xyz;
vec4 nativeValue169=((r2).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue169.yzw;
vec4 nativeValue170=fma((r2).yzxy,-((r6).zxyz),-((r0).yzwy));r7.xyz=nativeValue170.xyz;
vec4 nativeValue171=vec4(dot(((r2).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue171.y;
vec4 nativeValue172=-((r0).yyyy);r7.w=nativeValue172.w;
vec4 nativeValue173=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue173.xyz;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue174.w;
vec4 nativeValue175=((r2).xyzw)+((r7).xyzw);r2.xyzw=nativeValue175.xyzw;
vec4 nativeValue176=((r2).yyzx)*((r6).zzxy);r0.yzw=nativeValue176.yzw;
vec4 nativeValue177=fma((r6).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue177.yzw;
vec4 nativeValue178=fma((r6).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue178.yzw;
vec4 nativeValue179=fma((r2).wwww,(r6).xyzx,(r0).yzwy);r4.xyz=nativeValue179.xyz;
vec4 nativeValue180=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue180.y;
vec4 nativeValue181=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue181.x;
uint nativeUavAddress182=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress182<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress182]=(r4).xyzw;
vec4 nativeValue183=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue183.yzw;
vec4 nativeValue184=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue184.w;
uint nativeUavAddress185=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress185<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress185]=(r5).xyzw;
vec4 nativeValue186=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue186.xz;
uint nativeUavAddress187=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress187<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress187]=(r1).xyzw;
uint nativeUavAddress188=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress188<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress188]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
