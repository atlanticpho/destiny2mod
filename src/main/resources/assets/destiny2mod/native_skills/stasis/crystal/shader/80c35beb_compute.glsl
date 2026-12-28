#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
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
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue10=((r1).zzzz)+((C_cb0[21]).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r0).zzzz));r0.z=nativeValue11.z;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint(uintBitsToFloat(uvec4(0x0000003du,0x0000003du,0x0000003du,0x0000003du)))));r0.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000010u,0x00000010u,0x00000010u,0x00000010u)))&uvec4(31u)));r0.z=nativeValue13.z;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).zzzz))^(floatBitsToUint((r0).wwww)));r0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000009u,0x00000009u,0x00000009u,0x00000009u))));r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u)))&uvec4(31u)));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x27d4eb2du,0x27d4eb2du,0x27d4eb2du,0x27d4eb2du))));r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).zzzz))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x0000000fu,0x0000000fu,0x0000000fu,0x0000000fu)))&uvec4(31u)));r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).wwww))^(floatBitsToUint((r0).zzzz)));r0.z=nativeValue20.z;
vec4 nativeValue21=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue21.z;
vec4 nativeValue22=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r1.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue24.z;
vec4 nativeValue25=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r2.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue27.z;
vec4 nativeValue28=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue30.z;
vec4 nativeValue31=vec4(floatBitsToUint((r0).zzzz));r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r0).wwww,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat(floatBitsToUint((r0).zzzz)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.z=nativeValue33.z;
vec4 nativeValue34=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue34.z;
vec4 nativeValue35=fma((r0).zzzz,uintBitsToFloat(uvec4(0x30000000u,0x30000000u,0x30000000u,0x30000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.z=nativeValue35.z;
vec4 nativeValue36=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue36.z;
vec4 nativeValue37=inversesqrt((r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).zzzz)*((r3).xyzx);r3.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x00000000u)));r3.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue40.z;
vec4 nativeValue41=inversesqrt((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).zzzz)*((r3).xyzx);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3c4ccccdu,0x3c4ccccdu,0x3c4ccccdu,0x00000000u)));r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz));r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.z=nativeValue46.z;
vec4 nativeValue47=-((r0).zzzz);r6.w=nativeValue47.w;
vec4 nativeValue48=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzw);r5.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r3).zxyz)*(-((r5).yzxy));r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r3).yzxy,-((r5).zxyz),-((r6).xyzx));r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz));r0.z=nativeValue53.z;
vec4 nativeValue54=-((r0).zzzz);r6.w=nativeValue54.w;
vec4 nativeValue55=((r3).xyzx)*((r5).wwww);r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue56.w;
vec4 nativeValue57=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r3).yzxy)*((r5).zxyz);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r5).yzxy,(r3).zxyz,-((r6).xyzx));r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r5).wwww,(r3).xyzx,(r6).xyzx);r3.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r3).wwww,(r5).xyzx,(r3).xyzx);r3.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r4).zxyz)*(-((r5).yzxy));r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r4).yzxy,-((r5).zxyz),-((r6).xyzx));r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r4).xyzx).xyz,(-((r5).xyzx)).xyz));r0.z=nativeValue64.z;
vec4 nativeValue65=-((r0).zzzz);r6.w=nativeValue65.w;
vec4 nativeValue66=((r4).xyzx)*((r5).wwww);r4.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue67.w;
vec4 nativeValue68=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r4).yzxy)*((r5).zxyz);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r5).yzxy,(r4).zxyz,-((r6).xyzx));r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r5).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r4).wwww,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r3).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r5.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r5).xyzx));r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.z=nativeValue75.z;
vec4 nativeValue76=-((r0).zzzz);r5.w=nativeValue76.w;
vec4 nativeValue77=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue78.w;
vec4 nativeValue79=((r5).xyzw)+((r6).xyzw);r5.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r5).xxyz)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xxyz);r0.yzw=nativeValue84.yzw;
vec4 nativeValue85=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue85.yzw;
vec4 nativeValue86=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue86.y;
vec4 nativeValue87=sqrt((r0).yyyy);r4.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue88.y;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue89.x;
uint nativeUavAddress90=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r4).xyzw;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue91.yzw;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue92.w;
uint nativeUavAddress93=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r3).xyzw;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xy=nativeValue94.xy;
uint nativeUavAddress95=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r1).xyzw;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue96.yzw;
uint nativeUavAddress97=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
