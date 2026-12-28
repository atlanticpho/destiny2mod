#version 430
uniform vec4 C_cb0[116];
uniform vec4 C_cb12[13];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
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
vec4 nativeValue0=texture(C_t2_s1,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(((r0).xxxx)*((v5).yyyy));r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceSat(((r0).xxxx)*((v0).zzzz));r1.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue7.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue8=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue8.x;
vec4 nativeValue9=inversesqrt((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue10.xyz;
vec4 nativeValue11=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue11.w;
vec4 nativeValue12=inversesqrt((r0).wwww);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue13.xyz;
vec4 nativeValue14=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue14.x;
vec4 nativeValue15=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue15.x;
vec4 nativeValue16=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue16.x;
vec4 nativeValue17=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc086fe1cu,0xc086fe1cu,0xc086fe1cu,0xc086fe1cu)),uintBitsToFloat(uvec4(0x406fb160u,0x406fb160u,0x406fb160u,0x406fb160u))));r0.x=nativeValue18.x;
vec4 nativeValue19=(-((r0).xxxx))+((C_cb0[115]).xywx);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r2.xy=nativeValue20.xy;
vec4 nativeValue21=texture(C_t1_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue21.xy;
vec4 nativeValue22=((r2).xyxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0x00000000u,0x00000000u)));r2.xy=nativeValue22.xy;
vec4 nativeValue23=((r2).xyxx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x00000000u,0x00000000u)));r2.xy=nativeValue23.xy;
vec4 nativeValue24=sourceMax((r2).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue24.xy;
vec4 nativeValue25=fma((r2).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r2.xy=nativeValue25.xy;
vec4 nativeValue26=((r2).xyxx)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)));r1.xy=nativeValue26.xy;
vec4 nativeValue27=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue27.xyz;
vec4 nativeValue28=((v6).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue28.xy;
vec4 nativeValue29=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue29.xy;
vec4 nativeValue30=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue30.xy;
vec4 nativeValue31=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue31.zw;
vec4 nativeValue32=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xzwy;r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u))));r0.w=nativeValue34.w;
vec4 nativeValue35=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue35.w;
vec4 nativeValue36=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)*((r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).zzzz)*((r0).xyxy);r0.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue39.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xy=(Native_TEXCOORD5).xy;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
