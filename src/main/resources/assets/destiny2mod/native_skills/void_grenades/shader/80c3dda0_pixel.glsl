#version 430
uniform vec4 C_cb0[107];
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
vec4 nativeValue0=sourceSat((v1).wwww);r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue1.y;
vec4 nativeValue2=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue2.w;
vec4 nativeValue3=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue3.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue4=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue4.x;
vec4 nativeValue5=inversesqrt((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue6.xyz;
vec4 nativeValue7=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue7.w;
vec4 nativeValue8=inversesqrt((r0).wwww);r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue9.xyz;
vec4 nativeValue10=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue10.x;
vec4 nativeValue11=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue12.x;
vec4 nativeValue13=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue13.x;
vec4 nativeValue14=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u)),uintBitsToFloat(uvec4(0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u)));r0.x=nativeValue14.x;
vec4 nativeValue15=(-((r0).xxxx))+((C_cb0[101]).xyzw);r0.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r2.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(fma(abs((r2).xxxx),uintBitsToFloat(uvec4(0xc1101d62u,0xc1101d62u,0xc1101d62u,0xc1101d62u)),uintBitsToFloat(uvec4(0x4068e560u,0x4068e560u,0x4068e560u,0x4068e560u))));r2.x=nativeValue17.x;
vec4 nativeValue18=(-((r2).xxxx))+((C_cb0[98]).xyzx);r2.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r2).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r2.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r2).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r2.xyz=nativeValue20.xyz;
vec4 nativeValue21=sourceMax((r2).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r2).xyzx)*(uintBitsToFloat(uvec4(0x3e9d53ceu,0x3e927a64u,0x3f4263c8u,0x00000000u)));r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue27.x;
vec4 nativeValue28=sqrt((r1).xxxx);r1.x=nativeValue28.x;
vec4 nativeValue29=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue29.y;
vec4 nativeValue30=sourceSat(fma((r1).xxxx,(C_cb0[106]).xxxx,(C_cb0[106]).yyyy));r1.x=nativeValue30.x;
vec4 nativeValue31=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue31.y;
vec4 nativeValue32=sqrt((r1).yyyy);r2.z=nativeValue32.z;
vec4 nativeValue33=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue33.xy;
vec4 nativeValue34=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue34.y;
vec4 nativeValue35=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=fma((r0).xyzx,(r3).wwww,(r3).xyzx);r0.xyz=nativeValue38.xyz;
vec4 nativeValue39=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue41.yz;
vec4 nativeValue42=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue42.xy;
vec4 nativeValue43=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue48.zw;
vec4 nativeValue49=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue49.x;
vec4 nativeValue50=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue50.x;
vec4 nativeValue51=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue51.x;
vec4 nativeValue52=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue52.x;
vec4 nativeValue53=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u))));r1.x=nativeValue53.x;
vec4 nativeValue54=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue54.x;
vec4 nativeValue55=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue55.x;
vec4 nativeValue56=((r0).wwww)*((r1).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue57.xyz;
vec4 nativeValue58=(r0).wwww;o0.w=nativeValue58.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
