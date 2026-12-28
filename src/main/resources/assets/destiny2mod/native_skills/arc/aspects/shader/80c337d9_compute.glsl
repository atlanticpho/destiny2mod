#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[153];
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
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xywz;r2.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue14.yw;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r2.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r2.z=nativeValue16.z;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r2).zzzz));r2.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r2).zzzz)));r0.w=nativeValue18.w;
vec4 nativeValue19=((C_cb0[22]).xxxx)/((r4).xxxx);r2.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r4).yyyy);r5.x=nativeValue20.x;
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
vec4 nativeValue31=fma((r5).xxxx,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r5.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u))));r1.w=nativeValue32.w;
vec4 nativeValue33=((r1).wwww)*((C_cb0[22]).xxxx);r1.w=nativeValue33.w;
vec4 nativeValue34=((r2).zzzz)+((r3).xxxx);r3.x=nativeValue34.x;
vec4 nativeValue35=((r4).xxxx)*((r3).xxxx);r6.w=nativeValue35.w;
vec4 nativeValue36=((C_cb0[26]).xxyz)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((C_cb0[25]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).yyzw);r5.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).yyzw);r5.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r5).yyzw)+((C_cb0[28]).xxyz);r5.yzw=nativeValue39.yzw;
vec4 nativeValue40=(-((r2).xxyw))+((r5).yyzw);r5.yzw=nativeValue40.yzw;
vec4 nativeValue41=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r0.y=nativeValue41.y;
vec4 nativeValue42=sqrt((r0).yyyy);r2.z=nativeValue42.z;
vec4 nativeValue43=((r2).zzzz)+(uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0xbc23d70au)));r2.z=nativeValue43.z;
vec4 nativeValue44=((r1).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r1.w=nativeValue44.w;
vec4 nativeValue45=inversesqrt((r0).yyyy);r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((r5).yyzw);r5.yzw=nativeValue46.yzw;
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r2).zzzz))*0xffffffffu);r0.y=nativeValue47.y;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan((r2).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.z=nativeValue48.z;
vec4 nativeValue49=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r2).zzzz)));r0.y=nativeValue49.y;
vec4 nativeValue50=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue50.y;
vec4 nativeValue51=((r0).yyyy)*((r5).yyzw);r5.yzw=nativeValue51.yzw;
vec4 nativeValue52=fma((r5).yzwy,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r2).xxyw,uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue53.yzw;
vec4 nativeValue54=textureLod(C_t1_s1,((r5).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r5.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r5).xxxx)*((r5).yzwy);r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue57.xyz;
vec4 nativeValue58=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[152]).xxxx));r0.y=nativeValue58.y;
vec4 nativeValue59=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r6).xyzx,(C_cb0[140]).xxxx,(r2).xywx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r3).yyyy)*((C_cb0[152]).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue63.z;
vec4 nativeValue64=((r1).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r1).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r1).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.y=nativeValue66.y;
vec4 nativeValue67=-((r0).yyyy);r2.w=nativeValue67.w;
vec4 nativeValue68=((r1).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue69.w;
vec4 nativeValue70=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r5.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r2).zxyz,-((r5).xyzx));r5.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue77.y;
vec4 nativeValue78=sqrt((r0).yyyy);r1.w=nativeValue78.w;
uint nativeUavAddress79=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r6).xyzw;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue80.yzw;
uint nativeUavAddress81=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r1).xyzw;
uint nativeUavAddress82=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r3).xyzw;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue83.w;
uint nativeUavAddress84=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
