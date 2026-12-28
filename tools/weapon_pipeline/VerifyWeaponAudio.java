import com.atlanticpho.destiny2mod.client.animation.AnimationSoundChannelContent;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationSoundChannel;
import com.atlanticpho.destiny2mod.client.animation.BedrockAnimationReader;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Real gun-pack event deserializer and runtime marker-boundary regression check. */
public final class VerifyWeaponAudio {
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]);
        var definitions = JsonParser.parseString(Files.readString(root.resolve("sounds.json"))).getAsJsonObject();
        var animations = JsonParser.parseString(Files.readString(root.resolve("animations/mountaintop.animation.json")))
            .getAsJsonObject().getAsJsonObject("animations");
        int count = 0;
        try(var input=Files.newBufferedReader(root.resolve("animations/mountaintop.animation.json"))){
            for(var clip:BedrockAnimationReader.read(input)){
                var animation=animations.getAsJsonObject(clip.name);
                if(!animation.has("sound_effects")) continue;
                var keys=clip.getSoundChannel().content;
                if(keys.keyframeTimeS.length!=animation.getAsJsonObject("sound_effects").size())
                    throw new AssertionError("Unexpected number of sound markers " + clip.name);
                for(int i=0;i<keys.keyframeTimeS.length;i++){
                    if(keys.keyframeTimeS[i]<0 || keys.keyframeTimeS[i]>animation.get("animation_length").getAsDouble())
                        throw new AssertionError("Sound outside animation");
                    var id=keys.keyframeSoundName[i];
                    if(!definitions.has(id.getPath())) throw new AssertionError("Missing event " + id);
                    if(id.getPath().equals("mountaintop.shoot")) throw new AssertionError("Duplicate shot in animation");
                    count++;
                }
            }
        }
        var content = new AnimationSoundChannelContent();
        content.keyframeTimeS = new double[]{0, 10.0 / 30, 1, 50.0 / 30, 71.0 / 30};
        content.keyframeSoundName = new ResourceLocation[5];
        for (int i = 0; i < 5; i++) content.keyframeSoundName[i] = ResourceLocation.parse("test:event" + i);
        var channel = new ObjectAnimationSoundChannel(content);
        var actual = new ArrayList<ResourceLocation>();
        channel.forEachSound(0, 10.0 / 30, actual::add);
        channel.forEachSound(10.0 / 30, 1, actual::add);
        channel.forEachSound(1, 3, actual::add);
        if (!actual.equals(List.of(content.keyframeSoundName))) throw new AssertionError("Boundary duplicate/missing " + actual);
        actual.clear();
        channel.forEachSound(2.8, 0.1, actual::add);
        if (!actual.equals(List.of(content.keyframeSoundName[0]))) throw new AssertionError("Loop beyond last sound marker");
        actual.clear();
        channel.forEachSound(2.8, 0, actual::add);
        channel.forEachSound(0, 0.1, actual::add);
        if (!actual.equals(List.of(content.keyframeSoundName[0]))) throw new AssertionError("Exact loop-zero duplicated");
        actual.clear();
        channel.forEachSound(1, 1, actual::add);
        if (!actual.isEmpty()) throw new AssertionError("Paused clip replays audio");
        System.out.println("PASS actual sound deserializer: " + count + " markers; exact boundaries, loop and pause");
    }
}
