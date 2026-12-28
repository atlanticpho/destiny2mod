#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[157];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t1_s1;
uniform sampler3D C_t1_s2;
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
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue11.y;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue12.w;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue13.yw;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r4.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r4).xxxx))&(floatBitsToUint((C_cb0[23]).xxxx)));r4.x=nativeValue15.x;
vec4 nativeValue16=intBitsToFloat(sourceFtoi((r4).xxxx));r4.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r4).xxxx)));r0.w=nativeValue17.w;
vec4 nativeValue18=((C_cb0[22]).xxxx)/((r3).wwww);r4.x=nativeValue18.x;
vec4 nativeValue19=((r2).wwww)+((r4).xxxx);r4.w=nativeValue19.w;
vec4 nativeValue20=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).xyzx);r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).xyzx);r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r5).xyzx)+((C_cb0[28]).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=(-((r2).xyzx))+((r5).xyzx);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.y=nativeValue25.y;
vec4 nativeValue26=sqrt((r0).yyyy);r2.w=nativeValue26.w;
vec4 nativeValue27=((r2).wwww)+(-((C_cb0[9]).yyyy));r2.w=nativeValue27.w;
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3d00adfdu,0x00000000u,0x00000000u)))*((C_cb0[22]).xxxx);r7.xy=nativeValue28.xy;
vec4 nativeValue29=inversesqrt((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r2).wwww))*0xffffffffu);r0.y=nativeValue31.y;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r2).wwww)));r0.y=nativeValue33.y;
vec4 nativeValue34=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue34.y;
vec4 nativeValue35=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r6).xyzx,(r7).xxxx,(r2).xyzx);r2.xyz=nativeValue36.xyz;
vec4 nativeAngle37=(r7).yyyy;
vec4 nativeValue37=sin(nativeAngle37);r6.x=nativeValue37.x;
vec4 nativeValue38=cos(nativeAngle37);r7.x=nativeValue38.x;
vec4 nativeValue39=((r6).xxxx)*(uintBitsToFloat(uvec4(0xbf13cd3au,0x3f13cd3au,0x3f13cd3au,0x00000000u)));r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=(-((r5).xxyz))+((r2).xxyz);r7.yzw=nativeValue40.yzw;
vec4 nativeValue41=(-((r6).zzxz))*((r7).wyzw);r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r7).zwyz,-((r6).zxzz),-((r8).xyzx));r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=vec4(dot(((r7).yzwy).xyz,(-((r6).xzzx)).xyz));r0.y=nativeValue43.y;
vec4 nativeValue44=-((r0).yyyy);r8.w=nativeValue44.w;
vec4 nativeValue45=((r7).yzwy)*((r7).xxxx);r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.w=nativeValue46.w;
vec4 nativeValue47=((r8).xyzw)+((r9).xyzw);r8.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r6).zzxz)*((r8).yyzx);r7.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((r6).zzzx,(r8).zzxy,-((r7).yyzw));r7.yzw=nativeValue49.yzw;
vec4 nativeValue50=fma((r7).xxxx,(r8).xyzx,(r7).yzwy);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r8).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r5).xyzx)+((r6).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=(-((r2).xyzx))+((r5).xyzx);r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=sourceMax(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)),(C_cb0[22]).xxxx);r0.y=nativeValue54.y;
vec4 nativeValue55=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r5).xyzx,(C_cb0[22]).xxxx,(r2).xyzx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3ccccccdu,0x3ccccccdu,0x3ccccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=textureLod(C_t1_s1,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=textureLod(C_t1_s2,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r6).xyzx)*((C_cb0[9]).xxxx);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x00000000u)),(r6).xyzx);r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r5).xyzx,(C_cb0[137]).xxxx,(r2).xyzx);r4.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r3).xxxx)*((C_cb0[156]).xxxx);r0.y=nativeValue68.y;
vec4 nativeValue69=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue69.y;
vec4 nativeValue70=((r4).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.y=nativeValue72.y;
vec4 nativeValue73=-((r0).yyyy);r2.w=nativeValue73.w;
vec4 nativeValue74=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue75.w;
vec4 nativeValue76=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r2.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue83.y;
vec4 nativeValue84=sqrt((r0).yyyy);r5.w=nativeValue84.w;
uint nativeUavAddress85=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r5).xyzw;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue86.yzw;
uint nativeUavAddress87=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r4).xyzw;
uint nativeUavAddress88=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r3).xyzw;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue89.w;
uint nativeUavAddress90=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
