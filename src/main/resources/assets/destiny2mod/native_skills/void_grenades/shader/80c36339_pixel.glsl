#version 430
uniform vec4 C_cb0[135];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t3_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s4;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v8).wwww)*((C_cb0[124]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=floor((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((C_cb0[121]).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v0).xyxx,(C_cb0[120]).xyxx,(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=fma((v0).xxyx,(v4).xxyx,(v4).zzwz);r0.yz=nativeValue8.yz;
vec4 nativeValue9=texture(C_t3_s3,((r0).yzyy).xy).yxzw;r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=log2((r0).xxxx);r0.y=nativeValue11.y;
vec4 nativeValue12=fma((r0).xxxx,uintBitsToFloat(uvec4(0x400e5fd9u,0x00000000u,0x3ffe872cu,0x00000000u)),uintBitsToFloat(uvec4(0x3f46809du,0x00000000u,0x3e0a0903u,0x00000000u)));r0.xz=nativeValue12.xz;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[134]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).yyyy)*((r0).wwww);r0.y=nativeValue14.y;
vec4 nativeValue15=exp2((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r0).yyyy,(v10).xxxx,(v9).wwww));r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue17.w;
vec4 nativeValue18=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue19.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue20=((r0).xxxx)*((v9).zzzz);r0.x=nativeValue20.x;
vec4 nativeValue21=fma((r0).zzzz,(v9).zzzz,(v0).wwww);r0.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue22.zw;
vec4 nativeValue23=((v11).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue23.xy;
vec4 nativeValue24=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue24.xy;
vec4 nativeValue25=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue25.xy;
vec4 nativeValue26=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue26.w;
vec4 nativeValue27=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue30.x;
vec4 nativeValue31=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue31.x;
vec4 nativeValue32=((r0).xxxx)+((v9).xxxx);r1.y=nativeValue32.y;
vec4 nativeValue33=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue33.x;
vec4 nativeValue34=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue34.x;
vec4 nativeValue35=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue35.yz;
vec4 nativeValue36=texture(C_t0_s3,((r0).yzyy).xy).xyzw;r1.x=nativeValue36.x;
vec4 nativeValue37=texture(C_t1_s4,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=sourceMax((v9).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue38.x;
vec4 nativeValue39=log2((r1).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue40.x;
vec4 nativeValue41=exp2((r1).xxxx);r1.x=nativeValue41.x;
vec4 nativeValue42=((r0).yyzw)+(-((r1).xxxx));r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue43.x;
vec4 nativeValue44=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue44.x;
vec4 nativeValue45=((r0).yyzw)/((r1).xxxx);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)*((v5).xxyz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)*((v10).yyyy);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue52.x;
vec4 nativeValue53=sqrt((r1).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue54.y;
vec4 nativeValue55=sourceSat(fma((r1).xxxx,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r1.x=nativeValue55.x;
vec4 nativeValue56=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue56.y;
vec4 nativeValue57=sqrt((r1).yyyy);r2.z=nativeValue57.z;
vec4 nativeValue58=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue58.y;
vec4 nativeValue59=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue70.xyz;
vec4 nativeValue71=(r0).xxxx;o0.w=nativeValue71.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD10;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xy=(Native_TEXCOORD10).xy;v11.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
