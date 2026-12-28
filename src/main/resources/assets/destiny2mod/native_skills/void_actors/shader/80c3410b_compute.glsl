#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[169];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[3];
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
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xywz;r1.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue14.yw;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r1.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r1.z=nativeValue16.z;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r1).zzzz));r1.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r1).zzzz)));r0.w=nativeValue18.w;
vec4 nativeValue19=((C_cb0[22]).xxxx)/((r4).xxxx);r1.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r2).wwww);r5.x=nativeValue20.x;
vec4 nativeValue21=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc150f8e3u,0x41a8deabu,0x00000000u,0x42064e92u)),uintBitsToFloat(uvec4(0x4127b341u,0xc241478du,0x00000000u,0xc0cbb2d9u)));r6.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r5).xxxx)*((r5).xxxx);r5.y=nativeValue22.y;
vec4 nativeValue23=fma((r6).xxyx,(r5).yyyy,(r6).zzwz);r5.yz=nativeValue23.yz;
vec4 nativeValue24=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f08f5c3u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r6).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).yzyy)+((r6).xyxx);r6.xy=nativeValue26.xy;
vec4 nativeValue27=((r6).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r6.xy=nativeValue27.xy;
vec4 nativeValue28=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue28.xy;
vec4 nativeValue29=fract((r6).xyxx);r6.xy=nativeValue29.xy;
vec4 nativeValue30=((r5).yyzy)*((r6).xxyx);r5.yz=nativeValue30.yz;
vec4 nativeValue31=((r5).yyzy)+((r5).yyzy);r5.yz=nativeValue31.yz;
vec4 nativeValue32=sourceSat(((r5).zzzz)+((r5).yyyy));r5.y=nativeValue32.y;
vec4 nativeValue33=fma((r5).yyyy,uintBitsToFloat(uvec4(0x40e00000u,0x40e00000u,0x40e00000u,0x40e00000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue33.y;
vec4 nativeValue34=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3ec71c76u,0x40655554u,0xc0200000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf933333u,0x40200000u,0x00000000u)));r6.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3eb851ecu,0x3f19999au,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r7).yyzw)+((r7).xxyz);r5.xzw=nativeValue37.xzw;
vec4 nativeValue38=((r5).xxzw)+(uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu)));r5.xzw=nativeValue38.xzw;
vec4 nativeValue39=((r5).xxzw)*(uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.xzw=nativeValue39.xzw;
vec4 nativeValue40=fract((r5).xxzw);r5.xzw=nativeValue40.xzw;
vec4 nativeValue41=((r6).xxyz)*((r5).xxzw);r5.xzw=nativeValue41.xzw;
vec4 nativeValue42=((r5).xxzx)+((r5).xxzx);r5.xz=nativeValue42.xz;
vec4 nativeValue43=((r5).zzzz)+((r5).xxxx);r5.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx));r5.x=nativeValue44.x;
vec4 nativeValue45=fma((r5).xxxx,uintBitsToFloat(uvec4(0x41100000u,0x41100000u,0x41100000u,0x41100000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue45.x;
vec4 nativeValue46=((r1).zzzz)+((r2).wwww);r6.w=nativeValue46.w;
vec4 nativeValue47=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r7).xyzx)+((C_cb0[28]).xyzx);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=(-((r2).xyzx))+((r7).xyzx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.y=nativeValue52.y;
vec4 nativeValue53=sqrt((r0).yyyy);r1.z=nativeValue53.z;
vec4 nativeValue54=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r1.z=nativeValue54.z;
vec4 nativeValue55=((r5).xxxx)*((C_cb0[22]).xxxx);r2.w=nativeValue55.w;
vec4 nativeValue56=inversesqrt((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=((r0).yyyy)*((r7).xxyz);r5.xzw=nativeValue57.xzw;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).zzzz))*0xffffffffu);r0.y=nativeValue58.y;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.z=nativeValue59.z;
vec4 nativeValue60=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r1).zzzz)));r0.y=nativeValue60.y;
vec4 nativeValue61=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*((r5).xxzw);r5.xzw=nativeValue62.xzw;
vec4 nativeValue63=fma((r5).xzwx,(r2).wwww,(r1).xywx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r2).xxyz)+(-((C_cb0[5]).xxyz));r5.xzw=nativeValue64.xzw;
vec4 nativeValue65=fma((r5).xxzw,uintBitsToFloat(uvec4(0x3daaaaabu,0x00000000u,0x3daaaaabu,0x3daaaaabu)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.xzw=nativeValue65.xzw;
vec4 nativeValue66=textureLod(C_t1_s1,((r5).xzwx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r5.xzw=nativeValue66.xzw;
vec4 nativeValue67=fma((r5).xxzw,uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0xbf800000u,0xbf800000u)));r5.xzw=nativeValue67.xzw;
vec4 nativeValue68=((r5).yyyy)*((r5).xzwx);r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=sourceSat((C_cb0[168]).xxxx);r0.y=nativeValue70.y;
vec4 nativeValue71=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue71.y;
vec4 nativeValue72=((r0).yyyy)*((r1).xyzx);r1.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r1).xyzx,(C_cb0[154]).xxxx,(r2).xyzx);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r3).xxxx)*((C_cb0[168]).xxxx);r0.y=nativeValue74.y;
vec4 nativeValue75=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue75.y;
vec4 nativeValue76=((r6).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.y=nativeValue78.y;
vec4 nativeValue79=-((r0).yyyy);r2.w=nativeValue79.w;
vec4 nativeValue80=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue81.w;
vec4 nativeValue82=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r2.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue89.y;
vec4 nativeValue90=sqrt((r0).yyyy);r1.w=nativeValue90.w;
uint nativeUavAddress91=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r1).xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue92.yzw;
uint nativeUavAddress93=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r6).xyzw;
uint nativeUavAddress94=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r3).xyzw;
uint nativeUavAddress95=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
