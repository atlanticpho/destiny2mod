#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[164];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[64];
uniform vec4 C_cb10[2];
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
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000002u)))));r0.zw=nativeValue6.zw;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).wwww)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r3.x=nativeValue10.x;
vec4 nativeValue11=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r3.y=nativeValue11.y;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r3.z=nativeValue12.z;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r3.z=nativeValue13.z;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r3).xyzx));r3.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r3).zzzz))+(floatBitsToUint((r3).yyyy)));r3.y=nativeValue15.y;
vec4 nativeValue16=((C_cb0[22]).xxxx)/((C_cb0[7]).xxxx);r3.z=nativeValue16.z;
vec4 nativeValue17=((r1).wwww)+((r3).zzzz);r4.w=nativeValue17.w;
vec4 nativeValue18=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r3).x)+0]).yyyy);r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r3).x)+0]).xxxx,(r5).xyzx);r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r3).x)+0]).zzzz,(r5).xxyz);r3.xzw=nativeValue20.xzw;
vec4 nativeValue21=((r3).xxzw)+((C_cb0[28]).xxyz);r3.xzw=nativeValue21.xzw;
vec4 nativeValue22=(-((r1).xxyz))+((r3).xxzw);r3.xzw=nativeValue22.xzw;
vec4 nativeValue23=vec4(dot(((r3).xzwx).xyz,((r3).xzwx).xyz));r1.w=nativeValue23.w;
vec4 nativeValue24=sqrt((r1).wwww);r5.x=nativeValue24.x;
vec4 nativeValue25=((r5).xxxx)+(-((C_cb0[7]).zzzz));r5.x=nativeValue25.x;
vec4 nativeValue26=((C_cb0[7]).yyyy)*((C_cb0[22]).xxxx);r5.y=nativeValue26.y;
vec4 nativeValue27=inversesqrt((r1).wwww);r1.w=nativeValue27.w;
vec4 nativeValue28=((r1).wwww)*((r3).xxzw);r3.xzw=nativeValue28.xzw;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).xxxx))*0xffffffffu);r1.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).wwww)))+(floatBitsToUint((r5).xxxx)));r1.w=nativeValue31.w;
vec4 nativeValue32=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))));r1.w=nativeValue32.w;
vec4 nativeValue33=((r1).wwww)*((r3).xxzw);r3.xzw=nativeValue33.xzw;
vec4 nativeValue34=fma((r3).xxzw,(r5).yyyy,(r0).yyzw);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=fma((r1).xxyz,uintBitsToFloat(uvec4(0x3e2aaaabu,0x00000000u,0x3e2aaaabu,0x3e2aaaabu)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.xzw=nativeValue35.xzw;
vec4 nativeValue36=textureLod(C_t1_s1,((r3).xzwx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r3.xzw=nativeValue36.xzw;
vec4 nativeValue37=fma((r3).xxzw,uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0xbf800000u,0xbf800000u)));r3.xzw=nativeValue37.xzw;
vec4 nativeValue38=((r3).xzwx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0xc09f73dcu,0xc09f73dcu,0xc09f73dcu,0xc09f73dcu)))*((C_cb0[22]).xxxx);r1.w=nativeValue39.w;
vec4 nativeValue40=exp2((r1).wwww);r1.w=nativeValue40.w;
vec4 nativeValue41=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue41.w;
vec4 nativeValue42=fma(-((r3).xxzw),uintBitsToFloat(uvec4(0x00000000u,0x41200000u,0x41200000u,0x41200000u)),(r0).yyzw);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r1).wwww,(r0).yyzw,(r5).xxyz);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=(-((r1).yyxy))+((C_cb0[152]).yyxy);r3.xz=nativeValue44.xz;
vec4 nativeValue45=((r3).xxzx)*((C_cb0[152]).wwzw);r3.xz=nativeValue45.xz;
vec4 nativeValue46=textureLod(C_t2_s2,((r3).xzxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=textureLod(C_t3_s2,((r3).xzxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xzw=nativeValue47.xzw;
vec4 nativeValue48=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue48.w;
vec4 nativeValue49=((r5).xyzw)/((r1).wwww);r5.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r3).zzzz)/((r1).wwww);r1.w=nativeValue50.w;
vec4 nativeValue51=(-((r1).xyzx))+((r5).xyzx);r5.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r3.z=nativeValue52.z;
vec4 nativeValue53=sqrt((r3).zzzz);r3.z=nativeValue53.z;
vec4 nativeValue54=sourceMax((r3).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r3.z=nativeValue54.z;
vec4 nativeValue55=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r3.w=nativeValue55.w;
vec4 nativeValue56=((r3).zzzz)/((r3).wwww);r3.w=nativeValue56.w;
vec4 nativeValue57=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue57.w;
vec4 nativeValue58=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue58.w;
vec4 nativeValue59=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue59.w;
vec4 nativeValue60=log2((r3).wwww);r3.w=nativeValue60.w;
vec4 nativeValue61=((r1).wwww)*((r3).wwww);r1.w=nativeValue61.w;
vec4 nativeValue62=exp2((r1).wwww);r1.w=nativeValue62.w;
vec4 nativeValue63=((r1).wwww)*((r3).xxxx);r1.w=nativeValue63.w;
vec4 nativeValue64=((r5).xxyz)/((r3).zzzz);r3.xzw=nativeValue64.xzw;
vec4 nativeValue65=((r1).wwww)*((r3).xxzw);r3.xzw=nativeValue65.xzw;
vec4 nativeValue66=fma((r3).xxzw,(C_cb0[22]).xxxx,(r0).yyzw);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[163]).xxxx));r1.w=nativeValue67.w;
vec4 nativeValue68=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue68.w;
vec4 nativeValue69=((r0).yzwy)*((r1).wwww);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r5).xyzx,(C_cb0[147]).xxxx,(r1).xyzx);r4.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xxxx)*((C_cb0[163]).xxxx);r0.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r2).yyyy);r2.y=nativeValue72.y;
vec4 nativeValue73=((r4).zzxy)*(-((C_cb9[int(floatBitsToInt(r3).y)+32]).yyzx));r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=fma((r4).yzxy,-((C_cb9[int(floatBitsToInt(r3).y)+32]).zxyz),-((r0).yzwy));r1.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((r4).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r3).y)+32]).xyzx)).xyz));r0.y=nativeValue75.y;
vec4 nativeValue76=-((r0).yyyy);r1.w=nativeValue76.w;
vec4 nativeValue77=((r4).xyzx)*((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue78.w;
vec4 nativeValue79=((r1).xyzw)+((r6).xyzw);r1.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r1).yyzx)*((C_cb9[int(floatBitsToInt(r3).y)+32]).zzxy);r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).yyzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r3).y)+32]).wwww,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r1).wwww,(C_cb9[int(floatBitsToInt(r3).y)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r3).y)+0]).xxyz);r0.yzw=nativeValue84.yzw;
vec4 nativeValue85=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue85.yzw;
vec4 nativeValue86=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue86.y;
vec4 nativeValue87=sqrt((r0).yyyy);r5.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue88.x;
uint nativeUavAddress89=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r5).xyzw;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue90.yz;
uint nativeUavAddress91=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r4).xyzw;
uint nativeUavAddress92=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
