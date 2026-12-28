#version 430
uniform vec4 C_cb0[47];
uniform vec4 C_cb12[15];
uniform sampler2D C_t0_s3;
uniform sampler3D C_t1_s4;
uniform sampler2D C_t2_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t15_s2;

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
vec4 nativeValue0=((v6).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r1).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r1.xy=nativeValue3.xy;
vec4 nativeValue4=((r1).xyxx)+(-((C_cb0[16]).xyxx));r1.xy=nativeValue4.xy;
vec4 nativeValue5=(-(abs((r1).yyyy)))+(abs((r1).xxxx));r0.w=nativeValue5.w;
vec4 nativeValue6=(abs((r1).yyyy))+(abs((r1).xxxx));r1.z=nativeValue6.z;
vec4 nativeValue7=((r0).wwww)/((r1).zzzz);r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue8.w;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xxxy))*0xffffffffu);r1.zw=nativeValue9.zw;
vec4 nativeValue10=uintBitsToFloat(uvec4(lessThan((r1).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue10.xy;
vec4 nativeValue11=vec4(dot((abs((r1).xyxx)).xy,(abs((r1).xyxx)).xy));r1.y=nativeValue11.y;
vec4 nativeValue12=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).zzzw)))+(floatBitsToUint((r2).xxxy)));r1.zw=nativeValue12.zw;
vec4 nativeValue13=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).zzzw))));r1.zw=nativeValue13.zw;
vec4 nativeValue14=fma((r0).wwww,(r1).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).wwww)*((r1).zzzz);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=fract((r0).wwww);r1.x=nativeValue17.x;
vec4 nativeValue18=fma((r1).xxxy,(C_cb0[17]).xxxy,(C_cb0[17]).zzzw);r1.zw=nativeValue18.zw;
vec4 nativeValue19=fma((r1).xyxx,(C_cb0[18]).xyxx,(C_cb0[18]).zwzz);r1.xy=nativeValue19.xy;
vec4 nativeValue20=texture(C_t0_s3,((r1).xyxx).xy).yzwx;r0.w=nativeValue20.w;
vec4 nativeValue21=texture(C_t0_s3,((r1).zwzz).xy).xyzw;r1.x=nativeValue21.x;
vec4 nativeValue22=((r0).wwww)*((r1).xxxx);r0.w=nativeValue22.w;
vec4 nativeValue23=(-((v4).xyzx))+((C_cb12[14]).xyzx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue24.w;
vec4 nativeValue25=inversesqrt((r1).wwww);r1.w=nativeValue25.w;
vec4 nativeValue26=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r1.x=nativeValue27.x;
vec4 nativeValue28=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(fma((r1).xxxx,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r1.y=nativeValue29.y;
vec4 nativeValue30=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue30.y;
vec4 nativeValue31=((r0).wwww)*((r1).yyyy);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)*((C_cb0[20]).xxxx);r0.w=nativeValue32.w;
vec4 nativeValue33=sourceSat(fma((r1).xxxx,(C_cb0[14]).xxxx,(C_cb0[14]).yyyy));r1.y=nativeValue33.y;
vec4 nativeValue34=log2((r1).yyyy);r1.y=nativeValue34.y;
vec4 nativeValue35=((r1).yyyy)*((C_cb0[15]).xxxx);r1.y=nativeValue35.y;
vec4 nativeValue36=exp2((r1).yyyy);r1.y=nativeValue36.y;
vec4 nativeValue37=((r0).wwww)*((r1).yyyy);r0.w=nativeValue37.w;
vec4 nativeValue38=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu))));r0.w=nativeValue38.w;
vec4 nativeValue39=fma((C_cb0[22]).xyzw,(r0).wwww,(C_cb0[21]).xyzw);r2.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((v5).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((r1).yyzw,(C_cb0[36]).xxyz,(C_cb0[37]).xxyz);r1.yzw=nativeValue41.yzw;
vec4 nativeValue42=texture(C_t1_s4,((r1).yzwy).xyz).zxyw;r1.yz=nativeValue42.yz;
vec4 nativeValue43=((r1).yyzy)+(-((C_cb0[38]).xxyx));r1.yz=nativeValue43.yz;
vec4 nativeValue44=sourceSat(fma((r1).xxxx,(C_cb0[32]).xxxx,(C_cb0[32]).yyyy));r0.w=nativeValue44.w;
vec4 nativeValue45=log2((r0).wwww);r0.w=nativeValue45.w;
vec4 nativeValue46=((r0).wwww)*((C_cb0[33]).xxxx);r0.w=nativeValue46.w;
vec4 nativeValue47=exp2((r0).wwww);r0.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).wwww,(C_cb0[34]).xyxx,(C_cb0[34]).zwzz);r3.xy=nativeValue48.xy;
vec4 nativeValue49=fma((r1).yyzy,(C_cb0[35]).xxxx,(r3).xxyx);r1.yz=nativeValue49.yz;
vec4 nativeValue50=texture(C_t2_s3,((r1).yzyy).xy).yzwx;r0.w=nativeValue50.w;
vec4 nativeValue51=((r0).wwww)*((r0).wwww);r0.w=nativeValue51.w;
vec4 nativeValue52=fma((C_cb0[39]).yyyy,(r0).wwww,(C_cb0[39]).xxxx);r0.w=nativeValue52.w;
vec4 nativeValue53=sourceSat(fma((r1).xxxx,(C_cb0[30]).xxxx,(C_cb0[30]).yyyy));r1.y=nativeValue53.y;
vec4 nativeValue54=log2((r1).yyyy);r1.y=nativeValue54.y;
vec4 nativeValue55=((r1).yyyy)*((C_cb0[31]).xxxx);r1.y=nativeValue55.y;
vec4 nativeValue56=exp2((r1).yyyy);r1.y=nativeValue56.y;
vec4 nativeValue57=((r0).wwww)*((r1).yyyy);r0.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(fma((r1).xxxx,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r1.y=nativeValue58.y;
vec4 nativeValue59=log2((r1).yyyy);r1.y=nativeValue59.y;
vec4 nativeValue60=((r1).yyyy)*((C_cb0[27]).xxxx);r1.y=nativeValue60.y;
vec4 nativeValue61=exp2((r1).yyyy);r1.y=nativeValue61.y;
vec4 nativeValue62=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue62.y;
vec4 nativeValue63=fma((C_cb0[29]).xyzw,(r1).yyyy,(C_cb0[28]).xyzw);r3.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r0).wwww)*((r3).xyzw);r3.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=sourceSat(fma((r0).wwww,(C_cb0[44]).xxxx,(C_cb0[44]).yyyy));r0.w=nativeValue65.w;
vec4 nativeValue66=sourceSat(fma((r1).xxxx,(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r1.y=nativeValue66.y;
vec4 nativeValue67=fma((C_cb0[25]).xyzw,(r1).yyyy,(C_cb0[24]).xyzw);r4.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r4).xyzw,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((C_cb0[40]).xxxx)*((C_cb12[13]).yyyy);r1.y=nativeValue69.y;
vec4 nativeValue70=fma((C_cb0[41]).yyyy,(r1).yyyy,(C_cb0[41]).xxxx);r1.y=nativeValue70.y;
vec4 nativeValue71=((r1).yyyy)*((r2).xyzw);r2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=sourceSat(fma((r1).xxxx,(C_cb0[42]).xxxx,(C_cb0[42]).yyyy));r1.y=nativeValue72.y;
vec4 nativeValue73=sourceSat(fma((r1).xxxx,(C_cb0[43]).xxxx,(C_cb0[43]).yyyy));r1.z=nativeValue73.z;
vec4 nativeValue74=sourceSat(fma((r1).xxxx,(C_cb0[11]).xxxx,(C_cb0[11]).yyyy));r1.x=nativeValue74.x;
vec4 nativeValue75=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue75.y;
vec4 nativeValue76=((r0).wwww)*((r1).yyyy);r0.w=nativeValue76.w;
vec4 nativeValue77=((r0).wwww)*((C_cb0[45]).xyzw);r3.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=(-((C_cb0[12]).xxxx))+((C_cb0[13]).xxxx);r0.w=nativeValue78.w;
vec4 nativeValue79=fma((C_cb12[13]).yyyy,(r0).wwww,(C_cb0[12]).xxxx);r0.w=nativeValue79.w;
vec4 nativeValue80=((r0).wwww)*((r1).xxxx);r0.w=nativeValue80.w;
vec4 nativeValue81=fma((r0).wwww,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r0.w=nativeValue82.w;
vec4 nativeValue83=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue83.w;
vec4 nativeValue84=((v4).xyzx)+(-((C_cb12[7]).xyzx));r2.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r2.x=nativeValue85.x;
vec4 nativeValue86=sqrt((r2).xxxx);r2.x=nativeValue86.x;
vec4 nativeValue87=(-((r0).wwww))+((r2).xxxx);r0.w=nativeValue87.w;
vec4 nativeValue88=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r0.w=nativeValue88.w;
vec4 nativeValue89=sqrt((r0).wwww);r3.x=nativeValue89.x;
vec4 nativeValue90=((r2).zzzz)/((r2).xxxx);r0.w=nativeValue90.w;
vec4 nativeValue91=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue91.x;
vec4 nativeValue92=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue92.x;
vec4 nativeValue93=sqrt((r2).xxxx);r0.z=nativeValue93.z;
vec4 nativeValue94=textureLod(C_t21_s1,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue94.z;
vec4 nativeValue95=textureLod(C_t20_s1,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r0.x=nativeValue95.x;
vec4 nativeValue96=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue96.x;
vec4 nativeValue97=fma((r0).zzzz,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue97.x;
vec4 nativeValue98=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.y=nativeValue98.y;
vec4 nativeValue99=textureLod(C_t15_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=vec4(dot(((r0).yzwy).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.y=nativeValue100.y;
vec4 nativeValue101=((r0).yyyy)*((r1).wwww);r0.y=nativeValue101.y;
vec4 nativeValue102=((r1).xyzx)*((C_cb0[46]).xxxx);r1.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue103.x;
vec4 nativeValue104=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue104.xyz;
vec4 nativeValue105=sourceSat((C_cb0[4]).xxxx);r0.y=nativeValue105.y;
vec4 nativeValue106=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue106.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
