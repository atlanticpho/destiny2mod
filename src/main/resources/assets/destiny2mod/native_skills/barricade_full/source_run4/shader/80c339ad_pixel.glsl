#version 430
uniform vec4 C_cb0[43];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t2_s4;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t15_s2;
uniform samplerCube C_t3_s5;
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
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[23]).xyxx,(C_cb0[23]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=fma((v3).xxyx,(C_cb0[22]).xxyx,(C_cb0[22]).zzwz);r0.yz=nativeValue2.yz;
vec4 nativeValue3=texture(C_t0_s3,((r0).yzyy).xy).yxzw;r0.y=nativeValue3.y;
vec4 nativeValue4=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=fma((C_cb0[24]).xxxx,(r0).xxxx,(r0).yyyy);r0.x=nativeValue5.x;
vec4 nativeValue6=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy);r0.x=nativeValue7.x;
vec4 nativeValue8=fma((v3).xxyx,(C_cb0[6]).xxyx,(C_cb0[6]).zzwz);r0.yz=nativeValue8.yz;
vec4 nativeValue9=((r0).yyzy)+(-((C_cb0[7]).xxyx));r0.yz=nativeValue9.yz;
vec4 nativeValue10=(-(abs((r0).zzzz)))+(abs((r0).yyyy));r0.w=nativeValue10.w;
vec4 nativeValue11=(abs((r0).zzzz))+(abs((r0).yyyy));r1.x=nativeValue11.x;
vec4 nativeValue12=((r0).wwww)/((r1).xxxx);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yzyy))*0xffffffffu);r1.xy=nativeValue14.xy;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r0).yyyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue15.zw;
vec4 nativeValue16=vec4(dot((abs((r0).yzyy)).xy,(abs((r0).yzyy)).xy));r2.y=nativeValue16.y;
vec4 nativeValue17=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xxyx)))+(floatBitsToUint((r1).zzwz)));r0.yz=nativeValue17.yz;
vec4 nativeValue18=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyzy))));r0.yz=nativeValue18.yz;
vec4 nativeValue19=fma((r0).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=fract((r0).yyyy);r2.x=nativeValue22.x;
vec4 nativeValue23=fma((r2).xxyx,(C_cb0[8]).xxyx,(C_cb0[8]).zzwz);r0.yz=nativeValue23.yz;
vec4 nativeValue24=texture(C_t0_s3,((r0).yzyy).xy).xzwy;r0.w=nativeValue24.w;
vec4 nativeValue25=texture(C_t1_s3,((r0).yzyy).xy).zxyw;r0.yz=nativeValue25.yz;
vec4 nativeValue26=((r0).wwww)+(-((C_cb0[27]).xxxx));r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).yzyy)+(-((C_cb0[10]).xyxx));r1.xy=nativeValue27.xy;
vec4 nativeValue28=fma((r1).xyxx,(C_cb0[9]).xxxx,(v3).xyxx);r1.xy=nativeValue28.xy;
vec4 nativeValue29=fma((r1).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue29.xy;
vec4 nativeValue30=texture(C_t2_s4,((r1).xyxx).xy).xyzw;r1.x=nativeValue30.x;
vec4 nativeValue31=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue31.y;
vec4 nativeValue32=sourceSat(fma((r1).xxxx,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue33.y;
vec4 nativeValue34=((r1).yyyy)*((C_cb0[28]).xxxx);r1.z=nativeValue34.z;
vec4 nativeValue35=((r1).yyyy)*((C_cb0[40]).xxxy);r1.yw=nativeValue35.yw;
vec4 nativeValue36=fma((r0).yyzy,(r1).yyyy,(r1).wwww);r0.yz=nativeValue36.yz;
vec4 nativeValue37=fma((r1).zzzz,(r0).wwww,(C_cb0[27]).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue38.zw;
vec4 nativeValue39=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue39.xy;
vec4 nativeValue40=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue40.yz;
vec4 nativeValue41=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue41.xy;
vec4 nativeValue42=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue42.y;
vec4 nativeValue43=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue43.y;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue44.y;
vec4 nativeValue45=(-((v4).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot(((r2).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r1.z=nativeValue46.z;
vec4 nativeValue47=(-(abs((r1).zzzz)))+((r1).yyyy);r1.y=nativeValue47.y;
vec4 nativeValue48=sourceSat(fma((r1).yyyy,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r1.y=nativeValue48.y;
vec4 nativeValue49=((r1).xxxx)*((r1).yyyy);r1.x=nativeValue49.x;
vec4 nativeValue50=((r0).wwww)*((r1).xxxx);r0.w=nativeValue50.w;
vec4 nativeValue51=((r0).wwww)*((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=((r0).zzzz)*((v2).xyzx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((v1).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue54.y;
vec4 nativeValue55=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue55.y;
vec4 nativeValue56=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue56.y;
vec4 nativeValue57=sqrt((r0).yyyy);r0.y=nativeValue57.y;
vec4 nativeValue58=fma((v0).xxyz,(r0).yyyy,(r1).xxyz);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue59.x;
vec4 nativeValue60=inversesqrt((r1).xxxx);r1.x=nativeValue60.x;
vec4 nativeValue61=((r0).yyzw)*((r1).xxxx);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r1.x=nativeValue62.x;
vec4 nativeValue63=inversesqrt((r1).xxxx);r1.y=nativeValue63.y;
vec4 nativeValue64=sqrt((r1).xxxx);r1.x=nativeValue64.x;
vec4 nativeValue65=sourceSat(fma((r1).xxxx,(C_cb0[20]).xxxx,(C_cb0[20]).yyyy));r1.x=nativeValue65.x;
vec4 nativeValue66=((r1).yyyy)*((r2).xxyz);r1.yzw=nativeValue66.yzw;
vec4 nativeValue67=vec4(dot(((r1).yzwy).xyz,((r0).yzwy).xyz));r2.x=nativeValue67.x;
vec4 nativeValue68=((r2).xxxx)*((r2).xxxx);r2.y=nativeValue68.y;
vec4 nativeValue69=((r2).xxxx)+((r2).xxxx);r2.x=nativeValue69.x;
vec4 nativeValue70=fma((r0).yyzw,(r2).xxxx,-((r1).yyzw));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=sourceSat(fma((r2).yyyy,(C_cb0[21]).xxxx,(C_cb0[21]).yyyy));r1.y=nativeValue71.y;
vec4 nativeValue72=sourceSat(fma((r2).yyyy,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy));r1.z=nativeValue72.z;
vec4 nativeValue73=fma((C_cb0[15]).xyzx,(r1).zzzz,(C_cb0[14]).xyzx);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue74.x;
vec4 nativeValue75=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue75.x;
vec4 nativeValue76=sourceSat(((r0).xxxx)*((C_cb0[29]).xxxx));r0.x=nativeValue76.x;
vec4 nativeValue77=((r0).xxxx)*((C_cb0[42]).xxxx);r0.x=nativeValue77.x;
vec4 nativeValue78=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[5]).xxxx);r1.x=nativeValue78.x;
vec4 nativeValue79=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue79.x;
vec4 nativeValue80=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue80.yzw;
vec4 nativeValue81=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue81.y;
vec4 nativeValue82=sqrt((r1).yyyy);r1.y=nativeValue82.y;
vec4 nativeValue83=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue83.x;
vec4 nativeValue84=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue84.x;
vec4 nativeValue85=sqrt((r1).xxxx);r4.x=nativeValue85.x;
vec4 nativeValue86=((r1).wwww)/((r1).yyyy);r1.x=nativeValue86.x;
vec4 nativeValue87=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue87.y;
vec4 nativeValue88=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue88.y;
vec4 nativeValue89=sqrt((r1).yyyy);r3.z=nativeValue89.z;
vec4 nativeValue90=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue90.y;
vec4 nativeValue91=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue91.z;
vec4 nativeValue92=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue92.z;
vec4 nativeValue93=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue93.y;
vec4 nativeValue94=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r4.y=nativeValue94.y;
vec4 nativeValue95=textureLod(C_t15_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.xzw=nativeValue95.xzw;
vec4 nativeValue96=vec4(dot(((r1).xzwx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue96.x;
vec4 nativeValue97=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue97.x;
vec4 nativeValue98=((r1).yyyy)*((r0).xxxx);r0.x=nativeValue98.x;
vec4 nativeValue99=vec4(textureQueryLod(C_t3_s5,((r0).yzwy).xyz).x);r1.x=nativeValue99.x;
vec4 nativeValue100=sourceSat(((C_cb0[35]).xxxx)+((C_cb0[35]).yyyy));r1.y=nativeValue100.y;
vec4 nativeValue101=(-((C_cb0[33]).xxxx))+((C_cb0[34]).xxxx);r1.z=nativeValue101.z;
vec4 nativeValue102=fma((r1).yyyy,(r1).zzzz,(C_cb0[33]).xxxx);r1.y=nativeValue102.y;
vec4 nativeValue103=sourceMax((r1).yyyy,(r1).xxxx);r1.x=nativeValue103.x;
vec4 nativeValue104=textureLod(C_t3_s5,((r0).yzwy).xyz,((r1).xxxx).x).wxyz;r0.yzw=nativeValue104.yzw;
vec4 nativeValue105=vec4(dot(((r0).yzwy).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue105.x;
vec4 nativeValue106=((r0).yyzw)+(-((r1).xxxx));r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=fma((C_cb0[38]).xxxx,(r0).yzwy,(r1).xxxx);r1.xyz=nativeValue107.xyz;
vec4 nativeValue108=((C_cb0[36]).yyyy)+((C_cb0[36]).xxxx);r1.w=nativeValue108.w;
vec4 nativeValue109=((r1).xyzw)*((C_cb0[37]).xyzw);r1.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=sourceSat((C_cb0[16]).xxxx);r0.y=nativeValue110.y;
vec4 nativeValue111=fma((C_cb0[18]).xxyz,(r0).yyyy,(C_cb0[17]).xxyz);r0.yzw=nativeValue111.yzw;
vec4 nativeValue112=((r0).yyzw)+((r2).xxyz);r0.yzw=nativeValue112.yzw;
vec4 nativeValue113=((r0).yyzw)*((C_cb0[19]).xxyz);r0.yzw=nativeValue113.yzw;
vec4 nativeValue114=((r0).yyzw)*((C_cb0[41]).xxxx);r0.yzw=nativeValue114.yzw;
vec4 nativeValue115=fma((r0).yzwy,(C_cb0[39]).xxxx,(C_cb0[39]).yyyy);r2.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r1).xyzx)*((r2).xyzx);r1.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r1).xxyz,(r1).wwww,(r0).yyzw);r0.yzw=nativeValue117.yzw;
vec4 nativeValue118=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue118.yzw;
vec4 nativeValue119=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue119.yzw;
vec4 nativeValue120=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue120.xyz;
vec4 nativeValue121=sourceSat((C_cb0[0]).xxxx);r0.y=nativeValue121.y;
vec4 nativeValue122=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue122.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
