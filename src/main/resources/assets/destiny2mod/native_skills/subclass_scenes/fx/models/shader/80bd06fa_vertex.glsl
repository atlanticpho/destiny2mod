#version 430
uniform vec4 C_cb0[7];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=uintBitsToFloat(min(floatBitsToUint((v4).xxxx),floatBitsToUint((C_cb1[4]).wwww)));r0.x=nativeValue0.x;
vec4 nativeValue1=sourceLoad_t0(floatBitsToUint((r0).xxxx)).zxyw;r0.x=nativeValue1.x;
vec4 nativeValue2=sourceSat(fma((r0).xxxx,(C_cb0[0]).xxxx,(C_cb0[0]).yyyy));r0.y=nativeValue2.y;
vec4 nativeValue3=((r0).xxxx)+((C_cb0[1]).xxxx);r0.z=nativeValue3.z;
vec4 nativeValue4=fma((C_cb0[2]).wwww,(r0).zzzz,(C_cb0[2]).zzzz);r0.z=nativeValue4.z;
vec4 nativeValue5=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.z=nativeValue5.z;
vec4 nativeValue6=roundEven((r0).zzzz);r0.w=nativeValue6.w;
vec4 nativeValue7=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)*((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).wwww)*((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=fma((C_cb0[2]).xxxx,(r0).zzzz,(C_cb0[2]).yyyy);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)*((r0).yyyy);r1.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)+((C_cb0[3]).xxxx);r0.z=nativeValue14.z;
vec4 nativeValue15=fma((C_cb0[4]).wwww,(r0).zzzz,(C_cb0[4]).zzzz);r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.z=nativeValue16.z;
vec4 nativeValue17=roundEven((r0).zzzz);r0.w=nativeValue17.w;
vec4 nativeValue18=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue18.z;
vec4 nativeValue19=fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*((r0).zzzz);r0.z=nativeValue20.z;
vec4 nativeValue21=fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=fma((C_cb0[4]).xxxx,(r0).zzzz,(C_cb0[4]).yyyy);r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)*((r0).yyyy);r1.y=nativeValue24.y;
vec4 nativeValue25=((r0).xxxx)+((C_cb0[5]).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=fma((C_cb0[6]).wwww,(r0).xxxx,(C_cb0[6]).zzzz);r0.x=nativeValue26.x;
vec4 nativeValue27=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.x=nativeValue27.x;
vec4 nativeValue28=roundEven((r0).xxxx);r0.z=nativeValue28.z;
vec4 nativeValue29=(-((r0).zzzz))+((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=fma((C_cb0[6]).xxxx,(r0).xxxx,(C_cb0[6]).yyyy);r0.x=nativeValue34.x;
vec4 nativeValue35=((r0).xxxx)*((r0).yyyy);r1.z=nativeValue35.z;
vec4 nativeValue36=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r0.x=nativeValue36.x;
vec4 nativeValue37=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue37.x;
vec4 nativeValue38=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r0).xxxx)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx)))));r0.y=nativeValue38.y;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r0.z=nativeValue39.z;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue40.w;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r1.w=nativeValue41.w;
vec4 nativeValue42=mix((v4).xxxx,(r1).wwww,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r1.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.y=nativeValue43.y;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r0.y=nativeValue44.y;
vec4 nativeValue45=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r1).wwww),floatBitsToUint((r0).yyyy)));r0.y=nativeValue45.y;
vec4 nativeValue46=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).yyyy)).xyzw);r2.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=mix((r0).xxxx,(r2).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r0).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r1.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r0).xxxx)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r3.xy=nativeValue49.xy;
if(floatBitsToUint((r0).zzzz).x!=0u){
vec4 nativeValue50=vec4(floatBitsToUint((r2).zzwz));r0.xz=nativeValue50.xz;
vec4 nativeValue51=((r0).xxzx)*(uintBitsToFloat(uvec4(0x3b808081u,0x00000000u,0x3b808081u,0x00000000u)));r0.xz=nativeValue51.xz;
vec4 nativeValue52=(C_cb1[int(floatBitsToInt(r1).w)+8]).wwww;r4.x=nativeValue52.x;
vec4 nativeValue53=(C_cb1[int(floatBitsToInt(r3).x)+8]).wwww;r4.y=nativeValue53.y;
vec4 nativeValue54=(C_cb1[int(floatBitsToInt(r3).y)+8]).wwww;r4.z=nativeValue54.z;
vec4 nativeValue55=uintBitsToFloat(floatBitsToUint((r2).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r2.x=nativeValue55.x;
vec4 nativeValue56=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000003u,0x00000003u,0x00000000u)))*floatBitsToUint((r2).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u))));r2.yz=nativeValue56.yz;
vec4 nativeValue57=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx);r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r2).x)+8]).wwww);r6.x=nativeValue58.x;
vec4 nativeValue59=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r2).y)+8]).wwww);r6.y=nativeValue59.y;
vec4 nativeValue60=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r2).z)+8]).wwww);r6.z=nativeValue60.z;
vec4 nativeValue61=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r2).y)+8]).xyxz);r2.xyw=nativeValue61.xyw;
vec4 nativeValue62=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx);r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx,(r0).xxxx,(r5).xyzx);r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r4).xyzx,(r0).xxxx,(r6).xyzx);r4.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb1[int(floatBitsToInt(r3).x)+8]).xyzx,(r0).xxxx,(r2).xywx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((C_cb1[int(floatBitsToInt(r3).y)+8]).xyzx,(r0).xxxx,(r7).xyzx);r6.xyz=nativeValue66.xyz;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue67.x;
vec4 nativeValue68=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).xxxx)).xyzw);r0.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=vec4(floatBitsToUint((r0).zzzw));r0.zw=nativeValue69.zw;
vec4 nativeValue70=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3b808081u,0x3b808081u)));r0.zw=nativeValue70.zw;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r0).xxxy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000003u,0x00000003u))));r3.zw=nativeValue71.zw;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r0).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r7.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r3).z)+8]).wwww);r8.x=nativeValue73.x;
vec4 nativeValue74=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r7).x)+8]).wwww);r8.y=nativeValue74.y;
vec4 nativeValue75=((r0).zzzz)*((C_cb1[int(floatBitsToInt(r7).y)+8]).wwww);r8.z=nativeValue75.z;
vec4 nativeValue76=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r3).z)+8]).xyzx,(r5).xyzx);r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r4).xyzx)+((r8).xyzx);r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r7).x)+8]).xyzx,(r2).xyzx);r10.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r0).zzzz,(C_cb1[int(floatBitsToInt(r7).y)+8]).xyzx,(r6).xyzx);r0.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r0).wwww)*((C_cb1[int(floatBitsToInt(r3).w)+8]).wwww);r11.x=nativeValue80.x;
vec4 nativeValue81=((r0).wwww)*((C_cb1[int(floatBitsToInt(r7).z)+8]).wwww);r11.y=nativeValue81.y;
vec4 nativeValue82=((r0).wwww)*((C_cb1[int(floatBitsToInt(r7).w)+8]).wwww);r11.z=nativeValue82.z;
vec4 nativeValue83=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r3).w)+8]).xyzx,(r9).xyzx);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r8).xyzx)+((r11).xyzx);r4.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r7).z)+8]).xyzx,(r10).xyzx);r2.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r7).w)+8]).xyzx,(r0).xyzx);r6.xyz=nativeValue86.xyz;
}
}else{
vec4 nativeValue87=(C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx;r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=(C_cb1[int(floatBitsToInt(r1).w)+8]).wwww;r4.x=nativeValue88.x;
vec4 nativeValue89=(C_cb1[int(floatBitsToInt(r3).x)+8]).wwww;r4.y=nativeValue89.y;
vec4 nativeValue90=(C_cb1[int(floatBitsToInt(r3).y)+8]).wwww;r4.z=nativeValue90.z;
vec4 nativeValue91=(C_cb1[int(floatBitsToInt(r3).x)+8]).xyzx;r2.xyz=nativeValue91.xyz;
vec4 nativeValue92=(C_cb1[int(floatBitsToInt(r3).y)+8]).xyzx;r6.xyz=nativeValue92.xyz;
}
vec4 nativeValue93=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r0.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r1).xyzx)+((r0).xyzx);r0.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r4).xyzx)+((C_cb12[15]).xyzx);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=(r1).xxxx;r5.w=nativeValue96.w;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.w=nativeValue97.w;
vec4 nativeValue98=vec4(dot(((r5).xyzw).xyzw,((r0).xyzw).xyzw));r1.x=nativeValue98.x;
vec4 nativeValue99=(r1).yyyy;r2.w=nativeValue99.w;
vec4 nativeValue100=vec4(dot(((r2).xyzw).xyzw,((r0).xyzw).xyzw));r1.y=nativeValue100.y;
vec4 nativeValue101=(r1).zzzz;r6.w=nativeValue101.w;
vec4 nativeValue102=vec4(dot(((r6).xyzw).xyzw,((r0).xyzw).xyzw));r0.x=nativeValue102.x;
vec4 nativeValue103=((r1).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=fma((C_cb12[0]).xyzw,(r1).xxxx,(r2).xyzw);r1.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((C_cb12[2]).xyzw,(r0).xxxx,(r1).xyzw);r0.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r0).xyzw)+((C_cb12[14]).xyzw);r0.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=sourceLoad_t2(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))).xyzw;r1.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=((r0).xyxx)/((r0).wwww);r0.xy=nativeValue108.xy;
vec4 nativeValue109=fma((r1).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),(r1).zwzz);r1.xy=nativeValue109.xy;
vec4 nativeValue110=fma((r0).xxxx,(r1).zzzz,(r1).xxxx);r0.x=nativeValue110.x;
vec4 nativeValue111=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue111.x;
vec4 nativeValue112=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue112.x;
vec4 nativeValue113=fma((r0).yyyy,(r1).wwww,-((r0).xxxx));r2.y=nativeValue113.y;
vec4 nativeValue114=((r0).wwww)*((r2).xyxx);o0.xy=nativeValue114.xy;
vec4 nativeValue115=(r0).zzzw;o0.zw=nativeValue115.zw;
return;
}

in vec4 Attribute_POSITION0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Attribute_POSITION0).xyzw;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0);gl_Position=vec4(o0.x,-o0.y,2.0*o0.z-o0.w,o0.w);}
