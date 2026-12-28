#version 430
uniform vec4 C_cb0[133];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s2;
uniform sampler2D C_t2_s2;
uniform samplerCube C_t0_s1;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue0.zw;
vec4 nativeValue1=((v10).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue1.xy;
vec4 nativeValue2=((r1).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue2.xy;
vec4 nativeValue3=intBitsToFloat(sourceFtoi((r2).xyxx));r0.xy=nativeValue3.xy;
vec4 nativeValue4=sourceLoad_t10(floatBitsToUint((r0).xyzw)).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)+(-((v0).wwww));r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.x=nativeValue8.x;
vec4 nativeValue9=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue9.y;
vec4 nativeValue10=inversesqrt((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((v2).xxyz);r0.yzw=nativeValue11.yzw;
vec4 nativeValue12=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.w=nativeValue12.w;
vec4 nativeValue13=inversesqrt((r1).wwww);r1.w=nativeValue13.w;
vec4 nativeValue14=((r1).wwww)*((v1).xyzx);r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=vec4(dot(((r0).yzwy).xyz,((r2).xyzx).xyz));r1.w=nativeValue15.w;
vec4 nativeValue16=((r1).wwww)*((r1).wwww);r2.w=nativeValue16.w;
vec4 nativeValue17=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x3f2aaab0u,0xc0000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbe2aaac1u,0x3fcccccdu,0x00000000u,0x00000000u))));r3.xy=nativeValue17.xy;
vec4 nativeValue18=sourceSat(((r3).xxxx)+((v7).wwww));r2.w=nativeValue18.w;
vec4 nativeValue19=((r3).yyyy)*((r3).yyyy);r3.x=nativeValue19.x;
vec4 nativeValue20=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0xc101999au,0xc101999au,0xc101999au,0xc101999au))));r2.w=nativeValue21.w;
vec4 nativeValue22=fma((r2).wwww,(r0).xxxx,uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.y=nativeValue22.y;
vec4 nativeValue23=((r0).xxxx)*((r2).wwww);r0.x=nativeValue23.x;
vec4 nativeValue24=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.w=nativeValue25.w;
if(floatBitsToUint((r2).wwww).x!=0u)discard;
vec4 nativeValue26=vec4(dot(((v9).xyzx).xyz,((v9).xyzx).xyz));r2.w=nativeValue26.w;
vec4 nativeValue27=inversesqrt((r2).wwww);r2.w=nativeValue27.w;
vec4 nativeValue28=((r2).wwww)*((v9).xxyz);r3.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r2).zxyz)*((r3).zwyz);r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r2).yzxy,(r3).wyzw,-((r4).xyzx));r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r5.xy=nativeValue31.xy;
vec4 nativeValue32=texture(C_t1_s2,((r5).xyxx).xy).xyzw;r5.xy=nativeValue32.xy;
vec4 nativeValue33=fma((r5).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3fbf4003u,0x3fbf4003u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf400000u,0xbf400000u)));r5.zw=nativeValue33.zw;
vec4 nativeValue34=((r5).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue34.xy;
vec4 nativeValue35=fma((r5).xyxx,(C_cb0[107]).xxxx,(v0).xyxx);r5.xy=nativeValue35.xy;
vec4 nativeValue36=fma((r5).xyxx,(v4).xyxx,(v4).zwzz);r5.xy=nativeValue36.xy;
vec4 nativeValue37=texture(C_t2_s2,((r5).xyxx).xy).yzwx;r2.w=nativeValue37.w;
vec4 nativeValue38=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue38.w;
vec4 nativeValue39=(-((r4).xyzx))*((r5).wwww);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r3).yyzw,(r5).zzzz,(r4).xxyz);r3.yzw=nativeValue40.yzw;
vec4 nativeValue41=vec4(dot(((r5).zwzz).xy,((r5).zwzz).xy));r4.x=nativeValue41.x;
vec4 nativeValue42=(-((r4).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.x=nativeValue42.x;
vec4 nativeValue43=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.x=nativeValue43.x;
vec4 nativeValue44=sqrt((r4).xxxx);r4.x=nativeValue44.x;
vec4 nativeValue45=fma((r2).xxyz,(r4).xxxx,(r3).yyzw);r3.yzw=nativeValue45.yzw;
vec4 nativeValue46=vec4(dot(((r3).yzwy).xyz,((r3).yzwy).xyz));r4.x=nativeValue46.x;
vec4 nativeValue47=inversesqrt((r4).xxxx);r4.x=nativeValue47.x;
vec4 nativeValue48=((r3).yyzw)*((r4).xxxx);r3.yzw=nativeValue48.yzw;
vec4 nativeValue49=vec4(dot(((r0).yzwy).xyz,((r3).yzwy).xyz));r3.y=nativeValue49.y;
vec4 nativeValue50=((r3).yyyy)*((r3).yyyy);r3.y=nativeValue50.y;
vec4 nativeValue51=sourceMin((r3).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue51.y;
vec4 nativeValue52=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf400000u,0xbf400000u,0xbf400000u,0xbf400000u)));r3.z=nativeValue52.z;
vec4 nativeValue53=(-(abs((r3).zzzz)))+(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r3.z=nativeValue53.z;
vec4 nativeValue54=sourceMax((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.z=nativeValue54.z;
vec4 nativeValue55=((r3).yyyy)*((r3).zzzz);r3.y=nativeValue55.y;
vec4 nativeValue56=((r3).yyyy)*((r3).yyyy);r3.y=nativeValue56.y;
vec4 nativeValue57=((r3).yyyy)*((C_cb0[112]).xxxx);r3.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(((r2).wwww)*((r3).yyyy));r2.w=nativeValue58.w;
vec4 nativeValue59=fma((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3dee0547u,0x3e5bddbau,0x3f6165f5u)),(C_cb0[113]).xxyz);r3.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r3).xxxx,-((r3).yzwy),(r3).yzwy);r3.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r1).wwww)+((r1).wwww);r2.w=nativeValue61.w;
vec4 nativeValue62=fma(-((r1).wwww),(r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue62.w;
vec4 nativeValue63=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue63.w;
vec4 nativeValue64=vec4(dot(((r1).wwww).xy,((r1).wwww).xy));r1.w=nativeValue64.w;
vec4 nativeValue65=((r1).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue65.w;
vec4 nativeValue66=fma((r2).xxyz,(r2).wwww,-((r0).yyzw));r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=vec4(textureQueryLod(C_t0_s1,((r0).yzwy).xyz).x);r2.x=nativeValue67.x;
vec4 nativeValue68=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.x=nativeValue68.x;
vec4 nativeValue69=textureLod(C_t0_s1,((r0).yzwy).xyz,((r2).xxxx).x).xzyw;r0.y=nativeValue69.y;
vec4 nativeValue70=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbca3d70au,0xbca3d70au,0xbca3d70au,0xbca3d70au))));r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)+((r0).yyyy);r0.y=nativeValue71.y;
vec4 nativeValue72=fma((r0).yyyy,(C_cb0[105]).xxyz,(r3).xxyz);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r0).yyzw,(v6).xxyz,uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=((r0).yzwy)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x00000000u)));r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r2.x=nativeValue77.x;
vec4 nativeValue78=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)),-((r2).xxxx));r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3f400000u,0x3f400000u)),(r2).xxxx);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((r0).yzwy,(r1).wwww,-((r0).yzwy));r2.xyz=nativeValue80.xyz;
vec4 nativeValue81=sourceSat((C_cb0[131]).xxxx);r1.w=nativeValue81.w;
vec4 nativeValue82=fma((r1).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue84.yzw;
vec4 nativeValue85=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue85.yzw;
vec4 nativeValue86=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue86.w;
vec4 nativeValue87=sqrt((r1).wwww);r1.w=nativeValue87.w;
vec4 nativeValue88=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue88.x;
vec4 nativeValue89=sourceSat(fma((r1).wwww,(C_cb0[132]).xxxx,(C_cb0[132]).yyyy));r1.w=nativeValue89.w;
vec4 nativeValue90=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue90.x;
vec4 nativeValue91=sqrt((r2).xxxx);r1.z=nativeValue91.z;
vec4 nativeValue92=textureLod(C_t21_s4,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue92.z;
vec4 nativeValue93=textureLod(C_t20_s4,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((r1).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=texture(C_t11_s3,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=texture(C_t13_s3,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=fma((r1).wwww,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue101.xyz;
vec4 nativeValue102=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue103.yzw;
vec4 nativeValue104=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue104.xyz;
vec4 nativeValue105=(r0).xxxx;o0.w=nativeValue105.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD30;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD9).w;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v9.xyz=(Native_TEXCOORD30).xyz;v10.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
