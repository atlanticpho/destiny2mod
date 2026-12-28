#version 430
uniform vec4 C_cb0[119];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=sourceSat(fma(abs((v0).yyyy),uintBitsToFloat(uvec4(0xc0b6db6eu,0xc0b6db6eu,0xc0b6db6eu,0xc0b6db6eu)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))));r0.x=nativeValue0.x;
vec4 nativeValue1=((v0).yyyy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf800000u,0x00000000u)));r0.yz=nativeValue1.yz;
vec4 nativeValue2=fma(abs((r0).zzyz),uintBitsToFloat(uvec4(0x00000000u,0xc0b6db6eu,0xc0000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3fc00000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue2.yz;
vec4 nativeValue3=sourceSat((r0).yyyy);r0.y=nativeValue3.y;
vec4 nativeValue4=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=((r0).yyyy)+((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=sourceSat(fma((r0).zzzz,(C_cb0[100]).xxxx,(r0).xxxx));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*((v1).wwww);r0.x=nativeValue8.x;
vec4 nativeValue9=((v3).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.y=nativeValue9.y;
vec4 nativeValue10=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.y=nativeValue10.y;
vec4 nativeValue11=log2((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.y=nativeValue12.y;
vec4 nativeValue13=exp2((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue14.x;
vec4 nativeValue15=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue17.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue18=sourceMax((v4).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue18.y;
vec4 nativeValue19=log2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue20.y;
vec4 nativeValue21=exp2((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue22.y;
vec4 nativeValue23=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue24.y;
vec4 nativeValue25=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)*((v3).xxyz);r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue30.x;
vec4 nativeValue31=sqrt((r1).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(fma((r1).xxxx,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r1.x=nativeValue33.x;
vec4 nativeValue34=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue34.y;
vec4 nativeValue35=sqrt((r1).yyyy);r2.z=nativeValue35.z;
vec4 nativeValue36=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue36.xy;
vec4 nativeValue37=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue37.y;
vec4 nativeValue38=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r0).yyzw)*((r3).wwww);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40a00000u,0x40a00000u,0x40a00000u)),(r3).xxyz);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue45.yz;
vec4 nativeValue46=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue46.xy;
vec4 nativeValue47=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue52.zw;
vec4 nativeValue53=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue53.x;
vec4 nativeValue54=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue55.x;
vec4 nativeValue56=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue56.x;
vec4 nativeValue57=sourceSat(((r1).xxxx)+((r1).xxxx));r1.x=nativeValue57.x;
vec4 nativeValue58=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue58.x;
vec4 nativeValue59=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue59.x;
vec4 nativeValue60=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue61.xyz;
vec4 nativeValue62=(r0).xxxx;o0.w=nativeValue62.w;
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
