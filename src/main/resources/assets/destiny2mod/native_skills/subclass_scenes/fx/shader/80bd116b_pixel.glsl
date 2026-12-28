#version 430
uniform vec4 C_cb0[153];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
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
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[113]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue4.xy;
vec4 nativeValue5=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0555554u,0xc0555554u,0xc0555554u,0xc0555554u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue7.x;
vec4 nativeValue8=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue9.yz;
vec4 nativeValue10=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yzyy))*0xffffffffu);r1.xy=nativeValue10.xy;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r0).yyyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue11.zw;
vec4 nativeValue12=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue12.xy;
vec4 nativeValue13=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue13.xy;
vec4 nativeValue14=(-(abs((r0).zzzz)))+(abs((r0).yyyy));r0.w=nativeValue14.w;
vec4 nativeValue15=(abs((r0).zzzz))+(abs((r0).yyyy));r1.z=nativeValue15.z;
vec4 nativeValue16=((r0).wwww)/((r1).zzzz);r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).zzzz))*0xffffffffu);r1.z=nativeValue17.z;
vec4 nativeValue18=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.w=nativeValue18.w;
vec4 nativeValue19=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.w=nativeValue19.w;
vec4 nativeValue20=fract((r0).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),uintBitsToFloat(uvec4(0x3ea0d973u,0x3ea0d973u,0x3ea0d973u,0x3ea0d973u)));r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f4bb7efu,0x3f4bb7efu,0x3f4bb7efu,0x3f4bb7efu)));r0.w=nativeValue23.w;
vec4 nativeValue24=mix(uintBitsToFloat(uvec4(0x40300008u,0x40300008u,0x40300008u,0x40300008u)),(r0).wwww,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r1).wwww,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.y=nativeValue25.y;
vec4 nativeValue26=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue26.x;
vec4 nativeValue27=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r1.x=nativeValue27.x;
vec4 nativeValue28=fract((r1).xxxx);r1.x=nativeValue28.x;
vec4 nativeValue29=vec4(dot((abs((r0).yzyy)).xy,(abs((r0).yzyy)).xy));r1.y=nativeValue29.y;
vec4 nativeValue30=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue30.y;
vec4 nativeValue31=sqrt((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=fma((r1).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r1.xz=nativeValue32.xz;
vec4 nativeValue33=sqrt((r1).yyyy);r0.z=nativeValue33.z;
vec4 nativeValue34=log2((r0).zzzz);r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).zzzz)*((C_cb0[118]).xxxx);r0.z=nativeValue35.z;
vec4 nativeValue36=exp2((r0).zzzz);r0.z=nativeValue36.z;
vec4 nativeValue37=texture(C_t2_s1,((r1).xzxx).xy).xyzw;r1.x=nativeValue37.x;
vec4 nativeValue38=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue38.x;
vec4 nativeValue39=log2((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=((r1).xxxx)*((C_cb0[132]).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=exp2((r1).xxxx);r1.x=nativeValue41.x;
vec4 nativeValue42=((r1).xxxx)*((C_cb0[129]).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=((r1).xxxx)*((C_cb0[133]).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+(-((C_cb0[137]).xxxx));r1.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.z=nativeValue45.z;
vec4 nativeValue46=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue46.z;
vec4 nativeValue47=((r1).zzzz)+(-((C_cb0[12]).zxzz));r2.xy=nativeValue47.xy;
vec4 nativeValue48=sourceSat(((r2).xyxx)*((C_cb0[12]).wyww));r2.xy=nativeValue48.xy;
vec4 nativeValue49=fma((r2).xxxx,(r1).yyyy,(C_cb0[137]).xxxx);r1.y=nativeValue49.y;
vec4 nativeValue50=(-((r2).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((r1).zzzz,(C_cb0[14]).xxxx))*0xffffffffu);r2.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat(uvec4(greaterThanEqual((r1).zzzz,(C_cb0[14]).xxxx))*0xffffffffu);r1.z=nativeValue52.z;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r2).xxxx)));r1.y=nativeValue53.y;
vec4 nativeValue54=sourceSat(mix((r1).yyyy,(r1).wwww,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u))));r1.y=nativeValue54.y;
vec4 nativeValue55=log2((r1).yyyy);r1.y=nativeValue55.y;
vec4 nativeValue56=((r1).yyyy)*((C_cb0[143]).xxxx);r1.y=nativeValue56.y;
vec4 nativeValue57=exp2((r1).yyyy);r1.y=nativeValue57.y;
vec4 nativeValue58=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,-((r0).wwww)))*0xffffffffu);r1.y=nativeValue59.y;
vec4 nativeValue60=fract((r0).wwww);r0.w=nativeValue60.w;
vec4 nativeValue61=mix(-((r0).wwww),(r0).wwww,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.w=nativeValue61.w;
vec4 nativeValue62=fma((r0).wwww,uintBitsToFloat(uvec4(0x3fa0d973u,0x3fa0d973u,0x3fa0d973u,0x3fa0d973u)),uintBitsToFloat(uvec4(0xbf20d973u,0xbf20d973u,0xbf20d973u,0xbf20d973u)));r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue63.y;
vec4 nativeValue64=(abs((r0).wwww))/((r1).yyyy);r0.w=nativeValue64.w;
vec4 nativeValue65=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e22f983u,0x3e22f983u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u)));r1.yz=nativeValue65.yz;
vec4 nativeValue66=roundEven((r1).yzyy);r2.xy=nativeValue66.xy;
vec4 nativeValue67=((r1).yyzy)+(-((r2).xxyx));r1.yz=nativeValue67.yz;
vec4 nativeValue68=fma(abs((r1).yzyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue68.xy;
vec4 nativeValue69=((r1).yyzy)*((r2).xxyx);r1.yz=nativeValue69.yz;
vec4 nativeValue70=fma(abs((r1).yzyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r2.xy=nativeValue70.xy;
vec4 nativeValue71=((r1).yyzy)*((r2).xxyx);r1.yz=nativeValue71.yz;
vec4 nativeValue72=((r0).zzzz)*((r1).yyyz);r0.zw=nativeValue72.zw;
vec4 nativeValue73=fma((r0).zzwz,(v3).xxyx,(v3).zzwz);r1.yz=nativeValue73.yz;
vec4 nativeValue74=fma((r0).zzzw,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue74.zw;
vec4 nativeValue75=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue75.zw;
vec4 nativeValue76=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue76.zw;
vec4 nativeValue77=fma((r0).zzzw,(C_cb0[14]).zzzz,(r1).yyyz);r0.zw=nativeValue77.zw;
vec4 nativeValue78=texture(C_t2_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue78.z;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue79.zw;
vec4 nativeValue80=((v6).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue80.xy;
vec4 nativeValue81=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue81.yz;
vec4 nativeValue82=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue82.xy;
vec4 nativeValue83=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue83.w;
vec4 nativeValue84=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue84.w;
vec4 nativeValue85=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue85.w;
vec4 nativeValue86=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue86.w;
vec4 nativeValue87=sourceSat((-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r1.y=nativeValue87.y;
vec4 nativeValue88=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.w=nativeValue88.w;
vec4 nativeValue89=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue89.w;
vec4 nativeValue90=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue90.w;
vec4 nativeValue91=((r0).zzzz)+(-((r1).yyyy));r0.z=nativeValue91.z;
vec4 nativeValue92=((r0).zzzz)*((C_cb0[129]).xxxx);r2.x=nativeValue92.x;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.y=nativeValue93.y;
vec4 nativeValue94=texture(C_t1_s2,((r2).xyxx).xy).xzyw;r0.z=nativeValue94.z;
vec4 nativeValue95=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue95.z;
vec4 nativeValue96=log2((r0).zzzz);r0.z=nativeValue96.z;
vec4 nativeValue97=((r0).zzzz)*((C_cb0[129]).xxxx);r0.z=nativeValue97.z;
vec4 nativeValue98=exp2((r0).zzzz);r0.z=nativeValue98.z;
vec4 nativeValue99=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue99.z;
vec4 nativeValue100=((r1).xxxx)*((r0).zzzz);r0.z=nativeValue100.z;
vec4 nativeValue101=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue101.x;
vec4 nativeValue102=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue102.z;
vec4 nativeValue103=inversesqrt((r0).zzzz);r0.z=nativeValue103.z;
vec4 nativeValue104=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue105.z;
vec4 nativeValue106=inversesqrt((r0).zzzz);r0.z=nativeValue106.z;
vec4 nativeValue107=((r0).zzzz)*((v2).xyzx);r2.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue108.z;
vec4 nativeValue109=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue109.z;
vec4 nativeValue110=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3faaaaa8u,0x3faaaaa8u,0x3faaaaa8u,0x3faaaaa8u)));r0.z=nativeValue110.z;
vec4 nativeValue111=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue111.z;
vec4 nativeValue112=sourceSat(((r0).zzzz)*((r0).xxxx));r0.x=nativeValue112.x;
vec4 nativeValue113=sourceSat(fma((r0).yyyy,(v4).xxxx,(v4).yyyy));r0.z=nativeValue113.z;
vec4 nativeValue114=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf96969au,0xbf96969au,0xbf96969au,0xbf96969au)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue114.y;
vec4 nativeValue115=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue115.y;
vec4 nativeValue116=sourceSat(fma((r0).zzzz,(C_cb0[145]).xxxx,(r0).xxxx));r0.x=nativeValue116.x;
vec4 nativeValue117=sourceSat(fma(abs((r3).yyyy),uintBitsToFloat(uvec4(0xbf93b13au,0xbf93b13au,0xbf93b13au,0xbf93b13au)),uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u))));r0.z=nativeValue117.z;
vec4 nativeValue118=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue118.x;
vec4 nativeValue119=sourceSat(((r0).xxxx)*((v5).wwww));r0.x=nativeValue119.x;
vec4 nativeValue120=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue120.z;
vec4 nativeValue121=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue121.x;
vec4 nativeValue122=((r0).wwww)*((r0).xxxx);r0.x=nativeValue122.x;
vec4 nativeValue123=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue123.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue124=((r0).yyyy)+((r0).yyyy);r0.z=nativeValue124.z;
vec4 nativeValue125=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue125.z;
vec4 nativeValue126=vec4(dot(((C_cb0[100]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue126.w;
vec4 nativeValue127=(-((r0).wwww))+((C_cb0[100]).xyzx);r1.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((C_cb0[101]).xxxx,(r1).xyzx,(r0).wwww);r1.xyz=nativeValue128.xyz;
vec4 nativeValue129=vec4(dot(((C_cb0[102]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue129.w;
vec4 nativeValue130=(-((r0).wwww))+((C_cb0[102]).xyzx);r2.xyz=nativeValue130.xyz;
vec4 nativeValue131=fma((C_cb0[103]).xxxx,(r2).xyzx,(r0).wwww);r2.xyz=nativeValue131.xyz;
vec4 nativeValue132=(-((r1).xyzx))+((r2).xyzx);r4.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r0).zzzz,(r4).xyzx,(r1).xyzx);r4.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r1).xyzx)+(-((r2).xyzx));r1.xyz=nativeValue134.xyz;
vec4 nativeValue135=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.z=nativeValue135.z;
vec4 nativeValue136=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint((r0).zzzz)));r4.xyz=nativeValue136.xyz;
vec4 nativeValue137=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue137.z;
vec4 nativeValue138=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.y=nativeValue138.y;
vec4 nativeValue139=((r0).zzzz)+((r0).zzzz);r0.z=nativeValue139.z;
vec4 nativeValue140=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue140.z;
vec4 nativeValue141=fma((r0).zzzz,(r1).xyzx,(r2).xyzx);r1.xyz=nativeValue141.xyz;
vec4 nativeValue142=mix((r4).xxyz,(r1).xxyz,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.yzw=nativeValue142.yzw;
vec4 nativeValue143=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue143.yzw;
vec4 nativeValue144=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue144.yzw;
vec4 nativeValue145=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue145.yzw;
vec4 nativeValue146=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue146.yzw;
vec4 nativeValue147=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue147.yzw;
vec4 nativeValue148=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue148.yzw;
vec4 nativeValue149=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue149.x;
vec4 nativeValue150=sqrt((r1).xxxx);r1.x=nativeValue150.x;
vec4 nativeValue151=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue151.y;
vec4 nativeValue152=sourceSat(fma((r1).xxxx,(C_cb0[152]).xxxx,(C_cb0[152]).yyyy));r1.x=nativeValue152.x;
vec4 nativeValue153=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue153.y;
vec4 nativeValue154=sqrt((r1).yyyy);r3.z=nativeValue154.z;
vec4 nativeValue155=textureLod(C_t21_s4,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue155.y;
vec4 nativeValue156=textureLod(C_t20_s4,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue157.xyzw;
vec4 nativeValue158=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r0).yyzw)*((r2).wwww);r0.yzw=nativeValue159.yzw;
vec4 nativeValue160=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40200000u,0x40200000u,0x40200000u)),(r2).xxyz);r0.yzw=nativeValue160.yzw;
vec4 nativeValue161=texture(C_t11_s3,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue161.xyzw;
vec4 nativeValue162=texture(C_t13_s3,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue164.xyzw;
vec4 nativeValue165=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue167.yzw;
vec4 nativeValue168=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue168.xyz;
vec4 nativeValue169=(r0).xxxx;o0.w=nativeValue169.w;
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
