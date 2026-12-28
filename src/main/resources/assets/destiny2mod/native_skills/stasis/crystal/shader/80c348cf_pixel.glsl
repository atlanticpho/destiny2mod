#version 430
uniform vec4 C_cb0[53];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
uniform sampler3D C_t4_s1;
uniform sampler3D C_t3_s1;
uniform sampler2D C_t2_s0;
uniform sampler2D C_t1_load;uniform int C_t1_mipCount;uniform vec4 C_t1_outOfBounds;
vec4 sourceLoad_t1(uvec4 address){if(address.w>=uint(C_t1_mipCount))return C_t1_outOfBounds;ivec2 extent=textureSize(C_t1_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t1_outOfBounds;return texelFetch(C_t1_load,ivec2(address.xy),int(address.w));}
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,out vec4 o0,out vec4 o1){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=((v0).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue1.zw;
vec4 nativeValue2=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue3.zw;
vec4 nativeValue4=sourceLoad_t1(floatBitsToUint((r1).xyww)).yzxw;r0.z=nativeValue4.z;
vec4 nativeValue5=((v0).yyyy)*((C_cb0[4]).xyzw);r2.xyzw=nativeValue5.xyzw;
vec4 nativeValue6=fma((C_cb0[3]).xyzw,(v0).xxxx,(r2).xyzw);r2.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=fma((C_cb0[5]).xyzw,(r0).zzzz,(r2).xyzw);r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=((r2).xyzw)+((C_cb0[6]).xyzw);r2.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=((r2).xyzx)/((r2).wwww);r2.xyz=nativeValue9.xyz;
vec4 nativeValue10=vec4(dot(((C_cb0[7]).xyzw).xyzw,((C_cb0[8]).xyzw).xyzw));r0.z=nativeValue10.z;
vec4 nativeValue11=-((r0).zzzz);r3.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.w=nativeValue12.w;
vec4 nativeValue13=(C_cb0[8]).xyzx;r3.xyz=nativeValue13.xyz;
vec4 nativeValue14=vec4(dot(((r2).xyzw).xyzw,((r3).xyzw).xyzw));r0.z=nativeValue14.z;
vec4 nativeValue15=sourceMax((r0).zzzz,-((C_cb0[9]).xxxx));r0.z=nativeValue15.z;
vec4 nativeValue16=sourceMin((r0).zzzz,(C_cb0[9]).xxxx);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((C_cb0[8]).xyzx,(r0).zzzz,(C_cb0[7]).xyzx);r3.xyz=nativeValue17.xyz;
vec4 nativeValue18=(-((r2).xyzx))+((r3).xyzx);r3.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue19.z;
vec4 nativeValue20=sqrt((r0).zzzz);r0.z=nativeValue20.z;
vec4 nativeValue21=((r2).yyyy)*((C_cb0[36]).xyzx);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb0[35]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb0[37]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r4).xyzx)+((C_cb0[38]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r4).xyzx,(C_cb0[22]).xyzx,(C_cb0[23]).xyzx);r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=texture(C_t4_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r5).xyzx)+(-((C_cb0[24]).xyzx));r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r5).xyzx,(C_cb0[21]).xxxx,(r4).xyzx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r5).xyzx,(C_cb0[25]).xyzx,(C_cb0[26]).xyzx);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=texture(C_t3_s1,((r5).xyzx).xyz).yzwx;r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=sourceSat(fma((r0).wwww,(C_cb0[27]).xxxx,(C_cb0[27]).yyyy));r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).wwww)+((C_cb0[20]).xyzx);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r4).xyzx,(C_cb0[28]).xyzx,(C_cb0[29]).xyzx);r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=texture(C_t4_s1,((r6).xyzx).xyz).xyzw;r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r6).xyzx)+(-((C_cb0[30]).xyzx));r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r6).xyzx,(C_cb0[21]).xxxx,(r4).xyzx);r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r4).xyzx,(C_cb0[31]).xyzx,(C_cb0[32]).xyzx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=texture(C_t3_s1,((r4).xyzx).xyz).yzwx;r0.w=nativeValue40.w;
vec4 nativeValue41=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue41.w;
vec4 nativeValue42=sourceSat(fma((r0).wwww,(C_cb0[33]).xxxx,(C_cb0[33]).yyyy));r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)+((C_cb0[20]).xyzx);r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=(-((r5).xyzx))+((r4).xyzx);r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb0[34]).xxxx,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=sourceSat(fma((r0).zzzz,(C_cb0[48]).xxxx,(C_cb0[48]).yyyy));r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*((r0).wwww);r0.w=nativeValue47.w;
vec4 nativeValue48=((r0).wwww)*((r4).xyzx);r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)),(r4).xyzx))*0xffffffffu);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r5).yyyy))|(floatBitsToUint((r5).xxxx)));r2.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r5).zzzz))|(floatBitsToUint((r2).wwww)));r2.w=nativeValue51.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue52=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue55.x;
vec4 nativeValue56=sqrt((r0).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue57.y;
vec4 nativeValue58=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=sourceSat(((r5).yyyy)+((r5).yyyy));r0.x=nativeValue59.x;
vec4 nativeValue60=((r5).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r1.w=nativeValue60.w;
vec4 nativeValue61=sourceSat((r1).wwww);r1.w=nativeValue61.w;
vec4 nativeValue62=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue63.x;
vec4 nativeValue64=log2((r0).xxxx);r0.x=nativeValue64.x;
vec4 nativeValue65=((r0).xxxx)*((C_cb0[52]).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=exp2((r0).xxxx);r0.x=nativeValue66.x;
vec4 nativeValue67=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue68.z;
vec4 nativeValue69=inversesqrt((r0).zzzz);r0.z=nativeValue69.z;
vec4 nativeValue70=((r0).zzzz)*((r2).xxyz);r5.yzw=nativeValue70.yzw;
vec4 nativeValue71=vec4(dot(((r1).xyzx).xyz,(-((r5).yzwy)).xyz));r2.w=nativeValue71.w;
vec4 nativeValue72=((r2).wwww)+((r2).wwww);r3.w=nativeValue72.w;
vec4 nativeValue73=fma((r1).xyzx,(r3).wwww,(r5).yzwy);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=(-((r2).xyzx))+((C_cb0[11]).xyzx);r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((r6).xyzx).xyz,((C_cb0[10]).xyzx).xyz));r3.w=nativeValue75.w;
vec4 nativeValue76=fma((r3).wwww,(r6).xyzx,-((C_cb0[10]).xyzx));r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r8).xyzx).xyz,((r7).xyzx).xyz));r4.w=nativeValue77.w;
vec4 nativeValue78=fma(-((r3).wwww),(r3).wwww,(C_cb0[13]).xxxx);r3.w=nativeValue78.w;
vec4 nativeValue79=sourceSat(((r4).wwww)/((r3).wwww));r3.w=nativeValue79.w;
vec4 nativeValue80=fma((r3).wwww,(C_cb0[10]).xyzx,(r7).xyzx);r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=vec4(dot(((r7).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue81.w;
vec4 nativeValue82=fma((r3).wwww,(r6).xyzx,-((r7).xyzx));r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue83.w;
vec4 nativeValue84=sqrt((r3).wwww);r3.w=nativeValue84.w;
vec4 nativeValue85=sourceSat(((C_cb0[14]).xxxx)/((r3).wwww));r3.w=nativeValue85.w;
vec4 nativeValue86=fma((r6).xyzx,(r3).wwww,(r7).xyzx);r6.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue87.w;
vec4 nativeValue88=sqrt((r3).wwww);r3.w=nativeValue88.w;
vec4 nativeValue89=((r6).xyzx)/((r3).wwww);r6.xyz=nativeValue89.xyz;
vec4 nativeValue90=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue90.w;
vec4 nativeValue91=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r4.w=nativeValue91.w;
vec4 nativeValue92=((C_cb0[14]).xxxx)/((r3).wwww);r3.w=nativeValue92.w;
vec4 nativeValue93=sourceSat(((r3).wwww)+((r3).wwww));r3.w=nativeValue93.w;
vec4 nativeValue94=((r4).wwww)/((r3).wwww);r3.w=nativeValue94.w;
vec4 nativeValue95=((r4).wwww)+((r3).wwww);r3.w=nativeValue95.w;
vec4 nativeValue96=((r3).wwww)*((r3).wwww);r3.w=nativeValue96.w;
vec4 nativeValue97=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue97.w;
vec4 nativeValue98=sourceSat(fma((C_cb0[39]).yyyy,(r0).wwww,(C_cb0[39]).xxxx));r0.w=nativeValue98.w;
vec4 nativeValue99=fma((C_cb0[40]).xyzx,(C_cb0[46]).xxxx,-((C_cb0[47]).xyzx));r7.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r0).wwww,(r7).xyzx,(C_cb0[47]).xyzx);r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r0.w=nativeValue101.w;
vec4 nativeValue102=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r4.w=nativeValue102.w;
vec4 nativeValue103=((r0).wwww)+((r4).wwww);r4.w=nativeValue103.w;
vec4 nativeValue104=sourceMin((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue104.w;
vec4 nativeValue105=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r6.w=nativeValue106.w;
vec4 nativeValue107=inversesqrt((r6).wwww);r6.w=nativeValue107.w;
vec4 nativeValue108=((r6).wwww)*((r8).xyzx);r8.xyz=nativeValue108.xyz;
vec4 nativeValue109=(abs((r2).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue109.w;
vec4 nativeValue110=sourceSat(vec4(dot(((r3).xyzx).xyz,((r8).xyzx).xyz)));r6.w=nativeValue110.w;
vec4 nativeValue111=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r8.x=nativeValue111.x;
vec4 nativeValue112=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue112.y;
vec4 nativeValue113=((r6).wwww)*((r6).wwww);r6.w=nativeValue113.w;
vec4 nativeValue114=vec4(dot(((r6).wwww).xy,((r0).yyyy).xy));r6.w=nativeValue114.w;
vec4 nativeValue115=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue115.w;
vec4 nativeValue116=((r6).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r6.w=nativeValue116.w;
vec4 nativeValue117=((r0).wwww)*((r0).wwww);r7.w=nativeValue117.w;
vec4 nativeValue118=((r7).wwww)*((r7).wwww);r7.w=nativeValue118.w;
vec4 nativeValue119=((r0).wwww)*((r7).wwww);r0.w=nativeValue119.w;
vec4 nativeValue120=fma((r6).wwww,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue120.w;
vec4 nativeValue121=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue121.w;
vec4 nativeValue122=((r7).wwww)*((r7).wwww);r8.y=nativeValue122.y;
vec4 nativeValue123=((r8).yyyy)*((r8).yyyy);r8.y=nativeValue123.y;
vec4 nativeValue124=((r7).wwww)*((r8).yyyy);r7.w=nativeValue124.w;
vec4 nativeValue125=fma((r6).wwww,(r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue125.w;
vec4 nativeValue126=((r0).wwww)*((r6).wwww);r0.w=nativeValue126.w;
vec4 nativeValue127=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r6.w=nativeValue127.w;
vec4 nativeValue128=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r7.w=nativeValue128.w;
vec4 nativeValue129=vec4(dot((-((r5).yzwy)).xyz,(-((r5).yzwy)).xyz));r8.y=nativeValue129.y;
vec4 nativeValue130=inversesqrt((r8).yyyy);r8.y=nativeValue130.y;
vec4 nativeValue131=(-((r5).yyzw))*((r8).yyyy);r5.yzw=nativeValue131.yzw;
vec4 nativeValue132=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).yzwy)).xyz)));r3.x=nativeValue132.x;
vec4 nativeValue133=log2((r3).xxxx);r3.x=nativeValue133.x;
vec4 nativeValue134=((r3).xxxx)*((C_cb13[4]).yyyy);r3.x=nativeValue134.x;
vec4 nativeValue135=exp2((r3).xxxx);r3.x=nativeValue135.x;
vec4 nativeValue136=sourceSat(fma((r7).wwww,(C_cb13[4]).xxxx,(r3).xxxx));r3.x=nativeValue136.x;
vec4 nativeValue137=((r1).wwww)*((r3).xxxx);r1.w=nativeValue137.w;
vec4 nativeValue138=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r6).wwww)));r1.w=nativeValue138.w;
vec4 nativeValue139=((r4).wwww)*((r0).wwww);r0.w=nativeValue139.w;
vec4 nativeValue140=((r1).wwww)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.w=nativeValue140.w;
vec4 nativeValue141=fma((r0).wwww,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).wwww);r0.w=nativeValue141.w;
vec4 nativeValue142=fma((r0).wwww,(r7).xyzx,(C_cb0[19]).xyzx);r3.xyz=nativeValue142.xyz;
vec4 nativeValue143=sourceSat(vec4(dot(((r1).xyzx).xyz,((r6).xyzx).xyz)));r0.w=nativeValue143.w;
vec4 nativeValue144=fma(-((r2).xyzx),(r0).zzzz,(r6).xyzx);r2.xyz=nativeValue144.xyz;
vec4 nativeValue145=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue145.z;
vec4 nativeValue146=inversesqrt((r0).zzzz);r0.z=nativeValue146.z;
vec4 nativeValue147=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue148.z;
vec4 nativeValue149=sourceSat(vec4(dot(((r6).xyzx).xyz,((r2).xyzx).xyz)));r1.x=nativeValue149.x;
vec4 nativeValue150=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue150.y;
vec4 nativeValue151=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue151.y;
vec4 nativeValue152=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue152.x;
vec4 nativeValue153=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r1.y=nativeValue153.y;
vec4 nativeValue154=((r1).xxxx)*((r1).xxxx);r1.z=nativeValue154.z;
vec4 nativeValue155=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue155.z;
vec4 nativeValue156=((r1).zzzz)*((r1).xxxx);r1.w=nativeValue156.w;
vec4 nativeValue157=fma(-((r1).xxxx),(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue157.x;
vec4 nativeValue158=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue158.y;
vec4 nativeValue159=fma((r1).yyyy,(r1).wwww,(r1).xxxx);r1.x=nativeValue159.x;
vec4 nativeValue160=sourceSat((r8).xxxx);r8.x=nativeValue160.x;
vec4 nativeValue161=fma(-((r2).wwww),(r0).yyyy,(r2).wwww);r1.y=nativeValue161.y;
vec4 nativeValue162=fma((r1).yyyy,(r2).wwww,(r0).yyyy);r1.y=nativeValue162.y;
vec4 nativeValue163=sqrt((r1).yyyy);r1.y=nativeValue163.y;
vec4 nativeValue164=((r0).wwww)+((r1).yyyy);r1.y=nativeValue164.y;
vec4 nativeValue165=fma(-((r0).wwww),(r0).yyyy,(r0).wwww);r1.z=nativeValue165.z;
vec4 nativeValue166=fma((r1).zzzz,(r0).wwww,(r0).yyyy);r1.z=nativeValue166.z;
vec4 nativeValue167=sqrt((r1).zzzz);r1.z=nativeValue167.z;
vec4 nativeValue168=((r1).zzzz)+((r2).wwww);r1.z=nativeValue168.z;
vec4 nativeValue169=((r1).zzzz)+((r1).yyyy);r1.y=nativeValue169.y;
vec4 nativeValue170=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r1).yyyy);r1.y=nativeValue170.y;
vec4 nativeValue171=((r8).xxxx)+((r1).yyyy);r1.y=nativeValue171.y;
vec4 nativeValue172=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue172.y;
vec4 nativeValue173=fma((r0).zzzz,(r0).yyyy,-((r0).zzzz));r1.z=nativeValue173.z;
vec4 nativeValue174=fma((r1).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue174.z;
vec4 nativeValue175=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue175.z;
vec4 nativeValue176=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue176.y;
vec4 nativeValue177=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue177.y;
vec4 nativeValue178=((r1).yyyy)*((r0).yyyy);r0.y=nativeValue178.y;
vec4 nativeValue179=((r0).wwww)*((r0).yyyy);r0.y=nativeValue179.y;
vec4 nativeValue180=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.y=nativeValue180.y;
vec4 nativeValue181=((r7).xxyz)*((r0).yyyy);r0.yzw=nativeValue181.yzw;
vec4 nativeValue182=fma((r0).yyzw,(r3).wwww,(C_cb0[19]).xxyz);r0.yzw=nativeValue182.yzw;
vec4 nativeValue183=((r0).xxxx)*((r3).xyzx);r1.xyz=nativeValue183.xyz;
vec4 nativeValue184=((r0).xxxx)*((r0).yzwy);r0.xyz=nativeValue184.xyz;
vec4 nativeValue185=((r4).xyzx)*((r1).xyzx);r1.xyz=nativeValue185.xyz;
vec4 nativeValue186=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue186.xyz;
vec4 nativeValue187=((r1).xyzx)*((C_cb0[50]).xxxx);r1.xyz=nativeValue187.xyz;
vec4 nativeValue188=((r0).xyzx)*((C_cb0[50]).yyyy);r0.xyz=nativeValue188.xyz;
}else{
vec4 nativeValue189=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue189.xyz;
vec4 nativeValue190=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue190.xyz;
}
vec4 nativeValue191=(r1).xyzx;o0.xyz=nativeValue191.xyz;
vec4 nativeValue192=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue192.w;
vec4 nativeValue193=(r0).xyzx;o1.xyz=nativeValue193.xyz;
vec4 nativeValue194=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue194.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
