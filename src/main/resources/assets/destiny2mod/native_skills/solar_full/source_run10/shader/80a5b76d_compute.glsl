#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[160];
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
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).yyyy);r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*(uintBitsToFloat(uvec4(0x401b9614u,0x401b9614u,0x401b9614u,0x401b9614u)));r5.x=nativeValue14.x;
vec4 nativeValue15=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f33ad9fu,0x3f33ad9fu,0x3f33ad9fu,0x3f33ad9fu)),uintBitsToFloat(uvec4(0xc008817cu,0xc008817cu,0xc008817cu,0xc008817cu)));r5.y=nativeValue15.y;
vec4 nativeValue16=((r0).wwww)*((r0).wwww);r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat(fma((r5).yyyy,(r0).wwww,(r5).xxxx));r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).yyyy)+((r1).wwww);r5.w=nativeValue19.w;
vec4 nativeValue20=((r3).xyzx)+(-((C_cb0[6]).xyzx));r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3fd55555u,0x3fd55555u,0x3fd55555u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r6).xyzx,uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x00000000u)),(r1).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=(-((r3).yxyy))+((C_cb0[147]).yxyy);r7.xy=nativeValue31.xy;
vec4 nativeValue32=((r7).xyxx)*((C_cb0[147]).wzww);r7.xy=nativeValue32.xy;
vec4 nativeValue33=textureLod(C_t2_s2,((r7).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=textureLod(C_t3_s2,((r7).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=sourceMax((r7).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r8).xyzw)/((r0).yyyy);r8.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r7).yyyy)/((r0).yyyy);r0.y=nativeValue37.y;
vec4 nativeValue38=(-((r3).xxyz))+((r8).xxyz);r7.yzw=nativeValue38.yzw;
vec4 nativeValue39=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r1.w=nativeValue39.w;
vec4 nativeValue40=sqrt((r1).wwww);r1.w=nativeValue40.w;
vec4 nativeValue41=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue41.w;
vec4 nativeValue42=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r6.w=nativeValue42.w;
vec4 nativeValue43=((r1).wwww)/((r6).wwww);r6.w=nativeValue43.w;
vec4 nativeValue44=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue44.w;
vec4 nativeValue45=(-((r6).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue45.w;
vec4 nativeValue46=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.y=nativeValue46.y;
vec4 nativeValue47=log2((r6).wwww);r6.w=nativeValue47.w;
vec4 nativeValue48=((r0).yyyy)*((r6).wwww);r0.y=nativeValue48.y;
vec4 nativeValue49=exp2((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)*((r7).xxxx);r0.y=nativeValue50.y;
vec4 nativeValue51=((r7).yzwy)/((r1).wwww);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r0).yyyy)*((r7).xyzx);r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=(-((r6).xyzx))+((r1).xyzx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r6).xyzx);r1.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r0).wwww)*((C_cb0[158]).xyzx);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r6).xyzx,(C_cb0[157]).xxxx,(r1).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[159]).xxxx));r0.y=nativeValue59.y;
vec4 nativeValue60=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=((r0).yyyy)*((r1).xyzx);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r5).xyzx,(C_cb0[141]).xxxx,(r3).xyzx);r3.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r3).wwww)*((C_cb0[159]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue64.x;
uint nativeUavAddress65=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r5).xyzw;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue66.yzw;
uint nativeUavAddress67=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r3).xyzw;
uint nativeUavAddress68=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r4).xyzw;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue69.zw;
uint nativeUavAddress70=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
