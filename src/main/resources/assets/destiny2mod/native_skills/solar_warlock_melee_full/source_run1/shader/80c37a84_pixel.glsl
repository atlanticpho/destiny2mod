#version 430
uniform vec4 C_cb0[32];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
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
vec4 nativeValue10=vec4(dot(((C_cb0[7]).xyzw).xyzw,((C_cb0[8]).xyzw).xyzw));r0.z=nativeValue10.z;
vec4 nativeValue11=-((r0).zzzz);r3.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.w=nativeValue12.w;
vec4 nativeValue13=(C_cb0[8]).xyzx;r3.xyz=nativeValue13.xyz;
vec4 nativeValue14=vec4(dot(((r2).xyzw).xyzw,((r3).xyzw).xyzw));r0.z=nativeValue14.z;
vec4 nativeValue15=sourceMax((r0).zzzz,-((C_cb0[9]).xxxx));r0.z=nativeValue15.z;
vec4 nativeValue16=sourceMin((r0).zzzz,(C_cb0[9]).xxxx);r0.z=nativeValue16.z;
vec4 nativeValue17=fma((C_cb0[8]).xyzx,(r0).zzzz,(C_cb0[7]).xyzx);r3.xyz=nativeValue17.xyz;
vec4 nativeValue18=(-((r2).xyzx))+((r3).xyzx);r3.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue19.z;
vec4 nativeValue20=sqrt((r0).zzzz);r0.z=nativeValue20.z;
vec4 nativeValue21=sourceSat(fma((r0).zzzz,(C_cb0[27]).xxxx,(C_cb0[27]).yyyy));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r0).wwww))*0xffffffffu);r2.w=nativeValue23.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue24=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue27.x;
vec4 nativeValue28=sqrt((r0).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue29.y;
vec4 nativeValue30=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceSat(((r4).yyyy)+((r4).yyyy));r0.x=nativeValue31.x;
vec4 nativeValue32=((r4).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r1.w=nativeValue32.w;
vec4 nativeValue33=sourceSat((r1).wwww);r1.w=nativeValue33.w;
vec4 nativeValue34=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue35.x;
vec4 nativeValue36=log2((r0).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)*((C_cb0[31]).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=exp2((r0).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue40.z;
vec4 nativeValue41=inversesqrt((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).zzzz)*((r2).xxyz);r4.yzw=nativeValue42.yzw;
vec4 nativeValue43=vec4(dot(((r1).xyzx).xyz,(-((r4).yzwy)).xyz));r2.w=nativeValue43.w;
vec4 nativeValue44=((r2).wwww)+((r2).wwww);r3.w=nativeValue44.w;
vec4 nativeValue45=fma((r1).xyzx,(r3).wwww,(r4).yzwy);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=(-((r2).xyzx))+((C_cb0[11]).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=vec4(dot(((r5).xyzx).xyz,((C_cb0[10]).xyzx).xyz));r3.w=nativeValue47.w;
vec4 nativeValue48=fma((r3).wwww,(r5).xyzx,-((C_cb0[10]).xyzx));r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r7).xyzx).xyz,((r6).xyzx).xyz));r5.w=nativeValue49.w;
vec4 nativeValue50=fma(-((r3).wwww),(r3).wwww,(C_cb0[13]).xxxx);r3.w=nativeValue50.w;
vec4 nativeValue51=sourceSat(((r5).wwww)/((r3).wwww));r3.w=nativeValue51.w;
vec4 nativeValue52=fma((r3).wwww,(C_cb0[10]).xyzx,(r6).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((r6).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue53.w;
vec4 nativeValue54=fma((r3).wwww,(r5).xyzx,-((r6).xyzx));r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue55.w;
vec4 nativeValue56=sqrt((r3).wwww);r3.w=nativeValue56.w;
vec4 nativeValue57=sourceSat(((C_cb0[14]).xxxx)/((r3).wwww));r3.w=nativeValue57.w;
vec4 nativeValue58=fma((r5).xyzx,(r3).wwww,(r6).xyzx);r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue59.w;
vec4 nativeValue60=sqrt((r3).wwww);r3.w=nativeValue60.w;
vec4 nativeValue61=((r5).xyzx)/((r3).wwww);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue62.w;
vec4 nativeValue63=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r5.w=nativeValue63.w;
vec4 nativeValue64=((C_cb0[14]).xxxx)/((r3).wwww);r3.w=nativeValue64.w;
vec4 nativeValue65=sourceSat(((r3).wwww)+((r3).wwww));r3.w=nativeValue65.w;
vec4 nativeValue66=((r5).wwww)/((r3).wwww);r3.w=nativeValue66.w;
vec4 nativeValue67=((r5).wwww)+((r3).wwww);r3.w=nativeValue67.w;
vec4 nativeValue68=((r3).wwww)*((r3).wwww);r3.w=nativeValue68.w;
vec4 nativeValue69=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue69.w;
vec4 nativeValue70=sourceSat(fma((C_cb0[18]).yyyy,(r0).wwww,(C_cb0[18]).xxxx));r5.w=nativeValue70.w;
vec4 nativeValue71=fma((C_cb0[19]).xyzx,(C_cb0[25]).xxxx,-((C_cb0[26]).xyzx));r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r5).wwww,(r6).xyzx,(C_cb0[26]).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r5.w=nativeValue73.w;
vec4 nativeValue74=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.w=nativeValue74.w;
vec4 nativeValue75=((r5).wwww)+((r6).wwww);r6.w=nativeValue75.w;
vec4 nativeValue76=sourceMin((r6).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue76.w;
vec4 nativeValue77=fma(-((r2).xyzx),(r0).zzzz,(r3).xyzx);r7.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r7.w=nativeValue78.w;
vec4 nativeValue79=inversesqrt((r7).wwww);r7.w=nativeValue79.w;
vec4 nativeValue80=((r7).wwww)*((r7).xyzx);r7.xyz=nativeValue80.xyz;
vec4 nativeValue81=(abs((r2).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue81.w;
vec4 nativeValue82=sourceSat(vec4(dot(((r3).xyzx).xyz,((r7).xyzx).xyz)));r7.x=nativeValue82.x;
vec4 nativeValue83=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r8.x=nativeValue83.x;
vec4 nativeValue84=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue84.y;
vec4 nativeValue85=((r7).xxxx)*((r7).xxxx);r7.x=nativeValue85.x;
vec4 nativeValue86=vec4(dot(((r7).xxxx).xy,((r0).yyyy).xy));r7.x=nativeValue86.x;
vec4 nativeValue87=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue87.w;
vec4 nativeValue88=((r7).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.x=nativeValue88.x;
vec4 nativeValue89=((r5).wwww)*((r5).wwww);r7.y=nativeValue89.y;
vec4 nativeValue90=((r7).yyyy)*((r7).yyyy);r7.y=nativeValue90.y;
vec4 nativeValue91=((r5).wwww)*((r7).yyyy);r5.w=nativeValue91.w;
vec4 nativeValue92=fma((r7).xxxx,(r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue92.w;
vec4 nativeValue93=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.y=nativeValue93.y;
vec4 nativeValue94=((r7).yyyy)*((r7).yyyy);r7.z=nativeValue94.z;
vec4 nativeValue95=((r7).zzzz)*((r7).zzzz);r7.z=nativeValue95.z;
vec4 nativeValue96=((r7).zzzz)*((r7).yyyy);r7.y=nativeValue96.y;
vec4 nativeValue97=fma((r7).xxxx,(r7).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue97.x;
vec4 nativeValue98=((r5).wwww)*((r7).xxxx);r5.w=nativeValue98.w;
vec4 nativeValue99=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r7.x=nativeValue99.x;
vec4 nativeValue100=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r7.y=nativeValue100.y;
vec4 nativeValue101=vec4(dot((-((r4).yzwy)).xyz,(-((r4).yzwy)).xyz));r7.z=nativeValue101.z;
vec4 nativeValue102=inversesqrt((r7).zzzz);r7.z=nativeValue102.z;
vec4 nativeValue103=(-((r4).yyzw))*((r7).zzzz);r4.yzw=nativeValue103.yzw;
vec4 nativeValue104=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r4).yzwy)).xyz)));r3.x=nativeValue104.x;
vec4 nativeValue105=log2((r3).xxxx);r3.x=nativeValue105.x;
vec4 nativeValue106=((r3).xxxx)*((C_cb13[4]).yyyy);r3.x=nativeValue106.x;
vec4 nativeValue107=exp2((r3).xxxx);r3.x=nativeValue107.x;
vec4 nativeValue108=sourceSat(fma((r7).yyyy,(C_cb13[4]).xxxx,(r3).xxxx));r3.x=nativeValue108.x;
vec4 nativeValue109=((r1).wwww)*((r3).xxxx);r1.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).xxxx)));r1.w=nativeValue110.w;
vec4 nativeValue111=((r6).wwww)*((r5).wwww);r3.x=nativeValue111.x;
vec4 nativeValue112=((r1).wwww)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.w=nativeValue112.w;
vec4 nativeValue113=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).wwww);r1.w=nativeValue113.w;
vec4 nativeValue114=((r6).xyzx)*((r1).wwww);r3.xyz=nativeValue114.xyz;
vec4 nativeValue115=sourceSat(vec4(dot(((r1).xyzx).xyz,((r5).xyzx).xyz)));r1.w=nativeValue115.w;
vec4 nativeValue116=fma(-((r2).xyzx),(r0).zzzz,(r5).xyzx);r2.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue117.z;
vec4 nativeValue118=inversesqrt((r0).zzzz);r0.z=nativeValue118.z;
vec4 nativeValue119=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue120.z;
vec4 nativeValue121=sourceSat(vec4(dot(((r5).xyzx).xyz,((r2).xyzx).xyz)));r1.x=nativeValue121.x;
vec4 nativeValue122=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue122.y;
vec4 nativeValue123=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue123.y;
vec4 nativeValue124=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue124.x;
vec4 nativeValue125=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r1.y=nativeValue125.y;
vec4 nativeValue126=((r1).xxxx)*((r1).xxxx);r1.z=nativeValue126.z;
vec4 nativeValue127=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue127.z;
vec4 nativeValue128=((r1).zzzz)*((r1).xxxx);r2.x=nativeValue128.x;
vec4 nativeValue129=fma(-((r1).xxxx),(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue129.x;
vec4 nativeValue130=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue130.y;
vec4 nativeValue131=fma((r1).yyyy,(r2).xxxx,(r1).xxxx);r1.x=nativeValue131.x;
vec4 nativeValue132=sourceSat((r8).xxxx);r8.x=nativeValue132.x;
vec4 nativeValue133=fma(-((r2).wwww),(r0).yyyy,(r2).wwww);r1.y=nativeValue133.y;
vec4 nativeValue134=fma((r1).yyyy,(r2).wwww,(r0).yyyy);r1.y=nativeValue134.y;
vec4 nativeValue135=sqrt((r1).yyyy);r1.y=nativeValue135.y;
vec4 nativeValue136=((r1).yyyy)+((r1).wwww);r1.y=nativeValue136.y;
vec4 nativeValue137=fma(-((r1).wwww),(r0).yyyy,(r1).wwww);r1.z=nativeValue137.z;
vec4 nativeValue138=fma((r1).zzzz,(r1).wwww,(r0).yyyy);r1.z=nativeValue138.z;
vec4 nativeValue139=sqrt((r1).zzzz);r1.z=nativeValue139.z;
vec4 nativeValue140=((r1).zzzz)+((r2).wwww);r1.z=nativeValue140.z;
vec4 nativeValue141=((r1).zzzz)+((r1).yyyy);r1.y=nativeValue141.y;
vec4 nativeValue142=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r1).yyyy);r1.y=nativeValue142.y;
vec4 nativeValue143=((r8).xxxx)+((r1).yyyy);r1.y=nativeValue143.y;
vec4 nativeValue144=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue144.y;
vec4 nativeValue145=fma((r0).zzzz,(r0).yyyy,-((r0).zzzz));r1.z=nativeValue145.z;
vec4 nativeValue146=fma((r1).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue146.z;
vec4 nativeValue147=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue147.z;
vec4 nativeValue148=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue148.y;
vec4 nativeValue149=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue149.y;
vec4 nativeValue150=((r1).yyyy)*((r0).yyyy);r0.y=nativeValue150.y;
vec4 nativeValue151=((r1).wwww)*((r0).yyyy);r0.y=nativeValue151.y;
vec4 nativeValue152=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.y=nativeValue152.y;
vec4 nativeValue153=((r6).xyzx)*((r0).yyyy);r1.xyz=nativeValue153.xyz;
vec4 nativeValue154=((r3).wwww)*((r1).xyzx);r1.xyz=nativeValue154.xyz;
vec4 nativeValue155=((r0).xxxx)*((r3).xyzx);r2.xyz=nativeValue155.xyz;
vec4 nativeValue156=((r0).xxxx)*((r1).xyzx);r0.xyz=nativeValue156.xyz;
vec4 nativeValue157=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue157.xyz;
vec4 nativeValue158=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue158.xyz;
vec4 nativeValue159=((r1).xyzx)*((C_cb0[29]).xxxx);r1.xyz=nativeValue159.xyz;
vec4 nativeValue160=((r0).xyzx)*((C_cb0[29]).yyyy);r0.xyz=nativeValue160.xyz;
}else{
vec4 nativeValue161=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue161.xyz;
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue162.xyz;
}
vec4 nativeValue163=(r1).xyzx;o0.xyz=nativeValue163.xyz;
vec4 nativeValue164=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue164.w;
vec4 nativeValue165=(r0).xyzx;o1.xyz=nativeValue165.xyz;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue166.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
