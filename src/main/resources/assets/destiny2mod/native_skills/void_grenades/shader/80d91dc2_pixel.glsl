#version 430
uniform vec4 C_cb0[107];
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
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot((uintBitsToFloat(uvec4(0x3e9901adu,0x3f744d33u,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=vec4(dot((uintBitsToFloat(uvec4(0xbf744d33u,0x3e9901adu,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue3.y;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=log2((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue7.x;
vec4 nativeValue8=exp2((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(((r0).xxxx)*((v5).wwww));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue10.y;
vec4 nativeValue11=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue12.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue13=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue14.x;
vec4 nativeValue15=sourceMax((v5).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue15.y;
vec4 nativeValue16=log2((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue17.y;
vec4 nativeValue18=exp2((r0).yyyy);r0.y=nativeValue18.y;
vec4 nativeValue19=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue20.y;
vec4 nativeValue21=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).xxxx)/((r0).yyyy);r0.x=nativeValue22.x;
vec4 nativeValue23=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).xxxx)*((v4).xyzx);r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).xyzx)*((v1).wwww);r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue26.x;
vec4 nativeValue27=inversesqrt((r0).xxxx);r0.x=nativeValue27.x;
vec4 nativeValue28=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue29.w;
vec4 nativeValue30=inversesqrt((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue32.x;
vec4 nativeValue33=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue33.x;
vec4 nativeValue34=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue34.x;
vec4 nativeValue35=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u)),uintBitsToFloat(uvec4(0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u)));r0.x=nativeValue36.x;
vec4 nativeValue37=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=(-((r0).xxxx))+((C_cb0[101]).xyzw);r0.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue43.x;
vec4 nativeValue44=sqrt((r1).xxxx);r1.x=nativeValue44.x;
vec4 nativeValue45=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue45.y;
vec4 nativeValue46=sourceSat(fma((r1).xxxx,(C_cb0[106]).xxxx,(C_cb0[106]).yyyy));r1.x=nativeValue46.x;
vec4 nativeValue47=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue47.y;
vec4 nativeValue48=sqrt((r1).yyyy);r2.z=nativeValue48.z;
vec4 nativeValue49=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue49.xy;
vec4 nativeValue50=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue50.y;
vec4 nativeValue51=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r0).xyzx,(r3).wwww,(r3).xyzx);r0.xyz=nativeValue54.xyz;
vec4 nativeValue55=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue57.yz;
vec4 nativeValue58=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue58.xy;
vec4 nativeValue59=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue64.zw;
vec4 nativeValue65=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue65.x;
vec4 nativeValue66=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue66.x;
vec4 nativeValue67=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue67.x;
vec4 nativeValue68=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue68.x;
vec4 nativeValue69=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u))));r1.x=nativeValue69.x;
vec4 nativeValue70=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue70.x;
vec4 nativeValue71=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue71.x;
vec4 nativeValue72=((r0).wwww)*((r1).xxxx);r0.w=nativeValue72.w;
vec4 nativeValue73=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue73.xyz;
vec4 nativeValue74=(r0).wwww;o0.w=nativeValue74.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD6).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
