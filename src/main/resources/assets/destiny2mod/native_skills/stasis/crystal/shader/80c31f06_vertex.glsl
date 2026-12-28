#version 430
uniform vec4 C_cb0[130];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue1.w;
vec4 nativeValue2=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[122]).xxxx);r2.x=nativeValue2.x;
vec4 nativeAngle3=(r2).xxxx;
vec4 nativeValue3=sin(nativeAngle3);r2.x=nativeValue3.x;
vec4 nativeValue4=cos(nativeAngle3);r3.x=nativeValue4.x;
vec4 nativeValue5=fma((v12).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r2.yzw=nativeValue5.yzw;
vec4 nativeValue6=((r2).yzwy)*((r3).xxxx);r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=vec4(dot(((C_cb0[123]).xyzx).xyz,((C_cb0[123]).xyzx).xyz));r3.y=nativeValue7.y;
vec4 nativeValue8=inversesqrt((r3).yyyy);r3.y=nativeValue8.y;
vec4 nativeValue9=((r3).yyyy)*((C_cb0[123]).xxyz);r3.yzw=nativeValue9.yzw;
vec4 nativeValue10=((r2).xxxx)*((r3).yyzw);r3.yzw=nativeValue10.yzw;
vec4 nativeValue11=((r2).wyzw)*(-((r3).zwyz));r4.xyz=nativeValue11.xyz;
vec4 nativeValue12=fma((r2).zwyz,-((r3).wyzw),-((r4).xyzx));r4.xyz=nativeValue12.xyz;
vec4 nativeValue13=vec4(dot(((r2).yzwy).xyz,(-((r3).yzwy)).xyz));r2.x=nativeValue13.x;
vec4 nativeValue14=-((r2).xxxx);r4.w=nativeValue14.w;
vec4 nativeValue15=((r1).xyzw)+((r4).xyzw);r1.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((r1).yzxy)*((r3).wyzw);r2.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r3).zwyz,(r1).zxyz,-((r2).xyzx));r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((r3).xxxx,(r1).xyzx,(r2).xyzx);r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r1).wwww,(r3).yzwy,(r1).xyzx);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r1).xyzx)*((v8).zzzz);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r1).xyzx)*((v7).xyzx);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=((v7).wwww)+(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r1.w=nativeValue22.w;
vec4 nativeValue23=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue23.w;
vec4 nativeAngle24=(r1).wwww;
vec4 nativeValue24=sin(nativeAngle24);r2.x=nativeValue24.x;
vec4 nativeValue25=cos(nativeAngle24);r4.x=nativeValue25.x;
vec4 nativeValue26=((r1).xyzx)*((r4).xxxx);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot(((v5).xyzx).xyz,((v5).xyzx).xyz));r1.w=nativeValue27.w;
vec4 nativeValue28=inversesqrt((r1).wwww);r1.w=nativeValue28.w;
vec4 nativeValue29=((r1).wwww)*((v5).xxyz);r2.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r2).yzwy)*((r2).xxxx);r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r1).zzxy)*(-((r2).yyzx));r4.yzw=nativeValue31.yzw;
vec4 nativeValue32=fma((r1).yzxy,-((r2).zxyz),-((r4).yzwy));r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=vec4(dot(((r1).xyzx).xyz,(-((r2).xyzx)).xyz));r1.x=nativeValue33.x;
vec4 nativeValue34=-((r1).xxxx);r5.w=nativeValue34.w;
vec4 nativeValue35=((r0).xyzw)+((r5).xyzw);r0.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r0).yzxy)*((r2).zxyz);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r2).yzxy,(r0).zxyz,-((r1).xyzx));r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r4).xxxx,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r0).wwww,(r2).xyzx,(r0).xyzx);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).xyzx)+((v4).xyzx);r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((C_cb1[0]).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue42.xyw;
vec4 nativeValue43=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r0).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((C_cb12[0]).xyzw,(r0).xxxx,(r1).xyzw);r1.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((C_cb12[2]).xyzw,(r0).zzzz,(r1).xyzw);r1.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r1).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=(r0).wwww;o0.w=nativeValue50.w;
vec4 nativeValue51=((C_cb0[1]).yyyy)*((C_cb0[129]).xxxx);r1.x=nativeValue51.x;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v5).wwww))*0xffffffffu);r1.y=nativeValue52.y;
vec4 nativeValue53=mix((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r1.x=nativeValue53.x;
vec4 nativeValue54=(r1).xxxx;o0.z=nativeValue54.z;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue55.x;
vec4 nativeValue56=fma((v13).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue56.xy;
vec4 nativeValue57=(v14).xyzx;r5.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue58.w;
vec4 nativeValue59=(-((r3).zzwy))*((v14).zzxy);r1.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((v14).yzxy,-((r3).wyzw),-((r1).yzwy));r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=vec4(dot(((v14).xyzx).xyz,(-((r3).yzwy)).xyz));r1.y=nativeValue61.y;
vec4 nativeValue62=-((r1).yyyy);r6.w=nativeValue62.w;
vec4 nativeValue63=fma((r3).xxxx,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r3).wwyz)*((r5).yyzx);r1.yzw=nativeValue64.yzw;
vec4 nativeValue65=fma((r3).zzwy,(r5).zzxy,-((r1).yyzw));r1.yzw=nativeValue65.yzw;
vec4 nativeValue66=fma((r3).xxxx,(r5).xxyz,(r1).yyzw);r1.yzw=nativeValue66.yzw;
vec4 nativeValue67=fma((r5).wwww,(r3).yyzw,(r1).yyzw);r1.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r1).yzwy)*((r4).xxxx);r3.xyz=nativeValue68.xyz;
vec4 nativeValue69=(-((r2).yyzx))*((r1).wwyz);r4.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((r1).zwyz,-((r2).zxyz),-((r4).yzwy));r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((r1).yzwy).xyz,(-((r2).xyzx)).xyz));r1.y=nativeValue71.y;
vec4 nativeValue72=-((r1).yyyy);r5.w=nativeValue72.w;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue73.w;
vec4 nativeValue74=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r2).zzxy)*((r3).yyzx);r1.yzw=nativeValue75.yzw;
vec4 nativeValue76=fma((r2).yyzx,(r3).zzxy,-((r1).yyzw));r1.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r4).xxxx,(r3).xxyz,(r1).yyzw);r1.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r3).wwww,(r2).xxyz,(r1).yyzw);r1.yzw=nativeValue78.yzw;
vec4 nativeValue79=((r1).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((C_cb1[0]).xyzx,(r1).yyyy,(r2).xyzx);r2.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb1[2]).xyzx,(r1).wwww,(r2).xyzx);o1.xyz=nativeValue81.xyz;
vec4 nativeValue82=(v8).wwww;o1.w=nativeValue82.w;
vec4 nativeValue83=(v0).xyzw;o3.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=(v1).xyzw;o4.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=(v2).xyzw;o5.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=(v6).xyzx;o6.xyz=nativeValue86.xyz;
vec4 nativeValue87=(v4).wwww;o6.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.xyw=nativeValue88.xyw;
vec4 nativeValue89=(v8).yyyy;o7.z=nativeValue89.z;
vec4 nativeValue90=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.xyz=nativeValue90.xyz;
vec4 nativeValue91=(v8).zzzz;o8.w=nativeValue91.w;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o9.xyz=nativeValue92.xyz;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan((v8).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue93.y;
vec4 nativeValue94=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r1.x=nativeValue94.x;
vec4 nativeValue95=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o10.xyzw=nativeValue95.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
in vec4 Attribute_TEXCOORD7;
in vec4 Attribute_TEXCOORD8;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD9;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD30;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v12.xyz=(Attribute_POSITION0).xyz;v13.xy=(Attribute_POSITION1).xy;v14.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD9.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD30.xyz=o9.xyz;gl_Position=vec4(o10.x,-o10.y,2.0*o10.z-o10.w,o10.w);}
