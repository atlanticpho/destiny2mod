#version 430
uniform vec4 C_cb0[34];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
uniform sampler3D C_t4_s1;
uniform sampler3D C_t4_s2;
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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[27]).xxxx,(C_cb0[27]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[20]).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[19]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[21]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[22]).xyzx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).xyzx,(C_cb0[10]).xyzx,(C_cb0[11]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=texture(C_t4_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(-((C_cb0[12]).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(C_cb0[9]).xxxx,(r4).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r5).xyzx,(C_cb0[13]).xyzx,(C_cb0[14]).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t4_s1,((r5).xyzx).xyz).yzwx;r2.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r2).wwww,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r2.w=nativeValue26.w;
vec4 nativeValue27=fma((r4).xyzx,(C_cb0[16]).xyzx,(C_cb0[17]).xyzx);r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=texture(C_t4_s2,((r4).xyzx).xyz).yzwx;r3.w=nativeValue28.w;
vec4 nativeValue29=((r2).wwww)+(-((r3).wwww));r2.w=nativeValue29.w;
vec4 nativeValue30=(-(abs((r2).wwww)))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue30.w;
vec4 nativeValue31=sourceSat(fma((r2).wwww,(C_cb0[18]).xxxx,(C_cb0[18]).yyyy));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).wwww)+((C_cb0[8]).xyzx);r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).wwww)*((r4).xyzx);r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)),(r5).xyzx))*0xffffffffu);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r5).yyyy))|(floatBitsToUint((r5).xxxx)));r2.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r5).zzzz))|(floatBitsToUint((r2).wwww)));r2.w=nativeValue36.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue37=sourceLoad_t0(floatBitsToUint((r1).xyww)).xyzw;r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue40.x;
vec4 nativeValue41=sqrt((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=((r5).xyzx)/((r0).xxxx);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceSat(((r6).yyyy)+((r6).yyyy));r0.x=nativeValue44.x;
vec4 nativeValue45=((r6).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r2.w=nativeValue45.w;
vec4 nativeValue46=sourceSat((r2).wwww);r2.w=nativeValue46.w;
vec4 nativeValue47=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue48.x;
vec4 nativeValue49=log2((r0).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxxx)*((C_cb0[33]).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=exp2((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=sourceSat(fma((C_cb0[23]).yyyy,(r0).wwww,(C_cb0[23]).xxxx));r0.z=nativeValue53.z;
vec4 nativeValue54=fma((C_cb0[24]).xxyz,(C_cb0[25]).xxxx,-((C_cb0[26]).xxyz));r6.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r0).zzzz,(r6).yyzw,(C_cb0[26]).xxyz);r6.yzw=nativeValue55.yzw;
vec4 nativeValue56=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue56.z;
vec4 nativeValue57=inversesqrt((r0).zzzz);r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).zzzz)*((r2).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=sourceSat(vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz)));r3.w=nativeValue59.w;
vec4 nativeValue60=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r4.w=nativeValue60.w;
vec4 nativeValue61=((r3).wwww)+((r4).wwww);r4.w=nativeValue61.w;
vec4 nativeValue62=sourceMin((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue62.w;
vec4 nativeValue63=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue64.z;
vec4 nativeValue65=inversesqrt((r0).zzzz);r0.z=nativeValue65.z;
vec4 nativeValue66=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((r5).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue67.z;
vec4 nativeValue68=vec4(dot(((r5).xyzx).xyz,(-((r7).xyzx)).xyz));r5.w=nativeValue68.w;
vec4 nativeValue69=(abs((r5).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.w=nativeValue69.w;
vec4 nativeValue70=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue70.x;
vec4 nativeValue71=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r8.x=nativeValue71.x;
vec4 nativeValue72=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue72.y;
vec4 nativeValue73=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue73.y;
vec4 nativeValue74=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue74.y;
vec4 nativeValue75=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue75.z;
vec4 nativeValue76=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r6.x=nativeValue76.x;
vec4 nativeValue77=((r2).zzzz)*((r2).zzzz);r7.w=nativeValue77.w;
vec4 nativeValue78=((r7).wwww)*((r7).wwww);r7.w=nativeValue78.w;
vec4 nativeValue79=((r2).zzzz)*((r7).wwww);r8.y=nativeValue79.y;
vec4 nativeValue80=fma(-((r2).zzzz),(r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue80.z;
vec4 nativeValue81=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r6).xxxx);r6.x=nativeValue81.x;
vec4 nativeValue82=fma((r6).xxxx,(r8).yyyy,(r2).zzzz);r2.z=nativeValue82.z;
vec4 nativeValue83=sourceSat((r8).xxxx);r8.x=nativeValue83.x;
vec4 nativeValue84=fma(-((r5).wwww),(r2).yyyy,(r5).wwww);r6.x=nativeValue84.x;
vec4 nativeValue85=fma((r6).xxxx,(r5).wwww,(r2).yyyy);r6.x=nativeValue85.x;
vec4 nativeValue86=sqrt((r6).xxxx);r6.x=nativeValue86.x;
vec4 nativeValue87=((r3).wwww)+((r6).xxxx);r6.x=nativeValue87.x;
vec4 nativeValue88=fma(-((r3).wwww),(r2).yyyy,(r3).wwww);r7.w=nativeValue88.w;
vec4 nativeValue89=fma((r7).wwww,(r3).wwww,(r2).yyyy);r7.w=nativeValue89.w;
vec4 nativeValue90=sqrt((r7).wwww);r7.w=nativeValue90.w;
vec4 nativeValue91=((r5).wwww)+((r7).wwww);r7.w=nativeValue91.w;
vec4 nativeValue92=((r6).xxxx)+((r7).wwww);r6.x=nativeValue92.x;
vec4 nativeValue93=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r6).xxxx);r6.x=nativeValue93.x;
vec4 nativeValue94=((r8).xxxx)+((r6).xxxx);r6.x=nativeValue94.x;
vec4 nativeValue95=sourceMin((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue95.x;
vec4 nativeValue96=fma((r0).zzzz,(r2).yyyy,-((r0).zzzz));r7.w=nativeValue96.w;
vec4 nativeValue97=fma((r7).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue97.z;
vec4 nativeValue98=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue98.z;
vec4 nativeValue99=((r2).yyyy)/((r0).zzzz);r0.z=nativeValue99.z;
vec4 nativeValue100=((r0).zzzz)*((r2).zzzz);r0.z=nativeValue100.z;
vec4 nativeValue101=((r6).xxxx)*((r0).zzzz);r0.z=nativeValue101.z;
vec4 nativeValue102=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue102.x;
vec4 nativeValue103=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue103.y;
vec4 nativeValue104=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue104.x;
vec4 nativeValue105=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue105.y;
vec4 nativeValue106=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue106.y;
vec4 nativeValue107=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue107.y;
vec4 nativeValue108=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue108.x;
vec4 nativeValue109=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue109.x;
vec4 nativeValue110=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue110.y;
vec4 nativeValue111=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue111.z;
vec4 nativeValue112=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue112.z;
vec4 nativeValue113=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue113.y;
vec4 nativeValue114=fma((r0).yyyy,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue114.y;
vec4 nativeValue115=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue115.y;
vec4 nativeValue116=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r2).wwww))*0xffffffffu);r2.x=nativeValue116.x;
vec4 nativeValue117=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz)));r2.y=nativeValue117.y;
vec4 nativeValue118=vec4(dot((-((r7).xyzx)).xyz,(-((r7).xyzx)).xyz));r2.z=nativeValue118.z;
vec4 nativeValue119=inversesqrt((r2).zzzz);r2.z=nativeValue119.z;
vec4 nativeValue120=((r2).zzzz)*(-((r7).xyzx));r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz)));r2.z=nativeValue121.z;
vec4 nativeValue122=log2((r2).zzzz);r2.z=nativeValue122.z;
vec4 nativeValue123=((r2).zzzz)*((C_cb13[4]).yyyy);r2.z=nativeValue123.z;
vec4 nativeValue124=exp2((r2).zzzz);r2.z=nativeValue124.z;
vec4 nativeValue125=sourceSat(fma((r2).yyyy,(C_cb13[4]).xxxx,(r2).zzzz));r2.y=nativeValue125.y;
vec4 nativeValue126=((r2).wwww)*((r2).yyyy);r2.y=nativeValue126.y;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r2.x=nativeValue127.x;
vec4 nativeValue128=((r3).wwww)*((r0).zzzz);r0.z=nativeValue128.z;
vec4 nativeValue129=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.z=nativeValue129.z;
vec4 nativeValue130=((r4).wwww)*((r0).yyyy);r0.y=nativeValue130.y;
vec4 nativeValue131=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r2.x=nativeValue131.x;
vec4 nativeValue132=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r2).xxxx);r0.y=nativeValue132.y;
vec4 nativeValue133=((r6).yzwy)*((r0).yyyy);r2.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r6).yzwy)*((r0).zzzz);r3.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r0).xxxx)*((r3).xyzx);r0.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r0).wwww)*((C_cb0[30]).xxxx);r0.w=nativeValue137.w;
vec4 nativeValue138=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r4).xyzx)*((r2).xyzx);r2.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r2).xyzx)*((C_cb0[31]).xxxx);r2.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r0).xyzx)*((C_cb0[31]).yyyy);r0.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat(sourceLoad_t3(floatBitsToUint((r1).xyzw)).xzwy);r0.w=nativeValue144.w;
vec4 nativeValue145=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue145.w;
vec4 nativeValue146=((r0).wwww)*(uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x3d000000u,0x3d000000u)));r0.w=nativeValue146.w;
vec4 nativeValue147=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue147.w;
vec4 nativeValue148=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.w=nativeValue148.w;
vec4 nativeValue149=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue149.w;
vec4 nativeValue150=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue151.xyz;
}else{
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue153.xyz;
}
vec4 nativeValue154=(r1).xyzx;o0.xyz=nativeValue154.xyz;
vec4 nativeValue155=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue155.w;
vec4 nativeValue156=(r0).xyzx;o1.xyz=nativeValue156.xyz;
vec4 nativeValue157=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue157.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
