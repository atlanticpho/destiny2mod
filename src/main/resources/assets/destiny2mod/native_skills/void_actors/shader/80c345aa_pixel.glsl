#version 430
uniform vec4 C_cb0[125];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s3;
uniform sampler2D C_t2_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=fract((r0).zzzz);r0.x=nativeValue13.x;
vec4 nativeValue14=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t0_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue15.x;
vec4 nativeValue16=texture(C_t2_s3,((v0).xyxx).xy).yxzw;r0.y=nativeValue16.y;
vec4 nativeValue17=log2((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=exp2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue20.x;
vec4 nativeValue21=log2((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[124]).xxxx);r0.y=nativeValue22.y;
vec4 nativeValue23=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue23.x;
vec4 nativeValue24=exp2((r0).xxxx);r0.x=nativeValue24.x;
vec4 nativeValue25=sourceSat(fma((r0).xxxx,(v4).wwww,uintBitsToFloat(uvec4(0xbe5a0275u,0xbe5a0275u,0xbe5a0275u,0xbe5a0275u))));r0.x=nativeValue25.x;
vec4 nativeValue26=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(((r0).xxxx)*((v0).zzzz));r1.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue28.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue29=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue29.x;
vec4 nativeValue30=inversesqrt((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r0).wwww);r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).wwww)*((v2).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue35.x;
vec4 nativeValue36=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue38.x;
vec4 nativeValue39=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc03f0429u,0xc03f0429u,0xc03f0429u,0xc03f0429u)),uintBitsToFloat(uvec4(0x403451c2u,0x403451c2u,0x403451c2u,0x403451c2u))));r0.x=nativeValue39.x;
vec4 nativeValue40=fma((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbf800000u)),(C_cb0[106]).xyzw);r0.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r2.xy=nativeValue41.xy;
vec4 nativeValue42=texture(C_t0_s3,((r2).xyxx).xy).xyzw;r2.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue43.zw;
vec4 nativeValue44=((v5).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue44.xy;
vec4 nativeValue45=((r4).xxxy)*((C_cb12[12]).xxxy);r2.zw=nativeValue45.zw;
vec4 nativeValue46=intBitsToFloat(sourceFtoi((r2).zwzz));r3.xy=nativeValue46.xy;
vec4 nativeValue47=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzxw;r2.z=nativeValue47.z;
vec4 nativeValue48=fma((r2).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r2.z=nativeValue48.z;
vec4 nativeValue49=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r2).zzzz);r2.z=nativeValue49.z;
vec4 nativeValue50=((r2).zzzz)+(-((v0).wwww));r2.z=nativeValue50.z;
vec4 nativeValue51=sourceSat(((r2).zzzz)+((r2).zzzz));r2.z=nativeValue51.z;
vec4 nativeValue52=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue52.z;
vec4 nativeValue53=((r2).zzzz)+((C_cb0[12]).xxxx);r2.y=nativeValue53.y;
vec4 nativeValue54=(-((r2).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.z=nativeValue54.z;
vec4 nativeValue55=texture(C_t1_s4,((r2).xyxx).xy).xywz;r2.xyw=nativeValue55.xyw;
vec4 nativeValue56=((r2).xyxw)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0x00000000u,0xb486db1bu)));r2.xyw=nativeValue56.xyw;
vec4 nativeValue57=((r2).xyxw)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x00000000u,0x3f800002u)));r2.xyw=nativeValue57.xyw;
vec4 nativeValue58=sourceMax((r2).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyw=nativeValue58.xyw;
vec4 nativeValue59=((r2).xywx)*(uintBitsToFloat(uvec4(0x3eade69au,0x3e8c7d80u,0x3fdda9d2u,0x00000000u)));r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).zzzz)*((r0).wwww);r0.w=nativeValue62.w;
vec4 nativeValue63=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue65.x;
vec4 nativeValue66=sqrt((r1).xxxx);r1.x=nativeValue66.x;
vec4 nativeValue67=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue67.y;
vec4 nativeValue68=sourceSat(fma((r1).xxxx,(C_cb0[111]).xxxx,(C_cb0[111]).yyyy));r1.x=nativeValue68.x;
vec4 nativeValue69=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue69.y;
vec4 nativeValue70=sqrt((r1).yyyy);r4.z=nativeValue70.z;
vec4 nativeValue71=textureLod(C_t21_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue71.y;
vec4 nativeValue72=textureLod(C_t20_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((r0).xyzx,(r2).wwww,(r2).xyzx);r0.xyz=nativeValue75.xyz;
vec4 nativeValue76=texture(C_t11_s1,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=texture(C_t13_s1,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue83.xyz;
vec4 nativeValue84=(r0).wwww;o0.w=nativeValue84.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
