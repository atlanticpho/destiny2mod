#version 430
uniform vec4 C_cb0[132];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[131]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xyxx)+(uintBitsToFloat(uvec4(0x3cb43958u,0x00000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=sourceSat((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=log2((r0).xxxx);r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x3f800000u,0x00000000u)));r0.xz=nativeValue8.xz;
vec4 nativeValue9=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[128]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).yyyy)*((r0).wwww);r0.y=nativeValue10.y;
vec4 nativeValue11=exp2((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(fma((r0).yyyy,(v7).yyyy,uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue13.w;
vec4 nativeValue14=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue15.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue16=((v0).xyxx)+(uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0xbf800000u,0x00000000u)));r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*((r0).wwww);r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).wwww)*((C_cb0[97]).xxxx);r0.w=nativeValue19.w;
vec4 nativeValue20=fma((r1).xxxx,(r0).wwww,(v0).xxxx);r0.w=nativeValue20.w;
vec4 nativeValue21=(-(abs((r1).zzzz)))+(uintBitsToFloat(uvec4(0x3f600000u,0x3f600000u,0x3f600000u,0x3f600000u)));r1.x=nativeValue21.x;
vec4 nativeValue22=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue22.x;
vec4 nativeValue23=((r0).wwww)*((v5).xxxx);r0.w=nativeValue23.w;
vec4 nativeValue24=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),(v5).zzzz);r0.w=nativeValue24.w;
vec4 nativeValue25=fract((r0).wwww);r0.w=nativeValue25.w;
vec4 nativeValue26=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.w=nativeValue26.w;
vec4 nativeValue27=fma(abs((r0).wwww),uintBitsToFloat(uvec4(0xbfa00000u,0xbfa00000u,0xbfa00000u,0xbfa00000u)),uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r0.w=nativeValue27.w;
vec4 nativeValue28=((r1).xxxx)*((r1).xxxx);r1.y=nativeValue28.y;
vec4 nativeValue29=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f7de269u,0x00000000u,0x3f7f5deeu,0x3f7f35d2u)),(C_cb0[107]).xxyz);r1.xzw=nativeValue29.xzw;
vec4 nativeValue30=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r2.xy=nativeValue30.xy;
vec4 nativeValue31=texture(C_t0_s1,((r2).xyxx).xy).xyzw;r2.x=nativeValue31.x;
vec4 nativeValue32=((r1).yyyy)*((r2).xxxx);r1.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(fma((r0).wwww,(r0).wwww,(r1).yyyy));r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).wwww,uintBitsToFloat(uvec4(0x3dfc2a88u,0x3ce9ab2au,0x3d1dc400u,0x00000000u)),(C_cb0[105]).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r2).xyzx,(r1).xzwx,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue41.w;
vec4 nativeValue42=sqrt((r0).wwww);r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue43.w;
vec4 nativeValue44=sourceSat(fma((r0).wwww,(C_cb0[126]).xxxx,(C_cb0[126]).yyyy));r0.w=nativeValue44.w;
vec4 nativeValue45=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue45.w;
vec4 nativeValue46=sqrt((r1).wwww);r2.z=nativeValue46.z;
vec4 nativeValue47=((v9).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue47.xy;
vec4 nativeValue48=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r1.w=nativeValue48.w;
vec4 nativeValue49=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((r1).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r1).xyzx)*((r3).wwww);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r1).xyzx,uintBitsToFloat(uvec4(0x41c80000u,0x41c80000u,0x41c80000u,0x00000000u)),(r3).xyzx);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue55.xyzw;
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
vec4 nativeValue67=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(v0).wwww);r0.z=nativeValue67.z;
vec4 nativeValue68=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue68.x;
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
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v7.xy=(Native_TEXCOORD7).xy;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
