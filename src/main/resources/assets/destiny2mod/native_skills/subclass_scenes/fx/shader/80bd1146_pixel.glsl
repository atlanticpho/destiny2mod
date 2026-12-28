#version 430
uniform vec4 C_cb0[151];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s2;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;
uniform sampler2D C_t10_load;uniform int C_t10_mipCount;uniform vec4 C_t10_outOfBounds;
vec4 sourceLoad_t10(uvec4 address){if(address.w>=uint(C_t10_mipCount))return C_t10_outOfBounds;ivec2 extent=textureSize(C_t10_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t10_outOfBounds;return texelFetch(C_t10_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xxxy))*0xffffffffu);r0.zw=nativeValue1.zw;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzw)))+(floatBitsToUint((r1).xxxy)));r0.zw=nativeValue3.zw;
vec4 nativeValue4=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzw))));r0.zw=nativeValue4.zw;
vec4 nativeValue5=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r1.x=nativeValue5.x;
vec4 nativeValue6=(abs((r0).yyyy))+(abs((r0).xxxx));r1.y=nativeValue6.y;
vec4 nativeValue7=((r1).xxxx)/((r1).yyyy);r1.x=nativeValue7.x;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).yyyy))*0xffffffffu);r1.y=nativeValue8.y;
vec4 nativeValue9=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue9.z;
vec4 nativeValue10=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r1.x=nativeValue10.x;
vec4 nativeValue11=fract((r1).xxxx);r1.x=nativeValue11.x;
vec4 nativeValue12=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue12.x;
vec4 nativeValue13=fma((r1).xxxx,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),uintBitsToFloat(uvec4(0x3ea0d973u,0x3ea0d973u,0x3ea0d973u,0x3ea0d973u)));r1.x=nativeValue13.x;
vec4 nativeValue14=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f4bb7efu,0x3f4bb7efu,0x3f4bb7efu,0x3f4bb7efu)));r1.x=nativeValue14.x;
vec4 nativeValue15=mix(uintBitsToFloat(uvec4(0x40300008u,0x40300008u,0x40300008u,0x40300008u)),(r1).xxxx,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r1.x=nativeValue15.x;
vec4 nativeValue16=fma((r1).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=((r0).wwww)*((r0).zzzz);r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue18.z;
vec4 nativeValue19=fract((r0).zzzz);r2.x=nativeValue19.x;
vec4 nativeValue20=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r2.y=nativeValue20.y;
vec4 nativeValue21=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue21.x;
vec4 nativeValue22=sqrt((r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=fma((r2).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue23.yz;
vec4 nativeValue24=sqrt((r2).yyyy);r0.w=nativeValue24.w;
vec4 nativeValue25=log2((r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)*((C_cb0[118]).xxxx);r0.w=nativeValue26.w;
vec4 nativeValue27=exp2((r0).wwww);r0.w=nativeValue27.w;
vec4 nativeValue28=texture(C_t2_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue28.y;
vec4 nativeValue29=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue29.y;
vec4 nativeValue30=log2((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((C_cb0[132]).xxxx);r0.y=nativeValue31.y;
vec4 nativeValue32=exp2((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).yyyy)*((C_cb0[129]).xxxx);r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((C_cb0[133]).xxxx);r0.y=nativeValue34.y;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+(-((C_cb0[137]).xxxx));r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.y=nativeValue36.y;
vec4 nativeValue37=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue37.y;
vec4 nativeValue38=((r1).yyyy)+(-((C_cb0[12]).zzzx));r1.zw=nativeValue38.zw;
vec4 nativeValue39=sourceSat(((r1).zzzw)*((C_cb0[12]).wwwy));r1.zw=nativeValue39.zw;
vec4 nativeValue40=fma((r1).zzzz,(r0).zzzz,(C_cb0[137]).xxxx);r0.z=nativeValue40.z;
vec4 nativeValue41=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r1).yyyy,(C_cb0[14]).xxxx))*0xffffffffu);r1.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat(uvec4(greaterThanEqual((r1).yyyy,(C_cb0[14]).xxxx))*0xffffffffu);r1.y=nativeValue43.y;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r1).wwww)));r0.z=nativeValue44.z;
vec4 nativeValue45=sourceSat(mix((r0).zzzz,(r1).zzzz,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u))));r0.z=nativeValue45.z;
vec4 nativeValue46=log2((r0).zzzz);r0.z=nativeValue46.z;
vec4 nativeValue47=((r0).zzzz)*((C_cb0[143]).xxxx);r0.z=nativeValue47.z;
vec4 nativeValue48=exp2((r0).zzzz);r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual((r1).xxxx,-((r1).xxxx)))*0xffffffffu);r0.z=nativeValue50.z;
vec4 nativeValue51=fract((r1).xxxx);r1.x=nativeValue51.x;
vec4 nativeValue52=mix(-((r1).xxxx),(r1).xxxx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.z=nativeValue52.z;
vec4 nativeValue53=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fa0d973u,0x3fa0d973u,0x3fa0d973u,0x3fa0d973u)),uintBitsToFloat(uvec4(0xbf20d973u,0xbf20d973u,0xbf20d973u,0xbf20d973u)));r0.z=nativeValue53.z;
vec4 nativeValue54=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue54.x;
vec4 nativeValue55=(abs((r0).zzzz))/((r1).xxxx);r0.z=nativeValue55.z;
vec4 nativeValue56=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e22f983u,0x3e22f983u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x00000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue56.xy;
vec4 nativeValue57=roundEven((r1).xxxy);r1.zw=nativeValue57.zw;
vec4 nativeValue58=(-((r1).zwzz))+((r1).xyxx);r1.xy=nativeValue58.xy;
vec4 nativeValue59=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r1.zw=nativeValue59.zw;
vec4 nativeValue60=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue60.xy;
vec4 nativeValue61=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r1.zw=nativeValue61.zw;
vec4 nativeValue62=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue62.xy;
vec4 nativeValue63=((r0).wwww)*((r1).xxxy);r0.zw=nativeValue63.zw;
vec4 nativeValue64=fma((r0).zwzz,(v3).xyxx,(v3).zwzz);r1.xy=nativeValue64.xy;
vec4 nativeValue65=fma((r0).zzzw,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue65.zw;
vec4 nativeValue66=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue66.zw;
vec4 nativeValue67=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue67.zw;
vec4 nativeValue68=fma((r0).zzzw,(C_cb0[14]).zzzz,(r1).xxxy);r0.zw=nativeValue68.zw;
vec4 nativeValue69=texture(C_t2_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue69.z;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue70.zw;
vec4 nativeValue71=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue71.xy;
vec4 nativeValue72=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue72.xy;
vec4 nativeValue73=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue73.xy;
vec4 nativeValue74=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue74.w;
vec4 nativeValue75=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue75.w;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue77.w;
vec4 nativeValue78=sourceSat((-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r1.x=nativeValue78.x;
vec4 nativeValue79=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.w=nativeValue79.w;
vec4 nativeValue80=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue80.w;
vec4 nativeValue81=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue81.w;
vec4 nativeValue82=((r0).zzzz)+(-((r1).xxxx));r0.z=nativeValue82.z;
vec4 nativeValue83=((r0).zzzz)*((C_cb0[129]).xxxx);r1.x=nativeValue83.x;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue84.y;
vec4 nativeValue85=texture(C_t1_s2,((r1).xyxx).xy).xzyw;r0.z=nativeValue85.z;
vec4 nativeValue86=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue86.z;
vec4 nativeValue87=log2((r0).zzzz);r0.z=nativeValue87.z;
vec4 nativeValue88=((r0).zzzz)*((C_cb0[129]).xxxx);r0.z=nativeValue88.z;
vec4 nativeValue89=exp2((r0).zzzz);r0.z=nativeValue89.z;
vec4 nativeValue90=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue90.z;
vec4 nativeValue91=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue91.y;
vec4 nativeValue92=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue92.xy;
vec4 nativeValue93=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue93.xy;
vec4 nativeValue94=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue94.xy;
vec4 nativeValue95=fma((r1).xyxx,(C_cb0[113]).xxxx,(v0).xyxx);r1.xy=nativeValue95.xy;
vec4 nativeValue96=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue96.xy;
vec4 nativeValue97=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.z=nativeValue97.z;
vec4 nativeValue98=sqrt((r0).zzzz);r0.z=nativeValue98.z;
vec4 nativeValue99=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc0555554u,0xc0555554u,0xc0555554u,0xc0555554u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue99.z;
vec4 nativeValue100=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue100.z;
vec4 nativeValue101=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue101.y;
vec4 nativeValue102=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue102.z;
vec4 nativeValue103=inversesqrt((r0).zzzz);r0.z=nativeValue103.z;
vec4 nativeValue104=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue105.z;
vec4 nativeValue106=inversesqrt((r0).zzzz);r0.z=nativeValue106.z;
vec4 nativeValue107=((r0).zzzz)*((v2).xyzx);r3.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue108.z;
vec4 nativeValue109=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue109.z;
vec4 nativeValue110=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3faaaaa8u,0x3faaaaa8u,0x3faaaaa8u,0x3faaaaa8u)));r0.z=nativeValue110.z;
vec4 nativeValue111=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue111.z;
vec4 nativeValue112=sourceSat(((r0).zzzz)*((r0).yyyy));r0.y=nativeValue112.y;
vec4 nativeValue113=sourceSat(fma((r0).xxxx,(v4).xxxx,(v4).yyyy));r0.z=nativeValue113.z;
vec4 nativeValue114=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue114.x;
vec4 nativeValue115=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue115.x;
vec4 nativeValue116=sourceSat(fma((r0).zzzz,(C_cb0[145]).xxxx,(r0).yyyy));r0.y=nativeValue116.y;
vec4 nativeValue117=sourceSat(((r0).yyyy)*((v5).wwww));r0.y=nativeValue117.y;
vec4 nativeValue118=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue118.z;
vec4 nativeValue119=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue119.y;
vec4 nativeValue120=((r0).wwww)*((r0).yyyy);r0.y=nativeValue120.y;
vec4 nativeValue121=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue121.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue122=((r0).xxxx)+((r0).xxxx);r0.z=nativeValue122.z;
vec4 nativeValue123=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue123.z;
vec4 nativeValue124=vec4(dot(((C_cb0[100]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue124.w;
vec4 nativeValue125=(-((r0).wwww))+((C_cb0[100]).xyzx);r1.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((C_cb0[101]).xxxx,(r1).xyzx,(r0).wwww);r1.xyz=nativeValue126.xyz;
vec4 nativeValue127=vec4(dot(((C_cb0[102]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue127.w;
vec4 nativeValue128=(-((r0).wwww))+((C_cb0[102]).xyzx);r3.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((C_cb0[103]).xxxx,(r3).xyzx,(r0).wwww);r3.xyz=nativeValue129.xyz;
vec4 nativeValue130=(-((r1).xyzx))+((r3).xyzx);r4.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((r0).zzzz,(r4).xyzx,(r1).xyzx);r4.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r1).xyzx)+(-((r3).xyzx));r1.xyz=nativeValue132.xyz;
vec4 nativeValue133=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.z=nativeValue133.z;
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint((r0).zzzz)));r4.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue135.z;
vec4 nativeValue136=uintBitsToFloat(uvec4(greaterThanEqual((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue136.x;
vec4 nativeValue137=((r0).zzzz)+((r0).zzzz);r0.z=nativeValue137.z;
vec4 nativeValue138=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue138.z;
vec4 nativeValue139=fma((r0).zzzz,(r1).xyzx,(r3).xyzx);r1.xyz=nativeValue139.xyz;
vec4 nativeValue140=mix((r4).xxyz,(r1).xxyz,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.xzw=nativeValue140.xzw;
vec4 nativeValue141=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue141.xzw;
vec4 nativeValue142=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue142.xzw;
vec4 nativeValue143=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue143.xzw;
vec4 nativeValue144=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue144.xzw;
vec4 nativeValue145=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue145.xzw;
vec4 nativeValue146=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue146.xzw;
vec4 nativeValue147=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue147.x;
vec4 nativeValue148=sqrt((r1).xxxx);r1.x=nativeValue148.x;
vec4 nativeValue149=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue149.y;
vec4 nativeValue150=sourceSat(fma((r1).xxxx,(C_cb0[150]).xxxx,(C_cb0[150]).yyyy));r1.x=nativeValue150.x;
vec4 nativeValue151=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue151.y;
vec4 nativeValue152=sqrt((r1).yyyy);r2.z=nativeValue152.z;
vec4 nativeValue153=textureLod(C_t21_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue153.y;
vec4 nativeValue154=textureLod(C_t20_s4,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue154.xyzw;
vec4 nativeValue155=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=((r0).xxzw)*((r3).wwww);r0.xzw=nativeValue157.xzw;
vec4 nativeValue158=fma((r0).xxzw,uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x40000000u,0x40000000u)),(r3).xxyz);r0.xzw=nativeValue158.xzw;
vec4 nativeValue159=texture(C_t11_s3,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=texture(C_t13_s3,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue161.xyzw;
vec4 nativeValue162=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue163.xyz;
vec4 nativeValue164=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue165.xzw;
vec4 nativeValue166=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue166.xyz;
vec4 nativeValue167=(r0).yyyy;o0.w=nativeValue167.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
