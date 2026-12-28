package com.atlanticpho.destiny2mod.client.bedrock.pojo;

/** 与 TACZ com.tacz.guns.client.resource.pojo.model.BedrockVersion 逐字一致。 */
public enum BedrockVersion {
    LEGACY("1.10.0"),
    NEW("1.12.0");

    private final String version;

    BedrockVersion(String version) {
        this.version = version;
    }

    public String getVersion() {
        return this.version;
    }

    public static boolean isNewVersion(BedrockModelPOJO bedrockModel) {
        String value=bedrockModel.getFormatVersion();
        int first=value.indexOf('.'),second=value.indexOf('.',first+1);
        if(first<0||second<0)return false;
        int major=Integer.parseInt(value,0,first,10);
        return major>1||major==1&&Integer.parseInt(value,first+1,second,10)>=12;
    }

    public static boolean isLegacyVersion(BedrockModelPOJO bedrockModel) {
        return bedrockModel.getFormatVersion().equals(LEGACY.getVersion());
    }
}
