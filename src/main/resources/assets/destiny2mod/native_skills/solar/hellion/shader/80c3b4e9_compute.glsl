#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[209];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler2D C_t1_s2;
uniform sampler2D C_t2_s2;
uniform sampler3D C_t3_s1;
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
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xywz;r1.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r3).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f2e337bu,0x402f7be1u,0x3feccccdu,0xbe19999au)),uintBitsToFloat(uvec4(0x00000000u,0xbfdef7c2u,0xc02ccccdu,0x3f800000u)));r5.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f5851ecu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue16.xyw;
vec4 nativeValue17=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=fract((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).xyxx)*((r6).xyxx);r5.xy=nativeValue21.xy;
vec4 nativeValue22=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue22.xy;
vec4 nativeValue23=((r5).yyyy)+((r5).xxxx);r1.z=nativeValue23.z;
vec4 nativeValue24=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r1).zzzz);r1.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r1).zzzz));r1.z=nativeValue25.z;
vec4 nativeValue26=fma((r1).zzzz,uintBitsToFloat(uvec4(0xbf8ccccdu,0xbf8ccccdu,0xbf8ccccdu,0xbf8ccccdu)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r1.z=nativeValue26.z;
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r5.x=nativeValue27.x;
vec4 nativeValue28=intBitsToFloat(sourceFtoi((r5).xxxx));r5.x=nativeValue28.x;
vec4 nativeValue29=sourceSat((r4).xxxx);r5.y=nativeValue29.y;
vec4 nativeValue30=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f5b6db9u,0x3fe00000u,0x40488887u,0x3ec2e3e7u)),uintBitsToFloat(uvec4(0x00000000u,0xbf400000u,0x00000000u,0x3f1e8e0du)));r6.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f570a3du,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue32.xyw;
vec4 nativeValue33=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=fract((r7).xyzx);r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r6).xyxx)*((r7).xyxx);r6.xy=nativeValue37.xy;
vec4 nativeValue38=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue38.xy;
vec4 nativeValue39=((r6).yyyy)+((r6).xxxx);r6.x=nativeValue39.x;
vec4 nativeValue40=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx);r6.x=nativeValue40.x;
vec4 nativeValue41=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r6).xxxx));r6.x=nativeValue41.x;
vec4 nativeValue42=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x00000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe800000u,0x00000000u,0x00000000u,0x00000000u)));r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r7).zzxx)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyx));r8.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma(-((r7).zxzz),-((C_cb9[int(floatBitsToInt(r5).x)+32]).yzxy),(r8).xyzx);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=-((r8).wwww);r9.w=nativeValue45.w;
vec4 nativeValue46=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue47.w;
vec4 nativeValue48=((r7).xyzw)+((r9).xyzw);r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r7).yzxy)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz);r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r7).xyzx)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xyzx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r5).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e666666u,0x3f800000u,0x00000000u))))*0xffffffffu);r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r8).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue55.xyw;
vec4 nativeValue56=((r8).ywwy)+((r8).xywx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue58.xyz;
vec4 nativeValue59=fract((r8).xyzx);r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r6).zwzz)*((r8).xyxx);r6.xy=nativeValue60.xy;
vec4 nativeValue61=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue61.xy;
vec4 nativeValue62=((r6).yyyy)+((r6).xxxx);r5.y=nativeValue62.y;
vec4 nativeValue63=fma((r8).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue63.y;
vec4 nativeValue64=fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy);r5.y=nativeValue64.y;
vec4 nativeValue65=sourceMin((r5).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue65.y;
vec4 nativeValue66=fma((r5).yyyy,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r5.y=nativeValue66.y;
vec4 nativeValue67=((r0).wwww)*((r0).wwww);r0.w=nativeValue67.w;
vec4 nativeValue68=fma((r5).zzzz,(r0).wwww,(r5).wwww);r0.w=nativeValue68.w;
vec4 nativeValue69=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue69.w;
vec4 nativeValue70=((r0).wwww)*((C_cb0[22]).xxxx);r0.w=nativeValue70.w;
vec4 nativeValue71=((r0).yyyy)+((r2).wwww);r6.w=nativeValue71.w;
vec4 nativeValue72=((r3).wwww)*((r6).wwww);r8.w=nativeValue72.w;
vec4 nativeValue73=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).zywz);r9.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r9).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz);r9.xyz=nativeValue74.xyz;
vec4 nativeValue75=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).ywzy);r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yzxy,(r10).xyzx,-((r9).xyzx));r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r5).x)+32]).wzyw);r10.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r10).xyzx,(r9).xyzx);r9.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).xxxx,(C_cb9[int(floatBitsToInt(r5).x)+32]).xxyz,(r9).xxyz);r5.xzw=nativeValue79.xzw;
vec4 nativeValue80=((r5).zzzz)*((C_cb0[26]).zxyz);r9.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb0[25]).zxyz,(r5).xxxx,(r9).xyzx);r9.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb0[27]).zzxy,(r5).wwww,(r9).xxyz);r5.xzw=nativeValue82.xzw;
vec4 nativeValue83=((r7).yyyy)*((C_cb0[26]).yzxy);r9.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb0[25]).yzyx,(r7).xxxx,(r9).xyxz);r7.xyw=nativeValue84.xyw;
vec4 nativeValue85=fma((C_cb0[27]).yzxy,(r7).zzzz,(r7).xywx);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r7).xyzx)+((C_cb0[28]).yzxy);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r2).yzxy)+(-((r7).xyzx));r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue88.y;
vec4 nativeValue89=sqrt((r0).yyyy);r0.y=nativeValue89.y;
vec4 nativeValue90=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.y=nativeValue90.y;
vec4 nativeValue91=((r0).wwww)*(uintBitsToFloat(uvec4(0x42700000u,0x42700000u,0x42700000u,0x42700000u)));r0.w=nativeValue91.w;
vec4 nativeValue92=vec4(dot((-((r7).xyzx)).xyz,(-((r7).xyzx)).xyz));r2.w=nativeValue92.w;
vec4 nativeValue93=inversesqrt((r2).wwww);r2.w=nativeValue93.w;
vec4 nativeValue94=((r2).wwww)*(-((r7).zxyz));r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.w=nativeValue96.w;
vec4 nativeValue97=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue97.y;
vec4 nativeValue98=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).wwww)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue98.y;
vec4 nativeValue99=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue99.y;
vec4 nativeValue100=((r5).xzwx)*((r7).xyzx);r10.xyz=nativeValue100.xyz;
vec4 nativeValue101=fma((r5).wwxz,(r7).yyzx,-((r10).xxyz));r5.xzw=nativeValue101.xzw;
vec4 nativeValue102=vec4(dot(((r5).xzwx).xyz,((r5).xzwx).xyz));r0.w=nativeValue102.w;
vec4 nativeValue103=inversesqrt((r0).wwww);r0.w=nativeValue103.w;
vec4 nativeValue104=((r0).wwww)*((r5).xxzw);r5.xzw=nativeValue104.xzw;
vec4 nativeValue105=((r5).yyyy)*((C_cb0[22]).xxxx);r0.w=nativeValue105.w;
vec4 nativeValue106=((r0).wwww)*((r5).xzwx);r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r9).xyzx,(r0).yyyy,(r5).xyzx);r5.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r1).xywx)+((r5).xyzx);r5.xyz=nativeValue108.xyz;
vec4 nativeValue109=(-((r2).yyyx))+((C_cb0[189]).yyyx);r0.yw=nativeValue109.yw;
vec4 nativeValue110=((r0).yyyw)*((C_cb0[189]).wwwz);r0.yw=nativeValue110.yw;
vec4 nativeValue111=textureLod(C_t1_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r9.xyz=nativeValue112.xyz;
vec4 nativeValue113=sourceMax((r9).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue113.y;
vec4 nativeValue114=((r7).xyzw)/((r0).yyyy);r7.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r9).yyyy)/((r0).yyyy);r0.y=nativeValue115.y;
vec4 nativeValue116=(-((r2).xyzx))+((r7).xyzx);r7.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue117.w;
vec4 nativeValue118=sqrt((r0).wwww);r0.w=nativeValue118.w;
vec4 nativeValue119=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue119.yw;
vec4 nativeValue120=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.w=nativeValue120.w;
vec4 nativeValue121=((r0).wwww)/((r2).wwww);r2.w=nativeValue121.w;
vec4 nativeValue122=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue122.w;
vec4 nativeValue123=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue123.w;
vec4 nativeValue124=log2((r2).wwww);r2.w=nativeValue124.w;
vec4 nativeValue125=((r0).yyyy)*((r2).wwww);r0.y=nativeValue125.y;
vec4 nativeValue126=exp2((r0).yyyy);r0.y=nativeValue126.y;
vec4 nativeValue127=((r0).yyyy)*((r9).xxxx);r0.y=nativeValue127.y;
vec4 nativeValue128=((r7).xyzx)/((r0).wwww);r7.xyz=nativeValue128.xyz;
vec4 nativeValue129=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r7).xyzx,(C_cb0[22]).xxxx,(r5).xyzx);r5.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r2).xyzx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue131.xyz;
vec4 nativeValue132=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r7).xyxz,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x00000000u,0x41a00000u)),(r1).xyxw);r1.xyw=nativeValue135.xyw;
vec4 nativeValue136=(-((r5).xyxz))+((r1).xyxw);r1.xyw=nativeValue136.xyw;
vec4 nativeValue137=fma((r1).xyxw,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x00000000u,0x3f400000u)),(r5).xyxz);r1.xyw=nativeValue137.xyw;
vec4 nativeValue138=((r1).zzzz)*((C_cb0[207]).xyzx);r5.xyz=nativeValue138.xyz;
vec4 nativeValue139=fma((r5).xyzx,(C_cb0[206]).xxxx,(r1).xywx);r1.xyz=nativeValue139.xyz;
vec4 nativeValue140=sourceSat(((C_cb0[208]).xxxx)+((C_cb0[208]).xxxx));r0.y=nativeValue140.y;
vec4 nativeValue141=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue141.y;
vec4 nativeValue142=((r0).yyyy)*((r1).xyzx);r8.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r8).xyzx,(C_cb0[184]).xxxx,(r2).xyzx);r6.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r3).xxxx)*((C_cb0[208]).xxxx);r0.y=nativeValue144.y;
vec4 nativeValue145=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue145.y;
uint nativeUavAddress146=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress146<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress146]=(r8).xyzw;
vec4 nativeValue147=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue147.yzw;
uint nativeUavAddress148=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress148<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress148]=(r6).xyzw;
uint nativeUavAddress149=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress149<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress149]=(r3).xyzw;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue150.w;
uint nativeUavAddress151=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress151<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress151]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
