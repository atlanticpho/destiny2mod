#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=texture(C_t2_s3,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=sourceSat(fma((r0).xxxx,(v1).wwww,uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r0.y=nativeValue1.y;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)),(v0).wwww);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.x=nativeValue3.x;
vec4 nativeValue4=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue4.z;
vec4 nativeValue5=sourceSat(((r0).yyyy)*((v0).zzzz));r1.w=nativeValue5.w;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue6.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue7=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue7.y;
vec4 nativeValue8=inversesqrt((r0).yyyy);r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.x=nativeValue10.x;
vec4 nativeValue11=inversesqrt((r2).xxxx);r2.x=nativeValue11.x;
vec4 nativeValue12=((r2).xxxx)*((v2).xyzx);r2.xyz=nativeValue12.xyz;
vec4 nativeValue13=vec4(dot(((r2).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue13.y;
vec4 nativeValue14=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue14.y;
vec4 nativeValue15=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=log2((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*((C_cb0[112]).xxxx);r0.y=nativeValue17.y;
vec4 nativeValue18=exp2((r0).yyyy);r0.y=nativeValue18.y;
vec4 nativeValue19=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue19.z;
vec4 nativeValue20=fma((C_cb0[113]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u,0xbf7ffcb9u)),uintBitsToFloat(uvec4(0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u,0x3f7ffcb9u))));r0.y=nativeValue22.y;
vec4 nativeValue23=(-((r0).yyyy))+((C_cb0[109]).xyzw);r2.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((v0).xxyx)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue24.yz;
vec4 nativeValue25=(-(abs((r0).zzzz)))+(abs((r0).yyyy));r0.w=nativeValue25.w;
vec4 nativeValue26=(abs((r0).zzzz))+(abs((r0).yyyy));r3.x=nativeValue26.x;
vec4 nativeValue27=((r0).wwww)/((r3).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yzyy))*0xffffffffu);r3.xy=nativeValue29.xy;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan((r0).yyyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.zw=nativeValue30.zw;
vec4 nativeValue31=vec4(dot((abs((r0).yzyy)).xy,(abs((r0).yzyy)).xy));r4.y=nativeValue31.y;
vec4 nativeValue32=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r3).xxyx)))+(floatBitsToUint((r3).zzwz)));r0.yz=nativeValue32.yz;
vec4 nativeValue33=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyzy))));r0.yz=nativeValue33.yz;
vec4 nativeValue34=fma((r0).wwww,(r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.y=nativeValue36.y;
vec4 nativeValue37=fract((r0).yyyy);r4.x=nativeValue37.x;
vec4 nativeValue38=fma((r4).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue38.yz;
vec4 nativeValue39=texture(C_t0_s3,((r0).yzyy).xy).wyzx;r0.w=nativeValue39.w;
vec4 nativeValue40=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue40.zw;
vec4 nativeValue41=((v3).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue41.xy;
vec4 nativeValue42=((r4).xyxx)*((C_cb12[12]).xyxx);r5.xy=nativeValue42.xy;
vec4 nativeValue43=intBitsToFloat(sourceFtoi((r5).xyxx));r3.xy=nativeValue43.xy;
vec4 nativeValue44=sourceLoad_t10(floatBitsToUint((r3).xyzw)).xyzw;r3.x=nativeValue44.x;
vec4 nativeValue45=fma((r3).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.x=nativeValue45.x;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).xxxx);r3.x=nativeValue46.x;
vec4 nativeValue47=(-((r0).xxxx))+((r3).xxxx);r0.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.x=nativeValue48.x;
vec4 nativeValue49=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3fbced92u,0x00000000u)));r0.yz=nativeValue49.yz;
vec4 nativeValue50=texture(C_t1_s4,((r0).wzww).xy).xwyz;r0.xzw=nativeValue50.xzw;
vec4 nativeValue51=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue52.xzw;
vec4 nativeValue53=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue53.xzw;
vec4 nativeValue54=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue54.xzw;
vec4 nativeValue55=((r0).xzwx)*(uintBitsToFloat(uvec4(0x407c76c8u,0x40e93540u,0x41ef1375u,0x00000000u)));r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r1).xxyz)*((C_cb13[1]).wwww);r0.xzw=nativeValue57.xzw;
vec4 nativeValue58=((r0).yyyy)*((r1).wwww);r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue59.xzw;
vec4 nativeValue60=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue60.xzw;
vec4 nativeValue61=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue61.x;
vec4 nativeValue62=sqrt((r1).xxxx);r1.x=nativeValue62.x;
vec4 nativeValue63=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(fma((r1).xxxx,(C_cb0[116]).xxxx,(C_cb0[116]).yyyy));r1.x=nativeValue64.x;
vec4 nativeValue65=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue65.y;
vec4 nativeValue66=sqrt((r1).yyyy);r4.z=nativeValue66.z;
vec4 nativeValue67=textureLod(C_t21_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue67.y;
vec4 nativeValue68=textureLod(C_t20_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r0).xxzw,(r2).wwww,(r2).xxyz);r0.xzw=nativeValue71.xzw;
vec4 nativeValue72=texture(C_t11_s1,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=texture(C_t13_s1,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue78.xzw;
vec4 nativeValue79=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue79.xyz;
vec4 nativeValue80=(r0).yyyy;o0.w=nativeValue80.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
