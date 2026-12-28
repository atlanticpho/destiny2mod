#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[161];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xywz;r1.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue15.y;
vec4 nativeValue16=((C_cb0[22]).xxxx)/((r3).wwww);r0.w=nativeValue16.w;
vec4 nativeValue17=((r0).wwww)+((r2).wwww);r5.w=nativeValue17.w;
vec4 nativeValue18=(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).zywz);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=(uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).ywzy);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r7).xyzx,-((r6).xyzx));r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0x00000000u)))*((C_cb9[int(floatBitsToInt(r0).y)+32]).wzyw);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r7).xyzx,(r6).xyzx);r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).xxxx,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r6).xyzx);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r6).yyyy)*((C_cb0[26]).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb0[25]).xyxz,(r6).xxxx,(r7).xyxz);r6.xyw=nativeValue26.xyw;
vec4 nativeValue27=fma((C_cb0[27]).xyzx,(r6).zzzz,(r6).xywx);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=((C_cb0[26]).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb0[25]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb0[27]).yzxy,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r7).xyzx)+((C_cb0[28]).yzxy);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r2).yzxy)+(-((r7).xyzx));r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue33.w;
vec4 nativeValue34=sqrt((r0).wwww);r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.w=nativeValue35.w;
vec4 nativeValue36=((C_cb0[6]).wwww)*((C_cb0[22]).xxxx);r1.z=nativeValue36.z;
vec4 nativeValue37=vec4(dot((-((r7).xyzx)).xyz,(-((r7).xyzx)).xyz));r2.w=nativeValue37.w;
vec4 nativeValue38=inversesqrt((r2).wwww);r2.w=nativeValue38.w;
vec4 nativeValue39=((r2).wwww)*(-((r7).zxyz));r8.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r1).zzzz)*((r8).xyzx);r8.xyz=nativeValue40.xyz;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r1.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).zzzz)))+(floatBitsToUint((r0).wwww)));r0.w=nativeValue43.w;
vec4 nativeValue44=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue44.w;
vec4 nativeValue45=((r6).zxyz)*((r7).xyzx);r9.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r6).yzxy,(r7).yzxy,-((r9).xyzx));r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r1.z=nativeValue47.z;
vec4 nativeValue48=inversesqrt((r1).zzzz);r1.z=nativeValue48.z;
vec4 nativeValue49=((r1).zzzz)*((r9).xyzx);r9.xyz=nativeValue49.xyz;
vec4 nativeValue50=(uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)))*((C_cb0[22]).xxxx);r1.z=nativeValue50.z;
vec4 nativeValue51=((r1).zzzz)*((r9).xyzx);r9.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot((-((r7).zxyz)).xyz,((r6).xyzx).xyz));r1.z=nativeValue52.z;
vec4 nativeValue53=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).zzzz))*0xffffffffu);r2.w=nativeValue53.w;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.z=nativeValue54.z;
vec4 nativeValue55=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r2).wwww)))+(floatBitsToUint((r1).zzzz)));r1.z=nativeValue55.z;
vec4 nativeValue56=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).zzzz))));r1.z=nativeValue56.z;
vec4 nativeValue57=((r6).xyzx)*((r1).zzzz);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r8).xyzx,(r0).wwww,(r9).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r6).xyzx,(C_cb0[22]).xxxx,(r7).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r1).xywx)+((r6).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[160]).xxxx));r0.w=nativeValue61.w;
vec4 nativeValue62=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r1).xyzx,(C_cb0[150]).xxxx,(r2).xyzx);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r3).xxxx)*((C_cb0[160]).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue66.y;
vec4 nativeValue67=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.w=nativeValue69.w;
vec4 nativeValue70=-((r0).wwww);r2.w=nativeValue70.w;
vec4 nativeValue71=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue72.w;
vec4 nativeValue73=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r2.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue80.y;
vec4 nativeValue81=sqrt((r0).yyyy);r1.w=nativeValue81.w;
uint nativeUavAddress82=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r1).xyzw;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue83.yzw;
uint nativeUavAddress84=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r5).xyzw;
uint nativeUavAddress85=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r3).xyzw;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue86.zw;
uint nativeUavAddress87=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
