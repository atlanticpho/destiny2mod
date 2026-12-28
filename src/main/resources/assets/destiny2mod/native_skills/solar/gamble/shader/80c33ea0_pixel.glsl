#version 430
uniform vec4 C_cb0[128];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[6];
uniform vec4 C_cb8[8];
uniform sampler2D C_t10_s1;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s2;
uniform sampler3D C_t21_s5;
uniform sampler2D C_t20_s5;
uniform sampler2D C_t11_s4;
uniform sampler2D C_t13_s4;
uniform sampler2D C_t10_s3;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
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
vec4 nativeValue10=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40e7e250u,0x40e7e250u,0x40e7e250u,0x40e7e250u)));r0.y=nativeValue10.y;
vec4 nativeValue11=sourceSat(fma((r0).xxxx,(v10).xxxx,(v10).yyyy));r0.x=nativeValue11.x;
vec4 nativeValue12=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((v0).yyyy)+((v8).zzzz);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(fma((v8).yyyy,abs((r0).yyyy),(v8).xxxx));r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue16.x;
vec4 nativeValue17=(-((C_cb0[103]).xxxx))+((C_cb0[104]).xxxx);r0.y=nativeValue17.y;
vec4 nativeValue18=((v15).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue18.xy;
vec4 nativeValue19=texture(C_t10_s1,((r1).xyxx).xy).yzxw;r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue20.z;
vec4 nativeValue21=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0xbeb07db3u,0xbeb07db3u,0xbeb07db3u,0xbeb07db3u)),uintBitsToFloat(uvec4(0x3f27c127u,0x3f27c127u,0x3f27c127u,0x3f27c127u))));r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)+((r0).zzzz);r1.w=nativeValue22.w;
vec4 nativeValue23=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue23.w;
vec4 nativeValue24=fma((r1).wwww,(r0).yyyy,(C_cb0[103]).xxxx);r0.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan((r0).zzzz,(C_cb0[106]).xxxx))*0xffffffffu);r1.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).wwww)));r0.y=nativeValue26.y;
vec4 nativeValue27=((C_cb0[103]).xxxx)+(-((C_cb0[104]).xxxx));r1.w=nativeValue27.w;
vec4 nativeValue28=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r2.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,(C_cb0[106]).xxxx))*0xffffffffu);r0.z=nativeValue29.z;
vec4 nativeValue30=((r2).xxxx)+((r2).xxxx);r2.x=nativeValue30.x;
vec4 nativeValue31=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.x=nativeValue31.x;
vec4 nativeValue32=fma((r2).xxxx,(r1).wwww,(C_cb0[104]).xxxx);r1.w=nativeValue32.w;
vec4 nativeValue33=mix((r0).yyyy,(r1).wwww,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.y=nativeValue33.y;
vec4 nativeValue34=fma((v0).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r2.xy=nativeValue34.xy;
vec4 nativeValue35=texture(C_t0_s2,((r2).xyxx).xy).xyzw;r2.xy=nativeValue35.xy;
vec4 nativeValue36=((r2).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue36.xy;
vec4 nativeValue37=fma((r2).xyxx,(C_cb0[99]).xxxx,(v0).xyxx);r2.xy=nativeValue37.xy;
vec4 nativeValue38=fma((r2).xyxx,(v6).xyxx,(v6).zwzz);r2.xy=nativeValue38.xy;
vec4 nativeValue39=texture(C_t1_s2,((r2).xyxx).xy).yzxw;r0.z=nativeValue39.z;
vec4 nativeValue40=(-((r0).yyyy))+((r0).zzzz);r1.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).zzzz,(r1).wwww,(r0).yyyy);r0.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(fma((r0).zzzz,(v10).zzzz,(v10).wwww));r0.z=nativeValue42.z;
vec4 nativeValue43=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue43.y;
vec4 nativeValue44=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue44.y;
vec4 nativeValue45=fma((r0).yyyy,(C_cb0[111]).xxxx,(r0).zzzz);r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(((r0).wwww)*((r0).xxxx));r0.y=nativeValue47.y;
vec4 nativeValue48=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f93f7cfu,0x3f93f7cfu,0x3f93f7cfu,0x3f93f7cfu)),uintBitsToFloat(uvec4(0xbe1fbe77u,0xbe1fbe77u,0xbe1fbe77u,0xbe1fbe77u))));r0.x=nativeValue48.x;
vec4 nativeValue49=fma((C_cb0[97]).xxyz,(r0).xxxx,uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue49.xzw;
vec4 nativeValue50=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue50.xzw;
vec4 nativeValue51=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue51.xzw;
vec4 nativeValue52=((r0).xxzw)*((v14).zzzz);r0.xzw=nativeValue52.xzw;
vec4 nativeValue53=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue53.xzw;
vec4 nativeValue54=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue54.xzw;
vec4 nativeValue55=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue55.xzw;
vec4 nativeValue56=sourceSat(((r0).yyyy)*((v14).yyyy));r0.y=nativeValue56.y;
vec4 nativeValue57=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.w=nativeValue57.w;
vec4 nativeValue58=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue58.y;
vec4 nativeValue59=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue59.w;
if(floatBitsToUint((r1).wwww).x!=0u)discard;
vec4 nativeValue60=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue60.w;
vec4 nativeValue61=sqrt((r1).wwww);r1.w=nativeValue61.w;
vec4 nativeValue62=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue62.x;
vec4 nativeValue63=sourceSat(fma((r1).wwww,(C_cb0[127]).xxxx,(C_cb0[127]).yyyy));r1.w=nativeValue63.w;
vec4 nativeValue64=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue64.x;
vec4 nativeValue65=sqrt((r2).xxxx);r1.z=nativeValue65.z;
vec4 nativeValue66=textureLod(C_t21_s5,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue66.z;
vec4 nativeValue67=textureLod(C_t20_s5,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r1).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r0).xxzw,(r2).wwww,(r2).xxyz);r0.xzw=nativeValue70.xzw;
vec4 nativeValue71=texture(C_t11_s4,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=texture(C_t13_s4,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=texture(C_t10_s3,((r1).xyxx).xy).xywz;r1.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((r1).wwww,(r2).xyzw,(r3).xyzw);r2.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r2).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue78.xzw;
vec4 nativeValue79=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue79.z;
vec4 nativeValue80=sourceSat(((r1).xyxx)+(-((v0).wwww)));r1.xy=nativeValue80.xy;
vec4 nativeValue81=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue81.xy;
vec4 nativeValue82=fma((C_cb2[5]).xxxx,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue82.z;
vec4 nativeValue83=(-((r1).yyyy))+((r1).xxxx);r1.x=nativeValue83.x;
vec4 nativeValue84=fma((r1).zzzz,(r1).xxxx,(r1).yyyy);r1.x=nativeValue84.x;
vec4 nativeValue85=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue85.xy;
vec4 nativeValue86=((r0).yyyy)*((r1).yyyy);r2.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r0).yyyy)*((r1).xxxx);r1.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r0).xzwx)*((r1).wwww);o0.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r0).xzwx)*((r2).xyzx);o1.xyz=nativeValue89.xyz;
vec4 nativeValue90=(r1).wwww;o0.w=nativeValue90.w;
vec4 nativeValue91=(r1).xyzw;o2.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=(r2).wwww;o1.w=nativeValue92.w;
vec4 nativeValue93=(r2).xyzw;o3.xyzw=nativeValue93.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD14;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v6.xyzw=(Native_TEXCOORD6).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v10.xyzw=(Native_TEXCOORD10).xyzw;v14.xyz=(Native_TEXCOORD14).xyz;v15.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
