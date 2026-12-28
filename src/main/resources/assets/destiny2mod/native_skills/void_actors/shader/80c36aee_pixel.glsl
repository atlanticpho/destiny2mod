#version 430
uniform vec4 C_cb0[114];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue2.yz;
vec4 nativeValue3=texture(C_t3_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue3.y;
vec4 nativeValue4=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0x400166cfu,0x400166cfu,0x400166cfu,0x400166cfu)),uintBitsToFloat(uvec4(0x3f7a64c3u,0x3f7a64c3u,0x3f7a64c3u,0x3f7a64c3u)));r0.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue6.y;
vec4 nativeValue7=inversesqrt((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue9.x;
vec4 nativeValue10=inversesqrt((r1).xxxx);r1.x=nativeValue10.x;
vec4 nativeValue11=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r0).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ff099fau,0x3ff099fau,0x3ff099fau,0x3ff099fau)),uintBitsToFloat(uvec4(0xbe9435f0u,0xbe9435f0u,0xbe9435f0u,0xbe9435f0u))));r0.y=nativeValue15.y;
vec4 nativeValue16=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbe068cefu,0xbdb3f291u,0xbf7f164cu,0x00000000u)),(C_cb0[98]).xyzx);r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).zzzz)*((r0).zzzz);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x403daf92u,0x403daf92u,0x403daf92u,0x403daf92u)));r0.y=nativeValue18.y;
vec4 nativeValue19=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue24.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue25.zw;
vec4 nativeValue26=((v3).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue26.xy;
vec4 nativeValue27=((r3).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue27.yz;
vec4 nativeValue28=intBitsToFloat(sourceFtoi((r0).yzyy));r2.xy=nativeValue28.xy;
vec4 nativeValue29=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r0.y=nativeValue29.y;
vec4 nativeValue30=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue30.y;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(((r0).yyyy)+((r0).yyyy));r0.y=nativeValue33.y;
vec4 nativeValue34=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue34.y;
vec4 nativeValue35=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=fma((r0).xxxx,(r0).yyyy,-((C_cb0[110]).xxxx));r0.z=nativeValue36.z;
vec4 nativeValue37=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue38.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue39=fma((v0).xxyx,(C_cb0[12]).xxyx,(C_cb0[12]).zzwz);r0.yz=nativeValue39.yz;
vec4 nativeValue40=texture(C_t0_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue40.yz;
vec4 nativeValue41=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue41.yz;
vec4 nativeValue42=fma((r0).yyzy,(C_cb0[101]).xxxx,(v0).xxyx);r0.yz=nativeValue42.yz;
vec4 nativeValue43=fma((r0).yyzy,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r0.yz=nativeValue43.yz;
vec4 nativeValue44=texture(C_t1_s1,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=sourceSat(fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0x00000000u,0xc0000000u,0xc0000000u,0xc0000000u))));r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=fma((r1).xxyz,(r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue52.x;
vec4 nativeValue53=sqrt((r1).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue54.y;
vec4 nativeValue55=sourceSat(fma((r1).xxxx,(C_cb0[113]).xxxx,(C_cb0[113]).yyyy));r1.x=nativeValue55.x;
vec4 nativeValue56=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue56.y;
vec4 nativeValue57=sqrt((r1).yyyy);r3.z=nativeValue57.z;
vec4 nativeValue58=textureLod(C_t21_s3,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue58.y;
vec4 nativeValue59=textureLod(C_t20_s3,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r0).yyzw)*((r2).wwww);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x42c80000u,0x42c80000u,0x42c80000u)),(r2).xxyz);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue71.xyz;
vec4 nativeValue72=(r0).xxxx;o0.w=nativeValue72.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
