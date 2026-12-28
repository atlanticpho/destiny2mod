#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*((v6).yyyy);r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xyxx,(r0).zzzz,(v0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=(v6).xxxx;r1.y=nativeValue5.y;
vec4 nativeValue6=(v5).wwww;r1.x=nativeValue6.x;
vec4 nativeValue7=((r0).yyyx)+((r1).xxxy);r0.zw=nativeValue7.zw;
vec4 nativeValue8=roundEven((r0).zwzz);r1.xy=nativeValue8.xy;
vec4 nativeValue9=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue9.zw;
vec4 nativeValue10=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue10.xy;
vec4 nativeValue11=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue11.zw;
vec4 nativeValue12=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue12.xy;
vec4 nativeValue13=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue13.zw;
vec4 nativeValue14=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue16.x;
vec4 nativeValue17=log2((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue18.x;
vec4 nativeValue19=exp2((r0).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=sourceMax((v6).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue20.y;
vec4 nativeValue21=log2((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue22.y;
vec4 nativeValue23=exp2((r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue24.x;
vec4 nativeValue25=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).xxxx)/((r0).yyyy);r0.x=nativeValue27.x;
vec4 nativeValue28=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue28.x;
vec4 nativeValue29=texture(C_t1_s2,((v0).xyxx).xy).yxzw;r0.y=nativeValue29.y;
vec4 nativeValue30=log2((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue31.y;
vec4 nativeValue32=exp2((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(fma((r0).yyyy,(v7).yyyy,(v7).xxxx));r0.z=nativeValue33.z;
vec4 nativeValue34=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x00000000u,0x3f800000u)));r0.yw=nativeValue34.yw;
vec4 nativeValue35=((r0).zzzz)*((r0).xxxx);r1.x=nativeValue35.x;
vec4 nativeValue36=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue36.z;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue37.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue38=((r0).yyyy)*((v6).wwww);r0.y=nativeValue38.y;
vec4 nativeValue39=fma((r0).wwww,(v6).wwww,(v0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue40.zw;
vec4 nativeValue41=((v8).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue41.xy;
vec4 nativeValue42=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue42.xy;
vec4 nativeValue43=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue43.xy;
vec4 nativeValue44=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue44.x;
vec4 nativeValue45=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=(-((r0).wwww))+((r1).xxxx);r0.w=nativeValue47.w;
vec4 nativeValue48=sourceSat(((r0).wwww)/((r0).yyyy));r0.y=nativeValue48.y;
vec4 nativeValue49=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue49.y;
vec4 nativeValue50=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue50.y;
vec4 nativeValue51=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue51.w;
vec4 nativeValue52=sqrt((r0).wwww);r0.w=nativeValue52.w;
vec4 nativeValue53=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue53.w;
vec4 nativeValue54=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue54.w;
vec4 nativeValue55=sqrt((r0).wwww);r2.z=nativeValue55.z;
vec4 nativeValue56=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue56.w;
vec4 nativeValue57=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r1.x=nativeValue57.x;
vec4 nativeValue58=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue58.x;
vec4 nativeValue59=fma((r0).wwww,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).wwww)*((r0).zzzz);r0.z=nativeValue60.z;
vec4 nativeValue61=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue61.y;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.y=nativeValue62.y;
vec4 nativeValue63=(v7).zzzz;r1.xw=nativeValue63.xw;
vec4 nativeValue64=((r0).xxxx)*((r1).xxyx);r0.xz=nativeValue64.xz;
vec4 nativeValue65=(C_cb13[1]).wwww;r1.z=nativeValue65.z;
vec4 nativeValue66=((r1).zzwz)*((r0).xxzx);r0.xz=nativeValue66.xz;
vec4 nativeValue67=((r0).xxzx)*((C_cb13[1]).xxwx);r0.xz=nativeValue67.xz;
vec4 nativeValue68=((r0).xxxx)*((C_cb8[7]).xxxy);r0.xw=nativeValue68.xw;
vec4 nativeValue69=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue69.z;
vec4 nativeValue70=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue70.z;
vec4 nativeValue71=((r0).xwxx)*(uintBitsToFloat(uvec4(0x3e0a78f2u,0x3ed07e9eu,0x00000000u,0x00000000u)));r1.xy=nativeValue71.xy;
vec4 nativeValue72=((r0).yyyy)*((r1).xyzx);o0.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue73.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyz=(Native_TEXCOORD7).xyz;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
