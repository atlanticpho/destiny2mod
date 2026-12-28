#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[186];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)+((r1).wwww);r5.w=nativeValue13.w;
vec4 nativeValue14=((r3).xyzx)+(-((C_cb0[5]).xyzx));r6.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3fd55555u,0x3fd55555u,0x3fd55555u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue15.xyz;
vec4 nativeValue16=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x00000000u)),(r1).xyzx);r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r3).xyzx,uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue20.xyz;
vec4 nativeValue21=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r8).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r8).xyzx)*((C_cb0[8]).yyyy);r8.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r8).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=(-((r3).yyyx))+((C_cb0[167]).yyyx);r0.yw=nativeValue25.yw;
vec4 nativeValue26=((r0).yyyw)*((C_cb0[167]).wwwz);r0.yw=nativeValue26.yw;
vec4 nativeValue27=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=textureLod(C_t3_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r11.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceMax((r11).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue29.y;
vec4 nativeValue30=((r10).xyzw)/((r0).yyyy);r10.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r11).yyyy)/((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=(-((r3).xyzx))+((r10).xyzx);r10.xyz=nativeValue32.xyz;
vec4 nativeValue33=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r0.w=nativeValue33.w;
vec4 nativeValue34=sqrt((r0).wwww);r0.w=nativeValue34.w;
vec4 nativeValue35=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue35.yw;
vec4 nativeValue36=sourceMax((r10).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)/((r1).wwww);r1.w=nativeValue37.w;
vec4 nativeValue38=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue38.w;
vec4 nativeValue39=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue39.w;
vec4 nativeValue40=log2((r1).wwww);r1.w=nativeValue40.w;
vec4 nativeValue41=((r0).yyyy)*((r1).wwww);r0.y=nativeValue41.y;
vec4 nativeValue42=exp2((r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).yyyy)*((r11).xxxx);r0.y=nativeValue43.y;
vec4 nativeValue44=((r10).xyzx)/((r0).wwww);r10.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r0).yyyy)*((r10).xyzx);r10.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)));r11.xyz=nativeValue46.xyz;
vec4 nativeValue47=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+(-((C_cb0[168]).xxxx));r0.y=nativeValue47.y;
vec4 nativeValue48=((C_cb0[22]).xxxx)*((C_cb0[169]).xxxx);r0.w=nativeValue48.w;
vec4 nativeValue49=log2((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)*((r0).wwww);r0.y=nativeValue50.y;
vec4 nativeValue51=exp2((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue52.y;
vec4 nativeValue53=fma(-((r10).xyzx),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r9).xyzx);r9.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r0).yyyy,(r9).xyzx,(r11).xyzx);r9.xyz=nativeValue54.xyz;
vec4 nativeValue55=(-((r7).xyzx))+((r9).xyzx);r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r7).xyzx);r7.xyz=nativeValue56.xyz;
vec4 nativeValue57=((C_cb0[8]).xxxx)*((C_cb0[22]).xxxx);r0.w=nativeValue57.w;
vec4 nativeValue58=vec4(dot((-((r3).xyzx)).xyz,(-((r3).xyzx)).xyz));r1.w=nativeValue58.w;
vec4 nativeValue59=inversesqrt((r1).wwww);r1.w=nativeValue59.w;
vec4 nativeValue60=((r1).wwww)*(-((r3).xyzx));r9.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r9).xyzx,(r0).wwww,(r1).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x00000000u)),(r1).xyzx);r6.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r8).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma(-((r10).xyzx),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r0).yyyy,(r1).xyzx,(r11).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=(-((r6).xyzx))+((r1).xyzx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r6).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=(-((r7).xyzx))+((r1).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb0[8]).zzzz,(r1).xyzx,(r7).xyzx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=((C_cb0[183]).xxxx)*((C_cb0[184]).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r6).xyzx,uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue71.xyz;
vec4 nativeValue72=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[185]).xxxx));r0.y=nativeValue72.y;
vec4 nativeValue73=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue73.y;
vec4 nativeValue74=((r0).yyyy)*((r1).xyzx);r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r5).xyzx,(C_cb0[161]).xxxx,(r3).xyzx);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r3).wwww)*((C_cb0[185]).xxxx);r0.y=nativeValue76.y;
vec4 nativeValue77=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue77.x;
uint nativeUavAddress78=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r5).xyzw;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue79.yzw;
uint nativeUavAddress80=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress80<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress80]=(r3).xyzw;
uint nativeUavAddress81=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress81<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress81]=(r4).xyzw;
vec4 nativeValue82=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue82.w;
uint nativeUavAddress83=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress83<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress83]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
