#version 430
uniform vec4 C_cb0[121];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=log2((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue3.x;
vec4 nativeValue4=exp2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f26c8b4u,0x3efd14e3u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f2119ceu,0x3eac985fu,0x00000000u)));r0.yz=nativeValue5.yz;
vec4 nativeValue6=sourceSat(fma((r0).xxxx,(v8).yyyy,(v8).xxxx));r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)),(v0).wwww);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r0.y=nativeValue8.y;
vec4 nativeValue9=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue9.zw;
vec4 nativeValue10=((v9).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue10.xy;
vec4 nativeValue11=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue11.xy;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue12.xy;
vec4 nativeValue13=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue14.w;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue16.z;
vec4 nativeValue17=sourceSat(((r0).zzzz)/((r0).yyyy));r0.y=nativeValue17.y;
vec4 nativeValue18=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).yyyy)+((v7).zzzz);r1.y=nativeValue19.y;
vec4 nativeValue20=fma((v0).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue20.zw;
vec4 nativeValue21=texture(C_t0_s2,((r0).zwzz).xy).xyzw;r1.x=nativeValue21.x;
vec4 nativeValue22=texture(C_t1_s3,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=sourceMax((v7).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue23.z;
vec4 nativeValue24=log2((r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue25.z;
vec4 nativeValue26=exp2((r0).zzzz);r0.z=nativeValue26.z;
vec4 nativeValue27=(-((r0).zzzz))+((r1).xyzx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=(-((r0).yyzy))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue28.yz;
vec4 nativeValue29=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue29.z;
vec4 nativeValue30=((r1).xyzx)/((r0).zzzz);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).xxxx)*((r1).xyzx);r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r1).xyzx)*((v5).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r1).xyzx)*((v8).zzzz);r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((r3).xxyz,uintBitsToFloat(uvec4(0x358637bdu,0x00000000u,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.xzw=nativeValue36.xzw;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue38.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue39=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue39.x;
vec4 nativeValue40=sqrt((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=sqrt((r0).xxxx);r2.z=nativeValue43.z;
vec4 nativeValue44=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue44.x;
vec4 nativeValue45=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue45.z;
vec4 nativeValue46=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue46.z;
vec4 nativeValue47=fma((r0).xxxx,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue47.x;
vec4 nativeValue48=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue48.z;
vec4 nativeValue49=inversesqrt((r0).zzzz);r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)*((v1).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue51.z;
vec4 nativeValue52=inversesqrt((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)*((v2).xyzx);r3.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue54.z;
vec4 nativeValue55=sourceMin(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue55.z;
vec4 nativeValue56=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue56.z;
vec4 nativeValue57=log2((r0).zzzz);r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).zzzz)*((C_cb0[119]).xxxx);r0.z=nativeValue58.z;
vec4 nativeValue59=exp2((r0).zzzz);r0.z=nativeValue59.z;
vec4 nativeValue60=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue60.w;
vec4 nativeValue61=fma((C_cb0[120]).xxxx,(r0).wwww,(r0).zzzz);r0.z=nativeValue61.z;
vec4 nativeValue62=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue62.z;
vec4 nativeValue63=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf9ffd72u,0xbf9ffd72u,0xbf9ffd72u,0xbf9ffd72u)),uintBitsToFloat(uvec4(0x3f9ffd72u,0x3f9ffd72u,0x3f9ffd72u,0x3f9ffd72u))));r0.z=nativeValue63.z;
vec4 nativeValue64=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue64.z;
vec4 nativeValue65=((r0).zzzz)*((r1).xyzw);r1.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r0).xxxx)*((r1).wwww);r0.x=nativeValue66.x;
vec4 nativeValue67=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue70.x;
vec4 nativeValue71=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue72.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyz=(Native_TEXCOORD8).xyz;v9.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
