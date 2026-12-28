#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[171];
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue14.w;
vec4 nativeValue15=((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz));r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy),(C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz,-((r5).xyzx));r5.xyz=nativeValue16.xyz;
vec4 nativeValue17=vec4(dot((-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz,((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz));r5.w=nativeValue17.w;
vec4 nativeValue18=-((r5).wwww);r6.w=nativeValue18.w;
vec4 nativeValue19=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r5).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)))*((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw);r5.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r5).zxyy)*(uintBitsToFloat(uvec4(0x3f3504f3u,0x00000000u,0x00000000u,0x3f3504f3u)));r6.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=fma(-((r5).yzxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f3504f3u,0x00000000u)),(r6).xyzx);r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=-((r6).wwww);r7.w=nativeValue24.w;
vec4 nativeValue25=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3f3504f4u,0x3f3504f4u,0x3f3504f4u,0x00000000u)),(r6).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x00000000u,0x3f3504f4u)),(r7).xyzw);r5.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r5).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx).xyz,((r5).xyzx).xyz));r6.w=nativeValue29.w;
vec4 nativeValue30=-((r6).wwww);r7.w=nativeValue30.w;
vec4 nativeValue31=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r5).xyzx,(r6).xyzx);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r5).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzw,(r7).xyzw);r5.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=sourceSat((r2).wwww);r6.x=nativeValue33.x;
vec4 nativeValue34=(-((r6).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue34.x;
vec4 nativeValue35=fma((r6).xxxx,uintBitsToFloat(uvec4(0xbd4ccccdu,0x00000000u,0xbecccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e99999au,0x00000000u)));r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r7).xyzx));r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((r6).xzxx).xy,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xzxx)).xy));r6.w=nativeValue38.w;
vec4 nativeValue39=-((r6).wwww);r7.w=nativeValue39.w;
vec4 nativeValue40=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue41.w;
vec4 nativeValue42=((r6).xyzw)+((r7).xyzw);r6.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r6).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r7.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r6).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r6).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r0).yyyy)+((r1).wwww);r7.w=nativeValue48.w;
vec4 nativeValue49=((r5).wzyw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r5).zxyz)*((r8).yzxy);r9.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r5).yzxy,(r8).zxyz,-((r9).xyzx));r9.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r5).wwww,(r8).xyzx,(r9).xyzx);r8.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r5).xxxx,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r5).yyyy)*((C_cb0[26]).xyzx);r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb0[25]).xyxz,(r5).xxxx,(r8).xyxz);r5.xyw=nativeValue55.xyw;
vec4 nativeValue56=fma((C_cb0[27]).xyzx,(r5).zzzz,(r5).xywx);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r6).yyyy)*((C_cb0[26]).yzxy);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((C_cb0[25]).yzyx,(r6).xxxx,(r8).xyxz);r6.xyw=nativeValue58.xyw;
vec4 nativeValue59=fma((C_cb0[27]).yzxy,(r6).zzzz,(r6).xywx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r6).xyzx)+((C_cb0[28]).yzxy);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r3).yzxy)+(-((r6).xyzx));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.y=nativeValue62.y;
vec4 nativeValue63=sqrt((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0xbc23d70au)));r0.y=nativeValue64.y;
vec4 nativeValue65=((C_cb0[3]).zzzz)*((C_cb0[22]).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=vec4(dot((-((r6).xyzx)).xyz,(-((r6).xyzx)).xyz));r1.w=nativeValue66.w;
vec4 nativeValue67=inversesqrt((r1).wwww);r1.w=nativeValue67.w;
vec4 nativeValue68=((r1).wwww)*(-((r6).zxyz));r8.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r0).wwww)*((r8).xyzx);r8.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.w=nativeValue70.w;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue71.y;
vec4 nativeValue72=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).wwww)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue72.y;
vec4 nativeValue73=((r5).zxyz)*((r6).xyzx);r9.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r5).yzxy,(r6).yzxy,-((r9).xyzx));r9.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue75.w;
vec4 nativeValue76=inversesqrt((r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue77.xyz;
vec4 nativeValue78=(uintBitsToFloat(uvec4(0x3dcccccdu,0x3e800000u,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r10.xy=nativeValue78.xy;
vec4 nativeValue79=((r9).xyzx)*((r10).xxxx);r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot((-((r6).zxyz)).xyz,((r5).xyzx).xyz));r0.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r1.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).wwww)))+(floatBitsToUint((r0).wwww)));r0.w=nativeValue83.w;
vec4 nativeValue84=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyw))));r0.yw=nativeValue84.yw;
vec4 nativeValue85=((r5).xyzx)*((r0).wwww);r5.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r8).xyzx,(r0).yyyy,(r9).xyzx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r5).xyzx,(r10).yyyy,(r6).xyzx);r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r1).xyzx)+((r5).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r3).xyzx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue89.xyz;
vec4 nativeValue90=textureLod(C_t1_s1,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r5).xyzx)*((C_cb0[22]).xxxx);r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=sourceSat((uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)))*((C_cb0[170]).xxxx));r0.y=nativeValue94.y;
vec4 nativeValue95=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue95.y;
vec4 nativeValue96=((r0).yyyy)*((r1).xyzx);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r7).xyzx,(C_cb0[149]).xxxx,(r3).xyzx);r3.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r3).wwww)*((C_cb0[170]).xxxx);r0.y=nativeValue98.y;
vec4 nativeValue99=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue99.x;
uint nativeUavAddress100=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r7).xyzw;
vec4 nativeValue101=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue101.yzw;
uint nativeUavAddress102=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r3).xyzw;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue103.z;
uint nativeUavAddress104=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r4).xyzw;
uint nativeUavAddress105=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress105<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress105]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
