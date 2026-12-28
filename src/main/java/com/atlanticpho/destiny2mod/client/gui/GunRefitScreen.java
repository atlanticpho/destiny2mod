package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import com.atlanticpho.destiny2mod.network.RefitRequestPacket;
import com.atlanticpho.destiny2mod.perk.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Destiny-inspired live inspection; mutations remain server authoritative. */
public final class GunRefitScreen extends Screen implements GuardianMenuSession.Child {
    @Override public Screen parent(){return parent;}
    private final String weaponId;
    private final Screen parent;
    private final ItemStack inspected;
    private boolean directHeld;
    private boolean sourceResolved;
    private boolean shownWritable;
    private final int[] pages=new int[3];
    private boolean pagesInitialized;
    private int fixedPage;
    private WeaponPerkData shown;
    private String sourceKey;
    private java.util.function.Supplier<ItemStack> storedSource;

    private InspectTheme theme;
    private float yaw = 155;

    private final java.util.Map<Button, String> descriptions = new java.util.HashMap<>();
    private final java.util.Map<Button, ItemStack> previews = new java.util.HashMap<>();
    public GunRefitScreen(ItemStack stack) {
        this(stack,null,-1);
    }
    public GunRefitScreen(ItemStack stack,Screen parent,int inventorySlot) {
        super(Component.literal("武器整备"));
        weaponId = ShotContext.weaponId(stack);
        this.parent=parent;this.inspected=stack.copy();this.sourceKey=inventorySlot>=0?"i"+inventorySlot:null;
        var player=net.minecraft.client.Minecraft.getInstance().player;
        directHeld=inventorySlot<0&&player!=null&&sameInstance(stack,player.getMainHandItem());
        sourceResolved=inventorySlot>=0||directHeld;
    }
    public GunRefitScreen(ItemStack stack,Screen parent,java.util.function.Supplier<ItemStack> source){this(stack,parent,-1);storedSource=source;directHeld=false;sourceResolved=false;}
    public GunRefitScreen(ItemStack stack,Screen parent,String source){this(stack,parent,()->ArmoryClient.stack(source));sourceKey=source;sourceResolved=true;}
    private static boolean sameInstance(ItemStack a,ItemStack b){
        String id=ShotContext.weaponId(a);return !id.isEmpty()&&a.getItem()==b.getItem()&&id.equals(ShotContext.weaponId(b));
    }
    private void resolveSource(){
        if(sourceResolved||minecraft.player==null||!ArmoryClient.ready())return;
        var keys=new java.util.LinkedHashSet<String>();
        for(int i=0;i<36;i++)if(sameInstance(inspected,minecraft.player.getInventory().getItem(i)))keys.add("i"+i);
        for(String prefix:List.of("r","v"))for(String key:ArmoryClient.keys(prefix,-1))if(sameInstance(inspected,ArmoryClient.stack(key)))keys.add(key);
        if(keys.size()==1)sourceKey=keys.iterator().next();
        // A detached supplier or an ambiguous duplicate is an inspection source, never a write capability.
        sourceResolved=true;
    }
    private ItemStack gun() {
        if(sourceKey!=null){
            if(sourceKey.matches("i\\d+")&&minecraft.player!=null){int slot=Integer.parseInt(sourceKey.substring(1));return slot<36?minecraft.player.getInventory().getItem(slot):ItemStack.EMPTY;}
            return ArmoryClient.stack(sourceKey);
        }
        if(storedSource!=null){var stack=storedSource.get();return stack==null?ItemStack.EMPTY:stack;}
        return directHeld&&minecraft.player!=null?minecraft.player.getMainHandItem():inspected;
    }
    private boolean writable(){return sourceKey!=null?ArmoryClient.ready()&&sameInstance(inspected,gun()):directHeld&&minecraft.player!=null&&sameInstance(inspected,minecraft.player.getMainHandItem());}
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override protected void init() {
        theme = new InspectTheme(width, height);
        resolveSource();shownWritable=writable();
        previews.clear(); descriptions.clear();
        shown = gun().get(ModDataComponents.WEAPON_PERK_DATA.get());
        if (shown == null) {addRenderableWidget(theme.button("返回",566,344,50,13,b->onClose()));return;}
        if(!pagesInitialized){pages[0]=Math.max(0,shown.trait1Selected()/3);pages[1]=Math.max(0,shown.trait2Selected()/3);pages[2]=Math.max(0,shown.originSelected()/3);pagesInitialized=true;}
        var iGun = com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(gun());
        row(1, shown.trait1(), shown.trait1Selected(), 142);
        row(2, shown.trait2(), shown.trait2Selected(), 142);
        row(3, shown.originTrait(), shown.originSelected(), 142);
        ResourceLocation[] fixedIds={shown.barrel(),shown.magazine(),shown.archetype()};
        for(int i=0;i<fixedIds.length;i++) {
            if(fixedIds[i]==null)continue;
            var def=WeaponPerkRegistry.getPerk(fixedIds[i].getPath());
            String name=def==null?fixedIds[i].getPath():def.name();
            var fixed=addRenderableWidget(theme.perk("● "+name,fixedIds[i],40+i*43,142,b->{}));
            fixed.active=false;descriptions.put(fixed,name+"\n"+(def!=null && def.description()!=null?def.description()+"\n":"")+effectStatus(def)+"");
        }
        if(iGun!=null){
            var extras=WeaponPerkRegistry.extraSourcePlugs(iGun.getGunId(gun()));
            int fixedPages=Math.max(1,(extras.size()+5)/6);fixedPage=Math.min(fixedPage,fixedPages-1);
            for(int i=fixedPage*6;i<Math.min((fixedPage+1)*6,extras.size());i++){
                var id=extras.get(i);var def=WeaponPerkRegistry.getPerk(id.getPath());if(def==null)continue;
                int cell=i%6;var extra=addRenderableWidget(theme.perk("● "+def.name(),id,40+(cell%3)*43,178+(cell/3)*34,b->{}));
                extra.active=false;descriptions.put(extra,def.name()+"\n"+def.description()+"\n"+effectStatus(def)+"");
            }
            if(fixedPages>1){
                var prev=addRenderableWidget(theme.button("<",40,246,16,11,b->{fixedPage--;rebuildWidgets();}));prev.active=fixedPage>0;
                var next=addRenderableWidget(theme.button(">",153,246,16,11,b->{fixedPage++;rebuildWidgets();}));next.active=fixedPage+1<fixedPages;
            }
        }
        Button confirm = addRenderableWidget(theme.button("升级", 198, 280, 96, 21, b -> {
            request(0, shown.masterworkTier(), shown.masterworkTier() + 1);
        }));
        confirm.active = shownWritable && shown.masterworkTier() < MasterworkConfig.maxTier()
            && shown.masterworkProgress() >= MasterworkConfig.killsPerTier();
        var shader=addRenderableWidget(theme.button("着色器",198,316,96,19,b->minecraft.setScreen(new GunShaderScreen(this,gun(),sourceKey,this::gun))));
        shader.active=shownWritable&&!weaponId.isEmpty()
            &&com.atlanticpho.destiny2mod.item.WeaponShaderService.supports(gun());
        descriptions.put(shader,"着色器\n"+(!com.atlanticpho.destiny2mod.item.WeaponShaderService.supports(gun())?"仅蓝色与紫色武器可更换着色器":shader.active?"预览、应用原版染色或恢复原厂外观":"等待服务器确认所选武器"));
        addRenderableWidget(theme.button("完成", 566, 344, 50, 13, b -> onClose()));
    }
    private String effectStatus(com.atlanticpho.destiny2mod.perk.WeaponPerk def){
        if(def==null||!"SOURCE_METADATA".equals(def.type()))return "";
        long hash=def.inventory_hash()==null?0:def.inventory_hash();
        if(com.atlanticpho.destiny2mod.perk.RollTrait.supports(hash))return "已接入武器效果，触发参数按 MC 适配\n";
        if(hash==1070100196L)return "潜行时按填装，将弹匣内 2 至 4 发合为一发\n";
        if(hash==1716000303L)return "震荡作用于实际受爆炸伤害的敌人，MC 减速持续 2 秒\n";
        if(hash==588594999L||hash==2717805783L)return "已接入瞄准移速；辅助瞄准由 MC 命中适配处理\n";
        if(hash==1561002382L||hash==494745090L)return "PvP 受击晃动 +10%；PvE 硬直阈值待确认\n";
        if(hash==1458010786L)return "已接入前进速度 +6.25%；MC 无对应机动属性\n";
        if(hash==1019291327L)return "低速瞄准提高精度并降低扩散增长\n";
        if(hash==1636108362L)return "已接入叠加后坐的水平衰减；完整原版动作尚未应用\n";
        if(hash==1820235745L||hash==247725512L||hash==957782887L||hash==4071163871L||hash==3643424744L
                ||hash==3523296417L||hash==2458213969L||hash==3038247973L||hash==1431678320L||hash==1968497646L
                ||hash==1885400500L||hash==1968098204L||hash==1047830412L||hash==3311319252L||hash==550838496L
                ||hash==4045839491L||hash==4115637021L)return "共享效果已接入\n";
        var source=GunDataAccess.gunData(gun()).map(d->d.getNativePerkStats()).orElse(null);
        if(source!=null&&source.slots!=null){
            String key=Long.toString(hash);
            for(var slot:source.slots)if(slot.values!=null&&slot.values.containsKey(key))
                return "已按该武器原始属性曲线计算\n";
        }
        return "仅原始说明，未声明完整效果\n";
    }
    private void row(int column, List<ResourceLocation> ids, int selected, int y) {
        int pageCount=Math.max(1,(ids.size()+2)/3);pages[column-1]=Math.min(pages[column-1],pageCount-1);
        int page=pages[column-1],x=169+(column-1)*43;
        for (int i = page*3; i < Math.min((page+1)*3, ids.size()); i++) {
            int selection = i;
            var def = WeaponPerkRegistry.getPerk(ids.get(i).getPath());
            String name = def == null ? ids.get(i).getPath() : def.name();
            Button button = addRenderableWidget(theme.perk((i == selected ? "● " : "") + name, ids.get(i), x, y + (i%3)*34, b -> {
                request(column, selected, selection);
            }));
            ItemStack preview = gun().copy();
            preview.set(ModDataComponents.WEAPON_PERK_DATA.get(), shown.withSelection(column, i));
            previews.put(button, preview);
            String values=preview.getItem() instanceof com.atlanticpho.destiny2mod.item.SourceSwordItem
                ?String.format(java.util.Locale.ROOT,"伤害 %.1f  格挡减伤 %.1f%%  弹药 %d",com.atlanticpho.destiny2mod.item.SourceSwordItem.damageFor(preview),com.atlanticpho.destiny2mod.item.SourceSwordItem.blockFor(preview)*100,com.atlanticpho.destiny2mod.item.AmmoEconomy.cap(preview))
                :String.format(java.util.Locale.ROOT, "射程 %.1f  换弹 %.2fs  后坐 ×%.2f", GunDataAccess.effectiveRange(preview), GunDataAccess.reloadTicks(preview) / 20f, WeaponStats.recoil(preview));
            descriptions.put(button,name + "\n"+(def!=null && def.description()!=null?def.description()+"\n":"")+effectStatus(def)+values);
            button.active = shownWritable && i != selected && def != null;
        }
        if(pageCount>1){
            var prev=addRenderableWidget(theme.button("<",x,246,20,11,b->{pages[column-1]--;rebuildWidgets();}));prev.active=page>0;
            var next=addRenderableWidget(theme.button(">",x+22,246,20,11,b->{pages[column-1]++;rebuildWidgets();}));next.active=page+1<pageCount;
            descriptions.put(prev,"上一页 · "+(page+1)+" / "+pageCount+" · 共 "+ids.size()+" 个已获候选");
            descriptions.put(next,"下一页 · "+(page+1)+" / "+pageCount+" · 共 "+ids.size()+" 个已获候选");
        }
    }
    // Scale the float in double precision. Preserve the sign for rounded negative values.
    private static String fixed(float value,int scale,String suffix){
        long units=Math.round(Math.abs((double)value)*scale);
        long fraction=units%scale;
        String sign=Float.floatToRawIntBits(value)<0?"-":"";
        return sign+(units/scale)+"."+(scale==100&&fraction<10?"0":"")+fraction+suffix;
    }
    private void request(int column, int expected, int selection) {
        if(!writable())return;
        if(sourceKey!=null){ArmoryClient.action("perk:"+column+":"+expected+":"+selection,sourceKey);return;}
        if(!directHeld)return;
        NetworkHandler.sendToServer(new RefitRequestPacket(weaponId, column, expected, selection));
    }
    @Override public void tick() {
        if (!(gun().getItem() instanceof com.atlanticpho.destiny2mod.item.GunItem) || parent==null&&weaponId.isEmpty() || !weaponId.equals(ShotContext.weaponId(gun()))) { onClose(); return; }
        var current = gun().get(ModDataComponents.WEAPON_PERK_DATA.get());
        resolveSource();
        if (!java.util.Objects.equals(shown, current)||shownWritable!=writable()) rebuildWidgets();
    }
    @Override public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {}
    @Override public boolean isPauseScreen() { return false; }
    @Override public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        theme.background(g, width, height, gun());
        theme.preview(g, gun(), yaw);
        theme.push(g);
        InspectTheme.section(g, "武器特性", 40, 110, 254);
        boolean sword=gun().getItem() instanceof com.atlanticpho.destiny2mod.item.SourceSwordItem;
        for(int i=0;i<6;i++) {
            String label=switch(i){
                case 0->sword?"剑刃":"枪管";
                case 1->sword?"剑格":com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(gun())?"散热器":"弹匣";
                case 2->"框架";case 3->"特性1";case 4->"特性2";default->"起源";
            };
            InspectTheme.text(g,label,40+i*43,129,InspectTheme.MUTED);
            g.fill(78+i*43,139,79+i*43,245,0x306e737e);
        }
        if(shown!=null){
            for(int i=0;i<3;i++){
                int count=(i==0?shown.trait1():i==1?shown.trait2():shown.originTrait()).size();
                if(count>3)InspectTheme.text(g,(pages[i]+1)+"/"+((count+2)/3),170+i*43,112,InspectTheme.GOLD);
            }
            var iGun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(gun());
            if(iGun!=null){int fixedCount=WeaponPerkRegistry.extraSourcePlugs(iGun.getGunId(gun())).size();if(fixedCount>6)InspectTheme.text(g,"固定 "+(fixedPage+1)+"/"+((fixedCount+5)/6),66,247,InspectTheme.MUTED);}
        }
        InspectTheme.section(g, "大师杰作", 40, 260, 254);
        if (shown != null) {
            InspectTheme.text(g, "等级 " + shown.masterworkTier() + " / " + MasterworkConfig.maxTier(), 40, 280, InspectTheme.GOLD);
            InspectTheme.text(g, MasterworkTracker.progressText(shown), 40, 292, InspectTheme.MUTED);
            InspectTheme.text(g, MasterworkBonus.bonusText(gun()), 40, 304, InspectTheme.GOLD);

        }
        ItemStack stats=gun();
        for(var entry:previews.entrySet())if(entry.getKey().isHovered()){stats=entry.getValue();break;}
        g.fill(412,218,619,321,0x9a14171d);g.fill(412,218,413,321,0x709da1ab);
        var sourceStats=GunDataAccess.gunData(stats).map(d->d.getSourceStats()).orElse(java.util.Map.of());
        if(sword) {
            InspectTheme.text(g,stats==gun()?"刀剑属性":"特性预览",424,222,InspectTheme.WHITE);
            float damage=com.atlanticpho.destiny2mod.item.SourceSwordItem.damageFor(stats);
            float block=com.atlanticpho.destiny2mod.item.SourceSwordItem.blockFor(stats)*100;
            float regen=com.atlanticpho.destiny2mod.item.SourceSwordItem.rechargeFor(stats);
            float decay=com.atlanticpho.destiny2mod.item.SourceSwordItem.decayFor(stats);
            InspectTheme.bar(g,"伤害",damage,100,fixed(damage,10,""),239);
            InspectTheme.bar(g,"格挡减伤",block,100,fixed(block,10,"%"),253);
            InspectTheme.bar(g,"能量恢复",regen,3,fixed(regen,100,"/s"),267);
            InspectTheme.bar(g,"格挡消耗",decay,1,fixed(decay,100,"/s"),281);
            int capacity=com.atlanticpho.destiny2mod.item.AmmoEconomy.cap(stats);
            InspectTheme.bar(g,"弹药容量",capacity,100,""+capacity,295);
            InspectTheme.text(g,com.atlanticpho.destiny2mod.combat.RenegadesExotics.is(stats,com.atlanticpho.destiny2mod.combat.RenegadesExotics.PRAXIC)
                ?"右键投掷 · 三轻接重 · 近战键反射":"左键轻击 / 右键重击 / 近战键格挡",424,309,InspectTheme.MUTED);
        } else if(com.atlanticpho.destiny2mod.combat.HeatWeapons.isHeat(stats)) {
            var heat=com.atlanticpho.destiny2mod.combat.HeatWeapons.profile(stats);
            float emitted=heat.heatPerShot*100,cooling=heat.passivePerTick*2000,venting=heat.ventPerTick*2000;
            InspectTheme.text(g,heat.dynamic()?"动态热量武器":"平衡热量武器",424,222,InspectTheme.WHITE);
            InspectTheme.bar(g,"热量生成",emitted,100,fixed(emitted,10,"%/发"),239);
            InspectTheme.bar(g,"冷却效率",cooling,100,fixed(cooling,10,"%/秒"),253);
            InspectTheme.bar(g,"散热速度",venting,100,fixed(venting,10,"%/秒"),267);
            InspectTheme.bar(g,"操控性",sourceStats.getOrDefault("handling",0),100,""+sourceStats.getOrDefault("handling",0),281);
            InspectTheme.text(g,"R 散热 · 直接消耗备弹",424,295,InspectTheme.MUTED);
            InspectTheme.text(g,heat.dynamic()?"散热末段再按 R：动态热量限制":"高热量时按 R：完美散热",424,309,InspectTheme.GOLD);
        } else if(!sourceStats.isEmpty()) {
            InspectTheme.text(g,"原版基础属性",424,222,InspectTheme.WHITE);
            boolean explosiveStats=sourceStats.containsKey("blast_radius")||sourceStats.containsKey("velocity");
            for(int i=0;i<5;i++){
                String key=switch(i){
                    case 0->explosiveStats?"blast_radius":"impact";case 1->explosiveStats?"velocity":"range";
                    case 2->"stability";case 3->"handling";default->"reload";
                };
                String label=switch(i){
                    case 0->explosiveStats?"爆炸范围":"冲击力";case 1->explosiveStats?"弹速":"射程";
                    case 2->"稳定性";case 3->"操控性";default->"装填速度";
                };
                int value=sourceStats.getOrDefault(key,0);
                InspectTheme.bar(g,label,value,100,Integer.toString(value),239+i*14);
            }
            InspectTheme.text(g,"RPM "+sourceStats.getOrDefault("rpm",0)+"  /  弹匣 "+sourceStats.getOrDefault("magazine",0),424,309,InspectTheme.MUTED);
        } else {
        InspectTheme.text(g, stats == gun() ? "武器属性" : "特性预览", 424, 222, InspectTheme.WHITE);
        var damage=GunDataAccess.damage(stats);
        var range=GunDataAccess.effectiveRange(stats);
        int magazine=GunDataAccess.magazineSize(stats);
        var aim=GunDataAccess.aimSeconds(stats);
        InspectTheme.bar(g,"伤害",damage,100,fixed(damage,10,""),239);
        InspectTheme.bar(g,"射程",range,100,(Double.doubleToRawLongBits(range)<0?"-":"")+Math.round(Math.abs(range))+"m",253);
        InspectTheme.bar(g,"弹匣",magazine,150,Integer.toString(magazine),267);
        InspectTheme.bar(g,"开镜时间",aim,1,fixed(aim,100,"s"),281);
        float reload=com.atlanticpho.destiny2mod.item.GunItem.reloadTotalTicks(stats,null,Math.max(1,magazine))/20f;
        InspectTheme.bar(g,"装填时间",reload,8,fixed(reload,100,"s"),295);
        InspectTheme.text(g,"后坐倍率  ×"+fixed(WeaponStats.recoil(stats),100,""),424,309,InspectTheme.MUTED);
        }
        String notice=ArmoryClient.notice();
        if(notice.isEmpty()&&!shownWritable)notice=sourceKey!=null?"等待服务器确认":"只读预览：无法唯一定位此实例";
        if(!notice.isEmpty())InspectTheme.text(g,notice,40,344,InspectTheme.GOLD);
        g.flush();
        theme.pop(g);
        super.render(g, mouseX, mouseY, partialTick);
        for(var entry:descriptions.entrySet())if(entry.getKey().isHovered()){
            theme.tooltip(g,entry.getValue(),mouseX,mouseY,width,height);
            break;
        }
    }
    @Override public boolean mouseDragged(double x,double y,int button,double dx,double dy) {
        if(button==0 && x>=theme.x(300) && y>=theme.y(78) && y<theme.y(218)){yaw+=(float)(dx/theme.scale)*0.6f;return true;}
        return super.mouseDragged(x,y,button,dx,dy);
    }
    @Override public boolean keyPressed(int key,int scan,int modifiers) {
        if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_R){yaw=155;return true;}
        return super.keyPressed(key,scan,modifiers);
    }
}
