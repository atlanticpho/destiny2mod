package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.*;
import java.io.IOException;
import java.util.*;
/** All five original D860 light/screen/flare definitions. Registration alone
 * never enables a partial Fists skill or creates an effect. */
final class NativeFistsDisplaySources {
 static final String RESOURCE="destiny2mod:native_skills/arc/fists_complete_display/catalog.json";
 static final String SHA256="0bea446b1b215156ac076e27fcd21a194ba235c03d19850e07573436fe4dc723";
 static final String AUXILIARY="arc_fists_complete_display_auxiliary";
 static final int SEQUENCE=0x80C3D860;
 static final Set<Integer> WORKS=Set.of(9,10,18,23,24);
 static void install(NativeSolarSourceAssets assets)throws IOException{

  // Must run before the shared frame consumers collect their definitions.
  NativeSolarWarlockMeleeAuxiliary.installAdditional(assets,AUXILIARY);
 }
 static JsonObject flare(NativeSolarSourceAssets assets)throws IOException{
  for(var value:assets.parameter(AUXILIARY).getAsJsonArray("works")){var r=value.getAsJsonObject();if(r.get("work").getAsInt()==18)return r;}
  throw new IOException("Original Fists Work18 flare is absent");
 }
 private NativeFistsDisplaySources(){}
}
