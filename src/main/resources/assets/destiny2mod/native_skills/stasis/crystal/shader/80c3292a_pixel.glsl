#version 430
uniform vec4 C_cb0[116];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s4;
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
vec4 nativeValue0=texture(C_t0_s1,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=sourceSat(fma((r0).xxxx,(v7).xxxx,(v7).yyyy));r0.x=nativeValue1.x;
vec4 nativeValue2=texture(C_t1_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue2.y;
vec4 nativeValue3=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=log2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[115]).xxxx);r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(((r0).xxxx)*((v8).wwww));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue9.y;
vec4 nativeValue10=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue10.w;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue11.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue12=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue12.x;
vec4 nativeValue13=inversesqrt((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue14.xyz;
vec4 nativeValue15=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue15.w;
vec4 nativeValue16=inversesqrt((r0).wwww);r0.w=nativeValue16.w;
vec4 nativeValue17=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue18.x;
vec4 nativeValue19=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue19.x;
vec4 nativeValue20=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue20.x;
vec4 nativeValue21=log2((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)*((C_cb0[110]).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=exp2((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue24.y;
vec4 nativeValue25=fma((C_cb0[111]).xxxx,(r0).yyyy,(r0).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue26.x;
vec4 nativeValue27=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xbff266bau,0xbff266bau,0xbff266bau,0xbff266bau)),uintBitsToFloat(uvec4(0x3ff266bau,0x3ff266bau,0x3ff266bau,0x3ff266bau))));r0.x=nativeValue27.x;
vec4 nativeValue28=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf51f05fu,0xbf51f05fu,0xbf51f05fu,0xbf800000u)),(C_cb0[107]).xyzw);r0.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r2.xy=nativeValue29.xy;
vec4 nativeValue30=texture(C_t4_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue30.xy;
vec4 nativeValue31=fma((r2).xyxx,(v7).wwww,(v0).xyxx);r2.xy=nativeValue31.xy;
vec4 nativeValue32=fma((v7).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r2).xyxx);r2.xy=nativeValue32.xy;
vec4 nativeValue33=fma((r2).xyxx,(v3).xyxx,(v3).zwzz);r2.xy=nativeValue33.xy;
vec4 nativeValue34=texture(C_t2_s1,((r2).xyxx).xy).xyzw;r2.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue35.zw;
vec4 nativeValue36=((v9).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue36.xy;
vec4 nativeValue37=((r4).xxxy)*((C_cb12[12]).xxxy);r2.zw=nativeValue37.zw;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r2).zwzz));r3.xy=nativeValue38.xy;
vec4 nativeValue39=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzxw;r2.z=nativeValue39.z;
vec4 nativeValue40=fma((r2).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r2.z=nativeValue40.z;
vec4 nativeValue41=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).zzzz);r2.z=nativeValue41.z;
vec4 nativeValue42=((r2).zzzz)+(-((v0).wwww));r2.z=nativeValue42.z;
vec4 nativeValue43=sourceSat(((r2).zzzz)*(uintBitsToFloat(uvec4(0x404ccccdu,0x404ccccdu,0x404ccccdu,0x404ccccdu))));r2.z=nativeValue43.z;
vec4 nativeValue44=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue44.z;
vec4 nativeValue45=((r2).zzzz)+((v8).xxxx);r2.y=nativeValue45.y;
vec4 nativeValue46=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue46.z;
vec4 nativeValue47=texture(C_t3_s4,((r2).xyxx).xy).xywz;r2.xyw=nativeValue47.xyw;
vec4 nativeValue48=sourceMax((v8).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r3.x=nativeValue48.x;
vec4 nativeValue49=log2((r3).xxxx);r3.x=nativeValue49.x;
vec4 nativeValue50=((r3).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r3.x=nativeValue50.x;
vec4 nativeValue51=exp2((r3).xxxx);r3.x=nativeValue51.x;
vec4 nativeValue52=((r2).xyxw)+(-((r3).xxxx));r2.xyw=nativeValue52.xyw;
vec4 nativeValue53=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue53.x;
vec4 nativeValue54=sourceMax((r3).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.x=nativeValue54.x;
vec4 nativeValue55=((r2).xyxw)/((r3).xxxx);r2.xyw=nativeValue55.xyw;
vec4 nativeValue56=sourceMax((r2).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyw=nativeValue56.xyw;
vec4 nativeValue57=((r2).xyxw)*((v5).xyxz);r2.xyw=nativeValue57.xyw;
vec4 nativeValue58=((r2).xywx)*((v1).wwww);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r2).zzzz)*((r0).wwww);r0.w=nativeValue61.w;
vec4 nativeValue62=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue64.x;
vec4 nativeValue65=sqrt((r1).xxxx);r1.x=nativeValue65.x;
vec4 nativeValue66=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue66.y;
vec4 nativeValue67=sourceSat(fma((r1).xxxx,(C_cb0[113]).xxxx,(C_cb0[113]).yyyy));r1.x=nativeValue67.x;
vec4 nativeValue68=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue68.y;
vec4 nativeValue69=sqrt((r1).yyyy);r4.z=nativeValue69.z;
vec4 nativeValue70=textureLod(C_t21_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue70.y;
vec4 nativeValue71=textureLod(C_t20_s3,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r0).xyzx,(r2).wwww,(r2).xyzx);r0.xyz=nativeValue74.xyz;
vec4 nativeValue75=texture(C_t11_s2,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=texture(C_t13_s2,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue82.xyz;
vec4 nativeValue83=(r0).wwww;o0.w=nativeValue83.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD9).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
