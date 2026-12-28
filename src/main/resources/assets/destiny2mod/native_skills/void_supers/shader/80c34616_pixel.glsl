#version 430
uniform vec4 C_cb0[119];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=log2((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue3.x;
vec4 nativeValue4=exp2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=sourceSat(((r0).xxxx)*((v8).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue6.z;
vec4 nativeValue7=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue8.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue9=fma((v0).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.zw=nativeValue9.zw;
vec4 nativeValue10=texture(C_t3_s3,((r0).zwzz).xy).zwxy;r0.zw=nativeValue10.zw;
vec4 nativeValue11=fma((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x3e800000u)),(v0).xxxy);r0.zw=nativeValue11.zw;
vec4 nativeValue12=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe000000u,0xbe000000u)));r0.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r0).zzzw,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue13.zw;
vec4 nativeValue14=texture(C_t0_s3,((r0).zwzz).xy).zwxy;r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d8b4395u,0x3d8b4395u,0x3d8b4395u,0x3d8b4395u)),uintBitsToFloat(uvec4(0x3d656042u,0x3d656042u,0x3d656042u,0x3d656042u)));r1.x=nativeValue15.x;
vec4 nativeValue16=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d60ded3u,0x3d60ded3u,0x3d60ded3u,0x3d60ded3u)),(v0).wwww);r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3cc08312u,0x3cc08312u,0x3cc08312u,0x3cc08312u)));r0.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue18.zw;
vec4 nativeValue19=((v9).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue19.xy;
vec4 nativeValue20=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue20.yz;
vec4 nativeValue21=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue21.xy;
vec4 nativeValue22=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue22.y;
vec4 nativeValue23=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue23.y;
vec4 nativeValue24=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue24.y;
vec4 nativeValue25=(-((r0).xxxx))+((r1).yyyy);r0.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(((r0).xxxx)/((r1).xxxx));r0.x=nativeValue26.x;
vec4 nativeValue27=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue27.x;
vec4 nativeValue28=((r0).xxxx)+((v7).zzzz);r0.w=nativeValue28.w;
vec4 nativeValue29=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue29.x;
vec4 nativeValue30=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue30.x;
vec4 nativeValue31=texture(C_t1_s4,((r0).zwzz).xy).wxyz;r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=sourceMax((v7).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue32.x;
vec4 nativeValue33=log2((r1).xxxx);r1.x=nativeValue33.x;
vec4 nativeValue34=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue34.x;
vec4 nativeValue35=exp2((r1).xxxx);r1.x=nativeValue35.x;
vec4 nativeValue36=((r0).yyzw)+(-((r1).xxxx));r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue37.x;
vec4 nativeValue38=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue38.x;
vec4 nativeValue39=((r0).yyzw)/((r1).xxxx);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).yyzw)*((v5).xxyz);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r0).yyzw)*((v8).zzzz);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue46.x;
vec4 nativeValue47=sqrt((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue48.y;
vec4 nativeValue49=sourceSat(fma((r1).xxxx,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r1.x=nativeValue49.x;
vec4 nativeValue50=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r1).yyyy);r3.z=nativeValue51.z;
vec4 nativeValue52=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue52.y;
vec4 nativeValue53=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=texture(C_t11_s1,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=texture(C_t13_s1,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue64.xyz;
vec4 nativeValue65=(r0).xxxx;o0.w=nativeValue65.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyz=(Native_TEXCOORD8).xyz;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
