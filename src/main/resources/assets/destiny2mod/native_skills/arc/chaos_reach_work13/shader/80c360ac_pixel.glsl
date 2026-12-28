#version 430
uniform vec4 C_cb0[110];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s4;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v3).xxxx)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r0.x=nativeValue0.x;
vec4 nativeAngle1=(r0).xxxx;
vec4 nativeValue1=sin(nativeAngle1);r1.x=nativeValue1.x;
vec4 nativeValue2=cos(nativeAngle1);r2.x=nativeValue2.x;
vec4 nativeAngle3=-((r0).xxxx);
vec4 nativeValue3=sin(nativeAngle3);r0.x=nativeValue3.x;

vec4 nativeValue5=(r1).xxxx;r0.z=nativeValue5.z;
vec4 nativeValue6=(r2).xxxx;r0.y=nativeValue6.y;
vec4 nativeValue7=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(dot(((r0).yzyy).xy,((r1).xyxx).xy));r0.z=nativeValue8.z;
vec4 nativeValue9=vec4(dot(((r0).xyxx).xy,((r1).xyxx).xy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=texture(C_t0_s4,((r0).xyxx).xy).xyzw;r0.x=nativeValue12.x;
vec4 nativeValue13=log2((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue14.x;
vec4 nativeValue15=exp2((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=texture(C_t0_s4,((v0).xyxx).xy).yxzw;r0.y=nativeValue16.y;
vec4 nativeValue17=log2((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=exp2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(((r0).xxxx)*((v3).zzzz));r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue24.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue25=(C_cb13[1]).xxxx;r1.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.y=nativeValue26.y;
vec4 nativeValue27=((r1).xxyx)*((C_cb13[1]).wwww);r0.yz=nativeValue27.yz;
vec4 nativeValue28=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).yyyy)*((C_cb8[7]).xxxy);r0.yw=nativeValue29.yw;
vec4 nativeValue30=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue30.z;
vec4 nativeValue31=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue31.z;
vec4 nativeValue32=sqrt((r0).zzzz);r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(fma((r0).zzzz,(C_cb0[109]).xxxx,(C_cb0[109]).yyyy));r0.z=nativeValue34.z;
vec4 nativeValue35=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue35.w;
vec4 nativeValue36=sqrt((r1).wwww);r2.z=nativeValue36.z;
vec4 nativeValue37=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue37.xy;
vec4 nativeValue38=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r1.w=nativeValue38.w;
vec4 nativeValue39=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((r1).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r0).ywyy)*((r3).wwww);r1.xy=nativeValue42.xy;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x3e839b02u,0x3f1a9457u,0x00000000u,0x00000000u));r4.xy=nativeValue43.xy;
vec4 nativeValue44=(r3).wwww;r4.z=nativeValue44.z;
vec4 nativeValue45=fma((r1).xyzx,(r4).xyzx,(r3).xyzx);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=texture(C_t10_s1,((r2).xyxx).xy).xywz;r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r3).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=fma((r3).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r2).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue54.x;
vec4 nativeValue55=((r2).xxyx)+(-((v0).wwww));r1.yz=nativeValue55.yz;
vec4 nativeValue56=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=((v3).yyyy)+((v3).yyyy);r1.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(((r1).yyzy)/((r1).wwww));r1.yz=nativeValue58.yz;
vec4 nativeValue59=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue59.yz;
vec4 nativeValue60=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue60.y;
vec4 nativeValue61=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.x=nativeValue61.x;
vec4 nativeValue62=(-((r1).xzxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue62.xy;
vec4 nativeValue63=((r0).xxxx)*((r1).yyyy);r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r0).xxxx)*((r1).xxxx);r1.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue66.xyz;
vec4 nativeValue67=(r1).wwww;o0.w=nativeValue67.w;
vec4 nativeValue68=(r1).xyzw;o2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(r2).wwww;o1.w=nativeValue69.w;
vec4 nativeValue70=(r2).xyzw;o3.xyzw=nativeValue70.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
