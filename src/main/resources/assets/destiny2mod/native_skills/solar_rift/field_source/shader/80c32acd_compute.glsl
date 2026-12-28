#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[155];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[4];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler2D C_t1_s2;
uniform sampler2D C_t2_s2;
uniform sampler3D C_t3_s1;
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
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[3]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=((C_cb0[22]).xxxx)/((r4).zzzz);r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat((r1).wwww);r5.x=nativeValue15.x;
vec4 nativeValue16=((r5).xxxx)*(uintBitsToFloat(uvec4(0x403d6341u,0x403d6341u,0x403d6341u,0x403d6341u)));r5.y=nativeValue16.y;
vec4 nativeValue17=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc031eefeu,0xbfeb9536u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf0cd0ffu,0x3f800000u)));r5.zw=nativeValue17.zw;
vec4 nativeValue18=((r5).xxxx)*((r5).xxxx);r6.x=nativeValue18.x;
vec4 nativeValue19=fma((r5).zzzz,(r6).xxxx,(r5).yyyy);r5.y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f088883u,0x3f800000u,0x3f0b17dfu))))*0xffffffffu);r6.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue21.xyw;
vec4 nativeValue22=((r7).ywwy)+((r7).xywx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=fract((r6).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r5).yyyy)*((r6).xxxx);r6.x=nativeValue26.x;
vec4 nativeValue27=((r6).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue27.xy;
vec4 nativeValue28=((r5).yyyy)+((r5).xxxx);r5.x=nativeValue28.x;
vec4 nativeValue29=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r5).xxxx);r5.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r5).xxxx));r5.x=nativeValue30.x;
vec4 nativeValue31=fma((r5).xxxx,uintBitsToFloat(uvec4(0x41c80000u,0x41c80000u,0x41c80000u,0x41c80000u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r5.x=nativeValue31.x;
vec4 nativeValue32=mix(uintBitsToFloat(uvec4(0x3f000008u,0x3f000008u,0x3f000008u,0x3f000008u)),uintBitsToFloat(uvec4(0x35000000u,0x35000000u,0x35000000u,0x35000000u)),notEqual(floatBitsToUint((r6).wwww),uvec4(0u)));r5.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(vec4(dot(((r5).yyyy).xy,((r5).wwww).xy)));r5.y=nativeValue33.y;
vec4 nativeValue34=fma((r5).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue34.y;
vec4 nativeValue35=((r0).wwww)+((r1).wwww);r6.w=nativeValue35.w;
vec4 nativeValue36=((C_cb0[26]).xyzx)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((C_cb0[25]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r7).xyzx);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((C_cb0[27]).xyzx,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r7).xyzx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r7).xyzx)+((C_cb0[28]).xyzx);r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=(-((r3).xyzx))+((r7).xyzx);r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r5).xxxx)*((C_cb0[22]).xxxx);r0.y=nativeValue41.y;
vec4 nativeValue42=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue42.w;
vec4 nativeValue43=inversesqrt((r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*((r7).xxyz);r5.xzw=nativeValue44.xzw;
vec4 nativeValue45=fma((r5).xxzw,(r0).yyyy,(r1).xxyz);r5.xzw=nativeValue45.xzw;
vec4 nativeValue46=(-((r3).yyyx))+((C_cb0[140]).yyyx);r0.yw=nativeValue46.yw;
vec4 nativeValue47=((r0).yyyw)*((C_cb0[140]).wwwz);r0.yw=nativeValue47.yw;
vec4 nativeValue48=textureLod(C_t1_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r8.xyz=nativeValue49.xyz;
vec4 nativeValue50=sourceMax((r8).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue50.y;
vec4 nativeValue51=((r7).xyzw)/((r0).yyyy);r7.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r8).yyyy)/((r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=(-((r3).xyzx))+((r7).xyzx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.w=nativeValue54.w;
vec4 nativeValue55=sqrt((r0).wwww);r0.w=nativeValue55.w;
vec4 nativeValue56=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue56.yw;
vec4 nativeValue57=sourceMax((r7).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue57.w;
vec4 nativeValue58=((r0).wwww)/((r1).wwww);r1.w=nativeValue58.w;
vec4 nativeValue59=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue59.w;
vec4 nativeValue60=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue60.w;
vec4 nativeValue61=log2((r1).wwww);r1.w=nativeValue61.w;
vec4 nativeValue62=((r0).yyyy)*((r1).wwww);r0.y=nativeValue62.y;
vec4 nativeValue63=exp2((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*((r8).xxxx);r0.y=nativeValue64.y;
vec4 nativeValue65=((r7).xyzx)/((r0).wwww);r7.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).xyzx)*((C_cb0[7]).yyyy);r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r7).xxyz,(C_cb0[22]).xxxx,(r5).xxzw);r5.xzw=nativeValue68.xzw;
vec4 nativeValue69=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r7).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue73.xyz;
vec4 nativeValue74=(-((r5).xzwx))+((r1).xyzx);r1.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r5).yyyy,(r1).xyzx,(r5).xzwx);r1.xyz=nativeValue75.xyz;
vec4 nativeValue76=sourceSat((C_cb0[154]).xxxx);r0.y=nativeValue76.y;
vec4 nativeValue77=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue77.y;
vec4 nativeValue78=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r6).xyzx,(C_cb0[135]).xxxx,(r3).xyzx);r3.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r3).wwww)*((C_cb0[154]).xxxx);r0.y=nativeValue80.y;
vec4 nativeValue81=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue81.x;
uint nativeUavAddress82=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r6).xyzw;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue83.yzw;
uint nativeUavAddress84=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r3).xyzw;
uint nativeUavAddress85=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress85<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress85]=(r4).xyzw;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue86.zw;
uint nativeUavAddress87=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress87<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress87]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
