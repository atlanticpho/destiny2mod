#version 430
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v9).zzzz,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v9).zzzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue6.z;
vec4 nativeValue7=inversesqrt((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue9.z;
vec4 nativeValue10=inversesqrt((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((v2).xyzx);r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue13.w;
vec4 nativeValue14=sourceMin(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=fma(-((r0).zzzz),(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue16.z;
vec4 nativeValue17=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc099cf27u,0xc099cf27u,0xc099cf27u,0xc099cf27u)),uintBitsToFloat(uvec4(0x4099cf27u,0x4099cf27u,0x4099cf27u,0x4099cf27u)));r0.z=nativeValue17.z;
vec4 nativeValue18=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue18.z;
vec4 nativeValue19=fma((v5).xyzw,(r0).zzzz,(v6).xyzw);r1.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc7c012u,0x3fc7c012u,0x3fc7c012u,0x3fc7c012u)),uintBitsToFloat(uvec4(0xbe86644eu,0xbe86644eu,0xbe86644eu,0xbe86644eu))));r0.z=nativeValue20.z;
vec4 nativeValue21=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e947ae1u,0x3e947ae1u,0x3e947ae1u,0x3e947ae1u)),(v0).wwww);r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)+(uintBitsToFloat(uvec4(0x3db43958u,0x3db43958u,0x3db43958u,0x3db43958u)));r0.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue23.zw;
vec4 nativeValue24=((v11).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue24.xy;
vec4 nativeValue25=((r3).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue25.xy;
vec4 nativeValue26=intBitsToFloat(sourceFtoi((r4).xyxx));r2.xy=nativeValue26.xy;
vec4 nativeValue27=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r2.x=nativeValue27.x;
vec4 nativeValue28=fma((r2).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r2.x=nativeValue28.x;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).xxxx);r2.x=nativeValue29.x;
vec4 nativeValue30=(-((r0).wwww))+((r2).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f66a7f0u,0x3f66a7f0u,0x3f66a7f0u,0x3f66a7f0u)),uintBitsToFloat(uvec4(0x3dcac083u,0x3dcac083u,0x3dcac083u,0x3dcac083u)));r2.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(((r0).zzzz)*((v10).zzzz));r0.z=nativeValue32.z;
vec4 nativeValue33=sourceSat(((r0).wwww)/((r2).xxxx));r0.w=nativeValue33.w;
vec4 nativeValue34=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)+((v9).wwww);r0.y=nativeValue35.y;
vec4 nativeValue36=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceMax((v10).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.x=nativeValue37.x;
vec4 nativeValue38=log2((r0).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue39.x;
vec4 nativeValue40=exp2((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=(-((r0).xxxx))+((r2).xyzx);r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=(-((r0).xxxw))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3f800000u)));r0.xw=nativeValue42.xw;
vec4 nativeValue43=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.x=nativeValue43.x;
vec4 nativeValue44=((r2).xyzx)/((r0).xxxx);r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=sourceMax((r2).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r0).zzzz)*((r2).xyzx);r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r2).xyzx)*((v10).wwww);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceSat(((r0).zzzz)*((v0).zzzz));r2.w=nativeValue48.w;
vec4 nativeValue49=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat(uvec4(lessThan((r4).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue52.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue53=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue53.x;
vec4 nativeValue54=sqrt((r0).xxxx);r0.x=nativeValue54.x;
vec4 nativeValue55=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue55.x;
vec4 nativeValue56=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue56.x;
vec4 nativeValue57=sqrt((r0).xxxx);r3.z=nativeValue57.z;
vec4 nativeValue58=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue58.x;
vec4 nativeValue59=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)*((r1).wwww);r0.x=nativeValue62.x;
vec4 nativeValue63=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).wwww)*((r0).xxxx);r0.x=nativeValue66.x;
vec4 nativeValue67=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue68.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD10;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v11.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
