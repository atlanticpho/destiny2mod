#version 430
uniform vec4 C_cb0[129];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[14]).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*((C_cb0[128]).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue12.y;
vec4 nativeValue13=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue13.x;
vec4 nativeValue14=(r0).xxxx;o0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue15.x;
vec4 nativeValue16=(C_cb1[1]).zzzz;r1.z=nativeValue16.z;
vec4 nativeValue17=(C_cb1[2]).zzzz;r1.x=nativeValue17.x;
vec4 nativeValue18=(C_cb1[0]).zzzz;r1.y=nativeValue18.y;
vec4 nativeValue19=((r1).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=fma((r1).zzxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r0).yyzw));r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r1.x=nativeValue21.x;
vec4 nativeValue22=inversesqrt((r1).xxxx);r1.y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).xxxx))*0xffffffffu);r1.x=nativeValue23.x;
vec4 nativeValue24=((r0).yyzw)*((r1).yyyy);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=(C_cb1[0]).yyyy;r2.x=nativeValue25.x;
vec4 nativeValue26=(C_cb1[1]).yyyy;r2.y=nativeValue26.y;
vec4 nativeValue27=(C_cb1[2]).yyyy;r2.z=nativeValue27.z;
vec4 nativeValue28=mix((r2).xxyz,(r0).yyzw,notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).zwyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((r0).wyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),-((r1).xyzx));r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((v3).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r2).xyzx,(C_cb0[15]).zzzz,uintBitsToFloat(uvec4(0xbe4ccccdu,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).yzwy)*((r2).yyyy);r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).yyzw)*((v5).yyyy);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=fma((v5).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r0).yyzw);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=fma((v5).zzzz,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyxz);r2.xyw=nativeValue37.xyw;
vec4 nativeValue38=fma((r2).zzzz,(r1).xyzx,(r2).xywx);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue39.w;
vec4 nativeAngle40=(r1).wwww;
vec4 nativeValue40=sin(nativeAngle40);r2.x=nativeValue40.x;
vec4 nativeValue41=cos(nativeAngle40);r3.x=nativeValue41.x;
vec4 nativeValue42=((r1).xyzx)*((r3).xxxx);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue43.w;
vec4 nativeValue44=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r1).yzxx)*(-((r2).zxzx));r5.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma(-((r1).zxyz),-((r2).zzxz),(r5).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=-((r5).wwww);r1.w=nativeValue47.w;
vec4 nativeValue48=((r4).xyzw)+((r1).xyzw);r1.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=((r1).yyzx)*((r2).zzxz);r3.yzw=nativeValue49.yzw;
vec4 nativeValue50=fma((r2).zzzx,(r1).zzxy,-((r3).yyzw));r3.yzw=nativeValue50.yzw;
vec4 nativeValue51=fma((r3).xxxx,(r1).xyzx,(r3).yzwy);r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r1).wwww,(r2).xzzx,(r1).xyzx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r1).xyzx)+((v1).xyzx);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r1).yyyy)*((C_cb1[1]).xxyz);r3.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((C_cb1[0]).xyxz,(r1).xxxx,(r3).yzyw);r1.xyw=nativeValue55.xyw;
vec4 nativeValue56=fma((C_cb1[2]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r1).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((C_cb12[0]).xyzw,(r1).xxxx,(r4).xyzw);r4.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((C_cb12[2]).xyzw,(r1).zzzz,(r4).xyzw);r4.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r4).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=(r1).wwww;o0.w=nativeValue63.w;
vec4 nativeValue64=fma((v4).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue64.xy;
vec4 nativeValue65=((r0).yzwy)*((r3).xxxx);r4.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).zwyy)*(-((r2).zxzx));r5.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma(-((r0).wyzw),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=-((r5).wwww);r6.w=nativeValue68.w;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue69.w;
vec4 nativeValue70=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r2).zzxz)*((r4).yyzx);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma((r2).zzzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue77.xyz;
vec4 nativeValue78=(v2).yyyy;o1.w=nativeValue78.w;
vec4 nativeValue79=uintBitsToFloat(uvec4(lessThan((v2).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue79.y;
vec4 nativeValue80=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue80.x;
vec4 nativeValue81=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o3.xyzw=nativeValue81.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyz=(Attribute_POSITION0).xyz;v4.xy=(Attribute_POSITION1).xy;v5.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD3.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;gl_Position=vec4(o3.x,-o3.y,2.0*o3.z-o3.w,o3.w);}
