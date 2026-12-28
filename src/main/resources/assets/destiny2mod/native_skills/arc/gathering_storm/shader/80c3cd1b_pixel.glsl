#version 430
uniform vec4 C_cb0[108];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t23_s2;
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
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).yxzw;r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=fma((r0).xxxx,(C_cb0[98]).xxxx,(v0).yyyy);r0.x=nativeValue3.x;
vec4 nativeValue4=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue5.x;
vec4 nativeValue6=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue6.x;
vec4 nativeValue7=log2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*((v4).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=exp2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=fma((v0).xxyx,(C_cb0[14]).xxyx,(C_cb0[14]).zzwz);r0.yz=nativeValue10.yz;
vec4 nativeValue11=texture(C_t0_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue11.yz;
vec4 nativeValue12=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma((r0).yyzy,(C_cb0[101]).xxxx,(v0).xxyx);r0.yz=nativeValue13.yz;
vec4 nativeValue14=fma((r0).yyzy,(C_cb0[13]).xxyx,(C_cb0[13]).zzwz);r0.yz=nativeValue14.yz;
vec4 nativeValue15=texture(C_t1_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r0).yyyy,(v3).xxxx,(v3).yyyy));r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).xxxx)+((r0).yyyy);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue18.x;
vec4 nativeValue19=((r0).xxxx)*((v4).zzzz);r0.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(((v3).zzzz)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu))));r0.y=nativeValue20.y;
vec4 nativeValue21=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue24.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue25=((v0).xxxx)+((C_cb0[106]).xxxx);r1.x=nativeValue25.x;
vec4 nativeValue26=(v0).yyyy;r1.y=nativeValue26.y;
vec4 nativeValue27=fma((r1).xxyx,(C_cb0[16]).xxyx,(C_cb0[16]).zzwz);r0.yz=nativeValue27.yz;
vec4 nativeValue28=texture(C_t0_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue28.yz;
vec4 nativeValue29=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue29.yz;
vec4 nativeValue30=fma((r0).yyzy,(C_cb0[98]).xxxx,(r1).xxyx);r0.yz=nativeValue30.yz;
vec4 nativeValue31=fma((r0).yzyy,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r1.xy=nativeValue31.xy;
vec4 nativeValue32=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue32.xy;
vec4 nativeValue33=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue33.xy;
vec4 nativeValue34=fma((r1).xxyx,(C_cb0[101]).xxxx,(r0).yyzy);r0.yz=nativeValue34.yz;
vec4 nativeValue35=fma((r0).yyzy,(C_cb0[13]).xxyx,(C_cb0[13]).zzwz);r0.yz=nativeValue35.yz;
vec4 nativeValue36=texture(C_t1_s1,((r0).yzyy).xy).wyzx;r0.w=nativeValue36.w;
vec4 nativeValue37=((v0).xxxx)+((C_cb0[104]).xxxx);r1.x=nativeValue37.x;
vec4 nativeValue38=((v0).xxxx)+((C_cb0[105]).xxxx);r1.z=nativeValue38.z;
vec4 nativeValue39=(v0).yyyy;r1.yw=nativeValue39.yw;
vec4 nativeValue40=fma((r1).xyzw,(C_cb0[16]).xyxy,(C_cb0[16]).zwzw);r2.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=texture(C_t0_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue41.xy;
vec4 nativeValue42=texture(C_t0_s1,((r2).zwzz).xy).zwxy;r2.zw=nativeValue42.zw;
vec4 nativeValue43=((r2).xyzw)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r2.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r2).zzzw,(C_cb0[98]).xxxx,(r1).zzzw);r1.zw=nativeValue44.zw;
vec4 nativeValue45=fma((r2).xyxx,(C_cb0[98]).xxxx,(r1).xyxx);r1.xy=nativeValue45.xy;
vec4 nativeValue46=fma((r1).xyxx,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r2.xy=nativeValue46.xy;
vec4 nativeValue47=texture(C_t0_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue47.xy;
vec4 nativeValue48=((r2).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue48.xy;
vec4 nativeValue49=fma((r2).xyxx,(C_cb0[101]).xxxx,(r1).xyxx);r1.xy=nativeValue49.xy;
vec4 nativeValue50=fma((r1).xyxx,(C_cb0[13]).xyxx,(C_cb0[13]).zwzz);r1.xy=nativeValue50.xy;
vec4 nativeValue51=texture(C_t1_s1,((r1).xyxx).xy).wxyz;r0.y=nativeValue51.y;
vec4 nativeValue52=fma((r1).zwzz,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r1.xy=nativeValue52.xy;
vec4 nativeValue53=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue53.xy;
vec4 nativeValue54=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue54.xy;
vec4 nativeValue55=fma((r1).xyxx,(C_cb0[101]).xxxx,(r1).zwzz);r1.xy=nativeValue55.xy;
vec4 nativeValue56=fma((r1).xyxx,(C_cb0[13]).xyxx,(C_cb0[13]).zwzz);r1.xy=nativeValue56.xy;
vec4 nativeValue57=texture(C_t1_s1,((r1).xyxx).xy).wyxz;r0.z=nativeValue57.z;
vec4 nativeValue58=fma((v0).xyxx,(C_cb0[16]).xyxx,(C_cb0[16]).zwzz);r1.xy=nativeValue58.xy;
vec4 nativeValue59=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue59.xy;
vec4 nativeValue60=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue60.xy;
vec4 nativeValue61=((v5).xxxy)*((C_cb12[12]).zzzw);r1.zw=nativeValue61.zw;
vec4 nativeValue62=fma((r1).xyxx,(C_cb0[98]).xxxx,(r1).zwzz);r1.xy=nativeValue62.xy;
vec4 nativeValue63=((r1).zzzw)*((C_cb12[12]).xxxy);r1.zw=nativeValue63.zw;
vec4 nativeValue64=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue64.xy;
vec4 nativeValue65=texture(C_t23_s2,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).yyzw)+((r1).xxyz);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).yyzw)+((C_cb0[107]).xxyz);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x41200000u,0x41200000u,0x41200000u)));r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue74.zw;
vec4 nativeValue75=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue75.x;
vec4 nativeValue76=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue76.x;
vec4 nativeValue77=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue77.x;
vec4 nativeValue78=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue78.x;
vec4 nativeValue79=sourceSat(((r1).xxxx)+((r1).xxxx));r1.x=nativeValue79.x;
vec4 nativeValue80=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue80.x;
vec4 nativeValue81=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue81.x;
vec4 nativeValue82=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue82.x;
vec4 nativeValue83=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue83.xyz;
vec4 nativeValue84=(r0).xxxx;o0.w=nativeValue84.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
