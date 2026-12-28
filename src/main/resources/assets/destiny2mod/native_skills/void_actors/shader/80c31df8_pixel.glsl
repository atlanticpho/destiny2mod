#version 430
uniform vec4 C_cb0[109];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v7).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3faa3d71u,0x3f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf2a3d71u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue1.xy;
vec4 nativeValue2=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue2.w;
vec4 nativeValue3=sqrt((r0).wwww);r0.w=nativeValue3.w;
vec4 nativeValue4=((r0).wwww)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.w=nativeValue4.w;
vec4 nativeValue5=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue5.w;
vec4 nativeValue6=log2((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*((C_cb0[101]).xxxx);r0.w=nativeValue7.w;
vec4 nativeValue8=exp2((r0).wwww);r0.w=nativeValue8.w;
vec4 nativeValue9=texture(C_t1_s2,((v0).xyxx).xy).xyzw;r1.x=nativeValue9.x;
vec4 nativeValue10=((r0).wwww)*((r1).xxxx);r1.y=nativeValue10.y;
vec4 nativeValue11=fma(-((r0).wwww),(r1).xxxx,(r1).xxxx);r0.w=nativeValue11.w;
vec4 nativeValue12=fma((C_cb0[11]).xxxx,(r0).wwww,(r1).yyyy);r0.w=nativeValue12.w;
vec4 nativeValue13=sourceSat(fma((r0).wwww,(v6).yyyy,(v6).xxxx));r0.w=nativeValue13.w;
vec4 nativeValue14=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r1.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t0_s2,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r0).wwww)*((r1).xyzx);r2.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceSat(((r0).wwww)*((v0).zzzz));r3.w=nativeValue20.w;
vec4 nativeValue21=((r1).xyzx)*((v4).xyzx);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r1).xyzx)*((v6).zzzz);r3.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r0.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r0).wwww)));r0.w=nativeValue25.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue26=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue26.w;
vec4 nativeValue27=sqrt((r0).wwww);r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue28.w;
vec4 nativeValue29=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue29.w;
vec4 nativeValue30=sqrt((r0).wwww);r0.z=nativeValue30.z;
vec4 nativeValue31=textureLod(C_t21_s1,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue31.z;
vec4 nativeValue32=textureLod(C_t20_s1,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).xyxx)*((C_cb12[12]).xyxx);r0.xy=nativeValue33.xy;
vec4 nativeValue34=intBitsToFloat(sourceFtoi((r0).xyxx));r1.xy=nativeValue34.xy;
vec4 nativeValue35=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).zzzz,(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue37.y;
vec4 nativeValue38=inversesqrt((r0).yyyy);r0.y=nativeValue38.y;
vec4 nativeValue39=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.x=nativeValue40.x;
vec4 nativeValue41=inversesqrt((r2).xxxx);r2.x=nativeValue41.x;
vec4 nativeValue42=((r2).xxxx)*((v2).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=vec4(dot(((r2).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue43.y;
vec4 nativeValue44=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue44.y;
vec4 nativeValue45=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=log2((r0).yyyy);r0.y=nativeValue46.y;
vec4 nativeValue47=((r0).yyyy)*((C_cb0[107]).xxxx);r0.y=nativeValue47.y;
vec4 nativeValue48=exp2((r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue49.z;
vec4 nativeValue50=fma((C_cb0[108]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xc03d6ee3u,0xc03d6ee3u,0xc03d6ee3u,0xc03d6ee3u)),uintBitsToFloat(uvec4(0x403d6ee3u,0x403d6ee3u,0x403d6ee3u,0x403d6ee3u))));r0.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf7ae5cdu,0xbf7ae5cdu,0xbf7ae5cdu,0xbf800000u)),(C_cb0[104]).xyzw);r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r2).xyzw)*((r3).xyzw);r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r0).xxxx)*((r2).wwww);r0.x=nativeValue55.x;
vec4 nativeValue56=((r2).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue59.zw;
vec4 nativeValue60=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue60.x;
vec4 nativeValue61=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue62.x;
vec4 nativeValue63=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue63.x;
vec4 nativeValue64=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u))));r1.x=nativeValue64.x;
vec4 nativeValue65=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue65.x;
vec4 nativeValue66=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue66.x;
vec4 nativeValue67=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue67.x;
vec4 nativeValue68=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue69.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xyz=(Native_TEXCOORD6).xyz;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
