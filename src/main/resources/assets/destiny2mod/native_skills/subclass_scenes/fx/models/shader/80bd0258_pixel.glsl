#version 430
uniform vec4 C_cb0[54];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t1_s4;
uniform sampler3D C_t2_s4;
uniform sampler2D C_t3_s4;
uniform sampler2D C_t4_s4;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=((v6).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xyxx,(C_cb0[44]).xyxx,(C_cb0[44]).zwzz);r1.xy=nativeValue1.xy;
vec4 nativeValue2=((r1).xxxx)+((C_cb0[45]).zzzz);r0.w=nativeValue2.w;
vec4 nativeValue3=sourceSat(fma((C_cb0[45]).yyyy,abs((r0).wwww),(C_cb0[45]).xxxx));r0.w=nativeValue3.w;
vec4 nativeValue4=((r1).yyyy)+((C_cb0[46]).zzzz);r1.z=nativeValue4.z;
vec4 nativeValue5=((r1).xyxx)+(-((C_cb0[47]).xyxx));r1.xy=nativeValue5.xy;
vec4 nativeValue6=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r1.x=nativeValue6.x;
vec4 nativeValue7=sqrt((r1).xxxx);r1.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r1).xxxx,(C_cb0[49]).xxxx,(C_cb0[49]).yyyy));r1.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(fma((C_cb0[46]).yyyy,abs((r1).zzzz),(C_cb0[46]).xxxx));r1.y=nativeValue9.y;
vec4 nativeValue10=((r0).wwww)*((r1).yyyy);r0.w=nativeValue10.w;
vec4 nativeValue11=((r1).xxxx)*((r0).wwww);r0.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue12.zw;
vec4 nativeValue13=((r0).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue13.xy;
vec4 nativeValue14=intBitsToFloat(sourceFtoi((r2).xyxx));r1.xy=nativeValue14.xy;
vec4 nativeValue15=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue15.x;
vec4 nativeValue16=fma((r1).xxxx,(C_cb0[1]).yyyy,(C_cb0[1]).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue17.x;
vec4 nativeValue18=(-((v4).xxyz))+((C_cb12[14]).xxyz);r1.yzw=nativeValue18.yzw;
vec4 nativeValue19=vec4(dot(((r1).yzwy).xyz,((C_cb12[6]).xyzx).xyz));r2.x=nativeValue19.x;
vec4 nativeValue20=((r1).xxxx)+(-(abs((r2).xxxx)));r1.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma((r1).xxxx,(C_cb0[40]).xxxx,(C_cb0[40]).yyyy));r2.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(fma((r1).xxxx,(C_cb0[24]).xxxx,(C_cb0[24]).yyyy));r1.x=nativeValue22.x;
vec4 nativeValue23=((r1).xxxx)+(-((C_cb0[23]).xxxx));r1.x=nativeValue23.x;
vec4 nativeValue24=fma((r2).xxxx,(C_cb0[43]).xxxx,(C_cb0[41]).xxxx);r2.y=nativeValue24.y;
vec4 nativeValue25=fma((r2).xxxx,(C_cb0[42]).xxxx,(C_cb0[41]).xxxx);r2.x=nativeValue25.x;
vec4 nativeValue26=fma((r2).yyyy,(r0).wwww,-((r2).xxxx));r0.w=nativeValue26.w;
vec4 nativeValue27=((C_cb0[50]).xxxx)*((C_cb12[13]).yyyy);r2.y=nativeValue27.y;
vec4 nativeValue28=fma((r2).yyyy,(r0).wwww,(r2).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r2.x=nativeValue29.x;
vec4 nativeValue30=inversesqrt((r2).xxxx);r2.y=nativeValue30.y;
vec4 nativeValue31=sqrt((r2).xxxx);r2.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(fma((r2).xxxx,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r2.x=nativeValue32.x;
vec4 nativeValue33=fma((r2).xxxx,(r1).xxxx,(C_cb0[23]).xxxx);r1.x=nativeValue33.x;
vec4 nativeValue34=((r1).yyzw)*((r2).yyyy);r1.yzw=nativeValue34.yzw;
vec4 nativeValue35=vec4(dot(((r1).yzwy).xyz,((v0).xyzx).xyz));r1.y=nativeValue35.y;
vec4 nativeValue36=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(fma((r1).yyyy,(C_cb0[39]).xxxx,(C_cb0[39]).yyyy));r1.y=nativeValue37.y;
vec4 nativeValue38=((r0).wwww)*((r1).yyyy);r0.w=nativeValue38.w;
vec4 nativeValue39=fma((r0).wwww,(C_cb0[51]).xxxx,uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.y=nativeValue39.y;
vec4 nativeValue40=((r0).wwww)*((C_cb0[51]).xxxx);r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).wwww)*((C_cb0[53]).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.y=nativeValue42.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue43=vec4(dot(((C_cb0[9]).xyxx).xy,((v3).xyxx).xy));r1.y=nativeValue43.y;
vec4 nativeValue44=((r1).yyyy)+((C_cb0[9]).zzzz);r2.x=nativeValue44.x;
vec4 nativeValue45=vec4(dot(((C_cb0[10]).xyxx).xy,((v3).xyxx).xy));r1.y=nativeValue45.y;
vec4 nativeValue46=((r1).yyyy)+((C_cb0[10]).zzzz);r2.y=nativeValue46.y;
vec4 nativeValue47=texture(C_t1_s4,((r2).xyxx).xy).yxzw;r1.y=nativeValue47.y;
vec4 nativeValue48=fma((v5).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r2).xyzx,(C_cb0[11]).xyzx,(C_cb0[12]).xyzx);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=texture(C_t2_s4,((r2).xyzx).xyz).yzxw;r1.z=nativeValue50.z;
vec4 nativeValue51=fma((r1).yyyy,(C_cb0[13]).xxxx,(r1).zzzz);r1.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(fma((r1).zzzz,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r1.z=nativeValue52.z;
vec4 nativeValue53=((r1).zzzz)*((C_cb0[27]).xxxx);r2.y=nativeValue53.y;
vec4 nativeValue54=((r1).yyyy)+(-((C_cb0[21]).xxxx));r1.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(((r1).zzzz)*((C_cb0[21]).yyyy));r1.z=nativeValue55.z;
vec4 nativeValue56=vec4(dot(((C_cb0[14]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.w=nativeValue56.w;
vec4 nativeValue57=(-((r1).wwww))+((C_cb0[14]).xyzx);r3.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((C_cb0[15]).xxxx,(r3).xyzx,(r1).wwww);r3.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((C_cb0[16]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.w=nativeValue59.w;
vec4 nativeValue60=(-((r1).wwww))+((C_cb0[16]).xyzx);r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((C_cb0[17]).xxxx,(r4).xyzx,(r1).wwww);r4.xyz=nativeValue61.xyz;
vec4 nativeValue62=(-((r3).xyzx))+((r4).xyzx);r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r1).zzzz,(r5).xyzx,(r3).xyzx);r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r3).xyzx)+(-((r4).xyzx));r3.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan((r1).yyyy,(C_cb0[19]).xxxx))*0xffffffffu);r1.z=nativeValue65.z;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r5).xyzx))&(floatBitsToUint((r1).zzzz)));r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r1).yyyy)+(-((C_cb0[22]).xxxx));r1.z=nativeValue67.z;
vec4 nativeValue68=uintBitsToFloat(uvec4(greaterThanEqual((r1).yyyy,(C_cb0[19]).xxxx))*0xffffffffu);r1.y=nativeValue68.y;
vec4 nativeValue69=sourceSat(((r1).zzzz)*((C_cb0[22]).yyyy));r1.z=nativeValue69.z;
vec4 nativeValue70=fma((r1).zzzz,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=mix((r5).xxyz,(r3).xxyz,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r1.yzw=nativeValue71.yzw;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.xz=nativeValue72.xz;
vec4 nativeValue73=texture(C_t3_s4,((r2).xyxx).xy).xyzw;r3.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r3).xyzx)*((C_cb0[28]).xyzx);r3.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((v3).xyxx,(C_cb0[30]).xyxx,(C_cb0[30]).zwzz);r2.xy=nativeValue75.xy;
vec4 nativeValue76=texture(C_t4_s4,((r2).xyxx).xy).xyzw;r2.x=nativeValue76.x;
vec4 nativeValue77=fma((r2).xxxx,(C_cb0[31]).xxxx,(C_cb0[31]).yyyy);r2.x=nativeValue77.x;
vec4 nativeValue78=fma((v3).xyxx,(C_cb0[29]).xyxx,(C_cb0[29]).zwzz);r4.xy=nativeValue78.xy;
vec4 nativeValue79=texture(C_t4_s4,((r4).xyxx).xy).yxzw;r2.y=nativeValue79.y;
vec4 nativeValue80=sourceSat(fma((r2).yyyy,(C_cb0[32]).xxxx,(r2).xxxx));r2.x=nativeValue80.x;
vec4 nativeValue81=((r2).xxxx)*((C_cb0[33]).xxxx);r2.w=nativeValue81.w;
vec4 nativeValue82=((r2).xxxx)*((r3).xyzx);r4.xyz=nativeValue82.xyz;
vec4 nativeValue83=texture(C_t3_s4,((r2).zwzz).xy).xyzw;r2.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r2).xyzx)*((r3).xyzx);r2.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r4).xyzx,(C_cb0[34]).xxxx,(r2).xyzx);r2.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r1).xxxx)*((r2).xyzx);r2.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r1).yzwy)*((r2).xyzx);r3.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue88.x;
vec4 nativeValue89=fma((r1).yyzw,(r2).xxyz,-((r1).xxxx));r1.yzw=nativeValue89.yzw;
vec4 nativeValue90=fma((C_cb0[35]).xxxx,(r1).yzwy,(r1).xxxx);r1.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r1).xyzx,(C_cb0[36]).xxxx,(C_cb0[36]).yyyy);r1.xyz=nativeValue91.xyz;
vec4 nativeValue92=sourceMax((r1).xyzx,(C_cb0[37]).xxxx);r1.xyz=nativeValue92.xyz;
vec4 nativeValue93=sourceMin((r1).xyzx,(C_cb0[38]).xxxx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r1).xyzx)*((C_cb0[52]).xxxx);r1.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue96.xyz;
vec4 nativeValue97=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r1.w=nativeValue97.w;
vec4 nativeValue98=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue98.w;
vec4 nativeValue99=((v4).xyzx)+(-((C_cb12[14]).xyzx));r2.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r2.x=nativeValue100.x;
vec4 nativeValue101=sqrt((r2).xxxx);r2.x=nativeValue101.x;
vec4 nativeValue102=(-((r1).wwww))+((r2).xxxx);r1.w=nativeValue102.w;
vec4 nativeValue103=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.w=nativeValue103.w;
vec4 nativeValue104=sqrt((r1).wwww);r3.x=nativeValue104.x;
vec4 nativeValue105=((r2).zzzz)/((r2).xxxx);r1.w=nativeValue105.w;
vec4 nativeValue106=fma((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.y=nativeValue106.y;
vec4 nativeValue107=textureLod(C_t15_s3,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=((r1).xyzx)*((r3).xyzx);r1.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue109.w;
vec4 nativeValue110=sourceSat(fma((r2).xxxx,(C_cb0[4]).xxxx,(C_cb0[4]).yyyy));r2.x=nativeValue110.x;
vec4 nativeValue111=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue111.w;
vec4 nativeValue112=sqrt((r1).wwww);r0.z=nativeValue112.z;
vec4 nativeValue113=textureLod(C_t21_s1,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue113.z;
vec4 nativeValue114=textureLod(C_t20_s1,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((r0).zzzz,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((r1).xyzx,(r4).wwww,(r4).xyzx);r1.xyz=nativeValue117.xyz;
vec4 nativeValue118=texture(C_t11_s2,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=texture(C_t13_s2,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=fma((r2).xxxx,(r4).xyzw,(r5).xyzw);r2.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=fma((r3).wwww,(C_cb0[7]).xxxx,-((r3).wwww));r0.x=nativeValue122.x;
vec4 nativeValue123=fma((r2).wwww,(r0).xxxx,(r2).wwww);r0.x=nativeValue123.x;
vec4 nativeValue124=((C_cb0[6]).xxxx)*((C_cb13[1]).xxxx);r0.y=nativeValue124.y;
vec4 nativeValue125=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue125.x;
vec4 nativeValue126=fma(-((r0).yyyy),(r3).wwww,(r0).yyyy);r0.y=nativeValue126.y;
vec4 nativeValue127=((r0).yyyy)*((r2).xyzx);r2.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((C_cb0[5]).xyzx,(r0).xxxx,(r2).xyzx);r0.xyz=nativeValue128.xyz;
vec4 nativeValue129=((r0).xyzx)+((r1).xyzx);r0.xyz=nativeValue129.xyz;
vec4 nativeValue130=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue130.xyz;
vec4 nativeValue131=(r0).wwww;o0.w=nativeValue131.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
