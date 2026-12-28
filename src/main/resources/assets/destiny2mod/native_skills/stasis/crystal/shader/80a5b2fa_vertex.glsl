#version 430
uniform vec4 C_cb0[132];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v3).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v3).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v3).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((v5).zzzz)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.y=nativeValue7.y;
vec4 nativeValue8=fract((r0).yyyy);r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).yyyy)*((C_cb0[108]).xxxx);r0.z=nativeValue9.z;
vec4 nativeValue10=(-((r0).yyyy))+((C_cb0[114]).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.y=nativeValue12.y;
vec4 nativeValue13=fma(-((r0).zzzz),(C_cb0[118]).xxxx,(C_cb0[118]).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=sourceSat(fma((r0).xxxx,(C_cb0[118]).xxxx,(r0).zzzz));r0.x=nativeValue14.x;
vec4 nativeValue15=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=((r0).xxxx)*((C_cb0[2]).yyyy);r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((C_cb0[131]).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r0.y=nativeValue18.y;
vec4 nativeValue19=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue19.x;
vec4 nativeValue20=(r0).xxxx;o0.z=nativeValue20.z;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue21.x;
vec4 nativeValue22=(C_cb1[1]).zzzz;r1.z=nativeValue22.z;
vec4 nativeValue23=(C_cb1[2]).zzzz;r1.x=nativeValue23.x;
vec4 nativeValue24=(C_cb1[0]).zzzz;r1.y=nativeValue24.y;
vec4 nativeValue25=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue25.y;
vec4 nativeValue26=inversesqrt((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)*((v2).xxyz);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r0).zwyz)*((r1).xyzx);r2.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r1).zxyz,(r0).wyzw,-((r2).xyzx));r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue30.w;
vec4 nativeValue31=inversesqrt((r1).wwww);r2.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue32.w;
vec4 nativeValue33=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=(C_cb1[0]).yyyy;r2.x=nativeValue34.x;
vec4 nativeValue35=(C_cb1[1]).yyyy;r2.y=nativeValue35.y;
vec4 nativeValue36=(C_cb1[2]).yyyy;r2.z=nativeValue36.z;
vec4 nativeValue37=mix((r2).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r0).wyzw)*((r1).yzxy);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r0).zwyz,(r1).zxyz,-((r2).xyzx));r2.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((v6).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r3.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r3).xyzx)*((v4).xyzx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r1).xyzx)*((r3).yyyy);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r1).xyzx)*((v8).yyyy);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((v8).xxxx,(r0).yzwy,(r1).xyzx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r3).xxxx,(r0).yyzw,(r4).xxyz);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=fma((r3).zzzz,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=fma((v8).zzzz,(r2).xyzx,(r1).xyzx);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb0[4]).xxxx,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v4).wwww);r1.w=nativeValue48.w;
vec4 nativeValue49=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue49.w;
vec4 nativeAngle50=(r1).wwww;
vec4 nativeValue50=sin(nativeAngle50);r2.x=nativeValue50.x;
vec4 nativeValue51=cos(nativeAngle50);r3.x=nativeValue51.x;
vec4 nativeValue52=((r0).yzwy)*((r3).xxxx);r4.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue53.w;
vec4 nativeValue54=((r2).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r0).zwyw)*(-((r2).zyyz));r5.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma(-((r0).wyzw),-((r2).yzyy),(r5).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=-((r5).wwww);r6.w=nativeValue57.w;
vec4 nativeValue58=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r2).zzyy)*((r4).yyzx);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r2).yyzy,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma((r4).wwww,(r2).yyyz,(r0).yyzw);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).yyzw)+((v3).xxyz);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r0).zzzz)*((C_cb1[1]).xxyz);r3.yzw=nativeValue64.yzw;
vec4 nativeValue65=fma((C_cb1[0]).xxyz,(r0).yyyy,(r3).yyzw);r3.yzw=nativeValue65.yzw;
vec4 nativeValue66=fma((C_cb1[2]).xxyz,(r0).wwww,(r3).yyzw);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r0).zzzz)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((C_cb12[0]).xyzw,(r0).yyyy,(r4).xyzw);r4.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((C_cb12[2]).xyzw,(r0).wwww,(r4).xyzw);r4.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=(r4).wwww;o0.w=nativeValue73.w;
vec4 nativeValue74=fma((v7).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue74.xy;
vec4 nativeValue75=((r1).xyzx)*((r3).xxxx);r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r1).yzxz)*(-((r2).zyyz));r6.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma(-((r1).zxyz),-((r2).yzyy),(r6).xyzx);r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=-((r6).wwww);r1.w=nativeValue78.w;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue79.w;
vec4 nativeValue80=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=((r1).yyzx)*((r2).zzyy);r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((r2).yyzy,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r3).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=fma((r1).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue84.yzw;
vec4 nativeValue85=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((C_cb1[2]).xyzx,(r0).wwww,(r1).xyzx);o1.xyz=nativeValue87.xyz;
vec4 nativeValue88=(v0).xyzw;o3.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=(v1).xyzw;o4.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=(v5).xyxx;o5.xy=nativeValue90.xy;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.zw=nativeValue91.zw;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.x=nativeValue92.x;
vec4 nativeValue93=(v5).wwww;o6.y=nativeValue93.y;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan((v5).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue94.y;
vec4 nativeValue95=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue95.x;
vec4 nativeValue96=mix((r4).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o7.xyzw=nativeValue96.xyzw;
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
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyz=(Attribute_POSITION0).xyz;v7.xy=(Attribute_POSITION1).xy;v8.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xy=o6.xy;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
