#version 430
uniform vec4 C_cb0[121];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue2.w;
vec4 nativeValue3=sqrt((r0).zzzz);r0.z=nativeValue3.z;
vec4 nativeValue4=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0xc1200001u,0xc1200001u,0xc1200001u,0xc1200001u)),uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u))));r0.z=nativeValue4.z;
vec4 nativeValue5=((r0).wwww)*((C_cb0[100]).xxxx);r0.w=nativeValue5.w;
vec4 nativeValue6=fma((r0).xyxx,(r0).wwww,(v0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=fma((r0).yxyy,(C_cb0[9]).yxyy,(C_cb0[9]).wzww);r1.xy=nativeValue7.xy;
vec4 nativeValue8=roundEven((r1).xxxy);r1.zw=nativeValue8.zw;
vec4 nativeValue9=(-((r1).zwzz))+((r1).xyxx);r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r1.zw=nativeValue10.zw;
vec4 nativeValue11=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue11.xy;
vec4 nativeValue12=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r1.zw=nativeValue12.zw;
vec4 nativeValue13=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r1).xyxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(fma((r0).xxxx,(v3).xxxx,(v3).yyyy));r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(((r0).xxxx)*((v4).xxxx));r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue21.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue22=((v4).yyyy)*((C_cb13[1]).wwww);r0.z=nativeValue22.z;
vec4 nativeValue23=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)*((C_cb8[7]).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue25.z;
vec4 nativeValue26=sqrt((r0).zzzz);r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma((r0).zzzz,(C_cb0[120]).xxxx,(C_cb0[120]).yyyy));r0.z=nativeValue28.z;
vec4 nativeValue29=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue29.w;
vec4 nativeValue30=sqrt((r0).wwww);r2.z=nativeValue30.z;
vec4 nativeValue31=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue31.xy;
vec4 nativeValue32=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue32.w;
vec4 nativeValue33=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=fma((r0).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r1).xyzx)*((r3).wwww);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3e4489d2u,0x3df551d7u,0x3ed1da38u,0x00000000u)),(r3).xyzx);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r2).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue40.xy;
vec4 nativeValue41=intBitsToFloat(sourceFtoi((r2).xyxx));r2.xy=nativeValue41.xy;
vec4 nativeValue42=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r3).xyzx)*((C_cb8[5]).xyzx);r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r3).wwww,(C_cb8[6]).xyzx,(r3).xyzx);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r3).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue47.zw;
vec4 nativeValue48=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r0.z=nativeValue48.z;
vec4 nativeValue49=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue49.z;
vec4 nativeValue50=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue50.z;
vec4 nativeValue51=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbe072b02u,0xbe072b02u,0xbe072b02u,0xbe072b02u)),(v0).wwww);r0.w=nativeValue51.w;
vec4 nativeValue52=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbe343958u,0xbe343958u,0xbe343958u,0xbe343958u)),uintBitsToFloat(uvec4(0x3ea978d5u,0x3ea978d5u,0x3ea978d5u,0x3ea978d5u)));r0.x=nativeValue52.x;
vec4 nativeValue53=((r0).wwww)+(uintBitsToFloat(uvec4(0x3e072b02u,0x3e072b02u,0x3e072b02u,0x3e072b02u)));r0.w=nativeValue53.w;
vec4 nativeValue54=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue55.x;
vec4 nativeValue56=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue56.x;
vec4 nativeValue57=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue57.x;
vec4 nativeValue58=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue58.x;
vec4 nativeValue59=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue59.xyz;
vec4 nativeValue60=(r0).xxxx;o0.w=nativeValue60.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xy=(Native_TEXCOORD4).xy;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
