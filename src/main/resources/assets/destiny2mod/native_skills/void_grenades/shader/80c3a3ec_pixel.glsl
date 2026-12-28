#version 430
uniform vec4 C_cb0[28];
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
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[0]).xyxx,(C_cb0[0]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(-((C_cb0[2]).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((r0).xyxx,(C_cb0[1]).xxxx,(v3).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[3]).xyxx,(C_cb0[3]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t5_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue6.x;
vec4 nativeValue7=log2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*((C_cb0[4]).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=exp2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=fma((v3).xxyx,(C_cb0[5]).xxyx,(C_cb0[5]).zzwz);r0.yz=nativeValue10.yz;
vec4 nativeValue11=texture(C_t4_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue11.yz;
vec4 nativeValue12=((r0).yyzy)+(-((C_cb0[6]).xxyx));r0.yz=nativeValue12.yz;
vec4 nativeValue13=fma((r0).yyzy,(C_cb0[1]).xxxx,(v3).xxyx);r0.yz=nativeValue13.yz;
vec4 nativeValue14=fma((r0).yyzy,(C_cb0[7]).xxyx,(C_cb0[7]).zzwz);r0.yz=nativeValue14.yz;
vec4 nativeValue15=texture(C_t5_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue15.y;
vec4 nativeValue16=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue16.y;
vec4 nativeValue17=log2((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*((C_cb0[8]).xxxx);r0.y=nativeValue18.y;
vec4 nativeValue19=exp2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma(abs((r0).xxxx),(C_cb0[9]).xxxx,(C_cb0[9]).yyyy));r0.x=nativeValue21.x;
vec4 nativeValue22=fma((C_cb0[15]).yyyy,(r0).xxxx,(C_cb0[15]).xxxx);r0.y=nativeValue22.y;
vec4 nativeValue23=fma((C_cb0[17]).yyyy,(r0).xxxx,(C_cb0[17]).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=(-((v4).xyzx))+((C_cb12[7]).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.z=nativeValue25.z;
vec4 nativeValue26=inversesqrt((r0).zzzz);r0.w=nativeValue26.w;
vec4 nativeValue27=sqrt((r0).zzzz);r0.z=nativeValue27.z;
vec4 nativeValue28=sourceSat(fma((r0).zzzz,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r0.z=nativeValue28.z;
vec4 nativeValue29=fma((C_cb0[24]).xyzw,(r0).zzzz,(C_cb0[23]).xyzw);r2.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r0.z=nativeValue31.z;
vec4 nativeValue32=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue32.z;
vec4 nativeValue33=sourceSat(fma((r0).zzzz,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.w=nativeValue33.w;
vec4 nativeValue34=sourceSat(fma((r0).zzzz,(C_cb0[19]).xxxx,(C_cb0[19]).yyyy));r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).zzzw)*((r0).zzzw);r0.zw=nativeValue35.zw;
vec4 nativeValue36=fma(-((r0).wwww),(r0).xxxx,(r0).yyyy);r0.x=nativeValue36.x;
vec4 nativeValue37=sourceSat(fma(abs((r0).xxxx),(C_cb0[18]).xxxx,(C_cb0[18]).yyyy));r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=fma((C_cb0[21]).xyzw,(r0).xxxx,(C_cb0[20]).xyzw);r0.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((v3).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r1.xy=nativeValue40.xy;
vec4 nativeValue41=texture(C_t6_s1,((r1).xyxx).xy).xyzw;r1.x=nativeValue41.x;
vec4 nativeValue42=fma((v3).xxyx,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r1.yz=nativeValue42.yz;
vec4 nativeValue43=texture(C_t6_s1,((r1).yzyy).xy).yxzw;r1.y=nativeValue43.y;
vec4 nativeValue44=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r1).xxxx,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r1.x=nativeValue45.x;
vec4 nativeValue46=fma((C_cb0[14]).xyzw,(r1).xxxx,(C_cb0[13]).xyzw);r1.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r0).xyzw)+((r1).xyzw);r0.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r2).xyzw)*((r0).xyzw);r0.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r0).xyzx)*((C_cb0[25]).xxxx);r0.xyz=nativeValue49.xyz;
vec4 nativeValue50=sourceSat(((r0).wwww)*((C_cb0[27]).xxxx));r0.w=nativeValue50.w;
vec4 nativeValue51=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue54.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
