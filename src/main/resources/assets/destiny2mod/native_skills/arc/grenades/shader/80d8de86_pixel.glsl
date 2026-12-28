#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s5;
uniform sampler2D C_t1_s5;
uniform sampler3D C_t16_s2;
uniform sampler3D C_t17_s2;
uniform sampler3D C_t18_s2;
uniform sampler3D C_t19_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v6).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=texture(C_t0_s5,((v0).xyxx).xy).xyzw;r3.xyz=nativeValue6.xyz;
vec4 nativeValue7=((v4).yyyy)*((C_cb0[123]).xxxx);r2.w=nativeValue7.w;
vec4 nativeValue8=floor((r2).wwww);r2.w=nativeValue8.w;
vec4 nativeValue9=((r2).wwww)*((C_cb0[120]).xyxx);r4.xy=nativeValue9.xy;
vec4 nativeValue10=fma((v0).xyxx,(C_cb0[119]).xyxx,(r4).xyxx);r4.xy=nativeValue10.xy;
vec4 nativeValue11=texture(C_t1_s5,((r4).xyxx).xy).yzwx;r2.w=nativeValue11.w;
vec4 nativeValue12=log2((r2).wwww);r2.w=nativeValue12.w;
vec4 nativeValue13=((r2).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.w=nativeValue13.w;
vec4 nativeValue14=exp2((r2).wwww);r2.w=nativeValue14.w;
vec4 nativeValue15=sourceSat(((r2).wwww)*((v4).wwww));r2.w=nativeValue15.w;
vec4 nativeValue16=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue17.w;
if(floatBitsToUint((r3).wwww).x!=0u)discard;
vec4 nativeValue18=((r0).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue18.xy;
vec4 nativeValue19=intBitsToFloat(sourceFtoi((r4).xyxx));r4.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue20.zw;
vec4 nativeValue21=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yzwx;r3.w=nativeValue21.w;
vec4 nativeValue22=fma((r3).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.w=nativeValue22.w;
vec4 nativeValue23=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue23.w;
vec4 nativeValue24=((r3).wwww)+(-((v0).wwww));r3.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(((r3).wwww)/((v4).zzzz));r3.w=nativeValue25.w;
vec4 nativeValue26=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue26.w;
vec4 nativeValue27=((r3).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r3.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceMax((r3).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r3).xyzx)*((v3).xyzx);r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r3).xyzx)*((v5).xxxx);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue32.xyz;
vec4 nativeValue33=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=sourceMax((r4).yyyy,(r4).xxxx);r4.x=nativeValue36.x;
vec4 nativeValue37=sourceMax((r4).zzzz,(r4).xxxx);r4.x=nativeValue37.x;
vec4 nativeValue38=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r4.x=nativeValue38.x;
vec4 nativeValue39=log2((r4).xxxx);r4.x=nativeValue39.x;
vec4 nativeValue40=floor((r4).xxxx);r4.x=nativeValue40.x;
vec4 nativeValue41=((r4).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue41.z;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r4.w=nativeValue42.w;
vec4 nativeValue43=exp2((r4).zzzz);r5.x=nativeValue43.x;
vec4 nativeValue44=((r5).xxxx)*((C_cb3[6]).xxyz);r5.yzw=nativeValue44.yzw;
vec4 nativeValue45=((C_cb3[0]).xyzx)/((r5).yzwy);r6.xyz=nativeValue45.xyz;
vec4 nativeValue46=floor((r6).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma(-((r6).xyzx),(r5).yzwy,(r2).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r2).xyzx)/((r5).xxxx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue51.xy;
vec4 nativeValue52=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue53.z;
vec4 nativeValue54=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue54.xy;
vec4 nativeValue55=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue55.w;
vec4 nativeValue56=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=(C_cb8[4]).zwzz;r4.xy=nativeValue58.xy;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue59.z;
vec4 nativeValue60=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=textureLod(C_t16_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=textureLod(C_t17_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=textureLod(C_t18_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue64.w;
vec4 nativeValue65=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue65.w;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r4.w=nativeValue66.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue67=textureLod(C_t16_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=textureLod(C_t17_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=textureLod(C_t18_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue75.xyzw;
}
vec4 nativeValue76=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue76.w;
vec4 nativeValue77=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue77.x;
vec4 nativeValue78=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue78.y;
vec4 nativeValue79=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue79.z;
vec4 nativeValue80=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue80.xyz;
vec4 nativeValue81=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue81.w;
vec4 nativeValue82=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue82.w;
vec4 nativeValue83=log2((r1).wwww);r1.w=nativeValue83.w;
vec4 nativeValue84=((r1).wwww)*((C_cb0[114]).xxxx);r1.w=nativeValue84.w;
vec4 nativeValue85=exp2((r1).wwww);r1.w=nativeValue85.w;
vec4 nativeValue86=textureLod(C_t19_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue86.x;
vec4 nativeValue87=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue87.x;
vec4 nativeValue88=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue88.w;
vec4 nativeValue89=sourceSat(vec4(dot(((C_cb0[112]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue89.x;
vec4 nativeValue90=((r1).wwww)*((C_cb0[111]).xxyz);r1.yzw=nativeValue90.yzw;
vec4 nativeValue91=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue91.yzw;
vec4 nativeValue92=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=((r1).xyzx)*((r3).xyzx);r1.xyz=nativeValue94.xyz;
vec4 nativeValue95=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue95.w;
vec4 nativeValue96=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue97.w;
vec4 nativeValue98=sqrt((r1).wwww);r1.w=nativeValue98.w;
vec4 nativeValue99=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue99.x;
vec4 nativeValue100=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue100.x;
vec4 nativeValue101=sqrt((r2).xxxx);r0.z=nativeValue101.z;
vec4 nativeValue102=textureLod(C_t21_s4,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue102.z;
vec4 nativeValue103=textureLod(C_t20_s4,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=sourceSat(fma((r1).wwww,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r0.z=nativeValue106.z;
vec4 nativeValue107=texture(C_t11_s3,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=texture(C_t13_s3,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue111.xyz;
vec4 nativeValue112=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue112.xyz;
vec4 nativeValue113=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue113.xyz;
vec4 nativeValue114=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue115.xyz;
vec4 nativeValue116=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue116.x;
vec4 nativeValue117=((r0).wwww)*((r1).xxxx);r0.w=nativeValue117.w;
vec4 nativeValue118=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue118.xyz;
vec4 nativeValue119=(r0).wwww;o0.w=nativeValue119.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xy=(Native_TEXCOORD5).xy;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
