#version 430
uniform vec4 C_cb0[114];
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
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f8c59d1u,0x3f8c59d1u,0x3f8c59d1u,0x3f8c59d1u)));r0.y=nativeValue8.y;
vec4 nativeValue9=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbfa23b0cu,0xbfa23b0cu,0xbfa23b0cu,0xbfa23b0cu)),uintBitsToFloat(uvec4(0x3ebb89d7u,0x3ebb89d7u,0x3ebb89d7u,0x3ebb89d7u)));r0.x=nativeValue9.x;
vec4 nativeValue10=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.x=nativeValue11.x;
vec4 nativeValue12=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.x=nativeValue12.x;
vec4 nativeValue13=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)*((C_cb13[1]).wwww);r0.x=nativeValue14.x;
vec4 nativeValue15=((r0).xxxx)*((C_cb13[1]).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=((r0).xxxx)*((C_cb8[7]).xxyz);r0.xzw=nativeValue16.xzw;
vec4 nativeValue17=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(fma((r0).yyyy,(v1).wwww,uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r1.x=nativeValue18.x;
vec4 nativeValue19=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),(v0).wwww);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.y=nativeValue20.y;
vec4 nativeValue21=((r1).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(((r1).xxxx)*((v0).zzzz));r1.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.y=nativeValue23.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue24=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue24.y;
vec4 nativeValue25=sqrt((r1).yyyy);r1.y=nativeValue25.y;
vec4 nativeValue26=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(fma((r1).yyyy,(C_cb0[113]).xxxx,(C_cb0[113]).yyyy));r1.y=nativeValue27.y;
vec4 nativeValue28=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue28.z;
vec4 nativeValue29=sqrt((r1).zzzz);r2.z=nativeValue29.z;
vec4 nativeValue30=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue30.xy;
vec4 nativeValue31=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue31.z;
vec4 nativeValue32=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=fma((r1).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r0).xxzw)*((r3).wwww);r0.xzw=nativeValue35.xzw;
vec4 nativeValue36=fma((r0).xxzw,uintBitsToFloat(uvec4(0x3c8142f6u,0x00000000u,0x3ceece14u,0x3df4d057u)),(r3).xxyz);r0.xzw=nativeValue36.xzw;
vec4 nativeValue37=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r2).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue39.zw;
vec4 nativeValue40=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue40.xy;
vec4 nativeValue41=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma((r1).yyyy,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r3).xxyz)*((C_cb8[5]).xxyz);r1.yzw=nativeValue43.yzw;
vec4 nativeValue44=fma((r3).wwww,(C_cb8[6]).xxyz,(r1).yyzw);r1.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((r1).yyzw,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue45.xzw;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue46.zw;
vec4 nativeValue47=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue47.y;
vec4 nativeValue48=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue48.y;
vec4 nativeValue49=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue49.y;
vec4 nativeValue50=(-((r0).yyyy))+((r1).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.y=nativeValue51.y;
vec4 nativeValue52=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue52.y;
vec4 nativeValue53=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue53.y;
vec4 nativeValue54=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue55.xyz;
vec4 nativeValue56=(r0).yyyy;o0.w=nativeValue56.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
