#version 430
uniform vec4 C_cb0[68];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[14];
uniform vec4 C_cb1[6];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t5_s1;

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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v5).yzxy)*((C_cb1[5]).wwww);r0.xyzw=nativeValue0.xyzw;
vec4 nativeValue1=fma((r0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r1.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r1).xxxy,(C_cb0[17]).xxxy,(C_cb0[17]).zzzw);r1.zw=nativeValue2.zw;
vec4 nativeValue3=texture(C_t4_s1,((r1).zwzz).xy).zwxy;r1.zw=nativeValue3.zw;
vec4 nativeValue4=((r1).zzzw)+(-((C_cb0[18]).xxxy));r1.zw=nativeValue4.zw;
vec4 nativeValue5=fma((r0).xyxx,(C_cb0[16]).xyxx,(C_cb0[16]).zwzz);r2.xy=nativeValue5.xy;
vec4 nativeValue6=fma((r1).zzzw,(C_cb0[13]).xxxx,(r2).xxxy);r1.zw=nativeValue6.zw;
vec4 nativeValue7=fma((r1).zzzw,(C_cb0[19]).xxxy,(C_cb0[19]).zzzw);r1.zw=nativeValue7.zw;
vec4 nativeValue8=texture(C_t5_s1,((r1).zwzz).xy).yzxw;r1.z=nativeValue8.z;
vec4 nativeValue9=fma((r1).xyxx,(C_cb0[12]).xyxx,(C_cb0[12]).zwzz);r2.xy=nativeValue9.xy;
vec4 nativeValue10=texture(C_t4_s1,((r2).xyxx).xy).xyzw;r2.xy=nativeValue10.xy;
vec4 nativeValue11=((r2).xyxx)+(-((C_cb0[14]).xyxx));r2.xy=nativeValue11.xy;
vec4 nativeValue12=fma((r2).xyxx,(C_cb0[13]).xxxx,(r1).xyxx);r1.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r1).xyxx,(C_cb0[15]).xyxx,(C_cb0[15]).zwzz);r1.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t5_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue14.x;
vec4 nativeValue15=((r1).zzzz)*((r1).xxxx);r1.x=nativeValue15.x;
vec4 nativeValue16=(-((v4).xxyz))+((C_cb12[7]).xxyz);r1.yzw=nativeValue16.yzw;
vec4 nativeValue17=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r2.x=nativeValue17.x;
vec4 nativeValue18=inversesqrt((r2).xxxx);r2.x=nativeValue18.x;
vec4 nativeValue19=((r1).yyzw)*((r2).xxxx);r1.yzw=nativeValue19.yzw;
vec4 nativeValue20=vec4(dot(((r1).yzwy).xyz,((v0).xyzx).xyz));r1.y=nativeValue20.y;
vec4 nativeValue21=((r1).yyyy)*((r1).yyyy);r1.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r1).yyyy,(C_cb0[20]).xxxx,(C_cb0[20]).yyyy));r1.z=nativeValue22.z;
vec4 nativeValue23=log2((r1).zzzz);r1.z=nativeValue23.z;
vec4 nativeValue24=((r1).zzzz)*((C_cb0[21]).xxxx);r1.z=nativeValue24.z;
vec4 nativeValue25=exp2((r1).zzzz);r1.z=nativeValue25.z;
vec4 nativeValue26=sourceSat(((r1).zzzz)*((r1).xxxx));r1.w=nativeValue26.w;
vec4 nativeValue27=sourceSat(fma((r1).yyyy,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r2.x=nativeValue27.x;
vec4 nativeValue28=((r1).xxxx)*((r2).xxxx);r1.x=nativeValue28.x;
vec4 nativeValue29=sourceSat(fma((C_cb0[23]).yyyy,(r1).xxxx,(C_cb0[23]).xxxx));r1.x=nativeValue29.x;
vec4 nativeValue30=sourceSat(fma((r1).wwww,(C_cb0[24]).xxxx,(r1).xxxx));r1.x=nativeValue30.x;
vec4 nativeValue31=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue31.x;
vec4 nativeValue32=sourceSat(fma((r1).xxxx,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r1.x=nativeValue32.x;
vec4 nativeValue33=fma((r0).xyxx,(C_cb0[26]).xyxx,(C_cb0[26]).zwzz);r0.xy=nativeValue33.xy;
vec4 nativeValue34=fma((r0).zzzw,(C_cb0[43]).xxxy,(C_cb0[43]).zzzw);r0.zw=nativeValue34.zw;
vec4 nativeValue35=texture(C_t4_s1,((r0).xyxx).xy).zxyw;r2.yz=nativeValue35.yz;
vec4 nativeValue36=((r2).yzyy)+(-((C_cb0[32]).xyxx));r3.xy=nativeValue36.xy;
vec4 nativeValue37=((r2).yyzy)+(-((C_cb0[28]).xxyx));r2.yz=nativeValue37.yz;
vec4 nativeValue38=fma((r2).yyzy,(C_cb0[13]).xxxx,(r0).xxyx);r2.yz=nativeValue38.yz;
vec4 nativeValue39=fma((r2).yyzy,(C_cb0[29]).xxyx,(C_cb0[29]).zzwz);r2.yz=nativeValue39.yz;
vec4 nativeValue40=texture(C_t5_s1,((r2).yzyy).xy).yzwx;r1.w=nativeValue40.w;
vec4 nativeValue41=fma((r3).xxyx,(C_cb0[31]).xxxx,(r0).xxyx);r2.yz=nativeValue41.yz;
vec4 nativeValue42=vec4(dot(((C_cb0[33]).xyxx).xy,((r2).yzyy).xy));r2.w=nativeValue42.w;
vec4 nativeValue43=vec4(dot(((C_cb0[34]).xyxx).xy,((r2).yzyy).xy));r2.y=nativeValue43.y;
vec4 nativeValue44=((r2).yyyy)+((C_cb0[34]).zzzz);r3.y=nativeValue44.y;
vec4 nativeValue45=((r2).wwww)+((C_cb0[33]).zzzz);r3.x=nativeValue45.x;
vec4 nativeValue46=texture(C_t5_s1,((r3).xyxx).xy).yxzw;r2.y=nativeValue46.y;
vec4 nativeValue47=((r1).wwww)*((r2).yyyy);r1.w=nativeValue47.w;
vec4 nativeValue48=sourceSat(((r1).zzzz)*((r1).wwww));r2.y=nativeValue48.y;
vec4 nativeValue49=((r2).xxxx)*((r1).wwww);r1.w=nativeValue49.w;
vec4 nativeValue50=sourceSat(fma((C_cb0[35]).yyyy,(r1).wwww,(C_cb0[35]).xxxx));r1.w=nativeValue50.w;
vec4 nativeValue51=sourceSat(fma((r2).yyyy,(C_cb0[36]).xxxx,(r1).wwww));r1.w=nativeValue51.w;
vec4 nativeValue52=fma((r1).wwww,(r1).wwww,-((r1).xxxx));r1.w=nativeValue52.w;
vec4 nativeValue53=((v4).zzzz)+(-((C_cb0[4]).zzzz));r2.y=nativeValue53.y;
vec4 nativeValue54=sourceSat(((r2).yyyy)*((C_cb0[5]).xxxx));r2.y=nativeValue54.y;
vec4 nativeValue55=fma((C_cb0[6]).yyyy,(r2).yyyy,(C_cb0[6]).xxxx);r2.y=nativeValue55.y;
vec4 nativeValue56=((r2).yyyy)+((C_cb0[37]).zzzz);r2.z=nativeValue56.z;
vec4 nativeValue57=sourceSat(fma((C_cb0[37]).yyyy,abs((r2).zzzz),(C_cb0[37]).xxxx));r2.z=nativeValue57.z;
vec4 nativeValue58=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue58.z;
vec4 nativeValue59=fma((r2).zzzz,(r1).wwww,(r1).xxxx);r1.x=nativeValue59.x;
vec4 nativeValue60=((r1).xxxx)*((C_cb0[38]).xxxx);r1.x=nativeValue60.x;
vec4 nativeValue61=sourceSat(fma((r1).yyyy,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy));r1.w=nativeValue61.w;
vec4 nativeValue62=sourceSat(fma((r1).yyyy,(C_cb0[40]).xxxx,(C_cb0[40]).yyyy));r1.y=nativeValue62.y;
vec4 nativeValue63=log2((r1).wwww);r1.w=nativeValue63.w;
vec4 nativeValue64=((r1).wwww)*((C_cb0[10]).xxxx);r1.w=nativeValue64.w;
vec4 nativeValue65=exp2((r1).wwww);r1.w=nativeValue65.w;
vec4 nativeValue66=((r2).yyyy)+((C_cb0[8]).zzzz);r2.z=nativeValue66.z;
vec4 nativeValue67=fma((r2).yyyy,(C_cb0[7]).xxxx,(C_cb0[7]).yyyy);r2.y=nativeValue67.y;
vec4 nativeValue68=sourceSat(fma((C_cb0[8]).yyyy,abs((r2).zzzz),(C_cb0[8]).xxxx));r2.z=nativeValue68.z;
vec4 nativeValue69=((r2).zzzz)*((r2).zzzz);r2.z=nativeValue69.z;
vec4 nativeValue70=((r1).wwww)*((r2).zzzz);r1.w=nativeValue70.w;
vec4 nativeValue71=sourceSat(fma((r1).wwww,(C_cb0[39]).xxxx,(r1).xxxx));r1.x=nativeValue71.x;
vec4 nativeValue72=fma((r0).zzzw,(C_cb0[47]).xxxy,(C_cb0[47]).zzzw);r2.zw=nativeValue72.zw;
vec4 nativeValue73=texture(C_t4_s1,((r2).zwzz).xy).zwxy;r2.zw=nativeValue73.zw;
vec4 nativeValue74=((r2).zzzw)+(-((C_cb0[48]).xxxy));r2.zw=nativeValue74.zw;
vec4 nativeValue75=fma((r2).zzzw,(C_cb0[44]).xxxx,(r0).zzzw);r2.zw=nativeValue75.zw;
vec4 nativeValue76=fma((r2).zzzw,(C_cb0[49]).xxxy,(C_cb0[49]).zzzw);r2.zw=nativeValue76.zw;
vec4 nativeValue77=texture(C_t5_s1,((r2).zwzz).xy).yzwx;r1.w=nativeValue77.w;
vec4 nativeValue78=texture(C_t4_s1,((r0).zwzz).xy).zwxy;r2.zw=nativeValue78.zw;
vec4 nativeValue79=((r2).zwzz)+(-((C_cb0[45]).xyxx));r3.xy=nativeValue79.xy;
vec4 nativeValue80=fma((r3).xyxx,(C_cb0[44]).xxxx,(r0).zwzz);r3.xy=nativeValue80.xy;
vec4 nativeValue81=fma((r3).xyxx,(C_cb0[46]).xyxx,(C_cb0[46]).zwzz);r3.xy=nativeValue81.xy;
vec4 nativeValue82=texture(C_t5_s1,((r3).xyxx).xy).xyzw;r3.x=nativeValue82.x;
vec4 nativeValue83=((r1).wwww)*((r3).xxxx);r1.w=nativeValue83.w;
vec4 nativeValue84=sourceSat(fma((r1).wwww,(C_cb0[50]).xxxx,(C_cb0[50]).yyyy));r1.w=nativeValue84.w;
vec4 nativeValue85=((r1).zzzz)*((r1).wwww);r3.x=nativeValue85.x;
vec4 nativeValue86=((r2).xxxx)*((r1).wwww);r1.w=nativeValue86.w;
vec4 nativeValue87=sourceSat(fma((C_cb0[51]).yyyy,(r1).wwww,(C_cb0[51]).xxxx));r1.w=nativeValue87.w;
vec4 nativeValue88=sourceMin((r3).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue88.x;
vec4 nativeValue89=sourceSat(fma((r3).xxxx,(C_cb0[52]).xxxx,(r1).wwww));r1.w=nativeValue89.w;
vec4 nativeValue90=((r1).wwww)*((r1).wwww);r1.w=nativeValue90.w;
vec4 nativeValue91=log2((r1).wwww);r1.w=nativeValue91.w;
vec4 nativeValue92=((r1).wwww)*((C_cb0[53]).xxxx);r1.w=nativeValue92.w;
vec4 nativeValue93=exp2((r1).wwww);r1.w=nativeValue93.w;
vec4 nativeValue94=((r2).zwzz)+(-((C_cb0[54]).xyxx));r3.xy=nativeValue94.xy;
vec4 nativeValue95=((r2).zzzw)+(-((C_cb0[55]).xxxy));r2.zw=nativeValue95.zw;
vec4 nativeValue96=fma((r2).zwzz,(C_cb0[31]).xxxx,(r0).xyxx);r0.xy=nativeValue96.xy;
vec4 nativeValue97=fma((r3).xxxy,(C_cb0[13]).xxxx,(r0).zzzw);r0.zw=nativeValue97.zw;
vec4 nativeValue98=fma((r0).zzzw,(C_cb0[29]).xxxy,(C_cb0[29]).zzzw);r0.zw=nativeValue98.zw;
vec4 nativeValue99=texture(C_t5_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue99.z;
vec4 nativeValue100=vec4(dot(((C_cb0[56]).xyxx).xy,((r0).xyxx).xy));r0.w=nativeValue100.w;
vec4 nativeValue101=vec4(dot(((C_cb0[57]).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue101.x;
vec4 nativeValue102=((r0).xxxx)+((C_cb0[57]).zzzz);r0.y=nativeValue102.y;
vec4 nativeValue103=((r0).wwww)+((C_cb0[56]).zzzz);r0.x=nativeValue103.x;
vec4 nativeValue104=texture(C_t5_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue104.x;
vec4 nativeValue105=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue105.x;
vec4 nativeValue106=((r2).xxxx)*((r0).xxxx);r0.y=nativeValue106.y;
vec4 nativeValue107=sourceSat(((r1).zzzz)*((r0).xxxx));r0.x=nativeValue107.x;
vec4 nativeValue108=sourceSat(fma((C_cb0[58]).yyyy,(r0).yyyy,(C_cb0[58]).xxxx));r0.y=nativeValue108.y;
vec4 nativeValue109=sourceSat(fma((r0).xxxx,(C_cb0[59]).xxxx,(r0).yyyy));r0.x=nativeValue109.x;
vec4 nativeValue110=fma((r0).xxxx,(r0).xxxx,(r1).wwww);r0.x=nativeValue110.x;
vec4 nativeValue111=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue111.x;
vec4 nativeValue112=sourceSat(((r0).xxxx)*((C_cb0[60]).xxxx));r0.x=nativeValue112.x;
vec4 nativeValue113=((v6).yyyy)*((C_cb12[12]).wwww);r0.y=nativeValue113.y;
vec4 nativeValue114=fma((r0).yyyy,(C_cb0[41]).yyyy,(C_cb0[41]).wwww);r0.y=nativeValue114.y;
vec4 nativeValue115=((r0).yyyy)+((C_cb0[42]).zzzz);r0.y=nativeValue115.y;
vec4 nativeValue116=sourceSat(fma((C_cb0[42]).yyyy,abs((r0).yyyy),(C_cb0[42]).xxxx));r0.y=nativeValue116.y;
vec4 nativeValue117=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue117.y;
vec4 nativeValue118=((r0).yyyy)*((r1).yyyy);r0.y=nativeValue118.y;
vec4 nativeValue119=fma((r0).yyyy,(C_cb0[61]).xxxx,(r0).xxxx);r0.x=nativeValue119.x;
vec4 nativeValue120=fma(-((r2).yyyy),(r1).xxxx,(r0).xxxx);r0.x=nativeValue120.x;
vec4 nativeValue121=((r1).xxxx)*((r2).yyyy);r0.y=nativeValue121.y;
vec4 nativeValue122=sourceSat(((C_cb0[62]).xxxx)*((C_cb12[13]).yyyy));r0.z=nativeValue122.z;
vec4 nativeValue123=fma((r0).zzzz,(r0).xxxx,(r0).yyyy);r0.x=nativeValue123.x;
vec4 nativeValue124=sourceSat((r0).xxxx);r0.y=nativeValue124.y;
vec4 nativeValue125=sourceSat(((r0).xxxx)*((C_cb0[67]).xxxx));r0.x=nativeValue125.x;
vec4 nativeValue126=fma((C_cb0[64]).xxyz,(r0).yyyy,(C_cb0[63]).xxyz);r0.yzw=nativeValue126.yzw;
vec4 nativeValue127=((r0).yyzw)*((C_cb0[65]).xxxx);r0.yzw=nativeValue127.yzw;
vec4 nativeValue128=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue129.yzw;
vec4 nativeValue130=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue130.xyz;
vec4 nativeValue131=(r0).xxxx;o0.w=nativeValue131.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
