#version 430
uniform vec4 C_cb0[127];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=vec4(dot(((C_cb0[15]).xyxx).xy,((v0).xyxx).xy));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+((C_cb0[15]).zzzz);r0.x=nativeValue1.x;
vec4 nativeValue2=vec4(dot(((C_cb0[14]).xyxx).xy,((v0).xyxx).xy));r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)+((C_cb0[14]).zzzz);r0.y=nativeValue3.y;
vec4 nativeValue4=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue4.xy;
vec4 nativeValue5=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue5.xy;
vec4 nativeValue6=fma((r0).xxxy,(C_cb0[102]).xxxx,(v0).xxxy);r0.zw=nativeValue6.zw;
vec4 nativeValue7=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue7.zw;
vec4 nativeValue8=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue8.z;
vec4 nativeValue9=sqrt((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41c80003u,0xc0b1c71du)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1100002u,0x40160b63u))));r0.zw=nativeValue10.zw;
vec4 nativeValue11=log2((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*((C_cb0[110]).xxxx);r0.z=nativeValue12.z;
vec4 nativeValue13=exp2((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).wwww)*((r0).zzzz);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(((r0).zzzz)*((v4).xxxx));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue16.w;
vec4 nativeValue17=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue18.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue19=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue19.xy;
vec4 nativeValue20=log2(abs((r1).xxxy));r1.zw=nativeValue20.zw;
vec4 nativeValue21=((r1).zzzw)*((C_cb0[98]).xxxx);r1.zw=nativeValue21.zw;
vec4 nativeValue22=exp2((r1).zzzw);r1.zw=nativeValue22.zw;
vec4 nativeValue23=(-((r1).wwww))+((r1).zzzz);r0.w=nativeValue23.w;
vec4 nativeValue24=((r1).wwww)+((r1).zzzz);r2.x=nativeValue24.x;
vec4 nativeValue25=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r1.z=nativeValue25.z;
vec4 nativeValue26=log2((r1).zzzz);r1.z=nativeValue26.z;
vec4 nativeValue27=((r1).zzzz)*((C_cb0[97]).xxxx);r1.z=nativeValue27.z;
vec4 nativeValue28=exp2((r1).zzzz);r3.y=nativeValue28.y;
vec4 nativeValue29=((r0).wwww)/((r2).xxxx);r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue30.w;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xxxy))*0xffffffffu);r1.zw=nativeValue31.zw;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan((r1).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.xy=nativeValue32.xy;
vec4 nativeValue33=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).zwzz)))+(floatBitsToUint((r1).xyxx)));r1.xy=nativeValue33.xy;
vec4 nativeValue34=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue34.xy;
vec4 nativeValue35=fma((r0).wwww,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)*((r1).xxxx);r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue37.w;
vec4 nativeValue38=fract((r0).wwww);r3.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).xyxx,(C_cb0[102]).xxxx,(r3).xyxx);r0.xy=nativeValue39.xy;
vec4 nativeValue40=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue40.xy;
vec4 nativeValue41=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue41.x;
vec4 nativeValue42=sourceSat(fma((r0).xxxx,(v3).xxxx,(v3).yyyy));r0.x=nativeValue42.x;
vec4 nativeValue43=fma((r0).xxxx,(C_cb0[106]).xyxz,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0x00000000u,0xb486db1bu)));r0.xyw=nativeValue43.xyw;
vec4 nativeValue44=((r0).xyxw)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x00000000u,0x3f800002u)));r0.xyw=nativeValue44.xyw;
vec4 nativeValue45=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue45.xyw;
vec4 nativeValue46=((r0).xyxw)*((v4).yyyy);r0.xyw=nativeValue46.xyw;
vec4 nativeValue47=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue47.xyw;
vec4 nativeValue48=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue50.x;
vec4 nativeValue51=sqrt((r1).xxxx);r1.x=nativeValue51.x;
vec4 nativeValue52=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue52.y;
vec4 nativeValue53=sourceSat(fma((r1).xxxx,(C_cb0[126]).xxxx,(C_cb0[126]).yyyy));r1.x=nativeValue53.x;
vec4 nativeValue54=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue54.y;
vec4 nativeValue55=sqrt((r1).yyyy);r2.z=nativeValue55.z;
vec4 nativeValue56=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue56.xy;
vec4 nativeValue57=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue57.y;
vec4 nativeValue58=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r0).xyxw,(r3).wwww,(r3).xyxz);r0.xyw=nativeValue61.xyw;
vec4 nativeValue62=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue64.yz;
vec4 nativeValue65=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue65.xy;
vec4 nativeValue66=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r1).xyxz,(C_cb13[1]).xxxx,(r0).xyxw);r0.xyw=nativeValue70.xyw;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue71.zw;
vec4 nativeValue72=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue72.x;
vec4 nativeValue73=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue73.x;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue74.x;
vec4 nativeValue75=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue75.x;
vec4 nativeValue76=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue76.x;
vec4 nativeValue77=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue77.x;
vec4 nativeValue78=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue78.x;
vec4 nativeValue79=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue79.z;
vec4 nativeValue80=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue80.xyz;
vec4 nativeValue81=(r0).zzzz;o0.w=nativeValue81.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xy=(Native_TEXCOORD4).xy;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
