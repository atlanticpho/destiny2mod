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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12,out vec4 o13,out vec4 o14,out vec4 o15){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v5).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v5).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v5).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)),uintBitsToFloat(uvec4(0xbfc00000u,0xbfc00000u,0xbfc00000u,0xbfc00000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[13]).zzzz);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*((C_cb0[129]).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v4).wwww))*0xffffffffu);r0.y=nativeValue12.y;
vec4 nativeValue13=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue13.x;
vec4 nativeValue14=(r0).xxxx;o0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue16.w;
vec4 nativeValue17=fma((v11).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=((r0).yyzw)*((v7).wwww);r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=((v5).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue19.x;
vec4 nativeAngle20=(r2).xxxx;
vec4 nativeValue20=sin(nativeAngle20);r2.x=nativeValue20.x;
vec4 nativeValue21=cos(nativeAngle20);r3.x=nativeValue21.x;
vec4 nativeValue22=((r0).yzwy)*((r3).xxxx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).zwyy)*(-((r2).zxzx));r4.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma(-((r0).wyzw),-((r2).zzxz),(r4).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=-((r4).wwww);r5.w=nativeValue26.w;
vec4 nativeValue27=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=((r1).yyzx)*((r2).zzxz);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=fma((r2).zzzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=fma((r3).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=fma((r1).wwww,(r2).xxzz,(r0).yyzw);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r0).yyzw)+((v5).xxyz);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((C_cb1[2]).xxyz,(r0).wwww,(r1).xxyz);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r0).zzzz)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=fma((C_cb12[0]).xyzw,(r0).yyyy,(r1).xyzw);r1.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=fma((C_cb12[2]).xyzw,(r0).wwww,(r1).xyzw);r1.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=(r1).wwww;o0.w=nativeValue42.w;
vec4 nativeValue43=fma((v12).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue43.xy;
vec4 nativeValue44=(v13).xyzx;r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue45.w;
vec4 nativeValue46=(-((r2).zxzx))*((v13).yzxx);r5.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma(-((v13).zxyz),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=-((r5).wwww);r6.w=nativeValue48.w;
vec4 nativeValue49=fma((r3).xxxx,(r4).xyzw,(r6).xyzw);r4.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r2).zzxz)*((r4).yyzx);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=fma((r2).zzzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue56.xyz;
vec4 nativeValue57=(v0).xyzw;o3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=(v1).xyzw;o4.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=(v2).xyzw;o5.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=(v3).xyzw;o6.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=(v6).xyzx;o7.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.w=nativeValue62.w;
vec4 nativeValue63=(v7).xyzx;o8.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.w=nativeValue64.w;
vec4 nativeValue65=(v8).xyzw;o9.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(v9).xyzw;o10.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o11.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o12.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o13.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=(v7).wwww;o14.x=nativeValue70.x;
vec4 nativeValue71=(v10).xxyx;o14.yz=nativeValue71.yz;
vec4 nativeValue72=uintBitsToFloat(uvec4(lessThan((v10).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue72.y;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue73.x;
vec4 nativeValue74=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o15.xyzw=nativeValue74.xyzw;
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
in vec4 Attribute_TEXCOORD8;
in vec4 Attribute_TEXCOORD9;
in vec4 Attribute_TEXCOORD10;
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
out vec4 Native_TEXCOORD10;
out vec4 Native_TEXCOORD11;
out vec4 Native_TEXCOORD12;
out vec4 Native_TEXCOORD13;
out vec4 Native_TEXCOORD14;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;vec4 o13;vec4 o14;vec4 o15;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v10.xyzw=(Attribute_TEXCOORD10).xyzw;v11.xyz=(Attribute_POSITION0).xyz;v12.xy=(Attribute_POSITION1).xy;v13.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12,o13,o14,o15);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyzw=o10.xyzw;Native_TEXCOORD11.xyzw=o11.xyzw;Native_TEXCOORD12.xyzw=o12.xyzw;Native_TEXCOORD13.xyzw=o13.xyzw;Native_TEXCOORD14.xyz=o14.xyz;gl_Position=vec4(o15.x,-o15.y,2.0*o15.z-o15.w,o15.w);}
