#version 430
uniform vec4 C_cb0[111];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=fma((r0).xyzw,(C_cb0[100]).xxxx,(v0).xyxy);r1.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=((r1).xyzw)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbe89374cu)));r1.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.z=nativeValue5.z;
vec4 nativeValue6=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r0.w=nativeValue6.w;
vec4 nativeValue7=sqrt((r0).zzzw);r0.zw=nativeValue7.zw;
vec4 nativeValue8=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x402d7115u,0x402d7115u,0x402d7115u,0x402d7115u)),uintBitsToFloat(uvec4(0xbfcbf7adu,0xbfcbf7adu,0xbfcbf7adu,0xbfcbf7adu))));r0.w=nativeValue8.w;
vec4 nativeValue9=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0xc04dc9acu,0xc04dc9acu,0xc04dc9acu,0xc04dc9acu)),uintBitsToFloat(uvec4(0x3fbfcb4fu,0x3fbfcb4fu,0x3fbfcb4fu,0x3fbfcb4fu))));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).wwww)*((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=log2((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*((C_cb0[110]).xxxx);r0.z=nativeValue12.z;
vec4 nativeValue13=exp2((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf19999au,0x00000000u,0x00000000u)));r1.xy=nativeValue14.xy;
vec4 nativeValue15=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)*((r0).wwww);r0.w=nativeValue16.w;
vec4 nativeValue17=((r0).wwww)*((C_cb0[97]).xxxx);r0.w=nativeValue17.w;
vec4 nativeValue18=fma((r1).xyxx,(r0).wwww,(v0).xyxx);r1.xy=nativeValue18.xy;
vec4 nativeValue19=fma((r0).xyxx,(C_cb0[100]).xxxx,(r1).xyxx);r0.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue20.xy;
vec4 nativeValue21=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue21.x;
vec4 nativeValue22=sourceSat((r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=sourceSat(((r0).xxxx)*((v1).wwww));r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbcf5c28fu,0xbcf5c28fu,0xbcf5c28fu,0xbcf5c28fu)),uintBitsToFloat(uvec4(0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu,0x3cf5c28fu)));r0.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue27.y;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue28=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue28.z;
vec4 nativeValue29=sqrt((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue30.z;
vec4 nativeValue31=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue31.z;
vec4 nativeValue32=sqrt((r0).zzzz);r1.z=nativeValue32.z;
vec4 nativeValue33=((v3).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue33.xy;
vec4 nativeValue34=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue34.z;
vec4 nativeValue35=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue35.w;
vec4 nativeValue36=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue36.xy;
vec4 nativeValue37=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue37.xy;
vec4 nativeValue38=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue38.w;
vec4 nativeValue39=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue39.z;
vec4 nativeValue40=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue41.zw;
vec4 nativeValue42=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue42.z;
vec4 nativeValue43=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue43.z;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue44.z;
vec4 nativeValue45=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue46.x;
vec4 nativeValue47=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue47.x;
vec4 nativeValue48=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue48.x;
vec4 nativeValue49=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue49.x;
vec4 nativeValue50=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r0.y=nativeValue50.y;
vec4 nativeValue51=((r0).yyyy)*((C_cb8[7]).xxyz);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x41c422c4u,0x41753f14u,0x4250e000u)));r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue54.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
