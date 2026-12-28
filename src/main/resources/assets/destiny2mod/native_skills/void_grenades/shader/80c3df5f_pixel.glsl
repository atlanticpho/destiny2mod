#version 430
uniform vec4 C_cb0[126];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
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
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*((C_cb0[125]).xxxx);r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xyxx,(r0).zzzz,(v0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).yyyx,(C_cb0[10]).yyyx,(C_cb0[10]).wwwz);r0.zw=nativeValue5.zw;
vec4 nativeValue6=roundEven((r0).zwzz);r1.xy=nativeValue6.xy;
vec4 nativeValue7=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue9.zw;
vec4 nativeValue10=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue10.xy;
vec4 nativeValue11=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue11.zw;
vec4 nativeValue12=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0xbc23d70au))));r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u))));r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.x=nativeValue18.x;
vec4 nativeValue19=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue19.x;
vec4 nativeValue20=((r0).xxxx)*((v3).xxyz);r0.xzw=nativeValue20.xzw;
vec4 nativeValue21=((r0).xxzw)*((v4).yyyy);r0.xzw=nativeValue21.xzw;
vec4 nativeValue22=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue22.xzw;
vec4 nativeValue23=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue23.xzw;
vec4 nativeValue24=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue24.xzw;
vec4 nativeValue25=texture(C_t0_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0x4016147bu,0x4016147bu,0x4016147bu,0x4016147bu)),uintBitsToFloat(uvec4(0xbf5aa4a9u,0xbf5aa4a9u,0xbf5aa4a9u,0xbf5aa4a9u))));r1.x=nativeValue26.x;
vec4 nativeValue27=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue27.y;
vec4 nativeValue28=sourceSat(((r0).yyyy)*((v4).xxxx));r1.x=nativeValue28.x;
vec4 nativeValue29=((r1).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.y=nativeValue29.y;
vec4 nativeValue30=sourceSat(((r1).xxxx)*((v0).zzzz));r1.x=nativeValue30.x;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.y=nativeValue31.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue32=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue32.y;
vec4 nativeValue33=sqrt((r1).yyyy);r1.y=nativeValue33.y;
vec4 nativeValue34=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.z=nativeValue34.z;
vec4 nativeValue35=sourceSat(fma((r1).yyyy,(C_cb0[122]).xxxx,(C_cb0[122]).yyyy));r1.y=nativeValue35.y;
vec4 nativeValue36=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue36.z;
vec4 nativeValue37=sqrt((r1).zzzz);r2.z=nativeValue37.z;
vec4 nativeValue38=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue38.xy;
vec4 nativeValue39=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue39.z;
vec4 nativeValue40=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma((r1).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r0).xxzw,(r3).wwww,(r3).xxyz);r0.xzw=nativeValue43.xzw;
vec4 nativeValue44=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=((r2).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue46.zw;
vec4 nativeValue47=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue47.xy;
vec4 nativeValue48=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((r1).yyyy,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r3).xxyz)*((C_cb8[5]).xxyz);r1.yzw=nativeValue50.yzw;
vec4 nativeValue51=fma((r3).wwww,(C_cb8[6]).xxyz,(r1).yyzw);r1.yzw=nativeValue51.yzw;
vec4 nativeValue52=fma((r1).yyzw,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue52.xzw;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue53.zw;
vec4 nativeValue54=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue54.y;
vec4 nativeValue55=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue55.y;
vec4 nativeValue56=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fe60418u,0x3fe60418u,0x3fe60418u,0x3fe60418u)),(v0).wwww);r1.z=nativeValue57.z;
vec4 nativeValue58=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fc43959u,0x3fc43959u,0x3fc43959u,0x3fc43959u)),uintBitsToFloat(uvec4(0x3fb33333u,0x3fb33333u,0x3fb33333u,0x3fb33333u)));r0.y=nativeValue58.y;
vec4 nativeValue59=((r1).zzzz)+(uintBitsToFloat(uvec4(0x3e656042u,0x3e656042u,0x3e656042u,0x3e656042u)));r1.z=nativeValue59.z;
vec4 nativeValue60=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(((r1).yyyy)/((r0).yyyy));r0.y=nativeValue61.y;
vec4 nativeValue62=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue62.y;
vec4 nativeValue63=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue65.xyz;
vec4 nativeValue66=(r0).yyyy;o0.w=nativeValue66.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xy=(Native_TEXCOORD4).xy;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
