#version 430
uniform vec4 C_cb0[5];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=fract((r0).zzzz);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue14.x;
vec4 nativeValue15=sqrt((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue16.x;
vec4 nativeValue17=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=fma((r1).xxyx,(v6).xxyx,(v6).zzwz);r0.yz=nativeValue19.yz;
vec4 nativeValue20=fma((r1).xyxx,(v5).xyxx,(v5).zwzz);r1.xy=nativeValue20.xy;
vec4 nativeValue21=texture(C_t0_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue21.w;
vec4 nativeValue22=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue22.y;
vec4 nativeValue23=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=((r0).wwww)*((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue25.x;
vec4 nativeValue26=sourceSat((r0).xxxx);r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue27.x;
vec4 nativeValue28=fma((C_cb0[4]).xxyz,(r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3f7ffffcu,0x3f1e0ee5u,0x3e7fffefu)));r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).xxxx)*((r0).yzwy);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x42700000u,0x42700000u,0x42700000u)));r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue39.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue40=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue40.x;
vec4 nativeValue41=sqrt((r1).xxxx);r1.x=nativeValue41.x;
vec4 nativeValue42=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue42.x;
vec4 nativeValue43=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue43.x;
vec4 nativeValue44=sqrt((r1).xxxx);r1.z=nativeValue44.z;
vec4 nativeValue45=((v8).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue45.xy;
vec4 nativeValue46=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue46.z;
vec4 nativeValue47=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue47.w;
vec4 nativeValue48=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue48.xy;
vec4 nativeValue49=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue49.xy;
vec4 nativeValue50=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue50.x;
vec4 nativeValue51=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue51.x;
vec4 nativeValue52=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue52.x;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue53.zw;
vec4 nativeValue54=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue54.x;
vec4 nativeValue55=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue55.x;
vec4 nativeValue56=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue56.x;
vec4 nativeValue57=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue57.x;
vec4 nativeValue58=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x40555555u,0x40555555u,0x40555555u,0x40555555u))));r1.x=nativeValue58.x;
vec4 nativeValue59=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue59.x;
vec4 nativeValue60=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue60.x;
vec4 nativeValue61=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue63.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD8).w;v2.xyz=(Native_TEXCOORD2).xyz;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
