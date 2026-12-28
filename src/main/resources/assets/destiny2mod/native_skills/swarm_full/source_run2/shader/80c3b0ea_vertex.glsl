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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[128]).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue11.y;
vec4 nativeValue12=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue12.x;
vec4 nativeValue13=(r0).xxxx;o0.z=nativeValue13.z;
vec4 nativeValue14=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue14.w;
vec4 nativeValue15=(C_cb1[0]).yyyy;r2.z=nativeValue15.z;
vec4 nativeValue16=(C_cb1[1]).yyyy;r2.x=nativeValue16.x;
vec4 nativeValue17=(C_cb1[2]).yyyy;r2.y=nativeValue17.y;
vec4 nativeValue18=(C_cb1[1]).zzzz;r3.y=nativeValue18.y;
vec4 nativeValue19=(C_cb1[2]).zzzz;r3.z=nativeValue19.z;
vec4 nativeValue20=(C_cb1[0]).zzzz;r3.x=nativeValue20.x;
vec4 nativeValue21=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[0]).xyzx).xyz));r4.y=nativeValue21.y;
vec4 nativeValue22=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[1]).xyzx).xyz));r4.z=nativeValue22.z;
vec4 nativeValue23=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[2]).xyzx).xyz));r4.x=nativeValue23.x;
vec4 nativeValue24=((r3).xxyz)*((r4).xxyz);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=fma((r3).zzxy,(r4).yyzx,-((r0).yyzw));r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r2.w=nativeValue26.w;
vec4 nativeValue27=inversesqrt((r2).wwww);r3.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r2).wwww))*0xffffffffu);r2.w=nativeValue28.w;
vec4 nativeValue29=((r0).yyzw)*((r3).xxxx);r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=mix((r2).xxyz,(r0).yyzw,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r0).yzwy)*((r4).xyzx);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r4).zxyz,(r0).zwyz,-((r2).xyzx));r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=(r4).yyyy;r3.x=nativeValue33.x;
vec4 nativeValue34=(r4).zzzz;r5.x=nativeValue34.x;
vec4 nativeValue35=(r2).xxxx;r3.z=nativeValue35.z;
vec4 nativeValue36=(r0).wwww;r3.y=nativeValue36.y;
vec4 nativeValue37=fma((v4).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r6).xyzx)*((v2).yyyy);r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=vec4(dot(((r6).xyzx).xyz,((r3).xyzx).xyz));r7.x=nativeValue39.x;
vec4 nativeValue40=vec4(dot(((v6).xyzx).xyz,((r3).xyzx).xyz));r3.x=nativeValue40.x;
vec4 nativeValue41=(r0).yyyy;r5.y=nativeValue41.y;
vec4 nativeValue42=(r0).zzzz;r4.y=nativeValue42.y;
vec4 nativeValue43=(r2).yyyy;r5.z=nativeValue43.z;
vec4 nativeValue44=(r2).zzzz;r4.z=nativeValue44.z;
vec4 nativeValue45=vec4(dot(((r6).xyzx).xyz,((r5).xyzx).xyz));r7.y=nativeValue45.y;
vec4 nativeValue46=vec4(dot(((v6).xyzx).xyz,((r5).xyzx).xyz));r3.y=nativeValue46.y;
vec4 nativeValue47=vec4(dot(((r6).xyzx).xyz,((r4).xyzx).xyz));r7.z=nativeValue47.z;
vec4 nativeValue48=vec4(dot(((v6).xyzx).xyz,((r4).xyzx).xyz));r3.z=nativeValue48.z;
vec4 nativeValue49=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue49.y;
vec4 nativeAngle50=(r0).yyyy;
vec4 nativeValue50=sin(nativeAngle50);r2.x=nativeValue50.x;
vec4 nativeValue51=cos(nativeAngle50);r4.x=nativeValue51.x;
vec4 nativeValue52=((r7).xyzx)*((r4).xxxx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=(-((r0).wywy))*((r7).yzxx);r2.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma(-((r7).zxyz),-((r0).wwyw),(r2).xyzx);r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=-((r2).wwww);r5.w=nativeValue56.w;
vec4 nativeValue57=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r0).wyww)*((r1).yzxy);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r0).wwyw,(r1).zxyz,-((r2).xyzx));r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r4).xxxx,(r1).xyzx,(r2).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r1).wwww,(r0).ywwy,(r1).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r1).xyzx)+((v1).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r1).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((C_cb1[0]).xyxz,(r1).xxxx,(r2).xyxz);r1.xyw=nativeValue64.xyw;
vec4 nativeValue65=fma((C_cb1[2]).xyzx,(r1).zzzz,(r1).xywx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r1).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((C_cb12[0]).xyzw,(r1).xxxx,(r2).xyzw);r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((C_cb12[2]).xyzw,(r1).zzzz,(r2).xyzw);r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=(r1).wwww;o0.w=nativeValue72.w;
vec4 nativeValue73=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue73.xy;
vec4 nativeValue74=(-((r0).wywy))*((r3).yzxx);r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma(-((r3).zxyz),-((r0).wwyw),(r2).xyzx);r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r3).xyzx)*((r4).xxxx);r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=-((r2).wwww);r5.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue78.w;
vec4 nativeValue79=((r3).xyzw)+((r5).xyzw);r2.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r0).wyww)*((r2).yzxy);r3.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r0).wwyw,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r4).xxxx,(r2).xyzx,(r3).xyzx);r2.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r2).wwww,(r0).yyzw,(r2).xxyz);r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue86.xyz;
vec4 nativeValue87=(v2).yzwy;o3.xyz=nativeValue87.xyz;
vec4 nativeValue88=(v3).xxxx;o3.w=nativeValue88.w;
vec4 nativeValue89=((v2).zzzz)+((v2).wwww);r0.y=nativeValue89.y;
vec4 nativeValue90=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue90.xy;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue91.x;
vec4 nativeValue92=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue92.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
