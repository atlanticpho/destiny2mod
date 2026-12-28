#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[168];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}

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
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[92]).xxxx));r0.x=nativeValue3.x;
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
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.w=nativeValue14.w;
vec4 nativeValue15=((r1).wwww)+((C_cb0[21]).xxxx);r2.x=nativeValue15.x;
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
vec4 nativeValue29=vec4(floatBitsToUint((r2).xxxx));r2.x=nativeValue29.x;
vec4 nativeValue30=((r2).yxyy)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue30.xy;
vec4 nativeValue31=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)/((C_cb0[89]).xxxx);r0.w=nativeValue32.w;
vec4 nativeValue33=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue33.x;
vec4 nativeValue34=((r2).xxxx)*((C_cb0[22]).xxxx);r2.x=nativeValue34.x;
vec4 nativeValue35=((r2).xxxx)*(uintBitsToFloat(uvec4(0x406d097bu,0x406d097bu,0x406d097bu,0x406d097bu)));r2.w=nativeValue35.w;
vec4 nativeValue36=(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)))*((C_cb0[4]).zzzz);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((C_cb0[163]).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r4.w=nativeValue37.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue38=(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw;r5.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r6.xyz=nativeValue39.xyz;
}else{
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan((C_cb0[163]).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))))*0xffffffffu);r4.w=nativeValue40.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue41=(-((C_cb0[166]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r0).wwww,(r7).xyzx,(C_cb0[166]).xyzx);r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=(-((C_cb0[165]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r0).wwww,(r7).xyzw,(C_cb0[165]).xyzw);r7.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r4.w=nativeValue45.w;
vec4 nativeValue46=inversesqrt((r4).wwww);r4.w=nativeValue46.w;
vec4 nativeValue47=((r4).wwww)*((r7).xyzw);r5.xyzw=nativeValue47.xyzw;
}else{
vec4 nativeValue48=(-((C_cb0[166]).xyzx))+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=((C_cb0[166]).xyzx)+(-((C_cb0[167]).xyzx));r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).wwww)*((r0).wwww);r4.w=nativeValue50.w;
vec4 nativeValue51=((r0).wwww)*((r4).wwww);r6.w=nativeValue51.w;
vec4 nativeValue52=((r4).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r7.w=nativeValue52.w;
vec4 nativeValue53=fma((r6).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((r7).wwww));r8.w=nativeValue53.w;
vec4 nativeValue54=((r8).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue54.w;
vec4 nativeValue55=fma((r6).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r7).wwww);r7.w=nativeValue55.w;
vec4 nativeValue56=fma(-((r4).wwww),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).wwww);r6.w=nativeValue56.w;
vec4 nativeValue57=((r0).wwww)+((r6).wwww);r6.w=nativeValue57.w;
vec4 nativeValue58=fma((r4).wwww,(r0).wwww,-((r4).wwww));r4.w=nativeValue58.w;
vec4 nativeValue59=((r7).wwww)*((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r9.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r8).wwww,(C_cb0[166]).xyzx,(r9).xyzx);r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r6).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r4).wwww,(r7).xyzx,(r8).xyzx);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=(-((C_cb0[165]).xyzw))+((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r7.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r0).wwww,(r7).xyzw,(C_cb0[165]).xyzw);r7.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=vec4(dot(((r7).xyzw).xyzw,((r7).xyzw).xyzw));r0.y=nativeValue65.y;
vec4 nativeValue66=inversesqrt((r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=((r0).yyyy)*((r7).xyzw);r5.xyzw=nativeValue67.xyzw;
}
}
vec4 nativeValue68=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r7).xyzx));r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue70.y;
vec4 nativeValue71=-((r0).yyyy);r7.w=nativeValue71.w;
vec4 nativeValue72=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r8.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue73.w;
vec4 nativeValue74=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r8).xyzw,(r7).xyzw);r7.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r7).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r7).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r7).xyzx);r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r5).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((r5).xyzx).xyz));r0.y=nativeValue81.y;
vec4 nativeValue82=-((r0).yyyy);r9.w=nativeValue82.w;
vec4 nativeValue83=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzx,(r8).xyzx);r9.xyz=nativeValue83.xyz;
vec4 nativeValue84=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r8.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((r5).wwww,(r8).xyzw,(r9).xyzw);r8.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r6).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r6).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r9).xyzx));r9.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r6).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.y=nativeValue88.y;
vec4 nativeValue89=-((r0).yyyy);r9.w=nativeValue89.w;
vec4 nativeValue90=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r6.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue91.w;
vec4 nativeValue92=((r6).xyzw)+((r9).xyzw);r6.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r9.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r9).xyzx));r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r9).xyzx);r6.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=((r0).yzwy)+(-((r7).xyzx));r2.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r4).zzyy)*(-((r8).zxyx));r6.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=fma(-((r4).xyzx),-((r8).yzxy),(r6).xyzx);r4.xyz=nativeValue99.xyz;
vec4 nativeValue100=-((r6).wwww);r4.w=nativeValue100.w;
vec4 nativeValue101=(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)))*((C_cb0[4]).zzzz);r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue102.w;
vec4 nativeValue103=fma((r8).wwww,(r6).xyzw,(r4).xyzw);r4.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r4).yyzx)*((r8).zzxy);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=fma((r8).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=fma((r8).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((r4).wwww,(r8).xyzx,(r0).yzwy);r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[90]).xxxx);r0.y=nativeValue108.y;
vec4 nativeValue109=intBitsToFloat(sourceFtoi((r0).yyyy));r0.z=nativeValue109.z;
vec4 nativeValue110=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.z=nativeValue110.z;
if(floatBitsToUint((r0).zzzz).x!=0u){
vec4 nativeValue111=trunc((r0).yyyy);r0.y=nativeValue111.y;
vec4 nativeValue112=fma((r0).yyyy,(C_cb0[93]).xxxx,(C_cb0[91]).xxxx);r0.y=nativeValue112.y;
vec4 nativeValue113=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue113.z;
vec4 nativeValue114=uintBitsToFloat(sourceFtou((r0).yyzy));r0.yz=nativeValue114.yz;
vec4 nativeValue115=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xwyz;r0.y=nativeValue116.y;
vec4 nativeValue117=((r2).xyzx)+(-((r6).xyzx));r6.xyz=nativeValue117.xyz;
vec4 nativeValue118=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue118.z;
vec4 nativeValue119=sqrt((r0).zzzz);r0.z=nativeValue119.z;
vec4 nativeValue120=((r0).zzzz)+((r0).yyyy);r4.w=nativeValue120.w;
}else{
vec4 nativeValue121=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue121.w;
}
vec4 nativeValue122=fma((r5).wwww,(r5).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r6.z=nativeValue122.z;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xy=nativeValue123.xy;
vec4 nativeValue124=fma((r5).zzzz,(r5).xxyz,(r6).xxyz);r0.yzw=nativeValue124.yzw;
vec4 nativeValue125=((r5).yyyy)*((r5).wwww);r6.x=nativeValue125.x;
vec4 nativeValue126=(-((r5).xxxx))*((r5).wwww);r6.y=nativeValue126.y;
vec4 nativeValue127=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.z=nativeValue127.z;
vec4 nativeValue128=((r0).yyzw)+((r6).xxyz);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r0).yzwy)+((r0).yzwy);r5.xyz=nativeValue129.xyz;
vec4 nativeValue130=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.yz=nativeValue130.yz;
vec4 nativeValue131=mix(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyzy),uvec4(0u)));r0.yz=nativeValue131.yz;
vec4 nativeValue132=(abs((r5).yyyy))+(abs((r5).xxxx));r0.w=nativeValue132.w;
vec4 nativeValue133=(-(abs((r5).yyyy)))+(abs((r5).xxxx));r5.w=nativeValue133.w;
vec4 nativeValue134=((r5).wwww)/((r0).wwww);r5.w=nativeValue134.w;
vec4 nativeValue135=fma((r5).wwww,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r5.w=nativeValue135.w;
vec4 nativeValue136=fma((r5).wwww,(r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.y=nativeValue136.y;
vec4 nativeValue137=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue137.y;
vec4 nativeValue138=fract((r0).yyyy);r0.y=nativeValue138.y;
vec4 nativeValue139=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue139.y;
vec4 nativeValue140=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).wwww))*0xffffffffu);r0.z=nativeValue140.z;
vec4 nativeValue141=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),uintBitsToFloat(uvec4(0xc0490fdbu,0xc0490fdbu,0xc0490fdbu,0xc0490fdbu)));r0.y=nativeValue141.y;
vec4 nativeValue142=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).zzzz)));r1.x=nativeValue142.x;
vec4 nativeValue143=vec4(dot(((r5).xyxx).xy,((r5).xyxx).xy));r0.y=nativeValue143.y;
vec4 nativeValue144=sqrt((r0).yyyy);r0.y=nativeValue144.y;
vec4 nativeValue145=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue145.z;
vec4 nativeValue146=uintBitsToFloat(uvec4(greaterThanEqual(-((r5).zzzz),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue146.w;
vec4 nativeValue147=mix(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0xbf800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)),notEqual(floatBitsToUint((r0).zzzw),uvec4(0u)));r0.zw=nativeValue147.zw;
vec4 nativeValue148=(abs((r5).zzzz))+((r0).yyyy);r5.x=nativeValue148.x;
vec4 nativeValue149=(-(abs((r5).zzzz)))+((r0).yyyy);r0.y=nativeValue149.y;
vec4 nativeValue150=((r0).yyyy)/((r5).xxxx);r0.y=nativeValue150.y;
vec4 nativeValue151=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.y=nativeValue151.y;
vec4 nativeValue152=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.y=nativeValue152.y;
vec4 nativeValue153=((r0).wwww)*((r0).yyyy);r0.y=nativeValue153.y;
vec4 nativeValue154=fract((r0).yyyy);r0.y=nativeValue154.y;
vec4 nativeValue155=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue155.y;
vec4 nativeValue156=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r5).xxxx))*0xffffffffu);r0.z=nativeValue156.z;
vec4 nativeValue157=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),uintBitsToFloat(uvec4(0xc0490fdbu,0xc0490fdbu,0xc0490fdbu,0xc0490fdbu)));r0.y=nativeValue157.y;
vec4 nativeValue158=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).zzzz)));r1.y=nativeValue158.y;
vec4 nativeValue159=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue159.x;
uint nativeUavAddress160=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress160<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress160]=(r4).xyzw;
vec4 nativeValue161=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue161.xyzw;
uint nativeUavAddress162=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress162<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress162]=(r2).xyzw;
uint nativeUavAddress163=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress163<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress163]=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.z=nativeValue164.z;
uint nativeUavAddress165=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress165<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress165]=(r1).xyzw;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue166.zw;
uint nativeUavAddress167=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress167<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress167]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
