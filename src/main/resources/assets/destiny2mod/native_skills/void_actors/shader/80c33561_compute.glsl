#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[144];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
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
vec4 nativeValue8=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.z=nativeValue8.z;
vec4 nativeValue9=((r0).zzzz)+((C_cb0[19]).xxxx);r1.z=nativeValue9.z;
vec4 nativeValue10=((r1).zzzz)+((C_cb0[21]).xxxx);r0.w=nativeValue10.w;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r2.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.w=nativeValue15.w;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r2.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).wwww))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r2.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r2).xxxx)));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue21.w;
vec4 nativeValue22=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue23.w;
vec4 nativeValue24=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue24.y;
vec4 nativeValue25=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2ef523b3u,0x305d41d5u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xc01d41d5u)));r2.zw=nativeValue25.zw;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f533333u,0x4f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r4).yzyy)+((r4).xyxx);r4.xy=nativeValue28.xy;
vec4 nativeValue29=((r4).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r4.xy=nativeValue29.xy;
vec4 nativeValue30=((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue30.xy;
vec4 nativeValue31=fract((r4).xyxx);r4.xy=nativeValue31.xy;
vec4 nativeValue32=((r2).zzzw)*((r4).xxxy);r2.zw=nativeValue32.zw;
vec4 nativeValue33=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue33.zw;
vec4 nativeValue34=((r2).wwww)+((r2).zzzz);r2.z=nativeValue34.z;
vec4 nativeValue35=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue35.z;
vec4 nativeValue36=fma((r2).zzzz,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.z=nativeValue36.z;
vec4 nativeValue37=((r2).xyxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue37.xy;
vec4 nativeValue38=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30400000u,0x2d70f16fu,0x30400000u,0x2dcccccdu)),uintBitsToFloat(uvec4(0x00000000u,0x3ee9695eu,0xc0000000u,0x3dcccccdu)));r4.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4e1eb852u,0x4f55c28fu,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=fract((r5).xyzx);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r4).xxxy)+((r4).xxxy);r2.xw=nativeValue46.xw;
vec4 nativeValue47=((r2).wwww)+((r2).xxxx);r2.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).xxxx));r2.x=nativeValue48.x;
vec4 nativeValue49=((r2).xxxx)+(uintBitsToFloat(uvec4(0x80000000u,0x00000000u,0x00000000u,0xbf000000u)));r2.xw=nativeValue49.xw;
vec4 nativeValue50=sourceSat(((r2).xxxw)+((r2).xxxw));r2.xw=nativeValue50.xw;
vec4 nativeValue51=((r2).xxxw)*(uintBitsToFloat(uvec4(0xc1a00000u,0x00000000u,0x00000000u,0xc1200000u)));r2.xw=nativeValue51.xw;
vec4 nativeValue52=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r2).xwxx).xy));r2.x=nativeValue52.x;
vec4 nativeValue53=((r2).xxxx)+(uintBitsToFloat(uvec4(0x42dc0000u,0x42dc0000u,0x42dc0000u,0x42dc0000u)));r2.x=nativeValue53.x;
vec4 nativeValue54=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2ecccccdu,0x30b15f16u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0915f16u,0x00000000u,0x00000000u)));r4.xy=nativeValue54.xy;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4f62221du,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r5).yyyz)+((r5).xxxy);r2.yw=nativeValue57.yw;
vec4 nativeValue58=((r2).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r2.yw=nativeValue58.yw;
vec4 nativeValue59=((r2).xyxw)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3f000000u,0x00000000u,0x3f000000u)));r2.xyw=nativeValue59.xyw;
vec4 nativeValue60=fract((r2).yyyw);r2.yw=nativeValue60.yw;
vec4 nativeValue61=((r4).xxxy)*((r2).yyyw);r2.yw=nativeValue61.yw;
vec4 nativeValue62=((r2).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r2.yw=nativeValue62.yw;
vec4 nativeValue63=((r2).wwww)+((r2).yyyy);r2.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(((r2).yyyy)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.y=nativeValue64.y;
vec4 nativeValue65=fma((r2).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.w=nativeValue65.w;
vec4 nativeValue66=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue66.z;
vec4 nativeValue67=((r0).zzzz)/((C_cb0[89]).xxxx);r0.z=nativeValue67.z;
vec4 nativeValue68=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue68.y;
vec4 nativeValue69=((r2).yyyy)*((C_cb0[22]).xxxx);r2.y=nativeValue69.y;
vec4 nativeValue70=((r2).yyyy)/((r1).wwww);r5.w=nativeValue70.w;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue71.w;
vec4 nativeValue72=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue72.w;
vec4 nativeValue73=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue73.w;
vec4 nativeAngle74=(r0).wwww;
vec4 nativeValue74=sin(nativeAngle74);r4.x=nativeValue74.x;
vec4 nativeValue75=cos(nativeAngle74);r6.x=nativeValue75.x;
vec4 nativeValue76=((r4).wwww)*((r4).xxxx);r7.y=nativeValue76.y;
vec4 nativeValue77=((r4).wwww)*((r6).xxxx);r7.z=nativeValue77.z;
vec4 nativeAngle78=(r2).xxxx;
vec4 nativeValue78=sin(nativeAngle78);r2.x=nativeValue78.x;
vec4 nativeValue79=cos(nativeAngle78);r4.x=nativeValue79.x;
vec4 nativeValue80=vec4(dot(((r7).yzyy).xy,((r7).yzyy).xy));r0.w=nativeValue80.w;
vec4 nativeValue81=sqrt((r0).wwww);r0.w=nativeValue81.w;
vec4 nativeValue82=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue82.w;
vec4 nativeValue83=((r7).yyyz)/((r0).wwww);r2.yw=nativeValue83.yw;
vec4 nativeValue84=((r2).xxxx)*((r2).yywy);r4.yz=nativeValue84.yz;
vec4 nativeValue85=((r2).zzzz)*((r4).xyzx);r2.xyz=nativeValue85.xyz;
vec4 nativeValue86=uintBitsToFloat(uvec4(lessThan((C_cb0[138]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.w=nativeValue86.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue87=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r4.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue88.xyz;
}else{
vec4 nativeValue89=uintBitsToFloat(uvec4(lessThan((C_cb0[138]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r0.w=nativeValue89.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue90=(-((C_cb0[141]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r0).zzzz,(r8).xyzx,(C_cb0[141]).xyzx);r6.xyz=nativeValue91.xyz;
vec4 nativeValue92=(-((C_cb0[140]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((r0).zzzz,(r8).xyzw,(C_cb0[140]).xyzw);r8.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.w=nativeValue94.w;
vec4 nativeValue95=inversesqrt((r0).wwww);r0.w=nativeValue95.w;
vec4 nativeValue96=((r0).wwww)*((r8).xyzw);r4.xyzw=nativeValue96.xyzw;
}else{
vec4 nativeValue97=(-((C_cb0[141]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue97.xyz;
vec4 nativeValue98=((C_cb0[141]).xyzx)+(-((C_cb0[142]).xyzx));r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue99.w;
vec4 nativeValue100=sqrt((r0).wwww);r0.w=nativeValue100.w;
vec4 nativeValue101=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue101.w;
vec4 nativeValue102=((r8).xyzx)/((r0).wwww);r10.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((r9).xyzx).xyz,((r10).xyzx).xyz));r2.w=nativeValue103.w;
vec4 nativeValue104=((r2).wwww)+((r2).wwww);r2.w=nativeValue104.w;
vec4 nativeValue105=fma((r2).wwww,(r10).xyzx,-((r9).xyzx));r10.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r2.w=nativeValue106.w;
vec4 nativeValue107=sqrt((r2).wwww);r2.w=nativeValue107.w;
vec4 nativeValue108=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue108.w;
vec4 nativeValue109=((r10).xyzx)/((r2).wwww);r10.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((r10).xyzx,(r0).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r10.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r10).xyzx)+(-((C_cb0[141]).xyzx));r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[138]).xxxx))*0xffffffffu);r0.w=nativeValue112.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue113=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue113.w;
vec4 nativeValue114=sqrt((r0).wwww);r0.w=nativeValue114.w;
vec4 nativeValue115=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue115.w;
vec4 nativeValue116=((C_cb0[142]).xyzx)+(-((C_cb0[143]).xyzx));r11.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r9).xyzx)/((r0).wwww);r12.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r11).xyzx).xyz,((r12).xyzx).xyz));r2.w=nativeValue118.w;
vec4 nativeValue119=((r2).wwww)+((r2).wwww);r2.w=nativeValue119.w;
vec4 nativeValue120=fma((r2).wwww,(r12).xyzx,-((r11).xyzx));r11.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r2.w=nativeValue121.w;
vec4 nativeValue122=sqrt((r2).wwww);r2.w=nativeValue122.w;
vec4 nativeValue123=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue123.w;
vec4 nativeValue124=((r11).xyzx)/((r2).wwww);r11.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r11).xyzx,(r0).wwww,(C_cb0[141]).xyzx);r11.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r11).xyzx)+(-((C_cb0[142]).xyzx));r11.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r11).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r11.xyz=nativeValue127.xyz;
}else{
vec4 nativeValue128=(r9).xyzx;r11.xyz=nativeValue128.xyz;
}
vec4 nativeValue129=(-((r9).xyzx))+((r11).xyzx);r11.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r9).xyzx);r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),-((r8).xyzx));r10.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r10).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue133.w;
vec4 nativeValue134=((r0).zzzz)*((r0).wwww);r2.w=nativeValue134.w;
vec4 nativeValue135=((r0).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r6.w=nativeValue135.w;
vec4 nativeValue136=fma((r2).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r6).wwww));r8.w=nativeValue136.w;
vec4 nativeValue137=((r8).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue137.w;
vec4 nativeValue138=fma((r2).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r6).wwww);r6.w=nativeValue138.w;
vec4 nativeValue139=fma(-((r0).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).wwww);r2.w=nativeValue139.w;
vec4 nativeValue140=((r0).zzzz)+((r2).wwww);r2.w=nativeValue140.w;
vec4 nativeValue141=fma((r0).wwww,(r0).zzzz,-((r0).wwww));r0.w=nativeValue141.w;
vec4 nativeValue142=((r6).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r10.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r8).wwww,(C_cb0[141]).xyzx,(r10).xyzx);r10.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r2).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue144.xyz;
vec4 nativeValue145=fma((r0).wwww,(r8).xyzx,(r9).xyzx);r6.xyz=nativeValue145.xyz;
vec4 nativeValue146=(-((C_cb0[140]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=fma((r0).zzzz,(r8).xyzw,(C_cb0[140]).xyzw);r8.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.z=nativeValue148.z;
vec4 nativeValue149=inversesqrt((r0).zzzz);r0.z=nativeValue149.z;
vec4 nativeValue150=((r0).zzzz)*((r8).xyzw);r4.xyzw=nativeValue150.xyzw;
}
}
vec4 nativeValue151=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r8.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue152.xyz;
vec4 nativeValue153=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue153.z;
vec4 nativeValue154=-((r0).zzzz);r8.w=nativeValue154.w;
vec4 nativeValue155=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r9.xyz=nativeValue155.xyz;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue156.w;
vec4 nativeValue157=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue157.xyzw;
vec4 nativeValue158=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r4).zxyz,-((r9).xyzx));r9.xyz=nativeValue163.xyz;
vec4 nativeValue164=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue164.z;
vec4 nativeValue165=-((r0).zzzz);r10.w=nativeValue165.w;
vec4 nativeValue166=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r9).xyzx);r10.xyz=nativeValue166.xyz;
vec4 nativeValue167=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r9.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=fma((r4).wwww,(r9).xyzw,(r10).xyzw);r4.xyzw=nativeValue168.xyzw;
vec4 nativeValue169=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy);r9.xyz=nativeValue169.xyz;
vec4 nativeValue170=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue170.xyz;
vec4 nativeValue171=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue171.z;
vec4 nativeValue172=-((r0).zzzz);r9.w=nativeValue172.w;
vec4 nativeValue173=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue173.xyz;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue174.w;
vec4 nativeValue175=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue175.xyzw;
vec4 nativeValue176=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r9.xyz=nativeValue176.xyz;
vec4 nativeValue177=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue178.xyz;
vec4 nativeValue179=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx),(r6).xyzx);r6.xyz=nativeValue179.xyz;
vec4 nativeValue180=((r6).xyzx)+(-((r8).xyzx));r6.xyz=nativeValue180.xyz;
vec4 nativeValue181=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xw=nativeValue181.xw;
vec4 nativeValue182=(-((r4).yzxy))*((r7).zwyz);r8.xyz=nativeValue182.xyz;
vec4 nativeValue183=fma((r7).yzwy,-((r4).zxyz),-((r8).xyzx));r8.xyz=nativeValue183.xyz;
vec4 nativeValue184=vec4(dot(((r7).yzyy).xy,(-((r4).yzyy)).xy));r0.z=nativeValue184.z;
vec4 nativeValue185=-((r0).zzzz);r8.w=nativeValue185.w;
vec4 nativeValue186=fma((r4).wwww,(r7).xyzw,(r8).xyzw);r7.xyzw=nativeValue186.xyzw;
vec4 nativeValue187=((r4).zxyz)*((r7).yzxy);r8.xyz=nativeValue187.xyz;
vec4 nativeValue188=fma((r4).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue188.xyz;
vec4 nativeValue189=fma((r4).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue189.xyz;
vec4 nativeValue190=fma((r7).wwww,(r4).xyzx,(r7).xyzx);r7.xyz=nativeValue190.xyz;
vec4 nativeValue191=((r6).xyzx)+((r7).xyzx);r5.xyz=nativeValue191.xyz;
vec4 nativeValue192=((r2).zxyz)*(-((r4).yzxy));r6.xyz=nativeValue192.xyz;
vec4 nativeValue193=fma((r2).yzxy,-((r4).zxyz),-((r6).xyzx));r6.xyz=nativeValue193.xyz;
vec4 nativeValue194=vec4(dot(((r2).xyzx).xyz,(-((r4).xyzx)).xyz));r0.z=nativeValue194.z;
vec4 nativeValue195=-((r0).zzzz);r6.w=nativeValue195.w;
vec4 nativeValue196=((r2).xyzx)*((r4).wwww);r2.xyz=nativeValue196.xyz;
vec4 nativeValue197=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue197.w;
vec4 nativeValue198=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue198.xyzw;
vec4 nativeValue199=((r2).yzxy)*((r4).zxyz);r6.xyz=nativeValue199.xyz;
vec4 nativeValue200=fma((r4).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue200.xyz;
vec4 nativeValue201=fma((r4).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue201.xyz;
vec4 nativeValue202=fma((r2).wwww,(r4).xyzx,(r2).xyzx);r2.xyz=nativeValue202.xyz;
vec4 nativeValue203=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r4.xyz=nativeValue203.xyz;
vec4 nativeValue204=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r4).xyzx));r4.xyz=nativeValue204.xyz;
vec4 nativeValue205=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue205.z;
vec4 nativeValue206=-((r0).zzzz);r4.w=nativeValue206.w;
vec4 nativeValue207=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue207.xyz;
vec4 nativeValue208=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue208.w;
vec4 nativeValue209=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue209.xyzw;
vec4 nativeValue210=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r6.xyz=nativeValue210.xyz;
vec4 nativeValue211=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue211.xyz;
vec4 nativeValue212=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue212.xyz;
vec4 nativeValue213=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue213.xyz;
vec4 nativeValue214=((r4).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue214.yzw;
vec4 nativeValue215=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue215.yzw;
vec4 nativeValue216=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue216.y;
vec4 nativeValue217=sqrt((r0).yyyy);r2.w=nativeValue217.w;
vec4 nativeValue218=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue218.y;
vec4 nativeValue219=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue219.x;
uint nativeUavAddress220=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress220<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress220]=(r2).xyzw;
vec4 nativeValue221=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue221.yzw;
uint nativeUavAddress222=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress222<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress222]=(r5).xyzw;
vec4 nativeValue223=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue223.xy;
uint nativeUavAddress224=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress224<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress224]=(r1).xyzw;
vec4 nativeValue225=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue225.zw;
uint nativeUavAddress226=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress226<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress226]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
