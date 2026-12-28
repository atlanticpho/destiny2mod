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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue29=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)*(uintBitsToFloat(uvec4(0x30c90fdbu,0x30c90fdbu,0x30c90fdbu,0x30c90fdbu)));r0.w=nativeValue30.w;
vec4 nativeAngle31=(r0).wwww;
vec4 nativeValue31=sin(nativeAngle31);r3.x=nativeValue31.x;
vec4 nativeValue32=cos(nativeAngle31);r4.x=nativeValue32.x;
vec4 nativeValue33=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r3.y=nativeValue33.y;
vec4 nativeValue34=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r3.z=nativeValue34.z;
vec4 nativeValue35=vec4(dot(((r3).yzyy).xy,((r3).yzyy).xy));r0.w=nativeValue35.w;
vec4 nativeValue36=sqrt((r0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue37.w;
vec4 nativeValue38=((r3).yyzy)/((r0).wwww);r4.yz=nativeValue38.yz;
vec4 nativeValue39=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u));r4.x=nativeValue39.x;
vec4 nativeValue40=((r4).xyzx)*(uintBitsToFloat(uvec4(0x34af7259u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((C_cb9[int(floatBitsToInt(r0).z)+0]).zzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx);r2.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r2).yzwy));r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue43.w;
vec4 nativeValue44=-((r0).wwww);r5.w=nativeValue44.w;
vec4 nativeValue45=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r6.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue46.w;
vec4 nativeValue47=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r5).yyzx)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zzxy));r2.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yyzx),(r5).zzxy,-((r2).yyzw));r2.yzw=nativeValue49.yzw;
vec4 nativeValue50=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xxyz,(r2).yyzw);r2.yzw=nativeValue50.yzw;
vec4 nativeValue51=fma((r5).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r2).yyzw);r2.yzw=nativeValue51.yzw;
vec4 nativeValue52=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue54.w;
vec4 nativeValue55=-((r0).wwww);r6.w=nativeValue55.w;
vec4 nativeValue56=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r5.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r6).xyzx));r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue61.w;
vec4 nativeValue62=-((r0).wwww);r6.w=nativeValue62.w;
vec4 nativeValue63=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue64.w;
vec4 nativeValue65=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r6).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r6).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r6).xxyz);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r0).yyzw)+(-((r2).yyzw));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xw=nativeValue71.xw;
vec4 nativeValue72=((r3).zzwy)*(-((r5).yyzx));r2.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r3).yzwy,-((r5).zxyz),-((r2).yzwy));r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r3).yzyy).xy,(-((r5).yzyy)).xy));r2.y=nativeValue74.y;
vec4 nativeValue75=-((r2).yyyy);r6.w=nativeValue75.w;
vec4 nativeValue76=fma((r5).wwww,(r3).xyzw,(r6).xyzw);r3.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r3).yyzx)*((r5).zzxy);r2.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r5).yyzx,(r3).zzxy,-((r2).yyzw));r2.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((r5).wwww,(r3).xxyz,(r2).yyzw);r2.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((r3).wwww,(r5).xxyz,(r2).yyzw);r2.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r0).yzwy)+((r2).yzwy);r3.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r4).zzxy)*(-((r5).yyzx));r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r4).yzxy,-((r5).zxyz),-((r0).yzwy));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r4).xyzx).xyz,(-((r5).xyzx)).xyz));r0.y=nativeValue84.y;
vec4 nativeValue85=-((r0).yyyy);r6.w=nativeValue85.w;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x342f7259u,0x00000000u,0x00000000u,0x00000000u));r4.xw=nativeValue86.xw;
vec4 nativeValue87=fma((r5).wwww,(r4).xyzw,(r6).xyzw);r4.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r4).yyzx)*((r5).zzxy);r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=fma((r5).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue89.yzw;
vec4 nativeValue90=fma((r5).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue90.yzw;
vec4 nativeValue91=fma((r4).wwww,(r5).xyzx,(r0).yzwy);r4.xyz=nativeValue91.xyz;
vec4 nativeValue92=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue92.x;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue93.w;
uint nativeUavAddress94=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r4).xyzw;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue95.yz;
vec4 nativeValue96=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue96.w;
uint nativeUavAddress97=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r3).xyzw;
vec4 nativeValue98=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.x=nativeValue98.x;
vec4 nativeValue99=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xaf000000u,0x2f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.zw=nativeValue99.zw;
uint nativeUavAddress100=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
