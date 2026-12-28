#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s4;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
uniform sampler2D C_t10_load;uniform int C_t10_mipCount;uniform vec4 C_t10_outOfBounds;
vec4 sourceLoad_t10(uvec4 address){if(address.w>=uint(C_t10_mipCount))return C_t10_outOfBounds;ivec2 extent=textureSize(C_t10_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t10_outOfBounds;return texelFetch(C_t10_load,ivec2(address.xy),int(address.w));}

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=log2((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue3.x;
vec4 nativeValue4=exp2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=sourceSat(fma((r0).xxxx,(v7).zzzz,(v7).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue6.z;
vec4 nativeValue7=sourceSat(((r0).yyyy)*((v0).zzzz));r1.w=nativeValue7.w;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue8.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue9=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue9.y;
vec4 nativeValue10=inversesqrt((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue11.yzw;
vec4 nativeValue12=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.x=nativeValue12.x;
vec4 nativeValue13=inversesqrt((r2).xxxx);r2.x=nativeValue13.x;
vec4 nativeValue14=((r2).xxxx)*((v2).xyzx);r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=vec4(dot(((r2).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue15.y;
vec4 nativeValue16=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue16.y;
vec4 nativeValue17=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue17.y;
vec4 nativeValue18=log2((r0).yyyy);r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).yyyy)*((C_cb0[119]).xxxx);r0.y=nativeValue19.y;
vec4 nativeValue20=exp2((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue21.z;
vec4 nativeValue22=fma((C_cb0[120]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue23.y;
vec4 nativeValue24=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf9ffd72u,0xbf9ffd72u,0xbf9ffd72u,0xbf9ffd72u)),uintBitsToFloat(uvec4(0x3f9ffd72u,0x3f9ffd72u,0x3f9ffd72u,0x3f9ffd72u))));r0.y=nativeValue24.y;
vec4 nativeValue25=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f00418au,0x3f00418au,0x3f00418au,0x3f00418au)),uintBitsToFloat(uvec4(0x3df9db23u,0x3df9db23u,0x3df9db23u,0x3df9db23u)));r0.z=nativeValue26.z;
vec4 nativeValue27=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d0b4396u,0x3d0b4396u,0x3d0b4396u,0x3d0b4396u)),(v0).wwww);r0.x=nativeValue27.x;
vec4 nativeValue28=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3d072b02u,0x3d072b02u,0x3d072b02u,0x3d072b02u)));r0.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue29.zw;
vec4 nativeValue30=((v8).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue30.xy;
vec4 nativeValue31=((r3).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue31.xy;
vec4 nativeValue32=intBitsToFloat(sourceFtoi((r4).xyxx));r2.xy=nativeValue32.xy;
vec4 nativeValue33=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue33.w;
vec4 nativeValue34=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue34.w;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=(-((r0).xxxx))+((r0).wwww);r0.x=nativeValue36.x;
vec4 nativeValue37=sourceSat(((r0).xxxx)/((r0).zzzz));r0.x=nativeValue37.x;
vec4 nativeValue38=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)+((v6).wwww);r2.y=nativeValue39.y;
vec4 nativeValue40=fma((v0).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue40.zw;
vec4 nativeValue41=texture(C_t0_s3,((r0).zwzz).xy).xyzw;r2.x=nativeValue41.x;
vec4 nativeValue42=texture(C_t1_s4,((r2).xyxx).xy).xyzw;r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=sourceMax((v7).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue43.z;
vec4 nativeValue44=log2((r0).zzzz);r0.z=nativeValue44.z;
vec4 nativeValue45=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue45.z;
vec4 nativeValue46=exp2((r0).zzzz);r0.z=nativeValue46.z;
vec4 nativeValue47=(-((r0).zzzz))+((r2).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=(-((r0).xxzx))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r0.xz=nativeValue48.xz;
vec4 nativeValue49=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue49.z;
vec4 nativeValue50=((r2).xyzx)/((r0).zzzz);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=sourceMax((r2).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)*((C_cb0[11]).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).xyzx)*((v7).wwww);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r0).yyyy)*((r1).xyzw);r1.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).xxxx)*((r1).wwww);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue59.x;
vec4 nativeValue60=sqrt((r1).xxxx);r1.x=nativeValue60.x;
vec4 nativeValue61=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue61.y;
vec4 nativeValue62=sourceSat(fma((r1).xxxx,(C_cb0[123]).xxxx,(C_cb0[123]).yyyy));r1.x=nativeValue62.x;
vec4 nativeValue63=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue63.y;
vec4 nativeValue64=sqrt((r1).yyyy);r3.z=nativeValue64.z;
vec4 nativeValue65=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue65.y;
vec4 nativeValue66=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=texture(C_t11_s1,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=texture(C_t13_s1,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue77.xyz;
vec4 nativeValue78=(r0).xxxx;o0.w=nativeValue78.w;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
