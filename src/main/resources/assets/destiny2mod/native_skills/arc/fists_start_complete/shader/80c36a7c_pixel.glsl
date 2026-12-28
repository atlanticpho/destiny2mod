#version 430
uniform vec4 C_cb0[6];
uniform vec4 C_cb12[13];
uniform sampler2D C_t4_load;uniform int C_t4_mipCount;uniform vec4 C_t4_outOfBounds;
vec4 sourceLoad_t4(uvec4 address){if(address.w>=uint(C_t4_mipCount))return C_t4_outOfBounds;ivec2 extent=textureSize(C_t4_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t4_outOfBounds;return texelFetch(C_t4_load,ivec2(address.xy),int(address.w));}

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
vec4 r0,r1;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=vec4(dot(((r0).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r0.x=nativeValue4.x;
vec4 nativeValue5=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue6.y;
vec4 nativeValue7=sourceSat(fma((r0).yyyy,(C_cb0[1]).xxxx,(C_cb0[1]).yyyy));r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((C_cb0[2]).xxxx);r0.y=nativeValue8.y;
vec4 nativeValue9=((v5).xxxy)*((C_cb12[12]).zzzw);r0.zw=nativeValue9.zw;
vec4 nativeValue10=vec4(vec2(textureSize(C_t4_load,0)),0.0,0.0).xyzw;r1.xy=nativeValue10.xy;
vec4 nativeValue11=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue11.zw;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue12.xy;
vec4 nativeValue13=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue13.zw;
vec4 nativeValue14=sourceLoad_t4(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue14.z;
vec4 nativeValue15=(-(abs((r0).xxxx)))+((r0).zzzz);r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(fma((r0).xxxx,(C_cb0[3]).xxxx,(C_cb0[3]).yyyy));r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=vec4(dot(((v0).xyzx).xyz,((C_cb12[4]).xyzx).xyz));r1.x=nativeValue18.x;
vec4 nativeValue19=vec4(dot(((v0).xyzx).xyz,(-((C_cb12[5]).xyzx)).xyz));r1.y=nativeValue19.y;
vec4 nativeValue20=((r0).xxxx)*(-((r1).xyxy));r0.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r0).xyzw)*((C_cb0[5]).xxxx);r0.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue22.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
