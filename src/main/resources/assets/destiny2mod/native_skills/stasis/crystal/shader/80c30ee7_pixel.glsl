#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t10_s1;
uniform sampler2D C_t23_s2;
uniform sampler3D C_t21_s6;
uniform sampler2D C_t20_s6;
uniform sampler2D C_t11_s5;
uniform sampler2D C_t13_s5;
uniform sampler2D C_t10_s4;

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
vec4 nativeValue1=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[111]).xxxx,(r0).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue6.y;
vec4 nativeValue7=inversesqrt((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue9.x;
vec4 nativeValue10=inversesqrt((r1).xxxx);r1.x=nativeValue10.x;
vec4 nativeValue11=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0xbfe8ba30u,0x40a86bcau,0xbeaaaa9fu)),uintBitsToFloat(uvec4(0x00000000u,0x3fae8ba0u,0xbd5794a7u,0x3f800000u)));r0.yzw=nativeValue14.yzw;
vec4 nativeValue15=sourceSat((r0).yyzy);r0.yz=nativeValue15.yz;
vec4 nativeValue16=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=log2((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*((C_cb0[106]).xxxx);r0.w=nativeValue18.w;
vec4 nativeValue19=exp2((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue20.x;
vec4 nativeValue21=log2((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)*((C_cb0[104]).xxxx);r0.y=nativeValue22.y;
vec4 nativeValue23=exp2((r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=(-((r0).wwww))+((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu)));r0.x=nativeValue25.x;
vec4 nativeValue26=texture(C_t1_s3,((v0).xyxx).xy).yzxw;r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue27.x;
vec4 nativeValue28=((r0).xxxx)*((C_cb0[115]).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue29.xy;
vec4 nativeValue30=texture(C_t10_s1,((r1).xyxx).xy).yzxw;r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu))));r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=sourceSat(fma((r0).yyyy,(C_cb0[116]).xxxx,(r0).xxxx));r0.x=nativeValue34.x;
vec4 nativeValue35=log2((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[123]).xxxx);r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue37.x;
vec4 nativeValue38=exp2((r0).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=sourceSat(fma((r0).xxxx,(v1).wwww,uintBitsToFloat(uvec4(0xbd99999au,0xbd99999au,0xbd99999au,0xbd99999au))));r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue42.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue43=(-((C_cb0[100]).xxyz))+((C_cb0[101]).xxyz);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=fma((C_cb0[14]).wwww,(r0).yyzw,(C_cb0[100]).xxyz);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=texture(C_t23_s2,((r1).xyxx).xy).xyzw;r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot(((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.w=nativeValue46.w;
vec4 nativeValue47=fma((r1).wwww,(r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue53.w;
vec4 nativeValue54=sqrt((r1).wwww);r1.w=nativeValue54.w;
vec4 nativeValue55=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue55.x;
vec4 nativeValue56=sourceSat(fma((r1).wwww,(C_cb0[121]).xxxx,(C_cb0[121]).yyyy));r1.w=nativeValue56.w;
vec4 nativeValue57=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue57.x;
vec4 nativeValue58=sqrt((r2).xxxx);r1.z=nativeValue58.z;
vec4 nativeValue59=textureLod(C_t21_s6,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue59.z;
vec4 nativeValue60=textureLod(C_t20_s6,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r1).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r0).yyzw)*((r2).wwww);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40e00000u,0x40e00000u,0x40e00000u)),(r2).xxyz);r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=texture(C_t11_s5,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=texture(C_t13_s5,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=texture(C_t10_s4,((r1).xyxx).xy).xywz;r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r1).wwww,(r2).xyzw,(r3).xyzw);r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r2).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue73.z;
vec4 nativeValue74=((r1).xyxx)+(-((v0).wwww));r1.xy=nativeValue74.xy;
vec4 nativeValue75=sourceSat(((r1).xyxx)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x00000000u,0x00000000u))));r1.xy=nativeValue75.xy;
vec4 nativeValue76=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue76.xy;
vec4 nativeValue77=fma((C_cb2[5]).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue77.z;
vec4 nativeValue78=(-((r1).yyyy))+((r1).xxxx);r1.x=nativeValue78.x;
vec4 nativeValue79=fma((r1).zzzz,(r1).xxxx,(r1).yyyy);r1.x=nativeValue79.x;
vec4 nativeValue80=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue80.xy;
vec4 nativeValue81=((r0).xxxx)*((r1).yyyy);r2.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r0).xxxx)*((r1).xxxx);r1.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r0).yzwy)*((r1).wwww);o0.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r0).yzwy)*((r2).xyzx);o1.xyz=nativeValue84.xyz;
vec4 nativeValue85=(r1).wwww;o0.w=nativeValue85.w;
vec4 nativeValue86=(r1).xyzw;o2.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=(r2).wwww;o1.w=nativeValue87.w;
vec4 nativeValue88=(r2).xyzw;o3.xyzw=nativeValue88.xyzw;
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
