#version 430
uniform vec4 C_cb0[132];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbe6353f8u,0xbf000000u)));r0.xyzw=nativeValue0.xyzw;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r1.x=nativeValue1.x;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r1.y=nativeValue2.y;
vec4 nativeValue3=((r1).xxxx)/((r1).yyyy);r1.x=nativeValue3.x;
vec4 nativeValue4=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xxyx))*0xffffffffu);r1.yz=nativeValue5.yz;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue6.xy;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).yyzy)))+(floatBitsToUint((r2).xxyx)));r1.yz=nativeValue7.yz;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).yyzy))));r1.yz=nativeValue8.yz;
vec4 nativeValue9=fma((r1).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.x=nativeValue9.x;
vec4 nativeValue10=((r1).xxxx)*((r1).yyyy);r1.x=nativeValue10.x;
vec4 nativeValue11=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r1.x=nativeValue11.x;
vec4 nativeValue12=fract((r1).xxxx);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.x=nativeValue14.x;
vec4 nativeValue15=sqrt((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc111745du,0xc111745du,0xc111745du,0xc111745du)),uintBitsToFloat(uvec4(0x4028253eu,0x4028253eu,0x4028253eu,0x4028253eu))));r0.x=nativeValue16.x;
vec4 nativeValue17=fma((r1).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue17.yz;
vec4 nativeValue18=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue18.y;
vec4 nativeValue19=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u))));r0.y=nativeValue19.y;
vec4 nativeValue20=((v0).xxxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0x3f800000u)));r0.zw=nativeValue20.zw;
vec4 nativeValue21=texture(C_t0_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue21.z;
vec4 nativeValue22=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f8147aeu,0x3f8147aeu,0x3f8147aeu,0x3f8147aeu)),uintBitsToFloat(uvec4(0xbc03126fu,0xbc03126fu,0xbc03126fu,0xbc03126fu))));r0.z=nativeValue22.z;
vec4 nativeValue23=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue23.y;
vec4 nativeValue24=(-((C_cb0[106]).wwww))+((C_cb0[107]).wwww);r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).xxxx,(r0).zzzz,(C_cb0[106]).wwww);r0.x=nativeValue25.x;
vec4 nativeValue26=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue27.x;
vec4 nativeValue28=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue28.y;
vec4 nativeValue29=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue30.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue31=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbee353f8u,0xbf0872b0u,0x00000000u)));r0.yz=nativeValue31.yz;
vec4 nativeValue32=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue32.y;
vec4 nativeValue33=sqrt((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x405286beu,0x405286beu,0x405286beu,0x405286beu)),uintBitsToFloat(uvec4(0xc01286beu,0xc01286beu,0xc01286beu,0xc01286beu))));r0.y=nativeValue34.y;
vec4 nativeValue35=((C_cb0[10]).xyzx)+(-((C_cb0[11]).xyzx));r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r0).yyyy,(r1).xxyz,(C_cb0[11]).xxyz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)*((C_cb0[16]).wwww);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue44.x;
vec4 nativeValue45=sqrt((r1).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue46.y;
vec4 nativeValue47=sourceSat(fma((r1).xxxx,(C_cb0[131]).xxxx,(C_cb0[131]).yyyy));r1.x=nativeValue47.x;
vec4 nativeValue48=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue48.y;
vec4 nativeValue49=sqrt((r1).yyyy);r2.z=nativeValue49.z;
vec4 nativeValue50=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue50.xy;
vec4 nativeValue51=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue51.y;
vec4 nativeValue52=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue58.yz;
vec4 nativeValue59=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue59.xy;
vec4 nativeValue60=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue65.zw;
vec4 nativeValue66=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue66.x;
vec4 nativeValue67=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue67.x;
vec4 nativeValue68=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue68.x;
vec4 nativeValue69=sourceSat(((r1).xxxx)+(-((v0).wwww)));r1.x=nativeValue69.x;
vec4 nativeValue70=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue70.x;
vec4 nativeValue71=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue71.x;
vec4 nativeValue72=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue72.x;
vec4 nativeValue73=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue73.xyz;
vec4 nativeValue74=(r0).xxxx;o0.w=nativeValue74.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
