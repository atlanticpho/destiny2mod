#version 430
uniform vec4 C_cb0[104];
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
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v7).yyyy,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v7).yyyy,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue6.z;
vec4 nativeValue7=inversesqrt((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue9.z;
vec4 nativeValue10=inversesqrt((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((v2).xyzx);r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue12.z;
vec4 nativeValue13=vec4(dot(((r0).zzzz).xy,((r0).zzzz).xy));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue14.zw;
vec4 nativeValue15=((v9).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue15.xy;
vec4 nativeValue16=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue16.xy;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue17.xy;
vec4 nativeValue18=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue18.x;
vec4 nativeValue19=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue19.x;
vec4 nativeValue20=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue20.x;
vec4 nativeValue21=((r1).xxxx)+(-((v0).wwww));r1.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma(-((r1).yyyy),abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r1.y=nativeValue22.y;
vec4 nativeValue23=sourceMin(abs((r0).zzzz),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue23.z;
vec4 nativeValue24=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=fma(-((r0).zzzz),(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue25.z;
vec4 nativeValue26=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc0d97716u,0xc0d97716u,0xc0d97716u,0xc0d97716u)),uintBitsToFloat(uvec4(0x40d97716u,0x40d97716u,0x40d97716u,0x40d97716u)));r0.z=nativeValue26.z;
vec4 nativeValue27=sourceMin((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue27.zw;
vec4 nativeValue28=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbd103969u,0xbe80d003u,0x00000000u,0x00000000u)),(C_cb0[103]).xyzw);r3.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=((r1).yyyy)*((r0).wwww);r0.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)),(v0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=(-((r0).wwww))+((r1).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue32.x;
vec4 nativeValue33=sourceSat(((r0).zzzz)*((v8).yyyy));r0.z=nativeValue33.z;
vec4 nativeValue34=sourceSat(((r0).wwww)/((r1).xxxx));r0.w=nativeValue34.w;
vec4 nativeValue35=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)+((v7).zzzz);r0.y=nativeValue36.y;
vec4 nativeValue37=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=sourceMax((v7).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.x=nativeValue38.x;
vec4 nativeValue39=log2((r0).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue40.x;
vec4 nativeValue41=exp2((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=(-((r0).xxxx))+((r1).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=(-((r0).xxxw))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3f800000u)));r0.xw=nativeValue43.xw;
vec4 nativeValue44=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.x=nativeValue44.x;
vec4 nativeValue45=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).zzzz)*((r1).xyzx);r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r1).xyzx)*((v5).xyzx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r1).xyzx)*((v8).zzzz);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=sourceSat(((r0).zzzz)*((v0).zzzz));r1.w=nativeValue50.w;
vec4 nativeValue51=((r3).xyzw)*((r1).xyzw);r1.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan((r4).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue54.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue55=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue55.x;
vec4 nativeValue56=sqrt((r0).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue57.x;
vec4 nativeValue58=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue58.x;
vec4 nativeValue59=sqrt((r0).xxxx);r2.z=nativeValue59.z;
vec4 nativeValue60=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue60.x;
vec4 nativeValue61=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r0).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)*((r1).wwww);r0.x=nativeValue64.x;
vec4 nativeValue65=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r0).wwww)*((r0).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue70.w;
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
