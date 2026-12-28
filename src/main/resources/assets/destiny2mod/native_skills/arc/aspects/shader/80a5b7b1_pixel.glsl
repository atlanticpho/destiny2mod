#version 430
uniform vec4 C_cb0[116];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s3;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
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
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xxyx)+(uintBitsToFloat(uvec4(0xbeac8b44u,0x80000000u,0xbf000000u,0x00000000u)));r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=(-(abs((r0).zzzz)))+(abs((r0).yyyy));r0.w=nativeValue1.w;
vec4 nativeValue2=(abs((r0).zzzz))+(abs((r0).yyyy));r1.x=nativeValue2.x;
vec4 nativeValue3=((r0).wwww)/((r1).xxxx);r0.w=nativeValue3.w;
vec4 nativeValue4=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue4.w;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yzyy))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).yyyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).wwww,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)*((r1).xxxx);r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue11.w;
vec4 nativeValue12=fract((r0).wwww);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).yzyy)).xy,(abs((r0).yzyy)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=sourceSat((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=fma((C_cb0[9]).xyzx,(r0).xxxx,(C_cb0[10]).xyzx);r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r0.xyz=nativeValue17.xyz;
vec4 nativeValue18=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r1).xyxx,(v3).xyxx,(v3).zwzz);r1.xy=nativeValue22.xy;
vec4 nativeValue23=texture(C_t0_s3,((r1).xyxx).xy).yzwx;r0.w=nativeValue23.w;
vec4 nativeValue24=texture(C_t1_s3,((v0).xyxx).xy).xyzw;r1.x=nativeValue24.x;
vec4 nativeValue25=((r0).wwww)*((r1).xxxx);r1.y=nativeValue25.y;
vec4 nativeValue26=fma(-((r0).wwww),(r1).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.xz=nativeValue26.xz;
vec4 nativeValue27=sourceSat(((r1).yyyy)*((v4).wwww));r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.y=nativeValue28.y;
vec4 nativeValue29=sourceSat(((r0).wwww)*((v0).zzzz));r0.w=nativeValue29.w;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.y=nativeValue30.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue31=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue31.y;
vec4 nativeValue32=sqrt((r1).yyyy);r1.y=nativeValue32.y;
vec4 nativeValue33=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(fma((r1).yyyy,(C_cb0[115]).xxxx,(C_cb0[115]).yyyy));r1.y=nativeValue34.y;
vec4 nativeValue35=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue35.w;
vec4 nativeValue36=sqrt((r1).wwww);r2.z=nativeValue36.z;
vec4 nativeValue37=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue37.xy;
vec4 nativeValue38=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r1.w=nativeValue38.w;
vec4 nativeValue39=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((r1).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma((r0).xyzx,(r3).wwww,(r3).xyzx);r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r2).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue45.xy;
vec4 nativeValue46=intBitsToFloat(sourceFtoi((r2).xyxx));r2.xy=nativeValue46.xy;
vec4 nativeValue47=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=fma((r1).yyyy,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r3).xyzx)*((C_cb8[5]).xyzx);r3.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r3).wwww,(C_cb8[6]).xyzx,(r3).xyzx);r3.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r3).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue52.zw;
vec4 nativeValue53=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue53.y;
vec4 nativeValue54=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue54.y;
vec4 nativeValue55=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue55.y;
vec4 nativeValue56=fma((r1).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(v0).wwww);r1.z=nativeValue56.z;
vec4 nativeValue57=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue58.y;
vec4 nativeValue59=sourceSat(((r1).yyyy)/((r1).xxxx));r1.x=nativeValue59.x;
vec4 nativeValue60=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue60.x;
vec4 nativeValue61=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue61.x;
vec4 nativeValue62=((r0).wwww)*((r1).xxxx);r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue63.xyz;
vec4 nativeValue64=(r0).wwww;o0.w=nativeValue64.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
