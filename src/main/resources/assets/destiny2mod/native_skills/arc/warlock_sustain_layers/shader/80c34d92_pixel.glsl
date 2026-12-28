#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue1.x;
vec4 nativeValue2=sqrt((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue3.x;
vec4 nativeValue4=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)*((r0).xxxx);r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),(r0).yyyy);r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.y=nativeValue10.y;
vec4 nativeValue11=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(fma((r0).xxxx,(v4).yyyy,(v4).xxxx));r0.z=nativeValue12.z;
vec4 nativeValue13=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x00000000u,0x3f800000u)));r0.xw=nativeValue13.xw;
vec4 nativeValue14=((r0).zzzz)*((r0).yyyy);r1.x=nativeValue14.x;
vec4 nativeValue15=((r0).yyyy)*((v3).xxyz);r1.yzw=nativeValue15.yzw;
vec4 nativeValue16=((r1).yyzw)*((v4).zzzz);r1.yzw=nativeValue16.yzw;
vec4 nativeValue17=((r1).yyzw)*((C_cb13[1]).wwww);r1.yzw=nativeValue17.yzw;
vec4 nativeValue18=((r1).yyzw)*((C_cb13[1]).xxxx);r1.yzw=nativeValue18.yzw;
vec4 nativeValue19=((r1).yyzw)*((C_cb8[7]).xxyz);r1.yzw=nativeValue19.yzw;
vec4 nativeValue20=sourceSat(((r0).zzzz)*((v0).zzzz));r0.y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue21.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue22=((r0).xxxx)*((v3).wwww);r0.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).wwww,(v3).wwww,(v0).wwww);r0.z=nativeValue23.z;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue24.zw;
vec4 nativeValue25=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue25.xy;
vec4 nativeValue26=((r3).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue26.xy;
vec4 nativeValue27=intBitsToFloat(sourceFtoi((r4).xyxx));r2.xy=nativeValue27.xy;
vec4 nativeValue28=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue29.w;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue32.x;
vec4 nativeValue33=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue33.x;
vec4 nativeValue34=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue34.x;
vec4 nativeValue35=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue35.z;
vec4 nativeValue36=sqrt((r0).zzzz);r0.z=nativeValue36.z;
vec4 nativeValue37=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue37.z;
vec4 nativeValue38=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue38.z;
vec4 nativeValue39=sqrt((r0).zzzz);r3.z=nativeValue39.z;
vec4 nativeValue40=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue40.z;
vec4 nativeValue41=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue42.w;
vec4 nativeValue43=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)*((r1).yzwy);o0.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue47.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
