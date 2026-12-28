#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[92];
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
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue4.y;
vec4 nativeValue5=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue7.y;
vec4 nativeValue8=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.z=nativeValue8.z;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue10.w;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).zzzw));r0.zw=nativeValue11.zw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).zzzz)));r0.z=nativeValue12.z;
vec4 nativeValue13=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)+((C_cb0[19]).xxxx);r1.y=nativeValue14.y;
vec4 nativeValue15=((C_cb9[int(floatBitsToInt(r0).z)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r2.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb9[int(floatBitsToInt(r0).z)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r2).xyzx));r2.xyz=nativeValue16.xyz;
vec4 nativeValue17=vec4(dot(((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue17.w;
vec4 nativeValue18=-((r0).wwww);r2.w=nativeValue18.w;
vec4 nativeValue19=(C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx;r3.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue20.w;
vec4 nativeValue21=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r2).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r3.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r2).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx),(r2).xyzx);r2.xyz=nativeValue25.xyz;
vec4 nativeValue26=((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r3.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz,-((r3).xyzx));r3.xyz=nativeValue27.xyz;
vec4 nativeValue28=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx).xyz));r0.w=nativeValue28.w;
vec4 nativeValue29=-((r0).wwww);r4.w=nativeValue29.w;
vec4 nativeValue30=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r3).xyzx);r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzw);r3.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((C_cb9[int(floatBitsToInt(r0).y)+0]).zxyz)*((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((C_cb9[int(floatBitsToInt(r0).y)+0]).yzxy,(C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz,-((r4).xyzx));r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx).xyz,((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx).xyz));r0.w=nativeValue35.w;
vec4 nativeValue36=-((r0).wwww);r4.w=nativeValue36.w;
vec4 nativeValue37=(C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx;r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue38.w;
vec4 nativeValue39=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r4).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r4).wwww,-((C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz),(r4).xxyz);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yzwy)+(-((r2).xyzx));r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r3).wwww)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x00000000u,0x00000000u,0x00000000u)));r4.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r3).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3dcccccdu,0xbdcccccdu,0x3dcccccdu)),(r4).xyzw);r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r3).zzxy)*((r4).yyzx);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((r3).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((r3).wwww,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=fma((r4).wwww,(r3).xyzx,(r0).yzwy);r3.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue52.w;
uint nativeUavAddress53=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r3).xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue54.yz;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue55.w;
uint nativeUavAddress56=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress56<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress56]=(r2).xyzw;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xzw=nativeValue57.xzw;
uint nativeUavAddress58=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
