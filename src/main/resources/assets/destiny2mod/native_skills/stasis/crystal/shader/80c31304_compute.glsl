#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[151];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r1).wwww)).xyzw;r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.y=nativeValue14.y;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r5).xyxx));r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue16.x;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r3).wwww);r5.y=nativeValue17.y;
vec4 nativeValue18=sourceSat((r1).yyyy);r5.z=nativeValue18.z;
vec4 nativeValue19=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3fcf52ebu,0x3f28aea7u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3eaea2b1u,0x00000000u,0x00000000u)));r6.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3eb5c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r7).xyzx);r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r6).xxxy)*((r7).xxxy);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r5.zw=nativeValue27.zw;
vec4 nativeValue28=((r5).wwww)+((r5).zzzz);r5.z=nativeValue28.z;
vec4 nativeValue29=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue29.z;
vec4 nativeValue30=fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz);r5.z=nativeValue30.z;
vec4 nativeValue31=sourceMin((r5).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue31.z;
vec4 nativeValue32=fma((r5).zzzz,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue32.z;
vec4 nativeValue33=((r2).wwww)+((r5).yyyy);r6.w=nativeValue33.w;
vec4 nativeValue34=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r7).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3e800000u,0x3e800000u)),(r0).yyzw);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=(-((r2).yyyx))+((C_cb0[139]).yyyx);r5.yw=nativeValue39.yw;
vec4 nativeValue40=((r5).yyyw)*((C_cb0[139]).wwwz);r5.yw=nativeValue40.yw;
vec4 nativeValue41=textureLod(C_t2_s2,((r5).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=textureLod(C_t3_s2,((r5).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=sourceMax((r8).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.w=nativeValue43.w;
vec4 nativeValue44=((r7).xyzw)/((r2).wwww);r7.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r8).yyyy)/((r2).wwww);r2.w=nativeValue45.w;
vec4 nativeValue46=(-((r2).xyzx))+((r7).xyzx);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r5.y=nativeValue47.y;
vec4 nativeValue48=sqrt((r5).yyyy);r5.y=nativeValue48.y;
vec4 nativeValue49=sourceMax((r5).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r5.y=nativeValue49.y;
vec4 nativeValue50=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r5.w=nativeValue50.w;
vec4 nativeValue51=((r5).yyyy)/((r5).wwww);r5.w=nativeValue51.w;
vec4 nativeValue52=sourceMin((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue52.w;
vec4 nativeValue53=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue53.w;
vec4 nativeValue54=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r2.w=nativeValue54.w;
vec4 nativeValue55=log2((r5).wwww);r5.w=nativeValue55.w;
vec4 nativeValue56=((r2).wwww)*((r5).wwww);r2.w=nativeValue56.w;
vec4 nativeValue57=exp2((r2).wwww);r2.w=nativeValue57.w;
vec4 nativeValue58=((r2).wwww)*((r8).xxxx);r2.w=nativeValue58.w;
vec4 nativeValue59=((r7).xyzx)/((r5).yyyy);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).wwww)*((r7).xyzx);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r7).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),(r0).yyzw);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((C_cb0[148]).xxxx)*((C_cb0[149]).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r7).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),(r0).yyzw);r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=sourceSat(((r5).zzzz)*((C_cb0[150]).xxxx));r2.w=nativeValue65.w;
vec4 nativeValue66=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue66.w;
vec4 nativeValue67=((r0).yzwy)*((r2).wwww);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r7).xyzx,(C_cb0[137]).xxxx,(r2).xyzx);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=sourceSat((uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb0[150]).xxxx));r0.y=nativeValue69.y;
vec4 nativeValue70=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)*((r3).xxxx);r3.x=nativeValue71.x;
vec4 nativeValue72=((r3).xxxx)*((C_cb0[150]).xxxx);r0.y=nativeValue72.y;
vec4 nativeValue73=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).yyyy);r3.y=nativeValue73.y;
vec4 nativeValue74=((r6).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx));r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=fma((r6).yzxy,-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz),-((r0).yzwy));r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r6).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz));r0.y=nativeValue76.y;
vec4 nativeValue77=-((r0).yyyy);r2.w=nativeValue77.w;
vec4 nativeValue78=((r6).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r8.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue79.w;
vec4 nativeValue80=((r2).xyzw)+((r8).xyzw);r2.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r2).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=fma((r2).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue84.yzw;
vec4 nativeValue85=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xxyz);r0.yzw=nativeValue85.yzw;
vec4 nativeValue86=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue86.yzw;
vec4 nativeValue87=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue87.y;
vec4 nativeValue88=sqrt((r0).yyyy);r7.w=nativeValue88.w;
vec4 nativeValue89=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue89.x;
uint nativeUavAddress90=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress90<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress90]=(r7).xyzw;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue91.xyzw;
uint nativeUavAddress92=(floatBitsToUint((r2).xxxx)).x;
if(nativeUavAddress92<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress92]=(r6).xyzw;
uint nativeUavAddress93=(floatBitsToUint((r2).yyyy)).x;
if(nativeUavAddress93<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress93]=(r3).xyzw;
uint nativeUavAddress94=(floatBitsToUint((r2).zzzz)).x;
if(nativeUavAddress94<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress94]=(r4).xyzw;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue95.w;
uint nativeUavAddress96=(floatBitsToUint((r2).wwww)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r1).xyzw;
}
return;
}

void main(){d2SourceCompute();}
