#version 430
uniform vec4 C_cb0[108];
uniform sampler2D C_t0_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0;
vec4 nativeValue0=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[102]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue4.xy;
vec4 nativeValue5=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue7.x;
vec4 nativeValue8=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(((r0).xxxx)*((v4).wwww));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue10.y;
vec4 nativeValue11=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue11.x;
vec4 nativeValue12=((r0).xxxx)+(-((C_cb0[107]).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue13.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue14.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue15=fma((C_cb0[1]).xyzx,(v1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=sourceMax((r0).zzzz,(r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=sourceMax((r0).yyyy,(r0).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.x=nativeValue18.x;
vec4 nativeValue19=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue19.x;
vec4 nativeValue20=fma((C_cb0[1]).xyzx,(v1).wwww,(r0).xxxx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=sourceMax((r0).zzzz,(r0).yyyy);r0.w=nativeValue21.w;
vec4 nativeValue22=sourceMax((r0).wwww,(r0).xxxx);r0.w=nativeValue22.w;
vec4 nativeValue23=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).xyzx)/((r0).wwww);o0.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u));o0.w=nativeValue25.w;
vec4 nativeValue26=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue26.x;
vec4 nativeValue27=inversesqrt((r0).xxxx);r0.x=nativeValue27.x;
vec4 nativeValue28=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceSat((C_cb0[0]).xxxx);r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.w=nativeValue30.w;
vec4 nativeValue31=sourceSat(fma((r0).xyzx,(r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue32.w;
vec4 nativeValue33=((v1).wwww)*((C_cb0[1]).xyzx);r0.xyz=nativeValue33.xyz;
vec4 nativeValue34=sourceMax((r0).zzzz,(r0).yyyy);r0.y=nativeValue34.y;
vec4 nativeValue35=sourceMax((r0).yyyy,(r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=log2((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue40.y;
vec4 nativeValue41=(C_cb0[0]).xxxx;o2.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u));o2.zw=nativeValue42.zw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
