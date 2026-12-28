import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.GunDisplay;
import com.google.gson.*;
import net.minecraft.resources.ResourceLocation;

/** Uses actual display deserialization, state selection, and atlas validation. */
public final class VerifyCrosshairs {
    static void check(boolean v, String reason) { if (!v) throw new AssertionError(reason); }
    public static void main(String[] args) throws Exception {
        var gson = new GsonBuilder().registerTypeAdapter(ResourceLocation.class,
                (JsonDeserializer<ResourceLocation>)(e,t,c)->ResourceLocation.parse(e.getAsString())).create();
        String layer = """
            {"texture":"destiny2_shared:by_content/fixture","texture_size":[128,128],
             "uv":[16,32,32,16],"size":[24,12],"color":[1,0.5,0,1]}
            """;
        var display = gson.fromJson("{\"crosshairs\":{\"hip\":{\"layers\":["+layer+"]},"
                +"\"sprint\":{\"layers\":["+layer+"]},\"ads\":{\"hide\":true}}}", GunDisplay.class);
        display.init();var set = display.getCrosshairs();
        check(set.select(false,0).layers.size()==1,"hip state");
        check(set.select(true,0)!=set.select(false,0),"separate sprint state");
        check(set.select(true,1).hide,"ADS takes priority during sprint transition");
        var hip=set.select(false,0).layers.getFirst();var sprint=set.select(true,0).layers.getFirst();
        check(hip.texture.equals(sprint.texture),"states share one texture resource");
        check(hip.texture.getPath().equals("textures/by_content/fixture.png"),"shared namespace resolution");
        check(hip.uv[0]==16 && hip.color[1]==.5f,"usage retains atlas crop and tint");
        check(gson.fromJson("{}",GunDisplay.class).getCrosshairs()==null,"legacy display remains optional");
        var partial=gson.fromJson("{\"crosshairs\":{\"ads\":{\"hide\":true}}}",GunDisplay.class);
        partial.init();check(partial.getCrosshairs().select(false,0)==null,"missing state keeps legacy fallback");
        try {
            var invalid=gson.fromJson("{\"crosshairs\":{\"hip\":{\"layers\":["+layer.replace("16,32,32,16","127,32,32,16")+"]}}}",GunDisplay.class);
            invalid.init();throw new AssertionError("out-of-atlas accepted");
        } catch (IllegalArgumentException expected) {}
        int materials=0;
        for(String path:args) {
            var exported=JsonParser.parseString(java.nio.file.Files.readString(java.nio.file.Path.of(path))).getAsJsonObject();
            check(!exported.get("placement_ready").getAsBoolean(),"material fragment is not a verified placement");
            for(var entry:exported.getAsJsonArray("materials")) {
                var fragment=entry.getAsJsonObject().deepCopy();
                var dimensions=fragment.getAsJsonArray("texture_size");
                fragment.add("uv",JsonParser.parseString("[0,0,"+dimensions.get(0)+","+dimensions.get(1)+"]"));
                fragment.add("size",JsonParser.parseString("[32,32]")); // explicit diagnostic placement
                String json="{\"crosshairs\":{\"ads\":{\"layers\":["+fragment+"]}}}";
                var nativeDisplay=gson.fromJson(json,GunDisplay.class);nativeDisplay.init();
                var layerMaterial=nativeDisplay.getCrosshairs().select(false,1).layers.getFirst().nativeMaterial;
                check(layerMaterial!=null,"actual exported fragment loaded by GunDisplay");
                check(layerMaterial.evaluate(.98f)[0]==0,"before source fade");
                check(Math.abs(layerMaterial.evaluate(.995f)[0]-.5f)<0.00001,"source spline midpoint");
                check(layerMaterial.evaluate(1)[0]==1,"fully aimed source control");
                try {
                    var invalid=gson.fromJson(json.replace("screen_space_sdr","guessed_native_visibility"),GunDisplay.class);
                    invalid.init();throw new AssertionError("unverified adapter accepted");
                } catch(IllegalArgumentException expected) {}
                try {
                    var invalid=gson.fromJson(json.replace("79FD498A","DEADBEEF"),GunDisplay.class);
                    invalid.init();throw new AssertionError("unknown object channel defaulted");
                } catch(IllegalArgumentException expected) {}
                materials++;
            }
        }
        System.out.println("Crosshair display/state/shared atlas checks passed; source material fragments="+materials);
    }
}
