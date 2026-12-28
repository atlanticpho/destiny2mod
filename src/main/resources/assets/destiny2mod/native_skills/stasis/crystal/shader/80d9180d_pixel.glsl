#version 430
uniform vec4 C_cb0[121];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,vec4 v17,vec4 v18,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r1.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.w=nativeValue6.w;
vec4 nativeValue7=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=sourceSat(fma((r0).xxxx,(v11).zzzz,(v11).wwww));r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3fe6a173u,0x00000000u,0x40e7e250u,0x00000000u)));r0.xz=nativeValue11.xz;
vec4 nativeValue12=sourceMin((r0).xxzx,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r0.xz=nativeValue12.xz;
vec4 nativeValue13=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=((v0).yyyy)+((v9).zzzz);r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat(fma((v9).yyyy,abs((r0).zzzz),(v9).xxxx));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue16.y;
vec4 nativeValue17=(-((C_cb0[105]).xxxx))+((C_cb0[106]).xxxx);r0.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue18.zw;
vec4 nativeValue19=((v17).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue19.xy;
vec4 nativeValue20=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue20.xy;
vec4 nativeValue21=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue21.xy;
vec4 nativeValue22=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue22.x;
vec4 nativeValue23=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue24.x;
vec4 nativeValue25=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(fma((r1).xxxx,uintBitsToFloat(uvec4(0xbf31c715u,0xbf31c715u,0xbf31c715u,0xbf31c715u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))));r1.y=nativeValue26.y;
vec4 nativeValue27=sourceSat((r1).xxxx);r1.x=nativeValue27.x;
vec4 nativeValue28=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue28.x;
vec4 nativeValue29=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue29.x;
vec4 nativeValue30=((r1).yyyy)+((r1).yyyy);r1.z=nativeValue30.z;
vec4 nativeValue31=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue31.z;
vec4 nativeValue32=fma((r1).zzzz,(r0).zzzz,(C_cb0[105]).xxxx);r0.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan((r1).yyyy,(C_cb0[108]).xxxx))*0xffffffffu);r1.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r1).zzzz)));r0.z=nativeValue34.z;
vec4 nativeValue35=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.z=nativeValue35.z;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r1).yyyy,(C_cb0[108]).xxxx))*0xffffffffu);r1.y=nativeValue36.y;
vec4 nativeValue37=((r1).zzzz)+((r1).zzzz);r1.z=nativeValue37.z;
vec4 nativeValue38=sourceMax((r1).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.z=nativeValue38.z;
vec4 nativeValue39=((C_cb0[105]).xxxx)+(-((C_cb0[106]).xxxx));r1.w=nativeValue39.w;
vec4 nativeValue40=fma((r1).zzzz,(r1).wwww,(C_cb0[106]).xxxx);r1.z=nativeValue40.z;
vec4 nativeValue41=mix((r0).zzzz,(r1).zzzz,notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.z=nativeValue41.z;
vec4 nativeValue42=fma((v0).xxyx,(C_cb0[12]).xxyx,(C_cb0[12]).zzwz);r1.yz=nativeValue42.yz;
vec4 nativeValue43=texture(C_t0_s1,((r1).yzyy).xy).zxyw;r1.yz=nativeValue43.yz;
vec4 nativeValue44=((r1).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r1.yz=nativeValue44.yz;
vec4 nativeValue45=fma((r1).yyzy,(C_cb0[99]).xxxx,(v0).xxyx);r1.yz=nativeValue45.yz;
vec4 nativeValue46=fma((r1).yyzy,(v7).xxyx,(v7).zzwz);r1.yz=nativeValue46.yz;
vec4 nativeValue47=texture(C_t1_s1,((r1).yzyy).xy).yxzw;r1.y=nativeValue47.y;
vec4 nativeValue48=(-((r0).zzzz))+((r1).yyyy);r1.z=nativeValue48.z;
vec4 nativeValue49=fma((r1).yyyy,(r1).zzzz,(r0).zzzz);r0.z=nativeValue49.z;
vec4 nativeValue50=sourceSat(fma((r1).yyyy,(v12).xxxx,(v12).yyyy));r1.y=nativeValue50.y;
vec4 nativeValue51=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue51.z;
vec4 nativeValue52=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=fma((r1).yyyy,(C_cb0[112]).xxxx,(r0).xxxx);r0.x=nativeValue54.x;
vec4 nativeValue55=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue55.x;
vec4 nativeValue56=sourceSat(((r0).wwww)*((r0).xxxx));r0.y=nativeValue56.y;
vec4 nativeValue57=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f93f7cfu,0x3f93f7cfu,0x3f93f7cfu,0x3f93f7cfu)),uintBitsToFloat(uvec4(0xbe1fbe77u,0xbe1fbe77u,0xbe1fbe77u,0xbe1fbe77u))));r0.x=nativeValue57.x;
vec4 nativeValue58=fma((C_cb0[97]).xxyz,(r0).xxxx,uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue58.xzw;
vec4 nativeValue59=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue59.xzw;
vec4 nativeValue60=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue60.xzw;
vec4 nativeValue61=((r0).xxzw)*((v16).wwww);r0.xzw=nativeValue61.xzw;
vec4 nativeValue62=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue62.xzw;
vec4 nativeValue63=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue63.xzw;
vec4 nativeValue64=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue64.xzw;
vec4 nativeValue65=sourceSat(((r0).yyyy)*((v16).zzzz));r0.y=nativeValue65.y;
vec4 nativeValue66=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.y=nativeValue66.y;
vec4 nativeValue67=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue67.y;
vec4 nativeValue68=((r1).xxxx)*((r0).yyyy);r0.y=nativeValue68.y;
vec4 nativeValue69=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue69.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue70=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue70.x;
vec4 nativeValue71=sqrt((r1).xxxx);r1.x=nativeValue71.x;
vec4 nativeValue72=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue72.y;
vec4 nativeValue73=sourceSat(fma((r1).xxxx,(C_cb0[120]).xxxx,(C_cb0[120]).yyyy));r1.x=nativeValue73.x;
vec4 nativeValue74=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue74.y;
vec4 nativeValue75=sqrt((r1).yyyy);r2.z=nativeValue75.z;
vec4 nativeValue76=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue76.y;
vec4 nativeValue77=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=fma((r0).xxzw,(r3).wwww,(r3).xxyz);r0.xzw=nativeValue80.xzw;
vec4 nativeValue81=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue87.xzw;
vec4 nativeValue88=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue88.xyz;
vec4 nativeValue89=(r0).yyyy;o0.w=nativeValue89.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD11;
in vec4 Native_TEXCOORD12;
in vec4 Native_TEXCOORD16;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 v17;vec4 v18;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v7.xyzw=(Native_TEXCOORD7).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v12.xyzw=(Native_TEXCOORD12).xyzw;v16.xyzw=(Native_TEXCOORD16).xyzw;v17.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,v17,v18,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
