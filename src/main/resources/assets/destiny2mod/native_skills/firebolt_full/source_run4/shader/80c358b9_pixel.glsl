#version 430
uniform vec4 C_cb0[126];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r1.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r0.w=nativeValue6.w;
vec4 nativeValue7=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)*((r0).xxxx);r0.y=nativeValue9.y;
vec4 nativeValue10=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=log2((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=((r0).xxxx)*((C_cb0[118]).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=exp2((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40ce739fu,0x40ce739fu,0x40ce739fu,0x40ce739fu)));r0.z=nativeValue15.z;
vec4 nativeValue16=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xc06b4b49u,0xc06b4b49u,0xc06b4b49u,0xc06b4b49u)),uintBitsToFloat(uvec4(0x406b4b49u,0x406b4b49u,0x406b4b49u,0x406b4b49u))));r0.y=nativeValue16.y;
vec4 nativeValue17=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).yyyy)*((r0).wwww);r0.y=nativeValue19.y;
vec4 nativeValue20=fma((v0).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.zw=nativeValue20.zw;
vec4 nativeValue21=texture(C_t4_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue21.zw;
vec4 nativeValue22=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue22.zw;
vec4 nativeValue23=fma((r0).zzzw,(C_cb0[125]).xxxx,(v0).xxxy);r0.zw=nativeValue23.zw;
vec4 nativeValue24=((r0).zwzz)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x00000000u,0x00000000u)));r1.xy=nativeValue24.xy;
vec4 nativeValue25=texture(C_t2_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue25.x;
vec4 nativeValue26=texture(C_t3_s1,((r0).zwzz).xy).yxzw;r1.y=nativeValue26.y;
vec4 nativeValue27=fma((r0).zzzw,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue27.zw;
vec4 nativeValue28=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.z=nativeValue28.z;
vec4 nativeValue29=sourceSat((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue30.x;
vec4 nativeValue31=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue31.y;
vec4 nativeValue32=sourceSat(((r0).yyyy)*((v4).yyyy));r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(((r0).yyyy)*((v0).zzzz));r1.w=nativeValue33.w;
vec4 nativeValue34=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue34.y;
vec4 nativeValue35=fma((C_cb0[119]).xxxx,(r0).yyyy,(r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0cb5e46u,0xc0cb5e46u,0xc0cb5e46u,0xc0cb5e46u)),uintBitsToFloat(uvec4(0x405b117bu,0x405b117bu,0x405b117bu,0x405b117bu))));r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf51f05fu,0xbf51f05fu,0xbf51f05fu,0xbf800000u)),(C_cb0[115]).xyzw);r2.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue39.zw;
vec4 nativeValue40=((v5).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue40.xy;
vec4 nativeValue41=((r4).xyxx)*((C_cb12[12]).xyxx);r0.xy=nativeValue41.xy;
vec4 nativeValue42=intBitsToFloat(sourceFtoi((r0).xyxx));r3.xy=nativeValue42.xy;
vec4 nativeValue43=sourceLoad_t10(floatBitsToUint((r3).xyzw)).xyzw;r0.x=nativeValue43.x;
vec4 nativeValue44=fma((r0).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)+(-((v0).wwww));r0.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.x=nativeValue47.x;
vec4 nativeValue48=((r0).xxxx)*((v3).zzzz);r0.w=nativeValue48.w;
vec4 nativeValue49=texture(C_t1_s1,((r0).zwzz).xy).xyzw;r0.x=nativeValue49.x;
vec4 nativeValue50=sourceSat(fma((r0).xxxx,(v3).xxxx,(v3).yyyy));r0.x=nativeValue50.x;
vec4 nativeValue51=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.x=nativeValue51.x;
vec4 nativeValue52=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.x=nativeValue52.x;
vec4 nativeValue53=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r3.x=nativeValue54.x;
vec4 nativeValue55=(v4).zzzz;r3.yz=nativeValue55.yz;
vec4 nativeValue56=((r0).xxxx)*((r3).xyzx);r0.xyz=nativeValue56.xyz;
vec4 nativeValue57=(v4).zzzz;r3.x=nativeValue57.x;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x00000000u,0x3e932b77u,0x3d97fd82u,0x00000000u));r3.yz=nativeValue58.yz;
vec4 nativeValue59=((r0).xyzx)*((r3).xyzx);r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r1).xyzw)*((r2).xyzw);r0.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue61.x;
vec4 nativeValue62=((r0).wwww)*((r1).xxxx);r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue65.x;
vec4 nativeValue66=sqrt((r1).xxxx);r1.x=nativeValue66.x;
vec4 nativeValue67=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue67.x;
vec4 nativeValue68=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue68.x;
vec4 nativeValue69=sqrt((r1).xxxx);r4.z=nativeValue69.z;
vec4 nativeValue70=textureLod(C_t21_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue70.x;
vec4 nativeValue71=textureLod(C_t20_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r1.y=nativeValue71.y;
vec4 nativeValue72=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.y=nativeValue72.y;
vec4 nativeValue73=fma((r1).xxxx,(r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue73.x;
vec4 nativeValue74=((r0).wwww)*((r1).xxxx);r0.w=nativeValue74.w;
vec4 nativeValue75=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue75.xyz;
vec4 nativeValue76=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue76.x;
vec4 nativeValue77=((r0).xxxx)*((r0).wwww);o0.w=nativeValue77.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
