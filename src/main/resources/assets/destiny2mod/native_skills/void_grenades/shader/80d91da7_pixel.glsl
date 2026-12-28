#version 430
uniform vec4 C_cb0[107];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot((uintBitsToFloat(uvec4(0x3e9901adu,0x3f744d33u,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue2.x;
vec4 nativeValue3=vec4(dot((uintBitsToFloat(uvec4(0xbf744d33u,0x3e9901adu,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.y=nativeValue4.y;
vec4 nativeValue5=texture(C_t2_s3,((r1).xyxx).xy).yzxw;r0.z=nativeValue5.z;
vec4 nativeValue6=log2((r0).zzzz);r0.z=nativeValue6.z;
vec4 nativeValue7=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue7.z;
vec4 nativeValue8=exp2((r0).zzzz);r0.z=nativeValue8.z;
vec4 nativeValue9=sourceSat(fma((r0).zzzz,(v6).yyyy,uintBitsToFloat(uvec4(0xbf024dd3u,0xbf024dd3u,0xbf024dd3u,0xbf024dd3u))));r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceSat(((r0).wwww)*((v0).zzzz));r2.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue12.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue13=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.w=nativeValue13.w;
vec4 nativeValue14=(abs((r0).yyyy))+(abs((r0).xxxx));r1.x=nativeValue14.x;
vec4 nativeValue15=((r0).wwww)/((r1).xxxx);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue17.xy;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue18.zw;
vec4 nativeValue19=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue20.xy;
vec4 nativeValue21=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue21.xy;
vec4 nativeValue22=fma((r0).wwww,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)*((r1).xxxx);r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue24.w;
vec4 nativeValue25=fract((r0).wwww);r0.x=nativeValue25.x;
vec4 nativeValue26=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue26.xy;
vec4 nativeValue27=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue27.x;
vec4 nativeValue28=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe2c0832u,0xbe2c0832u,0xbe2c0832u,0xbe2c0832u)),uintBitsToFloat(uvec4(0x3e93f7cfu,0x3e93f7cfu,0x3e93f7cfu,0x3e93f7cfu)));r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbd3851eau,0xbd3851eau,0xbd3851eau,0xbd3851eau)),(v0).wwww);r0.z=nativeValue29.z;
vec4 nativeValue30=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3e1374bcu,0x3e1374bcu,0x3e1374bcu,0x3e1374bcu)));r0.z=nativeValue30.z;
vec4 nativeValue31=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue31.zw;
vec4 nativeValue32=((v7).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue32.xy;
vec4 nativeValue33=((r3).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue33.xy;
vec4 nativeValue34=intBitsToFloat(sourceFtoi((r4).xyxx));r1.xy=nativeValue34.xy;
vec4 nativeValue35=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue35.x;
vec4 nativeValue36=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue36.x;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue37.x;
vec4 nativeValue38=(-((r0).zzzz))+((r1).xxxx);r0.z=nativeValue38.z;
vec4 nativeValue39=sourceSat(((r0).zzzz)/((r0).wwww));r0.z=nativeValue39.z;
vec4 nativeValue40=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).zzzz)+((v5).zzzz);r0.y=nativeValue41.y;
vec4 nativeValue42=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue42.z;
vec4 nativeValue43=texture(C_t1_s4,((r0).xyxx).xy).xywz;r0.xyw=nativeValue43.xyw;
vec4 nativeValue44=sourceMax((v5).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue44.x;
vec4 nativeValue45=log2((r1).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue46.x;
vec4 nativeValue47=exp2((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=((r0).xyxw)+(-((r1).xxxx));r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue50.x;
vec4 nativeValue51=((r0).xyxw)/((r1).xxxx);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r0).xyxw)*((v4).xyxz);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=((r0).xywx)*((v6).zzzz);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue55.x;
vec4 nativeValue56=inversesqrt((r0).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((v1).xyxz);r0.xyw=nativeValue57.xyw;
vec4 nativeValue58=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue58.x;
vec4 nativeValue59=inversesqrt((r1).xxxx);r1.x=nativeValue59.x;
vec4 nativeValue60=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((r1).xyzx).xyz,((r0).xywx).xyz));r0.x=nativeValue61.x;
vec4 nativeValue62=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue62.x;
vec4 nativeValue63=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue63.x;
vec4 nativeValue64=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue64.x;
vec4 nativeValue65=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u)),uintBitsToFloat(uvec4(0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u)));r0.x=nativeValue65.x;
vec4 nativeValue66=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue66.x;
vec4 nativeValue67=(-((r0).xxxx))+((C_cb0[101]).xyzw);r1.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r1).xyxz)*((C_cb13[1]).wwww);r0.xyw=nativeValue69.xyw;
vec4 nativeValue70=((r0).zzzz)*((r1).wwww);r0.z=nativeValue70.z;
vec4 nativeValue71=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue71.xyw;
vec4 nativeValue72=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue72.xyw;
vec4 nativeValue73=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue73.x;
vec4 nativeValue74=sqrt((r1).xxxx);r1.x=nativeValue74.x;
vec4 nativeValue75=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue75.y;
vec4 nativeValue76=sourceSat(fma((r1).xxxx,(C_cb0[106]).xxxx,(C_cb0[106]).yyyy));r1.x=nativeValue76.x;
vec4 nativeValue77=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue77.y;
vec4 nativeValue78=sqrt((r1).yyyy);r3.z=nativeValue78.z;
vec4 nativeValue79=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue79.y;
vec4 nativeValue80=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=fma((r0).xyxw,(r2).wwww,(r2).xyxz);r0.xyw=nativeValue83.xyw;
vec4 nativeValue84=texture(C_t11_s1,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=texture(C_t13_s1,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r1).xyxz,(C_cb13[1]).xxxx,(r0).xyxw);r0.xyw=nativeValue90.xyw;
vec4 nativeValue91=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue91.xyz;
vec4 nativeValue92=(r0).zzzz;o0.w=nativeValue92.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyz=(Native_TEXCOORD6).xyz;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
