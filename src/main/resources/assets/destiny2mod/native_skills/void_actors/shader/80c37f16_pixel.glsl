#version 430
uniform vec4 C_cb0[126];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=vec4(dot(((v5).xyxx).xy,((v0).xyxx).xy));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+((v5).zzzz);r0.x=nativeValue1.x;
vec4 nativeValue2=vec4(dot(((v4).xyxx).xy,((v0).xyxx).xy));r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)+((v4).zzzz);r0.y=nativeValue3.y;
vec4 nativeValue4=texture(C_t3_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue4.xy;
vec4 nativeValue5=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue5.xy;
vec4 nativeValue6=fma((r0).xyxx,(v4).wwww,(v0).xyxx);r0.xy=nativeValue6.xy;
vec4 nativeValue7=((r0).xxxy)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbe800000u,0xbf000000u)));r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue9.x;
vec4 nativeValue10=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r0.x=nativeValue10.x;
vec4 nativeValue11=(-(abs((r0).wwww)))+(abs((r0).zzzz));r0.y=nativeValue11.y;
vec4 nativeValue12=(abs((r0).wwww))+(abs((r0).zzzz));r1.x=nativeValue12.x;
vec4 nativeValue13=((r0).yyyy)/((r1).xxxx);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).zwzz))*0xffffffffu);r1.xy=nativeValue15.xy;
vec4 nativeValue16=uintBitsToFloat(uvec4(lessThan((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue16.zw;
vec4 nativeValue17=vec4(dot((abs((r0).zwzz)).xy,(abs((r0).zwzz)).xy));r2.y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xxxy)))+(floatBitsToUint((r1).zzzw)));r0.zw=nativeValue18.zw;
vec4 nativeValue19=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzw))));r0.zw=nativeValue19.zw;
vec4 nativeValue20=fma((r0).yyyy,(r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.y=nativeValue22.y;
vec4 nativeValue23=fract((r0).yyyy);r2.x=nativeValue23.x;
vec4 nativeValue24=fma((r2).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue24.yz;
vec4 nativeValue25=texture(C_t2_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat(fma((r0).yyyy,(v8).xxxx,(v8).yyyy));r0.y=nativeValue26.y;
vec4 nativeValue27=((v0).yyyx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f000000u)));r0.zw=nativeValue27.zw;
vec4 nativeValue28=texture(C_t1_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue29.x;
vec4 nativeValue30=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=sourceSat(((r0).xxxx)*((v10).yyyy));r0.x=nativeValue31.x;
vec4 nativeValue32=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue34.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue35=((C_cb0[13]).xxyz)*((C_cb0[14]).wwww);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue39.x;
vec4 nativeValue40=sqrt((r1).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(fma((r1).xxxx,(C_cb0[125]).xxxx,(C_cb0[125]).yyyy));r1.x=nativeValue42.x;
vec4 nativeValue43=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue43.y;
vec4 nativeValue44=sqrt((r1).yyyy);r2.z=nativeValue44.z;
vec4 nativeValue45=((v11).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue45.xy;
vec4 nativeValue46=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue46.y;
vec4 nativeValue47=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue53.yz;
vec4 nativeValue54=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue54.xy;
vec4 nativeValue55=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue60.zw;
vec4 nativeValue61=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue61.x;
vec4 nativeValue62=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue62.x;
vec4 nativeValue63=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue63.x;
vec4 nativeValue64=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue64.x;
vec4 nativeValue65=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue65.x;
vec4 nativeValue66=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue66.x;
vec4 nativeValue67=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue67.x;
vec4 nativeValue68=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=(r0).xxxx;o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD10;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v10.xy=(Native_TEXCOORD10).xy;v11.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
