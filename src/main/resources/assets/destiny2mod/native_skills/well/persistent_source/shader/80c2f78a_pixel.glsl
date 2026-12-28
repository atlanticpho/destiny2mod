#version 430
uniform vec4 C_cb0[33];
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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r0.w=nativeValue13.w;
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
vec4 nativeValue25=texture(C_t4_s1,((r4).xyzx).xyz).yzwx;r2.w=nativeValue25.w;
vec4 nativeValue26=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r2).wwww,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r2.w=nativeValue27.w;
vec4 nativeValue28=((r2).wwww)+((C_cb0[12]).xyzx);r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).wwww)*((r4).xyzx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)),(r5).xyzx))*0xffffffffu);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=uintBitsToFloat((floatBitsToUint((r5).yyyy))|(floatBitsToUint((r5).xxxx)));r2.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r5).zzzz))|(floatBitsToUint((r2).wwww)));r2.w=nativeValue32.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue33=sourceLoad_t0(floatBitsToUint((r1).xyww)).xyzw;r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue36.x;
vec4 nativeValue37=sqrt((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue38.y;
vec4 nativeValue39=((r5).xyzx)/((r0).xxxx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=sourceSat(((r6).yyyy)+((r6).yyyy));r0.x=nativeValue40.x;
vec4 nativeValue41=((r6).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r2.w=nativeValue41.w;
vec4 nativeValue42=sourceSat((r2).wwww);r2.w=nativeValue42.w;
vec4 nativeValue43=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue44.x;
vec4 nativeValue45=log2((r0).xxxx);r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)*((C_cb0[32]).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=exp2((r0).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=sourceSat(fma((C_cb0[8]).yyyy,(r0).wwww,(C_cb0[8]).xxxx));r0.z=nativeValue49.z;
vec4 nativeValue50=fma((C_cb0[9]).xxyz,(C_cb0[10]).xxxx,-((C_cb0[11]).xxyz));r6.yzw=nativeValue50.yzw;
vec4 nativeValue51=fma((r0).zzzz,(r6).yyzw,(C_cb0[11]).xxyz);r6.yzw=nativeValue51.yzw;
vec4 nativeValue52=fma((C_cb0[9]).xyzx,(C_cb0[24]).xxxx,-((C_cb0[25]).xyzx));r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r0).zzzz,(r7).xyzx,(C_cb0[25]).xyzx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue54.z;
vec4 nativeValue55=inversesqrt((r0).zzzz);r0.z=nativeValue55.z;
vec4 nativeValue56=((r0).zzzz)*((r2).xyzx);r8.xyz=nativeValue56.xyz;
vec4 nativeValue57=sourceSat(vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz)));r3.w=nativeValue57.w;
vec4 nativeValue58=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r4.w=nativeValue58.w;
vec4 nativeValue59=((r3).wwww)+((r4).wwww);r4.w=nativeValue59.w;
vec4 nativeValue60=sourceMin((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue60.w;
vec4 nativeValue61=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue62.z;
vec4 nativeValue63=inversesqrt((r0).zzzz);r0.z=nativeValue63.z;
vec4 nativeValue64=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot(((r5).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue65.z;
vec4 nativeValue66=vec4(dot(((r5).xyzx).xyz,(-((r8).xyzx)).xyz));r5.w=nativeValue66.w;
vec4 nativeValue67=(abs((r5).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue68.x;
vec4 nativeValue69=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r9.x=nativeValue69.x;
vec4 nativeValue70=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue71.y;
vec4 nativeValue72=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue72.y;
vec4 nativeValue73=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue73.z;
vec4 nativeValue74=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r6.x=nativeValue74.x;
vec4 nativeValue75=((r2).zzzz)*((r2).zzzz);r7.w=nativeValue75.w;
vec4 nativeValue76=((r7).wwww)*((r7).wwww);r7.w=nativeValue76.w;
vec4 nativeValue77=((r2).zzzz)*((r7).wwww);r8.w=nativeValue77.w;
vec4 nativeValue78=fma(-((r2).zzzz),(r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue78.z;
vec4 nativeValue79=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r6).xxxx);r6.x=nativeValue79.x;
vec4 nativeValue80=fma((r6).xxxx,(r8).wwww,(r2).zzzz);r2.z=nativeValue80.z;
vec4 nativeValue81=sourceSat((r9).xxxx);r9.x=nativeValue81.x;
vec4 nativeValue82=fma(-((r5).wwww),(r2).yyyy,(r5).wwww);r6.x=nativeValue82.x;
vec4 nativeValue83=fma((r6).xxxx,(r5).wwww,(r2).yyyy);r6.x=nativeValue83.x;
vec4 nativeValue84=sqrt((r6).xxxx);r6.x=nativeValue84.x;
vec4 nativeValue85=((r3).wwww)+((r6).xxxx);r6.x=nativeValue85.x;
vec4 nativeValue86=fma(-((r3).wwww),(r2).yyyy,(r3).wwww);r7.w=nativeValue86.w;
vec4 nativeValue87=fma((r7).wwww,(r3).wwww,(r2).yyyy);r7.w=nativeValue87.w;
vec4 nativeValue88=sqrt((r7).wwww);r7.w=nativeValue88.w;
vec4 nativeValue89=((r5).wwww)+((r7).wwww);r7.w=nativeValue89.w;
vec4 nativeValue90=((r6).xxxx)+((r7).wwww);r6.x=nativeValue90.x;
vec4 nativeValue91=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r6).xxxx);r6.x=nativeValue91.x;
vec4 nativeValue92=((r9).xxxx)+((r6).xxxx);r6.x=nativeValue92.x;
vec4 nativeValue93=sourceMin((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue93.x;
vec4 nativeValue94=fma((r0).zzzz,(r2).yyyy,-((r0).zzzz));r7.w=nativeValue94.w;
vec4 nativeValue95=fma((r7).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue95.z;
vec4 nativeValue96=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue96.z;
vec4 nativeValue97=((r2).yyyy)/((r0).zzzz);r0.z=nativeValue97.z;
vec4 nativeValue98=((r0).zzzz)*((r2).zzzz);r0.z=nativeValue98.z;
vec4 nativeValue99=((r6).xxxx)*((r0).zzzz);r0.z=nativeValue99.z;
vec4 nativeValue100=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue100.x;
vec4 nativeValue101=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue101.y;
vec4 nativeValue102=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue102.x;
vec4 nativeValue103=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue103.y;
vec4 nativeValue104=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue104.y;
vec4 nativeValue105=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue105.y;
vec4 nativeValue106=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue106.x;
vec4 nativeValue107=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue107.x;
vec4 nativeValue108=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue108.y;
vec4 nativeValue109=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue109.z;
vec4 nativeValue110=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue110.z;
vec4 nativeValue111=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue111.y;
vec4 nativeValue112=fma((r0).yyyy,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue112.y;
vec4 nativeValue113=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue113.y;
vec4 nativeValue114=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r2).wwww))*0xffffffffu);r2.x=nativeValue114.x;
vec4 nativeValue115=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz)));r2.y=nativeValue115.y;
vec4 nativeValue116=vec4(dot((-((r8).xyzx)).xyz,(-((r8).xyzx)).xyz));r2.z=nativeValue116.z;
vec4 nativeValue117=inversesqrt((r2).zzzz);r2.z=nativeValue117.z;
vec4 nativeValue118=((r2).zzzz)*(-((r8).xyzx));r5.xyz=nativeValue118.xyz;
vec4 nativeValue119=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz)));r2.z=nativeValue119.z;
vec4 nativeValue120=log2((r2).zzzz);r2.z=nativeValue120.z;
vec4 nativeValue121=((r2).zzzz)*((C_cb13[4]).yyyy);r2.z=nativeValue121.z;
vec4 nativeValue122=exp2((r2).zzzz);r2.z=nativeValue122.z;
vec4 nativeValue123=sourceSat(fma((r2).yyyy,(C_cb13[4]).xxxx,(r2).zzzz));r2.y=nativeValue123.y;
vec4 nativeValue124=((r2).wwww)*((r2).yyyy);r2.y=nativeValue124.y;
vec4 nativeValue125=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r2.x=nativeValue125.x;
vec4 nativeValue126=((r3).wwww)*((r0).zzzz);r0.z=nativeValue126.z;
vec4 nativeValue127=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.z=nativeValue127.z;
vec4 nativeValue128=((r4).wwww)*((r0).yyyy);r0.y=nativeValue128.y;
vec4 nativeValue129=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r2.x=nativeValue129.x;
vec4 nativeValue130=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r2).xxxx);r0.y=nativeValue130.y;
vec4 nativeValue131=fma((r0).yyyy,(r7).xyzx,(r6).yzwy);r2.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r0).zzzz,(r7).xyzx,(r6).yzwy);r3.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r0).xxxx)*((r3).xyzx);r0.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r0).wwww)*((C_cb0[29]).xxxx);r0.w=nativeValue135.w;
vec4 nativeValue136=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r4).xyzx)*((r2).xyzx);r2.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r2).xyzx)*((C_cb0[30]).xxxx);r2.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r0).xyzx)*((C_cb0[30]).yyyy);r0.xyz=nativeValue141.xyz;
vec4 nativeValue142=uintBitsToFloat(sourceLoad_t3(floatBitsToUint((r1).xyzw)).xzwy);r0.w=nativeValue142.w;
vec4 nativeValue143=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue143.w;
vec4 nativeValue144=((r0).wwww)*(uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x3d000000u,0x3d000000u)));r0.w=nativeValue144.w;
vec4 nativeValue145=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue145.w;
vec4 nativeValue146=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.w=nativeValue146.w;
vec4 nativeValue147=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue147.w;
vec4 nativeValue148=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue148.w;
vec4 nativeValue149=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue149.xyz;
vec4 nativeValue150=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue150.xyz;
}else{
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue152.xyz;
}
vec4 nativeValue153=(r1).xyzx;o0.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue154.w;
vec4 nativeValue155=(r0).xyzx;o1.xyz=nativeValue155.xyz;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue156.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
