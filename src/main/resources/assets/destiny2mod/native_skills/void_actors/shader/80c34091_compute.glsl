#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[171];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).wxyz;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r5).xxxx));r5.x=nativeValue13.x;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r5.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue15.x;
vec4 nativeValue16=((C_cb0[22]).xxxx)/((r4).yyyy);r5.y=nativeValue16.y;
vec4 nativeValue17=sourceSat((r1).xxxx);r1.x=nativeValue17.x;
vec4 nativeValue18=fma((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e92491bu,0xbfdb6db9u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3edb6da8u,0x3f800000u)));r5.zw=nativeValue18.zw;
vec4 nativeValue19=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(fma((r5).zzzz,(r1).xxxx,(r5).wwww));r1.x=nativeValue20.x;
vec4 nativeValue21=fma((r1).xxxx,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)));r1.x=nativeValue21.x;
vec4 nativeValue22=sourceSat((r3).xxxx);r5.z=nativeValue22.z;
vec4 nativeValue23=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40500000u,0x3e000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f600000u,0x00000000u,0x00000000u)));r6.xy=nativeValue23.xy;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3e8f5c29u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue25.xyw;
vec4 nativeValue26=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=fract((r7).xyzx);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r6).xxxy)*((r7).xxxy);r5.zw=nativeValue30.zw;
vec4 nativeValue31=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r5.zw=nativeValue31.zw;
vec4 nativeValue32=((r5).wwww)+((r5).zzzz);r5.z=nativeValue32.z;
vec4 nativeValue33=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue33.z;
vec4 nativeValue34=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz);r5.z=nativeValue34.z;
vec4 nativeValue35=sourceMin((r5).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue35.z;
vec4 nativeValue36=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue36.z;
vec4 nativeValue37=((r3).xxxx)+((r5).yyyy);r3.x=nativeValue37.x;
vec4 nativeValue38=((r4).yyyy)*((r3).xxxx);r6.w=nativeValue38.w;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).zywz);r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz);r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).ywzy);r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yzxy,(r8).xyzx,-((r7).xyzx));r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).wzyw);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r8).xyzx,(r7).xyzx);r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).xxxx,(C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r7).yyyy)*((C_cb0[26]).xyzx);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((C_cb0[25]).xyxz,(r7).xxxx,(r8).xyxz);r7.xyw=nativeValue47.xyw;
vec4 nativeValue48=fma((C_cb0[27]).xyzx,(r7).zzzz,(r7).xywx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r5).x)+0]).yyyy);r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r5).x)+0]).xxxx,(r8).xyzx);r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r5).x)+0]).zzzz,(r8).xyzx);r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r8).xyzx)+((C_cb0[28]).yzxy);r8.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r0).zwyz)+(-((r8).xyzx));r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r5.y=nativeValue54.y;
vec4 nativeValue55=sqrt((r5).yyyy);r5.y=nativeValue55.y;
vec4 nativeValue56=((r5).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.y=nativeValue56.y;
vec4 nativeValue57=((r5).zzzz)*((C_cb0[22]).xxxx);r5.z=nativeValue57.z;
vec4 nativeValue58=vec4(dot((-((r8).xyzx)).xyz,(-((r8).xyzx)).xyz));r5.w=nativeValue58.w;
vec4 nativeValue59=inversesqrt((r5).wwww);r5.w=nativeValue59.w;
vec4 nativeValue60=((r5).wwww)*(-((r8).zxyz));r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r5).zzzz)*((r9).xyzx);r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).yyyy))*0xffffffffu);r5.z=nativeValue62.z;
vec4 nativeValue63=uintBitsToFloat(uvec4(lessThan((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.y=nativeValue63.y;
vec4 nativeValue64=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r5).zzzz)))+(floatBitsToUint((r5).yyyy)));r5.y=nativeValue64.y;
vec4 nativeValue65=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r5).yyyy))));r5.y=nativeValue65.y;
vec4 nativeValue66=((r7).zxyz)*((r8).xyzx);r10.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r7).yzxy,(r8).yzxy,-((r10).xyzx));r10.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r5.z=nativeValue68.z;
vec4 nativeValue69=inversesqrt((r5).zzzz);r5.z=nativeValue69.z;
vec4 nativeValue70=((r5).zzzz)*((r10).xyzx);r10.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r1).xxxx)*((C_cb0[22]).xxxx);r1.x=nativeValue71.x;
vec4 nativeValue72=((r1).xxxx)*((r10).xyzx);r10.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot((-((r8).zxyz)).xyz,((r7).xyzx).xyz));r1.x=nativeValue73.x;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[22]).xxxx);r5.z=nativeValue74.z;
vec4 nativeValue75=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xxxx))*0xffffffffu);r5.w=nativeValue75.w;
vec4 nativeValue76=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue76.x;
vec4 nativeValue77=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r5).wwww)))+(floatBitsToUint((r1).xxxx)));r1.x=nativeValue77.x;
vec4 nativeValue78=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xxxx))));r1.x=nativeValue78.x;
vec4 nativeValue79=((r7).xyzx)*((r1).xxxx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r9).xyzx,(r5).yyyy,(r10).xyzx);r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r7).xxyz,(r5).zzzz,(r8).xxyz);r5.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r1).yyzw)+((r5).yyzw);r5.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r0).yzwy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r7).xyzx)*((C_cb0[6]).wwww);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r7).xyzx,(C_cb0[22]).xxxx,(r1).yzwy);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=(-((r0).zyzz))+((C_cb0[163]).yxyy);r7.xy=nativeValue88.xy;
vec4 nativeValue89=((r7).xyxx)*((C_cb0[163]).wzww);r7.xy=nativeValue89.xy;
vec4 nativeValue90=textureLod(C_t2_s2,((r7).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=textureLod(C_t3_s2,((r7).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=sourceMax((r7).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue92.w;
vec4 nativeValue93=((r8).xyzw)/((r1).wwww);r8.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r7).yyyy)/((r1).wwww);r1.w=nativeValue94.w;
vec4 nativeValue95=(-((r0).yyzw))+((r8).xxyz);r7.yzw=nativeValue95.yzw;
vec4 nativeValue96=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r8.x=nativeValue96.x;
vec4 nativeValue97=sqrt((r8).xxxx);r8.x=nativeValue97.x;
vec4 nativeValue98=sourceMax((r8).xwxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue98.xy;
vec4 nativeValue99=((r8).xxxx)/((r8).yyyy);r8.y=nativeValue99.y;
vec4 nativeValue100=sourceMin((r8).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.y=nativeValue100.y;
vec4 nativeValue101=(-((r8).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.y=nativeValue101.y;
vec4 nativeValue102=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue102.w;
vec4 nativeValue103=log2((r8).yyyy);r8.y=nativeValue103.y;
vec4 nativeValue104=((r1).wwww)*((r8).yyyy);r1.w=nativeValue104.w;
vec4 nativeValue105=exp2((r1).wwww);r1.w=nativeValue105.w;
vec4 nativeValue106=((r1).wwww)*((r7).xxxx);r1.w=nativeValue106.w;
vec4 nativeValue107=((r7).yzwy)/((r8).xxxx);r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r1).wwww)*((r7).xyzx);r7.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((r7).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue109.xyz;
vec4 nativeValue110=(-((r5).yzwy))+((r1).xyzx);r1.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).yzwy);r1.xyz=nativeValue111.xyz;
vec4 nativeValue112=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[170]).xxxx));r1.w=nativeValue112.w;
vec4 nativeValue113=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue113.w;
vec4 nativeValue114=((r1).wwww)*((r1).xyzx);r6.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r6).xyzx,(C_cb0[153]).xxxx,(r0).yzwy);r1.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r3).yyyy)*((C_cb0[170]).xxxx);r0.y=nativeValue116.y;
vec4 nativeValue117=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue117.z;
vec4 nativeValue118=((r1).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx));r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=fma((r1).yzxy,-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz),-((r0).yzwy));r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r1).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz));r0.y=nativeValue120.y;
vec4 nativeValue121=-((r0).yyyy);r7.w=nativeValue121.w;
vec4 nativeValue122=((r1).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue123.w;
vec4 nativeValue124=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r0.yzw=nativeValue125.yzw;
vec4 nativeValue126=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r7).zzxy,-((r0).yyzw));r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xxyz);r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue130.yzw;
vec4 nativeValue131=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue131.y;
vec4 nativeValue132=sqrt((r0).yyyy);r1.w=nativeValue132.w;
vec4 nativeValue133=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue133.x;
uint nativeUavAddress134=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r6).xyzw;
vec4 nativeValue135=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue135.xyzw;
uint nativeUavAddress136=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r1).xyzw;
uint nativeUavAddress137=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r3).xyzw;
uint nativeUavAddress138=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress138<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress138]=(r4).xyzw;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue139.yzw;
uint nativeUavAddress140=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress140<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress140]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
