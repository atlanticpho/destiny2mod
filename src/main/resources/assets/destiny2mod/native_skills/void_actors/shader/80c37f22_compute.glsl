#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[204];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue14.yw;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r1.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r1.z=nativeValue16.z;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r1).zzzz));r1.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r1).zzzz)));r0.w=nativeValue18.w;
vec4 nativeValue19=fma((r2).wwww,uintBitsToFloat(uvec4(0x41028f5cu,0x40028f5cu,0x3f8f044au,0x3f1ed77fu)),uintBitsToFloat(uvec4(0x3f6b851fu,0x3ea8f5c3u,0x3e851eb8u,0x3f0a3d71u)));r5.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=fma((r2).wwww,uintBitsToFloat(uvec4(0x406a3d71u,0x40c5c28fu,0x3f47ae14u,0x3fdeb852u)),uintBitsToFloat(uvec4(0x3df5c28fu,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r6.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=roundEven((r5).xyzw);r7.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r5).xyzw)+(-((r7).xyzw));r5.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=fma(abs((r5).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r7.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r5).xyzw)*((r7).xyzw);r5.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=roundEven((r6).xyzw);r7.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r6).xyzw)+(-((r7).xyzw));r6.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=fma(abs((r6).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r7.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r6).xyzw)*((r7).xyzw);r6.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r6).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3e8f5c29u,0x3e8f5c29u)));r6.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=vec4(dot(((r5).xyzw).xyzw,((r6).xyzw).xyzw));r1.z=nativeValue30.z;
vec4 nativeValue31=sourceSat(((r1).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.z=nativeValue31.z;
vec4 nativeValue32=fma((r1).zzzz,uintBitsToFloat(uvec4(0x41a80000u,0x41a80000u,0x41a80000u,0x41a80000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue32.z;
vec4 nativeValue33=sourceSat((C_cb0[4]).xxxx);r5.x=nativeValue33.x;
vec4 nativeValue34=((r5).xxxx)*(uintBitsToFloat(uvec4(0x405cb08eu,0x405cb08eu,0x405cb08eu,0x405cb08eu)));r5.y=nativeValue34.y;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e947ae1u,0x3f800000u))))*0xffffffffu);r5.xzw=nativeValue35.xzw;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r5).xzxw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue36.xyw;
vec4 nativeValue37=((r6).yyww)+((r6).xxyw);r5.xzw=nativeValue37.xzw;
vec4 nativeValue38=((r5).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r5.xzw=nativeValue38.xzw;
vec4 nativeValue39=((r5).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.xzw=nativeValue39.xzw;
vec4 nativeValue40=fract((r5).xxzw);r5.xzw=nativeValue40.xzw;
vec4 nativeValue41=((r5).yyyy)*((r5).xxxx);r5.x=nativeValue41.x;
vec4 nativeValue42=((r5).xzxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue42.xy;
vec4 nativeValue43=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue43.x;
vec4 nativeValue44=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx);r5.x=nativeValue44.x;
vec4 nativeValue45=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).xxxx);r5.x=nativeValue45.x;
vec4 nativeValue46=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue46.x;
vec4 nativeValue47=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc0800000u,0xc0800000u,0xc0800000u,0xc0800000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r5.x=nativeValue47.x;
vec4 nativeValue48=((r1).zzzz)*((r5).xxxx);r1.z=nativeValue48.z;
vec4 nativeValue49=fma((C_cb0[22]).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),(r2).wwww);r5.w=nativeValue49.w;
vec4 nativeValue50=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r6).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r6).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r6).xyzx)+((C_cb0[28]).xyzx);r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=(-((r2).xyzx))+((r6).xyzx);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.y=nativeValue55.y;
vec4 nativeValue56=sqrt((r0).yyyy);r2.w=nativeValue56.w;
vec4 nativeValue57=((r2).wwww)+(uintBitsToFloat(uvec4(0xc0f9999au,0xc0f9999au,0xc0f9999au,0xc0f9999au)));r2.w=nativeValue57.w;
vec4 nativeValue58=((r1).zzzz)*((C_cb0[22]).xxxx);r1.z=nativeValue58.z;
vec4 nativeValue59=inversesqrt((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r2).wwww))*0xffffffffu);r0.y=nativeValue61.y;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.w=nativeValue62.w;
vec4 nativeValue63=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r2).wwww)));r0.y=nativeValue63.y;
vec4 nativeValue64=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r6).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r2).xyzx)/((C_cb0[9]).zzzz);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r6).xyzx)*((C_cb0[9]).wwww);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r6).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3d088889u,0x3d088889u,0x3d088889u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r6).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue76.xyz;
vec4 nativeValue77=(-((r2).yxyy))+((C_cb0[188]).yxyy);r6.xy=nativeValue77.xy;
vec4 nativeValue78=((r6).xyxx)*((C_cb0[188]).wzww);r6.xy=nativeValue78.xy;
vec4 nativeValue79=textureLod(C_t2_s2,((r6).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=textureLod(C_t3_s2,((r6).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=sourceMax((r6).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue81.y;
vec4 nativeValue82=((r7).xyzw)/((r0).yyyy);r7.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r6).yyyy)/((r0).yyyy);r0.y=nativeValue83.y;
vec4 nativeValue84=(-((r2).xxyz))+((r7).xxyz);r6.yzw=nativeValue84.yzw;
vec4 nativeValue85=vec4(dot(((r6).yzwy).xyz,((r6).yzwy).xyz));r1.w=nativeValue85.w;
vec4 nativeValue86=sqrt((r1).wwww);r1.w=nativeValue86.w;
vec4 nativeValue87=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue87.w;
vec4 nativeValue88=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.w=nativeValue88.w;
vec4 nativeValue89=((r1).wwww)/((r2).wwww);r2.w=nativeValue89.w;
vec4 nativeValue90=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue90.w;
vec4 nativeValue91=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue91.w;
vec4 nativeValue92=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue92.y;
vec4 nativeValue93=log2((r2).wwww);r2.w=nativeValue93.w;
vec4 nativeValue94=((r0).yyyy)*((r2).wwww);r0.y=nativeValue94.y;
vec4 nativeValue95=exp2((r0).yyyy);r0.y=nativeValue95.y;
vec4 nativeValue96=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue96.y;
vec4 nativeValue97=((r6).yzwy)/((r1).wwww);r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue100.xyz;
vec4 nativeValue101=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[203]).xxxx));r0.y=nativeValue101.y;
vec4 nativeValue102=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue102.y;
vec4 nativeValue103=((r0).yyyy)*((r1).xyzx);r1.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r1).xyzx,(C_cb0[183]).xxxx,(r2).xyzx);r5.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r3).xxxx)*((C_cb0[203]).xxxx);r0.y=nativeValue105.y;
vec4 nativeValue106=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue106.y;
vec4 nativeValue107=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r2.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.y=nativeValue109.y;
vec4 nativeValue110=-((r0).yyyy);r2.w=nativeValue110.w;
vec4 nativeValue111=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r6.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue112.w;
vec4 nativeValue113=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r6.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r2.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue120.y;
vec4 nativeValue121=sqrt((r0).yyyy);r1.w=nativeValue121.w;
uint nativeUavAddress122=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r1).xyzw;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue123.yzw;
uint nativeUavAddress124=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r5).xyzw;
uint nativeUavAddress125=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress125<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress125]=(r3).xyzw;
uint nativeUavAddress126=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress126<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress126]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
