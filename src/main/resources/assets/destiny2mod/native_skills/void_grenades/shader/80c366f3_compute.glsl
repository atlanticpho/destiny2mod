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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t0(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t0(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t0(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t0(floatBitsToUint((r2).zzzz)).yxzw;r0.yzw=nativeValue10.yzw;
vec4 nativeValue11=sourceLoad_t0(floatBitsToUint((r2).wwww)).zwxy;r2.zw=nativeValue11.zw;
vec4 nativeValue12=sourceSat((r0).wwww);r5.x=nativeValue12.x;
vec4 nativeValue13=sourceSat((r2).zzzz);r6.x=nativeValue13.x;
vec4 nativeValue14=fma((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbfc00000u,0xbf2d02cdu,0x3f333334u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f2d02cdu,0x3f000000u)));r6.yzw=nativeValue14.yzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3ec962f1u,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue17.xy;
vec4 nativeValue18=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue18.xy;
vec4 nativeValue19=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue19.xy;
vec4 nativeValue20=fract((r7).xyxx);r7.xy=nativeValue20.xy;
vec4 nativeValue21=((r6).yzyy)*((r7).xyxx);r6.xy=nativeValue21.xy;
vec4 nativeValue22=((r6).xyxx)+((r6).xyxx);r6.xy=nativeValue22.xy;
vec4 nativeValue23=sourceSat(((r6).yyyy)+((r6).xxxx));r6.x=nativeValue23.x;
vec4 nativeValue24=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f3851ecu,0x3f3851ecu,0x3f3851ecu,0x3f3851ecu)),uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x3da3d70au,0x3da3d70au)));r6.x=nativeValue24.x;
vec4 nativeValue25=sourceSat((r4).yyyy);r6.y=nativeValue25.y;
vec4 nativeValue26=fma((r6).yyyy,uintBitsToFloat(uvec4(0xbfc21084u,0xc4179155u,0x3eee4de4u,0x3e0924afu)),uintBitsToFloat(uvec4(0x3f042108u,0x41ff2ed0u,0x3d8a02b8u,0xbf91248du)));r7.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r6).yyyy)*((r6).yyyy);r6.z=nativeValue27.z;
vec4 nativeValue28=fma((r7).xxxx,(r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue28.x;
vec4 nativeValue29=sourceMin((r7).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue29.x;
vec4 nativeValue30=fma((r7).xxxx,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r7.x=nativeValue30.x;
vec4 nativeValue31=((r6).xxxx)*((r7).xxxx);r8.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r6.x=nativeValue32.x;
vec4 nativeValue33=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x3f59999au)),uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)));r6.x=nativeValue33.x;
vec4 nativeValue34=((r6).xxxx)*((r6).wwww);r9.x=nativeValue34.x;
vec4 nativeValue35=fma((r5).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r6.x=nativeValue35.x;
vec4 nativeValue36=((r5).xxxx)*((r5).xxxx);r6.w=nativeValue36.w;
vec4 nativeValue37=fma((r6).xxxx,(r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue37.x;
vec4 nativeValue38=sourceMax((r6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r6.x=nativeValue38.x;
vec4 nativeValue39=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)),uintBitsToFloat(uvec4(0x3ba3d70au,0x3ba3d70au,0x3ba3d70au,0x3ba3d70au)));r6.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(fma((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r6.w=nativeValue40.w;
vec4 nativeValue41=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r6.w=nativeValue41.w;
vec4 nativeValue42=((r6).wwww)*((r6).xxxx);r6.x=nativeValue42.x;
vec4 nativeValue43=fma((r6).yyyy,uintBitsToFloat(uvec4(0x405ddddfu,0xbfd3a733u,0x00000000u,0x423a96c1u)),uintBitsToFloat(uvec4(0x3f503697u,0x3f8f738eu,0x00000000u,0xc2e6e75bu)));r10.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r7).yzyy,(r6).zzzz,(r10).xyxx);r7.xy=nativeValue44.xy;
vec4 nativeValue45=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d962f9du,0x3f800000u,0x00000000u))))*0xffffffffu);r11.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r11).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r11.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r11).yzyy)+((r11).xyxx);r10.xy=nativeValue47.xy;
vec4 nativeValue48=((r10).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r10.xy=nativeValue48.xy;
vec4 nativeValue49=((r10).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue49.xy;
vec4 nativeValue50=fract((r10).xyxx);r10.xy=nativeValue50.xy;
vec4 nativeValue51=((r7).xyxx)*((r10).xyxx);r7.xy=nativeValue51.xy;
vec4 nativeValue52=((r7).xyxx)+((r7).xyxx);r7.xy=nativeValue52.xy;
vec4 nativeValue53=sourceSat(((r7).yyyy)+((r7).xxxx));r6.w=nativeValue53.w;
vec4 nativeValue54=fma((r6).wwww,uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r6.w=nativeValue54.w;
vec4 nativeValue55=((r6).wwww)*((r6).xxxx);r9.y=nativeValue55.y;
vec4 nativeValue56=fma((r6).yyyy,uintBitsToFloat(uvec4(0x41da2e8cu,0x42b5ec95u,0x418ec8dcu,0x3c942f62u)),uintBitsToFloat(uvec4(0x00000000u,0xc1b1426au,0x3f7e27bfu,0x3e06f976u)));r11.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r10).zzzw,(r6).zzzz,(r11).xxxy);r6.xw=nativeValue57.xw;
vec4 nativeValue58=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3d163023u,0x3f266666u,0x3f800000u))))*0xffffffffu);r10.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r10).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r10.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r10).yzwy)+((r10).xyzx);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r7).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r7).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=fract((r7).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r6).xxwz)*((r7).xxzw);r7.xzw=nativeValue64.xzw;
vec4 nativeValue65=((r7).xxxy)+((r7).xxxy);r6.xw=nativeValue65.xw;
vec4 nativeValue66=((r6).wwww)+((r6).xxxx);r6.x=nativeValue66.x;
vec4 nativeValue67=sourceSat(fma((r7).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r6).xxxx));r6.x=nativeValue67.x;
vec4 nativeValue68=((r6).xxxx)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r9.z=nativeValue68.z;
vec4 nativeValue69=fma((r6).yyyy,uintBitsToFloat(uvec4(0xc09a60dfu,0x00000000u,0x00000000u,0xbeb6f805u)),uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3e5470a8u)));r6.xw=nativeValue69.xw;
vec4 nativeValue70=fma((r11).zzwz,(r6).zzzz,(r6).xxwx);r6.xz=nativeValue70.xz;
vec4 nativeValue71=uintBitsToFloat(uvec4(greaterThanEqual((r6).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e8bf24eu,0x3f800000u,0x00000000u))))*0xffffffffu);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat((floatBitsToUint((r7).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r7.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r7).yzyy)+((r7).xyxx);r7.xy=nativeValue73.xy;
vec4 nativeValue74=((r7).xyxx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u)));r7.xy=nativeValue74.xy;
vec4 nativeValue75=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r7.xy=nativeValue75.xy;
vec4 nativeValue76=fract((r7).xyxx);r7.xy=nativeValue76.xy;
vec4 nativeValue77=((r6).xxzx)*((r7).xxyx);r6.xz=nativeValue77.xz;
vec4 nativeValue78=((r6).xxzx)+((r6).xxzx);r6.xz=nativeValue78.xz;
vec4 nativeValue79=sourceSat(((r6).zzzz)+((r6).xxxx));r6.x=nativeValue79.x;
vec4 nativeValue80=((r6).xxxx)+(uintBitsToFloat(uvec4(0x80000000u,0x00000000u,0xbf000000u,0x00000000u)));r6.xz=nativeValue80.xz;
vec4 nativeValue81=sourceSat(((r6).xxzx)+((r6).xxzx));r6.xz=nativeValue81.xz;
vec4 nativeValue82=((r6).xxzx)*(uintBitsToFloat(uvec4(0x41a00000u,0x00000000u,0x42a00000u,0x00000000u)));r6.xz=nativeValue82.xz;
vec4 nativeValue83=vec4(dot((uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))).xy,((r6).xzxx).xy));r6.x=nativeValue83.x;
vec4 nativeValue84=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u))));r6.z=nativeValue84.z;
vec4 nativeValue85=fma((r6).zzzz,uintBitsToFloat(uvec4(0xbeb3e447u,0xc0167c89u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fd9f22cu,0x3f800000u,0x00000000u,0x00000000u)));r7.xy=nativeValue85.xy;
vec4 nativeValue86=((r6).zzzz)*((r6).zzzz);r6.z=nativeValue86.z;
vec4 nativeValue87=sourceSat(fma((r7).xxxx,(r6).zzzz,(r7).yyyy));r6.z=nativeValue87.z;
vec4 nativeValue88=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.w=nativeValue88.w;
vec4 nativeValue89=fma((r6).zzzz,(r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue89.z;
vec4 nativeValue90=((r6).zzzz)*((r6).xxxx);r9.w=nativeValue90.w;
vec4 nativeValue91=sourceSat(fma((r6).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r7).wwww));r6.x=nativeValue91.x;
vec4 nativeValue92=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3d801366u,0x3c8cb07cu,0xbe7a0cf2u,0x00000000u)),uintBitsToFloat(uvec4(0x3e03c0c2u,0x3dd1a438u,0x3f26c41eu,0x00000000u)));r6.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r7.x=nativeValue93.x;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint((r7).xxxx)));r0.x=nativeValue94.x;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3eb33333u,0x3eb33333u));r5.zw=nativeValue95.zw;
vec4 nativeValue96=(C_cb0[3]).wwww;r5.y=nativeValue96.y;
uint nativeUavAddress97=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress97<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress97]=(r5).zwxy;
vec4 nativeValue98=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r7.xyzw=nativeValue98.xyzw;
uint nativeUavAddress99=(floatBitsToUint((r7).xxxx)).x;
if(nativeUavAddress99<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress99]=(r1).xyzw;
uint nativeUavAddress100=(floatBitsToUint((r7).yyyy)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r3).xyzw;
vec4 nativeValue101=(r4).xxxx;r6.w=nativeValue101.w;
uint nativeUavAddress102=(floatBitsToUint((r7).zzzz)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r6).xyzw;
vec4 nativeValue103=(r4).yyyz;r5.zw=nativeValue103.zw;
uint nativeUavAddress104=(floatBitsToUint((r7).wwww)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r5).xyzw;
vec4 nativeValue105=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000006u,0x00000007u,0x00000000u)))));r1.xyz=nativeValue105.xyz;
vec4 nativeValue106=(r4).wwww;r8.x=nativeValue106.x;
vec4 nativeValue107=(r0).yyyy;r8.y=nativeValue107.y;
vec4 nativeValue108=(r5).xxxx;r8.z=nativeValue108.z;
uint nativeUavAddress109=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress109<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress109]=(r8).xyzw;
uint nativeUavAddress110=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress110<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress110]=(r9).xyzw;
vec4 nativeValue111=(r0).zwzz;r2.xy=nativeValue111.xy;
uint nativeUavAddress112=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress112<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress112]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
