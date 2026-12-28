#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[162];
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
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((C_cb0[23]).xxxx)));r0.w=nativeValue14.w;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue15.yw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue16.y;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r3).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=sourceSat((r4).yyyy);r1.z=nativeValue18.z;
vec4 nativeValue19=fma((r1).zzzz,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r2).wwww);r5.x=nativeValue20.x;
vec4 nativeValue21=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xc0b13b15u,0xbea4c815u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3ea4c815u,0x00000000u)));r5.yz=nativeValue21.yz;
vec4 nativeValue22=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3e051eb8u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r6).yyyz)+((r6).xxxy);r5.xw=nativeValue24.xw;
vec4 nativeValue25=((r5).xxxw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x00000000u,0x358637bdu)));r5.xw=nativeValue25.xw;
vec4 nativeValue26=((r5).xxxw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x3f000000u)));r5.xw=nativeValue26.xw;
vec4 nativeValue27=fract((r5).xxxw);r5.xw=nativeValue27.xw;
vec4 nativeValue28=((r5).yzyy)*((r5).xwxx);r5.xy=nativeValue28.xy;
vec4 nativeValue29=((r5).xyxx)+((r5).xyxx);r5.xy=nativeValue29.xy;
vec4 nativeValue30=sourceSat(((r5).yyyy)+((r5).xxxx));r5.x=nativeValue30.x;
vec4 nativeValue31=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)),uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r5.x=nativeValue31.x;
vec4 nativeValue32=((r0).wwww)+((r2).wwww);r6.w=nativeValue32.w;
vec4 nativeValue33=fma((r2).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f0e38e4u,0x3f0e38e4u,0x3f0e38e4u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue33.yzw;
vec4 nativeValue34=textureLod(C_t1_s1,((r5).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r5.yzw=nativeValue34.yzw;
vec4 nativeValue35=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r5).xxxx)*((r5).yzwy);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r5).xyxz,(C_cb0[22]).xxxx,(r1).xyxw);r1.xyw=nativeValue37.xyw;
vec4 nativeValue38=((r1).zzzz)*((C_cb0[160]).xyzx);r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r5).xyzx,(C_cb0[159]).xxxx,(r1).xywx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[161]).xxxx));r0.w=nativeValue40.w;
vec4 nativeValue41=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r1).xyzx,(C_cb0[150]).xxxx,(r2).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r3).xxxx)*((C_cb0[161]).xxxx);r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue45.y;
vec4 nativeValue46=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy));r2.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx)).xyz));r0.w=nativeValue48.w;
vec4 nativeValue49=-((r0).wwww);r2.w=nativeValue49.w;
vec4 nativeValue50=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww);r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue51.w;
vec4 nativeValue52=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).y)+32]).zxyz);r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb9[int(floatBitsToInt(r0).y)+32]).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).y)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).y)+0]).xyzx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue59.y;
vec4 nativeValue60=sqrt((r0).yyyy);r1.w=nativeValue60.w;
uint nativeUavAddress61=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress61<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress61]=(r1).xyzw;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue62.yzw;
uint nativeUavAddress63=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress63<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress63]=(r6).xyzw;
uint nativeUavAddress64=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r3).xyzw;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue65.zw;
uint nativeUavAddress66=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
