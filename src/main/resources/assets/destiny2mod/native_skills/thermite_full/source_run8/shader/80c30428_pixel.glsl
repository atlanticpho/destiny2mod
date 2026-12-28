#version 430
#extension GL_ARB_derivative_control : require
uniform vec4 C_cb0[11];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb9[5];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s2;
uniform sampler2D C_t4_s2;
uniform sampler2D C_t5_s1;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue0=((v7).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)*((C_cb12[12]).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=intBitsToFloat(sourceFtoi((r0).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue3.zw;
vec4 nativeValue4=sourceLoad_t0(floatBitsToUint((r0).xyzw)).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,(C_cb9[4]).yyyy,(C_cb9[4]).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)/((v6).wwww);r0.x=nativeValue7.x;
vec4 nativeValue8=(-((v1).xxyz))+((v6).xxyz);r0.yzw=nativeValue8.yzw;
vec4 nativeValue9=fma((r0).xxxx,(r0).yzwy,(v1).xyzx);r0.xyz=nativeValue9.xyz;
vec4 nativeValue10=(-(abs((r0).xyzx)))+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r0.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r1).zzzz))|(floatBitsToUint((r0).wwww)));r0.w=nativeValue13.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue14=((r0).xyxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue14.xy;
vec4 nativeValue15=dFdxCoarse((r0).xyxx);r1.xy=nativeValue15.xy;
vec4 nativeValue16=dFdyCoarse((r0).xxxy);r1.zw=nativeValue16.zw;
vec4 nativeValue17=vec4(dot(((r1).xzxx).xy,((r1).xzxx).xy));r0.w=nativeValue17.w;
vec4 nativeValue18=sqrt((r0).wwww);r2.x=nativeValue18.x;
vec4 nativeValue19=vec4(dot(((r1).ywyy).xy,((r1).ywyy).xy));r0.w=nativeValue19.w;
vec4 nativeValue20=sqrt((r0).wwww);r2.y=nativeValue20.y;
vec4 nativeValue21=((r0).xyxx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x00000000u,0x00000000u)));r1.xy=nativeValue21.xy;
vec4 nativeValue22=fract((r1).xyxx);r1.xy=nativeValue22.xy;
vec4 nativeValue23=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue23.xy;
vec4 nativeValue24=fma(abs((r1).xyxx),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue24.xy;
vec4 nativeValue25=((r1).xyxx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x00000000u,0x00000000u)));r1.xy=nativeValue25.xy;
vec4 nativeValue26=(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ba3d70au,0x3ba3d70au)))/((r2).xxxy);r1.zw=nativeValue26.zw;
vec4 nativeValue27=sourceSat(fma((r1).xyxx,(r1).zwzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u))));r1.xy=nativeValue27.xy;
vec4 nativeValue28=(-((r1).yyyy))+((r1).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=(-((C_cb0[2]).wwww))+((C_cb0[3]).wwww);r1.x=nativeValue29.x;
vec4 nativeValue30=fma(abs((r0).wwww),(r1).xxxx,(C_cb0[2]).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r0.w=nativeValue31.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue32=fma((r0).xyxx,(C_cb0[0]).xyxx,(C_cb0[0]).zwzz);r1.xy=nativeValue32.xy;
vec4 nativeValue33=texture(C_t2_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue33.xy;
vec4 nativeValue34=fma((r1).xyxx,(C_cb0[1]).xyxx,(r0).xyxx);r1.xy=nativeValue34.xy;
vec4 nativeValue35=((r1).xyxx)+((C_cb0[1]).zwzz);r1.xy=nativeValue35.xy;
vec4 nativeValue36=texture(C_t3_s2,((r0).yxyy).xy).xyzw;r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=texture(C_t4_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).xxxx)*((r2).xyxz);r0.xyw=nativeValue38.xyw;
vec4 nativeValue39=fma((r1).xyxx,(C_cb0[5]).xyxx,(C_cb0[5]).zwzz);r1.xy=nativeValue39.xy;
vec4 nativeValue40=texture(C_t5_s1,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r0).xyxw,(r1).xyxz,-((C_cb0[6]).xyxz));r0.xyw=nativeValue41.xyw;
vec4 nativeValue42=sourceSat(fma((r0).xyxw,(C_cb0[7]).xxxx,(C_cb0[6]).xyxz));r0.xyw=nativeValue42.xyw;
vec4 nativeValue43=((r0).xyxw)*((C_cb0[4]).xyxz);r0.xyw=nativeValue43.xyw;
}else{
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyw=nativeValue44.xyw;
}
vec4 nativeValue45=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(fma((C_cb0[8]).xxxx,(r0).zzzz,(C_cb0[8]).yyyy));r0.z=nativeValue46.z;
vec4 nativeValue47=((r0).zzzz)*((C_cb0[10]).xxxx);r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((v5).xxxx);r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r0).xywx)*((r0).zzzz);o0.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue52.w;
return;
}

in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v1.xyz=(Native_TEXCOORD1).xyz;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
