package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.config.ClientConfig.EmoteDirection;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import java.util.HashSet;

public final class CollectionMenuProbe {
    public static net.minecraft.client.gui.screens.Screen inspect(net.minecraft.world.item.ItemStack stack){
        return new ArmorItemInspectScreen(null,stack,true,"i0");
    }
    public static net.minecraft.client.gui.screens.Screen actionRows(){
        return new net.minecraft.client.gui.screens.Screen(net.minecraft.network.chat.Component.empty()){
            final NativeVendorWidgets.ActionProgress[] tracks={NativeVendorWidgets.ActionProgress.itemAction(),
                NativeVendorWidgets.ActionProgress.itemAction(),NativeVendorWidgets.ActionProgress.itemAction()};
            @Override public boolean isPauseScreen(){return false;}
            @Override public void render(net.minecraft.client.gui.GuiGraphics g,int x,int y,float dt){
                for(int i=0;i<tracks.length;i++)tracks[i].drawHeld(g,width*.25f,height*(.32f+i*.14f),width*.5f,i*.5f);
            }
        };
    }
    public static String checkShaderInput(net.minecraft.client.Minecraft mc) throws ReflectiveOperationException {
        var stack=mc.player.getMainHandItem();
        var before=stack.copy();
        var menu=new GunShaderScreen(null,stack);
        mc.setScreen(menu);
        try{
            var preview=GunShaderScreen.class.getDeclaredField("previewed");
            var hold=GunShaderScreen.class.getDeclaredField("holding");
            preview.setAccessible(true);hold.setAccessible(true);
            var theme=new InspectTheme(menu.width,menu.height);
            double x=theme.x(148),y=theme.y(233);
            menu.mouseMoved(theme.x(54),y);
            menu.mouseMoved(x,y);
            if(!menu.mouseClicked(x,y,1)||preview.get(menu)==null||hold.get(menu)!=null)
                throw new AssertionError("Shader preview did not enter independently");
            if(!menu.mouseClicked(x,y,1)||preview.get(menu)!=null)
                throw new AssertionError("Second preview did not cancel");
            if(!menu.mouseClicked(x,y,0)||hold.get(menu)==null||!menu.mouseReleased(x,y,0)||hold.get(menu)!=null)
                throw new AssertionError("Shader short hold did not cancel");
            menu.mouseClicked(x,y,0);
            if(hold.get(menu)==null)throw new AssertionError("Shader hold not entered");
            menu.mouseMoved(theme.x(400),theme.y(110));
            if(hold.get(menu)!=null||!net.minecraft.world.item.ItemStack.isSameItemSameComponents(before,stack))
                throw new AssertionError("Shader preview mutated equipped item or survived pointer exit");
            return "right preview/toggle, left hold/release, leave-to-cancel, original stack unchanged";
        }finally{mc.setScreen(null);}
    }
    public static String check(){
        var source=GuiRenderResources.characterSelection();
        var identities=new HashSet<Long>();
        int checks=0;
        for(var kind:GuardianClass.values()){
            var list=source.collection().get(kind);
            if(list.size()!=16)throw new AssertionError(kind+" menu "+list.size());
            for(var entry:list){
                identities.add(entry.inventoryHash());
                for(var d:EmoteDirection.values()){
                    if(source.resolveSlot(kind,d,entry.key())!=entry)throw new AssertionError("socket "+entry.key());
                    checks++;
                }
            }
        }
        if(identities.size()!=20)throw new AssertionError("emote identities "+identities.size());
        int art=0;
        for(var entry:source.entries().values()){
            if(entry.tooltip()!=null)continue;
            if(NativeCharacterOptions.sprite(entry.art().primary()).contents().name().equals(MissingTextureAtlasSprite.getLocation()))
                throw new AssertionError("sprite "+entry.key());
            art++;
        }
        if(art!=35)throw new AssertionError("sprite count "+art);
        return identities.size()+" identities, "+checks+" directional bindings, "+art+" installed sprites";
    }
}
