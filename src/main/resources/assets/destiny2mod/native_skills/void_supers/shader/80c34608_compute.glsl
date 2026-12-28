#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[174];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=((C_cb0[22]).xxxx)/((r3).zzzz);r0.y=nativeValue10.y;
vec4 nativeValue11=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).zzzz));r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat((r3).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f400000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r4).zzxx)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyx));r5.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=fma(-((r4).zxzz),-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy),(r5).xyzx);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=-((r5).wwww);r6.w=nativeValue17.w;
vec4 nativeValue18=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue19.w;
vec4 nativeValue20=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r4).xyzx)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xyzx);r4.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).yyyy)+((r1).wwww);r5.w=nativeValue26.w;
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).zywz);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).ywzy);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r7).xyzx,-((r6).xyzx));r6.xyz=nativeValue30.xyz;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).z)+32]).wzyw);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r7).xyzx,(r6).xyzx);r6.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).z)+32]).xxyz,(r6).xxyz);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).zzzz)*((C_cb0[26]).zxyz);r6.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((C_cb0[25]).zxyz,(r0).yyyy,(r6).xyzx);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((C_cb0[27]).zzxy,(r0).wwww,(r6).xxyz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r4).yyyy)*((C_cb0[26]).yzxy);r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((C_cb0[25]).yzyx,(r4).xxxx,(r6).xyxz);r4.xyw=nativeValue38.xyw;
vec4 nativeValue39=fma((C_cb0[27]).yzxy,(r4).zzzz,(r4).xywx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).xyzx)+((C_cb0[28]).yzxy);r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r2).yzxy)+(-((r4).xyzx));r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r1.w=nativeValue42.w;
vec4 nativeValue43=sqrt((r1).wwww);r1.w=nativeValue43.w;
vec4 nativeValue44=((r1).wwww)+(-((C_cb0[4]).xxxx));r1.w=nativeValue44.w;
vec4 nativeValue45=((C_cb0[3]).wwww)*((C_cb0[22]).xxxx);r4.w=nativeValue45.w;
vec4 nativeValue46=vec4(dot((-((r4).xyzx)).xyz,(-((r4).xyzx)).xyz));r6.x=nativeValue46.x;
vec4 nativeValue47=inversesqrt((r6).xxxx);r6.x=nativeValue47.x;
vec4 nativeValue48=(-((r4).zxyz))*((r6).xxxx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r4).wwww)*((r6).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).wwww))*0xffffffffu);r4.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r4).wwww)))+(floatBitsToUint((r1).wwww)));r1.w=nativeValue52.w;
vec4 nativeValue53=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))));r1.w=nativeValue53.w;
vec4 nativeValue54=((r0).yzwy)*((r4).xyzx);r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r0).wwyz,(r4).yyzx,-((r7).xxyz));r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r4.x=nativeValue56.x;
vec4 nativeValue57=inversesqrt((r4).xxxx);r4.x=nativeValue57.x;
vec4 nativeValue58=((r0).yyzw)*((r4).xxxx);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=(uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)))*((C_cb0[22]).xxxx);r4.x=nativeValue59.x;
vec4 nativeValue60=((r0).yyzw)*((r4).xxxx);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r6).xxyz,(r1).wwww,(r0).yyzw);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r0).yyzw)+((r1).xxyz);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=textureLod(C_t1_s1,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r4.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r4).xyzx)*((C_cb0[3]).zzzz);r4.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r4).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=(-((r0).yzwy))+((r1).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r1).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).yyzw);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=sourceSat((C_cb0[173]).xxxx);r1.x=nativeValue70.x;
vec4 nativeValue71=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue71.x;
vec4 nativeValue72=((r0).yzwy)*((r1).xxxx);r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r5).xyzx,(C_cb0[151]).xxxx,(r2).xyzx);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r2).wwww)*((C_cb0[173]).xxxx);r0.y=nativeValue74.y;
vec4 nativeValue75=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).xxxx);r3.x=nativeValue75.x;
vec4 nativeValue76=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue76.x;
uint nativeUavAddress77=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r5).xyzw;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue78.yz;
uint nativeUavAddress79=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r2).xyzw;
uint nativeUavAddress80=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
