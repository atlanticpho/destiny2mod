#version 430
uniform vec4 C_cb0[119];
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
vec4 nativeValue0=texture(C_t2_s3,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(((r0).xxxx)*((v6).yyyy));r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue6.w;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue7.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue8=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue8.x;
vec4 nativeValue9=inversesqrt((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue10.xyz;
vec4 nativeValue11=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue11.w;
vec4 nativeValue12=inversesqrt((r0).wwww);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue13.xyz;
vec4 nativeValue14=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue14.x;
vec4 nativeValue15=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue15.x;
vec4 nativeValue16=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue16.x;
vec4 nativeValue17=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc086fe1cu,0xc086fe1cu,0xc086fe1cu,0xc086fe1cu)),uintBitsToFloat(uvec4(0x406fb160u,0x406fb160u,0x406fb160u,0x406fb160u))));r0.x=nativeValue18.x;
vec4 nativeValue19=(-((r0).xxxx))+((C_cb0[113]).xyzw);r0.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r2.xy=nativeValue20.xy;
vec4 nativeValue21=texture(C_t0_s3,((r2).xyxx).xy).xyzw;r2.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue22.zw;
vec4 nativeValue23=((v7).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue23.xy;
vec4 nativeValue24=((r4).xxxy)*((C_cb12[12]).xxxy);r2.zw=nativeValue24.zw;
vec4 nativeValue25=intBitsToFloat(sourceFtoi((r2).zwzz));r3.xy=nativeValue25.xy;
vec4 nativeValue26=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzxw;r2.z=nativeValue26.z;
vec4 nativeValue27=fma((r2).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r2.z=nativeValue27.z;
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).zzzz);r2.z=nativeValue28.z;
vec4 nativeValue29=((r2).zzzz)+(-((v0).wwww));r2.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(((r2).zzzz)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u))));r2.z=nativeValue30.z;
vec4 nativeValue31=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue31.z;
vec4 nativeValue32=((r2).zzzz)+((v5).wwww);r2.y=nativeValue32.y;
vec4 nativeValue33=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue33.z;
vec4 nativeValue34=texture(C_t1_s4,((r2).xyxx).xy).xywz;r2.xyw=nativeValue34.xyw;
vec4 nativeValue35=((r2).xyxw)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0x00000000u,0xb486db1bu)));r2.xyw=nativeValue35.xyw;
vec4 nativeValue36=((r2).xyxw)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x00000000u,0x3f800002u)));r2.xyw=nativeValue36.xyw;
vec4 nativeValue37=sourceMax((r2).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyw=nativeValue37.xyw;
vec4 nativeValue38=((r2).xyxw)*((v4).xyxz);r2.xyw=nativeValue38.xyw;
vec4 nativeValue39=((r2).xywx)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x00000000u)));r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r2).zzzz)*((r0).wwww);r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue45.x;
vec4 nativeValue46=sqrt((r1).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue47.y;
vec4 nativeValue48=sourceSat(fma((r1).xxxx,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r1.x=nativeValue48.x;
vec4 nativeValue49=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue49.y;
vec4 nativeValue50=sqrt((r1).yyyy);r4.z=nativeValue50.z;
vec4 nativeValue51=textureLod(C_t21_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue51.y;
vec4 nativeValue52=textureLod(C_t20_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r0).xyzx,(r2).wwww,(r2).xyzx);r0.xyz=nativeValue55.xyz;
vec4 nativeValue56=texture(C_t11_s1,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=texture(C_t13_s1,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue63.xyz;
vec4 nativeValue64=(r0).wwww;o0.w=nativeValue64.w;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xy=(Native_TEXCOORD6).xy;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
