#version 430
uniform vec4 C_cb0[12];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t2_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*(uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x42480000u)));r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xyxx,(r0).zzzz,(v0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=((r0).yyyx)+((v5).xxxy);r0.zw=nativeValue5.zw;
vec4 nativeValue6=roundEven((r0).zwzz);r1.xy=nativeValue6.xy;
vec4 nativeValue7=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue9.zw;
vec4 nativeValue10=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue10.xy;
vec4 nativeValue11=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue11.zw;
vec4 nativeValue12=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue15.zw;
vec4 nativeValue16=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue16.xy;
vec4 nativeValue17=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue17.zw;
vec4 nativeValue18=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue18.xy;
vec4 nativeValue19=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue19.z;
vec4 nativeValue20=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue20.z;
vec4 nativeValue21=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue22.z;
vec4 nativeValue23=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40d55555u,0x40d55555u,0x40d55555u,0x40d55555u))));r0.z=nativeValue23.z;
vec4 nativeValue24=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue24.y;
vec4 nativeValue25=texture(C_t1_s3,((r0).xyxx).xy).xwyz;r0.xzw=nativeValue25.xzw;
vec4 nativeValue26=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue27.xzw;
vec4 nativeValue28=log2((C_cb0[11]).xxxx);r1.x=nativeValue28.x;
vec4 nativeValue29=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue29.x;
vec4 nativeValue30=exp2((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=((r1).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r1.x=nativeValue31.x;
vec4 nativeValue32=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.x=nativeValue32.x;
vec4 nativeValue33=((r0).xxzw)/((r1).xxxx);r0.xzw=nativeValue33.xzw;
vec4 nativeValue34=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue34.xzw;
vec4 nativeValue35=texture(C_t2_s2,((v0).xyxx).xy).xyzw;r1.x=nativeValue35.x;
vec4 nativeValue36=log2((r1).xxxx);r1.x=nativeValue36.x;
vec4 nativeValue37=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue37.x;
vec4 nativeValue38=exp2((r1).xxxx);r1.x=nativeValue38.x;
vec4 nativeValue39=sourceSat(((r1).xxxx)*((v5).zzzz));r1.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxzw)*((r1).xxxx);r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).xxzw)*((C_cb0[11]).yyyy);r0.xzw=nativeValue41.xzw;
vec4 nativeValue42=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue42.xzw;
vec4 nativeValue43=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue43.xzw;
vec4 nativeValue44=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue44.xzw;
vec4 nativeValue45=sourceSat(((r1).xxxx)*((v0).zzzz));r1.x=nativeValue45.x;
vec4 nativeValue46=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.yzw=nativeValue46.yzw;
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue47.y;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue48.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue49=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue49.y;
vec4 nativeValue50=sqrt((r1).yyyy);r1.y=nativeValue50.y;
vec4 nativeValue51=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue51.y;
vec4 nativeValue52=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue52.y;
vec4 nativeValue53=sqrt((r1).yyyy);r2.z=nativeValue53.z;
vec4 nativeValue54=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue54.y;
vec4 nativeValue55=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue55.z;
vec4 nativeValue56=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue56.z;
vec4 nativeValue57=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue58.x;
vec4 nativeValue59=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue59.y;
vec4 nativeValue60=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue60.xyz;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue61.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
