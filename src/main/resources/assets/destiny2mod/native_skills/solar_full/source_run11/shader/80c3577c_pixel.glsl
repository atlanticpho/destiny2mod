#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*(uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)));r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xyxx,(r0).zzzz,(v0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue5.xy;
vec4 nativeValue6=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue6.z;
vec4 nativeValue7=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).zzzz)/((r0).wwww);r0.z=nativeValue8.z;
vec4 nativeValue9=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue9.z;
vec4 nativeValue10=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue10.xy;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue11.zw;
vec4 nativeValue12=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue12.y;
vec4 nativeValue13=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue13.xy;
vec4 nativeValue14=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=fract((r0).zzzz);r0.x=nativeValue18.x;
vec4 nativeValue19=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue19.xy;
vec4 nativeValue20=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r0.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r0).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((v0).xyxx,uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf19999au,0xbf19999au,0x00000000u,0x00000000u)));r1.xy=nativeValue24.xy;
vec4 nativeValue25=texture(C_t1_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue25.w;
vec4 nativeValue26=log2((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue27.w;
vec4 nativeValue28=exp2((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=texture(C_t0_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue29.x;
vec4 nativeValue30=log2((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue31.x;
vec4 nativeValue32=exp2((r1).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=((r0).wwww)*((r1).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(fma((r0).wwww,(v4).wwww,uintBitsToFloat(uvec4(0xba83126fu,0xba83126fu,0xba83126fu,0xba83126fu))));r1.x=nativeValue34.x;
vec4 nativeValue35=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3eaa7efau,0x3e9a9fbeu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f26a7f0u,0x3e1eb852u,0x00000000u)));r1.yz=nativeValue35.yz;
vec4 nativeValue36=((r0).xyzx)*((r1).xxxx);r2.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).xyzx)*(uintBitsToFloat(uvec4(0x41400000u,0x405db728u,0x3f614db5u,0x00000000u)));r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=sourceSat(((r1).xxxx)*((v0).zzzz));r0.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue44.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue45=((r1).yyyy)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)));r1.x=nativeValue45.x;
vec4 nativeValue46=fma((r1).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),(v0).wwww);r1.y=nativeValue46.y;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue47.zw;
vec4 nativeValue48=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue48.xy;
vec4 nativeValue49=((r3).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue49.zw;
vec4 nativeValue50=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue50.xy;
vec4 nativeValue51=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r1.z=nativeValue51.z;
vec4 nativeValue52=fma((r1).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.z=nativeValue52.z;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue53.z;
vec4 nativeValue54=(-((r1).yyyy))+((r1).zzzz);r1.y=nativeValue54.y;
vec4 nativeValue55=sourceSat(((r1).yyyy)/((r1).xxxx));r1.x=nativeValue55.x;
vec4 nativeValue56=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue58.y;
vec4 nativeValue59=sqrt((r1).yyyy);r1.y=nativeValue59.y;
vec4 nativeValue60=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue60.y;
vec4 nativeValue61=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue61.y;
vec4 nativeValue62=sqrt((r1).yyyy);r3.z=nativeValue62.z;
vec4 nativeValue63=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue63.y;
vec4 nativeValue64=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue64.z;
vec4 nativeValue65=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue65.z;
vec4 nativeValue66=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue66.y;
vec4 nativeValue67=((r0).wwww)*((r1).yyyy);r0.w=nativeValue67.w;
vec4 nativeValue68=((r1).xxxx)*((r0).wwww);r0.w=nativeValue68.w;
vec4 nativeValue69=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
