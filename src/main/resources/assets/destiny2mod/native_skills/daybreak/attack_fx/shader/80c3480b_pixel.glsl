#version 430
uniform vec4 C_cb0[125];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t1_s4;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;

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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxy)+(uintBitsToFloat(uvec4(0x3db851ecu,0xbcb78034u,0xbf000000u,0xbf000000u)));r0.xyzw=nativeValue0.xyzw;
vec4 nativeValue1=(-(abs((r0).wwww)))+(abs((r0).zzzz));r1.x=nativeValue1.x;
vec4 nativeValue2=(abs((r0).wwww))+(abs((r0).zzzz));r1.y=nativeValue2.y;
vec4 nativeValue3=((r1).xxxx)/((r1).yyyy);r1.x=nativeValue3.x;
vec4 nativeValue4=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).zzwz))*0xffffffffu);r1.yz=nativeValue5.yz;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).zwzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue6.xy;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).yyzy)))+(floatBitsToUint((r2).xxyx)));r1.yz=nativeValue7.yz;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).yyzy))));r1.yz=nativeValue8.yz;
vec4 nativeValue9=fma((r1).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.x=nativeValue9.x;
vec4 nativeValue10=((r1).xxxx)*((r1).yyyy);r1.x=nativeValue10.x;
vec4 nativeValue11=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r1.x=nativeValue11.x;
vec4 nativeValue12=fract((r1).xxxx);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).zwzz)).xy,(abs((r0).zwzz)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=fma((r1).xyxx,(v3).xyxx,(v3).zwzz);r1.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t3_s3,((r1).xyxx).xy).xyzw;r1.x=nativeValue15.x;
vec4 nativeValue16=vec4(dot((uintBitsToFloat(uvec4(0xbf800000u,0xb3bbbd2eu,0x00000000u,0x00000000u))).xy,((r0).zwzz).xy));r1.y=nativeValue16.y;
vec4 nativeValue17=((r1).yyyy)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue17.x;
vec4 nativeValue18=vec4(dot((uintBitsToFloat(uvec4(0x33bbbd2eu,0xbf800000u,0x00000000u,0x00000000u))).xy,((r0).zwzz).xy));r0.z=nativeValue18.z;
vec4 nativeValue19=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue19.x;
vec4 nativeValue20=log2((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue21.x;
vec4 nativeValue22=exp2((r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue23.y;
vec4 nativeValue24=texture(C_t2_s3,((r2).xyxx).xy).yzxw;r0.z=nativeValue24.z;
vec4 nativeValue25=log2((r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue26.z;
vec4 nativeValue27=exp2((r0).zzzz);r0.z=nativeValue27.z;
vec4 nativeValue28=((r1).xxxx)*((r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=log2((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[124]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).zzzz)*((r0).wwww);r0.z=nativeValue31.z;
vec4 nativeValue32=exp2((r0).zzzz);r0.z=nativeValue32.z;
vec4 nativeValue33=sourceSat(fma((r0).zzzz,(v6).yyyy,(v6).xxxx));r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue34.w;
vec4 nativeValue35=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue35.z;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue36.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue37=(v5).zzzz;r0.y=nativeValue37.y;
vec4 nativeValue38=texture(C_t1_s4,((r0).xyxx).xy).xywz;r0.xyw=nativeValue38.xyw;
vec4 nativeValue39=sourceMax((v5).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue39.x;
vec4 nativeValue40=log2((r1).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue41.x;
vec4 nativeValue42=exp2((r1).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=((r0).xyxw)+(-((r1).xxxx));r0.xyw=nativeValue43.xyw;
vec4 nativeValue44=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue44.x;
vec4 nativeValue45=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue45.x;
vec4 nativeValue46=((r0).xyxw)/((r1).xxxx);r0.xyw=nativeValue46.xyw;
vec4 nativeValue47=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue47.xyw;
vec4 nativeValue48=((r0).xyxw)*((v4).xyxz);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=((r0).xyxw)*((v6).zzzz);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue53.x;
vec4 nativeValue54=sqrt((r1).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue55.y;
vec4 nativeValue56=sourceSat(fma((r1).xxxx,(C_cb0[107]).xxxx,(C_cb0[107]).yyyy));r1.x=nativeValue56.x;
vec4 nativeValue57=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=sqrt((r1).yyyy);r2.z=nativeValue58.z;
vec4 nativeValue59=((v7).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue59.xy;
vec4 nativeValue60=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue60.y;
vec4 nativeValue61=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r0).xyxw,(r3).wwww,(r3).xyxz);r0.xyw=nativeValue64.xyw;
vec4 nativeValue65=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r1).xyxz,(C_cb13[1]).xxxx,(r0).xyxw);r0.xyw=nativeValue71.xyw;
vec4 nativeValue72=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue72.xyz;
vec4 nativeValue73=(r0).zzzz;o0.w=nativeValue73.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyz=(Native_TEXCOORD6).xyz;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
