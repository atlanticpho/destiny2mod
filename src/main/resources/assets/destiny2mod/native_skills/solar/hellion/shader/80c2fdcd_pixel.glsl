#version 430
uniform vec4 C_cb0[19];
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
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r0).wwww))*0xffffffffu);r2.w=nativeValue15.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue16=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=texture(C_t2_s0,((r0).xyxx).xy).xyzw;r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.x=nativeValue19.x;
vec4 nativeValue20=sqrt((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0400000u,0xc0400000u,0xc0400000u,0xc0400000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=sourceSat(((r4).yyyy)+((r4).yyyy));r0.x=nativeValue23.x;
vec4 nativeValue24=((r4).zzzz)*(uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u)));r1.w=nativeValue24.w;
vec4 nativeValue25=sourceSat((r1).wwww);r1.w=nativeValue25.w;
vec4 nativeValue26=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.x=nativeValue27.x;
vec4 nativeValue28=log2((r0).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).xxxx)*((C_cb0[18]).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=exp2((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r3).xyzx)/((r0).zzzz);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue32.z;
vec4 nativeValue33=inversesqrt((r0).zzzz);r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)*((r2).xxyz);r4.yzw=nativeValue34.yzw;
vec4 nativeValue35=vec4(dot(((r1).xyzx).xyz,(-((r4).yzwy)).xyz));r2.w=nativeValue35.w;
vec4 nativeValue36=((r2).wwww)+((r2).wwww);r3.w=nativeValue36.w;
vec4 nativeValue37=fma((r1).xyzx,(r3).wwww,(r4).yzwy);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=(-((r2).xyzx))+((C_cb0[9]).xyzx);r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=vec4(dot(((r6).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue39.w;
vec4 nativeValue40=fma((r3).wwww,(r5).xyzx,-((r6).xyzx));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue41.w;
vec4 nativeValue42=sqrt((r3).wwww);r3.w=nativeValue42.w;
vec4 nativeValue43=sourceSat(((C_cb0[8]).xxxx)/((r3).wwww));r3.w=nativeValue43.w;
vec4 nativeValue44=fma((r5).xyzx,(r3).wwww,(r6).xyzx);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue45.w;
vec4 nativeValue46=sqrt((r3).wwww);r3.w=nativeValue46.w;
vec4 nativeValue47=((r5).xyzx)/((r3).wwww);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue48.w;
vec4 nativeValue49=sourceMax((r5).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r5.w=nativeValue49.w;
vec4 nativeValue50=((C_cb0[8]).xxxx)/((r3).wwww);r3.w=nativeValue50.w;
vec4 nativeValue51=sourceSat(((r3).wwww)+((r3).wwww));r3.w=nativeValue51.w;
vec4 nativeValue52=((r5).wwww)/((r3).wwww);r3.w=nativeValue52.w;
vec4 nativeValue53=((r5).wwww)+((r3).wwww);r3.w=nativeValue53.w;
vec4 nativeValue54=((r3).wwww)*((r3).wwww);r3.w=nativeValue54.w;
vec4 nativeValue55=sourceMin((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue55.w;
vec4 nativeValue56=sourceSat(vec4(dot(((r1).xyzx).xyz,((r3).xyzx).xyz)));r5.w=nativeValue56.w;
vec4 nativeValue57=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r6.x=nativeValue57.x;
vec4 nativeValue58=((r5).wwww)+((r6).xxxx);r6.x=nativeValue58.x;
vec4 nativeValue59=sourceMin((r6).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue59.x;
vec4 nativeValue60=fma(-((r2).xxyz),(r0).zzzz,(r3).xxyz);r6.yzw=nativeValue60.yzw;
vec4 nativeValue61=vec4(dot(((r6).yzwy).xyz,((r6).yzwy).xyz));r7.x=nativeValue61.x;
vec4 nativeValue62=inversesqrt((r7).xxxx);r7.x=nativeValue62.x;
vec4 nativeValue63=((r6).yyzw)*((r7).xxxx);r6.yzw=nativeValue63.yzw;
vec4 nativeValue64=(abs((r2).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r2.w=nativeValue64.w;
vec4 nativeValue65=sourceSat(vec4(dot(((r3).xyzx).xyz,((r6).yzwy).xyz)));r6.y=nativeValue65.y;
vec4 nativeValue66=((r0).yyyy)*(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r7.x=nativeValue66.x;
vec4 nativeValue67=fma(-((r0).yyyy),uintBitsToFloat(uvec4(0x3f666666u,0x3f666666u,0x3f666666u,0x3f666666u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue67.y;
vec4 nativeValue68=((r6).yyyy)*((r6).yyyy);r6.y=nativeValue68.y;
vec4 nativeValue69=vec4(dot(((r6).yyyy).xy,((r0).yyyy).xy));r6.y=nativeValue69.y;
vec4 nativeValue70=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue70.w;
vec4 nativeValue71=((r6).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r6.y=nativeValue71.y;
vec4 nativeValue72=((r5).wwww)*((r5).wwww);r6.z=nativeValue72.z;
vec4 nativeValue73=((r6).zzzz)*((r6).zzzz);r6.z=nativeValue73.z;
vec4 nativeValue74=((r5).wwww)*((r6).zzzz);r5.w=nativeValue74.w;
vec4 nativeValue75=fma((r6).yyyy,(r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue75.w;
vec4 nativeValue76=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue76.z;
vec4 nativeValue77=((r6).zzzz)*((r6).zzzz);r6.w=nativeValue77.w;
vec4 nativeValue78=((r6).wwww)*((r6).wwww);r6.w=nativeValue78.w;
vec4 nativeValue79=((r6).wwww)*((r6).zzzz);r6.z=nativeValue79.z;
vec4 nativeValue80=fma((r6).yyyy,(r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue80.y;
vec4 nativeValue81=((r5).wwww)*((r6).yyyy);r5.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r1).wwww))*0xffffffffu);r6.y=nativeValue82.y;
vec4 nativeValue83=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz)));r6.z=nativeValue83.z;
vec4 nativeValue84=vec4(dot((-((r4).yzwy)).xyz,(-((r4).yzwy)).xyz));r6.w=nativeValue84.w;
vec4 nativeValue85=inversesqrt((r6).wwww);r6.w=nativeValue85.w;
vec4 nativeValue86=(-((r4).yyzw))*((r6).wwww);r4.yzw=nativeValue86.yzw;
vec4 nativeValue87=sourceSat(vec4(dot(((r3).xyzx).xyz,(-((r4).yzwy)).xyz)));r3.x=nativeValue87.x;
vec4 nativeValue88=log2((r3).xxxx);r3.x=nativeValue88.x;
vec4 nativeValue89=((r3).xxxx)*((C_cb13[4]).yyyy);r3.x=nativeValue89.x;
vec4 nativeValue90=exp2((r3).xxxx);r3.x=nativeValue90.x;
vec4 nativeValue91=sourceSat(fma((r6).zzzz,(C_cb13[4]).xxxx,(r3).xxxx));r3.x=nativeValue91.x;
vec4 nativeValue92=((r1).wwww)*((r3).xxxx);r1.w=nativeValue92.w;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r6).yyyy)));r1.w=nativeValue93.w;
vec4 nativeValue94=((r6).xxxx)*((r5).wwww);r3.x=nativeValue94.x;
vec4 nativeValue95=((r1).wwww)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.w=nativeValue95.w;
vec4 nativeValue96=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),(r1).wwww);r1.w=nativeValue96.w;
vec4 nativeValue97=((r1).wwww)*((C_cb0[11]).xyzx);r3.xyz=nativeValue97.xyz;
vec4 nativeValue98=sourceSat(vec4(dot(((r1).xyzx).xyz,((r5).xyzx).xyz)));r1.w=nativeValue98.w;
vec4 nativeValue99=fma(-((r2).xyzx),(r0).zzzz,(r5).xyzx);r2.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue100.z;
vec4 nativeValue101=inversesqrt((r0).zzzz);r0.z=nativeValue101.z;
vec4 nativeValue102=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((r1).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue103.z;
vec4 nativeValue104=sourceSat(vec4(dot(((r5).xyzx).xyz,((r2).xyzx).xyz)));r1.x=nativeValue104.x;
vec4 nativeValue105=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue105.y;
vec4 nativeValue106=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue106.y;
vec4 nativeValue107=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue107.x;
vec4 nativeValue108=fma((r4).xxxx,uintBitsToFloat(uvec4(0x3f570a3du,0x3f570a3du,0x3f570a3du,0x3f570a3du)),uintBitsToFloat(uvec4(0x3d23d70au,0x3d23d70au,0x3d23d70au,0x3d23d70au)));r1.y=nativeValue108.y;
vec4 nativeValue109=((r1).xxxx)*((r1).xxxx);r1.z=nativeValue109.z;
vec4 nativeValue110=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue110.z;
vec4 nativeValue111=((r1).zzzz)*((r1).xxxx);r2.x=nativeValue111.x;
vec4 nativeValue112=fma(-((r1).xxxx),(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue112.x;
vec4 nativeValue113=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue113.y;
vec4 nativeValue114=fma((r1).yyyy,(r2).xxxx,(r1).xxxx);r1.x=nativeValue114.x;
vec4 nativeValue115=sourceSat((r7).xxxx);r7.x=nativeValue115.x;
vec4 nativeValue116=fma(-((r2).wwww),(r0).yyyy,(r2).wwww);r1.y=nativeValue116.y;
vec4 nativeValue117=fma((r1).yyyy,(r2).wwww,(r0).yyyy);r1.y=nativeValue117.y;
vec4 nativeValue118=sqrt((r1).yyyy);r1.y=nativeValue118.y;
vec4 nativeValue119=((r1).yyyy)+((r1).wwww);r1.y=nativeValue119.y;
vec4 nativeValue120=fma(-((r1).wwww),(r0).yyyy,(r1).wwww);r1.z=nativeValue120.z;
vec4 nativeValue121=fma((r1).zzzz,(r1).wwww,(r0).yyyy);r1.z=nativeValue121.z;
vec4 nativeValue122=sqrt((r1).zzzz);r1.z=nativeValue122.z;
vec4 nativeValue123=((r1).zzzz)+((r2).wwww);r1.z=nativeValue123.z;
vec4 nativeValue124=((r1).zzzz)+((r1).yyyy);r1.y=nativeValue124.y;
vec4 nativeValue125=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))/((r1).yyyy);r1.y=nativeValue125.y;
vec4 nativeValue126=((r7).xxxx)+((r1).yyyy);r1.y=nativeValue126.y;
vec4 nativeValue127=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue127.y;
vec4 nativeValue128=fma((r0).zzzz,(r0).yyyy,-((r0).zzzz));r1.z=nativeValue128.z;
vec4 nativeValue129=fma((r1).zzzz,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue129.z;
vec4 nativeValue130=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue130.z;
vec4 nativeValue131=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue131.y;
vec4 nativeValue132=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue132.y;
vec4 nativeValue133=((r1).yyyy)*((r0).yyyy);r0.y=nativeValue133.y;
vec4 nativeValue134=((r1).wwww)*((r0).yyyy);r0.y=nativeValue134.y;
vec4 nativeValue135=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r0.y=nativeValue135.y;
vec4 nativeValue136=((r0).yyyy)*((C_cb0[11]).xyzx);r1.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r3).wwww)*((r1).xyzx);r1.xyz=nativeValue137.xyz;
vec4 nativeValue138=((r0).xxxx)*((r3).xyzx);r2.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r0).xxxx)*((r1).xyzx);r0.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r0).wwww)*((C_cb0[15]).xxxx);r0.w=nativeValue140.w;
vec4 nativeValue141=((r0).wwww)*((r2).xyzx);r1.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r1).xyzx)*((C_cb0[16]).xxxx);r1.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r0).xyzx)*((C_cb0[16]).yyyy);r0.xyz=nativeValue144.xyz;
}else{
vec4 nativeValue145=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyz=nativeValue145.xyz;
vec4 nativeValue146=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyz=nativeValue146.xyz;
}
vec4 nativeValue147=(r1).xyzx;o0.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue148.w;
vec4 nativeValue149=(r0).xyzx;o1.xyz=nativeValue149.xyz;
vec4 nativeValue150=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue150.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
