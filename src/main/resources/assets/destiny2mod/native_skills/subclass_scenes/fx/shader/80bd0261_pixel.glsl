#version 430
uniform vec4 C_cb0[149];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue4.w;
vec4 nativeValue5=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.z=nativeValue5.z;
vec4 nativeValue6=fract((r0).zzzz);r0.z=nativeValue6.z;
vec4 nativeValue7=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue7.z;
vec4 nativeValue8=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),uintBitsToFloat(uvec4(0x3ea0d973u,0x3ea0d973u,0x3ea0d973u,0x3ea0d973u)));r0.z=nativeValue8.z;
vec4 nativeValue9=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f4bb7efu,0x3f4bb7efu,0x3f4bb7efu,0x3f4bb7efu)));r0.z=nativeValue9.z;
vec4 nativeValue10=mix(uintBitsToFloat(uvec4(0x40300008u,0x40300008u,0x40300008u,0x40300008u)),(r0).zzzz,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.z=nativeValue10.z;
vec4 nativeValue11=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,-((r0).zzzz)))*0xffffffffu);r0.w=nativeValue11.w;
vec4 nativeValue12=fract((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=mix(-((r0).zzzz),(r0).zzzz,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fa0d973u,0x3fa0d973u,0x3fa0d973u,0x3fa0d973u)),uintBitsToFloat(uvec4(0xbf20d973u,0xbf20d973u,0xbf20d973u,0xbf20d973u)));r0.z=nativeValue14.z;
vec4 nativeValue15=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.w=nativeValue15.w;
vec4 nativeValue16=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue16.x;
vec4 nativeValue17=sqrt((r0).xwxx);r0.xy=nativeValue17.xy;
vec4 nativeValue18=log2((r0).yyyy);r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).yyyy)*((C_cb0[118]).xxxx);r0.y=nativeValue19.y;
vec4 nativeValue20=exp2((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=(abs((r0).zzzz))/((r0).wwww);r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e22f983u,0x3e22f983u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u)));r0.zw=nativeValue23.zw;
vec4 nativeValue24=roundEven((r0).zwzz);r1.xy=nativeValue24.xy;
vec4 nativeValue25=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue25.zw;
vec4 nativeValue26=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue26.xy;
vec4 nativeValue27=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue27.zw;
vec4 nativeValue28=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue28.xy;
vec4 nativeValue29=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue29.zw;
vec4 nativeValue30=((r0).yyyy)*((r0).zzwz);r0.yz=nativeValue30.yz;
vec4 nativeValue31=fma((r0).yzyy,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue31.xy;
vec4 nativeValue32=fma((r0).yyzy,(C_cb0[10]).xxyx,(C_cb0[10]).zzwz);r0.yz=nativeValue32.yz;
vec4 nativeValue33=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue33.xy;
vec4 nativeValue34=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue34.xy;
vec4 nativeValue35=fma((r1).xxyx,(C_cb0[19]).xxxx,(r0).yyzy);r0.yz=nativeValue35.yz;
vec4 nativeValue36=texture(C_t2_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue36.y;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue37.zw;
vec4 nativeValue38=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue38.xy;
vec4 nativeValue39=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue39.zw;
vec4 nativeValue40=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue40.xy;
vec4 nativeValue41=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue41.z;
vec4 nativeValue42=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue42.z;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue44.z;
vec4 nativeValue45=sourceSat((-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r0.w=nativeValue45.w;
vec4 nativeValue46=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.z=nativeValue46.z;
vec4 nativeValue47=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue47.z;
vec4 nativeValue48=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).yyyy)+(-((r0).wwww));r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)*((C_cb0[129]).xxxx);r1.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.y=nativeValue51.y;
vec4 nativeValue52=texture(C_t1_s2,((r1).xyxx).xy).xyzw;r0.y=nativeValue52.y;
vec4 nativeValue53=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue53.y;
vec4 nativeValue54=log2((r0).yyyy);r0.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*((C_cb0[129]).xxxx);r0.y=nativeValue55.y;
vec4 nativeValue56=exp2((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue57.y;
vec4 nativeValue58=vec4(dot(((C_cb0[14]).xyxx).xy,((v0).xyxx).xy));r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)+((C_cb0[14]).zzzz);r1.x=nativeValue59.x;
vec4 nativeValue60=vec4(dot(((C_cb0[13]).xyxx).xy,((v0).xyxx).xy));r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)+((C_cb0[13]).zzzz);r1.y=nativeValue61.y;
vec4 nativeValue62=texture(C_t2_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue62.w;
vec4 nativeValue63=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue63.w;
vec4 nativeValue64=log2((r0).wwww);r0.w=nativeValue64.w;
vec4 nativeValue65=((r0).wwww)*((C_cb0[132]).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=exp2((r0).wwww);r0.w=nativeValue66.w;
vec4 nativeValue67=((r0).wwww)*((C_cb0[129]).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=((r0).wwww)*((C_cb0[133]).xxxx);r0.w=nativeValue68.w;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+(-((C_cb0[137]).xxxx));r1.x=nativeValue69.x;
vec4 nativeValue70=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.y=nativeValue70.y;
vec4 nativeValue71=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue71.y;
vec4 nativeValue72=((r1).yyyy)+(-((C_cb0[15]).zzzx));r1.zw=nativeValue72.zw;
vec4 nativeValue73=sourceSat(((r1).zzzw)*((C_cb0[15]).wwwy));r1.zw=nativeValue73.zw;
vec4 nativeValue74=fma((r1).zzzz,(r1).xxxx,(C_cb0[137]).xxxx);r1.x=nativeValue74.x;
vec4 nativeValue75=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue75.z;
vec4 nativeValue76=uintBitsToFloat(uvec4(lessThan((r1).yyyy,(C_cb0[18]).xxxx))*0xffffffffu);r1.w=nativeValue76.w;
vec4 nativeValue77=uintBitsToFloat(uvec4(greaterThanEqual((r1).yyyy,(C_cb0[18]).xxxx))*0xffffffffu);r1.y=nativeValue77.y;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint((r1).wwww)));r1.x=nativeValue78.x;
vec4 nativeValue79=sourceSat(mix((r1).xxxx,(r1).zzzz,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u))));r1.x=nativeValue79.x;
vec4 nativeValue80=log2((r1).xxxx);r1.x=nativeValue80.x;
vec4 nativeValue81=((r1).xxxx)*((C_cb0[143]).xxxx);r1.x=nativeValue81.x;
vec4 nativeValue82=exp2((r1).xxxx);r1.x=nativeValue82.x;
vec4 nativeValue83=((r0).wwww)*((r1).xxxx);r0.w=nativeValue83.w;
vec4 nativeValue84=((r0).wwww)*((r0).yyyy);r0.y=nativeValue84.y;
vec4 nativeValue85=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue85.xy;
vec4 nativeValue86=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue86.xy;
vec4 nativeValue87=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue87.xy;
vec4 nativeValue88=fma((r1).xyxx,(C_cb0[113]).xxxx,(v0).xyxx);r1.xy=nativeValue88.xy;
vec4 nativeValue89=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue89.xy;
vec4 nativeValue90=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue90.w;
vec4 nativeValue91=sqrt((r0).wwww);r0.w=nativeValue91.w;
vec4 nativeValue92=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0555554u,0xc0555554u,0xc0555554u,0xc0555554u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue92.w;
vec4 nativeValue93=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue93.w;
vec4 nativeValue94=((r0).yyyy)*((r0).wwww);r0.y=nativeValue94.y;
vec4 nativeValue95=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue95.w;
vec4 nativeValue96=inversesqrt((r0).wwww);r0.w=nativeValue96.w;
vec4 nativeValue97=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue98.w;
vec4 nativeValue99=inversesqrt((r0).wwww);r0.w=nativeValue99.w;
vec4 nativeValue100=((r0).wwww)*((v2).xyzx);r3.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue101.w;
vec4 nativeValue102=vec4(dot(((r0).wwww).xy,((r0).wwww).xy));r0.w=nativeValue102.w;
vec4 nativeValue103=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue103.w;
vec4 nativeValue104=sourceSat(((r0).wwww)*((r0).yyyy));r0.y=nativeValue104.y;
vec4 nativeValue105=sourceSat(fma((r0).xxxx,(v3).xxxx,(v3).yyyy));r0.w=nativeValue105.w;
vec4 nativeValue106=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue106.x;
vec4 nativeValue107=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue107.x;
vec4 nativeValue108=((r0).wwww)*((r0).wwww);r0.w=nativeValue108.w;
vec4 nativeValue109=sourceSat(fma((r0).wwww,(C_cb0[145]).xxxx,(r0).yyyy));r0.y=nativeValue109.y;
vec4 nativeValue110=sourceSat(((r0).yyyy)*((v4).yyyy));r0.y=nativeValue110.y;
vec4 nativeValue111=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue111.w;
vec4 nativeValue112=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue112.y;
vec4 nativeValue113=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue113.y;
vec4 nativeValue114=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue114.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue115=((r0).xxxx)+((r0).xxxx);r0.z=nativeValue115.z;
vec4 nativeValue116=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue116.z;
vec4 nativeValue117=vec4(dot(((C_cb0[100]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue117.w;
vec4 nativeValue118=(-((r0).wwww))+((C_cb0[100]).xyzx);r1.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((C_cb0[101]).xxxx,(r1).xyzx,(r0).wwww);r1.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot(((C_cb0[102]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue120.w;
vec4 nativeValue121=(-((r0).wwww))+((C_cb0[102]).xyzx);r3.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((C_cb0[103]).xxxx,(r3).xyzx,(r0).wwww);r3.xyz=nativeValue122.xyz;
vec4 nativeValue123=(-((r1).xyzx))+((r3).xyzx);r4.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r0).zzzz,(r4).xyzx,(r1).xyzx);r4.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r1).xyzx)+(-((r3).xyzx));r1.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.z=nativeValue126.z;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint((r0).zzzz)));r4.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue128.z;
vec4 nativeValue129=uintBitsToFloat(uvec4(greaterThanEqual((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue129.x;
vec4 nativeValue130=((r0).zzzz)+((r0).zzzz);r0.z=nativeValue130.z;
vec4 nativeValue131=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue131.z;
vec4 nativeValue132=fma((r0).zzzz,(r1).xyzx,(r3).xyzx);r1.xyz=nativeValue132.xyz;
vec4 nativeValue133=mix((r4).xxyz,(r1).xxyz,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.xzw=nativeValue133.xzw;
vec4 nativeValue134=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue134.xzw;
vec4 nativeValue135=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue135.xzw;
vec4 nativeValue136=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue136.xzw;
vec4 nativeValue137=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue137.xzw;
vec4 nativeValue138=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue138.xzw;
vec4 nativeValue139=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue139.xzw;
vec4 nativeValue140=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue140.x;
vec4 nativeValue141=sqrt((r1).xxxx);r1.x=nativeValue141.x;
vec4 nativeValue142=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue142.y;
vec4 nativeValue143=sourceSat(fma((r1).xxxx,(C_cb0[148]).xxxx,(C_cb0[148]).yyyy));r1.x=nativeValue143.x;
vec4 nativeValue144=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue144.y;
vec4 nativeValue145=sqrt((r1).yyyy);r2.z=nativeValue145.z;
vec4 nativeValue146=textureLod(C_t21_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue146.y;
vec4 nativeValue147=textureLod(C_t20_s4,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=fma((r0).xxzw,(r3).wwww,(r3).xxyz);r0.xzw=nativeValue150.xzw;
vec4 nativeValue151=texture(C_t11_s3,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=texture(C_t13_s3,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue152.xyzw;
vec4 nativeValue153=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue154.xyzw;
vec4 nativeValue155=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue156.xyz;
vec4 nativeValue157=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue157.xzw;
vec4 nativeValue158=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue158.xyz;
vec4 nativeValue159=(r0).yyyy;o0.w=nativeValue159.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xy=(Native_TEXCOORD4).xy;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
