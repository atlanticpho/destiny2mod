#version 430
uniform vec4 C_cb0[130];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue1.x;
vec4 nativeValue2=sqrt((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue3.x;
vec4 nativeValue4=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*((C_cb0[115]).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu))));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue10.y;
vec4 nativeValue11=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue12.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue13=vec4(dot(((C_cb0[15]).xyxx).xy,((v0).xyxx).xy));r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)+((C_cb0[15]).zzzz);r1.x=nativeValue14.x;
vec4 nativeValue15=vec4(dot(((C_cb0[14]).xyxx).xy,((v0).xyxx).xy));r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).yyyy)+((C_cb0[14]).zzzz);r1.y=nativeValue16.y;
vec4 nativeValue17=texture(C_t0_s1,((r1).xyxx).xy).zxyw;r0.yz=nativeValue17.yz;
vec4 nativeValue18=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue18.yz;
vec4 nativeValue19=fma((r0).yyzy,(C_cb0[99]).xxxx,(v0).xxyx);r0.yz=nativeValue19.yz;
vec4 nativeValue20=((r0).yzyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue20.xy;
vec4 nativeValue21=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r0).wwww);r1.z=nativeValue22.z;
vec4 nativeValue23=sqrt((r0).wwww);r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x40494203u,0x40494203u,0x40494203u,0x40494203u)));r0.w=nativeValue24.w;
vec4 nativeValue25=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue25.w;
vec4 nativeValue26=log2((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*((C_cb0[108]).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=exp2((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf7fc654u,0xbf7fc654u,0xbf7fc654u,0x00000000u)),(C_cb0[109]).xyzx);r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r1).zzzz)*((C_cb0[101]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r1).xxyx,(r0).wwww,(r0).yyzy);r0.yz=nativeValue32.yz;
vec4 nativeValue33=vec4(dot(((C_cb0[13]).xyxx).xy,((r0).yzyy).xy));r0.w=nativeValue33.w;
vec4 nativeValue34=vec4(dot(((C_cb0[12]).xyxx).xy,((r0).yzyy).xy));r0.y=nativeValue34.y;
vec4 nativeValue35=((r0).yyyy)+((C_cb0[12]).zzzz);r1.y=nativeValue35.y;
vec4 nativeValue36=((r0).wwww)+((C_cb0[13]).zzzz);r1.x=nativeValue36.x;
vec4 nativeValue37=texture(C_t1_s1,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r2).xxyz)+((r0).yyzw);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r0).yyzw,(C_cb0[111]).xxyz,uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r0).yyzw)*((C_cb0[22]).zzzz);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue46.x;
vec4 nativeValue47=sqrt((r1).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue48.y;
vec4 nativeValue49=sourceSat(fma((r1).xxxx,(C_cb0[129]).xxxx,(C_cb0[129]).yyyy));r1.x=nativeValue49.x;
vec4 nativeValue50=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r1).yyyy);r2.z=nativeValue51.z;
vec4 nativeValue52=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue52.xy;
vec4 nativeValue53=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue53.y;
vec4 nativeValue54=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r0).yyzw,(r3).wwww,(r3).xxyz);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue60.yz;
vec4 nativeValue61=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue61.xy;
vec4 nativeValue62=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue67.zw;
vec4 nativeValue68=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue68.x;
vec4 nativeValue69=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue69.x;
vec4 nativeValue70=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue70.x;
vec4 nativeValue71=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue71.x;
vec4 nativeValue72=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue72.x;
vec4 nativeValue73=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue73.x;
vec4 nativeValue74=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue74.x;
vec4 nativeValue75=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue75.x;
vec4 nativeValue76=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue76.xyz;
vec4 nativeValue77=(r0).xxxx;o0.w=nativeValue77.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
