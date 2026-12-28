#version 430
uniform vec4 C_cb0[103];
uniform vec4 C_cb12[13];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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
vec4 r0,r1;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*((C_cb0[99]).xxxx);r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xyxx,(r0).zzzz,(v0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((v0).xxxy,(C_cb0[13]).xxxy,(C_cb0[13]).zzzw);r0.zw=nativeValue5.zw;
vec4 nativeValue6=texture(C_t1_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue6.zw;
vec4 nativeValue7=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma((r0).zwzz,(C_cb0[102]).xxxx,(r0).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).zzzw,(C_cb0[102]).xxxx,(v0).xxxy);r0.zw=nativeValue9.zw;
vec4 nativeValue10=texture(C_t3_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue10.z;
vec4 nativeValue11=sourceSat((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=fma((r0).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r0.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue13.x;
vec4 nativeValue14=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r0.x=nativeValue14.x;
vec4 nativeValue15=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(((r0).xxxx)*((v1).wwww));r0.y=nativeValue16.y;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue18.y;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue19=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbba3d70cu,0xbba3d70cu,0xbba3d70cu,0xbba3d70cu)),(v0).wwww);r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbd8b4395u,0xbd8b4395u,0xbd8b4395u,0xbd8b4395u)),uintBitsToFloat(uvec4(0x3e158106u,0x3e158106u,0x3e158106u,0x3e158106u)));r0.x=nativeValue20.x;
vec4 nativeValue21=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3c8b4396u,0x3c8b4396u,0x3c8b4396u,0x3c8b4396u)));r0.z=nativeValue21.z;
vec4 nativeValue22=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue22.xy;
vec4 nativeValue23=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue23.xy;
vec4 nativeValue24=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue24.xy;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue25.zw;
vec4 nativeValue26=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xzwy;r0.w=nativeValue26.w;
vec4 nativeValue27=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue27.z;
vec4 nativeValue28=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue28.x;
vec4 nativeValue29=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue29.x;
vec4 nativeValue30=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue30.x;
vec4 nativeValue31=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue31.x;
vec4 nativeValue32=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0xbe4ccccdu,0xbe4ccccdu)));r0.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=sourceMax((r0).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));o0.xyzw=nativeValue33.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
