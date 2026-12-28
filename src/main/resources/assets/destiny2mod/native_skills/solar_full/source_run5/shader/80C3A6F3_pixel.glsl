#version 430
uniform vec4 C_cb0[43];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[8];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t5_s1;
uniform sampler2D C_t6_s1;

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
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[1]).xyxx,(C_cb0[1]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(-((C_cb0[3]).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[2]).xxxx,(v3).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[4]).xyxx,(C_cb0[4]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t5_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=fma((C_cb0[5]).yyyy,(r0).xxxx,(C_cb0[5]).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((v3).xxyx,(C_cb0[6]).xxyx,(C_cb0[6]).zzwz);r0.yz=nativeValue7.yz;
vec4 nativeValue8=texture(C_t4_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue8.yz;
vec4 nativeValue9=((r0).yyzy)+(-((C_cb0[7]).xxyx));r0.yz=nativeValue9.yz;
vec4 nativeValue10=fma((r0).yyzy,(C_cb0[2]).xxxx,(v3).xxyx);r0.yz=nativeValue10.yz;
vec4 nativeValue11=fma((r0).yyzy,(C_cb0[8]).xxyx,(C_cb0[8]).zzwz);r0.yz=nativeValue11.yz;
vec4 nativeValue12=texture(C_t5_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue12.y;
vec4 nativeValue13=fma((C_cb0[9]).yyyy,(r0).yyyy,(C_cb0[9]).xxxx);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=(-((v4).xxyz))+((C_cb12[7]).xxyz);r0.yzw=nativeValue15.yzw;
vec4 nativeValue16=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue16.x;
vec4 nativeValue17=sqrt((r1).xxxx);r1.y=nativeValue17.y;
vec4 nativeValue18=inversesqrt((r1).xxxx);r1.x=nativeValue18.x;
vec4 nativeValue19=((r0).yyzw)*((r1).xxxx);r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=vec4(dot(((r0).yzwy).xyz,((v0).xyzx).xyz));r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=sourceSat(fma((r1).yyyy,(C_cb0[0]).xxxx,(C_cb0[0]).yyyy));r0.z=nativeValue22.z;
vec4 nativeValue23=sourceSat(fma((r1).yyyy,(C_cb0[39]).xxxx,(C_cb0[39]).yyyy));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).xxxx)*((r0).zzzz);r0.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(fma((r0).zzzz,(C_cb0[10]).xxxx,(r0).xxxx));r0.x=nativeValue25.x;
vec4 nativeValue26=fma((C_cb0[19]).yyyy,(r0).xxxx,(C_cb0[19]).xxxx);r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(fma((r0).yyyy,(C_cb0[18]).xxxx,(C_cb0[18]).yyyy));r1.x=nativeValue27.x;
vec4 nativeValue28=fma(-((r1).xxxx),(r1).xxxx,(r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue29.x;
vec4 nativeValue30=fma((C_cb0[20]).xxxx,(r0).zzzz,(r1).xxxx);r0.z=nativeValue30.z;
vec4 nativeValue31=sourceSat(fma((r0).yyyy,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r1.x=nativeValue31.x;
vec4 nativeValue32=log2((r1).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).xxxx)*((C_cb0[16]).xxxx);r1.x=nativeValue33.x;
vec4 nativeValue34=exp2((r1).xxxx);r1.x=nativeValue34.x;
vec4 nativeValue35=fma((C_cb0[17]).yyyy,(r1).xxxx,(C_cb0[17]).xxxx);r1.x=nativeValue35.x;
vec4 nativeValue36=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue36.z;
vec4 nativeValue37=sourceSat(fma((r0).zzzz,(C_cb0[21]).xxxx,(C_cb0[21]).yyyy));r0.z=nativeValue37.z;
vec4 nativeValue38=fma((C_cb0[22]).yyyy,(r0).xxxx,(C_cb0[22]).xxxx);r1.x=nativeValue38.x;
vec4 nativeValue39=sourceSat(((r0).zzzz)*((r1).xxxx));r0.z=nativeValue39.z;
vec4 nativeValue40=fma((C_cb0[24]).xyzw,(r0).zzzz,(C_cb0[23]).xyzw);r1.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((v3).xyxx,(C_cb0[28]).xyxx,(C_cb0[28]).zwzz);r2.xy=nativeValue41.xy;
vec4 nativeValue42=texture(C_t5_s1,((r2).xyxx).xy).yzxw;r0.z=nativeValue42.z;
vec4 nativeValue43=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(fma((r0).xxxx,(C_cb0[29]).xxxx,(C_cb0[29]).yyyy));r0.x=nativeValue44.x;
vec4 nativeValue45=fma((C_cb0[31]).xyzw,(r0).xxxx,(C_cb0[30]).xyzw);r2.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=sourceSat(fma((r0).yyyy,(C_cb0[25]).xxxx,(C_cb0[25]).yyyy));r0.x=nativeValue46.x;
vec4 nativeValue47=sourceSat(fma((r0).yyyy,(C_cb0[11]).xxxx,(C_cb0[11]).yyyy));r0.y=nativeValue47.y;
vec4 nativeValue48=log2((r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)*((C_cb0[12]).xxxx);r0.y=nativeValue49.y;
vec4 nativeValue50=exp2((r0).yyyy);r0.y=nativeValue50.y;
vec4 nativeValue51=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue51.y;
vec4 nativeValue52=fma((C_cb0[14]).xyzw,(r0).yyyy,(C_cb0[13]).xyzw);r3.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=fma((C_cb0[27]).xyzw,(r0).xxxx,(C_cb0[26]).xyzw);r4.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r2).xyzw)*((r4).xyzw);r2.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r3).xyzw,(r1).xyzw,(r2).xyzw);r1.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=texture(C_t6_s1,((v3).xyxx).xy).xyzw;r0.x=nativeValue57.x;
vec4 nativeValue58=((r0).xxxx)+(-((C_cb0[33]).xxxx));r0.x=nativeValue58.x;
vec4 nativeValue59=fma((r0).xxxx,(C_cb0[32]).xxxx,(v3).xxxx);r0.x=nativeValue59.x;
vec4 nativeValue60=((r0).xxxx)+((C_cb0[34]).zzzz);r0.x=nativeValue60.x;
vec4 nativeValue61=sourceSat(fma((C_cb0[34]).yyyy,abs((r0).xxxx),(C_cb0[34]).xxxx));r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)*((C_cb0[35]).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)*((C_cb0[36]).xyzw);r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r1).xyzw)*((r2).xyzw);r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r2).xyzw,(C_cb0[37]).xxxx,(r1).xyzw);r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r1).xyzw,(C_cb0[38]).xxxx,(r1).xyzw);r1.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(-((r2).xyzw))+((r1).xyzw);r1.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r0).wwww,(r1).xyzw,(r2).xyzw);r0.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r0).xyzx)*((C_cb0[40]).xxxx);r0.xyz=nativeValue69.xyz;
vec4 nativeValue70=sourceSat(((r0).wwww)*((C_cb0[42]).xxxx));r0.w=nativeValue70.w;
vec4 nativeValue71=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue72.xyz;
vec4 nativeValue73=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue74.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
