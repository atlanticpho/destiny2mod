#version 430
uniform vec4 C_cb0[125];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t10_s1;
uniform sampler3D C_t21_s5;
uniform sampler2D C_t20_s5;
uniform sampler2D C_t11_s4;
uniform sampler2D C_t13_s4;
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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[124]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xxxy,(C_cb0[11]).xxxy,(C_cb0[11]).zzzw);r0.zw=nativeValue4.zw;
vec4 nativeValue5=fma((r0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue5.xy;
vec4 nativeValue6=texture(C_t1_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue6.x;
vec4 nativeValue7=sourceSat((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=texture(C_t0_s2,((r0).zwzz).xy).yxzw;r0.y=nativeValue8.y;
vec4 nativeValue9=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f99999au,0x3f99999au,0x3f99999au,0x3f99999au)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu))));r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue11.y;
vec4 nativeValue12=inversesqrt((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue14.x;
vec4 nativeValue15=inversesqrt((r1).xxxx);r1.y=nativeValue15.y;
vec4 nativeValue16=sqrt((r1).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0xbdba2e7fu,0x00000000u,0x3f241a48u,0x00000000u)),uintBitsToFloat(uvec4(0x3fe8ba30u,0x00000000u,0xbf261262u,0x00000000u))));r1.xz=nativeValue17.xz;
vec4 nativeValue18=((r1).yyyy)*((v2).xyzx);r2.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r2).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40074e7bu,0x40074e7bu,0x40074e7bu,0x40074e7bu)));r0.y=nativeValue21.y;
vec4 nativeValue22=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue22.y;
vec4 nativeValue23=((r1).xxxx)+((C_cb0[98]).xxxx);r0.z=nativeValue23.z;
vec4 nativeValue24=((r1).zzzz)*((r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue25.y;
vec4 nativeValue26=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue26.xy;
vec4 nativeValue27=texture(C_t10_s1,((r1).xyxx).xy).yzxw;r0.z=nativeValue27.z;
vec4 nativeValue28=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue28.z;
vec4 nativeValue29=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40415a7du,0x40415a7du,0x40415a7du,0x40415a7du)),uintBitsToFloat(uvec4(0xbe557647u,0xbe557647u,0xbe557647u,0xbe557647u))));r0.z=nativeValue29.z;
vec4 nativeValue30=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue32.x;
vec4 nativeValue33=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue33.y;
vec4 nativeValue34=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue35.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue36=((C_cb0[14]).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue39.w;
vec4 nativeValue40=sqrt((r1).wwww);r1.w=nativeValue40.w;
vec4 nativeValue41=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue41.x;
vec4 nativeValue42=sourceSat(fma((r1).wwww,(C_cb0[120]).xxxx,(C_cb0[120]).yyyy));r1.w=nativeValue42.w;
vec4 nativeValue43=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue43.x;
vec4 nativeValue44=sqrt((r2).xxxx);r1.z=nativeValue44.z;
vec4 nativeValue45=textureLod(C_t21_s5,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue45.z;
vec4 nativeValue46=textureLod(C_t20_s5,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=fma((r1).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=texture(C_t11_s4,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=texture(C_t13_s4,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=texture(C_t10_s3,((r1).xyxx).xy).ywxz;r1.xy=nativeValue52.xy;
vec4 nativeValue53=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r1).wwww,(r2).xyzw,(r3).xyzw);r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r2).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue58.y;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan((v0).wwww,(r1).xxxx))*0xffffffffu);r1.x=nativeValue59.x;
vec4 nativeValue60=fma((C_cb2[5]).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue60.y;
vec4 nativeValue61=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r1.z=nativeValue61.z;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r1.x=nativeValue62.x;
vec4 nativeValue63=fma((r1).yyyy,(r1).zzzz,(r1).xxxx);r1.y=nativeValue63.y;
vec4 nativeValue64=((r0).xxxx)*((r1).xxxx);r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r0).xxxx)*((r1).yyyy);r1.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue67.xyz;
vec4 nativeValue68=(r1).wwww;o0.w=nativeValue68.w;
vec4 nativeValue69=(r1).xyzw;o2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=(r2).wwww;o1.w=nativeValue70.w;
vec4 nativeValue71=(r2).xyzw;o3.xyzw=nativeValue71.xyzw;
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
