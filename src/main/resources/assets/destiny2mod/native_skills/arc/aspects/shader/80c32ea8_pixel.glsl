#version 430
uniform vec4 C_cb0[134];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(v6).yyyy,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue4.xy;
vec4 nativeValue5=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0d55556u,0xc0d55556u,0xc0d55556u,0xc0d55556u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue7.x;
vec4 nativeValue8=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=log2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((v6).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=exp2((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue12.yz;
vec4 nativeValue13=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue13.y;
vec4 nativeValue14=sqrt((r0).yyyy);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((C_cb0[115]).xxxx);r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(fma((r0).xxxx,(C_cb0[116]).xxxx,(r0).yyyy));r0.x=nativeValue18.x;
vec4 nativeValue19=fma((v0).xxyx,(v5).xxyx,(v5).zzwz);r0.yz=nativeValue19.yz;
vec4 nativeValue20=texture(C_t0_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue20.yz;
vec4 nativeValue21=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue21.yz;
vec4 nativeValue22=fma((r0).yyzy,(C_cb0[98]).xxxx,(v0).xxyx);r0.yz=nativeValue22.yz;
vec4 nativeValue23=((r0).yzyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue23.xy;
vec4 nativeValue24=fma((r0).yyzy,(C_cb0[0]).xxyx,(C_cb0[0]).zzwz);r0.yz=nativeValue24.yz;
vec4 nativeValue25=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u))));r0.y=nativeValue26.y;
vec4 nativeValue27=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.z=nativeValue27.z;
vec4 nativeValue28=sqrt((r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc08c59d3u,0xc08c59d3u,0xc08c59d3u,0xc08c59d3u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue29.z;
vec4 nativeValue30=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=fma((r0).yyyy,(C_cb0[117]).xxxx,(r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=sourceSat(((r0).xxxx)*((v7).yyyy));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue34.z;
vec4 nativeValue35=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue36.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue37=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbe8dd2f2u,0xbe8dd2f2u,0xbe8dd2f2u,0xbe8dd2f2u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue37.z;
vec4 nativeValue38=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbe189375u,0xbe189375u,0xbe189375u,0xbe189375u)),(v0).wwww);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3e9db22du,0x3e9db22du,0x3e9db22du,0x3e9db22du)));r0.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue40.zw;
vec4 nativeValue41=((v8).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue41.xy;
vec4 nativeValue42=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue42.xy;
vec4 nativeValue43=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue43.xy;
vec4 nativeValue44=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=(-((r0).xxxx))+((r0).wwww);r0.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(((r0).xxxx)/((r0).zzzz));r0.x=nativeValue48.x;
vec4 nativeValue49=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue49.x;
vec4 nativeValue50=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue50.x;
vec4 nativeValue51=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue51.x;
vec4 nativeValue52=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue52.y;
vec4 nativeValue53=sqrt((r0).yyyy);r0.y=nativeValue53.y;
vec4 nativeValue54=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue54.z;
vec4 nativeValue55=sourceSat(fma((r0).yyyy,(C_cb0[133]).xxxx,(C_cb0[133]).yyyy));r0.y=nativeValue55.y;
vec4 nativeValue56=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue56.z;
vec4 nativeValue57=sqrt((r0).zzzz);r2.z=nativeValue57.z;
vec4 nativeValue58=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue58.z;
vec4 nativeValue59=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r1).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r1.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r0).zzzz,(r1).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r1.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r0.z=nativeValue62.z;
vec4 nativeValue63=((r0).zzzz)*((C_cb8[7]).xyzx);r3.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r1).wwww)*((r3).xyzx);r3.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3f15b910u,0x402aa5f9u,0x40a00000u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r0).yyyy,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r2).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=fma((r2).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue73.xyz;
vec4 nativeValue74=(r0).xxxx;o0.w=nativeValue74.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xy=(Native_TEXCOORD7).xy;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
