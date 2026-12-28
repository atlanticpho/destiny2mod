#version 430
uniform vec4 C_cb0[119];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue1.w;
vec4 nativeValue2=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[104]).xxxx);r2.x=nativeValue2.x;
vec4 nativeAngle3=(r2).xxxx;
vec4 nativeValue3=sin(nativeAngle3);r2.x=nativeValue3.x;
vec4 nativeValue4=cos(nativeAngle3);r3.x=nativeValue4.x;
vec4 nativeValue5=fma((v8).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r2.yzw=nativeValue5.yzw;
vec4 nativeValue6=((r2).yzwy)*((r3).xxxx);r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=vec4(dot(((C_cb0[105]).xyzx).xyz,((C_cb0[105]).xyzx).xyz));r3.y=nativeValue7.y;
vec4 nativeValue8=inversesqrt((r3).yyyy);r3.y=nativeValue8.y;
vec4 nativeValue9=((r3).yyyy)*((C_cb0[105]).xxyz);r3.yzw=nativeValue9.yzw;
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
vec4 nativeValue20=((r1).xyzx)*((v7).xxxx);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r1).xyzx)*((v4).xyzx);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=((v3).wwww)+(uintBitsToFloat(uvec4(0x3ea0d1b7u,0x3ea0d1b7u,0x3ea0d1b7u,0x3ea0d1b7u)));r1.w=nativeValue22.w;
vec4 nativeValue23=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue23.w;
vec4 nativeAngle24=(r1).wwww;
vec4 nativeValue24=sin(nativeAngle24);r2.x=nativeValue24.x;
vec4 nativeValue25=cos(nativeAngle24);r4.x=nativeValue25.x;
vec4 nativeValue26=((r1).xyzx)*((r4).xxxx);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r1).yzxx)*(-((r2).zxzx));r5.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma(-((r1).zxyz),-((r2).zzxz),(r5).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=-((r5).wwww);r1.w=nativeValue30.w;
vec4 nativeValue31=((r0).xyzw)+((r1).xyzw);r0.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r0).yzxy)*((r2).zxzz);r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r2).zzxz,(r0).zxyz,-((r1).xyzx));r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r4).xxxx,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r0).wwww,(r2).xzzx,(r0).xyzx);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r0).xyzx)+((v3).xyzx);r0.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((C_cb1[0]).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue38.xyw;
vec4 nativeValue39=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r0).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=fma((C_cb12[0]).xyzw,(r0).xxxx,(r1).xyzw);r1.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=fma((C_cb12[2]).xyzw,(r0).zzzz,(r1).xyzw);r1.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r1).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=(r0).wwww;o0.w=nativeValue46.w;
vec4 nativeValue47=((C_cb0[9]).yyyy)*((C_cb0[118]).xxxx);r1.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r1.y=nativeValue48.y;
vec4 nativeValue49=mix((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r1.x=nativeValue49.x;
vec4 nativeValue50=(r1).xxxx;o0.z=nativeValue50.z;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue51.x;
vec4 nativeValue52=fma((v9).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue52.xy;
vec4 nativeValue53=(v10).xyzx;r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue54.w;
vec4 nativeValue55=(-((r3).zzwy))*((v10).zzxy);r1.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((v10).yzxy,-((r3).wyzw),-((r1).yzwy));r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((v10).xyzx).xyz,(-((r3).yzwy)).xyz));r1.y=nativeValue57.y;
vec4 nativeValue58=-((r1).yyyy);r6.w=nativeValue58.w;
vec4 nativeValue59=fma((r3).xxxx,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r3).wwyz)*((r5).yyzx);r1.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r3).zzwy,(r5).zzxy,-((r1).yyzw));r1.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma((r3).xxxx,(r5).xxyz,(r1).yyzw);r1.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((r5).wwww,(r3).yyzw,(r1).yyzw);r1.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r1).yzwy)*((r4).xxxx);r3.xyz=nativeValue64.xyz;
vec4 nativeValue65=(-((r2).zxzx))*((r1).zwyy);r5.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma(-((r1).wyzw),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=-((r5).wwww);r6.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue68.w;
vec4 nativeValue69=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r2).zzxz)*((r3).yyzx);r1.yzw=nativeValue70.yzw;
vec4 nativeValue71=fma((r2).zzzx,(r3).zzxy,-((r1).yyzw));r1.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma((r4).xxxx,(r3).xxyz,(r1).yyzw);r1.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r3).wwww,(r2).xxyz,(r1).yyzw);r1.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r1).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb1[0]).xyzx,(r1).yyyy,(r2).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb1[2]).xyzx,(r1).wwww,(r2).xyzx);o1.xyz=nativeValue76.xyz;
vec4 nativeValue77=(v0).xyzw;o3.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=(v1).xyzw;o4.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=(v5).xyzw;o5.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=(v6).xyzw;o6.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=(v7).xyxx;o7.xy=nativeValue81.xy;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan((v7).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue82.y;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r1.x=nativeValue83.x;
vec4 nativeValue84=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o8.xyzw=nativeValue84.xyzw;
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
out vec4 Native_TEXCOORD7;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyz=(Attribute_POSITION0).xyz;v9.xy=(Attribute_POSITION1).xy;v10.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0,o1,o2,o3,o4,o5,o6,o7,o8);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xy=o7.xy;gl_Position=vec4(o8.x,-o8.y,2.0*o8.z-o8.w,o8.w);}
