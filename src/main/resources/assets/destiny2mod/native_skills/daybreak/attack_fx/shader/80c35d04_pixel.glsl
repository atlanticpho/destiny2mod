#version 430
uniform vec4 C_cb0[134];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t1_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue7.x;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=log2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[113]).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=exp2((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue12.y;
vec4 nativeValue13=fma((C_cb0[114]).xxxx,(r0).yyyy,(r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0ff4906u,0xc0ff4906u,0xc0ff4906u,0xc0ff4906u)),uintBitsToFloat(uvec4(0x403264aeu,0x403264aeu,0x403264aeu,0x403264aeu))));r0.x=nativeValue15.x;
vec4 nativeValue16=(-((r0).xxxx))+((C_cb0[110]).xyzw);r0.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue17.xy;
vec4 nativeValue18=(-(abs((r1).yyyy)))+(abs((r1).xxxx));r1.z=nativeValue18.z;
vec4 nativeValue19=(abs((r1).yyyy))+(abs((r1).xxxx));r1.w=nativeValue19.w;
vec4 nativeValue20=((r1).zzzz)/((r1).wwww);r1.z=nativeValue20.z;
vec4 nativeValue21=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xyxx))*0xffffffffu);r2.xy=nativeValue22.xy;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r1).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.zw=nativeValue23.zw;
vec4 nativeValue24=vec4(dot((abs((r1).xyxx)).xy,(abs((r1).xyxx)).xy));r1.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r2).xyxx)))+(floatBitsToUint((r2).zwzz)));r2.xy=nativeValue25.xy;
vec4 nativeValue26=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r2).xyxx))));r2.xy=nativeValue26.xy;
vec4 nativeValue27=fma((r1).zzzz,(r2).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r1.z=nativeValue27.z;
vec4 nativeValue28=((r1).zzzz)*((r2).xxxx);r1.z=nativeValue28.z;
vec4 nativeValue29=((r1).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r1.z=nativeValue29.z;
vec4 nativeValue30=fract((r1).zzzz);r1.x=nativeValue30.x;
vec4 nativeValue31=fma((r1).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue31.xy;
vec4 nativeValue32=texture(C_t0_s2,((r1).xyxx).xy).xyzw;r1.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue33.zw;
vec4 nativeValue34=((v3).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue34.xy;
vec4 nativeValue35=((r3).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue35.zw;
vec4 nativeValue36=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue36.xy;
vec4 nativeValue37=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r1.z=nativeValue37.z;
vec4 nativeValue38=fma((r1).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.z=nativeValue38.z;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue39.z;
vec4 nativeValue40=texture(C_t2_s2,((v0).xyxx).xy).yzwx;r1.w=nativeValue40.w;
vec4 nativeValue41=fma((r1).wwww,uintBitsToFloat(uvec4(0x3ea10625u,0x3ea10625u,0x3ea10625u,0x3ea10625u)),(v0).wwww);r2.x=nativeValue41.x;
vec4 nativeValue42=((r2).xxxx)+(uintBitsToFloat(uvec4(0x3e0a233au,0x3e0a233au,0x3e0a233au,0x3e0a233au)));r2.x=nativeValue42.x;
vec4 nativeValue43=((r1).zzzz)+(-((r2).xxxx));r1.z=nativeValue43.z;
vec4 nativeValue44=fma((r1).wwww,uintBitsToFloat(uvec4(0x3f2c9eecu,0x3f2c9eecu,0x3f2c9eecu,0x3f2c9eecu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r2.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r1).wwww,(C_cb0[133]).xxxx,uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r1.w=nativeValue45.w;
vec4 nativeValue46=sourceSat(((r1).wwww)*((v0).zzzz));r4.w=nativeValue46.w;
vec4 nativeValue47=sourceSat(((r1).zzzz)/((r2).xxxx));r1.z=nativeValue47.z;
vec4 nativeValue48=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue48.z;
vec4 nativeValue49=((r1).zzzz)+((v1).wwww);r1.y=nativeValue49.y;
vec4 nativeValue50=(-((r1).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue50.z;
vec4 nativeValue51=texture(C_t1_s3,((r1).xyxx).xy).xywz;r1.xyw=nativeValue51.xyw;
vec4 nativeValue52=((r1).xyxw)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0x00000000u,0xb486db1bu)));r1.xyw=nativeValue52.xyw;
vec4 nativeValue53=((r1).xyxw)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x00000000u,0x3f800002u)));r1.xyw=nativeValue53.xyw;
vec4 nativeValue54=sourceMax((r1).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyw=nativeValue54.xyw;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue55.x;
vec4 nativeValue56=(C_cb0[12]).wwww;r2.yz=nativeValue56.yz;
vec4 nativeValue57=((r1).xyxw)*((r2).xyxz);r1.xyw=nativeValue57.xyw;
vec4 nativeValue58=(C_cb0[12]).wwww;r2.x=nativeValue58.x;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x3e4e5e24u,0x3d1ea572u,0x00000000u));r2.yz=nativeValue59.yz;
vec4 nativeValue60=((r1).xywx)*((r2).xyzx);r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r0).xyzw)*((r4).xyzw);r0.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue62.x;
vec4 nativeValue63=((r0).wwww)*((r1).xxxx);r0.w=nativeValue63.w;
vec4 nativeValue64=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue66.x;
vec4 nativeValue67=sqrt((r1).xxxx);r1.x=nativeValue67.x;
vec4 nativeValue68=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue68.x;
vec4 nativeValue69=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue69.x;
vec4 nativeValue70=sqrt((r1).xxxx);r3.z=nativeValue70.z;
vec4 nativeValue71=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue71.x;
vec4 nativeValue72=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue72.y;
vec4 nativeValue73=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue73.y;
vec4 nativeValue74=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue74.x;
vec4 nativeValue75=((r0).wwww)*((r1).xxxx);r0.w=nativeValue75.w;
vec4 nativeValue76=((r1).zzzz)*((r0).wwww);r0.w=nativeValue76.w;
vec4 nativeValue77=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue77.xyz;
vec4 nativeValue78=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((r0).wwww);o0.w=nativeValue79.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
