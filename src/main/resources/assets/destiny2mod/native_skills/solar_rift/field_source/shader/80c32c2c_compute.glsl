#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[166];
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
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).yyyy);r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ded9cf1u,0x408c59d3u,0x3eef7be1u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc024e072u,0x3f08420fu,0x00000000u)));r5.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f1a7408u,0x3f4b17dfu,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r6).yzwy)+((r6).xyzx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).xyzx)*((r6).xyzx);r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue22.xy;
vec4 nativeValue23=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r0).wwww,uintBitsToFloat(uvec4(0xbee66666u,0xbee66666u,0xbee66666u,0xbee66666u)),uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu)));r0.w=nativeValue26.w;
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r5.x=nativeValue27.x;
vec4 nativeValue28=intBitsToFloat(sourceFtoi((r5).xxxx));r5.x=nativeValue28.x;
vec4 nativeValue29=sourceSat((r4).wwww);r5.y=nativeValue29.y;
vec4 nativeValue30=((r5).yyyy)*(uintBitsToFloat(uvec4(0x40490fdau,0x40490fdau,0x40490fdau,0x40490fdau)));r5.y=nativeValue30.y;
vec4 nativeAngle31=(r5).yyyy;
vec4 nativeValue31=sin(nativeAngle31);r6.x=nativeValue31.x;
vec4 nativeValue32=cos(nativeAngle31);r7.x=nativeValue32.x;
vec4 nativeValue33=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue33.xyz;
vec4 nativeValue34=((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy));r5.yzw=nativeValue34.yzw;
vec4 nativeValue35=fma(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx),(C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy,-((r5).yyzw));r5.yzw=nativeValue35.yzw;
vec4 nativeValue36=vec4(dot((-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx).xyz));r7.y=nativeValue36.y;
vec4 nativeValue37=-((r7).yyyy);r8.w=nativeValue37.w;
vec4 nativeValue38=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx,(r5).yzwy);r8.xyz=nativeValue38.xyz;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzw);r9.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r9).xyzw,(r8).xyzw);r8.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r6).zzxx)*((r8).zxyx);r9.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma(-((r6).zzxz),(r8).yyzx,(r9).xxyz);r5.yzw=nativeValue42.yzw;
vec4 nativeValue43=-((r9).wwww);r9.w=nativeValue43.w;
vec4 nativeValue44=fma((r7).xxxx,(r8).xyzx,(r5).yzwy);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=(r7).xxxx;r6.w=nativeValue45.w;
vec4 nativeValue46=fma((r8).wwww,(r6).xyzw,(r9).xyzw);r6.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r6).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r5.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r6).zzxy,-((r5).yyzw));r5.yzw=nativeValue48.yzw;
vec4 nativeValue49=vec4(dot(((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx).xyz,((r6).xyzx).xyz));r7.x=nativeValue49.x;
vec4 nativeValue50=-((r7).xxxx);r7.w=nativeValue50.w;
vec4 nativeValue51=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r6).xyzx,(r5).yzwy);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xyzw,(r7).xyzw);r6.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r6).yyzx)*(uintBitsToFloat(uvec4(0x00000000u,0xc0a00000u,0xbf800000u,0x80000000u)));r5.yzw=nativeValue53.yzw;
vec4 nativeValue54=fma((r6).zxyz,uintBitsToFloat(uvec4(0x80000000u,0xc0a00000u,0xbf800000u,0x00000000u)),-((r5).yzwy));r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x40a00000u,0x00000000u,0x00000000u))).xy,(-((r6).xzxx)).xy));r5.y=nativeValue55.y;
vec4 nativeValue56=-((r5).yyyy);r7.w=nativeValue56.w;
vec4 nativeValue57=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x40a00000u,0x00000000u)),(r7).xyzw);r7.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r6).zzxy)*((r7).yyzx);r5.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((r6).yyzx,(r7).zzxy,-((r5).yyzw));r5.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r6).wwww,(r7).xxyz,(r5).yyzw);r5.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r7).wwww,(r6).xxyz,(r5).yyzw);r5.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r5).yyzw)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xxyz);r5.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).yyyy)+((r1).wwww);r6.w=nativeValue63.w;
vec4 nativeValue64=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+0]).yyyy);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r5).x)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r5).x)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).xyzx)+((C_cb0[28]).xyzx);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=(-((r3).xyzx))+((r7).xyzx);r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue69.y;
vec4 nativeValue70=sqrt((r0).yyyy);r1.w=nativeValue70.w;
vec4 nativeValue71=((r1).wwww)+(-((C_cb0[8]).xxxx));r1.w=nativeValue71.w;
vec4 nativeValue72=inversesqrt(abs((r1).wwww));r5.x=nativeValue72.x;
vec4 nativeValue73=((r5).xxxx)*((C_cb0[7]).wwww);r5.x=nativeValue73.x;
vec4 nativeValue74=((r5).xxxx)*((C_cb0[22]).xxxx);r5.x=nativeValue74.x;
vec4 nativeValue75=inversesqrt((r0).yyyy);r0.y=nativeValue75.y;
vec4 nativeValue76=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).wwww))*0xffffffffu);r0.y=nativeValue77.y;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue78.w;
vec4 nativeValue79=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r1).wwww)));r0.y=nativeValue79.y;
vec4 nativeValue80=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue80.y;
vec4 nativeValue81=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r7).xyzx,(r5).xxxx,(r1).xyzx);r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r8).xyzx)*((C_cb0[7]).zzzz);r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=(uintBitsToFloat(uvec4(0xbf949a79u,0x40a00000u,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r10.xy=nativeValue87.xy;
vec4 nativeValue88=exp2((r10).xxxx);r0.y=nativeValue88.y;
vec4 nativeValue89=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue89.y;
vec4 nativeValue90=fma(-((r8).xyzx),(C_cb0[7]).zzzz,(r7).xyzx);r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r0).yyyy,(r7).xyzx,(r9).xyzx);r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r5).zzzz)*((C_cb0[26]).xyzx);r8.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb0[25]).xyzx,(r5).yyyy,(r8).xyzx);r5.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((C_cb0[27]).xyzx,(r5).wwww,(r5).xyzx);r5.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r5).xyzx)+((C_cb0[28]).xyzx);r5.xyz=nativeValue95.xyz;
vec4 nativeValue96=(-((r3).xyzx))+((r5).xyzx);r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue97.y;
vec4 nativeValue98=inversesqrt((r0).yyyy);r0.y=nativeValue98.y;
vec4 nativeValue99=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r5).xyzx,(r10).yyyy,(r1).xyzx);r1.xyz=nativeValue100.xyz;
vec4 nativeValue101=(-((r3).yxyy))+((C_cb0[155]).yxyy);r5.xy=nativeValue101.xy;
vec4 nativeValue102=((r5).xyxx)*((C_cb0[155]).wzww);r5.xy=nativeValue102.xy;
vec4 nativeValue103=textureLod(C_t2_s2,((r5).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=textureLod(C_t3_s2,((r5).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r5.xyz=nativeValue104.xyz;
vec4 nativeValue105=sourceMax((r5).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue105.y;
vec4 nativeValue106=((r8).xyzw)/((r0).yyyy);r8.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r5).yyyy)/((r0).yyyy);r0.y=nativeValue107.y;
vec4 nativeValue108=(-((r3).xxyz))+((r8).xxyz);r5.yzw=nativeValue108.yzw;
vec4 nativeValue109=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r1.w=nativeValue109.w;
vec4 nativeValue110=sqrt((r1).wwww);r1.w=nativeValue110.w;
vec4 nativeValue111=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue111.w;
vec4 nativeValue112=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r7.w=nativeValue112.w;
vec4 nativeValue113=((r1).wwww)/((r7).wwww);r7.w=nativeValue113.w;
vec4 nativeValue114=sourceMin((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue114.w;
vec4 nativeValue115=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue115.w;
vec4 nativeValue116=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue116.y;
vec4 nativeValue117=log2((r7).wwww);r7.w=nativeValue117.w;
vec4 nativeValue118=((r0).yyyy)*((r7).wwww);r0.y=nativeValue118.y;
vec4 nativeValue119=exp2((r0).yyyy);r0.y=nativeValue119.y;
vec4 nativeValue120=((r0).yyyy)*((r5).xxxx);r0.y=nativeValue120.y;
vec4 nativeValue121=((r5).yzwy)/((r1).wwww);r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue123.xyz;
vec4 nativeValue124=(-((r7).xyzx))+((r1).xyzx);r1.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x00000000u)),(r7).xyzx);r1.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r0).wwww)*((C_cb0[164]).xyzx);r5.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r5).xyzx,(C_cb0[163]).xxxx,(r1).xyzx);r1.xyz=nativeValue127.xyz;
vec4 nativeValue128=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[165]).xxxx));r0.y=nativeValue128.y;
vec4 nativeValue129=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue129.y;
vec4 nativeValue130=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r6).xyzx,(C_cb0[135]).xxxx,(r3).xyzx);r3.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r3).wwww)*((C_cb0[165]).xxxx);r0.y=nativeValue132.y;
vec4 nativeValue133=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue133.x;
uint nativeUavAddress134=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r6).xyzw;
vec4 nativeValue135=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue135.yzw;
uint nativeUavAddress136=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress136<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress136]=(r3).xyzw;
uint nativeUavAddress137=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r4).xyzw;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue138.w;
uint nativeUavAddress139=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress139<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress139]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
