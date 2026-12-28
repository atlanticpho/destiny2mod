#version 430
uniform vec4 C_cb0[35];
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
vec4 nativeValue10=(-((r2).xyzx))+((C_cb0[7]).xyzx);r3.xyz=nativeValue10.xyz;
vec4 nativeValue11=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue11.z;
vec4 nativeValue12=sqrt((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[21]).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[20]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[22]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[23]).xyzx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).xyzx,(C_cb0[14]).xyzx,(C_cb0[15]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=texture(C_t4_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(-((C_cb0[16]).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(C_cb0[13]).xxxx,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r4).xyzx,(C_cb0[17]).xyzx,(C_cb0[18]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t3_s1,((r4).xyzx).xyz).yzwx;r2.w=nativeValue25.w;
vec4 nativeValue26=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r2).wwww,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r2.w=nativeValue27.w;
vec4 nativeValue28=((r2).wwww)+((C_cb0[12]).xyzx);r4.xyz=nativeValue28.xyz;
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
vec4 nativeValue49=sourceSat(fma((C_cb0[8]).yyyy,(r0).wwww,(C_cb0[8]).xxxx));r0.z=nativeValue49.z;
vec4 nativeValue50=fma((C_cb0[9]).xxyz,(C_cb0[10]).xxxx,-((C_cb0[11]).xxyz));r5.yzw=nativeValue50.yzw;
vec4 nativeValue51=fma((r0).zzzz,(r5).yyzw,(C_cb0[11]).xxyz);r5.yzw=nativeValue51.yzw;
vec4 nativeValue52=sourceSat(fma((C_cb0[24]).yyyy,(r0).wwww,(C_cb0[24]).xxxx));r0.z=nativeValue52.z;
vec4 nativeValue53=fma((C_cb0[25]).xyzx,(C_cb0[26]).xxxx,-((C_cb0[27]).xyzx));r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r0).zzzz,(r6).xyzx,(C_cb0[27]).xyzx);r6.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue55.z;
vec4 nativeValue56=inversesqrt((r0).zzzz);r0.z=nativeValue56.z;
vec4 nativeValue57=((r0).zzzz)*((r2).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r2.w=nativeValue58.w;
vec4 nativeValue59=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r3.w=nativeValue59.w;
vec4 nativeValue60=((r2).wwww)+((r3).wwww);r3.w=nativeValue60.w;
vec4 nativeValue61=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue61.w;
vec4 nativeValue62=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue63.z;
vec4 nativeValue64=inversesqrt((r0).zzzz);r0.z=nativeValue64.z;
vec4 nativeValue65=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue66.z;
vec4 nativeValue67=vec4(dot(((r1).xyzx).xyz,(-((r7).xyzx)).xyz));r4.w=nativeValue67.w;
vec4 nativeValue68=(abs((r4).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue68.w;
vec4 nativeValue69=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue69.x;
vec4 nativeValue70=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r8.x=nativeValue70.x;
vec4 nativeValue71=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue71.y;
vec4 nativeValue72=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue72.y;
vec4 nativeValue73=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue73.y;
vec4 nativeValue74=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue74.z;
vec4 nativeValue75=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r5.x=nativeValue75.x;
vec4 nativeValue76=((r2).zzzz)*((r2).zzzz);r6.w=nativeValue76.w;
vec4 nativeValue77=((r6).wwww)*((r6).wwww);r6.w=nativeValue77.w;
vec4 nativeValue78=((r2).zzzz)*((r6).wwww);r7.w=nativeValue78.w;
vec4 nativeValue79=fma(-((r2).zzzz),(r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue79.z;
vec4 nativeValue80=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).xxxx);r5.x=nativeValue80.x;
vec4 nativeValue81=fma((r5).xxxx,(r7).wwww,(r2).zzzz);r2.z=nativeValue81.z;
vec4 nativeValue82=sourceSat((r8).xxxx);r8.x=nativeValue82.x;
vec4 nativeValue83=fma(-((r4).wwww),(r2).yyyy,(r4).wwww);r5.x=nativeValue83.x;
vec4 nativeValue84=fma((r5).xxxx,(r4).wwww,(r2).yyyy);r5.x=nativeValue84.x;
vec4 nativeValue85=sqrt((r5).xxxx);r5.x=nativeValue85.x;
vec4 nativeValue86=((r2).wwww)+((r5).xxxx);r5.x=nativeValue86.x;
vec4 nativeValue87=fma(-((r2).wwww),(r2).yyyy,(r2).wwww);r6.w=nativeValue87.w;
vec4 nativeValue88=fma((r6).wwww,(r2).wwww,(r2).yyyy);r6.w=nativeValue88.w;
vec4 nativeValue89=sqrt((r6).wwww);r6.w=nativeValue89.w;
vec4 nativeValue90=((r4).wwww)+((r6).wwww);r6.w=nativeValue90.w;
vec4 nativeValue91=((r5).xxxx)+((r6).wwww);r5.x=nativeValue91.x;
vec4 nativeValue92=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r5).xxxx);r5.x=nativeValue92.x;
vec4 nativeValue93=((r8).xxxx)+((r5).xxxx);r5.x=nativeValue93.x;
vec4 nativeValue94=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue94.x;
vec4 nativeValue95=fma((r0).zzzz,(r2).yyyy,-((r0).zzzz));r6.w=nativeValue95.w;
vec4 nativeValue96=fma((r6).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue96.z;
vec4 nativeValue97=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue97.z;
vec4 nativeValue98=((r2).yyyy)/((r0).zzzz);r0.z=nativeValue98.z;
vec4 nativeValue99=((r0).zzzz)*((r2).zzzz);r0.z=nativeValue99.z;
vec4 nativeValue100=((r5).xxxx)*((r0).zzzz);r0.z=nativeValue100.z;
vec4 nativeValue101=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue101.x;
vec4 nativeValue102=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue102.y;
vec4 nativeValue103=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue103.x;
vec4 nativeValue104=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue104.y;
vec4 nativeValue105=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue105.y;
vec4 nativeValue106=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue106.y;
vec4 nativeValue107=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue107.x;
vec4 nativeValue108=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue108.x;
vec4 nativeValue109=(-((r4).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue109.y;
vec4 nativeValue110=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue110.z;
vec4 nativeValue111=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue111.z;
vec4 nativeValue112=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue112.y;
vec4 nativeValue113=fma((r0).yyyy,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue113.y;
vec4 nativeValue114=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue114.y;
vec4 nativeValue115=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r2.x=nativeValue115.x;
vec4 nativeValue116=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue116.x;
vec4 nativeValue117=vec4(dot((-((r7).xyzx)).xyz,(-((r7).xyzx)).xyz));r1.y=nativeValue117.y;
vec4 nativeValue118=inversesqrt((r1).yyyy);r1.y=nativeValue118.y;
vec4 nativeValue119=((r1).yyyy)*(-((r7).xyzx));r7.xyz=nativeValue119.xyz;
vec4 nativeValue120=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r7).xyzx)).xyz)));r1.y=nativeValue120.y;
vec4 nativeValue121=log2((r1).yyyy);r1.y=nativeValue121.y;
vec4 nativeValue122=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue122.y;
vec4 nativeValue123=exp2((r1).yyyy);r1.y=nativeValue123.y;
vec4 nativeValue124=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue124.x;
vec4 nativeValue125=((r1).wwww)*((r1).xxxx);r1.x=nativeValue125.x;
vec4 nativeValue126=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint((r2).xxxx)));r1.x=nativeValue126.x;
vec4 nativeValue127=((r2).wwww)*((r0).zzzz);r0.z=nativeValue127.z;
vec4 nativeValue128=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.z=nativeValue128.z;
vec4 nativeValue129=((r3).wwww)*((r0).yyyy);r0.y=nativeValue129.y;
vec4 nativeValue130=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.x=nativeValue130.x;
vec4 nativeValue131=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).xxxx);r0.y=nativeValue131.y;
vec4 nativeValue132=fma((r0).yyyy,(r6).xyzx,(r5).yzwy);r1.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r0).zzzz,(r6).xyzx,(r5).yzwy);r2.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r0).xxxx)*((r1).xyzx);r1.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r0).xxxx)*((r2).xyzx);r0.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r0).wwww)*((C_cb0[31]).xxxx);r0.w=nativeValue136.w;
vec4 nativeValue137=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r4).xyzx)*((r1).xyzx);r1.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r1).xyzx)*((C_cb0[32]).xxxx);r1.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r0).xyzx)*((C_cb0[32]).yyyy);r0.xyz=nativeValue142.xyz;
}else{
vec4 nativeValue143=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue144.xyz;
}
vec4 nativeValue145=(r1).xyzx;o0.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue146.w;
vec4 nativeValue147=(r0).xyzx;o1.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue148.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
