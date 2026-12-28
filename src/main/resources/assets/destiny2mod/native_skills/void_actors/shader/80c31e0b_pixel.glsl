#version 430
uniform vec4 C_cb0[102];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s3;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t0_s3;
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
vec4 nativeValue0=fma((v0).yxyy,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x00000000u,0x00000000u)),(v8).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=roundEven((r0).xxxy);r0.zw=nativeValue1.zw;
vec4 nativeValue2=(-((r0).zwzz))+((r0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r0.zw=nativeValue3.zw;
vec4 nativeValue4=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma(abs((r0).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=((r0).zwzz)*((r0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue7.xy;
vec4 nativeValue8=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue8.x;
vec4 nativeValue9=log2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue10.x;
vec4 nativeValue11=exp2((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=sourceSat(((r0).xxxx)*((v9).zzzz));r0.x=nativeValue12.x;
vec4 nativeValue13=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue13.y;
vec4 nativeValue14=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue15.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue16=fma((v0).xxyx,(v4).xxyx,(v4).zzwz);r0.yz=nativeValue16.yz;
vec4 nativeValue17=texture(C_t2_s3,((r0).yzyy).xy).zxyw;r0.yz=nativeValue17.yz;
vec4 nativeValue18=fma((r0).yyzy,(v8).yyyy,(v0).xxyx);r0.yz=nativeValue18.yz;
vec4 nativeValue19=fma((v8).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)),(r0).yyzy);r0.yz=nativeValue19.yz;
vec4 nativeValue20=fma((r0).yyzy,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue20.yz;
vec4 nativeValue21=texture(C_t0_s3,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=sourceMax((v9).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue22.x;
vec4 nativeValue23=log2((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue24.x;
vec4 nativeValue25=exp2((r1).xxxx);r1.x=nativeValue25.x;
vec4 nativeValue26=((r0).yyzw)+(-((r1).xxxx));r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue27.x;
vec4 nativeValue28=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue28.x;
vec4 nativeValue29=((r0).yyzw)/((r1).xxxx);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).yyzw)*((v5).xxyz);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r0).yyzw)*((v9).wwww);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue36.x;
vec4 nativeValue37=sqrt((r1).xxxx);r1.x=nativeValue37.x;
vec4 nativeValue38=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue38.y;
vec4 nativeValue39=sourceSat(fma((r1).xxxx,(C_cb0[101]).xxxx,(C_cb0[101]).yyyy));r1.x=nativeValue39.x;
vec4 nativeValue40=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue40.y;
vec4 nativeValue41=sqrt((r1).yyyy);r2.z=nativeValue41.z;
vec4 nativeValue42=((v10).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue42.xy;
vec4 nativeValue43=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue43.y;
vec4 nativeValue44=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue50.yz;
vec4 nativeValue51=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue51.xy;
vec4 nativeValue52=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue57.zw;
vec4 nativeValue58=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue58.x;
vec4 nativeValue59=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue59.x;
vec4 nativeValue60=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue60.x;
vec4 nativeValue61=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue61.x;
vec4 nativeValue62=((v9).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.y=nativeValue62.y;
vec4 nativeValue63=sourceSat(((r1).xxxx)/((r1).yyyy));r1.x=nativeValue63.x;
vec4 nativeValue64=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue64.x;
vec4 nativeValue65=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue65.x;
vec4 nativeValue66=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue66.x;
vec4 nativeValue67=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue67.xyz;
vec4 nativeValue68=(r0).xxxx;o0.w=nativeValue68.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
