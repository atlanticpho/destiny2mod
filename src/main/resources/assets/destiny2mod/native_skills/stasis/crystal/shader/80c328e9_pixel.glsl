#version 430
uniform vec4 C_cb0[122];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;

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
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue2.w;
vec4 nativeValue3=sqrt((r0).zzzz);r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbfd9afe2u,0xbfd9afe2u,0xbfd9afe2u,0xbfd9afe2u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue5.z;
vec4 nativeValue6=log2((r0).zzzz);r0.z=nativeValue6.z;
vec4 nativeValue7=((r0).zzzz)*((C_cb0[101]).xxxx);r0.z=nativeValue7.z;
vec4 nativeValue8=exp2((r0).zzzz);r0.z=nativeValue8.z;
vec4 nativeValue9=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue9.z;
vec4 nativeValue10=fma((C_cb0[97]).xyzx,(r0).zzzz,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue12.xyz;
vec4 nativeValue13=((r1).xyzx)*((v4).zzzz);r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).wwww)*((C_cb0[110]).xxxx);r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r0).xyxx,(r0).zzzz,(v0).xyxx);r0.xy=nativeValue18.xy;
vec4 nativeValue19=fma((r0).yyyx,(C_cb0[9]).yyyx,(C_cb0[9]).wwwz);r0.zw=nativeValue19.zw;
vec4 nativeValue20=roundEven((r0).zwzz);r2.xy=nativeValue20.xy;
vec4 nativeValue21=((r0).zzzw)+(-((r2).xxxy));r0.zw=nativeValue21.zw;
vec4 nativeValue22=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r2.xy=nativeValue22.xy;
vec4 nativeValue23=((r0).zzzw)*((r2).xxxy);r0.zw=nativeValue23.zw;
vec4 nativeValue24=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r2.xy=nativeValue24.xy;
vec4 nativeValue25=((r0).zzzw)*((r2).xxxy);r0.zw=nativeValue25.zw;
vec4 nativeValue26=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue26.xy;
vec4 nativeValue27=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue27.x;
vec4 nativeValue28=vec4(dot(((C_cb0[13]).xyxx).xy,((v0).xyxx).xy));r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).yyyy)+((C_cb0[13]).zzzz);r2.x=nativeValue29.x;
vec4 nativeValue30=vec4(dot(((C_cb0[12]).xyxx).xy,((v0).xyxx).xy));r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)+((C_cb0[12]).zzzz);r2.y=nativeValue31.y;
vec4 nativeValue32=texture(C_t0_s1,((r2).xyxx).xy).zxyw;r0.yz=nativeValue32.yz;
vec4 nativeValue33=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue33.yz;
vec4 nativeValue34=fma((r0).yyzy,(C_cb0[104]).xxxx,(v0).xxyx);r0.yz=nativeValue34.yz;
vec4 nativeValue35=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue35.yz;
vec4 nativeValue36=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue36.y;
vec4 nativeValue37=sqrt((r0).yyyy);r0.y=nativeValue37.y;
vec4 nativeValue38=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xc0200000u,0xc0200000u,0xc0200000u,0xc0200000u)),uintBitsToFloat(uvec4(0x3fa00000u,0x3fa00000u,0x3fa00000u,0x3fa00000u))));r0.z=nativeValue38.z;
vec4 nativeValue39=sourceSat(fma((r0).yyyy,(v3).xxxx,(v3).yyyy));r0.y=nativeValue39.y;
vec4 nativeValue40=log2((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)*((C_cb0[109]).xxxx);r0.y=nativeValue41.y;
vec4 nativeValue42=exp2((r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=log2((r0).zzzz);r0.z=nativeValue43.z;
vec4 nativeValue44=((r0).zzzz)*((C_cb0[117]).xxxx);r0.z=nativeValue44.z;
vec4 nativeValue45=exp2((r0).zzzz);r0.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(((r0).zzzz)*((r0).xxxx));r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue47.x;
vec4 nativeValue48=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue48.x;
vec4 nativeValue49=sourceSat(((r0).xxxx)*((v4).yyyy));r0.x=nativeValue49.x;
vec4 nativeValue50=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue50.y;
vec4 nativeValue51=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue52.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue53=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue53.y;
vec4 nativeValue54=sqrt((r0).yyyy);r0.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue55.z;
vec4 nativeValue56=sourceSat(fma((r0).yyyy,(C_cb0[121]).xxxx,(C_cb0[121]).yyyy));r0.y=nativeValue56.y;
vec4 nativeValue57=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue57.z;
vec4 nativeValue58=sqrt((r0).zzzz);r2.z=nativeValue58.z;
vec4 nativeValue59=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue59.xy;
vec4 nativeValue60=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue60.z;
vec4 nativeValue61=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r0).zzzz,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r1).xyzx,(r3).wwww,(r3).xyzx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r0).yyyy,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r2).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((r2).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue72.xyz;
vec4 nativeValue73=(r0).xxxx;o0.w=nativeValue73.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
