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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=(C_cb1[1]).zzzz;r0.z=nativeValue0.z;
vec4 nativeValue1=(C_cb1[2]).zzzz;r0.x=nativeValue1.x;
vec4 nativeValue2=(C_cb1[0]).zzzz;r0.y=nativeValue2.y;
vec4 nativeValue3=((r0).xyzx)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=fma((r0).zxyz,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),-((r1).xyzx));r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r1.x=nativeValue6.x;
vec4 nativeValue7=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).xyzx)*((r1).xxxx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=(C_cb1[0]).yyyy;r1.x=nativeValue9.x;
vec4 nativeValue10=(C_cb1[1]).yyyy;r1.y=nativeValue10.y;
vec4 nativeValue11=(C_cb1[2]).yyyy;r1.z=nativeValue11.z;
vec4 nativeValue12=mix((r1).xyzx,(r0).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.xyz=nativeValue12.xyz;
vec4 nativeValue13=((r0).yzxy)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r0).zxyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r1).xyzx));r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((v9).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r2.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40e66666u,0x40e66666u,0x40e66666u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3db851ecu,0x00000000u)));r2.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r2).xyzx)*((v5).xyzx);r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r0).xyzx)*((r2).yyyy);r3.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r0).xyzx)*((v11).yyyy);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((v11).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyzx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((v11).zzzz,(r1).xyzx,(r0).xyzx);r0.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyxz);r2.xyw=nativeValue22.xyw;
vec4 nativeValue23=fma((r2).zzzz,(r1).xyzx,(r2).xywx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=((v3).wwww)+(uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)));r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue25.w;
vec4 nativeAngle26=(r0).wwww;
vec4 nativeValue26=sin(nativeAngle26);r2.x=nativeValue26.x;
vec4 nativeValue27=cos(nativeAngle26);r3.x=nativeValue27.x;
vec4 nativeValue28=((r1).xyzx)*((r3).xxxx);r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue29.w;
vec4 nativeValue30=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r1).yzxx)*(-((r2).zxzx));r5.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma(-((r1).zxyz),-((r2).zzxz),(r5).xyzx);r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=-((r5).wwww);r1.w=nativeValue33.w;
vec4 nativeValue34=((r4).xyzw)+((r1).xyzw);r1.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r1).yyzx)*((r2).zzxz);r3.yzw=nativeValue35.yzw;
vec4 nativeValue36=fma((r2).zzzx,(r1).zzxy,-((r3).yyzw));r3.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((r3).xxxx,(r1).xyzx,(r3).yzwy);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r1).wwww,(r2).xzzx,(r1).xyzx);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r1).xyzx)+((v3).xyzx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r1).yyyy)*((C_cb1[1]).xxyz);r3.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((C_cb1[0]).xyxz,(r1).xxxx,(r3).yzyw);r1.xyw=nativeValue41.xyw;
vec4 nativeValue42=fma((C_cb1[2]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r1).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=fma((C_cb12[0]).xyzw,(r1).xxxx,(r4).xyzw);r4.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((C_cb12[2]).xyzw,(r1).zzzz,(r4).xyzw);r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r4).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=(r1).wwww;o0.w=nativeValue49.w;
vec4 nativeValue50=((C_cb0[12]).yyyy)*((C_cb0[118]).xxxx);r0.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r2.w=nativeValue51.w;
vec4 nativeValue52=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.w=nativeValue52.w;
vec4 nativeValue53=(r0).wwww;o0.z=nativeValue53.z;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue54.w;
vec4 nativeValue55=fma((v10).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue55.xy;
vec4 nativeValue56=((r0).xyzx)*((r3).xxxx);r4.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r0).yzxx)*(-((r2).zxzx));r5.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma(-((r0).zxyz),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=-((r5).wwww);r6.w=nativeValue59.w;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue60.w;
vec4 nativeValue61=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r2).zxzz)*((r4).yzxy);r0.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((r2).zzxz,(r4).zxyz,-((r0).xyzx));r0.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((r3).xxxx,(r4).xyzx,(r0).xyzx);r0.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r4).wwww,(r2).xyzx,(r0).xyzx);r0.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((C_cb1[0]).xyzx,(r0).xxxx,(r2).xyzx);r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((C_cb1[2]).xyzx,(r0).zzzz,(r2).xyzx);o1.xyz=nativeValue68.xyz;
vec4 nativeValue69=(v0).xyzw;o3.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=(v1).xyzw;o4.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=(v4).xyzx;o5.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.w=nativeValue72.w;
vec4 nativeValue73=(v6).xyzw;o6.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=(v5).wwww;o8.x=nativeValue75.x;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.yz=nativeValue76.yz;
vec4 nativeValue77=(v7).xxxx;o8.w=nativeValue77.w;
vec4 nativeValue78=(v7).yzwy;o9.xyz=nativeValue78.xyz;
vec4 nativeValue79=uintBitsToFloat(uvec4(lessThan((v7).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue79.x;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue80.x;
vec4 nativeValue81=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o10.xyzw=nativeValue81.xyzw;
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
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD9;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v9.xyz=(Attribute_POSITION0).xyz;v10.xy=(Attribute_POSITION1).xy;v11.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyz=o9.xyz;gl_Position=vec4(o10.x,-o10.y,2.0*o10.z-o10.w,o10.w);}
