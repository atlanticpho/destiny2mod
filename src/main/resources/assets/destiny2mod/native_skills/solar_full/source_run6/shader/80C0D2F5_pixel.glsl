#version 430
const uvec4 OriginalImmediateBits[8]=uvec4[8](uvec4(0x00000000u,0xbdaaaaabu,0x3d2aaaabu,0x00000000u),uvec4(0x3d2aaaabu,0x3c638e39u,0x3dc71c72u,0x00000000u),uvec4(0x3e0e38e4u,0x3dc71c72u,0x3e2aaaabu,0x00000000u),uvec4(0x3e9c71c7u,0x3e2aaaabu,0x3ef1c71cu,0x00000000u),uvec4(0x3efbbbbcu,0x3eeaaaabu,0x3f071c72u,0x00000000u),uvec4(0x3f1ddddeu,0x3f038e39u,0x3f355555u,0x00000000u),uvec4(0x3f4aaaabu,0x3f355555u,0x3f600000u,0x00000000u),uvec4(0x3f688889u,0x3f600000u,0x3f71c71cu,0x00000000u));
vec4 C_icb[8];
uniform vec4 C_cb0[14];
uniform vec4 C_cb13[6];
uniform vec4 C_cb7[241];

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

void d2SourcePixel(vec4 v0,vec4 v1,out vec4 o0){
for(int nativeImmediateIndex=0;nativeImmediateIndex<8;nativeImmediateIndex++)C_icb[nativeImmediateIndex]=uintBitsToFloat(OriginalImmediateBits[nativeImmediateIndex]);
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13;
vec4 nativeValue0=((v0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x3d000000u,0x3d000000u)));r0.y=nativeValue1.y;
vec4 nativeValue2=fract((r0).yyyy);r0.y=nativeValue2.y;
vec4 nativeValue3=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x3d000000u,0x3d000000u)),-((r0).yyyy));r0.x=nativeValue3.x;
vec4 nativeValue4=((r0).yyxy)*(uintBitsToFloat(uvec4(0x3f842108u,0x00000000u,0x3d042108u,0x00000000u)));r1.xz=nativeValue4.xz;
vec4 nativeValue5=fma((v0).yyyy,uintBitsToFloat(uvec4(0x3d042108u,0x3d042108u,0x3d042108u,0x3d042108u)),uintBitsToFloat(uvec4(0xbc842108u,0xbc842108u,0xbc842108u,0xbc842108u)));r1.y=nativeValue5.y;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue6.w;
vec4 nativeValue7=sourceSat(vec4(dot(((r1).xyzw).xyzw,((C_cb0[11]).xyzw).xyzw)));r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(vec4(dot(((r1).xyzw).xyzw,((C_cb0[12]).xyzw).xyzw)));r0.y=nativeValue8.y;
vec4 nativeValue9=sourceSat(vec4(dot(((r1).xyzw).xyzw,((C_cb0[13]).xyzw).xyzw)));r0.z=nativeValue9.z;
vec4 nativeValue10=vec4(dot((uintBitsToFloat(uvec4(0x3f249e28u,0x3e9f53dfu,0x3d3b7f0cu,0x00000000u))).xyz,((r1).xyzx).xyz));r2.x=nativeValue10.x;
vec4 nativeValue11=vec4(dot((uintBitsToFloat(uvec4(0x3d72c3bau,0x3f6e729fu,0x3c1849b4u,0x00000000u))).xyz,((r1).xyzx).xyz));r2.y=nativeValue11.y;
vec4 nativeValue12=vec4(dot((uintBitsToFloat(uvec4(0x3bc35c0du,0x3d82ed37u,0x3f6e1c3du,0x00000000u))).xyz,((r1).xyzx).xyz));r2.z=nativeValue12.z;
vec4 nativeValue13=sourceMax((r2).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceMin((r1).xyzx,uintBitsToFloat(uvec4(0x3f821523u,0x3f821523u,0x3f821523u,0x00000000u)));r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r1).xyzx,uintBitsToFloat(uvec4(0xbeddabbfu,0xbeddabbfu,0xbeddabbfu,0x00000000u)),uintBitsToFloat(uvec4(0x3cc95905u,0x3cc95905u,0x3cc95905u,0x00000000u)));r2.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r1).xyzx)*((r1).xyzx);r3.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f70253eu,0x3f70253eu,0x3f70253eu,0x00000000u)));r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((r3).xyzx,uintBitsToFloat(uvec4(0xbf3fd791u,0xbf3fd791u,0xbf3fd791u,0x00000000u)),(r4).xyzx);r3.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r3).xyzx)+(uintBitsToFloat(uvec4(0x3a7d4c42u,0x3a7d4c42u,0x3a7d4c42u,0x00000000u)));r3.xyz=nativeValue19.xyz;
vec4 nativeValue20=sqrt((r3).xyzx);r3.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f7bd5aau,0x3f7bd5aau,0x3f7bd5aau,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r1).xyzx)+((r1).xyzx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r2).xyzx)+(-((r3).xyzx));r2.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r2).xyzx)/((r1).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=vec4(dot((uintBitsToFloat(uvec4(0x3f83e357u,0xbce6254bu,0xbb0fcf0fu,0x00000000u))).xyz,((r1).xyzx).xyz));r2.x=nativeValue25.x;
vec4 nativeValue26=vec4(dot((uintBitsToFloat(uvec4(0xbc3bf89cu,0x3f81c011u,0xbb123a13u,0x00000000u))).xyz,((r1).xyzx).xyz));r2.y=nativeValue26.y;
vec4 nativeValue27=vec4(dot((uintBitsToFloat(uvec4(0xbc3a8371u,0xbce5e560u,0x3f850ae6u,0x00000000u))).xyz,((r1).xyzx).xyz));r2.z=nativeValue27.z;
vec4 nativeValue28=((r2).xyzx)*(uintBitsToFloat(uvec4(0x3ea00000u,0x3ea00000u,0x3ea00000u,0x00000000u)));r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceMax((r1).yzyy,(r1).xyxx);r3.xy=nativeValue29.xy;
vec4 nativeValue30=sourceMax((r1).zxzz,(r3).xyxx);r3.xy=nativeValue30.xy;
vec4 nativeValue31=sourceMin((r1).yyyy,(r1).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=sourceMin((r1).zzzz,(r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=(-((r0).wwww))+((r3).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=vec4(dot(((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.w=nativeValue34.w;
vec4 nativeValue35=fma((r2).xxyz,uintBitsToFloat(uvec4(0x3ea00000u,0x00000000u,0x3ea00000u,0x3ea00000u)),-((r1).wwww));r3.xzw=nativeValue35.xzw;
vec4 nativeValue36=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3ea00000u,0x3ea00000u,0x3ea00000u,0x00000000u)),-((r1).yzxy));r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceMax(abs((r2).zzzz),abs((r2).yyyy));r2.y=nativeValue37.y;
vec4 nativeValue38=sourceMax((r2).yyyy,abs((r2).xxxx));r2.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan((r2).xxxx,uintBitsToFloat(uvec4(0x3d072b02u,0x3d072b02u,0x3d072b02u,0x3d072b02u))))*0xffffffffu);r2.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan((r1).yyyy,(r1).zzzz))*0xffffffffu);r2.y=nativeValue40.y;
vec4 nativeValue41=(r1).zyzz;r4.xy=nativeValue41.xy;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0x3f2aaaabu));r4.zw=nativeValue42.zw;
vec4 nativeValue43=(r4).yxyy;r5.xy=nativeValue43.xy;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbeaaaaabu));r5.zw=nativeValue44.zw;
vec4 nativeValue45=mix((r5).xyzw,(r4).xyzw,notEqual(floatBitsToUint((r2).yyyy),uvec4(0u)));r4.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=uintBitsToFloat(uvec4(lessThan((r1).xxxx,(r4).xxxx))*0xffffffffu);r2.y=nativeValue46.y;
vec4 nativeValue47=(r4).xywx;r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=(r1).xxxx;r5.w=nativeValue48.w;
vec4 nativeValue49=(r5).wywx;r4.xyw=nativeValue49.xyw;
vec4 nativeValue50=mix((r4).xyzw,(r5).xyzw,notEqual(floatBitsToUint((r2).yyyy),uvec4(0u)));r4.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=sourceMin((r4).yyyy,(r4).wwww);r2.y=nativeValue51.y;
vec4 nativeValue52=(-((r2).yyyy))+((r4).xxxx);r2.y=nativeValue52.y;
vec4 nativeValue53=(-((r4).yyyy))+((r4).wwww);r2.z=nativeValue53.z;
vec4 nativeValue54=fma((r2).yyyy,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0x33d6bf95u,0x33d6bf95u,0x33d6bf95u,0x33d6bf95u)));r2.w=nativeValue54.w;
vec4 nativeValue55=((r2).zzzz)/((r2).wwww);r2.z=nativeValue55.z;
vec4 nativeValue56=((r2).zzzz)+((r4).zzzz);r2.z=nativeValue56.z;
vec4 nativeValue57=abs((r2).zzzz);r5.x=nativeValue57.x;
vec4 nativeValue58=((r4).xxxx)+(uintBitsToFloat(uvec4(0x33d6bf95u,0x33d6bf95u,0x33d6bf95u,0x33d6bf95u)));r2.z=nativeValue58.z;
vec4 nativeValue59=((r2).yyyy)/((r2).zzzz);r2.y=nativeValue59.y;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.z=nativeValue60.z;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.y=nativeValue61.y;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yzw=nativeValue62.yzw;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.z=nativeValue63.z;
for(;;){
vec4 nativeValue64=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).zzzz))));r2.w=nativeValue64.w;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,(C_cb7[0]).xxxx))*0xffffffffu);r5.z=nativeValue65.z;
if(floatBitsToUint((r5).zzzz).x!=0u)break;
vec4 nativeValue66=fma((r2).wwww,uintBitsToFloat(uvec4(0x41800000u,0x41800000u,0x41800000u,0x41800000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue66.w;
vec4 nativeValue67=intBitsToFloat(sourceFtoi((r2).wwww));r2.w=nativeValue67.w;
vec4 nativeValue68=intBitsToFloat(sourceFtoi((C_cb7[int(floatBitsToInt(r2).w)+0]).xxxx));r5.z=nativeValue68.z;
vec4 nativeValue69=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001cu,0x0000001cu,0x0000001cu,0x0000001cu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u))),floatBitsToUint((r2).zzzz),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r5.w=nativeValue69.w;
switch(floatBitsToUint((r5).zzzz).x){
case 1u:
vec4 nativeValue70=uintBitsToFloat((floatBitsToUint((r5).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000003u,0x00000005u,0x00000000u)))));r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001cu,0x0000001cu,0x00000000u,0x00000000u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000000u,0x00000000u))),floatBitsToUint((r2).zzzz),floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000005u,0x00000000u,0x00000000u)))));r9.xy=nativeValue71.xy;
vec4 nativeValue72=sourceMax(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb7[int(floatBitsToInt(r5).w)+0]).zzzz);r5.z=nativeValue72.z;
vec4 nativeValue73=sourceMin((r5).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r5.z=nativeValue73.z;
vec4 nativeValue74=((r5).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.z=nativeValue74.z;
vec4 nativeValue75=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).zzzz))*0xffffffffu);r6.w=nativeValue75.w;
vec4 nativeValue76=uintBitsToFloat(uvec4(lessThan((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r7.w=nativeValue76.w;
vec4 nativeValue77=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r6).wwww)))+(floatBitsToUint((r7).wwww)));r6.w=nativeValue77.w;
vec4 nativeValue78=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r6).wwww))));r6.w=nativeValue78.w;
vec4 nativeValue79=fma(-((r0).wwww),(r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue79.w;
vec4 nativeValue80=fma((r5).zzzz,(r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue80.z;
vec4 nativeValue81=sourceMax((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.z=nativeValue81.z;
vec4 nativeValue82=fma((r5).zzzz,(r3).xzwx,(r1).wwww);r10.xyz=nativeValue82.xyz;
vec4 nativeValue83=sourceMax((r10).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r10.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r10).yyyy)*((C_cb7[int(floatBitsToInt(r9).x)+0]).xxyz);r9.xzw=nativeValue84.xzw;
vec4 nativeValue85=fma((r10).xxxx,(C_cb7[int(floatBitsToInt(r8).x)+0]).xxyz,(r9).xxzw);r9.xzw=nativeValue85.xzw;
vec4 nativeValue86=fma((r10).zzzz,(C_cb7[int(floatBitsToInt(r8).y)+0]).xyxz,(r9).xzxw);r8.xyw=nativeValue86.xyw;
vec4 nativeValue87=((r8).xyxw)+((C_cb7[int(floatBitsToInt(r9).y)+0]).xyxz);r8.xyw=nativeValue87.xyw;
vec4 nativeValue88=(-((r8).xywx))+(uintBitsToFloat(uvec4(0x409851ecu,0x409851ecu,0x409851ecu,0x00000000u)));r9.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb7[int(floatBitsToInt(r8).z)+0]).xxxx,(r9).xyzx,(r8).xywx);r8.xyz=nativeValue89.xyz;
vec4 nativeValue90=sourceMax((r8).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r8.xyz=nativeValue90.xyz;
vec4 nativeValue91=sourceMin((r8).xyzx,(C_cb13[5]).zzzz);r7.xyz=nativeValue91.xyz;
break;
case 2u:
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r5).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000003u,0x00000000u,0x00000000u)))));r8.xy=nativeValue92.xy;
vec4 nativeValue93=sourceMax(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb7[int(floatBitsToInt(r8).x)+0]).yyww);r9.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=sourceMax(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb7[int(floatBitsToInt(r8).y)+0]).xxyz);r8.yzw=nativeValue94.yzw;
vec4 nativeValue95=sourceMin((r8).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)));r8.yzw=nativeValue95.yzw;
vec4 nativeValue96=sourceMin((r9).xyzw,uintBitsToFloat(uvec4(0x3f75c28fu,0x3f75c28fu,0x3f75c28fu,0x3f75c28fu)));r9.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001cu,0x0000001cu,0x0000001cu,0x0000001cu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u))),floatBitsToUint((r2).zzzz),floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))));r5.z=nativeValue97.z;
vec4 nativeValue98=sourceMax(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb7[int(floatBitsToInt(r5).z)+0]).yyyy);r6.w=nativeValue98.w;
vec4 nativeValue99=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f75c28fu,0x3f75c28fu,0x3f75c28fu,0x3f75c28fu)));r6.w=nativeValue99.w;
vec4 nativeValue100=((r8).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r8.yzw=nativeValue100.yzw;
vec4 nativeValue101=(-((C_cb7[int(floatBitsToInt(r5).w)+0]).zwzz))+((C_cb7[int(floatBitsToInt(r5).z)+0]).zwzz);r10.xy=nativeValue101.xy;
vec4 nativeValue102=((C_cb7[int(floatBitsToInt(r5).w)+0]).zzzw)+((C_cb7[int(floatBitsToInt(r5).z)+0]).zzzw);r10.zw=nativeValue102.zw;
vec4 nativeValue103=(-((r10).xxxy))+((r10).zzzw);r10.zw=nativeValue103.zw;
vec4 nativeValue104=((r3).yyyy)+(-((r10).xyxx));r10.xy=nativeValue104.xy;
vec4 nativeValue105=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r10).zzzw);r10.zw=nativeValue105.zw;
vec4 nativeValue106=sourceSat(((r10).zwzz)*((r10).xyxx));r10.xy=nativeValue106.xy;
vec4 nativeValue107=fma((r10).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40400000u,0x40400000u)));r10.zw=nativeValue107.zw;
vec4 nativeValue108=((r10).xyxx)*((r10).xyxx);r10.xy=nativeValue108.xy;
vec4 nativeValue109=((r10).xyxx)*((r10).zwzz);r11.xy=nativeValue109.xy;
vec4 nativeValue110=fma(-((r10).zwzz),(r10).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r10.xy=nativeValue110.xy;
vec4 nativeValue111=((r10).yyyy)*((r11).xxxx);r7.w=nativeValue111.w;
vec4 nativeValue112=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r8).yyzw))*0xffffffffu);r10.yzw=nativeValue112.yzw;
vec4 nativeValue113=uintBitsToFloat(uvec4(lessThan((r8).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r11.xzw=nativeValue113.xzw;
vec4 nativeValue114=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r10).yyzw)))+(floatBitsToUint((r11).xxzw)));r10.yzw=nativeValue114.yzw;
vec4 nativeValue115=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r10).yyzw))));r10.yzw=nativeValue115.yzw;
vec4 nativeValue116=fma(-((r0).wwww),(r10).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)));r10.yzw=nativeValue116.yzw;
vec4 nativeValue117=fma((r8).yyzw,(r10).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.yzw=nativeValue117.yzw;
vec4 nativeValue118=sourceMax((r8).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r8.yzw=nativeValue118.yzw;
vec4 nativeValue119=fma((r8).yyyy,(r3).xxzw,(r1).wwww);r10.yzw=nativeValue119.yzw;
vec4 nativeValue120=sourceMax((r10).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r10.yzw=nativeValue120.yzw;
vec4 nativeValue121=fma((r8).zzzz,(r3).xxzw,(r1).wwww);r11.xzw=nativeValue121.xzw;
vec4 nativeValue122=sourceMax((r11).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r11.xzw=nativeValue122.xzw;
vec4 nativeValue123=fma((r8).wwww,(r3).xxzw,(r1).wwww);r8.yzw=nativeValue123.yzw;
vec4 nativeValue124=sourceMax((r8).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r8.yzw=nativeValue124.yzw;
vec4 nativeValue125=sourceMax((r10).wwww,(r10).zzzz);r12.x=nativeValue125.x;
vec4 nativeValue126=sourceMax((r10).yyyy,(r12).xxxx);r12.x=nativeValue126.x;
vec4 nativeValue127=(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f2aaaabu,0x3eaaaaabu)))+((C_cb7[int(floatBitsToInt(r8).x)+0]).xxxx);r12.yzw=nativeValue127.yzw;
vec4 nativeValue128=fract((r12).yyzw);r12.yzw=nativeValue128.yzw;
vec4 nativeValue129=fma((r12).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0400000u,0xc0400000u,0xc0400000u)));r12.yzw=nativeValue129.yzw;
vec4 nativeValue130=sourceSat((abs((r12).yyzw))+(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u))));r12.yzw=nativeValue130.yzw;
vec4 nativeValue131=((r12).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r12.yzw=nativeValue131.yzw;
vec4 nativeValue132=fma((r9).yyyy,(r12).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)));r12.yzw=nativeValue132.yzw;
vec4 nativeValue133=((r12).yzwy)*((r12).xxxx);r12.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r9).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3f400000u,0x3e800000u,0x3f400000u)));r13.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=fma(-((r13).xxxx),(r10).yzwy,(r10).yzwy);r9.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((r13).yyyy,(r12).xyzx,(r9).xyzx);r9.xyz=nativeValue136.xyz;
vec4 nativeValue137=sourceMax((r11).wwww,(r11).zzzz);r10.y=nativeValue137.y;
vec4 nativeValue138=sourceMax((r10).yyyy,(r11).xxxx);r10.y=nativeValue138.y;
vec4 nativeValue139=(uintBitsToFloat(uvec4(0x3f800000u,0x3f2aaaabu,0x3eaaaaabu,0x00000000u)))+((C_cb7[int(floatBitsToInt(r8).x)+0]).zzzz);r12.xyz=nativeValue139.xyz;
vec4 nativeValue140=fract((r12).xyzx);r12.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r12).xyzx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x00000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0x00000000u)));r12.xyz=nativeValue141.xyz;
vec4 nativeValue142=sourceSat((abs((r12).xyzx))+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u))));r12.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r12).xyzx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r12.xyz=nativeValue143.xyz;
vec4 nativeValue144=fma((r9).wwww,(r12).xyzx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r12.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r10).yyyy)*((r12).xxyz);r10.yzw=nativeValue145.yzw;
vec4 nativeValue146=fma(-((r13).zzzz),(r11).xxzw,(r11).xxzw);r11.xzw=nativeValue146.xzw;
vec4 nativeValue147=fma((r13).wwww,(r10).yyzw,(r11).xxzw);r10.yzw=nativeValue147.yzw;
vec4 nativeValue148=sourceMax((r8).wwww,(r8).zzzz);r8.x=nativeValue148.x;
vec4 nativeValue149=sourceMax((r8).xxxx,(r8).yyyy);r8.x=nativeValue149.x;
vec4 nativeValue150=(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f2aaaabu,0x3eaaaaabu)))+((C_cb7[int(floatBitsToInt(r5).z)+0]).xxxx);r11.xzw=nativeValue150.xzw;
vec4 nativeValue151=fract((r11).xxzw);r11.xzw=nativeValue151.xzw;
vec4 nativeValue152=fma((r11).xxzw,uintBitsToFloat(uvec4(0x40c00000u,0x00000000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0x00000000u,0xc0400000u,0xc0400000u)));r11.xzw=nativeValue152.xzw;
vec4 nativeValue153=sourceSat((abs((r11).xxzw))+(uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0xbf800000u,0xbf800000u))));r11.xzw=nativeValue153.xzw;
vec4 nativeValue154=((r11).xxzw)+(uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0xbf800000u,0xbf800000u)));r11.xzw=nativeValue154.xzw;
vec4 nativeValue155=fma((r6).wwww,(r11).xxzw,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x3f800000u)));r11.xzw=nativeValue155.xzw;
vec4 nativeValue156=((r8).xxxx)*((r11).xxzw);r11.xzw=nativeValue156.xzw;
vec4 nativeValue157=((r6).wwww)*(uintBitsToFloat(uvec4(0x3e800000u,0x3f400000u,0x00000000u,0x00000000u)));r12.xy=nativeValue157.xy;
vec4 nativeValue158=fma(-((r12).xxxx),(r8).yzwy,(r8).yzwy);r8.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r12).yyyy,(r11).xzwx,(r8).xyzx);r8.xyz=nativeValue159.xyz;
vec4 nativeValue160=((r7).wwww)*((r10).yyzw);r10.yzw=nativeValue160.yzw;
vec4 nativeValue161=fma((r9).xyzx,(r10).xxxx,(r10).yzwy);r9.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r8).xyzx,(r11).yyyy,(r9).xyzx);r7.xyz=nativeValue162.xyz;
break;
case 3u:
vec4 nativeValue163=uintBitsToFloat((floatBitsToUint((r5).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r5.z=nativeValue163.z;
vec4 nativeValue164=sourceMax(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb7[int(floatBitsToInt(r5).z)+0]).yyww);r8.xyzw=nativeValue164.xyzw;
vec4 nativeValue165=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001cu,0x0000001cu,0x0000001cu,0x0000001cu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u))),floatBitsToUint((r2).zzzz),floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))));r6.w=nativeValue165.w;
vec4 nativeValue166=sourceMax(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb7[int(floatBitsToInt(r6).w)+0]).xyxx);r9.xy=nativeValue166.xy;
vec4 nativeValue167=sourceMin((r9).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue167.xy;
vec4 nativeValue168=sourceMin((r8).xyzw,uintBitsToFloat(uvec4(0x3f75c28fu,0x3f75c28fu,0x3f75c28fu,0x3f75c28fu)));r8.xyzw=nativeValue168.xyzw;
vec4 nativeValue169=((r9).xyxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r9.xy=nativeValue169.xy;
vec4 nativeValue170=(-((C_cb7[int(floatBitsToInt(r5).w)+0]).wwww))+((C_cb7[int(floatBitsToInt(r5).w)+0]).zzzz);r6.w=nativeValue170.w;
vec4 nativeValue171=((C_cb7[int(floatBitsToInt(r5).w)+0]).wwww)+((C_cb7[int(floatBitsToInt(r5).w)+0]).zzzz);r7.w=nativeValue171.w;
vec4 nativeValue172=(-((r6).wwww))+((r7).wwww);r7.w=nativeValue172.w;
vec4 nativeValue173=((r3).yyyy)+(-((r6).wwww));r6.w=nativeValue173.w;
vec4 nativeValue174=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r7).wwww);r7.w=nativeValue174.w;
vec4 nativeValue175=sourceSat(((r6).wwww)*((r7).wwww));r6.w=nativeValue175.w;
vec4 nativeValue176=fma((r6).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r7.w=nativeValue176.w;
vec4 nativeValue177=((r6).wwww)*((r6).wwww);r6.w=nativeValue177.w;
vec4 nativeValue178=((r6).wwww)*((r7).wwww);r9.z=nativeValue178.z;
vec4 nativeValue179=fma(-((r7).wwww),(r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue179.w;
vec4 nativeValue180=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r9).xyxx))*0xffffffffu);r10.xy=nativeValue180.xy;
vec4 nativeValue181=uintBitsToFloat(uvec4(lessThan((r9).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r10.zw=nativeValue181.zw;
vec4 nativeValue182=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r10).xyxx)))+(floatBitsToUint((r10).zwzz)));r10.xy=nativeValue182.xy;
vec4 nativeValue183=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r10).xyxx))));r10.xy=nativeValue183.xy;
vec4 nativeValue184=fma(-((r0).wwww),(r10).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r10.xy=nativeValue184.xy;
vec4 nativeValue185=fma((r9).xyxx,(r10).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r9.xy=nativeValue185.xy;
vec4 nativeValue186=sourceMax((r9).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue186.xy;
vec4 nativeValue187=fma((r9).xxxx,(r3).xzwx,(r1).wwww);r10.xyz=nativeValue187.xyz;
vec4 nativeValue188=sourceMax((r10).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r10.xyz=nativeValue188.xyz;
vec4 nativeValue189=fma((r9).yyyy,(r3).xzxw,(r1).wwww);r9.xyw=nativeValue189.xyw;
vec4 nativeValue190=sourceMax((r9).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r9.xyw=nativeValue190.xyw;
vec4 nativeValue191=sourceMax((r10).zzzz,(r10).yyyy);r7.w=nativeValue191.w;
vec4 nativeValue192=sourceMax((r7).wwww,(r10).xxxx);r7.w=nativeValue192.w;
vec4 nativeValue193=(uintBitsToFloat(uvec4(0x3f800000u,0x3f2aaaabu,0x3eaaaaabu,0x00000000u)))+((C_cb7[int(floatBitsToInt(r5).z)+0]).xxxx);r11.xyz=nativeValue193.xyz;
vec4 nativeValue194=fract((r11).xyzx);r11.xyz=nativeValue194.xyz;
vec4 nativeValue195=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x00000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0x00000000u)));r11.xyz=nativeValue195.xyz;
vec4 nativeValue196=sourceSat((abs((r11).xyzx))+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u))));r11.xyz=nativeValue196.xyz;
vec4 nativeValue197=((r11).xyzx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue197.xyz;
vec4 nativeValue198=fma((r8).yyyy,(r11).xyzx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r11.xyz=nativeValue198.xyz;
vec4 nativeValue199=((r7).wwww)*((r11).xyzx);r11.xyz=nativeValue199.xyz;
vec4 nativeValue200=((r8).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3f400000u,0x3e800000u,0x3f400000u)));r12.xyzw=nativeValue200.xyzw;
vec4 nativeValue201=fma(-((r12).xxxx),(r10).xyzx,(r10).xyzx);r8.xyz=nativeValue201.xyz;
vec4 nativeValue202=fma((r12).yyyy,(r11).xyzx,(r8).xyzx);r8.xyz=nativeValue202.xyz;
vec4 nativeValue203=sourceMax((r9).wwww,(r9).yyyy);r7.w=nativeValue203.w;
vec4 nativeValue204=sourceMax((r7).wwww,(r9).xxxx);r7.w=nativeValue204.w;
vec4 nativeValue205=(uintBitsToFloat(uvec4(0x3f800000u,0x3f2aaaabu,0x3eaaaaabu,0x00000000u)))+((C_cb7[int(floatBitsToInt(r5).z)+0]).zzzz);r10.xyz=nativeValue205.xyz;
vec4 nativeValue206=fract((r10).xyzx);r10.xyz=nativeValue206.xyz;
vec4 nativeValue207=fma((r10).xyzx,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x00000000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0x00000000u)));r10.xyz=nativeValue207.xyz;
vec4 nativeValue208=sourceSat((abs((r10).xyzx))+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u))));r10.xyz=nativeValue208.xyz;
vec4 nativeValue209=((r10).xyzx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r10.xyz=nativeValue209.xyz;
vec4 nativeValue210=fma((r8).wwww,(r10).xyzx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r10.xyz=nativeValue210.xyz;
vec4 nativeValue211=((r7).wwww)*((r10).xyzx);r10.xyz=nativeValue211.xyz;
vec4 nativeValue212=fma(-((r12).zzzz),(r9).xyxw,(r9).xyxw);r9.xyw=nativeValue212.xyw;
vec4 nativeValue213=fma((r12).wwww,(r10).xyxz,(r9).xyxw);r9.xyw=nativeValue213.xyw;
vec4 nativeValue214=((r9).zzzz)*((r9).xywx);r9.xyz=nativeValue214.xyz;
vec4 nativeValue215=fma((r8).xyzx,(r6).wwww,(r9).xyzx);r7.xyz=nativeValue215.xyz;
break;
case 4u:
if(floatBitsToUint((r2).xxxx).x==0u){
vec4 nativeValue216=(r5).xxxx;r8.x=nativeValue216.x;
vec4 nativeValue217=(r2).yyyy;r8.y=nativeValue217.y;
vec4 nativeValue218=(r4).xxxx;r8.z=nativeValue218.z;
vec4 nativeValue219=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue219.z;
for(;;){
vec4 nativeValue220=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r5).zzzz))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000008u,0x00000008u,0x00000008u,0x00000008u)))))))*0xffffffffu);r6.w=nativeValue220.w;
if(floatBitsToUint((r6).wwww).x!=0u)break;
vec4 nativeValue221=uintBitsToFloat((floatBitsToUint((r5).zzzz))+(floatBitsToUint((r5).wwww)));r6.w=nativeValue221.w;
vec4 nativeValue222=uintBitsToFloat((floatBitsToUint((r6).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r6.w=nativeValue222.w;
vec4 nativeValue223=uintBitsToFloat(uvec4(greaterThanEqual((r5).xxxx,(C_icb[int(floatBitsToInt(r5).z) + 0]).xxxx))*0xffffffffu);r7.w=nativeValue223.w;
vec4 nativeValue224=uintBitsToFloat(uvec4(lessThan((r5).xxxx,(C_icb[int(floatBitsToInt(r5).z) + 0]).zzzz))*0xffffffffu);r8.w=nativeValue224.w;
vec4 nativeValue225=uintBitsToFloat((floatBitsToUint((r7).wwww))&(floatBitsToUint((r8).wwww)));r7.w=nativeValue225.w;
if(floatBitsToUint((r7).wwww).x!=0u){
vec4 nativeValue226=(-((C_icb[int(floatBitsToInt(r5).z) + 0]).xxxx))+((C_icb[int(floatBitsToInt(r5).z) + 0]).zzzz);r7.w=nativeValue226.w;
vec4 nativeValue227=((r5).xxxx)+(-((C_icb[int(floatBitsToInt(r5).z) + 0]).xxxx));r8.w=nativeValue227.w;
vec4 nativeValue228=((r8).wwww)/((r7).wwww);r7.w=nativeValue228.w;
vec4 nativeValue229=fma((C_cb7[int(floatBitsToInt(r6).w)+0]).xxxx,uintBitsToFloat(uvec4(0x3b360b61u,0x3b360b61u,0x3b360b61u,0x3b360b61u)),(C_icb[int(floatBitsToInt(r5).z) + 0]).xxxx);r8.w=nativeValue229.w;
vec4 nativeValue230=(-((r8).wwww))+((C_icb[int(floatBitsToInt(r5).z) + 0]).zzzz);r9.x=nativeValue230.x;
vec4 nativeValue231=fma((r7).wwww,(r9).xxxx,(r8).wwww);r6.x=nativeValue231.x;
vec4 nativeValue232=(uintBitsToFloat(uvec4(0x3c4ccccdu,0x3c4ccccdu,0x3c4ccccdu,0x3c4ccccdu)))*((C_cb7[int(floatBitsToInt(r6).w)+0]).yyyy);r6.y=nativeValue232.y;
}else{
vec4 nativeValue233=(-((C_icb[int(floatBitsToInt(r5).z) + 0]).yyyy))+((C_icb[int(floatBitsToInt(r5).z) + 0]).xxxx);r7.w=nativeValue233.w;
vec4 nativeValue234=uintBitsToFloat(uvec4(lessThan((r5).xxxx,(C_icb[int(floatBitsToInt(r5).z) + 0]).xxxx))*0xffffffffu);r8.w=nativeValue234.w;
vec4 nativeValue235=uintBitsToFloat(uvec4(lessThan((C_icb[int(floatBitsToInt(r5).z) + 0]).yyyy,(r5).xxxx))*0xffffffffu);r9.x=nativeValue235.x;
vec4 nativeValue236=uintBitsToFloat((floatBitsToUint((r8).wwww))&(floatBitsToUint((r9).xxxx)));r8.w=nativeValue236.w;
vec4 nativeValue237=(-((r7).wwww))+((C_icb[int(floatBitsToInt(r5).z) + 0]).xxxx);r9.x=nativeValue237.x;
vec4 nativeValue238=((r5).xxxx)+(-((r9).xxxx));r9.y=nativeValue238.y;
vec4 nativeValue239=((r9).yyyy)/((r7).wwww);r7.w=nativeValue239.w;
vec4 nativeValue240=fma((C_cb7[int(floatBitsToInt(r6).w)+0]).xxxx,uintBitsToFloat(uvec4(0x3b360b61u,0x3b360b61u,0x3b360b61u,0x3b360b61u)),(C_icb[int(floatBitsToInt(r5).z) + 0]).xxxx);r9.y=nativeValue240.y;
vec4 nativeValue241=(-((r9).xxxx))+((r9).yyyy);r9.y=nativeValue241.y;
vec4 nativeValue242=fma((r7).wwww,(r9).yyyy,(r9).xxxx);r9.x=nativeValue242.x;
vec4 nativeValue243=(uintBitsToFloat(uvec4(0x3c4ccccdu,0x3c4ccccdu,0x3c4ccccdu,0x3c4ccccdu)))*((C_cb7[int(floatBitsToInt(r6).w)+0]).yyyy);r9.y=nativeValue243.y;
vec4 nativeValue244=mix((r5).xyxx,(r9).xyxx,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r6.xy=nativeValue244.xy;
}
vec4 nativeValue245=(-((r5).xxxx))+((r6).xxxx);r6.x=nativeValue245.x;
vec4 nativeValue246=((r6).xyxz)+((r8).xyxz);r6.xyw=nativeValue246.xyw;
vec4 nativeValue247=sourceMax((r6).xywx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r8.xyz=nativeValue247.xyz;
vec4 nativeValue248=uintBitsToFloat((floatBitsToUint((r5).zzzz))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r5.z=nativeValue248.z;
}
vec4 nativeValue249=((r8).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f2aaaabu,0x00000000u,0x3eaaaaabu)));r6.xyw=nativeValue249.xyw;
vec4 nativeValue250=fract((r6).xyxw);r6.xyw=nativeValue250.xyw;
vec4 nativeValue251=fma((r6).xyxw,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x00000000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0x00000000u,0xc0400000u)));r6.xyw=nativeValue251.xyw;
vec4 nativeValue252=sourceSat((abs((r6).xyxw))+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u))));r6.xyw=nativeValue252.xyw;
vec4 nativeValue253=((r6).xyxw)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r6.xyw=nativeValue253.xyw;
vec4 nativeValue254=fma((r8).yyyy,(r6).xyxw,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)));r6.xyw=nativeValue254.xyw;
vec4 nativeValue255=((r6).xywx)*((r8).zzzz);r7.xyz=nativeValue255.xyz;
}else{
vec4 nativeValue256=(r1).xyzx;r7.xyz=nativeValue256.xyz;
}
break;
case 5u:
vec4 nativeValue257=uintBitsToFloat((floatBitsToUint((r5).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r5.z=nativeValue257.z;
vec4 nativeValue258=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001cu,0x0000001cu,0x0000001cu,0x0000001cu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000004u,0x00000004u,0x00000004u,0x00000004u))),floatBitsToUint((r2).zzzz),floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))));r5.w=nativeValue258.w;
vec4 nativeValue259=sourceSat(((C_cb7[int(floatBitsToInt(r5).z)+0]).yyyy)+((C_cb7[int(floatBitsToInt(r5).z)+0]).xxxx));r6.x=nativeValue259.x;
vec4 nativeValue260=((r5).xxxx)+(-((C_cb7[int(floatBitsToInt(r5).w)+0]).xxxx));r6.y=nativeValue260.y;
vec4 nativeValue261=(-(abs((r6).yyyy)))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue261.w;
vec4 nativeValue262=sourceMin((r6).wwww,abs((r6).yyyy));r6.y=nativeValue262.y;
vec4 nativeValue263=fma(-((C_cb7[int(floatBitsToInt(r5).w)+0]).yyyy),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r6).yyyy);r6.y=nativeValue263.y;
vec4 nativeValue264=sourceMax(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(C_cb7[int(floatBitsToInt(r5).w)+0]).zzzz);r5.w=nativeValue264.w;
vec4 nativeValue265=sourceSat(((r6).yyyy)/((r5).wwww));r5.w=nativeValue265.w;
vec4 nativeValue266=((r5).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.w=nativeValue266.w;
vec4 nativeValue267=fma((r5).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r6.y=nativeValue267.y;
vec4 nativeValue268=((r5).wwww)*((r5).wwww);r5.w=nativeValue268.w;
vec4 nativeValue269=((r5).wwww)*((r6).yyyy);r5.w=nativeValue269.w;
vec4 nativeValue270=((r2).yyyy)+(-((C_cb7[int(floatBitsToInt(r5).z)+0]).xxxx));r6.y=nativeValue270.y;
vec4 nativeValue271=((r6).xxxx)+(-((C_cb7[int(floatBitsToInt(r5).z)+0]).xxxx));r6.x=nativeValue271.x;
vec4 nativeValue272=sourceMax((r6).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r6.x=nativeValue272.x;
vec4 nativeValue273=sourceSat(((r6).yyyy)/((r6).xxxx));r6.x=nativeValue273.x;
vec4 nativeValue274=fma((r6).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r6.y=nativeValue274.y;
vec4 nativeValue275=((r6).xxxx)*((r6).xxxx);r6.x=nativeValue275.x;
vec4 nativeValue276=((r6).xxxx)*((r6).yyyy);r6.x=nativeValue276.x;
vec4 nativeValue277=((r5).wwww)*((r6).xxxx);r5.w=nativeValue277.w;
vec4 nativeValue278=fma((C_cb7[int(floatBitsToInt(r5).z)+0]).zzzz,(r5).wwww,(r5).xxxx);r6.x=nativeValue278.x;
vec4 nativeValue279=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r6).xxxx))*0xffffffffu);r6.y=nativeValue279.y;
vec4 nativeValue280=fract((r6).xxxx);r6.x=nativeValue280.x;
vec4 nativeValue281=(-((r6).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue281.w;
vec4 nativeValue282=mix((r6).wwww,(r6).xxxx,notEqual(floatBitsToUint((r6).yyyy),uvec4(0u)));r6.x=nativeValue282.x;
vec4 nativeValue283=sourceSat(fma((C_cb7[int(floatBitsToInt(r5).z)+0]).wwww,(r5).wwww,(r2).yyyy));r5.z=nativeValue283.z;
vec4 nativeValue284=((r6).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f2aaaabu,0x00000000u,0x3eaaaaabu)));r6.xyw=nativeValue284.xyw;
vec4 nativeValue285=fract((r6).xyxw);r6.xyw=nativeValue285.xyw;
vec4 nativeValue286=fma((r6).xyxw,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x00000000u,0x40c00000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0x00000000u,0xc0400000u)));r6.xyw=nativeValue286.xyw;
vec4 nativeValue287=sourceSat((abs((r6).xyxw))+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u))));r6.xyw=nativeValue287.xyw;
vec4 nativeValue288=((r6).xyxw)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r6.xyw=nativeValue288.xyw;
vec4 nativeValue289=fma((r5).zzzz,(r6).xyxw,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x3f800000u)));r6.xyw=nativeValue289.xyw;
vec4 nativeValue290=((r4).xxxx)*((r6).xywx);r7.xyz=nativeValue290.xyz;
break;
default:
vec4 nativeValue291=(r1).xyzx;r7.xyz=nativeValue291.xyz;
break;
}
vec4 nativeValue292=((r7).xyxz)*(uintBitsToFloat(uvec4(0x404ccccdu,0x404ccccdu,0x00000000u,0x404ccccdu)));r6.xyw=nativeValue292.xyw;
vec4 nativeValue293=vec4(dot((uintBitsToFloat(uvec4(0x3f788935u,0x3cdce641u,0x3b0a1e12u,0x00000000u))).xyz,((r6).xywx).xyz));r7.x=nativeValue293.x;
vec4 nativeValue294=vec4(dot((uintBitsToFloat(uvec4(0x3c346c4bu,0x3f7ca3d8u,0x3b0c5cafu,0x00000000u))).xyz,((r6).xywx).xyz));r7.y=nativeValue294.y;
vec4 nativeValue295=vec4(dot((uintBitsToFloat(uvec4(0x3c33156bu,0x3cdcb2e8u,0x3f76515du,0x00000000u))).xyz,((r6).xywx).xyz));r7.z=nativeValue295.z;
vec4 nativeValue296=((r7).xyxz)+(uintBitsToFloat(uvec4(0x3cc9590fu,0x3cc9590fu,0x00000000u,0x3cc9590fu)));r6.xyw=nativeValue296.xyw;
vec4 nativeValue297=fma((r7).xyxz,(r6).xyxw,uintBitsToFloat(uvec4(0xb8bddeafu,0xb8bddeafu,0x00000000u,0xb8bddeafu)));r6.xyw=nativeValue297.xyw;
vec4 nativeValue298=fma((r7).xyzx,uintBitsToFloat(uvec4(0x3f7bd5aau,0x3f7bd5aau,0x3f7bd5aau,0x00000000u)),uintBitsToFloat(uvec4(0x3eddabc1u,0x3eddabc1u,0x3eddabc1u,0x00000000u)));r9.xyz=nativeValue298.xyz;
vec4 nativeValue299=fma((r7).xyzx,(r9).xyzx,uintBitsToFloat(uvec4(0x3e73cb81u,0x3e73cb81u,0x3e73cb81u,0x00000000u)));r7.xyz=nativeValue299.xyz;
vec4 nativeValue300=((r6).xyxw)/((r7).xyxz);r6.xyw=nativeValue300.xyw;
vec4 nativeValue301=sourceSat(vec4(dot((uintBitsToFloat(uvec4(0x3fcd6873u,0xbf07f4dcu,0xbd96e04cu,0x00000000u))).xyz,((r6).xywx).xyz)));r7.x=nativeValue301.x;
vec4 nativeValue302=sourceSat(vec4(dot((uintBitsToFloat(uvec4(0xbdd10f52u,0x3f8dd734u,0xbbc63f14u,0x00000000u))).xyz,((r6).xywx).xyz)));r7.y=nativeValue302.y;
vec4 nativeValue303=sourceSat(vec4(dot((uintBitsToFloat(uvec4(0xbb564d7fu,0xbd950332u,0x3f89bb06u,0x00000000u))).xyz,((r6).xywx).xyz)));r7.z=nativeValue303.z;
vec4 nativeValue304=fma((r7).xxyz,(C_cb7[int(floatBitsToInt(r2).w)+0]).yyyy,(r4).yyzw);r4.yzw=nativeValue304.yzw;
vec4 nativeValue305=uintBitsToFloat((floatBitsToUint((r2).zzzz))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r2.z=nativeValue305.z;
}
vec4 nativeValue306=((r0).xyzx)+((r4).yzwy);o0.xyz=nativeValue306.xyz;
vec4 nativeValue307=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue307.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 o0;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
