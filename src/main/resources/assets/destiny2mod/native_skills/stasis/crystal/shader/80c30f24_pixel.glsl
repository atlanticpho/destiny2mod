#version 430
uniform vec4 C_cb0[129];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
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
vec4 nativeValue1=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[106]).xxxx,(r0).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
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
vec4 nativeValue17=((r0).wwww)*((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r0).yyyy,(r0).yyyy,-((r0).wwww));r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue19.x;
vec4 nativeValue20=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu)));r0.x=nativeValue20.x;
vec4 nativeValue21=texture(C_t1_s2,((v0).xyxx).xy).yzxw;r0.z=nativeValue21.z;
vec4 nativeValue22=fma((r0).zzzz,uintBitsToFloat(uvec4(0x41100000u,0x41100000u,0x41100000u,0x41100000u)),uintBitsToFloat(uvec4(0xc0800000u,0xc0800000u,0xc0800000u,0xc0800000u)));r0.z=nativeValue22.z;
vec4 nativeValue23=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).xxxx)*((C_cb0[110]).xxxx);r0.x=nativeValue24.x;
vec4 nativeValue25=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue25.xy;
vec4 nativeValue26=texture(C_t10_s1,((r1).xyxx).xy).yzxw;r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue27.z;
vec4 nativeValue28=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu))));r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=sourceSat(fma((r0).yyyy,(C_cb0[111]).xxxx,(r0).xxxx));r0.x=nativeValue30.x;
vec4 nativeValue31=log2((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[128]).xxxx);r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue33.x;
vec4 nativeValue34=exp2((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue35.x;
vec4 nativeValue36=(-((C_cb0[97]).xxyz))+((C_cb0[98]).xxyz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((C_cb0[16]).wwww,(r0).yyzw,(C_cb0[97]).xxyz);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).xxxx)*((r0).yzwy);r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).yyzw)*((C_cb0[17]).yyyy);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.w=nativeValue48.w;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue49.w;
if(floatBitsToUint((r1).wwww).x!=0u)discard;
vec4 nativeValue50=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue50.w;
vec4 nativeValue51=sqrt((r1).wwww);r1.w=nativeValue51.w;
vec4 nativeValue52=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue52.w;
vec4 nativeValue53=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue53.w;
vec4 nativeValue54=sqrt((r1).wwww);r1.z=nativeValue54.z;
vec4 nativeValue55=textureLod(C_t21_s4,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue55.z;
vec4 nativeValue56=textureLod(C_t20_s4,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue56.w;
vec4 nativeValue57=texture(C_t10_s3,((r1).xyxx).xy).xywz;r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue58.x;
vec4 nativeValue59=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue59.x;
vec4 nativeValue60=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=((r2).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue61.x;
vec4 nativeValue62=((r2).xxyx)+(-((v0).wwww));r1.yz=nativeValue62.yz;
vec4 nativeValue63=sourceSat(((r1).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40a00000u,0x40a00000u,0x00000000u))));r1.yz=nativeValue63.yz;
vec4 nativeValue64=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue64.yz;
vec4 nativeValue65=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue65.x;
vec4 nativeValue66=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue66.y;
vec4 nativeValue67=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.x=nativeValue67.x;
vec4 nativeValue68=(-((r1).xzxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue68.xy;
vec4 nativeValue69=((r0).xxxx)*((r1).yyyy);r1.y=nativeValue69.y;
vec4 nativeValue70=((r0).yzwy)*((r1).yyyy);o1.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue71.x;
vec4 nativeValue72=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue73.w;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue74.w;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue76.xyzw;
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
