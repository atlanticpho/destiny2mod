#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[143];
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=((r1).xxxx)+((C_cb0[21]).xxxx);r2.x=nativeValue15.x;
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
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue30.x;
vec4 nativeValue31=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue33.x;
vec4 nativeValue34=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue34.w;
vec4 nativeValue35=((r2).yzyw)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x2f800000u)));r3.xyw=nativeValue35.xyw;
vec4 nativeValue36=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2f00cb8eu,0x30434834u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0034834u,0x00000000u,0x00000000u)));r4.xy=nativeValue36.xy;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x4f4e147bu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r5).yyyz)+((r5).xxxy);r2.zw=nativeValue39.zw;
vec4 nativeValue40=((r2).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r2.zw=nativeValue40.zw;
vec4 nativeValue41=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r2.zw=nativeValue41.zw;
vec4 nativeValue42=fract((r2).zzzw);r2.zw=nativeValue42.zw;
vec4 nativeValue43=((r4).xxxy)*((r2).zzzw);r2.zw=nativeValue43.zw;
vec4 nativeValue44=((r2).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r2.zw=nativeValue44.zw;
vec4 nativeValue45=((r2).wwww)+((r2).zzzz);r2.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(((r2).zzzz)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))));r2.z=nativeValue46.z;
vec4 nativeValue47=fma((r2).zzzz,uintBitsToFloat(uvec4(0x4099999au,0x4099999au,0x4099999au,0x4099999au)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r2.z=nativeValue47.z;
vec4 nativeValue48=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x2ecccccdu,0x2fe00000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbe4ccccdu,0x3e800000u,0x00000000u)));r1.yz=nativeValue48.yz;
vec4 nativeValue49=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue49.w;
vec4 nativeValue50=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue50.w;
vec4 nativeValue51=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue51.y;
vec4 nativeValue52=((r2).yyyy)*((C_cb0[22]).xxxx);r2.y=nativeValue52.y;
vec4 nativeValue53=((r2).yyyy)/((r1).zzzz);r4.w=nativeValue53.w;
vec4 nativeValue54=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue54.x;
vec4 nativeValue55=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue55.y;
vec4 nativeValue56=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.x=nativeValue56.x;
vec4 nativeValue57=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue57.x;
vec4 nativeValue58=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue58.y;
vec4 nativeValue59=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue59.y;
vec4 nativeValue60=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue60.x;
vec4 nativeValue61=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue61.y;
vec4 nativeValue62=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue62.z;
vec4 nativeValue63=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.y=nativeValue63.y;
vec4 nativeValue64=inversesqrt((r2).yyyy);r2.y=nativeValue64.y;
vec4 nativeValue65=((r2).yyyy)*((r5).xyzx);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x00000000u)));r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue67.x;
vec4 nativeValue68=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue68.y;
vec4 nativeValue69=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue69.x;
vec4 nativeValue70=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue70.x;
vec4 nativeValue71=vec4(floatBitsToUint((r2).xxxx));r2.y=nativeValue71.y;
vec4 nativeValue72=fma((r2).yyyy,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue72.y;
vec4 nativeValue73=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue73.x;
vec4 nativeValue74=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue74.x;
vec4 nativeValue75=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue75.z;
vec4 nativeValue76=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r2.x=nativeValue76.x;
vec4 nativeValue77=inversesqrt((r2).xxxx);r2.x=nativeValue77.x;
vec4 nativeValue78=((r2).xxxx)*((r6).xyxz);r2.xyw=nativeValue78.xyw;
vec4 nativeValue79=((r2).zzzz)*((r2).xywx);r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(lessThan((C_cb0[137]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue80.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue81=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r6.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue82.xyz;
}else{
vec4 nativeValue83=uintBitsToFloat(uvec4(lessThan((C_cb0[137]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r2.w=nativeValue83.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue84=(-((C_cb0[140]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r0).wwww,(r8).xyzx,(C_cb0[140]).xyzx);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=(-((C_cb0[139]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r0).wwww,(r8).xyzw,(C_cb0[139]).xyzw);r8.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r2.w=nativeValue88.w;
vec4 nativeValue89=inversesqrt((r2).wwww);r2.w=nativeValue89.w;
vec4 nativeValue90=((r2).wwww)*((r8).xyzw);r6.xyzw=nativeValue90.xyzw;
}else{
vec4 nativeValue91=(-((C_cb0[140]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue91.xyz;
vec4 nativeValue92=((C_cb0[140]).xyzx)+(-((C_cb0[141]).xyzx));r9.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r2.w=nativeValue93.w;
vec4 nativeValue94=sqrt((r2).wwww);r2.w=nativeValue94.w;
vec4 nativeValue95=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue95.w;
vec4 nativeValue96=((r8).xyzx)/((r2).wwww);r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((r9).xyzx).xyz,((r8).xyzx).xyz));r5.w=nativeValue97.w;
vec4 nativeValue98=((r5).wwww)+((r5).wwww);r5.w=nativeValue98.w;
vec4 nativeValue99=fma((r5).wwww,(r8).xyzx,-((r9).xyzx));r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r5.w=nativeValue100.w;
vec4 nativeValue101=sqrt((r5).wwww);r5.w=nativeValue101.w;
vec4 nativeValue102=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.w=nativeValue102.w;
vec4 nativeValue103=((r8).xyzx)/((r5).wwww);r8.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r8).xyzx,(r2).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r8).xyzx)+(-((C_cb0[140]).xyzx));r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[137]).xxxx))*0xffffffffu);r2.w=nativeValue107.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue108=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r2.w=nativeValue108.w;
vec4 nativeValue109=sqrt((r2).wwww);r2.w=nativeValue109.w;
vec4 nativeValue110=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue110.w;
vec4 nativeValue111=((C_cb0[141]).xyzx)+(-((C_cb0[142]).xyzx));r10.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r9).xyzx)/((r2).wwww);r11.xyz=nativeValue112.xyz;
vec4 nativeValue113=vec4(dot(((r10).xyzx).xyz,((r11).xyzx).xyz));r5.w=nativeValue113.w;
vec4 nativeValue114=((r5).wwww)+((r5).wwww);r5.w=nativeValue114.w;
vec4 nativeValue115=fma((r5).wwww,(r11).xyzx,-((r10).xyzx));r10.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r5.w=nativeValue116.w;
vec4 nativeValue117=sqrt((r5).wwww);r5.w=nativeValue117.w;
vec4 nativeValue118=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.w=nativeValue118.w;
vec4 nativeValue119=((r10).xyzx)/((r5).wwww);r10.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r10).xyzx,(r2).wwww,(C_cb0[140]).xyzx);r10.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r10).xyzx)+(-((C_cb0[141]).xyzx));r10.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue122.xyz;
}
vec4 nativeValue123=((r0).wwww)*((r0).wwww);r2.w=nativeValue123.w;
vec4 nativeValue124=((r0).wwww)*((r2).wwww);r5.w=nativeValue124.w;
vec4 nativeValue125=((r2).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r7.w=nativeValue125.w;
vec4 nativeValue126=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r7).wwww));r8.w=nativeValue126.w;
vec4 nativeValue127=((r8).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue127.w;
vec4 nativeValue128=fma((r5).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r7).wwww);r7.w=nativeValue128.w;
vec4 nativeValue129=fma(-((r2).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).wwww);r5.w=nativeValue129.w;
vec4 nativeValue130=((r0).wwww)+((r5).wwww);r5.w=nativeValue130.w;
vec4 nativeValue131=fma((r2).wwww,(r0).wwww,-((r2).wwww));r2.w=nativeValue131.w;
vec4 nativeValue132=((r7).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r10.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r8).wwww,(C_cb0[140]).xyzx,(r10).xyzx);r10.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r5).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r2).wwww,(r8).xyzx,(r9).xyzx);r7.xyz=nativeValue135.xyz;
vec4 nativeValue136=(-((C_cb0[139]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=fma((r0).wwww,(r8).xyzw,(C_cb0[139]).xyzw);r8.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.y=nativeValue138.y;
vec4 nativeValue139=inversesqrt((r0).yyyy);r0.y=nativeValue139.y;
vec4 nativeValue140=((r0).yyyy)*((r8).xyzw);r6.xyzw=nativeValue140.xyzw;
}
}
vec4 nativeValue141=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r8.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r8).xyzx));r8.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue143.y;
vec4 nativeValue144=-((r0).yyyy);r8.w=nativeValue144.w;
vec4 nativeValue145=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r9.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue146.w;
vec4 nativeValue147=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r8).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue150.xyz;
vec4 nativeValue151=fma((r8).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r8).xyzx);r8.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue153.xyz;
vec4 nativeValue154=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r6).xyzx).xyz));r0.y=nativeValue154.y;
vec4 nativeValue155=-((r0).yyyy);r10.w=nativeValue155.w;
vec4 nativeValue156=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r9).xyzx);r10.xyz=nativeValue156.xyz;
vec4 nativeValue157=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue157.xyzw;
vec4 nativeValue158=fma((r6).wwww,(r9).xyzw,(r10).xyzw);r6.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r7).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r7).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue160.xyz;
vec4 nativeValue161=vec4(dot(((r7).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue161.y;
vec4 nativeValue162=-((r0).yyyy);r9.w=nativeValue162.w;
vec4 nativeValue163=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r7.xyz=nativeValue163.xyz;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue164.w;
vec4 nativeValue165=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue165.xyzw;
vec4 nativeValue166=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r9).xyzx));r9.xyz=nativeValue167.xyz;
vec4 nativeValue168=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r9).xyzx);r7.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue169.yzw;
vec4 nativeValue170=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue170.yzw;
vec4 nativeValue171=((r5).zxyz)*(-((r6).yzxy));r7.xyz=nativeValue171.xyz;
vec4 nativeValue172=fma((r5).yzxy,-((r6).zxyz),-((r7).xyzx));r7.xyz=nativeValue172.xyz;
vec4 nativeValue173=vec4(dot(((r5).xyzx).xyz,(-((r6).xyzx)).xyz));r2.w=nativeValue173.w;
vec4 nativeValue174=-((r2).wwww);r7.w=nativeValue174.w;
vec4 nativeValue175=((r5).xyzx)*((r6).wwww);r5.xyz=nativeValue175.xyz;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue176.w;
vec4 nativeValue177=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue177.xyzw;
vec4 nativeValue178=((r5).yzxy)*((r6).zxyz);r7.xyz=nativeValue178.xyz;
vec4 nativeValue179=fma((r6).yzxy,(r5).zxyz,-((r7).xyzx));r7.xyz=nativeValue179.xyz;
vec4 nativeValue180=fma((r6).wwww,(r5).xyzx,(r7).xyzx);r5.xyz=nativeValue180.xyz;
vec4 nativeValue181=fma((r5).wwww,(r6).xyzx,(r5).xyzx);r5.xyz=nativeValue181.xyz;
vec4 nativeValue182=((r0).yzwy)+((r5).xyzx);r4.xyz=nativeValue182.xyz;
vec4 nativeValue183=((r2).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue183.yzw;
vec4 nativeValue184=fma((r2).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue184.xyz;
vec4 nativeValue185=vec4(dot(((r2).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue185.y;
vec4 nativeValue186=-((r0).yyyy);r5.w=nativeValue186.w;
vec4 nativeValue187=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue187.xyz;
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue188.w;
vec4 nativeValue189=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue189.xyzw;
vec4 nativeValue190=((r2).yyzx)*((r6).zzxy);r0.yzw=nativeValue190.yzw;
vec4 nativeValue191=fma((r6).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue191.yzw;
vec4 nativeValue192=fma((r6).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue192.yzw;
vec4 nativeValue193=fma((r2).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue193.yzw;
vec4 nativeValue194=fma((C_cb0[133]).xyzx,(r1).yyyy,(r0).yzwy);r2.xyz=nativeValue194.xyz;
vec4 nativeValue195=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue195.y;
vec4 nativeValue196=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue196.x;
vec4 nativeValue197=uintBitsToFloat(uvec4(0x47c35000u,0x47c35000u,0x47c35000u,0x47c35000u));r2.w=nativeValue197.w;
uint nativeUavAddress198=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress198<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress198]=(r2).xyzw;
vec4 nativeValue199=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue199.yzw;
uint nativeUavAddress200=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress200<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress200]=(r4).xyzw;
vec4 nativeValue201=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue201.w;
uint nativeUavAddress202=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress202<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress202]=(r1).wwxz;
uint nativeUavAddress203=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress203<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress203]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
