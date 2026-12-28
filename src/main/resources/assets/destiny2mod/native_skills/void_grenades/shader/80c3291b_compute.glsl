#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[164];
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r3.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r4.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).wwww)).xyzw;r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r6.x=nativeValue13.x;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue15.y;
vec4 nativeValue16=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue17.y;
vec4 nativeValue18=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue20.w;
vec4 nativeValue21=intBitsToFloat(sourceFtoi((r0).zzzw));r0.zw=nativeValue21.zw;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).zzzz)));r0.z=nativeValue22.z;
vec4 nativeValue23=((C_cb0[22]).xxxx)/((r5).yyyy);r0.w=nativeValue23.w;
vec4 nativeValue24=sourceSat((r2).xxxx);r3.w=nativeValue24.w;
vec4 nativeValue25=fma((r3).wwww,uintBitsToFloat(uvec4(0x4970f0f1u,0x4970f0f1u,0x4970f0f1u,0x4970f0f1u)),uintBitsToFloat(uvec4(0xc970f0e1u,0xc970f0e1u,0xc970f0e1u,0xc970f0e1u)));r4.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r3).wwww,uintBitsToFloat(uvec4(0x3f7fffefu,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r7.xy=nativeValue26.xy;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r7).xxyx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.yz=nativeValue27.yz;
vec4 nativeValue28=((r7).zzzz)+((r7).yyyy);r3.w=nativeValue28.w;
vec4 nativeValue29=((r3).wwww)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r3.w=nativeValue29.w;
vec4 nativeValue30=((r3).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.w=nativeValue30.w;
vec4 nativeValue31=fract((r3).wwww);r3.w=nativeValue31.w;
vec4 nativeValue32=((r4).wwww)*((r3).wwww);r7.x=nativeValue32.x;
vec4 nativeValue33=((r7).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x3f800000u,0x00000000u,0x00000000u)));r7.xy=nativeValue33.xy;
vec4 nativeValue34=sourceSat(((r7).yyyy)+((r7).xxxx));r3.w=nativeValue34.w;
vec4 nativeValue35=fma((r3).wwww,uintBitsToFloat(uvec4(0xc1b40000u,0xc1b40000u,0xc1b40000u,0xc1b40000u)),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)));r3.w=nativeValue35.w;
vec4 nativeValue36=sourceSat((r5).zzzz);r4.w=nativeValue36.w;
vec4 nativeValue37=fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r4.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)+((r2).xxxx);r2.x=nativeValue38.x;
vec4 nativeValue39=((r5).yyyy)*((r2).xxxx);r7.w=nativeValue39.w;
vec4 nativeValue40=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r8).xyzx);r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r8).xyzx);r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r8).xyzx)+((C_cb0[28]).xyzx);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=(-((r4).xyzx))+((r8).xyzx);r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.y=nativeValue45.y;
vec4 nativeValue46=sqrt((r0).yyyy);r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)+(uintBitsToFloat(uvec4(0xc2200000u,0xc2200000u,0xc2200000u,0xc2200000u)));r0.w=nativeValue47.w;
vec4 nativeValue48=((r3).wwww)*((C_cb0[22]).xxxx);r3.w=nativeValue48.w;
vec4 nativeValue49=inversesqrt((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)*((r8).xyzx);r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue51.y;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue52.w;
vec4 nativeValue53=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue53.y;
vec4 nativeValue54=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*((r8).xyzx);r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r8).xyzx,(r3).wwww,(r3).xyzx);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r8).xyzx)*((C_cb0[22]).xxxx);r8.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r8).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r3).xyzx);r3.xyz=nativeValue61.xyz;
vec4 nativeValue62=sourceSat(((r4).wwww)*((C_cb0[163]).xxxx));r0.y=nativeValue62.y;
vec4 nativeValue63=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*((r3).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r7).xyzx,(C_cb0[145]).xxxx,(r4).xyzx);r3.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r2).yyyy)*((C_cb0[163]).xxxx);r0.y=nativeValue66.y;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r2).zzzz);r2.z=nativeValue67.z;
vec4 nativeValue68=((r3).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy));r4.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r3).yzxy,-((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz),-((r4).xyzx));r4.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot(((r3).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx)).xyz));r0.y=nativeValue70.y;
vec4 nativeValue71=-((r0).yyyy);r4.w=nativeValue71.w;
vec4 nativeValue72=((r3).xyzx)*((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww);r8.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue73.w;
vec4 nativeValue74=((r4).xyzw)+((r8).xyzw);r4.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r4).yzxy)*((C_cb9[int(floatBitsToInt(r0).z)+32]).zxyz);r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).yzxy,(r4).zxyz,-((r8).xyzx));r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).z)+32]).wwww,(r4).xyzx,(r8).xyzx);r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r4).wwww,(C_cb9[int(floatBitsToInt(r0).z)+32]).xyzx,(r4).xyzx);r4.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r4).xxyz)+((C_cb9[int(floatBitsToInt(r0).z)+0]).xxyz);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue81.y;
vec4 nativeValue82=sqrt((r0).yyyy);r3.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue83.x;
uint nativeUavAddress84=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r7).xyzw;
vec4 nativeValue85=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r4.xyzw=nativeValue85.xyzw;
uint nativeUavAddress86=(floatBitsToUint((r4).xxxx)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r3).xyzw;
uint nativeUavAddress87=(floatBitsToUint((r4).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r2).xyzw;
uint nativeUavAddress88=(floatBitsToUint((r4).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r5).xyzw;
uint nativeUavAddress89=(floatBitsToUint((r4).wwww)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r1).xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue90.y;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.yzw=nativeValue91.yzw;
uint nativeUavAddress92=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r6).xyzw;
}
return;
}

void main(){d2SourceCompute();}
