#version 430
uniform vec4 C_cb0[38];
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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[31]).xxxx,(C_cb0[31]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[24]).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[23]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[25]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[26]).xyzx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).xyzx,(C_cb0[14]).xyzx,(C_cb0[15]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=texture(C_t3_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(-((C_cb0[16]).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(C_cb0[13]).xxxx,(r4).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r5).xyzx,(C_cb0[17]).xyzx,(C_cb0[18]).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t3_s1,((r5).xyzx).xyz).yzwx;r2.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r2).wwww,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r2.w=nativeValue26.w;
vec4 nativeValue27=fma((r4).xyzx,(C_cb0[20]).xyzx,(C_cb0[21]).xyzx);r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=texture(C_t3_s2,((r4).xyzx).xyz).yzwx;r3.w=nativeValue28.w;
vec4 nativeValue29=((r2).wwww)+(-((r3).wwww));r2.w=nativeValue29.w;
vec4 nativeValue30=(-(abs((r2).wwww)))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue30.w;
vec4 nativeValue31=sourceSat(fma((r2).wwww,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).wwww)+((C_cb0[12]).xyzx);r4.xyz=nativeValue32.xyz;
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
vec4 nativeValue50=((r0).xxxx)*((C_cb0[37]).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=exp2((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=sourceSat(fma((C_cb0[8]).yyyy,(r0).wwww,(C_cb0[8]).xxxx));r0.z=nativeValue53.z;
vec4 nativeValue54=fma((C_cb0[9]).xxyz,(C_cb0[10]).xxxx,-((C_cb0[11]).xxyz));r5.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r0).zzzz,(r5).yyzw,(C_cb0[11]).xxyz);r5.yzw=nativeValue55.yzw;
vec4 nativeValue56=sourceSat(fma((C_cb0[27]).yyyy,(r0).wwww,(C_cb0[27]).xxxx));r0.z=nativeValue56.z;
vec4 nativeValue57=fma((C_cb0[28]).xyzx,(C_cb0[29]).xxxx,-((C_cb0[30]).xyzx));r6.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r0).zzzz,(r6).xyzx,(C_cb0[30]).xyzx);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue59.z;
vec4 nativeValue60=inversesqrt((r0).zzzz);r0.z=nativeValue60.z;
vec4 nativeValue61=((r0).zzzz)*((r2).xyzx);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r2.w=nativeValue62.w;
vec4 nativeValue63=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r3.w=nativeValue63.w;
vec4 nativeValue64=((r2).wwww)+((r3).wwww);r3.w=nativeValue64.w;
vec4 nativeValue65=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue65.w;
vec4 nativeValue66=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue67.z;
vec4 nativeValue68=inversesqrt((r0).zzzz);r0.z=nativeValue68.z;
vec4 nativeValue69=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue70.z;
vec4 nativeValue71=vec4(dot(((r1).xyzx).xyz,(-((r7).xyzx)).xyz));r4.w=nativeValue71.w;
vec4 nativeValue72=(abs((r4).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.w=nativeValue72.w;
vec4 nativeValue73=sourceSat(vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue73.x;
vec4 nativeValue74=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r8.x=nativeValue74.x;
vec4 nativeValue75=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue75.y;
vec4 nativeValue76=((r0).yyyy)*((r0).yyyy);r2.y=nativeValue76.y;
vec4 nativeValue77=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue77.y;
vec4 nativeValue78=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue78.z;
vec4 nativeValue79=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r5.x=nativeValue79.x;
vec4 nativeValue80=((r2).zzzz)*((r2).zzzz);r6.w=nativeValue80.w;
vec4 nativeValue81=((r6).wwww)*((r6).wwww);r6.w=nativeValue81.w;
vec4 nativeValue82=((r2).zzzz)*((r6).wwww);r7.w=nativeValue82.w;
vec4 nativeValue83=fma(-((r2).zzzz),(r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue83.z;
vec4 nativeValue84=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r5).xxxx);r5.x=nativeValue84.x;
vec4 nativeValue85=fma((r5).xxxx,(r7).wwww,(r2).zzzz);r2.z=nativeValue85.z;
vec4 nativeValue86=sourceSat((r8).xxxx);r8.x=nativeValue86.x;
vec4 nativeValue87=fma(-((r4).wwww),(r2).yyyy,(r4).wwww);r5.x=nativeValue87.x;
vec4 nativeValue88=fma((r5).xxxx,(r4).wwww,(r2).yyyy);r5.x=nativeValue88.x;
vec4 nativeValue89=sqrt((r5).xxxx);r5.x=nativeValue89.x;
vec4 nativeValue90=((r2).wwww)+((r5).xxxx);r5.x=nativeValue90.x;
vec4 nativeValue91=fma(-((r2).wwww),(r2).yyyy,(r2).wwww);r6.w=nativeValue91.w;
vec4 nativeValue92=fma((r6).wwww,(r2).wwww,(r2).yyyy);r6.w=nativeValue92.w;
vec4 nativeValue93=sqrt((r6).wwww);r6.w=nativeValue93.w;
vec4 nativeValue94=((r4).wwww)+((r6).wwww);r6.w=nativeValue94.w;
vec4 nativeValue95=((r5).xxxx)+((r6).wwww);r5.x=nativeValue95.x;
vec4 nativeValue96=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r5).xxxx);r5.x=nativeValue96.x;
vec4 nativeValue97=((r8).xxxx)+((r5).xxxx);r5.x=nativeValue97.x;
vec4 nativeValue98=sourceMin((r5).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue98.x;
vec4 nativeValue99=fma((r0).zzzz,(r2).yyyy,-((r0).zzzz));r6.w=nativeValue99.w;
vec4 nativeValue100=fma((r6).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue100.z;
vec4 nativeValue101=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue101.z;
vec4 nativeValue102=((r2).yyyy)/((r0).zzzz);r0.z=nativeValue102.z;
vec4 nativeValue103=((r0).zzzz)*((r2).zzzz);r0.z=nativeValue103.z;
vec4 nativeValue104=((r5).xxxx)*((r0).zzzz);r0.z=nativeValue104.z;
vec4 nativeValue105=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue105.x;
vec4 nativeValue106=vec4(dot(((r2).xxxx).xy,((r0).yyyy).xy));r0.y=nativeValue106.y;
vec4 nativeValue107=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue107.x;
vec4 nativeValue108=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue108.y;
vec4 nativeValue109=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue109.y;
vec4 nativeValue110=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue110.y;
vec4 nativeValue111=((r2).yyyy)*((r2).xxxx);r2.x=nativeValue111.x;
vec4 nativeValue112=fma((r0).yyyy,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue112.x;
vec4 nativeValue113=(-((r4).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue113.y;
vec4 nativeValue114=((r2).yyyy)*((r2).yyyy);r2.z=nativeValue114.z;
vec4 nativeValue115=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue115.z;
vec4 nativeValue116=((r2).zzzz)*((r2).yyyy);r2.y=nativeValue116.y;
vec4 nativeValue117=fma((r0).yyyy,(r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue117.y;
vec4 nativeValue118=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue118.y;
vec4 nativeValue119=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r2.x=nativeValue119.x;
vec4 nativeValue120=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue120.x;
vec4 nativeValue121=vec4(dot((-((r7).xyzx)).xyz,(-((r7).xyzx)).xyz));r1.y=nativeValue121.y;
vec4 nativeValue122=inversesqrt((r1).yyyy);r1.y=nativeValue122.y;
vec4 nativeValue123=((r1).yyyy)*(-((r7).xyzx));r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r7).xyzx)).xyz)));r1.y=nativeValue124.y;
vec4 nativeValue125=log2((r1).yyyy);r1.y=nativeValue125.y;
vec4 nativeValue126=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue126.y;
vec4 nativeValue127=exp2((r1).yyyy);r1.y=nativeValue127.y;
vec4 nativeValue128=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue128.x;
vec4 nativeValue129=((r1).wwww)*((r1).xxxx);r1.x=nativeValue129.x;
vec4 nativeValue130=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint((r2).xxxx)));r1.x=nativeValue130.x;
vec4 nativeValue131=((r2).wwww)*((r0).zzzz);r0.z=nativeValue131.z;
vec4 nativeValue132=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.z=nativeValue132.z;
vec4 nativeValue133=((r3).wwww)*((r0).yyyy);r0.y=nativeValue133.y;
vec4 nativeValue134=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.x=nativeValue134.x;
vec4 nativeValue135=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).xxxx);r0.y=nativeValue135.y;
vec4 nativeValue136=fma((r0).yyyy,(r6).xyzx,(r5).yzwy);r1.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r0).zzzz,(r6).xyzx,(r5).yzwy);r2.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r0).xxxx)*((r1).xyzx);r1.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r0).xxxx)*((r2).xyzx);r0.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r0).wwww)*((C_cb0[34]).xxxx);r0.w=nativeValue140.w;
vec4 nativeValue141=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r4).xyzx)*((r1).xyzx);r1.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r1).xyzx)*((C_cb0[35]).xxxx);r1.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r0).xyzx)*((C_cb0[35]).yyyy);r0.xyz=nativeValue146.xyz;
}else{
vec4 nativeValue147=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue148.xyz;
}
vec4 nativeValue149=(r1).xyzx;o0.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue150.w;
vec4 nativeValue151=(r0).xyzx;o1.xyz=nativeValue151.xyz;
vec4 nativeValue152=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue152.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
