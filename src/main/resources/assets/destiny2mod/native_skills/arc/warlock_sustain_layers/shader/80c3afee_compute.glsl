#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[91];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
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
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[88]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[89]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r2.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r0).zzzz)).xyzw;r3.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzwx;r4.w=nativeValue11.w;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc1400bbau,0xbdba2e7fu,0x3ec30ea2u,0x00000000u)),uintBitsToFloat(uvec4(0x3fe4c943u,0xbf68ba30u,0xbfaa4178u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*((r5).xxzx);r5.xz=nativeValue15.xz;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0x406bca1du,0x406bca1du,0x406bca1du,0x406bca1du)),(r5).xxxx);r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ebf2581u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue18.xyw;
vec4 nativeValue19=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=fract((r6).xyzx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r0).wwww)*((r6).xxxx);r6.x=nativeValue23.x;
vec4 nativeValue24=((r6).xxxy)*(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x40000000u)));r5.xw=nativeValue24.xw;
vec4 nativeValue25=((r5).wwww)+((r5).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue27.w;
vec4 nativeValue28=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf333333u,0xbf333333u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceSat((r3).wwww);r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe4739f3u,0x419b2574u,0x00000000u,0x424f8348u)),uintBitsToFloat(uvec4(0xbf1e5519u,0xc2620b70u,0x3f800000u,0xc16c2a38u)));r7.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r0).wwww)*((r0).wwww);r5.x=nativeValue31.x;
vec4 nativeValue32=fma((r7).xxxy,(r5).xxxx,(r7).zzzw);r5.xw=nativeValue32.xw;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3f4da73bu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue35.xy;
vec4 nativeValue36=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue36.xy;
vec4 nativeValue37=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue37.xy;
vec4 nativeValue38=fract((r7).xyxx);r7.xy=nativeValue38.xy;
vec4 nativeValue39=((r5).xxxw)*((r7).xxxy);r5.xw=nativeValue39.xw;
vec4 nativeValue40=((r5).xxxw)+((r5).xxxw);r5.xw=nativeValue40.xw;
vec4 nativeValue41=sourceSat(((r5).wwww)+((r5).xxxx));r0.w=nativeValue41.w;
vec4 nativeValue42=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0c00000u,0xbfa00000u,0x3f800000u,0x00000000u)),uintBitsToFloat(uvec4(0x40e00000u,0x3fe00000u,0x00000000u,0x00000000u)));r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r6).xyzx)*((r7).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceSat((r4).wwww);r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r0).wwww,uintBitsToFloat(uvec4(0x3c8f5c29u,0x3c8f5c29u,0x3c8f5c29u,0x3c8f5c29u)),uintBitsToFloat(uvec4(0x3bf5c28fu,0x3bf5c28fu,0x3bf5c28fu,0x3bf5c28fu)));r7.w=nativeValue45.w;
vec4 nativeValue46=sourceSat((C_cb0[4]).zzzz);r0.w=nativeValue46.w;
vec4 nativeValue47=fma((r5).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue47.z;
vec4 nativeValue48=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.w=nativeValue48.w;
vec4 nativeValue49=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)*(uintBitsToFloat(uvec4(0x41900000u,0x41900000u,0x41900000u,0x41900000u)));r4.x=nativeValue50.x;
vec4 nativeValue51=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ff97dd0u,0x3ff97dd0u,0x3ff97dd0u,0x3ff97dd0u)),(r5).zzzz));r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)+(uintBitsToFloat(uvec4(0x80000000u,0xbf000000u,0x80000000u,0xbf000000u)));r5.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=sourceSat(((r5).xyzw)+((r5).xyzw));r5.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r5).xyzw)*(uintBitsToFloat(uvec4(0xbee7bd8cu,0xba59d777u,0xbe3850dfu,0xbe51c582u)));r8.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r5).wwww)*(uintBitsToFloat(uvec4(0xbe05f1bfu,0xbe05f1bfu,0xbe05f1bfu,0xbe05f1bfu)));r5.z=nativeValue55.z;
vec4 nativeValue56=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r8).xyxx).xy));r5.x=nativeValue56.x;
vec4 nativeValue57=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r8).zwzz).xy));r5.y=nativeValue57.y;
vec4 nativeValue58=((r5).xyzx)+(uintBitsToFloat(uvec4(0x3f016712u,0x3eec2b52u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue59.x;
uint nativeUavAddress60=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r1).xyzw;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue61.xyzw;
uint nativeUavAddress62=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r2).xyzw;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.x=nativeValue63.x;
vec4 nativeValue64=(r3).xxxx;r2.w=nativeValue64.w;
uint nativeUavAddress65=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r2).xxxw;
vec4 nativeValue66=(r3).yyyy;r6.w=nativeValue66.w;
uint nativeUavAddress67=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress67<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress67]=(r6).xyzw;
uint nativeUavAddress68=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r7).xyzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue69.y;
vec4 nativeValue70=(r3).zzwz;r4.yz=nativeValue70.yz;
uint nativeUavAddress71=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
