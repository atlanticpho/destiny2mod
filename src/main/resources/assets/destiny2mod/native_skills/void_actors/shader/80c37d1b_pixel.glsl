#version 430
uniform vec4 C_cb0[39];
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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[32]).xxxx,(C_cb0[32]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[25]).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[24]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[26]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[27]).xyzx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).xyzx,(C_cb0[16]).xyzx,(C_cb0[17]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=texture(C_t4_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(-((C_cb0[18]).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(C_cb0[15]).xxxx,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r4).xyzx,(C_cb0[19]).xyzx,(C_cb0[20]).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[22]).xxxx);r2.w=nativeValue25.w;
vec4 nativeAngle26=(r2).wwww;
vec4 nativeValue26=sin(nativeAngle26);r5.x=nativeValue26.x;
vec4 nativeValue27=cos(nativeAngle26);r6.x=nativeValue27.x;
vec4 nativeValue28=vec4(dot(((C_cb0[21]).xyzx).xyz,((C_cb0[21]).xyzx).xyz));r2.w=nativeValue28.w;
vec4 nativeValue29=inversesqrt((r2).wwww);r2.w=nativeValue29.w;
vec4 nativeValue30=((r2).wwww)*((C_cb0[21]).xxyz);r5.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r5).yzwy)*((r5).xxxx);r5.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r4).zzxy)*(-((r5).yyzx));r6.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r4).yzxy,-((r5).zxyz),-((r6).yzwy));r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=vec4(dot(((r4).xyzx).xyz,(-((r5).xyzx)).xyz));r2.w=nativeValue34.w;
vec4 nativeValue35=-((r2).wwww);r7.w=nativeValue35.w;
vec4 nativeValue36=((r4).xyzx)*((r6).xxxx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue37.w;
vec4 nativeValue38=((r4).xyzw)+((r7).xyzw);r4.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r4).yyzx)*((r5).zzxy);r6.yzw=nativeValue39.yzw;
vec4 nativeValue40=fma((r5).yyzx,(r4).zzxy,-((r6).yyzw));r6.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((r6).xxxx,(r4).xyzx,(r6).yzwy);r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r4).wwww,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=texture(C_t3_s1,((r4).xyzx).xyz).yzwx;r2.w=nativeValue43.w;
vec4 nativeValue44=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue44.w;
vec4 nativeValue45=sourceSat(fma((r2).wwww,(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r2.w=nativeValue45.w;
vec4 nativeValue46=((r2).wwww)+((C_cb0[14]).xyzx);r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).wwww)*((r4).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x00000000u)),(r5).xyzx))*0xffffffffu);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r5).yyyy))|(floatBitsToUint((r5).xxxx)));r2.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r5).zzzz))|(floatBitsToUint((r2).wwww)));r2.w=nativeValue50.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue51=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue54.x;
vec4 nativeValue55=sqrt((r0).xxxx);r0.x=nativeValue55.x;
vec4 nativeValue56=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue56.y;
vec4 nativeValue57=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue57.xyz;
vec4 nativeValue58=sourceSat(((r5).yyyy)+((r5).yyyy));r0.x=nativeValue58.x;
vec4 nativeValue59=((r5).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r1.w=nativeValue59.w;
vec4 nativeValue60=sourceSat((r1).wwww);r1.w=nativeValue60.w;
vec4 nativeValue61=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue62.x;
vec4 nativeValue63=log2((r0).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)*((C_cb0[38]).xxxx);r0.x=nativeValue64.x;
vec4 nativeValue65=exp2((r0).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue67.z;
vec4 nativeValue68=inversesqrt((r0).zzzz);r0.z=nativeValue68.z;
vec4 nativeValue69=((r0).zzzz)*((r2).xxyz);r5.yzw=nativeValue69.yzw;
vec4 nativeValue70=vec4(dot(((r1).xyzx).xyz,(-((r5).yzwy)).xyz));r2.w=nativeValue70.w;
vec4 nativeValue71=((r2).wwww)+((r2).wwww);r3.w=nativeValue71.w;
vec4 nativeValue72=fma((r1).xyzx,(r3).wwww,(r5).yzwy);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=(-((r2).xyzx))+((C_cb0[9]).xyzx);r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r7).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue74.w;
vec4 nativeValue75=fma((r3).wwww,(r6).xyzx,-((r7).xyzx));r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue76.w;
vec4 nativeValue77=sqrt((r3).wwww);r3.w=nativeValue77.w;
vec4 nativeValue78=sourceSat(((C_cb0[8]).xxxx)/((r3).wwww));r3.w=nativeValue78.w;
vec4 nativeValue79=fma((r6).xyzx,(r3).wwww,(r7).xyzx);r6.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue80.w;
vec4 nativeValue81=sqrt((r3).wwww);r3.w=nativeValue81.w;
vec4 nativeValue82=((r6).xyzx)/((r3).wwww);r6.xyz=nativeValue82.xyz;
vec4 nativeValue83=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue83.w;
vec4 nativeValue84=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r4.w=nativeValue84.w;
vec4 nativeValue85=((C_cb0[8]).xxxx)/((r3).wwww);r3.w=nativeValue85.w;
vec4 nativeValue86=sourceSat(((r3).wwww)+((r3).wwww));r3.w=nativeValue86.w;
vec4 nativeValue87=((r4).wwww)/((r3).wwww);r3.w=nativeValue87.w;
vec4 nativeValue88=((r4).wwww)+((r3).wwww);r3.w=nativeValue88.w;
vec4 nativeValue89=((r3).wwww)*((r3).wwww);r3.w=nativeValue89.w;
vec4 nativeValue90=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue90.w;
vec4 nativeValue91=sourceSat(fma((C_cb0[10]).yyyy,(r0).wwww,(C_cb0[10]).xxxx));r4.w=nativeValue91.w;
vec4 nativeValue92=fma((C_cb0[11]).xyzx,(C_cb0[12]).xxxx,-((C_cb0[13]).xyzx));r7.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r4).wwww,(r7).xyzx,(C_cb0[13]).xyzx);r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=sourceSat(fma((C_cb0[28]).yyyy,(r0).wwww,(C_cb0[28]).xxxx));r4.w=nativeValue94.w;
vec4 nativeValue95=fma((C_cb0[29]).xyzx,(C_cb0[30]).xxxx,-((C_cb0[31]).xyzx));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r4).wwww,(r8).xyzx,(C_cb0[31]).xyzx);r8.xyz=nativeValue96.xyz;
vec4 nativeValue97=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r4.w=nativeValue97.w;
vec4 nativeValue98=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.w=nativeValue98.w;
vec4 nativeValue99=((r4).wwww)+((r6).wwww);r6.w=nativeValue99.w;
vec4 nativeValue100=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue100.w;
vec4 nativeValue101=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r9.xyz=nativeValue101.xyz;
vec4 nativeValue102=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.w=nativeValue102.w;
vec4 nativeValue103=inversesqrt((r7).wwww);r7.w=nativeValue103.w;
vec4 nativeValue104=((r7).wwww)*((r9).xyzx);r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=(abs((r2).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue105.w;
vec4 nativeValue106=sourceSat(vec4(dot(((r3).xyzx).xyz,((r9).xyzx).xyz)));r7.w=nativeValue106.w;
vec4 nativeValue107=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r9.x=nativeValue107.x;
vec4 nativeValue108=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue108.y;
vec4 nativeValue109=((r7).wwww)*((r7).wwww);r7.w=nativeValue109.w;
vec4 nativeValue110=vec4(dot(((r7).wwww).xy,((r0).yyyy).xy));r7.w=nativeValue110.w;
vec4 nativeValue111=(-((r4).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue111.w;
vec4 nativeValue112=((r7).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.w=nativeValue112.w;
vec4 nativeValue113=((r4).wwww)*((r4).wwww);r8.w=nativeValue113.w;
vec4 nativeValue114=((r8).wwww)*((r8).wwww);r8.w=nativeValue114.w;
vec4 nativeValue115=((r4).wwww)*((r8).wwww);r4.w=nativeValue115.w;
vec4 nativeValue116=fma((r7).wwww,(r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue116.w;
vec4 nativeValue117=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue117.w;
vec4 nativeValue118=((r8).wwww)*((r8).wwww);r9.y=nativeValue118.y;
vec4 nativeValue119=((r9).yyyy)*((r9).yyyy);r9.y=nativeValue119.y;
vec4 nativeValue120=((r8).wwww)*((r9).yyyy);r8.w=nativeValue120.w;
vec4 nativeValue121=fma((r7).wwww,(r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue121.w;
vec4 nativeValue122=((r4).wwww)*((r7).wwww);r4.w=nativeValue122.w;
vec4 nativeValue123=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r7.w=nativeValue123.w;
vec4 nativeValue124=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r8.w=nativeValue124.w;
vec4 nativeValue125=vec4(dot((-((r5).yzwy)).xyz,(-((r5).yzwy)).xyz));r9.y=nativeValue125.y;
vec4 nativeValue126=inversesqrt((r9).yyyy);r9.y=nativeValue126.y;
vec4 nativeValue127=(-((r5).yyzw))*((r9).yyyy);r5.yzw=nativeValue127.yzw;
vec4 nativeValue128=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).yzwy)).xyz)));r3.x=nativeValue128.x;
vec4 nativeValue129=log2((r3).xxxx);r3.x=nativeValue129.x;
vec4 nativeValue130=((r3).xxxx)*((C_cb13[4]).yyyy);r3.x=nativeValue130.x;
vec4 nativeValue131=exp2((r3).xxxx);r3.x=nativeValue131.x;
vec4 nativeValue132=sourceSat(fma((r8).wwww,(C_cb13[4]).xxxx,(r3).xxxx));r3.x=nativeValue132.x;
vec4 nativeValue133=((r1).wwww)*((r3).xxxx);r1.w=nativeValue133.w;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).wwww)));r1.w=nativeValue134.w;
vec4 nativeValue135=((r6).wwww)*((r4).wwww);r3.x=nativeValue135.x;
vec4 nativeValue136=((r1).wwww)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.w=nativeValue136.w;
vec4 nativeValue137=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).wwww);r1.w=nativeValue137.w;
vec4 nativeValue138=fma((r1).wwww,(r8).xyzx,(r7).xyzx);r3.xyz=nativeValue138.xyz;
vec4 nativeValue139=sourceSat(vec4(dot(((r1).xyzx).xyz,((r6).xyzx).xyz)));r1.w=nativeValue139.w;
vec4 nativeValue140=fma(-((r2).xyzx),(r0).zzzz,(r6).xyzx);r2.xyz=nativeValue140.xyz;
vec4 nativeValue141=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue141.z;
vec4 nativeValue142=inversesqrt((r0).zzzz);r0.z=nativeValue142.z;
vec4 nativeValue143=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue143.xyz;
vec4 nativeValue144=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue144.z;
vec4 nativeValue145=sourceSat(vec4(dot(((r6).xyzx).xyz,((r2).xyzx).xyz)));r1.x=nativeValue145.x;
vec4 nativeValue146=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue146.y;
vec4 nativeValue147=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue147.y;
vec4 nativeValue148=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue148.x;
vec4 nativeValue149=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r1.y=nativeValue149.y;
vec4 nativeValue150=((r1).xxxx)*((r1).xxxx);r1.z=nativeValue150.z;
vec4 nativeValue151=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue151.z;
vec4 nativeValue152=((r1).zzzz)*((r1).xxxx);r2.x=nativeValue152.x;
vec4 nativeValue153=fma(-((r1).xxxx),(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue153.x;
vec4 nativeValue154=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue154.y;
vec4 nativeValue155=fma((r1).yyyy,(r2).xxxx,(r1).xxxx);r1.x=nativeValue155.x;
vec4 nativeValue156=sourceSat((r9).xxxx);r9.x=nativeValue156.x;
vec4 nativeValue157=fma(-((r2).wwww),(r0).yyyy,(r2).wwww);r1.y=nativeValue157.y;
vec4 nativeValue158=fma((r1).yyyy,(r2).wwww,(r0).yyyy);r1.y=nativeValue158.y;
vec4 nativeValue159=sqrt((r1).yyyy);r1.y=nativeValue159.y;
vec4 nativeValue160=((r1).yyyy)+((r1).wwww);r1.y=nativeValue160.y;
vec4 nativeValue161=fma(-((r1).wwww),(r0).yyyy,(r1).wwww);r1.z=nativeValue161.z;
vec4 nativeValue162=fma((r1).zzzz,(r1).wwww,(r0).yyyy);r1.z=nativeValue162.z;
vec4 nativeValue163=sqrt((r1).zzzz);r1.z=nativeValue163.z;
vec4 nativeValue164=((r1).zzzz)+((r2).wwww);r1.z=nativeValue164.z;
vec4 nativeValue165=((r1).zzzz)+((r1).yyyy);r1.y=nativeValue165.y;
vec4 nativeValue166=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r1).yyyy);r1.y=nativeValue166.y;
vec4 nativeValue167=((r9).xxxx)+((r1).yyyy);r1.y=nativeValue167.y;
vec4 nativeValue168=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue168.y;
vec4 nativeValue169=fma((r0).zzzz,(r0).yyyy,-((r0).zzzz));r1.z=nativeValue169.z;
vec4 nativeValue170=fma((r1).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue170.z;
vec4 nativeValue171=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue171.z;
vec4 nativeValue172=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue172.y;
vec4 nativeValue173=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue173.y;
vec4 nativeValue174=((r1).yyyy)*((r0).yyyy);r0.y=nativeValue174.y;
vec4 nativeValue175=((r1).wwww)*((r0).yyyy);r0.y=nativeValue175.y;
vec4 nativeValue176=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.y=nativeValue176.y;
vec4 nativeValue177=((r8).xyzx)*((r0).yyyy);r1.xyz=nativeValue177.xyz;
vec4 nativeValue178=fma((r1).xyzx,(r3).wwww,(r7).xyzx);r1.xyz=nativeValue178.xyz;
vec4 nativeValue179=((r0).xxxx)*((r3).xyzx);r2.xyz=nativeValue179.xyz;
vec4 nativeValue180=((r0).xxxx)*((r1).xyzx);r0.xyz=nativeValue180.xyz;
vec4 nativeValue181=((r0).wwww)*((C_cb0[35]).xxxx);r0.w=nativeValue181.w;
vec4 nativeValue182=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue182.xyz;
vec4 nativeValue183=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue183.xyz;
vec4 nativeValue184=((r4).xyzx)*((r1).xyzx);r1.xyz=nativeValue184.xyz;
vec4 nativeValue185=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue185.xyz;
vec4 nativeValue186=((r1).xyzx)*((C_cb0[36]).xxxx);r1.xyz=nativeValue186.xyz;
vec4 nativeValue187=((r0).xyzx)*((C_cb0[36]).yyyy);r0.xyz=nativeValue187.xyz;
}else{
vec4 nativeValue188=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue188.xyz;
vec4 nativeValue189=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue189.xyz;
}
vec4 nativeValue190=(r1).xyzx;o0.xyz=nativeValue190.xyz;
vec4 nativeValue191=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue191.w;
vec4 nativeValue192=(r0).xyzx;o1.xyz=nativeValue192.xyz;
vec4 nativeValue193=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue193.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
