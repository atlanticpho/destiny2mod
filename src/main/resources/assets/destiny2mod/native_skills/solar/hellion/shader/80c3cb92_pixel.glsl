#version 430
uniform vec4 C_cb0[109];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(v8).xyxx,(v8).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(v12).wwww,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue4.zw;
vec4 nativeValue5=fma((r0).xyxx,(v7).xyxx,(v7).zwzz);r0.xy=nativeValue5.xy;
vec4 nativeValue6=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue6.x;
vec4 nativeValue7=sourceSat(((r0).xxxx)+((v13).zzzz));r0.x=nativeValue7.x;
vec4 nativeValue8=texture(C_t2_s1,((r0).zwzz).xy).yxzw;r0.y=nativeValue8.y;
vec4 nativeValue9=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue9.y;
vec4 nativeValue10=log2((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((C_cb0[108]).xxxx);r0.y=nativeValue11.y;
vec4 nativeValue12=exp2((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*((r0).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(fma((r0).xxxx,(v9).zzzz,(v9).wwww));r0.x=nativeValue15.x;
vec4 nativeValue16=log2((r0).xxxx);r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((C_cb0[104]).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=exp2((r0).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue19.x;
vec4 nativeValue20=fma((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f6aa1e8u,0x3e3596c8u)),(C_cb0[105]).xxyz);r0.xzw=nativeValue20.xzw;
vec4 nativeValue21=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue21.xzw;
vec4 nativeValue22=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue22.xzw;
vec4 nativeValue23=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue23.xzw;
vec4 nativeValue24=sourceSat(fma((r0).yyyy,(v9).xxxx,(v9).yyyy));r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat(fma((r0).yyyy,(v14).zzzz,(v14).yyyy));r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue26.y;
vec4 nativeValue27=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue27.x;
vec4 nativeValue28=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue28.y;
vec4 nativeValue29=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue29.x;
vec4 nativeValue30=sqrt((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue31.x;
vec4 nativeValue32=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue32.x;
vec4 nativeValue33=sqrt((r1).xxxx);r1.z=nativeValue33.z;
vec4 nativeValue34=((v15).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue34.xy;
vec4 nativeValue35=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue35.z;
vec4 nativeValue36=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue36.w;
vec4 nativeValue37=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue37.xy;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue38.xy;
vec4 nativeValue39=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue39.x;
vec4 nativeValue40=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue41.y;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue42.zw;
vec4 nativeValue43=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue43.x;
vec4 nativeValue44=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue44.x;
vec4 nativeValue45=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(((r1).xxxx)+(-((v0).wwww)));r1.x=nativeValue46.x;
vec4 nativeValue47=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue47.x;
vec4 nativeValue48=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue49.y;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue50.x;
vec4 nativeValue51=(v14).wwww;r1.yz=nativeValue51.yz;
vec4 nativeValue52=((r0).xxzw)*((r1).xxyz);r0.xzw=nativeValue52.xzw;
vec4 nativeValue53=(v14).wwww;r1.x=nativeValue53.x;
vec4 nativeValue54=(C_cb13[1]).wwww;r1.yz=nativeValue54.yz;
vec4 nativeValue55=((r0).xxzw)*((r1).xxyz);r0.xzw=nativeValue55.xzw;
vec4 nativeValue56=((r0).xxzw)*((C_cb13[1]).wwxx);r0.xzw=nativeValue56.xzw;
vec4 nativeValue57=(C_cb13[1]).xxxx;r1.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x00000000u,0x3e932b77u,0x3d97fd82u,0x00000000u));r1.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).xxzw)*((r1).xxyz);r0.xzw=nativeValue59.xzw;
vec4 nativeValue60=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o0.w=nativeValue61.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD12;
in vec4 Native_TEXCOORD13;
in vec4 Native_TEXCOORD14;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v12.xyzw=(Native_TEXCOORD12).xyzw;v13.xyzw=(Native_TEXCOORD13).xyzw;v14.xyzw=(Native_TEXCOORD14).xyzw;v15.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
