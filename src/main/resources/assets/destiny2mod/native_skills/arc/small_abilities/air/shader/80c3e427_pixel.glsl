#version 430
uniform vec4 C_cb12[13];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxy,(v9).xxzz,(v0).xyxy);r0.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=fma((v9).xxzz,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)),(r0).xyzw);r0.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t2_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue5.z;
vec4 nativeValue6=texture(C_t1_s1,((r0).xyxx).xy).xywz;r0.xyw=nativeValue6.xyw;
vec4 nativeValue7=sourceMax((v9).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.x=nativeValue7.x;
vec4 nativeValue8=log2((r1).xxxx);r1.x=nativeValue8.x;
vec4 nativeValue9=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue9.x;
vec4 nativeValue10=exp2((r1).xxxx);r1.x=nativeValue10.x;
vec4 nativeValue11=((r0).xyxw)+(-((r1).xxxx));r0.xyw=nativeValue11.xyw;
vec4 nativeValue12=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue12.x;
vec4 nativeValue13=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue13.x;
vec4 nativeValue14=((r0).xyxw)/((r1).xxxx);r0.xyw=nativeValue14.xyw;
vec4 nativeValue15=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue15.xyw;
vec4 nativeValue16=texture(C_t3_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue16.x;
vec4 nativeValue17=log2((r1).xxxx);r1.x=nativeValue17.x;
vec4 nativeValue18=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue18.x;
vec4 nativeValue19=exp2((r1).xxxx);r1.x=nativeValue19.x;
vec4 nativeValue20=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue20.z;
vec4 nativeValue21=sourceSat(((r0).zzzz)*((v10).yyyy));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*((r0).xywx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r0).xyxy)*((v10).zzzz);r2.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=fma((r2).xyzw,uintBitsToFloat(uvec4(0x3f464f55u,0x3f65addau,0x3f464f55u,0x3f65addau)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r2).xyzw)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r2.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=sourceSat(((r0).zzzz)*((v0).zzzz));r0.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan((r1).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue29.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue30=((v11).xxyx)*((C_cb12[12]).zzwz);r0.yz=nativeValue30.yz;
vec4 nativeValue31=((r0).yyzy)*((C_cb12[12]).xxyx);r0.yz=nativeValue31.yz;
vec4 nativeValue32=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue33.zw;
vec4 nativeValue34=sourceLoad_t0(floatBitsToUint((r1).xyzw)).xyzw;r0.y=nativeValue34.y;
vec4 nativeValue35=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue35.y;
vec4 nativeValue36=((v10).xxxx)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.z=nativeValue36.z;
vec4 nativeValue37=sourceSat(((r0).yyyy)/((r0).zzzz));r0.y=nativeValue37.y;
vec4 nativeValue38=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue38.y;
vec4 nativeValue39=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)*((r2).xyzw);r0.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue42.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD10;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyz=(Native_TEXCOORD10).xyz;v11.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
