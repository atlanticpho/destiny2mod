#version 430
uniform vec4 C_cb0[11];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[6];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[10]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xyzw=nativeValue5.xyzw;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o0.xyz=nativeValue7.xyz;
vec4 nativeValue8=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyz=nativeValue8.xyz;
}else{
vec4 nativeValue9=((v1).xxyz)+((C_cb9[4]).xxyz);r0.yzw=nativeValue9.yzw;
vec4 nativeValue10=((v2).yzxy)*((C_cb9[5]).zxyz);r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=fma((C_cb9[5]).yzxy,(v2).zxyz,-((r1).xyzx));r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((C_cb9[5]).xyzx).xyz,((v2).xyzx).xyz));r1.w=nativeValue12.w;
vec4 nativeValue13=-((r1).wwww);r2.w=nativeValue13.w;
vec4 nativeValue14=fma((C_cb9[5]).wwww,(v2).xyzx,(r1).xyzx);r2.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((v2).wwww,(C_cb9[5]).xyzw,(r2).xyzw);r1.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((v0).xyzx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0x00000000u)));r2.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r2).xyzx)*((v3).xyzx);r3.xyz=nativeValue17.xyz;
vec4 nativeValue18=(-((r1).yzxy))*((r3).zxyz);r4.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r3).yzxy,-((r1).zxyz),-((r4).xyzx));r4.xyz=nativeValue19.xyz;
vec4 nativeValue20=vec4(dot(((r3).xyzx).xyz,(-((r1).xyzx)).xyz));r2.w=nativeValue20.w;
vec4 nativeValue21=-((r2).wwww);r4.w=nativeValue21.w;
vec4 nativeValue22=((r1).wwww)*((r3).xyzx);r3.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue23.w;
vec4 nativeValue24=((r3).xyzw)+((r4).xyzw);r3.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r1).zxyz)*((r3).yzxy);r4.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r1).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((r1).wwww,(r3).xyzx,(r4).xyzx);r3.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r3).wwww,(r1).xyzx,(r3).xyzx);r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r0).yzwy)+((r3).xyzx);r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r3).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((C_cb12[0]).xyzw,(r3).xxxx,(r4).xyzw);r4.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((C_cb12[2]).xyzw,(r3).zzzz,(r4).xyzw);r4.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r4).xyzw)+((C_cb12[3]).xyzw);o7.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=(-((r3).xyzx))+((C_cb12[7]).xyzx);r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0xbf800000u)));r4.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=fma((r1).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3f800000u,0xbf800000u,0x3f800000u)),(r4).xyyy);r5.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r1).zxyz)*((r5).yzxy);r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r1).yzxy,(r5).zxyz,-((r6).xyzx));r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r1).wwww,(r5).xyzx,(r6).xyzx);r5.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r5).wwww,(r1).xyzx,(r5).xyzx);r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.w=nativeValue41.w;
vec4 nativeValue42=inversesqrt((r2).wwww);r2.w=nativeValue42.w;
vec4 nativeValue43=((r2).wwww)*((r5).xyzx);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r1).zxxy,uintBitsToFloat(uvec4(0x3f800000u,0x80000000u,0xbf800000u,0xbf800000u)),(r4).zwzz);r6.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r1).zxyz)*((r6).yzxy);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r1).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r1).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r6).wwww,(r1).xyzx,(r6).xyzx);r6.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r2.w=nativeValue49.w;
vec4 nativeValue50=inversesqrt((r2).wwww);r2.w=nativeValue50.w;
vec4 nativeValue51=((r2).wwww)*((r6).xyzx);r6.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r1).yxyz,uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x80000000u,0xbf800000u)),(r4).zzwz);r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r1).zxyz)*((r4).yzxy);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r1).yzxy,(r4).zxyz,-((r7).xyzx));r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r1).wwww,(r4).xyzx,(r7).xyzx);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r4).wwww,(r1).xyzx,(r4).xyzx);r1.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue57.w;
vec4 nativeValue58=inversesqrt((r1).wwww);r1.w=nativeValue58.w;
vec4 nativeValue59=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((v3).xyzx);r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=(-((r0).yzwy))+((C_cb12[7]).xyzx);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r7).xyzx).xyz,((r5).xyzx).xyz));r8.x=nativeValue62.x;
vec4 nativeValue63=vec4(dot(((r7).xyzx).xyz,((r6).xyzx).xyz));r8.y=nativeValue63.y;
vec4 nativeValue64=vec4(dot(((r7).xyzx).xyz,((r1).xyzx).xyz));r8.z=nativeValue64.z;
vec4 nativeValue65=((r4).xyzx)*((r8).xyzx);o1.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r2).xyzx)*(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0xbf800000u,0x00000000u)));o6.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((r3).xyzx).xyz,((C_cb12[6]).xyzx).xyz));o6.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(((v4).xxxx)/((v4).zzzz));r1.w=nativeValue68.w;
vec4 nativeValue69=fma((r1).wwww,uintBitsToFloat(uvec4(0xc67a102eu,0xc41b16e6u,0xbfaf340du,0x00000000u)),uintBitsToFloat(uvec4(0x44960b25u,0x430a95bdu,0x4086a412u,0x00000000u)));r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r1).wwww,uintBitsToFloat(uvec4(0xbbef2c73u,0xc1135685u,0xc089e11cu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f988388u,0x3fbc2835u,0x00000000u)));r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r1).wwww)*((r1).wwww);r2.w=nativeValue71.w;
vec4 nativeValue72=fma((r2).xyzx,(r2).wwww,(r3).xyzx);r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(greaterThanEqual((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3dfc9603u,0x3f800000u))))*0xffffffffu);r3.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r3).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))));r3.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r3).yzwy)+((r3).xyzx);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r3).xyzx)+(uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u)));r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r3.xyz=nativeValue77.xyz;
vec4 nativeValue78=fract((r3).xyzx);r3.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r2).xyzx)*((r3).xyzx);r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r2).xyxx)+((r2).xyxx);r2.xy=nativeValue80.xy;
vec4 nativeValue81=((r2).yyyy)+((r2).xxxx);r1.w=nativeValue81.w;
vec4 nativeValue82=sourceSat(fma((r2).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r1).wwww));r0.x=nativeValue82.x;
vec4 nativeValue83=(v3).xxxx;o2.w=nativeValue83.w;
vec4 nativeValue84=(r5).xyzx;o2.xyz=nativeValue84.xyz;
vec4 nativeValue85=(v3).yyyy;o3.w=nativeValue85.w;
vec4 nativeValue86=(r6).xyzx;o3.xyz=nativeValue86.xyz;
vec4 nativeValue87=(v3).zzzz;o4.w=nativeValue87.w;
vec4 nativeValue88=(r1).xyzx;o4.xyz=nativeValue88.xyz;
vec4 nativeValue89=(r0).yzwy;o0.xyz=nativeValue89.xyz;
}
vec4 nativeValue90=(r0).xxxx;o5.x=nativeValue90.x;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.yzw=nativeValue91.yzw;
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_NORMAL0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyz=(Attribute_POSITION0).xyz;v1.xyz=(Attribute_TEXCOORD0).xyz;v2.xyzw=(Attribute_NORMAL0).xyzw;v3.xyzw=(Attribute_TEXCOORD1).xyzw;v4.xyz=(Attribute_TEXCOORD2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyz=o0.xyz;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyzw=o2.xyzw;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
