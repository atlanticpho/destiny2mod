#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[185];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xyxx)));r0.xy=nativeValue6.xy;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,uintBitsToFloat(uvec4(0x3dccccd0u,0xbdcccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f666666u,0x3dcccccdu,0x00000000u,0x00000000u)));r5.xy=nativeValue14.xy;
vec4 nativeValue15=((r0).yyyy)+((r1).wwww);r6.w=nativeValue15.w;
vec4 nativeValue16=((r3).xyzx)+(-((C_cb0[3]).xyzx));r7.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3fd55555u,0x3fd55555u,0x3fd55555u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue17.xyz;
vec4 nativeValue18=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x00000000u)),(r1).xyzx);r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r8).xyzx)*((C_cb0[22]).xxxx);r8.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(r1).xyzx);r8.xyz=nativeValue26.xyz;
vec4 nativeValue27=(-((r3).yyyx))+((C_cb0[167]).yyyx);r0.yw=nativeValue27.yw;
vec4 nativeValue28=((r0).yyyw)*((C_cb0[167]).wwwz);r0.yw=nativeValue28.yw;
vec4 nativeValue29=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=textureLod(C_t3_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r10.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceMax((r10).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue31.y;
vec4 nativeValue32=((r9).xyzw)/((r0).yyyy);r9.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r10).yyyy)/((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=(-((r3).xyzx))+((r9).xyzx);r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue35.w;
vec4 nativeValue36=sqrt((r0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue37.yw;
vec4 nativeValue38=sourceMax((r9).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)/((r1).wwww);r1.w=nativeValue39.w;
vec4 nativeValue40=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue40.w;
vec4 nativeValue41=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue41.w;
vec4 nativeValue42=log2((r1).wwww);r1.w=nativeValue42.w;
vec4 nativeValue43=((r0).yyyy)*((r1).wwww);r0.y=nativeValue43.y;
vec4 nativeValue44=exp2((r0).yyyy);r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*((r10).xxxx);r0.y=nativeValue45.y;
vec4 nativeValue46=((r9).xyzx)/((r0).wwww);r9.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).yyyy)*((r9).xyzx);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)));r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+(-((C_cb0[168]).xxxx));r0.y=nativeValue49.y;
vec4 nativeValue50=((C_cb0[22]).xxxx)*((C_cb0[169]).xxxx);r0.w=nativeValue50.w;
vec4 nativeValue51=log2((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*((r0).wwww);r0.y=nativeValue52.y;
vec4 nativeValue53=exp2((r0).yyyy);r0.y=nativeValue53.y;
vec4 nativeValue54=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue54.y;
vec4 nativeValue55=fma(-((r9).xyzx),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r0).yyyy,(r8).xyzx,(r10).xyzx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=(-((r7).xyzx))+((r8).xyzx);r8.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r7).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)))*((C_cb0[26]).xyzx);r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((C_cb0[25]).xxyz,(r5).xxxx,(r8).xxyz);r5.xzw=nativeValue60.xzw;
vec4 nativeValue61=fma((C_cb0[27]).xyzx,(r5).yyyy,(r5).xzwx);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue62.y;
vec4 nativeValue63=inversesqrt((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r5).xyzx)*((C_cb0[22]).xxxx);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r5).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=(-((r7).xyzx))+((r1).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((C_cb0[5]).zzzz,(r1).xyzx,(r7).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[184]).xxxx));r0.y=nativeValue69.y;
vec4 nativeValue70=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r6).xyzx,(C_cb0[161]).xxxx,(r3).xyzx);r3.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r3).wwww)*((C_cb0[184]).xxxx);r0.y=nativeValue73.y;
vec4 nativeValue74=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue74.x;
uint nativeUavAddress75=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress75<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress75]=(r6).xyzw;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue76.yzw;
uint nativeUavAddress77=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r3).xyzw;
uint nativeUavAddress78=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r4).xyzw;
uint nativeUavAddress79=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
