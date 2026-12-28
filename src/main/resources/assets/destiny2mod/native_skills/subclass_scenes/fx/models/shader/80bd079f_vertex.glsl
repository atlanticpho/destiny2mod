#version 430
uniform vec4 C_cb0[9];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14,r15,r16;
vec4 nativeValue0=uintBitsToFloat(min(floatBitsToUint((v4).xxxx),floatBitsToUint((C_cb1[4]).wwww)));r0.x=nativeValue0.x;
vec4 nativeValue1=sourceLoad_t0(floatBitsToUint((r0).xxxx)).xyzw;r0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[1]).xxxx);r1.w=nativeValue3.w;
vec4 nativeAngle4=(r1).wwww;
vec4 nativeValue4=sin(nativeAngle4);r2.x=nativeValue4.x;
vec4 nativeValue5=cos(nativeAngle4);r3.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((C_cb0[0]).xyzx).xyz,((C_cb0[0]).xyzx).xyz));r1.w=nativeValue6.w;
vec4 nativeValue7=inversesqrt((r1).wwww);r1.w=nativeValue7.w;
vec4 nativeValue8=((r1).wwww)*((C_cb0[0]).xxyz);r2.yzw=nativeValue8.yzw;
vec4 nativeValue9=((r2).yzwy)*((r2).xxxx);r2.xyz=nativeValue9.xyz;
vec4 nativeValue10=((r1).zzxy)*(-((r2).yyzx));r3.yzw=nativeValue10.yzw;
vec4 nativeValue11=fma((r1).yzxy,-((r2).zxyz),-((r3).yzwy));r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r1).xyzx).xyz,(-((r2).xyzx)).xyz));r1.w=nativeValue12.w;
vec4 nativeValue13=-((r1).wwww);r4.w=nativeValue13.w;
vec4 nativeValue14=((r1).xyzx)*((r3).xxxx);r5.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue15.w;
vec4 nativeValue16=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r2).zzxy)*((r4).yyzx);r3.yzw=nativeValue17.yzw;
vec4 nativeValue18=fma((r2).yyzx,(r4).zzxy,-((r3).yyzw));r3.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((r3).xxxx,(r4).xxyz,(r3).yyzw);r3.yzw=nativeValue19.yzw;
vec4 nativeValue20=fma((r4).wwww,(r2).xxyz,(r3).yyzw);r3.yzw=nativeValue20.yzw;
vec4 nativeValue21=(-((r2).yzxy))*((v1).zxyz);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((v1).yzxy,-((r2).zxyz),-((r4).xyzx));r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=vec4(dot(((v1).xyzx).xyz,(-((r2).xyzx)).xyz));r1.w=nativeValue23.w;
vec4 nativeValue24=-((r1).wwww);r4.w=nativeValue24.w;
vec4 nativeValue25=(v1).xyzx;r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue26.w;
vec4 nativeValue27=fma((r3).xxxx,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r2).zxyz)*((r4).yzxy);r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r2).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r3).xxxx,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r4).wwww,(r2).xyzx,(r4).xyzx);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=(-((r2).yzxy))*((v2).zxyz);r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((v2).yzxy,-((r2).zxyz),-((r5).xyzx));r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=vec4(dot(((v2).xyzx).xyz,(-((r2).xyzx)).xyz));r1.w=nativeValue34.w;
vec4 nativeValue35=-((r1).wwww);r5.w=nativeValue35.w;
vec4 nativeValue36=(v2).xyzx;r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue37.w;
vec4 nativeValue38=fma((r3).xxxx,(r6).xyzw,(r5).xyzw);r5.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r2).zxyz)*((r5).yzxy);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r2).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r3).xxxx,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r5).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=(-((r1).xyzx))+((r3).yzwy);r3.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceSat(fma((r0).zzzz,(C_cb0[2]).xxxx,(C_cb0[2]).yyyy));r1.w=nativeValue44.w;
vec4 nativeValue45=((r0).zzzz)+((C_cb0[3]).xxxx);r2.w=nativeValue45.w;
vec4 nativeValue46=fma((C_cb0[4]).wwww,(r2).wwww,(C_cb0[4]).zzzz);r2.w=nativeValue46.w;
vec4 nativeValue47=((r2).wwww)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.w=nativeValue47.w;
vec4 nativeValue48=roundEven((r2).wwww);r3.w=nativeValue48.w;
vec4 nativeValue49=((r2).wwww)+(-((r3).wwww));r2.w=nativeValue49.w;
vec4 nativeValue50=fma(abs((r2).wwww),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r3.w=nativeValue50.w;
vec4 nativeValue51=((r2).wwww)*((r3).wwww);r2.w=nativeValue51.w;
vec4 nativeValue52=fma(abs((r2).wwww),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r3.w=nativeValue52.w;
vec4 nativeValue53=((r2).wwww)*((r3).wwww);r2.w=nativeValue53.w;
vec4 nativeValue54=fma((C_cb0[4]).xxxx,(r2).wwww,(C_cb0[4]).yyyy);r2.w=nativeValue54.w;
vec4 nativeValue55=((r1).wwww)*((r2).wwww);r5.x=nativeValue55.x;
vec4 nativeValue56=((r0).zzzz)+((C_cb0[5]).xxxx);r2.w=nativeValue56.w;
vec4 nativeValue57=fma((C_cb0[6]).wwww,(r2).wwww,(C_cb0[6]).zzzz);r2.w=nativeValue57.w;
vec4 nativeValue58=((r2).wwww)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.w=nativeValue58.w;
vec4 nativeValue59=roundEven((r2).wwww);r3.w=nativeValue59.w;
vec4 nativeValue60=((r2).wwww)+(-((r3).wwww));r2.w=nativeValue60.w;
vec4 nativeValue61=fma(abs((r2).wwww),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r3.w=nativeValue61.w;
vec4 nativeValue62=((r2).wwww)*((r3).wwww);r2.w=nativeValue62.w;
vec4 nativeValue63=fma(abs((r2).wwww),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r3.w=nativeValue63.w;
vec4 nativeValue64=((r2).wwww)*((r3).wwww);r2.w=nativeValue64.w;
vec4 nativeValue65=fma((C_cb0[6]).xxxx,(r2).wwww,(C_cb0[6]).yyyy);r2.w=nativeValue65.w;
vec4 nativeValue66=((r1).wwww)*((r2).wwww);r5.y=nativeValue66.y;
vec4 nativeValue67=((r0).zzzz)+((C_cb0[7]).xxxx);r2.w=nativeValue67.w;
vec4 nativeValue68=fma((C_cb0[8]).wwww,(r2).wwww,(C_cb0[8]).zzzz);r2.w=nativeValue68.w;
vec4 nativeValue69=((r2).wwww)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.w=nativeValue69.w;
vec4 nativeValue70=roundEven((r2).wwww);r3.w=nativeValue70.w;
vec4 nativeValue71=((r2).wwww)+(-((r3).wwww));r2.w=nativeValue71.w;
vec4 nativeValue72=fma(abs((r2).wwww),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r3.w=nativeValue72.w;
vec4 nativeValue73=((r2).wwww)*((r3).wwww);r2.w=nativeValue73.w;
vec4 nativeValue74=fma(abs((r2).wwww),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r3.w=nativeValue74.w;
vec4 nativeValue75=((r2).wwww)*((r3).wwww);r2.w=nativeValue75.w;
vec4 nativeValue76=fma((C_cb0[8]).xxxx,(r2).wwww,(C_cb0[8]).yyyy);r2.w=nativeValue76.w;
vec4 nativeValue77=((r1).wwww)*((r2).wwww);r5.z=nativeValue77.z;
vec4 nativeValue78=((r3).xyzx)+((r5).xyzx);r3.xyz=nativeValue78.xyz;
vec4 nativeValue79=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r1.w=nativeValue79.w;
vec4 nativeValue80=intBitsToFloat(sourceFtoi((r1).wwww));r1.w=nativeValue80.w;
vec4 nativeValue81=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r1).wwww)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww)))));r2.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r3.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r4.w=nativeValue83.w;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r5.x=nativeValue84.x;
vec4 nativeValue85=mix((v4).xxxx,(r5).xxxx,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r5.x=nativeValue85.x;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r2).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r2.w=nativeValue86.w;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r2).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r2.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r5).xxxx),floatBitsToUint((r2).wwww)));r2.w=nativeValue88.w;
vec4 nativeValue89=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r2).wwww)).xyzw);r5.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=mix((r1).wwww,(r5).xxxx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r1.w=nativeValue90.w;
vec4 nativeValue91=uintBitsToFloat(floatBitsToUint((r1).wwww)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r5.x=nativeValue91.x;
vec4 nativeValue92=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r1).wwww)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r6.xy=nativeValue92.xy;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue93=vec4(floatBitsToUint((r5).zzzw));r5.zw=nativeValue93.zw;
vec4 nativeValue94=((r5).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3b808081u,0x3b808081u)));r5.zw=nativeValue94.zw;
vec4 nativeValue95=(C_cb1[int(floatBitsToInt(r5).x)+8]).wwww;r7.x=nativeValue95.x;
vec4 nativeValue96=(C_cb1[int(floatBitsToInt(r6).x)+8]).wwww;r7.y=nativeValue96.y;
vec4 nativeValue97=(C_cb1[int(floatBitsToInt(r6).y)+8]).wwww;r7.z=nativeValue97.z;
vec4 nativeValue98=uintBitsToFloat(floatBitsToUint((r5).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r1.w=nativeValue98.w;
vec4 nativeValue99=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000003u,0x00000003u)))*floatBitsToUint((r5).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000002u))));r6.zw=nativeValue99.zw;
vec4 nativeValue100=((r5).wwww)*((C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx);r8.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r5).wwww)*((C_cb1[int(floatBitsToInt(r1).w)+8]).wwww);r9.x=nativeValue101.x;
vec4 nativeValue102=((r5).wwww)*((C_cb1[int(floatBitsToInt(r6).z)+8]).wwww);r9.y=nativeValue102.y;
vec4 nativeValue103=((r5).wwww)*((C_cb1[int(floatBitsToInt(r6).w)+8]).wwww);r9.z=nativeValue103.z;
vec4 nativeValue104=((r5).wwww)*((C_cb1[int(floatBitsToInt(r6).z)+8]).xyzx);r10.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r5).wwww)*((C_cb1[int(floatBitsToInt(r6).w)+8]).xyzx);r11.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((C_cb1[int(floatBitsToInt(r5).x)+8]).xyzx,(r5).zzzz,(r8).xyzx);r8.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r7).xyzx,(r5).zzzz,(r9).xyzx);r7.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((C_cb1[int(floatBitsToInt(r6).x)+8]).xyzx,(r5).zzzz,(r10).xyzx);r9.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((C_cb1[int(floatBitsToInt(r6).y)+8]).xyzx,(r5).zzzz,(r11).xyzx);r10.xyz=nativeValue109.xyz;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r2).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.w=nativeValue110.w;
vec4 nativeValue111=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).wwww)).xyzw);r11.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=vec4(floatBitsToUint((r11).zzwz));r5.yz=nativeValue112.yz;
vec4 nativeValue113=((r5).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3b808081u,0x3b808081u,0x00000000u)));r5.yz=nativeValue113.yz;
vec4 nativeValue114=uintBitsToFloat(floatBitsToUint((r11).xxxy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000003u,0x00000003u))));r6.zw=nativeValue114.zw;
vec4 nativeValue115=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r11).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r11.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r5).yyyy)*((C_cb1[int(floatBitsToInt(r6).z)+8]).wwww);r12.x=nativeValue116.x;
vec4 nativeValue117=((r5).yyyy)*((C_cb1[int(floatBitsToInt(r11).x)+8]).wwww);r12.y=nativeValue117.y;
vec4 nativeValue118=((r5).yyyy)*((C_cb1[int(floatBitsToInt(r11).y)+8]).wwww);r12.z=nativeValue118.z;
vec4 nativeValue119=fma((r5).yyyy,(C_cb1[int(floatBitsToInt(r6).z)+8]).xyzx,(r8).xyzx);r13.xyz=nativeValue119.xyz;
vec4 nativeValue120=((r7).xyzx)+((r12).xyzx);r12.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r5).yyyy,(C_cb1[int(floatBitsToInt(r11).x)+8]).xyzx,(r9).xyzx);r14.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r5).yyyy,(C_cb1[int(floatBitsToInt(r11).y)+8]).xyzx,(r10).xyzx);r15.xyz=nativeValue122.xyz;
vec4 nativeValue123=((r5).zzzz)*((C_cb1[int(floatBitsToInt(r6).w)+8]).wwww);r16.x=nativeValue123.x;
vec4 nativeValue124=((r5).zzzz)*((C_cb1[int(floatBitsToInt(r11).z)+8]).wwww);r16.y=nativeValue124.y;
vec4 nativeValue125=((r5).zzzz)*((C_cb1[int(floatBitsToInt(r11).w)+8]).wwww);r16.z=nativeValue125.z;
vec4 nativeValue126=fma((r5).zzzz,(C_cb1[int(floatBitsToInt(r6).w)+8]).xyzx,(r13).xyzx);r8.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r12).xyzx)+((r16).xyzx);r7.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r5).zzzz,(C_cb1[int(floatBitsToInt(r11).z)+8]).xyzx,(r14).xyzx);r9.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r5).zzzz,(C_cb1[int(floatBitsToInt(r11).w)+8]).xyzx,(r15).xyzx);r10.xyz=nativeValue129.xyz;
}
}else{
vec4 nativeValue130=(C_cb1[int(floatBitsToInt(r5).x)+8]).xyzx;r8.xyz=nativeValue130.xyz;
vec4 nativeValue131=(C_cb1[int(floatBitsToInt(r5).x)+8]).wwww;r7.x=nativeValue131.x;
vec4 nativeValue132=(C_cb1[int(floatBitsToInt(r6).x)+8]).wwww;r7.y=nativeValue132.y;
vec4 nativeValue133=(C_cb1[int(floatBitsToInt(r6).y)+8]).wwww;r7.z=nativeValue133.z;
vec4 nativeValue134=(C_cb1[int(floatBitsToInt(r6).x)+8]).xyzx;r9.xyz=nativeValue134.xyz;
vec4 nativeValue135=(C_cb1[int(floatBitsToInt(r6).y)+8]).xyzx;r10.xyz=nativeValue135.xyz;
}
vec4 nativeValue136=((r1).xyzx)+((r3).xyzx);r1.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r7).xyzx)+((C_cb12[15]).xyzx);r3.xyz=nativeValue137.xyz;
vec4 nativeValue138=(r3).xxxx;r8.w=nativeValue138.w;
vec4 nativeValue139=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue139.w;
vec4 nativeValue140=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue140.x;
vec4 nativeValue141=(r3).yyyy;r9.w=nativeValue141.w;
vec4 nativeValue142=vec4(dot(((r9).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue142.y;
vec4 nativeValue143=(r3).zzzz;r10.w=nativeValue143.w;
vec4 nativeValue144=vec4(dot(((r10).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue144.z;
vec4 nativeValue145=((r5).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=fma((C_cb12[0]).xyzw,(r5).xxxx,(r1).xyzw);r1.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=fma((C_cb12[2]).xyzw,(r5).zzzz,(r1).xyzw);r1.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r1).xyzw)+((C_cb12[14]).xyzw);o7.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r1.x=nativeValue149.x;
vec4 nativeValue150=inversesqrt((r1).xxxx);r1.x=nativeValue150.x;
vec4 nativeValue151=((r1).xxxx)*((r4).xyzx);r1.xyz=nativeValue151.xyz;
vec4 nativeValue152=vec4(dot(((r8).xyzx).xyz,((r1).xyzx).xyz));r3.x=nativeValue152.x;
vec4 nativeValue153=vec4(dot(((r9).xyzx).xyz,((r1).xyzx).xyz));r3.y=nativeValue153.y;
vec4 nativeValue154=vec4(dot(((r10).xyzx).xyz,((r1).xyzx).xyz));r3.z=nativeValue154.z;
vec4 nativeValue155=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r1.x=nativeValue155.x;
vec4 nativeValue156=inversesqrt((r1).xxxx);r1.x=nativeValue156.x;
vec4 nativeValue157=((r1).xxxx)*((r2).xyzx);r1.xyz=nativeValue157.xyz;
vec4 nativeValue158=vec4(dot(((r8).xyzx).xyz,((r1).xyzx).xyz));r2.x=nativeValue158.x;
vec4 nativeValue159=vec4(dot(((r9).xyzx).xyz,((r1).xyzx).xyz));r2.y=nativeValue159.y;
vec4 nativeValue160=vec4(dot(((r10).xyzx).xyz,((r1).xyzx).xyz));r2.z=nativeValue160.z;
vec4 nativeValue161=((r2).yzxy)*((r3).zxyz);r1.xyz=nativeValue161.xyz;
vec4 nativeValue162=fma((r3).yzxy,(r2).zxyz,-((r1).xyzx));r1.xyz=nativeValue162.xyz;
vec4 nativeValue163=((r1).xyzx)*((v2).wwww);o2.xyz=nativeValue163.xyz;
vec4 nativeValue164=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue164.xyzw;
vec4 nativeValue165=sourceSat(((r3).zzzz)*((C_cb1[7]).zzzz));r1.x=nativeValue165.x;
vec4 nativeValue166=sourceSat(((r1).xxxx)+((C_cb1[7]).wwww));o0.w=nativeValue166.w;
vec4 nativeValue167=((r5).xyzx)+((C_cb12[7]).xyzx);o4.xyz=nativeValue167.xyz;
vec4 nativeValue168=(r3).xyzx;o0.xyz=nativeValue168.xyz;
vec4 nativeValue169=(v0).zzzz;o1.w=nativeValue169.w;
vec4 nativeValue170=(r2).xyzx;o1.xyz=nativeValue170.xyz;
vec4 nativeValue171=(r0).xyzw;o6.xyzw=nativeValue171.xyzw;
vec4 nativeValue172=(v0).xyzx;o5.xyz=nativeValue172.xyz;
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
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD8;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyzw=(Attribute_NORMAL0).xyzw;v2.xyzw=(Attribute_TANGENT0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;Native_TEXCOORD5.xyz=o5.xyz;Native_TEXCOORD8.xyzw=o6.xyzw;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
