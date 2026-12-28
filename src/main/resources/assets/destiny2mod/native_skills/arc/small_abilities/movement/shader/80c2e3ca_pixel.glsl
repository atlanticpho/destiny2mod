#version 430
uniform vec4 C_cb0[36];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
uniform sampler3D C_t3_s1;
uniform sampler3D C_t3_s2;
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
vec4 nativeValue10=(-((r2).xyzx))+((C_cb0[7]).xyzx);r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue11.z;
vec4 nativeValue12=sqrt((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[29]).xxxx,(C_cb0[29]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[22]).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[21]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[23]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[24]).xyzx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).xyzx,(C_cb0[12]).xyzx,(C_cb0[13]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=texture(C_t3_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(-((C_cb0[14]).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(C_cb0[11]).xxxx,(r4).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r5).xyzx,(C_cb0[15]).xyzx,(C_cb0[16]).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t3_s1,((r5).xyzx).xyz).yzwx;r2.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r2).wwww,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy));r2.w=nativeValue26.w;
vec4 nativeValue27=fma((r4).xyzx,(C_cb0[18]).xyzx,(C_cb0[19]).xyzx);r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=texture(C_t3_s2,((r4).xyzx).xyz).yzwx;r3.w=nativeValue28.w;
vec4 nativeValue29=((r2).wwww)+(-((r3).wwww));r2.w=nativeValue29.w;
vec4 nativeValue30=(-(abs((r2).wwww)))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue30.w;
vec4 nativeValue31=sourceSat(fma((r2).wwww,(C_cb0[20]).xxxx,(C_cb0[20]).yyyy));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).wwww)+((C_cb0[10]).xyzx);r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).wwww)*((r4).xyzx);r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)),(r5).xyzx))*0xffffffffu);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r5).yyyy))|(floatBitsToUint((r5).xxxx)));r2.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r5).zzzz))|(floatBitsToUint((r2).wwww)));r2.w=nativeValue36.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue37=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue40.x;
vec4 nativeValue41=sqrt((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceSat(((r5).yyyy)+((r5).yyyy));r0.x=nativeValue44.x;
vec4 nativeValue45=((r5).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r1.w=nativeValue45.w;
vec4 nativeValue46=sourceSat((r1).wwww);r1.w=nativeValue46.w;
vec4 nativeValue47=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue48.x;
vec4 nativeValue49=log2((r0).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxxx)*((C_cb0[35]).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=exp2((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue53.z;
vec4 nativeValue54=inversesqrt((r0).zzzz);r0.z=nativeValue54.z;
vec4 nativeValue55=((r0).zzzz)*((r2).xxyz);r5.yzw=nativeValue55.yzw;
vec4 nativeValue56=vec4(dot(((r1).xyzx).xyz,(-((r5).yzwy)).xyz));r2.w=nativeValue56.w;
vec4 nativeValue57=((r2).wwww)+((r2).wwww);r3.w=nativeValue57.w;
vec4 nativeValue58=fma((r1).xyzx,(r3).wwww,(r5).yzwy);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r2).xyzx))+((C_cb0[9]).xyzx);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((r7).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue60.w;
vec4 nativeValue61=fma((r3).wwww,(r6).xyzx,-((r7).xyzx));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue62.w;
vec4 nativeValue63=sqrt((r3).wwww);r3.w=nativeValue63.w;
vec4 nativeValue64=sourceSat(((C_cb0[8]).xxxx)/((r3).wwww));r3.w=nativeValue64.w;
vec4 nativeValue65=fma((r6).xyzx,(r3).wwww,(r7).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue66.w;
vec4 nativeValue67=sqrt((r3).wwww);r3.w=nativeValue67.w;
vec4 nativeValue68=((r6).xyzx)/((r3).wwww);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue69.w;
vec4 nativeValue70=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r4.w=nativeValue70.w;
vec4 nativeValue71=((C_cb0[8]).xxxx)/((r3).wwww);r3.w=nativeValue71.w;
vec4 nativeValue72=sourceSat(((r3).wwww)+((r3).wwww));r3.w=nativeValue72.w;
vec4 nativeValue73=((r4).wwww)/((r3).wwww);r3.w=nativeValue73.w;
vec4 nativeValue74=((r4).wwww)+((r3).wwww);r3.w=nativeValue74.w;
vec4 nativeValue75=((r3).wwww)*((r3).wwww);r3.w=nativeValue75.w;
vec4 nativeValue76=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue76.w;
vec4 nativeValue77=sourceSat(fma((C_cb0[25]).yyyy,(r0).wwww,(C_cb0[25]).xxxx));r4.w=nativeValue77.w;
vec4 nativeValue78=fma((C_cb0[26]).xyzx,(C_cb0[27]).xxxx,-((C_cb0[28]).xyzx));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r4).wwww,(r7).xyzx,(C_cb0[28]).xyzx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r4.w=nativeValue80.w;
vec4 nativeValue81=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.w=nativeValue81.w;
vec4 nativeValue82=((r4).wwww)+((r6).wwww);r6.w=nativeValue82.w;
vec4 nativeValue83=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue83.w;
vec4 nativeValue84=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r8.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r7.w=nativeValue85.w;
vec4 nativeValue86=inversesqrt((r7).wwww);r7.w=nativeValue86.w;
vec4 nativeValue87=((r7).wwww)*((r8).xyzx);r8.xyz=nativeValue87.xyz;
vec4 nativeValue88=(abs((r2).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue88.w;
vec4 nativeValue89=sourceSat(vec4(dot(((r3).xyzx).xyz,((r8).xyzx).xyz)));r7.w=nativeValue89.w;
vec4 nativeValue90=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r8.x=nativeValue90.x;
vec4 nativeValue91=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue91.y;
vec4 nativeValue92=((r7).wwww)*((r7).wwww);r7.w=nativeValue92.w;
vec4 nativeValue93=vec4(dot(((r7).wwww).xy,((r0).yyyy).xy));r7.w=nativeValue93.w;
vec4 nativeValue94=(-((r4).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue94.w;
vec4 nativeValue95=((r7).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.w=nativeValue95.w;
vec4 nativeValue96=((r4).wwww)*((r4).wwww);r8.y=nativeValue96.y;
vec4 nativeValue97=((r8).yyyy)*((r8).yyyy);r8.y=nativeValue97.y;
vec4 nativeValue98=((r4).wwww)*((r8).yyyy);r4.w=nativeValue98.w;
vec4 nativeValue99=fma((r7).wwww,(r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue99.w;
vec4 nativeValue100=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.y=nativeValue100.y;
vec4 nativeValue101=((r8).yyyy)*((r8).yyyy);r8.z=nativeValue101.z;
vec4 nativeValue102=((r8).zzzz)*((r8).zzzz);r8.z=nativeValue102.z;
vec4 nativeValue103=((r8).zzzz)*((r8).yyyy);r8.y=nativeValue103.y;
vec4 nativeValue104=fma((r7).wwww,(r8).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue104.w;
vec4 nativeValue105=((r4).wwww)*((r7).wwww);r4.w=nativeValue105.w;
vec4 nativeValue106=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r7.w=nativeValue106.w;
vec4 nativeValue107=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r8.y=nativeValue107.y;
vec4 nativeValue108=vec4(dot((-((r5).yzwy)).xyz,(-((r5).yzwy)).xyz));r8.z=nativeValue108.z;
vec4 nativeValue109=inversesqrt((r8).zzzz);r8.z=nativeValue109.z;
vec4 nativeValue110=(-((r5).yyzw))*((r8).zzzz);r5.yzw=nativeValue110.yzw;
vec4 nativeValue111=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).yzwy)).xyz)));r3.x=nativeValue111.x;
vec4 nativeValue112=log2((r3).xxxx);r3.x=nativeValue112.x;
vec4 nativeValue113=((r3).xxxx)*((C_cb13[4]).yyyy);r3.x=nativeValue113.x;
vec4 nativeValue114=exp2((r3).xxxx);r3.x=nativeValue114.x;
vec4 nativeValue115=sourceSat(fma((r8).yyyy,(C_cb13[4]).xxxx,(r3).xxxx));r3.x=nativeValue115.x;
vec4 nativeValue116=((r1).wwww)*((r3).xxxx);r1.w=nativeValue116.w;
vec4 nativeValue117=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).wwww)));r1.w=nativeValue117.w;
vec4 nativeValue118=((r6).wwww)*((r4).wwww);r3.x=nativeValue118.x;
vec4 nativeValue119=((r1).wwww)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.w=nativeValue119.w;
vec4 nativeValue120=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).wwww);r1.w=nativeValue120.w;
vec4 nativeValue121=((r7).xyzx)*((r1).wwww);r3.xyz=nativeValue121.xyz;
vec4 nativeValue122=sourceSat(vec4(dot(((r1).xyzx).xyz,((r6).xyzx).xyz)));r1.w=nativeValue122.w;
vec4 nativeValue123=fma(-((r2).xyzx),(r0).zzzz,(r6).xyzx);r2.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue124.z;
vec4 nativeValue125=inversesqrt((r0).zzzz);r0.z=nativeValue125.z;
vec4 nativeValue126=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue127.z;
vec4 nativeValue128=sourceSat(vec4(dot(((r6).xyzx).xyz,((r2).xyzx).xyz)));r1.x=nativeValue128.x;
vec4 nativeValue129=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue129.y;
vec4 nativeValue130=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue130.y;
vec4 nativeValue131=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue131.x;
vec4 nativeValue132=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r1.y=nativeValue132.y;
vec4 nativeValue133=((r1).xxxx)*((r1).xxxx);r1.z=nativeValue133.z;
vec4 nativeValue134=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue134.z;
vec4 nativeValue135=((r1).zzzz)*((r1).xxxx);r2.x=nativeValue135.x;
vec4 nativeValue136=fma(-((r1).xxxx),(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue136.x;
vec4 nativeValue137=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue137.y;
vec4 nativeValue138=fma((r1).yyyy,(r2).xxxx,(r1).xxxx);r1.x=nativeValue138.x;
vec4 nativeValue139=sourceSat((r8).xxxx);r8.x=nativeValue139.x;
vec4 nativeValue140=fma(-((r2).wwww),(r0).yyyy,(r2).wwww);r1.y=nativeValue140.y;
vec4 nativeValue141=fma((r1).yyyy,(r2).wwww,(r0).yyyy);r1.y=nativeValue141.y;
vec4 nativeValue142=sqrt((r1).yyyy);r1.y=nativeValue142.y;
vec4 nativeValue143=((r1).yyyy)+((r1).wwww);r1.y=nativeValue143.y;
vec4 nativeValue144=fma(-((r1).wwww),(r0).yyyy,(r1).wwww);r1.z=nativeValue144.z;
vec4 nativeValue145=fma((r1).zzzz,(r1).wwww,(r0).yyyy);r1.z=nativeValue145.z;
vec4 nativeValue146=sqrt((r1).zzzz);r1.z=nativeValue146.z;
vec4 nativeValue147=((r1).zzzz)+((r2).wwww);r1.z=nativeValue147.z;
vec4 nativeValue148=((r1).zzzz)+((r1).yyyy);r1.y=nativeValue148.y;
vec4 nativeValue149=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r1).yyyy);r1.y=nativeValue149.y;
vec4 nativeValue150=((r8).xxxx)+((r1).yyyy);r1.y=nativeValue150.y;
vec4 nativeValue151=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue151.y;
vec4 nativeValue152=fma((r0).zzzz,(r0).yyyy,-((r0).zzzz));r1.z=nativeValue152.z;
vec4 nativeValue153=fma((r1).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue153.z;
vec4 nativeValue154=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue154.z;
vec4 nativeValue155=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue155.y;
vec4 nativeValue156=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue156.y;
vec4 nativeValue157=((r1).yyyy)*((r0).yyyy);r0.y=nativeValue157.y;
vec4 nativeValue158=((r1).wwww)*((r0).yyyy);r0.y=nativeValue158.y;
vec4 nativeValue159=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.y=nativeValue159.y;
vec4 nativeValue160=((r7).xyzx)*((r0).yyyy);r1.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r3).wwww)*((r1).xyzx);r1.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r0).xxxx)*((r3).xyzx);r2.xyz=nativeValue162.xyz;
vec4 nativeValue163=((r0).xxxx)*((r1).xyzx);r0.xyz=nativeValue163.xyz;
vec4 nativeValue164=((r0).wwww)*((C_cb0[32]).xxxx);r0.w=nativeValue164.w;
vec4 nativeValue165=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue165.xyz;
vec4 nativeValue166=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue166.xyz;
vec4 nativeValue167=((r4).xyzx)*((r1).xyzx);r1.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue168.xyz;
vec4 nativeValue169=((r1).xyzx)*((C_cb0[33]).xxxx);r1.xyz=nativeValue169.xyz;
vec4 nativeValue170=((r0).xyzx)*((C_cb0[33]).yyyy);r0.xyz=nativeValue170.xyz;
}else{
vec4 nativeValue171=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue171.xyz;
vec4 nativeValue172=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue172.xyz;
}
vec4 nativeValue173=(r1).xyzx;o0.xyz=nativeValue173.xyz;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue174.w;
vec4 nativeValue175=(r0).xyzx;o1.xyz=nativeValue175.xyz;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue176.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
