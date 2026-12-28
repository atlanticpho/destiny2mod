#version 430
uniform vec4 C_cb0[112];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s3;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s4;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v8).wwww,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v8).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r0).xxxx,(v10).xxxx,(v9).wwww));r0.y=nativeValue8.y;
vec4 nativeValue9=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbe800000u,0x00000000u,0xbe800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3e800000u,0x00000000u)));r0.xz=nativeValue9.xz;
vec4 nativeValue10=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue10.w;
vec4 nativeValue11=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue11.y;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue12.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue13=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue13.xy;
vec4 nativeValue14=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).wwww)*((r0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)*(uintBitsToFloat(uvec4(0xc0a00000u,0xc0a00000u,0xc0a00000u,0xc0a00000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r1).xyxx,(r0).wwww,(v0).xyxx);r1.xy=nativeValue17.xy;
vec4 nativeValue18=((r1).yyyx)+((v8).xxxy);r1.zw=nativeValue18.zw;
vec4 nativeValue19=roundEven((r1).zwzz);r2.xy=nativeValue19.xy;
vec4 nativeValue20=((r1).zzzw)+(-((r2).xxxy));r1.zw=nativeValue20.zw;
vec4 nativeValue21=fma(abs((r1).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue21.xy;
vec4 nativeValue22=((r1).zzzw)*((r2).xxxy);r1.zw=nativeValue22.zw;
vec4 nativeValue23=fma(abs((r1).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r2.xy=nativeValue23.xy;
vec4 nativeValue24=((r1).zzzw)*((r2).xxxy);r1.zw=nativeValue24.zw;
vec4 nativeValue25=fma((r1).zwzz,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x00000000u,0x00000000u)),(r1).xyxx);r1.xy=nativeValue25.xy;
vec4 nativeValue26=fma((r1).xyxx,(v3).xyxx,(v3).zwzz);r1.xy=nativeValue26.xy;
vec4 nativeValue27=texture(C_t0_s3,((r1).xyxx).xy).yzwx;r0.w=nativeValue27.w;
vec4 nativeValue28=log2((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue29.w;
vec4 nativeValue30=exp2((r0).wwww);r1.x=nativeValue30.x;
vec4 nativeValue31=((r0).xxxx)*((v9).zzzz);r0.x=nativeValue31.x;
vec4 nativeValue32=fma((r0).zzzz,(v9).zzzz,(v0).wwww);r0.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue33.zw;
vec4 nativeValue34=((v11).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue34.xy;
vec4 nativeValue35=((r3).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue35.zw;
vec4 nativeValue36=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue36.xy;
vec4 nativeValue37=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue37.w;
vec4 nativeValue38=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue38.w;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue40.z;
vec4 nativeValue41=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue41.x;
vec4 nativeValue42=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue42.y;
vec4 nativeValue43=texture(C_t1_s4,((r1).xyxx).xy).xwyz;r0.xzw=nativeValue43.xzw;
vec4 nativeValue44=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue44.x;
vec4 nativeValue45=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue45.y;
vec4 nativeValue46=sourceMax((v9).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue46.x;
vec4 nativeValue47=log2((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue48.x;
vec4 nativeValue49=exp2((r1).xxxx);r1.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxzw)+(-((r1).xxxx));r0.xzw=nativeValue50.xzw;
vec4 nativeValue51=log2((v9).yyyy);r1.y=nativeValue51.y;
vec4 nativeValue52=((r1).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.y=nativeValue52.y;
vec4 nativeValue53=exp2((r1).yyyy);r1.y=nativeValue53.y;
vec4 nativeValue54=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue54.x;
vec4 nativeValue55=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue55.x;
vec4 nativeValue56=((r0).xxzw)/((r1).xxxx);r0.xzw=nativeValue56.xzw;
vec4 nativeValue57=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue57.xzw;
vec4 nativeValue58=((r0).xxzw)*((v5).xxyz);r0.xzw=nativeValue58.xzw;
vec4 nativeValue59=((r0).xxzw)*((v10).yyyy);r0.xzw=nativeValue59.xzw;
vec4 nativeValue60=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue60.xzw;
vec4 nativeValue61=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue61.xzw;
vec4 nativeValue62=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue62.xzw;
vec4 nativeValue63=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue63.x;
vec4 nativeValue64=sqrt((r1).xxxx);r1.x=nativeValue64.x;
vec4 nativeValue65=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue65.y;
vec4 nativeValue66=sourceSat(fma((r1).xxxx,(C_cb0[111]).xxxx,(C_cb0[111]).yyyy));r1.x=nativeValue66.x;
vec4 nativeValue67=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue67.y;
vec4 nativeValue68=sqrt((r1).yyyy);r3.z=nativeValue68.z;
vec4 nativeValue69=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue69.y;
vec4 nativeValue70=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((r0).xxzw,(r2).wwww,(r2).xxyz);r0.xzw=nativeValue73.xzw;
vec4 nativeValue74=texture(C_t11_s1,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=texture(C_t13_s1,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue80.xzw;
vec4 nativeValue81=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue81.xyz;
vec4 nativeValue82=(r0).yyyy;o0.w=nativeValue82.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD10;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xy=(Native_TEXCOORD10).xy;v11.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
