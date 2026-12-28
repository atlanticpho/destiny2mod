package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.render.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.authlib.GameProfile;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Uses transient remote players in the existing test world; never changes the saved player. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class ArmorFitClientSmoke extends Screen {
    private record Sample(RemotePlayer player,String label) {}
    private final List<Sample> samples=new ArrayList<>();
    private static final List<String> LABELS=List.of("Brave Titan","Wise Warlock","Daring Hunter","Techsec Titan","Techsec Hunter","Techsec Warlock");
    private int frames;
    private final boolean actium=Boolean.getBoolean("destiny2mod.armorFitActium");
    private final boolean titan=actium||Boolean.getBoolean("destiny2mod.armorFitTitan");
    private final boolean hunter=Boolean.getBoolean("destiny2mod.armorFitHunter");
    private final List<Sample> hunterViews=new java.util.ArrayList<>();
    private final boolean detail=Boolean.getBoolean("destiny2mod.armorFitDetails");
    private final net.minecraft.client.model.PlayerModel<net.minecraft.client.player.AbstractClientPlayer> mannequin;
    private int view;
    private final List<Sample> partialArms=new ArrayList<>();
    private static boolean finished;
    private static final List<String> STYLES=List.of("brave_titan","wise_warlock","daring_hunter","techsec","techsec_hunter","techsec_warlock");

    private ArmorFitClientSmoke(Minecraft mc) {
        super(Component.literal("Armor fit"));
        mannequin=detail||hunter||titan?new net.minecraft.client.model.PlayerModel<>(mc.getEntityModels().bakeLayer(
            net.minecraft.client.model.geom.ModelLayers.PLAYER),false):null;
        var rng=new Random(1);
        for(boolean female:new boolean[]{false,true})for(String style:STYLES) {
            var variant=female?"female":"male";
            var clazz=style.equals("techsec")?GuardianClass.TITAN:ArmorCatalog.get(style).clazz();
            var player=new RemotePlayer(mc.level,new GameProfile(UUID.randomUUID(),"ArmorFit"));
            player.setOnGround(true);
            player.setPos(mc.player.getX(),mc.player.getY(),mc.player.getZ());
            player.xo=player.getX();player.yo=player.getY();player.zo=player.getZ();
            var board=mc.level.getScoreboard();
            var hidden=board.getPlayerTeam("armor_fit_test");
            if(hidden==null)hidden=board.addPlayerTeam("armor_fit_test");
            hidden.setNameTagVisibility(net.minecraft.world.scores.Team.Visibility.NEVER);
            board.addPlayerToTeam(player.getScoreboardName(),hidden);
            player.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),clazz);
            for(var slot:ArmorSlot.values()) {
                var stack=style.startsWith("techsec")?ArmorItems.create(slot,3,clazz,ArmorArchetype.GUNNER,100,rng):ArmorItems.create(style,slot,1,100,rng);
                var id=ResourceLocation.fromNamespaceAndPath("destiny2mod","armor_"+style+"_"+slot.suffix);
                check(BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(id),"item ID "+id);
                check(mc.getItemRenderer().getModel(stack,mc.level,player,0)!=mc.getModelManager().getMissingModel(),"inventory model "+id);
                check(ArmorEquipment.canEquip(player,slot,new ItemStack(stack.getItem())),"default item "+id);
                if(slot.curio!=null)check(stack.is(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM,
                    ResourceLocation.fromNamespaceAndPath("curios",slot.curio))),"Curios slot "+id);
                check(ArmorEquipment.canEquip(player,slot,stack),"equip "+id);
                stack.set(ModDataComponents.ARMOR_FEMALE.get(),female);
                ArmorEquipment.set(player,slot,stack);
                var shown=ArmorPlayerLayer.visibleStack(player,slot);
                var art=ArmorPlayerLayer.art(player,shown);
                String key=style+"/"+variant+"/"+slot.suffix;
                check(art!=null&&art==ArmorArtAssets.get(key),"worn art "+key);
                ArmorArtAssets.prepareDisplay(art);
                check(!art.batches().isEmpty(),"geometry "+key);
                if(style.startsWith("techsec")&&clazz!=GuardianClass.TITAN) {
                    var old=new ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.TECHSEC_ARMOR.get(slot).get());
                    ArmorItems.write(old,stack.get(ModDataComponents.ARMOR_DATA.get()));
                    old.set(ModDataComponents.ARMOR_FEMALE.get(),female);
                    check(ArmorEquipment.canEquip(player,slot,old)&&ArmorPlayerLayer.art(player,old)==art,"legacy "+key);
                }
            }
            if(style.startsWith("techsec"))check(ArmorEquipment.sets(player).getOrDefault("techsec",0)==5,"set count "+style);
            player.tickCount=50;
            samples.add(new Sample(player,LABELS.get(STYLES.indexOf(style))));
            if(style.equals(System.getProperty("destiny2mod.armorFitStyle","techsec_warlock"))){
                String torsoStyle=actium?"actium_war_rig":style;
                var chest=ArmorArtAssets.get(torsoStyle+"/"+variant+"/chest");
                if(actium){
                    var exotic=ArmorItems.create(torsoStyle,ArmorSlot.CHEST,5,100,rng);
                    exotic.set(ModDataComponents.ARMOR_FEMALE.get(),female);
                    check(ArmorEquipment.canEquip(player,ArmorSlot.CHEST,exotic),"actium "+variant);
                    ArmorEquipment.set(player,ArmorSlot.CHEST,exotic);
                    var actual=ArmorPlayerLayer.art(player,ArmorPlayerLayer.visibleStack(player,ArmorSlot.CHEST));
                    check(actual!=null&&actual==chest&&!actual.batches().isEmpty(),"actium worn art "+variant);
                    ArmorArtAssets.prepareDisplay(actual);
                    samples.set(samples.size()-1,new Sample(player,"Actium + Techsec"));
                }
                var glove=ArmorArtAssets.get(style+"/"+variant+"/gauntlets");
                if(detail) {
                    var bond=ArmorArtAssets.get(style+"/"+variant+"/class_item");
                    check(bond!=null && bond.emissiveTexture()!=null,"missing bond emission "+variant);
                    Destiny2Mod.LOGGER.info("Armor detail {} emission {}",variant,bond.emissiveTexture());
                }
                var source=ResourceLocation.fromNamespaceAndPath("destiny2mod","armor_models/"+torsoStyle+"/"+variant+"/chest.json");
                Destiny2Mod.LOGGER.info("Arm fit {} chest model {} texture {}",variant,
                    mc.getResourceManager().getResource(source).orElseThrow().sourcePackId(),chest.texture());
                if(titan){
                    check(chest.armCoverage()==0&&glove.armCoverage()==3,"titan arm ownership "+variant);
                    if(female&&!actium) {
                        var mark=ArmorArtAssets.get(style+"/"+variant+"/class_item");
                        check(mark.cloth().keySet().containsAll(List.of("mark_front","mark_back")),"titan mark cloth");
                        for(var slot:ArmorSlot.values()){
                            var res=ResourceLocation.fromNamespaceAndPath("destiny2mod","armor_models/"+style+"/"+variant+"/"+slot.suffix+".json");
                            Destiny2Mod.LOGGER.info("Titan fit {} {}",res,mc.getResourceManager().getResource(res).orElseThrow().sourcePackId());
                        }
                    }
                } else if(hunter){
                    check(chest.armCoverage()==0&&glove.armCoverage()==3,"hunter arm ownership "+variant);
                    var cloak=ArmorArtAssets.get(style+"/"+variant+"/class_item");
                    check(cloak!=null && cloak.cloth().containsKey("cape") &&
                        cloak.batches().stream().anyMatch(batch->batch.segment().equals("cowl")),"cloak rig "+variant);
                } else {
                    check(FittedArm.select(chest,null)!=null&&FittedArm.select(chest,null).lower(),"bare forearm "+variant);
                    check(FittedArm.select(null,glove)!=null&&!FittedArm.select(null,glove).lower(),"bare upper "+variant);
                    check(FittedArm.select(chest,glove)==null&&FittedArm.select(null,null)==null,"complement exclusivity");
                }
                for(int mode=0;mode<(hunter||titan?12:6);mode++){
                    final boolean slim=(mode%2)==1;
                    var sample=new RemotePlayer(mc.level,new GameProfile(UUID.randomUUID(),"ArmorFit")){
                        @Override public net.minecraft.client.resources.PlayerSkin getSkin(){
                            return net.minecraft.client.resources.DefaultPlayerSkin.get(slim?new UUID(0,0):new UUID(0,9));
                        }
                        @Override public boolean isModelPartShown(net.minecraft.world.entity.player.PlayerModelPart part){
                            return slim;
                        }
                    };
                    sample.setOnGround(true);sample.setPos(player.position());
                    sample.xo=sample.getX();sample.yo=sample.getY();sample.zo=sample.getZ();sample.tickCount=50;
                    sample.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),clazz);
                    for(var slot:ArmorSlot.values()){
                        if(titan&&mode==8){ if(!slot.suffix.equals("legs"))continue; }
                        else if(mode==6&&slot!=ArmorSlot.HEAD || mode==7&&slot!=ArmorSlot.CLASS_ITEM ||
                           mode==8&&slot!=ArmorSlot.CLASS_ITEM&&slot!=ArmorSlot.HEAD ||
                           mode==9&&slot!=ArmorSlot.CHEST&&slot!=ArmorSlot.GAUNTLET ||
                           mode==10&&slot==ArmorSlot.CLASS_ITEM)continue;
                        if(mode<2&&slot!=ArmorSlot.CHEST || mode>=2&&mode<4&&slot!=ArmorSlot.GAUNTLET)continue;
                        ArmorEquipment.set(sample,slot,ArmorEquipment.get(player,slot).copy());
                    }
                    String which=mode<2?"Chest":mode<4?"Gloves":"Set";
                    if(mode>=6)hunterViews.add(new Sample(sample,(titan?List.of("Helm","Mark","Legs","Torso","Without mark","Set"):List.of("Mask","Cloak","Hood","Torso","Without cloak","Set")).get(mode-6)));
                    else partialArms.add(new Sample(sample,which+" "+sample.getSkin().model()));
                }
            }
        }
    }
    private static void check(boolean ok,String reason){if(!ok)throw new IllegalStateException(reason);}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void render(GuiGraphics g,int mouseX,int mouseY,float partial) {
        g.fill(0,0,width,height,0xff273139);
        if ((hunter||titan) && view==8) {
            var pose=g.pose();
            var buffers=Minecraft.getInstance().renderBuffers().bufferSource();
            float right=mannequin.rightLeg.xRot,left=mannequin.leftLeg.xRot;
            for(int row=0;row<2;row++) {
                var player=hunterViews.get(row*6+4).player();
                for(int col=0;col<4;col++) {
                    int x0=width*col/4,x1=width*(col+1)/4,y0=row*height/2,y1=(row+1)*height/2;
                    float scale=(x1-x0)*16f/10.1f;
                    mannequin.rightLeg.xRot=(float)Math.toRadians(col==1?-35:col==2?-60:0);
                    mannequin.leftLeg.xRot=(float)Math.toRadians(col==1?25:0);
                    g.enableScissor(x0,y0,x1,y1);
                    pose.pushPose();
                    pose.translate((x0+x1)*.5f,(y0+y1)*.5f,180);
                    pose.scale(scale,scale,-scale);
                    pose.mulPose(new Quaternionf().rotateY(col==3?(float)Math.PI:col==2?-.67f:0f));
                    pose.translate(0,-12.65f/16f,0);
                    ArmorPlayerLayer.renderParts(pose,buffers,net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,
                        player,mannequin,bone->bone.equals("body")||bone.endsWith("_leg"),0,true);
                    buffers.endBatch();
                    pose.popPose();
                    g.disableScissor();
                }
            }
            mannequin.rightLeg.xRot=right;
            mannequin.leftLeg.xRot=left;
            g.flush();frames++;return;
        }
        if (view==4) {
            // Same armour renderer, unanimated mannequin. Warlock compares bond light, hunter compares mask, hood and knee.
            var pose=g.pose();
            var buffers=Minecraft.getInstance().renderBuffers().bufferSource();
            for (int row=0;row<2;row++) {
                for (int col=0;col<5;col++) {
                    var player=(hunter&&col<2?hunterViews.get(row*6):partialArms.get(row*6+(actium?0:4))).player();
                    int x0=width*col/5,x1=width*(col+1)/5,y0=row*height/2,y1=(row+1)*height/2;
                    boolean head=col<(hunter?4:2),boot=hunter?col==4:col==2;
                    String bone=head?"head":boot?"right_leg":"left_arm";
                    float cx=head?0:boot?-2:5.4f,cy=head?-4.42f:boot?(hunter?17.8f:19.55f):3.06f;
                    float yaw=head?(col%2==0?0:-.98f):boot?(hunter?0:-1.57f):1.57f;
                    float scale=(x1-x0)*16f/(head?(hunter?10f:8.5f):boot?5.85f:5.05f);
                    if(actium) {
                        bone="body";cx=0;cy=5.4f;scale=(x1-x0)*16f/11.8f;
                        yaw=switch(col){case 0->0f;case 1->-.73f;case 2->-1.571f;case 3->1.571f;default->(float)Math.PI;};
                    } else if(titan) {
                        if(col==2){bone="body";cx=0;cy=4.25f;yaw=0;}
                        if(col==3){bone="right_arm";cx=-5.69f;yaw=-1.25f;}
                        if(col==4){bone="left_arm";cx=5.69f;yaw=1.25f;}
                        scale=(x1-x0)*16f/(col<2?9.45f:col==2?10.8f:7.4f);
                    }
                    g.enableScissor(x0,y0,x1,y1);
                    pose.pushPose();
                    pose.translate((x0+x1)*.5f,(y0+y1)*.5f,130);
                    pose.scale(scale,scale,-scale);
                    pose.mulPose(new Quaternionf().rotateY(yaw));
                    pose.translate(-cx/16,-cy/16,0);
                    ArmorPlayerLayer.renderParts(pose,buffers,!hunter&&!actium&&col==4?0:net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,
                        player,mannequin,bone::equals,0,true);
                    buffers.endBatch();
                    pose.popPose();
                    g.disableScissor();
                }
            }
            g.flush();frames++;return;
        }
        var displays=view<2?samples:view>=5?hunterViews:partialArms;
        for(int i=0;i<displays.size();i++){
            var sample=displays.get(i);
            int x=(2*(i%6)+1)*width/12, bottom=(i/6+1)*height/2-14;
            float scale=Math.min(width/11f,(height/2f-27)/2.2f);
            var spin=new Quaternionf().rotateZ((float)Math.PI).rotateY((float)Math.PI+(view==7?(float)Math.PI:view%2==0?0:.98f));
            InventoryScreen.renderEntityInInventory(g,x,bottom,scale,new Vector3f(),spin,new Quaternionf(),sample.player);
            g.drawCenteredString(font,Component.literal(sample.label),x,bottom+2,0xffeeeeee);
        }
        g.flush();
        frames++;
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post e) {
        if(!Boolean.getBoolean("destiny2mod.armorFitSmoke")||finished)return;
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||mc.player.tickCount<30||mc.screen instanceof ArmorFitClientSmoke)return;
        try{mc.setScreen(new ArmorFitClientSmoke(mc));}
        catch(RuntimeException ex){finished=true;Destiny2Mod.LOGGER.error("Armor fit smoke failed",ex);mc.stop();}
    }
    @SubscribeEvent public static void frame(RenderFrameEvent.Post e) throws Exception {
        if(!Boolean.getBoolean("destiny2mod.armorFitSmoke")||finished)return;
        var mc=Minecraft.getInstance();
        if(!(mc.screen instanceof ArmorFitClientSmoke screen)||screen.frames<6)return;
        Path file=mc.gameDirectory.toPath().resolve(switch(screen.view){case 8->"hunter-waist.png";case 7->"hunter-rear.png";case 5->"hunter-angle.png";case 6->"hunter-front.png";case 0->"armor-fit-equipped.png";case 1->"armor-fit-quarter.png";case 2->"armor-fit-halves.png";case 3->"armor-fit-halves-quarter.png";default->"armor-fit-details.png";});
        if(screen.titan)file=file.resolveSibling(file.getFileName().toString().replace("hunter-","titan-"));
        try(var pixels=Screenshot.takeScreenshot(mc.getMainRenderTarget())){pixels.writeToFile(file);}
        if(++screen.view<(screen.hunter||screen.titan?9:screen.detail?5:4)){screen.frames=0;return;}
        finished=true;
        Destiny2Mod.LOGGER.info("Armor fit smoke passed: 60 worn parts, 12 outfits, 12 arm combinations, 20 legacy stack variants, image {}",file);
        mc.stop();
    }
}
