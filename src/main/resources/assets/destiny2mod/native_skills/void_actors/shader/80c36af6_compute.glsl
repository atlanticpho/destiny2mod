#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[174];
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r0).yyyw));r0.yw=nativeValue14.yw;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r1.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((C_cb0[23]).xxxx)));r1.z=nativeValue16.z;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r1).zzzz));r1.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r1).zzzz)));r0.w=nativeValue18.w;
vec4 nativeValue19=((C_cb0[22]).xxxx)/((r3).wwww);r1.z=nativeValue19.z;
vec4 nativeValue20=((r1).zzzz)+((r2).wwww);r5.w=nativeValue20.w;
vec4 nativeValue21=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r6).xyzx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r6).xyzx);r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r6).xyzx)+((C_cb0[28]).xyzx);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=(-((r2).xyzx))+((r6).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.y=nativeValue26.y;
vec4 nativeValue27=sqrt((r0).yyyy);r1.z=nativeValue27.z;
vec4 nativeValue28=((r1).zzzz)+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r1.z=nativeValue28.z;
vec4 nativeValue29=((C_cb0[7]).yyyy)*((C_cb0[22]).xxxx);r2.w=nativeValue29.w;
vec4 nativeValue30=inversesqrt((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).zzzz))*0xffffffffu);r0.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r1).zzzz)));r0.y=nativeValue34.y;
vec4 nativeValue35=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r6).xyzx,(r2).wwww,(r1).xywx);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r6).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=(-((r2).yxyy))+((C_cb0[162]).yxyy);r6.xy=nativeValue43.xy;
vec4 nativeValue44=((r6).xyxx)*((C_cb0[162]).wzww);r6.xy=nativeValue44.xy;
vec4 nativeValue45=textureLod(C_t2_s2,((r6).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=textureLod(C_t3_s2,((r6).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=sourceMax((r6).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue47.y;
vec4 nativeValue48=((r7).xyzw)/((r0).yyyy);r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r6).yyyy)/((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=(-((r2).xxyz))+((r7).xxyz);r6.yzw=nativeValue50.yzw;
vec4 nativeValue51=vec4(dot(((r6).yzwy).xyz,((r6).yzwy).xyz));r1.w=nativeValue51.w;
vec4 nativeValue52=sqrt((r1).wwww);r1.w=nativeValue52.w;
vec4 nativeValue53=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue53.w;
vec4 nativeValue54=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.w=nativeValue54.w;
vec4 nativeValue55=((r1).wwww)/((r2).wwww);r2.w=nativeValue55.w;
vec4 nativeValue56=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue56.w;
vec4 nativeValue57=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue57.w;
vec4 nativeValue58=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue58.y;
vec4 nativeValue59=log2((r2).wwww);r2.w=nativeValue59.w;
vec4 nativeValue60=((r0).yyyy)*((r2).wwww);r0.y=nativeValue60.y;
vec4 nativeValue61=exp2((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*((r6).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=((r6).yzwy)/((r1).wwww);r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r6).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[173]).xxxx));r0.y=nativeValue66.y;
vec4 nativeValue67=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue67.y;
vec4 nativeValue68=((r0).yyyy)*((r1).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r1).xyzx,(C_cb0[159]).xxxx,(r2).xyzx);r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r3).xxxx)*((C_cb0[173]).xxxx);r0.y=nativeValue70.y;
vec4 nativeValue71=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue71.y;
vec4 nativeValue72=((r5).zxyz)*(-((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy));r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r5).yzxy,-((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz),-((r2).xyzx));r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r5).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx)).xyz));r0.y=nativeValue74.y;
vec4 nativeValue75=-((r0).yyyy);r2.w=nativeValue75.w;
vec4 nativeValue76=((r5).xyzx)*((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww);r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue77.w;
vec4 nativeValue78=((r2).xyzw)+((r6).xyzw);r2.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r2).yzxy)*((C_cb9[int(floatBitsToInt(r0).w)+32]).zxyz);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).yzxy,(r2).zxyz,-((r6).xyzx));r6.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb9[int(floatBitsToInt(r0).w)+32]).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r0).w)+32]).xyzx,(r2).xyzx);r2.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r2).xyzx)+((C_cb9[int(floatBitsToInt(r0).w)+0]).xyzx);r2.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r2).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue85.y;
vec4 nativeValue86=sqrt((r0).yyyy);r1.w=nativeValue86.w;
uint nativeUavAddress87=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r1).xyzw;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue88.yzw;
uint nativeUavAddress89=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r5).xyzw;
uint nativeUavAddress90=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r3).xyzw;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue91.yzw;
uint nativeUavAddress92=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
