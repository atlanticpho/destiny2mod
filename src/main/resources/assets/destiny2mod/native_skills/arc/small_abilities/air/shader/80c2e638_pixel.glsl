#version 430
uniform vec4 C_cb0[33];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t5_s1;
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
vec4 nativeValue15=((r2).yyyy)*((C_cb0[17]).xywx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[16]).xywx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[18]).xywx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[19]).xywx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r4).xyxx)/((r4).zzzz);r4.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r4).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue20.xy;
vec4 nativeValue21=fma((r4).xxxy,(C_cb0[8]).xxxy,(C_cb0[8]).zzzw);r4.zw=nativeValue21.zw;
vec4 nativeValue22=texture(C_t3_s1,((r4).zwzz).xy).zwxy;r4.zw=nativeValue22.zw;
vec4 nativeValue23=((r4).zzzw)+(-((C_cb0[10]).xxxy));r4.zw=nativeValue23.zw;
vec4 nativeValue24=fma((r4).zzzw,(C_cb0[9]).xxxx,(r4).xxxy);r4.zw=nativeValue24.zw;
vec4 nativeValue25=vec4(dot(((C_cb0[11]).xyxx).xy,((r4).zwzz).xy));r2.w=nativeValue25.w;
vec4 nativeValue26=((r2).wwww)+((C_cb0[11]).zzzz);r5.x=nativeValue26.x;
vec4 nativeValue27=vec4(dot(((C_cb0[12]).xyxx).xy,((r4).zwzz).xy));r2.w=nativeValue27.w;
vec4 nativeValue28=((r2).wwww)+((C_cb0[12]).zzzz);r5.y=nativeValue28.y;
vec4 nativeValue29=texture(C_t4_s1,((r5).xyxx).xy).yzwx;r2.w=nativeValue29.w;
vec4 nativeValue30=sourceSat(fma((r2).wwww,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy));r2.w=nativeValue30.w;
vec4 nativeValue31=fma((r4).xyxx,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r4.xy=nativeValue31.xy;
vec4 nativeValue32=texture(C_t5_s1,((r4).xyxx).xy).yzwx;r3.w=nativeValue32.w;
vec4 nativeValue33=sourceSat(fma((r3).wwww,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r3.w=nativeValue33.w;
vec4 nativeValue34=((r2).wwww)*((r3).wwww);r2.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)*((r2).wwww);r3.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r3).wwww))*0xffffffffu);r3.w=nativeValue36.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue37=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue40.x;
vec4 nativeValue41=sqrt((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue42.y;
vec4 nativeValue43=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceSat(((r4).yyyy)+((r4).yyyy));r0.x=nativeValue44.x;
vec4 nativeValue45=((r4).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r1.w=nativeValue45.w;
vec4 nativeValue46=sourceSat((r1).wwww);r1.w=nativeValue46.w;
vec4 nativeValue47=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue48.x;
vec4 nativeValue49=log2((r0).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxxx)*((C_cb0[32]).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=exp2((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((C_cb0[22]).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue53.z;
vec4 nativeValue54=sourceSat(fma(-((r0).zzzz),(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r0.z=nativeValue54.z;
vec4 nativeValue55=log2((r0).zzzz);r0.z=nativeValue55.z;
vec4 nativeValue56=((r0).zzzz)*((C_cb0[23]).zzzz);r0.z=nativeValue56.z;
vec4 nativeValue57=exp2((r0).zzzz);r0.z=nativeValue57.z;
vec4 nativeValue58=sourceSat(fma((C_cb0[20]).yyyy,(r0).wwww,(C_cb0[20]).xxxx));r3.w=nativeValue58.w;
vec4 nativeValue59=fma((C_cb0[21]).xxyz,(C_cb0[24]).xxxx,-((C_cb0[25]).xxyz));r4.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r3).wwww,(r4).yyzw,(C_cb0[25]).xxyz);r4.yzw=nativeValue60.yzw;
vec4 nativeValue61=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r3.w=nativeValue61.w;
vec4 nativeValue62=inversesqrt((r3).wwww);r3.w=nativeValue62.w;
vec4 nativeValue63=((r2).xyzx)*((r3).wwww);r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r5.w=nativeValue64.w;
vec4 nativeValue65=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.x=nativeValue65.x;
vec4 nativeValue66=((r5).wwww)+((r6).xxxx);r6.x=nativeValue66.x;
vec4 nativeValue67=sourceMin((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue67.x;
vec4 nativeValue68=fma(-((r2).xyzx),(r3).wwww,(r3).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r3.w=nativeValue69.w;
vec4 nativeValue70=inversesqrt((r3).wwww);r3.w=nativeValue70.w;
vec4 nativeValue71=((r2).xyzx)*((r3).wwww);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r3.w=nativeValue72.w;
vec4 nativeValue73=vec4(dot(((r1).xyzx).xyz,(-((r5).xyzx)).xyz));r6.y=nativeValue73.y;
vec4 nativeValue74=(abs((r6).yyyy))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.y=nativeValue74.y;
vec4 nativeValue75=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue75.x;
vec4 nativeValue76=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.x=nativeValue76.x;
vec4 nativeValue77=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue77.y;
vec4 nativeValue78=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue78.y;
vec4 nativeValue79=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue79.y;
vec4 nativeValue80=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue80.z;
vec4 nativeValue81=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r4.x=nativeValue81.x;
vec4 nativeValue82=((r2).zzzz)*((r2).zzzz);r6.z=nativeValue82.z;
vec4 nativeValue83=((r6).zzzz)*((r6).zzzz);r6.z=nativeValue83.z;
vec4 nativeValue84=((r2).zzzz)*((r6).zzzz);r6.w=nativeValue84.w;
vec4 nativeValue85=fma(-((r2).zzzz),(r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue85.z;
vec4 nativeValue86=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r4).xxxx);r4.x=nativeValue86.x;
vec4 nativeValue87=fma((r4).xxxx,(r6).wwww,(r2).zzzz);r2.z=nativeValue87.z;
vec4 nativeValue88=sourceSat((r7).xxxx);r7.x=nativeValue88.x;
vec4 nativeValue89=fma(-((r6).yyyy),(r2).yyyy,(r6).yyyy);r4.x=nativeValue89.x;
vec4 nativeValue90=fma((r4).xxxx,(r6).yyyy,(r2).yyyy);r4.x=nativeValue90.x;
vec4 nativeValue91=sqrt((r4).xxxx);r4.x=nativeValue91.x;
vec4 nativeValue92=((r4).xxxx)+((r5).wwww);r4.x=nativeValue92.x;
vec4 nativeValue93=fma(-((r5).wwww),(r2).yyyy,(r5).wwww);r6.z=nativeValue93.z;
vec4 nativeValue94=fma((r6).zzzz,(r5).wwww,(r2).yyyy);r6.z=nativeValue94.z;
vec4 nativeValue95=sqrt((r6).zzzz);r6.z=nativeValue95.z;
vec4 nativeValue96=((r6).zzzz)+((r6).yyyy);r6.z=nativeValue96.z;
vec4 nativeValue97=((r4).xxxx)+((r6).zzzz);r4.x=nativeValue97.x;
vec4 nativeValue98=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r4).xxxx);r4.x=nativeValue98.x;
vec4 nativeValue99=((r7).xxxx)+((r4).xxxx);r4.x=nativeValue99.x;
vec4 nativeValue100=sourceMin((r4).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue100.x;
vec4 nativeValue101=fma((r3).wwww,(r2).yyyy,-((r3).wwww));r6.z=nativeValue101.z;
vec4 nativeValue102=fma((r6).zzzz,(r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue102.w;
vec4 nativeValue103=((r3).wwww)*((r3).wwww);r3.w=nativeValue103.w;
vec4 nativeValue104=((r2).yyyy)/((r3).wwww);r2.y=nativeValue104.y;
vec4 nativeValue105=((r2).yyyy)*((r2).zzzz);r2.y=nativeValue105.y;
vec4 nativeValue106=((r4).xxxx)*((r2).yyyy);r2.y=nativeValue106.y;
vec4 nativeValue107=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue107.x;
vec4 nativeValue108=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue108.y;
vec4 nativeValue109=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue109.x;
vec4 nativeValue110=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue110.y;
vec4 nativeValue111=((r2).xxxx)*((r2).xxxx);r2.z=nativeValue111.z;
vec4 nativeValue112=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue112.z;
vec4 nativeValue113=((r2).zzzz)*((r2).xxxx);r2.x=nativeValue113.x;
vec4 nativeValue114=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue114.x;
vec4 nativeValue115=(-((r6).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue115.z;
vec4 nativeValue116=((r2).zzzz)*((r2).zzzz);r3.w=nativeValue116.w;
vec4 nativeValue117=((r3).wwww)*((r3).wwww);r3.w=nativeValue117.w;
vec4 nativeValue118=((r2).zzzz)*((r3).wwww);r2.z=nativeValue118.z;
vec4 nativeValue119=fma((r0).yyyy,(r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue119.y;
vec4 nativeValue120=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue120.y;
vec4 nativeValue121=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r2.x=nativeValue121.x;
vec4 nativeValue122=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue122.x;
vec4 nativeValue123=vec4(dot((-((r5).xyzx)).xyz,(-((r5).xyzx)).xyz));r1.y=nativeValue123.y;
vec4 nativeValue124=inversesqrt((r1).yyyy);r1.y=nativeValue124.y;
vec4 nativeValue125=((r1).yyyy)*(-((r5).xyzx));r5.xyz=nativeValue125.xyz;
vec4 nativeValue126=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).xyzx)).xyz)));r1.y=nativeValue126.y;
vec4 nativeValue127=log2((r1).yyyy);r1.y=nativeValue127.y;
vec4 nativeValue128=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue128.y;
vec4 nativeValue129=exp2((r1).yyyy);r1.y=nativeValue129.y;
vec4 nativeValue130=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue130.x;
vec4 nativeValue131=((r1).wwww)*((r1).xxxx);r1.x=nativeValue131.x;
vec4 nativeValue132=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint((r2).xxxx)));r1.x=nativeValue132.x;
vec4 nativeValue133=((r5).wwww)*((r2).yyyy);r1.y=nativeValue133.y;
vec4 nativeValue134=((r6).xxxx)*((r0).yyyy);r0.y=nativeValue134.y;
vec4 nativeValue135=((r1).xyxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x00000000u,0x00000000u)));r1.xy=nativeValue135.xy;
vec4 nativeValue136=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).xxxx);r0.y=nativeValue136.y;
vec4 nativeValue137=((r4).yyzw)*((r0).yyyy);r1.xzw=nativeValue137.xzw;
vec4 nativeValue138=((r4).yzwy)*((r1).yyyy);r2.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r0).xxxx)*((r1).xzwx);r1.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r0).zzzz)*((r0).wwww);r0.x=nativeValue141.x;
vec4 nativeValue142=((r0).xxxx)*((C_cb0[29]).xxxx);r0.x=nativeValue142.x;
vec4 nativeValue143=((r0).xxxx)*((r1).xxyz);r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=((r0).xxxx)*((r2).xyzx);r1.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r2).wwww)*((r0).yzwy);r0.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r2).wwww)*((r1).xyzx);r1.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r0).xyzx)*((C_cb0[30]).xxxx);r0.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r1).xyzx)*((C_cb0[30]).yyyy);r1.xyz=nativeValue148.xyz;
}else{
vec4 nativeValue149=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue150.xyz;
}
vec4 nativeValue151=(r0).xyzx;o0.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue152.w;
vec4 nativeValue153=(r1).xyzx;o1.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue154.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
