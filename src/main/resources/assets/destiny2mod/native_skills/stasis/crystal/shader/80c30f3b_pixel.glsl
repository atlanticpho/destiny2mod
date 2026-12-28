#version 430
uniform vec4 C_cb0[137];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform sampler2D C_t15_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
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
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r1.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=sourceSat(((r0).wwww)*((C_cb0[102]).xxxx));r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*((r0).wwww);r0.w=nativeValue7.w;
vec4 nativeValue8=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue9.x;
vec4 nativeValue10=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue12.x;
vec4 nativeValue13=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue13.y;
vec4 nativeValue14=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).xzxx)*((r0).xyxx);r0.xy=nativeValue15.xy;
vec4 nativeValue16=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=sourceSat(((r0).yyyy)*((C_cb0[100]).xxxx));r0.y=nativeValue17.y;
vec4 nativeValue18=sourceSat(fma((r0).xxxx,(C_cb0[101]).xxxx,(r0).yyyy));r0.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue19.zw;
vec4 nativeValue20=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue20.xy;
vec4 nativeValue21=((r2).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue21.yz;
vec4 nativeValue22=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue22.xy;
vec4 nativeValue23=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue23.y;
vec4 nativeValue24=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue24.y;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)+(-((v0).wwww));r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3d92495eu,0x3d92495eu,0x3d92495eu,0x3d92495eu)),uintBitsToFloat(uvec4(0x3e92491bu,0x3e92491bu,0x3e92491bu,0x3e92491bu))));r0.z=nativeValue27.z;
vec4 nativeValue28=sourceSat((r0).yyyy);r0.y=nativeValue28.y;
vec4 nativeValue29=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue29.y;
vec4 nativeValue30=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue31.x;
vec4 nativeValue32=((r0).wwww)*((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=log2((r0).xxxx);r0.x=nativeValue33.x;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[136]).xxxx);r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).xxxx)*((r0).zzzz);r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).xxxx)*((C_cb0[105]).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=exp2((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue38.x;
vec4 nativeValue39=exp2((r0).zzzz);r0.z=nativeValue39.z;
vec4 nativeValue40=sourceSat(((r0).zzzz)*((v1).wwww));r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).zzzz)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue41.w;
vec4 nativeValue42=sourceSat(((r0).zzzz)*((v0).zzzz));r0.z=nativeValue42.z;
vec4 nativeValue43=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue43.y;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue44.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue45=uintBitsToFloat(uvec4(lessThan((r0).xxxx,(C_cb0[112]).xxxx))*0xffffffffu);r0.z=nativeValue45.z;
vec4 nativeValue46=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f8e38e3u,0x3f8e38e3u,0x3f8e38e3u,0x3f8e38e3u)));r0.w=nativeValue46.w;
vec4 nativeValue47=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue47.w;
vec4 nativeValue48=(-((C_cb0[14]).xyzx))+((C_cb0[108]).xyzx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((C_cb0[16]).zzzz,(r1).xyzx,(C_cb0[14]).xyzx);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r1).xyzx)+(-((C_cb0[106]).xyzx));r3.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((r0).wwww,(r3).xyzx,(C_cb0[106]).xyzx);r3.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r3).xyzx)));r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf666666u,0xbf666666u,0xbf666666u,0xbf666666u)));r0.z=nativeValue53.z;
vec4 nativeValue54=uintBitsToFloat(uvec4(greaterThanEqual((r0).xxxx,(C_cb0[112]).xxxx))*0xffffffffu);r0.x=nativeValue54.x;
vec4 nativeValue55=((r0).zzzz)*(uintBitsToFloat(uvec4(0x411ffffeu,0x411ffffeu,0x411ffffeu,0x411ffffeu)));r0.z=nativeValue55.z;
vec4 nativeValue56=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue56.z;
vec4 nativeValue57=(-((r1).xyzx))+((C_cb0[110]).xyzx);r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r0).zzzz,(r4).xyzx,(r1).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=mix((r3).xxyz,(r1).xxyz,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.xzw=nativeValue59.xzw;
vec4 nativeValue60=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue60.xzw;
vec4 nativeValue61=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue61.xzw;
vec4 nativeValue62=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue62.xzw;
vec4 nativeValue63=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue63.xzw;
vec4 nativeValue64=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue64.xzw;
vec4 nativeValue65=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3e333333u,0x00000000u,0x3e333333u,0x3e333333u)));r0.xzw=nativeValue65.xzw;
vec4 nativeValue66=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[134]).xxxx);r1.x=nativeValue66.x;
vec4 nativeValue67=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue67.x;
vec4 nativeValue68=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue68.y;
vec4 nativeValue69=sqrt((r1).yyyy);r1.y=nativeValue69.y;
vec4 nativeValue70=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue70.x;
vec4 nativeValue71=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue71.x;
vec4 nativeValue72=sqrt((r1).xxxx);r3.x=nativeValue72.x;
vec4 nativeValue73=(-((v2).zzzz))/((r1).yyyy);r1.x=nativeValue73.x;
vec4 nativeValue74=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.y=nativeValue74.y;
vec4 nativeValue75=textureLod(C_t15_s3,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r0).xxzw)*((r3).xxyz);r0.xzw=nativeValue76.xzw;
vec4 nativeValue77=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue77.x;
vec4 nativeValue78=sourceSat(fma((r1).yyyy,(C_cb0[130]).xxxx,(C_cb0[130]).yyyy));r1.y=nativeValue78.y;
vec4 nativeValue79=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue79.x;
vec4 nativeValue80=sqrt((r1).xxxx);r2.z=nativeValue80.z;
vec4 nativeValue81=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue81.x;
vec4 nativeValue82=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=fma((r1).xxxx,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((r0).xxzw,(r4).wwww,(r4).xxyz);r0.xzw=nativeValue85.xzw;
vec4 nativeValue86=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=(-((r2).xyzw))+((r4).xyzw);r4.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((r1).yyyy,(r4).xyzw,(r2).xyzw);r1.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((r3).wwww,(C_cb0[133]).xxxx,-((r3).wwww));r2.x=nativeValue90.x;
vec4 nativeValue91=fma((r1).wwww,(r2).xxxx,(r1).wwww);r1.w=nativeValue91.w;
vec4 nativeValue92=((C_cb0[132]).xxxx)*((C_cb13[1]).xxxx);r2.x=nativeValue92.x;
vec4 nativeValue93=((r1).wwww)*((r2).xxxx);r1.w=nativeValue93.w;
vec4 nativeValue94=fma(-((r2).xxxx),(r3).wwww,(r2).xxxx);r2.x=nativeValue94.x;
vec4 nativeValue95=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((C_cb0[131]).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r0).xxzw)+((r1).xxyz);r0.xzw=nativeValue97.xzw;
vec4 nativeValue98=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue98.xyz;
vec4 nativeValue99=(r0).yyyy;o0.w=nativeValue99.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
