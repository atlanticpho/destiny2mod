package com.atlanticpho.destiny2mod.armor;

import net.minecraft.util.StringRepresentable;
import com.mojang.serialization.Codec;

public enum ArmorArchetype implements StringRepresentable {
    BULWARK("bulwark","壁垒",1,2), BRAWLER("brawler","斗士",5,1),
    GRENADIER("grenadier","掷弹兵",3,4), PARAGON("paragon","巨像",4,5),
    SPECIALIST("specialist","专家",2,0), GUNNER("gunner","枪手",0,3),
    SIEGEBREAKER("siegebreaker","攻城者",1,3), SKIRMISHER("skirmisher","游骑",5,0),
    DEMOLITIONIST("demolitionist","爆破手",3,2), COLOSSUS("colossus","巨兽",4,1),
    REAVER("reaver","掠夺者",2,5), POWERHOUSE("powerhouse","动力",0,4);
    public static final Codec<ArmorArchetype> CODEC = StringRepresentable.fromEnum(ArmorArchetype::values);
    private final String id,label;
    public final int primary,secondary;
    ArmorArchetype(String id,String label,int primary,int secondary) {this.id=id;this.label=label;this.primary=primary;this.secondary=secondary;}
    @Override public String getSerializedName(){return id;}
    public String label(){return label;}
}
