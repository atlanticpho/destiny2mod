#version 430
uniform vec4 C_cb0[52];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform sampler2D C_t1_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t2_s4;
uniform sampler2D C_t4_s6;
uniform samplerCube C_t3_s5;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t15_s2;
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
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[13]).xyxx,(C_cb0[13]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)+(-((C_cb0[14]).xyxx));r0.xy=nativeValue1.xy;
vec4 nativeValue2=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue2.z;
vec4 nativeValue3=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue3.w;
vec4 nativeValue4=((r0).zzzz)/((r0).wwww);r0.z=nativeValue4.z;
vec4 nativeValue5=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue6.xy;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue7.zw;
vec4 nativeValue8=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue8.y;
vec4 nativeValue9=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue9.xy;
vec4 nativeValue10=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue10.xy;
vec4 nativeValue11=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue13.z;
vec4 nativeValue14=fract((r0).zzzz);r0.x=nativeValue14.x;
vec4 nativeValue15=fma((r0).xyxx,(C_cb0[15]).xyxx,(C_cb0[15]).zwzz);r0.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t1_s3,((r0).xyxx).xy).zwxy;r0.zw=nativeValue16.zw;
vec4 nativeValue17=texture(C_t0_s3,((r0).xyxx).xy).yxzw;r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).zwzz)+(-((C_cb0[17]).xyxx));r1.xy=nativeValue18.xy;
vec4 nativeValue19=fma((r1).xyxx,(C_cb0[16]).xxxx,(v3).xyxx);r1.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r1).xyxx,(C_cb0[18]).xyxx,(C_cb0[18]).zwzz);r1.xy=nativeValue20.xy;
vec4 nativeValue21=texture(C_t2_s4,((r1).xyxx).xy).yxzw;r0.y=nativeValue21.y;
vec4 nativeValue22=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue22.x;
vec4 nativeValue23=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=((r1).xxxx)*((C_cb0[47]).xxyx);r1.yz=nativeValue24.yz;
vec4 nativeValue25=((r1).xxxx)*((C_cb0[35]).xxxx);r1.x=nativeValue25.x;
vec4 nativeValue26=fma((r0).zzzw,(r1).yyyy,(r1).zzzz);r0.zw=nativeValue26.zw;
vec4 nativeValue27=fma((v3).xxyx,(C_cb0[48]).xxyx,(C_cb0[48]).zzwz);r1.yz=nativeValue27.yz;
vec4 nativeValue28=texture(C_t4_s6,((r1).yzyy).xy).zxyw;r1.yz=nativeValue28.yz;
vec4 nativeValue29=fma((r1).yyzy,(C_cb0[49]).xxxx,(C_cb0[49]).yyyy);r1.yz=nativeValue29.yz;
vec4 nativeValue30=((r0).zzzw)+((r1).yyyz);r0.zw=nativeValue30.zw;
vec4 nativeValue31=((r0).wwww)*((v2).xxyz);r1.yzw=nativeValue31.yzw;
vec4 nativeValue32=fma((v1).xxyz,(r0).zzzz,(r1).yyzw);r1.yzw=nativeValue32.yzw;
vec4 nativeValue33=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue33.z;
vec4 nativeValue34=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue34.z;
vec4 nativeValue35=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue35.z;
vec4 nativeValue36=sqrt((r0).zzzz);r0.z=nativeValue36.z;
vec4 nativeValue37=fma((v0).xxyz,(r0).zzzz,(r1).yyzw);r1.yzw=nativeValue37.yzw;
vec4 nativeValue38=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r0.z=nativeValue38.z;
vec4 nativeValue39=inversesqrt((r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=((r0).zzzz)*((r1).yyzw);r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=(-((v4).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue42.z;
vec4 nativeValue43=inversesqrt((r0).zzzz);r0.w=nativeValue43.w;
vec4 nativeValue44=sqrt((r0).zzzz);r0.z=nativeValue44.z;
vec4 nativeValue45=sourceSat(fma((r0).zzzz,(C_cb0[31]).xxxx,(C_cb0[31]).yyyy));r0.z=nativeValue45.z;
vec4 nativeValue46=((r0).wwww)*((r2).xyzx);r3.xyz=nativeValue46.xyz;
vec4 nativeValue47=vec4(dot(((r2).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r0.w=nativeValue47.w;
vec4 nativeValue48=vec4(dot(((r3).xyzx).xyz,((r1).yzwy).xyz));r2.x=nativeValue48.x;
vec4 nativeValue49=((r2).xxxx)+((r2).xxxx);r2.y=nativeValue49.y;
vec4 nativeValue50=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue50.x;
vec4 nativeValue51=fma((r1).yyzw,(r2).yyyy,-((r3).xxyz));r1.yzw=nativeValue51.yzw;
vec4 nativeValue52=vec4(textureQueryLod(C_t3_s5,((r1).yzwy).xyz).x);r2.y=nativeValue52.y;
vec4 nativeValue53=sourceSat(((C_cb0[42]).xxxx)+((C_cb0[42]).yyyy));r2.z=nativeValue53.z;
vec4 nativeValue54=(-((C_cb0[40]).xxxx))+((C_cb0[41]).xxxx);r2.w=nativeValue54.w;
vec4 nativeValue55=fma((r2).zzzz,(r2).wwww,(C_cb0[40]).xxxx);r2.z=nativeValue55.z;
vec4 nativeValue56=sourceMax((r2).zzzz,(r2).yyyy);r2.y=nativeValue56.y;
vec4 nativeValue57=textureLod(C_t3_s5,((r1).yzwy).xyz,((r2).yyyy).x).wxyz;r1.yzw=nativeValue57.yzw;
vec4 nativeValue58=vec4(dot(((r1).yzwy).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r2.y=nativeValue58.y;
vec4 nativeValue59=((r1).yyzw)+(-((r2).yyyy));r1.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((C_cb0[45]).xxxx,(r1).yzwy,(r2).yyyy);r3.xyz=nativeValue60.xyz;
vec4 nativeValue61=((C_cb0[43]).yyyy)+((C_cb0[43]).xxxx);r3.w=nativeValue61.w;
vec4 nativeValue62=((r3).xyzw)*((C_cb0[44]).xyzw);r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(fma((r0).yyyy,(C_cb0[33]).xxxx,(C_cb0[33]).yyyy));r0.y=nativeValue64.y;
vec4 nativeValue65=log2((r1).yyyy);r1.y=nativeValue65.y;
vec4 nativeValue66=((r1).yyyy)*((C_cb0[23]).xxxx);r1.y=nativeValue66.y;
vec4 nativeValue67=exp2((r1).yyyy);r1.y=nativeValue67.y;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue68.zw;
vec4 nativeValue69=((v5).xyxx)*((C_cb12[12]).zwzz);r5.xy=nativeValue69.xy;
vec4 nativeValue70=((r5).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue70.zw;
vec4 nativeValue71=intBitsToFloat(sourceFtoi((r1).zwzz));r4.xy=nativeValue71.xy;
vec4 nativeValue72=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yzxw;r1.z=nativeValue72.z;
vec4 nativeValue73=fma((r1).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.z=nativeValue73.z;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue74.z;
vec4 nativeValue75=(-(abs((r0).wwww)))+((r1).zzzz);r0.w=nativeValue75.w;
vec4 nativeValue76=sourceSat(fma((r0).wwww,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r0.w=nativeValue76.w;
vec4 nativeValue77=fma((C_cb0[24]).yyyy,(r0).wwww,(C_cb0[24]).xxxx);r1.z=nativeValue77.z;
vec4 nativeValue78=((r0).yyyy)*((r0).wwww);r0.y=nativeValue78.y;
vec4 nativeValue79=((r1).zzzz)+((r1).yyyy);r0.w=nativeValue79.w;
vec4 nativeValue80=fma((r0).wwww,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy);r0.w=nativeValue80.w;
vec4 nativeValue81=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue81.w;
vec4 nativeValue82=log2((r0).wwww);r0.w=nativeValue82.w;
vec4 nativeValue83=((r0).wwww)*((C_cb0[26]).xxxx);r0.w=nativeValue83.w;
vec4 nativeValue84=exp2((r0).wwww);r0.w=nativeValue84.w;
vec4 nativeValue85=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue85.y;
vec4 nativeValue86=((r0).xxxx)+(-((C_cb0[34]).xxxx));r0.x=nativeValue86.x;
vec4 nativeValue87=fma((r1).xxxx,(r0).xxxx,(C_cb0[34]).xxxx);r0.x=nativeValue87.x;
vec4 nativeValue88=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue88.x;
vec4 nativeValue89=((r0).wwww)+(-((r1).yyyy));r0.y=nativeValue89.y;
vec4 nativeValue90=sourceSat(fma((C_cb0[27]).xxxx,(r0).yyyy,(r1).yyyy));r0.y=nativeValue90.y;
vec4 nativeValue91=fma((C_cb0[29]).xyzx,(r0).yyyy,(C_cb0[28]).xyzx);r1.xyz=nativeValue91.xyz;
vec4 nativeValue92=sourceSat(fma((r2).xxxx,(C_cb0[20]).xxxx,(C_cb0[20]).yyyy));r0.y=nativeValue92.y;
vec4 nativeValue93=sourceSat(fma((r2).xxxx,(C_cb0[32]).xxxx,(C_cb0[32]).yyyy));r0.w=nativeValue93.w;
vec4 nativeValue94=((r0).wwww)*((r0).zzzz);r0.z=nativeValue94.z;
vec4 nativeValue95=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue95.x;
vec4 nativeValue96=sourceSat(((r0).xxxx)*((C_cb0[36]).xxxx));r0.x=nativeValue96.x;
vec4 nativeValue97=((r0).xxxx)*((C_cb0[51]).xxxx);r0.x=nativeValue97.x;
vec4 nativeValue98=fma((C_cb0[22]).xxyz,(r0).yyyy,(C_cb0[21]).xxyz);r0.yzw=nativeValue98.yzw;
vec4 nativeValue99=((r1).xxyz)+((r0).yyzw);r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=((r0).yyzw)*((C_cb0[30]).xxyz);r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=((r0).yyzw)*((C_cb0[50]).xxxx);r0.yzw=nativeValue101.yzw;
vec4 nativeValue102=fma((r0).yzwy,(C_cb0[46]).xxxx,(C_cb0[46]).yyyy);r1.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r1).xyzx)*((r3).xyzx);r1.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r1).xxyz,(r3).wwww,(r0).yyzw);r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[12]).xxxx);r1.x=nativeValue107.x;
vec4 nativeValue108=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue108.x;
vec4 nativeValue109=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue109.yzw;
vec4 nativeValue110=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue110.y;
vec4 nativeValue111=sqrt((r1).yyyy);r1.y=nativeValue111.y;
vec4 nativeValue112=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue112.x;
vec4 nativeValue113=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue113.x;
vec4 nativeValue114=sqrt((r1).xxxx);r2.x=nativeValue114.x;
vec4 nativeValue115=((r1).wwww)/((r1).yyyy);r1.x=nativeValue115.x;
vec4 nativeValue116=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue116.y;
vec4 nativeValue117=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue117.y;
vec4 nativeValue118=sqrt((r1).yyyy);r5.z=nativeValue118.z;
vec4 nativeValue119=textureLod(C_t21_s1,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue119.y;
vec4 nativeValue120=textureLod(C_t20_s1,((r5).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue120.z;
vec4 nativeValue121=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue121.z;
vec4 nativeValue122=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue122.y;
vec4 nativeValue123=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue123.y;
vec4 nativeValue124=textureLod(C_t15_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.xzw=nativeValue124.xzw;
vec4 nativeValue125=vec4(dot(((r1).xzwx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue125.x;
vec4 nativeValue126=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue126.x;
vec4 nativeValue127=((r1).yyyy)*((r0).xxxx);r0.x=nativeValue127.x;
vec4 nativeValue128=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue128.xyz;
vec4 nativeValue129=sourceSat((C_cb0[7]).xxxx);r0.y=nativeValue129.y;
vec4 nativeValue130=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue130.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
