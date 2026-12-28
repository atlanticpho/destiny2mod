#version 430
uniform vec4 C_cb0[114];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t10_s2;
uniform sampler2D C_t2_s5;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r0).xxxx,(v3).xxxx,(v3).yyyy));r0.y=nativeValue8.y;
vec4 nativeValue9=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f8c59d1u,0x3f8c59d1u,0x3f8c59d1u,0x3f8c59d1u)),uintBitsToFloat(uvec4(0xbdc59d13u,0xbdc59d13u,0xbdc59d13u,0xbdc59d13u))));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=texture(C_t0_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue12.x;
vec4 nativeValue13=sourceSat(((r0).xxxx)*((v4).wwww));r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue16.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue17=fma((v0).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=texture(C_t3_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue18.zw;
vec4 nativeValue19=fma((r0).zzzw,(v3).zzzz,(v0).xxxy);r0.zw=nativeValue19.zw;
vec4 nativeValue20=fma((v3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)),(r0).zzzw);r0.zw=nativeValue20.zw;
vec4 nativeValue21=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40400000u,0x3e800000u)));r0.zw=nativeValue21.zw;
vec4 nativeValue22=texture(C_t1_s1,((r0).zwzz).xy).zwxy;r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3db923a0u,0x3db923a0u,0x3db923a0u,0x3db923a0u)),uintBitsToFloat(uvec4(0x3f159b3du,0x3f159b3du,0x3f159b3du,0x3f159b3du)));r1.x=nativeValue23.x;
vec4 nativeValue24=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3cb78034u,0x3cb78034u,0x3cb78034u,0x3cb78034u)),(v0).wwww);r0.x=nativeValue24.x;
vec4 nativeValue25=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3d8a3d71u,0x3d8a3d71u,0x3d8a3d71u,0x3d8a3d71u)));r0.x=nativeValue25.x;
vec4 nativeValue26=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue26.xy;
vec4 nativeValue27=texture(C_t10_s2,((r2).xyxx).xy).zxyw;r1.yzw=nativeValue27.yzw;
vec4 nativeValue28=(-((r0).xxxx))+((r1).yyzy);r1.yz=nativeValue28.yz;
vec4 nativeValue29=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue29.x;
vec4 nativeValue30=fma((C_cb2[5]).xxxx,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(((r1).yzyy)/((r1).xxxx));r1.xy=nativeValue31.xy;
vec4 nativeValue32=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue32.xy;
vec4 nativeValue33=(-((r1).yyyy))+((r1).xxxx);r1.x=nativeValue33.x;
vec4 nativeValue34=fma((r0).xxxx,(r1).xxxx,(r1).yyyy);r0.x=nativeValue34.x;
vec4 nativeValue35=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue35.x;
vec4 nativeValue36=((r0).yyyy)*((r1).xxxx);r1.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r0).xxxx)+((v3).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)*((r0).yyyy);r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=texture(C_t2_s5,((r0).zwzz).xy).xyzw;r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r0.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r0).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=(v1).wwww;r4.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r4.z=nativeValue45.z;
vec4 nativeValue46=((r0).xyzx)*((r4).xxzx);r0.xyz=nativeValue46.xyz;
vec4 nativeValue47=(C_cb13[1]).wwww;r4.x=nativeValue47.x;
vec4 nativeValue48=(v1).wwww;r4.z=nativeValue48.z;
vec4 nativeValue49=((r0).xyzx)*((r4).xxzx);r0.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).xyzx)*((C_cb13[1]).xxwx);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r0).xyxx)*((C_cb8[7]).xyxx);r0.xy=nativeValue51.xy;
vec4 nativeValue52=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)*((C_cb8[7]).zzzz);r4.z=nativeValue53.z;
vec4 nativeValue54=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue54.z;
vec4 nativeValue55=sqrt((r0).zzzz);r0.z=nativeValue55.z;
vec4 nativeValue56=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue56.w;
vec4 nativeValue57=sourceSat(fma((r0).zzzz,(C_cb0[113]).xxxx,(C_cb0[113]).yyyy));r0.z=nativeValue57.z;
vec4 nativeValue58=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue58.w;
vec4 nativeValue59=sqrt((r0).wwww);r2.z=nativeValue59.z;
vec4 nativeValue60=textureLod(C_t21_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue60.w;
vec4 nativeValue61=textureLod(C_t20_s4,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r5).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r5.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r0).wwww,(r5).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r5.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r0).xyxx)*((r5).wwww);r4.xy=nativeValue64.xy;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x3e072b02u,0x3e79b77cu,0x00000000u,0x00000000u));r6.xy=nativeValue65.xy;
vec4 nativeValue66=(r5).wwww;r6.z=nativeValue66.z;
vec4 nativeValue67=fma((r4).xyxz,(r6).xyxz,(r5).xyxz);r0.xyw=nativeValue67.xyw;
vec4 nativeValue68=texture(C_t11_s3,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=texture(C_t13_s3,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=(-((r2).xyzw))+((r4).xyzw);r4.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r0).zzzz,(r4).xyzw,(r2).xyzw);r2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r2).xyzx,(C_cb13[1]).xxxx,(r0).xywx);r0.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r3).wwww)*((r0).xyzx);o0.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r1).xyzx)*((r0).xyzx);o1.xyz=nativeValue76.xyz;
vec4 nativeValue77=(r3).wwww;o0.w=nativeValue77.w;
vec4 nativeValue78=(r3).xyzw;o2.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=(r1).wwww;o1.w=nativeValue79.w;
vec4 nativeValue80=(r1).xyzw;o3.xyzw=nativeValue80.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
