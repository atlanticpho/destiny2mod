#version 430
uniform vec4 C_cb0[104];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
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
vec4 nativeValue14=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t1_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue15.x;
vec4 nativeValue16=texture(C_t0_s2,((v0).xyxx).xy).yxzw;r0.y=nativeValue16.y;
vec4 nativeValue17=log2((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=exp2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma((r0).xxxx,(v3).yyyy,(v3).xxxx));r0.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(((r0).xxxx)*((v0).zzzz));r0.w=nativeValue22.w;
vec4 nativeValue23=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.x=nativeValue23.x;
vec4 nativeValue24=inversesqrt((r1).xxxx);r1.x=nativeValue24.x;
vec4 nativeValue25=((r1).xxxx)*((v1).xyzx);r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.w=nativeValue26.w;
vec4 nativeValue27=inversesqrt((r1).wwww);r1.w=nativeValue27.w;
vec4 nativeValue28=((r1).wwww)*((v2).xyzx);r2.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r1.x=nativeValue29.x;
vec4 nativeValue30=sourceMin(abs((r1).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue30.x;
vec4 nativeValue31=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue31.x;
vec4 nativeValue32=log2((r1).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).xxxx)*((C_cb0[102]).xxxx);r1.x=nativeValue33.x;
vec4 nativeValue34=exp2((r1).xxxx);r1.x=nativeValue34.x;
vec4 nativeValue35=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue35.y;
vec4 nativeValue36=fma((C_cb0[103]).xxxx,(r1).yyyy,(r1).xxxx);r1.x=nativeValue36.x;
vec4 nativeValue37=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u)),uintBitsToFloat(uvec4(0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u))));r1.x=nativeValue38.x;
vec4 nativeValue39=(-((r1).xxxx))+((C_cb0[99]).xyzw);r1.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((v3).zzzz)*(uintBitsToFloat(uvec4(0x3dedf8b1u,0x3f087ffeu,0x3f800000u,0x00000000u)));r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue44.x;
vec4 nativeValue45=((r0).wwww)*((r1).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue46.x;
vec4 nativeValue47=sqrt((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=sqrt((r1).xxxx);r1.z=nativeValue50.z;
vec4 nativeValue51=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue51.xy;
vec4 nativeValue52=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue52.z;
vec4 nativeValue53=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue53.w;
vec4 nativeValue54=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue54.xy;
vec4 nativeValue55=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue55.xy;
vec4 nativeValue56=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=((r0).wwww)*((r1).xxxx);r0.w=nativeValue58.w;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue59.zw;
vec4 nativeValue60=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue60.x;
vec4 nativeValue61=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue62.x;
vec4 nativeValue63=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue63.x;
vec4 nativeValue64=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u))));r1.x=nativeValue64.x;
vec4 nativeValue65=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue65.x;
vec4 nativeValue66=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue66.x;
vec4 nativeValue67=((r0).wwww)*((r1).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue69.x;
vec4 nativeValue70=((r0).xxxx)*((r0).wwww);o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
