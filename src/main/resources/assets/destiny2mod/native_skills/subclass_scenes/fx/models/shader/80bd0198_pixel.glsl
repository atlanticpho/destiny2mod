#version 430
uniform vec4 C_cb0[22];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t1_s4;
uniform sampler2D C_t2_s4;
uniform sampler2D C_t15_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue0=vec4(dot(((v0).xyzx).xyz,((v0).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=log2(abs((r0).xyzx));r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=((r0).xyzx)*((C_cb0[10]).xxxx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=exp2((r0).xyzx);r0.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u))).xyz));r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue7.xyz;
vec4 nativeValue8=fma((v4).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t1_s4,((r1).xyxx).xy).xyzw;r1.xy=nativeValue9.xy;
vec4 nativeValue10=((r1).xyxx)+(-((C_cb0[13]).xyxx));r1.xy=nativeValue10.xy;
vec4 nativeValue11=fma((r1).xyxx,(C_cb0[12]).xxxx,(v4).xyxx);r1.xy=nativeValue11.xy;
vec4 nativeValue12=fma((r1).xyxx,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r1.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t2_s4,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=(r1).xxxx;r2.z=nativeValue14.z;
vec4 nativeValue15=fma((v4).yzxz,(C_cb0[11]).xyxy,(C_cb0[11]).zwzw);r3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=texture(C_t1_s4,((r3).xyxx).xy).xzwy;r1.xw=nativeValue16.xw;
vec4 nativeValue17=texture(C_t1_s4,((r3).zwzz).xy).xyzw;r3.xy=nativeValue17.xy;
vec4 nativeValue18=((r3).xyxx)+(-((C_cb0[13]).xyxx));r3.xy=nativeValue18.xy;
vec4 nativeValue19=fma((r3).xyxx,(C_cb0[12]).xxxx,(v4).xzxx);r3.xy=nativeValue19.xy;
vec4 nativeValue20=fma((r3).xyxx,(C_cb0[14]).xyxx,(C_cb0[14]).zwzz);r3.xy=nativeValue20.xy;
vec4 nativeValue21=texture(C_t2_s4,((r3).xyxx).xy).xzyw;r3.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r1).xxxw)+(-((C_cb0[13]).xxxy));r1.xw=nativeValue22.xw;
vec4 nativeValue23=fma((r1).xxxw,(C_cb0[12]).xxxx,(v4).yyyz);r1.xw=nativeValue23.xw;
vec4 nativeValue24=fma((r1).xxxw,(C_cb0[14]).xxxy,(C_cb0[14]).zzzw);r1.xw=nativeValue24.xw;
vec4 nativeValue25=texture(C_t2_s4,((r1).xwxx).xy).yxzw;r4.xyz=nativeValue25.xyz;
vec4 nativeValue26=(r4).yyyy;r2.x=nativeValue26.x;
vec4 nativeValue27=(r3).xxxx;r2.y=nativeValue27.y;
vec4 nativeValue28=vec4(dot(((r2).xyzx).xyz,((r0).xyzx).xyz));r2.x=nativeValue28.x;
vec4 nativeValue29=(r4).zzzz;r3.x=nativeValue29.x;
vec4 nativeValue30=(r3).zzzz;r4.y=nativeValue30.y;
vec4 nativeValue31=(r1).yyyy;r4.z=nativeValue31.z;
vec4 nativeValue32=(r1).zzzz;r3.z=nativeValue32.z;
vec4 nativeValue33=vec4(dot(((r3).xyzx).xyz,((r0).xyzx).xyz));r2.z=nativeValue33.z;
vec4 nativeValue34=vec4(dot(((r4).xyzx).xyz,((r0).xyzx).xyz));r2.y=nativeValue34.y;
vec4 nativeValue35=sourceSat(fma((r2).xyzx,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=(-((v4).xyzx))+((C_cb12[14]).xyzx);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue37.w;
vec4 nativeValue38=inversesqrt((r0).wwww);r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*((r1).xyzx);r2.xyz=nativeValue39.xyz;
vec4 nativeValue40=vec4(dot(((r1).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r0.w=nativeValue40.w;
vec4 nativeValue41=vec4(dot(((r2).xyzx).xyz,((v0).xyzx).xyz));r1.x=nativeValue41.x;
vec4 nativeValue42=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(fma((r1).xxxx,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r1.x=nativeValue43.x;
vec4 nativeValue44=log2((r1).xxxx);r1.x=nativeValue44.x;
vec4 nativeValue45=((r1).xxxx)*((C_cb0[17]).xxxx);r1.x=nativeValue45.x;
vec4 nativeValue46=exp2((r1).xxxx);r1.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue47.zw;
vec4 nativeValue48=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue48.xy;
vec4 nativeValue49=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue49.yz;
vec4 nativeValue50=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue50.xy;
vec4 nativeValue51=sourceLoad_t0(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue51.y;
vec4 nativeValue52=fma((r1).yyyy,(C_cb0[1]).yyyy,(C_cb0[1]).xxxx);r1.y=nativeValue52.y;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue53.y;
vec4 nativeValue54=(-(abs((r0).wwww)))+((r1).yyyy);r0.w=nativeValue54.w;
vec4 nativeValue55=sourceSat(fma((r0).wwww,(C_cb0[18]).xxxx,(C_cb0[18]).yyyy));r0.w=nativeValue55.w;
vec4 nativeValue56=log2((r0).wwww);r0.w=nativeValue56.w;
vec4 nativeValue57=((r0).wwww)*((C_cb0[19]).xxxx);r0.w=nativeValue57.w;
vec4 nativeValue58=exp2((r0).wwww);r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)*((r1).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=((r0).wwww)*((r0).xxxx);r0.w=nativeValue60.w;
vec4 nativeValue61=((r0).xyzx)*((C_cb0[9]).xyzx);r0.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r0).xyzx)*((C_cb0[20]).xxxx);r0.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue64.xyz;
vec4 nativeValue65=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue65.w;
vec4 nativeValue66=((r0).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.x=nativeValue66.x;
vec4 nativeValue67=((r0).wwww)*((C_cb0[21]).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue68.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r1.x=nativeValue69.x;
vec4 nativeValue70=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue70.x;
vec4 nativeValue71=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue71.yzw;
vec4 nativeValue72=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue72.y;
vec4 nativeValue73=sqrt((r1).yyyy);r1.y=nativeValue73.y;
vec4 nativeValue74=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue74.x;
vec4 nativeValue75=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue75.x;
vec4 nativeValue76=sqrt((r1).xxxx);r2.x=nativeValue76.x;
vec4 nativeValue77=((r1).wwww)/((r1).yyyy);r1.x=nativeValue77.x;
vec4 nativeValue78=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue78.y;
vec4 nativeValue79=textureLod(C_t15_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r0).xyzx)*((r2).xyzx);r0.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue81.x;
vec4 nativeValue82=sourceSat(fma((r1).yyyy,(C_cb0[4]).xxxx,(C_cb0[4]).yyyy));r1.y=nativeValue82.y;
vec4 nativeValue83=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue83.x;
vec4 nativeValue84=sqrt((r1).xxxx);r3.z=nativeValue84.z;
vec4 nativeValue85=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue85.x;
vec4 nativeValue86=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r1).xxxx,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((r0).xyzx,(r4).wwww,(r4).xyzx);r0.xyz=nativeValue89.xyz;
vec4 nativeValue90=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=(-((r3).xyzw))+((r4).xyzw);r4.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((r1).yyyy,(r4).xyzw,(r3).xyzw);r1.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma((r2).wwww,(C_cb0[7]).xxxx,-((r2).wwww));r2.x=nativeValue94.x;
vec4 nativeValue95=fma((r1).wwww,(r2).xxxx,(r1).wwww);r1.w=nativeValue95.w;
vec4 nativeValue96=((C_cb0[6]).xxxx)*((C_cb13[1]).xxxx);r2.x=nativeValue96.x;
vec4 nativeValue97=((r1).wwww)*((r2).xxxx);r1.w=nativeValue97.w;
vec4 nativeValue98=fma(-((r2).xxxx),(r2).wwww,(r2).xxxx);r2.x=nativeValue98.x;
vec4 nativeValue99=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((C_cb0[5]).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r0).xyzx)+((r1).xyzx);r0.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue102.xyz;
vec4 nativeValue103=(r0).wwww;o0.w=nativeValue103.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
