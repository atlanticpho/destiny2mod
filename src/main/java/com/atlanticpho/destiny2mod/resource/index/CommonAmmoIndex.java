package com.atlanticpho.destiny2mod.resource.index;

import com.atlanticpho.destiny2mod.resource.pojo.AmmoIndexPOJO;
import com.google.common.base.Preconditions;

/** 与 TACZ com.tacz.guns.resource.index.CommonAmmoIndex 逐字一致。 */
public class CommonAmmoIndex {
    private int stackSize;
    private AmmoIndexPOJO pojo;

    private CommonAmmoIndex() {
    }

    public static CommonAmmoIndex getInstance(AmmoIndexPOJO ammoIndexPOJO) throws IllegalArgumentException {
        CommonAmmoIndex index = new CommonAmmoIndex();
        index.pojo = ammoIndexPOJO;
        CommonAmmoIndex.checkIndex(ammoIndexPOJO, index);
        return index;
    }

    private static void checkIndex(AmmoIndexPOJO ammoIndexPOJO, CommonAmmoIndex index) {
        Preconditions.checkArgument(ammoIndexPOJO != null, "index object file is empty");
        index.stackSize = Math.max(ammoIndexPOJO.getStackSize(), 1);
    }

    public int getStackSize() {
        return this.stackSize;
    }

    public AmmoIndexPOJO getPojo() {
        return this.pojo;
    }
}
