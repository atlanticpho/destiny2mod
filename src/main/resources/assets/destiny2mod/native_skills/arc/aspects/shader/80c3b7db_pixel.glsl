#version 430
uniform vec4 C_cb0[129];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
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
vec4 r0,r1,r2;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=fract((r0).zzzz);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.z=nativeValue13.z;
vec4 nativeValue14=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue14.x;
vec4 nativeValue15=sqrt((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f86bca5u,0x3f86bca5u,0x3f86bca5u,0x3f86bca5u)),uintBitsToFloat(uvec4(0xbd5794a7u,0xbd5794a7u,0xbd5794a7u,0xbd5794a7u))));r0.x=nativeValue16.x;
vec4 nativeValue17=log2((r0).zzzz);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*((C_cb0[98]).xxxx);r0.z=nativeValue18.z;
vec4 nativeValue19=((r0).yyyy)*((C_cb0[105]).xxxx);r0.y=nativeValue19.y;
vec4 nativeValue20=exp2((r0).yyyy);r1.z=nativeValue20.z;
vec4 nativeValue21=fma((r1).xxxz,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.yw=nativeValue21.yw;
vec4 nativeValue22=texture(C_t1_s1,((r0).ywyy).xy).yxzw;r0.y=nativeValue22.y;
vec4 nativeValue23=exp2((r0).zzzz);r1.y=nativeValue23.y;
vec4 nativeValue24=fma((r1).xxxy,(C_cb0[11]).xxxy,(C_cb0[11]).zzzw);r0.zw=nativeValue24.zw;
vec4 nativeValue25=fma((r1).yxyy,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r1.xy=nativeValue25.xy;
vec4 nativeValue26=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue26.x;
vec4 nativeValue27=texture(C_t0_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue27.z;
vec4 nativeValue28=(-((r1).xxxx))+((r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0xbf8ccccdu,0xbf8ccccdu,0xbf8ccccdu,0xbf8ccccdu)),uintBitsToFloat(uvec4(0x3d683e42u,0x3d683e42u,0x3d683e42u,0x3d683e42u)));r0.z=nativeValue29.z;
vec4 nativeValue30=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue30.z;
vec4 nativeValue31=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)),uintBitsToFloat(uvec4(0xbe70a3d7u,0xbe70a3d7u,0xbe70a3d7u,0xbe70a3d7u)));r0.z=nativeValue31.z;
vec4 nativeValue32=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue32.z;
vec4 nativeValue33=fma((r0).zzzz,(C_cb0[104]).xxxx,(r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=fma((r0).yyyy,uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x41000000u)),uintBitsToFloat(uvec4(0xc0066666u,0xc0066666u,0xc0066666u,0xc0066666u)));r0.y=nativeValue34.y;
vec4 nativeValue35=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue35.y;
vec4 nativeValue36=sourceMin((r0).yyyy,(C_cb0[110]).xxxx);r0.y=nativeValue36.y;
vec4 nativeValue37=sourceMax((v3).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue37.z;
vec4 nativeValue38=log2((r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue39.z;
vec4 nativeValue40=exp2((r0).zzzz);r0.z=nativeValue40.z;
vec4 nativeValue41=(-((r0).zzzz))+((r0).yyyy);r0.y=nativeValue41.y;
vec4 nativeValue42=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue42.z;
vec4 nativeValue43=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).yyyy)/((r0).zzzz);r0.y=nativeValue44.y;
vec4 nativeValue45=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((C_cb0[14]).xxyz);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yzwy)*(uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x41000000u,0x00000000u)));r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue48.y;
vec4 nativeValue49=inversesqrt((r0).yyyy);r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.x=nativeValue51.x;
vec4 nativeValue52=inversesqrt((r2).xxxx);r2.x=nativeValue52.x;
vec4 nativeValue53=((r2).xxxx)*((v2).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r2).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue54.y;
vec4 nativeValue55=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue55.y;
vec4 nativeValue56=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue56.y;
vec4 nativeValue57=log2((r0).yyyy);r0.y=nativeValue57.y;
vec4 nativeValue58=((r0).yyyy)*((C_cb0[127]).xxxx);r0.y=nativeValue58.y;
vec4 nativeValue59=exp2((r0).yyyy);r0.y=nativeValue59.y;
vec4 nativeValue60=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue60.z;
vec4 nativeValue61=fma((C_cb0[128]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue62.y;
vec4 nativeValue63=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u)),uintBitsToFloat(uvec4(0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u))));r0.y=nativeValue63.y;
vec4 nativeValue64=(-((r0).yyyy))+((C_cb0[124]).xyzw);r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=texture(C_t2_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue65.y;
vec4 nativeValue66=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue66.x;
vec4 nativeValue67=fma((r0).xxxx,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy);r0.x=nativeValue67.x;
vec4 nativeValue68=sourceSat(((r0).xxxx)*((v3).zzzz));r0.x=nativeValue68.x;
vec4 nativeValue69=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue69.w;
vec4 nativeValue70=((r1).xyzw)*((r2).xyzw);r0.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue73.x;
vec4 nativeValue74=((r0).wwww)*((r1).xxxx);r0.w=nativeValue74.w;
vec4 nativeValue75=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue75.x;
vec4 nativeValue76=sqrt((r1).xxxx);r1.x=nativeValue76.x;
vec4 nativeValue77=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue77.x;
vec4 nativeValue78=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue78.x;
vec4 nativeValue79=sqrt((r1).xxxx);r1.z=nativeValue79.z;
vec4 nativeValue80=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue80.xy;
vec4 nativeValue81=textureLod(C_t21_s2,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue81.z;
vec4 nativeValue82=textureLod(C_t20_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue82.w;
vec4 nativeValue83=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue83.xy;
vec4 nativeValue84=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue84.xy;
vec4 nativeValue85=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue85.x;
vec4 nativeValue86=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue86.x;
vec4 nativeValue87=((r0).wwww)*((r1).xxxx);r0.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue88.zw;
vec4 nativeValue89=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue89.x;
vec4 nativeValue90=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue90.x;
vec4 nativeValue91=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue91.x;
vec4 nativeValue92=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue92.x;
vec4 nativeValue93=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x40aaaaabu,0x40aaaaabu,0x40aaaaabu,0x40aaaaabu))));r1.x=nativeValue93.x;
vec4 nativeValue94=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue94.x;
vec4 nativeValue95=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue95.x;
vec4 nativeValue96=((r0).wwww)*((r1).xxxx);r0.w=nativeValue96.w;
vec4 nativeValue97=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue97.xyz;
vec4 nativeValue98=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue98.x;
vec4 nativeValue99=((r0).xxxx)*((r0).wwww);o0.w=nativeValue99.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
