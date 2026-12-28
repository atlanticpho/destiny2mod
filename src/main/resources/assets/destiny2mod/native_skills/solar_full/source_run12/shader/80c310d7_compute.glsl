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
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue28.x;
vec4 nativeValue29=vec4(floatBitsToUint((r2).xxxx));r2.z=nativeValue29.z;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue30.x;
vec4 nativeValue31=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r3.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue33.x;
vec4 nativeValue34=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue34.w;
vec4 nativeValue35=((r2).zzwz)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r3.xz=nativeValue35.xz;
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
vec4 nativeValue47=fma((r2).zzzz,uintBitsToFloat(uvec4(0x40e00000u,0x40e00000u,0x40e00000u,0x40e00000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue47.z;
vec4 nativeValue48=sourceSat((C_cb0[3]).xxxx);r2.w=nativeValue48.w;
vec4 nativeValue49=fma((r2).wwww,uintBitsToFloat(uvec4(0x3e0e03b4u,0x4037df7fu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbfefbefdu,0x00000000u,0x00000000u)));r4.xy=nativeValue49.xy;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f2f5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r5).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r5.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r5).ywwy)+((r5).xywx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=fract((r5).xyzx);r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r4).xyxx)*((r5).xyxx);r4.xy=nativeValue56.xy;
vec4 nativeValue57=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue57.xy;
vec4 nativeValue58=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue58.w;
vec4 nativeValue59=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).wwww);r2.w=nativeValue59.w;
vec4 nativeValue60=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r2).wwww));r2.w=nativeValue60.w;
vec4 nativeValue61=((r2).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue61.w;
vec4 nativeValue62=((r2).wwww)*((r2).zzzz);r2.z=nativeValue62.z;
vec4 nativeValue63=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2ecccccdu,0x2fe00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe4ccccdu,0x3e800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue63.xy;
vec4 nativeValue64=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue64.w;
vec4 nativeValue65=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue66.w;
vec4 nativeValue67=((r2).wwww)*((C_cb0[22]).xxxx);r2.w=nativeValue67.w;
vec4 nativeValue68=((r2).wwww)/((r4).yyyy);r5.w=nativeValue68.w;
vec4 nativeValue69=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue69.x;
vec4 nativeValue70=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue70.w;
vec4 nativeValue71=fma((r2).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue71.x;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue72.x;
vec4 nativeValue73=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue73.w;
vec4 nativeValue74=fma((r2).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue74.y;
vec4 nativeValue75=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue75.x;
vec4 nativeValue76=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue76.w;
vec4 nativeValue77=fma((r2).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue77.z;
vec4 nativeValue78=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r2.w=nativeValue78.w;
vec4 nativeValue79=inversesqrt((r2).wwww);r2.w=nativeValue79.w;
vec4 nativeValue80=((r2).wwww)*((r6).xxyz);r4.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r4).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)));r4.yzw=nativeValue81.yzw;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue82.x;
vec4 nativeValue83=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue83.w;
vec4 nativeValue84=fma((r2).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.x=nativeValue84.x;
vec4 nativeValue85=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue85.x;
vec4 nativeValue86=vec4(floatBitsToUint((r2).xxxx));r2.w=nativeValue86.w;
vec4 nativeValue87=fma((r2).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.y=nativeValue87.y;
vec4 nativeValue88=uintBitsToFloat(floatBitsToUint((r2).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r2.x=nativeValue88.x;
vec4 nativeValue89=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue89.x;
vec4 nativeValue90=fma((r2).xxxx,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r6.z=nativeValue90.z;
vec4 nativeValue91=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r2.x=nativeValue91.x;
vec4 nativeValue92=inversesqrt((r2).xxxx);r2.x=nativeValue92.x;
vec4 nativeValue93=((r2).xxxx)*((r6).xyzx);r6.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r2).zzzz)*((r6).xxyz);r2.xzw=nativeValue94.xzw;
vec4 nativeValue95=uintBitsToFloat(uvec4(lessThan((C_cb0[137]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r6.x=nativeValue95.x;
if(floatBitsToUint((r6).xxxx).x!=0u){
vec4 nativeValue96=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r6.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue97.xyz;
}else{
vec4 nativeValue98=uintBitsToFloat(uvec4(lessThan((C_cb0[137]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r7.w=nativeValue98.w;
if(floatBitsToUint((r7).wwww).x!=0u){
vec4 nativeValue99=(-((C_cb0[140]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r0).wwww,(r8).xyzx,(C_cb0[140]).xyzx);r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=(-((C_cb0[139]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=fma((r0).wwww,(r8).xyzw,(C_cb0[139]).xyzw);r8.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r7.w=nativeValue103.w;
vec4 nativeValue104=inversesqrt((r7).wwww);r7.w=nativeValue104.w;
vec4 nativeValue105=((r7).wwww)*((r8).xyzw);r6.xyzw=nativeValue105.xyzw;
}else{
vec4 nativeValue106=(-((C_cb0[140]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=((C_cb0[140]).xyzx)+(-((C_cb0[141]).xyzx));r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r7.w=nativeValue108.w;
vec4 nativeValue109=sqrt((r7).wwww);r7.w=nativeValue109.w;
vec4 nativeValue110=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue110.w;
vec4 nativeValue111=((r8).xyzx)/((r7).wwww);r8.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot(((r9).xyzx).xyz,((r8).xyzx).xyz));r8.w=nativeValue112.w;
vec4 nativeValue113=((r8).wwww)+((r8).wwww);r8.w=nativeValue113.w;
vec4 nativeValue114=fma((r8).wwww,(r8).xyzx,-((r9).xyzx));r8.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r8.w=nativeValue115.w;
vec4 nativeValue116=sqrt((r8).wwww);r8.w=nativeValue116.w;
vec4 nativeValue117=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue117.w;
vec4 nativeValue118=((r8).xyzx)/((r8).wwww);r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r8).xyzx,(r7).wwww,(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=((r8).xyzx)+(-((C_cb0[140]).xyzx));r8.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)),(C_cb0[137]).xxxx))*0xffffffffu);r7.w=nativeValue122.w;
if(floatBitsToUint((r7).wwww).x!=0u){
vec4 nativeValue123=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.w=nativeValue123.w;
vec4 nativeValue124=sqrt((r7).wwww);r7.w=nativeValue124.w;
vec4 nativeValue125=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue125.w;
vec4 nativeValue126=((C_cb0[141]).xyzx)+(-((C_cb0[142]).xyzx));r10.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r9).xyzx)/((r7).wwww);r11.xyz=nativeValue127.xyz;
vec4 nativeValue128=vec4(dot(((r10).xyzx).xyz,((r11).xyzx).xyz));r8.w=nativeValue128.w;
vec4 nativeValue129=((r8).wwww)+((r8).wwww);r8.w=nativeValue129.w;
vec4 nativeValue130=fma((r8).wwww,(r11).xyzx,-((r10).xyzx));r10.xyz=nativeValue130.xyz;
vec4 nativeValue131=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r8.w=nativeValue131.w;
vec4 nativeValue132=sqrt((r8).wwww);r8.w=nativeValue132.w;
vec4 nativeValue133=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue133.w;
vec4 nativeValue134=((r10).xyzx)/((r8).wwww);r10.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r10).xyzx,(r7).wwww,(C_cb0[140]).xyzx);r10.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r10).xyzx)+(-((C_cb0[141]).xyzx));r10.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r9.xyz=nativeValue137.xyz;
}
vec4 nativeValue138=((r0).wwww)*((r0).wwww);r7.w=nativeValue138.w;
vec4 nativeValue139=((r0).wwww)*((r7).wwww);r8.w=nativeValue139.w;
vec4 nativeValue140=((r7).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r9.w=nativeValue140.w;
vec4 nativeValue141=fma((r8).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r9).wwww));r10.x=nativeValue141.x;
vec4 nativeValue142=((r10).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r10.x=nativeValue142.x;
vec4 nativeValue143=fma((r8).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r9).wwww);r9.w=nativeValue143.w;
vec4 nativeValue144=fma(-((r7).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r8).wwww);r8.w=nativeValue144.w;
vec4 nativeValue145=((r0).wwww)+((r8).wwww);r8.w=nativeValue145.w;
vec4 nativeValue146=fma((r7).wwww,(r0).wwww,-((r7).wwww));r7.w=nativeValue146.w;
vec4 nativeValue147=((r9).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r10.yzw=nativeValue147.yzw;
vec4 nativeValue148=fma((r10).xxxx,(C_cb0[140]).xyzx,(r10).yzwy);r10.xyz=nativeValue148.xyz;
vec4 nativeValue149=fma((r8).wwww,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r7).wwww,(r8).xyzx,(r9).xyzx);r7.xyz=nativeValue150.xyz;
vec4 nativeValue151=(-((C_cb0[139]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r8.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=fma((r0).wwww,(r8).xyzw,(C_cb0[139]).xyzw);r8.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=vec4(dot(((r8).xyzw).xyzw,((r8).xyzw).xyzw));r0.y=nativeValue153.y;
vec4 nativeValue154=inversesqrt((r0).yyyy);r0.y=nativeValue154.y;
vec4 nativeValue155=((r0).yyyy)*((r8).xyzw);r6.xyzw=nativeValue155.xyzw;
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
vec4 nativeValue167=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue167.xyz;
vec4 nativeValue168=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue168.xyz;
vec4 nativeValue169=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r6).xyzx).xyz));r0.y=nativeValue169.y;
vec4 nativeValue170=-((r0).yyyy);r10.w=nativeValue170.w;
vec4 nativeValue171=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r9).xyzx);r10.xyz=nativeValue171.xyz;
vec4 nativeValue172=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r9.xyzw=nativeValue172.xyzw;
vec4 nativeValue173=fma((r6).wwww,(r9).xyzw,(r10).xyzw);r6.xyzw=nativeValue173.xyzw;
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
vec4 nativeValue184=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue184.yzw;
vec4 nativeValue185=((r0).yyzw)+(-((r8).xxyz));r0.yzw=nativeValue185.yzw;
vec4 nativeValue186=((r4).wyzw)*(-((r6).yzxy));r7.xyz=nativeValue186.xyz;
vec4 nativeValue187=fma((r4).zwyz,-((r6).zxyz),-((r7).xyzx));r7.xyz=nativeValue187.xyz;
vec4 nativeValue188=vec4(dot(((r4).yzwy).xyz,(-((r6).xyzx)).xyz));r8.x=nativeValue188.x;
vec4 nativeValue189=-((r8).xxxx);r7.w=nativeValue189.w;
vec4 nativeValue190=((r4).yzwy)*((r6).wwww);r8.xyz=nativeValue190.xyz;
vec4 nativeValue191=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue191.w;
vec4 nativeValue192=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue192.xyzw;
vec4 nativeValue193=((r6).zzxy)*((r7).yyzx);r4.yzw=nativeValue193.yzw;
vec4 nativeValue194=fma((r6).yyzx,(r7).zzxy,-((r4).yyzw));r4.yzw=nativeValue194.yzw;
vec4 nativeValue195=fma((r6).wwww,(r7).xxyz,(r4).yyzw);r4.yzw=nativeValue195.yzw;
vec4 nativeValue196=fma((r7).wwww,(r6).xxyz,(r4).yyzw);r4.yzw=nativeValue196.yzw;
vec4 nativeValue197=((r0).yzwy)+((r4).yzwy);r7.xyz=nativeValue197.xyz;
vec4 nativeValue198=((r2).wwxz)*(-((r6).yyzx));r0.yzw=nativeValue198.yzw;
vec4 nativeValue199=fma((r2).zwxz,-((r6).zxyz),-((r0).yzwy));r8.xyz=nativeValue199.xyz;
vec4 nativeValue200=vec4(dot(((r2).xzwx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue200.y;
vec4 nativeValue201=-((r0).yyyy);r8.w=nativeValue201.w;
vec4 nativeValue202=((r2).xzwx)*((r6).wwww);r9.xyz=nativeValue202.xyz;
vec4 nativeValue203=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue203.w;
vec4 nativeValue204=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue204.xyzw;
vec4 nativeValue205=((r6).zzxy)*((r8).yyzx);r0.yzw=nativeValue205.yzw;
vec4 nativeValue206=fma((r6).yyzx,(r8).zzxy,-((r0).yyzw));r0.yzw=nativeValue206.yzw;
vec4 nativeValue207=fma((r6).wwww,(r8).xxyz,(r0).yyzw);r0.yzw=nativeValue207.yzw;
vec4 nativeValue208=fma((r8).wwww,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue208.yzw;
vec4 nativeValue209=fma((C_cb0[133]).xyzx,(r4).xxxx,(r0).yzwy);r5.xyz=nativeValue209.xyz;
vec4 nativeValue210=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue210.y;
vec4 nativeValue211=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue211.x;
uint nativeUavAddress212=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress212<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress212]=(r5).xyzw;
vec4 nativeValue213=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue213.yzw;
vec4 nativeValue214=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue214.w;
uint nativeUavAddress215=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress215<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress215]=(r7).xyzw;
vec4 nativeValue216=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue216.x;
vec4 nativeValue217=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x2fe00000u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u)));r1.zw=nativeValue217.zw;
uint nativeUavAddress218=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress218<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress218]=(r1).xyzw;
vec4 nativeValue219=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue219.w;
uint nativeUavAddress220=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress220<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress220]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
