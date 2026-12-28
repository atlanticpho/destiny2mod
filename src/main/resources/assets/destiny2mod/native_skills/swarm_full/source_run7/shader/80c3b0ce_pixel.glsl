#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s2;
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
vec4 r0,r1,r2;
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
vec4 nativeValue10=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40aa3676u,0x40aa3676u,0x40aa3676u,0x40aa3676u)));r0.x=nativeValue10.x;
vec4 nativeValue11=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=((r0).xxxx)*((r0).wwww);r0.x=nativeValue12.x;
vec4 nativeValue13=((v0).xxyx)+((v0).xxyx);r0.yz=nativeValue13.yz;
vec4 nativeValue14=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue14.y;
vec4 nativeValue15=texture(C_t1_s1,((v0).xyxx).xy).yzxw;r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(((r0).xxxx)*((v5).wwww));r0.x=nativeValue18.x;
vec4 nativeValue19=texture(C_t2_s1,((v0).xyxx).xy).zxyw;r0.yz=nativeValue19.yz;
vec4 nativeValue20=fma((r0).yyzy,(v5).xxxx,(v0).xxyx);r0.yz=nativeValue20.yz;
vec4 nativeValue21=fma((v5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)),(r0).yyzy);r0.yz=nativeValue21.yz;
vec4 nativeValue22=fma((r0).yyzy,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue22.yz;
vec4 nativeValue23=texture(C_t2_s1,((r0).yzyy).xy).zxyw;r0.y=nativeValue23.y;
vec4 nativeValue24=((v6).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue24.xy;
vec4 nativeValue25=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue25.xy;
vec4 nativeValue26=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue26.xy;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue27.zw;
vec4 nativeValue28=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue29.w;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(((r0).wwww)/((v5).zzzz));r0.w=nativeValue32.w;
vec4 nativeValue33=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue33.z;
vec4 nativeValue34=texture(C_t3_s2,((r0).yzyy).xy).xyzw;r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=sourceMax((v5).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue36.z;
vec4 nativeValue37=log2((r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue38.z;
vec4 nativeValue39=exp2((r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=(-((r0).zzzz))+((r1).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue41.z;
vec4 nativeValue42=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue42.z;
vec4 nativeValue43=((r1).xyzx)/((r0).zzzz);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r0).xxxx)*((r1).xyzx);r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan((r2).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue49.y;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue50.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue51.x;
vec4 nativeValue52=(v1).wwww;r2.yz=nativeValue52.yz;
vec4 nativeValue53=((r1).xxyz)*((r2).xxyz);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=(v1).wwww;r1.x=nativeValue54.x;
vec4 nativeValue55=(C_cb13[1]).wwww;r1.yz=nativeValue55.yz;
vec4 nativeValue56=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyyy)*((C_cb13[1]).xxxx);r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).zzzw)*((C_cb8[7]).yyyz);r0.zw=nativeValue59.zw;
vec4 nativeValue60=((r0).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x3d8d794au,0x3d8d794au,0x00000000u)));r1.yz=nativeValue60.yz;
vec4 nativeValue61=((r0).yyyy)*((C_cb8[7]).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue63.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD6).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
