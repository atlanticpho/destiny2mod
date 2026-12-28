#version 430
uniform vec4 C_cb0[122];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(v3).yyyy,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue4.xy;
vec4 nativeValue5=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue5.z;
vec4 nativeValue6=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).zzzz)/((r0).wwww);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue8.z;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue9.xy;
vec4 nativeValue10=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue10.zw;
vec4 nativeValue11=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue11.xy;
vec4 nativeValue12=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=fract((r0).zzzz);r1.x=nativeValue16.x;
vec4 nativeValue17=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r1.y=nativeValue17.y;
vec4 nativeValue18=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue18.x;
vec4 nativeValue19=sqrt((r0).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=fma((r0).xxxx,uintBitsToFloat(uvec4(0x42c8000du,0x40555554u,0xc0000000u,0x00000000u)),uintBitsToFloat(uvec4(0xc1f00010u,0xbeaaaa9fu,0x3f800000u,0x00000000u)));r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r1).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue21.xy;
vec4 nativeValue22=texture(C_t1_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.w=nativeValue23.w;
vec4 nativeValue24=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=sourceSat((r0).xyxx);r0.xy=nativeValue25.xy;
vec4 nativeValue26=log2((r0).zzzz);r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).zzzz)*((C_cb0[117]).xxxx);r0.z=nativeValue27.z;
vec4 nativeValue28=exp2((r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=log2((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue30.xy;
vec4 nativeValue31=((r0).yyyy)*((C_cb0[121]).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=exp2((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.y=nativeValue34.y;
vec4 nativeValue35=((r1).xxyx)+((r1).xxyx);r1.yz=nativeValue35.yz;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.z=nativeValue36.z;
vec4 nativeValue37=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue37.x;
vec4 nativeValue38=sourceMax((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.y=nativeValue38.y;
vec4 nativeValue39=fma((r1).yyyy,-((C_cb0[105]).xxxx),(C_cb0[105]).xxxx);r1.y=nativeValue39.y;
vec4 nativeValue40=((r1).xxxx)*((C_cb0[105]).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).xxxx)));r0.y=nativeValue41.y;
vec4 nativeValue42=mix((r0).yyyy,(r1).yyyy,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.y=nativeValue42.y;
vec4 nativeValue43=fma((r0).wwww,(r0).xxxx,-((r0).yyyy));r0.x=nativeValue43.x;
vec4 nativeValue44=fma((v3).xxxx,(r0).xxxx,(r0).yyyy);r0.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(((r0).xxxx)*((v3).wwww));r0.x=nativeValue45.x;
vec4 nativeValue46=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue46.y;
vec4 nativeValue47=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue47.x;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue48=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue48.y;
vec4 nativeValue49=sqrt((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue50.y;
vec4 nativeValue51=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue51.y;
vec4 nativeValue52=sqrt((r0).yyyy);r1.z=nativeValue52.z;
vec4 nativeValue53=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue53.xy;
vec4 nativeValue54=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue54.y;
vec4 nativeValue55=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue55.z;
vec4 nativeValue56=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue56.xy;
vec4 nativeValue57=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue57.xy;
vec4 nativeValue58=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue58.z;
vec4 nativeValue59=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue61.zw;
vec4 nativeValue62=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue62.y;
vec4 nativeValue63=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue65.y;
vec4 nativeValue66=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u))));r0.y=nativeValue66.y;
vec4 nativeValue67=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue67.y;
vec4 nativeValue68=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue68.y;
vec4 nativeValue69=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue69.x;
vec4 nativeValue70=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)*((C_cb8[7]).xxyz);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x42c80000u,0x41e5f3eau,0x40ed7c18u)));r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue74.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
