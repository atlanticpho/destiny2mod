#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[149];
uniform vec4 C_cb9[32];
uniform vec4 C_cb10[1];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
layout(std430,binding=1)writeonly buffer OriginalUav_u1{vec4 nativeU_u1[];};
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
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))+((C_cb10[0]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).yyyy));r0.y=nativeValue13.y;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((C_cb0[23]).xxxx));r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r0).wwww))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue15.y;
vec4 nativeValue16=((C_cb0[22]).xxxx)/((r4).zzzz);r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat((r1).wwww);r5.x=nativeValue17.x;
vec4 nativeValue18=fma((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ff85786u,0xbd750f41u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0385786u,0x3f800000u,0x00000000u)));r5.yz=nativeValue18.yz;
vec4 nativeValue19=((r5).xxxx)*((r5).xxxx);r5.x=nativeValue19.x;
vec4 nativeValue20=fma((r5).yyyy,(r5).xxxx,(r5).zzzz);r5.x=nativeValue20.x;
vec4 nativeValue21=sourceMax((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.x=nativeValue21.x;
vec4 nativeValue22=((r5).xxxx)*(uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r5.x=nativeValue22.x;
vec4 nativeValue23=((r0).wwww)+((r1).wwww);r6.w=nativeValue23.w;
vec4 nativeValue24=((C_cb0[26]).xxyz)*((C_cb9[int(floatBitsToInt(r0).y)+0]).yyyy);r5.yzw=nativeValue24.yzw;
vec4 nativeValue25=fma((C_cb0[25]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).xxxx,(r5).yyzw);r5.yzw=nativeValue25.yzw;
vec4 nativeValue26=fma((C_cb0[27]).xxyz,(C_cb9[int(floatBitsToInt(r0).y)+0]).zzzz,(r5).yyzw);r5.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r5).yyzw)+((C_cb0[28]).xxyz);r5.yzw=nativeValue27.yzw;
vec4 nativeValue28=(-((r3).xxyz))+((r5).yyzw);r5.yzw=nativeValue28.yzw;
vec4 nativeValue29=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r0.y=nativeValue29.y;
vec4 nativeValue30=sqrt((r0).yyyy);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue31.w;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x42200000u,0x42200000u,0x42200000u,0x42200000u)))*((C_cb0[22]).xxxx);r1.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r5).yyzw);r5.yzw=nativeValue34.yzw;
vec4 nativeValue35=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).yyyy)))+(floatBitsToUint((r0).wwww)));r0.y=nativeValue37.y;
vec4 nativeValue38=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))));r0.y=nativeValue38.y;
vec4 nativeValue39=((r0).yyyy)*((r5).yyzw);r5.yzw=nativeValue39.yzw;
vec4 nativeValue40=fma((r5).yzwy,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r3).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3ccccccdu,0x3ccccccdu,0x3ccccccdu)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue41.yzw;
vec4 nativeValue42=textureLod(C_t1_s1,((r5).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r5.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r5).xxxx)*((r5).yzwy);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=(-((r3).yyyx))+((C_cb0[137]).yyyx);r0.yw=nativeValue46.yw;
vec4 nativeValue47=((r0).yyyw)*((C_cb0[137]).wwwz);r0.yw=nativeValue47.yw;
vec4 nativeValue48=textureLod(C_t2_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=textureLod(C_t3_s2,((r0).ywyy).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=sourceMax((r7).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue50.y;
vec4 nativeValue51=((r5).xyzw)/((r0).yyyy);r5.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r7).yyyy)/((r0).yyyy);r0.y=nativeValue52.y;
vec4 nativeValue53=(-((r3).xyzx))+((r5).xyzx);r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue54.w;
vec4 nativeValue55=sqrt((r0).wwww);r0.w=nativeValue55.w;
vec4 nativeValue56=sourceMax((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x358637bdu)));r0.yw=nativeValue56.yw;
vec4 nativeValue57=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue57.w;
vec4 nativeValue58=((r0).wwww)/((r1).wwww);r1.w=nativeValue58.w;
vec4 nativeValue59=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue59.w;
vec4 nativeValue60=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue60.w;
vec4 nativeValue61=log2((r1).wwww);r1.w=nativeValue61.w;
vec4 nativeValue62=((r0).yyyy)*((r1).wwww);r0.y=nativeValue62.y;
vec4 nativeValue63=exp2((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue64.y;
vec4 nativeValue65=((r5).xyzx)/((r0).wwww);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).yyyy)*((r5).xyzx);r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=sourceSat((C_cb0[148]).xxxx);r0.y=nativeValue68.y;
vec4 nativeValue69=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue69.y;
vec4 nativeValue70=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r6).xyzx,(C_cb0[134]).xxxx,(r3).xyzx);r3.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r3).wwww)*((C_cb0[148]).xxxx);r0.y=nativeValue72.y;
vec4 nativeValue73=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue73.x;
uint nativeUavAddress74=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r6).xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue75.yzw;
uint nativeUavAddress76=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r3).xyzw;
uint nativeUavAddress77=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r4).xyzw;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue78.zw;
uint nativeUavAddress79=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress79<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress79]=(r2).xyww;
uint nativeUavAddress80=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress80<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress80]=(r6).xyzw;
uint nativeUavAddress81=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress81<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress81]=(r3).xyzw;
uint nativeUavAddress82=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress82<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress82]=(r4).xyzw;
uint nativeUavAddress83=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress83<uint(nativeU_u1.length()))nativeU_u1[nativeUavAddress83]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
