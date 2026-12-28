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
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).wxyz;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000001u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).wxyz;r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[1]).xxxx);r5.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((C_cb0[23]).xxxx,(C_cb0[24]).xxxx))*0xffffffffu);r5.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((C_cb0[23]).xxxx)));r5.y=nativeValue14.y;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r5).xyxx));r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r5).yyyy))+(floatBitsToUint((r5).xxxx)));r5.x=nativeValue16.x;
vec4 nativeValue17=((C_cb0[22]).xxxx)/((r4).xxxx);r5.y=nativeValue17.y;
vec4 nativeValue18=sourceSat((r2).wwzz);r6.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=fma((r6).xyzw,uintBitsToFloat(uvec4(0x3f235665u,0x40260dd8u,0x3fcf52ebu,0x3f28aea7u)),uintBitsToFloat(uvec4(0x00000000u,0xbfcc1bb0u,0x00000000u,0x3eaea2b1u)));r7.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f50a3d7u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r8.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r8).ywwy)+((r8).xywx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r6).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r7).xxxy)*((r6).xxxy);r5.zw=nativeValue26.zw;
vec4 nativeValue27=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r5.zw=nativeValue27.zw;
vec4 nativeValue28=((r5).wwww)+((r5).zzzz);r5.z=nativeValue28.z;
vec4 nativeValue29=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).zzzz);r5.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).zzzz));r5.z=nativeValue30.z;
vec4 nativeValue31=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r5.z=nativeValue31.z;
vec4 nativeValue32=sourceSat((r1).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue33.x;
vec4 nativeValue34=fma((r1).xxxx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r1.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(uvec4(greaterThanEqual((r6).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3eb5c28fu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue36.xyw;
vec4 nativeValue37=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=fract((r6).xyzx);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r7).zwzz)*((r6).xyxx);r6.xy=nativeValue41.xy;
vec4 nativeValue42=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r6.xy=nativeValue42.xy;
vec4 nativeValue43=((r6).yyyy)+((r6).xxxx);r5.w=nativeValue43.w;
vec4 nativeValue44=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).wwww);r5.w=nativeValue44.w;
vec4 nativeValue45=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).wwww);r5.w=nativeValue45.w;
vec4 nativeValue46=sourceMin((r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue46.w;
vec4 nativeValue47=fma((r5).wwww,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue47.w;
vec4 nativeValue48=((r3).xxxx)+((r5).yyyy);r3.x=nativeValue48.x;
vec4 nativeValue49=((r4).xxxx)*((r3).xxxx);r6.w=nativeValue49.w;
vec4 nativeValue50=fma((r0).yzwy,uintBitsToFloat(uvec4(0x3e2aaaabu,0x3e2aaaabu,0x3e2aaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r1).xxxx)*((r7).xyzx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r7).xyzx,(C_cb0[22]).xxxx,(r1).yzwy);r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=(-((r0).zyzz))+((C_cb0[139]).yxyy);r7.xy=nativeValue55.xy;
vec4 nativeValue56=((r7).xyxx)*((C_cb0[139]).wzww);r7.xy=nativeValue56.xy;
vec4 nativeValue57=textureLod(C_t2_s2,((r7).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=textureLod(C_t3_s2,((r7).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=sourceMax((r7).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue59.w;
vec4 nativeValue60=((r8).xyzw)/((r1).wwww);r8.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r7).yyyy)/((r1).wwww);r1.w=nativeValue61.w;
vec4 nativeValue62=(-((r0).yyzw))+((r8).xxyz);r7.yzw=nativeValue62.yzw;
vec4 nativeValue63=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r5.y=nativeValue63.y;
vec4 nativeValue64=sqrt((r5).yyyy);r5.y=nativeValue64.y;
vec4 nativeValue65=sourceMax((r5).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r5.y=nativeValue65.y;
vec4 nativeValue66=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r8.x=nativeValue66.x;
vec4 nativeValue67=((r5).yyyy)/((r8).xxxx);r8.x=nativeValue67.x;
vec4 nativeValue68=sourceMin((r8).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue68.x;
vec4 nativeValue69=(-((r8).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue69.x;
vec4 nativeValue70=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue70.w;
vec4 nativeValue71=log2((r8).xxxx);r8.x=nativeValue71.x;
vec4 nativeValue72=((r1).wwww)*((r8).xxxx);r1.w=nativeValue72.w;
vec4 nativeValue73=exp2((r1).wwww);r1.w=nativeValue73.w;
vec4 nativeValue74=((r1).wwww)*((r7).xxxx);r1.w=nativeValue74.w;
vec4 nativeValue75=((r7).yzwy)/((r5).yyyy);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r1).wwww)*((r7).xyzx);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r5).zzzz)*((C_cb0[149]).xyzx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r7).xyzx,(C_cb0[148]).xxxx,(r1).xyzx);r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=sourceSat(((r5).wwww)*((C_cb0[150]).xxxx));r1.w=nativeValue81.w;
vec4 nativeValue82=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue82.w;
vec4 nativeValue83=((r1).wwww)*((r1).xyzx);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r6).xyzx,(C_cb0[137]).xxxx,(r0).yzwy);r1.xyz=nativeValue84.xyz;
vec4 nativeValue85=sourceSat((uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))*((C_cb0[150]).xxxx));r0.y=nativeValue85.y;
vec4 nativeValue86=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue86.y;
vec4 nativeValue87=((r0).yyyy)*((r3).yyyy);r3.y=nativeValue87.y;
vec4 nativeValue88=((r3).yyyy)*((C_cb0[150]).xxxx);r0.y=nativeValue88.y;
vec4 nativeValue89=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).zzzz);r3.z=nativeValue89.z;
vec4 nativeValue90=((r1).zzxy)*(-((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx));r0.yzw=nativeValue90.yzw;
vec4 nativeValue91=fma((r1).yzxy,-((C_cb9[int(floatBitsToInt(r5).x)+32]).zxyz),-((r0).yzwy));r7.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r1).xyzx).xyz,(-((C_cb9[int(floatBitsToInt(r5).x)+32]).xyzx)).xyz));r0.y=nativeValue92.y;
vec4 nativeValue93=-((r0).yyyy);r7.w=nativeValue93.w;
vec4 nativeValue94=((r1).xyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww);r8.xyz=nativeValue94.xyz;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r8.w=nativeValue95.w;
vec4 nativeValue96=((r7).xyzw)+((r8).xyzw);r7.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r7).yyzx)*((C_cb9[int(floatBitsToInt(r5).x)+32]).zzxy);r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).yyzx,(r7).zzxy,-((r0).yyzw));r0.yzw=nativeValue98.yzw;
vec4 nativeValue99=fma((C_cb9[int(floatBitsToInt(r5).x)+32]).wwww,(r7).xxyz,(r0).yyzw);r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=fma((r7).wwww,(C_cb9[int(floatBitsToInt(r5).x)+32]).xxyz,(r0).yyzw);r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=((r0).yyzw)+((C_cb9[int(floatBitsToInt(r5).x)+0]).xxyz);r0.yzw=nativeValue101.yzw;
vec4 nativeValue102=((r0).yyzw)+(-((C_cb12[7]).xxyz));r0.yzw=nativeValue102.yzw;
vec4 nativeValue103=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue103.y;
vec4 nativeValue104=sqrt((r0).yyyy);r1.w=nativeValue104.w;
vec4 nativeValue105=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue105.x;
uint nativeUavAddress106=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r6).xyzw;
vec4 nativeValue107=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r5.xyzw=nativeValue107.xyzw;
uint nativeUavAddress108=(floatBitsToUint((r5).xxxx)).x;
if(nativeUavAddress108<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress108]=(r1).xyzw;
uint nativeUavAddress109=(floatBitsToUint((r5).yyyy)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r3).xyzw;
uint nativeUavAddress110=(floatBitsToUint((r5).zzzz)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r4).xyzw;
uint nativeUavAddress111=(floatBitsToUint((r5).wwww)).x;
if(nativeUavAddress111<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress111]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
