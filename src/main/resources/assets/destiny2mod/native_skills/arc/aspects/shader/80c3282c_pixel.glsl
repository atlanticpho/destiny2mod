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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue19=((r0).xyxx)*((C_cb0[11]).xyxx);r5.xy=nativeValue19.xy;
vec4 nativeValue20=((C_cb0[10]).xxxx)*((C_cb0[11]).zzzz);r5.z=nativeValue20.z;
vec4 nativeValue21=((r5).xyzx)+((C_cb0[12]).xyzx);r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=texture(C_t4_s1,((r5).xyzx).xyz).yzwx;r2.w=nativeValue22.w;
vec4 nativeValue23=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r4).xyzx,(C_cb0[13]).xyzx,(C_cb0[14]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t4_s1,((r4).xyzx).xyz).yzwx;r3.w=nativeValue25.w;
vec4 nativeValue26=((r2).wwww)+(-((r3).wwww));r2.w=nativeValue26.w;
vec4 nativeValue27=log2(abs((r2).wwww));r2.w=nativeValue27.w;
vec4 nativeValue28=((r2).wwww)*((C_cb0[15]).xxxx);r2.w=nativeValue28.w;
vec4 nativeValue29=exp2((r2).wwww);r2.w=nativeValue29.w;
vec4 nativeValue30=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue30.w;
vec4 nativeValue31=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue31.w;
vec4 nativeValue32=log2((r2).wwww);r2.w=nativeValue32.w;
vec4 nativeValue33=((r2).wwww)*((C_cb0[16]).xxxx);r2.w=nativeValue33.w;
vec4 nativeValue34=exp2((r2).wwww);r2.w=nativeValue34.w;
vec4 nativeValue35=sourceSat(fma((r2).wwww,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy));r2.w=nativeValue35.w;
vec4 nativeValue36=fma((r2).wwww,(C_cb0[19]).xxxx,(C_cb0[18]).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r0).wwww)*((r4).xyzx);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)),(r5).xyzx))*0xffffffffu);r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r5).yyyy))|(floatBitsToUint((r5).xxxx)));r2.w=nativeValue39.w;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r5).zzzz))|(floatBitsToUint((r2).wwww)));r2.w=nativeValue40.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue41=sourceLoad_t0(floatBitsToUint((r1).xyww)).xyzw;r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r5).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue44.x;
vec4 nativeValue45=sqrt((r0).xxxx);r0.x=nativeValue45.x;
vec4 nativeValue46=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue46.y;
vec4 nativeValue47=((r5).xyzx)/((r0).xxxx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceSat(((r6).yyyy)+((r6).yyyy));r0.x=nativeValue48.x;
vec4 nativeValue49=((r6).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r2.w=nativeValue49.w;
vec4 nativeValue50=sourceSat((r2).wwww);r2.w=nativeValue50.w;
vec4 nativeValue51=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue52.x;
vec4 nativeValue53=log2((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*((C_cb0[32]).xxxx);r0.x=nativeValue54.x;
vec4 nativeValue55=exp2((r0).xxxx);r0.x=nativeValue55.x;
vec4 nativeValue56=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue57.z;
vec4 nativeValue58=inversesqrt((r0).zzzz);r0.z=nativeValue58.z;
vec4 nativeValue59=((r0).zzzz)*((r2).xxyz);r6.yzw=nativeValue59.yzw;
vec4 nativeValue60=sourceSat(vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz)));r3.w=nativeValue60.w;
vec4 nativeValue61=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r4.w=nativeValue61.w;
vec4 nativeValue62=((r3).wwww)+((r4).wwww);r4.w=nativeValue62.w;
vec4 nativeValue63=sourceMin((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue63.w;
vec4 nativeValue64=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue65.z;
vec4 nativeValue66=inversesqrt((r0).zzzz);r0.z=nativeValue66.z;
vec4 nativeValue67=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r5).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue68.z;
vec4 nativeValue69=vec4(dot(((r5).xyzx).xyz,(-((r6).yzwy)).xyz));r5.w=nativeValue69.w;
vec4 nativeValue70=(abs((r5).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.w=nativeValue70.w;
vec4 nativeValue71=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue71.x;
vec4 nativeValue72=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.x=nativeValue72.x;
vec4 nativeValue73=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue73.y;
vec4 nativeValue74=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue74.y;
vec4 nativeValue75=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue75.y;
vec4 nativeValue76=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue76.z;
vec4 nativeValue77=fma((r6).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r6.x=nativeValue77.x;
vec4 nativeValue78=((r2).zzzz)*((r2).zzzz);r7.y=nativeValue78.y;
vec4 nativeValue79=((r7).yyyy)*((r7).yyyy);r7.y=nativeValue79.y;
vec4 nativeValue80=((r2).zzzz)*((r7).yyyy);r7.z=nativeValue80.z;
vec4 nativeValue81=fma(-((r2).zzzz),(r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue81.z;
vec4 nativeValue82=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r6).xxxx);r6.x=nativeValue82.x;
vec4 nativeValue83=fma((r6).xxxx,(r7).zzzz,(r2).zzzz);r2.z=nativeValue83.z;
vec4 nativeValue84=sourceSat((r7).xxxx);r7.x=nativeValue84.x;
vec4 nativeValue85=fma(-((r5).wwww),(r2).yyyy,(r5).wwww);r6.x=nativeValue85.x;
vec4 nativeValue86=fma((r6).xxxx,(r5).wwww,(r2).yyyy);r6.x=nativeValue86.x;
vec4 nativeValue87=sqrt((r6).xxxx);r6.x=nativeValue87.x;
vec4 nativeValue88=((r3).wwww)+((r6).xxxx);r6.x=nativeValue88.x;
vec4 nativeValue89=fma(-((r3).wwww),(r2).yyyy,(r3).wwww);r7.y=nativeValue89.y;
vec4 nativeValue90=fma((r7).yyyy,(r3).wwww,(r2).yyyy);r7.y=nativeValue90.y;
vec4 nativeValue91=sqrt((r7).yyyy);r7.y=nativeValue91.y;
vec4 nativeValue92=((r5).wwww)+((r7).yyyy);r7.y=nativeValue92.y;
vec4 nativeValue93=((r6).xxxx)+((r7).yyyy);r6.x=nativeValue93.x;
vec4 nativeValue94=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r6).xxxx);r6.x=nativeValue94.x;
vec4 nativeValue95=((r7).xxxx)+((r6).xxxx);r6.x=nativeValue95.x;
vec4 nativeValue96=sourceMin((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue96.x;
vec4 nativeValue97=fma((r0).zzzz,(r2).yyyy,-((r0).zzzz));r7.x=nativeValue97.x;
vec4 nativeValue98=fma((r7).xxxx,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue98.z;
vec4 nativeValue99=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue99.z;
vec4 nativeValue100=((r2).yyyy)/((r0).zzzz);r0.z=nativeValue100.z;
vec4 nativeValue101=((r0).zzzz)*((r2).zzzz);r0.z=nativeValue101.z;
vec4 nativeValue102=((r6).xxxx)*((r0).zzzz);r0.z=nativeValue102.z;
vec4 nativeValue103=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue103.x;
vec4 nativeValue104=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue104.y;
vec4 nativeValue105=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue105.x;
vec4 nativeValue106=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue106.y;
vec4 nativeValue107=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue107.y;
vec4 nativeValue108=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue108.y;
vec4 nativeValue109=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue109.x;
vec4 nativeValue110=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue110.x;
vec4 nativeValue111=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue111.y;
vec4 nativeValue112=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue112.z;
vec4 nativeValue113=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue113.z;
vec4 nativeValue114=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue114.y;
vec4 nativeValue115=fma((r0).yyyy,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue115.y;
vec4 nativeValue116=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue116.y;
vec4 nativeValue117=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r2).wwww))*0xffffffffu);r2.x=nativeValue117.x;
vec4 nativeValue118=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz)));r2.y=nativeValue118.y;
vec4 nativeValue119=vec4(dot((-((r6).yzwy)).xyz,(-((r6).yzwy)).xyz));r2.z=nativeValue119.z;
vec4 nativeValue120=inversesqrt((r2).zzzz);r2.z=nativeValue120.z;
vec4 nativeValue121=((r2).zzzz)*(-((r6).yzwy));r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz)));r2.z=nativeValue122.z;
vec4 nativeValue123=log2((r2).zzzz);r2.z=nativeValue123.z;
vec4 nativeValue124=((r2).zzzz)*((C_cb13[4]).yyyy);r2.z=nativeValue124.z;
vec4 nativeValue125=exp2((r2).zzzz);r2.z=nativeValue125.z;
vec4 nativeValue126=sourceSat(fma((r2).yyyy,(C_cb13[4]).xxxx,(r2).zzzz));r2.y=nativeValue126.y;
vec4 nativeValue127=((r2).wwww)*((r2).yyyy);r2.y=nativeValue127.y;
vec4 nativeValue128=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r2.x=nativeValue128.x;
vec4 nativeValue129=((r3).wwww)*((r0).zzzz);r0.z=nativeValue129.z;
vec4 nativeValue130=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.z=nativeValue130.z;
vec4 nativeValue131=((r4).wwww)*((r0).yyyy);r0.y=nativeValue131.y;
vec4 nativeValue132=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r2.x=nativeValue132.x;
vec4 nativeValue133=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r2).xxxx);r0.y=nativeValue133.y;
vec4 nativeValue134=fma((r0).yyyy,(C_cb0[25]).xyzx,(C_cb0[9]).xyzx);r2.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r0).zzzz,(C_cb0[25]).xyzx,(C_cb0[9]).xyzx);r3.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r0).xxxx)*((r3).xyzx);r0.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r0).wwww)*((C_cb0[29]).xxxx);r0.w=nativeValue138.w;
vec4 nativeValue139=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r4).xyzx)*((r2).xyzx);r2.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r2).xyzx)*((C_cb0[30]).xxxx);r2.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r0).xyzx)*((C_cb0[30]).yyyy);r0.xyz=nativeValue144.xyz;
vec4 nativeValue145=uintBitsToFloat(sourceLoad_t3(floatBitsToUint((r1).xyzw)).xzwy);r0.w=nativeValue145.w;
vec4 nativeValue146=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue146.w;
vec4 nativeValue147=((r0).wwww)*(uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x3d000000u,0x3d000000u)));r0.w=nativeValue147.w;
vec4 nativeValue148=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue148.w;
vec4 nativeValue149=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.w=nativeValue149.w;
vec4 nativeValue150=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue150.w;
vec4 nativeValue151=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue152.xyz;
}else{
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue154.xyz;
}
vec4 nativeValue155=(r1).xyzx;o0.xyz=nativeValue155.xyz;
vec4 nativeValue156=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue156.w;
vec4 nativeValue157=(r0).xyzx;o1.xyz=nativeValue157.xyz;
vec4 nativeValue158=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue158.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
