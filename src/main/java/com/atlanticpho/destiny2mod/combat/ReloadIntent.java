package com.atlanticpho.destiny2mod.combat;

import net.minecraft.world.entity.LivingEntity;

/** Logical input ownership, independent of native timing and notice ordering. */
public final class ReloadIntent {
    private static final String ACTIVE="d2_reload_active_intent";
    private static final String EQUIPMENT="d2_reload_equipment";
    private record Request(LivingEntity owner,String id) {}
    private static final ThreadLocal<Request> REQUEST=new ThreadLocal<>();
    private ReloadIntent() {}
    public static boolean valid(String id){return id!=null&&!id.isEmpty()&&id.length()<=64;}
    public static String newEquipment(){return java.util.UUID.randomUUID().toString().replace("-","").substring(0,16);}
    public static boolean validEquipment(String id){return id!=null&&id.matches("[0-9a-f]{16}");}
    public static String create(String equipment){var uuid=java.util.UUID.randomUUID();return validEquipment(equipment)?equipment+"."+uuid:uuid.toString();}
    public static void equip(LivingEntity owner,String equipment){
        owner.getPersistentData().putString(EQUIPMENT,equipment);owner.getPersistentData().remove(ACTIVE);
    }
    public static boolean matchesEquipment(LivingEntity owner,String id){
        String equipment=owner.getPersistentData().getString(EQUIPMENT);
        return valid(id)&&(equipment.isEmpty()||id.length()>equipment.length()&&id.charAt(equipment.length())=='.'&&id.startsWith(equipment));
    }
    public static String active(LivingEntity owner){return owner.getPersistentData().getString(ACTIVE);}
    public static String begin(LivingEntity owner){
        var request=REQUEST.get();
        String id=request!=null&&request.owner==owner?request.id:create(owner.getPersistentData().getString(EQUIPMENT));
        owner.getPersistentData().putString(ACTIVE,id);return id;
    }
    public static void requested(LivingEntity owner,String id,Runnable action){
        var previous=REQUEST.get();REQUEST.set(new Request(owner,id));
        try{action.run();}finally{if(previous==null)REQUEST.remove();else REQUEST.set(previous);}
    }
    /** A later local prediction can precede the previous cancellation's ACK. */
    public static final class Client {
        private String id="";
        private String equipment=newEquipment();
        private boolean pending,cancelled;
        public String equipment(){return equipment;}
        private boolean belongs(String announced){return valid(announced)&&announced.length()>equipment.length()&&announced.charAt(equipment.length())=='.'&&announced.startsWith(equipment);}
        public String predict(){id=equipment+"."+java.util.UUID.randomUUID();pending=true;cancelled=false;return id;}
        public String current(){return id;}
        public String cancel(){pending=false;cancelled=true;return id;}
        public boolean accept(String announced,boolean cancellation){
            if(!valid(announced))return id.isEmpty();
            if(!belongs(announced))return false;
            if(cancellation){
                if(!id.equals(announced))return false;
                pending=false;cancelled=true;return true;
            }
            if(cancelled&&id.equals(announced))return false;
            if(pending&&!id.equals(announced))return false;
            id=announced;pending=false;cancelled=false;return true;
        }
        /** Transfer a denied prediction to an already active automatic reload. */
        public boolean replace(String predicted,String actual){
            if(!pending||!id.equals(predicted)||!belongs(actual))return false;
            id=actual;pending=false;cancelled=false;return true;
        }
        public boolean owns(String announced){return belongs(announced)&&id.equals(announced)&&!cancelled;}
        /** Retire even automatic ACKs which were not yet known locally. */
        public void clear(){id="";equipment=newEquipment();pending=cancelled=false;}
    }
}
