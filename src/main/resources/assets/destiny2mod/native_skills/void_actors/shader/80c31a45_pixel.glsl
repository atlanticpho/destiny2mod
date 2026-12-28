#version 430
uniform vec4 C_cb0[108];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t10_s2;
uniform sampler2D C_t1_s4;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v6).zzzz,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v6).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xyxx)+(uintBitsToFloat(uvec4(0x3d4ccccdu,0xbda3d70au,0x00000000u,0x00000000u)));r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=((v0).xxxy)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot((abs((r0).zwzz)).xy,(abs((r0).zwzz)).xy));r0.z=nativeValue7.z;
vec4 nativeValue8=fract((r0).zzzz);r0.z=nativeValue8.z;
vec4 nativeValue9=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbeb33333u,0xbeb33333u,0xbeb33333u,0xbeb33333u)));r0.z=nativeValue9.z;
vec4 nativeValue10=sourceSat(fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0xc0800000u,0xc0800000u,0xc0800000u,0xc0800000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))));r0.z=nativeValue10.z;
vec4 nativeValue11=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=texture(C_t0_s1,((v0).xyxx).xy).yzwx;r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3eec154du,0x3eec154du,0x3eec154du,0x3eec154du)),uintBitsToFloat(uvec4(0x3ea6dc5du,0x3ea6dc5du,0x3ea6dc5du,0x3ea6dc5du)));r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3dfced92u,0x3dfced92u,0x3dfced92u,0x3dfced92u)),(v0).wwww);r1.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(((r0).zzzz)*((v7).zzzz));r0.z=nativeValue16.z;
vec4 nativeValue17=((r1).xxxx)+(uintBitsToFloat(uvec4(0x3da0c49cu,0x3da0c49cu,0x3da0c49cu,0x3da0c49cu)));r1.x=nativeValue17.x;
vec4 nativeValue18=((v8).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue18.xy;
vec4 nativeValue19=texture(C_t10_s2,((r2).xyxx).xy).zxyw;r1.yzw=nativeValue19.yzw;
vec4 nativeValue20=(-((r1).xxxx))+((r1).yzyy);r1.xy=nativeValue20.xy;
vec4 nativeValue21=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue21.z;
vec4 nativeValue22=fma((C_cb2[5]).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue22.z;
vec4 nativeValue23=sourceSat(((r1).xyxx)/((r0).wwww));r1.xy=nativeValue23.xy;
vec4 nativeValue24=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue24.xy;
vec4 nativeValue25=(-((r1).yyyy))+((r1).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r1).zzzz,(r0).wwww,(r1).yyyy);r0.w=nativeValue26.w;
vec4 nativeValue27=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue27.x;
vec4 nativeValue28=((r0).wwww)+((v6).wwww);r0.y=nativeValue28.y;
vec4 nativeValue29=texture(C_t1_s4,((r0).xyxx).xy).wxyz;r1.yzw=nativeValue29.yzw;
vec4 nativeValue30=sourceMax((v7).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.x=nativeValue30.x;
vec4 nativeValue31=log2((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue32.x;
vec4 nativeValue33=exp2((r0).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=(-((r0).xxxx))+((r1).yyzw);r1.yzw=nativeValue34.yzw;
vec4 nativeValue35=(-((r0).xxxw))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3f800000u)));r0.xw=nativeValue35.xw;
vec4 nativeValue36=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.x=nativeValue36.x;
vec4 nativeValue37=((r1).yyzw)/((r0).xxxx);r1.yzw=nativeValue37.yzw;
vec4 nativeValue38=sourceMax((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r0).zzzz)*((r1).yzwy);r3.xyz=nativeValue39.xyz;
vec4 nativeValue40=log2((r1).yyzw);r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3faaaaabu,0x3faaaaabu,0x3faaaaabu)));r1.yzw=nativeValue41.yzw;
vec4 nativeValue42=exp2((r1).yyzw);r1.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r1).yyzw)*((v4).xxyz);r1.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r1).yzwy)*(uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x00000000u)));r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=sourceSat(((r0).zzzz)*((v0).zzzz));r4.w=nativeValue45.w;
vec4 nativeValue46=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue48.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue49=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue49.x;
vec4 nativeValue50=sqrt((r0).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue51.x;
vec4 nativeValue52=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue52.x;
vec4 nativeValue53=sqrt((r0).xxxx);r2.z=nativeValue53.z;
vec4 nativeValue54=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue54.x;
vec4 nativeValue55=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r0.y=nativeValue55.y;
vec4 nativeValue56=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue56.y;
vec4 nativeValue57=fma((r0).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue57.x;
vec4 nativeValue58=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue58.y;
vec4 nativeValue59=inversesqrt((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((v1).xxyz);r1.yzw=nativeValue60.yzw;
vec4 nativeValue61=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue61.y;
vec4 nativeValue62=inversesqrt((r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=((r0).yyyy)*((v2).xyzx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=vec4(dot(((r2).xyzx).xyz,((r1).yzwy).xyz));r0.y=nativeValue64.y;
vec4 nativeValue65=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue65.y;
vec4 nativeValue66=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue66.y;
vec4 nativeValue67=log2((r0).yyyy);r0.y=nativeValue67.y;
vec4 nativeValue68=((r0).yyyy)*((C_cb0[106]).xxxx);r0.y=nativeValue68.y;
vec4 nativeValue69=exp2((r0).yyyy);r0.y=nativeValue69.y;
vec4 nativeValue70=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue70.z;
vec4 nativeValue71=fma((C_cb0[107]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue71.y;
vec4 nativeValue72=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue72.y;
vec4 nativeValue73=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0b0d82eu,0xc0b0d82eu,0xc0b0d82eu,0xc0b0d82eu)),uintBitsToFloat(uvec4(0x40893b36u,0x40893b36u,0x40893b36u,0x40893b36u))));r0.y=nativeValue73.y;
vec4 nativeValue74=(-((r0).yyyy))+((C_cb0[103]).xyzw);r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r2).xyzw)*((r4).xyzw);r2.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r0).xxxx)*((r2).wwww);r0.x=nativeValue76.x;
vec4 nativeValue77=((r2).xxyz)*((C_cb13[1]).wwww);r1.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r1).yyzw)*((C_cb13[1]).xxxx);r1.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r1).yyzw)*((C_cb8[7]).xxyz);r1.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r0).wwww)*((r0).xxxx);r0.y=nativeValue80.y;
vec4 nativeValue81=((r1).xxxx)*((r0).xxxx);r0.x=nativeValue81.x;
vec4 nativeValue82=((r0).xxxx)*((r1).yzwy);o1.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r0).yyyy)*((r1).yzwy);o0.xyz=nativeValue83.xyz;
vec4 nativeValue84=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue84.w;
vec4 nativeValue85=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue85.w;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue87.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyz=(Native_TEXCOORD7).xyz;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
