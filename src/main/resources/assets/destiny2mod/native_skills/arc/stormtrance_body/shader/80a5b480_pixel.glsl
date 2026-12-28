#version 430
uniform vec4 C_cb0[50];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[8];
uniform vec4 C_cb8[8];
uniform sampler2D C_t7_s1;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t6_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=((C_cb0[5]).xyzx)*((C_cb0[6]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb0[3]).xyzx,(C_cb0[4]).xyzx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue2.w;
vec4 nativeValue3=inversesqrt((r0).wwww);r0.w=nativeValue3.w;
vec4 nativeValue4=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=((v4).xyzx)+(-((C_cb0[2]).xyzx));r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=((r1).xyzx)*((C_cb0[1]).xyzx);r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue7.x;
vec4 nativeValue8=uintBitsToFloat(uvec4(greaterThanEqual((C_cb0[7]).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue8.y;
vec4 nativeValue9=mix(uintBitsToFloat(uvec4(0xb851b717u,0xb851b717u,0xb851b717u,0xb851b717u)),uintBitsToFloat(uvec4(0x3851b717u,0x3851b717u,0x3851b717u,0x3851b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).yyyy)+((C_cb0[7]).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).xxxx)/((r0).yyyy);r0.x=nativeValue11.x;
vec4 nativeValue12=((r0).xxxx)+((C_cb0[0]).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=((v4).zzzz)+(-((C_cb0[8]).zzzz));r0.z=nativeValue13.z;
vec4 nativeValue14=sourceSat(((r0).zzzz)*((C_cb0[9]).xxxx));r0.y=nativeValue14.y;
vec4 nativeValue15=vec4(dot(((C_cb0[30]).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)+((C_cb0[30]).zzzz);r1.x=nativeValue16.x;
vec4 nativeValue17=vec4(dot(((C_cb0[31]).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue17.z;
vec4 nativeValue18=((r0).zzzz)+((C_cb0[31]).zzzz);r1.y=nativeValue18.y;
vec4 nativeValue19=fma((r1).xxxy,(C_cb0[32]).xxxy,(C_cb0[32]).zzzw);r0.zw=nativeValue19.zw;
vec4 nativeValue20=texture(C_t7_s1,((r0).zwzz).xy).xzyw;r0.z=nativeValue20.z;
vec4 nativeValue21=sourceSat(fma((r0).zzzz,(C_cb0[33]).xxxx,(C_cb0[33]).yyyy));r0.z=nativeValue21.z;
vec4 nativeValue22=fma((r0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r1.xy=nativeValue22.xy;
vec4 nativeValue23=texture(C_t4_s1,((r1).xyxx).xy).xyzw;r1.xy=nativeValue23.xy;
vec4 nativeValue24=((r1).xyxx)+(-((C_cb0[12]).xyxx));r1.xy=nativeValue24.xy;
vec4 nativeValue25=fma((r1).xyxx,(C_cb0[11]).xxxx,(v3).xyxx);r1.xy=nativeValue25.xy;
vec4 nativeValue26=fma((r1).xxxy,(C_cb0[34]).xxxy,(C_cb0[34]).zzzw);r1.zw=nativeValue26.zw;
vec4 nativeValue27=texture(C_t6_s1,((r1).zwzz).xy).xzwy;r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).wwww)*((r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=sourceSat(fma((r0).zzzz,(C_cb0[35]).xxxx,(C_cb0[35]).yyyy));r0.z=nativeValue29.z;
vec4 nativeValue30=fma((C_cb0[37]).xyzw,(r0).zzzz,(C_cb0[36]).xyzw);r2.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=vec4(dot(((C_cb0[38]).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(dot(((C_cb0[39]).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue32.x;
vec4 nativeValue33=((r0).xxxx)+((C_cb0[39]).zzzz);r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).zzzz)+((C_cb0[38]).zzzz);r0.x=nativeValue34.x;
vec4 nativeValue35=fma((r0).xyxx,(C_cb0[40]).xyxx,(C_cb0[40]).zwzz);r0.xy=nativeValue35.xy;
vec4 nativeValue36=texture(C_t7_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue36.x;
vec4 nativeValue37=sourceSat(fma((r0).xxxx,(C_cb0[41]).xxxx,(C_cb0[41]).yyyy));r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r1).xxyx,(C_cb0[42]).xxyx,(C_cb0[42]).zzwz);r0.yz=nativeValue38.yz;
vec4 nativeValue39=fma((r1).xyxx,(C_cb0[26]).xyxx,(C_cb0[26]).zwzz);r1.xy=nativeValue39.xy;
vec4 nativeValue40=texture(C_t6_s1,((r1).xyxx).xy).yzwx;r0.w=nativeValue40.w;
vec4 nativeValue41=texture(C_t6_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue41.y;
vec4 nativeValue42=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(fma((r0).xxxx,(C_cb0[43]).xxxx,(C_cb0[43]).yyyy));r0.x=nativeValue43.x;
vec4 nativeValue44=fma((C_cb0[45]).xyzw,(r0).xxxx,(C_cb0[44]).xyzw);r1.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r1).xyzw)+((r2).xyzw);r1.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=(-((v3).yyyy))+((v3).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)+((C_cb0[13]).zzzz);r0.x=nativeValue47.x;
vec4 nativeValue48=sourceSat(fma((C_cb0[13]).yyyy,abs((r0).xxxx),(C_cb0[13]).xxxx));r0.x=nativeValue48.x;
vec4 nativeValue49=((v3).yyyy)+((v3).xxxx);r0.y=nativeValue49.y;
vec4 nativeValue50=((r0).yyyy)+((C_cb0[14]).zzzz);r0.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(fma((C_cb0[14]).yyyy,abs((r0).yyyy),(C_cb0[14]).xxxx));r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)+((r0).xxxx);r0.x=nativeValue52.x;
vec4 nativeValue53=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue53.y;
vec4 nativeValue54=fma((C_cb0[25]).xxxx,(r0).yyyy,(C_cb0[24]).xxxx);r0.y=nativeValue54.y;
vec4 nativeValue55=(-((v4).xyzx))+((C_cb12[7]).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue56.z;
vec4 nativeValue57=inversesqrt((r0).zzzz);r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((r2).xyzx).xyz,((v0).xyzx).xyz));r0.z=nativeValue59.z;
vec4 nativeValue60=((r0).wwzw)*((r0).yyzy);r0.yz=nativeValue60.yz;
vec4 nativeValue61=sourceSat(fma((r0).zzzz,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r0.w=nativeValue61.w;
vec4 nativeValue62=sourceSat(fma((r0).zzzz,(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r2.x=nativeValue62.x;
vec4 nativeValue63=((r0).wwww)*((r2).xxxx);r0.w=nativeValue63.w;
vec4 nativeValue64=((r0).wwww)*((r0).wwww);r0.w=nativeValue64.w;
vec4 nativeValue65=((r0).yyyy)*((r0).wwww);r0.y=nativeValue65.y;
vec4 nativeValue66=sourceSat(fma((r0).yyyy,(C_cb0[27]).xxxx,(C_cb0[27]).yyyy));r0.y=nativeValue66.y;
vec4 nativeValue67=fma((C_cb0[29]).xyzw,(r0).yyyy,(C_cb0[28]).xyzw);r2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=sourceSat(fma((r0).zzzz,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.y=nativeValue68.y;
vec4 nativeValue69=sourceSat(fma((r0).zzzz,(C_cb0[17]).xxxx,(C_cb0[17]).yyyy));r0.z=nativeValue69.z;
vec4 nativeValue70=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue70.y;
vec4 nativeValue71=log2((r0).yyyy);r0.y=nativeValue71.y;
vec4 nativeValue72=((r0).yyyy)*((C_cb0[18]).xxxx);r0.y=nativeValue72.y;
vec4 nativeValue73=exp2((r0).yyyy);r0.y=nativeValue73.y;
vec4 nativeValue74=fma((v3).xxxy,(C_cb0[15]).xxxy,(C_cb0[15]).zzzw);r0.zw=nativeValue74.zw;
vec4 nativeValue75=texture(C_t5_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue75.z;
vec4 nativeValue76=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue76.y;
vec4 nativeValue77=sourceSat(((r0).yyyy)*((r0).xxxx));r0.x=nativeValue77.x;
vec4 nativeValue78=fma((C_cb0[20]).xyzw,(r0).xxxx,(C_cb0[19]).xyzw);r0.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((r0).xyzw,(C_cb0[21]).xyzw,(r2).xyzw);r0.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r1).xyzw)+((r0).xyzw);r0.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r0).xyzx)*((C_cb0[46]).xxxx);r0.xyz=nativeValue81.xyz;
vec4 nativeValue82=sourceSat(((r0).wwww)*((C_cb0[49]).xxxx));r0.w=nativeValue82.w;
vec4 nativeValue83=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue87.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
