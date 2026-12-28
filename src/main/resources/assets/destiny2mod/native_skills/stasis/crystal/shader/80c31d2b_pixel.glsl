#version 430
uniform vec4 C_cb0[121];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[2]).xyxx,(C_cb0[2]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((v0).xxxy,(C_cb0[3]).xxxy,(C_cb0[3]).zzzw);r0.zw=nativeValue1.zw;
vec4 nativeValue2=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue2.zw;
vec4 nativeValue3=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).zwzz,(C_cb0[98]).xxxx,(r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).zzzw,(C_cb0[98]).xxxx,(v0).xxxy);r0.zw=nativeValue5.zw;
vec4 nativeValue6=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue6.x;
vec4 nativeValue7=sourceSat(fma((r0).xxxx,(C_cb0[7]).xxxx,(C_cb0[7]).yyyy));r0.x=nativeValue7.x;
vec4 nativeValue8=texture(C_t2_s1,((r0).zwzz).xy).yxzw;r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue9.zw;
vec4 nativeValue10=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue10.z;
vec4 nativeValue11=sqrt((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*(uintBitsToFloat(uvec4(0x403d5960u,0x403d5960u,0x403d5960u,0x403d5960u)));r0.z=nativeValue12.z;
vec4 nativeValue13=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbf76b085u,0xbf76b085u,0xbf76b085u,0x00000000u)),(C_cb0[103]).xyzx);r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=sourceSat((r0).yyyy);r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue22.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue23=(C_cb0[10]).xxxx;r2.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.z=nativeValue24.z;
vec4 nativeValue25=((r1).xxyz)*((r2).xxxz);r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=(C_cb13[1]).wwww;r1.x=nativeValue26.x;
vec4 nativeValue27=(C_cb0[10]).xxxx;r1.z=nativeValue27.z;
vec4 nativeValue28=((r0).yyzw)*((r1).xxxz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yyzw)*((C_cb13[1]).xxxw);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r0).wwww)*((C_cb13[1]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).yyzy)*((C_cb8[7]).xxyx);r0.yz=nativeValue31.yz;
vec4 nativeValue32=((r0).wwww)*((C_cb8[7]).zzzz);r1.z=nativeValue32.z;
vec4 nativeValue33=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue33.w;
vec4 nativeValue34=sqrt((r0).wwww);r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue35.w;
vec4 nativeValue36=sourceSat(fma((r0).wwww,(C_cb0[120]).xxxx,(C_cb0[120]).yyyy));r0.w=nativeValue36.w;
vec4 nativeValue37=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue37.w;
vec4 nativeValue38=sqrt((r1).wwww);r2.z=nativeValue38.z;
vec4 nativeValue39=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue39.xy;
vec4 nativeValue40=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r1.w=nativeValue40.w;
vec4 nativeValue41=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r1).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r0).yzyy)*((r3).wwww);r1.xy=nativeValue44.xy;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x3e072b02u,0x3e79b77cu,0x00000000u,0x00000000u));r4.xy=nativeValue45.xy;
vec4 nativeValue46=(r3).wwww;r4.z=nativeValue46.z;
vec4 nativeValue47=fma((r1).xyzx,(r4).xyzx,(r3).xyzx);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r2).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue50.yz;
vec4 nativeValue51=intBitsToFloat(sourceFtoi((r0).yzyy));r2.xy=nativeValue51.xy;
vec4 nativeValue52=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=fma((r0).wwww,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r3).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r3).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue57.zw;
vec4 nativeValue58=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue58.x;
vec4 nativeValue59=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue59.x;
vec4 nativeValue60=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue60.x;
vec4 nativeValue61=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue61.x;
vec4 nativeValue62=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue62.x;
vec4 nativeValue63=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue63.x;
vec4 nativeValue64=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue64.x;
vec4 nativeValue65=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue66.xyz;
vec4 nativeValue67=(r0).xxxx;o0.w=nativeValue67.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
