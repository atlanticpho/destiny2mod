#version 430
uniform vec4 C_cb0[110];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xywz;r0.xz=nativeValue5.xz;
vec4 nativeValue6=sourceSat(((r0).zzzz)*((v3).zzzz));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue7.zw;
vec4 nativeValue8=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue8.xy;
vec4 nativeValue9=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue9.xy;
vec4 nativeValue10=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue10.xy;
vec4 nativeValue11=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue11.w;
vec4 nativeValue12=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue12.w;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u))));r0.w=nativeValue15.w;
vec4 nativeValue16=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=((r0).wwww)+((v3).xxxx);r0.y=nativeValue17.y;
vec4 nativeValue18=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue18.w;
vec4 nativeValue19=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r1).xyzx)+(uintBitsToFloat(uvec4(0xbd76fedfu,0xbd76fedfu,0xbd76fedfu,0x00000000u)));r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f8836c4u,0x3f8836c4u,0x3f8836c4u,0x00000000u)));r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r0).zzzz)*((r1).xyzx);r3.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r1).xyzx)+((r1).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=sourceSat(((r0).zzzz)*((v0).zzzz));r1.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue28.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue29=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue29.x;
vec4 nativeValue30=sqrt((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue31.x;
vec4 nativeValue32=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue32.x;
vec4 nativeValue33=sqrt((r0).xxxx);r2.z=nativeValue33.z;
vec4 nativeValue34=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue34.x;
vec4 nativeValue35=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue36.y;
vec4 nativeValue37=fma((r0).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue38.y;
vec4 nativeValue39=inversesqrt((r0).yyyy);r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*((v1).xyzx);r2.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue41.y;
vec4 nativeValue42=inversesqrt((r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).yyyy)*((v2).xyzx);r3.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue44.y;
vec4 nativeValue45=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue46.y;
vec4 nativeValue47=fma(-((r0).yyyy),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue47.y;
vec4 nativeValue48=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc179ce09u,0xc179ce09u,0xc179ce09u,0xc179ce09u)),uintBitsToFloat(uvec4(0x4179ce09u,0x4179ce09u,0x4179ce09u,0x4179ce09u)));r0.y=nativeValue48.y;
vec4 nativeValue49=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue49.y;
vec4 nativeValue50=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbe3ef1feu,0xbe1fb3fau,0xbebf6556u,0x00000000u)),(C_cb0[109]).xyzw);r2.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r0).xxxx)*((r1).wwww);r0.x=nativeValue52.x;
vec4 nativeValue53=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r0).wwww)*((r0).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue58.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
