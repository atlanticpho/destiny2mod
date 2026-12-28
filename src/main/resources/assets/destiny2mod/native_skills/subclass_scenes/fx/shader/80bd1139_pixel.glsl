#version 430
uniform vec4 C_cb0[123];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue1.xy;
vec4 nativeValue2=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue2.z;
vec4 nativeValue3=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue3.w;
vec4 nativeValue4=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).zzzz)/((r0).wwww);r0.y=nativeValue6.y;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).wwww))*0xffffffffu);r0.z=nativeValue7.z;
vec4 nativeValue8=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0x3ec00000u,0x3ec00000u,0x3ec00000u,0x3ec00000u)));r0.y=nativeValue8.y;
vec4 nativeValue9=fract((r0).yyyy);r0.y=nativeValue9.y;
vec4 nativeValue10=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),uintBitsToFloat(uvec4(0x3f060a85u,0x3f060a85u,0x3f060a85u,0x3f060a85u)));r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3ef47655u,0x3ef47655u,0x3ef47655u,0x3ef47655u)));r0.y=nativeValue12.y;
vec4 nativeValue13=mix(uintBitsToFloat(uvec4(0x3fe0000cu,0x3fe0000cu,0x3fe0000cu,0x3fe0000cu)),(r0).yyyy,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat(uvec4(greaterThanEqual((r0).yyyy,-((r0).yyyy)))*0xffffffffu);r0.z=nativeValue14.z;
vec4 nativeValue15=fract((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=mix(-((r0).yyyy),(r0).yyyy,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.y=nativeValue16.y;
vec4 nativeValue17=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40060a89u,0x40060a89u,0x40060a89u,0x40060a89u)),uintBitsToFloat(uvec4(0xbf860a8du,0xbf860a8du,0xbf860a8du,0xbf860a8du)));r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue18.z;
vec4 nativeValue19=(abs((r0).yyyy))/((r0).zzzz);r0.y=nativeValue19.y;
vec4 nativeValue20=fma((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x3e22f983u,0x3e22f983u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x00000000u,0x00000000u)));r0.yz=nativeValue20.yz;
vec4 nativeValue21=roundEven((r0).yzyy);r1.xy=nativeValue21.xy;
vec4 nativeValue22=((r0).yyzy)+(-((r1).xxyx));r0.yz=nativeValue22.yz;
vec4 nativeValue23=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue23.xy;
vec4 nativeValue24=((r0).yyzy)*((r1).xxyx);r0.yz=nativeValue24.yz;
vec4 nativeValue25=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue25.xy;
vec4 nativeValue26=((r0).yyzy)*((r1).xxyx);r0.yz=nativeValue26.yz;
vec4 nativeValue27=((r0).xxxx)*((r0).yzyy);r0.xy=nativeValue27.xy;
vec4 nativeValue28=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue28.x;
vec4 nativeValue29=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue29.y;
vec4 nativeValue30=inversesqrt((r0).yyyy);r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).yyyy)*((v2).xxyz);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=vec4(dot(((r0).yzwy).xyz,((v1).xyzx).xyz));r0.y=nativeValue32.y;
vec4 nativeValue33=fma(-((r0).yyyy),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue33.y;
vec4 nativeValue34=((v0).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.z=nativeValue34.z;
vec4 nativeValue35=fma(abs((r0).zzzz),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue35.z;
vec4 nativeValue36=sourceMax((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yz=nativeValue36.yz;
vec4 nativeValue37=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue38.y;
vec4 nativeValue39=((r0).xxxx)*((r0).yyyy);r0.z=nativeValue39.z;
vec4 nativeValue40=fma((r0).yyyy,(r0).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).zzzz)*((v1).wwww);r0.y=nativeValue41.y;
vec4 nativeValue42=((v3).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.w=nativeValue42.w;
vec4 nativeValue43=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r0.w=nativeValue43.w;
vec4 nativeValue44=((r0).wwww)*((r0).wwww);r0.w=nativeValue44.w;
vec4 nativeValue45=sourceSat(((r0).wwww)*((r0).yyyy));r0.y=nativeValue45.y;
vec4 nativeValue46=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue46.w;
vec4 nativeValue47=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue47.y;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue48.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue49=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.x=nativeValue50.x;
vec4 nativeValue51=sourceSat(((r0).xxzx)+((r0).xxzx));r0.xz=nativeValue51.xz;
vec4 nativeValue52=vec4(dot(((C_cb0[104]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.y=nativeValue52.y;
vec4 nativeValue53=(-((r1).yyyy))+((C_cb0[104]).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb0[105]).xxxx,(r2).xxyz,(r1).yyyy);r1.yzw=nativeValue54.yzw;
vec4 nativeValue55=vec4(dot(((C_cb0[106]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r2.x=nativeValue55.x;
vec4 nativeValue56=(-((r2).xxxx))+((C_cb0[106]).xxyz);r2.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((C_cb0[107]).xxxx,(r2).yzwy,(r2).xxxx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=(-((r1).yzwy))+((r2).xyzx);r3.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r0).zzzz,(r3).xyzx,(r1).yzwy);r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r1).yyzw)+(-((r2).xxyz));r1.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r0).xxxx,(r1).yyzw,(r2).xxyz);r1.yzw=nativeValue61.yzw;
vec4 nativeValue62=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint((r3).xyzx)));r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=mix((r2).xxyz,(r1).yyzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.xzw=nativeValue63.xzw;
vec4 nativeValue64=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue64.xzw;
vec4 nativeValue65=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue65.xzw;
vec4 nativeValue66=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue66.xzw;
vec4 nativeValue67=((r0).xxzw)*((C_cb0[13]).xxxx);r0.xzw=nativeValue67.xzw;
vec4 nativeValue68=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue68.xzw;
vec4 nativeValue69=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue69.xzw;
vec4 nativeValue70=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue70.xzw;
vec4 nativeValue71=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue71.x;
vec4 nativeValue72=sqrt((r1).xxxx);r1.x=nativeValue72.x;
vec4 nativeValue73=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue73.y;
vec4 nativeValue74=sourceSat(fma((r1).xxxx,(C_cb0[122]).xxxx,(C_cb0[122]).yyyy));r1.x=nativeValue74.x;
vec4 nativeValue75=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue75.y;
vec4 nativeValue76=sqrt((r1).yyyy);r2.z=nativeValue76.z;
vec4 nativeValue77=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue77.xy;
vec4 nativeValue78=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue78.y;
vec4 nativeValue79=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((r0).xxzw,(r3).wwww,(r3).xxyz);r0.xzw=nativeValue82.xzw;
vec4 nativeValue83=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue89.xzw;
vec4 nativeValue90=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue90.xyz;
vec4 nativeValue91=(r0).yyyy;o0.w=nativeValue91.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD4).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
