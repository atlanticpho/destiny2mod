#version 430
uniform vec4 C_cb0[108];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=texture(C_t2_s3,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=sourceSat(((r0).xxxx)*((v1).wwww));r0.y=nativeValue1.y;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3fe4fdf4u,0x00000000u,0x3f11eb85u,0x00000000u)),uintBitsToFloat(uvec4(0x3e581062u,0x00000000u,0x3cb43958u,0x00000000u)));r0.xz=nativeValue2.xz;
vec4 nativeValue3=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue3.w;
vec4 nativeValue4=sourceSat(((r0).yyyy)*((v0).zzzz));r1.w=nativeValue4.w;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue5.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue6=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue6.y;
vec4 nativeValue7=inversesqrt((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((v1).xyzx);r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue9.y;
vec4 nativeValue10=inversesqrt((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((v2).xyzx);r3.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz));r0.y=nativeValue12.y;
vec4 nativeValue13=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue13.y;
vec4 nativeValue14=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue14.y;
vec4 nativeValue15=fma(-((r0).yyyy),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xc02aa4d7u,0xc02aa4d7u,0xc02aa4d7u,0xc02aa4d7u)),uintBitsToFloat(uvec4(0x401005ffu,0x401005ffu,0x401005ffu,0x401005ffu))));r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbf800000u)),(C_cb0[101]).xyzw);r2.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((v0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.yw=nativeValue18.yw;
vec4 nativeValue19=texture(C_t3_s3,((r0).ywyy).xy).zxwy;r0.yw=nativeValue19.yw;
vec4 nativeValue20=fma((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x3dcccccdu,0x00000000u,0x3dcccccdu)),(v0).xxxy);r0.yw=nativeValue20.yw;
vec4 nativeValue21=((r0).yyyw)+(uintBitsToFloat(uvec4(0x00000000u,0xbd4ccccdu,0x00000000u,0xbd4ccccdu)));r0.yw=nativeValue21.yw;
vec4 nativeValue22=fma((r0).yyyw,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.yw=nativeValue22.yw;
vec4 nativeValue23=texture(C_t0_s3,((r0).ywyy).xy).zxwy;r0.y=nativeValue23.y;
vec4 nativeValue24=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)));r0.x=nativeValue24.x;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au)),(v0).wwww);r0.z=nativeValue25.z;
vec4 nativeValue26=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue26.zw;
vec4 nativeValue27=((v3).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue27.xy;
vec4 nativeValue28=((r4).xyxx)*((C_cb12[12]).xyxx);r5.xy=nativeValue28.xy;
vec4 nativeValue29=intBitsToFloat(sourceFtoi((r5).xyxx));r3.xy=nativeValue29.xy;
vec4 nativeValue30=sourceLoad_t10(floatBitsToUint((r3).xyzw)).xyzw;r3.x=nativeValue30.x;
vec4 nativeValue31=fma((r3).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.x=nativeValue31.x;
vec4 nativeValue32=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).xxxx);r3.x=nativeValue32.x;
vec4 nativeValue33=(-((r0).zzzz))+((r3).xxxx);r0.z=nativeValue33.z;
vec4 nativeValue34=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue34.x;
vec4 nativeValue35=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)+((C_cb0[17]).yyyy);r0.w=nativeValue36.w;
vec4 nativeValue37=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=texture(C_t1_s4,((r0).ywyy).xy).wxyz;r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r0).yyzw)*((C_cb0[14]).xxyz);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r0).yzwy)*(uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x00000000u)));r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).xxxx)*((r1).wwww);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue49.x;
vec4 nativeValue50=sqrt((r1).xxxx);r1.x=nativeValue50.x;
vec4 nativeValue51=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(fma((r1).xxxx,(C_cb0[107]).xxxx,(C_cb0[107]).yyyy));r1.x=nativeValue52.x;
vec4 nativeValue53=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue53.y;
vec4 nativeValue54=sqrt((r1).yyyy);r4.z=nativeValue54.z;
vec4 nativeValue55=textureLod(C_t21_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue55.y;
vec4 nativeValue56=textureLod(C_t20_s2,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=texture(C_t11_s1,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=texture(C_t13_s1,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue67.xyz;
vec4 nativeValue68=(r0).xxxx;o0.w=nativeValue68.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
