#version 430
uniform vec4 C_cb0[122];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[121]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t1_s1,((r0).xyxx).xy).yzxw;r0.z=nativeValue4.z;
vec4 nativeValue5=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue5.xy;
vec4 nativeValue6=fma((r0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fb33333u,0x3fb33333u,0x3fb33333u,0x3fb33333u)),uintBitsToFloat(uvec4(0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu,0xbe4ccccdu))));r0.x=nativeValue8.x;
vec4 nativeValue9=texture(C_t0_s1,((r1).xyxx).xy).yxzw;r0.y=nativeValue9.y;
vec4 nativeValue10=(-((r0).yyyy))+((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=fma((C_cb0[100]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f83d70au,0x3f83d70au,0x3f83d70au,0x3f83d70au)),uintBitsToFloat(uvec4(0xbcf5c28fu,0xbcf5c28fu,0xbcf5c28fu,0xbcf5c28fu))));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue13.x;
vec4 nativeValue14=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue14.y;
vec4 nativeValue15=inversesqrt((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue16.yzw;
vec4 nativeValue17=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue17.x;
vec4 nativeValue18=inversesqrt((r1).xxxx);r1.x=nativeValue18.x;
vec4 nativeValue19=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ff535f4u,0x3ff535f4u,0x3ff535f4u,0x3ff535f4u)),uintBitsToFloat(uvec4(0xbe2ca0c3u,0xbe2ca0c3u,0xbe2ca0c3u,0xbe2ca0c3u))));r0.y=nativeValue22.y;
vec4 nativeValue23=((v3).xxxy)*((C_cb12[12]).zzzw);r0.zw=nativeValue23.zw;
vec4 nativeValue24=((r0).zzzw)*((C_cb12[12]).xxxy);r0.zw=nativeValue24.zw;
vec4 nativeValue25=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue25.xy;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue26.zw;
vec4 nativeValue27=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue28.z;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue30.z;
vec4 nativeValue31=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ff1826fu,0x3ff1826fu,0x3ff1826fu,0x3ff1826fu))));r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)*((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue33.x;
vec4 nativeValue34=sourceSat(((r0).xxxx)*((v1).wwww));r0.y=nativeValue34.y;
vec4 nativeValue35=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e645a1du,0x3e645a1du,0x3e645a1du,0x3e645a1du)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.x=nativeValue35.x;
vec4 nativeValue36=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue36.x;
vec4 nativeValue37=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue41.x;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue42=((C_cb0[14]).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x40e00000u,0x40e00000u,0x40e00000u)));r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue47.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
