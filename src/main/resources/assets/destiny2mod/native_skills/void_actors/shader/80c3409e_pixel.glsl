#version 430
uniform vec4 C_cb0[127];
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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[101]).xxxx,(v0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.x=nativeValue6.x;
vec4 nativeValue7=texture(C_t2_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue9.y;
vec4 nativeValue10=inversesqrt((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue11.yzw;
vec4 nativeValue12=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue12.x;
vec4 nativeValue13=inversesqrt((r1).xxxx);r1.y=nativeValue13.y;
vec4 nativeValue14=sqrt((r1).xxxx);r1.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r1.x=nativeValue15.x;
vec4 nativeValue16=((r1).yyyy)*((v2).xxyz);r1.yzw=nativeValue16.yzw;
vec4 nativeValue17=vec4(dot(((r1).yzwy).xyz,((r0).yzwy).xyz));r0.y=nativeValue17.y;
vec4 nativeValue18=fma(-((r0).yyyy),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue18.z;
vec4 nativeValue19=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue20.z;
vec4 nativeValue21=fma((r0).xxxx,(r0).zzzz,(C_cb0[108]).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).yyyy)*((r0).yyyy);r0.z=nativeValue22.z;
vec4 nativeValue23=sourceSat((r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue24.y;
vec4 nativeValue25=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f68ba30u,0x3f68ba30u,0x3f68ba30u,0x3f68ba30u)),uintBitsToFloat(uvec4(0x3f68ba30u,0x3f68ba30u,0x3f68ba30u,0x3f68ba30u)));r0.y=nativeValue25.y;
vec4 nativeValue26=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue27.y;
vec4 nativeValue28=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).zzzz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x400b2164u,0x419ffffeu)));r0.zw=nativeValue29.zw;
vec4 nativeValue30=sourceMin((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue30.zw;
vec4 nativeValue31=(-((C_cb0[111]).xxxx))+((C_cb0[112]).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue32.zw;
vec4 nativeValue33=((v3).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue33.xy;
vec4 nativeValue34=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue34.yz;
vec4 nativeValue35=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue35.xy;
vec4 nativeValue36=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue36.y;
vec4 nativeValue37=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue37.y;
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue38.y;
vec4 nativeValue39=((r1).yyyy)+(-((v0).wwww));r1.y=nativeValue39.y;
vec4 nativeValue40=sourceSat((-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r1.z=nativeValue40.z;
vec4 nativeValue41=sourceSat((r1).yyyy);r1.y=nativeValue41.y;
vec4 nativeValue42=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue42.y;
vec4 nativeValue43=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue43.y;
vec4 nativeValue44=((r1).zzzz)+((r1).zzzz);r1.w=nativeValue44.w;
vec4 nativeValue45=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue45.w;
vec4 nativeValue46=fma((r1).wwww,(r1).xxxx,(C_cb0[111]).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan((r1).zzzz,(C_cb0[114]).xxxx))*0xffffffffu);r1.w=nativeValue47.w;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint((r1).wwww)));r1.x=nativeValue48.x;
vec4 nativeValue49=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.w=nativeValue49.w;
vec4 nativeValue50=((r1).wwww)+((r1).wwww);r1.w=nativeValue50.w;
vec4 nativeValue51=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue51.w;
vec4 nativeValue52=((C_cb0[111]).xxxx)+(-((C_cb0[112]).xxxx));r2.x=nativeValue52.x;
vec4 nativeValue53=fma((r1).wwww,(r2).xxxx,(C_cb0[112]).xxxx);r1.w=nativeValue53.w;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r1).zzzz,(C_cb0[114]).xxxx))*0xffffffffu);r2.x=nativeValue54.x;
vec4 nativeValue55=((r0).yyyy)*((r1).zzzz);r0.y=nativeValue55.y;
vec4 nativeValue56=((r0).yyyy)*((r0).wwww);r0.y=nativeValue56.y;
vec4 nativeValue57=mix((r1).xxxx,(r1).wwww,notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r0.w=nativeValue57.w;
vec4 nativeValue58=((r0).wwww)*((r0).wwww);r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)*((r0).wwww);r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).wwww)*((r0).zzzz);r0.z=nativeValue60.z;
vec4 nativeValue61=fma((r0).zzzz,(C_cb0[120]).xxxx,(r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=sourceSat(((r0).xxxx)*((C_cb0[121]).xxxx));r0.x=nativeValue63.x;
vec4 nativeValue64=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue64.x;
vec4 nativeValue65=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue65.y;
vec4 nativeValue66=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue66.x;
vec4 nativeValue67=((r1).yyyy)*((r0).xxxx);r0.x=nativeValue67.x;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue68.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue69=(-((C_cb0[14]).xxyz))+((C_cb0[98]).xxyz);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((C_cb0[16]).wwww,(r0).yyzw,(C_cb0[14]).xxyz);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r0).yyzw)*((C_cb0[17]).xxxx);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue78.x;
vec4 nativeValue79=sqrt((r1).xxxx);r1.x=nativeValue79.x;
vec4 nativeValue80=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue80.y;
vec4 nativeValue81=sourceSat(fma((r1).xxxx,(C_cb0[126]).xxxx,(C_cb0[126]).yyyy));r1.x=nativeValue81.x;
vec4 nativeValue82=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue82.y;
vec4 nativeValue83=sqrt((r1).yyyy);r3.z=nativeValue83.z;
vec4 nativeValue84=textureLod(C_t21_s3,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue84.y;
vec4 nativeValue85=textureLod(C_t20_s3,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue95.yzw;
vec4 nativeValue96=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue96.xyz;
vec4 nativeValue97=(r0).xxxx;o0.w=nativeValue97.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
