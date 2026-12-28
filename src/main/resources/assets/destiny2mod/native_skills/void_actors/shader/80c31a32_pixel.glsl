#version 430
uniform vec4 C_cb0[106];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s3;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0x3ba3d708u,0xbd9fbe77u,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue5.zw;
vec4 nativeValue6=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue6.xy;
vec4 nativeValue7=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue7.zw;
vec4 nativeValue8=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue8.xy;
vec4 nativeValue9=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue9.z;
vec4 nativeValue10=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue12.z;
vec4 nativeValue13=texture(C_t0_s1,((v0).xyxx).xy).yzwx;r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e645a1du,0x3e645a1du,0x3e645a1du,0x3e645a1du)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r1.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(fma((r0).wwww,(v3).zzzz,uintBitsToFloat(uvec4(0xbea4dd2fu,0xbea4dd2fu,0xbea4dd2fu,0xbea4dd2fu))));r0.w=nativeValue15.w;
vec4 nativeValue16=sourceSat(((r0).zzzz)/((r1).xxxx));r0.z=nativeValue16.z;
vec4 nativeValue17=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)+((v3).xxxx);r0.y=nativeValue18.y;
vec4 nativeValue19=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceMax((v3).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.x=nativeValue20.x;
vec4 nativeValue21=log2((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue22.x;
vec4 nativeValue23=exp2((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=(-((r0).xxxx))+((r1).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=(-((r0).xxzx))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r0.xz=nativeValue25.xz;
vec4 nativeValue26=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.x=nativeValue26.x;
vec4 nativeValue27=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).wwww)*((r1).xyzx);r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=sourceSat(((r0).wwww)*((v0).zzzz));r4.w=nativeValue30.w;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan((r3).xyxz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x358637bdu))))*0xffffffffu);r0.xyw=nativeValue31.xyw;
vec4 nativeValue32=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue33.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue34=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue34.x;
vec4 nativeValue35=sqrt((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=sqrt((r0).xxxx);r2.z=nativeValue38.z;
vec4 nativeValue39=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue39.x;
vec4 nativeValue40=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue41.y;
vec4 nativeValue42=fma((r0).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=((r1).xyzx)*(uintBitsToFloat(uvec4(0x40037a4fu,0x3fd13405u,0x41266afdu,0x00000000u)));r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.y=nativeValue44.y;
vec4 nativeValue45=fma((r1).xyzx,uintBitsToFloat(uvec4(0x40037a4fu,0x3fd13405u,0x41266afdu,0x00000000u)),-((r0).yyyy));r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r0).yyyy);r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue47.y;
vec4 nativeValue48=inversesqrt((r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)*((v1).xyzx);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue50.y;
vec4 nativeValue51=inversesqrt((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*((v2).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue53.y;
vec4 nativeValue54=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue54.y;
vec4 nativeValue55=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue55.y;
vec4 nativeValue56=log2((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=((r0).yyyy)*((C_cb0[104]).xxxx);r0.y=nativeValue57.y;
vec4 nativeValue58=exp2((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue59.w;
vec4 nativeValue60=fma((C_cb0[105]).xxxx,(r0).wwww,(r0).yyyy);r0.y=nativeValue60.y;
vec4 nativeValue61=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue61.y;
vec4 nativeValue62=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xbff5a861u,0xbff5a861u,0xbff5a861u,0xbff5a861u)),uintBitsToFloat(uvec4(0x3ff5a861u,0x3ff5a861u,0x3ff5a861u,0x3ff5a861u))));r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbdd16766u,0x3cc7f77bu,0x3e7995abu,0x00000000u)),(C_cb0[101]).xyzw);r1.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r1).xyzw)*((r4).xyzw);r1.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r0).xxxx)*((r1).wwww);r0.x=nativeValue65.x;
vec4 nativeValue66=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue69.x;
vec4 nativeValue70=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue71.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
