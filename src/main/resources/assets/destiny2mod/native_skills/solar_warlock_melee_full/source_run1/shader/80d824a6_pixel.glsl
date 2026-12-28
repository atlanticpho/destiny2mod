#version 430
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
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=fract((r0).zzzz);r0.x=nativeValue13.x;
vec4 nativeValue14=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=sourceMax((v5).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue16.w;
vec4 nativeValue17=log2((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue18.w;
vec4 nativeValue19=exp2((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t1_s3,((v0).xyxx).xy).yzwx;r0.w=nativeValue25.w;
vec4 nativeValue26=log2((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue27.w;
vec4 nativeValue28=exp2((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=sourceSat(fma((r0).wwww,(v5).wwww,(v5).zzzz));r1.x=nativeValue29.x;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f000000u,0x00000000u)));r1.yz=nativeValue30.yz;
vec4 nativeValue31=((r0).xyzx)*((r1).xxxx);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=sourceSat(((r1).xxxx)*((v0).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue35.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue36=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue36.x;
vec4 nativeValue37=sqrt((r1).xxxx);r1.x=nativeValue37.x;
vec4 nativeValue38=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue38.x;
vec4 nativeValue39=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue39.x;
vec4 nativeValue40=sqrt((r1).xxxx);r2.z=nativeValue40.z;
vec4 nativeValue41=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue41.xy;
vec4 nativeValue42=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue42.x;
vec4 nativeValue43=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue43.w;
vec4 nativeValue44=texture(C_t10_s1,((r2).xyxx).xy).xywz;r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.w=nativeValue45.w;
vec4 nativeValue46=fma((r1).xxxx,(r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue46.x;
vec4 nativeValue47=((r0).wwww)*((r1).xxxx);r0.w=nativeValue47.w;
vec4 nativeValue48=fma((r1).zzzz,(v5).yyyy,(v0).wwww);r1.x=nativeValue48.x;
vec4 nativeValue49=((r1).yyyy)*((v5).yyyy);r1.y=nativeValue49.y;
vec4 nativeValue50=(-((r1).xxxx))+((r2).xxyx);r1.xz=nativeValue50.xz;
vec4 nativeValue51=((r2).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.w=nativeValue51.w;
vec4 nativeValue52=fma((C_cb2[5]).xxxx,(r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue52.w;
vec4 nativeValue53=sourceSat(((r1).xzxx)/((r1).yyyy));r1.xy=nativeValue53.xy;
vec4 nativeValue54=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue54.xy;
vec4 nativeValue55=(-((r1).yyyy))+((r1).xxxx);r1.x=nativeValue55.x;
vec4 nativeValue56=fma((r1).wwww,(r1).xxxx,(r1).yyyy);r1.x=nativeValue56.x;
vec4 nativeValue57=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue57.xy;
vec4 nativeValue58=((r0).wwww)*((r1).yyyy);r1.y=nativeValue58.y;
vec4 nativeValue59=((r0).wwww)*((r1).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue60.x;
vec4 nativeValue61=(v1).wwww;r2.yz=nativeValue61.yz;
vec4 nativeValue62=((r0).xyzx)*((r2).xyzx);r0.xyz=nativeValue62.xyz;
vec4 nativeValue63=(v1).wwww;r2.x=nativeValue63.x;
vec4 nativeValue64=(C_cb13[1]).wwww;r2.yz=nativeValue64.yz;
vec4 nativeValue65=((r0).xyzx)*((r2).xyzx);r0.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).xyzx)*((C_cb13[1]).wxxw);r0.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).xxxx)*((C_cb13[1]).xxxx);r0.x=nativeValue67.x;
vec4 nativeValue68=((r0).yyzy)*((C_cb8[7]).yyzy);r0.yz=nativeValue68.yz;
vec4 nativeValue69=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r2.yz=nativeValue69.yz;
vec4 nativeValue70=((r0).xxxx)*((C_cb8[7]).xxxx);r2.x=nativeValue70.x;
vec4 nativeValue71=((r0).wwww)*((r2).xyzx);o0.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r1).yyyy)*((r2).xyzx);o1.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue73.w;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue74.w;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue76.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD6).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
