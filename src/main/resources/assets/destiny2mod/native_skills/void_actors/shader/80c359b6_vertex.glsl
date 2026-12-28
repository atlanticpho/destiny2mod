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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((v2).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.y=nativeValue7.y;
vec4 nativeValue8=fract((r0).yyyy);r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).yyyy)*((C_cb0[102]).xxxx);r0.z=nativeValue9.z;
vec4 nativeValue10=(-((r0).yyyy))+((C_cb0[108]).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue11.y;
vec4 nativeValue12=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.y=nativeValue12.y;
vec4 nativeValue13=fma(-((r0).zzzz),(C_cb0[112]).xxxx,(C_cb0[112]).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=sourceSat(fma((r0).xxxx,(C_cb0[112]).xxxx,(r0).zzzz));r0.x=nativeValue14.x;
vec4 nativeValue15=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=((r0).xxxx)*((C_cb0[9]).yyyy);r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((C_cb0[118]).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue18.y;
vec4 nativeValue19=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue19.x;
vec4 nativeValue20=(r0).xxxx;o0.z=nativeValue20.z;
vec4 nativeValue21=(C_cb1[1]).zzzz;r1.z=nativeValue21.z;
vec4 nativeValue22=(C_cb1[2]).zzzz;r1.x=nativeValue22.x;
vec4 nativeValue23=(C_cb1[0]).zzzz;r1.y=nativeValue23.y;
vec4 nativeValue24=((r1).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x00000000u,0x3f3504f3u)));r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=fma((r1).zzxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f3504f3u,0x3f3504f3u)),-((r0).yyzw));r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue26.x;
vec4 nativeValue27=inversesqrt((r1).xxxx);r1.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).xxxx))*0xffffffffu);r1.x=nativeValue28.x;
vec4 nativeValue29=((r0).yyzw)*((r1).yyyy);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=(C_cb1[0]).yyyy;r2.x=nativeValue30.x;
vec4 nativeValue31=(C_cb1[1]).yyyy;r2.y=nativeValue31.y;
vec4 nativeValue32=(C_cb1[2]).yyyy;r2.z=nativeValue32.z;
vec4 nativeValue33=mix((r2).xxyz,(r0).yyzw,notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).zwyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x3f3504f3u,0x00000000u)));r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r0).wyzw,uintBitsToFloat(uvec4(0x3f3504f3u,0x00000000u,0x3f3504f3u,0x00000000u)),-((r1).xyzx));r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((v4).yzxx,(C_cb1[4]).yzxx,(C_cb1[5]).yzxx);r2.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r2).xyzw)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f10d0c3u,0x00000000u)));r2.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=fma((r2).xxxx,(r0).yyzw,(r2).zzzw);r2.xzw=nativeValue38.xzw;
vec4 nativeValue39=fma((r2).yyyy,(r1).xyzx,(r2).xzwx);r2.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).yyzw)*((v6).yyyy);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((v6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x3f3504f3u,0x00000000u)),(r0).yyzw);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((v6).zzzz,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((v2).wwww,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v1).wwww);r1.x=nativeValue43.x;
vec4 nativeValue44=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue44.x;
vec4 nativeAngle45=(r1).xxxx;
vec4 nativeValue45=sin(nativeAngle45);r1.x=nativeValue45.x;
vec4 nativeValue46=cos(nativeAngle45);r3.x=nativeValue46.x;
vec4 nativeValue47=((r2).xyzx)*((r3).xxxx);r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue48.w;
vec4 nativeValue49=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=(-((r1).zxzx))*((r2).yzxx);r5.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma(-((r2).zxyz),-((r1).zzxz),(r5).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=-((r5).wwww);r2.w=nativeValue52.w;
vec4 nativeValue53=((r4).xyzw)+((r2).xyzw);r2.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r1).zzxz)*((r2).yyzx);r3.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r1).zzzx,(r2).zzxy,-((r3).yyzw));r3.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r3).xxxx,(r2).xyzx,(r3).yzwy);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r2).wwww,(r1).xzzx,(r2).xyzx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r2).xyzx)+((v1).xyzx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r2).yyyy)*((C_cb1[1]).xxyz);r3.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((C_cb1[0]).xyxz,(r2).xxxx,(r3).yzyw);r2.xyw=nativeValue60.xyw;
vec4 nativeValue61=fma((C_cb1[2]).xyzx,(r2).zzzz,(r2).xywx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).xyzx)+((C_cb1[3]).xyzx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r2).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((C_cb12[0]).xyzw,(r2).xxxx,(r4).xyzw);r4.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((C_cb12[2]).xyzw,(r2).zzzz,(r4).xyzw);r4.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(-((r2).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r4).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=(r2).wwww;o0.w=nativeValue68.w;
vec4 nativeValue69=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue69.xy;
vec4 nativeValue70=((r0).yzwy)*((r3).xxxx);r4.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r0).zwyy)*(-((r1).zxzx));r5.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma(-((r0).wyzw),-((r1).zzxz),(r5).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=-((r5).wwww);r6.w=nativeValue73.w;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue74.w;
vec4 nativeValue75=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r1).zzxz)*((r4).yyzx);r0.yzw=nativeValue76.yzw;
vec4 nativeValue77=fma((r1).zzzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((r4).wwww,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb1[2]).xyzx,(r0).wwww,(r1).xyzx);o1.xyz=nativeValue82.xyz;
vec4 nativeValue83=(v2).yzyy;o3.xy=nativeValue83.xy;
vec4 nativeValue84=((v2).yyyy)+((v2).zzzz);r0.y=nativeValue84.y;
vec4 nativeValue85=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue85.xy;
vec4 nativeValue86=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue86.x;
vec4 nativeValue87=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue87.xyzw;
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
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xy=o3.xy;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
