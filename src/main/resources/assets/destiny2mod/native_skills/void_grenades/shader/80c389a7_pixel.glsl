#version 430
uniform vec4 C_cb0[104];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;
uniform sampler2D C_t10_s2;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s4;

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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r1.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r0.w=nativeValue6.w;
vec4 nativeValue7=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u)));r0.x=nativeValue10.x;
vec4 nativeValue11=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=((r0).xxxx)*((r0).wwww);r0.x=nativeValue13.x;
vec4 nativeValue14=texture(C_t0_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue15.x;
vec4 nativeValue16=log2((r0).xxxx);r0.x=nativeValue16.x;
vec4 nativeValue17=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[103]).xxxx);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue18.x;
vec4 nativeValue19=exp2((r0).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(fma((r0).xxxx,(v4).yyyy,uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r0.x=nativeValue20.x;
vec4 nativeValue21=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue23.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue24=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue24.y;
vec4 nativeValue25=sqrt((r0).yyyy);r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat(fma((r0).yyyy,(C_cb0[101]).xxxx,(C_cb0[101]).yyyy));r0.y=nativeValue26.y;
vec4 nativeValue27=((v5).xxxy)*((C_cb12[12]).zzzw);r0.zw=nativeValue27.zw;
vec4 nativeValue28=texture(C_t11_s3,((r0).zwzz).xy).xyzw;r1.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=texture(C_t13_s3,((r0).zwzz).xy).xyzw;r2.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=texture(C_t10_s2,((r0).zwzz).xy).xywz;r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r1).xyzw)+(-((r2).xyzw));r1.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r0).yyyy,(r1).xyzw,(r2).xyzw);r1.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r1).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=fma((r1).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r3).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue36.x;
vec4 nativeValue37=((r3).xxyx)+(-((v0).wwww));r1.yz=nativeValue37.yz;
vec4 nativeValue38=sourceSat(((r1).yyzy)/((v4).xxxx));r1.yz=nativeValue38.yz;
vec4 nativeValue39=(-((r1).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue39.yz;
vec4 nativeValue40=fma((C_cb2[5]).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue41.y;
vec4 nativeValue42=fma((r1).xxxx,(r1).yyyy,(r1).zzzz);r1.y=nativeValue42.y;
vec4 nativeValue43=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue43.z;
vec4 nativeValue44=((r0).xxxx)*((r1).zzzz);r2.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=texture(C_t1_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue45.x;
vec4 nativeValue46=texture(C_t2_s4,((r1).xyxx).xy).xwyz;r1.xzw=nativeValue46.xzw;
vec4 nativeValue47=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue47.y;
vec4 nativeValue48=((r0).xxxx)*((r1).yyyy);r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=log2((r1).xzwx);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r1).xyzx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x00000000u)));r1.xyz=nativeValue50.xyz;
vec4 nativeValue51=exp2((r1).xyzx);r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=sourceMax((v3).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.x=nativeValue52.x;
vec4 nativeValue53=log2((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue54.x;
vec4 nativeValue55=exp2((r0).xxxx);r0.x=nativeValue55.x;
vec4 nativeValue56=(-((r0).xxxx))+((r1).xyzx);r1.xyz=nativeValue56.xyz;
vec4 nativeValue57=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue57.x;
vec4 nativeValue58=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.x=nativeValue58.x;
vec4 nativeValue59=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r1).xyzx)*((v3).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r1).xyzx)*((v4).zzzz);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r1).xyzx,(C_cb8[7]).xyzx,(r0).yzwy);r0.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r3).wwww)*((r0).xyzx);o0.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r2).xyzx)*((r0).xyzx);o1.xyz=nativeValue67.xyz;
vec4 nativeValue68=(r3).wwww;o0.w=nativeValue68.w;
vec4 nativeValue69=(r3).xyzw;o2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=(r2).wwww;o1.w=nativeValue70.w;
vec4 nativeValue71=(r2).xyzw;o3.xyzw=nativeValue71.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
