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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue28=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue28.w;
vec4 nativeValue29=vec4(floatBitsToUint((r0).wwww));r2.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue30.w;
vec4 nativeValue31=vec4(floatBitsToUint((r0).wwww));r2.z=nativeValue31.z;
vec4 nativeValue32=((r2).zzyz)*(uintBitsToFloat(uvec4(0x2f800000u,0x00000000u,0x2f800000u,0x00000000u)));r3.xz=nativeValue32.xz;
vec4 nativeValue33=fma((r2).yyyy,uintBitsToFloat(uvec4(0x2fc4ec53u,0x2f070143u,0x300eeeeeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e0698feu,0xbf9ddddbu,0x00000000u)));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(greaterThanEqual((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x4e051eb8u,0x4f4ccccdu,0x4f800000u))))*0xffffffffu);r5.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fract((r5).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xxxy)+((r4).xxxy);r2.yw=nativeValue41.yw;
vec4 nativeValue42=((r2).wwww)+((r2).yyyy);r2.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r4).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r2).yyyy));r2.y=nativeValue43.y;
vec4 nativeValue44=fma((r2).yyyy,uintBitsToFloat(uvec4(0x41400000u,0x41400000u,0x41400000u,0x41400000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r2.y=nativeValue44.y;
vec4 nativeValue45=((r2).xxxx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue45.w;
vec4 nativeValue46=fma((r2).xxxx,uintBitsToFloat(uvec4(0x300c924bu,0x2e931056u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f3677d5u,0x00000000u,0x00000000u)));r4.xy=nativeValue46.xy;
vec4 nativeValue47=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4ebf2581u,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue49.zw;
vec4 nativeValue50=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue50.zw;
vec4 nativeValue51=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue51.zw;
vec4 nativeValue52=fract((r4).zzzw);r4.zw=nativeValue52.zw;
vec4 nativeValue53=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue53.xy;
vec4 nativeValue54=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue54.xy;
vec4 nativeValue55=((r4).yyyy)+((r4).xxxx);r2.w=nativeValue55.w;
vec4 nativeValue56=((r2).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.w=nativeValue56.w;
vec4 nativeValue57=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue57.w;
vec4 nativeValue58=fma((r2).wwww,uintBitsToFloat(uvec4(0xc2f00000u,0xc2f00000u,0xc2f00000u,0xc2f00000u)),uintBitsToFloat(uvec4(0x42f00000u,0x42f00000u,0x42f00000u,0x42f00000u)));r2.w=nativeValue58.w;
vec4 nativeValue59=((r2).wwww)*(uintBitsToFloat(uvec4(0x3c8ef998u,0x3c8ef998u,0x3c8ef998u,0x3c8ef998u)));r2.w=nativeValue59.w;
vec4 nativeValue60=fma((r2).zzzz,uintBitsToFloat(uvec4(0x2ecccccdu,0x2ecccccdu,0x2ecccccdu,0x2ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.z=nativeValue60.z;
vec4 nativeValue61=fma((r2).xxxx,uintBitsToFloat(uvec4(0x309b3333u,0x2f127d24u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3edb05b8u,0x00000000u,0x00000000u)));r4.xy=nativeValue61.xy;
vec4 nativeValue62=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x4dcccccdu,0x4f800000u,0x00000000u))))*0xffffffffu);r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r5).yyyz)+((r5).xxxy);r4.zw=nativeValue64.zw;
vec4 nativeValue65=((r4).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r4.zw=nativeValue65.zw;
vec4 nativeValue66=((r4).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.zw=nativeValue66.zw;
vec4 nativeValue67=fract((r4).zzzw);r4.zw=nativeValue67.zw;
vec4 nativeValue68=((r4).xyxx)*((r4).zwzz);r4.xy=nativeValue68.xy;
vec4 nativeValue69=((r4).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue69.xy;
vec4 nativeValue70=((r4).yyyy)+((r4).xxxx);r2.x=nativeValue70.x;
vec4 nativeValue71=((r2).xxxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.x=nativeValue71.x;
vec4 nativeValue72=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue72.x;
vec4 nativeValue73=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r1.z=nativeValue73.z;
vec4 nativeValue74=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue74.w;
vec4 nativeValue75=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue75.w;
vec4 nativeValue76=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue76.w;
vec4 nativeAngle77=(r0).wwww;
vec4 nativeValue77=sin(nativeAngle77);r2.x=nativeValue77.x;
vec4 nativeValue78=cos(nativeAngle77);r4.x=nativeValue78.x;
vec4 nativeValue79=((r2).zzzz)*((r2).xxxx);r5.y=nativeValue79.y;
vec4 nativeValue80=((r2).zzzz)*((r4).xxxx);r5.z=nativeValue80.z;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.x=nativeValue81.x;
vec4 nativeValue82=((r5).xyzx)*((C_cb0[1]).xyzx);r4.xyz=nativeValue82.xyz;
vec4 nativeAngle83=(r2).wwww;
vec4 nativeValue83=sin(nativeAngle83);r2.x=nativeValue83.x;
vec4 nativeValue84=cos(nativeAngle83);r5.x=nativeValue84.x;
vec4 nativeValue85=vec4(dot(((r4).yzyy).xy,((r4).yzyy).xy));r0.w=nativeValue85.w;
vec4 nativeValue86=sqrt((r0).wwww);r0.w=nativeValue86.w;
vec4 nativeValue87=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue87.w;
vec4 nativeValue88=((r4).yyyz)/((r0).wwww);r2.zw=nativeValue88.zw;
vec4 nativeValue89=((r2).xxxx)*((r2).zzwz);r5.yz=nativeValue89.yz;
vec4 nativeValue90=((r2).yyyy)*((r5).xyzx);r2.xyz=nativeValue90.xyz;
vec4 nativeValue91=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue93.w;
vec4 nativeValue94=-((r0).wwww);r5.w=nativeValue94.w;
vec4 nativeValue95=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue96.w;
vec4 nativeValue97=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r5).xyzx);r5.xyz=nativeValue101.xyz;
vec4 nativeValue102=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue104.w;
vec4 nativeValue105=-((r0).wwww);r7.w=nativeValue105.w;
vec4 nativeValue106=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r7.xyz=nativeValue106.xyz;
vec4 nativeValue107=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r6.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue111.w;
vec4 nativeValue112=-((r0).wwww);r7.w=nativeValue112.w;
vec4 nativeValue113=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue114.w;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r7).xxyz);r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=((r0).yyzw)+(-((r5).xxyz));r0.yzw=nativeValue120.yzw;
vec4 nativeValue121=((r4).zxyz)*(-((r6).yzxy));r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r4).yzxy,-((r6).zxyz),-((r5).xyzx));r5.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot(((r4).yzyy).xy,(-((r6).yzyy)).xy));r2.w=nativeValue123.w;
vec4 nativeValue124=-((r2).wwww);r5.w=nativeValue124.w;
vec4 nativeValue125=((r4).xyzx)*((r6).wwww);r4.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue126.w;
vec4 nativeValue127=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=((r4).yzxy)*((r6).zxyz);r5.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r6).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r6).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r4).wwww,(r6).xyzx,(r4).xyzx);r4.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r0).yzwy)+((r4).xyzx);r4.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r2).zzxy)*(-((r6).yyzx));r0.yzw=nativeValue133.yzw;
vec4 nativeValue134=fma((r2).yzxy,-((r6).zxyz),-((r0).yzwy));r5.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot(((r2).xyzx).xyz,(-((r6).xyzx)).xyz));r0.y=nativeValue135.y;
vec4 nativeValue136=-((r0).yyyy);r5.w=nativeValue136.w;
vec4 nativeValue137=((r2).xyzx)*((r6).wwww);r2.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue138.w;
vec4 nativeValue139=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue139.xyzw;
vec4 nativeValue140=((r2).yyzx)*((r6).zzxy);r0.yzw=nativeValue140.yzw;
vec4 nativeValue141=fma((r6).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue141.yzw;
vec4 nativeValue142=fma((r6).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=fma((r2).wwww,(r6).xyzx,(r0).yzwy);r2.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue144.y;
vec4 nativeValue145=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue145.x;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue146.w;
uint nativeUavAddress147=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress147<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress147]=(r2).xyzw;
vec4 nativeValue148=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue149.w;
uint nativeUavAddress150=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress150<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress150]=(r4).xyzw;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue151.x;
uint nativeUavAddress152=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress152<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress152]=(r1).xyzw;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue153.w;
uint nativeUavAddress154=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress154<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress154]=(r3).zxww;
}
return;
}

void main(){d2SourceCompute();}
