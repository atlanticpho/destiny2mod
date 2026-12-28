#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t2_s2;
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
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=fract((r0).zzzz);r0.x=nativeValue13.x;
vec4 nativeValue14=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue15.x;
vec4 nativeValue16=log2((r0).xxxx);r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue17.x;
vec4 nativeValue18=exp2((r0).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue19.zw;
vec4 nativeValue20=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue20.xy;
vec4 nativeValue21=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue21.zw;
vec4 nativeValue22=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue22.xy;
vec4 nativeValue23=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue23.z;
vec4 nativeValue24=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue24.z;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x41055556u,0x41055556u,0x41055556u,0x41055556u))));r0.z=nativeValue27.z;
vec4 nativeValue28=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).zzzz)+((v5).xxxx);r0.y=nativeValue29.y;
vec4 nativeValue30=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue30.z;
vec4 nativeValue31=texture(C_t1_s3,((r0).xyxx).xy).xywz;r0.xyw=nativeValue31.xyw;
vec4 nativeValue32=((r0).xyxw)+(uintBitsToFloat(uvec4(0xbe033580u,0xbe033580u,0x00000000u,0xbe033580u)));r0.xyw=nativeValue32.xyw;
vec4 nativeValue33=((r0).xyxw)*(uintBitsToFloat(uvec4(0x3f92cfbfu,0x3f92cfbfu,0x00000000u,0x3f92cfbfu)));r0.xyw=nativeValue33.xyw;
vec4 nativeValue34=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue34.xyw;
vec4 nativeValue35=(v5).zzzz;r1.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue36.z;
vec4 nativeValue37=((r0).xyxw)*((r1).xxxz);r0.xyw=nativeValue37.xyw;
vec4 nativeValue38=(C_cb13[1]).wwww;r1.x=nativeValue38.x;
vec4 nativeValue39=(v5).zzzz;r1.z=nativeValue39.z;
vec4 nativeValue40=((r0).xyxw)*((r1).xxxz);r0.xyw=nativeValue40.xyw;
vec4 nativeValue41=((r0).xyxw)*((C_cb13[1]).xxxw);r0.xyw=nativeValue41.xyw;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x3dedf8b1u,0x3f087ffeu,0x00000000u,0x00000000u));r1.xy=nativeValue42.xy;
vec4 nativeValue43=(C_cb13[1]).xxxx;r1.z=nativeValue43.z;
vec4 nativeValue44=((r0).xyxw)*((r1).xyxz);r0.xyw=nativeValue44.xyw;
vec4 nativeValue45=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue45.x;
vec4 nativeValue46=sqrt((r1).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue47.x;
vec4 nativeValue48=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=sqrt((r1).xxxx);r2.z=nativeValue49.z;
vec4 nativeValue50=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue50.x;
vec4 nativeValue51=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue51.y;
vec4 nativeValue52=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue52.y;
vec4 nativeValue53=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue53.x;
vec4 nativeValue54=texture(C_t2_s2,((v0).xyxx).xy).yxzw;r1.y=nativeValue54.y;
vec4 nativeValue55=log2((r1).yyyy);r1.y=nativeValue55.y;
vec4 nativeValue56=((r1).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.y=nativeValue56.y;
vec4 nativeValue57=exp2((r1).yyyy);r1.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(((r1).yyyy)*((v5).yyyy));r1.y=nativeValue58.y;
vec4 nativeValue59=sourceSat(((r1).yyyy)*((v0).zzzz));r1.y=nativeValue59.y;
vec4 nativeValue60=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.z=nativeValue60.z;
vec4 nativeValue61=((r1).zzzz)*((r1).yyyy);r1.y=nativeValue61.y;
vec4 nativeValue62=((r1).xxxx)*((r1).yyyy);r1.x=nativeValue62.x;
vec4 nativeValue63=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue63.z;
vec4 nativeValue64=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue64.xyz;
vec4 nativeValue65=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=((r0).xxxx)*((r0).zzzz);o0.w=nativeValue66.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
