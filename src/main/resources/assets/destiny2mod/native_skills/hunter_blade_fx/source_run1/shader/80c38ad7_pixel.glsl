#version 430
uniform vec4 C_cb0[102];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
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
vec4 nativeValue0=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=log2((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue3.x;
vec4 nativeValue4=exp2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbdcfdf3bu,0xbdcfdf3bu,0xbdcfdf3bu,0xbdcfdf3bu)),(v0).wwww);r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3dcfdf3bu,0x3dcfdf3bu,0x3dcfdf3bu,0x3dcfdf3bu)));r0.y=nativeValue6.y;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue7.zw;
vec4 nativeValue8=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue8.xy;
vec4 nativeValue9=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue9.zw;
vec4 nativeValue10=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue10.xy;
vec4 nativeValue11=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue11.z;
vec4 nativeValue12=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue12.z;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=(-((r0).yyyy))+((r0).zzzz);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3cb43954u,0x3cb43954u,0x3cb43954u,0x3cb43954u)),uintBitsToFloat(uvec4(0x3dfd8adbu,0x3dfd8adbu,0x3dfd8adbu,0x3dfd8adbu)));r0.z=nativeValue15.z;
vec4 nativeValue16=sourceSat(((r0).xxxx)*((v5).zzzz));r0.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(((r0).yyyy)/((r0).zzzz));r0.y=nativeValue17.y;
vec4 nativeValue18=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).yyyy)+((v4).wwww);r1.y=nativeValue19.y;
vec4 nativeValue20=texture(C_t0_s2,((v0).xyxx).xy).xyzw;r1.x=nativeValue20.x;
vec4 nativeValue21=texture(C_t1_s3,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceMax((v5).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue22.z;
vec4 nativeValue23=log2((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue24.z;
vec4 nativeValue25=exp2((r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=(-((r0).zzzz))+((r1).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=(-((r0).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue27.yz;
vec4 nativeValue28=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue28.z;
vec4 nativeValue29=((r1).xyzx)/((r0).zzzz);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r0).xxxx)*((r1).xyzx);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r1).xyzx)*(uintBitsToFloat(uvec4(0x43fa0000u,0x430fb872u,0x42146d91u,0x00000000u)));r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r3).xxyz,uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.xzw=nativeValue34.xzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue36.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue37=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue37.x;
vec4 nativeValue38=sqrt((r0).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue39.x;
vec4 nativeValue40=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=sqrt((r0).xxxx);r2.z=nativeValue41.z;
vec4 nativeValue42=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue42.x;
vec4 nativeValue43=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue44.z;
vec4 nativeValue45=fma((r0).xxxx,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue45.x;
vec4 nativeValue46=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue46.z;
vec4 nativeValue47=inversesqrt((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((v1).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue49.z;
vec4 nativeValue50=inversesqrt((r0).zzzz);r0.z=nativeValue50.z;
vec4 nativeValue51=((r0).zzzz)*((v2).xyzx);r3.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue52.z;
vec4 nativeValue53=sourceMin(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue53.z;
vec4 nativeValue54=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue54.z;
vec4 nativeValue55=fma(-((r0).zzzz),(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue55.z;
vec4 nativeValue56=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0xc080d9b6u,0xc080d9b6u,0xc080d9b6u,0xc080d9b6u)),uintBitsToFloat(uvec4(0x404ac8e7u,0x404ac8e7u,0x404ac8e7u,0x404ac8e7u))));r0.z=nativeValue56.z;
vec4 nativeValue57=(-((r0).zzzz))+((C_cb0[101]).xyzw);r2.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r0).xxxx)*((r1).wwww);r0.x=nativeValue59.x;
vec4 nativeValue60=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue65.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
