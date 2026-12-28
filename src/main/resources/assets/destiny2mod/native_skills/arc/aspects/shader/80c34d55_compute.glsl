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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yxzw;r4.xy=nativeValue11.xy;
vec4 nativeValue12=sourceSat((r4).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0xbe7286b6u,0xc00f286bu,0x00000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3fbca1b6u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceSat(fma((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*((r5).xxxx);r6.z=nativeValue16.z;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat(fma((r5).yyyy,(r0).zzzz,(r5).zzzz));r0.z=nativeValue18.z;
vec4 nativeValue19=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3b449ba5u,0x3b449ba5u,0x3b449ba5u,0x3b449ba5u)),uintBitsToFloat(uvec4(0x3b03126fu,0x3b03126fu,0x3b03126fu,0x3b03126fu)));r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat((r2).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ec1bac3u,0xc3b0048fu,0x4081d8f7u,0xbfd1d96fu)),uintBitsToFloat(uvec4(0xbfb06eb1u,0x42bc7737u,0xc0ebe37cu,0x40831230u)));r5.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r0).wwww)*((r0).wwww);r7.x=nativeValue22.x;
vec4 nativeValue23=fma((r5).xxxx,(r7).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue23.x;
vec4 nativeValue24=sourceMax((r5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.x=nativeValue24.x;
vec4 nativeValue25=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f733333u,0x3f733333u,0x3f733333u,0x3f733333u)),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu)));r5.x=nativeValue25.x;
vec4 nativeValue26=((r0).zzzz)*((r5).xxxx);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r5.x=nativeValue27.x;
vec4 nativeValue28=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r5.x=nativeValue28.x;
vec4 nativeValue29=((r0).zzzz)*((r5).xxxx);r8.x=nativeValue29.x;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x4023b639u,0xc05d37a8u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f417b31u,0x3f800000u)));r7.yzw=nativeValue30.yzw;
vec4 nativeValue31=fma((r5).wyzw,(r7).xxxx,(r7).wyzw);r5.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e34e832u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r7).yyyz)+((r7).xxxy);r0.zw=nativeValue34.zw;
vec4 nativeValue35=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue35.zw;
vec4 nativeValue36=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue36.zw;
vec4 nativeValue37=fract((r0).zzzw);r0.zw=nativeValue37.zw;
vec4 nativeValue38=((r5).yyyz)*((r0).zzzw);r0.zw=nativeValue38.zw;
vec4 nativeValue39=((r0).zzzw)+((r0).zzzw);r0.zw=nativeValue39.zw;
vec4 nativeValue40=sourceSat(((r0).wwww)+((r0).zzzz));r0.z=nativeValue40.z;
vec4 nativeValue41=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3eabe2b5u,0x4124cccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc114cccdu,0x00000000u)));r5.yz=nativeValue41.yz;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f6eeee9u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r7).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r7.xyw=nativeValue43.xyw;
vec4 nativeValue44=((r7).ywwy)+((r7).xywx);r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=fract((r7).xyzx);r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r5).yyyz)*((r7).xxxy);r0.yw=nativeValue48.yw;
vec4 nativeValue49=((r0).yyyw)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x40000000u)));r0.yw=nativeValue49.yw;
vec4 nativeValue50=((r0).wwww)+((r0).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).yyyy,uintBitsToFloat(uvec4(0x446d8000u,0x446d8000u,0x446d8000u,0x446d8000u)),uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x42480000u)));r0.y=nativeValue53.y;
vec4 nativeValue54=((r0).yyyy)*((r0).zzzz);r8.y=nativeValue54.y;
vec4 nativeValue55=sourceSat((r5).xxxx);r5.x=nativeValue55.x;
vec4 nativeValue56=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3eb0b1bcu,0x3e3acb84u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3def8e7eu,0x3f0884c7u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue57.x;
uint nativeUavAddress58=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress58<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress58]=(r1).xyzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue59.xyzw;
uint nativeUavAddress60=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress60<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress60]=(r2).xyzw;
vec4 nativeValue61=(r3).xxxx;r5.w=nativeValue61.w;
uint nativeUavAddress62=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress62<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress62]=(r5).xyzw;
vec4 nativeValue63=(r3).yzyy;r6.xy=nativeValue63.xy;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue64.w;
uint nativeUavAddress65=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress65<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress65]=(r6).xyzw;
vec4 nativeValue66=(r3).wwww;r8.z=nativeValue66.z;
vec4 nativeValue67=(r4).yyyy;r8.w=nativeValue67.w;
uint nativeUavAddress68=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress68<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress68]=(r8).xyzw;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue69.y;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue70.yzw;
uint nativeUavAddress71=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress71<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress71]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
