package com.atlanticpho.destiny2mod.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import java.util.*;

/** Real personal storage, with inventory import; no client-side item mutation. */
public final class ArmoryScreen extends Screen implements GuardianMenuSession.Owner {
    private final Screen parent;private final GuardianMenuSession session;
    @Override public GuardianMenuSession session(){return session;}
    private InspectTheme theme;private EditBox search;
    private String source="v",selected="",query="";private int category=-1,page,sort;
    private List<ArmoryClient.Entry> shown=List.of();
    private long shownRevision=-1;
    private final NativeCharacterOptions.Card[] cards=new NativeCharacterOptions.Card[24];
    private final Map<net.minecraft.client.gui.components.Button,String> actions=new HashMap<>();
    public ArmoryScreen(Screen parent,GuardianMenuSession session){super(Component.literal("保险库"));this.parent=parent;this.session=session;
        Arrays.setAll(cards,i->new NativeCharacterOptions.Card());
    }
    @Override protected void init(){
        actions.clear();theme=new InspectTheme(width,height);ArmoryClient.prepare();refreshView();session.refreshVault();session.widgets(this,b->addRenderableWidget(b));
        addRenderableWidget(theme.button("保险库",26,76,75,18,b->selectSource("v")));
        addRenderableWidget(theme.button("随身武器",106,76,75,18,b->selectSource("r")));
        addRenderableWidget(theme.button("背包 / 已装备",186,76,90,18,b->selectSource("i")));
        search=new EditBox(font,theme.x(292),theme.y(76),Math.round(154*theme.scale),Math.round(18*theme.scale),Component.literal("搜索装备"));search.setHint(InspectTheme.face("搜索装备名称",false));search.setMaxLength(64);search.setValue(query);search.setResponder(s->{query=s;page=0;refreshView();});addRenderableWidget(search);
        addRenderableWidget(theme.button("排序",453,76,55,18,b->{sort=(sort+1)%3;refreshView();}));
        String[] categories={"全部","动能","能量","威能","护甲"};
        for(int i=0;i<5;i++){int c=i-1;addRenderableWidget(theme.button(categories[i],26+i*70,101,65,17,b->{category=c;page=0;refreshView();}));}
        addRenderableWidget(theme.button("上一页",26,304,67,18,b->page=Math.max(0,page-1)));
        addRenderableWidget(theme.button("下一页",260,304,67,18,b->{if((page+1)*24<shown.size())page++;}));
        String[] labels={"装备武器","存入保险库","移入随身栏","取回背包","锁定 / 解锁"};String[] ops={"equip","vault","reserve","inventory","lock"};
        for(int i=0;i<labels.length;i++){String op=ops[i];actions.put(addRenderableWidget(theme.button(labels[i],419,192+i*24,161,20,b->{if(!selected.isEmpty()&&shownRevision==ArmoryClient.revision())ArmoryClient.action(op,selected);})),op);}
    }
    private void selectSource(String value){source=value;page=0;refreshView();}
    void refreshView(){
        var result=new ArrayList<ArmoryClient.Entry>();String text=query.toLowerCase(Locale.ROOT);
        for(String key:ArmoryClient.keys(source,-1)){var row=ArmoryClient.entry(key);int group=row.group();
            if(row.gear()&&(category==-1||category==3&&group==-1||category==group)&&row.searchName().contains(text))result.add(row);
        }
        if(sort==1)result.sort(Comparator.comparing(ArmoryClient.Entry::name));
        if(sort==2)result.sort(Comparator.comparingInt(ArmoryClient.Entry::light).reversed());
        if(!selected.isEmpty()){
            ArmoryClient.Entry previous=null;
            for(var row:shown)if(row.key().equals(selected)){previous=row;break;}
            boolean matched=false;
            if(previous!=null)for(var row:result)if(row.key().equals(selected)
                    &&ItemStack.isSameItemSameComponents(previous.stack(),row.stack())){matched=true;break;}
            if(!matched)selected="";
        }
        shown=result;shownRevision=ArmoryClient.revision();page=Math.clamp(page,0,Math.max(0,(shown.size()-1)/24));
    }
    @Override public void tick(){session.tick();if(shownRevision!=ArmoryClient.revision())refreshView();}
    @Override public boolean isPauseScreen(){return false;}
    @Override public void onClose(){if(parent!=null)minecraft.setScreen(parent);else session.returnFromVault();}
    @Override public void renderBackground(GuiGraphics g,int x,int y,float dt){}
    private final NativeItemTooltip itemTooltip=new NativeItemTooltip();
    @Override public void render(GuiGraphics g,int mx,int my,float dt){
        NativeCharacterOptions.drawBackdrop(g,width,height);theme.push(g);
        int x=(int)((mx-theme.ox)/theme.scale),y=(int)((my-theme.oy)/theme.scale);
        ItemStack hover=ItemStack.EMPTY;int hoverGroup=-1;
        double clock=System.nanoTime()*1e-6;
        for(int i=0;i<cards.length;i++){
            int xx=26+i%6*53,yy=127+i/6*43,index=page*cards.length+i;
            if(index>=shown.size()){cards[i].drawEmpty(g,xx,yy,37,clock,1);continue;}
            var row=shown.get(index);
            boolean hit=x>=xx&&x<xx+37&&y>=yy&&y<yy+37;
            cards[i].draw(g,row.key(),row.stack(),xx,yy,37,hit||row.key().equals(selected),clock);
            if(hit){hover=row.stack();hoverGroup=row.group();}
        }
        g.fill(380,122,381,315,0x55ffffff);var chosenRow=ArmoryClient.entry(selected);var chosen=chosenRow==null?ItemStack.EMPTY:chosenRow.stack();int chosenGroup=chosenRow==null?-1:chosenRow.group();
        InspectTheme.text(g,source.equals("v")?"个人保险库":source.equals("r")?"随身武器栏":"物品栏装备",419,127,InspectTheme.WHITE);
        InspectTheme.text(g,source.equals("v")?ArmoryClient.keys("v",-1).size()+" / "+ArmoryClient.capacity(true):"选择装备以存取或检视",419,151,InspectTheme.MUTED);
        String name=chosen.isEmpty()?"尚未选择装备":chosen.getHoverName().getString();g.drawString(font,net.minecraft.locale.Language.getInstance().getVisualOrder(font.substrByWidth(InspectTheme.face(name,false),170)),419,174,InspectTheme.WHITE,false);
        InspectTheme.text(g,(page+1)+" / "+Math.max(1,(shown.size()+23)/24)+"   ·   "+shown.size()+" 件",114,309,InspectTheme.WHITE);
        InspectTheme.text(g,switch(sort){case 0->"左键选择   右键装备详情   排序：槽位";case 1->"左键选择   右键装备详情   排序：名称";default->"左键选择   右键装备详情   排序：光等";},26,327,InspectTheme.MUTED);
        if(!ArmoryClient.notice().isEmpty())InspectTheme.text(g,ArmoryClient.notice(),26,62,InspectTheme.GOLD);
        for(var entry:actions.entrySet())entry.getKey().active=ArmoryClient.ready()&&!chosen.isEmpty()&&switch(entry.getValue()){
            case "equip"->chosenGroup>=0&&!(selected.length()==2&&selected.charAt(0)=='i'&&selected.charAt(1)=='0'+chosenGroup);
            case "vault"->!selected.startsWith("v");case "inventory"->!selected.startsWith("i");case "reserve"->chosenGroup>=0&&!selected.startsWith("r");default->true;
        };
        theme.pop(g);session.render(g,width,height);super.render(g,mx,my,dt);
        if(hover.isEmpty())itemTooltip.hide();
        else itemTooltip.gear(g,theme,width,height,mx,my,hover);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        if(super.mouseClicked(mx,my,button))return true;
        int x=(int)((mx-theme.ox)/theme.scale),y=(int)((my-theme.oy)/theme.scale);
        for(int i=0;i<cards.length;i++){
            int xx=26+i%6*53,yy=127+i/6*43,index=page*cards.length+i;
            if(index>=shown.size()||x<xx||x>=xx+37||y<yy||y>=yy+37)continue;
            if(shownRevision!=ArmoryClient.revision()){refreshView();return true;}
            var row=shown.get(index);selected=row.key();
            if(button==0&&com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.quickMoveDown()){
                ArmoryClient.action(source.equals("v")?"inventory":"vault",row.key());
            }else if(button==1){
                minecraft.setScreen(row.group()>=0&&com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.quickMoveDown()?new GunRefitScreen(row.stack().copy(),this,row.key()):new ArmorItemInspectScreen(this,row.stack(),false,row.key()));
            }
            return true;
        }
        return false;
    }
    @Override public boolean keyPressed(int key,int scan,int mods){if(search.isFocused()&&!com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.matches(com.atlanticpho.destiny2mod.client.input.GuardianMenuKeys.BACK,key,scan))return super.keyPressed(key,scan,mods);return session.key(key,scan,mods)||super.keyPressed(key,scan,mods);}
    @Override public boolean mouseScrolled(double x,double y,double dx,double dy){if(dy<0&&(page+1)*24<shown.size())page++;else if(dy>0)page=Math.max(0,page-1);return true;}
}
