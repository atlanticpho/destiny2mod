#version 430
uniform vec4 C_cb0[113];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=texture(C_t1_s3,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(fma((r0).xxxx,(v5).yyyy,(v5).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x3f800000u,0x00000000u)));r0.xz=nativeValue5.xz;
vec4 nativeValue6=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue6.w;
vec4 nativeValue7=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue8.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue9=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue9.xy;
vec4 nativeValue10=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).wwww)*((r0).wwww);r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).wwww)*(uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)));r0.w=nativeValue12.w;
vec4 nativeValue13=fma((r1).xyxx,(r0).wwww,(v0).xyxx);r1.xy=nativeValue13.xy;
vec4 nativeValue14=(v4).xxxx;r2.y=nativeValue14.y;
vec4 nativeValue15=(v3).wwww;r2.x=nativeValue15.x;
vec4 nativeValue16=((r1).yyyx)+((r2).xxxy);r1.zw=nativeValue16.zw;
vec4 nativeValue17=roundEven((r1).zwzz);r2.xy=nativeValue17.xy;
vec4 nativeValue18=((r1).zzzw)+(-((r2).xxxy));r1.zw=nativeValue18.zw;
vec4 nativeValue19=fma(abs((r1).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue19.xy;
vec4 nativeValue20=((r1).zzzw)*((r2).xxxy);r1.zw=nativeValue20.zw;
vec4 nativeValue21=fma(abs((r1).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r2.xy=nativeValue21.xy;
vec4 nativeValue22=((r1).zzzw)*((r2).xxxy);r1.zw=nativeValue22.zw;
vec4 nativeValue23=fma((r1).zwzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r1).xyxx);r1.xy=nativeValue23.xy;
vec4 nativeValue24=texture(C_t0_s3,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=sourceMax((v4).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue25.w;
vec4 nativeValue26=log2((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue27.w;
vec4 nativeValue28=exp2((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=(-((r0).wwww))+((r1).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=log2((v4).zzzz);r1.w=nativeValue30.w;
vec4 nativeValue31=((r1).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.w=nativeValue31.w;
vec4 nativeValue32=exp2((r1).wwww);r1.w=nativeValue32.w;
vec4 nativeValue33=(-((r0).wwww))+((r1).wwww);r0.w=nativeValue33.w;
vec4 nativeValue34=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r1).xyzx)/((r0).wwww);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r1).xyzx)*((v3).xyzx);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r1).xyzx)*((v5).zzzz);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue42.w;
vec4 nativeValue43=sqrt((r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue44.w;
vec4 nativeValue45=sourceSat(fma((r0).wwww,(C_cb0[112]).xxxx,(C_cb0[112]).yyyy));r0.w=nativeValue45.w;
vec4 nativeValue46=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue46.w;
vec4 nativeValue47=sqrt((r1).wwww);r2.z=nativeValue47.z;
vec4 nativeValue48=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue48.xy;
vec4 nativeValue49=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r1.w=nativeValue49.w;
vec4 nativeValue50=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((r1).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((r1).xyzx,(r3).wwww,(r3).xyzx);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r2).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue56.xy;
vec4 nativeValue57=intBitsToFloat(sourceFtoi((r2).xyxx));r2.xy=nativeValue57.xy;
vec4 nativeValue58=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r0).wwww,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r3).xyzx)*((C_cb8[5]).xyzx);r3.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r3).wwww,(C_cb8[6]).xyzx,(r3).xyzx);r3.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r3).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue63.zw;
vec4 nativeValue64=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue64.w;
vec4 nativeValue65=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue66.w;
vec4 nativeValue67=fma((r0).zzzz,(v4).wwww,(v0).wwww);r0.z=nativeValue67.z;
vec4 nativeValue68=((r0).xxxx)*((v4).wwww);r0.x=nativeValue68.x;
vec4 nativeValue69=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue69.z;
vec4 nativeValue70=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue70.x;
vec4 nativeValue71=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue71.x;
vec4 nativeValue72=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue72.x;
vec4 nativeValue73=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue73.x;
vec4 nativeValue74=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue74.xyz;
vec4 nativeValue75=(r0).xxxx;o0.w=nativeValue75.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
