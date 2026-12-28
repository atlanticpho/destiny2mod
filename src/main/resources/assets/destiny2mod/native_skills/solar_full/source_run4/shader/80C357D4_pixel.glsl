#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s3;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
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
vec4 r0,r1,r2;
vec4 nativeValue0=texture(C_t4_s1,((v0).xyxx).xy).xyzw;r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xyxx,(v5).xxxx,(v0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((v5).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue4.z;
vec4 nativeValue5=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue5.w;
vec4 nativeValue6=((r0).zzzz)/((r0).wwww);r0.z=nativeValue6.z;
vec4 nativeValue7=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue7.z;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue8.xy;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue9.zw;
vec4 nativeValue10=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue10.y;
vec4 nativeValue11=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue11.xy;
vec4 nativeValue12=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=fract((r0).zzzz);r0.x=nativeValue16.x;
vec4 nativeValue17=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue17.xy;
vec4 nativeValue18=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue19.zw;
vec4 nativeValue20=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue20.xy;
vec4 nativeValue21=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue21.zw;
vec4 nativeValue22=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue22.xy;
vec4 nativeValue23=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue24.z;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u))));r0.z=nativeValue27.z;
vec4 nativeValue28=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).zzzz)+((v5).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue30.z;
vec4 nativeValue31=texture(C_t3_s3,((r0).xyxx).xy).xywz;r0.xyw=nativeValue31.xyw;
vec4 nativeValue32=sourceMax((v5).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue32.x;
vec4 nativeValue33=log2((r1).xxxx);r1.x=nativeValue33.x;
vec4 nativeValue34=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue34.x;
vec4 nativeValue35=exp2((r1).xxxx);r1.x=nativeValue35.x;
vec4 nativeValue36=((r0).xyxw)+(-((r1).xxxx));r0.xyw=nativeValue36.xyw;
vec4 nativeValue37=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue37.x;
vec4 nativeValue38=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue38.x;
vec4 nativeValue39=((r0).xyxw)/((r1).xxxx);r0.xyw=nativeValue39.xyw;
vec4 nativeValue40=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue40.xyw;
vec4 nativeValue41=fma((v0).xyxx,uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0x00000000u,0x00000000u)));r1.xy=nativeValue41.xy;
vec4 nativeValue42=texture(C_t1_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue42.x;
vec4 nativeValue43=log2((r1).xxxx);r1.x=nativeValue43.x;
vec4 nativeValue44=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue44.x;
vec4 nativeValue45=exp2((r1).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=texture(C_t0_s1,((v0).xyxx).xy).yxzw;r1.y=nativeValue46.y;
vec4 nativeValue47=((r1).xxxx)*((r1).yyyy);r1.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(((r1).xxxx)*((v1).wwww));r1.x=nativeValue48.x;
vec4 nativeValue49=((r0).xxyw)*((r1).xxxx);r1.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r0).xyxw)*(uintBitsToFloat(uvec4(0x41a00000u,0x40b7f655u,0x00000000u,0x3fbdfce2u)));r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=sourceSat(((r1).xxxx)*((v0).zzzz));r1.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.yzw=nativeValue55.yzw;
vec4 nativeValue56=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue56.y;
vec4 nativeValue57=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue57.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue58=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue58.y;
vec4 nativeValue59=sqrt((r1).yyyy);r1.y=nativeValue59.y;
vec4 nativeValue60=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue60.y;
vec4 nativeValue61=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue61.y;
vec4 nativeValue62=sqrt((r1).yyyy);r2.z=nativeValue62.z;
vec4 nativeValue63=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue63.y;
vec4 nativeValue64=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue64.z;
vec4 nativeValue65=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue65.z;
vec4 nativeValue66=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue66.y;
vec4 nativeValue67=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue67.x;
vec4 nativeValue68=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue68.z;
vec4 nativeValue69=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD6).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
