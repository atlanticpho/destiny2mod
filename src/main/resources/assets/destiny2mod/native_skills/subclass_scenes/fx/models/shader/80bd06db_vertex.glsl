#version 430
uniform vec4 C_cb0[7];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
vec4 nativeValue0=uintBitsToFloat(min(floatBitsToUint((v4).xxxx),floatBitsToUint((C_cb1[4]).wwww)));r0.x=nativeValue0.x;
vec4 nativeValue1=sourceLoad_t0(floatBitsToUint((r0).xxxx)).xyzw;r0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=sourceSat(fma((r0).zzzz,(C_cb0[0]).xxxx,(C_cb0[0]).yyyy));r1.x=nativeValue2.x;
vec4 nativeValue3=((r0).zzzz)+((C_cb0[1]).xxxx);r1.y=nativeValue3.y;
vec4 nativeValue4=fma((C_cb0[2]).wwww,(r1).yyyy,(C_cb0[2]).zzzz);r1.y=nativeValue4.y;
vec4 nativeValue5=((r1).yyyy)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.y=nativeValue5.y;
vec4 nativeValue6=roundEven((r1).yyyy);r1.z=nativeValue6.z;
vec4 nativeValue7=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue7.y;
vec4 nativeValue8=fma(abs((r1).yyyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r1.z=nativeValue8.z;
vec4 nativeValue9=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue9.y;
vec4 nativeValue10=fma(abs((r1).yyyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r1.z=nativeValue10.z;
vec4 nativeValue11=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue11.y;
vec4 nativeValue12=fma((C_cb0[2]).xxxx,(r1).yyyy,(C_cb0[2]).yyyy);r1.y=nativeValue12.y;
vec4 nativeValue13=((r1).yyyy)*((r1).xxxx);r2.x=nativeValue13.x;
vec4 nativeValue14=((r0).zzzz)+((C_cb0[3]).xxxx);r1.y=nativeValue14.y;
vec4 nativeValue15=fma((C_cb0[4]).wwww,(r1).yyyy,(C_cb0[4]).zzzz);r1.y=nativeValue15.y;
vec4 nativeValue16=((r1).yyyy)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.y=nativeValue16.y;
vec4 nativeValue17=roundEven((r1).yyyy);r1.z=nativeValue17.z;
vec4 nativeValue18=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue18.y;
vec4 nativeValue19=fma(abs((r1).yyyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r1.z=nativeValue19.z;
vec4 nativeValue20=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue20.y;
vec4 nativeValue21=fma(abs((r1).yyyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r1.z=nativeValue21.z;
vec4 nativeValue22=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue22.y;
vec4 nativeValue23=fma((C_cb0[4]).xxxx,(r1).yyyy,(C_cb0[4]).yyyy);r1.y=nativeValue23.y;
vec4 nativeValue24=((r1).yyyy)*((r1).xxxx);r2.y=nativeValue24.y;
vec4 nativeValue25=((r0).zzzz)+((C_cb0[5]).xxxx);r1.y=nativeValue25.y;
vec4 nativeValue26=fma((C_cb0[6]).wwww,(r1).yyyy,(C_cb0[6]).zzzz);r1.y=nativeValue26.y;
vec4 nativeValue27=((r1).yyyy)+(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.y=nativeValue27.y;
vec4 nativeValue28=roundEven((r1).yyyy);r1.z=nativeValue28.z;
vec4 nativeValue29=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=fma(abs((r1).yyyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)));r1.z=nativeValue30.z;
vec4 nativeValue31=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue31.y;
vec4 nativeValue32=fma(abs((r1).yyyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x3f466666u,0x3f466666u)));r1.z=nativeValue32.z;
vec4 nativeValue33=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue33.y;
vec4 nativeValue34=fma((C_cb0[6]).xxxx,(r1).yyyy,(C_cb0[6]).yyyy);r1.y=nativeValue34.y;
vec4 nativeValue35=((r1).yyyy)*((r1).xxxx);r2.z=nativeValue35.z;
vec4 nativeValue36=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r1.x=nativeValue36.x;
vec4 nativeValue37=intBitsToFloat(sourceFtoi((r1).xxxx));r1.x=nativeValue37.x;
vec4 nativeValue38=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r1).xxxx)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xxxx)))));r1.y=nativeValue38.y;
vec4 nativeValue39=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r1.z=nativeValue39.z;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r1.w=nativeValue40.w;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r2.w=nativeValue41.w;
vec4 nativeValue42=mix((v4).xxxx,(r2).wwww,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r2.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r1).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r1.y=nativeValue43.y;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r1).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r1.y=nativeValue44.y;
vec4 nativeValue45=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r2).wwww),floatBitsToUint((r1).yyyy)));r1.y=nativeValue45.y;
vec4 nativeValue46=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).yyyy)).xyzw);r3.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=mix((r1).xxxx,(r3).xxxx,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(floatBitsToUint((r1).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r2.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000000u,0x00000000u)))*floatBitsToUint((r1).xxxx)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000000u,0x00000000u))));r4.xy=nativeValue49.xy;
if(floatBitsToUint((r1).zzzz).x!=0u){
vec4 nativeValue50=vec4(floatBitsToUint((r3).zzwz));r1.xz=nativeValue50.xz;
vec4 nativeValue51=((r1).xxzx)*(uintBitsToFloat(uvec4(0x3b808081u,0x00000000u,0x3b808081u,0x00000000u)));r1.xz=nativeValue51.xz;
vec4 nativeValue52=(C_cb1[int(floatBitsToInt(r2).w)+8]).wwww;r5.x=nativeValue52.x;
vec4 nativeValue53=(C_cb1[int(floatBitsToInt(r4).x)+8]).wwww;r5.y=nativeValue53.y;
vec4 nativeValue54=(C_cb1[int(floatBitsToInt(r4).y)+8]).wwww;r5.z=nativeValue54.z;
vec4 nativeValue55=uintBitsToFloat(floatBitsToUint((r3).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))));r3.x=nativeValue55.x;
vec4 nativeValue56=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000003u,0x00000003u,0x00000000u)))*floatBitsToUint((r3).yyyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000000u))));r3.yz=nativeValue56.yz;
vec4 nativeValue57=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r3).x)+8]).xyzx);r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r3).x)+8]).wwww);r7.x=nativeValue58.x;
vec4 nativeValue59=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r3).y)+8]).wwww);r7.y=nativeValue59.y;
vec4 nativeValue60=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r3).z)+8]).wwww);r7.z=nativeValue60.z;
vec4 nativeValue61=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r3).y)+8]).xyxz);r3.xyw=nativeValue61.xyw;
vec4 nativeValue62=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r3).z)+8]).xyzx);r8.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((C_cb1[int(floatBitsToInt(r2).w)+8]).xyzx,(r1).xxxx,(r6).xyzx);r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r5).xyzx,(r1).xxxx,(r7).xyzx);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((C_cb1[int(floatBitsToInt(r4).x)+8]).xyzx,(r1).xxxx,(r3).xywx);r3.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((C_cb1[int(floatBitsToInt(r4).y)+8]).xyzx,(r1).xxxx,(r8).xyzx);r7.xyz=nativeValue66.xyz;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r1).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.x=nativeValue67.x;
vec4 nativeValue68=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).xxxx)).xyzw);r1.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=vec4(floatBitsToUint((r1).zzzw));r1.zw=nativeValue69.zw;
vec4 nativeValue70=((r1).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3b808081u,0x3b808081u)));r1.zw=nativeValue70.zw;
vec4 nativeValue71=uintBitsToFloat(floatBitsToUint((r1).xxxy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000003u,0x00000003u))));r4.zw=nativeValue71.zw;
vec4 nativeValue72=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))*floatBitsToUint((r1).xxyy)+floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u))));r8.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r4).z)+8]).wwww);r9.x=nativeValue73.x;
vec4 nativeValue74=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r8).x)+8]).wwww);r9.y=nativeValue74.y;
vec4 nativeValue75=((r1).zzzz)*((C_cb1[int(floatBitsToInt(r8).y)+8]).wwww);r9.z=nativeValue75.z;
vec4 nativeValue76=fma((r1).zzzz,(C_cb1[int(floatBitsToInt(r4).z)+8]).xyzx,(r6).xyzx);r10.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r5).xyzx)+((r9).xyzx);r9.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r1).zzzz,(C_cb1[int(floatBitsToInt(r8).x)+8]).xyzx,(r3).xyzx);r11.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r1).zzzz,(C_cb1[int(floatBitsToInt(r8).y)+8]).xyzx,(r7).xyzx);r1.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r1).wwww)*((C_cb1[int(floatBitsToInt(r4).w)+8]).wwww);r12.x=nativeValue80.x;
vec4 nativeValue81=((r1).wwww)*((C_cb1[int(floatBitsToInt(r8).z)+8]).wwww);r12.y=nativeValue81.y;
vec4 nativeValue82=((r1).wwww)*((C_cb1[int(floatBitsToInt(r8).w)+8]).wwww);r12.z=nativeValue82.z;
vec4 nativeValue83=fma((r1).wwww,(C_cb1[int(floatBitsToInt(r4).w)+8]).xyzx,(r10).xyzx);r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r9).xyzx)+((r12).xyzx);r5.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r1).wwww,(C_cb1[int(floatBitsToInt(r8).z)+8]).xyzx,(r11).xyzx);r3.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r1).wwww,(C_cb1[int(floatBitsToInt(r8).w)+8]).xyzx,(r1).xyzx);r7.xyz=nativeValue86.xyz;
}
}else{
vec4 nativeValue87=(C_cb1[int(floatBitsToInt(r2).w)+8]).xyzx;r6.xyz=nativeValue87.xyz;
vec4 nativeValue88=(C_cb1[int(floatBitsToInt(r2).w)+8]).wwww;r5.x=nativeValue88.x;
vec4 nativeValue89=(C_cb1[int(floatBitsToInt(r4).x)+8]).wwww;r5.y=nativeValue89.y;
vec4 nativeValue90=(C_cb1[int(floatBitsToInt(r4).y)+8]).wwww;r5.z=nativeValue90.z;
vec4 nativeValue91=(C_cb1[int(floatBitsToInt(r4).x)+8]).xyzx;r3.xyz=nativeValue91.xyz;
vec4 nativeValue92=(C_cb1[int(floatBitsToInt(r4).y)+8]).xyzx;r7.xyz=nativeValue92.xyz;
}
vec4 nativeValue93=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r2).xyzx)+((r1).xyzx);r1.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r5).xyzx)+((C_cb12[15]).xyzx);r2.xyz=nativeValue95.xyz;
vec4 nativeValue96=(r2).xxxx;r6.w=nativeValue96.w;
vec4 nativeValue97=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue97.w;
vec4 nativeValue98=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue98.x;
vec4 nativeValue99=(r2).yyyy;r3.w=nativeValue99.w;
vec4 nativeValue100=vec4(dot(((r3).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue100.y;
vec4 nativeValue101=(r2).zzzz;r7.w=nativeValue101.w;
vec4 nativeValue102=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue102.z;
vec4 nativeValue103=((r4).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=fma((C_cb12[0]).xyzw,(r4).xxxx,(r1).xyzw);r1.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((C_cb12[2]).xyzw,(r4).zzzz,(r1).xyzw);r1.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r1).xyzw)+((C_cb12[14]).xyzw);o7.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.x=nativeValue107.x;
vec4 nativeValue108=inversesqrt((r1).xxxx);r1.x=nativeValue108.x;
vec4 nativeValue109=((r1).xxxx)*((v1).xyzx);r1.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot(((r6).xyzx).xyz,((r1).xyzx).xyz));r2.x=nativeValue110.x;
vec4 nativeValue111=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r2.y=nativeValue111.y;
vec4 nativeValue112=vec4(dot(((r7).xyzx).xyz,((r1).xyzx).xyz));r2.z=nativeValue112.z;
vec4 nativeValue113=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue113.x;
vec4 nativeValue114=inversesqrt((r1).xxxx);r1.x=nativeValue114.x;
vec4 nativeValue115=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue115.xyz;
vec4 nativeValue116=vec4(dot(((r6).xyzx).xyz,((r1).xyzx).xyz));r5.x=nativeValue116.x;
vec4 nativeValue117=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r5.y=nativeValue117.y;
vec4 nativeValue118=vec4(dot(((r7).xyzx).xyz,((r1).xyzx).xyz));r5.z=nativeValue118.z;
vec4 nativeValue119=((r2).zxyz)*((r5).yzxy);r1.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r2).yzxy,(r5).zxyz,-((r1).xyzx));r1.xyz=nativeValue120.xyz;
vec4 nativeValue121=((r1).xyzx)*((v2).wwww);o2.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=sourceSat(((r2).zzzz)*((C_cb1[7]).zzzz));r1.x=nativeValue123.x;
vec4 nativeValue124=sourceSat(((r1).xxxx)+((C_cb1[7]).wwww));o0.w=nativeValue124.w;
vec4 nativeValue125=((r4).xyzx)+((C_cb12[7]).xyzx);o4.xyz=nativeValue125.xyz;
vec4 nativeValue126=(r2).xyzx;o0.xyz=nativeValue126.xyz;
vec4 nativeValue127=(v0).zzzz;o1.w=nativeValue127.w;
vec4 nativeValue128=(r5).xyzx;o1.xyz=nativeValue128.xyz;
vec4 nativeValue129=(r0).xyzw;o6.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=(v0).xyzx;o5.xyz=nativeValue130.xyz;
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
