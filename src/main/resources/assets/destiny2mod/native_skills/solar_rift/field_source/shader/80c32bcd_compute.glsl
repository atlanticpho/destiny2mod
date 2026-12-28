#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[167];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[4];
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r3).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).wwww)+((r2).wwww);r5.w=nativeValue15.w;
vec4 nativeValue16=((r3).wwww)*((r5).wwww);r6.w=nativeValue16.w;
vec4 nativeValue17=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).zywz);r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).ywzy);r8.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r8).xyzx,-((r7).xyzx));r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).wzyw);r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r8).xyzx,(r7).xyzx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r7).xyzx);r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).yyyy)*((C_cb0[26]).xyzx);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb0[25]).xyxz,(r7).xxxx,(r8).xyxz);r7.xyw=nativeValue25.xyw;
vec4 nativeValue26=fma((C_cb0[27]).xyzx,(r7).zzzz,(r7).xywx);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r8.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r8).xyzx);r8.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r8).xyzx);r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r8).xyzx)+((C_cb0[28]).yzxy);r8.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r2).yzxy)+(-((r8).xyzx));r8.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.y=nativeValue32.y;
vec4 nativeValue33=sqrt((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.y=nativeValue34.y;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x41a00000u,0xc1a00000u,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r9.xy=nativeValue35.xy;
vec4 nativeValue36=vec4(dot((-((r8).xyzx)).xyz,(-((r8).xyzx)).xyz));r0.w=nativeValue36.w;
vec4 nativeValue37=inversesqrt((r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)*(-((r8).zxyz));r10.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r9).xxxx)*((r10).xxyz);r9.xzw=nativeValue39.xzw;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.w=nativeValue40.w;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).wwww)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue42.y;
vec4 nativeValue43=((r7).zxyz)*((r8).xyzx);r10.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r7).yzxy,(r8).yzxy,-((r10).xyzx));r10.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r0.w=nativeValue45.w;
vec4 nativeValue46=inversesqrt((r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*((r10).xyzx);r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r9).yyyy)*((r10).xyzx);r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot((-((r8).zxyz)).xyz,((r7).xyzx).xyz));r0.w=nativeValue49.w;
vec4 nativeValue50=((C_cb0[5]).wwww)*((C_cb0[22]).xxxx);r1.z=nativeValue50.z;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r2.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue52.w;
vec4 nativeValue53=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r2).wwww)))+(floatBitsToUint((r0).wwww)));r0.w=nativeValue53.w;
vec4 nativeValue54=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyw))));r0.yw=nativeValue54.yw;
vec4 nativeValue55=((r7).xyzx)*((r0).wwww);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r9).xzwx,(r0).yyyy,(r10).xyzx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r7).xyzx,(r1).zzzz,(r8).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r1).xywx)+((r7).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r2).yyyx))+((C_cb0[147]).yyyx);r0.yw=nativeValue59.yw;
vec4 nativeValue60=((r0).yyyw)*((C_cb0[147]).wwwz);r0.yw=nativeValue60.yw;
vec4 nativeValue61=textureLod(C_t1_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r9.xyz=nativeValue62.xyz;
vec4 nativeValue63=sourceMax((r9).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue63.y;
vec4 nativeValue64=((r8).xyzw)/((r0).yyyy);r8.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r9).yyyy)/((r0).yyyy);r0.y=nativeValue65.y;
vec4 nativeValue66=(-((r2).xyzx))+((r8).xyzx);r8.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue67.w;
vec4 nativeValue68=sqrt((r0).wwww);r0.w=nativeValue68.w;
vec4 nativeValue69=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue69.yw;
vec4 nativeValue70=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.z=nativeValue70.z;
vec4 nativeValue71=((r0).wwww)/((r1).zzzz);r1.z=nativeValue71.z;
vec4 nativeValue72=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue72.z;
vec4 nativeValue73=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue73.z;
vec4 nativeValue74=log2((r1).zzzz);r1.z=nativeValue74.z;
vec4 nativeValue75=((r0).yyyy)*((r1).zzzz);r0.y=nativeValue75.y;
vec4 nativeValue76=exp2((r0).yyyy);r0.y=nativeValue76.y;
vec4 nativeValue77=((r0).yyyy)*((r9).xxxx);r0.y=nativeValue77.y;
vec4 nativeValue78=((r8).xyzx)/((r0).wwww);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r0).yyyy)*((r8).xyzx);r8.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r8).xyzx,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=textureLod(C_t3_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r8).xyzx)*((C_cb0[22]).xxxx);r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r8).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r1).xywx);r1.xyz=nativeValue85.xyz;
vec4 nativeValue86=(-((r7).xyzx))+((r1).xyzx);r1.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r7).xyzx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=((C_cb0[164]).xxxx)*((C_cb0[165]).xyzx);r7.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r7).xyzx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue89.xyz;
vec4 nativeValue90=sourceSat((C_cb0[166]).xxxx);r0.y=nativeValue90.y;
vec4 nativeValue91=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue91.y;
vec4 nativeValue92=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r6).xyzx,(C_cb0[142]).xxxx,(r2).xyzx);r5.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r3).xxxx)*((C_cb0[166]).xxxx);r0.y=nativeValue94.y;
vec4 nativeValue95=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue95.y;
uint nativeUavAddress96=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r6).xyzw;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue97.yzw;
uint nativeUavAddress98=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r5).xyzw;
uint nativeUavAddress99=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r3).xyzw;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue100.yzw;
uint nativeUavAddress101=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress101<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress101]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
