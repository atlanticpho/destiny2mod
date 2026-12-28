#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[144];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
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
vec4 nativeValue30=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2ef523b3u,0x305d41d5u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc01d41d5u,0x00000000u,0x00000000u)));r4.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f533333u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue33.zw;
vec4 nativeValue34=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue34.zw;
vec4 nativeValue35=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue35.zw;
vec4 nativeValue36=fract((r4).zzzw);r4.zw=nativeValue36.zw;
vec4 nativeValue37=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue37.xy;
vec4 nativeValue38=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue38.xy;
vec4 nativeValue39=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue39.w;
vec4 nativeValue40=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.w=nativeValue40.w;
vec4 nativeValue41=fma((r2).wwww,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.w=nativeValue41.w;
vec4 nativeValue42=((r2).yzyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue42.xy;
vec4 nativeValue43=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30400000u,0x2d70f16fu,0x30400000u,0x2ba3d70au)),uintBitsToFloat(uvec4(0x00000000u,0x3ee9695eu,0xc0000000u,0x3c23d70au)));r4.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4e1eb852u,0x4f55c28fu,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=fract((r5).xyzx);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r4).xyxx)+((r4).xyxx);r4.xy=nativeValue51.xy;
vec4 nativeValue52=((r4).yyyy)+((r4).xxxx);r2.y=nativeValue52.y;
vec4 nativeValue53=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue53.y;
vec4 nativeValue54=((r2).yyyy)+(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue54.xy;
vec4 nativeValue55=sourceSat(((r4).xyxx)+((r4).xyxx));r4.xy=nativeValue55.xy;
vec4 nativeValue56=((r4).xyxx)*(uintBitsToFloat(uvec4(0xc1a00000u,0xc1200000u,0x00000000u,0x00000000u)));r4.xy=nativeValue56.xy;
vec4 nativeValue57=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r4).xyxx).xy));r2.y=nativeValue57.y;
vec4 nativeValue58=((r2).yyyy)+(uintBitsToFloat(uvec4(0x42dc0000u,0x42dc0000u,0x42dc0000u,0x42dc0000u)));r2.y=nativeValue58.y;
vec4 nativeValue59=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2ecccccdu,0x30b15f16u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0915f16u,0x00000000u,0x00000000u)));r4.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r5).yzyy)+((r5).xyxx);r5.xy=nativeValue62.xy;
vec4 nativeValue63=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue63.xy;
vec4 nativeValue64=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue64.xy;
vec4 nativeValue65=fract((r5).xyxx);r5.xy=nativeValue65.xy;
vec4 nativeValue66=((r4).xyxx)*((r5).xyxx);r4.xy=nativeValue66.xy;
vec4 nativeValue67=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue67.xy;
vec4 nativeValue68=((r4).yyyy)+((r4).xxxx);r2.z=nativeValue68.z;
vec4 nativeValue69=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue69.z;
vec4 nativeValue70=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.w=nativeValue70.w;
vec4 nativeValue71=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue71.w;
vec4 nativeValue72=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue72.w;
vec4 nativeValue73=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue73.z;
vec4 nativeValue74=((r2).zzzz)*((C_cb0[22]).xxxx);r2.z=nativeValue74.z;
vec4 nativeValue75=((r2).zzzz)/((r1).wwww);r5.w=nativeValue75.w;
vec4 nativeValue76=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue76.x;
vec4 nativeValue77=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue77.x;
vec4 nativeValue78=((r2).xyxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x3c8ef998u,0x00000000u,0x00000000u)));r2.xy=nativeValue78.xy;
vec4 nativeAngle79=(r2).xxxx;
vec4 nativeValue79=sin(nativeAngle79);r2.x=nativeValue79.x;
vec4 nativeValue80=cos(nativeAngle79);r4.x=nativeValue80.x;
vec4 nativeValue81=((r4).wwww)*((r2).xxxx);r6.y=nativeValue81.y;
vec4 nativeValue82=((r4).wwww)*((r4).xxxx);r6.z=nativeValue82.z;
vec4 nativeAngle83=(r2).yyyy;
vec4 nativeValue83=sin(nativeAngle83);r2.x=nativeValue83.x;
vec4 nativeValue84=cos(nativeAngle83);r4.x=nativeValue84.x;
vec4 nativeValue85=vec4(dot(((r6).yzyy).xy,((r6).yzyy).xy));r2.y=nativeValue85.y;
vec4 nativeValue86=sqrt((r2).yyyy);r2.y=nativeValue86.y;
vec4 nativeValue87=sourceMax((r2).yyyy,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r2.y=nativeValue87.y;
vec4 nativeValue88=((r6).yyzy)/((r2).yyyy);r2.yz=nativeValue88.yz;
vec4 nativeValue89=((r2).xxxx)*((r2).yyzy);r4.yz=nativeValue89.yz;
vec4 nativeValue90=((r2).wwww)*((r4).xyzx);r2.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan((C_cb0[138]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue91.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue92=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r4.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue93.xyz;
}else{
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan((C_cb0[138]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r2.w=nativeValue94.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue95=(-((C_cb0[141]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r0).wwww,(r8).xyzx,(C_cb0[141]).xyzx);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=(-((C_cb0[140]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((r0).wwww,(r8).xyzw,(C_cb0[140]).xyzw);r8.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r2.w=nativeValue99.w;
vec4 nativeValue100=inversesqrt((r2).wwww);r2.w=nativeValue100.w;
vec4 nativeValue101=((r2).wwww)*((r8).xyzw);r4.xyzw=nativeValue101.xyzw;
}else{
vec4 nativeValue102=(-((C_cb0[141]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=((C_cb0[141]).xyzx)+(-((C_cb0[142]).xyzx));r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r2.w=nativeValue104.w;
vec4 nativeValue105=sqrt((r2).wwww);r2.w=nativeValue105.w;
vec4 nativeValue106=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue106.w;
vec4 nativeValue107=((r8).xyzx)/((r2).wwww);r10.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r9).xyzx).xyz,((r10).xyzx).xyz));r7.w=nativeValue108.w;
vec4 nativeValue109=((r7).wwww)+((r7).wwww);r7.w=nativeValue109.w;
vec4 nativeValue110=fma((r7).wwww,(r10).xyzx,-((r9).xyzx));r10.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r7.w=nativeValue111.w;
vec4 nativeValue112=sqrt((r7).wwww);r7.w=nativeValue112.w;
vec4 nativeValue113=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue113.w;
vec4 nativeValue114=((r10).xyzx)/((r7).wwww);r10.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r10).xyzx,(r2).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r10.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r10).xyzx)+(-((C_cb0[141]).xyzx));r10.xyz=nativeValue116.xyz;
vec4 nativeValue117=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[138]).xxxx))*0xffffffffu);r2.w=nativeValue117.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue118=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r2.w=nativeValue118.w;
vec4 nativeValue119=sqrt((r2).wwww);r2.w=nativeValue119.w;
vec4 nativeValue120=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue120.w;
vec4 nativeValue121=((C_cb0[142]).xyzx)+(-((C_cb0[143]).xyzx));r11.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r9).xyzx)/((r2).wwww);r12.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot(((r11).xyzx).xyz,((r12).xyzx).xyz));r7.w=nativeValue123.w;
vec4 nativeValue124=((r7).wwww)+((r7).wwww);r7.w=nativeValue124.w;
vec4 nativeValue125=fma((r7).wwww,(r12).xyzx,-((r11).xyzx));r11.xyz=nativeValue125.xyz;
vec4 nativeValue126=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r7.w=nativeValue126.w;
vec4 nativeValue127=sqrt((r7).wwww);r7.w=nativeValue127.w;
vec4 nativeValue128=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue128.w;
vec4 nativeValue129=((r11).xyzx)/((r7).wwww);r11.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r11).xyzx,(r2).wwww,(C_cb0[141]).xyzx);r11.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r11).xyzx)+(-((C_cb0[142]).xyzx));r11.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue132.xyz;
}else{
vec4 nativeValue133=(r9).xyzx;r11.xyz=nativeValue133.xyz;
}
vec4 nativeValue134=(-((r9).xyzx))+((r11).xyzx);r11.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r9).xyzx);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),-((r8).xyzx));r10.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r10).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r0).wwww)*((r0).wwww);r2.w=nativeValue138.w;
vec4 nativeValue139=((r0).wwww)*((r2).wwww);r7.w=nativeValue139.w;
vec4 nativeValue140=((r2).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r8.w=nativeValue140.w;
vec4 nativeValue141=fma((r7).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r8).wwww));r9.w=nativeValue141.w;
vec4 nativeValue142=((r9).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue142.w;
vec4 nativeValue143=fma((r7).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r8).wwww);r8.w=nativeValue143.w;
vec4 nativeValue144=fma(-((r2).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww);r7.w=nativeValue144.w;
vec4 nativeValue145=((r0).wwww)+((r7).wwww);r7.w=nativeValue145.w;
vec4 nativeValue146=fma((r2).wwww,(r0).wwww,-((r2).wwww));r2.w=nativeValue146.w;
vec4 nativeValue147=((r8).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r10.xyz=nativeValue147.xyz;
vec4 nativeValue148=fma((r9).wwww,(C_cb0[141]).xyzx,(r10).xyzx);r10.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r7).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r2).wwww,(r8).xyzx,(r9).xyzx);r7.xyz=nativeValue150.xyz;
vec4 nativeValue151=(-((C_cb0[140]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=fma((r0).wwww,(r8).xyzw,(C_cb0[140]).xyzw);r8.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.y=nativeValue153.y;
vec4 nativeValue154=inversesqrt((r0).yyyy);r0.y=nativeValue154.y;
vec4 nativeValue155=((r0).yyyy)*((r8).xyzw);r4.xyzw=nativeValue155.xyzw;
}
}
vec4 nativeValue156=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue157.xyz;
vec4 nativeValue158=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue158.y;
vec4 nativeValue159=-((r0).yyyy);r8.w=nativeValue159.w;
vec4 nativeValue160=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue160.xyz;
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue161.w;
vec4 nativeValue162=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue163.xyz;
vec4 nativeValue164=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue166.xyz;
vec4 nativeValue167=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue167.xyz;
vec4 nativeValue168=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r9).xyzx));r9.xyz=nativeValue168.xyz;
vec4 nativeValue169=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.y=nativeValue169.y;
vec4 nativeValue170=-((r0).yyyy);r10.w=nativeValue170.w;
vec4 nativeValue171=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r9).xyzx);r10.xyz=nativeValue171.xyz;
vec4 nativeValue172=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue172.xyzw;
vec4 nativeValue173=fma((r4).wwww,(r9).xyzw,(r10).xyzw);r4.xyzw=nativeValue173.xyzw;
vec4 nativeValue174=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue174.xyz;
vec4 nativeValue175=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue175.xyz;
vec4 nativeValue176=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue176.y;
vec4 nativeValue177=-((r0).yyyy);r9.w=nativeValue177.w;
vec4 nativeValue178=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue178.xyz;
vec4 nativeValue179=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue179.w;
vec4 nativeValue180=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue180.xyzw;
vec4 nativeValue181=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue181.xyz;
vec4 nativeValue182=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue182.xyz;
vec4 nativeValue183=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r9).xyzx);r7.xyz=nativeValue183.xyz;
vec4 nativeValue184=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue184.xyz;
vec4 nativeValue185=((r7).xyzx)+(-((r8).xyzx));r7.xyz=nativeValue185.xyz;
vec4 nativeValue186=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xw=nativeValue186.xw;
vec4 nativeValue187=(-((r4).yzxy))*((r6).zwyz);r8.xyz=nativeValue187.xyz;
vec4 nativeValue188=fma((r6).yzwy,-((r4).zxyz),-((r8).xyzx));r8.xyz=nativeValue188.xyz;
vec4 nativeValue189=vec4(dot(((r6).yzyy).xy,(-((r4).yzyy)).xy));r0.y=nativeValue189.y;
vec4 nativeValue190=-((r0).yyyy);r8.w=nativeValue190.w;
vec4 nativeValue191=fma((r4).wwww,(r6).xyzw,(r8).xyzw);r6.xyzw=nativeValue191.xyzw;
vec4 nativeValue192=((r4).zxyz)*((r6).yzxy);r8.xyz=nativeValue192.xyz;
vec4 nativeValue193=fma((r4).yzxy,(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue193.xyz;
vec4 nativeValue194=fma((r4).wwww,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue194.xyz;
vec4 nativeValue195=fma((r6).wwww,(r4).xyzx,(r6).xyzx);r6.xyz=nativeValue195.xyz;
vec4 nativeValue196=((r7).xyzx)+((r6).xyzx);r5.xyz=nativeValue196.xyz;
vec4 nativeValue197=((r2).zxyz)*(-((r4).yzxy));r6.xyz=nativeValue197.xyz;
vec4 nativeValue198=fma((r2).yzxy,-((r4).zxyz),-((r6).xyzx));r6.xyz=nativeValue198.xyz;
vec4 nativeValue199=vec4(dot(((r2).xyzx).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue199.y;
vec4 nativeValue200=-((r0).yyyy);r6.w=nativeValue200.w;
vec4 nativeValue201=((r2).xyzx)*((r4).wwww);r2.xyz=nativeValue201.xyz;
vec4 nativeValue202=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue202.w;
vec4 nativeValue203=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue203.xyzw;
vec4 nativeValue204=((r2).yzxy)*((r4).zxyz);r6.xyz=nativeValue204.xyz;
vec4 nativeValue205=fma((r4).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue205.xyz;
vec4 nativeValue206=fma((r4).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue206.xyz;
vec4 nativeValue207=fma((r2).wwww,(r4).xyzx,(r2).xyzx);r2.xyz=nativeValue207.xyz;
vec4 nativeValue208=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r4.xyz=nativeValue208.xyz;
vec4 nativeValue209=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r4).xyzx));r4.xyz=nativeValue209.xyz;
vec4 nativeValue210=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue210.y;
vec4 nativeValue211=-((r0).yyyy);r4.w=nativeValue211.w;
vec4 nativeValue212=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue212.xyz;
vec4 nativeValue213=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue213.w;
vec4 nativeValue214=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue214.xyzw;
vec4 nativeValue215=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r6.xyz=nativeValue215.xyz;
vec4 nativeValue216=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue216.xyz;
vec4 nativeValue217=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue217.xyz;
vec4 nativeValue218=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue218.xyz;
vec4 nativeValue219=((r4).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue219.yzw;
vec4 nativeValue220=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue220.yzw;
vec4 nativeValue221=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue221.y;
vec4 nativeValue222=sqrt((r0).yyyy);r2.w=nativeValue222.w;
vec4 nativeValue223=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue223.y;
vec4 nativeValue224=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue224.x;
uint nativeUavAddress225=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress225<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress225]=(r2).xyzw;
vec4 nativeValue226=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue226.yzw;
uint nativeUavAddress227=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress227<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress227]=(r5).xyzw;
vec4 nativeValue228=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue228.xy;
uint nativeUavAddress229=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress229<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress229]=(r1).xyzw;
vec4 nativeValue230=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue230.zw;
uint nativeUavAddress231=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress231<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress231]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
