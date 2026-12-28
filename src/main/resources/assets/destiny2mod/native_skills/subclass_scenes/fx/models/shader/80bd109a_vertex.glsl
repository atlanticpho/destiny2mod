#version 430
uniform vec4 C_cb0[14];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[24];
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}
uniform usamplerBuffer C_t1_load;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14,r15,r16;
vec4 nativeValue0=uintBitsToFloat(min(floatBitsToUint((v4).xxxx),floatBitsToUint((C_cb1[4]).wwww)));r0.x=nativeValue0.x;
vec4 nativeValue1=sourceLoad_t0(floatBitsToUint((r0).xxxx)).xyzw;r0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=fma((r0).yyyy,(C_cb0[10]).xxxx,(C_cb0[9]).xxxx);r1.w=nativeValue3.w;
vec4 nativeValue4=((r1).wwww)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r1.w=nativeValue4.w;
vec4 nativeAngle5=(r1).wwww;
vec4 nativeValue5=sin(nativeAngle5);r2.x=nativeValue5.x;
vec4 nativeValue6=cos(nativeAngle5);r3.x=nativeValue6.x;
vec4 nativeValue7=vec4(dot(((C_cb0[8]).xyzx).xyz,((C_cb0[8]).xyzx).xyz));r1.w=nativeValue7.w;
vec4 nativeValue8=inversesqrt((r1).wwww);r1.w=nativeValue8.w;
vec4 nativeValue9=((r1).wwww)*((C_cb0[8]).xxyz);r2.yzw=nativeValue9.yzw;
vec4 nativeValue10=((r2).yzwy)*((r2).xxxx);r2.xyz=nativeValue10.xyz;
vec4 nativeValue11=((r1).zzxy)*(-((r2).yyzx));r3.yzw=nativeValue11.yzw;
vec4 nativeValue12=fma((r1).yzxy,-((r2).zxyz),-((r3).yzwy));r4.xyz=nativeValue12.xyz;
vec4 nativeValue13=vec4(dot(((r1).xyzx).xyz,(-((r2).xyzx)).xyz));r1.w=nativeValue13.w;
vec4 nativeValue14=-((r1).wwww);r4.w=nativeValue14.w;
vec4 nativeValue15=((r1).xyzx)*((r3).xxxx);r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue16.w;
vec4 nativeValue17=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=((r2).zzxy)*((r4).yyzx);r3.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((r2).yyzx,(r4).zzxy,-((r3).yyzw));r3.yzw=nativeValue19.yzw;
vec4 nativeValue20=fma((r3).xxxx,(r4).xxyz,(r3).yyzw);r3.yzw=nativeValue20.yzw;
vec4 nativeValue21=fma((r4).wwww,(r2).xxyz,(r3).yyzw);r3.yzw=nativeValue21.yzw;
vec4 nativeValue22=(-((r2).yzxy))*((v1).zxyz);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((v1).yzxy,-((r2).zxyz),-((r4).xyzx));r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((v1).xyzx).xyz,(-((r2).xyzx)).xyz));r1.w=nativeValue24.w;
vec4 nativeValue25=-((r1).wwww);r4.w=nativeValue25.w;
vec4 nativeValue26=(v1).xyzx;r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue27.w;
vec4 nativeValue28=fma((r3).xxxx,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r2).zxyz)*((r4).yzxy);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r2).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r3).xxxx,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r4).wwww,(r2).xyzx,(r4).xyzx);r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r4).xyzx)+(-((v1).xyzx));r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=(-((r2).yzxy))*((v2).zxyz);r6.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((v2).yzxy,-((r2).zxyz),-((r6).xyzx));r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((v2).xyzx).xyz,(-((r2).xyzx)).xyz));r1.w=nativeValue36.w;
vec4 nativeValue37=-((r1).wwww);r6.w=nativeValue37.w;
vec4 nativeValue38=(v2).xyzx;r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.w=nativeValue39.w;
vec4 nativeValue40=fma((r3).xxxx,(r7).xyzw,(r6).xyzw);r6.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r2).zxyz)*((r6).yzxy);r8.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r2).yzxy,(r6).zxyz,-((r8).xyzx));r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r3).xxxx,(r6).xyzx,(r8).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r6).wwww,(r2).xyzx,(r6).xyzx);r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r2).xyzx)+(-((v2).xyzx));r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=(-((r1).xyzx))+((r3).yzwy);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r0).yyyy,(C_cb0[13]).xxxx,(C_cb0[12]).xxxx);r1.w=nativeValue47.w;
vec4 nativeValue48=((r1).wwww)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r1.w=nativeValue48.w;
vec4 nativeAngle49=(r1).wwww;
vec4 nativeValue49=sin(nativeAngle49);r3.x=nativeValue49.x;
vec4 nativeValue50=cos(nativeAngle49);r8.x=nativeValue50.x;
vec4 nativeValue51=vec4(dot(((C_cb0[11]).xyzx).xyz,((C_cb0[11]).xyzx).xyz));r1.w=nativeValue51.w;
vec4 nativeValue52=inversesqrt((r1).wwww);r1.w=nativeValue52.w;
vec4 nativeValue53=((r1).wwww)*((C_cb0[11]).xxyz);r8.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r3).xxxx)*((r8).yyzw);r8.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r3).wyzw)*(-((r8).zwyz));r9.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r3).zwyz,-((r8).wyzw),-((r9).xyzx));r9.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r3).yzwy).xyz,(-((r8).yzwy)).xyz));r1.w=nativeValue57.w;
vec4 nativeValue58=-((r1).wwww);r9.w=nativeValue58.w;
vec4 nativeValue59=((r3).yzwy)*((r8).xxxx);r10.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.w=nativeValue60.w;
vec4 nativeValue61=((r9).xyzw)+((r10).xyzw);r9.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r8).wyzw)*((r9).yzxy);r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r8).zwyz,(r9).zxyz,-((r10).xyzx));r10.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r8).xxxx,(r9).xyzx,(r10).xyzx);r9.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r9).wwww,(r8).yzwy,(r9).xyzx);r9.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r4).zxyz)*(-((r8).zwyz));r10.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r4).yzxy,-((r8).wyzw),-((r10).xyzx));r10.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r4).xyzx).xyz,(-((r8).yzwy)).xyz));r1.w=nativeValue68.w;
vec4 nativeValue69=-((r1).wwww);r10.w=nativeValue69.w;
vec4 nativeValue70=((r4).xyzx)*((r8).xxxx);r11.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.w=nativeValue71.w;
vec4 nativeValue72=((r10).xyzw)+((r11).xyzw);r10.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r8).wyzw)*((r10).yzxy);r11.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r8).zwyz,(r10).zxyz,-((r11).xyzx));r11.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r8).xxxx,(r10).xyzx,(r11).xyzx);r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r10).wwww,(r8).yzwy,(r10).xyzx);r10.xyz=nativeValue76.xyz;
vec4 nativeValue77=(-((r4).xyzx))+((r10).xyzx);r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=(-((r8).zwyz))*((v2).zxyz);r10.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((v2).yzxy,-((r8).wyzw),-((r10).xyzx));r10.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((v2).xyzx).xyz,(-((r8).yzwy)).xyz));r1.w=nativeValue80.w;
vec4 nativeValue81=-((r1).wwww);r10.w=nativeValue81.w;
vec4 nativeValue82=fma((r8).xxxx,(r7).xyzw,(r10).xyzw);r7.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r7).yzxy)*((r8).wyzw);r10.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r8).zwyz,(r7).zxyz,-((r10).xyzx));r10.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r8).xxxx,(r7).xyzx,(r10).xyzx);r7.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r7).wwww,(r8).yzwy,(r7).xyzx);r7.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r7).xyzx)+(-((v2).xyzx));r7.xyz=nativeValue87.xyz;
vec4 nativeValue88=(-((r3).yzwy))+((r9).xyzx);r3.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r4).xyzx)+((r5).xyzx);r4.xyz=nativeValue89.xyz;
vec4 nativeValue90=((r2).xyzx)+((r7).xyzx);r2.xyz=nativeValue90.xyz;
vec4 nativeValue91=((r3).xyzx)+((r6).xyzx);r3.xyz=nativeValue91.xyz;
vec4 nativeValue92=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r1.w=nativeValue92.w;
vec4 nativeValue93=intBitsToFloat(sourceFtoi((r1).wwww));r1.w=nativeValue93.w;
vec4 nativeValue94=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r1).wwww)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww)))));r2.w=nativeValue94.w;
vec4 nativeValue95=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r3.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r4.w=nativeValue96.w;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r5.x=nativeValue97.x;
vec4 nativeValue98=mix((v4).xxxx,(r5).xxxx,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r5.x=nativeValue98.x;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r2).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r2.w=nativeValue99.w;
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r2).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r2.w=nativeValue100.w;
vec4 nativeValue101=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r5).xxxx),floatBitsToUint((r2).wwww)));r2.w=nativeValue101.w;
vec4 nativeValue102=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r2).wwww)).xyzw);r5.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=mix((r1).wwww,(r5).xxxx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r1.w=nativeValue103.w;
vec4 nativeValue104=uintBitsToFloat(floatBitsToUint((r1).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r5.x=nativeValue104.x;
vec4 nativeValue105=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r1).wwww)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r6.xy=nativeValue105.xy;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue106=vec4(floatBitsToUint((r5).zzzw));r5.zw=nativeValue106.zw;
vec4 nativeValue107=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3b808081u,0x3b808081u)));r5.zw=nativeValue107.zw;
vec4 nativeValue108=(C_cb1[int(floatBitsToInt(r5).x)+8]).wwww;r7.x=nativeValue108.x;
vec4 nativeValue109=(C_cb1[int(floatBitsToInt(r6).x)+8]).wwww;r7.y=nativeValue109.y;
vec4 nativeValue110=(C_cb1[int(floatBitsToInt(r6).y)+8]).wwww;r7.z=nativeValue110.z;
vec4 nativeValue111=uintBitsToFloat(floatBitsToUint((r5).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r1.w=nativeValue111.w;
vec4 nativeValue112=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000003u,0x00000003u)))*floatBitsToUint((r5).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000002u))));r6.zw=nativeValue112.zw;
vec4 nativeValue113=((r5).wwww)*((C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r5).wwww)*((C_cb1[int(floatBitsToInt(r1).w)+8]).wwww);r9.x=nativeValue114.x;
vec4 nativeValue115=((r5).wwww)*((C_cb1[int(floatBitsToInt(r6).z)+8]).wwww);r9.y=nativeValue115.y;
vec4 nativeValue116=((r5).wwww)*((C_cb1[int(floatBitsToInt(r6).w)+8]).wwww);r9.z=nativeValue116.z;
vec4 nativeValue117=((r5).wwww)*((C_cb1[int(floatBitsToInt(r6).z)+8]).xyzx);r10.xyz=nativeValue117.xyz;
vec4 nativeValue118=((r5).wwww)*((C_cb1[int(floatBitsToInt(r6).w)+8]).xyzx);r11.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((C_cb1[int(floatBitsToInt(r5).x)+8]).xyzx,(r5).zzzz,(r8).xyzx);r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r7).xyzx,(r5).zzzz,(r9).xyzx);r7.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((C_cb1[int(floatBitsToInt(r6).x)+8]).xyzx,(r5).zzzz,(r10).xyzx);r9.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((C_cb1[int(floatBitsToInt(r6).y)+8]).xyzx,(r5).zzzz,(r11).xyzx);r10.xyz=nativeValue122.xyz;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r2).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.w=nativeValue123.w;
vec4 nativeValue124=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).wwww)).xyzw);r11.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=vec4(floatBitsToUint((r11).zzwz));r5.yz=nativeValue125.yz;
vec4 nativeValue126=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3b808081u,0x3b808081u,0x00000000u)));r5.yz=nativeValue126.yz;
vec4 nativeValue127=uintBitsToFloat(floatBitsToUint((r11).xxxy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000003u,0x00000003u))));r6.zw=nativeValue127.zw;
vec4 nativeValue128=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r11).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r11.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r5).yyyy)*((C_cb1[int(floatBitsToInt(r6).z)+8]).wwww);r12.x=nativeValue129.x;
vec4 nativeValue130=((r5).yyyy)*((C_cb1[int(floatBitsToInt(r11).x)+8]).wwww);r12.y=nativeValue130.y;
vec4 nativeValue131=((r5).yyyy)*((C_cb1[int(floatBitsToInt(r11).y)+8]).wwww);r12.z=nativeValue131.z;
vec4 nativeValue132=fma((r5).yyyy,(C_cb1[int(floatBitsToInt(r6).z)+8]).xyzx,(r8).xyzx);r13.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r7).xyzx)+((r12).xyzx);r12.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r5).yyyy,(C_cb1[int(floatBitsToInt(r11).x)+8]).xyzx,(r9).xyzx);r14.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r5).yyyy,(C_cb1[int(floatBitsToInt(r11).y)+8]).xyzx,(r10).xyzx);r15.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r5).zzzz)*((C_cb1[int(floatBitsToInt(r6).w)+8]).wwww);r16.x=nativeValue136.x;
vec4 nativeValue137=((r5).zzzz)*((C_cb1[int(floatBitsToInt(r11).z)+8]).wwww);r16.y=nativeValue137.y;
vec4 nativeValue138=((r5).zzzz)*((C_cb1[int(floatBitsToInt(r11).w)+8]).wwww);r16.z=nativeValue138.z;
vec4 nativeValue139=fma((r5).zzzz,(C_cb1[int(floatBitsToInt(r6).w)+8]).xyzx,(r13).xyzx);r8.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r12).xyzx)+((r16).xyzx);r7.xyz=nativeValue140.xyz;
vec4 nativeValue141=fma((r5).zzzz,(C_cb1[int(floatBitsToInt(r11).z)+8]).xyzx,(r14).xyzx);r9.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r5).zzzz,(C_cb1[int(floatBitsToInt(r11).w)+8]).xyzx,(r15).xyzx);r10.xyz=nativeValue142.xyz;
}
}else{
vec4 nativeValue143=(C_cb1[int(floatBitsToInt(r5).x)+8]).xyzx;r8.xyz=nativeValue143.xyz;
vec4 nativeValue144=(C_cb1[int(floatBitsToInt(r5).x)+8]).wwww;r7.x=nativeValue144.x;
vec4 nativeValue145=(C_cb1[int(floatBitsToInt(r6).x)+8]).wwww;r7.y=nativeValue145.y;
vec4 nativeValue146=(C_cb1[int(floatBitsToInt(r6).y)+8]).wwww;r7.z=nativeValue146.z;
vec4 nativeValue147=(C_cb1[int(floatBitsToInt(r6).x)+8]).xyzx;r9.xyz=nativeValue147.xyz;
vec4 nativeValue148=(C_cb1[int(floatBitsToInt(r6).y)+8]).xyzx;r10.xyz=nativeValue148.xyz;
}
vec4 nativeValue149=((r1).xyzx)+((r3).xyzx);r1.xyz=nativeValue149.xyz;
vec4 nativeValue150=((r7).xyzx)+((C_cb12[15]).xyzx);r3.xyz=nativeValue150.xyz;
vec4 nativeValue151=(r3).xxxx;r8.w=nativeValue151.w;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue152.w;
vec4 nativeValue153=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue153.x;
vec4 nativeValue154=(r3).yyyy;r9.w=nativeValue154.w;
vec4 nativeValue155=vec4(dot(((r9).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue155.y;
vec4 nativeValue156=(r3).zzzz;r10.w=nativeValue156.w;
vec4 nativeValue157=vec4(dot(((r10).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue157.z;
vec4 nativeValue158=((r5).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=fma((C_cb12[0]).xyzw,(r5).xxxx,(r1).xyzw);r1.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=fma((C_cb12[2]).xyzw,(r5).zzzz,(r1).xyzw);r1.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=((r1).xyzw)+((C_cb12[14]).xyzw);r1.xyzw=nativeValue161.xyzw;
vec4 nativeValue162=((r4).xyzx)+((v1).xyzx);r3.xyz=nativeValue162.xyz;
vec4 nativeValue163=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r2.w=nativeValue163.w;
vec4 nativeValue164=inversesqrt((r2).wwww);r2.w=nativeValue164.w;
vec4 nativeValue165=((r2).wwww)*((r3).xyzx);r3.xyz=nativeValue165.xyz;
vec4 nativeValue166=vec4(dot(((r8).xyzx).xyz,((r3).xyzx).xyz));r4.x=nativeValue166.x;
vec4 nativeValue167=vec4(dot(((r9).xyzx).xyz,((r3).xyzx).xyz));r4.y=nativeValue167.y;
vec4 nativeValue168=vec4(dot(((r10).xyzx).xyz,((r3).xyzx).xyz));r4.z=nativeValue168.z;
vec4 nativeValue169=((r2).xyzx)+((v2).xyzx);r2.xyz=nativeValue169.xyz;
vec4 nativeValue170=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r2.w=nativeValue170.w;
vec4 nativeValue171=inversesqrt((r2).wwww);r2.w=nativeValue171.w;
vec4 nativeValue172=((r2).wwww)*((r2).xyzx);r2.xyz=nativeValue172.xyz;
vec4 nativeValue173=vec4(dot(((r8).xyzx).xyz,((r2).xyzx).xyz));r3.z=nativeValue173.z;
vec4 nativeValue174=vec4(dot(((r9).xyzx).xyz,((r2).xyzx).xyz));r3.x=nativeValue174.x;
vec4 nativeValue175=vec4(dot(((r10).xyzx).xyz,((r2).xyzx).xyz));r3.y=nativeValue175.y;
vec4 nativeValue176=((r3).xyzx)*((r4).zxyz);r2.xyz=nativeValue176.xyz;
vec4 nativeValue177=fma((r4).yzxy,(r3).yzxy,-((r2).xyzx));r2.xyz=nativeValue177.xyz;
vec4 nativeValue178=((r2).xyzx)*((v2).wwww);o2.xyz=nativeValue178.xyz;
vec4 nativeValue179=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);r2.xyzw=nativeValue179.xyzw;
vec4 nativeValue180=sourceSat(((r4).zzzz)*((C_cb1[7]).zzzz));r3.w=nativeValue180.w;
vec4 nativeValue181=sourceSat(((r3).wwww)+((C_cb1[7]).wwww));o0.w=nativeValue181.w;
vec4 nativeValue182=fma((r2).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).wwww);r3.w=nativeValue182.w;
vec4 nativeValue183=fract((r3).wwww);r3.w=nativeValue183.w;
vec4 nativeValue184=((r3).wwww)+((C_cb0[1]).zzzz);r3.w=nativeValue184.w;
vec4 nativeValue185=sourceSat(fma((C_cb0[1]).yyyy,abs((r3).wwww),(C_cb0[1]).xxxx));r3.w=nativeValue185.w;
vec4 nativeValue186=fma((r3).wwww,(r0).xxxx,(C_cb0[2]).xxxx);r3.w=nativeValue186.w;
vec4 nativeValue187=((r3).wwww)*((C_cb0[3]).xxxx);r3.w=nativeValue187.w;
vec4 nativeValue188=fma((r2).wwww,(C_cb0[4]).yyyy,(C_cb0[4]).wwww);r4.w=nativeValue188.w;
vec4 nativeValue189=fract((r4).wwww);r4.w=nativeValue189.w;
vec4 nativeValue190=((r4).wwww)+((C_cb0[5]).zzzz);r4.w=nativeValue190.w;
vec4 nativeValue191=sourceSat(fma((C_cb0[5]).yyyy,abs((r4).wwww),(C_cb0[5]).xxxx));r4.w=nativeValue191.w;
vec4 nativeValue192=fma((r4).wwww,(r0).yyyy,(C_cb0[6]).xxxx);r4.w=nativeValue192.w;
vec4 nativeValue193=((r4).wwww)*((C_cb0[7]).xxxx);r4.w=nativeValue193.w;
vec4 nativeValue194=((r4).xyzx)*((r4).wwww);r6.xyz=nativeValue194.xyz;
vec4 nativeValue195=fma((r3).wwww,(r4).xyzx,(r6).xyzx);r6.xyz=nativeValue195.xyz;
vec4 nativeValue196=((r5).xyzx)+((r6).xyzx);r5.xyz=nativeValue196.xyz;
vec4 nativeValue197=((r5).xyzx)+((C_cb12[7]).xyzx);o4.xyz=nativeValue197.xyz;
vec4 nativeValue198=((r6).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue198.xyzw;
vec4 nativeValue199=fma((C_cb12[0]).xyzw,(r6).xxxx,(r5).xyzw);r5.xyzw=nativeValue199.xyzw;
vec4 nativeValue200=fma((C_cb12[2]).xyzw,(r6).zzzz,(r5).xyzw);r5.xyzw=nativeValue200.xyzw;
vec4 nativeValue201=((r1).xyzw)+((r5).xyzw);o6.xyzw=nativeValue201.xyzw;
vec4 nativeValue202=(r4).xyzx;o0.xyz=nativeValue202.xyz;
vec4 nativeValue203=(r3).zxyy;o1.xyzw=nativeValue203.xyzw;
vec4 nativeValue204=(r2).xyzw;o3.xyzw=nativeValue204.xyzw;
vec4 nativeValue205=(r0).xyzw;o5.xyzw=nativeValue205.xyzw;
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_NORMAL0;
in vec4 Attribute_TANGENT0;
in vec4 Attribute_TEXCOORD0;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD8;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyzw=(Attribute_NORMAL0).xyzw;v2.xyzw=(Attribute_TANGENT0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;Native_TEXCOORD8.xyzw=o5.xyzw;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
