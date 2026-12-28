#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[160];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[3];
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue7.yz;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[2]).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat((r1).wwww);r0.z=nativeValue12.z;
vec4 nativeValue13=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbc3b05fbu,0x3f38d888u,0x41685c50u,0x444af560u)),uintBitsToFloat(uvec4(0x3f24638du,0xbea89f41u,0xc203c918u,0xc5115240u)));r4.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3edecf85u,0x41d0b750u,0x450aee00u)),uintBitsToFloat(uvec4(0x00000000u,0xbd8698bbu,0xc0d901c1u,0xc4312778u)));r5.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4184a74au,0x4184a74au,0x4184a74au,0x4184a74au)),uintBitsToFloat(uvec4(0xc1794e94u,0xc1794e94u,0xc1794e94u,0xc1794e94u)));r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).zzzz)*((r0).zzzz);r6.x=nativeValue16.x;
vec4 nativeValue17=fma((r4).xyzw,(r6).xxxx,(r5).xyzw);r4.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x3ed55561u,0x3f400000u,0x3f749f51u))))*0xffffffffu);r5.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r5).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r5.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3f7e93e2u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r6.xy=nativeValue20.xy;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r6).xxyx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)))));r6.yz=nativeValue21.yz;
vec4 nativeValue22=((r5).yzwy)+((r5).xyzx);r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r5).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r5).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r6).zzzz)+((r6).yzyy);r5.xy=nativeValue27.xy;
vec4 nativeValue28=((r5).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r5.xy=nativeValue28.xy;
vec4 nativeValue29=((r5).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue29.xy;
vec4 nativeValue30=fract((r5).xyxx);r5.xy=nativeValue30.xy;
vec4 nativeValue31=((r0).wwww)*((r5).xxxx);r0.z=nativeValue31.z;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r0.w=nativeValue32.w;
vec4 nativeValue33=((r4).xyxx)*((r0).wwww);r4.xy=nativeValue33.xy;
vec4 nativeValue34=((r0).zzzz)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue34.z;
vec4 nativeValue35=((r4).yyyy)+((r4).xxxx);r4.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).wwww,(r4).zzzz,(r4).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=fma((r4).wwww,(r5).wwww,(r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=fma((r5).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=fma((r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(mix((r0).wwww,(r0).zzzz,notEqual(floatBitsToUint((r6).xxxx),uvec4(0u))));r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x3f333333u)));r0.z=nativeValue41.z;
vec4 nativeValue42=((r1).wwww)+((C_cb0[22]).xxxx);r4.w=nativeValue42.w;
vec4 nativeValue43=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).xyzx);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r5).xyzx)+((C_cb0[28]).xyzx);r5.xyz=nativeValue46.xyz;
vec4 nativeValue47=(-((r2).xyzx))+((r5).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue48.y;
vec4 nativeValue49=sqrt((r0).yyyy);r0.w=nativeValue49.w;
vec4 nativeValue50=((r0).wwww)+(-((C_cb0[10]).yyyy));r0.w=nativeValue50.w;
vec4 nativeValue51=inversesqrt((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue53.y;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue54.w;
vec4 nativeValue55=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue55.y;
vec4 nativeValue56=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue56.y;
vec4 nativeValue57=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=(-((r2).yyyx))+((C_cb0[147]).yyyx);r0.yw=nativeValue64.yw;
vec4 nativeValue65=((r0).yyyw)*((C_cb0[147]).wwwz);r0.yw=nativeValue65.yw;
vec4 nativeValue66=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=textureLod(C_t3_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=sourceMax((r7).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue68.y;
vec4 nativeValue69=((r6).xyzw)/((r0).yyyy);r6.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r7).yyyy)/((r0).yyyy);r0.y=nativeValue70.y;
vec4 nativeValue71=(-((r2).xyzx))+((r6).xyzx);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.w=nativeValue72.w;
vec4 nativeValue73=sqrt((r0).wwww);r0.w=nativeValue73.w;
vec4 nativeValue74=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue74.yw;
vec4 nativeValue75=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue75.w;
vec4 nativeValue76=((r0).wwww)/((r1).wwww);r1.w=nativeValue76.w;
vec4 nativeValue77=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue77.w;
vec4 nativeValue78=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue78.w;
vec4 nativeValue79=log2((r1).wwww);r1.w=nativeValue79.w;
vec4 nativeValue80=((r0).yyyy)*((r1).wwww);r0.y=nativeValue80.y;
vec4 nativeValue81=exp2((r0).yyyy);r0.y=nativeValue81.y;
vec4 nativeValue82=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue82.y;
vec4 nativeValue83=((r6).xyzx)/((r0).wwww);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue86.xyz;
vec4 nativeValue87=(-((r5).xyzx))+((r1).xyzx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r0).zzzz,(r1).xxyz,(r5).xxyz);r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=sourceSat((uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)))*((C_cb0[159]).xxxx));r1.x=nativeValue89.x;
vec4 nativeValue90=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue90.x;
vec4 nativeValue91=((r0).yzwy)*((r1).xxxx);r4.xyz=nativeValue91.xyz;
vec4 nativeValue92=fma((r4).xyzx,(C_cb0[139]).xxxx,(r2).xyzx);r2.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r2).wwww)*((C_cb0[159]).xxxx);r0.y=nativeValue93.y;
vec4 nativeValue94=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r3).xxxx);r3.x=nativeValue94.x;
vec4 nativeValue95=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue95.x;
uint nativeUavAddress96=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress96<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress96]=(r4).xyzw;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u)))));r0.yz=nativeValue97.yz;
uint nativeUavAddress98=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress98<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress98]=(r2).xyzw;
uint nativeUavAddress99=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r3).xyzw;
}
return;
}

void main(){d2SourceCompute();}
