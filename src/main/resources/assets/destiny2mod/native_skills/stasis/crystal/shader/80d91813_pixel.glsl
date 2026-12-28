#version 430
uniform vec4 C_cb0[123];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,vec4 v17,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=(-((C_cb0[107]).xxxx))+((C_cb0[108]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue1.zw;
vec4 nativeValue2=((v16).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue2.xy;
vec4 nativeValue3=((r2).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue3.yz;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue4.xy;
vec4 nativeValue5=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue5.y;
vec4 nativeValue6=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue6.y;
vec4 nativeValue7=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue8.y;
vec4 nativeValue9=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf520221u,0xbf520221u,0xbf520221u,0xbf520221u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r0.z=nativeValue9.z;
vec4 nativeValue10=sourceSat((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue11.y;
vec4 nativeValue12=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).zzzz)+((r0).zzzz);r0.w=nativeValue13.w;
vec4 nativeValue14=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue14.w;
vec4 nativeValue15=fma((r0).wwww,(r0).xxxx,(C_cb0[107]).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(uvec4(lessThan((r0).zzzz,(C_cb0[110]).xxxx))*0xffffffffu);r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).xxxx))&(floatBitsToUint((r0).wwww)));r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.w=nativeValue18.w;
vec4 nativeValue19=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,(C_cb0[110]).xxxx))*0xffffffffu);r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).wwww)+((r0).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=((C_cb0[107]).xxxx)+(-((C_cb0[108]).xxxx));r1.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).wwww,(r1).xxxx,(C_cb0[108]).xxxx);r0.w=nativeValue23.w;
vec4 nativeValue24=mix((r0).xxxx,(r0).wwww,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.x=nativeValue24.x;
vec4 nativeValue25=sourceMax((r0).xxxx,(r0).xxxx);r0.z=nativeValue25.z;
vec4 nativeValue26=sourceMax((r0).xxxx,(r0).zzzz);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceMin((r0).xxxx,(r0).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=sourceMin((r0).xxxx,(r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),-((C_cb0[114]).xxxx)));r0.z=nativeValue30.z;
vec4 nativeValue31=fma((v0).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r1.xy=nativeValue31.xy;
vec4 nativeValue32=texture(C_t0_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue32.xy;
vec4 nativeValue33=((r1).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue33.xy;
vec4 nativeValue34=fma((r1).xyxx,(C_cb0[102]).xxxx,(v0).xyxx);r1.xy=nativeValue34.xy;
vec4 nativeValue35=fma((r1).xyxx,(v7).xyxx,(v7).zwzz);r1.xy=nativeValue35.xy;
vec4 nativeValue36=texture(C_t1_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue36.w;
vec4 nativeValue37=sourceSat(fma((r0).wwww,(v10).xxxx,(v10).yyyy));r0.w=nativeValue37.w;
vec4 nativeValue38=fma((r0).wwww,uintBitsToFloat(uvec4(0x4092e148u,0x4092e148u,0x4092e148u,0x4092e148u)),(r0).zzzz);r0.z=nativeValue38.z;
vec4 nativeValue39=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).wwww,(C_cb0[115]).xxxx,(r0).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue43.z;
vec4 nativeValue44=fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0xbf8e6163u,0xbf8e6163u,0xbf8e6163u,0xbf8e6163u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue44.z;
vec4 nativeValue45=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue45.z;
vec4 nativeValue46=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue46.w;
vec4 nativeValue47=inversesqrt((r0).wwww);r0.w=nativeValue47.w;
vec4 nativeValue48=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue49.w;
vec4 nativeValue50=inversesqrt((r0).wwww);r1.w=nativeValue50.w;
vec4 nativeValue51=sqrt((r0).wwww);r0.w=nativeValue51.w;
vec4 nativeValue52=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.w=nativeValue52.w;
vec4 nativeValue53=((r1).wwww)*((v2).xyzx);r3.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r1.x=nativeValue54.x;
vec4 nativeValue55=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue55.x;
vec4 nativeValue56=((r1).xxxx)*(uintBitsToFloat(uvec4(0x415286c1u,0x415286c1u,0x415286c1u,0x415286c1u)));r1.y=nativeValue56.y;
vec4 nativeValue57=sourceSat(fma((r1).xxxx,(v11).xxxx,(v11).yyyy));r1.x=nativeValue57.x;
vec4 nativeValue58=fma((r1).xxxx,uintBitsToFloat(uvec4(0xbc8142f6u,0x00000000u,0xbceece14u,0xbdf4d057u)),(C_cb0[98]).xxyz);r1.xzw=nativeValue58.xzw;
vec4 nativeValue59=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue59.y;
vec4 nativeValue60=((r0).zzzz)*((r1).yyyy);r0.z=nativeValue60.z;
vec4 nativeValue61=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).wwww)*((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=sourceSat((r0).xxxx);r0.z=nativeValue63.z;
vec4 nativeValue64=sourceSat(fma((r0).xxxx,(v10).zzzz,(v10).wwww));r0.x=nativeValue64.x;
vec4 nativeValue65=fma((C_cb0[100]).xyzx,(r0).xxxx,(r1).xzwx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r1).xyzx)*((v15).zzzz);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue72.xyz;
vec4 nativeValue73=sourceSat(((r0).zzzz)*((v15).yyyy));r0.x=nativeValue73.x;
vec4 nativeValue74=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue74.z;
vec4 nativeValue75=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue75.x;
vec4 nativeValue76=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue76.x;
vec4 nativeValue77=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue77.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue78=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue78.y;
vec4 nativeValue79=sqrt((r0).yyyy);r0.y=nativeValue79.y;
vec4 nativeValue80=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue80.z;
vec4 nativeValue81=sourceSat(fma((r0).yyyy,(C_cb0[122]).xxxx,(C_cb0[122]).yyyy));r0.y=nativeValue81.y;
vec4 nativeValue82=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue82.z;
vec4 nativeValue83=sqrt((r0).zzzz);r2.z=nativeValue83.z;
vec4 nativeValue84=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue84.z;
vec4 nativeValue85=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r0).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r1).xyzx,(r3).wwww,(r3).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((r0).yyyy,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r2).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue93.yzw;
vec4 nativeValue94=fma((r2).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue94.yzw;
vec4 nativeValue95=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue95.yzw;
vec4 nativeValue96=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue96.xyz;
vec4 nativeValue97=(r0).xxxx;o0.w=nativeValue97.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD11;
in vec4 Native_TEXCOORD15;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 v17;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v7.xyzw=(Native_TEXCOORD7).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v15.xyz=(Native_TEXCOORD15).xyz;v16.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,v17,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
