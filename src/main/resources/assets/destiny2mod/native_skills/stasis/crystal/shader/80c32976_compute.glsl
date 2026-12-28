#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[152];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
layout(std430,binding=1)writeonly buffer OriginalUav_u1{vec4 nativeU_u1[];};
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
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r4).zzzz);r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat((r2).xxxx);r5.x=nativeValue15.x;
vec4 nativeValue16=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0xbf800000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).wwww)+((r1).wwww);r6.w=nativeValue17.w;
vec4 nativeValue18=((r3).xyzx)+(-((r5).xyzx));r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=textureLod(C_t1_s1,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)*((C_cb0[22]).xxxx);r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).xyzx);r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r5).xyzx)+((C_cb0[28]).xyzx);r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=(-((r3).xyzx))+((r5).xyzx);r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue29.y;
vec4 nativeValue30=sqrt((r0).yyyy);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.w=nativeValue31.w;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)))*((C_cb0[22]).xxxx);r1.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue37.y;
vec4 nativeValue38=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue38.y;
vec4 nativeValue39=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r5).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=sourceSat(((C_cb0[151]).xxxx)+((C_cb0[151]).xxxx));r0.y=nativeValue41.y;
vec4 nativeValue42=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r6).xyzx,(C_cb0[136]).xxxx,(r3).xyzx);r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r3).wwww)*((C_cb0[151]).xxxx);r0.y=nativeValue45.y;
vec4 nativeValue46=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue46.x;
uint nativeUavAddress47=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress47<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress47]=(r6).xyzw;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue48.yzw;
uint nativeUavAddress49=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress49<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress49]=(r3).xyzw;
uint nativeUavAddress50=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress50<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress50]=(r4).xyzw;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue51.yzw;
uint nativeUavAddress52=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress52<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress52]=(r2).xwww;
uint nativeUavAddress53=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress53<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress53]=(r6).xyzw;
uint nativeUavAddress54=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress54<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress54]=(r3).xyzw;
uint nativeUavAddress55=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress55<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress55]=(r4).xyzw;
uint nativeUavAddress56=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress56<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress56]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
