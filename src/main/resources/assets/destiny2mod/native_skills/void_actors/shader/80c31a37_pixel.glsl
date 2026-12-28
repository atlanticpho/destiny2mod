#version 430
uniform vec4 C_cb0[108];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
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
vec4 nativeValue9=sourceSat(((r0).wwww)*((v1).wwww));r1.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxyz)*((r1).xxxx);r1.yzw=nativeValue10.yzw;
vec4 nativeValue11=fma((r0).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue11.xy;
vec4 nativeValue12=((r0).xyxx)*(uintBitsToFloat(uvec4(0x3da3d70au,0x3da3d70au,0x00000000u,0x00000000u)));r0.xy=nativeValue12.xy;
vec4 nativeValue13=sourceSat(((r1).xxxx)*((v0).zzzz));r0.z=nativeValue13.z;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan((r1).yzwy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue16.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue17=fma((r0).wwww,uintBitsToFloat(uvec4(0x3dfced92u,0x3dfced92u,0x3dfced92u,0x3dfced92u)),(v0).wwww);r1.x=nativeValue17.x;
vec4 nativeValue18=fma((r0).wwww,uintBitsToFloat(uvec4(0x3eec154du,0x3eec154du,0x3eec154du,0x3eec154du)),uintBitsToFloat(uvec4(0x3ea6dc5du,0x3ea6dc5du,0x3ea6dc5du,0x3ea6dc5du)));r0.w=nativeValue18.w;
vec4 nativeValue19=((r1).xxxx)+(uintBitsToFloat(uvec4(0x3da0c49cu,0x3da0c49cu,0x3da0c49cu,0x3da0c49cu)));r1.x=nativeValue19.x;
vec4 nativeValue20=((v3).xxyx)*((C_cb12[12]).zzwz);r1.yz=nativeValue20.yz;
vec4 nativeValue21=((r1).yyzy)*((C_cb12[12]).xxyx);r1.yz=nativeValue21.yz;
vec4 nativeValue22=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue22.xy;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue23.zw;
vec4 nativeValue24=sourceLoad_t0(floatBitsToUint((r2).xyzw)).xyzw;r1.y=nativeValue24.y;
vec4 nativeValue25=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(((r1).xxxx)/((r0).wwww));r0.w=nativeValue26.w;
vec4 nativeValue27=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue27.w;
vec4 nativeValue28=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue28.w;
vec4 nativeValue29=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.x=nativeValue29.x;
vec4 nativeValue30=inversesqrt((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=((r1).xxxx)*((v1).xyzx);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r1).wwww);r1.w=nativeValue33.w;
vec4 nativeValue34=((r1).wwww)*((v2).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r1.x=nativeValue35.x;
vec4 nativeValue36=sourceMin(abs((r1).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue36.x;
vec4 nativeValue37=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue37.x;
vec4 nativeValue38=log2((r1).xxxx);r1.x=nativeValue38.x;
vec4 nativeValue39=((r1).xxxx)*((C_cb0[106]).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=exp2((r1).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue41.y;
vec4 nativeValue42=fma((C_cb0[107]).xxxx,(r1).yyyy,(r1).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0xc0b0d82eu,0xc0b0d82eu,0xc0b0d82eu,0xc0b0d82eu)),uintBitsToFloat(uvec4(0x40893b36u,0x40893b36u,0x40893b36u,0x40893b36u))));r1.x=nativeValue44.x;
vec4 nativeValue45=(-((r1).xxxx))+((C_cb0[103]).xywx);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r0).xyzx)*((r1).xyzx);r0.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).wwww)*((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((r0).xyxy);r0.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=sourceSat(((r0).xyzw)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0xbf800000u,0xbf800000u))));o0.xyzw=nativeValue49.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
