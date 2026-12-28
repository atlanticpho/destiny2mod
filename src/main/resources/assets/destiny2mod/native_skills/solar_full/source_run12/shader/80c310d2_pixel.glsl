#version 430
uniform vec4 C_cb0[107];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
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
vec4 r0,r1,r2;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue1.x;
vec4 nativeValue2=sqrt((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue3.y;
vec4 nativeValue4=((r0).xxxx)+((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue5.x;
vec4 nativeValue6=fma((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe843dcdu,0xbd106035u)),(C_cb0[100]).xxyz);r0.xzw=nativeValue6.xzw;
vec4 nativeValue7=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue7.xzw;
vec4 nativeValue8=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue8.xzw;
vec4 nativeValue9=sourceMax((r0).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=log2((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((C_cb0[106]).xxxx);r0.y=nativeValue11.y;
vec4 nativeValue12=exp2((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue13.y;
vec4 nativeValue14=texture(C_t0_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(fma((r1).xxxx,(v3).xxxx,(v3).yyyy));r1.x=nativeValue15.x;
vec4 nativeValue16=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat(((r0).yyyy)*((v4).xxxx));r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*((r0).xzwx);r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).xxzw)*((v4).yyyy);r0.xzw=nativeValue20.xzw;
vec4 nativeValue21=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue21.xzw;
vec4 nativeValue22=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue22.xzw;
vec4 nativeValue23=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue23.xzw;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue26.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue27=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue27.x;
vec4 nativeValue28=sqrt((r1).xxxx);r1.x=nativeValue28.x;
vec4 nativeValue29=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue29.x;
vec4 nativeValue30=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue30.x;
vec4 nativeValue31=sqrt((r1).xxxx);r1.z=nativeValue31.z;
vec4 nativeValue32=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue32.xy;
vec4 nativeValue33=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue33.z;
vec4 nativeValue34=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue34.w;
vec4 nativeValue35=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue35.xy;
vec4 nativeValue36=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue36.xy;
vec4 nativeValue37=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue37.x;
vec4 nativeValue38=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue38.x;
vec4 nativeValue39=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue39.y;
vec4 nativeValue40=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue40.zw;
vec4 nativeValue41=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue41.x;
vec4 nativeValue42=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(((r1).xxxx)+((r1).xxxx));r1.x=nativeValue45.x;
vec4 nativeValue46=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue46.x;
vec4 nativeValue47=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue47.x;
vec4 nativeValue48=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue50.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xy=(Native_TEXCOORD4).xy;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
