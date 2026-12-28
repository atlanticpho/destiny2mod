#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[160];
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r4).zzzz);r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).wwww)+((r1).wwww);r5.w=nativeValue15.w;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).zywz);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).ywzy);r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r7).xyzx,-((r6).xyzx));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).wzyw);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r6).xyzx);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r6).yyyy)*((C_cb0[26]).xyzx);r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb0[25]).xyxz,(r6).xxxx,(r7).xyxz);r6.xyw=nativeValue24.xyw;
vec4 nativeValue25=fma((C_cb0[27]).xyzx,(r6).zzzz,(r6).xywx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r7).xyzx)+((C_cb0[28]).yzxy);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r3).yzxy)+(-((r7).xyzx));r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue31.y;
vec4 nativeValue32=sqrt((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.y=nativeValue33.y;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x41a00000u,0xc1a00000u,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r8.xy=nativeValue34.xy;
vec4 nativeValue35=vec4(dot((-((r7).xyzx)).xyz,(-((r7).xyzx)).xyz));r0.w=nativeValue35.w;
vec4 nativeValue36=inversesqrt((r0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)*(-((r7).zxyz));r9.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r8).xxxx)*((r9).xxyz);r8.xzw=nativeValue38.xzw;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.w=nativeValue39.w;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue40.y;
vec4 nativeValue41=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).wwww)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue41.y;
vec4 nativeValue42=((r6).zxyz)*((r7).xyzx);r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r6).yzxy,(r7).yzxy,-((r9).xyzx));r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue44.w;
vec4 nativeValue45=inversesqrt((r0).wwww);r0.w=nativeValue45.w;
vec4 nativeValue46=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r8).yyyy)*((r9).xyzx);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot((-((r7).zxyz)).xyz,((r6).xyzx).xyz));r0.w=nativeValue48.w;
vec4 nativeValue49=((C_cb0[7]).zzzz)*((C_cb0[22]).xxxx);r1.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r6.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r6).wwww)))+(floatBitsToUint((r0).wwww)));r0.w=nativeValue52.w;
vec4 nativeValue53=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyw))));r0.yw=nativeValue53.yw;
vec4 nativeValue54=((r6).xyzx)*((r0).wwww);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r8).xzwx,(r0).yyyy,(r9).xyzx);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r6).xyzx,(r1).wwww,(r7).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r1).xyzx)+((r6).xyzx);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=(-((r3).yyyx))+((C_cb0[140]).yyyx);r0.yw=nativeValue58.yw;
vec4 nativeValue59=((r0).yyyw)*((C_cb0[140]).wwwz);r0.yw=nativeValue59.yw;
vec4 nativeValue60=textureLod(C_t1_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=sourceMax((r8).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue62.y;
vec4 nativeValue63=((r7).xyzw)/((r0).yyyy);r7.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r8).yyyy)/((r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=(-((r3).xyzx))+((r7).xyzx);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue66.w;
vec4 nativeValue67=sqrt((r0).wwww);r0.w=nativeValue67.w;
vec4 nativeValue68=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue68.yw;
vec4 nativeValue69=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue69.w;
vec4 nativeValue70=((r0).wwww)/((r1).wwww);r1.w=nativeValue70.w;
vec4 nativeValue71=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue71.w;
vec4 nativeValue72=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue72.w;
vec4 nativeValue73=log2((r1).wwww);r1.w=nativeValue73.w;
vec4 nativeValue74=((r0).yyyy)*((r1).wwww);r0.y=nativeValue74.y;
vec4 nativeValue75=exp2((r0).yyyy);r0.y=nativeValue75.y;
vec4 nativeValue76=((r0).yyyy)*((r8).xxxx);r0.y=nativeValue76.y;
vec4 nativeValue77=((r7).xyzx)/((r0).wwww);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r7).xyzx,(C_cb0[22]).xxxx,(r6).xyzx);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r7).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue84.xyz;
vec4 nativeValue85=(-((r6).xyzx))+((r1).xyzx);r1.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r6).xyzx);r1.xyz=nativeValue86.xyz;
vec4 nativeValue87=((C_cb0[157]).xxxx)*((C_cb0[158]).xyzx);r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r6).xyzx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=sourceSat((C_cb0[159]).xxxx);r0.y=nativeValue89.y;
vec4 nativeValue90=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue90.y;
vec4 nativeValue91=((r0).yyyy)*((r1).xyzx);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r5).xyzx,(C_cb0[135]).xxxx,(r3).xyzx);r3.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r3).wwww)*((C_cb0[159]).xxxx);r0.y=nativeValue93.y;
vec4 nativeValue94=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue94.x;
uint nativeUavAddress95=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r5).xyzw;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue96.yzw;
uint nativeUavAddress97=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r3).xyzw;
uint nativeUavAddress98=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r4).xyzw;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue99.yzw;
uint nativeUavAddress100=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
