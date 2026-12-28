#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[159];
uniform vec4 C_cb9[32];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue15.y;
vec4 nativeValue16=((C_cb0[22]).xxxx)/((r4).zzzz);r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat((r1).wwww);r5.x=nativeValue17.x;
vec4 nativeValue18=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbe9d89ceu,0xc013b13au,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fcec4f0u,0x3f800000u,0x00000000u)));r5.yz=nativeValue18.yz;
vec4 nativeValue19=((r5).xxxx)*((r5).xxxx);r5.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(fma((r5).yyyy,(r5).xxxx,(r5).zzzz));r5.x=nativeValue20.x;
vec4 nativeValue21=fma((r5).xxxx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r5.x=nativeValue21.x;
vec4 nativeValue22=sourceSat((r2).xyyy);r6.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=fma((r6).xyzw,uintBitsToFloat(uvec4(0x41f00000u,0x3f8cead9u,0x3e8a1145u,0x41227623u)),uintBitsToFloat(uvec4(0x428c0000u,0x00000000u,0x3e9aa2a1u,0xc1127623u)));r7.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r6).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3eba06c8u,0x3f74e821u,0x3f800000u))))*0xffffffffu);r6.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r6).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r6.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=((r6).yyzw)+((r6).xxyz);r5.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r5).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r5.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r5).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue28.yzw;
vec4 nativeValue29=fract((r5).yyzw);r5.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r7).yyzw)*((r5).yyzw);r5.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r5.yz=nativeValue31.yz;
vec4 nativeValue32=((r5).zzzz)+((r5).yyyy);r5.y=nativeValue32.y;
vec4 nativeValue33=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).yyyy);r5.y=nativeValue33.y;
vec4 nativeValue34=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).yyyy));r5.y=nativeValue34.y;
vec4 nativeValue35=fma((r5).yyyy,uintBitsToFloat(uvec4(0x3f0ccccdu,0x3f0ccccdu,0x3f0ccccdu,0x3f0ccccdu)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r5.y=nativeValue35.y;
vec4 nativeValue36=((r0).wwww)+((r1).wwww);r6.w=nativeValue36.w;
vec4 nativeValue37=((C_cb0[26]).xxyz)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((C_cb0[25]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).yyzw);r7.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).yyzw);r7.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r7).yyzw)+((C_cb0[28]).xxyz);r7.yzw=nativeValue40.yzw;
vec4 nativeValue41=(-((r3).xxyz))+((r7).yyzw);r7.yzw=nativeValue41.yzw;
vec4 nativeValue42=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r0.y=nativeValue42.y;
vec4 nativeValue43=sqrt((r0).yyyy);r0.w=nativeValue43.w;
vec4 nativeValue44=(-((r5).yyyy))+((r0).wwww);r0.w=nativeValue44.w;
vec4 nativeValue45=((r7).xxxx)*((C_cb0[22]).xxxx);r1.w=nativeValue45.w;
vec4 nativeValue46=inversesqrt((r0).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=((r0).yyyy)*((r7).yyzw);r5.yzw=nativeValue47.yzw;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue50.y;
vec4 nativeValue51=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*((r5).yyzw);r5.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((r5).yzwy,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r3).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue54.yzw;
vec4 nativeValue55=textureLod(C_t1_s1,((r5).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r5.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r5).xxxx)*((r5).yzwy);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=(uintBitsToFloat(uvec4(0xc0549a7bu,0xc0549a7bu,0xc0549a7bu,0xc0549a7bu)))*((C_cb0[22]).xxxx);r0.y=nativeValue58.y;
vec4 nativeValue59=exp2((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=fma(-((r5).yzwy),(r5).xxxx,(r1).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r0).yyyy,(r1).xyzx,(r7).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[158]).xxxx));r0.y=nativeValue63.y;
vec4 nativeValue64=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r6).xyzx,(C_cb0[144]).xxxx,(r3).xyzx);r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r3).wwww)*((C_cb0[158]).xxxx);r0.y=nativeValue67.y;
vec4 nativeValue68=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue68.x;
uint nativeUavAddress69=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress69<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress69]=(r6).xyzw;
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue70.yzw;
uint nativeUavAddress71=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r3).xyzw;
uint nativeUavAddress72=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress72<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress72]=(r4).xyzw;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue73.zw;
uint nativeUavAddress74=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
