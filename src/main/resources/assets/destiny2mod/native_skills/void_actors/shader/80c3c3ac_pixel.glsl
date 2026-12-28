#version 430
uniform vec4 C_cb0[120];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,vec4 v17,vec4 v18,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=fract((r0).zzzz);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue14.x;
vec4 nativeValue15=sqrt((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue16.x;
vec4 nativeValue17=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue17.x;
vec4 nativeValue18=fma((r1).xxyx,(C_cb0[10]).xxyx,(C_cb0[10]).zzwz);r0.yz=nativeValue18.yz;
vec4 nativeValue19=texture(C_t0_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue19.yz;
vec4 nativeValue20=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue20.yz;
vec4 nativeValue21=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).xxxx)+(-((C_cb0[100]).xxxx));r0.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fa00000u,0xc0a00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue23.xy;
vec4 nativeValue24=sourceSat(sourceMin((r1).yyyy,(r1).xxxx));r0.x=nativeValue24.x;
vec4 nativeValue25=((r0).wwww)*((r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).yyzy,(r0).wwww,(v0).xxyx);r0.yz=nativeValue27.yz;
vec4 nativeValue28=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue28.yz;
vec4 nativeValue29=(-(abs((r0).zzzz)))+(abs((r0).yyyy));r0.w=nativeValue29.w;
vec4 nativeValue30=(abs((r0).zzzz))+(abs((r0).yyyy));r1.x=nativeValue30.x;
vec4 nativeValue31=((r0).wwww)/((r1).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yzyy))*0xffffffffu);r1.xy=nativeValue33.xy;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r0).yyyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue34.zw;
vec4 nativeValue35=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue35.xy;
vec4 nativeValue36=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue36.xy;
vec4 nativeValue37=fma((r0).wwww,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)*((r1).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue39.w;
vec4 nativeValue40=fract((r0).wwww);r1.x=nativeValue40.x;
vec4 nativeValue41=vec4(dot((abs((r0).yzyy)).xy,(abs((r0).yzyy)).xy));r1.y=nativeValue41.y;
vec4 nativeValue42=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue42.y;
vec4 nativeValue43=sqrt((r0).yyyy);r0.y=nativeValue43.y;
vec4 nativeValue44=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue44.y;
vec4 nativeValue45=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)+(-((C_cb0[100]).xxxx));r0.y=nativeValue46.y;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3fa00000u,0xc0a00000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue47.yz;
vec4 nativeValue48=sourceSat(sourceMin((r0).zzzz,(r0).yyyy));r0.y=nativeValue48.y;
vec4 nativeValue49=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.y=nativeValue49.y;
vec4 nativeValue50=fma((r1).xxxy,(v9).xxxy,(v9).zzzw);r0.zw=nativeValue50.zw;
vec4 nativeValue51=texture(C_t2_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue51.z;
vec4 nativeValue52=fma((r1).xxxy,(v10).xxxy,(v10).zzzw);r1.zw=nativeValue52.zw;
vec4 nativeValue53=fma((r1).xyxx,(v8).xyxx,(v8).zwzz);r1.xy=nativeValue53.xy;
vec4 nativeValue54=texture(C_t3_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue54.w;
vec4 nativeValue55=texture(C_t1_s1,((r1).zwzz).xy).xyzw;r1.x=nativeValue55.x;
vec4 nativeValue56=((r0).zzzz)+(-((r1).xxxx));r0.z=nativeValue56.z;
vec4 nativeValue57=fma((r0).wwww,(r0).zzzz,(r1).xxxx);r0.z=nativeValue57.z;
vec4 nativeValue58=fma((r0).wwww,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue59.z;
vec4 nativeValue60=fma(-((r0).zzzz),(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue60.z;
vec4 nativeValue61=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue61.z;
vec4 nativeValue62=log2((r0).zzzz);r0.z=nativeValue62.z;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue63.zw;
vec4 nativeValue64=((v17).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue64.xy;
vec4 nativeValue65=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue65.xy;
vec4 nativeValue66=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue66.xy;
vec4 nativeValue67=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue67.w;
vec4 nativeValue68=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue68.w;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue69.w;
vec4 nativeValue70=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue70.w;
vec4 nativeValue71=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.w=nativeValue71.w;
vec4 nativeValue72=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0800000u,0xc0800000u,0xc0800000u,0xc0800000u)),(r0).yyyy);r0.y=nativeValue72.y;
vec4 nativeValue73=((r0).yyyy)+(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r0.y=nativeValue73.y;
vec4 nativeValue74=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue74.y;
vec4 nativeValue75=exp2((r0).yyyy);r0.y=nativeValue75.y;
vec4 nativeValue76=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue76.x;
vec4 nativeValue77=fma(-((r0).xxxx),(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue77.y;
vec4 nativeValue78=((r0).wwww)*((r0).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue79.x;
vec4 nativeValue80=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue80.x;
vec4 nativeValue81=fma((v11).xxyz,(r0).xxxx,uintBitsToFloat(uvec4(0x3ce5dfa8u,0x00000000u,0x3cb6e264u,0x3e117bc8u)));r0.xzw=nativeValue81.xzw;
vec4 nativeValue82=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue82.xzw;
vec4 nativeValue83=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue83.xzw;
vec4 nativeValue84=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue84.xzw;
vec4 nativeValue85=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue85.xzw;
vec4 nativeValue86=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue86.xzw;
vec4 nativeValue87=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue87.y;
vec4 nativeValue88=log2((r0).yyyy);r0.y=nativeValue88.y;
vec4 nativeValue89=((r0).yyyy)*((C_cb0[115]).xxxx);r0.y=nativeValue89.y;
vec4 nativeValue90=exp2((r0).yyyy);r0.y=nativeValue90.y;
vec4 nativeValue91=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue91.y;
vec4 nativeValue92=sourceSat(((r0).yyyy)*((v16).yyyy));r0.y=nativeValue92.y;
vec4 nativeValue93=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.x=nativeValue93.x;
vec4 nativeValue94=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue94.y;
vec4 nativeValue95=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue95.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue96=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue96.x;
vec4 nativeValue97=sqrt((r1).xxxx);r1.x=nativeValue97.x;
vec4 nativeValue98=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue98.y;
vec4 nativeValue99=sourceSat(fma((r1).xxxx,(C_cb0[119]).xxxx,(C_cb0[119]).yyyy));r1.x=nativeValue99.x;
vec4 nativeValue100=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue100.y;
vec4 nativeValue101=sqrt((r1).yyyy);r2.z=nativeValue101.z;
vec4 nativeValue102=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue102.y;
vec4 nativeValue103=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=fma((r0).xxzw,(r3).wwww,(r3).xxyz);r0.xzw=nativeValue106.xzw;
vec4 nativeValue107=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue113.xzw;
vec4 nativeValue114=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue114.xyz;
vec4 nativeValue115=(r0).yyyy;o0.w=nativeValue115.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD11;
in vec4 Native_TEXCOORD16;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 v17;vec4 v18;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v16.xy=(Native_TEXCOORD16).xy;v17.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,v17,v18,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
