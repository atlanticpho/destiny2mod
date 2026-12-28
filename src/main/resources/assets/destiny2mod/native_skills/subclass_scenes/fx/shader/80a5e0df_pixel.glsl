#version 430
uniform vec4 C_cb0[23];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[13];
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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r0).wwww))*0xffffffffu);r2.w=nativeValue15.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue16=sourceLoad_t0(floatBitsToUint((r1).xyww)).xyzw;r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.x=nativeValue19.x;
vec4 nativeValue20=sqrt((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=((r4).xyzx)/((r0).xxxx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=sourceSat(((r5).yyyy)+((r5).yyyy));r0.x=nativeValue23.x;
vec4 nativeValue24=((r5).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r2.w=nativeValue24.w;
vec4 nativeValue25=sourceSat((r2).wwww);r2.w=nativeValue25.w;
vec4 nativeValue26=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue27.x;
vec4 nativeValue28=log2((r0).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).xxxx)*((C_cb0[22]).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=exp2((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue32.z;
vec4 nativeValue33=inversesqrt((r0).zzzz);r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)*((r2).xxyz);r5.yzw=nativeValue34.yzw;
vec4 nativeValue35=vec4(dot(((r4).xyzx).xyz,(-((r5).yzwy)).xyz));r3.w=nativeValue35.w;
vec4 nativeValue36=((r3).wwww)+((r3).wwww);r4.w=nativeValue36.w;
vec4 nativeValue37=fma((r4).xyzx,(r4).wwww,(r5).yzwy);r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=(-((r2).xyzx))+((C_cb0[9]).xyzx);r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=vec4(dot(((r7).xyzx).xyz,((r6).xyzx).xyz));r4.w=nativeValue39.w;
vec4 nativeValue40=fma((r4).wwww,(r6).xyzx,-((r7).xyzx));r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r4.w=nativeValue41.w;
vec4 nativeValue42=sqrt((r4).wwww);r4.w=nativeValue42.w;
vec4 nativeValue43=sourceSat(((C_cb0[8]).xxxx)/((r4).wwww));r4.w=nativeValue43.w;
vec4 nativeValue44=fma((r6).xyzx,(r4).wwww,(r7).xyzx);r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r4.w=nativeValue45.w;
vec4 nativeValue46=sqrt((r4).wwww);r4.w=nativeValue46.w;
vec4 nativeValue47=((r6).xyzx)/((r4).wwww);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue48.w;
vec4 nativeValue49=sourceMax((r6).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r6.w=nativeValue49.w;
vec4 nativeValue50=((C_cb0[8]).xxxx)/((r4).wwww);r4.w=nativeValue50.w;
vec4 nativeValue51=sourceSat(((r4).wwww)+((r4).wwww));r4.w=nativeValue51.w;
vec4 nativeValue52=((r6).wwww)/((r4).wwww);r4.w=nativeValue52.w;
vec4 nativeValue53=((r6).wwww)+((r4).wwww);r4.w=nativeValue53.w;
vec4 nativeValue54=((r4).wwww)*((r4).wwww);r4.w=nativeValue54.w;
vec4 nativeValue55=sourceMin((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.w=nativeValue55.w;
vec4 nativeValue56=vec4(dot(((C_cb0[12]).xyzx).xyz,((r3).xyzx).xyz));r6.w=nativeValue56.w;
vec4 nativeValue57=sourceSat(fma(-((r6).wwww),(C_cb0[13]).xxxx,(C_cb0[13]).yyyy));r6.w=nativeValue57.w;
vec4 nativeValue58=log2((r6).wwww);r6.w=nativeValue58.w;
vec4 nativeValue59=((r6).wwww)*((C_cb0[13]).zzzz);r6.w=nativeValue59.w;
vec4 nativeValue60=exp2((r6).wwww);r6.w=nativeValue60.w;
vec4 nativeValue61=sourceSat(fma((C_cb0[10]).yyyy,(r0).wwww,(C_cb0[10]).xxxx));r7.x=nativeValue61.x;
vec4 nativeValue62=fma((C_cb0[11]).xxyz,(C_cb0[14]).xxxx,-((C_cb0[15]).xxyz));r7.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((r7).xxxx,(r7).yzwy,(C_cb0[15]).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=sourceSat(vec4(dot(((r4).xyzx).xyz,((r3).xyzx).xyz)));r7.w=nativeValue64.w;
vec4 nativeValue65=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r8.x=nativeValue65.x;
vec4 nativeValue66=((r7).wwww)+((r8).xxxx);r8.x=nativeValue66.x;
vec4 nativeValue67=sourceMin((r8).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.x=nativeValue67.x;
vec4 nativeValue68=fma(-((r2).xxyz),(r0).zzzz,(r3).xxyz);r8.yzw=nativeValue68.yzw;
vec4 nativeValue69=vec4(dot(((r8).yzwy).xyz,((r8).yzwy).xyz));r9.x=nativeValue69.x;
vec4 nativeValue70=inversesqrt((r9).xxxx);r9.x=nativeValue70.x;
vec4 nativeValue71=((r8).yyzw)*((r9).xxxx);r8.yzw=nativeValue71.yzw;
vec4 nativeValue72=(abs((r3).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.w=nativeValue72.w;
vec4 nativeValue73=sourceSat(vec4(dot(((r3).xyzx).xyz,((r8).yzwy).xyz)));r8.y=nativeValue73.y;
vec4 nativeValue74=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r9.x=nativeValue74.x;
vec4 nativeValue75=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue75.y;
vec4 nativeValue76=((r8).yyyy)*((r8).yyyy);r8.y=nativeValue76.y;
vec4 nativeValue77=vec4(dot(((r8).yyyy).xy,((r0).yyyy).xy));r8.y=nativeValue77.y;
vec4 nativeValue78=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue78.w;
vec4 nativeValue79=((r8).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r8.y=nativeValue79.y;
vec4 nativeValue80=((r7).wwww)*((r7).wwww);r8.z=nativeValue80.z;
vec4 nativeValue81=((r8).zzzz)*((r8).zzzz);r8.z=nativeValue81.z;
vec4 nativeValue82=((r7).wwww)*((r8).zzzz);r7.w=nativeValue82.w;
vec4 nativeValue83=fma((r8).yyyy,(r7).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue83.w;
vec4 nativeValue84=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.z=nativeValue84.z;
vec4 nativeValue85=((r8).zzzz)*((r8).zzzz);r8.w=nativeValue85.w;
vec4 nativeValue86=((r8).wwww)*((r8).wwww);r8.w=nativeValue86.w;
vec4 nativeValue87=((r8).wwww)*((r8).zzzz);r8.z=nativeValue87.z;
vec4 nativeValue88=fma((r8).yyyy,(r8).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.y=nativeValue88.y;
vec4 nativeValue89=((r7).wwww)*((r8).yyyy);r7.w=nativeValue89.w;
vec4 nativeValue90=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r2).wwww))*0xffffffffu);r8.y=nativeValue90.y;
vec4 nativeValue91=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r4).xyzx)).xyz)));r8.z=nativeValue91.z;
vec4 nativeValue92=vec4(dot((-((r5).yzwy)).xyz,(-((r5).yzwy)).xyz));r8.w=nativeValue92.w;
vec4 nativeValue93=inversesqrt((r8).wwww);r8.w=nativeValue93.w;
vec4 nativeValue94=(-((r5).yyzw))*((r8).wwww);r5.yzw=nativeValue94.yzw;
vec4 nativeValue95=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r5).yzwy)).xyz)));r3.x=nativeValue95.x;
vec4 nativeValue96=log2((r3).xxxx);r3.x=nativeValue96.x;
vec4 nativeValue97=((r3).xxxx)*((C_cb13[4]).yyyy);r3.x=nativeValue97.x;
vec4 nativeValue98=exp2((r3).xxxx);r3.x=nativeValue98.x;
vec4 nativeValue99=sourceSat(fma((r8).zzzz,(C_cb13[4]).xxxx,(r3).xxxx));r3.x=nativeValue99.x;
vec4 nativeValue100=((r2).wwww)*((r3).xxxx);r2.w=nativeValue100.w;
vec4 nativeValue101=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((r8).yyyy)));r2.w=nativeValue101.w;
vec4 nativeValue102=((r8).xxxx)*((r7).wwww);r3.x=nativeValue102.x;
vec4 nativeValue103=((r2).wwww)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r2.w=nativeValue103.w;
vec4 nativeValue104=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r2).wwww);r2.w=nativeValue104.w;
vec4 nativeValue105=((r7).xyzx)*((r2).wwww);r3.xyz=nativeValue105.xyz;
vec4 nativeValue106=sourceSat(vec4(dot(((r4).xyzx).xyz,((r6).xyzx).xyz)));r2.w=nativeValue106.w;
vec4 nativeValue107=fma(-((r2).xyzx),(r0).zzzz,(r6).xyzx);r2.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue108.z;
vec4 nativeValue109=inversesqrt((r0).zzzz);r0.z=nativeValue109.z;
vec4 nativeValue110=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((r4).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue111.z;
vec4 nativeValue112=sourceSat(vec4(dot(((r6).xyzx).xyz,((r2).xyzx).xyz)));r2.x=nativeValue112.x;
vec4 nativeValue113=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue113.y;
vec4 nativeValue114=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue114.y;
vec4 nativeValue115=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue115.x;
vec4 nativeValue116=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r2.y=nativeValue116.y;
vec4 nativeValue117=((r2).xxxx)*((r2).xxxx);r2.z=nativeValue117.z;
vec4 nativeValue118=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue118.z;
vec4 nativeValue119=((r2).zzzz)*((r2).xxxx);r4.x=nativeValue119.x;
vec4 nativeValue120=fma(-((r2).xxxx),(r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue120.x;
vec4 nativeValue121=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).yyyy);r2.y=nativeValue121.y;
vec4 nativeValue122=fma((r2).yyyy,(r4).xxxx,(r2).xxxx);r2.x=nativeValue122.x;
vec4 nativeValue123=sourceSat((r9).xxxx);r9.x=nativeValue123.x;
vec4 nativeValue124=fma(-((r3).wwww),(r0).yyyy,(r3).wwww);r2.y=nativeValue124.y;
vec4 nativeValue125=fma((r2).yyyy,(r3).wwww,(r0).yyyy);r2.y=nativeValue125.y;
vec4 nativeValue126=sqrt((r2).yyyy);r2.y=nativeValue126.y;
vec4 nativeValue127=((r2).yyyy)+((r2).wwww);r2.y=nativeValue127.y;
vec4 nativeValue128=fma(-((r2).wwww),(r0).yyyy,(r2).wwww);r2.z=nativeValue128.z;
vec4 nativeValue129=fma((r2).zzzz,(r2).wwww,(r0).yyyy);r2.z=nativeValue129.z;
vec4 nativeValue130=sqrt((r2).zzzz);r2.z=nativeValue130.z;
vec4 nativeValue131=((r2).zzzz)+((r3).wwww);r2.z=nativeValue131.z;
vec4 nativeValue132=((r2).zzzz)+((r2).yyyy);r2.y=nativeValue132.y;
vec4 nativeValue133=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r2).yyyy);r2.y=nativeValue133.y;
vec4 nativeValue134=((r9).xxxx)+((r2).yyyy);r2.y=nativeValue134.y;
vec4 nativeValue135=sourceMin((r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue135.y;
vec4 nativeValue136=fma((r0).zzzz,(r0).yyyy,-((r0).zzzz));r2.z=nativeValue136.z;
vec4 nativeValue137=fma((r2).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue137.z;
vec4 nativeValue138=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue138.z;
vec4 nativeValue139=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue139.y;
vec4 nativeValue140=((r0).yyyy)*((r2).xxxx);r0.y=nativeValue140.y;
vec4 nativeValue141=((r2).yyyy)*((r0).yyyy);r0.y=nativeValue141.y;
vec4 nativeValue142=((r2).wwww)*((r0).yyyy);r0.y=nativeValue142.y;
vec4 nativeValue143=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.y=nativeValue143.y;
vec4 nativeValue144=((r7).xyzx)*((r0).yyyy);r2.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r4).wwww)*((r2).xyzx);r2.xyz=nativeValue145.xyz;
vec4 nativeValue146=((r0).xxxx)*((r3).xyzx);r3.xyz=nativeValue146.xyz;
vec4 nativeValue147=((r0).xxxx)*((r2).xyzx);r0.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r0).wwww)*((r6).wwww);r0.w=nativeValue148.w;
vec4 nativeValue149=((r0).wwww)*((C_cb0[19]).xxxx);r0.w=nativeValue149.w;
vec4 nativeValue150=((r0).wwww)*((r3).xyzx);r2.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue151.xyz;
vec4 nativeValue152=((r2).xyzx)*((C_cb0[20]).xxxx);r2.xyz=nativeValue152.xyz;
vec4 nativeValue153=((r0).xyzx)*((C_cb0[20]).yyyy);r0.xyz=nativeValue153.xyz;
vec4 nativeValue154=uintBitsToFloat(sourceLoad_t3(floatBitsToUint((r1).xyzw)).xzwy);r0.w=nativeValue154.w;
vec4 nativeValue155=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue155.w;
vec4 nativeValue156=((r0).wwww)*(uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x3d000000u,0x3d000000u)));r0.w=nativeValue156.w;
vec4 nativeValue157=intBitsToFloat(sourceFtoi((r0).wwww));r0.w=nativeValue157.w;
vec4 nativeValue158=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.w=nativeValue158.w;
vec4 nativeValue159=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue159.w;
vec4 nativeValue160=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue160.xyz;
vec4 nativeValue161=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue161.xyz;
}else{
vec4 nativeValue162=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue162.xyz;
vec4 nativeValue163=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue163.xyz;
}
vec4 nativeValue164=(r1).xyzx;o0.xyz=nativeValue164.xyz;
vec4 nativeValue165=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue165.w;
vec4 nativeValue166=(r0).xyzx;o1.xyz=nativeValue166.xyz;
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue167.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
