#version 430
uniform vec4 C_cb0[99];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue2.w;
vec4 nativeValue3=sqrt((r0).zzzz);r0.z=nativeValue3.z;
vec4 nativeValue4=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fc31f36u,0x3fc31f36u,0x3fc31f36u,0x3fc31f36u)),uintBitsToFloat(uvec4(0xbf063e6cu,0xbf063e6cu,0xbf063e6cu,0xbf063e6cu))));r0.z=nativeValue4.z;
vec4 nativeValue5=((r0).wwww)*(uintBitsToFloat(uvec4(0xc1600000u,0xc1600000u,0xc1600000u,0xc1600000u)));r0.w=nativeValue5.w;
vec4 nativeValue6=fma((r0).xyxx,(r0).wwww,(v0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=((r0).xxxx)+((C_cb0[14]).zzzz);r1.y=nativeValue7.y;
vec4 nativeValue8=(r0).yyyy;r1.x=nativeValue8.x;
vec4 nativeValue9=roundEven((r1).xxxy);r1.zw=nativeValue9.zw;
vec4 nativeValue10=(-((r1).zwzz))+((r1).xyxx);r1.xy=nativeValue10.xy;
vec4 nativeValue11=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r1.zw=nativeValue11.zw;
vec4 nativeValue12=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue12.xy;
vec4 nativeValue13=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r1.zw=nativeValue13.zw;
vec4 nativeValue14=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r1).xyxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t1_s1,((r0).xyxx).xy).xywz;r0.xyw=nativeValue16.xyw;
vec4 nativeValue17=sourceMax((v3).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue17.x;
vec4 nativeValue18=log2((r1).xxxx);r1.x=nativeValue18.x;
vec4 nativeValue19=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue19.x;
vec4 nativeValue20=exp2((r1).xxxx);r1.x=nativeValue20.x;
vec4 nativeValue21=((r0).xyxw)+(-((r1).xxxx));r0.xyw=nativeValue21.xyw;
vec4 nativeValue22=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue22.x;
vec4 nativeValue23=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue23.x;
vec4 nativeValue24=((r0).xyxw)/((r1).xxxx);r0.xyw=nativeValue24.xyw;
vec4 nativeValue25=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue25.xyw;
vec4 nativeValue26=(-((C_cb0[97]).wwww))+((C_cb0[98]).wwww);r1.x=nativeValue26.x;
vec4 nativeValue27=fma((r0).zzzz,(r1).xxxx,(C_cb0[97]).wwww);r0.z=nativeValue27.z;
vec4 nativeValue28=texture(C_t0_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue28.x;
vec4 nativeValue29=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(((r0).zzzz)*((v3).yyyy));r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*((r0).xywx);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).xyxw)*((C_cb0[13]).xyxz);r0.xyw=nativeValue32.xyw;
vec4 nativeValue33=((r0).xyxw)*((C_cb0[15]).yyyy);r0.xyw=nativeValue33.xyw;
vec4 nativeValue34=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue34.xyw;
vec4 nativeValue35=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue35.xyw;
vec4 nativeValue36=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue36.xyw;
vec4 nativeValue37=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue37.z;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue40.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue41=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue41.xy;
vec4 nativeValue42=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue42.xy;
vec4 nativeValue43=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue43.xy;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue44.zw;
vec4 nativeValue45=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue45.x;
vec4 nativeValue46=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue48.x;
vec4 nativeValue49=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u))));r1.x=nativeValue49.x;
vec4 nativeValue50=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue51.x;
vec4 nativeValue52=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue54.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xy=(Native_TEXCOORD3).xy;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
