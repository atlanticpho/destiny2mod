#version 430
uniform vec4 C_cb0[47];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[5];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s2;
uniform sampler2D C_t4_s2;
uniform sampler2D C_t5_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v7).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)*((C_cb12[12]).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=intBitsToFloat(sourceFtoi((r0).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue3.zw;
vec4 nativeValue4=sourceLoad_t0(floatBitsToUint((r0).xyzw)).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,(C_cb9[4]).yyyy,(C_cb9[4]).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)/((v6).wwww);r0.x=nativeValue7.x;
vec4 nativeValue8=(-((v1).xxyz))+((v6).xxyz);r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=fma((r0).xxxx,(r0).yzwy,(v1).xyzx);r0.xyz=nativeValue9.xyz;
vec4 nativeValue10=(-(abs((r0).xyzx)))+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r0.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r1).zzzz))|(floatBitsToUint((r0).wwww)));r0.w=nativeValue13.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue14=((r0).xyxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t2_s1,((r1).xyxx).xy).zwxy;r1.zw=nativeValue15.zw;
vec4 nativeValue16=fma((r1).wwww,(C_cb0[2]).xxxx,(r1).zzzz);r0.w=nativeValue16.w;
vec4 nativeValue17=((r1).xxxy)+(-((C_cb0[3]).xxxy));r1.zw=nativeValue17.zw;
vec4 nativeValue18=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r1.z=nativeValue18.z;
vec4 nativeValue19=sqrt((r1).zzzz);r1.z=nativeValue19.z;
vec4 nativeValue20=sourceSat(fma((r1).zzzz,(C_cb0[5]).xxxx,(C_cb0[5]).yyyy));r1.z=nativeValue20.z;
vec4 nativeValue21=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue21.z;
vec4 nativeValue22=((r0).wwww)*((r1).zzzz);r0.w=nativeValue22.w;
vec4 nativeValue23=fma((r0).wwww,(C_cb0[6]).xxxx,(C_cb0[6]).yyyy);r0.w=nativeValue23.w;
vec4 nativeValue24=sourceSat(((r0).wwww)+((C_cb0[7]).xxxx));r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*((C_cb0[8]).xxxx);r1.z=nativeValue25.z;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).zzzz))*0xffffffffu);r1.w=nativeValue26.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue27=(v2).wwww;r2.x=nativeValue27.x;
vec4 nativeValue28=(v3).wwww;r2.y=nativeValue28.y;
vec4 nativeValue29=(v4).wwww;r2.z=nativeValue29.z;
vec4 nativeValue30=((r0).xyzx)*((r2).xyzx);r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r2).yyyy)*((v3).xyzx);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r2).xxxx,(v2).xyxz,(r3).xyxz);r2.xyw=nativeValue32.xyw;
vec4 nativeValue33=fma((r2).zzzz,(v4).xyzx,(r2).xywx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r2).xyzx)+((v0).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=(-((r2).xyzx))+((C_cb12[7]).xyzx);r2.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue36.x;
vec4 nativeValue37=inversesqrt((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=vec4(dot(((r2).xyzx).xyz,((v2).xyzx).xyz));r3.x=nativeValue39.x;
vec4 nativeValue40=vec4(dot(((r2).xyzx).xyz,((v3).xyzx).xyz));r3.y=nativeValue40.y;
vec4 nativeValue41=vec4(dot(((r2).xyzx).xyz,(-((v4).xyzx)).xyz));r3.z=nativeValue41.z;
vec4 nativeValue42=((C_cb0[0]).xyzx)*((C_cb0[1]).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=sourceSat(fma(-((r0).wwww),(C_cb0[8]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r0.x=nativeValue43.x;
vec4 nativeValue44=sourceSat((C_cb0[11]).xxxx);r0.y=nativeValue44.y;
vec4 nativeValue45=texture(C_t3_s2,((r1).xyxx).xy).xyzw;r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r4).xyxx,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy);r4.xy=nativeValue46.xy;
vec4 nativeValue47=sourceSat(((r4).zzzz)+((C_cb0[9]).zzzz));r0.w=nativeValue47.w;
vec4 nativeValue48=sourceMin((r0).wwww,(r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.w=nativeValue49.w;
vec4 nativeValue50=inversesqrt((r0).wwww);r0.w=nativeValue50.w;
vec4 nativeValue51=((r0).wwww)*((r3).xyzx);r3.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r1).xxxy,(C_cb0[12]).xxxy,(C_cb0[12]).zzzw);r4.zw=nativeValue52.zw;
vec4 nativeValue53=texture(C_t4_s2,((r4).zwzz).xy).zwxy;r4.zw=nativeValue53.zw;
vec4 nativeValue54=((r4).zzzw)+(-((C_cb0[14]).xxxy));r4.zw=nativeValue54.zw;
vec4 nativeValue55=fma((r4).zzzw,(C_cb0[13]).xxxx,(r1).xxxy);r4.zw=nativeValue55.zw;
vec4 nativeValue56=texture(C_t2_s1,((r4).zwzz).xy).yzwx;r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r0).wwww,(C_cb0[15]).xxxx,-((C_cb0[17]).xxxx));r0.w=nativeValue57.w;
vec4 nativeValue58=((C_cb0[16]).xxxx)*((C_cb0[18]).xxxx);r1.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)*((r1).wwww);r2.w=nativeValue59.w;
vec4 nativeValue60=((r3).xyzx)*((r2).wwww);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r2).wwww,(r3).xxxy,(r1).xxxy);r4.zw=nativeValue61.zw;
vec4 nativeValue62=fma((r4).zwzz,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r6.xy=nativeValue62.xy;
vec4 nativeValue63=texture(C_t4_s2,((r6).xyxx).xy).xyzw;r6.xy=nativeValue63.xy;
vec4 nativeValue64=((r6).xyxx)+(-((C_cb0[14]).xyxx));r6.xy=nativeValue64.xy;
vec4 nativeValue65=fma((r6).xyxx,(C_cb0[13]).xxxx,(r4).zwzz);r6.xy=nativeValue65.xy;
vec4 nativeValue66=texture(C_t2_s1,((r6).xyxx).xy).yzwx;r3.w=nativeValue66.w;
vec4 nativeValue67=fma((r3).wwww,(C_cb0[15]).xxxx,-((C_cb0[17]).xxxx));r3.w=nativeValue67.w;
vec4 nativeValue68=((r1).wwww)*((r3).wwww);r5.w=nativeValue68.w;
vec4 nativeValue69=fma((r3).wwww,(r1).wwww,-((r5).zzzz));r3.w=nativeValue69.w;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r3).wwww))*0xffffffffu);r6.x=nativeValue70.x;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r6.y=nativeValue71.y;
vec4 nativeValue72=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r6).xxxx)))+(floatBitsToUint((r6).yyyy)));r6.x=nativeValue72.x;
vec4 nativeValue73=fma((r0).wwww,(r1).wwww,-((r5).zzzz));r5.z=nativeValue73.z;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).zzzz))*0xffffffffu);r6.y=nativeValue74.y;
vec4 nativeValue75=uintBitsToFloat(uvec4(lessThan((r5).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.z=nativeValue75.z;
vec4 nativeValue76=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r6).yyyy)))+(floatBitsToUint((r5).zzzz)));r5.z=nativeValue76.z;
vec4 nativeValue77=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r5).zzzz),floatBitsToUint((r6).xxxx)))*0xffffffffu);r5.z=nativeValue77.z;
vec4 nativeValue78=fma((r2).wwww,(r3).zzzz,-((r5).wwww));r3.z=nativeValue78.z;
vec4 nativeValue79=fma((r0).wwww,(r1).wwww,(r3).zzzz);r0.w=nativeValue79.w;
vec4 nativeValue80=((r2).wwww)/((r0).wwww);r0.w=nativeValue80.w;
vec4 nativeValue81=fma((r0).wwww,(r5).xyxx,(r1).xyxx);r1.xy=nativeValue81.xy;
vec4 nativeValue82=fma((r3).wwww,(r3).xyxx,(r4).zwzz);r3.xy=nativeValue82.xy;
vec4 nativeValue83=mix((r3).xyxx,(r1).xyxx,notEqual(floatBitsToUint((r5).zzzz),uvec4(0u)));r1.xy=nativeValue83.xy;
vec4 nativeValue84=fma((r1).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r3.xy=nativeValue84.xy;
vec4 nativeValue85=texture(C_t4_s2,((r3).xyxx).xy).xyzw;r3.xy=nativeValue85.xy;
vec4 nativeValue86=((r3).xyxx)+(-((C_cb0[14]).xyxx));r3.xy=nativeValue86.xy;
vec4 nativeValue87=fma((r3).xyxx,(C_cb0[13]).xxxx,(r1).xyxx);r3.xy=nativeValue87.xy;
vec4 nativeValue88=fma((r3).xyxx,(C_cb0[19]).xyxx,(C_cb0[19]).zwzz);r3.xy=nativeValue88.xy;
vec4 nativeValue89=((r3).xyxx)+(-((C_cb0[20]).xyxx));r3.xy=nativeValue89.xy;
vec4 nativeValue90=vec4(dot(((r3).xyxx).xy,((r3).xyxx).xy));r0.w=nativeValue90.w;
vec4 nativeValue91=sqrt((r0).wwww);r0.w=nativeValue91.w;
vec4 nativeValue92=sourceSat(fma((r0).wwww,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r0.w=nativeValue92.w;
vec4 nativeValue93=((r1).xyxx)+(-((C_cb0[23]).xyxx));r3.xy=nativeValue93.xy;
vec4 nativeValue94=vec4(dot(((r3).xyxx).xy,((r3).xyxx).xy));r1.w=nativeValue94.w;
vec4 nativeValue95=sqrt((r1).wwww);r1.w=nativeValue95.w;
vec4 nativeValue96=sourceSat(fma((r1).wwww,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r1.w=nativeValue96.w;
vec4 nativeValue97=((r1).wwww)*((r1).wwww);r1.w=nativeValue97.w;
vec4 nativeValue98=((r1).xyxx)+(-((C_cb0[26]).xyxx));r3.xy=nativeValue98.xy;
vec4 nativeValue99=vec4(dot(((r3).xyxx).xy,((r3).xyxx).xy));r2.w=nativeValue99.w;
vec4 nativeValue100=sqrt((r2).wwww);r2.w=nativeValue100.w;
vec4 nativeValue101=sourceSat(fma((r2).wwww,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r2.w=nativeValue101.w;
vec4 nativeValue102=((r1).xyxx)+(-((C_cb0[30]).xyxx));r3.xy=nativeValue102.xy;
vec4 nativeValue103=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xxxy))*0xffffffffu);r3.zw=nativeValue103.zw;
vec4 nativeValue104=uintBitsToFloat(uvec4(lessThan((r3).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r4.zw=nativeValue104.zw;
vec4 nativeValue105=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r3).zzzw)))+(floatBitsToUint((r4).zzzw)));r3.zw=nativeValue105.zw;
vec4 nativeValue106=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r3).zzzw))));r3.zw=nativeValue106.zw;
vec4 nativeValue107=(-(abs((r3).yyyy)))+(abs((r3).xxxx));r4.z=nativeValue107.z;
vec4 nativeValue108=(abs((r3).yyyy))+(abs((r3).xxxx));r4.w=nativeValue108.w;
vec4 nativeValue109=((r4).zzzz)/((r4).wwww);r4.z=nativeValue109.z;
vec4 nativeValue110=((r4).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.z=nativeValue110.z;
vec4 nativeValue111=fma((r4).zzzz,(r3).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r3.w=nativeValue111.w;
vec4 nativeValue112=((r3).wwww)*((r3).zzzz);r3.z=nativeValue112.z;
vec4 nativeValue113=((r3).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r3.z=nativeValue113.z;
vec4 nativeValue114=fract((r3).zzzz);r5.x=nativeValue114.x;
vec4 nativeValue115=vec4(dot((abs((r3).xyxx)).xy,(abs((r3).xyxx)).xy));r3.x=nativeValue115.x;
vec4 nativeValue116=log2((r3).xxxx);r3.x=nativeValue116.x;
vec4 nativeValue117=((r3).xxxx)*((C_cb0[29]).xxxx);r3.x=nativeValue117.x;
vec4 nativeValue118=exp2((r3).xxxx);r5.y=nativeValue118.y;
vec4 nativeValue119=fma((r5).xyxx,(C_cb0[31]).xyxx,(C_cb0[31]).zwzz);r3.xy=nativeValue119.xy;
vec4 nativeValue120=texture(C_t5_s2,((r3).xyxx).xy).xyzw;r3.x=nativeValue120.x;
vec4 nativeValue121=fma((r2).wwww,(r3).xxxx,-((r1).wwww));r2.w=nativeValue121.w;
vec4 nativeValue122=sourceSat(fma((C_cb0[32]).xxxx,(r2).wwww,(r1).wwww));r1.w=nativeValue122.w;
vec4 nativeValue123=fma((C_cb0[34]).xyzx,(r1).wwww,(C_cb0[33]).xyzx);r3.xyz=nativeValue123.xyz;
vec4 nativeValue124=((r1).xxxy)+(-((C_cb0[35]).xxxy));r4.zw=nativeValue124.zw;
vec4 nativeValue125=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r4).zwzz))*0xffffffffu);r5.xy=nativeValue125.xy;
vec4 nativeValue126=uintBitsToFloat(uvec4(lessThan((r4).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.zw=nativeValue126.zw;
vec4 nativeValue127=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r5).xyxx)))+(floatBitsToUint((r5).zwzz)));r5.xy=nativeValue127.xy;
vec4 nativeValue128=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r5).xyxx))));r5.xy=nativeValue128.xy;
vec4 nativeValue129=(-(abs((r4).wwww)))+(abs((r4).zzzz));r1.w=nativeValue129.w;
vec4 nativeValue130=(abs((r4).wwww))+(abs((r4).zzzz));r2.w=nativeValue130.w;
vec4 nativeValue131=((r1).wwww)/((r2).wwww);r1.w=nativeValue131.w;
vec4 nativeValue132=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.w=nativeValue132.w;
vec4 nativeValue133=fma((r1).wwww,(r5).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.w=nativeValue133.w;
vec4 nativeValue134=((r1).wwww)*((r5).xxxx);r1.w=nativeValue134.w;
vec4 nativeValue135=((r1).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r1.w=nativeValue135.w;
vec4 nativeValue136=fract((r1).wwww);r5.x=nativeValue136.x;
vec4 nativeValue137=vec4(dot((abs((r4).zwzz)).xy,(abs((r4).zwzz)).xy));r5.y=nativeValue137.y;
vec4 nativeValue138=fma((r5).xxxy,(C_cb0[36]).xxxy,(C_cb0[36]).zzzw);r4.zw=nativeValue138.zw;
vec4 nativeValue139=texture(C_t4_s2,((r4).zwzz).xy).zwxy;r4.zw=nativeValue139.zw;
vec4 nativeValue140=((r4).zzzw)+(-((C_cb0[38]).xxxy));r4.zw=nativeValue140.zw;
vec4 nativeValue141=fma((r4).zwzz,(C_cb0[37]).xxxx,(r1).xyxx);r1.xy=nativeValue141.xy;
vec4 nativeValue142=texture(C_t2_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue142.x;
vec4 nativeValue143=sourceSat(fma((r1).xxxx,(C_cb0[39]).xxxx,(C_cb0[39]).yyyy));r1.x=nativeValue143.x;
vec4 nativeValue144=fma((C_cb0[41]).xyxz,(r1).xxxx,(C_cb0[40]).xyxz);r1.xyw=nativeValue144.xyw;
vec4 nativeValue145=((r1).xyxw)+((r3).xyxz);r1.xyw=nativeValue145.xyw;
vec4 nativeValue146=((r1).xyxw)*((C_cb0[42]).xyxz);r1.xyw=nativeValue146.xyw;
vec4 nativeValue147=((r0).wwww)*((r1).xywx);r3.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot(((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r2.w=nativeValue148.w;
vec4 nativeValue149=fma((r0).wwww,(r1).xyxw,-((r2).wwww));r1.xyw=nativeValue149.xyw;
vec4 nativeValue150=fma((C_cb0[43]).xxxx,(r1).xyxw,(r2).wwww);r1.xyw=nativeValue150.xyw;
vec4 nativeValue151=sourceMax((r1).wwww,(r1).yyyy);r0.w=nativeValue151.w;
vec4 nativeValue152=sourceMax((r0).wwww,(r1).xxxx);r0.w=nativeValue152.w;
vec4 nativeValue153=fma((C_cb0[0]).xyzx,(C_cb0[1]).xyzx,(r1).xywx);r3.xyz=nativeValue153.xyz;
vec4 nativeValue154=sourceMax((r3).zzzz,(r3).yyyy);r2.w=nativeValue154.w;
vec4 nativeValue155=sourceMax((r2).wwww,(r3).xxxx);r2.w=nativeValue155.w;
vec4 nativeValue156=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r2.w=nativeValue156.w;
vec4 nativeValue157=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue157.w;
vec4 nativeValue158=fma((r2).xyxz,(r2).wwww,(r1).xyxw);r1.xyw=nativeValue158.xyw;
vec4 nativeValue159=sourceMax((r1).wwww,(r1).yyyy);r2.x=nativeValue159.x;
vec4 nativeValue160=sourceMax((r1).xxxx,(r2).xxxx);r2.x=nativeValue160.x;
vec4 nativeValue161=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue161.x;
vec4 nativeValue162=((r1).xyxw)/((r2).xxxx);r1.xyw=nativeValue162.xyw;
vec4 nativeValue163=((r1).xywx)*((r1).zzzz);r1.xyz=nativeValue163.xyz;
vec4 nativeValue164=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue164.w;
vec4 nativeValue165=(C_cb0[10]).xxxx;r2.x=nativeValue165.x;
vec4 nativeValue166=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue166.w;
}else{
vec4 nativeValue167=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xyzw=nativeValue167.xyzw;
vec4 nativeValue168=uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u));r0.xyw=nativeValue168.xyw;
vec4 nativeValue169=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u));r2.xw=nativeValue169.xw;
vec4 nativeValue170=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xy=nativeValue170.xy;
}
vec4 nativeValue171=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue171.z;
vec4 nativeValue172=sourceSat(fma((C_cb0[44]).xxxx,(r0).zzzz,(C_cb0[44]).yyyy));r0.z=nativeValue172.z;
vec4 nativeValue173=((r0).zzzz)*((C_cb0[46]).xxxx);r0.z=nativeValue173.z;
vec4 nativeValue174=vec4(dot(((r4).xyxx).xy,((r4).xyxx).xy));r3.x=nativeValue174.x;
vec4 nativeValue175=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue175.x;
vec4 nativeValue176=sourceMax((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.x=nativeValue176.x;
vec4 nativeValue177=sqrt((r3).xxxx);r3.x=nativeValue177.x;
vec4 nativeValue178=((r4).yyyy)*((v3).xxyz);r3.yzw=nativeValue178.yzw;
vec4 nativeValue179=fma((r4).xxxx,(v2).xxyz,(r3).yyzw);r3.yzw=nativeValue179.yzw;
vec4 nativeValue180=fma((r3).xxxx,-((v4).xyzx),(r3).yzwy);r3.xyz=nativeValue180.xyz;
vec4 nativeValue181=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r3.w=nativeValue181.w;
vec4 nativeValue182=inversesqrt((r3).wwww);r3.w=nativeValue182.w;
vec4 nativeValue183=((r3).wwww)*((r3).xyzx);r3.xyz=nativeValue183.xyz;
vec4 nativeValue184=((r0).zzzz)*((v5).xxxx);r0.z=nativeValue184.z;
vec4 nativeValue185=((r0).zzzz)*((r1).wwww);r4.x=nativeValue185.x;
vec4 nativeValue186=((r0).zzzz)*((r1).xyzx);o0.xyz=nativeValue186.xyz;
vec4 nativeValue187=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue187.x;
vec4 nativeValue188=fma((r0).zzzz,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));o0.w=nativeValue188.w;
vec4 nativeValue189=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.x=nativeValue189.x;
vec4 nativeValue190=sourceSat(fma((r3).xyzx,(r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));r1.xyz=nativeValue190.xyz;
vec4 nativeValue191=((r4).xxxx)*((r1).xyzx);o1.xyz=nativeValue191.xyz;
vec4 nativeValue192=fma(-((r1).wwww),(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue192.x;
vec4 nativeValue193=((r0).wwww)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.y=nativeValue193.y;
vec4 nativeValue194=log2((r0).yyyy);r0.y=nativeValue194.y;
vec4 nativeValue195=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.y=nativeValue195.y;
vec4 nativeValue196=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue196.y;
vec4 nativeValue197=((r0).yyyy)*((r4).xxxx);r2.y=nativeValue197.y;
vec4 nativeValue198=((r2).wwww)*((r4).xxxx);r2.z=nativeValue198.z;
vec4 nativeValue199=uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f4ccccdu,0x00000000u));r4.yz=nativeValue199.yz;
vec4 nativeValue200=((r2).xyzx)*((r4).xyzx);o2.xyz=nativeValue200.xyz;
vec4 nativeValue201=(r0).xxxx;o1.w=nativeValue201.w;
vec4 nativeValue202=(r0).xxxx;o2.w=nativeValue202.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;v0.xyz=(Native_TEXCOORD0).xyz;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyzw=(Native_TEXCOORD2).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
