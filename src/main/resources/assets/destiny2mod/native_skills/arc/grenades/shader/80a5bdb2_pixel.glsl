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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[31]).xxxx,(C_cb0[31]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=((r2).yyyy)*((C_cb0[26]).xyzx);r4.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb0[25]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((C_cb0[27]).xyzx,(r2).zzzz,(r4).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).xyzx)+((C_cb0[28]).xyzx);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r4).xyzx,(C_cb0[16]).xyzx,(C_cb0[17]).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=texture(C_t3_s1,((r5).xyzx).xyz).xyzw;r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xyzx)+(-((C_cb0[18]).xyzx));r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r5).xyzx,(C_cb0[15]).xxxx,(r4).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r5).xyzx,(C_cb0[19]).xyzx,(C_cb0[20]).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t3_s1,((r5).xyzx).xyz).yzwx;r2.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r2).wwww,(C_cb0[21]).xxxx,(C_cb0[21]).yyyy));r2.w=nativeValue26.w;
vec4 nativeValue27=fma((r4).xyzx,(C_cb0[22]).xyzx,(C_cb0[23]).xyzx);r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=texture(C_t3_s2,((r4).xyzx).xyz).yzwx;r3.w=nativeValue28.w;
vec4 nativeValue29=((r2).wwww)+(-((r3).wwww));r2.w=nativeValue29.w;
vec4 nativeValue30=(-(abs((r2).wwww)))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue30.w;
vec4 nativeValue31=sourceSat(fma((r2).wwww,(C_cb0[24]).xxxx,(C_cb0[24]).yyyy));r2.w=nativeValue31.w;
vec4 nativeValue32=((r2).wwww)+((C_cb0[14]).xyzx);r4.xyz=nativeValue32.xyz;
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
vec4 nativeValue53=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue53.z;
vec4 nativeValue54=inversesqrt((r0).zzzz);r0.z=nativeValue54.z;
vec4 nativeValue55=((r0).zzzz)*((r2).xxyz);r5.yzw=nativeValue55.yzw;
vec4 nativeValue56=vec4(dot(((r1).xyzx).xyz,(-((r5).yzwy)).xyz));r2.w=nativeValue56.w;
vec4 nativeValue57=((r2).wwww)+((r2).wwww);r3.w=nativeValue57.w;
vec4 nativeValue58=fma((r1).xyzx,(r3).wwww,(r5).yzwy);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r2).xyzx))+((C_cb0[9]).xyzx);r7.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((r7).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue60.w;
vec4 nativeValue61=fma((r3).wwww,(r6).xyzx,-((r7).xyzx));r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue62.w;
vec4 nativeValue63=sqrt((r3).wwww);r3.w=nativeValue63.w;
vec4 nativeValue64=sourceSat(((C_cb0[8]).xxxx)/((r3).wwww));r3.w=nativeValue64.w;
vec4 nativeValue65=fma((r6).xyzx,(r3).wwww,(r7).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue66.w;
vec4 nativeValue67=sqrt((r3).wwww);r3.w=nativeValue67.w;
vec4 nativeValue68=((r6).xyzx)/((r3).wwww);r6.xyz=nativeValue68.xyz;
vec4 nativeValue69=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue69.w;
vec4 nativeValue70=sourceMax((r4).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r4.w=nativeValue70.w;
vec4 nativeValue71=((C_cb0[8]).xxxx)/((r3).wwww);r3.w=nativeValue71.w;
vec4 nativeValue72=sourceSat(((r3).wwww)+((r3).wwww));r3.w=nativeValue72.w;
vec4 nativeValue73=((r4).wwww)/((r3).wwww);r3.w=nativeValue73.w;
vec4 nativeValue74=((r4).wwww)+((r3).wwww);r3.w=nativeValue74.w;
vec4 nativeValue75=((r3).wwww)*((r3).wwww);r3.w=nativeValue75.w;
vec4 nativeValue76=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue76.w;
vec4 nativeValue77=sourceSat(fma((C_cb0[10]).yyyy,(r0).wwww,(C_cb0[10]).xxxx));r4.w=nativeValue77.w;
vec4 nativeValue78=fma((C_cb0[11]).xyzx,(C_cb0[12]).xxxx,-((C_cb0[13]).xyzx));r7.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r4).wwww,(r7).xyzx,(C_cb0[13]).xyzx);r7.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb0[11]).xyzx,(C_cb0[29]).xxxx,-((C_cb0[30]).xyzx));r8.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r4).wwww,(r8).xyzx,(C_cb0[30]).xyzx);r8.xyz=nativeValue81.xyz;
vec4 nativeValue82=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r4.w=nativeValue82.w;
vec4 nativeValue83=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.w=nativeValue83.w;
vec4 nativeValue84=((r4).wwww)+((r6).wwww);r6.w=nativeValue84.w;
vec4 nativeValue85=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue85.w;
vec4 nativeValue86=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r7.w=nativeValue87.w;
vec4 nativeValue88=inversesqrt((r7).wwww);r7.w=nativeValue88.w;
vec4 nativeValue89=((r7).wwww)*((r9).xyzx);r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=(abs((r2).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue90.w;
vec4 nativeValue91=sourceSat(vec4(dot(((r3).xyzx).xyz,((r9).xyzx).xyz)));r7.w=nativeValue91.w;
vec4 nativeValue92=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r9.x=nativeValue92.x;
vec4 nativeValue93=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue93.y;
vec4 nativeValue94=((r7).wwww)*((r7).wwww);r7.w=nativeValue94.w;
vec4 nativeValue95=vec4(dot(((r7).wwww).xy,((r0).yyyy).xy));r7.w=nativeValue95.w;
vec4 nativeValue96=(-((r4).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue96.w;
vec4 nativeValue97=((r7).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.w=nativeValue97.w;
vec4 nativeValue98=((r4).wwww)*((r4).wwww);r8.w=nativeValue98.w;
vec4 nativeValue99=((r8).wwww)*((r8).wwww);r8.w=nativeValue99.w;
vec4 nativeValue100=((r4).wwww)*((r8).wwww);r4.w=nativeValue100.w;
vec4 nativeValue101=fma((r7).wwww,(r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue101.w;
vec4 nativeValue102=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue102.w;
vec4 nativeValue103=((r8).wwww)*((r8).wwww);r9.y=nativeValue103.y;
vec4 nativeValue104=((r9).yyyy)*((r9).yyyy);r9.y=nativeValue104.y;
vec4 nativeValue105=((r8).wwww)*((r9).yyyy);r8.w=nativeValue105.w;
vec4 nativeValue106=fma((r7).wwww,(r8).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue106.w;
vec4 nativeValue107=((r4).wwww)*((r7).wwww);r4.w=nativeValue107.w;
vec4 nativeValue108=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r7.w=nativeValue108.w;
vec4 nativeValue109=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r8.w=nativeValue109.w;
vec4 nativeValue110=vec4(dot((-((r5).yzwy)).xyz,(-((r5).yzwy)).xyz));r9.y=nativeValue110.y;
vec4 nativeValue111=inversesqrt((r9).yyyy);r9.y=nativeValue111.y;
vec4 nativeValue112=(-((r5).yyzw))*((r9).yyyy);r5.yzw=nativeValue112.yzw;
vec4 nativeValue113=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).yzwy)).xyz)));r3.x=nativeValue113.x;
vec4 nativeValue114=log2((r3).xxxx);r3.x=nativeValue114.x;
vec4 nativeValue115=((r3).xxxx)*((C_cb13[4]).yyyy);r3.x=nativeValue115.x;
vec4 nativeValue116=exp2((r3).xxxx);r3.x=nativeValue116.x;
vec4 nativeValue117=sourceSat(fma((r8).wwww,(C_cb13[4]).xxxx,(r3).xxxx));r3.x=nativeValue117.x;
vec4 nativeValue118=((r1).wwww)*((r3).xxxx);r1.w=nativeValue118.w;
vec4 nativeValue119=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).wwww)));r1.w=nativeValue119.w;
vec4 nativeValue120=((r6).wwww)*((r4).wwww);r3.x=nativeValue120.x;
vec4 nativeValue121=((r1).wwww)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.w=nativeValue121.w;
vec4 nativeValue122=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).wwww);r1.w=nativeValue122.w;
vec4 nativeValue123=fma((r1).wwww,(r8).xyzx,(r7).xyzx);r3.xyz=nativeValue123.xyz;
vec4 nativeValue124=sourceSat(vec4(dot(((r1).xyzx).xyz,((r6).xyzx).xyz)));r1.w=nativeValue124.w;
vec4 nativeValue125=fma(-((r2).xyzx),(r0).zzzz,(r6).xyzx);r2.xyz=nativeValue125.xyz;
vec4 nativeValue126=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue126.z;
vec4 nativeValue127=inversesqrt((r0).zzzz);r0.z=nativeValue127.z;
vec4 nativeValue128=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue129.z;
vec4 nativeValue130=sourceSat(vec4(dot(((r6).xyzx).xyz,((r2).xyzx).xyz)));r1.x=nativeValue130.x;
vec4 nativeValue131=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue131.y;
vec4 nativeValue132=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue132.y;
vec4 nativeValue133=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue133.x;
vec4 nativeValue134=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r1.y=nativeValue134.y;
vec4 nativeValue135=((r1).xxxx)*((r1).xxxx);r1.z=nativeValue135.z;
vec4 nativeValue136=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue136.z;
vec4 nativeValue137=((r1).zzzz)*((r1).xxxx);r2.x=nativeValue137.x;
vec4 nativeValue138=fma(-((r1).xxxx),(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue138.x;
vec4 nativeValue139=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue139.y;
vec4 nativeValue140=fma((r1).yyyy,(r2).xxxx,(r1).xxxx);r1.x=nativeValue140.x;
vec4 nativeValue141=sourceSat((r9).xxxx);r9.x=nativeValue141.x;
vec4 nativeValue142=fma(-((r2).wwww),(r0).yyyy,(r2).wwww);r1.y=nativeValue142.y;
vec4 nativeValue143=fma((r1).yyyy,(r2).wwww,(r0).yyyy);r1.y=nativeValue143.y;
vec4 nativeValue144=sqrt((r1).yyyy);r1.y=nativeValue144.y;
vec4 nativeValue145=((r1).yyyy)+((r1).wwww);r1.y=nativeValue145.y;
vec4 nativeValue146=fma(-((r1).wwww),(r0).yyyy,(r1).wwww);r1.z=nativeValue146.z;
vec4 nativeValue147=fma((r1).zzzz,(r1).wwww,(r0).yyyy);r1.z=nativeValue147.z;
vec4 nativeValue148=sqrt((r1).zzzz);r1.z=nativeValue148.z;
vec4 nativeValue149=((r1).zzzz)+((r2).wwww);r1.z=nativeValue149.z;
vec4 nativeValue150=((r1).zzzz)+((r1).yyyy);r1.y=nativeValue150.y;
vec4 nativeValue151=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r1).yyyy);r1.y=nativeValue151.y;
vec4 nativeValue152=((r9).xxxx)+((r1).yyyy);r1.y=nativeValue152.y;
vec4 nativeValue153=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue153.y;
vec4 nativeValue154=fma((r0).zzzz,(r0).yyyy,-((r0).zzzz));r1.z=nativeValue154.z;
vec4 nativeValue155=fma((r1).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue155.z;
vec4 nativeValue156=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue156.z;
vec4 nativeValue157=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue157.y;
vec4 nativeValue158=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue158.y;
vec4 nativeValue159=((r1).yyyy)*((r0).yyyy);r0.y=nativeValue159.y;
vec4 nativeValue160=((r1).wwww)*((r0).yyyy);r0.y=nativeValue160.y;
vec4 nativeValue161=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.y=nativeValue161.y;
vec4 nativeValue162=((r8).xyzx)*((r0).yyyy);r1.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r1).xyzx,(r3).wwww,(r7).xyzx);r1.xyz=nativeValue163.xyz;
vec4 nativeValue164=((r0).xxxx)*((r3).xyzx);r2.xyz=nativeValue164.xyz;
vec4 nativeValue165=((r0).xxxx)*((r1).xyzx);r0.xyz=nativeValue165.xyz;
vec4 nativeValue166=((r0).wwww)*((C_cb0[34]).xxxx);r0.w=nativeValue166.w;
vec4 nativeValue167=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue168.xyz;
vec4 nativeValue169=((r4).xyzx)*((r1).xyzx);r1.xyz=nativeValue169.xyz;
vec4 nativeValue170=((r4).xyzx)*((r0).xyzx);r0.xyz=nativeValue170.xyz;
vec4 nativeValue171=((r1).xyzx)*((C_cb0[35]).xxxx);r1.xyz=nativeValue171.xyz;
vec4 nativeValue172=((r0).xyzx)*((C_cb0[35]).yyyy);r0.xyz=nativeValue172.xyz;
}else{
vec4 nativeValue173=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue173.xyz;
vec4 nativeValue174=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue174.xyz;
}
vec4 nativeValue175=(r1).xyzx;o0.xyz=nativeValue175.xyz;
vec4 nativeValue176=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue176.w;
vec4 nativeValue177=(r0).xyzx;o1.xyz=nativeValue177.xyz;
vec4 nativeValue178=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue178.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
