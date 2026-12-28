#version 430
uniform vec4 C_cb0[70];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[14];
uniform vec4 C_cb2[1];
uniform sampler2D C_t5_s1;
uniform sampler3D C_t7_s1;
uniform sampler2D C_t6_s1;
uniform sampler2D C_t9_s1;
uniform sampler2D C_t8_s1;
uniform sampler2D C_t4_load;uniform int C_t4_mipCount;uniform vec4 C_t4_outOfBounds;
vec4 sourceLoad_t4(uvec4 address){if(address.w>=uint(C_t4_mipCount))return C_t4_outOfBounds;ivec2 extent=textureSize(C_t4_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t4_outOfBounds;return texelFetch(C_t4_load,ivec2(address.xy),int(address.w));}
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=vec4(dot(((C_cb0[1]).xyxx).xy,((v3).xyxx).xy));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+((C_cb0[1]).zzzz);r0.x=nativeValue1.x;
vec4 nativeValue2=vec4(dot(((C_cb0[2]).xyxx).xy,((v3).xyxx).xy));r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)+((C_cb0[2]).zzzz);r0.y=nativeValue3.y;
vec4 nativeValue4=texture(C_t5_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=fma((v5).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue5.yzw;
vec4 nativeValue6=fma((r0).yyzw,(C_cb0[18]).xxyz,(C_cb0[19]).xxyz);r0.yzw=nativeValue6.yzw;
vec4 nativeValue7=texture(C_t7_s1,((r0).yzwy).xyz).yxzw;r0.y=nativeValue7.y;
vec4 nativeValue8=fma((r0).xxxx,(C_cb0[20]).xxxx,(r0).yyyy);r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(fma((r0).yyyy,(C_cb0[33]).xxxx,(C_cb0[33]).yyyy));r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).yyyy)*((C_cb0[34]).xxxx);r1.y=nativeValue10.y;
vec4 nativeValue11=((r0).xxxx)+(-((C_cb0[28]).xxxx));r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(((r0).yyyy)*((C_cb0[28]).yyyy));r0.y=nativeValue12.y;
vec4 nativeValue13=vec4(dot(((C_cb0[21]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.z=nativeValue13.z;
vec4 nativeValue14=(-((r0).zzzz))+((C_cb0[21]).xyzx);r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((C_cb0[22]).xxxx,(r2).xyzx,(r0).zzzz);r2.xyz=nativeValue15.xyz;
vec4 nativeValue16=vec4(dot(((C_cb0[23]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.z=nativeValue16.z;
vec4 nativeValue17=(-((r0).zzzz))+((C_cb0[23]).xyzx);r3.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((C_cb0[24]).xxxx,(r3).xyzx,(r0).zzzz);r3.xyz=nativeValue18.xyz;
vec4 nativeValue19=(-((r2).xyzx))+((r3).xyzx);r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((r0).yyyy,(r4).xxyz,(r2).xxyz);r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=((r2).xyzx)+(-((r3).xyzx));r2.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r0).xxxx,(C_cb0[26]).xxxx))*0xffffffffu);r2.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r0).yyzw))&(floatBitsToUint((r2).wwww)));r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).xxxx)+(-((C_cb0[29]).xxxx));r2.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(uvec4(greaterThanEqual((r0).xxxx,(C_cb0[26]).xxxx))*0xffffffffu);r0.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(((r2).wwww)*((C_cb0[29]).yyyy));r2.w=nativeValue26.w;
vec4 nativeValue27=fma((r2).wwww,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue27.xyz;
vec4 nativeValue28=mix((r0).yzwy,(r2).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((C_cb0[14]).xyxx).xy,((v3).xyxx).xy));r0.w=nativeValue29.w;
vec4 nativeValue30=((r0).wwww)+((C_cb0[14]).zzzz);r2.x=nativeValue30.x;
vec4 nativeValue31=vec4(dot(((C_cb0[15]).xyxx).xy,((v3).xyxx).xy));r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)+((C_cb0[15]).zzzz);r2.y=nativeValue32.y;
vec4 nativeValue33=texture(C_t6_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue33.xy;
vec4 nativeValue34=((r2).xyxx)+(-((C_cb0[17]).xyxx));r2.xy=nativeValue34.xy;
vec4 nativeValue35=fma((r2).xyxx,(C_cb0[16]).xxxx,(v3).xyxx);r2.xy=nativeValue35.xy;
vec4 nativeValue36=fma((r2).xxxy,(C_cb0[37]).xxxy,(C_cb0[37]).zzzw);r2.zw=nativeValue36.zw;
vec4 nativeValue37=fma((r2).xyxx,(C_cb0[36]).xyxx,(C_cb0[36]).zwzz);r2.xy=nativeValue37.xy;
vec4 nativeValue38=texture(C_t9_s1,((r2).xyxx).xy).yzwx;r0.w=nativeValue38.w;
vec4 nativeValue39=texture(C_t9_s1,((r2).zwzz).xy).xyzw;r2.x=nativeValue39.x;
vec4 nativeValue40=fma((r2).xxxx,(C_cb0[38]).xxxx,(C_cb0[38]).yyyy);r2.x=nativeValue40.x;
vec4 nativeValue41=sourceSat(fma((r0).wwww,(C_cb0[39]).xxxx,(r2).xxxx));r0.w=nativeValue41.w;
vec4 nativeValue42=((r0).wwww)*((C_cb0[40]).xxxx);r1.w=nativeValue42.w;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue43.xz;
vec4 nativeValue44=texture(C_t8_s1,((r1).zwzz).xy).xyzw;r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=texture(C_t8_s1,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r1).xyzx)*((C_cb0[35]).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r2).xyzx)*((r1).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r1).xyzx,(C_cb0[41]).xxxx,(r2).xyzx);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=vec4(vec2(textureSize(C_t4_load,0)),0.0,0.0).xyzw;r2.xy=nativeValue50.xy;
vec4 nativeValue51=((v6).xxxy)*((C_cb12[12]).zzzw);r2.zw=nativeValue51.zw;
vec4 nativeValue52=((r2).xyxx)*((r2).zwzz);r2.xy=nativeValue52.xy;
vec4 nativeValue53=fma((r2).zzzw,(C_cb0[51]).xxxy,(C_cb0[51]).zzzw);r2.zw=nativeValue53.zw;
vec4 nativeValue54=intBitsToFloat(sourceFtoi((r2).xyxx));r3.xy=nativeValue54.xy;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue55.zw;
vec4 nativeValue56=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzwx;r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue57.w;
vec4 nativeValue58=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue58.w;
vec4 nativeValue59=(-((v4).xyzx))+((C_cb12[7]).xyzx);r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((r3).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r1.w=nativeValue60.w;
vec4 nativeValue61=(abs((r0).wwww))+(-(abs((r1).wwww)));r0.w=nativeValue61.w;
vec4 nativeValue62=sourceSat(fma((r0).wwww,(C_cb0[31]).xxxx,(C_cb0[31]).yyyy));r1.w=nativeValue62.w;
vec4 nativeValue63=sourceSat(fma((r0).wwww,(C_cb0[47]).xxxx,(C_cb0[47]).yyyy));r0.w=nativeValue63.w;
vec4 nativeValue64=((r1).wwww)+(-((C_cb0[30]).xxxx));r1.w=nativeValue64.w;
vec4 nativeValue65=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r2.x=nativeValue65.x;
vec4 nativeValue66=sqrt((r2).xxxx);r2.y=nativeValue66.y;
vec4 nativeValue67=inversesqrt((r2).xxxx);r2.x=nativeValue67.x;
vec4 nativeValue68=((r2).xxxx)*((r3).xyzx);r3.xyz=nativeValue68.xyz;
vec4 nativeValue69=vec4(dot(((r3).xyzx).xyz,((v0).xyzx).xyz));r2.x=nativeValue69.x;
vec4 nativeValue70=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue70.x;
vec4 nativeValue71=sourceSat(fma((r2).xxxx,(C_cb0[46]).xxxx,(C_cb0[46]).yyyy));r2.x=nativeValue71.x;
vec4 nativeValue72=sourceSat(fma((r2).yyyy,(C_cb0[32]).xxxx,(C_cb0[32]).yyyy));r2.y=nativeValue72.y;
vec4 nativeValue73=fma((r2).yyyy,(r1).wwww,(C_cb0[30]).xxxx);r1.w=nativeValue73.w;
vec4 nativeValue74=((r1).xyzx)*((r1).wwww);r1.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r0).xyzx)*((r1).xyzx);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.w=nativeValue76.w;
vec4 nativeValue77=fma((r0).xyzx,(r1).xyzx,-((r1).wwww));r0.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((C_cb0[42]).xxxx,(r0).xyzx,(r1).wwww);r0.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r0).xyzx,(C_cb0[43]).xxxx,(C_cb0[43]).yyyy);r0.xyz=nativeValue79.xyz;
vec4 nativeValue80=sourceMax((r0).xyzx,(C_cb0[44]).xxxx);r0.xyz=nativeValue80.xyz;
vec4 nativeValue81=sourceMin((r0).xyzx,(C_cb0[45]).xxxx);r0.xyz=nativeValue81.xyz;
vec4 nativeValue82=((r0).xyzx)*((C_cb0[67]).xxxx);r0.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r2).zzzz)+((C_cb0[52]).zzzz);r1.x=nativeValue85.x;
vec4 nativeValue86=sourceSat(fma((C_cb0[52]).yyyy,abs((r1).xxxx),(C_cb0[52]).xxxx));r1.x=nativeValue86.x;
vec4 nativeValue87=((r2).wwww)+((C_cb0[53]).zzzz);r1.y=nativeValue87.y;
vec4 nativeValue88=((r2).zzzw)+(-((C_cb0[54]).xxxy));r1.zw=nativeValue88.zw;
vec4 nativeValue89=vec4(dot(((r1).zwzz).xy,((r1).zwzz).xy));r1.z=nativeValue89.z;
vec4 nativeValue90=sqrt((r1).zzzz);r1.z=nativeValue90.z;
vec4 nativeValue91=sourceSat(fma((r1).zzzz,(C_cb0[56]).xxxx,(C_cb0[56]).yyyy));r1.z=nativeValue91.z;
vec4 nativeValue92=sourceSat(fma((C_cb0[53]).yyyy,abs((r1).yyyy),(C_cb0[53]).xxxx));r1.y=nativeValue92.y;
vec4 nativeValue93=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue93.x;
vec4 nativeValue94=((r1).zzzz)*((r1).xxxx);r1.x=nativeValue94.x;
vec4 nativeValue95=fma((r0).wwww,(C_cb0[50]).xxxx,(C_cb0[48]).xxxx);r1.y=nativeValue95.y;
vec4 nativeValue96=fma((r0).wwww,(C_cb0[49]).xxxx,(C_cb0[48]).xxxx);r0.w=nativeValue96.w;
vec4 nativeValue97=fma((r1).yyyy,(r1).xxxx,-((r0).wwww));r1.x=nativeValue97.x;
vec4 nativeValue98=((C_cb0[57]).xxxx)*((C_cb12[13]).yyyy);r1.y=nativeValue98.y;
vec4 nativeValue99=fma((r1).yyyy,(r1).xxxx,(r0).wwww);r0.w=nativeValue99.w;
vec4 nativeValue100=((r0).wwww)*((r2).xxxx);r0.w=nativeValue100.w;
vec4 nativeValue101=((r0).wwww)*((C_cb0[58]).xxxx);r0.w=nativeValue101.w;
vec4 nativeValue102=((v4).zzzz)+(-((C_cb0[63]).zzzz));r1.x=nativeValue102.x;
vec4 nativeValue103=sourceSat(((r1).xxxx)*((C_cb0[64]).xxxx));r1.x=nativeValue103.x;
vec4 nativeValue104=fma((C_cb0[65]).yyyy,(r1).xxxx,(C_cb0[65]).xxxx);r1.x=nativeValue104.x;
vec4 nativeValue105=sourceSat(fma((r1).xxxx,(C_cb0[66]).xxxx,(C_cb0[66]).yyyy));r1.x=nativeValue105.x;
vec4 nativeValue106=sourceSat(((r0).wwww)*((r1).xxxx));r0.w=nativeValue106.w;
vec4 nativeValue107=sourceSat(((r0).wwww)*((C_cb0[69]).xxxx));r0.w=nativeValue107.w;
vec4 nativeValue108=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue108.xyz;
vec4 nativeValue109=(r0).wwww;o0.w=nativeValue109.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
