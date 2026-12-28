#version 430
uniform vec4 C_cb0[35];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[23]).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[22]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[24]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[25]).xyzx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).xyzx,(C_cb0[16]).xyzx,(C_cb0[17]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=texture(C_t3_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(-((C_cb0[18]).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(C_cb0[15]).xxxx,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r4).xyzx,(C_cb0[19]).xyzx,(C_cb0[20]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t3_s1,((r4).xyzx).xyz).yzwx;r2.w=nativeValue25.w;
vec4 nativeValue26=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r2).wwww,(C_cb0[21]).xxxx,(C_cb0[21]).yyyy));r2.w=nativeValue27.w;
vec4 nativeValue28=((r2).wwww)+((C_cb0[14]).xyzx);r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).wwww)*((r4).xyzx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)),(r5).xyzx))*0xffffffffu);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r5).yyyy))|(floatBitsToUint((r5).xxxx)));r2.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r5).zzzz))|(floatBitsToUint((r2).wwww)));r2.w=nativeValue32.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue33=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue36.x;
vec4 nativeValue37=sqrt((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue38.y;
vec4 nativeValue39=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=sourceSat(((r5).yyyy)+((r5).yyyy));r0.x=nativeValue40.x;
vec4 nativeValue41=((r5).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r1.w=nativeValue41.w;
vec4 nativeValue42=sourceSat((r1).wwww);r1.w=nativeValue42.w;
vec4 nativeValue43=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue44.x;
vec4 nativeValue45=log2((r0).xxxx);r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)*((C_cb0[34]).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=exp2((r0).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue49.z;
vec4 nativeValue50=inversesqrt((r0).zzzz);r0.z=nativeValue50.z;
vec4 nativeValue51=((r0).zzzz)*((r2).xxyz);r5.yzw=nativeValue51.yzw;
vec4 nativeValue52=vec4(dot(((r1).xyzx).xyz,(-((r5).yzwy)).xyz));r2.w=nativeValue52.w;
vec4 nativeValue53=((r2).wwww)+((r2).wwww);r3.w=nativeValue53.w;
vec4 nativeValue54=fma((r1).xyzx,(r3).wwww,(r5).yzwy);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=(-((r2).xyzx))+((C_cb0[9]).xyzx);r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((r7).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue56.w;
vec4 nativeValue57=fma((r3).wwww,(r6).xyzx,-((r7).xyzx));r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue58.w;
vec4 nativeValue59=sqrt((r3).wwww);r3.w=nativeValue59.w;
vec4 nativeValue60=sourceSat(((C_cb0[8]).xxxx)/((r3).wwww));r3.w=nativeValue60.w;
vec4 nativeValue61=fma((r6).xyzx,(r3).wwww,(r7).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue62.w;
vec4 nativeValue63=sqrt((r3).wwww);r3.w=nativeValue63.w;
vec4 nativeValue64=((r6).xyzx)/((r3).wwww);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue65.w;
vec4 nativeValue66=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r4.w=nativeValue66.w;
vec4 nativeValue67=((C_cb0[8]).xxxx)/((r3).wwww);r3.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(((r3).wwww)+((r3).wwww));r3.w=nativeValue68.w;
vec4 nativeValue69=((r4).wwww)/((r3).wwww);r3.w=nativeValue69.w;
vec4 nativeValue70=((r4).wwww)+((r3).wwww);r3.w=nativeValue70.w;
vec4 nativeValue71=((r3).wwww)*((r3).wwww);r3.w=nativeValue71.w;
vec4 nativeValue72=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue72.w;
vec4 nativeValue73=sourceSat(fma((C_cb0[10]).yyyy,(r0).wwww,(C_cb0[10]).xxxx));r4.w=nativeValue73.w;
vec4 nativeValue74=fma((C_cb0[11]).xyzx,(C_cb0[12]).xxxx,-((C_cb0[13]).xyzx));r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r4).wwww,(r7).xyzx,(C_cb0[13]).xyzx);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb0[11]).xyzx,(C_cb0[26]).xxxx,-((C_cb0[27]).xyzx));r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r4).wwww,(r8).xyzx,(C_cb0[27]).xyzx);r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r4.w=nativeValue78.w;
vec4 nativeValue79=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.w=nativeValue79.w;
vec4 nativeValue80=((r4).wwww)+((r6).wwww);r6.w=nativeValue80.w;
vec4 nativeValue81=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue81.w;
vec4 nativeValue82=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r9.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.w=nativeValue83.w;
vec4 nativeValue84=inversesqrt((r7).wwww);r7.w=nativeValue84.w;
vec4 nativeValue85=((r7).wwww)*((r9).xyzx);r9.xyz=nativeValue85.xyz;
vec4 nativeValue86=(abs((r2).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue86.w;
vec4 nativeValue87=sourceSat(vec4(dot(((r3).xyzx).xyz,((r9).xyzx).xyz)));r7.w=nativeValue87.w;
vec4 nativeValue88=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r9.x=nativeValue88.x;
vec4 nativeValue89=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue89.y;
vec4 nativeValue90=((r7).wwww)*((r7).wwww);r7.w=nativeValue90.w;
vec4 nativeValue91=vec4(dot(((r7).wwww).xy,((r0).yyyy).xy));r7.w=nativeValue91.w;
vec4 nativeValue92=(-((r4).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue92.w;
vec4 nativeValue93=((r7).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.w=nativeValue93.w;
vec4 nativeValue94=((r4).wwww)*((r4).wwww);r8.w=nativeValue94.w;
vec4 nativeValue95=((r8).wwww)*((r8).wwww);r8.w=nativeValue95.w;
vec4 nativeValue96=((r4).wwww)*((r8).wwww);r4.w=nativeValue96.w;
vec4 nativeValue97=fma((r7).wwww,(r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue97.w;
vec4 nativeValue98=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue98.w;
vec4 nativeValue99=((r8).wwww)*((r8).wwww);r9.y=nativeValue99.y;
vec4 nativeValue100=((r9).yyyy)*((r9).yyyy);r9.y=nativeValue100.y;
vec4 nativeValue101=((r8).wwww)*((r9).yyyy);r8.w=nativeValue101.w;
vec4 nativeValue102=fma((r7).wwww,(r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue102.w;
vec4 nativeValue103=((r4).wwww)*((r7).wwww);r4.w=nativeValue103.w;
vec4 nativeValue104=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r7.w=nativeValue104.w;
vec4 nativeValue105=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r8.w=nativeValue105.w;
vec4 nativeValue106=vec4(dot((-((r5).yzwy)).xyz,(-((r5).yzwy)).xyz));r9.y=nativeValue106.y;
vec4 nativeValue107=inversesqrt((r9).yyyy);r9.y=nativeValue107.y;
vec4 nativeValue108=(-((r5).yyzw))*((r9).yyyy);r5.yzw=nativeValue108.yzw;
vec4 nativeValue109=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).yzwy)).xyz)));r3.x=nativeValue109.x;
vec4 nativeValue110=log2((r3).xxxx);r3.x=nativeValue110.x;
vec4 nativeValue111=((r3).xxxx)*((C_cb13[4]).yyyy);r3.x=nativeValue111.x;
vec4 nativeValue112=exp2((r3).xxxx);r3.x=nativeValue112.x;
vec4 nativeValue113=sourceSat(fma((r8).wwww,(C_cb13[4]).xxxx,(r3).xxxx));r3.x=nativeValue113.x;
vec4 nativeValue114=((r1).wwww)*((r3).xxxx);r1.w=nativeValue114.w;
vec4 nativeValue115=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).wwww)));r1.w=nativeValue115.w;
vec4 nativeValue116=((r6).wwww)*((r4).wwww);r3.x=nativeValue116.x;
vec4 nativeValue117=((r1).wwww)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.w=nativeValue117.w;
vec4 nativeValue118=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).wwww);r1.w=nativeValue118.w;
vec4 nativeValue119=fma((r1).wwww,(r8).xyzx,(r7).xyzx);r3.xyz=nativeValue119.xyz;
vec4 nativeValue120=sourceSat(vec4(dot(((r1).xyzx).xyz,((r6).xyzx).xyz)));r1.w=nativeValue120.w;
vec4 nativeValue121=fma(-((r2).xyzx),(r0).zzzz,(r6).xyzx);r2.xyz=nativeValue121.xyz;
vec4 nativeValue122=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue122.z;
vec4 nativeValue123=inversesqrt((r0).zzzz);r0.z=nativeValue123.z;
vec4 nativeValue124=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue125.z;
vec4 nativeValue126=sourceSat(vec4(dot(((r6).xyzx).xyz,((r2).xyzx).xyz)));r1.x=nativeValue126.x;
vec4 nativeValue127=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue127.y;
vec4 nativeValue128=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue128.y;
vec4 nativeValue129=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue129.x;
vec4 nativeValue130=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r1.y=nativeValue130.y;
vec4 nativeValue131=((r1).xxxx)*((r1).xxxx);r1.z=nativeValue131.z;
vec4 nativeValue132=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue132.z;
vec4 nativeValue133=((r1).zzzz)*((r1).xxxx);r2.x=nativeValue133.x;
vec4 nativeValue134=fma(-((r1).xxxx),(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue134.x;
vec4 nativeValue135=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue135.y;
vec4 nativeValue136=fma((r1).yyyy,(r2).xxxx,(r1).xxxx);r1.x=nativeValue136.x;
vec4 nativeValue137=sourceSat((r9).xxxx);r9.x=nativeValue137.x;
vec4 nativeValue138=fma(-((r2).wwww),(r0).yyyy,(r2).wwww);r1.y=nativeValue138.y;
vec4 nativeValue139=fma((r1).yyyy,(r2).wwww,(r0).yyyy);r1.y=nativeValue139.y;
vec4 nativeValue140=sqrt((r1).yyyy);r1.y=nativeValue140.y;
vec4 nativeValue141=((r1).yyyy)+((r1).wwww);r1.y=nativeValue141.y;
vec4 nativeValue142=fma(-((r1).wwww),(r0).yyyy,(r1).wwww);r1.z=nativeValue142.z;
vec4 nativeValue143=fma((r1).zzzz,(r1).wwww,(r0).yyyy);r1.z=nativeValue143.z;
vec4 nativeValue144=sqrt((r1).zzzz);r1.z=nativeValue144.z;
vec4 nativeValue145=((r1).zzzz)+((r2).wwww);r1.z=nativeValue145.z;
vec4 nativeValue146=((r1).zzzz)+((r1).yyyy);r1.y=nativeValue146.y;
vec4 nativeValue147=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r1).yyyy);r1.y=nativeValue147.y;
vec4 nativeValue148=((r9).xxxx)+((r1).yyyy);r1.y=nativeValue148.y;
vec4 nativeValue149=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue149.y;
vec4 nativeValue150=fma((r0).zzzz,(r0).yyyy,-((r0).zzzz));r1.z=nativeValue150.z;
vec4 nativeValue151=fma((r1).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue151.z;
vec4 nativeValue152=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue152.z;
vec4 nativeValue153=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue153.y;
vec4 nativeValue154=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue154.y;
vec4 nativeValue155=((r1).yyyy)*((r0).yyyy);r0.y=nativeValue155.y;
vec4 nativeValue156=((r1).wwww)*((r0).yyyy);r0.y=nativeValue156.y;
vec4 nativeValue157=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.y=nativeValue157.y;
vec4 nativeValue158=((r8).xyzx)*((r0).yyyy);r1.xyz=nativeValue158.xyz;
vec4 nativeValue159=fma((r1).xyzx,(r3).wwww,(r7).xyzx);r1.xyz=nativeValue159.xyz;
vec4 nativeValue160=((r0).xxxx)*((r3).xyzx);r2.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r0).xxxx)*((r1).xyzx);r0.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r0).wwww)*((C_cb0[31]).xxxx);r0.w=nativeValue162.w;
vec4 nativeValue163=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue163.xyz;
vec4 nativeValue164=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue164.xyz;
vec4 nativeValue165=((r4).xyzx)*((r1).xyzx);r1.xyz=nativeValue165.xyz;
vec4 nativeValue166=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue166.xyz;
vec4 nativeValue167=((r1).xyzx)*((C_cb0[32]).xxxx);r1.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r0).xyzx)*((C_cb0[32]).yyyy);r0.xyz=nativeValue168.xyz;
}else{
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue169.xyz;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue170.xyz;
}
vec4 nativeValue171=(r1).xyzx;o0.xyz=nativeValue171.xyz;
vec4 nativeValue172=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue172.w;
vec4 nativeValue173=(r0).xyzx;o1.xyz=nativeValue173.xyz;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue174.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
