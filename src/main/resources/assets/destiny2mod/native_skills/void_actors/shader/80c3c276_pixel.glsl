#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[14];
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
vec4 nativeValue0=fma((v5).xyxx,(C_cb12[12]).zwzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue1.x;
vec4 nativeValue2=sqrt((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x400e38e3u,0x400e38e3u,0x400e38e3u,0x400e38e3u)),uintBitsToFloat(uvec4(0xbde38e2au,0xbde38e2au,0xbde38e2au,0xbde38e2au))));r0.x=nativeValue3.x;
vec4 nativeValue4=log2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)*((C_cb0[102]).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=exp2((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)+(-((C_cb0[97]).xxxx));r0.x=nativeValue7.x;
vec4 nativeValue8=fma((C_cb12[13]).yyyy,(r0).xxxx,(C_cb0[97]).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue9.yz;
vec4 nativeValue10=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue10.y;
vec4 nativeValue11=sqrt((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u))));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(((r0).xxxx)*((v4).xxxx));r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue18.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue19=((v3).xyzx)*((v4).yyyy);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue23.z;
vec4 nativeValue24=sqrt((r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue25.w;
vec4 nativeValue26=sourceSat(fma((r0).zzzz,(C_cb0[116]).xxxx,(C_cb0[116]).yyyy));r0.z=nativeValue26.z;
vec4 nativeValue27=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue27.w;
vec4 nativeValue28=sqrt((r0).wwww);r2.z=nativeValue28.z;
vec4 nativeValue29=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue29.xy;
vec4 nativeValue30=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue30.w;
vec4 nativeValue31=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma((r0).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=fma((r1).xyzx,(r3).wwww,(r3).xyzx);r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r2).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue37.xy;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r2).xyxx));r2.xy=nativeValue38.xy;
vec4 nativeValue39=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r3).xyzx)*((C_cb8[5]).xyzx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r3).wwww,(C_cb8[6]).xyzx,(r3).xyzx);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r3).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue44.zw;
vec4 nativeValue45=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r0.z=nativeValue45.z;
vec4 nativeValue46=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue46.z;
vec4 nativeValue47=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d88ce70u,0x3d88ce70u,0x3d88ce70u,0x3d88ce70u)),(v0).wwww);r0.w=nativeValue48.w;
vec4 nativeValue49=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3ea147aeu,0x3ea147aeu,0x3ea147aeu,0x3ea147aeu)),uintBitsToFloat(uvec4(0x3d65c91du,0x3d65c91du,0x3d65c91du,0x3d65c91du)));r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).wwww)+(uintBitsToFloat(uvec4(0x3cbb98c8u,0x3cbb98c8u,0x3cbb98c8u,0x3cbb98c8u)));r0.w=nativeValue50.w;
vec4 nativeValue51=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue51.z;
vec4 nativeValue52=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue52.x;
vec4 nativeValue53=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue53.x;
vec4 nativeValue54=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue54.x;
vec4 nativeValue55=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue55.x;
vec4 nativeValue56=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue56.xyz;
vec4 nativeValue57=(r0).xxxx;o0.w=nativeValue57.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xy=(Native_TEXCOORD4).xy;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
