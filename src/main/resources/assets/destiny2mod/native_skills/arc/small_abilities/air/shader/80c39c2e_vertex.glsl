#version 430
uniform vec4 C_cb0[115];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v5).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v5).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v5).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbfa00000u,0xbfa00000u,0xbfa00000u,0xbfa00000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[9]).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*((C_cb0[114]).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v4).wwww))*0xffffffffu);r0.y=nativeValue12.y;
vec4 nativeValue13=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue13.x;
vec4 nativeValue14=(r0).xxxx;o0.z=nativeValue14.z;
vec4 nativeValue15=(C_cb1[1]).zzzz;r1.z=nativeValue15.z;
vec4 nativeValue16=(C_cb1[2]).zzzz;r1.x=nativeValue16.x;
vec4 nativeValue17=(C_cb1[0]).zzzz;r1.y=nativeValue17.y;
vec4 nativeValue18=vec4(dot(((v4).xyzx).xyz,((v4).xyzx).xyz));r0.y=nativeValue18.y;
vec4 nativeValue19=inversesqrt((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((v4).xxyz);r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=((r0).zwyz)*((r1).xyzx);r2.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r1).zxyz,(r0).wyzw,-((r2).xyzx));r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue23.w;
vec4 nativeValue24=inversesqrt((r1).wwww);r2.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue25.w;
vec4 nativeValue26=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=(C_cb1[0]).yyyy;r2.x=nativeValue27.x;
vec4 nativeValue28=(C_cb1[1]).yyyy;r2.y=nativeValue28.y;
vec4 nativeValue29=(C_cb1[2]).yyyy;r2.z=nativeValue29.z;
vec4 nativeValue30=mix((r2).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r0).wyzw)*((r1).yzxy);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r0).zwyz,(r1).zxyz,-((r2).xyzx));r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((v11).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r3).xyzx)*((v6).xyzx);r3.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r1).xyzx)*((r3).yyyy);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r1).xyzx)*((v13).yyyy);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((v13).xxxx,(r0).yzwy,(r1).xyzx);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r3).xxxx,(r0).yyzw,(r4).xxyz);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=fma((r3).zzzz,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((v13).zzzz,(r2).xyzx,(r1).xyzx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=((v5).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue42.w;
vec4 nativeAngle43=(r1).wwww;
vec4 nativeValue43=sin(nativeAngle43);r2.x=nativeValue43.x;
vec4 nativeValue44=cos(nativeAngle43);r3.x=nativeValue44.x;
vec4 nativeValue45=((r0).yzwy)*((r3).xxxx);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue46.w;
vec4 nativeValue47=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r0).zwyy)*(-((r2).zxzx));r5.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=fma(-((r0).wyzw),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=-((r5).wwww);r6.w=nativeValue50.w;
vec4 nativeValue51=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((r2).zzxz)*((r4).yyzx);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((r2).zzzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r4).wwww,(r2).xxzz,(r0).yyzw);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)+((v5).xxyz);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).zzzz)*((C_cb1[1]).xxyz);r3.yzw=nativeValue57.yzw;
vec4 nativeValue58=fma((C_cb1[0]).xxyz,(r0).yyyy,(r3).yyzw);r3.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((C_cb1[2]).xxyz,(r0).wwww,(r3).yyzw);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=((r0).zzzz)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((C_cb12[0]).xyzw,(r0).yyyy,(r4).xyzw);r4.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((C_cb12[2]).xyzw,(r0).wwww,(r4).xyzw);r4.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(r4).wwww;o0.w=nativeValue66.w;
vec4 nativeValue67=fma((v12).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue67.xy;
vec4 nativeValue68=((r1).xyzx)*((r3).xxxx);r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r1).yzxx)*(-((r2).zxzx));r6.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma(-((r1).zxyz),-((r2).zzxz),(r6).xyzx);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=-((r6).wwww);r1.w=nativeValue71.w;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue72.w;
vec4 nativeValue73=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r1).yyzx)*((r2).zzxz);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=fma((r2).zzzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue75.yzw;
vec4 nativeValue76=fma((r3).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r1).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb1[2]).xyzx,(r0).wwww,(r1).xyzx);o1.xyz=nativeValue80.xyz;
vec4 nativeValue81=(v10).xxxx;o1.w=nativeValue81.w;
vec4 nativeValue82=(v0).xyzw;o3.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=(v1).xyzw;o4.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=(v2).xyzw;o5.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=(v3).xyzw;o6.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=(v7).xyzw;o7.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=(v8).xyzw;o8.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=(v9).xyzw;o9.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=((v9).zzzz)+((v9).wwww);r0.y=nativeValue89.y;
vec4 nativeValue90=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue90.xy;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue91.x;
vec4 nativeValue92=mix((r4).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o10.xyzw=nativeValue92.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
in vec4 Attribute_TEXCOORD7;
in vec4 Attribute_TEXCOORD8;
in vec4 Attribute_TEXCOORD9;
in vec4 Attribute_TEXCOORD10;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD10;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD9;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v10.xyzw=(Attribute_TEXCOORD10).xyzw;v11.xyz=(Attribute_POSITION0).xyz;v12.xy=(Attribute_POSITION1).xy;v13.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD10.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;gl_Position=vec4(o10.x,-o10.y,2.0*o10.z-o10.w,o10.w);}
