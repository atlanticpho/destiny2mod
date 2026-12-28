package com.atlanticpho.destiny2mod.client.render;
import com.google.gson.JsonObject;

/** The installer owns the timeline copy. Filter unavailable edges before building its plan. */
final class NativeBurningMaulSelection {
 static JsonObject visibleTimeline(JsonObject source){
  // G14/G18 retain the original signed6F0 mode. G21 now consumes the own
  // W41-43 with the explicit paid remaining-fraction bridge; G22 is unchanged.
  boolean mode2=NativeBurningMaulMode2Inputs.admits(41);
  for(var row:source.getAsJsonArray("groups")){
   var children=row.getAsJsonObject().getAsJsonArray("children");
   for(int i=children.size()-1;i>=0;i--){
    int packed=children.get(i).getAsInt();
    boolean withheld=(packed&255)==0 && switch(packed>>>16){
     case 3,19,20,23,24,25,26 -> true;
     case 21 -> !mode2;
     default -> false;
    };
    if(withheld||packed==(38<<16|1))children.remove(i);
   }
  }
  return source;
 }
 private NativeBurningMaulSelection(){}
}
