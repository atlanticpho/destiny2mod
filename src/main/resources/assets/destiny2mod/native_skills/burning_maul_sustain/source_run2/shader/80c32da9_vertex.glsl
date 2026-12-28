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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v3).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v3).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v3).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=sqrt((r0).wwww);r1.x=nativeValue6.x;
vec4 nativeValue7=inversesqrt((r0).wwww);r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue9.w;
vec4 nativeValue10=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceSat(sourceMin((r0).wwww,(r1).xxxx));r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).wwww)*((C_cb0[11]).yyyy);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((C_cb0[119]).xxxx);r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r1.x=nativeValue14.x;
vec4 nativeValue15=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r0.w=nativeValue15.w;
vec4 nativeValue16=(r0).wwww;o0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue17.w;
vec4 nativeValue18=vec4(dot(((r0).xyzx).xyz,((C_cb1[0]).xyzx).xyz));r1.y=nativeValue18.y;
vec4 nativeValue19=vec4(dot(((r0).xyzx).xyz,((C_cb1[1]).xyzx).xyz));r1.z=nativeValue19.z;
vec4 nativeValue20=vec4(dot(((r0).xyzx).xyz,((C_cb1[2]).xyzx).xyz));r1.x=nativeValue20.x;
vec4 nativeValue21=(C_cb1[1]).zzzz;r0.y=nativeValue21.y;
vec4 nativeValue22=(C_cb1[2]).zzzz;r0.z=nativeValue22.z;
vec4 nativeValue23=(C_cb1[0]).zzzz;r0.x=nativeValue23.x;
vec4 nativeValue24=((r1).xyzx)*((r0).xyzx);r2.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r0).zxyz,(r1).yzxy,-((r2).xyzx));r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r1.w=nativeValue26.w;
vec4 nativeValue27=inversesqrt((r1).wwww);r2.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue28.w;
vec4 nativeValue29=((r0).xyzx)*((r2).xxxx);r0.xyz=nativeValue29.xyz;
vec4 nativeValue30=(C_cb1[0]).yyyy;r2.z=nativeValue30.z;
vec4 nativeValue31=(C_cb1[1]).yyyy;r2.x=nativeValue31.x;
vec4 nativeValue32=(C_cb1[2]).yyyy;r2.y=nativeValue32.y;
vec4 nativeValue33=mix((r2).xyzx,(r0).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).xyzx)*((r1).xyzx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r1).zxyz,(r0).yzxy,-((r2).xyzx));r2.xyz=nativeValue35.xyz;
vec4 nativeValue36=(r1).yyyy;r3.x=nativeValue36.x;
vec4 nativeValue37=(r1).zzzz;r4.x=nativeValue37.x;
vec4 nativeValue38=(r2).xxxx;r3.z=nativeValue38.z;
vec4 nativeValue39=(r0).zzzz;r3.y=nativeValue39.y;
vec4 nativeValue40=fma((v7).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3df5c28fu,0x3df5c28fu,0x3df5c28fu,0x00000000u)),uintBitsToFloat(uvec4(0x3e294467u,0xbbbe0dedu,0xbc8a71deu,0x00000000u)));r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r5).xyzx)*(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f4ccccdu,0x00000000u)));r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz));r6.x=nativeValue43.x;
vec4 nativeValue44=vec4(dot(((v9).xyzx).xyz,((r3).xyzx).xyz));r3.x=nativeValue44.x;
vec4 nativeValue45=(r0).xxxx;r4.y=nativeValue45.y;
vec4 nativeValue46=(r0).yyyy;r1.y=nativeValue46.y;
vec4 nativeValue47=(r2).yyyy;r4.z=nativeValue47.z;
vec4 nativeValue48=(r2).zzzz;r1.z=nativeValue48.z;
vec4 nativeValue49=vec4(dot(((r5).xyzx).xyz,((r4).xyzx).xyz));r6.y=nativeValue49.y;
vec4 nativeValue50=vec4(dot(((v9).xyzx).xyz,((r4).xyzx).xyz));r3.y=nativeValue50.y;
vec4 nativeValue51=vec4(dot(((r5).xyzx).xyz,((r1).xyzx).xyz));r6.z=nativeValue51.z;
vec4 nativeValue52=vec4(dot(((v9).xyzx).xyz,((r1).xyzx).xyz));r3.z=nativeValue52.z;
vec4 nativeValue53=((v3).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue53.x;
vec4 nativeAngle54=(r0).xxxx;
vec4 nativeValue54=sin(nativeAngle54);r0.x=nativeValue54.x;
vec4 nativeValue55=cos(nativeAngle54);r1.x=nativeValue55.x;
vec4 nativeValue56=((r6).xyzx)*((r1).xxxx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r0).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue57.xyz;
vec4 nativeValue58=(-((r0).zzyy))*((r6).yzxy);r4.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma(-((r6).zxyz),-((r0).yzzy),(r4).xyzx);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=-((r4).wwww);r5.w=nativeValue60.w;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue61.w;
vec4 nativeValue62=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r0).zzzy)*((r2).yyzx);r1.yzw=nativeValue63.yzw;
vec4 nativeValue64=fma((r0).yyzz,(r2).zzxy,-((r1).yyzw));r1.yzw=nativeValue64.yzw;
vec4 nativeValue65=fma((r1).xxxx,(r2).xxyz,(r1).yyzw);r1.yzw=nativeValue65.yzw;
vec4 nativeValue66=fma((r2).wwww,(r0).zzyz,(r1).yyzw);r1.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r1).yyzw)+((v3).xxyz);r1.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r1).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb1[0]).xyzx,(r1).yyyy,(r2).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((C_cb1[2]).xxyz,(r1).wwww,(r2).xxyz);r1.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r1).yyzw)+((C_cb1[3]).xxyz);r1.yzw=nativeValue71.yzw;
vec4 nativeValue72=((r1).zzzz)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=fma((C_cb12[0]).xyzw,(r1).yyyy,(r2).xyzw);r2.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((C_cb12[2]).xyzw,(r1).wwww,(r2).xyzw);r2.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=(-((r1).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r2).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=(r2).wwww;o0.w=nativeValue77.w;
vec4 nativeValue78=fma((v8).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue78.xy;
vec4 nativeValue79=(-((r0).zzyy))*((r3).yzxy);r4.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=fma(-((r3).zxyz),-((r0).yzzy),(r4).xyzx);r5.xyz=nativeValue80.xyz;
vec4 nativeValue81=((r3).xyzx)*((r1).xxxx);r3.xyz=nativeValue81.xyz;
vec4 nativeValue82=-((r4).wwww);r5.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue83.w;
vec4 nativeValue84=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r0).zzzy)*((r3).yyzx);r1.yzw=nativeValue85.yzw;
vec4 nativeValue86=fma((r0).yyzz,(r3).zzxy,-((r1).yyzw));r1.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((r1).xxxx,(r3).xyzx,(r1).yzwy);r1.xyz=nativeValue87.xyz;
vec4 nativeValue88=fma((r3).wwww,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((C_cb1[2]).xyzx,(r0).zzzz,(r1).xyzx);o1.xyz=nativeValue91.xyz;
vec4 nativeValue92=(v0).xyzw;o3.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=(v1).xyzw;o4.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=(v4).xyzw;o5.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=(v5).yzwy;o6.xyz=nativeValue95.xyz;
vec4 nativeValue96=(v6).xxxx;o6.w=nativeValue96.w;
vec4 nativeValue97=(v6).yzyy;o7.xy=nativeValue97.xy;
vec4 nativeValue98=uintBitsToFloat(uvec4(lessThan((v6).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue98.x;
vec4 nativeValue99=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).wwww)));r0.x=nativeValue99.x;
vec4 nativeValue100=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o8.xyzw=nativeValue100.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyz=(Attribute_POSITION0).xyz;v8.xy=(Attribute_POSITION1).xy;v9.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0,o1,o2,o3,o4,o5,o6,o7,o8);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xy=o7.xy;gl_Position=vec4(o8.x,-o8.y,2.0*o8.z-o8.w,o8.w);}
