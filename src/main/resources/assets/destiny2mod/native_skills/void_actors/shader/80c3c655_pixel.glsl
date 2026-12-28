#version 430
uniform vec4 C_cb0[141];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t15_s4;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s1,((r0).xyxx).xy).yxzw;r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=fma((r0).xxxx,(C_cb0[101]).xxxx,(v0).yyyy);r0.x=nativeValue3.x;
vec4 nativeValue4=((r0).xxxx)+((v6).zzzz);r0.x=nativeValue4.x;
vec4 nativeValue5=sourceSat(fma((v6).yyyy,abs((r0).xxxx),(v6).xxxx));r0.x=nativeValue5.x;
vec4 nativeValue6=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue6.y;
vec4 nativeValue7=log2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*((C_cb0[104]).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=exp2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=fma(-((r0).yyyy),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=log2((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=fma((v0).xxxy,(C_cb0[12]).xxxy,(C_cb0[12]).zzzw);r0.zw=nativeValue12.zw;
vec4 nativeValue13=texture(C_t0_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue13.z;
vec4 nativeValue14=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue14.z;
vec4 nativeValue15=((r0).zzzz)*((v9).wwww);r0.z=nativeValue15.z;
vec4 nativeValue16=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc0b00000u,0xc0b00000u,0xc0b00000u,0xc0b00000u)),uintBitsToFloat(uvec4(0x40c00000u,0x40c00000u,0x40c00000u,0x40c00000u)));r0.w=nativeValue16.w;
vec4 nativeValue17=fma((r0).xxxx,(C_cb0[105]).xxxx,(r0).zzzz);r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*((v7).xyzx);r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((C_cb0[97]).xyzx,(r1).xyzx,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).wwww)*((C_cb0[21]).yyyy);r0.x=nativeValue24.x;
vec4 nativeValue25=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue25.x;
vec4 nativeValue26=exp2((r0).xxxx);r0.x=nativeValue26.x;
vec4 nativeValue27=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue27.x;
vec4 nativeValue28=((v0).xxxx)+((C_cb0[19]).zzzz);r0.y=nativeValue28.y;
vec4 nativeValue29=sourceSat(fma((C_cb0[19]).yyyy,abs((r0).yyyy),(C_cb0[19]).xxxx));r0.y=nativeValue29.y;
vec4 nativeValue30=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue31.y;
vec4 nativeValue32=sqrt((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e92491bu,0x3e92491bu,0x3e92491bu,0x3e92491bu)),uintBitsToFloat(uvec4(0xbe12491bu,0xbe12491bu,0xbe12491bu,0xbe12491bu))));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(((r0).xxxx)*((v1).wwww));r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue36.y;
vec4 nativeValue37=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue38.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue39=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[140]).xxxx);r0.y=nativeValue39.y;
vec4 nativeValue40=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue40.y;
vec4 nativeValue41=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue41.z;
vec4 nativeValue42=sqrt((r0).zzzz);r0.z=nativeValue42.z;
vec4 nativeValue43=(-((r0).yyyy))+((r0).zzzz);r0.y=nativeValue43.y;
vec4 nativeValue44=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r0.y=nativeValue44.y;
vec4 nativeValue45=sqrt((r0).yyyy);r2.x=nativeValue45.x;
vec4 nativeValue46=(-((v2).zzzz))/((r0).zzzz);r0.y=nativeValue46.y;
vec4 nativeValue47=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue47.y;
vec4 nativeValue48=textureLod(C_t15_s4,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r1).xyzx)*((r2).xyzx);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(fma((r0).zzzz,(C_cb0[136]).xxxx,(C_cb0[136]).yyyy));r0.z=nativeValue51.z;
vec4 nativeValue52=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue52.y;
vec4 nativeValue53=sqrt((r0).yyyy);r2.z=nativeValue53.z;
vec4 nativeValue54=((v11).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue54.xy;
vec4 nativeValue55=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue55.y;
vec4 nativeValue56=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r0).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r1).xyzx,(r3).wwww,(r3).xyzx);r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=texture(C_t11_s3,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=texture(C_t13_s3,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r2).xxxy)*((C_cb12[12]).xxxy);r0.yw=nativeValue62.yw;
vec4 nativeValue63=intBitsToFloat(sourceFtoi((r0).ywyy));r5.xy=nativeValue63.xy;
vec4 nativeValue64=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r2).wwww,(C_cb0[139]).xxxx,-((r2).wwww));r0.y=nativeValue66.y;
vec4 nativeValue67=fma((r3).wwww,(r0).yyyy,(r3).wwww);r0.y=nativeValue67.y;
vec4 nativeValue68=((C_cb0[138]).xxxx)*((C_cb13[1]).xxxx);r0.z=nativeValue68.z;
vec4 nativeValue69=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue69.y;
vec4 nativeValue70=fma(-((r0).zzzz),(r2).wwww,(r0).zzzz);r0.z=nativeValue70.z;
vec4 nativeValue71=((r0).zzzz)*((r3).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((C_cb0[137]).xxyz,(r0).yyyy,(r2).xxyz);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).yyzw)+((r1).xxyz);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.zw=nativeValue74.zw;
vec4 nativeValue75=sourceLoad_t10(floatBitsToUint((r5).xyzw)).xyzw;r1.x=nativeValue75.x;
vec4 nativeValue76=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue76.x;
vec4 nativeValue77=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue77.x;
vec4 nativeValue78=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue78.x;
vec4 nativeValue79=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f2aaaabu,0x3f2aaaabu,0x3f2aaaabu,0x3f2aaaabu))));r1.x=nativeValue79.x;
vec4 nativeValue80=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue80.x;
vec4 nativeValue81=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue81.x;
vec4 nativeValue82=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue82.x;
vec4 nativeValue83=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue83.xyz;
vec4 nativeValue84=(r0).xxxx;o0.w=nativeValue84.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD9;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD10).w;v2.xyz=(Native_TEXCOORD2).xyz;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v11.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
