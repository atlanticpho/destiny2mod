#version 430
uniform vec4 C_cb0[61];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t2_s4;
uniform sampler2D C_t1_s4;
uniform sampler2D C_t3_s4;
uniform sampler2D C_t15_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[15]).xyxx,(C_cb0[15]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s4,((r0).xyxx).xy).yxzw;r0.x=nativeValue1.x;
vec4 nativeValue2=fma((v3).xxyx,(C_cb0[16]).xxyx,(C_cb0[16]).zzwz);r0.yz=nativeValue2.yz;
vec4 nativeValue3=texture(C_t2_s4,((r0).yzyy).xy).xyzw;r0.y=nativeValue3.y;
vec4 nativeValue4=(-((v4).xyzx))+((C_cb12[14]).xyzx);r1.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue5.z;
vec4 nativeValue6=inversesqrt((r0).zzzz);r0.z=nativeValue6.z;
vec4 nativeValue7=((r0).zzzz)*((r1).xyzx);r2.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r0.z=nativeValue8.z;
vec4 nativeValue9=vec4(dot(((r2).xyzx).xyz,((v0).xyzx).xyz));r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)*((r0).wwww);r0.w=nativeValue10.w;
vec4 nativeValue11=sourceSat(fma((r0).wwww,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r1.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue12.zw;
vec4 nativeValue13=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue13.xy;
vec4 nativeValue14=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue14.yz;
vec4 nativeValue15=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue15.xy;
vec4 nativeValue16=sourceLoad_t0(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue16.y;
vec4 nativeValue17=fma((r1).yyyy,(C_cb0[1]).yyyy,(C_cb0[1]).xxxx);r1.y=nativeValue17.y;
vec4 nativeValue18=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue18.y;
vec4 nativeValue19=(-(abs((r0).zzzz)))+((r1).yyyy);r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat(fma((r0).zzzz,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy));r1.y=nativeValue20.y;
vec4 nativeValue21=sourceSat(fma((r0).zzzz,(C_cb0[20]).xxxx,(C_cb0[20]).yyyy));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=((r0).zzzz)*((C_cb0[21]).xxxx);r0.z=nativeValue23.z;
vec4 nativeValue24=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue24.x;
vec4 nativeValue25=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue25.x;
vec4 nativeValue26=((r1).xxxx)*((C_cb0[14]).xxxx);r1.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(fma((r0).xxxx,(r0).yyyy,(r1).yyyy));r0.x=nativeValue27.x;
vec4 nativeValue28=fma((C_cb0[18]).xxxx,(r0).xxxx,(C_cb0[17]).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=fma((r0).xxxx,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy);r0.x=nativeValue29.x;
vec4 nativeValue30=fma((r1).xxxx,(C_cb0[14]).xxxx,(r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu))));r0.x=nativeValue32.x;
vec4 nativeValue33=fma((C_cb0[23]).xxxx,(r0).xxxx,(C_cb0[22]).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=fma((C_cb0[51]).yyyy,(r0).xxxx,(C_cb0[51]).xxxx);r0.y=nativeValue34.y;
vec4 nativeValue35=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=((v3).yyyy)+((C_cb0[53]).zzzz);r0.z=nativeValue36.z;
vec4 nativeValue37=sourceSat(fma((C_cb0[53]).yyyy,abs((r0).zzzz),(C_cb0[53]).xxxx));r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=fma((C_cb0[54]).yyyy,(r0).zzzz,(C_cb0[54]).xxxx);r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(fma((r0).wwww,(C_cb0[52]).xxxx,(C_cb0[52]).yyyy));r1.x=nativeValue40.x;
vec4 nativeValue41=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue42.z;
vec4 nativeValue43=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue43.y;
vec4 nativeValue44=sourceSat(fma((r0).yyyy,(C_cb0[55]).xxxx,(C_cb0[55]).yyyy));r0.y=nativeValue44.y;
vec4 nativeValue45=fma((C_cb0[56]).yyyy,(r0).yyyy,(C_cb0[56]).xxxx);r0.y=nativeValue45.y;
vec4 nativeValue46=sourceSat(fma((r0).wwww,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r0.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(fma((r0).wwww,(C_cb0[50]).xxxx,(C_cb0[50]).yyyy));r0.w=nativeValue47.w;
vec4 nativeValue48=fma((v3).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue48.xy;
vec4 nativeValue49=texture(C_t1_s4,((r1).xyxx).xy).xyzw;r1.xy=nativeValue49.xy;
vec4 nativeValue50=((r1).xyxx)+(-((C_cb0[11]).xyxx));r1.xy=nativeValue50.xy;
vec4 nativeValue51=fma((r1).xyxx,(C_cb0[10]).xxxx,(v3).xyxx);r1.xy=nativeValue51.xy;
vec4 nativeValue52=fma((r1).xyxx,(C_cb0[24]).xyxx,(C_cb0[24]).zwzz);r1.xy=nativeValue52.xy;
vec4 nativeValue53=texture(C_t3_s4,((r1).xyxx).xy).xyzw;r1.x=nativeValue53.x;
vec4 nativeValue54=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(fma((r0).zzzz,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r0.z=nativeValue55.z;
vec4 nativeValue56=fma((C_cb0[28]).xyzx,(r0).zzzz,(C_cb0[27]).xyzx);r1.xyz=nativeValue56.xyz;
vec4 nativeValue57=sourceSat(((r0).yyyy)+((r1).xxxx));r0.y=nativeValue57.y;
vec4 nativeValue58=((r0).yyyy)*((r0).wwww);r2.w=nativeValue58.w;
vec4 nativeValue59=((v3).yyyy)+((C_cb0[57]).zzzz);r0.y=nativeValue59.y;
vec4 nativeValue60=sourceSat(fma((C_cb0[57]).yyyy,abs((r0).yyyy),(C_cb0[57]).xxxx));r0.y=nativeValue60.y;
vec4 nativeValue61=log2((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*((C_cb0[58]).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=exp2((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=fma((r2).wwww,(r0).yyyy,uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue64.z;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue65.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue66=((v3).yyyy)+((C_cb0[34]).zzzz);r0.z=nativeValue66.z;
vec4 nativeValue67=sourceSat(fma((C_cb0[34]).yyyy,abs((r0).zzzz),(C_cb0[34]).xxxx));r0.z=nativeValue67.z;
vec4 nativeValue68=((v3).yyyy)+((C_cb0[33]).zzzz);r0.w=nativeValue68.w;
vec4 nativeValue69=sourceSat(fma((C_cb0[33]).yyyy,abs((r0).wwww),(C_cb0[33]).xxxx));r0.w=nativeValue69.w;
vec4 nativeValue70=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue70.z;
vec4 nativeValue71=fma((C_cb0[32]).xxxx,(r0).zzzz,(r0).wwww);r0.z=nativeValue71.z;
vec4 nativeValue72=fma((v3).xyxx,(C_cb0[29]).xyxx,(C_cb0[29]).zwzz);r4.xy=nativeValue72.xy;
vec4 nativeValue73=texture(C_t2_s4,((r4).xyxx).xy).yzwx;r0.w=nativeValue73.w;
vec4 nativeValue74=fma((r0).wwww,(C_cb0[36]).xxxx,(C_cb0[36]).yyyy);r1.w=nativeValue74.w;
vec4 nativeValue75=fma((r0).wwww,(C_cb0[41]).xxxx,(C_cb0[41]).yyyy);r0.w=nativeValue75.w;
vec4 nativeValue76=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue76.w;
vec4 nativeValue77=((r1).wwww)*((r3).wwww);r1.w=nativeValue77.w;
vec4 nativeValue78=((r1).wwww)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r1.w=nativeValue78.w;
vec4 nativeValue79=sourceSat(fma((r0).zzzz,(C_cb0[35]).xxxx,(r1).wwww));r0.z=nativeValue79.z;
vec4 nativeValue80=fma((C_cb0[38]).xyzx,(r0).zzzz,(C_cb0[37]).xyzx);r4.xyz=nativeValue80.xyz;
vec4 nativeValue81=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue81.z;
vec4 nativeValue82=((r0).wwww)*((r0).zzzz);r0.z=nativeValue82.z;
vec4 nativeValue83=((r0).zzzz)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r0.z=nativeValue83.z;
vec4 nativeValue84=((v3).yyyy)+((C_cb0[39]).zzzz);r0.w=nativeValue84.w;
vec4 nativeValue85=sourceSat(fma((C_cb0[39]).yyyy,abs((r0).wwww),(C_cb0[39]).xxxx));r0.w=nativeValue85.w;
vec4 nativeValue86=sourceSat(fma((r0).wwww,(C_cb0[40]).xxxx,(r0).zzzz));r0.z=nativeValue86.z;
vec4 nativeValue87=fma((C_cb0[43]).xyzx,(r0).zzzz,(C_cb0[42]).xyzx);r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r4).xyzx)+((r5).xyzx);r4.xyz=nativeValue88.xyz;
vec4 nativeValue89=log2((r0).xxxx);r0.z=nativeValue89.z;
vec4 nativeValue90=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue90.x;
vec4 nativeValue91=fma((C_cb0[49]).xyzx,(r0).xxxx,(C_cb0[48]).xyzx);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=((r0).zzzz)*((C_cb0[44]).xxxx);r0.x=nativeValue92.x;
vec4 nativeValue93=exp2((r0).xxxx);r0.x=nativeValue93.x;
vec4 nativeValue94=sourceSat(fma((r0).xxxx,(C_cb0[45]).xxxx,(C_cb0[45]).yyyy));r0.x=nativeValue94.x;
vec4 nativeValue95=fma((C_cb0[47]).xxyz,(r0).xxxx,(C_cb0[46]).xxyz);r0.xzw=nativeValue95.xzw;
vec4 nativeValue96=((r5).xxyz)+((r0).xxzw);r0.xzw=nativeValue96.xzw;
vec4 nativeValue97=((r0).xxzw)+((r4).xxyz);r0.xzw=nativeValue97.xzw;
vec4 nativeValue98=((v3).yyyy)+((C_cb0[31]).zzzz);r1.w=nativeValue98.w;
vec4 nativeValue99=sourceSat(fma((C_cb0[31]).yyyy,abs((r1).wwww),(C_cb0[31]).xxxx));r1.w=nativeValue99.w;
vec4 nativeValue100=((v3).yyyy)+((C_cb0[30]).zzzz);r3.w=nativeValue100.w;
vec4 nativeValue101=sourceSat(fma((C_cb0[30]).yyyy,abs((r3).wwww),(C_cb0[30]).xxxx));r3.w=nativeValue101.w;
vec4 nativeValue102=((r1).wwww)+(-((r3).wwww));r1.w=nativeValue102.w;
vec4 nativeValue103=fma((C_cb0[32]).xxxx,(r1).wwww,(r3).wwww);r1.w=nativeValue103.w;
vec4 nativeValue104=((r1).wwww)*((r1).wwww);r1.w=nativeValue104.w;
vec4 nativeValue105=fma((r1).wwww,(r0).xzwx,(r1).xyzx);r2.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r0).yyyy)*((r2).xyzw);r0.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r0).xyzx)*((C_cb0[59]).xxxx);r0.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r0).wwww)*((C_cb0[60]).xxxx);r0.w=nativeValue108.w;
vec4 nativeValue109=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue109.xyz;
vec4 nativeValue110=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue110.xyz;
vec4 nativeValue111=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r1.x=nativeValue111.x;
vec4 nativeValue112=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue112.x;
vec4 nativeValue113=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue113.yzw;
vec4 nativeValue114=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue114.y;
vec4 nativeValue115=sqrt((r1).yyyy);r1.y=nativeValue115.y;
vec4 nativeValue116=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue116.x;
vec4 nativeValue117=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue117.x;
vec4 nativeValue118=sqrt((r1).xxxx);r2.x=nativeValue118.x;
vec4 nativeValue119=((r1).wwww)/((r1).yyyy);r1.x=nativeValue119.x;
vec4 nativeValue120=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue120.y;
vec4 nativeValue121=textureLod(C_t15_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r0).xyzx)*((r2).xyzx);r0.xyz=nativeValue122.xyz;
vec4 nativeValue123=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue123.x;
vec4 nativeValue124=sourceSat(fma((r1).yyyy,(C_cb0[4]).xxxx,(C_cb0[4]).yyyy));r1.y=nativeValue124.y;
vec4 nativeValue125=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue125.x;
vec4 nativeValue126=sqrt((r1).xxxx);r3.z=nativeValue126.z;
vec4 nativeValue127=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue127.x;
vec4 nativeValue128=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma((r1).xxxx,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((r0).xyzx,(r4).wwww,(r4).xyzx);r0.xyz=nativeValue131.xyz;
vec4 nativeValue132=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=(-((r3).xyzw))+((r4).xyzw);r4.xyzw=nativeValue134.xyzw;
vec4 nativeValue135=fma((r1).yyyy,(r4).xyzw,(r3).xyzw);r1.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=fma((r2).wwww,(C_cb0[7]).xxxx,-((r2).wwww));r2.x=nativeValue136.x;
vec4 nativeValue137=fma((r1).wwww,(r2).xxxx,(r1).wwww);r1.w=nativeValue137.w;
vec4 nativeValue138=((C_cb0[6]).xxxx)*((C_cb13[1]).xxxx);r2.x=nativeValue138.x;
vec4 nativeValue139=((r1).wwww)*((r2).xxxx);r1.w=nativeValue139.w;
vec4 nativeValue140=fma(-((r2).xxxx),(r2).wwww,(r2).xxxx);r2.x=nativeValue140.x;
vec4 nativeValue141=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((C_cb0[5]).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r0).xyzx)+((r1).xyzx);r0.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue144.xyz;
vec4 nativeValue145=(r0).wwww;o0.w=nativeValue145.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
