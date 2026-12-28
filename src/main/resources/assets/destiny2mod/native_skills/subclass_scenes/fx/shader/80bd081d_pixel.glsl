#version 430
uniform vec4 C_cb0[109];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t3_s2;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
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
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((v0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue1.zw;
vec4 nativeValue2=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue2.zw;
vec4 nativeValue3=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).zwzz,(C_cb0[99]).xxxx,(r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).zzzw,(C_cb0[99]).xxxx,(v0).xxxy);r0.zw=nativeValue5.zw;
vec4 nativeValue6=texture(C_t2_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue6.z;
vec4 nativeValue7=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbe0a3d71u,0xbe0a3d71u,0xbe0a3d71u,0xbe0a3d71u))));r0.z=nativeValue7.z;
vec4 nativeValue8=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fa6e979u,0x3fa6e979u,0x3fa6e979u,0x3fa6e979u)),uintBitsToFloat(uvec4(0xbe1ba5e3u,0xbe1ba5e3u,0xbe1ba5e3u,0xbe1ba5e3u))));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=(-((v2).xxyz))+((C_cb12[14]).xxyz);r0.yzw=nativeValue11.yzw;
vec4 nativeValue12=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3dcccccdu,0x3d4ccccdu)),(C_cb0[13]).xxyz);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=texture(C_t3_s2,((r0).yzwy).xyz).yxzw;r0.y=nativeValue13.y;
vec4 nativeValue14=sourceSat(fma((r0).yyyy,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).yyyy,(C_cb0[16]).zzzz,-((C_cb0[103]).xxxx));r0.y=nativeValue15.y;
vec4 nativeValue16=fma((C_cb0[108]).xxxx,(r0).yyyy,(C_cb0[103]).xxxx);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(((r0).xxxx)*((v1).wwww));r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e916872u,0x3e916872u,0x3e916872u,0x3e916872u)),uintBitsToFloat(uvec4(0x3f31eb85u,0x3f31eb85u,0x3f31eb85u,0x3f31eb85u)));r0.x=nativeValue19.x;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue20.z;
vec4 nativeValue21=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue21.y;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue22=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue22.z;
vec4 nativeValue23=sqrt((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue25.z;
vec4 nativeValue26=sqrt((r0).zzzz);r1.z=nativeValue26.z;
vec4 nativeValue27=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue27.xy;
vec4 nativeValue28=textureLod(C_t21_s3,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue28.z;
vec4 nativeValue29=textureLod(C_t20_s3,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue29.w;
vec4 nativeValue30=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue30.xy;
vec4 nativeValue31=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue31.xy;
vec4 nativeValue32=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue34.y;
vec4 nativeValue35=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue35.zw;
vec4 nativeValue36=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue36.z;
vec4 nativeValue37=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue37.z;
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue40.x;
vec4 nativeValue41=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue43.x;
vec4 nativeValue44=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*((C_cb8[7]).xxyz);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x408590bbu,0x40a1b759u,0x41300000u)));r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue48.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
