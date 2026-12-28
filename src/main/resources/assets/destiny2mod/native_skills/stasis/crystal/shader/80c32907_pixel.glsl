#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t10_s1;
uniform sampler2D C_t1_s4;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;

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
vec4 r0,r1,r2,r3;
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
vec4 nativeValue15=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue15.x;
vec4 nativeValue16=texture(C_t2_s3,((v0).xyxx).xy).yzxw;r0.z=nativeValue16.z;
vec4 nativeValue17=log2((r0).zzzz);r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue18.z;
vec4 nativeValue19=exp2((r0).zzzz);r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue20.xy;
vec4 nativeValue21=sourceSat(fma((r0).zzzz,(v5).wwww,uintBitsToFloat(uvec4(0xbc70d845u,0xbc70d845u,0xbc70d845u,0xbc70d845u))));r0.z=nativeValue21.z;
vec4 nativeValue22=((r1).xxxx)*((v5).zzzz);r0.w=nativeValue22.w;
vec4 nativeValue23=fma((r1).yyyy,(v5).zzzz,(v0).wwww);r1.x=nativeValue23.x;
vec4 nativeValue24=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue24.xy;
vec4 nativeValue25=texture(C_t10_s1,((r2).xyxx).xy).zxyw;r1.yzw=nativeValue25.yzw;
vec4 nativeValue26=(-((r1).xxxx))+((r1).yzyy);r1.xy=nativeValue26.xy;
vec4 nativeValue27=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue27.z;
vec4 nativeValue28=fma((C_cb2[5]).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue28.z;
vec4 nativeValue29=sourceSat(((r1).xyxx)/((r0).wwww));r1.xy=nativeValue29.xy;
vec4 nativeValue30=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue30.xy;
vec4 nativeValue31=(-((r1).yyyy))+((r1).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r1).zzzz,(r0).wwww,(r1).yyyy);r0.w=nativeValue32.w;
vec4 nativeValue33=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue33.x;
vec4 nativeValue34=((r0).wwww)+((v5).xxxx);r0.y=nativeValue34.y;
vec4 nativeValue35=texture(C_t1_s4,((r0).xyxx).xy).wxyz;r1.yzw=nativeValue35.yzw;
vec4 nativeValue36=sourceMax((v5).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.x=nativeValue36.x;
vec4 nativeValue37=log2((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue38.x;
vec4 nativeValue39=exp2((r0).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=(-((r0).xxxx))+((r1).yyzw);r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=(-((r0).xxxw))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3f800000u)));r0.xw=nativeValue41.xw;
vec4 nativeValue42=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.x=nativeValue42.x;
vec4 nativeValue43=((r1).yyzw)/((r0).xxxx);r1.yzw=nativeValue43.yzw;
vec4 nativeValue44=sourceMax((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).zzzz)*((r1).yzwy);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r1).yyzw)*((v1).wwww);r1.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r1).yyzw)*((C_cb13[1]).wwww);r1.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r1).yyzw)*((C_cb13[1]).xxxx);r1.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r1).yyzw)*((C_cb8[7]).xxyz);r1.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3e8240b8u,0x3e57e62eu,0x3f385ceeu)));r1.yzw=nativeValue50.yzw;
vec4 nativeValue51=sourceSat(((r0).zzzz)*((v0).zzzz));r0.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.y=nativeValue53.y;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue54.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue55=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue55.y;
vec4 nativeValue56=sqrt((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue57.y;
vec4 nativeValue58=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue58.y;
vec4 nativeValue59=sqrt((r0).yyyy);r2.z=nativeValue59.z;
vec4 nativeValue60=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue60.y;
vec4 nativeValue61=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue61.z;
vec4 nativeValue62=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue62.z;
vec4 nativeValue63=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue64.x;
vec4 nativeValue65=((r0).wwww)*((r0).xxxx);r0.y=nativeValue65.y;
vec4 nativeValue66=((r1).xxxx)*((r0).xxxx);r0.x=nativeValue66.x;
vec4 nativeValue67=((r0).xxxx)*((r1).yzwy);o1.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r0).yyyy)*((r1).yzwy);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue69.w;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue70.w;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue72.xyzw;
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
