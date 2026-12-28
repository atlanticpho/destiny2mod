#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler3D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=(v0).xyxx;r0.xy=nativeValue0.xy;
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.z=nativeValue1.z;
vec4 nativeValue2=fma((r0).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),(C_cb0[10]).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=texture(C_t0_s1,((r0).xyzx).xyz).xyzw;r0.x=nativeValue3.x;
vec4 nativeValue4=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),(C_cb0[102]).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r0.x=nativeValue6.x;
vec4 nativeValue7=((C_cb0[102]).xxxx)+(-((C_cb0[104]).xxxx));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue8.zw;
vec4 nativeValue9=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue9.xy;
vec4 nativeValue10=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue10.zw;
vec4 nativeValue11=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue11.xy;
vec4 nativeValue12=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue12.z;
vec4 nativeValue13=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue13.z;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue15.z;
vec4 nativeValue16=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3faaaaa8u,0x3faaaaa8u,0x3faaaaa8u,0x3faaaaa8u))));r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat((r0).zzzz);r0.z=nativeValue17.z;
vec4 nativeValue18=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue18.z;
vec4 nativeValue19=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).wwww)+((r0).wwww);r1.x=nativeValue20.x;
vec4 nativeValue21=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue21.x;
vec4 nativeValue22=fma((r1).xxxx,(r0).yyyy,(C_cb0[104]).xxxx);r0.y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r0).wwww,(C_cb0[106]).xxxx))*0xffffffffu);r1.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).xxxx)));r0.y=nativeValue24.y;
vec4 nativeValue25=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,(C_cb0[106]).xxxx))*0xffffffffu);r0.w=nativeValue26.w;
vec4 nativeValue27=((r1).xxxx)+((r1).xxxx);r1.x=nativeValue27.x;
vec4 nativeValue28=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue28.x;
vec4 nativeValue29=(-((C_cb0[102]).xxxx))+((C_cb0[104]).xxxx);r1.y=nativeValue29.y;
vec4 nativeValue30=fma((r1).xxxx,(r1).yyyy,(C_cb0[102]).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=mix((r0).yyyy,(r1).xxxx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue35.y;
vec4 nativeValue36=sqrt((r0).yyyy);r0.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u))));r0.y=nativeValue37.y;
vec4 nativeValue38=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue38.x;
vec4 nativeValue39=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue40.y;
vec4 nativeValue41=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue43.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)))+((C_cb0[12]).xxyz);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue50.x;
vec4 nativeValue51=sqrt((r1).xxxx);r1.x=nativeValue51.x;
vec4 nativeValue52=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue52.y;
vec4 nativeValue53=sourceSat(fma((r1).xxxx,(C_cb0[116]).xxxx,(C_cb0[116]).yyyy));r1.x=nativeValue53.x;
vec4 nativeValue54=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue54.y;
vec4 nativeValue55=sqrt((r1).yyyy);r2.z=nativeValue55.z;
vec4 nativeValue56=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue56.y;
vec4 nativeValue57=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r0).yyzw)*((r3).wwww);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),(r3).xxyz);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=(r0).xxxx;o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
