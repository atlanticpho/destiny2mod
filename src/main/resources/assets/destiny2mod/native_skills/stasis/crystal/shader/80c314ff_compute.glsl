#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[169];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000003u,0x00000001u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).yzwx;r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyz=nativeValue10.xyz;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue15.y;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue16.w;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r2.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r2.w=nativeValue19.w;
vec4 nativeValue20=intBitsToFloat(sourceFtoi((r2).wwww));r2.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r2).wwww)));r0.w=nativeValue21.w;
vec4 nativeValue22=((C_cb0[22]).xxxx)/((r4).yyyy);r2.w=nativeValue22.w;
vec4 nativeValue23=sourceSat((r3).xxxx);r3.w=nativeValue23.w;
vec4 nativeValue24=fma((r3).wwww,uintBitsToFloat(uvec4(0x400318c6u,0x400318c6u,0x400318c6u,0x400318c6u)),uintBitsToFloat(uvec4(0xc04318c6u,0xc04318c6u,0xc04318c6u,0xc04318c6u)));r5.x=nativeValue24.x;
vec4 nativeValue25=((r3).wwww)*((r3).wwww);r3.w=nativeValue25.w;
vec4 nativeValue26=fma((r5).xxxx,(r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue26.w;
vec4 nativeValue27=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.w=nativeValue27.w;
vec4 nativeValue28=fma((r3).wwww,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r3.w=nativeValue28.w;
vec4 nativeValue29=((r2).wwww)+((r3).xxxx);r5.y=nativeValue29.y;
vec4 nativeValue30=((r4).yyyy)*((r5).yyyy);r6.w=nativeValue30.w;
vec4 nativeValue31=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).xyzx)+((C_cb0[28]).xyzx);r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=(-((r2).xyzx))+((r7).xyzx);r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue36.y;
vec4 nativeValue37=sqrt((r0).yyyy);r2.w=nativeValue37.w;
vec4 nativeValue38=((r2).wwww)+(uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0xbc23d70au)));r2.w=nativeValue38.w;
vec4 nativeValue39=((r3).wwww)*((C_cb0[22]).xxxx);r3.x=nativeValue39.x;
vec4 nativeValue40=inversesqrt((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r2).wwww))*0xffffffffu);r0.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r2).wwww)));r0.y=nativeValue44.y;
vec4 nativeValue45=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r7).xyzx,(r3).xxxx,(r1).xyzx);r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3fd55555u,0x3fd55555u,0x3fd55555u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue48.xyz;
vec4 nativeValue49=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r8).xyzx)*((C_cb0[22]).xxxx);r8.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r8).xyzx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x00000000u)),(r7).xyzx);r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[168]).xxxx));r0.y=nativeValue53.y;
vec4 nativeValue54=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*((r7).xyzx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r1).xyzx,(C_cb0[153]).xxxx,(r2).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=sourceSat((C_cb0[168]).xxxx);r0.y=nativeValue57.y;
vec4 nativeValue58=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).yyyy)*((r3).yyyy);r5.z=nativeValue59.z;
vec4 nativeValue60=((r5).zzzz)*((C_cb0[168]).xxxx);r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r5.w=nativeValue61.w;
vec4 nativeValue62=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.y=nativeValue64.y;
vec4 nativeValue65=-((r0).yyyy);r2.w=nativeValue65.w;
vec4 nativeValue66=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue67.w;
vec4 nativeValue68=((r2).xyzw)+((r3).xyzw);r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r3.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue75.y;
vec4 nativeValue76=sqrt((r0).yyyy);r5.x=nativeValue76.x;
uint nativeUavAddress77=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r1).xyzw;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue78.yzw;
uint nativeUavAddress79=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r6).xyzw;
uint nativeUavAddress80=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r5).xyzw;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue81.w;
uint nativeUavAddress82=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
