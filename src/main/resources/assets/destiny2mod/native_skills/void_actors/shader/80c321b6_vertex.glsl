#version 430
uniform vec4 C_cb0[120];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=(C_cb1[0]).yyyy;r0.z=nativeValue0.z;
vec4 nativeValue1=(C_cb1[1]).yyyy;r0.x=nativeValue1.x;
vec4 nativeValue2=(C_cb1[2]).yyyy;r0.y=nativeValue2.y;
vec4 nativeValue3=((v1).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=fma((C_cb1[0]).xyzx,(v1).xxxx,(r1).xyzx);r1.xyz=nativeValue4.xyz;
vec4 nativeValue5=fma((C_cb1[2]).xyzx,(v1).zzzz,(r1).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=(-((r1).xyzx))+((C_cb12[7]).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=inversesqrt((r0).wwww);r0.w=nativeValue9.w;
vec4 nativeValue10=((r0).wwww)*((r1).xyzx);r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=vec4(dot(((r1).xyzx).xyz,((C_cb1[0]).xyzx).xyz));r2.y=nativeValue11.y;
vec4 nativeValue12=vec4(dot(((r1).xyzx).xyz,((C_cb1[1]).xyzx).xyz));r2.z=nativeValue12.z;
vec4 nativeValue13=vec4(dot(((r1).xyzx).xyz,((C_cb1[2]).xyzx).xyz));r2.x=nativeValue13.x;
vec4 nativeValue14=(C_cb1[1]).zzzz;r1.y=nativeValue14.y;
vec4 nativeValue15=(C_cb1[2]).zzzz;r1.z=nativeValue15.z;
vec4 nativeValue16=(C_cb1[0]).zzzz;r1.x=nativeValue16.x;
vec4 nativeValue17=((r2).xyzx)*((r1).xyzx);r3.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((r1).zxyz,(r2).yzxy,-((r3).xyzx));r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue19.w;
vec4 nativeValue20=inversesqrt((r0).wwww);r1.w=nativeValue20.w;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue21.w;
vec4 nativeValue22=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=mix((r0).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).xyzx)*((r2).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r2).zxyz,(r0).yzxy,-((r1).xyzx));r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=(r2).yyyy;r3.x=nativeValue26.x;
vec4 nativeValue27=(r2).zzzz;r4.x=nativeValue27.x;
vec4 nativeValue28=(r1).xxxx;r3.z=nativeValue28.z;
vec4 nativeValue29=(r0).zzzz;r3.y=nativeValue29.y;
vec4 nativeValue30=fma((v6).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r5).xyzx,(v4).zzzz,(v2).xyzx);r5.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r5).xyzx)*((v3).xyzx);r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz));r6.x=nativeValue33.x;
vec4 nativeValue34=vec4(dot(((v8).xyzx).xyz,((r3).xyzx).xyz));r3.x=nativeValue34.x;
vec4 nativeValue35=(r0).xxxx;r4.y=nativeValue35.y;
vec4 nativeValue36=(r0).yyyy;r2.y=nativeValue36.y;
vec4 nativeValue37=(r1).yyyy;r4.z=nativeValue37.z;
vec4 nativeValue38=(r1).zzzz;r2.z=nativeValue38.z;
vec4 nativeValue39=vec4(dot(((r5).xyzx).xyz,((r4).xyzx).xyz));r6.y=nativeValue39.y;
vec4 nativeValue40=vec4(dot(((v8).xyzx).xyz,((r4).xyzx).xyz));r3.y=nativeValue40.y;
vec4 nativeValue41=vec4(dot(((r5).xyzx).xyz,((r2).xyzx).xyz));r6.z=nativeValue41.z;
vec4 nativeValue42=vec4(dot(((v8).xyzx).xyz,((r2).xyzx).xyz));r3.z=nativeValue42.z;
vec4 nativeValue43=fma((v5).xxxx,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v1).wwww);r0.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue44.x;
vec4 nativeAngle45=(r0).xxxx;
vec4 nativeValue45=sin(nativeAngle45);r0.x=nativeValue45.x;
vec4 nativeValue46=cos(nativeAngle45);r1.x=nativeValue46.x;
vec4 nativeValue47=((r6).xyzx)*((r1).xxxx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue48.w;
vec4 nativeValue49=((r0).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r0.xyz=nativeValue49.xyz;
vec4 nativeValue50=(-((r0).zzzz))*((r6).yyyz);r4.xw=nativeValue50.xw;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yz=nativeValue51.yz;
vec4 nativeValue52=fma(-((r6).zxyz),-((r0).yzyy),(r4).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=-((r4).wwww);r5.w=nativeValue53.w;
vec4 nativeValue54=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r0).zzyy)*((r2).yyzx);r1.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r0).yyzy,(r2).zzxy,-((r1).yyzw));r1.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((r1).xxxx,(r2).xxyz,(r1).yyzw);r1.yzw=nativeValue57.yzw;
vec4 nativeValue58=fma((r2).wwww,(r0).yyyz,(r1).yyzw);r1.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r1).yyzw)+((v1).xxyz);r1.yzw=nativeValue59.yzw;
vec4 nativeValue60=((r1).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((C_cb1[0]).xyzx,(r1).yyyy,(r2).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((C_cb1[2]).xxyz,(r1).wwww,(r2).xxyz);r1.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r1).yyzw)+((C_cb1[3]).xxyz);r1.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r1).zzzz)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((C_cb12[0]).xyzw,(r1).yyyy,(r2).xyzw);r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((C_cb12[2]).xyzw,(r1).wwww,(r2).xyzw);r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(-((r1).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r2).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(r2).wwww;o0.w=nativeValue69.w;
vec4 nativeValue70=((C_cb0[14]).yyyy)*((C_cb0[119]).xxxx);r0.w=nativeValue70.w;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r1.y=nativeValue71.y;
vec4 nativeValue72=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r0.w=nativeValue72.w;
vec4 nativeValue73=(r0).wwww;o0.z=nativeValue73.z;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue74.w;
vec4 nativeValue75=fma((v7).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue75.xy;
vec4 nativeValue76=(-((r0).zzzz))*((r3).yyyz);r4.xw=nativeValue76.xw;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.yz=nativeValue77.yz;
vec4 nativeValue78=fma(-((r3).zxyz),-((r0).yzyy),(r4).xyzx);r5.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r3).xyzx)*((r1).xxxx);r3.xyz=nativeValue79.xyz;
vec4 nativeValue80=-((r4).wwww);r5.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue81.w;
vec4 nativeValue82=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=((r0).zzyy)*((r3).yyzx);r1.yzw=nativeValue83.yzw;
vec4 nativeValue84=fma((r0).yyzy,(r3).zzxy,-((r1).yyzw));r1.yzw=nativeValue84.yzw;
vec4 nativeValue85=fma((r1).xxxx,(r3).xyzx,(r1).yzwy);r1.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r3).wwww,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((C_cb1[2]).xyzx,(r0).zzzz,(r1).xyzx);o1.xyz=nativeValue89.xyz;
vec4 nativeValue90=(v4).xyxx;o3.xy=nativeValue90.xy;
vec4 nativeValue91=(v3).wwww;o3.z=nativeValue91.z;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.w=nativeValue92.w;
vec4 nativeValue93=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.x=nativeValue93.x;
vec4 nativeValue94=(v4).zzwz;o4.yz=nativeValue94.yz;
vec4 nativeValue95=uintBitsToFloat(uvec4(lessThan((v4).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue95.x;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue96.x;
vec4 nativeValue97=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o5.xyzw=nativeValue97.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyz=(Attribute_POSITION0).xyz;v7.xy=(Attribute_POSITION1).xy;v8.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
