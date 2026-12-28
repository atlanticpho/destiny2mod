#version 430
uniform vec4 C_cb0[126];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v3).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue0.x;
vec4 nativeValue1=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((v0).xxyx,(C_cb0[12]).xxyx,(C_cb0[12]).zzwz);r0.yz=nativeValue2.yz;
vec4 nativeValue3=texture(C_t1_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue3.yz;
vec4 nativeValue4=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue4.yz;
vec4 nativeValue5=fma((r0).yyzy,(C_cb0[99]).xxxx,(v0).xxyx);r0.yz=nativeValue5.yz;
vec4 nativeValue6=fma((r0).yzyy,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue6.xy;
vec4 nativeValue7=fma((r0).yyzy,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r0.yz=nativeValue7.yz;
vec4 nativeValue8=texture(C_t2_s1,((r0).yzyy).xy).zxyw;r0.y=nativeValue8.y;
vec4 nativeValue9=texture(C_t3_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue9.w;
vec4 nativeValue10=sourceSat(fma((r0).wwww,(v3).xxxx,(v3).yyyy));r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).wwww)*((v4).wzww);r1.xy=nativeValue11.xy;
vec4 nativeValue12=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f2fdf3cu,0x3f2fdf3cu,0x3f2fdf3cu,0x3f2fdf3cu)),uintBitsToFloat(uvec4(0x3df7ced9u,0x3df7ced9u,0x3df7ced9u,0x3df7ced9u)));r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((v4).zzzz);r0.w=nativeValue13.w;
vec4 nativeValue14=sourceSat(((r0).xxxx)*((r1).xxxx));r0.x=nativeValue14.x;
vec4 nativeValue15=fma((r1).yyyy,uintBitsToFloat(uvec4(0x3e28f5c3u,0x3e28f5c3u,0x3e28f5c3u,0x3e28f5c3u)),(v0).wwww);r1.x=nativeValue15.x;
vec4 nativeValue16=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.y=nativeValue16.y;
vec4 nativeValue17=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.y=nativeValue18.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue19=(v4).yyyy;r0.z=nativeValue19.z;
vec4 nativeValue20=texture(C_t0_s1,((r0).yzyy).xy).wxyz;r1.yzw=nativeValue20.yzw;
vec4 nativeValue21=sourceSat(((r1).yyzw)*((C_cb0[97]).xxyz));r1.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r1).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r1.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r1.yzw=nativeValue23.yzw;
vec4 nativeValue24=sourceMax((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r1).yyzw)*((v1).wwww);r1.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r1).yyzw)*((C_cb13[1]).wwww);r1.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r1).yyzw)*((C_cb13[1]).xxxx);r1.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r1).yyzw)*((C_cb8[7]).xxyz);r1.yzw=nativeValue28.yzw;
vec4 nativeValue29=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue29.y;
vec4 nativeValue30=sqrt((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(fma((r0).yyyy,(C_cb0[125]).xxxx,(C_cb0[125]).yyyy));r0.y=nativeValue32.y;
vec4 nativeValue33=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue33.z;
vec4 nativeValue34=sqrt((r0).zzzz);r2.z=nativeValue34.z;
vec4 nativeValue35=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue35.xy;
vec4 nativeValue36=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue36.z;
vec4 nativeValue37=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=fma((r0).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((r1).yyzw,(r3).wwww,(r3).xxyz);r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r2).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue43.xy;
vec4 nativeValue44=intBitsToFloat(sourceFtoi((r2).xyxx));r2.xy=nativeValue44.xy;
vec4 nativeValue45=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r0).yyyy,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r3).xyzx)*((C_cb8[5]).xyzx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r3).wwww,(C_cb8[6]).xyzx,(r3).xyzx);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r3).xxyz,(C_cb13[1]).xxxx,(r1).yyzw);r1.yzw=nativeValue49.yzw;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue50.zw;
vec4 nativeValue51=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r0.y=nativeValue51.y;
vec4 nativeValue52=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue52.y;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue53.y;
vec4 nativeValue54=(-((r1).xxxx))+((r0).yyyy);r0.y=nativeValue54.y;
vec4 nativeValue55=sourceSat(((r0).yyyy)/((r0).wwww));r0.y=nativeValue55.y;
vec4 nativeValue56=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue56.y;
vec4 nativeValue57=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue57.y;
vec4 nativeValue58=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue58.x;
vec4 nativeValue59=((r0).xxxx)*((r1).yzwy);o0.xyz=nativeValue59.xyz;
vec4 nativeValue60=(r0).xxxx;o0.w=nativeValue60.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
