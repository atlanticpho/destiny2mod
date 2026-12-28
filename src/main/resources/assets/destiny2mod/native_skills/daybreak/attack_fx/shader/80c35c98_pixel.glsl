#version 430
uniform vec4 C_cb0[126];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s3;
uniform sampler2D C_t2_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v7).wwww,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v7).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((v8).yyyy)*((C_cb0[125]).xxxx);r0.z=nativeValue4.z;
vec4 nativeValue5=floor((r0).zzzz);r0.z=nativeValue5.z;
vec4 nativeValue6=((r0).zzzz)*((C_cb0[122]).xxxy);r0.zw=nativeValue6.zw;
vec4 nativeValue7=fma((r0).xyxx,(C_cb0[121]).xyxx,(r0).zwzz);r0.xy=nativeValue7.xy;
vec4 nativeValue8=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue8.x;
vec4 nativeValue9=log2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue10.x;
vec4 nativeValue11=exp2((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=sourceSat(fma((r0).xxxx,(v9).zzzz,(v9).yyyy));r0.y=nativeValue12.y;
vec4 nativeValue13=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbe843fe6u,0x00000000u,0xbf0fe5c9u,0x00000000u)),uintBitsToFloat(uvec4(0x3f01a9fcu,0x00000000u,0x3f26dc5du,0x00000000u)));r0.xz=nativeValue13.xz;
vec4 nativeValue14=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue16.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue17=((r0).xxxx)*((v9).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=fma((r0).zzzz,(v9).xxxx,(v0).wwww);r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue19.zw;
vec4 nativeValue20=((v10).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue20.xy;
vec4 nativeValue21=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue21.xy;
vec4 nativeValue22=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue22.xy;
vec4 nativeValue23=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue24.w;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue27.x;
vec4 nativeValue28=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).xxxx)+((v8).zzzz);r1.y=nativeValue29.y;
vec4 nativeValue30=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue30.x;
vec4 nativeValue31=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue31.x;
vec4 nativeValue32=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue32.yz;
vec4 nativeValue33=texture(C_t0_s3,((r0).yzyy).xy).xyzw;r1.x=nativeValue33.x;
vec4 nativeValue34=texture(C_t1_s4,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=sourceMax((v8).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue35.x;
vec4 nativeValue36=log2((r1).xxxx);r1.x=nativeValue36.x;
vec4 nativeValue37=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue37.x;
vec4 nativeValue38=exp2((r1).xxxx);r1.x=nativeValue38.x;
vec4 nativeValue39=((r0).yyzw)+(-((r1).xxxx));r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue41.x;
vec4 nativeValue42=((r0).yyzw)/((r1).xxxx);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue44.x;
vec4 nativeValue45=(v9).wwww;r1.yz=nativeValue45.yz;
vec4 nativeValue46=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=(v9).wwww;r1.x=nativeValue47.x;
vec4 nativeValue48=(C_cb13[1]).wwww;r1.yz=nativeValue48.yz;
vec4 nativeValue49=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).yyyy)*((C_cb13[1]).xxxx);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).zzzw)*((C_cb8[7]).yyyz);r0.zw=nativeValue52.zw;
vec4 nativeValue53=((r0).yyyy)*((C_cb8[7]).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue54.y;
vec4 nativeValue55=sqrt((r0).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue56.w;
vec4 nativeValue57=sourceSat(fma((r0).yyyy,(C_cb0[119]).xxxx,(C_cb0[119]).yyyy));r0.y=nativeValue57.y;
vec4 nativeValue58=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue58.w;
vec4 nativeValue59=sqrt((r1).wwww);r2.z=nativeValue59.z;
vec4 nativeValue60=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r1.w=nativeValue60.w;
vec4 nativeValue61=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r1).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r0).zzwz)*((r3).wwww);r1.yz=nativeValue64.yz;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u));r4.yz=nativeValue65.yz;
vec4 nativeValue66=(r3).wwww;r4.x=nativeValue66.x;
vec4 nativeValue67=fma((r1).xyzx,(r4).xyzx,(r3).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r0).yyyy,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r2).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r2).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue75.xyz;
vec4 nativeValue76=(r0).xxxx;o0.w=nativeValue76.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
