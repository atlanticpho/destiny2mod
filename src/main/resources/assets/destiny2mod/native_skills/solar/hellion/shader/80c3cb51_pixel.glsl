#version 430
uniform vec4 C_cb0[107];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue8.y;
vec4 nativeValue9=sourceSat(fma((r0).xxxx,(C_cb0[17]).zzzz,(C_cb0[17]).wwww));r0.x=nativeValue9.x;
vec4 nativeValue10=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=(-((r0).xxxx))+((r0).yyyy);r0.x=nativeValue11.x;
vec4 nativeValue12=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue12.x;
vec4 nativeValue13=texture(C_t0_s1,((v0).xyxx).xy).zxyw;r0.yz=nativeValue13.yz;
vec4 nativeValue14=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue14.yz;
vec4 nativeValue15=fma((r0).yyzy,(v3).wwww,(v0).xxyx);r0.yz=nativeValue15.yz;
vec4 nativeValue16=fma((r0).yyzy,(C_cb0[12]).xxyx,(C_cb0[12]).zzwz);r0.yz=nativeValue16.yz;
vec4 nativeValue17=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*((r0).xxxx);r0.y=nativeValue18.y;
vec4 nativeValue19=log2((r0).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=((r0).xxxx)*((C_cb0[99]).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=exp2((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(fma((r0).xxxx,(C_cb0[104]).xxxx,(r0).yyyy));r0.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).xxxx,(C_cb0[105]).xxxx,-((r0).xxxx));r0.y=nativeValue23.y;
vec4 nativeValue24=mix((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((v6).xxxx),uvec4(0u)));r0.y=nativeValue24.y;
vec4 nativeValue25=((r0).yyyy)+((r0).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=sourceSat((r0).xxxx);r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(((r0).xxxx)*((v4).yyyy));r0.x=nativeValue27.x;
vec4 nativeValue28=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e884f09u,0x3df74eecu)),(C_cb0[106]).xxyz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r0).xxxx)*((r0).yzwy);r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x40800000u,0x40800000u,0x40800000u)));r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue40.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue41=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue41.x;
vec4 nativeValue42=sqrt((r1).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue43.x;
vec4 nativeValue44=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue44.x;
vec4 nativeValue45=sqrt((r1).xxxx);r1.z=nativeValue45.z;
vec4 nativeValue46=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue46.xy;
vec4 nativeValue47=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue47.z;
vec4 nativeValue48=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue48.w;
vec4 nativeValue49=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue49.xy;
vec4 nativeValue50=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue50.xy;
vec4 nativeValue51=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue51.x;
vec4 nativeValue52=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue52.x;
vec4 nativeValue53=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue54.zw;
vec4 nativeValue55=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue55.x;
vec4 nativeValue56=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue56.x;
vec4 nativeValue57=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue57.x;
vec4 nativeValue58=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue58.x;
vec4 nativeValue59=sourceSat(((r1).xxxx)+((r1).xxxx));r1.x=nativeValue59.x;
vec4 nativeValue60=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue60.x;
vec4 nativeValue61=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue64.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xy=(Native_TEXCOORD4).xy;v5.xyzw=(gl_FragCoord).xyzw;v6.x=(uintBitsToFloat(uvec4(gl_FrontFacing?0xffffffffu:0u))).x;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
