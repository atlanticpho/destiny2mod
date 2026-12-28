#version 430
uniform vec4 C_cb0[111];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t2_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue6.zw;
vec4 nativeValue7=((v8).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue7.xy;
vec4 nativeValue8=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue8.zw;
vec4 nativeValue9=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue9.xy;
vec4 nativeValue10=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue10.z;
vec4 nativeValue11=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue13.z;
vec4 nativeValue14=((v7).xxxx)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat(((r0).zzzz)/((r0).wwww));r0.z=nativeValue15.z;
vec4 nativeValue16=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue16.y;
vec4 nativeValue17=texture(C_t1_s3,((r0).xyxx).xy).xwyz;r0.xzw=nativeValue17.xzw;
vec4 nativeValue18=sourceMax((v6).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue18.x;
vec4 nativeValue19=log2((r1).xxxx);r1.x=nativeValue19.x;
vec4 nativeValue20=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue20.x;
vec4 nativeValue21=exp2((r1).xxxx);r1.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxzw)+(-((r1).xxxx));r0.xzw=nativeValue22.xzw;
vec4 nativeValue23=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue23.x;
vec4 nativeValue24=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue24.x;
vec4 nativeValue25=((r0).xxzw)/((r1).xxxx);r0.xzw=nativeValue25.xzw;
vec4 nativeValue26=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue26.xzw;
vec4 nativeValue27=texture(C_t2_s2,((v0).xyxx).xy).xyzw;r1.x=nativeValue27.x;
vec4 nativeValue28=log2((r1).xxxx);r1.x=nativeValue28.x;
vec4 nativeValue29=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue29.x;
vec4 nativeValue30=exp2((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(fma((r1).xxxx,(v7).zzzz,(v7).yyyy));r1.x=nativeValue31.x;
vec4 nativeValue32=((r0).xxzw)*((r1).xxxx);r1.yzw=nativeValue32.yzw;
vec4 nativeValue33=sourceSat(((r1).xxxx)*((v0).zzzz));r3.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r1).yzwy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue36.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue37=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue37.x;
vec4 nativeValue38=sqrt((r1).xxxx);r1.x=nativeValue38.x;
vec4 nativeValue39=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue39.x;
vec4 nativeValue40=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=sqrt((r1).xxxx);r2.z=nativeValue41.z;
vec4 nativeValue42=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue42.x;
vec4 nativeValue43=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue43.y;
vec4 nativeValue44=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue44.y;
vec4 nativeValue45=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue45.x;
vec4 nativeValue46=(v7).wwww;r2.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.z=nativeValue47.z;
vec4 nativeValue48=((r0).xxzw)*((r2).xxxz);r0.xzw=nativeValue48.xzw;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x3dedf8b1u,0x3f087ffeu,0x00000000u,0x00000000u));r2.xy=nativeValue49.xy;
vec4 nativeValue50=(v7).wwww;r2.z=nativeValue50.z;
vec4 nativeValue51=((r0).xzwx)*((r2).xyzx);r3.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue52.x;
vec4 nativeValue53=inversesqrt((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*((v1).xxyz);r0.xzw=nativeValue54.xzw;
vec4 nativeValue55=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.y=nativeValue55.y;
vec4 nativeValue56=inversesqrt((r1).yyyy);r1.y=nativeValue56.y;
vec4 nativeValue57=((r1).yyyy)*((v2).xxyz);r1.yzw=nativeValue57.yzw;
vec4 nativeValue58=vec4(dot(((r1).yzwy).xyz,((r0).xzwx).xyz));r0.x=nativeValue58.x;
vec4 nativeValue59=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue59.x;
vec4 nativeValue60=(-((r0).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue60.xy;
vec4 nativeValue61=log2((r0).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)*((C_cb0[109]).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=exp2((r0).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue64.z;
vec4 nativeValue65=fma((C_cb0[110]).xxxx,(r0).zzzz,(r0).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue66.x;
vec4 nativeValue67=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xbff77668u,0xbff77668u,0xbff77668u,0xbff77668u)),uintBitsToFloat(uvec4(0x3ff77668u,0x3ff77668u,0x3ff77668u,0x3ff77668u))));r0.x=nativeValue67.x;
vec4 nativeValue68=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r2).xyzw)*((r3).xyzw);r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r1).xxxx)*((r2).wwww);r0.x=nativeValue70.x;
vec4 nativeValue71=((r2).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue74.x;
vec4 nativeValue75=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue76.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
