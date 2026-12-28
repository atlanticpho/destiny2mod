#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=log2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=((r0).xxxx)*((C_cb0[104]).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=exp2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue6.x;
vec4 nativeValue7=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=fma(abs((r0).yyyy),uintBitsToFloat(uvec4(0x00000000u,0xc1000000u,0xc0000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f333333u,0x3f800000u,0x00000000u)));r0.yz=nativeValue8.yz;
vec4 nativeValue9=sourceMax((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yz=nativeValue9.yz;
vec4 nativeValue10=((r0).xxxx)*((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=sourceSat(fma((r0).yyyy,(C_cb0[112]).xxxx,(r0).zzzz));r0.y=nativeValue11.y;
vec4 nativeValue12=fma((v0).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.zw=nativeValue12.zw;
vec4 nativeValue13=texture(C_t1_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue13.z;
vec4 nativeValue14=sourceSat(fma((r0).zzzz,(v6).xxxx,(v6).yyyy));r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue16.z;
vec4 nativeValue17=inversesqrt((r0).zzzz);r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue19.z;
vec4 nativeValue20=inversesqrt((r0).zzzz);r0.w=nativeValue20.w;
vec4 nativeValue21=sqrt((r0).zzzz);r0.z=nativeValue21.z;
vec4 nativeValue22=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.z=nativeValue22.z;
vec4 nativeValue23=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*((r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)*(uintBitsToFloat(uvec4(0x40bdddcau,0x40bdddcau,0x40bdddcau,0x40bdddcau)));r0.w=nativeValue26.w;
vec4 nativeValue27=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).zzzz)*((r0).wwww);r0.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue29.zw;
vec4 nativeValue30=((v10).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue30.xy;
vec4 nativeValue31=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue31.xy;
vec4 nativeValue32=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue32.xy;
vec4 nativeValue33=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue34.w;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue36.w;
vec4 nativeValue37=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3f06bca5u,0x3f06bca5u,0x3f06bca5u,0x3f06bca5u)),uintBitsToFloat(uvec4(0xbd5794a7u,0xbd5794a7u,0xbd5794a7u,0xbd5794a7u))));r0.w=nativeValue37.w;
vec4 nativeValue38=((r0).wwww)*((r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(((r0).yyyy)*((v9).yyyy));r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue41.z;
vec4 nativeValue42=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue42.y;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue43.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue44=fma((v0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue44.zw;
vec4 nativeValue45=texture(C_t1_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(fma((r0).zzzz,(v6).zzzz,(v6).wwww));r0.z=nativeValue46.z;
vec4 nativeValue47=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue47.x;
vec4 nativeValue48=fma((v0).xxxy,(C_cb0[11]).xxxy,(C_cb0[11]).zzzw);r0.zw=nativeValue48.zw;
vec4 nativeValue49=texture(C_t0_s1,((r0).zwzz).xy).xzyw;r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue50.z;
vec4 nativeValue51=fma((r0).zzzz,(v8).xxxx,(v0).yyyy);r0.z=nativeValue51.z;
vec4 nativeValue52=((r0).zzzz)+((v5).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=sourceSat(fma((v5).yyyy,abs((r0).zzzz),(v5).xxxx));r0.z=nativeValue53.z;
vec4 nativeValue54=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue54.x;
vec4 nativeValue55=fma((r0).xxxx,(v8).wwww,(C_cb0[105]).xxyz);r0.xzw=nativeValue55.xzw;
vec4 nativeValue56=sourceMax((v9).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue56.x;
vec4 nativeValue57=log2((r1).xxxx);r1.x=nativeValue57.x;
vec4 nativeValue58=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue58.x;
vec4 nativeValue59=exp2((r1).xxxx);r1.x=nativeValue59.x;
vec4 nativeValue60=((r0).xxzw)+(-((r1).xxxx));r0.xzw=nativeValue60.xzw;
vec4 nativeValue61=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue61.x;
vec4 nativeValue62=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxzw)/((r1).xxxx);r0.xzw=nativeValue63.xzw;
vec4 nativeValue64=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue64.xzw;
vec4 nativeValue65=((r0).xxzw)*((v9).zzzz);r0.xzw=nativeValue65.xzw;
vec4 nativeValue66=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue66.xzw;
vec4 nativeValue67=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue67.xzw;
vec4 nativeValue68=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue68.xzw;
vec4 nativeValue69=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue69.x;
vec4 nativeValue70=sqrt((r1).xxxx);r1.x=nativeValue70.x;
vec4 nativeValue71=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue71.y;
vec4 nativeValue72=sourceSat(fma((r1).xxxx,(C_cb0[116]).xxxx,(C_cb0[116]).yyyy));r1.x=nativeValue72.x;
vec4 nativeValue73=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue73.y;
vec4 nativeValue74=sqrt((r1).yyyy);r2.z=nativeValue74.z;
vec4 nativeValue75=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue75.y;
vec4 nativeValue76=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((r0).xxzw,(r3).wwww,(r3).xxyz);r0.xzw=nativeValue79.xzw;
vec4 nativeValue80=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue86.xzw;
vec4 nativeValue87=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue87.xyz;
vec4 nativeValue88=(r0).yyyy;o0.w=nativeValue88.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyz=(Native_TEXCOORD9).xyz;v10.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
