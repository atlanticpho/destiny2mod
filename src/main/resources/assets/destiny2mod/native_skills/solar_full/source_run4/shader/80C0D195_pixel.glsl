#version 430
uniform vec4 C_cb0[10];
uniform sampler2D C_t1_s2;
uniform sampler2D C_t2_s3;
uniform sampler2D C_t0_s1;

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

void d2SourcePixel(vec4 v0,out vec4 o0,out vec4 o1){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12,r13,r14,r15;
vec4 nativeValue0=-((C_cb0[1]).zwzw);r0.xyw=nativeValue0.xyw;
vec4 nativeValue1=fma((v0).xyxx,(C_cb0[1]).zwzz,(r0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=texture(C_t1_s2,((r0).xyxx).xy).xyzw;r1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r2.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=((v0).xyxx)*((C_cb0[1]).zwzz);r0.xy=nativeValue5.xy;
vec4 nativeValue6=texture(C_t2_s3,((r0).xyxx).xy).zwxy;r2.zw=nativeValue6.zw;
vec4 nativeValue7=((r2).wwzz)/((r2).yyxx);r4.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=((r4).xyzw)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceSat(fma(abs((r4).xyzw),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=(-((r4).xyzw))+(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x3f800000u,0x40000000u)));r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=texture(C_t1_s2,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=fma((r4).zzzz,(r1).xyzw,(r5).xyzw);r1.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=fma((C_cb0[1]).zwzw,uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x3f800000u,0xbf800000u)),(r0).xyxy);r6.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r7.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=texture(C_t2_s3,((r6).xyxx).xy).xyzw;r0.xy=nativeValue15.xy;
vec4 nativeValue16=((r2).wzww)/((r0).yxyy);r0.xy=nativeValue16.xy;
vec4 nativeValue17=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue17.xy;
vec4 nativeValue18=sourceSat(fma(abs((r0).xyxx),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u))));r0.xy=nativeValue18.xy;
vec4 nativeValue19=(-((r0).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue19.xy;
vec4 nativeValue20=texture(C_t1_s2,((r6).xyxx).xy).xyzw;r8.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=fma((r0).yyyy,(r8).xyzw,(r1).xyzw);r1.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=texture(C_t2_s3,((r6).zwzz).xy).xyzw;r2.xy=nativeValue22.xy;
vec4 nativeValue23=((r2).wzww)/((r2).yxyy);r2.xy=nativeValue23.xy;
vec4 nativeValue24=((r2).xyxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r2.xy=nativeValue24.xy;
vec4 nativeValue25=sourceSat(fma(abs((r2).xyxx),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u))));r2.xy=nativeValue25.xy;
vec4 nativeValue26=(-((r2).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r2.xy=nativeValue26.xy;
vec4 nativeValue27=texture(C_t1_s2,((r6).zwzz).xy).xyzw;r8.xyzw=nativeValue27.xyzw;
vec4 nativeValue28=fma((r2).yyyy,(r8).xyzw,(r1).xyzw);r1.xyzw=nativeValue28.xyzw;
vec4 nativeValue29=fma((v0).xyxx,(C_cb0[1]).zwzz,(C_cb0[1]).zwzz);r8.xy=nativeValue29.xy;
vec4 nativeValue30=texture(C_t1_s2,((r8).xyxx).xy).xyzw;r9.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=texture(C_t2_s3,((r8).xyxx).xy).zwxy;r8.zw=nativeValue31.zw;
vec4 nativeValue32=texture(C_t0_s1,((r8).xyxx).xy).xyzw;r10.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r2).wzww)/((r8).wzww);r8.xy=nativeValue33.xy;
vec4 nativeValue34=((r8).xyxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r8.xy=nativeValue34.xy;
vec4 nativeValue35=sourceSat(fma(abs((r8).xyxx),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u))));r8.xy=nativeValue35.xy;
vec4 nativeValue36=(-((r8).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r8.xy=nativeValue36.xy;
vec4 nativeValue37=fma((r8).yyyy,(r9).xyzw,(r1).xyzw);r1.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.z=nativeValue38.z;
vec4 nativeValue39=fma((v0).xxxy,(C_cb0[1]).zzzw,(r0).zzzw);r0.zw=nativeValue39.zw;
vec4 nativeValue40=texture(C_t1_s2,((r0).zwzz).xy).xyzw;r9.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=texture(C_t2_s3,((r0).zwzz).xy).zwxy;r8.zw=nativeValue41.zw;
vec4 nativeValue42=texture(C_t0_s1,((r0).zwzz).xy).xyzw;r11.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=((r2).wwwz)/((r8).wwwz);r0.zw=nativeValue43.zw;
vec4 nativeValue44=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0xbf800000u)));r0.zw=nativeValue44.zw;
vec4 nativeValue45=sourceSat(fma(abs((r0).zzzw),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u))));r0.zw=nativeValue45.zw;
vec4 nativeValue46=(-((r0).zzzw))+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue46.zw;
vec4 nativeValue47=fma((r0).wwww,(r9).xyzw,(r1).xyzw);r1.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r9.xw=nativeValue48.xw;
vec4 nativeValue49=(C_cb0[1]).wwzw;r9.yz=nativeValue49.yz;
vec4 nativeValue50=fma((v0).xyxy,(C_cb0[1]).zwzw,(r9).xyzw);r9.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=texture(C_t1_s2,((r9).xyxx).xy).xyzw;r12.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=texture(C_t2_s3,((r9).xyxx).xy).zwxy;r8.zw=nativeValue52.zw;
vec4 nativeValue53=((r2).wwwz)/((r8).wwwz);r8.zw=nativeValue53.zw;
vec4 nativeValue54=((r8).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0xbf800000u)));r8.zw=nativeValue54.zw;
vec4 nativeValue55=sourceSat(fma(abs((r8).zzzw),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u))));r8.zw=nativeValue55.zw;
vec4 nativeValue56=(-((r8).zzzw))+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r8.zw=nativeValue56.zw;
vec4 nativeValue57=fma((r8).wwww,(r12).xyzw,(r1).xyzw);r1.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=texture(C_t1_s2,((r9).zwzz).xy).xyzw;r12.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=texture(C_t2_s3,((r9).zwzz).xy).xyzw;r13.xy=nativeValue59.xy;
vec4 nativeValue60=((r2).wzww)/((r13).yxyy);r13.xy=nativeValue60.xy;
vec4 nativeValue61=((r13).xyxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r13.xy=nativeValue61.xy;
vec4 nativeValue62=sourceSat(fma(abs((r13).xyxx),uintBitsToFloat(uvec4(0x41f00000u,0x41f00000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u))));r13.xy=nativeValue62.xy;
vec4 nativeValue63=(-((r13).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r13.xy=nativeValue63.xy;
vec4 nativeValue64=fma((r13).yyyy,(r12).xyzw,(r1).xyzw);r1.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=-((C_cb0[1]).zzzz);r12.x=nativeValue65.x;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.y=nativeValue66.y;
vec4 nativeValue67=fma((v0).xyxx,(C_cb0[1]).zwzz,(r12).xyxx);r12.xy=nativeValue67.xy;
vec4 nativeValue68=texture(C_t1_s2,((r12).xyxx).xy).xyzw;r14.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=texture(C_t2_s3,((r12).xyxx).xy).zwxy;r12.zw=nativeValue69.zw;
vec4 nativeValue70=texture(C_t0_s1,((r12).xyxx).xy).xyzw;r15.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r2).wwwz)/((r12).wwwz);r2.zw=nativeValue71.zw;
vec4 nativeValue72=((r2).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf800000u,0xbf800000u)));r2.zw=nativeValue72.zw;
vec4 nativeValue73=sourceSat(fma(abs((r2).zzzw),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41f00000u,0x41f00000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u))));r2.zw=nativeValue73.zw;
vec4 nativeValue74=(-((r2).zzzw))+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r2.zw=nativeValue74.zw;
vec4 nativeValue75=fma((r2).wwww,(r14).xyzw,(r1).xyzw);r1.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r0).xxyx)+((r4).yywy);r4.yz=nativeValue76.yz;
vec4 nativeValue77=fma((r4).xxxx,(r3).xyzw,(r7).xyzw);r3.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r2).xyxx)+((r4).yzyy);r4.xy=nativeValue78.xy;
vec4 nativeValue79=((r8).xyxx)+((r4).xyxx);r4.xy=nativeValue79.xy;
vec4 nativeValue80=((r0).zzzw)+((r4).xxxy);r0.yw=nativeValue80.yw;
vec4 nativeValue81=((r8).zzzw)+((r0).yyyw);r0.yw=nativeValue81.yw;
vec4 nativeValue82=((r13).xxxy)+((r0).yyyw);r0.yw=nativeValue82.yw;
vec4 nativeValue83=((r2).zzzw)+((r0).yyyw);r0.yw=nativeValue83.yw;
vec4 nativeValue84=((r1).xyzw)/((r0).wwww);r1.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x3f80240bu,0x3f80240bu,0x3f80240bu,0x3f80240bu))));r1.w=nativeValue85.w;
vec4 nativeValue86=uintBitsToFloat(uvec4(notEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[9]).xxxx))*0xffffffffu);r0.w=nativeValue86.w;
vec4 nativeValue87=mix((r5).xyzw,(r1).xyzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));o0.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=texture(C_t0_s1,((r6).xyxx).xy).xyzw;r1.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=texture(C_t0_s1,((r6).zwzz).xy).xyzw;r4.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((r0).xxxx,(r1).xyzw,(r3).xyzw);r1.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((r2).xxxx,(r4).xyzw,(r1).xyzw);r1.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((r8).xxxx,(r10).xyzw,(r1).xyzw);r1.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((r0).zzzz,(r11).xyzw,(r1).xyzw);r1.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=texture(C_t0_s1,((r9).xyxx).xy).xyzw;r3.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=texture(C_t0_s1,((r9).zwzz).xy).xyzw;r4.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=fma((r8).zzzz,(r3).xyzw,(r1).xyzw);r1.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma((r13).xxxx,(r4).xyzw,(r1).xyzw);r1.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((r2).zzzz,(r15).xyzw,(r1).xyzw);r1.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r1).xyzw)/((r0).yyyy);r1.xyzw=nativeValue99.xyzw;
vec4 nativeValue100=sourceSat(((r1).wwww)*(uintBitsToFloat(uvec4(0x3f80240bu,0x3f80240bu,0x3f80240bu,0x3f80240bu))));r1.w=nativeValue100.w;
vec4 nativeValue101=mix((r7).xyzw,(r1).xyzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));o1.xyzw=nativeValue101.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
