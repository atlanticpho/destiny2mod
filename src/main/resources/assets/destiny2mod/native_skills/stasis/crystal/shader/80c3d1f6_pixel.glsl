#version 430
uniform vec4 C_cb0[30];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
uniform sampler3D C_t4_s1;
uniform sampler2D C_t2_s0;
uniform sampler2D C_t1_load;uniform int C_t1_mipCount;uniform vec4 C_t1_outOfBounds;
vec4 sourceLoad_t1(uvec4 address){if(address.w>=uint(C_t1_mipCount))return C_t1_outOfBounds;ivec2 extent=textureSize(C_t1_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t1_outOfBounds;return texelFetch(C_t1_load,ivec2(address.xy),int(address.w));}
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}
uniform usampler2D C_t3_load;uniform int C_t3_mipCount;uniform uvec4 C_t3_outOfBounds;
uvec4 sourceLoad_t3(uvec4 address){if(address.w>=uint(C_t3_mipCount))return C_t3_outOfBounds;ivec2 extent=textureSize(C_t3_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t3_outOfBounds;return texelFetch(C_t3_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[16]).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[15]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[17]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[18]).xyzx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).xyzx,(C_cb0[9]).xyzx,(C_cb0[10]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=texture(C_t4_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(-((C_cb0[11]).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(C_cb0[8]).xxxx,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r4).xyzx,(C_cb0[12]).xyzx,(C_cb0[13]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t4_s1,((r4).xyzx).xyz).yzwx;r2.w=nativeValue25.w;
vec4 nativeValue26=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r2).wwww,(C_cb0[14]).xxxx,(C_cb0[14]).yyyy));r2.w=nativeValue27.w;
vec4 nativeValue28=((r0).wwww)*((r2).wwww);r3.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r3).wwww))*0xffffffffu);r3.w=nativeValue29.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue30=sourceLoad_t0(floatBitsToUint((r1).xyww)).xyzw;r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.x=nativeValue33.x;
vec4 nativeValue34=sqrt((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=((r4).xyzx)/((r0).xxxx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceSat(((r5).yyyy)+((r5).yyyy));r0.x=nativeValue37.x;
vec4 nativeValue38=((r5).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r3.w=nativeValue38.w;
vec4 nativeValue39=sourceSat((r3).wwww);r3.w=nativeValue39.w;
vec4 nativeValue40=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue41.x;
vec4 nativeValue42=log2((r0).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)*((C_cb0[29]).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=exp2((r0).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=sourceSat(fma((C_cb0[19]).yyyy,(r0).wwww,(C_cb0[19]).xxxx));r0.z=nativeValue46.z;
vec4 nativeValue47=fma((C_cb0[20]).xxyz,(C_cb0[21]).xxxx,-((C_cb0[22]).xxyz));r5.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((r0).zzzz,(r5).yyzw,(C_cb0[22]).xxyz);r5.yzw=nativeValue48.yzw;
vec4 nativeValue49=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue49.z;
vec4 nativeValue50=inversesqrt((r0).zzzz);r0.z=nativeValue50.z;
vec4 nativeValue51=((r0).zzzz)*((r2).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=sourceSat(vec4(dot(((r4).xyzx).xyz,((r3).xyzx).xyz)));r4.w=nativeValue52.w;
vec4 nativeValue53=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.w=nativeValue53.w;
vec4 nativeValue54=((r4).wwww)+((r6).wwww);r6.w=nativeValue54.w;
vec4 nativeValue55=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue55.w;
vec4 nativeValue56=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue57.z;
vec4 nativeValue58=inversesqrt((r0).zzzz);r0.z=nativeValue58.z;
vec4 nativeValue59=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((r4).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue60.z;
vec4 nativeValue61=vec4(dot(((r4).xyzx).xyz,(-((r6).xyzx)).xyz));r7.x=nativeValue61.x;
vec4 nativeValue62=(abs((r7).xxxx))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.x=nativeValue62.x;
vec4 nativeValue63=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue63.x;
vec4 nativeValue64=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r8.x=nativeValue64.x;
vec4 nativeValue65=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue65.y;
vec4 nativeValue66=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue66.y;
vec4 nativeValue67=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue67.y;
vec4 nativeValue68=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue68.z;
vec4 nativeValue69=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r5.x=nativeValue69.x;
vec4 nativeValue70=((r2).zzzz)*((r2).zzzz);r7.y=nativeValue70.y;
vec4 nativeValue71=((r7).yyyy)*((r7).yyyy);r7.y=nativeValue71.y;
vec4 nativeValue72=((r2).zzzz)*((r7).yyyy);r7.z=nativeValue72.z;
vec4 nativeValue73=fma(-((r2).zzzz),(r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue73.z;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).xxxx);r5.x=nativeValue74.x;
vec4 nativeValue75=fma((r5).xxxx,(r7).zzzz,(r2).zzzz);r2.z=nativeValue75.z;
vec4 nativeValue76=sourceSat((r8).xxxx);r8.x=nativeValue76.x;
vec4 nativeValue77=fma(-((r7).xxxx),(r2).yyyy,(r7).xxxx);r5.x=nativeValue77.x;
vec4 nativeValue78=fma((r5).xxxx,(r7).xxxx,(r2).yyyy);r5.x=nativeValue78.x;
vec4 nativeValue79=sqrt((r5).xxxx);r5.x=nativeValue79.x;
vec4 nativeValue80=((r4).wwww)+((r5).xxxx);r5.x=nativeValue80.x;
vec4 nativeValue81=fma(-((r4).wwww),(r2).yyyy,(r4).wwww);r7.y=nativeValue81.y;
vec4 nativeValue82=fma((r7).yyyy,(r4).wwww,(r2).yyyy);r7.y=nativeValue82.y;
vec4 nativeValue83=sqrt((r7).yyyy);r7.y=nativeValue83.y;
vec4 nativeValue84=((r7).yyyy)+((r7).xxxx);r7.y=nativeValue84.y;
vec4 nativeValue85=((r5).xxxx)+((r7).yyyy);r5.x=nativeValue85.x;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r5).xxxx);r5.x=nativeValue86.x;
vec4 nativeValue87=((r8).xxxx)+((r5).xxxx);r5.x=nativeValue87.x;
vec4 nativeValue88=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue88.x;
vec4 nativeValue89=fma((r0).zzzz,(r2).yyyy,-((r0).zzzz));r7.y=nativeValue89.y;
vec4 nativeValue90=fma((r7).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue90.z;
vec4 nativeValue91=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue91.z;
vec4 nativeValue92=((r2).yyyy)/((r0).zzzz);r0.z=nativeValue92.z;
vec4 nativeValue93=((r0).zzzz)*((r2).zzzz);r0.z=nativeValue93.z;
vec4 nativeValue94=((r5).xxxx)*((r0).zzzz);r0.z=nativeValue94.z;
vec4 nativeValue95=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue95.x;
vec4 nativeValue96=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue96.y;
vec4 nativeValue97=(-((r4).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue97.x;
vec4 nativeValue98=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue98.y;
vec4 nativeValue99=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue99.y;
vec4 nativeValue100=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue100.y;
vec4 nativeValue101=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue101.x;
vec4 nativeValue102=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue102.x;
vec4 nativeValue103=(-((r7).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue103.y;
vec4 nativeValue104=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue104.z;
vec4 nativeValue105=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue105.z;
vec4 nativeValue106=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue106.y;
vec4 nativeValue107=fma((r0).yyyy,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue107.y;
vec4 nativeValue108=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue108.y;
vec4 nativeValue109=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r3).wwww))*0xffffffffu);r2.x=nativeValue109.x;
vec4 nativeValue110=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r4).xyzx)).xyz)));r2.y=nativeValue110.y;
vec4 nativeValue111=vec4(dot((-((r6).xyzx)).xyz,(-((r6).xyzx)).xyz));r2.z=nativeValue111.z;
vec4 nativeValue112=inversesqrt((r2).zzzz);r2.z=nativeValue112.z;
vec4 nativeValue113=((r2).zzzz)*(-((r6).xyzx));r4.xyz=nativeValue113.xyz;
vec4 nativeValue114=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r4).xyzx)).xyz)));r2.z=nativeValue114.z;
vec4 nativeValue115=log2((r2).zzzz);r2.z=nativeValue115.z;
vec4 nativeValue116=((r2).zzzz)*((C_cb13[4]).yyyy);r2.z=nativeValue116.z;
vec4 nativeValue117=exp2((r2).zzzz);r2.z=nativeValue117.z;
vec4 nativeValue118=sourceSat(fma((r2).yyyy,(C_cb13[4]).xxxx,(r2).zzzz));r2.y=nativeValue118.y;
vec4 nativeValue119=((r3).wwww)*((r2).yyyy);r2.y=nativeValue119.y;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r2.x=nativeValue120.x;
vec4 nativeValue121=((r4).wwww)*((r0).zzzz);r0.z=nativeValue121.z;
vec4 nativeValue122=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.z=nativeValue122.z;
vec4 nativeValue123=((r6).wwww)*((r0).yyyy);r0.y=nativeValue123.y;
vec4 nativeValue124=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r2.x=nativeValue124.x;
vec4 nativeValue125=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r2).xxxx);r0.y=nativeValue125.y;
vec4 nativeValue126=((r5).yzwy)*((r0).yyyy);r2.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r5).yzwy)*((r0).zzzz);r3.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue128.xyz;
vec4 nativeValue129=((r0).xxxx)*((r3).xyzx);r0.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r0).wwww)*((C_cb0[26]).xxxx);r0.w=nativeValue130.w;
vec4 nativeValue131=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r2).wwww)*((r2).xyzx);r2.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r2).wwww)*((r0).xyzx);r0.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r2).xyzx)*((C_cb0[27]).xxxx);r2.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r0).xyzx)*((C_cb0[27]).yyyy);r0.xyz=nativeValue136.xyz;
vec4 nativeValue137=uintBitsToFloat(sourceLoad_t3(floatBitsToUint((r1).xyzw)).xzwy);r0.w=nativeValue137.w;
vec4 nativeValue138=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue138.w;
vec4 nativeValue139=((r0).wwww)*(uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x3d000000u,0x3d000000u)));r0.w=nativeValue139.w;
vec4 nativeValue140=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue140.w;
vec4 nativeValue141=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.w=nativeValue141.w;
vec4 nativeValue142=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue142.w;
vec4 nativeValue143=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue143.w;
vec4 nativeValue144=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue145.xyz;
}else{
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue146.xyz;
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue147.xyz;
}
vec4 nativeValue148=(r1).xyzx;o0.xyz=nativeValue148.xyz;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue149.w;
vec4 nativeValue150=(r0).xyzx;o1.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue151.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
