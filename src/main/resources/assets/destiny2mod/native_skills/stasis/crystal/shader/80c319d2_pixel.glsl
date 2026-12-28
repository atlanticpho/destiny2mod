#version 430
uniform vec4 C_cb0[131];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s2;
uniform sampler2D C_t23_s3;
uniform sampler2D C_t2_s2;
uniform samplerCube C_t0_s1;
uniform sampler3D C_t21_s5;
uniform sampler2D C_t20_s5;
uniform sampler2D C_t11_s4;
uniform sampler2D C_t13_s4;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue0.zw;
vec4 nativeValue1=((v11).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue1.xy;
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
vec4 nativeValue18=sourceSat(((r3).xxxx)+((v7).zzzz));r2.w=nativeValue18.w;
vec4 nativeValue19=((r3).yyyy)*((r3).yyyy);r3.x=nativeValue19.x;
vec4 nativeValue20=fma((r3).xxxx,uintBitsToFloat(uvec4(0x3ecccccdu,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r3.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma((r2).wwww,uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)),uintBitsToFloat(uvec4(0xc101999au,0xc101999au,0xc101999au,0xc101999au))));r2.w=nativeValue21.w;
vec4 nativeValue22=((r0).xxxx)*((r2).wwww);r0.x=nativeValue22.x;
vec4 nativeValue23=sourceSat(((r0).xxxx)*((v9).zzzz));r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r2.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue25.x;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.w=nativeValue26.w;
if(floatBitsToUint((r2).wwww).x!=0u)discard;
vec4 nativeValue27=vec4(dot(((v10).xyzx).xyz,((v10).xyzx).xyz));r2.w=nativeValue27.w;
vec4 nativeValue28=inversesqrt((r2).wwww);r2.w=nativeValue28.w;
vec4 nativeValue29=((r2).wwww)*((v10).xxyz);r3.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r2).zxyz)*((r3).zwyz);r4.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r2).yzxy,(r3).wyzw,-((r4).xyzx));r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((v0).xyxx,(v6).xyxx,(v6).zwzz);r5.xy=nativeValue32.xy;
vec4 nativeValue33=texture(C_t1_s2,((r5).xyxx).xy).xyzw;r5.xy=nativeValue33.xy;
vec4 nativeValue34=fma((r5).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3fbf4003u,0x3fbf4003u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf400000u,0xbf400000u)));r5.zw=nativeValue34.zw;
vec4 nativeValue35=((r5).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r5.xy=nativeValue35.xy;
vec4 nativeValue36=(-((r4).xyzx))*((r5).wwww);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r3).yyzw,(r5).zzzz,(r4).xxyz);r3.yzw=nativeValue37.yzw;
vec4 nativeValue38=vec4(dot(((r5).zwzz).xy,((r5).zwzz).xy));r2.w=nativeValue38.w;
vec4 nativeValue39=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue39.w;
vec4 nativeValue40=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.w=nativeValue40.w;
vec4 nativeValue41=sqrt((r2).wwww);r2.w=nativeValue41.w;
vec4 nativeValue42=fma((r2).xxyz,(r2).wwww,(r3).yyzw);r3.yzw=nativeValue42.yzw;
vec4 nativeValue43=vec4(dot(((r3).yzwy).xyz,((r3).yzwy).xyz));r2.w=nativeValue43.w;
vec4 nativeValue44=inversesqrt((r2).wwww);r2.w=nativeValue44.w;
vec4 nativeValue45=((r2).wwww)*((r3).yyzw);r3.yzw=nativeValue45.yzw;
vec4 nativeValue46=vec4(dot(((r0).yzwy).xyz,((r3).yzwy).xyz));r2.w=nativeValue46.w;
vec4 nativeValue47=((r2).wwww)*((r2).wwww);r2.w=nativeValue47.w;
vec4 nativeValue48=sourceMin((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue48.w;
vec4 nativeValue49=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf400000u,0xbf400000u,0xbf400000u,0xbf400000u)));r3.y=nativeValue49.y;
vec4 nativeValue50=(-(abs((r3).yyyy)))+(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r3.y=nativeValue50.y;
vec4 nativeValue51=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.y=nativeValue51.y;
vec4 nativeValue52=((r2).wwww)*((r3).yyyy);r2.w=nativeValue52.w;
vec4 nativeValue53=((r2).wwww)*((r2).wwww);r2.w=nativeValue53.w;
vec4 nativeValue54=((r2).wwww)*((C_cb0[112]).xxxx);r2.w=nativeValue54.w;
vec4 nativeValue55=fma((r5).xxyx,(C_cb0[107]).xxxx,(v0).xxyx);r3.yz=nativeValue55.yz;
vec4 nativeValue56=fma((r5).xyxx,(C_cb0[107]).xxxx,(r1).xyxx);r4.xy=nativeValue56.xy;
vec4 nativeValue57=texture(C_t23_s3,((r4).xyxx).xy).xyzw;r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r3).yyzy,(v5).xxyx,(v5).zzwz);r3.yz=nativeValue58.yz;
vec4 nativeValue59=texture(C_t2_s2,((r3).yzyy).xy).yxzw;r3.y=nativeValue59.y;
vec4 nativeValue60=(-((r3).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.y=nativeValue60.y;
vec4 nativeValue61=sourceSat(((r2).wwww)*((r3).yyyy));r2.w=nativeValue61.w;
vec4 nativeValue62=fma((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3dee0547u,0x3e5bddbau,0x3f6165f5u)),(C_cb0[113]).xxyz);r3.yzw=nativeValue62.yzw;
vec4 nativeValue63=(-((r3).yzwy))+((r4).xyzx);r4.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r3).xxxx,(r4).xyzx,(r3).yzwy);r3.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r1).wwww)+((r1).wwww);r2.w=nativeValue65.w;
vec4 nativeValue66=fma(-((r1).wwww),(r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue66.w;
vec4 nativeValue67=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue67.w;
vec4 nativeValue68=vec4(dot(((r1).wwww).xy,((r1).wwww).xy));r1.w=nativeValue68.w;
vec4 nativeValue69=((r1).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue69.w;
vec4 nativeValue70=fma((r2).xxyz,(r2).wwww,-((r0).yyzw));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=vec4(textureQueryLod(C_t0_s1,((r0).yzwy).xyz).x);r2.x=nativeValue71.x;
vec4 nativeValue72=sourceMax((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r2.x=nativeValue72.x;
vec4 nativeValue73=textureLod(C_t0_s1,((r0).yzwy).xyz,((r2).xxxx).x).xzyw;r0.y=nativeValue73.y;
vec4 nativeValue74=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu,0x3f8ccccdu)),uintBitsToFloat(uvec4(0xbca3d70au,0xbca3d70au,0xbca3d70au,0xbca3d70au))));r0.y=nativeValue74.y;
vec4 nativeValue75=((r0).yyyy)+((r0).yyyy);r0.y=nativeValue75.y;
vec4 nativeValue76=fma((r0).yyyy,(C_cb0[105]).xxyz,(r3).xxyz);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r0).yyzw,(C_cb0[117]).xxyz,uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=vec4(dot(((r0).yzwy).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r2.x=nativeValue80.x;
vec4 nativeValue81=((r0).yyzw)+(-((r2).xxxx));r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3f400000u,0x3f400000u)),(r2).xxxx);r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r0).yzwy,(r1).wwww,-((r0).yzwy));r2.xyz=nativeValue83.xyz;
vec4 nativeValue84=sourceSat((C_cb0[129]).xxxx);r1.w=nativeValue84.w;
vec4 nativeValue85=fma((r1).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue85.yzw;
vec4 nativeValue86=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue86.yzw;
vec4 nativeValue87=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue87.yzw;
vec4 nativeValue88=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue89.w;
vec4 nativeValue90=sqrt((r1).wwww);r1.w=nativeValue90.w;
vec4 nativeValue91=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue91.x;
vec4 nativeValue92=sourceSat(fma((r1).wwww,(C_cb0[130]).xxxx,(C_cb0[130]).yyyy));r1.w=nativeValue92.w;
vec4 nativeValue93=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue93.x;
vec4 nativeValue94=sqrt((r2).xxxx);r1.z=nativeValue94.z;
vec4 nativeValue95=textureLod(C_t21_s5,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue95.z;
vec4 nativeValue96=textureLod(C_t20_s5,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((r1).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue99.yzw;
vec4 nativeValue100=texture(C_t11_s4,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=texture(C_t13_s4,((r1).xyxx).xy).xyzw;r3.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue102.xyzw;
vec4 nativeValue103=fma((r1).wwww,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue106.yzw;
vec4 nativeValue107=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue107.xyz;
vec4 nativeValue108=(r0).xxxx;o0.w=nativeValue108.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD30;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v9.xyz=(Native_TEXCOORD9).xyz;v10.xyz=(Native_TEXCOORD30).xyz;v11.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
