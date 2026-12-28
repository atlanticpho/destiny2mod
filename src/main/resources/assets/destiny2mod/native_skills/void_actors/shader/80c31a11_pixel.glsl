#version 430
uniform vec4 C_cb0[59];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t1_s4;
uniform sampler2D C_t2_s4;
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
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[25]).xyxx,(C_cb0[25]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s4,((r0).xyxx).xy).yxzw;r0.x=nativeValue1.x;
vec4 nativeValue2=(-((v4).xxyz))+((C_cb12[14]).xxyz);r0.yzw=nativeValue2.yzw;
vec4 nativeValue3=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue3.x;
vec4 nativeValue4=inversesqrt((r1).xxxx);r1.x=nativeValue4.x;
vec4 nativeValue5=((r0).yzwy)*((r1).xxxx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r0).yzwy).xyz,((C_cb12[6]).xyzx).xyz));r0.y=nativeValue6.y;
vec4 nativeValue7=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue8.z;
vec4 nativeValue9=sourceSat(fma((r0).zzzz,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue10.zw;
vec4 nativeValue11=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue11.xy;
vec4 nativeValue12=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue12.xy;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue13.xy;
vec4 nativeValue14=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue14.x;
vec4 nativeValue15=fma((r1).xxxx,(C_cb0[1]).yyyy,(C_cb0[1]).xxxx);r1.x=nativeValue15.x;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=(-(abs((r0).yyyy)))+((r1).xxxx);r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(fma((r0).yyyy,(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r1.x=nativeValue18.x;
vec4 nativeValue19=((r0).wwww)*((r1).xxxx);r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*((r0).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=((r0).wwww)*((C_cb0[24]).xxxx);r1.x=nativeValue21.x;
vec4 nativeValue22=fma((v3).xxyx,(C_cb0[12]).xxyx,(C_cb0[12]).zzwz);r1.yz=nativeValue22.yz;
vec4 nativeValue23=texture(C_t1_s4,((r1).yzyy).xy).zxyw;r1.yz=nativeValue23.yz;
vec4 nativeValue24=sourceSat(fma((r0).xxxx,(r1).zzzz,(r1).xxxx));r0.x=nativeValue24.x;
vec4 nativeValue25=fma((r1).yyyy,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy);r1.x=nativeValue25.x;
vec4 nativeValue26=fma((C_cb0[27]).xxxx,(r0).xxxx,(C_cb0[26]).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=fma((r0).xxxx,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy);r0.x=nativeValue27.x;
vec4 nativeValue28=fma((r0).wwww,(C_cb0[24]).xxxx,(r0).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(fma((r0).yyyy,(C_cb0[29]).xxxx,(C_cb0[29]).yyyy));r0.w=nativeValue29.w;
vec4 nativeValue30=sourceSat(fma((r0).yyyy,(C_cb0[55]).xxxx,(C_cb0[55]).yyyy));r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((C_cb0[56]).xxxx);r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).wwww)*((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((C_cb0[30]).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).wwww)*((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu))));r0.x=nativeValue35.x;
vec4 nativeValue36=fma((C_cb0[32]).xxxx,(r0).xxxx,(C_cb0[31]).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=fma((C_cb0[47]).yyyy,(r0).xxxx,(C_cb0[47]).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue38.x;
vec4 nativeValue39=((v3).yyyy)+((C_cb0[49]).zzzz);r1.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(fma((C_cb0[49]).yyyy,abs((r1).yyyy),(C_cb0[49]).xxxx));r1.y=nativeValue40.y;
vec4 nativeValue41=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue41.y;
vec4 nativeValue42=fma((C_cb0[50]).yyyy,(r1).yyyy,(C_cb0[50]).xxxx);r1.y=nativeValue42.y;
vec4 nativeValue43=sourceSat(fma((r0).zzzz,(C_cb0[48]).xxxx,(C_cb0[48]).yyyy));r1.z=nativeValue43.z;
vec4 nativeValue44=((r1).yyyy)*((r1).zzzz);r1.y=nativeValue44.y;
vec4 nativeValue45=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue45.y;
vec4 nativeValue46=((r0).wwww)*((r1).yyyy);r0.w=nativeValue46.w;
vec4 nativeValue47=sourceSat(fma((r0).wwww,(C_cb0[51]).xxxx,(C_cb0[51]).yyyy));r0.w=nativeValue47.w;
vec4 nativeValue48=fma((C_cb0[52]).yyyy,(r0).wwww,(C_cb0[52]).xxxx);r0.w=nativeValue48.w;
vec4 nativeValue49=sourceSat(fma((r0).zzzz,(C_cb0[42]).xxxx,(C_cb0[42]).yyyy));r1.y=nativeValue49.y;
vec4 nativeValue50=sourceSat(fma((r0).zzzz,(C_cb0[46]).xxxx,(C_cb0[46]).yyyy));r0.z=nativeValue50.z;
vec4 nativeValue51=fma((v3).xxxy,(C_cb0[39]).xxxy,(C_cb0[39]).zzzw);r1.zw=nativeValue51.zw;
vec4 nativeValue52=texture(C_t2_s4,((r1).zwzz).xy).zwxy;r1.zw=nativeValue52.zw;
vec4 nativeValue53=((r1).zzzw)+(-((C_cb0[40]).xxxy));r1.zw=nativeValue53.zw;
vec4 nativeValue54=((r1).zzzw)+((v3).xxxy);r1.zw=nativeValue54.zw;
vec4 nativeValue55=fma((r1).zzzw,(C_cb0[41]).xxxy,(C_cb0[41]).zzzw);r1.zw=nativeValue55.zw;
vec4 nativeValue56=texture(C_t3_s4,((r1).zwzz).xy).yzxw;r1.z=nativeValue56.z;
vec4 nativeValue57=((r1).yyyy)*((r1).zzzz);r1.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(fma((r1).yyyy,(C_cb0[43]).xxxx,(C_cb0[43]).yyyy));r1.y=nativeValue58.y;
vec4 nativeValue59=fma((C_cb0[45]).xxyz,(r1).yyyy,(C_cb0[44]).xxyz);r1.yzw=nativeValue59.yzw;
vec4 nativeValue60=sourceSat(((r0).wwww)+((r1).yyyy));r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)*((r0).zzzz);r0.z=nativeValue61.z;
vec4 nativeValue62=((v3).yyyy)+((C_cb0[53]).zzzz);r0.w=nativeValue62.w;
vec4 nativeValue63=sourceSat(fma((C_cb0[53]).yyyy,abs((r0).wwww),(C_cb0[53]).xxxx));r0.w=nativeValue63.w;
vec4 nativeValue64=log2((r0).wwww);r0.w=nativeValue64.w;
vec4 nativeValue65=((r0).wwww)*((C_cb0[54]).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=exp2((r0).wwww);r0.w=nativeValue66.w;
vec4 nativeValue67=((r0).wwww)*((r0).zzzz);r0.z=nativeValue67.z;
vec4 nativeValue68=fma((r0).zzzz,(r0).yyyy,uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r2.w=nativeValue68.w;
vec4 nativeValue69=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue69.y;
vec4 nativeValue70=((r0).yyyy)*((C_cb0[58]).xxxx);r0.y=nativeValue70.y;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue71.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue72=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue72.z;
vec4 nativeValue73=((r1).xxxx)*((r0).zzzz);r0.z=nativeValue73.z;
vec4 nativeValue74=((r0).zzzz)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r0.z=nativeValue74.z;
vec4 nativeValue75=((v3).yyyy)+((C_cb0[10]).zzzz);r1.x=nativeValue75.x;
vec4 nativeValue76=sourceSat(fma((C_cb0[10]).yyyy,abs((r1).xxxx),(C_cb0[10]).xxxx));r1.x=nativeValue76.x;
vec4 nativeValue77=sourceSat(fma((r1).xxxx,(C_cb0[11]).xxxx,(r0).zzzz));r0.z=nativeValue77.z;
vec4 nativeValue78=fma((C_cb0[15]).xyzx,(r0).zzzz,(C_cb0[14]).xyzx);r3.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((v3).xyxx,(C_cb0[18]).xyxx,(C_cb0[18]).zwzz);r4.xy=nativeValue79.xy;
vec4 nativeValue80=texture(C_t1_s4,((r4).xyxx).xy).yzxw;r0.z=nativeValue80.z;
vec4 nativeValue81=fma((r0).zzzz,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy);r0.z=nativeValue81.z;
vec4 nativeValue82=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue82.x;
vec4 nativeValue83=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue83.z;
vec4 nativeValue84=((r0).zzzz)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r0.z=nativeValue84.z;
vec4 nativeValue85=((v3).yyyy)+((C_cb0[16]).zzzz);r1.x=nativeValue85.x;
vec4 nativeValue86=sourceSat(fma((C_cb0[16]).yyyy,abs((r1).xxxx),(C_cb0[16]).xxxx));r1.x=nativeValue86.x;
vec4 nativeValue87=sourceSat(fma((r1).xxxx,(C_cb0[17]).xxxx,(r0).zzzz));r0.z=nativeValue87.z;
vec4 nativeValue88=fma((C_cb0[21]).xyzx,(r0).zzzz,(C_cb0[20]).xyzx);r4.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r3).xyzx)+((r4).xyzx);r3.xyz=nativeValue89.xyz;
vec4 nativeValue90=log2((r0).xxxx);r0.z=nativeValue90.z;
vec4 nativeValue91=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue91.x;
vec4 nativeValue92=fma((C_cb0[38]).xyzx,(r0).xxxx,(C_cb0[37]).xyzx);r4.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r0).zzzz)*((C_cb0[33]).xxxx);r0.x=nativeValue93.x;
vec4 nativeValue94=exp2((r0).xxxx);r0.x=nativeValue94.x;
vec4 nativeValue95=sourceSat(fma((r0).xxxx,(C_cb0[34]).xxxx,(C_cb0[34]).yyyy));r0.x=nativeValue95.x;
vec4 nativeValue96=fma((C_cb0[36]).xyzx,(r0).xxxx,(C_cb0[35]).xyzx);r5.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r4).xyzx)+((r5).xyzx);r4.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r3).xyzx)+((r4).xyzx);r3.xyz=nativeValue98.xyz;
vec4 nativeValue99=((v3).yyyy)+((C_cb0[9]).zzzz);r0.x=nativeValue99.x;
vec4 nativeValue100=sourceSat(fma((C_cb0[9]).yyyy,abs((r0).xxxx),(C_cb0[9]).xxxx));r0.x=nativeValue100.x;
vec4 nativeValue101=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue101.x;
vec4 nativeValue102=fma((r0).xxxx,(r3).xyzx,(r1).yzwy);r1.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r0).wwww)*((r1).xxyz);r0.xzw=nativeValue103.xzw;
vec4 nativeValue104=((r0).xxzw)*((C_cb0[57]).xxxx);r0.xzw=nativeValue104.xzw;
vec4 nativeValue105=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue105.xzw;
vec4 nativeValue106=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue106.xzw;
vec4 nativeValue107=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r1.x=nativeValue107.x;
vec4 nativeValue108=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue108.x;
vec4 nativeValue109=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue109.yzw;
vec4 nativeValue110=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue110.y;
vec4 nativeValue111=sqrt((r1).yyyy);r1.y=nativeValue111.y;
vec4 nativeValue112=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue112.x;
vec4 nativeValue113=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue113.x;
vec4 nativeValue114=sqrt((r1).xxxx);r3.x=nativeValue114.x;
vec4 nativeValue115=((r1).wwww)/((r1).yyyy);r1.x=nativeValue115.x;
vec4 nativeValue116=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.y=nativeValue116.y;
vec4 nativeValue117=textureLod(C_t15_s3,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r0).xxzw)*((r3).xxyz);r0.xzw=nativeValue118.xzw;
vec4 nativeValue119=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue119.x;
vec4 nativeValue120=sourceSat(fma((r1).yyyy,(C_cb0[4]).xxxx,(C_cb0[4]).yyyy));r1.y=nativeValue120.y;
vec4 nativeValue121=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue121.x;
vec4 nativeValue122=sqrt((r1).xxxx);r2.z=nativeValue122.z;
vec4 nativeValue123=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue123.x;
vec4 nativeValue124=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=fma((r1).xxxx,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=fma((r0).xxzw,(r4).wwww,(r4).xxyz);r0.xzw=nativeValue127.xzw;
vec4 nativeValue128=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=(-((r2).xyzw))+((r4).xyzw);r4.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((r1).yyyy,(r4).xyzw,(r2).xyzw);r1.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=fma((r3).wwww,(C_cb0[7]).xxxx,-((r3).wwww));r2.x=nativeValue132.x;
vec4 nativeValue133=fma((r1).wwww,(r2).xxxx,(r1).wwww);r1.w=nativeValue133.w;
vec4 nativeValue134=((C_cb0[6]).xxxx)*((C_cb13[1]).xxxx);r2.x=nativeValue134.x;
vec4 nativeValue135=((r1).wwww)*((r2).xxxx);r1.w=nativeValue135.w;
vec4 nativeValue136=fma(-((r2).xxxx),(r3).wwww,(r2).xxxx);r2.x=nativeValue136.x;
vec4 nativeValue137=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((C_cb0[5]).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r0).xxzw)+((r1).xxyz);r0.xzw=nativeValue139.xzw;
vec4 nativeValue140=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue140.xyz;
vec4 nativeValue141=(r0).yyyy;o0.w=nativeValue141.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
