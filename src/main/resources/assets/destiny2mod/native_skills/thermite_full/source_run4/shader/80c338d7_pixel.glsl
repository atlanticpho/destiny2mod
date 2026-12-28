#version 430
uniform vec4 C_cb0[13];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbd99999au,0xbd99999au,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbd378034u,0xbd378034u,0xbd378034u,0xbd378034u)),(v0).wwww);r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3d378034u,0x3d378034u,0x3d378034u,0x3d378034u)));r0.y=nativeValue9.y;
vec4 nativeValue10=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue10.zw;
vec4 nativeValue11=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue11.xy;
vec4 nativeValue12=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue12.zw;
vec4 nativeValue13=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue13.xy;
vec4 nativeValue14=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue15.z;
vec4 nativeValue16=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue16.z;
vec4 nativeValue17=(-((r0).yyyy))+((r0).zzzz);r0.y=nativeValue17.y;
vec4 nativeValue18=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f3559b4u,0x3f3559b4u,0x3f3559b4u,0x3f3559b4u)),uintBitsToFloat(uvec4(0x3e2c0831u,0x3e2c0831u,0x3e2c0831u,0x3e2c0831u)));r0.z=nativeValue18.z;
vec4 nativeValue19=sourceSat(fma((r0).xxxx,(v5).xxxx,uintBitsToFloat(uvec4(0xbba3d70au,0xbba3d70au,0xbba3d70au,0xbba3d70au))));r0.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(((r0).yyyy)/((r0).zzzz));r0.y=nativeValue20.y;
vec4 nativeValue21=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)+((C_cb0[12]).xxxx);r1.y=nativeValue22.y;
vec4 nativeValue23=fma((v0).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue23.zw;
vec4 nativeValue24=texture(C_t0_s2,((r0).zwzz).xy).xyzw;r1.x=nativeValue24.x;
vec4 nativeValue25=texture(C_t1_s3,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=sourceMax((v4).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue26.z;
vec4 nativeValue27=log2((r0).zzzz);r0.z=nativeValue27.z;
vec4 nativeValue28=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue28.z;
vec4 nativeValue29=exp2((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=(-((r0).zzzz))+((r1).xyzx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=(-((r0).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue31.yz;
vec4 nativeValue32=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue32.z;
vec4 nativeValue33=((r1).xyzx)/((r0).zzzz);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r0).xxxx)*((r1).xyzx);r3.xyz=nativeValue35.xyz;
vec4 nativeValue36=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.z=nativeValue38.z;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue39.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue40=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue40.z;
vec4 nativeValue41=sqrt((r0).zzzz);r0.z=nativeValue41.z;
vec4 nativeValue42=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue42.z;
vec4 nativeValue43=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue43.z;
vec4 nativeValue44=sqrt((r0).zzzz);r2.z=nativeValue44.z;
vec4 nativeValue45=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue45.z;
vec4 nativeValue46=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue47.w;
vec4 nativeValue48=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue51.x;
vec4 nativeValue52=(v5).yyyy;r2.yz=nativeValue52.yz;
vec4 nativeValue53=((r1).xxyz)*((r2).xxyz);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=(v5).yyyy;r1.x=nativeValue54.x;
vec4 nativeValue55=(C_cb13[1]).wwww;r1.yz=nativeValue55.yz;
vec4 nativeValue56=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyyy)*((C_cb13[1]).xxxx);r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).zzzw)*((C_cb8[7]).yyyz);r0.zw=nativeValue59.zw;
vec4 nativeValue60=((r0).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x3e932b77u,0x3d97fd82u,0x00000000u)));r1.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).yyyy)*((C_cb8[7]).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue63.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xy=(Native_TEXCOORD5).xy;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
