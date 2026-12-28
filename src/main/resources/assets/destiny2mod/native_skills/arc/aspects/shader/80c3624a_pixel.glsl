#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=texture(C_t0_s2,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(fma((r0).xxxx,(C_cb0[116]).xxxx,uintBitsToFloat(uvec4(0xbc23d70au,0xbc23d70au,0xbc23d70au,0xbc23d70au))));r0.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue5.y;
vec4 nativeValue6=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue6.w;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue7=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue7.x;
vec4 nativeValue8=inversesqrt((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue9.xyz;
vec4 nativeValue10=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue10.w;
vec4 nativeValue11=inversesqrt((r0).wwww);r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue12.xyz;
vec4 nativeValue13=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue13.x;
vec4 nativeValue14=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue14.x;
vec4 nativeValue15=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue15.x;
vec4 nativeValue16=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue16.x;
vec4 nativeValue17=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xbfe8b4c8u,0xbfe8b4c8u,0xbfe8b4c8u,0xbfe8b4c8u)),uintBitsToFloat(uvec4(0x3fae8790u,0x3fae8790u,0x3fae8790u,0x3fae8790u))));r0.x=nativeValue17.x;
vec4 nativeValue18=(-((r0).xxxx))+((C_cb0[106]).xyzw);r0.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((v1).wwww)*(uintBitsToFloat(uvec4(0x3dedf8b1u,0x3f087ffeu,0x3f800000u,0x00000000u)));r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue21.x;
vec4 nativeValue22=sqrt((r1).xxxx);r1.x=nativeValue22.x;
vec4 nativeValue23=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue23.x;
vec4 nativeValue24=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue24.x;
vec4 nativeValue25=sqrt((r1).xxxx);r1.z=nativeValue25.z;
vec4 nativeValue26=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue26.xy;
vec4 nativeValue27=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue27.z;
vec4 nativeValue28=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue28.w;
vec4 nativeValue29=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue29.xy;
vec4 nativeValue30=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue30.xy;
vec4 nativeValue31=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue31.x;
vec4 nativeValue32=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue32.x;
vec4 nativeValue33=((r0).wwww)*((r1).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue37.zw;
vec4 nativeValue38=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue38.x;
vec4 nativeValue39=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=sourceSat(((r1).xxxx)+(-((v0).wwww)));r1.x=nativeValue41.x;
vec4 nativeValue42=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue42.x;
vec4 nativeValue43=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue43.x;
vec4 nativeValue44=((r0).wwww)*((r1).xxxx);r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue46.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
