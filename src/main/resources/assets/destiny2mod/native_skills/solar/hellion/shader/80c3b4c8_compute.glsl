#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[158];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r4).zzzz);r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat((r4).wwww);r5.x=nativeValue15.x;
vec4 nativeValue16=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ff37375u,0x3f090cf6u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3eede615u,0x00000000u)));r5.yz=nativeValue16.yz;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3eae147bu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue18.xyw;
vec4 nativeValue19=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=fract((r6).xyzx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r5).yzyy)*((r6).xyxx);r5.xy=nativeValue23.xy;
vec4 nativeValue24=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue24.xy;
vec4 nativeValue25=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue25.x;
vec4 nativeValue26=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx);r5.x=nativeValue26.x;
vec4 nativeValue27=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).xxxx);r5.x=nativeValue27.x;
vec4 nativeValue28=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue28.x;
vec4 nativeValue29=fma((r5).xxxx,uintBitsToFloat(uvec4(0xbf266666u,0xbf266666u,0xbf266666u,0xbf266666u)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r5.x=nativeValue29.x;
vec4 nativeValue30=sourceSat((r2).yyyy);r5.y=nativeValue30.y;
vec4 nativeValue31=fma((r5).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue31.y;
vec4 nativeValue32=((r0).wwww)+((r1).wwww);r6.w=nativeValue32.w;
vec4 nativeValue33=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).zywz);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).ywzy);r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r8).xyzx,-((r7).xyzx));r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).wzyw);r8.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r7).xyzx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r7).yyyy)*((C_cb0[26]).zxyz);r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((C_cb0[25]).zxzy,(r7).xxxx,(r8).xyxz);r7.xyw=nativeValue41.xyw;
vec4 nativeValue42=fma((C_cb0[27]).zxyz,(r7).zzzz,(r7).xywx);r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r8).xyzx);r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r8).xyzx);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r8).xyzx)+((C_cb0[28]).yzxy);r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r3).yzxy)+(-((r8).xyzx));r8.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.y=nativeValue48.y;
vec4 nativeValue49=sqrt((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0xbc23d70au)));r0.y=nativeValue50.y;
vec4 nativeValue51=((r5).yyyy)*((C_cb0[22]).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=vec4(dot((-((r8).xyzx)).xyz,(-((r8).xyzx)).xyz));r1.w=nativeValue52.w;
vec4 nativeValue53=inversesqrt((r1).wwww);r1.w=nativeValue53.w;
vec4 nativeValue54=((r1).wwww)*(-((r8).zzxy));r5.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).wwww)*((r5).yyzw);r5.yzw=nativeValue55.yzw;
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.w=nativeValue56.w;
vec4 nativeValue57=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue57.y;
vec4 nativeValue58=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).wwww)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue58.y;
vec4 nativeValue59=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue59.y;
vec4 nativeValue60=((r7).xyzx)*((r8).xyzx);r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r7).zxyz,(r8).yzxy,-((r9).xyzx));r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue62.w;
vec4 nativeValue63=inversesqrt((r0).wwww);r0.w=nativeValue63.w;
vec4 nativeValue64=((r0).wwww)*((r7).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[22]).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=((r0).wwww)*((r7).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r5).yyzw,(r0).yyyy,(r7).xxyz);r5.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r1).xxyz)+((r5).yyzw);r5.yzw=nativeValue68.yzw;
vec4 nativeValue69=(-((r3).yyyx))+((C_cb0[138]).yyyx);r0.yw=nativeValue69.yw;
vec4 nativeValue70=((r0).yyyw)*((C_cb0[138]).wwwz);r0.yw=nativeValue70.yw;
vec4 nativeValue71=textureLod(C_t1_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r8.xyz=nativeValue72.xyz;
vec4 nativeValue73=sourceMax((r8).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue73.y;
vec4 nativeValue74=((r7).xyzw)/((r0).yyyy);r7.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r8).yyyy)/((r0).yyyy);r0.y=nativeValue75.y;
vec4 nativeValue76=(-((r3).xyzx))+((r7).xyzx);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue77.w;
vec4 nativeValue78=sqrt((r0).wwww);r0.w=nativeValue78.w;
vec4 nativeValue79=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue79.yw;
vec4 nativeValue80=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue80.w;
vec4 nativeValue81=((r0).wwww)/((r1).wwww);r1.w=nativeValue81.w;
vec4 nativeValue82=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue82.w;
vec4 nativeValue83=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue83.w;
vec4 nativeValue84=log2((r1).wwww);r1.w=nativeValue84.w;
vec4 nativeValue85=((r0).yyyy)*((r1).wwww);r0.y=nativeValue85.y;
vec4 nativeValue86=exp2((r0).yyyy);r0.y=nativeValue86.y;
vec4 nativeValue87=((r0).yyyy)*((r8).xxxx);r0.y=nativeValue87.y;
vec4 nativeValue88=((r7).xyzx)/((r0).wwww);r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r7).xxyz,(C_cb0[22]).xxxx,(r5).yyzw);r5.yzw=nativeValue90.yzw;
vec4 nativeValue91=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r7).xyzx,uintBitsToFloat(uvec4(0x420c0000u,0x420c0000u,0x420c0000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=(-((r5).yzwy))+((r1).xyzx);r1.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).yzwy);r1.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r5).xxxx)*((C_cb0[156]).xyzx);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r5).xyzx,(C_cb0[155]).xxxx,(r1).xyzx);r1.xyz=nativeValue99.xyz;
vec4 nativeValue100=sourceSat((C_cb0[157]).xxxx);r0.y=nativeValue100.y;
vec4 nativeValue101=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue101.y;
vec4 nativeValue102=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r6).xyzx,(C_cb0[135]).xxxx,(r3).xyzx);r3.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r3).wwww)*((C_cb0[157]).xxxx);r0.y=nativeValue104.y;
vec4 nativeValue105=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue105.x;
uint nativeUavAddress106=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r6).xyzw;
vec4 nativeValue107=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue107.yzw;
uint nativeUavAddress108=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r3).xyzw;
uint nativeUavAddress109=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r4).xyzw;
vec4 nativeValue110=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue110.zw;
uint nativeUavAddress111=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
