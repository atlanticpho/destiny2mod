#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(v4).zzzz,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0xbf418937u,0xbf418937u,0xbf418937u,0xbf418937u))));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.x=nativeValue7.x;
vec4 nativeValue8=fma((C_cb0[97]).xxyz,(r0).xxxx,uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue8.xzw;
vec4 nativeValue9=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue9.xzw;
vec4 nativeValue10=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue10.xzw;
vec4 nativeValue11=((r0).xxzw)*((v5).zzzz);r0.xzw=nativeValue11.xzw;
vec4 nativeValue12=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue12.xzw;
vec4 nativeValue13=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue13.xzw;
vec4 nativeValue14=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue14.xzw;
vec4 nativeValue15=texture(C_t2_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(fma((r1).xxxx,(v3).xxxx,(v3).yyyy));r1.x=nativeValue16.x;
vec4 nativeValue17=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)));r0.y=nativeValue18.y;
vec4 nativeValue19=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue19.y;
vec4 nativeValue20=fma((r0).yyyy,(v5).yyyy,(v5).xxxx);r0.y=nativeValue20.y;
vec4 nativeValue21=((v3).zzzz)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r1.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))));r1.x=nativeValue22.x;
vec4 nativeValue23=inversesqrt((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue24.x;
vec4 nativeValue25=sourceSat(((r0).yyyy)*((r1).xxxx));r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.x=nativeValue26.x;
vec4 nativeValue27=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue28.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue29=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue29.x;
vec4 nativeValue30=sqrt((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue31.y;
vec4 nativeValue32=sourceSat(fma((r1).xxxx,(C_cb0[123]).xxxx,(C_cb0[123]).yyyy));r1.x=nativeValue32.x;
vec4 nativeValue33=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue33.y;
vec4 nativeValue34=sqrt((r1).yyyy);r2.z=nativeValue34.z;
vec4 nativeValue35=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue35.xy;
vec4 nativeValue36=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue36.y;
vec4 nativeValue37=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((r0).xxzw,(r3).wwww,(r3).xxyz);r0.xzw=nativeValue40.xzw;
vec4 nativeValue41=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue43.yz;
vec4 nativeValue44=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue44.xy;
vec4 nativeValue45=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue49.xzw;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue50.zw;
vec4 nativeValue51=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue51.x;
vec4 nativeValue52=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue52.x;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue54.x;
vec4 nativeValue55=sourceSat(((r1).xxxx)+((r1).xxxx));r1.x=nativeValue55.x;
vec4 nativeValue56=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue59.xyz;
vec4 nativeValue60=(r0).yyyy;o0.w=nativeValue60.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
