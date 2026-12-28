#version 430
uniform vec4 C_cb0[134];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t10_s1;
uniform sampler3D C_t21_s5;
uniform sampler2D C_t20_s5;
uniform sampler2D C_t11_s4;
uniform sampler2D C_t13_s4;
uniform sampler2D C_t10_s3;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r1.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r0.w=nativeValue6.w;
vec4 nativeValue7=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue8.x;
vec4 nativeValue9=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue9.y;
vec4 nativeValue10=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((r0).wwww);r0.y=nativeValue11.y;
vec4 nativeValue12=((v0).yyyy)+((v0).xxxx);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.x=nativeValue13.x;
vec4 nativeValue14=(v0).yyyy;r1.y=nativeValue14.y;
vec4 nativeValue15=fma((r1).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.zw=nativeValue15.zw;
vec4 nativeValue16=texture(C_t0_s2,((r0).zwzz).xy).zwxy;r0.zw=nativeValue16.zw;
vec4 nativeValue17=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue17.zw;
vec4 nativeValue18=fma((r1).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r1.zw=nativeValue18.zw;
vec4 nativeValue19=texture(C_t1_s2,((r1).xyxx).xy).xyzw;r1.x=nativeValue19.x;
vec4 nativeValue20=fma((r0).zzzw,(C_cb0[104]).xxxx,(r1).zzzw);r0.zw=nativeValue20.zw;
vec4 nativeValue21=texture(C_t0_s2,((r0).zwzz).xy).yzxw;r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).xxxx)*((r0).xxxx);r0.w=nativeValue22.w;
vec4 nativeValue23=sourceSat((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue24.x;
vec4 nativeValue25=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f68ba30u,0x3f68ba30u,0x3f68ba30u,0x3f68ba30u)),uintBitsToFloat(uvec4(0x3f68ba30u,0x3f68ba30u,0x3f68ba30u,0x3f68ba30u)));r0.x=nativeValue25.x;
vec4 nativeValue26=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue26.x;
vec4 nativeValue27=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue27.x;
vec4 nativeValue28=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x40a86bcau,0xbf0e38ebu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbd5794a7u,0x3f555550u,0x00000000u)));r1.yz=nativeValue28.yz;
vec4 nativeValue29=sourceSat((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=sourceMax((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.z=nativeValue30.z;
vec4 nativeValue31=((r1).zzzz)*((r1).zzzz);r1.z=nativeValue31.z;
vec4 nativeValue32=((r0).zzzz)*((r1).yyyy);r0.z=nativeValue32.z;
vec4 nativeValue33=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu)));r0.z=nativeValue33.z;
vec4 nativeValue34=((r1).xxxx)*((r0).zzzz);r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).xyxx)*((r0).xzxx);r0.xy=nativeValue35.xy;
vec4 nativeValue36=fma((r0).yyyy,(r1).zzzz,(C_cb0[111]).xxxx);r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).wwww)+((r0).wwww);r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).wwww)*(uintBitsToFloat(uvec4(0x419ffffeu,0x419ffffeu,0x419ffffeu,0x419ffffeu)));r0.w=nativeValue38.w;
vec4 nativeValue39=sourceMin((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue39.zw;
vec4 nativeValue40=(-((C_cb0[114]).xxxx))+((C_cb0[115]).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue41.xy;
vec4 nativeValue42=texture(C_t10_s1,((r2).xyxx).xy).yxzw;r1.y=nativeValue42.y;
vec4 nativeValue43=((r1).yyyy)+(-((v0).wwww));r1.y=nativeValue43.y;
vec4 nativeValue44=sourceSat(fma((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbdaaaa7eu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u))));r1.yz=nativeValue44.yz;
vec4 nativeValue45=((r1).yyyy)+((r1).yyyy);r1.w=nativeValue45.w;
vec4 nativeValue46=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue46.w;
vec4 nativeValue47=fma((r1).wwww,(r1).xxxx,(C_cb0[114]).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan((r1).yyyy,(C_cb0[117]).xxxx))*0xffffffffu);r1.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint((r1).wwww)));r1.x=nativeValue49.x;
vec4 nativeValue50=((C_cb0[114]).xxxx)+(-((C_cb0[115]).xxxx));r1.w=nativeValue50.w;
vec4 nativeValue51=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r2.w=nativeValue51.w;
vec4 nativeValue52=((r2).wwww)+((r2).wwww);r2.w=nativeValue52.w;
vec4 nativeValue53=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.w=nativeValue53.w;
vec4 nativeValue54=fma((r2).wwww,(r1).wwww,(C_cb0[115]).xxxx);r1.w=nativeValue54.w;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r1).yyyy,(C_cb0[117]).xxxx))*0xffffffffu);r1.y=nativeValue55.y;
vec4 nativeValue56=((r0).xxxx)*((r1).zzzz);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((C_cb0[124]).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=((r0).xxxx)*((r0).wwww);r0.x=nativeValue58.x;
vec4 nativeValue59=mix((r1).xxxx,(r1).wwww,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).wwww)*((r0).wwww);r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).wwww)*((r0).wwww);r0.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*((r0).zzzz);r0.z=nativeValue62.z;
vec4 nativeValue63=fma((r0).zzzz,(C_cb0[125]).xxxx,(r0).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue64.x;
vec4 nativeValue65=sourceSat(((r0).xxxx)*((C_cb0[126]).xxxx));r0.x=nativeValue65.x;
vec4 nativeValue66=log2((r0).xxxx);r0.x=nativeValue66.x;
vec4 nativeValue67=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[133]).xxxx);r0.y=nativeValue67.y;
vec4 nativeValue68=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue68.x;
vec4 nativeValue69=exp2((r0).xxxx);r0.x=nativeValue69.x;
vec4 nativeValue70=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue70.x;
vec4 nativeValue71=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue71.y;
vec4 nativeValue72=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue72.x;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue73.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue74=(-((C_cb0[14]).xxyz))+((C_cb0[98]).xxyz);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=fma((C_cb0[16]).zzzz,(r0).yyzw,(C_cb0[14]).xxyz);r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue82.x;
vec4 nativeValue83=sqrt((r1).xxxx);r1.x=nativeValue83.x;
vec4 nativeValue84=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue84.y;
vec4 nativeValue85=sourceSat(fma((r1).xxxx,(C_cb0[131]).xxxx,(C_cb0[131]).yyyy));r1.x=nativeValue85.x;
vec4 nativeValue86=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue86.y;
vec4 nativeValue87=sqrt((r1).yyyy);r2.z=nativeValue87.z;
vec4 nativeValue88=textureLod(C_t21_s5,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue88.y;
vec4 nativeValue89=textureLod(C_t20_s5,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue92.yzw;
vec4 nativeValue93=texture(C_t11_s4,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=texture(C_t13_s4,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=texture(C_t10_s3,((r2).xyxx).xy).zxyw;r1.yzw=nativeValue95.yzw;
vec4 nativeValue96=((r3).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma((r1).xxxx,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r2).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue101.x;
vec4 nativeValue102=sourceSat(((r1).yyzy)+(-((v0).wwww)));r1.yz=nativeValue102.yz;
vec4 nativeValue103=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue103.yz;
vec4 nativeValue104=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue104.x;
vec4 nativeValue105=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue105.y;
vec4 nativeValue106=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.x=nativeValue106.x;
vec4 nativeValue107=(-((r1).xzxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue107.xy;
vec4 nativeValue108=((r0).xxxx)*((r1).yyyy);r2.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r0).xxxx)*((r1).xxxx);r1.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue111.xyz;
vec4 nativeValue112=(r1).wwww;o0.w=nativeValue112.w;
vec4 nativeValue113=(r1).xyzw;o2.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=(r2).wwww;o1.w=nativeValue114.w;
vec4 nativeValue115=(r2).xyzw;o3.xyzw=nativeValue115.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
