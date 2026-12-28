#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=fma((v0).xyxx,(v8).xyxx,(v8).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf733333u,0xbf733333u,0xbf733333u,0xbf733333u)));r0.z=nativeValue3.z;
vec4 nativeValue4=sourceSat(fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0xbfaaaaa8u,0xbfaaaaa8u,0xbfaaaaa8u,0xbfaaaaa8u)),uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu))));r0.z=nativeValue4.z;
vec4 nativeValue5=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue5.z;
vec4 nativeValue6=fma((r0).zzzz,(v11).yyyy,(C_cb0[102]).xxxx);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).zzzz)*((C_cb0[105]).xxxx);r0.z=nativeValue7.z;
vec4 nativeValue8=fma((r0).xyxx,(r0).wwww,(v0).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=fma((v0).xyxx,(v7).xyxx,(v7).zwzz);r1.xy=nativeValue9.xy;
vec4 nativeValue10=texture(C_t1_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue10.xy;
vec4 nativeValue11=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue11.xy;
vec4 nativeValue12=fma((r1).xyxx,(r0).zzzz,(r0).xyxx);r0.xy=nativeValue12.xy;
vec4 nativeValue13=((r0).xyxy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf733333u,0xbf000000u,0xbeb851ecu)));r1.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=fma((r0).xyxx,(v6).xyxx,(v6).zwzz);r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(((r0).xxxx)+((C_cb0[118]).xxxx));r0.x=nativeValue16.x;
vec4 nativeValue17=fma(abs((r1).yyxy),uintBitsToFloat(uvec4(0x00000000u,0xbfaaaaa8u,0xc0560bfeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f8ccccdu,0x3f800000u,0x00000000u)));r0.yz=nativeValue17.yz;
vec4 nativeValue18=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r0.w=nativeValue18.w;
vec4 nativeValue19=sqrt((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue20.w;
vec4 nativeValue21=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u))));r0.w=nativeValue21.w;
vec4 nativeValue22=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue22.w;
vec4 nativeValue23=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=log2((r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue26.x;
vec4 nativeValue27=((r0).wwww)*((r0).yyyy);r0.y=nativeValue27.y;
vec4 nativeValue28=log2((r1).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)*((C_cb0[108]).xxxx);r0.w=nativeValue29.w;
vec4 nativeValue30=exp2((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r0).wwww,(C_cb0[109]).xxxx,(C_cb0[110]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).zzzz)*((r0).wwww);r0.z=nativeValue32.z;
vec4 nativeValue33=exp2((r0).zzzz);r0.z=nativeValue33.z;
vec4 nativeValue34=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue35.y;
vec4 nativeValue36=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f99999au,0x3f99999au,0x3f99999au,0x3f99999au)),uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0xbc23d70au))));r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fc8b439u,0x3fc8b439u,0x3fc8b439u,0x3fc8b439u)),uintBitsToFloat(uvec4(0xbf116873u,0xbf116873u,0xbf116873u,0xbf116873u)));r0.y=nativeValue38.y;
vec4 nativeValue39=sourceSat(((r0).xxxx)*((v12).yyyy));r0.x=nativeValue39.x;
vec4 nativeValue40=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue40.y;
vec4 nativeValue41=(-((C_cb0[97]).xyzx))+((C_cb0[98]).xyzx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r0).yyyy,(r1).xxyz,(C_cb0[97]).xxyz);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).xxxx)*((r0).yzwy);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).yyzw)*((C_cb0[10]).xxxx);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue54.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue55=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue55.x;
vec4 nativeValue56=sqrt((r1).xxxx);r1.x=nativeValue56.x;
vec4 nativeValue57=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue58.x;
vec4 nativeValue59=sqrt((r1).xxxx);r1.z=nativeValue59.z;
vec4 nativeValue60=((v13).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue60.xy;
vec4 nativeValue61=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue61.z;
vec4 nativeValue62=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r1.x=nativeValue62.x;
vec4 nativeValue63=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue63.x;
vec4 nativeValue64=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue64.x;
vec4 nativeValue65=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue67.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD11;
in vec4 Native_TEXCOORD12;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v12.xy=(Native_TEXCOORD12).xy;v13.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
