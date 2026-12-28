#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[171];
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue11.y;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r3).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)+((r1).wwww);r4.w=nativeValue13.w;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).zywz);r5.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).ywzy);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r6).xyzx,-((r5).xyzx));r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).wzyw);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r6).xyzx,(r5).xyzx);r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r5).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).yyyy)*((C_cb0[26]).xyzx);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb0[25]).xyxz,(r5).xxxx,(r6).xyxz);r5.xyw=nativeValue22.xyw;
vec4 nativeValue23=fma((C_cb0[27]).xyzx,(r5).zzzz,(r5).xywx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r6).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb0[27]).yyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r6).xxyz);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r0).yyzw)+((C_cb0[28]).yyzx);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=(-((r0).yyzw))+((r2).yyzx);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.w=nativeValue29.w;
vec4 nativeValue30=sqrt((r1).wwww);r1.w=nativeValue30.w;
vec4 nativeValue31=((r1).wwww)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r1.w=nativeValue31.w;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x42c80000u,0xc2c80000u,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r6.xy=nativeValue32.xy;
vec4 nativeValue33=vec4(dot((-((r0).yzwy)).xyz,(-((r0).yzwy)).xyz));r5.w=nativeValue33.w;
vec4 nativeValue34=inversesqrt((r5).wwww);r5.w=nativeValue34.w;
vec4 nativeValue35=(-((r0).wyzw))*((r5).wwww);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r6).xxxx)*((r7).xxyz);r6.xzw=nativeValue36.xzw;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).wwww))*0xffffffffu);r5.w=nativeValue37.w;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue38.w;
vec4 nativeValue39=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r5).wwww)))+(floatBitsToUint((r1).wwww)));r1.w=nativeValue39.w;
vec4 nativeValue40=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))));r1.w=nativeValue40.w;
vec4 nativeValue41=((r0).yzwy)*((r5).zxyz);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r5).yzxy,(r0).zwyz,-((r7).xyzx));r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r5.w=nativeValue43.w;
vec4 nativeValue44=inversesqrt((r5).wwww);r5.w=nativeValue44.w;
vec4 nativeValue45=((r5).wwww)*((r7).xyzx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r6).yyyy)*((r7).xyzx);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=vec4(dot((-((r0).wyzw)).xyz,((r5).xyzx).xyz));r0.y=nativeValue47.y;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue48.z;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue49.y;
vec4 nativeValue50=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue50.y;
vec4 nativeValue51=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue51.y;
vec4 nativeValue52=((r5).xxyz)*((r0).yyyy);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((r6).xzwx,(r1).wwww,(r7).xyzx);r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r0).yyzw,(C_cb0[22]).xxxx,(r5).xxyz);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).yyzw)+((r1).xxyz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=textureLod(C_t1_s1,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r5).xyzx)*((C_cb0[22]).xxxx);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r5).xyzx,uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=(-((r2).yxyy))+((C_cb0[161]).yxyy);r5.xy=nativeValue61.xy;
vec4 nativeValue62=((r5).xyxx)*((C_cb0[161]).wzww);r5.xy=nativeValue62.xy;
vec4 nativeValue63=textureLod(C_t2_s2,((r5).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=textureLod(C_t3_s2,((r5).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=sourceMax((r5).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue65.w;
vec4 nativeValue66=((r6).xyzw)/((r1).wwww);r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r5).yyyy)/((r1).wwww);r1.w=nativeValue67.w;
vec4 nativeValue68=(-((r2).xxyz))+((r6).xxyz);r5.yzw=nativeValue68.yzw;
vec4 nativeValue69=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r6.x=nativeValue69.x;
vec4 nativeValue70=sqrt((r6).xxxx);r6.x=nativeValue70.x;
vec4 nativeValue71=sourceMax((r6).xwxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue71.xy;
vec4 nativeValue72=((r6).xxxx)/((r6).yyyy);r6.y=nativeValue72.y;
vec4 nativeValue73=sourceMin((r6).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue73.y;
vec4 nativeValue74=(-((r6).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue74.y;
vec4 nativeValue75=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue75.w;
vec4 nativeValue76=log2((r6).yyyy);r6.y=nativeValue76.y;
vec4 nativeValue77=((r1).wwww)*((r6).yyyy);r1.w=nativeValue77.w;
vec4 nativeValue78=exp2((r1).wwww);r1.w=nativeValue78.w;
vec4 nativeValue79=((r1).wwww)*((r5).xxxx);r1.w=nativeValue79.w;
vec4 nativeValue80=((r5).yzwy)/((r6).xxxx);r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r1).wwww)*((r5).xyzx);r5.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue82.xyz;
vec4 nativeValue83=(-((r0).yzwy))+((r1).xyzx);r1.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r1).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).yyzw);r0.yzw=nativeValue84.yzw;
vec4 nativeValue85=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[170]).xxxx));r1.x=nativeValue85.x;
vec4 nativeValue86=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue86.x;
vec4 nativeValue87=((r0).yzwy)*((r1).xxxx);r4.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r4).xyzx,(C_cb0[149]).xxxx,(r2).xyzx);r2.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r2).wwww)*((C_cb0[170]).xxxx);r0.y=nativeValue89.y;
vec4 nativeValue90=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).xxxx);r3.x=nativeValue90.x;
vec4 nativeValue91=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue91.x;
uint nativeUavAddress92=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r4).xyzw;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue93.yz;
uint nativeUavAddress94=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r2).xyzw;
uint nativeUavAddress95=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
