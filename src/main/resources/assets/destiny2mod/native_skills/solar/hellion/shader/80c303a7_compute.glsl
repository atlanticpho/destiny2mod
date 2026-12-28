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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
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
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r0).wwww)).yzxw;r4.z=nativeValue11.z;
vec4 nativeValue12=sourceSat((r1).wwww);r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).yyyy,uintBitsToFloat(uvec4(0x445f0fcau,0xc042f75eu,0x00000000u,0xbf99182bu)),uintBitsToFloat(uvec4(0xc32f27e4u,0x40a55c8cu,0x3f800000u,0x3d994b7bu)));r5.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r5).xyxx,(r0).zzzz,(r5).zwzz);r5.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e06034fu,0x3f800000u,0x00000000u))))*0xffffffffu);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r6).xyxz))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r6.xyw=nativeValue17.xyw;
vec4 nativeValue18=((r6).ywwy)+((r6).xywx);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r6).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r6).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=fract((r6).xyzx);r6.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyxx)*((r6).xyxx);r5.xy=nativeValue22.xy;
vec4 nativeValue23=((r5).xyxx)*(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue23.xy;
vec4 nativeValue24=((r5).yyyy)+((r5).xxxx);r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r6).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).wwww));r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).wwww,uintBitsToFloat(uvec4(0xbdcccccdu,0x41000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbecccccdu,0x40000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue27.xy;
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0xbf000000u,0x00000000u,0x00000000u)))/((r5).xxxx);r6.xy=nativeValue28.xy;
vec4 nativeValue29=sourceSat((r3).zzww);r7.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=fma((r7).xyzw,uintBitsToFloat(uvec4(0xbf60cb3au,0xc03832cfu,0x3e3e82d8u,0x40b65c07u)),uintBitsToFloat(uvec4(0x4030659du,0x3f800000u,0x00000000u,0xc0965c07u)));r8.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r7).yyyy)*((r7).yyyy);r0.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(fma((r8).xxxx,(r0).wwww,(r8).yyyy));r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).wwww,uintBitsToFloat(uvec4(0x3eccccccu,0x3eccccccu,0x3eccccccu,0x3eccccccu)),uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f22e8b0u,0xc287f07cu,0x40c1be51u,0x3ed9363fu)),uintBitsToFloat(uvec4(0xbfd17458u,0x41fbcea4u,0xc13e2aeau,0x3e1b26c0u)));r9.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r9).xxxx,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue35.z;
vec4 nativeValue36=sourceMax((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.z=nativeValue36.z;
vec4 nativeValue37=fma((r5).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.z=nativeValue37.z;
vec4 nativeValue38=((r0).wwww)*((r5).zzzz);r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*(uintBitsToFloat(uvec4(0x3b449ba6u,0x3b449ba6u,0x3b449ba6u,0x3b449ba6u)));r10.y=nativeValue39.y;
vec4 nativeValue40=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x40b370b3u,0xbfc9b270u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e64da0au,0x3f800000u,0x00000000u)));r11.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r9).wyzw,(r0).zzzz,(r11).zxyz);r9.xyz=nativeValue41.xyz;
vec4 nativeValue42=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e9e1134u,0x3f800000u))))*0xffffffffu);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r0).yyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).zzwz)+((r0).yyzy);r0.yz=nativeValue44.yz;
vec4 nativeValue45=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x00000000u)));r0.yz=nativeValue45.yz;
vec4 nativeValue46=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x00000000u)));r0.yz=nativeValue46.yz;
vec4 nativeValue47=fract((r0).yyzy);r0.yz=nativeValue47.yz;
vec4 nativeValue48=((r9).yyzy)*((r0).yyzy);r0.yz=nativeValue48.yz;
vec4 nativeValue49=((r0).yyzy)+((r0).yyzy);r0.yz=nativeValue49.yz;
vec4 nativeValue50=sourceSat(((r0).zzzz)+((r0).yyyy));r0.y=nativeValue50.y;
vec4 nativeValue51=sourceSat((C_cb0[2]).xxxx);r0.z=nativeValue51.z;
vec4 nativeValue52=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)*((r0).yyyy);r10.z=nativeValue53.z;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r7).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f5a338bu,0x3f800000u))))*0xffffffffu);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=uintBitsToFloat((floatBitsToUint((r0).yzyw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)))));r11.xyw=nativeValue55.xyw;
vec4 nativeValue56=((r11).yyww)+((r11).xxyw);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu)));r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=fract((r0).yyzw);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r8).zzwz)*((r0).yyzy);r0.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue61.yz;
vec4 nativeValue62=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(fma((r11).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue64.y;
vec4 nativeValue65=fma((r0).yyyy,uintBitsToFloat(uvec4(0x42aa0000u,0x42aa0000u,0x42aa0000u,0x42aa0000u)),uintBitsToFloat(uvec4(0x41700000u,0x41700000u,0x41700000u,0x41700000u)));r10.w=nativeValue65.w;
vec4 nativeValue66=fma((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3ed70a3du,0x4903501du,0x3efae169u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc8835016u,0x3f028f4bu)));r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=uintBitsToFloat(uvec4(greaterThanEqual((r7).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000011u,0x3f800000u))))*0xffffffffu);r7.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r7).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r7.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r7).yzwy)+((r7).xyzx);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=fract((r7).xyzx);r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r0).yyzw)*((r7).xxyz);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)));r0.yz=nativeValue74.yz;
vec4 nativeValue75=((r0).zzzz)+((r0).yyyy);r0.y=nativeValue75.y;
vec4 nativeValue76=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).yyyy);r0.y=nativeValue76.y;
vec4 nativeValue77=sourceSat(fma((r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy));r0.y=nativeValue77.y;
vec4 nativeValue78=sourceSat((r9).xxxx);r9.x=nativeValue78.x;
vec4 nativeValue79=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ec1c023u,0x3e1039acu)),uintBitsToFloat(uvec4(0x00000000u,0x3f31fbc6u,0x3d9f9f88u,0x3c7ed202u)));r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((r9).xxxx,(r0).yzwy,uintBitsToFloat(uvec4(0x3e9c0874u,0x3c2e8e1du,0x3b068ba0u,0x00000000u)));r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue81.x;
uint nativeUavAddress82=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress82<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress82]=(r1).xyzw;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue83.xyzw;
uint nativeUavAddress84=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress84<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress84]=(r2).xyzw;
vec4 nativeValue85=(r3).xxxx;r7.w=nativeValue85.w;
uint nativeUavAddress86=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress86<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress86]=(r7).xyzw;
vec4 nativeValue87=(r3).yyyy;r6.z=nativeValue87.z;
vec4 nativeValue88=(r5).xxxx;r6.w=nativeValue88.w;
uint nativeUavAddress89=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress89<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress89]=(r6).xyzw;
vec4 nativeValue90=(r5).yyyy;r10.x=nativeValue90.x;
uint nativeUavAddress91=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress91<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress91]=(r10).xyzw;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))));r0.y=nativeValue92.y;
vec4 nativeValue93=(r3).zwzz;r4.xy=nativeValue93.xy;
vec4 nativeValue94=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue94.w;
uint nativeUavAddress95=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress95<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress95]=(r4).xyzw;
}
return;
}

void main(){d2SourceCompute();}
