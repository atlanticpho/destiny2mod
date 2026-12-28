#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[165];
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
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyw=nativeValue10.xyw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceSat((r2).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*(uintBitsToFloat(uvec4(0x401b9614u,0x401b9614u,0x401b9614u,0x401b9614u)));r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f33ad9fu,0x3f33ad9fu,0x3f33ad9fu,0x3f33ad9fu)),uintBitsToFloat(uvec4(0xc008817cu,0xc008817cu,0xc008817cu,0xc008817cu)));r5.x=nativeValue14.x;
vec4 nativeValue15=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r5).xxxx,(r0).yyyy,(r0).wwww));r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.y=nativeValue17.y;
vec4 nativeValue18=((r1).wwww)+((C_cb0[22]).xxxx);r5.w=nativeValue18.w;
vec4 nativeValue19=((r3).xyzx)+(-((C_cb0[2]).xyzx));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r6).xyzx,uintBitsToFloat(uvec4(0x3fd55555u,0x3fd55555u,0x3fd55555u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=textureLod(C_t1_s1,((r6).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r6).xyzx)*((C_cb0[22]).xxxx);r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r6).xyzx,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x00000000u)),(r1).xyzx);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue25.xyz;
vec4 nativeValue26=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=(-((r3).yxyy))+((C_cb0[152]).yxyy);r7.xy=nativeValue30.xy;
vec4 nativeValue31=((r7).xyxx)*((C_cb0[152]).wzww);r7.xy=nativeValue31.xy;
vec4 nativeValue32=textureLod(C_t2_s2,((r7).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=textureLod(C_t3_s2,((r7).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xzwy;r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=sourceMax((r7).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r8).xyzw)/((r0).wwww);r8.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r7).yyyy)/((r0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=(-((r3).xxyz))+((r8).xxyz);r7.yzw=nativeValue37.yzw;
vec4 nativeValue38=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r1.w=nativeValue38.w;
vec4 nativeValue39=sqrt((r1).wwww);r1.w=nativeValue39.w;
vec4 nativeValue40=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r1.w=nativeValue40.w;
vec4 nativeValue41=sourceMax((r8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r6.w=nativeValue41.w;
vec4 nativeValue42=((r1).wwww)/((r6).wwww);r6.w=nativeValue42.w;
vec4 nativeValue43=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue43.w;
vec4 nativeValue44=(-((r6).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue44.w;
vec4 nativeValue45=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu)));r0.w=nativeValue45.w;
vec4 nativeValue46=log2((r6).wwww);r6.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*((r6).wwww);r0.w=nativeValue47.w;
vec4 nativeValue48=exp2((r0).wwww);r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).wwww)*((r7).xxxx);r0.w=nativeValue49.w;
vec4 nativeValue50=((r7).yzwy)/((r1).wwww);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r0).wwww)*((r7).xyzx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r7).xyzx)*((C_cb0[22]).xxxx);r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=(-((r6).xyzx))+((r1).xyzx);r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r6).xyzx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r0).yyyy)*((C_cb0[163]).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r6).xyzx,(C_cb0[162]).xxxx,(r1).xyzx);r1.xyz=nativeValue57.xyz;
vec4 nativeValue58=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[164]).xxxx));r0.y=nativeValue58.y;
vec4 nativeValue59=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((r1).xyzx);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r5).xyzx,(C_cb0[146]).xxxx,(r3).xyzx);r3.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r3).wwww)*((C_cb0[164]).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue63.x;
uint nativeUavAddress64=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress64<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress64]=(r5).xyzw;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue65.yzw;
uint nativeUavAddress66=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress66<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress66]=(r3).xyzw;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue67.z;
uint nativeUavAddress68=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r4).xyzw;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue69.w;
uint nativeUavAddress70=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress70<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress70]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
