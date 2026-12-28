#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[171];
uniform vec4 C_cb13[1];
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
vec4 nativeValue13=((r2).zzzz)+((C_cb13[0]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=roundEven((r0).wwww);r5.x=nativeValue14.x;
vec4 nativeValue15=((r0).wwww)+(-((r5).xxxx));r0.w=nativeValue15.w;
vec4 nativeValue16=fma(abs((r0).wwww),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r5.x=nativeValue16.x;
vec4 nativeValue17=((r0).wwww)*((r5).xxxx);r0.w=nativeValue17.w;
vec4 nativeValue18=fma(abs((r0).wwww),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r5.x=nativeValue18.x;
vec4 nativeValue19=((r0).wwww)*((r5).xxxx);r5.x=nativeValue19.x;
vec4 nativeValue20=fma((C_cb13[0]).xxxx,uintBitsToFloat(uvec4(0x3fc8f5c3u,0x3ea0c49cu,0x00000000u,0x00000000u)),(r2).xwxx);r6.xy=nativeValue20.xy;
vec4 nativeValue21=((r6).xyxx)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u)));r6.xy=nativeValue21.xy;
vec4 nativeValue22=roundEven((r6).xxxy);r6.zw=nativeValue22.zw;
vec4 nativeValue23=(-((r6).zwzz))+((r6).xyxx);r6.xy=nativeValue23.xy;
vec4 nativeValue24=fma(abs((r6).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r6.zw=nativeValue24.zw;
vec4 nativeValue25=((r6).zwzz)*((r6).xyxx);r6.xy=nativeValue25.xy;
vec4 nativeValue26=fma(abs((r6).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r6.zw=nativeValue26.zw;
vec4 nativeValue27=((r6).zzwz)*((r6).xxyx);r5.yz=nativeValue27.yz;
vec4 nativeValue28=sourceSat((r1).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)*(uintBitsToFloat(uvec4(0x3fdc28f6u,0x3fdc28f6u,0x3fdc28f6u,0x3fdc28f6u)));r5.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0xbe883fb3u,0x4184a74au,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbee86424u,0xc1794e94u,0x00000000u,0x00000000u)));r6.xy=nativeValue30.xy;
vec4 nativeValue31=((r0).wwww)*((r0).wwww);r6.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(fma((r6).xxxx,(r6).zzzz,(r5).wwww));r5.w=nativeValue32.w;
vec4 nativeValue33=((r5).xyzx)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r5).wwww,(r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r0).wwww,uintBitsToFloat(uvec4(0xbc3b05fbu,0x3f38d888u,0x41685c50u,0x444af560u)),uintBitsToFloat(uvec4(0x3f24638du,0xbea89f41u,0xc203c918u,0xc5115240u)));r7.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3edecf85u,0x41d0b750u,0x450aee00u)),uintBitsToFloat(uvec4(0x00000000u,0xbd8698bbu,0xc0d901c1u,0xc4312778u)));r8.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=fma((r7).xyzw,(r6).zzzz,(r8).xyzw);r7.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3ed55561u,0x3f400000u,0x3f749f51u))))*0xffffffffu);r8.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r8).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r8.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x3f7e93e2u,0x00000000u,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xz=nativeValue40.xz;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r6).xxxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)))));r6.zw=nativeValue41.zw;
vec4 nativeValue42=((r8).yzwy)+((r8).xyzx);r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r8).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r8.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r8).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r8.xyz=nativeValue44.xyz;
vec4 nativeValue45=fract((r8).xyzx);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r7).xyzx)*((r8).xyzx);r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r6).wwww)+((r6).zwzz);r8.xy=nativeValue47.xy;
vec4 nativeValue48=((r8).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r8.xy=nativeValue48.xy;
vec4 nativeValue49=((r8).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r8.xy=nativeValue49.xy;
vec4 nativeValue50=fract((r8).xyxx);r8.xy=nativeValue50.xy;
vec4 nativeValue51=((r6).yyyy)*((r8).xxxx);r0.w=nativeValue51.w;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u));r5.w=nativeValue52.w;
vec4 nativeValue53=((r7).xxyx)*((r5).wwww);r6.yz=nativeValue53.yz;
vec4 nativeValue54=((r0).wwww)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue54.w;
vec4 nativeValue55=((r6).zzzz)+((r6).yyyy);r6.y=nativeValue55.y;
vec4 nativeValue56=fma((r5).wwww,(r7).zzzz,(r6).yyyy);r5.w=nativeValue56.w;
vec4 nativeValue57=fma((r7).wwww,(r8).wwww,(r5).wwww);r5.w=nativeValue57.w;
vec4 nativeValue58=fma((r8).yyyy,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).wwww);r0.w=nativeValue58.w;
vec4 nativeValue59=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww);r0.w=nativeValue59.w;
vec4 nativeValue60=sourceSat(mix((r5).wwww,(r0).wwww,notEqual(floatBitsToUint((r6).xxxx),uvec4(0u))));r0.w=nativeValue60.w;
vec4 nativeValue61=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*((r5).xyzx);r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r0).yyyy)+((r1).wwww);r6.w=nativeValue63.w;
vec4 nativeValue64=((r5).yyyy)*((C_cb0[26]).xyzx);r7.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb0[25]).xyxz,(r5).xxxx,(r7).xyxz);r5.xyw=nativeValue65.xyw;
vec4 nativeValue66=fma((C_cb0[27]).xyzx,(r5).zzzz,(r5).xywx);r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r5).xyzx,(C_cb0[22]).xxxx,(r1).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=sourceSat((uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)))*((C_cb0[170]).xxxx));r0.y=nativeValue68.y;
vec4 nativeValue69=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue69.y;
vec4 nativeValue70=((r0).yyyy)*((r1).xyzx);r6.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r6).xyzx,(C_cb0[167]).xxxx,(r3).xyzx);r3.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r3).wwww)*((C_cb0[170]).xxxx);r0.y=nativeValue72.y;
vec4 nativeValue73=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue73.x;
uint nativeUavAddress74=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress74<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress74]=(r6).xyzw;
vec4 nativeValue75=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue75.yzw;
uint nativeUavAddress76=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress76<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress76]=(r3).xyzw;
uint nativeUavAddress77=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress77<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress77]=(r4).xyzw;
uint nativeUavAddress78=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress78<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress78]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
