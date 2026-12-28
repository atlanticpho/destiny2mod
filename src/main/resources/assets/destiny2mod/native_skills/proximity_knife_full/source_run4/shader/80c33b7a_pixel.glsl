#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s3;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t10_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2;
vec4 nativeValue0=((v0).xyxx)*(uintBitsToFloat(uvec4(0x40800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=sourceMax((v4).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue2.w;
vec4 nativeValue3=log2((r0).wwww);r0.w=nativeValue3.w;
vec4 nativeValue4=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue4.w;
vec4 nativeValue5=exp2((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue6.xyz;
vec4 nativeValue7=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue7.w;
vec4 nativeValue8=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue9.xyz;
vec4 nativeValue10=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue10.xyz;
vec4 nativeValue11=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r1.xy=nativeValue11.xy;
vec4 nativeValue12=texture(C_t1_s3,((r1).xyxx).xy).yzwx;r0.w=nativeValue12.w;
vec4 nativeValue13=log2((r0).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue14.w;
vec4 nativeValue15=exp2((r0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=sourceSat(((r0).wwww)*((v5).xxxx));r0.w=nativeValue16.w;
vec4 nativeValue17=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=sourceSat(((r0).wwww)*((v0).zzzz));r2.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r0).wwww)));r0.w=nativeValue21.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue22.x;
vec4 nativeValue23=(v5).yyyy;r1.yz=nativeValue23.yz;
vec4 nativeValue24=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=(v5).yyyy;r1.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u));r1.yz=nativeValue26.yz;
vec4 nativeValue27=((r0).xyzx)*((r1).xyzx);r2.xyz=nativeValue27.xyz;
vec4 nativeValue28=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue28.x;
vec4 nativeValue29=inversesqrt((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue31.w;
vec4 nativeValue32=inversesqrt((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue34.x;
vec4 nativeValue35=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc080d9b6u,0xc080d9b6u,0xc080d9b6u,0xc080d9b6u)),uintBitsToFloat(uvec4(0x404ac8e7u,0x404ac8e7u,0x404ac8e7u,0x404ac8e7u))));r0.x=nativeValue38.x;
vec4 nativeValue39=(-((r0).xxxx))+((C_cb0[97]).xyzw);r0.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r0).xyzw)*((r2).xyzw);r0.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue44.x;
vec4 nativeValue45=sqrt((r1).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue46.x;
vec4 nativeValue47=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue47.x;
vec4 nativeValue48=sqrt((r1).xxxx);r1.z=nativeValue48.z;
vec4 nativeValue49=((v6).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue49.xy;
vec4 nativeValue50=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue50.z;
vec4 nativeValue51=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue51.w;
vec4 nativeValue52=texture(C_t10_s1,((r1).xyxx).xy).ywxz;r1.xy=nativeValue52.xy;
vec4 nativeValue53=((r1).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0x00000000u,0xbf800000u)));r1.yw=nativeValue53.yw;
vec4 nativeValue54=fma((r1).zzzz,(r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue54.z;
vec4 nativeValue55=((r0).wwww)*((r1).zzzz);r0.w=nativeValue55.w;
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan((v0).wwww,(r1).xxxx))*0xffffffffu);r1.x=nativeValue56.x;
vec4 nativeValue57=fma((C_cb2[5]).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r1.z=nativeValue58.z;
vec4 nativeValue59=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r1.x=nativeValue59.x;
vec4 nativeValue60=fma((r1).yyyy,(r1).zzzz,(r1).xxxx);r1.y=nativeValue60.y;
vec4 nativeValue61=((r0).wwww)*((r1).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=((r0).wwww)*((r1).yyyy);r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).xyzx)*((r1).xxxx);o1.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue65.w;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue68.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xy=(Native_TEXCOORD5).xy;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
