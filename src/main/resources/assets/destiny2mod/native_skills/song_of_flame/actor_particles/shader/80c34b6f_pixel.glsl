#version 430
uniform vec4 C_cb0[141];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue9.z;
vec4 nativeValue10=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue11.z;
vec4 nativeValue12=fract((r0).zzzz);r1.x=nativeValue12.x;
vec4 nativeValue13=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r1.y=nativeValue13.y;
vec4 nativeValue14=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue14.x;
vec4 nativeValue15=sqrt((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=fma((r1).xxyx,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r0.yz=nativeValue16.yz;
vec4 nativeValue17=((r0).zzzy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f333333u)));r1.zw=nativeValue17.zw;
vec4 nativeValue18=roundEven((r1).zzzw);r1.zw=nativeValue18.zw;
vec4 nativeValue19=fma((r0).zzzy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f333333u)),-((r1).zzzw));r1.zw=nativeValue19.zw;
vec4 nativeValue20=(abs((r1).wwww))*(uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)));r2.y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x80000000u,0x00000000u));r2.xz=nativeValue21.xz;
vec4 nativeValue22=((r2).xyxx)+(uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue22.xy;
vec4 nativeValue23=((r1).zzzw)*((r2).xxxy);r1.zw=nativeValue23.zw;
vec4 nativeValue24=(abs((r1).wwww))*(uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)));r2.w=nativeValue24.w;
vec4 nativeValue25=((r2).zwzz)+(uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r2.xy=nativeValue25.xy;
vec4 nativeValue26=((r1).zzzw)*((r2).xxxy);r1.zw=nativeValue26.zw;
vec4 nativeValue27=fma((C_cb0[17]).wwzw,(r1).zzwz,(r0).yyzy);r0.yz=nativeValue27.yz;
vec4 nativeValue28=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue28.y;
vec4 nativeValue29=fma((r1).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r0.zw=nativeValue29.zw;
vec4 nativeValue30=fma((r1).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue30.xy;
vec4 nativeValue31=texture(C_t1_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u))));r1.x=nativeValue32.x;
vec4 nativeValue33=((r0).wwzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.yz=nativeValue33.yz;
vec4 nativeValue34=roundEven((r1).yyzy);r1.yz=nativeValue34.yz;
vec4 nativeValue35=fma((r0).wwzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r1).yyzy));r1.yz=nativeValue35.yz;
vec4 nativeValue36=(abs((r1).zzzz))*(uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0xc1800000u,0xc1800000u)));r2.y=nativeValue36.y;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x80000000u,0x00000000u));r2.xz=nativeValue37.xz;
vec4 nativeValue38=((r2).xyxx)+(uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue38.xy;
vec4 nativeValue39=((r1).yyzy)*((r2).xxyx);r1.yz=nativeValue39.yz;
vec4 nativeValue40=(abs((r1).zzzz))*(uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x3e666666u,0x3e666666u)));r2.w=nativeValue40.w;
vec4 nativeValue41=((r2).zwzz)+(uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r2.xy=nativeValue41.xy;
vec4 nativeValue42=((r1).yyzy)*((r2).xxyx);r1.yz=nativeValue42.yz;
vec4 nativeValue43=fma((C_cb0[17]).yyyx,(r1).yyyz,(r0).zzzw);r0.zw=nativeValue43.zw;
vec4 nativeValue44=texture(C_t0_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue44.z;
vec4 nativeValue45=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)*((C_cb0[23]).xxxx);r0.y=nativeValue46.y;
vec4 nativeValue47=sourceSat(fma((r0).xxxx,(C_cb0[16]).zzzx,(C_cb0[16]).wwwy));r0.zw=nativeValue47.zw;
vec4 nativeValue48=sourceSat(fma((r0).xxxx,(C_cb0[15]).zzxz,(C_cb0[15]).wwyw));r1.yz=nativeValue48.yz;
vec4 nativeValue49=log2((r0).zzzz);r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxxx)*((C_cb0[107]).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=exp2((r0).xxxx);r0.x=nativeValue51.x;
vec4 nativeValue52=((r0).wwww)*((r0).xxxx);r0.x=nativeValue52.x;
vec4 nativeValue53=fma((r0).yyyy,uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)),(r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=((r1).xxxx)*((r0).xxxx);r0.x=nativeValue54.x;
vec4 nativeValue55=((r1).yyyy)*((r1).yyyy);r0.y=nativeValue55.y;
vec4 nativeValue56=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue56.x;
vec4 nativeValue57=((r1).zzzz)*((r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=sourceSat(fma(abs((v0).yyyy),uintBitsToFloat(uvec4(0xbfc00000u,0xbfc00000u,0xbfc00000u,0xbfc00000u)),uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u))));r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue59.x;
vec4 nativeValue60=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=sourceSat(((r0).xxxx)*((C_cb0[23]).zzzz));r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue62.y;
vec4 nativeValue63=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue64.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue65.zw;
vec4 nativeValue66=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue66.xy;
vec4 nativeValue67=((r2).xxyx)*((C_cb12[12]).xxyx);r0.yz=nativeValue67.yz;
vec4 nativeValue68=intBitsToFloat(sourceFtoi((r0).yzyy));r1.xy=nativeValue68.xy;
vec4 nativeValue69=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yxzw;r0.y=nativeValue69.y;
vec4 nativeValue70=fma((r0).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.y=nativeValue70.y;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue71.y;
vec4 nativeValue72=sourceSat(((r0).yyyy)+(-((v0).wwww)));r0.y=nativeValue72.y;
vec4 nativeValue73=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue73.y;
vec4 nativeValue74=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue74.y;
vec4 nativeValue75=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue75.x;
vec4 nativeValue76=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue76.y;
vec4 nativeValue77=sqrt((r0).yyyy);r0.y=nativeValue77.y;
vec4 nativeValue78=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue78.z;
vec4 nativeValue79=sourceSat(fma((r0).yyyy,(C_cb0[140]).xxxx,(C_cb0[140]).yyyy));r0.y=nativeValue79.y;
vec4 nativeValue80=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue80.z;
vec4 nativeValue81=sqrt((r0).zzzz);r2.z=nativeValue81.z;
vec4 nativeValue82=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue82.z;
vec4 nativeValue83=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r1).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r1.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((r0).zzzz,(r1).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r1.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((C_cb0[14]).xyzx)*((C_cb0[23]).wwww);r3.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r3).xyzx)*((C_cb13[1]).wwww);r3.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r3).xyzx)*((C_cb13[1]).xxxx);r3.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r3).xyzx)*((C_cb8[7]).xyzx);r3.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r3).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue90.xyz;
vec4 nativeValue91=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma((r0).yyyy,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=((r2).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue95.yzw;
vec4 nativeValue96=fma((r2).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue97.yzw;
vec4 nativeValue98=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue98.xyz;
vec4 nativeValue99=(r0).xxxx;o0.w=nativeValue99.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
