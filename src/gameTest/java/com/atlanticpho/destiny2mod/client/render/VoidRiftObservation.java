package com.atlanticpho.destiny2mod.client.render;

import java.util.Map;
import java.util.UUID;

/** Read the completed world frame. Never advance the production field clock. */
public final class VoidRiftObservation {
    private static final Map<?,?> CASTS=casts();
    private static Map<?,?> casts(){
        try {
            var f=NativeSolarRiftPresentation.class.getDeclaredField("CASTS");
            f.setAccessible(true);
            return (Map<?,?>)f.get(null);
        }catch(ReflectiveOperationException e){throw new IllegalStateException(e);}
    }
    public record Result(long inventory,long field,long start,long until,String sequence,String material,boolean drawn){}
    public static Result read(UUID owner){
        Result result=null;
        for(var value:CASTS.values()){
            var cast=(NativeSolarRiftPresentation.FieldCast)value;
            if(!cast.event.owner().equals(owner))continue;
            if(result!=null)throw new IllegalStateException("Owner has duplicate Rift actors");
            var stamp=cast.scene.projectionStamp;
            var receipt=NativeSolarFrameReceipt.latest();
            boolean drawn=stamp!=null&&!stamp.destroyed&&stamp.actualUploadedVertices==36
                &&receipt!=null&&stamp.actualDrawReceiptSerial==receipt.serial()
                &&receipt.submissions().stream().anyMatch(s->"solar_rift_field_projection".equals(s.domain())
                    &&s.material().equals(stamp.material)&&s.elements()>=36);
            result=new Result(cast.inventoryHash(),cast.event.fieldEvent(),cast.event.startedTick(),cast.event.untilTick(),
                Integer.toHexString(cast.scene.field.sequence),stamp==null?"":stamp.material,drawn);
        }
        return result;
    }
    private VoidRiftObservation(){}
}
