#version 430
uniform vec4 C_cb0[105];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t10_s2;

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
vec4 nativeValue0=fma((v0).yyyy,(C_cb0[16]).xxxx,(v0).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+((C_cb0[16]).yyyy);r0.x=nativeValue1.x;
vec4 nativeValue2=(v0).yyyy;r0.y=nativeValue2.y;
vec4 nativeValue3=fma((r0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue3.zw;
vec4 nativeValue4=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue4.zw;
vec4 nativeValue5=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue7.x;
vec4 nativeValue8=fma((r0).zzwz,(C_cb0[104]).xxxx,(r1).xxyx);r0.yz=nativeValue8.yz;
vec4 nativeValue9=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue9.y;
vec4 nativeValue10=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu)));r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue11.x;
vec4 nativeValue12=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue12.y;
vec4 nativeValue13=sqrt((r0).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=inversesqrt((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)*((v2).xyzx);r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue18.y;
vec4 nativeValue19=inversesqrt((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f36db73u,0x3f36db73u,0x3f36db73u,0x3f36db73u)),uintBitsToFloat(uvec4(0x3e92491bu,0x3e92491bu,0x3e92491bu,0x3e92491bu)));r0.y=nativeValue23.y;
vec4 nativeValue24=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue24.y;
vec4 nativeValue25=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue27.y;
vec4 nativeValue28=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue30.x;
vec4 nativeValue31=(-((C_cb0[15]).xxyz))+((C_cb0[98]).xxyz);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=fma((C_cb0[18]).wwww,(r0).yyzw,(C_cb0[15]).xxyz);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r0).yyzw,(C_cb0[100]).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r0).xxxx)*((r0).yzwy);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue44.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue45=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue45.x;
vec4 nativeValue46=sqrt((r1).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue47.x;
vec4 nativeValue48=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=sqrt((r1).xxxx);r1.z=nativeValue49.z;
vec4 nativeValue50=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue50.xy;
vec4 nativeValue51=textureLod(C_t21_s3,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue51.z;
vec4 nativeValue52=textureLod(C_t20_s3,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue52.w;
vec4 nativeValue53=texture(C_t10_s2,((r1).xyxx).xy).xywz;r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue54.x;
vec4 nativeValue55=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue55.x;
vec4 nativeValue56=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r2).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=((r2).xxyx)+(-((v0).wwww));r1.yz=nativeValue58.yz;
vec4 nativeValue59=sourceSat(((r1).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x3e000000u,0x3e000000u,0x00000000u))));r1.yz=nativeValue59.yz;
vec4 nativeValue60=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue60.yz;
vec4 nativeValue61=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue61.x;
vec4 nativeValue62=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue62.y;
vec4 nativeValue63=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.x=nativeValue63.x;
vec4 nativeValue64=(-((r1).xzxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue64.xy;
vec4 nativeValue65=((r0).xxxx)*((r1).yyyy);r1.y=nativeValue65.y;
vec4 nativeValue66=((r0).yzwy)*((r1).yyyy);o1.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue67.x;
vec4 nativeValue68=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue69.w;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue70.w;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue72.xyzw;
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
