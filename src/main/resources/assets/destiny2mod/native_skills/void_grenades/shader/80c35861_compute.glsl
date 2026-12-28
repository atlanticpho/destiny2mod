#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[168];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r5.y=nativeValue13.y;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r5).xyxx));r5.xy=nativeValue14.xy;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r5.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).zzzz))+(floatBitsToUint((r5).yyyy)));r5.y=nativeValue16.y;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r4).yyyy);r5.z=nativeValue17.z;
vec4 nativeValue18=((r3).xxxx)+((r5).zzzz);r3.x=nativeValue18.x;
vec4 nativeValue19=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).zywz);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).ywzy);r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yzxy,(r7).xyzx,-((r6).xyzx));r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).wzyw);r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r7).xyzx,(r6).xyzx);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).xxxx,(C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).yyyy)*((C_cb0[26]).zxyz);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb0[25]).zxzy,(r6).xxxx,(r7).xyxz);r6.xyw=nativeValue27.xyw;
vec4 nativeValue28=fma((C_cb0[27]).zxyz,(r6).zzzz,(r6).xywx);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r5).x)+0]).yyyy);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r5).x)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((C_cb0[27]).yyzx,(C_cb9[int(floatBitsToInt(r5).x)+0]).zzzz,(r7).xxyz);r5.xzw=nativeValue31.xzw;
vec4 nativeValue32=((r5).xxzw)+((C_cb0[28]).yyzx);r5.xzw=nativeValue32.xzw;
vec4 nativeValue33=((r0).zzwy)+(-((r5).xxzw));r5.xzw=nativeValue33.xzw;
vec4 nativeValue34=vec4(dot(((r5).xzwx).xyz,((r5).xzwx).xyz));r6.w=nativeValue34.w;
vec4 nativeValue35=sqrt((r6).wwww);r6.w=nativeValue35.w;
vec4 nativeValue36=((r6).wwww)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r6.w=nativeValue36.w;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x41f00000u,0x41200000u,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r7.xy=nativeValue37.xy;
vec4 nativeValue38=vec4(dot((-((r5).xzwx)).xyz,(-((r5).xzwx)).xyz));r7.z=nativeValue38.z;
vec4 nativeValue39=inversesqrt((r7).zzzz);r7.z=nativeValue39.z;
vec4 nativeValue40=(-((r5).wxzw))*((r7).zzzz);r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r7).xxxx)*((r8).xxyz);r7.xzw=nativeValue41.xzw;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r6).wwww))*0xffffffffu);r8.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan((r6).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r6.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r8).xxxx)))+(floatBitsToUint((r6).wwww)));r6.w=nativeValue44.w;
vec4 nativeValue45=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r6).wwww))));r6.w=nativeValue45.w;
vec4 nativeValue46=((r5).xzwx)*((r6).xyzx);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r6).zzxy,(r5).zzwx,-((r8).xxyz));r5.xzw=nativeValue47.xzw;
vec4 nativeValue48=vec4(dot(((r5).xzwx).xyz,((r5).xzwx).xyz));r6.x=nativeValue48.x;
vec4 nativeValue49=inversesqrt((r6).xxxx);r6.x=nativeValue49.x;
vec4 nativeValue50=((r5).xxzw)*((r6).xxxx);r5.xzw=nativeValue50.xzw;
vec4 nativeValue51=((r7).yyyy)*((r5).xxzw);r5.xzw=nativeValue51.xzw;
vec4 nativeValue52=fma((r7).xxzw,(r6).wwww,(r5).xxzw);r5.xzw=nativeValue52.xzw;
vec4 nativeValue53=((r1).xxyz)+((r5).xxzw);r5.xzw=nativeValue53.xzw;
vec4 nativeValue54=fma((r0).yzwy,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r6).xyzx,uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x00000000u)),(r1).xyzx);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r5).xzwx))+((r6).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r6).xxyz,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)),(r5).xxzw);r5.xzw=nativeValue60.xzw;
vec4 nativeValue61=sourceSat(((C_cb0[167]).xxxx)+((C_cb0[167]).xxxx));r6.x=nativeValue61.x;
vec4 nativeValue62=(-((r6).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue62.x;
vec4 nativeValue63=((r5).xzwx)*((r6).xxxx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r1).xyzx,(C_cb0[147]).xxxx,(r0).yzwy);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r3).yyyy)*((C_cb0[167]).xxxx);r0.y=nativeValue65.y;
vec4 nativeValue66=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue66.z;
vec4 nativeValue67=((r6).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx));r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r5).y)+32]).zxyz),-((r0).yzwy));r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).y)+32]).xyzx)).xyz));r0.y=nativeValue69.y;
vec4 nativeValue70=-((r0).yyyy);r7.w=nativeValue70.w;
vec4 nativeValue71=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww);r8.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue72.w;
vec4 nativeValue73=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r5).y)+32]).zzxy);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).yyzx,(r7).zzxy,-((r0).yyzw));r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r5).y)+32]).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r5).y)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).y)+0]).xxyz);r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue80.y;
vec4 nativeValue81=sqrt((r0).yyyy);r6.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue82.x;
uint nativeUavAddress83=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r1).xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue84.xyzw;
uint nativeUavAddress85=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r6).xyzw;
uint nativeUavAddress86=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r3).xyzw;
uint nativeUavAddress87=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r4).xyzw;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue88.yzw;
uint nativeUavAddress89=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
