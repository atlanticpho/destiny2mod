#version 430
uniform vec4 C_cb0[66];
uniform vec4 C_cb12[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t0_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v3).xyxx,(C_cb0[24]).xyxx,(C_cb0[24]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,(C_cb0[25]).xxxx,(C_cb0[26]).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((v5).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=((C_cb0[22]).xyzx)*((C_cb0[23]).xxxx);r1.xyz=nativeValue4.xyz;
vec4 nativeValue5=((r0).xyzx)/((r1).xyzx);r0.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=sqrt((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.x=nativeValue8.x;
vec4 nativeValue9=log2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[27]).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=exp2((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue12.x;
vec4 nativeValue13=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue13.x;
vec4 nativeValue14=(-((v4).xxyz))+((C_cb12[7]).xxyz);r0.yzw=nativeValue14.yzw;
vec4 nativeValue15=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue15.x;
vec4 nativeValue16=inversesqrt((r1).xxxx);r1.x=nativeValue16.x;
vec4 nativeValue17=((r0).yyzw)*((r1).xxxx);r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=texture(C_t3_s1,((v3).xyxx).xy).xyzw;r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r1).xyxx,(C_cb0[34]).xxxx,(C_cb0[34]).yyyy);r1.xy=nativeValue19.xy;
vec4 nativeValue20=sourceSat(((r1).zzzz)+((C_cb0[34]).zzzz));r1.z=nativeValue20.z;
vec4 nativeValue21=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r1.w=nativeValue21.w;
vec4 nativeValue22=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue22.w;
vec4 nativeValue23=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.w=nativeValue23.w;
vec4 nativeValue24=sqrt((r1).wwww);r1.w=nativeValue24.w;
vec4 nativeValue25=((r1).yyyy)*((v2).xyzx);r2.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((v1).xyzx,(r1).xxxx,(r2).xyzx);r2.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((v0).xyxz,(r1).wwww,(r2).xyxz);r1.xyw=nativeValue27.xyw;
vec4 nativeValue28=vec4(dot(((r1).xywx).xyz,((r1).xywx).xyz));r2.x=nativeValue28.x;
vec4 nativeValue29=inversesqrt((r2).xxxx);r2.x=nativeValue29.x;
vec4 nativeValue30=((r1).xyxw)*((r2).xxxx);r1.xyw=nativeValue30.xyw;
vec4 nativeValue31=vec4(dot(((r0).yzwy).xyz,((r1).xywx).xyz));r0.y=nativeValue31.y;
vec4 nativeValue32=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(fma((r0).yyyy,(C_cb0[20]).xxxx,(C_cb0[20]).yyyy));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue34.y;
vec4 nativeValue35=fma((r0).yyyy,(C_cb0[21]).xxxx,(C_cb0[21]).yyyy);r0.y=nativeValue35.y;
vec4 nativeValue36=sourceSat(((r0).xxxx)*((r0).yyyy));r0.x=nativeValue36.x;
vec4 nativeValue37=fma((C_cb0[29]).xyzx,(r0).xxxx,(C_cb0[28]).xyzx);r0.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((v3).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r2.xy=nativeValue38.xy;
vec4 nativeValue39=texture(C_t1_s2,((r2).xyxx).xy).yzwx;r0.w=nativeValue39.w;
vec4 nativeValue40=texture(C_t0_s1,((v3).xyxx).xy).xyzw;r2.x=nativeValue40.x;
vec4 nativeValue41=sourceSat(((r0).wwww)+((r2).xxxx));r0.w=nativeValue41.w;
vec4 nativeValue42=fma((v1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue42.x;
vec4 nativeValue43=((r2).xxxx)*((C_cb0[12]).xxxx);r2.y=nativeValue43.y;
vec4 nativeValue44=sourceSat(fma((r2).xxxx,(C_cb0[13]).xxxx,(C_cb0[13]).yyyy));r2.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r0).wwww,(C_cb0[11]).xxxx,(r2).yyyy));r0.w=nativeValue45.w;
vec4 nativeValue46=((r2).xxxx)*((r0).wwww);r0.w=nativeValue46.w;
vec4 nativeValue47=sourceSat(fma((r0).wwww,(C_cb0[30]).xxxx,(C_cb0[30]).yyyy));r2.y=nativeValue47.y;
vec4 nativeValue48=fma((C_cb0[32]).xxyz,(r2).yyyy,(C_cb0[31]).xxyz);r2.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).xyzx)*((r2).yzwy);r0.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).xyzx)*((C_cb0[33]).xyzx);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=sourceSat(fma((r0).wwww,(C_cb0[14]).xxxx,(C_cb0[14]).yyyy));r2.y=nativeValue51.y;
vec4 nativeValue52=fma((C_cb0[64]).yyyy,(r0).wwww,(C_cb0[64]).xxxx);r0.w=nativeValue52.w;
vec4 nativeValue53=fma((C_cb0[16]).xxyz,(r2).yyyy,(C_cb0[15]).xxyz);r2.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r2).yyzw)+((C_cb0[17]).xxyz);r2.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r2).yzwy,(r2).xxxx,(r0).xyzx);r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).xxxx)*((r2).yzwy);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=sourceMax((r3).zzzz,(r3).yyyy);r2.w=nativeValue57.w;
vec4 nativeValue58=sourceMax((r2).wwww,(r3).xxxx);r2.w=nativeValue58.w;
vec4 nativeValue59=sourceSat(((r2).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r2.w=nativeValue59.w;
vec4 nativeValue60=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue60.w;
vec4 nativeValue61=fma((r2).xyzx,(r2).wwww,(r0).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=sourceMax((r2).zzzz,(r2).yyyy);r2.w=nativeValue62.w;
vec4 nativeValue63=sourceMax((r2).wwww,(r2).xxxx);r2.w=nativeValue63.w;
vec4 nativeValue64=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue64.w;
vec4 nativeValue65=((r2).xyzx)/((r2).wwww);o0.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u));o0.w=nativeValue66.w;
vec4 nativeValue67=sourceSat((r0).wwww);r2.x=nativeValue67.x;
vec4 nativeValue68=(r0).wwww;o2.x=nativeValue68.x;
vec4 nativeValue69=sourceMin((r1).zzzz,(r2).xxxx);r0.w=nativeValue69.w;
vec4 nativeValue70=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.w=nativeValue70.w;
vec4 nativeValue71=sourceSat(fma((r1).xywx,(r0).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue72.w;
vec4 nativeValue73=sourceMax((r0).zzzz,(r0).yyyy);r0.y=nativeValue73.y;
vec4 nativeValue74=sourceMax((r0).yyyy,(r0).xxxx);r0.x=nativeValue74.x;
vec4 nativeValue75=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3c000000u,0x3c000000u,0x3c000000u,0x3c000000u)));r0.x=nativeValue75.x;
vec4 nativeValue76=log2((r0).xxxx);r0.x=nativeValue76.x;
vec4 nativeValue77=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u,0x3d9d89d9u)),uintBitsToFloat(uvec4(0x3f09d89eu,0x3f09d89eu,0x3f09d89eu,0x3f09d89eu))));r0.x=nativeValue77.x;
vec4 nativeValue78=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));o2.y=nativeValue79.y;
vec4 nativeValue80=(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)))*((C_cb0[65]).xxxx);o2.z=nativeValue80.z;
vec4 nativeValue81=(v0).wwww;o2.w=nativeValue81.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyz=(Native_TEXCOORD5).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
