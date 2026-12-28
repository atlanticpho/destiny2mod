#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[167];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue15=((r1).xxxx)+((C_cb0[21]).xxxx);r0.w=nativeValue15.w;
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
vec4 nativeValue30=((r2).xxyx)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f0609feu,0x2f800000u,0x00000000u)));r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x2f800000u,0x2e999999u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3eb33333u,0x00000000u)));r1.yz=nativeValue31.yz;
vec4 nativeValue32=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue32.w;
vec4 nativeValue33=vec4(floatBitsToUint((r0).wwww));r2.x=nativeValue33.x;
vec4 nativeValue34=((r2).xxxx)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r2.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(floatBitsToUint((r0).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x0019660du,0x0019660du,0x0019660du,0x0019660du)))+floatBitsToUint(uintBitsToFloat(uvec4(0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu,0x3c6ef35fu))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue36.w;
vec4 nativeValue37=((r3).yyyy)*((r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)*(uintBitsToFloat(uvec4(0x2f800000u,0x2f800000u,0x2f800000u,0x2f800000u)));r0.w=nativeValue38.w;
vec4 nativeAngle39=(r0).wwww;
vec4 nativeValue39=sin(nativeAngle39);r4.x=nativeValue39.x;
vec4 nativeValue40=cos(nativeAngle39);r5.x=nativeValue40.x;
vec4 nativeAngle41=(r2).xxxx;
vec4 nativeValue41=sin(nativeAngle41);r2.x=nativeValue41.x;
vec4 nativeValue42=cos(nativeAngle41);r6.x=nativeValue42.x;
vec4 nativeValue43=((r4).xxxx)*((r2).xxxx);r5.y=nativeValue43.y;
vec4 nativeValue44=((r4).xxxx)*((r6).xxxx);r5.z=nativeValue44.z;
vec4 nativeValue45=((r1).yyyy)*((r5).xyzx);r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue48.w;
vec4 nativeValue49=-((r0).wwww);r4.w=nativeValue49.w;
vec4 nativeValue50=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue51.w;
vec4 nativeValue52=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r4).xyzx);r4.xyz=nativeValue56.xyz;
vec4 nativeValue57=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue59.w;
vec4 nativeValue60=-((r0).wwww);r6.w=nativeValue60.w;
vec4 nativeValue61=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r5.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue66.w;
vec4 nativeValue67=-((r0).wwww);r6.w=nativeValue67.w;
vec4 nativeValue68=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue69.w;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r0).yzwy)+(-((r4).xyzx));r4.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r2).zzxy)*(-((r5).yyzx));r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r2).yzxy,-((r5).zxyz),-((r0).yzwy));r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((r2).xyzx).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue78.y;
vec4 nativeValue79=-((r0).yyyy);r6.w=nativeValue79.w;
vec4 nativeValue80=((r2).xyzx)*((r5).wwww);r2.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue81.w;
vec4 nativeValue82=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r2).yyzx)*((r5).zzxy);r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=fma((r5).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue84.yzw;
vec4 nativeValue85=fma((r5).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma((r2).wwww,(r5).xxyz,(r0).yyzw);r0.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((C_cb0[166]).xyzx,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x00000000u)),(r0).yzwy);r2.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.y=nativeValue88.y;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue89.x;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue90.w;
uint nativeUavAddress91=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r2).xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue92.yzw;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue93.w;
uint nativeUavAddress94=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r4).xyzw;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue95.w;
uint nativeUavAddress96=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r1).wwxz;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue97.w;
uint nativeUavAddress98=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r3).xzww;
}
return;
}

void main(){d2SourceCompute();}
