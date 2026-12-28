#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[3];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[0]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[2]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[1]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r3.x=nativeValue10.x;
vec4 nativeValue11=sqrt((r3).xxxx);r3.x=nativeValue11.x;
vec4 nativeValue12=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3fcccccdu,0x3fcccccdu,0x3fcccccdu,0x3fcccccdu)));r3.x=nativeValue12.x;
vec4 nativeValue13=sourceMax((r3).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue13.x;
vec4 nativeValue14=sourceSat((r0).zwzz);r4.xy=nativeValue14.xy;
vec4 nativeValue15=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3f066666u,0x3f066666u,0x3f066666u,0x3f066666u)));r3.w=nativeValue15.w;
vec4 nativeValue16=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x3e873c2eu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3e57ee0bu,0x00000000u)));r5.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u));r3.yz=nativeValue17.yz;
vec4 nativeValue18=((r3).xyzx)*((r5).xyyx);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r4).xxxx)*((r4).xxxx);r3.x=nativeValue19.x;
vec4 nativeValue20=fma((r5).zzzz,(r3).xxxx,(r3).wwww);r3.x=nativeValue20.x;
vec4 nativeValue21=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r3.x=nativeValue21.x;
vec4 nativeValue22=sourceSat((r1).wwww);r3.y=nativeValue22.y;
vec4 nativeValue23=fma((r3).yyyy,uintBitsToFloat(uvec4(0xc386e26fu,0x435dfb7fu,0x40faaaaau,0x44086f6cu)),uintBitsToFloat(uvec4(0x4202941au,0xc417b78cu,0x00000000u,0xc320daffu)));r5.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r3).yyyy)*((r3).yyyy);r3.z=nativeValue24.z;
vec4 nativeValue25=fma((r5).xxxy,(r3).zzzz,(r5).zzzw);r3.zw=nativeValue25.zw;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e162fe0u,0x3f4e81bau,0x3f800000u))))*0xffffffffu);r5.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r5).yyzw)+((r5).xxyz);r4.xzw=nativeValue28.xzw;
vec4 nativeValue29=((r4).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r4.xzw=nativeValue29.xzw;
vec4 nativeValue30=((r4).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r4.xzw=nativeValue30.xzw;
vec4 nativeValue31=fract((r4).xxzw);r4.xzw=nativeValue31.xzw;
vec4 nativeValue32=((r3).zzzw)*((r4).xxxw);r4.xw=nativeValue32.xw;
vec4 nativeValue33=((r4).xxxz)+((r4).xxxz);r3.zw=nativeValue33.zw;
vec4 nativeValue34=((r3).wwww)+((r3).zzzz);r3.z=nativeValue34.z;
vec4 nativeValue35=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).zzzz));r3.z=nativeValue35.z;
vec4 nativeValue36=((r3).zzzz)*((r3).xxxx);r5.w=nativeValue36.w;
vec4 nativeValue37=fma((r1).wwww,uintBitsToFloat(uvec4(0x41419b42u,0x40f7ea71u,0x403318abu,0x405fded5u)),uintBitsToFloat(uvec4(0x3f051eb8u,0x3ebd70a4u,0x3e23d70au,0x3f4a3d71u)));r7.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=roundEven((r7).xyzw);r8.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r7).xyzw)+(-((r8).xyzw));r7.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma(abs((r7).xyzw),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r8.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r7).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=vec4(dot(((r7).xyzw).xyzw,((r8).xyzw).xyzw));r3.x=nativeValue42.x;
vec4 nativeValue43=((r3).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.x=nativeValue43.x;
vec4 nativeValue44=((r3).xxxx)*((r3).xxxx);r3.z=nativeValue44.z;
vec4 nativeValue45=fma((r3).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r3.x=nativeValue45.x;
vec4 nativeValue46=((r3).zzzz)*((r3).xxxx);r3.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(fma((r3).xxxx,uintBitsToFloat(uvec4(0x3f4c2d9du,0x3f4c2d9du,0x3f4c2d9du,0x3f4c2d9du)),uintBitsToFloat(uvec4(0x3d25d4a6u,0x3d25d4a6u,0x3d25d4a6u,0x3d25d4a6u))));r3.x=nativeValue47.x;
vec4 nativeValue48=((r3).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r3.x=nativeValue48.x;
vec4 nativeValue49=(-((r3).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue49.y;
vec4 nativeValue50=((r3).yyyy)*((r3).xxxx);r3.x=nativeValue50.x;
vec4 nativeValue51=fma((r4).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d0c3c10u,0x3e650d6cu,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f0c64aau,0x3dde5109u,0x00000000u)));r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue52.x;
uint nativeUavAddress53=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress53<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress53]=(r1).xyzw;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue54.xyzw;
uint nativeUavAddress55=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress55<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress55]=(r2).xyzw;
vec4 nativeValue56=(r0).yyyy;r6.w=nativeValue56.w;
uint nativeUavAddress57=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress57<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress57]=(r6).xyzw;
uint nativeUavAddress58=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r5).xyzw;
vec4 nativeValue59=(r0).zzwz;r3.yz=nativeValue59.yz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue60.w;
uint nativeUavAddress61=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
