#version 430
uniform vec4 C_cb0[12];
uniform vec4 C_cb12[13];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=((r0).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=texture(C_t2_s1,((v0).xyxx).xy).yzwx;r0.w=nativeValue5.w;
vec4 nativeValue6=log2((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue7.w;
vec4 nativeValue8=exp2((r0).wwww);r0.w=nativeValue8.w;
vec4 nativeValue9=sourceSat(fma((r0).wwww,(v3).yyyy,uintBitsToFloat(uvec4(0xbd8d4fdfu,0xbd8d4fdfu,0xbd8d4fdfu,0xbd8d4fdfu))));r1.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxyz)*((r1).xxxx);r1.yzw=nativeValue10.yzw;
vec4 nativeValue11=fma((r0).xyxy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((r2).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceSat(((r1).xxxx)*((v0).zzzz));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan((r1).yzwy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r0.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue16.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue17=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f143958u,0x3f143958u,0x3f143958u,0x3f143958u)),(v0).wwww);r0.y=nativeValue17.y;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0x3f3a5e35u,0x3f3a5e35u,0x3f3a5e35u,0x3f3a5e35u)),uintBitsToFloat(uvec4(0x3de978d5u,0x3de978d5u,0x3de978d5u,0x3de978d5u)));r0.z=nativeValue18.z;
vec4 nativeValue19=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue19.xy;
vec4 nativeValue20=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue20.xy;
vec4 nativeValue21=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue21.xy;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue22.zw;
vec4 nativeValue23=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xzwy;r0.w=nativeValue23.w;
vec4 nativeValue24=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat(((r0).yyyy)/((r0).zzzz));r0.y=nativeValue25.y;
vec4 nativeValue26=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue26.y;
vec4 nativeValue27=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue27.y;
vec4 nativeValue28=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).xxxx)*((r2).xyzw);r0.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue30.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xy=(Native_TEXCOORD3).xy;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
