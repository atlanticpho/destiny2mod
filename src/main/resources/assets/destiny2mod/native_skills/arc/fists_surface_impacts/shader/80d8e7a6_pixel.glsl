#version 430
uniform vec4 C_cb0[139];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
uniform sampler3D C_t16_s3;
uniform sampler3D C_t17_s3;
uniform sampler3D C_t18_s3;
uniform sampler3D C_t19_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v5).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r3.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t0_s1,((r3).xyxx).xy).xyzw;r3.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r3).xyxx,(v3).wwww,(v0).xyxx);r3.xy=nativeValue8.xy;
vec4 nativeValue9=fma((v3).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r3).xyxx);r3.xy=nativeValue9.xy;
vec4 nativeValue10=((C_cb0[15]).zzzz)*((C_cb0[138]).xxxx);r2.w=nativeValue10.w;
vec4 nativeValue11=floor((r2).wwww);r2.w=nativeValue11.w;
vec4 nativeValue12=((r2).wwww)*((C_cb0[135]).xxxy);r3.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r3).xyxx,(C_cb0[134]).xyxx,(r3).zwzz);r3.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t3_s1,((r3).xyxx).xy).yzwx;r2.w=nativeValue14.w;
vec4 nativeValue15=sourceSat(fma((r2).wwww,(v3).xxxx,(v3).yyyy));r2.w=nativeValue15.w;
vec4 nativeValue16=sourceSat(((r2).wwww)*((v4).wwww));r3.x=nativeValue16.x;
vec4 nativeValue17=((r3).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan((r3).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.y=nativeValue18.y;
if(floatBitsToUint((r3).yyyy).x!=0u)discard;
vec4 nativeValue19=fma((r2).wwww,uintBitsToFloat(uvec4(0xbe3f7ceeu,0xbe3f7ceeu,0xbe3f7ceeu,0xbe3f7ceeu)),uintBitsToFloat(uvec4(0x3ebf7ceeu,0x3ebf7ceeu,0x3ebf7ceeu,0x3ebf7ceeu)));r2.w=nativeValue19.w;
vec4 nativeValue20=((r0).xxyx)*((C_cb12[12]).xxyx);r3.yz=nativeValue20.yz;
vec4 nativeValue21=intBitsToFloat(sourceFtoi((r3).yzyy));r4.xy=nativeValue21.xy;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue22.zw;
vec4 nativeValue23=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yxzw;r3.y=nativeValue23.y;
vec4 nativeValue24=fma((r3).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.y=nativeValue24.y;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).yyyy);r3.y=nativeValue25.y;
vec4 nativeValue26=((r3).yyyy)+(-((v0).wwww));r3.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(((r3).yyyy)/((r2).wwww));r2.w=nativeValue27.w;
vec4 nativeValue28=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue28.w;
vec4 nativeValue29=fma((v0).xxyx,(C_cb0[13]).xxyx,(C_cb0[13]).zzwz);r3.yz=nativeValue29.yz;
vec4 nativeValue30=texture(C_t0_s1,((r3).yzyy).xy).zxyw;r3.yz=nativeValue30.yz;
vec4 nativeValue31=((r3).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r3.yz=nativeValue31.yz;
vec4 nativeValue32=fma((r3).yyzy,(C_cb0[98]).xxxx,(v0).xxyx);r3.yz=nativeValue32.yz;
vec4 nativeValue33=fma((r3).yzyy,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r4.xy=nativeValue33.xy;
vec4 nativeValue34=texture(C_t1_s1,((r4).xyxx).xy).xyzw;r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=sourceSat((r4).xyzx);r4.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r4).xyzx)*((C_cb0[102]).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r3).yyzy,(C_cb0[10]).xxyx,(C_cb0[10]).zzwz);r3.yz=nativeValue37.yz;
vec4 nativeValue38=texture(C_t2_s1,((r3).yzyy).xy).wxyz;r3.yzw=nativeValue38.yzw;
vec4 nativeValue39=sourceSat((r3).yyzw);r3.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r3).yyzw)*((C_cb0[105]).xxyz);r3.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((r4).xxyz,(r3).yyzw,(C_cb0[106]).xxyz);r3.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r3).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r3.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r3.yzw=nativeValue43.yzw;
vec4 nativeValue44=sourceMax((r3).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3ecccccdu,0x3ecccccdu,0x3ecccccdu)));r3.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=sourceMax((r4).yyyy,(r4).xxxx);r4.x=nativeValue50.x;
vec4 nativeValue51=sourceMax((r4).zzzz,(r4).xxxx);r4.x=nativeValue51.x;
vec4 nativeValue52=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r4.x=nativeValue52.x;
vec4 nativeValue53=log2((r4).xxxx);r4.x=nativeValue53.x;
vec4 nativeValue54=floor((r4).xxxx);r4.x=nativeValue54.x;
vec4 nativeValue55=((r4).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue55.z;
vec4 nativeValue56=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r4.w=nativeValue56.w;
vec4 nativeValue57=exp2((r4).zzzz);r5.x=nativeValue57.x;
vec4 nativeValue58=((r5).xxxx)*((C_cb3[6]).xxyz);r5.yzw=nativeValue58.yzw;
vec4 nativeValue59=((C_cb3[0]).xyzx)/((r5).yzwy);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=floor((r6).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma(-((r6).xyzx),(r5).yzwy,(r2).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r2).xyzx)/((r5).xxxx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue65.xy;
vec4 nativeValue66=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue67.z;
vec4 nativeValue68=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue68.xy;
vec4 nativeValue69=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue69.w;
vec4 nativeValue70=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=(C_cb8[4]).zwzz;r4.xy=nativeValue72.xy;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue73.z;
vec4 nativeValue74=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue78.w;
vec4 nativeValue79=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue79.w;
vec4 nativeValue80=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r4.w=nativeValue80.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue81=textureLod(C_t16_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=textureLod(C_t17_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=textureLod(C_t18_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue89.xyzw;
}
vec4 nativeValue90=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue90.w;
vec4 nativeValue91=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue91.x;
vec4 nativeValue92=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue92.y;
vec4 nativeValue93=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue93.z;
vec4 nativeValue94=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue94.xyz;
vec4 nativeValue95=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue95.w;
vec4 nativeValue96=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue96.w;
vec4 nativeValue97=log2((r1).wwww);r1.w=nativeValue97.w;
vec4 nativeValue98=((r1).wwww)*((C_cb0[128]).xxxx);r1.w=nativeValue98.w;
vec4 nativeValue99=exp2((r1).wwww);r1.w=nativeValue99.w;
vec4 nativeValue100=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue100.x;
vec4 nativeValue101=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue101.x;
vec4 nativeValue102=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue102.w;
vec4 nativeValue103=sourceSat(vec4(dot(((C_cb0[126]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue103.x;
vec4 nativeValue104=((r1).wwww)*((C_cb0[125]).xxyz);r1.yzw=nativeValue104.yzw;
vec4 nativeValue105=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r1).xyzx)*((r3).yzwy);r1.xyz=nativeValue108.xyz;
vec4 nativeValue109=sourceSat(((r3).xxxx)*((v0).zzzz));r0.w=nativeValue109.w;
vec4 nativeValue110=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue111.w;
vec4 nativeValue112=sqrt((r1).wwww);r1.w=nativeValue112.w;
vec4 nativeValue113=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue113.x;
vec4 nativeValue114=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue114.x;
vec4 nativeValue115=sqrt((r2).xxxx);r0.z=nativeValue115.z;
vec4 nativeValue116=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue116.z;
vec4 nativeValue117=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=fma((r0).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=sourceSat(fma((r1).wwww,(C_cb0[132]).xxxx,(C_cb0[132]).yyyy));r0.z=nativeValue120.z;
vec4 nativeValue121=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue126.xyz;
vec4 nativeValue127=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r1).xyzx,(r3).wwww,(r3).xyzx);r1.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue129.xyz;
vec4 nativeValue130=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue130.x;
vec4 nativeValue131=((r0).wwww)*((r1).xxxx);r0.w=nativeValue131.w;
vec4 nativeValue132=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue132.xyz;
vec4 nativeValue133=(r0).wwww;o0.w=nativeValue133.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
