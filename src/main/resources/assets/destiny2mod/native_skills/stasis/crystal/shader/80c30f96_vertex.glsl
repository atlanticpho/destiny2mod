#version 430
uniform vec4 C_cb0[128];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=(C_cb1[1]).zzzz;r0.x=nativeValue0.x;
vec4 nativeValue1=(C_cb1[2]).zzzz;r0.y=nativeValue1.y;
vec4 nativeValue2=(C_cb1[0]).zzzz;r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).xyzx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=fma((r0).zxyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r1).xyzx));r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xzxx).xy,((r0).xzxx).xy));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r1.x=nativeValue6.x;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).xyzx)*((r1).xxxx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=(C_cb1[0]).yyyy;r1.y=nativeValue9.y;
vec4 nativeValue10=(C_cb1[1]).yyyy;r1.z=nativeValue10.z;
vec4 nativeValue11=(C_cb1[2]).yyyy;r1.x=nativeValue11.x;
vec4 nativeValue12=mix((r1).xyzx,(r0).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.xyz=nativeValue12.xyz;
vec4 nativeValue13=((r0).yzxy)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r0).zxyz,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),-((r1).xyzx));r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue15.w;
vec4 nativeValue16=((v3).wwww)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r0.w=nativeValue16.w;
vec4 nativeAngle17=(r0).wwww;
vec4 nativeValue17=sin(nativeAngle17);r3.x=nativeValue17.x;
vec4 nativeValue18=cos(nativeAngle17);r4.x=nativeValue18.x;
vec4 nativeValue19=fma((v6).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r3.yzw=nativeValue19.yzw;
vec4 nativeValue20=((r3).yzwy)*((r4).xxxx);r2.xyz=nativeValue20.xyz;
vec4 nativeValue21=vec4(dot(((C_cb0[114]).xyzx).xyz,((C_cb0[114]).xyzx).xyz));r0.w=nativeValue21.w;
vec4 nativeValue22=inversesqrt((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)*((C_cb0[114]).xxyz);r4.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r3).xxxx)*((r4).yyzw);r4.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r3).wyzw)*(-((r4).zwyz));r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r3).zwyz,-((r4).wyzw),-((r5).xyzx));r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot(((r3).yzwy).xyz,(-((r4).yzwy)).xyz));r0.w=nativeValue27.w;
vec4 nativeValue28=-((r0).wwww);r5.w=nativeValue28.w;
vec4 nativeValue29=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r2).yzxy)*((r4).wyzw);r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r4).zwyz,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r4).xxxx,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r2).wwww,(r4).yzwy,(r2).xyzx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r2).xyzx)*((v4).yyyy);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r2).xyzx)*((v2).xyzx);r2.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r0).zxyz)*((r2).yyyy);r3.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)),(r3).xyxz);r2.xyw=nativeValue37.xyw;
vec4 nativeValue38=fma((r2).zzzz,(r1).zxyz,(r2).xywx);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((v4).wwww,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v3).yyyy);r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue40.w;
vec4 nativeAngle41=(r0).wwww;
vec4 nativeValue41=sin(nativeAngle41);r3.x=nativeValue41.x;
vec4 nativeValue42=cos(nativeAngle41);r5.x=nativeValue42.x;
vec4 nativeValue43=((r2).xyzx)*((r5).xxxx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue44.w;
vec4 nativeValue45=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3f13cd3au,0x3f13cd3au,0x3f13cd3au,0x3f13cd3au)));r0.w=nativeValue45.w;
vec4 nativeValue46=(-((r0).wwww))*((r2).yzxy);r3.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r2).yzxy,-((r0).wwww),-((r3).yzxy));r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r2).zxyz).xyz,(-((r0).wwww)).xyz));r1.w=nativeValue48.w;
vec4 nativeValue49=-((r1).wwww);r3.w=nativeValue49.w;
vec4 nativeValue50=((r6).xyzw)+((r3).xyzw);r2.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r0).wwww)*((r2).xyzx);r3.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r0).wwww,(r2).yzxy,-((r3).xyzx));r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((r5).xxxx,(r2).zxyz,(r3).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r0).wwww,(r2).wwww,(r2).xyzx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r2).xyzx)+((v1).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((C_cb1[0]).xyxz,(r2).xxxx,(r3).xyxz);r2.xyw=nativeValue57.xyw;
vec4 nativeValue58=fma((C_cb1[2]).xyzx,(r2).zzzz,(r2).xywx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r2).xyzx)+((C_cb1[3]).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((C_cb12[0]).xyzw,(r2).xxxx,(r3).xyzw);r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((C_cb12[2]).xyzw,(r2).zzzz,(r3).xyzw);r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r3).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=(r2).wwww;o0.w=nativeValue65.w;
vec4 nativeValue66=((C_cb0[6]).zzzz)*((C_cb0[127]).xxxx);r1.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r3.x=nativeValue67.x;
vec4 nativeValue68=mix((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r1.w=nativeValue68.w;
vec4 nativeValue69=(r1).wwww;o0.z=nativeValue69.z;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.w=nativeValue70.w;
vec4 nativeValue71=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));o4.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((v7).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue72.xy;
vec4 nativeValue73=(v8).xyzx;r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue74.w;
vec4 nativeValue75=(-((r4).zwyz))*((v8).zxyz);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((v8).yzxy,-((r4).wyzw),-((r3).xyzx));r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((v8).xyzx).xyz,(-((r4).yzwy)).xyz));r1.w=nativeValue77.w;
vec4 nativeValue78=-((r1).wwww);r3.w=nativeValue78.w;
vec4 nativeValue79=fma((r4).xxxx,(r2).xyzw,(r3).xyzw);r2.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r2).yzxy)*((r4).wyzw);r3.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r4).zwyz,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r4).xxxx,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r2).wwww,(r4).yzwy,(r2).xyzx);r2.xyz=nativeValue83.xyz;
vec4 nativeValue84=((r0).xyzx)*((r2).yyyy);r0.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r0).xyzx);r0.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r2).zzzz,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r0).xyzx)*((r5).xxxx);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=(-((r0).wwww))*((r0).yzxy);r2.xyz=nativeValue88.xyz;
vec4 nativeValue89=fma((r0).yzxy,-((r0).wwww),-((r2).yzxy));r2.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot(((r0).yzxy).xyz,(-((r0).wwww)).xyz));r0.x=nativeValue90.x;
vec4 nativeValue91=-((r0).xxxx);r2.w=nativeValue91.w;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue92.w;
vec4 nativeValue93=((r1).xyzw)+((r2).xyzw);r1.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=((r0).wwww)*((r1).xyzx);r0.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r0).wwww,(r1).xyzx,-((r0).zxyz));r0.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r5).xxxx,(r1).yzxy,(r0).xyzx);r0.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r0).wwww,(r1).wwww,(r0).xyzx);r0.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((C_cb1[0]).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue99.xyw;
vec4 nativeValue100=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);o1.xyz=nativeValue100.xyz;
vec4 nativeValue101=(v0).wwww;o3.x=nativeValue101.x;
vec4 nativeValue102=(v3).wwww;o3.y=nativeValue102.y;
vec4 nativeValue103=(v4).xxxy;o3.zw=nativeValue103.zw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v6.xyz=(Attribute_POSITION0).xyz;v7.xy=(Attribute_POSITION1).xy;v8.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
