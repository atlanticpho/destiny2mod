#version 430
uniform vec4 C_cb0[123];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[122]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue4.zw;
vec4 nativeValue5=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=log2((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue7.x;
vec4 nativeValue8=exp2((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=texture(C_t1_s1,((r0).zwzz).xy).yxzw;r0.y=nativeValue9.y;
vec4 nativeValue10=log2((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue11.y;
vec4 nativeValue12=exp2((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue13.z;
vec4 nativeValue14=sqrt((r0).zzzz);r0.w=nativeValue14.w;
vec4 nativeValue15=inversesqrt((r0).zzzz);r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*((v2).xyzx);r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3ed00baau,0x3ed00baau,0x3ed00baau,0x3ed00baau)),uintBitsToFloat(uvec4(0xbd371434u,0xbd371434u,0xbd371434u,0xbd371434u))));r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(((r0).xxxx)*((v3).yyyy));r0.x=nativeValue20.x;
vec4 nativeValue21=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(((r0).xxxx)*((v0).zzzz));r2.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue23.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue24=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue24.x;
vec4 nativeValue25=inversesqrt((r0).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue27.x;
vec4 nativeValue28=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue28.x;
vec4 nativeValue29=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue29.x;
vec4 nativeValue30=log2((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=((r0).xxxx)*((C_cb0[114]).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=exp2((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue33.y;
vec4 nativeValue34=fma((C_cb0[115]).xxxx,(r0).yyyy,(r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue35.x;
vec4 nativeValue36=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf9ffd72u,0xbf9ffd72u,0xbf9ffd72u,0xbf9ffd72u)),uintBitsToFloat(uvec4(0x3f9ffd72u,0x3f9ffd72u,0x3f9ffd72u,0x3f9ffd72u))));r0.x=nativeValue36.x;
vec4 nativeValue37=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=fma((v0).xxyx,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r0.yz=nativeValue38.yz;
vec4 nativeValue39=texture(C_t0_s1,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=log2((r0).yyzw);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=exp2((r0).yyzw);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=sourceSat(fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f8e353fu,0x3f8e353fu,0x3f8e353fu)),uintBitsToFloat(uvec4(0x00000000u,0xbd6353f8u,0xbd6353f8u,0xbd6353f8u))));r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)*((v3).zzzz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yzwy)*(uintBitsToFloat(uvec4(0x3d9547e0u,0x3cb2b778u,0x3cdee99au,0x00000000u)));r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r0).xxxx)*((r2).xyzw);r0.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue53.x;
vec4 nativeValue54=sqrt((r1).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue55.y;
vec4 nativeValue56=sourceSat(fma((r1).xxxx,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r1.x=nativeValue56.x;
vec4 nativeValue57=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=sqrt((r1).yyyy);r2.z=nativeValue58.z;
vec4 nativeValue59=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue59.xy;
vec4 nativeValue60=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue60.y;
vec4 nativeValue61=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r0).xyzx,(r3).wwww,(r3).xyzx);r0.xyz=nativeValue64.xyz;
vec4 nativeValue65=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r2).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue67.yz;
vec4 nativeValue68=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue68.xy;
vec4 nativeValue69=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r1).xxxx,(r3).xyzw,(r4).xyzw);r1.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r1).xyzx,(C_cb13[1]).xxxx,(r0).xyzx);r0.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue74.zw;
vec4 nativeValue75=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue75.x;
vec4 nativeValue76=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue76.x;
vec4 nativeValue77=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue77.x;
vec4 nativeValue78=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue78.x;
vec4 nativeValue79=sourceSat(((r1).xxxx)+((r1).xxxx));r1.x=nativeValue79.x;
vec4 nativeValue80=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue80.x;
vec4 nativeValue81=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue81.x;
vec4 nativeValue82=((r0).wwww)*((r1).xxxx);r0.w=nativeValue82.w;
vec4 nativeValue83=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue83.xyz;
vec4 nativeValue84=(r0).wwww;o0.w=nativeValue84.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
