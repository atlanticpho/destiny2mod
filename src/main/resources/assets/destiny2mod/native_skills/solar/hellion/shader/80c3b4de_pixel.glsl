#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t10_s1;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t10_s3;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[123]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue4.zw;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f86a7f0u,0x3f86a7f0u,0x3f86a7f0u,0x3f86a7f0u)),uintBitsToFloat(uvec4(0xbd54fdf4u,0xbd54fdf4u,0xbd54fdf4u,0xbd54fdf4u))));r0.x=nativeValue6.x;
vec4 nativeValue7=texture(C_t1_s2,((r0).zwzz).xy).yxzw;r0.y=nativeValue7.y;
vec4 nativeValue8=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fa43958u,0x3fa43958u,0x3fa43958u,0x3fa43958u)),uintBitsToFloat(uvec4(0xbe10e560u,0xbe10e560u,0xbe10e560u,0xbe10e560u))));r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue10.y;
vec4 nativeValue11=inversesqrt((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue13.x;
vec4 nativeValue14=inversesqrt((r1).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3fde38e3u,0x3fde38e3u,0x3fde38e3u,0x3fde38e3u)));r0.y=nativeValue18.y;
vec4 nativeValue19=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue19.y;
vec4 nativeValue20=log2((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*((C_cb0[99]).xxxx);r0.y=nativeValue21.y;
vec4 nativeValue22=exp2((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue23.xy;
vec4 nativeValue24=texture(C_t10_s1,((r1).xyxx).xy).yzxw;r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue25.z;
vec4 nativeValue26=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3ff1826fu,0x3ff1826fu,0x3ff1826fu,0x3ff1826fu))));r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue27.y;
vec4 nativeValue28=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue29.x;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)))+((C_cb0[97]).xxyz);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).xxxx)*((r0).yzwy);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue34.x;
vec4 nativeValue35=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.w=nativeValue39.w;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue40.w;
if(floatBitsToUint((r1).wwww).x!=0u)discard;
vec4 nativeValue41=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue41.w;
vec4 nativeValue42=sqrt((r1).wwww);r1.w=nativeValue42.w;
vec4 nativeValue43=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue43.w;
vec4 nativeValue44=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue44.w;
vec4 nativeValue45=sqrt((r1).wwww);r1.z=nativeValue45.z;
vec4 nativeValue46=textureLod(C_t21_s4,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue46.z;
vec4 nativeValue47=textureLod(C_t20_s4,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue47.w;
vec4 nativeValue48=texture(C_t10_s3,((r1).xyxx).xy).xywz;r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=((r2).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue52.x;
vec4 nativeValue53=((r2).xxyx)+(-((v0).wwww));r1.yz=nativeValue53.yz;
vec4 nativeValue54=sourceSat(((r1).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x7f800000u,0x7f800000u,0x00000000u))));r1.yz=nativeValue54.yz;
vec4 nativeValue55=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue55.yz;
vec4 nativeValue56=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue57.y;
vec4 nativeValue58=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.x=nativeValue58.x;
vec4 nativeValue59=(-((r1).xzxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue59.xy;
vec4 nativeValue60=((r0).xxxx)*((r1).yyyy);r1.y=nativeValue60.y;
vec4 nativeValue61=((r0).yzwy)*((r1).yyyy);o1.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue64.w;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue65.w;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue67.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
