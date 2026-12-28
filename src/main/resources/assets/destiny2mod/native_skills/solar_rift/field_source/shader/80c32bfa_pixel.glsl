#version 430
uniform vec4 C_cb0[32];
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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[20]).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[19]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[21]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[22]).xyzx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).xyzx,(C_cb0[13]).xyzx,(C_cb0[14]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=texture(C_t4_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(-((C_cb0[15]).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(C_cb0[12]).xxxx,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r4).xyzx,(C_cb0[16]).xyzx,(C_cb0[17]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t4_s1,((r4).xyzx).xyz).yzwx;r2.w=nativeValue25.w;
vec4 nativeValue26=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r2).wwww,(C_cb0[18]).xxxx,(C_cb0[18]).yyyy));r2.w=nativeValue27.w;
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
vec4 nativeValue43=((r0).xxxx)*((C_cb0[31]).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=exp2((r0).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=sourceSat(fma((C_cb0[8]).yyyy,(r0).wwww,(C_cb0[8]).xxxx));r0.z=nativeValue46.z;
vec4 nativeValue47=fma((C_cb0[9]).xxyz,(C_cb0[10]).xxxx,-((C_cb0[11]).xxyz));r5.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((r0).zzzz,(r5).yyzw,(C_cb0[11]).xxyz);r5.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((C_cb0[9]).xyzx,(C_cb0[23]).xxxx,-((C_cb0[24]).xyzx));r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r0).zzzz,(r6).xyzx,(C_cb0[24]).xyzx);r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue51.z;
vec4 nativeValue52=inversesqrt((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)*((r2).xyzx);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=sourceSat(vec4(dot(((r4).xyzx).xyz,((r3).xyzx).xyz)));r4.w=nativeValue54.w;
vec4 nativeValue55=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.w=nativeValue55.w;
vec4 nativeValue56=((r4).wwww)+((r6).wwww);r6.w=nativeValue56.w;
vec4 nativeValue57=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue57.w;
vec4 nativeValue58=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue59.z;
vec4 nativeValue60=inversesqrt((r0).zzzz);r0.z=nativeValue60.z;
vec4 nativeValue61=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r4).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue62.z;
vec4 nativeValue63=vec4(dot(((r4).xyzx).xyz,(-((r7).xyzx)).xyz));r7.w=nativeValue63.w;
vec4 nativeValue64=(abs((r7).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r7.w=nativeValue64.w;
vec4 nativeValue65=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue65.x;
vec4 nativeValue66=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r8.x=nativeValue66.x;
vec4 nativeValue67=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue67.y;
vec4 nativeValue68=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue68.y;
vec4 nativeValue69=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue69.y;
vec4 nativeValue70=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue70.z;
vec4 nativeValue71=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r5.x=nativeValue71.x;
vec4 nativeValue72=((r2).zzzz)*((r2).zzzz);r8.y=nativeValue72.y;
vec4 nativeValue73=((r8).yyyy)*((r8).yyyy);r8.y=nativeValue73.y;
vec4 nativeValue74=((r2).zzzz)*((r8).yyyy);r8.z=nativeValue74.z;
vec4 nativeValue75=fma(-((r2).zzzz),(r8).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue75.z;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).xxxx);r5.x=nativeValue76.x;
vec4 nativeValue77=fma((r5).xxxx,(r8).zzzz,(r2).zzzz);r2.z=nativeValue77.z;
vec4 nativeValue78=sourceSat((r8).xxxx);r8.x=nativeValue78.x;
vec4 nativeValue79=fma(-((r7).wwww),(r2).yyyy,(r7).wwww);r5.x=nativeValue79.x;
vec4 nativeValue80=fma((r5).xxxx,(r7).wwww,(r2).yyyy);r5.x=nativeValue80.x;
vec4 nativeValue81=sqrt((r5).xxxx);r5.x=nativeValue81.x;
vec4 nativeValue82=((r4).wwww)+((r5).xxxx);r5.x=nativeValue82.x;
vec4 nativeValue83=fma(-((r4).wwww),(r2).yyyy,(r4).wwww);r8.y=nativeValue83.y;
vec4 nativeValue84=fma((r8).yyyy,(r4).wwww,(r2).yyyy);r8.y=nativeValue84.y;
vec4 nativeValue85=sqrt((r8).yyyy);r8.y=nativeValue85.y;
vec4 nativeValue86=((r7).wwww)+((r8).yyyy);r8.y=nativeValue86.y;
vec4 nativeValue87=((r5).xxxx)+((r8).yyyy);r5.x=nativeValue87.x;
vec4 nativeValue88=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r5).xxxx);r5.x=nativeValue88.x;
vec4 nativeValue89=((r8).xxxx)+((r5).xxxx);r5.x=nativeValue89.x;
vec4 nativeValue90=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue90.x;
vec4 nativeValue91=fma((r0).zzzz,(r2).yyyy,-((r0).zzzz));r8.x=nativeValue91.x;
vec4 nativeValue92=fma((r8).xxxx,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue92.z;
vec4 nativeValue93=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue93.z;
vec4 nativeValue94=((r2).yyyy)/((r0).zzzz);r0.z=nativeValue94.z;
vec4 nativeValue95=((r0).zzzz)*((r2).zzzz);r0.z=nativeValue95.z;
vec4 nativeValue96=((r5).xxxx)*((r0).zzzz);r0.z=nativeValue96.z;
vec4 nativeValue97=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue97.x;
vec4 nativeValue98=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue98.y;
vec4 nativeValue99=(-((r4).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue99.x;
vec4 nativeValue100=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue100.y;
vec4 nativeValue101=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue101.y;
vec4 nativeValue102=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue102.y;
vec4 nativeValue103=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue103.x;
vec4 nativeValue104=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue104.x;
vec4 nativeValue105=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue105.y;
vec4 nativeValue106=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue106.z;
vec4 nativeValue107=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue107.z;
vec4 nativeValue108=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue108.y;
vec4 nativeValue109=fma((r0).yyyy,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue109.y;
vec4 nativeValue110=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue110.y;
vec4 nativeValue111=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r3).wwww))*0xffffffffu);r2.x=nativeValue111.x;
vec4 nativeValue112=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r4).xyzx)).xyz)));r2.y=nativeValue112.y;
vec4 nativeValue113=vec4(dot((-((r7).xyzx)).xyz,(-((r7).xyzx)).xyz));r2.z=nativeValue113.z;
vec4 nativeValue114=inversesqrt((r2).zzzz);r2.z=nativeValue114.z;
vec4 nativeValue115=((r2).zzzz)*(-((r7).xyzx));r4.xyz=nativeValue115.xyz;
vec4 nativeValue116=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r4).xyzx)).xyz)));r2.z=nativeValue116.z;
vec4 nativeValue117=log2((r2).zzzz);r2.z=nativeValue117.z;
vec4 nativeValue118=((r2).zzzz)*((C_cb13[4]).yyyy);r2.z=nativeValue118.z;
vec4 nativeValue119=exp2((r2).zzzz);r2.z=nativeValue119.z;
vec4 nativeValue120=sourceSat(fma((r2).yyyy,(C_cb13[4]).xxxx,(r2).zzzz));r2.y=nativeValue120.y;
vec4 nativeValue121=((r3).wwww)*((r2).yyyy);r2.y=nativeValue121.y;
vec4 nativeValue122=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r2.x=nativeValue122.x;
vec4 nativeValue123=((r4).wwww)*((r0).zzzz);r0.z=nativeValue123.z;
vec4 nativeValue124=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.z=nativeValue124.z;
vec4 nativeValue125=((r6).wwww)*((r0).yyyy);r0.y=nativeValue125.y;
vec4 nativeValue126=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r2.x=nativeValue126.x;
vec4 nativeValue127=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r2).xxxx);r0.y=nativeValue127.y;
vec4 nativeValue128=fma((r0).yyyy,(r6).xyzx,(r5).yzwy);r2.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r0).zzzz,(r6).xyzx,(r5).yzwy);r3.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r0).xxxx)*((r3).xyzx);r0.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r0).wwww)*((C_cb0[28]).xxxx);r0.w=nativeValue132.w;
vec4 nativeValue133=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r2).wwww)*((r2).xyzx);r2.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r2).wwww)*((r0).xyzx);r0.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r2).xyzx)*((C_cb0[29]).xxxx);r2.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r0).xyzx)*((C_cb0[29]).yyyy);r0.xyz=nativeValue138.xyz;
vec4 nativeValue139=uintBitsToFloat(sourceLoad_t3(floatBitsToUint((r1).xyzw)).xzwy);r0.w=nativeValue139.w;
vec4 nativeValue140=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue140.w;
vec4 nativeValue141=((r0).wwww)*(uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x3d000000u,0x3d000000u)));r0.w=nativeValue141.w;
vec4 nativeValue142=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue142.w;
vec4 nativeValue143=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.w=nativeValue143.w;
vec4 nativeValue144=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue144.w;
vec4 nativeValue145=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue145.w;
vec4 nativeValue146=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue147.xyz;
}else{
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue148.xyz;
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue149.xyz;
}
vec4 nativeValue150=(r1).xyzx;o0.xyz=nativeValue150.xyz;
vec4 nativeValue151=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue151.w;
vec4 nativeValue152=(r0).xyzx;o1.xyz=nativeValue152.xyz;
vec4 nativeValue153=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue153.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
