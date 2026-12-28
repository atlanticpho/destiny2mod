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
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).yzxw;r2.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue15.y;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue16.w;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue17.w;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r2.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r2.z=nativeValue19.z;
vec4 nativeValue20=intBitsToFloat(sourceFtoi((r2).zzzz));r2.z=nativeValue20.z;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r2).zzzz)));r0.w=nativeValue21.w;
vec4 nativeValue22=((C_cb0[22]).xxxx)/((r4).yyyy);r2.z=nativeValue22.z;
vec4 nativeValue23=((r3).wwww)*(uintBitsToFloat(uvec4(0x3fd55558u,0x3fd55558u,0x3fd55558u,0x3fd55558u)));r3.w=nativeValue23.w;
vec4 nativeValue24=sourceSat((r3).wwww);r3.w=nativeValue24.w;
vec4 nativeValue25=fma((r3).wwww,uintBitsToFloat(uvec4(0xc009a26au,0xc009a26au,0xc009a26au,0xc009a26au)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r3).wwww,uintBitsToFloat(uvec4(0x3eee147bu,0x3eee147bu,0x3eee147bu,0x3eee147bu))))*0xffffffffu);r3.w=nativeValue26.w;
vec4 nativeValue27=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r3.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(vec4(dot(((r3).wwww).xy,((r5).xxxx).xy)));r3.w=nativeValue28.w;
vec4 nativeValue29=((r3).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r3.w=nativeValue29.w;
vec4 nativeValue30=sourceSat((r2).xxxx);r5.x=nativeValue30.x;
vec4 nativeValue31=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3c4fa26au,0xc0024923u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f82f302u,0x3f800000u,0x00000000u)));r5.yz=nativeValue31.yz;
vec4 nativeValue32=((r5).xxxx)*((r5).xxxx);r5.x=nativeValue32.x;
vec4 nativeValue33=sourceSat(fma((r5).yyyy,(r5).xxxx,(r5).zzzz));r5.x=nativeValue33.x;
vec4 nativeValue34=((r5).xxxx)*((C_cb0[22]).xxxx);r5.x=nativeValue34.x;
vec4 nativeValue35=((r2).zzzz)+((r2).xxxx);r6.y=nativeValue35.y;
vec4 nativeValue36=((r4).yyyy)*((r6).yyyy);r7.w=nativeValue36.w;
vec4 nativeValue37=((C_cb0[26]).xxyz)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((C_cb0[25]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).yyzw);r5.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).yyzw);r5.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r5).yyzw)+((C_cb0[28]).xxyz);r5.yzw=nativeValue40.yzw;
vec4 nativeValue41=(-((r3).xxyz))+((r5).yyzw);r5.yzw=nativeValue41.yzw;
vec4 nativeValue42=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r0.y=nativeValue42.y;
vec4 nativeValue43=sqrt((r0).yyyy);r2.x=nativeValue43.x;
vec4 nativeValue44=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbe19999au,0xbe19999au,0xbe19999au,0xbe19999au)));r2.x=nativeValue44.x;
vec4 nativeValue45=((r5).xxxx)*(uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)));r2.z=nativeValue45.z;
vec4 nativeValue46=inversesqrt((r0).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=((r0).yyyy)*((r5).yzwy);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r2).xxxx))*0xffffffffu);r0.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.x=nativeValue49.x;
vec4 nativeValue50=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r2).xxxx)));r0.y=nativeValue50.y;
vec4 nativeValue51=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r5).xyzx,(r2).zzzz,(r1).xyzx);r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r3).wwww)*((r8).xyzx);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r8).xyzx,(C_cb0[22]).xxxx,(r5).xyzx);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[168]).xxxx));r0.y=nativeValue59.y;
vec4 nativeValue60=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=((r0).yyyy)*((r5).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r1).xyzx,(C_cb0[153]).xxxx,(r3).xyzx);r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=sourceSat((C_cb0[168]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*((r2).yyyy);r6.z=nativeValue65.z;
vec4 nativeValue66=((r6).zzzz)*((C_cb0[168]).xxxx);r0.y=nativeValue66.y;
vec4 nativeValue67=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r2).wwww);r6.w=nativeValue67.w;
vec4 nativeValue68=((r7).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r7).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot(((r7).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.y=nativeValue70.y;
vec4 nativeValue71=-((r0).yyyy);r2.w=nativeValue71.w;
vec4 nativeValue72=((r7).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r3.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue73.w;
vec4 nativeValue74=((r2).xyzw)+((r3).xyzw);r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue80.xyz;
vec4 nativeValue81=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue81.y;
vec4 nativeValue82=sqrt((r0).yyyy);r6.x=nativeValue82.x;
uint nativeUavAddress83=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r1).xyzw;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue84.yzw;
uint nativeUavAddress85=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r7).xyzw;
uint nativeUavAddress86=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r6).xyzw;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue87.w;
uint nativeUavAddress88=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress88<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress88]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
