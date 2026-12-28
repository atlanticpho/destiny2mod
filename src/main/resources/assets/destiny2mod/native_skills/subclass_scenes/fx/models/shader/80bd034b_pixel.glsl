#version 430
uniform vec4 C_cb0[21];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t3_s2;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;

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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[14]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=vec4(dot(((r0).xyzx).xyz,((v0).xyzx).xyz));r0.x=nativeValue4.x;
vec4 nativeValue5=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=sourceSat(fma((r0).xxxx,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r0.y=nativeValue6.y;
vec4 nativeValue7=log2((r0).yyyy);r0.y=nativeValue7.y;
vec4 nativeValue8=((r0).yyyy)*((C_cb0[17]).xxxx);r0.y=nativeValue8.y;
vec4 nativeValue9=exp2((r0).yyyy);r0.y=nativeValue9.y;
vec4 nativeValue10=((C_cb0[18]).xxxx)*((C_cb0[18]).xxxx);r0.z=nativeValue10.z;
vec4 nativeValue11=fma((r0).zzzz,(r0).yyyy,uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((C_cb0[20]).xxxx);r0.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue14.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue15=sourceSat(fma((r0).xxxx,(C_cb0[14]).xxxx,(C_cb0[14]).yyyy));r1.x=nativeValue15.x;
vec4 nativeValue16=sourceSat(fma((r0).xxxx,(C_cb0[7]).xxxx,(C_cb0[7]).yyyy));r0.x=nativeValue16.x;
vec4 nativeValue17=fma((v3).xxxy,(C_cb0[8]).xxxy,(C_cb0[8]).zzzw);r0.zw=nativeValue17.zw;
vec4 nativeValue18=texture(C_t0_s2,((r0).zwzz).xy).zwxy;r0.zw=nativeValue18.zw;
vec4 nativeValue19=((r0).zzzw)+(-((C_cb0[10]).xxxy));r0.zw=nativeValue19.zw;
vec4 nativeValue20=fma((r0).zzzw,(C_cb0[9]).xxxx,(v3).xxxy);r0.zw=nativeValue20.zw;
vec4 nativeValue21=texture(C_t3_s2,((r0).zwzz).xy).yxzw;r1.y=nativeValue21.y;
vec4 nativeValue22=fma((r0).zzzw,(C_cb0[11]).xxxy,(C_cb0[11]).zzzw);r0.zw=nativeValue22.zw;
vec4 nativeValue23=texture(C_t1_s2,((r0).zwzz).xy).xyzw;r2.xyz=nativeValue23.xyz;
vec4 nativeValue24=sourceSat(fma((r2).xyzx,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r2.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).xxxx)*((r2).xxyz);r0.xzw=nativeValue25.xzw;
vec4 nativeValue26=texture(C_t2_s3,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=((v3).yyyy)+((C_cb0[13]).zzzz);r1.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(fma((C_cb0[13]).yyyy,abs((r1).wwww),(C_cb0[13]).xxxx));r1.w=nativeValue28.w;
vec4 nativeValue29=((r1).xyzx)*((r1).wwww);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r0).xxzw,(C_cb0[15]).xxxx,(r1).xxyz);r0.xzw=nativeValue30.xzw;
vec4 nativeValue31=((r0).xxzw)*((C_cb0[6]).xxyz);r0.xzw=nativeValue31.xzw;
vec4 nativeValue32=((r0).xxzw)*((C_cb0[19]).xxxx);r0.xzw=nativeValue32.xzw;
vec4 nativeValue33=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue33.xzw;
vec4 nativeValue34=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue34.xzw;
vec4 nativeValue35=((v4).xyzx)+(-((C_cb12[14]).xyzx));r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.x=nativeValue36.x;
vec4 nativeValue37=sqrt((r1).xxxx);r1.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(fma((r1).xxxx,(C_cb0[3]).xxxx,(C_cb0[3]).yyyy));r1.x=nativeValue38.x;
vec4 nativeValue39=((v5).xxyx)*((C_cb12[12]).zzwz);r1.yz=nativeValue39.yz;
vec4 nativeValue40=texture(C_t11_s1,((r1).yzyy).xy).xyzw;r2.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=texture(C_t13_s1,((r1).yzyy).xy).xyzw;r3.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r1).wwww,(C_cb0[5]).xyzx,(r1).xyzx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r1).xyzx,(C_cb13[1]).xxxx,-((r0).xzwx));r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((C_cb0[4]).xxxx,(r1).xxyz,(r0).xxzw);r0.xzw=nativeValue46.xzw;
vec4 nativeValue47=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue47.xyz;
vec4 nativeValue48=(r0).yyyy;o0.w=nativeValue48.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
