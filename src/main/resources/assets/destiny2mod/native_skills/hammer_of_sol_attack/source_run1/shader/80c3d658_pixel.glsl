#version 430
uniform vec4 C_cb0[113];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue1.x;
vec4 nativeValue2=sqrt((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue3.x;
vec4 nativeValue4=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=sourceSat(((r0).xxxx)*((v1).wwww));r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue6.z;
vec4 nativeValue7=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue8.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.z=nativeValue9.z;
vec4 nativeValue10=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x3f800000u)));r0.xw=nativeValue10.xw;
vec4 nativeValue11=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.z=nativeValue11.z;
vec4 nativeValue12=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue13.x;
vec4 nativeValue14=(C_cb0[11]).xxxx;r1.yz=nativeValue14.yz;
vec4 nativeValue15=((r0).zzzz)*((r1).xyxx);r1.xy=nativeValue15.xy;
vec4 nativeValue16=(C_cb13[1]).wwww;r1.w=nativeValue16.w;
vec4 nativeValue17=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue17.xy;
vec4 nativeValue18=((r1).xyxx)*((C_cb13[1]).wxww);r1.xy=nativeValue18.xy;
vec4 nativeValue19=((r1).xxxx)*((C_cb13[1]).xxxx);r0.z=nativeValue19.z;
vec4 nativeValue20=((r1).yyyy)*((C_cb8[7]).yzyy);r1.xy=nativeValue20.xy;
vec4 nativeValue21=((r0).zzzz)*((C_cb8[7]).xxxx);r2.x=nativeValue21.x;
vec4 nativeValue22=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue22.z;
vec4 nativeValue23=sqrt((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(fma((r0).zzzz,(C_cb0[112]).xxxx,(C_cb0[112]).yyyy));r0.z=nativeValue25.z;
vec4 nativeValue26=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue26.z;
vec4 nativeValue27=sqrt((r1).zzzz);r3.z=nativeValue27.z;
vec4 nativeValue28=((v3).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue28.xy;
vec4 nativeValue29=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue29.z;
vec4 nativeValue30=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r1).zzzz,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r1).xxyx)*((r4).wwww);r2.yz=nativeValue33.yz;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u));r1.yz=nativeValue34.yz;
vec4 nativeValue35=(r4).wwww;r1.x=nativeValue35.x;
vec4 nativeValue36=fma((r2).xyzx,(r1).xyzx,(r4).xyzx);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=texture(C_t11_s1,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=texture(C_t13_s1,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r3).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue39.xy;
vec4 nativeValue40=intBitsToFloat(sourceFtoi((r3).xyxx));r3.xy=nativeValue40.xy;
vec4 nativeValue41=((r2).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma((r0).zzzz,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r2).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue46.zw;
vec4 nativeValue47=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzxw;r0.z=nativeValue47.z;
vec4 nativeValue48=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue48.z;
vec4 nativeValue49=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue49.z;
vec4 nativeValue50=fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(v0).wwww);r0.w=nativeValue50.w;
vec4 nativeValue51=((r0).xxxx)+((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue53.x;
vec4 nativeValue54=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue54.x;
vec4 nativeValue55=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue55.x;
vec4 nativeValue56=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue57.xyz;
vec4 nativeValue58=(r0).xxxx;o0.w=nativeValue58.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
