#version 430
uniform vec4 C_cb0[123];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[7];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=((v2).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue8.z;
vec4 nativeValue9=fract((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=fma(-((r0).zzzz),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.w=nativeValue10.w;
vec4 nativeValue11=(-((r0).zzzz))+((C_cb0[104]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r0).wwww);r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(sourceMin((r0).yyyy,(r0).xxxx));r0.x=nativeValue15.x;
vec4 nativeValue16=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((C_cb0[9]).yyyy);r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*((C_cb0[119]).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue19.y;
vec4 nativeValue20=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue20.x;
vec4 nativeValue21=(r0).xxxx;o0.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue24.w;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[113]).xxxx);r0.y=nativeValue25.y;
vec4 nativeAngle26=(r0).yyyy;
vec4 nativeValue26=sin(nativeAngle26);r3.x=nativeValue26.x;
vec4 nativeValue27=cos(nativeAngle26);r4.x=nativeValue27.x;
vec4 nativeValue28=fma((v4).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).yzwy)*((r4).xxxx);r2.xyz=nativeValue29.xyz;
vec4 nativeValue30=vec4(dot(((C_cb0[114]).xyzx).xyz,((C_cb0[114]).xyzx).xyz));r3.y=nativeValue30.y;
vec4 nativeValue31=inversesqrt((r3).yyyy);r3.y=nativeValue31.y;
vec4 nativeValue32=((r3).yyyy)*((C_cb0[114]).xxyz);r3.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r3).yzwy)*((r3).xxxx);r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).wwyz)*(-((r3).yyzx));r4.yzw=nativeValue34.yzw;
vec4 nativeValue35=fma((r0).zwyz,-((r3).zxyz),-((r4).yzwy));r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=vec4(dot(((r0).yzwy).xyz,(-((r3).xyzx)).xyz));r0.y=nativeValue36.y;
vec4 nativeValue37=-((r0).yyyy);r5.w=nativeValue37.w;
vec4 nativeValue38=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r2).yyzx)*((r3).zzxy);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=fma((r3).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((r4).xxxx,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((r2).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3e333333u,0x3e333333u,0x3e333333u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0xbe99999au)));r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x40000000u,0x40a00000u)));r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((v2).zzzz,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v1).wwww);r2.x=nativeValue45.x;
vec4 nativeValue46=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue46.x;
vec4 nativeAngle47=(r2).xxxx;
vec4 nativeValue47=sin(nativeAngle47);r2.x=nativeValue47.x;
vec4 nativeValue48=cos(nativeAngle47);r5.x=nativeValue48.x;
vec4 nativeValue49=((r0).yzwy)*((r5).xxxx);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r2).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r0).zwyw)*(-((r2).zyyz));r6.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma(-((r0).wyzw),-((r2).yzyy),(r6).xyzx);r7.xyz=nativeValue52.xyz;
vec4 nativeValue53=-((r6).wwww);r7.w=nativeValue53.w;
vec4 nativeValue54=((r1).xyzw)+((r7).xyzw);r1.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r1).yyzx)*((r2).zzyy);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r2).yyzy,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((r5).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=fma((r1).wwww,(r2).yyyz,(r0).yyzw);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r0).yyzw)+((v1).xxyz);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((C_cb1[2]).xxyz,(r0).wwww,(r1).xxyz);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r0).zzzz)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((C_cb12[0]).xyzw,(r0).yyyy,(r1).xyzw);r1.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((C_cb12[2]).xyzw,(r0).wwww,(r1).xyzw);r1.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r1).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(r1).wwww;o0.w=nativeValue69.w;
vec4 nativeValue70=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue70.xy;
vec4 nativeValue71=(v6).xyzx;r6.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue72.w;
vec4 nativeValue73=(-((r3).yyzx))*((v6).zzxy);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=fma((v6).yzxy,-((r3).zxyz),-((r0).yzwy));r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=vec4(dot(((v6).xyzx).xyz,(-((r3).xyzx)).xyz));r0.y=nativeValue75.y;
vec4 nativeValue76=-((r0).yyyy);r7.w=nativeValue76.w;
vec4 nativeValue77=fma((r4).xxxx,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r3).zzxy)*((r6).yyzx);r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((r3).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((r4).xxxx,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((r6).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=((r0).yzwy)*((r5).xxxx);r3.xyz=nativeValue82.xyz;
vec4 nativeValue83=(-((r2).zyyz))*((r0).zwyw);r4.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=fma(-((r0).wyzw),-((r2).yzyy),(r4).xyzx);r6.xyz=nativeValue84.xyz;
vec4 nativeValue85=-((r4).wwww);r6.w=nativeValue85.w;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue86.w;
vec4 nativeValue87=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r2).zzyy)*((r3).yyzx);r0.yzw=nativeValue88.yzw;
vec4 nativeValue89=fma((r2).yyzy,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue89.yzw;
vec4 nativeValue90=fma((r5).xxxx,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue90.yzw;
vec4 nativeValue91=fma((r3).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue91.yzw;
vec4 nativeValue92=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue94.xyz;
vec4 nativeValue95=(v2).yyyy;o1.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan((C_cb0[122]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue96.y;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue97.x;
vec4 nativeValue98=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o3.xyzw=nativeValue98.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD3.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;gl_Position=vec4(o3.x,-o3.y,2.0*o3.z-o3.w,o3.w);}
