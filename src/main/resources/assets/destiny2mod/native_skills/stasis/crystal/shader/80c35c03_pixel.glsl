#version 430
uniform vec4 C_cb0[110];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t3_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s4;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=texture(C_t2_s3,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(((r0).xxxx)*((v6).xxxx));r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue6.x;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue7.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue8=texture(C_t3_s3,((v0).xyxx).xy).zxyw;r0.yz=nativeValue8.yz;
vec4 nativeValue9=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3e19999au,0x3e19999au,0x00000000u)),(v0).xxyx);r0.yz=nativeValue9.yz;
vec4 nativeValue10=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbd99999au,0xbd99999au,0x00000000u)));r0.yz=nativeValue10.yz;
vec4 nativeValue11=fma((r0).zyzz,uintBitsToFloat(uvec4(0xbe19999au,0xbe800000u,0x00000000u,0x00000000u)),(v5).xyxx);r1.xy=nativeValue11.xy;
vec4 nativeValue12=roundEven((r1).xxxy);r1.zw=nativeValue12.zw;
vec4 nativeValue13=(-((r1).zwzz))+((r1).xyxx);r1.xy=nativeValue13.xy;
vec4 nativeValue14=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r1.zw=nativeValue14.zw;
vec4 nativeValue15=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue15.xy;
vec4 nativeValue16=fma(abs((r1).xxxy),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r1.zw=nativeValue16.zw;
vec4 nativeValue17=((r1).zwzz)*((r1).xyxx);r1.xy=nativeValue17.xy;
vec4 nativeValue18=fma((r1).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x3c23d70au,0x3c23d70au,0x00000000u)),(r0).yyzy);r0.yz=nativeValue18.yz;
vec4 nativeValue19=fma((r0).yyzy,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue19.yz;
vec4 nativeValue20=texture(C_t0_s3,((r0).yzyy).xy).wyzx;r0.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue21.zw;
vec4 nativeValue22=((v7).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue22.xy;
vec4 nativeValue23=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue23.xy;
vec4 nativeValue24=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue24.xy;
vec4 nativeValue25=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue25.x;
vec4 nativeValue26=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue26.x;
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue27.x;
vec4 nativeValue28=sourceSat(((r1).xxxx)+(-((v0).wwww)));r1.x=nativeValue28.x;
vec4 nativeValue29=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3fcccccdu,0x00000000u)));r0.yz=nativeValue29.yz;
vec4 nativeValue30=texture(C_t1_s4,((r0).wzww).xy).xyzw;r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=sourceMax((v5).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue33.y;
vec4 nativeValue34=log2((r0).yyyy);r0.y=nativeValue34.y;
vec4 nativeValue35=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue35.y;
vec4 nativeValue36=exp2((r0).yyyy);r0.y=nativeValue36.y;
vec4 nativeValue37=(-((r0).yyyy))+((r1).xyzx);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue38.y;
vec4 nativeValue39=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.y=nativeValue39.y;
vec4 nativeValue40=((r1).xxyz)/((r0).yyyy);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r0).yyzw)*((v6).yyyy);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue46.x;
vec4 nativeValue47=sqrt((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue48.y;
vec4 nativeValue49=sourceSat(fma((r1).xxxx,(C_cb0[109]).xxxx,(C_cb0[109]).yyyy));r1.x=nativeValue49.x;
vec4 nativeValue50=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r1).yyyy);r2.z=nativeValue51.z;
vec4 nativeValue52=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue52.y;
vec4 nativeValue53=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r0).yyzw)*((r3).wwww);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3c8142f6u,0x3ceece14u,0x3df4d057u)),(r3).xxyz);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue65.xyz;
vec4 nativeValue66=(r0).xxxx;o0.w=nativeValue66.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xy=(Native_TEXCOORD6).xy;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);// MC pickup display transfer only. Keep premultiplied radiance and
// limit obscuration to the portion illuminated in this render pass.
float mcIceCoverage=min(clamp(o0.a,0.,1.),max(0.,max(o0.r,max(o0.g,o0.b))));
o0.a=mcIceCoverage;
Native_SV_TARGET0.xyzw=o0.xyzw;}
