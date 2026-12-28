#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler3D C_t0_s1;
uniform sampler2D C_t3_s1;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s3;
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
vec4 nativeValue0=(v0).xyxx;r0.xy=nativeValue0.xy;
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).xyzx)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x00000000u)));r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=texture(C_t0_s1,((r0).xyzx).xyz).xyzw;r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x41a80000u,0x41a80000u,0x41a80000u,0x41a80000u)),uintBitsToFloat(uvec4(0xc1000001u,0xc1000001u,0xc1000001u,0xc1000001u))));r0.x=nativeValue4.x;
vec4 nativeValue5=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue5.x;
vec4 nativeValue6=texture(C_t3_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue6.y;
vec4 nativeValue7=log2((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue8.y;
vec4 nativeValue9=exp2((r0).yyyy);r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=log2((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[116]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue13.x;
vec4 nativeValue14=exp2((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(((r0).xxxx)*((v5).wwww));r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue16.x;
vec4 nativeValue17=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue19.y;
vec4 nativeValue20=sqrt((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue22.y;
vec4 nativeValue23=sqrt((r0).yyyy);r1.z=nativeValue23.z;
vec4 nativeValue24=((v6).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue24.xy;
vec4 nativeValue25=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue25.y;
vec4 nativeValue26=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue26.z;
vec4 nativeValue27=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue27.xy;
vec4 nativeValue28=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue28.xy;
vec4 nativeValue29=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue29.z;
vec4 nativeValue30=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue32.zw;
vec4 nativeValue33=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue33.y;
vec4 nativeValue34=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue34.y;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x40d55555u,0x40d55555u,0x40d55555u,0x40d55555u))));r0.y=nativeValue37.y;
vec4 nativeValue38=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3fe00000u,0x00000000u,0x00000000u)));r1.xy=nativeValue38.xy;
vec4 nativeValue39=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue41.yz;
vec4 nativeValue42=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)*((r0).wwww);r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*(uintBitsToFloat(uvec4(0x42480000u,0x42480000u,0x42480000u,0x42480000u)));r0.w=nativeValue44.w;
vec4 nativeValue45=fma((r0).yyzy,(r0).wwww,(v0).xxyx);r0.yz=nativeValue45.yz;
vec4 nativeValue46=((r0).zzzy)+((v5).xxxy);r1.xw=nativeValue46.xw;
vec4 nativeValue47=roundEven((r1).xwxx);r2.xy=nativeValue47.xy;
vec4 nativeValue48=((r1).xxxw)+(-((r2).xxxy));r1.xw=nativeValue48.xw;
vec4 nativeValue49=fma(abs((r1).xwxx),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue49.xy;
vec4 nativeValue50=((r1).xxxw)*((r2).xxxy);r1.xw=nativeValue50.xw;
vec4 nativeValue51=fma(abs((r1).xwxx),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r2.xy=nativeValue51.xy;
vec4 nativeValue52=((r1).xxxw)*((r2).xxxy);r1.xw=nativeValue52.xw;
vec4 nativeValue53=fma((r1).xxwx,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r0).yyzy);r0.yz=nativeValue53.yz;
vec4 nativeValue54=fma((r0).yyzy,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue54.yz;
vec4 nativeValue55=texture(C_t1_s1,((r0).yzyy).xy).yzxw;r1.z=nativeValue55.z;
vec4 nativeValue56=texture(C_t2_s3,((r1).zyzz).xy).wxyz;r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x4211e099u,0x4211e099u,0x4211e099u)));r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=(C_cb13[1]).wwww;r1.x=nativeValue60.x;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue61.z;
vec4 nativeValue62=((r0).yyzw)*((r1).xxxz);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).yyzw)*((C_cb13[1]).xxxw);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x3ec246e1u,0x3eeb393bu,0x00000000u,0x00000000u));r1.xy=nativeValue64.xy;
vec4 nativeValue65=(C_cb13[1]).xxxx;r1.z=nativeValue65.z;
vec4 nativeValue66=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue67.xyz;
vec4 nativeValue68=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue68.y;
vec4 nativeValue69=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue69.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
