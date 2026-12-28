#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[169];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[4];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r3).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat((r2).wwww);r1.z=nativeValue15.z;
vec4 nativeValue16=((r1).zzzz)*(uintBitsToFloat(uvec4(0x401ec4ebu,0x401ec4ebu,0x401ec4ebu,0x401ec4ebu)));r5.x=nativeValue16.x;
vec4 nativeValue17=fma((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbf22acebu,0xc02b2164u,0x3ef6275bu)),uintBitsToFloat(uvec4(0x00000000u,0x4013cc9fu,0x3f800000u,0xbffb13b6u)));r5.yzw=nativeValue17.yzw;
vec4 nativeValue18=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue18.z;
vec4 nativeValue19=sourceSat(fma((r5).yyyy,(r1).zzzz,(r5).zzzz));r5.y=nativeValue19.y;
vec4 nativeValue20=fma((r5).yyyy,uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r5.y=nativeValue20.y;
vec4 nativeValue21=sourceSat(fma((r5).wwww,(r1).zzzz,(r5).xxxx));r1.z=nativeValue21.z;
vec4 nativeValue22=fma((r1).zzzz,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)));r1.z=nativeValue22.z;
vec4 nativeValue23=((r0).wwww)+((r2).wwww);r6.w=nativeValue23.w;
vec4 nativeValue24=((r3).wwww)*((r6).wwww);r7.w=nativeValue24.w;
vec4 nativeValue25=((C_cb0[26]).xxyz)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.xzw=nativeValue25.xzw;
vec4 nativeValue26=fma((C_cb0[25]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).xxzw);r5.xzw=nativeValue26.xzw;
vec4 nativeValue27=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).xxzw);r5.xzw=nativeValue27.xzw;
vec4 nativeValue28=((r5).xxzw)+((C_cb0[28]).xxyz);r5.xzw=nativeValue28.xzw;
vec4 nativeValue29=(-((r2).xxyz))+((r5).xxzw);r5.xzw=nativeValue29.xzw;
vec4 nativeValue30=vec4(dot(((r5).xzwx).xyz,((r5).xzwx).xyz));r0.y=nativeValue30.y;
vec4 nativeValue31=sqrt((r0).yyyy);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r0.w=nativeValue32.w;
vec4 nativeValue33=((r1).zzzz)*((C_cb0[22]).xxxx);r1.z=nativeValue33.z;
vec4 nativeValue34=inversesqrt((r0).yyyy);r0.y=nativeValue34.y;
vec4 nativeValue35=((r0).yyyy)*((r5).xxzw);r5.xzw=nativeValue35.xzw;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue36.y;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue37.w;
vec4 nativeValue38=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue38.y;
vec4 nativeValue39=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*((r5).xxzw);r5.xzw=nativeValue40.xzw;
vec4 nativeValue41=fma((r5).xzwx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r2).xxyz,uintBitsToFloat(uvec4(0x3d4ccccdu,0x00000000u,0x3d4ccccdu,0x3d4ccccdu)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)));r5.xzw=nativeValue42.xzw;
vec4 nativeValue43=textureLod(C_t1_s1,((r5).xzwx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r5.xzw=nativeValue43.xzw;
vec4 nativeValue44=fma((r5).xxzw,uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0xbf800000u,0xbf800000u)));r5.xzw=nativeValue44.xzw;
vec4 nativeValue45=((r5).yyyy)*((r5).xzwx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=(-((r2).yyyx))+((C_cb0[157]).yyyx);r0.yw=nativeValue47.yw;
vec4 nativeValue48=((r0).yyyw)*((C_cb0[157]).wwwz);r0.yw=nativeValue48.yw;
vec4 nativeValue49=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=textureLod(C_t3_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r8.xyz=nativeValue50.xyz;
vec4 nativeValue51=sourceMax((r8).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue51.y;
vec4 nativeValue52=((r5).xyzw)/((r0).yyyy);r5.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r8).yyyy)/((r0).yyyy);r0.y=nativeValue53.y;
vec4 nativeValue54=(-((r2).xyzx))+((r5).xyzx);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue55.w;
vec4 nativeValue56=sqrt((r0).wwww);r0.w=nativeValue56.w;
vec4 nativeValue57=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue57.yw;
vec4 nativeValue58=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)/((r1).wwww);r1.w=nativeValue59.w;
vec4 nativeValue60=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue60.w;
vec4 nativeValue61=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue61.w;
vec4 nativeValue62=log2((r1).wwww);r1.w=nativeValue62.w;
vec4 nativeValue63=((r0).yyyy)*((r1).wwww);r0.y=nativeValue63.y;
vec4 nativeValue64=exp2((r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*((r8).xxxx);r0.y=nativeValue65.y;
vec4 nativeValue66=((r5).xyzx)/((r0).wwww);r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[168]).xxxx));r0.y=nativeValue69.y;
vec4 nativeValue70=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)*((r1).xyzx);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r7).xyzx,(C_cb0[152]).xxxx,(r2).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r3).xxxx)*((C_cb0[168]).xxxx);r0.y=nativeValue73.y;
vec4 nativeValue74=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue74.y;
uint nativeUavAddress75=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r7).xyzw;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue76.yzw;
uint nativeUavAddress77=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r6).xyzw;
uint nativeUavAddress78=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r3).xyzw;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue79.w;
uint nativeUavAddress80=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
