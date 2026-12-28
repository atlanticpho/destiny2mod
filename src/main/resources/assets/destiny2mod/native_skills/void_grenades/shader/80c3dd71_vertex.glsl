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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue10=fma(-((r0).zzzz),uintBitsToFloat(uvec4(0x3fffffeeu,0x3fffffeeu,0x3fffffeeu,0x3fffffeeu)),uintBitsToFloat(uvec4(0xbeaaaa9fu,0xbeaaaa9fu,0xbeaaaa9fu,0xbeaaaa9fu)));r0.w=nativeValue10.w;
vec4 nativeValue11=(-((r0).zzzz))+((C_cb0[108]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),(r0).wwww);r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(sourceMin((r0).yyyy,(r0).xxxx));r0.x=nativeValue15.x;
vec4 nativeValue16=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((C_cb0[13]).xxxx);r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*((C_cb0[122]).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue19.y;
vec4 nativeValue20=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue20.x;
vec4 nativeValue21=(r0).xxxx;o0.z=nativeValue21.z;
vec4 nativeValue22=(C_cb1[1]).zzzz;r1.z=nativeValue22.z;
vec4 nativeValue23=(C_cb1[2]).zzzz;r1.x=nativeValue23.x;
vec4 nativeValue24=(C_cb1[0]).zzzz;r1.y=nativeValue24.y;
vec4 nativeValue25=((r1).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x00000000u,0x3f3504f3u)));r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=fma((r1).zzxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f3504f3u,0x3f3504f3u)),-((r0).yyzw));r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue27.x;
vec4 nativeValue28=inversesqrt((r1).xxxx);r1.y=nativeValue28.y;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).xxxx))*0xffffffffu);r1.x=nativeValue29.x;
vec4 nativeValue30=((r0).yyzw)*((r1).yyyy);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=(C_cb1[0]).yyyy;r2.x=nativeValue31.x;
vec4 nativeValue32=(C_cb1[1]).yyyy;r2.y=nativeValue32.y;
vec4 nativeValue33=(C_cb1[2]).yyyy;r2.z=nativeValue33.z;
vec4 nativeValue34=mix((r2).xxyz,(r0).yyzw,notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).zwyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x3f3504f3u,0x00000000u)));r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r0).wyzw,uintBitsToFloat(uvec4(0x3f3504f3u,0x00000000u,0x3f3504f3u,0x00000000u)),-((r1).xyzx));r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((v4).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r2).xyzx)*((v2).yyyy);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r0).yzwy)*((r2).yyyy);r3.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).yyzw)*((v6).yyyy);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((v6).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x3f3504f3u,0x3f3504f3u,0x00000000u)),(r0).yyzw);r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((v6).zzzz,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r2).xxxx,uintBitsToFloat(uvec4(0x3f3504f3u,0x3f3504f3u,0x00000000u,0x00000000u)),(r3).xyxz);r2.xyw=nativeValue43.xyw;
vec4 nativeValue44=fma((r2).zzzz,(r1).xyzx,(r2).xywx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue45.w;
vec4 nativeAngle46=(r1).wwww;
vec4 nativeValue46=sin(nativeAngle46);r2.x=nativeValue46.x;
vec4 nativeValue47=cos(nativeAngle46);r3.x=nativeValue47.x;
vec4 nativeValue48=((r1).xyzx)*((r3).xxxx);r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue49.w;
vec4 nativeValue50=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r1).yzxx)*(-((r2).zxzx));r5.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma(-((r1).zxyz),-((r2).zzxz),(r5).xyzx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=-((r5).wwww);r1.w=nativeValue53.w;
vec4 nativeValue54=((r4).xyzw)+((r1).xyzw);r1.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r1).yyzx)*((r2).zzxz);r3.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r2).zzzx,(r1).zzxy,-((r3).yyzw));r3.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((r3).xxxx,(r1).xyzx,(r3).yzwy);r1.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r1).wwww,(r2).xzzx,(r1).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r1).xyzx)+((v1).xyzx);r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r1).yyyy)*((C_cb1[1]).xxyz);r3.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((C_cb1[0]).xyxz,(r1).xxxx,(r3).yzyw);r1.xyw=nativeValue61.xyw;
vec4 nativeValue62=fma((C_cb1[2]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r1).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((C_cb12[0]).xyzw,(r1).xxxx,(r4).xyzw);r4.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((C_cb12[2]).xyzw,(r1).zzzz,(r4).xyzw);r4.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r4).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(r1).wwww;o0.w=nativeValue69.w;
vec4 nativeValue70=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue70.xy;
vec4 nativeValue71=((r0).yzwy)*((r3).xxxx);r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r0).zwyy)*(-((r2).zxzx));r5.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma(-((r0).wyzw),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=-((r5).wwww);r6.w=nativeValue74.w;
vec4 nativeValue75=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue75.w;
vec4 nativeValue76=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r2).zzxz)*((r4).yyzx);r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=fma((r2).zzzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue83.xyz;
vec4 nativeValue84=(v2).yzwy;o3.xyz=nativeValue84.xyz;
vec4 nativeValue85=((v2).zzzz)+((v2).wwww);r0.y=nativeValue85.y;
vec4 nativeValue86=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue86.xy;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue87.x;
vec4 nativeValue88=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue88.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyz=o3.xyz;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
