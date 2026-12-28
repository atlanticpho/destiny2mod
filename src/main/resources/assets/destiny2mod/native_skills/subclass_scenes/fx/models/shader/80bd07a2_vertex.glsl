#version 430
uniform vec4 C_cb0[9];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[24];
uniform samplerBuffer C_t0_load;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.x>=uint(textureSize(C_t0_load)))return C_t0_outOfBounds;return texelFetch(C_t0_load,int(address.x));}
uniform usamplerBuffer C_t1_load;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}
uniform sampler2D C_t2_load;uniform int C_t2_mipCount;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.w>=uint(C_t2_mipCount))return C_t2_outOfBounds;ivec2 extent=textureSize(C_t2_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t2_outOfBounds;return texelFetch(C_t2_load,ivec2(address.xy),int(address.w));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13;
vec4 nativeValue0=uintBitsToFloat(min(floatBitsToUint((v4).xxxx),floatBitsToUint((C_cb1[4]).wwww)));r0.x=nativeValue0.x;
vec4 nativeValue1=sourceLoad_t0(floatBitsToUint((r0).xxxx)).zxyw;r0.x=nativeValue1.x;
vec4 nativeValue2=fma((v0).xxyz,(C_cb1[5]).wwww,(C_cb1[5]).xxyz);r0.yzw=nativeValue2.yzw;
vec4 nativeValue3=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[1]).xxxx);r1.x=nativeValue3.x;
vec4 nativeAngle4=(r1).xxxx;
vec4 nativeValue4=sin(nativeAngle4);r1.x=nativeValue4.x;
vec4 nativeValue5=cos(nativeAngle4);r2.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((C_cb0[0]).xyzx).xyz,((C_cb0[0]).xyzx).xyz));r1.y=nativeValue6.y;
vec4 nativeValue7=inversesqrt((r1).yyyy);r1.y=nativeValue7.y;
vec4 nativeValue8=((r1).yyyy)*((C_cb0[0]).xxyz);r1.yzw=nativeValue8.yzw;
vec4 nativeValue9=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue9.xyz;
vec4 nativeValue10=((r0).wwyz)*(-((r1).yyzx));r2.yzw=nativeValue10.yzw;
vec4 nativeValue11=fma((r0).zwyz,-((r1).zxyz),-((r2).yzwy));r3.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r0).yzwy).xyz,(-((r1).xyzx)).xyz));r1.w=nativeValue12.w;
vec4 nativeValue13=-((r1).wwww);r3.w=nativeValue13.w;
vec4 nativeValue14=((r0).yzwy)*((r2).xxxx);r4.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue15.w;
vec4 nativeValue16=((r3).xyzw)+((r4).xyzw);r3.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r1).zzxy)*((r3).yyzx);r2.yzw=nativeValue17.yzw;
vec4 nativeValue18=fma((r1).yyzx,(r3).zzxy,-((r2).yyzw));r2.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((r2).xxxx,(r3).xyzx,(r2).yzwy);r2.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r3).wwww,(r1).xyzx,(r2).xyzx);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=(-((r0).yzwy))+((r1).xyzx);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceSat(fma((r0).xxxx,(C_cb0[2]).xxxx,(C_cb0[2]).yyyy));r1.w=nativeValue22.w;
vec4 nativeValue23=((r0).xxxx)+((C_cb0[3]).xxxx);r2.x=nativeValue23.x;
vec4 nativeValue24=fma((C_cb0[4]).wwww,(r2).xxxx,(C_cb0[4]).zzzz);r2.x=nativeValue24.x;
vec4 nativeValue25=((r2).xxxx)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.x=nativeValue25.x;
vec4 nativeValue26=roundEven((r2).xxxx);r2.y=nativeValue26.y;
vec4 nativeValue27=(-((r2).yyyy))+((r2).xxxx);r2.x=nativeValue27.x;
vec4 nativeValue28=fma(abs((r2).xxxx),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r2.y=nativeValue28.y;
vec4 nativeValue29=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue29.x;
vec4 nativeValue30=fma(abs((r2).xxxx),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r2.y=nativeValue30.y;
vec4 nativeValue31=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue31.x;
vec4 nativeValue32=fma((C_cb0[4]).xxxx,(r2).xxxx,(C_cb0[4]).yyyy);r2.x=nativeValue32.x;
vec4 nativeValue33=((r0).xxxx)+((C_cb0[5]).xxxx);r2.w=nativeValue33.w;
vec4 nativeValue34=fma((C_cb0[6]).wwww,(r2).wwww,(C_cb0[6]).zzzz);r2.w=nativeValue34.w;
vec4 nativeValue35=((r2).wwww)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.w=nativeValue35.w;
vec4 nativeValue36=roundEven((r2).wwww);r3.x=nativeValue36.x;
vec4 nativeValue37=((r2).wwww)+(-((r3).xxxx));r2.w=nativeValue37.w;
vec4 nativeValue38=fma(abs((r2).wwww),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r3.x=nativeValue38.x;
vec4 nativeValue39=((r2).wwww)*((r3).xxxx);r2.w=nativeValue39.w;
vec4 nativeValue40=fma(abs((r2).wwww),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r3.x=nativeValue40.x;
vec4 nativeValue41=((r2).wwww)*((r3).xxxx);r2.w=nativeValue41.w;
vec4 nativeValue42=fma((C_cb0[6]).xxxx,(r2).wwww,(C_cb0[6]).yyyy);r2.w=nativeValue42.w;
vec4 nativeValue43=((r1).wwww)*((r2).xwxx);r2.xy=nativeValue43.xy;
vec4 nativeValue44=((r0).xxxx)+((C_cb0[7]).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=fma((C_cb0[8]).wwww,(r0).xxxx,(C_cb0[8]).zzzz);r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.x=nativeValue46.x;
vec4 nativeValue47=roundEven((r0).xxxx);r2.w=nativeValue47.w;
vec4 nativeValue48=((r0).xxxx)+(-((r2).wwww));r0.x=nativeValue48.x;
vec4 nativeValue49=fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r2.w=nativeValue49.w;
vec4 nativeValue50=((r0).xxxx)*((r2).wwww);r0.x=nativeValue50.x;
vec4 nativeValue51=fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r2.w=nativeValue51.w;
vec4 nativeValue52=((r0).xxxx)*((r2).wwww);r0.x=nativeValue52.x;
vec4 nativeValue53=fma((C_cb0[8]).xxxx,(r0).xxxx,(C_cb0[8]).yyyy);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*((r1).wwww);r2.z=nativeValue54.z;
vec4 nativeValue55=((r1).xyzx)+((r2).xyzx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r0.x=nativeValue56.x;
vec4 nativeValue57=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue57.x;
vec4 nativeValue58=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r0).xxxx)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx)))));r1.w=nativeValue58.w;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r2.x=nativeValue59.x;
vec4 nativeValue60=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r2.y=nativeValue60.y;
vec4 nativeValue61=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r2.z=nativeValue61.z;
vec4 nativeValue62=mix((v4).xxxx,(r2).zzzz,notEqual(floatBitsToUint((r2).yyyy),uvec4(0u)));r2.z=nativeValue62.z;
vec4 nativeValue63=uintBitsToFloat((floatBitsToUint((r1).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r1.w=nativeValue63.w;
vec4 nativeValue64=uintBitsToFloat((floatBitsToUint((r1).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r1.w=nativeValue64.w;
vec4 nativeValue65=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r2).zzzz),floatBitsToUint((r1).wwww)));r1.w=nativeValue65.w;
vec4 nativeValue66=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).wwww)).xyzw);r3.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=mix((r0).xxxx,(r3).xxxx,notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r0.x=nativeValue67.x;
vec4 nativeValue68=uintBitsToFloat(floatBitsToUint((r0).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r2.z=nativeValue68.z;
vec4 nativeValue69=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r0).xxxx)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r4.xy=nativeValue69.xy;
if(floatBitsToUint((r2).xxxx).x!=0u){
vec4 nativeValue70=vec4(floatBitsToUint((r3).zzzw));r2.xw=nativeValue70.xw;
vec4 nativeValue71=((r2).xxxw)*(uintBitsToFloat(uvec4(0x3b808081u,0x00000000u,0x00000000u,0x3b808081u)));r2.xw=nativeValue71.xw;
vec4 nativeValue72=(C_cb1[int(floatBitsToInt(r2).z)+8]).wwww;r5.x=nativeValue72.x;
vec4 nativeValue73=(C_cb1[int(floatBitsToInt(r4).x)+8]).wwww;r5.y=nativeValue73.y;
vec4 nativeValue74=(C_cb1[int(floatBitsToInt(r4).y)+8]).wwww;r5.z=nativeValue74.z;
vec4 nativeValue75=uintBitsToFloat(floatBitsToUint((r3).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r0.x=nativeValue75.x;
vec4 nativeValue76=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r3).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r3.xy=nativeValue76.xy;
vec4 nativeValue77=((r2).wwww)*((C_cb1[int(floatBitsToInt(r0).x)+8]).xyzx);r6.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r2).wwww)*((C_cb1[int(floatBitsToInt(r0).x)+8]).wwww);r7.x=nativeValue78.x;
vec4 nativeValue79=((r2).wwww)*((C_cb1[int(floatBitsToInt(r3).x)+8]).wwww);r7.y=nativeValue79.y;
vec4 nativeValue80=((r2).wwww)*((C_cb1[int(floatBitsToInt(r3).y)+8]).wwww);r7.z=nativeValue80.z;
vec4 nativeValue81=((r2).wwww)*((C_cb1[int(floatBitsToInt(r3).x)+8]).xxyz);r3.xzw=nativeValue81.xzw;
vec4 nativeValue82=((r2).wwww)*((C_cb1[int(floatBitsToInt(r3).y)+8]).xyzx);r8.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx,(r2).xxxx,(r6).xyzx);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r5).xyzx,(r2).xxxx,(r7).xyzx);r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb1[int(floatBitsToInt(r4).x)+8]).xyzx,(r2).xxxx,(r3).xzwx);r3.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb1[int(floatBitsToInt(r4).y)+8]).xyzx,(r2).xxxx,(r8).xyzx);r7.xyz=nativeValue86.xyz;
if(floatBitsToUint((r2).yyyy).x!=0u){
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r1).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue87.x;
vec4 nativeValue88=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).xxxx)).xyzw);r8.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=vec4(floatBitsToUint((r8).zwzz));r2.xy=nativeValue89.xy;
vec4 nativeValue90=((r2).xyxx)*(uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x00000000u,0x00000000u)));r2.xy=nativeValue90.xy;
vec4 nativeValue91=uintBitsToFloat(floatBitsToUint((r8).xxxy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000003u,0x00000003u))));r4.zw=nativeValue91.zw;
vec4 nativeValue92=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r8).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r8.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r2).xxxx)*((C_cb1[int(floatBitsToInt(r4).z)+8]).wwww);r9.x=nativeValue93.x;
vec4 nativeValue94=((r2).xxxx)*((C_cb1[int(floatBitsToInt(r8).x)+8]).wwww);r9.y=nativeValue94.y;
vec4 nativeValue95=((r2).xxxx)*((C_cb1[int(floatBitsToInt(r8).y)+8]).wwww);r9.z=nativeValue95.z;
vec4 nativeValue96=fma((r2).xxxx,(C_cb1[int(floatBitsToInt(r4).z)+8]).xyzx,(r6).xyzx);r10.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r5).xyzx)+((r9).xyzx);r9.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r2).xxxx,(C_cb1[int(floatBitsToInt(r8).x)+8]).xyzx,(r3).xyzx);r11.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r2).xxxx,(C_cb1[int(floatBitsToInt(r8).y)+8]).xyzx,(r7).xyzx);r12.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r2).yyyy)*((C_cb1[int(floatBitsToInt(r4).w)+8]).wwww);r13.x=nativeValue100.x;
vec4 nativeValue101=((r2).yyyy)*((C_cb1[int(floatBitsToInt(r8).z)+8]).wwww);r13.y=nativeValue101.y;
vec4 nativeValue102=((r2).yyyy)*((C_cb1[int(floatBitsToInt(r8).w)+8]).wwww);r13.z=nativeValue102.z;
vec4 nativeValue103=fma((r2).yyyy,(C_cb1[int(floatBitsToInt(r4).w)+8]).xyzx,(r10).xyzx);r6.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r9).xyzx)+((r13).xyzx);r5.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r2).yyyy,(C_cb1[int(floatBitsToInt(r8).z)+8]).xyzx,(r11).xyzx);r3.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r2).yyyy,(C_cb1[int(floatBitsToInt(r8).w)+8]).xyzx,(r12).xyzx);r7.xyz=nativeValue106.xyz;
}
}else{
vec4 nativeValue107=(C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx;r6.xyz=nativeValue107.xyz;
vec4 nativeValue108=(C_cb1[int(floatBitsToInt(r2).z)+8]).wwww;r5.x=nativeValue108.x;
vec4 nativeValue109=(C_cb1[int(floatBitsToInt(r4).x)+8]).wwww;r5.y=nativeValue109.y;
vec4 nativeValue110=(C_cb1[int(floatBitsToInt(r4).y)+8]).wwww;r5.z=nativeValue110.z;
vec4 nativeValue111=(C_cb1[int(floatBitsToInt(r4).x)+8]).xyzx;r3.xyz=nativeValue111.xyz;
vec4 nativeValue112=(C_cb1[int(floatBitsToInt(r4).y)+8]).xyzx;r7.xyz=nativeValue112.xyz;
}
vec4 nativeValue113=((r0).yzwy)+((r1).xyzx);r0.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r5).xyzx)+((C_cb12[15]).xyzx);r1.xyz=nativeValue114.xyz;
vec4 nativeValue115=(r1).xxxx;r6.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.w=nativeValue116.w;
vec4 nativeValue117=vec4(dot(((r6).xyzw).xyzw,((r0).xyzw).xyzw));r1.x=nativeValue117.x;
vec4 nativeValue118=(r1).yyyy;r3.w=nativeValue118.w;
vec4 nativeValue119=vec4(dot(((r3).xyzw).xyzw,((r0).xyzw).xyzw));r1.y=nativeValue119.y;
vec4 nativeValue120=(r1).zzzz;r7.w=nativeValue120.w;
vec4 nativeValue121=vec4(dot(((r7).xyzw).xyzw,((r0).xyzw).xyzw));r0.x=nativeValue121.x;
vec4 nativeValue122=((r1).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=fma((C_cb12[0]).xyzw,(r1).xxxx,(r2).xyzw);r1.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=fma((C_cb12[2]).xyzw,(r0).xxxx,(r1).xyzw);r0.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r0).xyzw)+((C_cb12[14]).xyzw);r0.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=sourceLoad_t2(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))).xyzw;r1.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r0).xyxx)/((r0).wwww);r0.xy=nativeValue127.xy;
vec4 nativeValue128=fma((r1).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),(r1).zwzz);r1.xy=nativeValue128.xy;
vec4 nativeValue129=fma((r0).xxxx,(r1).zzzz,(r1).xxxx);r0.x=nativeValue129.x;
vec4 nativeValue130=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue130.x;
vec4 nativeValue131=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue131.x;
vec4 nativeValue132=fma((r0).yyyy,(r1).wwww,-((r0).xxxx));r2.y=nativeValue132.y;
vec4 nativeValue133=((r0).wwww)*((r2).xyxx);o0.xy=nativeValue133.xy;
vec4 nativeValue134=(r0).zzzw;o0.zw=nativeValue134.zw;
return;
}

in vec4 Attribute_POSITION0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Attribute_POSITION0).xyzw;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0);gl_Position=vec4(o0.x,-o0.y,2.0*o0.z-o0.w,o0.w);}
