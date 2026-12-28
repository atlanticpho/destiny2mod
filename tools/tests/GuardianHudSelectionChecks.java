package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.GuardianElementStyle;
import com.atlanticpho.destiny2mod.client.GuardianSkillIcons;
import com.atlanticpho.destiny2mod.client.gui.GuardianSkillScreen;
import com.atlanticpho.destiny2mod.network.SkillLoadoutPacket;
import com.atlanticpho.destiny2mod.network.SkillSelectionPacket;
import io.netty.buffer.Unpooled;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.util.profiling.InactiveProfiler;

/** Uses the production resource reload, menu ordering, HUD lookup and display-only loadout storage. */
public final class GuardianHudSelectionChecks {
    private static void check(boolean condition,String message){
        if(!condition)throw new AssertionError(message);
    }
    private static SkillLoadoutPacket wire(SkillLoadoutPacket packet){
        var bytes=Unpooled.buffer();
        try{
            SkillLoadoutPacket.STREAM_CODEC.encode(bytes,packet);
            var decoded=SkillLoadoutPacket.STREAM_CODEC.decode(bytes);
            check(packet.equals(decoded)&&!bytes.isReadable(),"Skill choices changed in network transit");
            return decoded;
        }finally{bytes.release();}
    }
    private static void selectionIdentity(){
        for(var displayedClass:GuardianClass.values())for(var displayedElement:GuardianElement.values()){
            var shown=GuardianLoadout.empty(displayedClass,displayedElement);
            var request=new SkillSelectionPacket(shown,4,1);
            var bytes=Unpooled.buffer();
            try{
                SkillSelectionPacket.STREAM_CODEC.encode(bytes,request);
                var received=SkillSelectionPacket.STREAM_CODEC.decode(bytes);
                check(request.equals(received)&&!bytes.isReadable(),"Selection identity lost in network transit");
                for(var activeClass:GuardianClass.values())for(var activeElement:GuardianElement.values()){
                    var active=GuardianLoadout.empty(activeClass,activeElement);
                    boolean intended=activeClass==displayedClass&&activeElement==displayedElement;
                    check(received.matches(active)==intended,"A displayed slot index crossed its class or branch");
                }
            }finally{bytes.release();}
        }
    }
    private static void savedChoices()throws Exception{
        var playerData=new CompoundTag();
        playerData.putInt("d2_native_super_TITAN_arc",1);
        Map<GuardianLoadout,SkillLoadoutPacket> expected=new LinkedHashMap<>();
        for(var kind:GuardianClass.values())for(var element:GuardianElement.values()){
            if(!element.previewOnly())continue;
            var branch=GuardianLoadout.empty(kind,element);
            var indices=new int[5];
            for(int slot=0;slot<indices.length;slot++){
                var options=GuardianBranchPreview.options(kind,element,slot);
                indices[slot]=options.size()-1;
                check(GuardianBranchPreview.select(playerData,branch,slot,indices[slot]),"Failed to store "+kind+"/"+element+"/"+slot);
                check(!GuardianBranchPreview.select(playerData,branch,slot,options.size()),"Out-of-range selection accepted");
            }
            var packet=new SkillLoadoutPacket(kind.ordinal(),indices[0],indices[1],indices[2],indices[3],indices[4]);
            expected.put(branch,packet);
            check(wire(GuardianBranchPreview.snapshot(playerData,branch)).equals(packet),"Wrong active branch snapshot");
        }
        var reloaded=TagParser.parseTag(playerData.toString());
        check(reloaded.getInt("d2_native_super_TITAN_arc")==1,"Selecting a preview overwrote the existing Arc super slot");
        for(var entry:expected.entrySet()){
            var key=entry.getKey();
            var packet=wire(GuardianBranchPreview.snapshot(reloaded,key));
            check(entry.getValue().equals(packet),"Returning to a branch lost its saved skills");
            int[] indices={packet.superType(),packet.classAbility(),packet.jump(),packet.melee(),packet.grenade()};
            for(int slot=0;slot<indices.length;slot++){
                var expectedSkill=GuardianBranchPreview.options(key.guardianClass(),key.element(),slot).get(indices[slot]);
                var shown=GuardianSkillIcons.selectedChoice(key.guardianClass(),key.element(),slot,indices[slot]);
                check(shown.inventoryHash()==expectedSkill.inventoryHash(),"Wrong HUD selection after returning to "+key.element());
            }
        }
    }
    private static void savedConfigurations()throws Exception{
        var data=new CompoundTag();var expected=new java.util.ArrayList<GuardianLoadout>();
        for(var kind:GuardianClass.values())for(var element:GuardianElement.values()){
            var aspects=GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==kind&&e.element()==element&&e.category().equals("aspect")).limit(2).toList();
            var fragment=GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==kind&&e.element()==element&&e.category().equals("fragment")).findFirst().orElseThrow();
            var value=new GuardianLoadout(kind,element,aspects.stream().map(GuardianSkillDefinitions.Entry::inventoryHash).toList(),List.of(fragment.inventoryHash()));
            check(GuardianSkillDefinitions.valid(value),"Saved branch fixture must be valid");
            GuardianLoadouts.save(data,value);expected.add(value);
        }
        var reloaded=TagParser.parseTag(data.toString());
        for(var value:expected)check(value.equals(GuardianLoadouts.saved(reloaded,value.guardianClass(),value.element())),
                "Reloading or visiting another branch lost its own aspects/fragments");
        var changed=expected.get(0);GuardianLoadouts.save(reloaded,GuardianLoadout.empty(changed.guardianClass(),changed.element()));
        for(var value:expected.subList(1,expected.size()))check(value.equals(GuardianLoadouts.saved(reloaded,value.guardianClass(),value.element())),
                "Saving one branch overwrote another class or element");
        var choices=new CompoundTag();
        for(var kind:GuardianClass.values())for(var element:GuardianElement.values()){
            String branch=kind.name()+"_"+element.getSerializedName();
            for(String prefix:List.of("d2_native_class_","d2_native_melee_","d2_native_grenade_","d2_element_mobility_"))
                choices.putInt(prefix+branch,1);
        }
        choices.putInt("d2_HUNTER_solar_class",1);choices.putInt("d2_HUNTER_class",0);
        choices.putLong("d2_cast_started",12345L);choices.putInt("unrelated",7);
        var replacement=new CompoundTag();GuardianSkillSelection.copySelections(choices,replacement);
        check(!replacement.contains("d2_cast_started")&&!replacement.contains("unrelated"),"Player replacement copied transient/unrelated state");
        for(String key:choices.getAllKeys())if(!key.equals("d2_cast_started")&&!key.equals("unrelated"))
            check(replacement.contains(key)&&replacement.getInt(key)==choices.getInt(key),"Player replacement lost saved skill "+key);
    }
    public static void main(String[] args)throws Exception{
        var info=new PackLocationInfo("guardian-hud-check",Component.literal("MOD assets"),PackSource.DEFAULT,Optional.empty());
        var pack=new PathPackResources(info,Path.of("src/main/resources"));
        var barrier=new PreparableReloadListener.PreparationBarrier(){
            @Override public <T> CompletableFuture<T> wait(T data){return CompletableFuture.completedFuture(data);}
        };
        int slots=0,options=0,images=0,labels=0,empty=0,passiveImages=0;
        try(var resources=new MultiPackResourceManager(PackType.CLIENT_RESOURCES,List.of(pack))){
            var loader=new GuardianSkillIcons();
            loader.reload(barrier,resources,InactiveProfiler.INSTANCE,InactiveProfiler.INSTANCE,Runnable::run,Runnable::run).join();
            for(String role:new String[]{"background","grid","slot_glow","choice_frame","super_frame","lock"}){
                var page=GuardianSkillIcons.subclassPage(role);
                check(page!=null&&page.getPath().equals("subclass_page/"+role),"Missing original skill-page image "+role);
                check(resources.getResource(page.withPath("textures/gui/"+page.getPath()+".png")).isPresent(),"Unbacked page sprite "+role);
            }
            for(var kind:GuardianClass.values())for(var element:GuardianElement.values()){
                var style=GuardianElementStyle.of(element);
                check(style!=null&&style.element()==element,"Incorrect branch appearance "+element);
                var spriteFile=ResourceLocation.fromNamespaceAndPath("destiny2mod","textures/gui/combat/"+element.getSerializedName()+".png");
                check((style.sprite()!=null)==resources.getResource(spriteFile).isPresent(),"Element sprite availability "+element);
                var passives=GuardianSkillDefinitions.entries().stream()
                        .filter(e->e.guardianClass()==kind&&e.element()==element
                                &&(e.category().equals("aspect")||e.category().equals("fragment"))).toList();
                long aspectCount=passives.stream().filter(e->e.category().equals("aspect")).count();
                long fragmentCount=passives.size()-aspectCount;
                check(aspectCount>=2&&fragmentCount>0,"Missing passive options for "+kind+"/"+element);
                if(element==GuardianElement.STRAND)check(aspectCount==4&&fragmentCount==14,"Incomplete Strand passive catalogue");
                if(element==GuardianElement.PRISMATIC)check(aspectCount==5&&fragmentCount==21,"Incomplete Prismatic passive catalogue");
                for(var passive:passives){
                    check(!passive.name().isBlank()&&!passive.nameZh().isBlank()&&!passive.descriptionZh().isBlank(),
                            "Missing original passive labels "+passive.inventoryHash());
                    String slug=GuardianSkillIcons.icon(passive.inventoryHash());
                    var foreground=GuardianSkillIcons.texture(slug);
                    var sprite=GuardianSkillIcons.sprite(slug);
                    var background=GuardianSkillIcons.background(slug);
                    check(!slug.isEmpty()&&foreground!=null&&sprite!=null&&background!=null,
                            "Missing two-layer passive icon "+passive.inventoryHash());
                    check(sprite.getPath().equals("ability/"+slug)&&resources.getResource(foreground).isPresent()
                            &&resources.getResource(background.withPath("textures/gui/inspect/icons/"+background.getPath()+".png")).isPresent(),
                            "Unbacked passive foreground or background "+passive.inventoryHash());
                    passiveImages++;
                }
                int branchImages=0,branchLabels=0;
                for(int slot=0;slot<5;slot++){
                    slots++;
                    var entries=GuardianSkillIcons.choices(kind,element,slot);
                    check(Arrays.equals(entries,GuardianSkillScreen.choices(slot,kind,element)),"Wrong option order "+kind+"/"+element+"/"+slot);
                    var previews=GuardianBranchPreview.options(kind,element,slot);
                    if(element.previewOnly())check(entries.length==previews.size(),"Preview catalogue size changed");
                    check(GuardianSkillIcons.selectedChoice(kind,element,slot,-1)==null&&GuardianSkillIcons.selectedChoice(kind,element,slot,entries.length)==null,"Invalid selection reused another skill");
                    if(entries.length==0)empty++;
                    for(int i=0;i<entries.length;i++){
                        var current=GuardianSkillIcons.selectedChoice(kind,element,slot,i);
                        check(current==entries[i]&&!current.title().isBlank(),"Missing selected name");
                        check(current.inventoryHash()>0,"Selected skill lost its original inventory identity");
                        var nativeText=GuardianSkillIcons.tooltip(current.inventoryHash());
                        check(nativeText!=null&&current.title().equals(nativeText.name())&&current.detail().equals(nativeText.description()),
                                "Selected skill is not using its prepared original tooltip text");
                        if(element.previewOnly()){
                            var expected=previews.get(i);
                            check(current.inventoryHash()==expected.inventoryHash()&&current.icon().equals(GuardianSkillIcons.icon(expected.inventoryHash())),
                                    "Preview choice uses a different inventory identity");
                        }else if(slot==0){
                            var selected=NativeSuperAnimations.selected(kind,element,i);
                            if(selected!=null)check(current.inventoryHash()==selected.inventoryHash(),"Super index disagrees with gameplay selection");
                        }
                        var texture=GuardianSkillIcons.texture(current.icon());
                        var sprite=GuardianSkillIcons.sprite(current.icon());
                        if(current.icon().isEmpty()){
                            check(texture==null&&sprite==null,"Empty icon resolved to another skill");
                            branchLabels++;
                        }else{
                            check(texture!=null&&sprite!=null&&resources.getResource(texture).isPresent(),"Missing selected image "+current.icon());
                            check(sprite.getPath().equals("ability/"+current.icon()),"Wrong GUI atlas identifier");
                            check(GuardianSkillIcons.background(current.icon())!=null,"Selected skill still uses an old single-layer image "+current.title());
                            branchImages++;
                        }
                        options++;
                    }
                }
                images+=branchImages;labels+=branchLabels;
                System.out.println(kind+"/"+element+" images="+branchImages+" labels="+branchLabels);
            }
            check(slots==90&&images==options&&labels==0&&empty==0,"Six branch UI has missing skill images");
            check(passiveImages==372,"All 18 branches expose their original aspect and fragment pictures");
            check(GuardianSkillIcons.sprite("sword_guard")!=null,"Melee guard sprite missing");
            check(GuardianSkillIcons.choices(GuardianClass.TITAN,GuardianElement.ARC,5).length==0,"Unknown slot selected an ability");
            selectionIdentity();
            savedChoices();
            savedConfigurations();
            var firstSkill=GuardianSkillIcons.selectedChoice(GuardianClass.TITAN,GuardianElement.SOLAR,0,0);
            check(GuardianSkillIcons.sprite(firstSkill.icon())!=null,"Expected a bundled super image");
            try(var noImages=new MultiPackResourceManager(PackType.CLIENT_RESOURCES,List.of())){
                loader.reload(barrier,noImages,InactiveProfiler.INSTANCE,InactiveProfiler.INSTANCE,Runnable::run,Runnable::run).join();
                check(GuardianSkillIcons.sprite(firstSkill.icon())==null&&GuardianSkillIcons.sprite("sword_guard")==null,
                        "Previous resource generation still provided absent images");
                check(GuardianSkillIcons.background(firstSkill.icon())==null&&GuardianSkillIcons.subclassPage("background")==null,
                        "Previous resource generation retained icon or page layers");
                check(GuardianSkillIcons.tooltip(firstSkill.inventoryHash())==null,
                        "Previous resource generation retained native tooltip text");
                check(GuardianSkillIcons.pageHeader(GuardianClass.WARLOCK,GuardianElement.SOLAR)==null,
                        "Previous resource generation retained subclass item text");
            }
            loader.reload(barrier,resources,InactiveProfiler.INSTANCE,InactiveProfiler.INSTANCE,Runnable::run,Runnable::run).join();
            var restored=GuardianSkillIcons.selectedChoice(GuardianClass.TITAN,GuardianElement.SOLAR,0,0);
            check(firstSkill.equals(restored)&&GuardianSkillIcons.sprite(restored.icon())!=null,"Resource reload lost the equipped icon");
        }
        System.out.printf("PASS GuardianHudSelectionChecks: %d class/branch/slot combinations, %d choices, %d images, %d labels, %d empty slots; %d passive icons across all 18 branches; 6 saved preview loadouts; 18 saved aspect/fragment configurations; 74 copied selection keys without transient state; 324 displayed/active request identities; resource pack removal and restoration%n",slots,options,images,labels,empty,passiveImages);
    }
}
