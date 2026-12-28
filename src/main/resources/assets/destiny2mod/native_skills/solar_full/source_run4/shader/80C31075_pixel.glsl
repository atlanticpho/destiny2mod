#version 430
uniform vec4 C_cb0[115];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t1_s3;
uniform sampler2D C_t0_s3;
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
vec4 nativeValue0=((v0).xyyx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf800000u,0x00000000u)));r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.w=nativeValue1.w;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r1.x=nativeValue2.x;
vec4 nativeValue3=((r0).wwww)/((r1).xxxx);r0.w=nativeValue3.w;
vec4 nativeValue4=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue4.w;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).wwww,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)*((r1).xxxx);r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue11.w;
vec4 nativeValue12=fract((r0).wwww);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=fma(abs((r0).xzxx),uintBitsToFloat(uvec4(0xc2200000u,0xbfd55558u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue14.xy;
vec4 nativeValue15=sourceMax((r0).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue15.xy;
vec4 nativeValue16=fma((r1).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue16.zw;
vec4 nativeValue17=texture(C_t2_s3,((r0).zwzz).xy).yzxw;r0.z=nativeValue17.z;
vec4 nativeValue18=texture(C_t1_s3,((v0).xyxx).xy).yzwx;r0.w=nativeValue18.w;
vec4 nativeValue19=log2((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue20.w;
vec4 nativeValue21=exp2((r0).wwww);r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).zzzz)*((r0).wwww);r0.z=nativeValue22.z;
vec4 nativeValue23=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue23.y;
vec4 nativeValue24=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue24.x;
vec4 nativeValue25=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(fma((r0).xxxx,(v1).wwww,(C_cb0[12]).yyyy));r0.y=nativeValue26.y;
vec4 nativeValue27=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf19999au,0x00000000u,0x3fa66666u,0x00000000u)),uintBitsToFloat(uvec4(0x3f19999au,0x00000000u,0x3f333333u,0x00000000u)));r0.xz=nativeValue27.xz;
vec4 nativeValue28=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue28.w;
vec4 nativeValue29=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue29.y;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue30.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue31=texture(C_t0_s3,((v0).xyxx).xy).xyzw;r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue35.x;
vec4 nativeValue36=(C_cb0[12]).zzzz;r2.yz=nativeValue36.yz;
vec4 nativeValue37=((r1).xyzx)*((r2).xyzx);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=(C_cb0[12]).zzzz;r2.x=nativeValue38.x;
vec4 nativeValue39=(C_cb13[1]).wwww;r2.yz=nativeValue39.yz;
vec4 nativeValue40=((r1).xyzx)*((r2).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).xyzx)*((C_cb13[1]).wxxw);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r1).xxxx)*((C_cb13[1]).xxxx);r0.w=nativeValue42.w;
vec4 nativeValue43=((r1).yzyy)*((C_cb8[7]).yzyy);r1.xy=nativeValue43.xy;
vec4 nativeValue44=((r0).wwww)*((C_cb8[7]).xxxx);r2.x=nativeValue44.x;
vec4 nativeValue45=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue45.w;
vec4 nativeValue46=sqrt((r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.z=nativeValue47.z;
vec4 nativeValue48=sourceSat(fma((r0).wwww,(C_cb0[114]).xxxx,(C_cb0[114]).yyyy));r0.w=nativeValue48.w;
vec4 nativeValue49=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue49.z;
vec4 nativeValue50=sqrt((r1).zzzz);r3.z=nativeValue50.z;
vec4 nativeValue51=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue51.xy;
vec4 nativeValue52=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue52.z;
vec4 nativeValue53=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((r1).zzzz,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r1).xxyx)*((r4).wwww);r2.yz=nativeValue56.yz;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u));r1.yz=nativeValue57.yz;
vec4 nativeValue58=(r4).wwww;r1.x=nativeValue58.x;
vec4 nativeValue59=fma((r2).xyzx,(r1).xyzx,(r4).xyzx);r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=texture(C_t11_s1,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=texture(C_t13_s1,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r3).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue62.xy;
vec4 nativeValue63=intBitsToFloat(sourceFtoi((r3).xyxx));r3.xy=nativeValue63.xy;
vec4 nativeValue64=((r2).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r0).wwww,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r2).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue69.zw;
vec4 nativeValue70=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzwx;r0.w=nativeValue70.w;
vec4 nativeValue71=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue71.w;
vec4 nativeValue72=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue72.w;
vec4 nativeValue73=fma((r0).zzzz,(C_cb0[12]).xxxx,(v0).wwww);r0.z=nativeValue73.z;
vec4 nativeValue74=((r0).xxxx)*((C_cb0[12]).xxxx);r0.x=nativeValue74.x;
vec4 nativeValue75=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue75.z;
vec4 nativeValue76=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue76.x;
vec4 nativeValue77=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue77.x;
vec4 nativeValue78=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue79.x;
vec4 nativeValue80=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue80.xyz;
vec4 nativeValue81=(r0).xxxx;o0.w=nativeValue81.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
